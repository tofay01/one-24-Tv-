package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.update.AppUpdateManager
import com.example.update.UpdateCheckOutcome
import kotlinx.coroutines.test.runTest
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AppUpdateManagerTest {

    @Test
    fun normalizeGithubRepo_extractsOwnerAndRepoFromUrlsAndRejectsIncomplete() {
        assertEquals("tofay01/one24-tv", AppUpdateManager.normalizeGithubRepo("tofay01/one24-tv"))
        assertEquals("tofay01/one24-tv", AppUpdateManager.normalizeGithubRepo("https://github.com/tofay01/one24-tv"))
        assertEquals(
            "tofay01/one24-tv",
            AppUpdateManager.normalizeGithubRepo("https://github.com/tofay01/one24-tv/releases/latest")
        )
        assertEquals("tofay01/one24-tv", AppUpdateManager.normalizeGithubRepo("https://github.com/tofay01/one24-tv.git"))
        assertEquals(
            "tofay01/one-24-Tv-",
            AppUpdateManager.normalizeGithubRepo("https://github.com/tofay01/one-24-Tv-/releases")
        )
        assertEquals("tofay01/one-24-Tv-", AppUpdateManager.DEFAULT_GITHUB_REPO)
        assertEquals("", AppUpdateManager.normalizeGithubRepo("tofay01/"))
        assertEquals("", AppUpdateManager.normalizeGithubRepo(""))
    }

    @Test
    fun checkForUpdate_parsesVersionManifestAndDetectsNewerBuild() = runTest {
        val mockClient = OkHttpClient.Builder()
            .addInterceptor(
                Interceptor { chain ->
                    val url = chain.request().url.toString()
                    val body = if (url.endsWith("/version.json")) {
                        """
                        {
                          "versionCode": 42,
                          "versionName": "1.0.42",
                          "apkName": "ONE24TV-debug.apk",
                          "downloadUrl": "https://github.com/tofay01/one24-tv/releases/download/latest/ONE24TV-debug.apk",
                          "releaseNotes": "Build #42"
                        }
                        """.trimIndent()
                    } else {
                        "{}"
                    }
                    Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body(body.toResponseBody("application/json".toMediaType()))
                        .build()
                }
            )
            .build()

        val manager = AppUpdateManager(client = mockClient)
        val available = manager.checkForUpdate(
            repoInput = "tofay01/one24-tv",
            currentVersionCode = 38,
            currentVersionName = "1.0.38"
        )
        assertTrue(available is UpdateCheckOutcome.UpdateAvailable)
        available as UpdateCheckOutcome.UpdateAvailable
        assertEquals(42, available.update.versionCode)
        assertEquals("1.0.42", available.update.versionName)

        val upToDate = manager.checkForUpdate(
            repoInput = "tofay01/one24-tv",
            currentVersionCode = 42,
            currentVersionName = "1.0.42"
        )
        assertTrue(upToDate is UpdateCheckOutcome.UpToDate)
    }

    @Test
    fun downloadApk_validatesZipHeaderAndWritesToCache() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val fakeApkBytes = byteArrayOf(0x50, 0x4B, 0x03, 0x04, 0x14, 0x00, 0x00, 0x00)
        val mockClient = OkHttpClient.Builder()
            .addInterceptor(
                Interceptor { chain ->
                    Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body(fakeApkBytes.toResponseBody("application/vnd.android.package-archive".toMediaType()))
                        .build()
                }
            )
            .build()

        val manager = AppUpdateManager(client = mockClient)
        val result = manager.downloadApk(context, "https://example.com/ONE24TV-debug.apk") {}
        assertTrue(result.isSuccess)
        val file = result.getOrThrow()
        assertTrue(file.exists())
        assertEquals(fakeApkBytes.size.toLong(), file.length())
    }

    @Test
    fun downloadApk_rejectsTruncatedDownloadWhenContentLengthMismatches() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val partialZipBytes = byteArrayOf(0x50, 0x4B, 0x03, 0x04, 0x14, 0x00)
        val mockClient = OkHttpClient.Builder()
            .addInterceptor(
                Interceptor { chain ->
                    val mismatchedBody = object : okhttp3.ResponseBody() {
                        override fun contentType() = "application/vnd.android.package-archive".toMediaType()
                        override fun contentLength() = 1024L
                        override fun source() = okio.Buffer().write(partialZipBytes)
                    }
                    Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body(mismatchedBody)
                        .build()
                }
            )
            .build()

        val manager = AppUpdateManager(client = mockClient)
        val result = manager.downloadApk(context, "https://example.com/ONE24TV-debug.apk") {}
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("Incomplete APK download") == true)
    }

    @Test
    fun verifyApkCompatibility_rejectsInvalidOrCorruptApkFile() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val updatesDir = java.io.File(context.cacheDir, "updates").apply { mkdirs() }
        val corruptApk = java.io.File(updatesDir, "corrupt-test.apk")
        corruptApk.writeBytes(byteArrayOf(0x50, 0x4B, 0x03, 0x04, 0x00, 0x01, 0x02))

        val outcome = AppUpdateManager.verifyApkCompatibility(context, corruptApk)
        assertEquals(com.example.update.InstallLaunchResult.INVALID_APK, outcome)

        val nonZipFile = java.io.File(updatesDir, "html-error.apk")
        nonZipFile.writeText("<html>Not Found</html>")
        assertEquals(
            com.example.update.InstallLaunchResult.INVALID_APK,
            AppUpdateManager.verifyApkCompatibility(context, nonZipFile)
        )
    }
}
