package com.example.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import java.security.MessageDigest
import com.example.BuildConfig
import com.example.data.remote.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.CacheControl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

@Serializable
data class VersionManifestPayload(
    val versionCode: Int = 0,
    val versionName: String = "",
    val apkName: String = "",
    val downloadUrl: String = "",
    val releaseNotes: String = ""
)

@Serializable
private data class GithubReleaseAssetPayload(
    val name: String = "",
    @SerialName("browser_download_url") val browserDownloadUrl: String = "",
    @SerialName("updated_at") val updatedAt: String = ""
)

@Serializable
private data class GithubReleasePayload(
    @SerialName("tag_name") val tagName: String = "",
    val name: String = "",
    val body: String = "",
    val assets: List<GithubReleaseAssetPayload> = emptyList()
)

data class RemoteAppUpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val downloadUrl: String,
    val releaseNotes: String = "",
    val apkName: String = "ONE24TV-debug.apk"
)

enum class UpdateErrorReason {
    REPO_MISSING,
    NETWORK_ERROR,
    INVALID_APK,
    SIGNATURE_MISMATCH,
    VERSION_DOWNGRADE,
    INSTALL_FAILED
}

sealed interface AppUpdateUiState {
    data object Idle : AppUpdateUiState
    data object Checking : AppUpdateUiState
    data class UpToDate(val currentVersionName: String, val currentVersionCode: Int) : AppUpdateUiState
    data class Available(val update: RemoteAppUpdateInfo) : AppUpdateUiState
    data class Downloading(val update: RemoteAppUpdateInfo, val progressPercent: Int) : AppUpdateUiState
    data class ReadyToInstall(
        val update: RemoteAppUpdateInfo,
        val apkPath: String,
        val needsPermission: Boolean
    ) : AppUpdateUiState
    data class Error(val reason: UpdateErrorReason, val detail: String = "") : AppUpdateUiState
}

sealed interface UpdateCheckOutcome {
    data object RepoMissing : UpdateCheckOutcome
    data class UpToDate(val currentVersionCode: Int, val currentVersionName: String) : UpdateCheckOutcome
    data class UpdateAvailable(val update: RemoteAppUpdateInfo) : UpdateCheckOutcome
    data class Failure(val detail: String) : UpdateCheckOutcome
}

enum class InstallLaunchResult {
    LAUNCHED,
    NEEDS_PERMISSION,
    SIGNATURE_MISMATCH,
    VERSION_DOWNGRADE,
    INVALID_APK,
    FAILED
}

