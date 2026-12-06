package com.example.data.remote

import okhttp3.ConnectionPool
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.Dispatcher
import okhttp3.Dns
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.net.ConnectException
import java.net.Inet4Address
import java.net.InetAddress
import java.net.SocketTimeoutException
import java.net.URI
import java.net.UnknownHostException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

object NetworkModule {
    const val DEFAULT_HOST_URL = "http://line.r221126.biz:8080"
    const val LEGACY_DEFAULT_HOST_URL = "http://20272028.com:2095"
    private const val LEGACY_DEFAULT_HOST = "20272028.com"
    const val IPTV_USER_AGENT = "IPTVSmartersPro"
    private const val BROWSER_IMAGE_USER_AGENT =
        "Mozilla/5.0 (Linux; Android 13; TV) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
    private const val DESKTOP_IMAGE_USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"
    private const val DALVIK_USER_AGENT =
        "Dalvik/2.1.0 (Linux; U; Android 13; Android TV)"
    val FALLBACK_USER_AGENTS = listOf(
        BROWSER_IMAGE_USER_AGENT,
        "XCIPTV",
        "TiviMate/4.7.0",
        DALVIK_USER_AGENT
    )

    @Volatile
    var activeUserAgent: String = IPTV_USER_AGENT

    @Volatile
    var activeHostUrl: String = DEFAULT_HOST_URL

    private data class CachedDnsEntry(
        val addresses: List<InetAddress>,
        val expiresAtMs: Long
    )

    private const val DNS_CACHE_TTL_MS = 5 * 60 * 1000L
    private val dnsCache = ConcurrentHashMap<String, CachedDnsEntry>()

