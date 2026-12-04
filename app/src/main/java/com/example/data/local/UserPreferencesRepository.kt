package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.remote.NetworkModule
import com.example.domain.model.AccountDetails
import com.example.domain.model.ServerCredentials
import com.example.update.AppUpdateManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "one24tv_prefs")

data class UserSettings(
    val isLoggedIn: Boolean = false,
    val credentials: ServerCredentials = ServerCredentials(),
    val accountDetails: AccountDetails = AccountDetails(),
    val streamFormat: String = "ts",
    val timeFormat24h: Boolean = false,
    val autoPlayLastChannel: Boolean = false,
    val parentalEnabled: Boolean = false,
    val parentalPin: String = "0000",
    val lastChannelId: String = "",
    val lastChannelName: String = "",
    val lastChannelIcon: String = "",
    val lastContentUpdateMs: Long = 0L,
    val appLanguage: String = "system",
    val posterCacheVersion: Int = 0,
    val starCardOverlayAlpha: Float = 0.30f,
    val starCardOverlayColorArgb: Long = DEFAULT_STAR_OVERLAY_COLOR_ARGB,
    val githubUpdateRepo: String = AppUpdateManager.DEFAULT_GITHUB_REPO
)

object StarOverlayPresets {
    const val DEFAULT_COLOR_ARGB: Long = 0xFF0A0501L
    val COLOR_OPTIONS_ARGB: List<Long> = listOf(
        0xFF0A0501L, // Classic Obsidian
        0xFFC87B24L, // Luxury Gold
        0xFF0E5A36L, // Royal Emerald
        0xFF8A1822L, // Deep Crimson
        0xFF123C7AL, // Sapphire Blue
        0xFF4A1D6EL, // Royal Purple
        0xFFE6DEC8L  // Warm Pearl
    )
}