class AppUpdateManager(
    private val client: OkHttpClient = NetworkModule.okHttpClient,
    private val releaseBaseUrl: String = "https://github.com",
    private val apiBaseUrl: String = "https://api.github.com"
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun checkForUpdate(
        repoInput: String,
        currentVersionCode: Int = BuildConfig.VERSION_CODE,
        currentVersionName: String = BuildConfig.VERSION_NAME
    ): UpdateCheckOutcome = withContext(Dispatchers.IO) {
        val repo = normalizeGithubRepo(repoInput)
        if (repo.isBlank()) {
            return@withContext UpdateCheckOutcome.RepoMissing
        }

        // 1. Direct version.json from latest release CDN (no GitHub API rate limit)
        val manifestUrl = "${releaseBaseUrl.trimEnd('/')}/$repo/releases/download/latest/version.json"
        val manifestResult = runCatching {
            val req = Request.Builder()
                .url(manifestUrl)
                .cacheControl(CacheControl.FORCE_NETWORK)
                .header("Accept", "application/json")
                .header("Cache-Control", "no-cache, no-store, max-age=0")
                .header("Pragma", "no-cache")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    null
                } else {
                    val body = resp.body?.string().orEmpty()
                    if (body.isBlank()) null else json.decodeFromString<VersionManifestPayload>(body)
                }
            }
        }.getOrNull()

        if (manifestResult != null &&
            manifestResult.downloadUrl.startsWith("http", ignoreCase = true) &&
            manifestResult.versionCode > currentVersionCode
        ) {
            val remoteCode = manifestResult.versionCode
            return@withContext UpdateCheckOutcome.UpdateAvailable(
                RemoteAppUpdateInfo(
                    versionCode = remoteCode,
                    versionName = manifestResult.versionName.ifBlank { "1.0.$remoteCode" },
                    downloadUrl = manifestResult.downloadUrl,
                    releaseNotes = manifestResult.releaseNotes,
                    apkName = manifestResult.apkName.ifBlank { "ONE24TV-debug.apk" }
                )
            )
        }

        // 2. Fallback to GitHub Releases API (supports fresh releases while CDN caches version.json)
        var lastError = ""
        val apiEndpoints = listOf(
            "${apiBaseUrl.trimEnd('/')}/repos/$repo/releases/tags/latest",
            "${apiBaseUrl.trimEnd('/')}/repos/$repo/releases/latest"
        )
        for (endpoint in apiEndpoints) {
            val attempt = runCatching {
                val req = Request.Builder()
                    .url(endpoint)
                    .cacheControl(CacheControl.FORCE_NETWORK)
                    .header("Accept", "application/vnd.github+json")
                    .header("User-Agent", "ONE24TvGOLD-Updater")
                    .header("Cache-Control", "no-cache, no-store, max-age=0")
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        lastError = "HTTP ${resp.code}"
                        null
                    } else {
                        val body = resp.body?.string().orEmpty()
                        if (body.isBlank()) null else json.decodeFromString<GithubReleasePayload>(body)
                    }
                }
            }
            attempt.exceptionOrNull()?.let { ex ->
                lastError = ex.message.orEmpty()
            }
            val release = attempt.getOrNull() ?: continue
            val apkAsset = release.assets.firstOrNull {
                it.name.equals("ONE24TV-debug.apk", ignoreCase = true)
            } ?: release.assets.firstOrNull {
                it.name.endsWith(".apk", ignoreCase = true)
            }
            if (apkAsset == null || !apkAsset.browserDownloadUrl.startsWith("http", ignoreCase = true)) {
                continue
            }
            val parsedCode = extractBuildNumber(release.body, release.name, release.tagName)
            val hasNewerCode = parsedCode > currentVersionCode
            val unknownLegacyVersionOnBaseInstall = parsedCode <= 0 && currentVersionCode <= 1
            return@withContext if (hasNewerCode || unknownLegacyVersionOnBaseInstall) {
                val displayVersion = if (parsedCode > 0) "1.0.$parsedCode" else release.tagName.ifBlank { "latest" }
                UpdateCheckOutcome.UpdateAvailable(
                    RemoteAppUpdateInfo(
                        versionCode = if (parsedCode > 0) parsedCode else currentVersionCode + 1,
                        versionName = displayVersion,
                        downloadUrl = apkAsset.browserDownloadUrl,
                        releaseNotes = release.body.ifBlank { release.name },
                        apkName = apkAsset.name
                    )
                )
            } else {
                UpdateCheckOutcome.UpToDate(currentVersionCode, currentVersionName)
            }
        }

        if (manifestResult != null && manifestResult.downloadUrl.startsWith("http", ignoreCase = true)) {
            return@withContext UpdateCheckOutcome.UpToDate(currentVersionCode, currentVersionName)
        }

        UpdateCheckOutcome.Failure(lastError.ifBlank { "Release not found for $repo" })
    }

    suspend fun downloadApk(
        context: Context,
        downloadUrl: String,
        onProgress: (Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            val tempFile = File(updatesDir, "ONE24TV-update.apk.part")
            val finalFile = File(updatesDir, "ONE24TV-update.apk")
            if (tempFile.exists()) tempFile.delete()

            val req = Request.Builder()
                .url(downloadUrl)
                .header("User-Agent", "ONE24TvGOLD-Updater")
                .header("Accept", "application/vnd.android.package-archive, application/octet-stream, */*")
                .build()

            var expectedBytes = -1L
            var downloadedBytes = 0L

            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    throw IllegalStateException("Download HTTP ${resp.code}")
                }
                val body = resp.body ?: throw IllegalStateException("Empty APK response")
                expectedBytes = body.contentLength()
                var lastReportedPercent = -1

                body.byteStream().use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break
                            if (read == 0) continue
                            output.write(buffer, 0, read)
                            downloadedBytes += read
                            if (expectedBytes > 0L) {
                                val pct = ((downloadedBytes * 100L) / expectedBytes).toInt().coerceIn(0, 100)
                                if (pct != lastReportedPercent && (pct - lastReportedPercent >= 2 || pct == 100)) {
                                    lastReportedPercent = pct
                                    onProgress(pct)
                                }
                            }
                        }
                        output.flush()
                    }
                }
            }

            if (expectedBytes > 0L && downloadedBytes != expectedBytes) {
                tempFile.delete()
                throw IllegalStateException("Incomplete APK download ($downloadedBytes / $expectedBytes bytes)")
            }

            if (!isValidApkZipHeader(tempFile)) {
                tempFile.delete()
                throw IllegalStateException("Downloaded file is not a valid APK package")
            }

            if (finalFile.exists()) finalFile.delete()
            if (!tempFile.renameTo(finalFile)) {
                tempFile.copyTo(finalFile, overwrite = true)
                tempFile.delete()
            }
            onProgress(100)
            finalFile
        }
    }

    companion object {
        const val DEFAULT_GITHUB_REPO = "tofay01/one-24-Tv-"
        private val REPO_SEGMENT_REGEX = Regex("""^[A-Za-z0-9._-]+/[A-Za-z0-9._-]+$""")
        private val BUILD_NUMBER_REGEX = Regex("""(?:Build\s*#|v|versionCode\D+)(\d+)""", RegexOption.IGNORE_CASE)

        fun normalizeGithubRepo(raw: String): String {
            var cleaned = raw.trim()
            if (cleaned.isEmpty()) return ""
            cleaned = cleaned
                .removePrefix("https://")
                .removePrefix("http://")
                .removePrefix("www.")
            if (cleaned.startsWith("github.com/", ignoreCase = true)) {
                cleaned = cleaned.substring("github.com/".length)
            }
            cleaned = cleaned.substringBefore('?').substringBefore('#').trim('/')
            val parts = cleaned.split('/').filter { it.isNotBlank() }
            if (parts.size < 2) return ""
            val owner = parts[0]
            val repo = parts[1].removeSuffix(".git")
            val candidate = "$owner/$repo"
            return if (REPO_SEGMENT_REGEX.matches(candidate)) candidate else ""
        }

        internal fun extractBuildNumber(vararg texts: String): Int {
            for (text in texts) {
                if (text.isBlank()) continue
                val match = BUILD_NUMBER_REGEX.find(text)
                val num = match?.groupValues?.getOrNull(1)?.toIntOrNull()
                if (num != null && num > 0) return num
            }
            return 0
        }

        internal fun isValidApkZipHeader(file: File): Boolean {
            if (!file.exists() || file.length() < 4L) return false
            return runCatching {
                file.inputStream().use { stream ->
                    val b0 = stream.read()
                    val b1 = stream.read()
                    b0 == 0x50 && b1 == 0x4B
                }
            }.getOrDefault(false)
        }

        fun canInstallPackages(context: Context): Boolean {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                runCatching { context.packageManager.canRequestPackageInstalls() }.getOrDefault(true)
            } else {
                true
            }
        }

        fun openUnknownSourcesSettings(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            return runCatching {
                val intent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                true
            }.getOrDefault(false)
        }

        @Suppress("DEPRECATION")
        private fun extractCertDigests(info: PackageInfo): Set<String> {
            val collected = mutableListOf<android.content.pm.Signature>()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val signingInfo = info.signingInfo
                if (signingInfo != null) {
                    signingInfo.apkContentsSigners?.let { collected.addAll(it) }
                    signingInfo.signingCertificateHistory?.let { collected.addAll(it) }
                }
            }
            info.signatures?.let { collected.addAll(it) }

            if (collected.isEmpty()) return emptySet()
            val md = MessageDigest.getInstance("SHA-256")
            return collected.mapTo(HashSet()) { sig ->
                md.digest(sig.toByteArray()).joinToString("") { "%02x".format(it) }
            }
        }

        @Suppress("DEPRECATION")
        fun verifyApkCompatibility(context: Context, apkFile: File): InstallLaunchResult? {
            if (!apkFile.exists() || !isValidApkZipHeader(apkFile)) {
                return InstallLaunchResult.INVALID_APK
            }
            val pm = context.packageManager
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                PackageManager.GET_SIGNING_CERTIFICATES or PackageManager.GET_SIGNATURES
            } else {
                PackageManager.GET_SIGNATURES
            }
            val archiveInfo = runCatching {
                pm.getPackageArchiveInfo(apkFile.absolutePath, flags)
            }.getOrNull() ?: return InstallLaunchResult.INVALID_APK

            if (!archiveInfo.packageName.isNullOrBlank() && archiveInfo.packageName != context.packageName) {
                return InstallLaunchResult.SIGNATURE_MISMATCH
            }

            val installedInfo = runCatching {
                pm.getPackageInfo(context.packageName, flags)
            }.getOrNull()

            if (installedInfo != null) {
                val installedCode = PackageInfoCompat.getLongVersionCode(installedInfo)
                val archiveCode = PackageInfoCompat.getLongVersionCode(archiveInfo)
                if (archiveCode in 1 until installedCode) {
                    return InstallLaunchResult.VERSION_DOWNGRADE
                }
                val installedCerts = extractCertDigests(installedInfo)
                val archiveCerts = extractCertDigests(archiveInfo)
                if (installedCerts.isNotEmpty() && archiveCerts.isNotEmpty() &&
                    installedCerts.intersect(archiveCerts).isEmpty()
                ) {
                    return InstallLaunchResult.SIGNATURE_MISMATCH
                }
            }
            return null
        }

        fun launchApkInstaller(context: Context, apkFile: File): InstallLaunchResult {
            val compatibilityIssue = verifyApkCompatibility(context, apkFile)
            if (compatibilityIssue != null) return compatibilityIssue
            if (!canInstallPackages(context)) return InstallLaunchResult.NEEDS_PERMISSION
            return runCatching {
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    apkFile
                )
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                }
                context.startActivity(intent)
                InstallLaunchResult.LAUNCHED
            }.getOrElse {
                InstallLaunchResult.FAILED
            }
        }
    }
}