    /**
     * Prefer IPv4 addresses ahead of IPv6 when resolving Cloudflare / dual-stack hosts so
     * Android TV boxes without working IPv6 routing never stall waiting on IPv6 connects,
     * and cache resolved addresses in memory so channel zaps pay 0ms DNS overhead.
     */
    val ipv4FirstDns: Dns = object : Dns {
        override fun lookup(hostname: String): List<InetAddress> {
            val key = hostname.lowercase()
            val now = System.currentTimeMillis()
            val cached = dnsCache[key]
            if (cached != null && now < cached.expiresAtMs && cached.addresses.isNotEmpty()) {
                return cached.addresses
            }
            val all = try {
                Dns.SYSTEM.lookup(hostname)
            } catch (t: Throwable) {
                if (cached != null && cached.addresses.isNotEmpty()) {
                    return cached.addresses
                }
                throw t
            }
            val ordered = if (all.size <= 1) {
                all
            } else {
                val v4 = ArrayList<InetAddress>(all.size)
                val v6 = ArrayList<InetAddress>(all.size)
                for (addr in all) {
                    if (addr is Inet4Address) v4.add(addr) else v6.add(addr)
                }
                if (v4.isEmpty() || v6.isEmpty()) all else v4 + v6
            }
            if (ordered.isNotEmpty()) {
                dnsCache[key] = CachedDnsEntry(ordered, now + DNS_CACHE_TTL_MS)
            }
            return ordered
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

    private val TMDB_CDN_SIZE_PATH_REGEX =
        Regex("""^/t/p/([^/]+)/(.+)$""", RegexOption.IGNORE_CASE)

    private fun isInvalidImageResponse(response: Response): Boolean {
        if (!response.isSuccessful) return true
        val contentType = response.header("Content-Type").orEmpty().lowercase()
        val contentLength = response.header("Content-Length")?.trim()?.toLongOrNull()
        if (contentLength == 0L) return true
        if (contentType.startsWith("text/") ||
            contentType.contains("application/json") ||
            contentType.contains("application/xml") ||
            contentType.contains("xhtml") ||
            contentType.contains("svg")
        ) {
            return true
        }
        val peeked = runCatching { response.peekBody(128).string() }.getOrNull()
        if (peeked != null) {
            val trimmed = peeked.trimStart('\uFEFF', ' ', '\t', '\r', '\n')
            if (trimmed.isEmpty() && contentLength == null) return true
            if (!contentType.startsWith("image/") && (
                    trimmed.startsWith("<!", ignoreCase = true) ||
                        trimmed.startsWith("<html", ignoreCase = true) ||
                        trimmed.startsWith("<head", ignoreCase = true) ||
                        trimmed.startsWith("<xml", ignoreCase = true) ||
                        trimmed.startsWith("<svg", ignoreCase = true) ||
                        trimmed.startsWith("{") ||
                        trimmed.startsWith("[")
                    )
            ) {
                return true
            }
        }
        return false
    }

    private fun buildFallbackImageRequests(
        baseReq: Request,
        reqUrl: HttpUrl,
        isSameIptvHost: Boolean,
        activeHttpUrl: HttpUrl?,
        initialUa: String
    ): List<Request> {
        val candidates = ArrayList<Request>(5)
        val seenKeys = HashSet<String>()
        seenKeys.add("${baseReq.url}|$initialUa|${baseReq.header("Referer").orEmpty()}")

        fun addCandidate(
            url: HttpUrl = reqUrl,
            ua: String = initialUa,
            referer: String? = baseReq.header("Referer")
        ) {
            val key = "$url|$ua|${referer.orEmpty()}"
            if (!seenKeys.add(key)) return
            val builder = baseReq.newBuilder()
                .url(url)
                .header("User-Agent", ua)
            if (referer != null) {
                builder.header("Referer", referer)
            } else {
                builder.removeHeader("Referer")
            }
            candidates.add(builder.build())
        }

        if (isSameIptvHost && activeHttpUrl != null) {
            if (reqUrl.scheme != activeHttpUrl.scheme || reqUrl.port != activeHttpUrl.port) {
                val fixedUrl = reqUrl.newBuilder()
                    .scheme(activeHttpUrl.scheme)
                    .port(activeHttpUrl.port)
                    .build()
                addCandidate(url = fixedUrl, ua = initialUa)
                addCandidate(url = fixedUrl, ua = DESKTOP_IMAGE_USER_AGENT)
            }
            addCandidate(ua = DESKTOP_IMAGE_USER_AGENT)
            if (initialUa != IPTV_USER_AGENT) {
                addCandidate(ua = IPTV_USER_AGENT)
            }
            if (reqUrl.port != 80) {
                val port80Url = reqUrl.newBuilder()
                    .scheme("http")
                    .port(80)
                    .build()
                addCandidate(url = port80Url, ua = DESKTOP_IMAGE_USER_AGENT)
            }
            if (!reqUrl.scheme.equals("https", ignoreCase = true) || reqUrl.port != 443) {
                val https443Url = reqUrl.newBuilder()
                    .scheme("https")
                    .port(443)
                    .build()
                addCandidate(url = https443Url, ua = DESKTOP_IMAGE_USER_AGENT)
            }
            addCandidate(ua = DALVIK_USER_AGENT)
        } else {
            if (reqUrl.host.equals(LEGACY_DEFAULT_HOST, ignoreCase = true) && activeHttpUrl != null) {
                val migratedUrl = reqUrl.newBuilder()
                    .scheme(activeHttpUrl.scheme)
                    .host(activeHttpUrl.host)
                    .port(activeHttpUrl.port)
                    .build()
                addCandidate(url = migratedUrl, ua = activeUserAgent)
                addCandidate(url = migratedUrl, ua = DESKTOP_IMAGE_USER_AGENT)
            }

            if (reqUrl.host.equals("image.tmdb.org", ignoreCase = true)) {
                val match = TMDB_CDN_SIZE_PATH_REGEX.matchEntire(reqUrl.encodedPath)
                if (match != null) {
                    val sizeSegment = match.groupValues[1]
                    val restPath = match.groupValues[2]
                    if (!sizeSegment.equals("w500", ignoreCase = true)) {
                        val w500Url = reqUrl.newBuilder()
                            .encodedPath("/t/p/w500/$restPath")
                            .build()
                        addCandidate(url = w500Url, ua = DESKTOP_IMAGE_USER_AGENT)
                    }
                    if (!sizeSegment.equals("original", ignoreCase = true)) {
                        val originalUrl = reqUrl.newBuilder()
                            .encodedPath("/t/p/original/$restPath")
                            .build()
                        addCandidate(url = originalUrl, ua = DESKTOP_IMAGE_USER_AGENT)
                    }
                }
            }

            val rootReferer = "${reqUrl.scheme}://${reqUrl.host}/"
            if (baseReq.header("Referer").isNullOrBlank()) {
                addCandidate(ua = DESKTOP_IMAGE_USER_AGENT, referer = rootReferer)
            }
            addCandidate(ua = IPTV_USER_AGENT, referer = null)
            addCandidate(ua = BROWSER_IMAGE_USER_AGENT, referer = rootReferer)

            val toggledScheme = if (reqUrl.scheme.equals("http", ignoreCase = true)) "https" else "http"
            val toggledPort = when {
                toggledScheme == "https" && reqUrl.port == 8080 -> 8443
                toggledScheme == "https" && reqUrl.port == 2095 -> 2096
                toggledScheme == "http" && reqUrl.port == 8443 -> 8080
                toggledScheme == "http" && reqUrl.port == 2096 -> 2095
                toggledScheme == "https" -> 443
                else -> 80
            }
            val schemeToggledUrl = reqUrl.newBuilder()
                .scheme(toggledScheme)
                .port(toggledPort)
                .build()
            addCandidate(url = schemeToggledUrl, ua = DESKTOP_IMAGE_USER_AGENT, referer = null)
        }
        return candidates.take(4)
    }

    /**
     * Dedicated HTTP client for Coil poster/backdrop image loading: uses IPv4-first DNS,
     * browser-friendly Accept/User-Agent headers for CDNs (TMDB/Cloudflare), shares the
     * IPTV host cookie jar, and falls back across panel host ports/schemes, User-Agents,
     * Referer headers, legacy host migration, and TMDB image sizes when needed.
     */
    val imageOkHttpClient: OkHttpClient by lazy {
        val dispatcher = Dispatcher().apply {
            maxRequests = 64
            maxRequestsPerHost = 24
        }
        OkHttpClient.Builder()
            .dns(ipv4FirstDns)
            .cookieJar(inMemoryCookieJar)
            .dispatcher(dispatcher)
            .connectionPool(ConnectionPool(16, 60, TimeUnit.SECONDS))
            .retryOnConnectionFailure(true)
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(14, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .addInterceptor { chain ->
                val original = chain.request()
                val activeBase = normalizeHostUrl(activeHostUrl)
                val activeHttpUrl = activeBase.toHttpUrlOrNull()
                val reqUrl = original.url
                val isSameIptvHost = activeHttpUrl != null &&
                    reqUrl.host.equals(activeHttpUrl.host, ignoreCase = true)

                val ua = if (isSameIptvHost) activeUserAgent else DESKTOP_IMAGE_USER_AGENT
                // Omit image/avif so Cloudflare/CDNs do not serve AVIF to Android TV < 12 boxes lacking AVIF BitmapFactory support.
                val acceptHeader = "image/webp,image/png,image/jpeg,image/*;q=0.8,*/*;q=0.5"
                val prepared = original.newBuilder()
                    .header("User-Agent", ua)
                    .header("Accept", acceptHeader)
                    .header("Accept-Language", "en-US,en;q=0.9,ar;q=0.8")
                    .build()

                var lastThrowable: Throwable? = null
                var response: Response? = try {
                    chain.proceed(prepared)
                } catch (e: Throwable) {
                    lastThrowable = e
                    null
                }

                if (response != null && !isInvalidImageResponse(response)) {
                    return@addInterceptor response
                }

                val initialTransportFailure = response == null && (
                    lastThrowable is SocketTimeoutException ||
                        lastThrowable is ConnectException ||
                        lastThrowable is UnknownHostException
                    )

                val fallbacks = buildFallbackImageRequests(
                    baseReq = prepared,
                    reqUrl = reqUrl,
                    isSameIptvHost = isSameIptvHost,
                    activeHttpUrl = activeHttpUrl,
                    initialUa = ua
                )

                for (fallbackReq in fallbacks) {
                    val sameEndpointAsInitial =
                        fallbackReq.url.scheme == reqUrl.scheme &&
                            fallbackReq.url.host.equals(reqUrl.host, ignoreCase = true) &&
                            fallbackReq.url.port == reqUrl.port
                    if (initialTransportFailure && sameEndpointAsInitial) {
                        continue
                    }
                    response?.close()
                    response = null
                    val attemptResp = try {
                        chain.proceed(fallbackReq)
                    } catch (e: Throwable) {
                        lastThrowable = e
                        null
                    }
                    if (attemptResp != null) {
                        if (!isInvalidImageResponse(attemptResp)) {
                            return@addInterceptor attemptResp
                        }
                        response = attemptResp
                    }
                }

                if (response != null) {
                    response
                } else {
                    throw (lastThrowable ?: IllegalStateException("Image load failed"))
                }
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
            maxRequests = 32
            maxRequestsPerHost = 16
        }
        OkHttpClient.Builder()
            .dns(ipv4FirstDns)
            .cookieJar(inMemoryCookieJar)
            .dispatcher(dispatcher)
            .connectionPool(ConnectionPool(16, 90, TimeUnit.SECONDS))
            .retryOnConnectionFailure(true)
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .addInterceptor { chain ->
                val original = chain.request()
                val existingUa = original.header("User-Agent")
                val shouldApplyActiveUa = existingUa.isNullOrBlank() ||
                    existingUa == IPTV_USER_AGENT ||
                    existingUa in FALLBACK_USER_AGENTS
                if (shouldApplyActiveUa && existingUa != activeUserAgent) {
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
        Regex("""^/?(w\d+(?:_and_h\d+_[a-z0-9_]+)?|original)/[A-Za-z0-9_/-]+\.(jpg|jpeg|png|webp)(\?.*)?$""", RegexOption.IGNORE_CASE)
    private val BARE_DOMAIN_URL_REGEX =
        Regex("""^[A-Za-z0-9.-]+\.[A-Za-z]{2,}(:\d+)?/.*""")
    private val IMAGE_FILENAME_HASH_REGEX =
        Regex("""#(?=.*\.(?:jpg|jpeg|png|webp)(?:$|\?))""", RegexOption.IGNORE_CASE)

    fun sanitizeImageUrl(raw: String): String {
        var cleaned = raw.trim().replace("\\\"", "\"")
        if (cleaned.startsWith("[") && cleaned.endsWith("]")) {
            cleaned = cleaned.substring(1, cleaned.length - 1).trim()
            if (cleaned.contains(",")) {
                cleaned = cleaned.substringBefore(",").trim()
            }
        }
        cleaned = cleaned.trim('"', '\'', ' ')
        if (cleaned.startsWith("data:image/", ignoreCase = true)) {
            return cleaned
        }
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
            .replace("\\", "/")
            .replace("&amp;", "&")
            .replace("\r", "")
            .replace("\n", "")
            .replace("\t", "")
            .replace(" ", "%20")
            .replace("[", "%5B")
            .replace("]", "%5D")
            .replace("{", "%7B")
            .replace("}", "%7D")
            .replace("|", "%7C")
            .replace("^", "%5E")
        if (IMAGE_FILENAME_HASH_REGEX.containsMatchIn(cleaned)) {
            cleaned = cleaned.replace(IMAGE_FILENAME_HASH_REGEX, "%23")
        }
        // Fix double-scheme typos from panel databases (e.g., "http://https://..." or "http:/...")
        when {
            cleaned.startsWith("http://https://", ignoreCase = true) ->
                cleaned = "https://" + cleaned.substring("http://https://".length)
            cleaned.startsWith("https://http://", ignoreCase = true) ->
                cleaned = "http://" + cleaned.substring("https://http://".length)
            cleaned.startsWith("http://http://", ignoreCase = true) ->
                cleaned = "http://" + cleaned.substring("http://http://".length)
            cleaned.startsWith("https://https://", ignoreCase = true) ->
                cleaned = "https://" + cleaned.substring("https://https://".length)
            cleaned.startsWith("http:/", ignoreCase = true) && !cleaned.startsWith("http://", ignoreCase = true) ->
                cleaned = "http://" + cleaned.substring("http:/".length).trimStart('/')
            cleaned.startsWith("https:/", ignoreCase = true) && !cleaned.startsWith("https://", ignoreCase = true) ->
                cleaned = "https://" + cleaned.substring("https:/".length).trimStart('/')
        }
        if (cleaned.startsWith("//")) {
            cleaned = "https:$cleaned"
        }
        val pathOnlyNoQuery = cleaned.substringBefore('?').substringBefore('#').trimEnd('/').lowercase()
        if (pathOnlyNoQuery.isEmpty() ||
            pathOnlyNoQuery == "http:" ||
            pathOnlyNoQuery == "https:" ||
            pathOnlyNoQuery.endsWith("/null") ||
            pathOnlyNoQuery.endsWith("/none") ||
            pathOnlyNoQuery.endsWith("/false") ||
            pathOnlyNoQuery.endsWith("/undefined") ||
            Regex("""^https?://[^/]+/t/p/(w\d+|w\d+_and_h\d+_[a-z0-9]+|original)$""").matches(pathOnlyNoQuery) ||
            Regex("""^/?t/p/(w\d+|w\d+_and_h\d+_[a-z0-9]+|original)$""").matches(pathOnlyNoQuery)
        ) {
            return ""
        }
        return cleaned
    }

    fun resolvePosterUrl(rawUrl: String, hostUrl: String = activeHostUrl): String {
        val sanitized = sanitizeImageUrl(rawUrl)
        if (sanitized.isBlank()) return ""
        if (sanitized.startsWith("data:image/", ignoreCase = true)) {
            return sanitized
        }
        if (sanitized.startsWith("http://image.tmdb.org/", ignoreCase = true)) {
            return "https://" + sanitized.substring("http://".length)
        }
        if (sanitized.startsWith("http://www.themoviedb.org/t/p/", ignoreCase = true) ||
            sanitized.startsWith("https://www.themoviedb.org/t/p/", ignoreCase = true) ||
            sanitized.startsWith("http://themoviedb.org/t/p/", ignoreCase = true) ||
            sanitized.startsWith("https://themoviedb.org/t/p/", ignoreCase = true)
        ) {
            return "https://image.tmdb.org/t/p/" + sanitized.substringAfter("/t/p/")
        }
        if (sanitized.startsWith("/t/p/", ignoreCase = true) ||
            sanitized.startsWith("t/p/", ignoreCase = true)
        ) {
            return "https://image.tmdb.org/${sanitized.trimStart('/')}"
        }
        if (TMDB_SIZE_PREFIX_REGEX.matches(sanitized)) {
            return "https://image.tmdb.org/t/p/${sanitized.trimStart('/')}"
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

        val activeHttp = baseHost.toHttpUrlOrNull()
        val reqHttp = resolved.toHttpUrlOrNull()
        if (activeHttp != null && reqHttp != null) {
            val activeHost = activeHttp.host
            val reqHost = reqHttp.host
            val isLoopbackOrLegacyHost = reqHost.equals("localhost", ignoreCase = true) ||
                reqHost == "127.0.0.1" ||
                reqHost == "0.0.0.0" ||
                (reqHost.equals(LEGACY_DEFAULT_HOST, ignoreCase = true) && !activeHost.equals(LEGACY_DEFAULT_HOST, ignoreCase = true))
            if (isLoopbackOrLegacyHost) {
                return reqHttp.newBuilder()
                    .scheme(activeHttp.scheme)
                    .host(activeHost)
                    .port(activeHttp.port)
                    .build()
                    .toString()
            }
            if (reqHost.equals(activeHost, ignoreCase = true)) {
                val activePort = activeHttp.port
                val reqPort = reqHttp.port
                val reqHadExplicitPort = Regex("""^https?://[^/]+:\d+""", RegexOption.IGNORE_CASE)
                    .containsMatchIn(resolved)
                val samePortWithWrongHttpsScheme =
                    reqPort == activePort &&
                        reqHttp.scheme.equals("https", ignoreCase = true) &&
                        activeHttp.scheme.equals("http", ignoreCase = true)
                val missingCustomPort = !reqHadExplicitPort && reqPort != activePort
                if (missingCustomPort || samePortWithWrongHttpsScheme) {
                    return reqHttp.newBuilder()
                        .scheme(activeHttp.scheme)
                        .port(activePort)
                        .build()
                        .toString()
                }
            }
            return reqHttp.toString()
        }

        val activeUri = runCatching { URI(baseHost) }.getOrNull() ?: return resolved
        val reqUri = runCatching { URI(resolved) }.getOrNull() ?: return resolved
        val activeHost = activeUri.host ?: return resolved
        val reqHost = reqUri.host ?: return resolved

        // Fallback URI rewrite if OkHttp rejected unusual syntax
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