private const val DEFAULT_STAR_OVERLAY_COLOR_ARGB: Long = StarOverlayPresets.DEFAULT_COLOR_ARGB

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val PROFILE_NAME = stringPreferencesKey("profile_name")
        val HOST_URL = stringPreferencesKey("host_url")
        val USERNAME = stringPreferencesKey("username")
        val PASSWORD = stringPreferencesKey("password")
        val STATUS = stringPreferencesKey("account_status")
        val EXP_DATE = longPreferencesKey("account_exp_date")
        val IS_TRIAL = booleanPreferencesKey("account_is_trial")
        val ACTIVE_CONS = stringPreferencesKey("account_active_cons")
        val MAX_CONS = stringPreferencesKey("account_max_cons")
        val CREATED_AT = longPreferencesKey("account_created_at")
        val SERVER_URL = stringPreferencesKey("server_url")
        val SERVER_PROTOCOL = stringPreferencesKey("server_protocol")
        val SERVER_PORT = stringPreferencesKey("server_port")
        val HTTPS_PORT = stringPreferencesKey("https_port")
        val TIMEZONE = stringPreferencesKey("server_timezone")
        val STREAM_FORMAT = stringPreferencesKey("stream_format")
        val TIME_FORMAT_24H = booleanPreferencesKey("time_format_24h")
        val AUTO_PLAY_LAST = booleanPreferencesKey("auto_play_last")
        val PARENTAL_ENABLED = booleanPreferencesKey("parental_enabled")
        val PARENTAL_PIN = stringPreferencesKey("parental_pin")
        val LAST_CHANNEL_ID = stringPreferencesKey("last_channel_id")
        val LAST_CHANNEL_NAME = stringPreferencesKey("last_channel_name")
        val LAST_CHANNEL_ICON = stringPreferencesKey("last_channel_icon")
        val LAST_UPDATE_MS = longPreferencesKey("last_content_update_ms")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val POSTER_CACHE_VERSION = intPreferencesKey("poster_cache_version")
        val STAR_CARD_OVERLAY_ALPHA = floatPreferencesKey("star_card_overlay_alpha")
        val STAR_CARD_OVERLAY_COLOR = longPreferencesKey("star_card_overlay_color")
        val GITHUB_UPDATE_REPO = stringPreferencesKey("github_update_repo")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val rawStoredHost = (prefs[Keys.HOST_URL] ?: "").trim()
        val effectiveStoredHost = if (
            rawStoredHost.isBlank() ||
            rawStoredHost.equals(NetworkModule.LEGACY_DEFAULT_HOST_URL, ignoreCase = true) ||
            rawStoredHost.contains("20272028.com", ignoreCase = true)
        ) {
            NetworkModule.DEFAULT_HOST_URL
        } else {
            rawStoredHost
        }
        UserSettings(
            isLoggedIn = prefs[Keys.IS_LOGGED_IN] ?: false,
            credentials = ServerCredentials(
                profileName = prefs[Keys.PROFILE_NAME] ?: "",
                hostUrl = effectiveStoredHost,
                username = prefs[Keys.USERNAME] ?: "",
                password = prefs[Keys.PASSWORD] ?: ""
            ),
            accountDetails = AccountDetails(
                username = prefs[Keys.USERNAME] ?: "",
                status = prefs[Keys.STATUS] ?: "",
                auth = if (prefs[Keys.IS_LOGGED_IN] == true) 1 else 0,
                expDateEpoch = prefs[Keys.EXP_DATE] ?: 0L,
                isTrial = prefs[Keys.IS_TRIAL] ?: false,
                activeCons = prefs[Keys.ACTIVE_CONS] ?: "0",
                maxConnections = prefs[Keys.MAX_CONS] ?: "1",
                createdAtEpoch = prefs[Keys.CREATED_AT] ?: 0L,
                serverUrl = prefs[Keys.SERVER_URL] ?: "",
                serverProtocol = prefs[Keys.SERVER_PROTOCOL] ?: "http",
                serverPort = prefs[Keys.SERVER_PORT] ?: "",
                httpsPort = prefs[Keys.HTTPS_PORT] ?: "",
                timezone = prefs[Keys.TIMEZONE] ?: ""
            ),
            streamFormat = prefs[Keys.STREAM_FORMAT] ?: "ts",
            timeFormat24h = prefs[Keys.TIME_FORMAT_24H] ?: false,
            autoPlayLastChannel = prefs[Keys.AUTO_PLAY_LAST] ?: false,
            parentalEnabled = prefs[Keys.PARENTAL_ENABLED] ?: false,
            parentalPin = prefs[Keys.PARENTAL_PIN] ?: "0000",
            lastChannelId = prefs[Keys.LAST_CHANNEL_ID] ?: "",
            lastChannelName = prefs[Keys.LAST_CHANNEL_NAME] ?: "",
            lastChannelIcon = prefs[Keys.LAST_CHANNEL_ICON] ?: "",
            lastContentUpdateMs = prefs[Keys.LAST_UPDATE_MS] ?: 0L,
            appLanguage = prefs[Keys.APP_LANGUAGE] ?: "system",
            posterCacheVersion = prefs[Keys.POSTER_CACHE_VERSION] ?: 0,
            starCardOverlayAlpha = (prefs[Keys.STAR_CARD_OVERLAY_ALPHA] ?: 0.30f).coerceIn(0f, 1f),
            starCardOverlayColorArgb = prefs[Keys.STAR_CARD_OVERLAY_COLOR] ?: StarOverlayPresets.DEFAULT_COLOR_ARGB,
            githubUpdateRepo = prefs[Keys.GITHUB_UPDATE_REPO]?.takeIf { it.isNotBlank() } ?: AppUpdateManager.DEFAULT_GITHUB_REPO
        )
    }

    suspend fun saveSession(credentials: ServerCredentials, details: AccountDetails) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = true
            prefs[Keys.PROFILE_NAME] = credentials.profileName
            prefs[Keys.HOST_URL] = credentials.hostUrl
            prefs[Keys.USERNAME] = credentials.username
            prefs[Keys.PASSWORD] = credentials.password
            prefs[Keys.STATUS] = details.status
            prefs[Keys.EXP_DATE] = details.expDateEpoch
            prefs[Keys.IS_TRIAL] = details.isTrial
            prefs[Keys.ACTIVE_CONS] = details.activeCons
            prefs[Keys.MAX_CONS] = details.maxConnections
            prefs[Keys.CREATED_AT] = details.createdAtEpoch
            prefs[Keys.SERVER_URL] = details.serverUrl
            prefs[Keys.SERVER_PROTOCOL] = details.serverProtocol
            prefs[Keys.SERVER_PORT] = details.serverPort
            prefs[Keys.HTTPS_PORT] = details.httpsPort
            prefs[Keys.TIMEZONE] = details.timezone
        }
    }

    suspend fun updateAccountDetails(details: AccountDetails) {
        context.dataStore.edit { prefs ->
            prefs[Keys.STATUS] = details.status
            prefs[Keys.EXP_DATE] = details.expDateEpoch
            prefs[Keys.IS_TRIAL] = details.isTrial
            prefs[Keys.ACTIVE_CONS] = details.activeCons
            prefs[Keys.MAX_CONS] = details.maxConnections
            prefs[Keys.CREATED_AT] = details.createdAtEpoch
            prefs[Keys.SERVER_URL] = details.serverUrl
            prefs[Keys.SERVER_PROTOCOL] = details.serverProtocol
            prefs[Keys.SERVER_PORT] = details.serverPort
            prefs[Keys.HTTPS_PORT] = details.httpsPort
            prefs[Keys.TIMEZONE] = details.timezone
        }
    }

    suspend fun setLastContentUpdate(timestampMs: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_UPDATE_MS] = timestampMs
        }
    }

    suspend fun setPosterCacheVersion(version: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.POSTER_CACHE_VERSION] = version
        }
    }

    suspend fun setLastChannel(id: String, name: String, icon: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_CHANNEL_ID] = id
            prefs[Keys.LAST_CHANNEL_NAME] = name
            prefs[Keys.LAST_CHANNEL_ICON] = icon
        }
    }

    suspend fun setStreamFormat(format: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.STREAM_FORMAT] = format
        }
    }

    suspend fun setTimeFormat24h(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TIME_FORMAT_24H] = enabled
        }
    }

    suspend fun setAutoPlayLastChannel(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AUTO_PLAY_LAST] = enabled
        }
    }

    suspend fun setParentalEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PARENTAL_ENABLED] = enabled
        }
    }

    suspend fun setParentalPin(pin: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PARENTAL_PIN] = pin
        }
    }

    suspend fun setAppLanguage(languageCode: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = languageCode
        }
    }

    suspend fun setHostUrl(hostUrl: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.HOST_URL] = hostUrl
        }
    }

    suspend fun setStarCardOverlayAlpha(alpha: Float) {
        context.dataStore.edit { prefs ->
            prefs[Keys.STAR_CARD_OVERLAY_ALPHA] = alpha.coerceIn(0f, 1f)
        }
    }

    suspend fun setStarCardOverlayColor(colorArgb: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.STAR_CARD_OVERLAY_COLOR] = colorArgb
        }
    }

    suspend fun setGithubUpdateRepo(repo: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.GITHUB_UPDATE_REPO] = repo.trim()
        }
    }

    suspend fun logoutKeepHost() {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = false
            prefs[Keys.LAST_CHANNEL_ID] = ""
            prefs[Keys.LAST_CHANNEL_NAME] = ""
            prefs[Keys.LAST_CHANNEL_ICON] = ""
        }
    }
}
