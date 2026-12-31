package com.example

import com.example.data.remote.AppUpdateChecker
import com.example.data.remote.UpdateCheckResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppUpdateCheckerTest {

    @Test
    fun `normalizeRepoSlug parses slug and full github urls`() {
        assertEquals("user/meteo-auto", AppUpdateChecker.normalizeRepoSlug("user/meteo-auto"))
        assertEquals("user/meteo-auto", AppUpdateChecker.normalizeRepoSlug("https://github.com/user/meteo-auto"))
        assertEquals("user/meteo-auto", AppUpdateChecker.normalizeRepoSlug("https://github.com/user/meteo-auto.git/"))
        assertEquals("user/meteo-auto", AppUpdateChecker.normalizeRepoSlug("github.com/user/meteo-auto/releases"))
        assertNull(AppUpdateChecker.normalizeRepoSlug(""))
        assertNull(AppUpdateChecker.normalizeRepoSlug("only-owner"))
    }

    @Test
    fun `compareVersions handles numeric segments and v prefix`() {
        assertTrue(AppUpdateChecker.compareVersions("v2.3", "2.2") > 0)
        assertTrue(AppUpdateChecker.compareVersions("2.10", "2.2") > 0)
        assertEquals(0, AppUpdateChecker.compareVersions("v2.3", "2.3"))
        assertTrue(AppUpdateChecker.compareVersions("v2.1", "2.3") < 0)
    }

    @Test
    fun `parseReleaseJson detects newer apk release and up-to-date release`() {
        val checker = AppUpdateChecker()
        val sampleJson = """
            {
              "tag_name": "v2.5",
              "html_url": "https://github.com/user/meteo-auto/releases/tag/v2.5",
              "body": "Améliorations Android Auto",
              "assets": [
                {
                  "name": "meteo-auto-v2.5.apk",
                  "browser_download_url": "https://github.com/user/meteo-auto/releases/download/v2.5/meteo-auto-v2.5.apk"
                }
              ]
            }
        """.trimIndent()

        val available = checker.parseReleaseJson(sampleJson, "2.3")
        assertTrue(available is UpdateCheckResult.UpdateAvailable)
        val release = (available as UpdateCheckResult.UpdateAvailable).release
        assertEquals("v2.5", release.tagName)
        assertEquals(
            "https://github.com/user/meteo-auto/releases/download/v2.5/meteo-auto-v2.5.apk",
            release.preferredOpenUrl
        )

        val upToDate = checker.parseReleaseJson(sampleJson, "2.5")
        assertTrue(upToDate is UpdateCheckResult.UpToDate)
    }
}
