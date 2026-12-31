package com.example.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class AppReleaseInfo(
    val tagName: String,
    val versionName: String,
    val releaseNotes: String,
    val releasePageUrl: String,
    val apkDownloadUrl: String?
) {
    val preferredOpenUrl: String
        get() = apkDownloadUrl ?: releasePageUrl
}

sealed interface UpdateCheckResult {
    data class UpToDate(val currentVersion: String, val latestTag: String) : UpdateCheckResult
    data class UpdateAvailable(val currentVersion: String, val release: AppReleaseInfo) : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

/**
 * Checks GitHub Releases via the public REST API to detect newer versions for update
 * notifications and direct in-app APK updates.
 */
class AppUpdateChecker(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
) {

    suspend fun checkLatestRelease(
        repoInput: String = DEFAULT_GITHUB_REPO,
        currentVersion: String
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val effectiveInput = repoInput.trim().ifEmpty { DEFAULT_GITHUB_REPO }
        val slug = normalizeRepoSlug(effectiveInput) ?: DEFAULT_GITHUB_REPO

        val apiUrl = "https://api.github.com/repos/$slug/releases/latest"
        val request = Request.Builder()
            .url(apiUrl)
            .header("Accept", "application/vnd.github+json")
            .header("X-GitHub-Api-Version", "2022-11-28")
            .header("User-Agent", "MeteoAuto/$currentVersion")
            .get()
            .build()

        runCatching {
            client.newCall(request).execute().use { response ->
                when {
                    response.code == 404 -> UpdateCheckResult.Error(
                        "Aucune release trouvée sur $slug."
                    )
                    response.code == 403 -> UpdateCheckResult.Error(
                        "Limite d'API GitHub atteinte. Réessayez plus tard."
                    )
                    !response.isSuccessful -> UpdateCheckResult.Error(
                        "Erreur GitHub (HTTP ${response.code})."
                    )
                    else -> {
                        val body = response.body?.string().orEmpty()
                        parseReleaseJson(body, currentVersion)
                    }
                }
            }
        }.getOrElse {
            UpdateCheckResult.Error("Impossible de contacter GitHub. Vérifiez la connexion.")
        }
    }

    internal fun parseReleaseJson(jsonBody: String, currentVersion: String): UpdateCheckResult {
        val root = JSONObject(jsonBody)
        val tagName = root.optString("tag_name").trim()
        if (tagName.isEmpty()) {
            return UpdateCheckResult.Error("Réponse GitHub invalide (tag manquant).")
        }
        val cleanRemoteVersion = tagName.removePrefix("v").removePrefix("V").trim()
        val releasePageUrl = root.optString("html_url").trim()
        val releaseNotes = root.optString("body").trim()

        var apkUrl: String? = null
        val assets = root.optJSONArray("assets")
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val name = asset.optString("name")
                val url = asset.optString("browser_download_url")
                if (name.endsWith(".apk", ignoreCase = true) && url.startsWith("https://")) {
                    apkUrl = url
                    break
                }
            }
        }

        val safeReleaseUrl = if (releasePageUrl.startsWith("https://")) releasePageUrl else ""
        if (apkUrl == null && safeReleaseUrl.isEmpty()) {
            return UpdateCheckResult.Error("Lien de téléchargement absent sur cette release.")
        }

        return if (compareVersions(cleanRemoteVersion, currentVersion) > 0) {
            UpdateCheckResult.UpdateAvailable(
                currentVersion = currentVersion,
                release = AppReleaseInfo(
                    tagName = tagName,
                    versionName = cleanRemoteVersion,
                    releaseNotes = releaseNotes,
                    releasePageUrl = safeReleaseUrl,
                    apkDownloadUrl = apkUrl
                )
            )
        } else {
            UpdateCheckResult.UpToDate(
                currentVersion = currentVersion,
                latestTag = tagName
            )
        }
    }

    companion object {
        const val DEFAULT_GITHUB_REPO = "you553ph553/CarWeather"
        private val REPO_SLUG_REGEX = Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$")

        /**
         * Accepts either `owner/repo` or a full `https://github.com/owner/repo(.git)` URL.
         */
        fun normalizeRepoSlug(raw: String): String? {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return null
            val withoutPrefix = trimmed
                .removePrefix("https://github.com/")
                .removePrefix("http://github.com/")
                .removePrefix("github.com/")
                .trimEnd('/')
                .removeSuffix(".git")
            val parts = withoutPrefix.split('/').filter { it.isNotBlank() }
            if (parts.size < 2) return null
            val candidate = "${parts[0]}/${parts[1]}"
            return if (REPO_SLUG_REGEX.matches(candidate)) candidate else null
        }

        /**
         * Compares dotted version numbers (e.g., `2.10` > `2.2`, `v2.3` == `2.3`).
         */
        fun compareVersions(remote: String, local: String): Int {
            val rParts = remote.removePrefix("v").removePrefix("V")
                .split('.', '-', '_')
                .mapNotNull { it.takeWhile(Char::isDigit).toIntOrNull() }
            val lParts = local.removePrefix("v").removePrefix("V")
                .split('.', '-', '_')
                .mapNotNull { it.takeWhile(Char::isDigit).toIntOrNull() }
            val maxLen = maxOf(rParts.size, lParts.size)
            for (i in 0 until maxLen) {
                val r = rParts.getOrElse(i) { 0 }
                val l = lParts.getOrElse(i) { 0 }
                if (r != l) return r.compareTo(l)
            }
            return 0
        }
    }
}
