package com.example.data.remote

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.provider.Settings
import java.security.MessageDigest
import java.util.Locale

class DeviceIdentityManager(private val context: Context) {

    private val appContext = context.applicationContext

    @Volatile
    private var cachedVirtualMac: String? = null

    fun getVirtualMac(fallbackSeed: String = ""): String {
        cachedVirtualMac?.let { return it }
        val androidId = readAndroidId()
        val rawSeed = when {
            androidId.isNotBlank() -> "${appContext.packageName}|$androidId"
            fallbackSeed.isNotBlank() -> "${appContext.packageName}|$fallbackSeed"
            else -> "${appContext.packageName}|${Build.BOARD}|${Build.MODEL}|${Build.BRAND}"
        }
        val formatted = formatDeterministicMac(rawSeed)
        if (androidId.isNotBlank() || fallbackSeed.isNotBlank()) {
            cachedVirtualMac = formatted
        }
        return formatted
    }

    @SuppressLint("HardwareIds")
    private fun readAndroidId(): String {
        val raw = runCatching {
            Settings.Secure.getString(appContext.contentResolver, Settings.Secure.ANDROID_ID)
        }.getOrNull().orEmpty().trim()
        if (raw.isBlank() || raw.equals(LEGACY_BUGGY_ANDROID_ID, ignoreCase = true)) {
            return ""
        }
        return raw
    }

    fun deviceLabel(): String {
        val manufacturer = Build.MANUFACTURER.orEmpty().trim()
        val model = Build.MODEL.orEmpty().trim()
        val combined = when {
            manufacturer.isBlank() && model.isBlank() -> "Android TV"
            model.startsWith(manufacturer, ignoreCase = true) -> model
            manufacturer.isBlank() -> model
            model.isBlank() -> manufacturer
            else -> "$manufacturer $model"
        }
        return combined.take(80).ifBlank { "Android TV" }
    }

    fun computeBindingId(hostUrl: String, username: String): String {
        val normalizedHost = NetworkModule.normalizeHostUrl(hostUrl)
            .ifBlank { NetworkModule.DEFAULT_HOST_URL }
            .lowercase(Locale.US)
        val cleanUser = username.trim().lowercase(Locale.US)
        return sha256Hex("$normalizedHost|$cleanUser")
    }

    fun maskUsername(username: String): String {
        val clean = username.trim()
        return when {
            clean.isEmpty() -> "user"
            clean.length <= 2 -> "${clean.first()}***"
            clean.length <= 4 -> "${clean.first()}***${clean.last()}"
            else -> "${clean.take(2)}***${clean.takeLast(2)}"
        }.take(64)
    }

    companion object {
        private const val LEGACY_BUGGY_ANDROID_ID = "9774d56d682e549c"
        private val MAC_REGEX = Regex("^([0-9A-F]{2}:){5}[0-9A-F]{2}$")
        private val ID_REGEX = Regex("^[a-zA-Z0-9_\\-]{1,128}$")

        fun isValidVirtualMac(mac: String): Boolean = MAC_REGEX.matches(mac)

        fun isValidBindingId(id: String): Boolean = ID_REGEX.matches(id)

        fun formatDeterministicMac(seed: String): String {
            val digest = MessageDigest.getInstance("SHA-256")
                .digest(seed.toByteArray(Charsets.UTF_8))
            // Set locally-administered, unicast MAC bit (0x02) on first octet
            val b0 = (digest[0].toInt() and 0xFC) or 0x02
            return String.format(
                Locale.US,
                "%02X:%02X:%02X:%02X:%02X:%02X",
                b0 and 0xFF,
                digest[1].toInt() and 0xFF,
                digest[2].toInt() and 0xFF,
                digest[3].toInt() and 0xFF,
                digest[4].toInt() and 0xFF,
                digest[5].toInt() and 0xFF
            )
        }

        fun sha256Hex(input: String): String {
            val bytes = MessageDigest.getInstance("SHA-256")
                .digest(input.toByteArray(Charsets.UTF_8))
            return bytes.joinToString("") { "%02x".format(Locale.US, it) }
        }
    }
}
