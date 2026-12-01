package com.example.data.remote

import okhttp3.ConnectionPool
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.Dispatcher
import okhttp3.Dns
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.net.Inet4Address
import java.net.InetAddress
import java.net.URI
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

object NetworkModule {
    const val DEFAULT_HOST_URL = "http://line.r221126.biz:8080"
    const val LEGACY_DEFAULT_HOST_URL = "http://20272028.com:2095"
    const val IPTV_USER_AGENT = "IPTVSmartersPro"
    private const val BROWSER_IMAGE_USER_AGENT =
        "Mozilla/5.0 (Linux; Android 13; TV) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
    val FALLBACK_USER_AGENTS = listOf(
        BROWSER_IMAGE_USER_AGENT,
        "XCIPTV",
        "TiviMate/4.7.0",
        "Dalvik/2.1.0 (Linux; U; Android 13; Android TV)"
    )

    @Volatile
    var activeUserAgent: String = IPTV_USER_AGENT

    @Volatile
    var activeHostUrl: String = DEFAULT_HOST_URL

    /**
     * Prefer IPv4 addresses ahead of IPv6 when resolving Cloudflare / dual-stack hosts so
     * Android TV boxes without working IPv6 routing never stall waiting on IPv6 connects.
     */
    val ipv4FirstDns: Dns = object : Dns {
        override fun lookup(hostname: String): List<InetAddress> {
            val all = Dns.SYSTEM.lookup(hostname)
            if (all.size <= 1) return all
            val v4 = ArrayList<InetAddress>(all.size)
            val v6 = ArrayList<InetAddress>(all.size)
            for (addr in all) {
                if (addr is Inet4Address) v4.add(addr) else v6.add(addr)
            }
            return if (v4.isEmpty() || v6.isEmpty()) all else v4 + v6
        }
    }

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
            .dns(ipv4FirstDns)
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
     * Dedicated HTTP client for Coil poster/backdrop image loading: uses IPv4-first DNS,
     * browser-friendly Accept/User-Agent headers for CDNs (TMDB/Cloudflare), shares the
     * IPTV host cookie jar, and rewrites/falls back to activeHostUrl if a panel returns
     * same-host poster URLs missing the required port (e.g. :8080 vs Cloudflare 521 on :80/:443).
     */
    val imageOkHttpClient: OkHttpClient by lazy {
        val dispatcher = Dispatcher().apply {
            maxRequests = 32
            maxRequestsPerHost = 10
        }
        OkHttpClient.Builder()
            .dns(ipv4FirstDns)
            .cookieJar(inMemoryCookieJar)
            .dispatcher(dispatcher)
            .connectionPool(ConnectionPool(10, 60, TimeUnit.SECONDS))
            .retryOnConnectionFailure(true)
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(22, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .addInterceptor { chain ->
                val original = chain.request()
                val activeBase = normalizeHostUrl(activeHostUrl)
                val activeUri = runCatching { URI(activeBase) }.getOrNull()
                val reqUrl = original.url
                val isSameIptvHost = activeUri != null &&
                    !activeUri.host.isNullOrBlank() &&
                    reqUrl.host.equals(activeUri.host, ignoreCase = true)

                val ua = if (isSameIptvHost) activeUserAgent else BROWSER_IMAGE_USER_AGENT
                val acceptHeader = "image/webp,image/png,image/jpeg,image/*;q=0.8,*/*;q=0.5"
                val prepared = original.newBuilder()
                    .header("User-Agent", ua)
                    .header("Accept", acceptHeader)
                    .header("Accept-Language", "en-US,en;q=0.9,ar;q=0.8")
                    .build()

                val response = try {
                    chain.proceed(prepared)
                } catch (e: Throwable) {
                    if (isSameIptvHost && activeUri != null) {
                        val targetScheme = activeUri.scheme ?: reqUrl.scheme
                        val targetPort = if (activeUri.port > 0) activeUri.port else reqUrl.port
                        if (targetScheme != reqUrl.scheme || targetPort != reqUrl.port) {
                            val rewrittenUrl = reqUrl.newBuilder()
                                .scheme(targetScheme)
                                .port(targetPort)
                                .build()
                            return@addInterceptor chain.proceed(
                                prepared.newBuilder()
                                    .url(rewrittenUrl)
                                    .header("User-Agent", BROWSER_IMAGE_USER_AGENT)
                                    .build()
                            )
                        }
                    }
                    throw e
                }

                val contentType = response.header("Content-Type").orEmpty().lowercase()
                val isHtmlInsteadOfImage = response.isSuccessful &&
                    (contentType.contains("text/html") || contentType.contains("application/json"))

                if ((!response.isSuccessful && response.code in listOf(403, 404, 406, 429, 520, 521, 522, 523, 525, 526)) ||
                    isHtmlInsteadOfImage
                ) {
                    if (isSameIptvHost && activeUri != null && activeUri.port > 0 && reqUrl.port != activeUri.port) {
                        response.close()
                        val rewrittenUrl = reqUrl.newBuilder()
                            .scheme(activeUri.scheme ?: "http")
                            .port(activeUri.port)
                            .build()
                        return@addInterceptor chain.proceed(
                            prepared.newBuilder()
                                .url(rewrittenUrl)
                                .header("User-Agent", BROWSER_IMAGE_USER_AGENT)
                                .build()
                        )
                    }
                    if (isSameIptvHost && ua != BROWSER_IMAGE_USER_AGENT) {
                        response.close()
                        return@addInterceptor chain.proceed(
                            prepared.newBuilder()
                                .header("User-Agent", BROWSER_IMAGE_USER_AGENT)
                                .build()
                        )
                    }
                    if (!isSameIptvHost && response.code in listOf(403, 406) && original.header("Referer").isNullOrBlank()) {
                        response.close()
                        return@addInterceptor chain.proceed(
                            prepared.newBuilder()
                                .header("Referer", "${reqUrl.scheme}://${reqUrl.host}/")
                                .build()
                        )
                    }
                }
                response
            }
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
            .dns(ipv4FirstDns)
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
        runCatching { imageOkHttpClient.connectionPool.evictAll() }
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
                ipv4FirstDns.lookup(host)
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

    private val TMDB_HASH_PATH_REGEX =
        Regex("""^/?[A-Za-z0-9_-]{20,}\.(jpg|jpeg|png|webp)(\?.*)?$""", RegexOption.IGNORE_CASE)
    private val TMDB_SIZE_PREFIX_REGEX =
        Regex("""^(w\d+|original)/[A-Za-z0-9_/-]+\.(jpg|jpeg|png|webp)(\?.*)?$""", RegexOption.IGNORE_CASE)
    private val BARE_DOMAIN_URL_REGEX =
        Regex("""^[A-Za-z0-9.-]+\.[A-Za-z]{2,}(:\d+)?/.*""")

    fun sanitizeImageUrl(raw: String): String {
        var cleaned = raw.trim()
        if (cleaned.startsWith("[") && cleaned.endsWith("]")) {
            cleaned = cleaned.substring(1, cleaned.length - 1).trim()
            if (cleaned.contains(",")) {
                cleaned = cleaned.substringBefore(",").trim()
            }
        }
        cleaned = cleaned.trim('"', '\'', ' ')
        if (cleaned.contains(",http", ignoreCase = true)) {
            cleaned = cleaned.substringBefore(",http").trim('"', '\'', ' ')
        }
        if (cleaned.isEmpty() ||
            cleaned.equals("null", ignoreCase = true) ||
            cleaned.equals("false", ignoreCase = true) ||
            cleaned.equals("none", ignoreCase = true) ||
            cleaned.equals("n/a", ignoreCase = true) ||
            cleaned == "0"
        ) {
            return ""
        }
        cleaned = cleaned
            .replace("\\/", "/")
            .replace("&amp;", "&")
            .replace(" ", "%20")
        if (cleaned.startsWith("//")) {
            cleaned = "https:$cleaned"
        }
        return cleaned
    }

    fun resolvePosterUrl(rawUrl: String, hostUrl: String = activeHostUrl): String {
        val sanitized = sanitizeImageUrl(rawUrl)
        if (sanitized.isBlank()) return ""
        if (sanitized.startsWith("http://image.tmdb.org/", ignoreCase = true)) {
            return "https://" + sanitized.substring("http://".length)
        }
        if (sanitized.startsWith("/t/p/", ignoreCase = true) ||
            sanitized.startsWith("t/p/", ignoreCase = true)
        ) {
            return "https://image.tmdb.org/${sanitized.trimStart('/')}"
        }
        if (TMDB_SIZE_PREFIX_REGEX.matches(sanitized)) {
            return "https://image.tmdb.org/t/p/$sanitized"
        }
        if (TMDB_HASH_PATH_REGEX.matches(sanitized)) {
            return "https://image.tmdb.org/t/p/w500/${sanitized.trimStart('/')}"
        }

        val baseHost = normalizeHostUrl(hostUrl).ifBlank { DEFAULT_HOST_URL }
        val resolved = when {
            sanitized.startsWith("http://", ignoreCase = true) ||
                sanitized.startsWith("https://", ignoreCase = true) -> sanitized
            BARE_DOMAIN_URL_REGEX.matches(sanitized) -> {
                if (sanitized.startsWith("image.tmdb.org", ignoreCase = true)) "https://$sanitized"
                else "http://$sanitized"
            }
            sanitized.startsWith("/") -> "${baseHost.trimEnd('/')}$sanitized"
            else -> "${baseHost.trimEnd('/')}/$sanitized"
        }

        val activeUri = runCatching { URI(baseHost) }.getOrNull() ?: return resolved
        val reqUri = runCatching { URI(resolved) }.getOrNull() ?: return resolved
        val activeHost = activeUri.host ?: return resolved
        val reqHost = reqUri.host ?: return resolved

        // Rewrite same-host poster URLs missing the panel's custom port (e.g., :8080)
        if (reqHost.equals(activeHost, ignoreCase = true) &&
            activeUri.port > 0 &&
            reqUri.port <= 0
        ) {
            val scheme = activeUri.scheme ?: reqUri.scheme ?: "http"
            val pathPart = reqUri.rawPath.orEmpty().let { if (it.startsWith("/")) it else "/$it" }
            val queryPart = reqUri.rawQuery?.let { "?$it" }.orEmpty()
            return "$scheme://$activeHost:${activeUri.port}$pathPart$queryPart"
        }
        return resolved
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
