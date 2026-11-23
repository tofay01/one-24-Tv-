package com.example.data.remote

import okhttp3.ConnectionPool
import okhttp3.Dispatcher
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

object NetworkModule {
    const val DEFAULT_HOST_URL = "http://20272028.com:2095"
    const val IPTV_USER_AGENT = "ONE24TV/2.0 (Android; Media3)"

    val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val dispatcher = Dispatcher().apply {
            maxRequests = 64
            maxRequestsPerHost = 12
        }
        OkHttpClient.Builder()
            .dispatcher(dispatcher)
            .connectionPool(ConnectionPool(10, 5, TimeUnit.MINUTES))
            .retryOnConnectionFailure(true)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("User-Agent", IPTV_USER_AGENT)
                    .header("Accept", "application/json, */*")
                    .build()
                chain.proceed(req)
            }
            .addInterceptor(logging)
            .build()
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
        // Remove accidental trailing player_api.php or query string if pasted
        val qIdx = cleaned.indexOf('?')
        if (qIdx != -1) {
            cleaned = cleaned.substring(0, qIdx)
        }
        cleaned = cleaned.trimEnd('/')
        if (cleaned.endsWith("/player_api.php", ignoreCase = true)) {
            cleaned = cleaned.removeSuffix("/player_api.php").removeSuffix("/PLAYER_API.PHP")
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
