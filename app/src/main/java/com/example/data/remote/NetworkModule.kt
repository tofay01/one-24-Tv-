package com.example.data.remote

import okhttp3.ConnectionPool
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.Dispatcher
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.net.InetAddress
import java.net.URI
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

object NetworkModule {
    const val DEFAULT_HOST_URL = "http://line.r221126.biz:8080"
    const val LEGACY_DEFAULT_HOST_URL = "http://20272028.com:2095"
    const val IPTV_USER_AGENT = "IPTVSmartersPro"
    val FALLBACK_USER_AGENTS = listOf(
        "Mozilla/5.0 (Linux; Android 13; TV) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36",
        "XCIPTV",
        "TiviMate/4.7.0",
        "Dalvik/2.1.0 (Linux; U; Android 13; Android TV)"
    )

    @Volatile
    var activeUserAgent: String = IPTV_USER_AGENT

    private val cookieStore = ConcurrentHashMap<String, MutableList<Cookie>>()

    private val inMemoryCookieJar = object : CookieJar {
        override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
            if (cookies.isEmpty()) return
            val hostKey = url.host.lowercase()
            val list = cookieStore.getOrPut(hostKey) { mutableListOf() }
            synchronized(list) {
                val now = System.currentTimeMillis()
                list.removeAll { it.expiresAt < now }
                cookies.forEach { incoming ->
                    list.removeAll { existing ->
                        existing.name == incoming.name &&
                            existing.domain == incoming.domain &&
                            existing.path == incoming.path
                    }
                    if (incoming.expiresAt >= now) {
                        list.add(incoming)
                    }
                }
            }
        }

        override fun loadForRequest(url: HttpUrl): List<Cookie> {
            val hostKey = url.host.lowercase()
            val list = cookieStore[hostKey] ?: return emptyList()
            val now = System.currentTimeMillis()
            return synchronized(list) {
                list.removeAll { it.expiresAt < now }
                list.filter { it.matches(url) }
            }
        }
    }

    val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.NONE
        }
        val dispatcher = Dispatcher().apply {
            maxRequests = 32
            maxRequestsPerHost = 12
        }
        OkHttpClient.Builder()
            .cookieJar(inMemoryCookieJar)
            .dispatcher(dispatcher)
            .connectionPool(ConnectionPool(6, 60, TimeUnit.SECONDS))
            .retryOnConnectionFailure(true)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .addInterceptor { chain ->
                val original = chain.request()
                val builder = original.newBuilder()
                if (original.header("User-Agent").isNullOrBlank()) {
                    builder.header("User-Agent", activeUserAgent)
                }
                if (original.header("Accept").isNullOrBlank()) {
                    builder.header("Accept", "application/json, text/plain, */*")
                }
                if (original.header("Accept-Language").isNullOrBlank()) {
                    builder.header("Accept-Language", "en-US,en;q=0.9,ar;q=0.8")
                }
                chain.proceed(builder.build())
            }
            .addInterceptor(logging)
            .build()
    }

    /**
     * Dedicated HTTP client for media streaming (Live TV / VOD / Series) so video playlists
     * and segments never contend with concurrent channel logo loads or EPG/API calls, avoid
     * HttpLoggingInterceptor overhead on binary chunks, keep warm TCP sockets across rapid zaps
     * without retaining stale half-open sockets across device idle/sleep, and fail over quickly.
     */
    val streamingOkHttpClient: OkHttpClient by lazy {
        val dispatcher = Dispatcher().apply {
            maxRequests = 20
            maxRequestsPerHost = 12
        }
        OkHttpClient.Builder()
            .cookieJar(inMemoryCookieJar)
            .dispatcher(dispatcher)
            .connectionPool(ConnectionPool(8, 60, TimeUnit.SECONDS))
            .retryOnConnectionFailure(true)
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .addInterceptor { chain ->
                val original = chain.request()
                val existingUa = original.header("User-Agent")
                if (existingUa.isNullOrBlank() || existingUa == IPTV_USER_AGENT) {
                    chain.proceed(
                        original.newBuilder()
                            .header("User-Agent", activeUserAgent)
                            .build()
                    )
                } else {
                    chain.proceed(original)
                }
            }
            .build()
    }

    fun evictIdleAndStaleConnections() {
        runCatching { okHttpClient.connectionPool.evictAll() }
        runCatching { streamingOkHttpClient.connectionPool.evictAll() }
    }

    fun clearSessionCookies() {
        cookieStore.clear()
    }

    fun resetConnectionsAndCookies() {
        clearSessionCookies()
        evictIdleAndStaleConnections()
    }

    fun prewarmHostDns(hostUrl: String) {
        val normalized = normalizeHostUrl(hostUrl)
        if (normalized.isBlank()) return
        runCatching {
            val host = URI(normalized).host
            if (!host.isNullOrBlank()) {
                InetAddress.getAllByName(host)
            }
        }
    }

    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("http://localhost/")
            .client(okHttpClient)
            .build()
    }

    val xtreamApiService: XtreamApiService by lazy {
        retrofit.create(XtreamApiService::class.java)
    }

    fun normalizeHostUrl(raw: String): String {
        var cleaned = raw.trim()
        if (cleaned.isEmpty()) return ""
        if (!cleaned.startsWith("http://", ignoreCase = true) &&
            !cleaned.startsWith("https://", ignoreCase = true)
        ) {
            cleaned = "http://$cleaned"
        }
        // Remove accidental trailing player_api.php, get.php, or query string if pasted
        val qIdx = cleaned.indexOf('?')
        if (qIdx != -1) {
            cleaned = cleaned.substring(0, qIdx)
        }
        cleaned = cleaned.trimEnd('/')
        if (cleaned.endsWith("/player_api.php", ignoreCase = true)) {
            cleaned = cleaned.dropLast("/player_api.php".length)
        } else if (cleaned.endsWith("/get.php", ignoreCase = true)) {
            cleaned = cleaned.dropLast("/get.php".length)
        }
        return cleaned.trimEnd('/')
    }

    fun buildPlayerApiUrl(hostUrl: String): String {
        val normalized = normalizeHostUrl(hostUrl)
        return "$normalized/player_api.php"
    }

    fun buildServerKey(hostUrl: String, username: String): String {
        return "${normalizeHostUrl(hostUrl).lowercase()}|${username.trim()}"
    }
}
