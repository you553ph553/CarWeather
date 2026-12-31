package com.example.data.remote

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

sealed interface UpdateDownloadState {
    data object Idle : UpdateDownloadState
    data class Downloading(
        val tagName: String,
        val progressPercent: Int,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : UpdateDownloadState
    data class ReadyToInstall(val tagName: String, val apkFile: File) : UpdateDownloadState
    data class Error(val message: String) : UpdateDownloadState
}

enum class InstallLaunchResult {
    LAUNCHED,
    NEEDS_UNKNOWN_SOURCES_PERMISSION,
    FAILED
}

/**
 * Downloads a release APK from GitHub directly into the app cache and triggers Android's
 * system package installer via [FileProvider].
 *
 * Note: Enabled at the user's explicit request for direct sideload/OTA updates outside Google Play.
 */
class AppUpdateInstaller(
    private val context: Context,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()
) {

    fun downloadApk(apkUrl: String, tagName: String): Flow<UpdateDownloadState> = flow {
        if (!apkUrl.startsWith("https://")) {
            emit(UpdateDownloadState.Error("URL de téléchargement invalide (HTTPS requis)."))
            return@flow
        }

        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        // Clean previous cached APKs to avoid wasting storage
        updatesDir.listFiles()?.forEach { file ->
            if (file.isFile && file.name.endsWith(".apk", ignoreCase = true)) {
                runCatching { file.delete() }
            }
        }

        val safeTag = tagName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val targetFile = File(updatesDir, "meteo-auto-$safeTag.apk")
        val tempFile = File(updatesDir, "meteo-auto-$safeTag.apk.part")

        emit(UpdateDownloadState.Downloading(tagName, 0, 0L, -1L))

        val request = Request.Builder()
            .url(apkUrl)
            .header("Accept", "application/octet-stream")
            .header("User-Agent", "MeteoAuto-Updater")
            .get()
            .build()

        val outcome = runCatching {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("Échec du téléchargement (HTTP ${response.code}).")
                }
                val body = response.body
                    ?: throw IllegalStateException("Réponse vide reçue depuis GitHub.")
                val totalBytes = body.contentLength()
                var downloaded = 0L
                var lastEmitPct = -1

                body.byteStream().use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            val pct = if (totalBytes > 0L) {
                                ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 100)
                            } else {
                                -1
                            }
                            if (pct != lastEmitPct || pct == 100) {
                                lastEmitPct = pct
                                emit(
                                    UpdateDownloadState.Downloading(
                                        tagName = tagName,
                                        progressPercent = pct.coerceAtLeast(0),
                                        downloadedBytes = downloaded,
                                        totalBytes = totalBytes
                                    )
                                )
                            }
                        }
                        output.flush()
                    }
                }

                if (tempFile.length() < 10_240L) {
                    tempFile.delete()
                    throw IllegalStateException("Fichier APK incomplet ou invalide.")
                }
                if (targetFile.exists()) targetFile.delete()
                if (!tempFile.renameTo(targetFile)) {
                    tempFile.copyTo(targetFile, overwrite = true)
                    tempFile.delete()
                }
                targetFile
            }
        }

        outcome.onSuccess { file ->
            emit(UpdateDownloadState.ReadyToInstall(tagName = tagName, apkFile = file))
        }.onFailure { err ->
            runCatching { tempFile.delete() }
            emit(
                UpdateDownloadState.Error(
                    err.message ?: "Erreur lors du téléchargement de l'APK."
                )
            )
        }
    }.flowOn(Dispatchers.IO)

    fun launchApkInstaller(apkFile: File): InstallLaunchResult {
        if (!apkFile.exists()) return InstallLaunchResult.FAILED

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            return runCatching {
                context.startActivity(settingsIntent)
                InstallLaunchResult.NEEDS_UNKNOWN_SOURCES_PERMISSION
            }.getOrDefault(InstallLaunchResult.FAILED)
        }

        val apkUri = runCatching {
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
        }.getOrNull() ?: return InstallLaunchResult.FAILED

        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        return runCatching {
            context.startActivity(installIntent)
            InstallLaunchResult.LAUNCHED
        }.getOrDefault(InstallLaunchResult.FAILED)
    }
}
