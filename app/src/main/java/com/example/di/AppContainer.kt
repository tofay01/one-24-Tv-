package com.example.di

import android.content.Context
import android.os.Looper
import android.os.SystemClock
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy
import androidx.media3.exoplayer.upstream.LoadErrorHandlingPolicy
import androidx.media3.extractor.DefaultExtractorsFactory
import androidx.media3.extractor.ts.DefaultTsPayloadReaderFactory
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.data.local.AppDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.remote.DeviceIdentityManager
import com.example.data.remote.NetworkModule
import com.example.data.repository.FirestoreDeviceBindingRepository
import com.example.data.repository.IptvRepository
import com.example.update.AppUpdateManager

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database: AppDatabase by lazy { AppDatabase.getInstance(appContext) }
    private val preferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(appContext)
    }

    val deviceIdentityManager: DeviceIdentityManager by lazy {
        DeviceIdentityManager(appContext)
    }

    val deviceBindingRepository: FirestoreDeviceBindingRepository by lazy {
        if (com.google.firebase.FirebaseApp.getApps(appContext).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(appContext)
        }
        FirestoreDeviceBindingRepository(
            context = appContext,
            deviceIdentity = deviceIdentityManager
        )
    }

    val deviceBindingRepositoryOrNull: FirestoreDeviceBindingRepository? by lazy {
        runCatching { deviceBindingRepository }.getOrNull()
    }

    @Volatile
    private var sharedLivePlayer: ExoPlayer? = null

    @Volatile
    private var sharedLiveLooper: Looper? = null

    @Volatile
    private var lastParkedElapsedMs: Long = 0L

    val iptvRepository: IptvRepository by lazy {
        IptvRepository(
            api = NetworkModule.xtreamApiService,
            dao = database.iptvDao(),
            prefs = preferencesRepository,
            deviceLockManager = deviceBindingRepositoryOrNull
        )
    }

    val appUpdateManager: AppUpdateManager by lazy {
        AppUpdateManager()
    }

    val imageLoader: ImageLoader by lazy {
        ImageLoader.Builder(appContext)
            .okHttpClient(NetworkModule.imageOkHttpClient)
            .memoryCache {
                MemoryCache.Builder(appContext)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(appContext.cacheDir.resolve("poster_image_cache"))
                    .maxSizeBytes(150L * 1024L * 1024L)
                    .build()
            }
            .respectCacheHeaders(false)
            .build()
    }

    @OptIn(UnstableApi::class)
    fun acquireLivePlayer(context: Context): ExoPlayer {
        val currentLooper = Looper.myLooper() ?: Looper.getMainLooper()
        val nowElapsed = SystemClock.elapsedRealtime()
        synchronized(this) {
            val existing = sharedLivePlayer
            val parkedTooLong = lastParkedElapsedMs > 0L && (nowElapsed - lastParkedElapsedMs) > 120_000L
            val hasError = existing?.playerError != null
            if (existing != null && sharedLiveLooper == currentLooper && !parkedTooLong && !hasError) {
                lastParkedElapsedMs = 0L
                return existing
            }
            runCatching { existing?.release() }
            lastParkedElapsedMs = 0L
            val targetApp = context.applicationContext
            val dataSourceFactory = OkHttpDataSource.Factory(NetworkModule.streamingOkHttpClient)
                .setUserAgent(NetworkModule.activeUserAgent)
            val extractorsFactory = DefaultExtractorsFactory()
                .setTsExtractorFlags(DefaultTsPayloadReaderFactory.FLAG_ALLOW_NON_IDR_KEYFRAMES)
                .setTsExtractorTimestampSearchBytes(32 * 1024)
            val loadErrorHandlingPolicy = object : DefaultLoadErrorHandlingPolicy(6) {
                override fun getRetryDelayMsFor(loadErrorInfo: LoadErrorHandlingPolicy.LoadErrorInfo): Long {
                    val delayMs = super.getRetryDelayMsFor(loadErrorInfo)
                    return if (delayMs == C.TIME_UNSET) C.TIME_UNSET else delayMs.coerceAtMost(2_500L)
                }
            }
            val mediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory, extractorsFactory)
                .setLoadErrorHandlingPolicy(loadErrorHandlingPolicy)
                .setLiveTargetOffsetMs(8_000L)
            val renderersFactory = DefaultRenderersFactory(targetApp)
                .forceEnableMediaCodecAsynchronousQueueing()
                .setEnableDecoderFallback(true)
                .setAllowedVideoJoiningTimeMs(0L)
            val trackSelector = DefaultTrackSelector(targetApp).apply {
                parameters = buildUponParameters()
                    .setAllowVideoMixedMimeTypeAdaptiveness(true)
                    .setAllowAudioMixedMimeTypeAdaptiveness(true)
                    .setAllowVideoNonSeamlessAdaptiveness(true)
                    .setExceedRendererCapabilitiesIfNecessary(true)
                    .build()
            }
            val loadControl = DefaultLoadControl.Builder()
                .setBufferDurationsMs(10_000, 30_000, 250, 1_500)
                .setBackBuffer(0, false)
                .setPrioritizeTimeOverSizeThresholds(true)
                .build()
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                .build()
            val created = ExoPlayer.Builder(targetApp, renderersFactory)
                .setMediaSourceFactory(mediaSourceFactory)
                .setTrackSelector(trackSelector)
                .setLoadControl(loadControl)
                .build()
                .apply {
                    setAudioAttributes(audioAttributes, true)
                    setHandleAudioBecomingNoisy(true)
                    setWakeMode(C.WAKE_MODE_NETWORK)
                    setVideoScalingMode(C.VIDEO_SCALING_MODE_SCALE_TO_FIT)
                }
            sharedLivePlayer = created
            sharedLiveLooper = currentLooper
            return created
        }
    }

    fun warmUpStorageAndDns(hostUrl: String = NetworkModule.DEFAULT_HOST_URL) {
        runCatching { database.openHelper.readableDatabase }
        NetworkModule.prewarmHostDns(hostUrl)
        val savedHost = iptvRepository.latestSettings?.credentials?.hostUrl
        if (!savedHost.isNullOrBlank() && savedHost != hostUrl) {
            NetworkModule.prewarmHostDns(savedHost)
        }
    }

    fun prewarmLivePlayerIfIdle(context: Context) {
        if (Looper.myLooper() != Looper.getMainLooper()) return
        val needsPrewarm = synchronized(this) {
            val existing = sharedLivePlayer
            existing == null || existing.playerError != null
        }
        if (needsPrewarm) {
            val player = acquireLivePlayer(context)
            parkLivePlayer(player)
        }
    }

    fun parkLivePlayer(player: ExoPlayer) {
        synchronized(this) {
            if (sharedLivePlayer === player) {
                runCatching {
                    player.playWhenReady = false
                    player.stop()
                    player.clearMediaItems()
                    player.clearVideoSurface()
                }
                lastParkedElapsedMs = SystemClock.elapsedRealtime()
            }
        }
    }

    fun releaseLivePlayer() {
        synchronized(this) {
            runCatching { sharedLivePlayer?.release() }
            sharedLivePlayer = null
            sharedLiveLooper = null
            lastParkedElapsedMs = 0L
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: AppContainer? = null

        fun get(context: Context): AppContainer {
            val appCtx = context.applicationContext
            val current = INSTANCE
            if (current != null && current.appContext === appCtx) {
                return current
            }
            return synchronized(this) {
                val checked = INSTANCE
                if (checked != null && checked.appContext === appCtx) {
                    checked
                } else {
                    checked?.releaseLivePlayer()
                    AppContainer(appCtx).also { INSTANCE = it }
                }
            }
        }
    }
}
