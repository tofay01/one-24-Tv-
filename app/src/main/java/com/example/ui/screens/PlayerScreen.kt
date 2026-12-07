package com.example.ui.screens

import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ViewSidebar
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Forward30
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay30
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.first
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.source.LoadEventInfo
import androidx.media3.exoplayer.source.MediaLoadData
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.remote.NetworkModule
import com.example.di.AppContainer
import com.example.domain.model.CategoryItem
import com.example.domain.model.ChannelItem
import com.example.domain.model.EpgProgram
import com.example.domain.model.EpisodeItem
import com.example.domain.model.MediaContentType
import com.example.ui.components.FormatUtils
import com.example.ui.components.findActivity
import com.example.ui.components.onDpadConfirmKeyDown
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ActiveMediaItem
import com.example.ui.viewmodel.LIVE_PKG_ALL
import com.example.ui.viewmodel.LIVE_PKG_FAVORITE
import kotlinx.coroutines.delay

enum class LiveOverlayMode {
    HIDDEN,
    CHANNELS_ONLY,
    PACKAGES_AND_CHANNELS
}

private val LiveOrangeHighlight = Color(0xFFC4923B)
private val LiveFocusRim = Color(0xFFFFF0B8)
private val LiveGlassTop = Color(0xDF19120A)
private val LiveGlassMid = Color(0xEB291D10)
private val LiveGlassBottom = Color(0xDF130D07)
private val LiveGoldBorderBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xFF9C783B),
        Color(0xFFEAC87C),
        Color(0xFF725529),
        Color(0xFFDAB162),
        Color(0xFF8E6D35)
    )
)
private val LiveGlassFillBrush = Brush.verticalGradient(
    colors = listOf(LiveGlassTop, LiveGlassMid, LiveGlassBottom)
)
private val LivePackageSelectedFill = Brush.horizontalGradient(
    colors = listOf(Color(0xFF3E290E), Color(0xFF83591F), Color(0xFF5D3E16), Color(0xFF2D1C09))
)
private val LivePackageFocusedFill = Brush.horizontalGradient(
    colors = listOf(Color(0xFF513714), Color(0xFFA67329), Color(0xFF7A531C), Color(0xFF3F290E))
)
private val LivePackageSelectedBorder = Brush.horizontalGradient(
    colors = listOf(Color(0xFFF6DA93), Color(0xFFA57B36), Color(0xFFFCE29F))
)
private val LiveChannelFocusedFill = Brush.horizontalGradient(
    colors = listOf(Color(0xFFB18235), Color(0xFFF7DC8F), Color(0xFFE0B45B), Color(0xFF966B25))
)
private val LiveChannelFocusedBorder = Brush.horizontalGradient(
    colors = listOf(Color(0xFFFFF5CC), Color(0xFFD6A850), Color(0xFFFFECA8))
)
private val LiveChannelCurrentFill = Brush.horizontalGradient(
    colors = listOf(Color(0xFF473112), Color(0xFF845C20), Color(0xFF3E2A0F))
)
private val LiveGoldTextMuted = Color(0xFFD5C8AE)
private val LiveIvoryText = Color(0xFFF4EFE4)
private val LiveGoldIconTint = Color(0xFFE5C47D)
private val LiveRowDividerColor = Color(0x22E5C47D)

private fun buildPackagesCurvedPath(
    width: Float,
    height: Float,
    leftRadiusPx: Float,
    curveDepthPx: Float
): Path {
    val r = leftRadiusPx.coerceAtMost(minOf(width * 0.32f, height * 0.14f))
    val curve = curveDepthPx.coerceAtMost(width * 0.18f)
    val rightEdgeX = (width - curve).coerceAtLeast(r + 6f)
    return Path().apply {
        moveTo(r, 0f)
        lineTo(rightEdgeX, 0f)
        cubicTo(
            rightEdgeX + curve * 0.85f, height * 0.16f,
            width, height * 0.34f,
            width, height * 0.50f
        )
        cubicTo(
            width, height * 0.66f,
            rightEdgeX + curve * 0.85f, height * 0.84f,
            rightEdgeX, height
        )
        lineTo(r, height)
        quadraticTo(0f, height, 0f, height - r)
        lineTo(0f, r)
        quadraticTo(0f, 0f, r, 0f)
        close()
    }
}

private fun buildChannelsInterlockingPath(
    width: Float,
    height: Float,
    rightRadiusPx: Float,
    curveDepthPx: Float
): Path {
    val r = rightRadiusPx.coerceAtMost(minOf(width * 0.30f, height * 0.14f))
    val curve = curveDepthPx.coerceAtMost(width * 0.16f)
    return Path().apply {
        moveTo(0f, 0f)
        lineTo((width - r).coerceAtLeast(curve + 8f), 0f)
        quadraticTo(width, 0f, width, r)
        lineTo(width, (height - r).coerceAtLeast(r))
        quadraticTo(width, height, (width - r).coerceAtLeast(curve + 8f), height)
        lineTo(0f, height)
        cubicTo(
            curve * 0.85f, height * 0.84f,
            curve, height * 0.66f,
            curve, height * 0.50f
        )
        cubicTo(
            curve, height * 0.34f,
            curve * 0.85f, height * 0.16f,
            0f, 0f
        )
        close()
    }
}

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    activeMedia: ActiveMediaItem,
    epgPrograms: List<EpgProgram>,
    liveChannels: List<ChannelItem>,
    liveCategories: List<CategoryItem> = emptyList(),
    hiddenPackageIds: Set<String> = emptySet(),
    selectedPackageId: String = LIVE_PKG_ALL,
    liveSearchQuery: String = "",
    initialShowChannels: Boolean = false,
    resumePromptPositionMs: Long?,
    nextEpisode: EpisodeItem?,
    playbackReloadNonce: Int = 0,
    onBack: () -> Unit,
    onSwitchChannel: (ChannelItem) -> Unit,
    onSelectPackage: (String) -> Unit = {},
    onLiveSearchChange: (String) -> Unit = {},
    onPlayNextEpisode: () -> Unit,
    onDismissResumePrompt: () -> Unit,
    onSaveProgress: (Long, Long) -> Unit,
    onRecoverSession: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isLive = activeMedia.contentType == MediaContentType.LIVE

    val exoPlayer = remember(context, isLive) {
        if (isLive) {
            AppContainer.get(context).acquireLivePlayer(context)
        } else {
            val dataSourceFactory = OkHttpDataSource.Factory(NetworkModule.streamingOkHttpClient)
                .setUserAgent(NetworkModule.activeUserAgent)
            val mediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory)
            val renderersFactory = DefaultRenderersFactory(context)
                .forceEnableMediaCodecAsynchronousQueueing()
                .setEnableDecoderFallback(true)
            val trackSelector = DefaultTrackSelector(context)
            val loadControl = DefaultLoadControl.Builder()
                .setBufferDurationsMs(12_000, 30_000, 250, 800)
                .setPrioritizeTimeOverSizeThresholds(true)
                .build()
            ExoPlayer.Builder(context, renderersFactory)
                .setMediaSourceFactory(mediaSourceFactory)
                .setTrackSelector(trackSelector)
                .setLoadControl(loadControl)
                .build()
                .apply {
                    playWhenReady = true
                }
        }
    }

    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(false) }
    var showCenterSpinner by remember(activeMedia.streamId, isLive) { mutableStateOf(false) }
    var playbackError by remember { mutableStateOf<String?>(null) }
    var triedFallback by remember(activeMedia.streamId, activeMedia.primaryUrl) { mutableStateOf(false) }
    var currentUrl by remember(activeMedia.streamId, activeMedia.primaryUrl) {
        mutableStateOf(activeMedia.primaryUrl)
    }
    var recoveryTriggeredForMedia by remember(activeMedia.streamId) { mutableStateOf(false) }
    var localRetryNonce by remember(activeMedia.streamId) { mutableIntStateOf(0) }
    var liveReconnectAttempt by remember(activeMedia.streamId) { mutableIntStateOf(0) }
    var liveReconnectSignal by remember(activeMedia.streamId) { mutableIntStateOf(0) }
    var pendingReconnectDelayMs by remember(activeMedia.streamId) { mutableLongStateOf(0L) }
    var reconnectScheduled by remember(activeMedia.streamId) { mutableStateOf(false) }
    var hadPlayedSuccessfully by remember(activeMedia.streamId) { mutableStateOf(false) }
    var lastLiveActivityAtMs by remember(activeMedia.streamId) { mutableLongStateOf(0L) }
    var observedLiveActivity by remember(activeMedia.streamId) { mutableStateOf(false) }
    var lastLiveErrorMessage by remember(activeMedia.streamId) { mutableStateOf<String?>(null) }
    val currentActiveMedia by rememberUpdatedState(activeMedia)
    val currentOnRecoverSession by rememberUpdatedState(onRecoverSession)

    var currentPositionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubPositionMs by remember { mutableLongStateOf(0L) }

    var controlsVisible by remember(activeMedia.streamId, isLive) { mutableStateOf(false) }
    var liveOverlayMode by remember(isLive, initialShowChannels) {
        mutableStateOf(
            if (isLive && initialShowChannels) LiveOverlayMode.CHANNELS_ONLY
            else LiveOverlayMode.HIDDEN
        )
    }
    var showLiveSearchBar by remember { mutableStateOf(false) }
    var suppressNextConfirmKeyUp by remember { mutableStateOf(false) }
    var zapBannerVisible by remember { mutableStateOf(false) }
    var zapBannerSeq by remember { mutableIntStateOf(0) }
    var hasLoadedFirstStream by remember { mutableStateOf(false) }
    var pendingZapDebounce by remember { mutableStateOf(false) }
    var lastZapUptimeMs by remember { mutableLongStateOf(0L) }
    var stoppedByLifecycle by remember { mutableStateOf(false) }

    val stopCurrentStreamImmediately: () -> Unit = {
        if (exoPlayer.playWhenReady || exoPlayer.mediaItemCount > 0 || exoPlayer.isPlaying) {
            exoPlayer.playWhenReady = false
            exoPlayer.stop()
            exoPlayer.clearMediaItems()
        }
    }

    val scheduleLiveReconnect: (Long) -> Unit = { delayMs ->
        if (isLive &&
            !stoppedByLifecycle &&
            playbackError == null &&
            currentUrl.isNotBlank() &&
            !reconnectScheduled
        ) {
            reconnectScheduled = true
            pendingReconnectDelayMs = delayMs
            liveReconnectSignal++
        }
    }

    var resizeMode by remember { mutableIntStateOf(AspectRatioFrameLayout.RESIZE_MODE_FIT) }
    var showTracksDialog by remember { mutableStateOf(false) }
    var showEpgDialog by remember { mutableStateOf(false) }
    var channelsFocusActive by remember(isLive, liveOverlayMode) { mutableStateOf(false) }
    var rightDockOrMenuFocusActive by remember(isLive, liveOverlayMode) { mutableStateOf(false) }
    var channelStepFocusNonce by remember { mutableIntStateOf(0) }
    var channelStepTargetIdx by remember { mutableIntStateOf(0) }

    val rootFocusRequester = remember { FocusRequester() }
    val rightDockFocusRequester = remember { FocusRequester() }
    val vodPlayPauseFocusRequester = remember { FocusRequester() }
    val errorRetryFocusRequester = remember { FocusRequester() }

    BackHandler(enabled = isLive && liveOverlayMode != LiveOverlayMode.HIDDEN) {
        liveOverlayMode = when (liveOverlayMode) {
            LiveOverlayMode.PACKAGES_AND_CHANNELS -> LiveOverlayMode.CHANNELS_ONLY
            LiveOverlayMode.CHANNELS_ONLY -> LiveOverlayMode.HIDDEN
            LiveOverlayMode.HIDDEN -> LiveOverlayMode.HIDDEN
        }
    }

    BackHandler(enabled = !isLive && controlsVisible) {
        controlsVisible = false
    }

    LaunchedEffect(isLive, liveOverlayMode, controlsVisible, playbackError) {
        if (playbackError != null) {
            androidx.compose.runtime.withFrameNanos { }
            runCatching { errorRetryFocusRequester.requestFocus() }
        } else if (isLive && liveOverlayMode == LiveOverlayMode.HIDDEN) {
            runCatching { rootFocusRequester.requestFocus() }
        } else if (!isLive && !controlsVisible) {
            runCatching { rootFocusRequester.requestFocus() }
        } else if (!isLive && controlsVisible) {
            androidx.compose.runtime.withFrameNanos { }
            runCatching { vodPlayPauseFocusRequester.requestFocus() }
        }
    }

    LaunchedEffect(zapBannerSeq) {
        if (zapBannerSeq > 0) {
            zapBannerVisible = true
            delay(2500L)
            zapBannerVisible = false
        }
    }

    // Keep Live TV zaps completely free of the annoying center spinner;
    // only show it for VOD/Series if buffering genuinely stalls beyond 900ms.
    LaunchedEffect(isLive, isBuffering, playbackError, activeMedia.streamId) {
        showCenterSpinner = false
        if (!isLive && isBuffering && playbackError == null) {
            delay(900L)
            if (isBuffering && playbackError == null && !exoPlayer.isPlaying) {
                showCenterSpinner = true
            }
        }
    }

    // Load active media URL into ExoPlayer at 0ms on initial open, single zaps & list clicks;
    // preserve decoders by calling setMediaItem directly without stop()/clearMediaItems() on zaps.
    LaunchedEffect(activeMedia.streamId, currentUrl, isLive, playbackReloadNonce, localRetryNonce) {
        if (currentUrl.isNotBlank()) {
            val hadError = playbackError != null
            playbackError = null
            isBuffering = true
            reconnectScheduled = false
            observedLiveActivity = false
            lastLiveActivityAtMs = 0L
            if (playbackReloadNonce > 0 || localRetryNonce > 0 || hadError) {
                stopCurrentStreamImmediately()
            } else if (isLive && pendingZapDebounce) {
                delay(40L)
            }
            pendingZapDebounce = false
            hasLoadedFirstStream = true
            exoPlayer.setMediaItem(buildPlaybackMediaItem(currentUrl, isLive), /* resetPosition = */ true)
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        }
    }

    // Multi-tier automatic Live TV continuity recovery ladder:
    // handles server EOF (STATE_ENDED), socket drops, edge token expirations, and silent freezes.
    LaunchedEffect(activeMedia.streamId, liveReconnectSignal, isLive) {
        if (!isLive || liveReconnectSignal == 0 || stoppedByLifecycle) return@LaunchedEffect
        val delayMs = pendingReconnectDelayMs
        if (delayMs > 0L) {
            delay(delayMs)
        }
        reconnectScheduled = false
        if (stoppedByLifecycle || currentUrl.isBlank()) return@LaunchedEffect

        val nextAttempt = liveReconnectAttempt + 1
        liveReconnectAttempt = nextAttempt
        isBuffering = true
        playbackError = null
        NetworkModule.evictStaleStreamingConnections()
        if (nextAttempt >= 2) {
            NetworkModule.clearDnsCache()
        }

        val fb = currentActiveMedia.fallbackUrl
        val primary = currentActiveMedia.primaryUrl
        if (!hadPlayedSuccessfully) {
            when (nextAttempt) {
                1 -> {
                    if (!triedFallback && fb.isNotBlank() && fb != currentUrl) {
                        triedFallback = true
                        currentUrl = fb
                    } else {
                        localRetryNonce++
                    }
                }
                2 -> {
                    recoveryTriggeredForMedia = true
                    currentOnRecoverSession()
                }
                3 -> {
                    if (primary.isNotBlank() && primary != currentUrl) {
                        triedFallback = false
                        currentUrl = primary
                    } else {
                        localRetryNonce++
                    }
                }
                4 -> {
                    if (fb.isNotBlank() && fb != currentUrl) {
                        triedFallback = true
                        currentUrl = fb
                    } else {
                        localRetryNonce++
                    }
                }
                else -> {
                    isBuffering = false
                    playbackError = lastLiveErrorMessage ?: "Playback failed"
                }
            }
        } else {
            when (nextAttempt) {
                // First recover the already-working URL on a fresh TCP socket (e.g. after server EOF / edge token TTL)
                1 -> localRetryNonce++
                // Second try alternate container format (.m3u8 <-> .ts)
                2 -> {
                    if (!triedFallback && fb.isNotBlank() && fb != currentUrl) {
                        triedFallback = true
                        currentUrl = fb
                    } else {
                        localRetryNonce++
                    }
                }
                // Third verify panel auth / redirected host and clear stale cookies
                3 -> {
                    recoveryTriggeredForMedia = true
                    currentOnRecoverSession()
                }
                // Fourth final retry back on primary URL
                4 -> {
                    if (primary.isNotBlank() && primary != currentUrl) {
                        triedFallback = false
                        currentUrl = primary
                    } else {
                        localRetryNonce++
                    }
                }
                else -> {
                    isBuffering = false
                    playbackError = lastLiveErrorMessage ?: "Playback failed"
                }
            }
        }
    }

    // Watchdog: fail over quickly if stream stalls silently in buffering.
    LaunchedEffect(activeMedia.streamId, currentUrl, isBuffering, playbackError, playbackReloadNonce, localRetryNonce, isLive) {
        if (!isBuffering || playbackError != null || currentUrl.isBlank()) return@LaunchedEffect
        val waitMs = when {
            !isLive -> 6_000L
            !hadPlayedSuccessfully -> 2_500L
            else -> 4_500L
        }
        delay(waitMs)
        if (isBuffering && playbackError == null && !exoPlayer.isPlaying && exoPlayer.playbackState != Player.STATE_READY) {
            if (isLive) {
                val backoffMs = if (liveReconnectAttempt == 0) 0L else 600L
                scheduleLiveReconnect(backoffMs)
            } else {
                val fb = currentActiveMedia.fallbackUrl
                if (!triedFallback && fb.isNotBlank() && fb != currentUrl) {
                    triedFallback = true
                    currentUrl = fb
                } else if (!recoveryTriggeredForMedia) {
                    recoveryTriggeredForMedia = true
                    currentOnRecoverSession()
                }
            }
        }
    }

    // Player listener & network/render activity tracker
    DisposableEffect(exoPlayer, isLive) {
        val listener = object : Player.Listener {
            override fun onRenderedFirstFrame() {
                hadPlayedSuccessfully = true
                isBuffering = false
                playbackError = null
                reconnectScheduled = false
                observedLiveActivity = true
                lastLiveActivityAtMs = SystemClock.elapsedRealtime()
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (playing) {
                    hadPlayedSuccessfully = true
                    isBuffering = false
                    playbackError = null
                    reconnectScheduled = false
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_READY -> {
                        isBuffering = false
                        playbackError = null
                    }
                    Player.STATE_ENDED -> {
                        if (isLive && currentUrl.isNotBlank() && playbackError == null) {
                            // Live streams must never terminate silently on server EOF / chunk boundary; reconnect immediately.
                            isBuffering = true
                            scheduleLiveReconnect(250L)
                        } else {
                            isBuffering = false
                            playbackError = null
                        }
                    }
                    Player.STATE_BUFFERING -> {
                        isBuffering = !exoPlayer.isPlaying
                    }
                    else -> isBuffering = false
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                if (isLive && error.errorCode == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW) {
                    playbackError = null
                    isBuffering = true
                    exoPlayer.seekToDefaultPosition()
                    exoPlayer.prepare()
                    exoPlayer.playWhenReady = true
                    return
                }
                if (isLive) {
                    lastLiveErrorMessage = error.localizedMessage ?: "Playback failed"
                    if (liveReconnectAttempt < 4) {
                        val backoffMs = when (liveReconnectAttempt) {
                            0 -> 250L
                            1 -> 800L
                            2 -> 1_500L
                            else -> 2_200L
                        }
                        pendingZapDebounce = false
                        isBuffering = true
                        playbackError = null
                        scheduleLiveReconnect(backoffMs)
                        return
                    }
                    isBuffering = false
                    playbackError = lastLiveErrorMessage ?: "Playback failed"
                    return
                }
                val fb = currentActiveMedia.fallbackUrl
                if (!triedFallback && fb.isNotBlank() && fb != currentUrl) {
                    pendingZapDebounce = false
                    triedFallback = true
                    currentUrl = fb
                    return
                }
                if (!recoveryTriggeredForMedia) {
                    recoveryTriggeredForMedia = true
                    isBuffering = true
                    playbackError = null
                    currentOnRecoverSession()
                    return
                }
                isBuffering = false
                playbackError = error.localizedMessage ?: "Playback failed"
            }
        }
        val analyticsListener = object : AnalyticsListener {
            override fun onBandwidthEstimate(
                eventTime: AnalyticsListener.EventTime,
                totalLoadTimeMs: Int,
                totalBytesLoaded: Long,
                bitrateEstimate: Long
            ) {
                if (isLive && totalBytesLoaded > 0L) {
                    observedLiveActivity = true
                    lastLiveActivityAtMs = SystemClock.elapsedRealtime()
                }
            }

            override fun onLoadCompleted(
                eventTime: AnalyticsListener.EventTime,
                loadEventInfo: LoadEventInfo,
                mediaLoadData: MediaLoadData
            ) {
                if (isLive) {
                    observedLiveActivity = true
                    lastLiveActivityAtMs = SystemClock.elapsedRealtime()
                }
            }

            override fun onAudioPositionAdvancing(
                eventTime: AnalyticsListener.EventTime,
                playoutStartSystemTimeMs: Long
            ) {
                if (isLive) {
                    observedLiveActivity = true
                    lastLiveActivityAtMs = SystemClock.elapsedRealtime()
                }
            }

            override fun onRenderedFirstFrame(
                eventTime: AnalyticsListener.EventTime,
                output: Any,
                renderTimeMs: Long
            ) {
                if (isLive) {
                    observedLiveActivity = true
                    lastLiveActivityAtMs = SystemClock.elapsedRealtime()
                }
            }
        }
        exoPlayer.addListener(listener)
        exoPlayer.addAnalyticsListener(analyticsListener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.removeAnalyticsListener(analyticsListener)
        }
    }

    // Lifecycle management & warm Live player recycling / VOD player release
    DisposableEffect(lifecycleOwner, exoPlayer, isLive) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    stoppedByLifecycle = true
                    if (isLive) {
                        stopCurrentStreamImmediately()
                    } else {
                        onSaveProgress(exoPlayer.currentPosition, exoPlayer.duration)
                        exoPlayer.pause()
                    }
                }
                Lifecycle.Event.ON_START -> {
                    if (stoppedByLifecycle) {
                        stoppedByLifecycle = false
                        liveReconnectAttempt = 0
                        reconnectScheduled = false
                        observedLiveActivity = false
                        lastLiveActivityAtMs = 0L
                        NetworkModule.evictIdleAndStaleConnections()
                        if (isLive && currentUrl.isNotBlank()) {
                            playbackError = null
                            isBuffering = true
                            exoPlayer.setMediaItem(buildPlaybackMediaItem(currentUrl, true), true)
                            exoPlayer.prepare()
                            exoPlayer.playWhenReady = true
                        }
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            if (isLive) {
                AppContainer.get(context).parkLivePlayer(exoPlayer)
            } else {
                onSaveProgress(exoPlayer.currentPosition, exoPlayer.duration)
                exoPlayer.release()
            }
            context.findActivity()?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    // Live TV continuous health monitor: resets recovery budget after 10s of steady play
    // and rescues silent half-open TCP stalls where no bytes/audio/frames flow for 15s.
    LaunchedEffect(exoPlayer, activeMedia.streamId, isLive) {
        if (!isLive) return@LaunchedEffect
        var healthyMs = 0L
        while (true) {
            delay(2_000L)
            if (!stoppedByLifecycle && playbackError == null && exoPlayer.isPlaying && exoPlayer.playbackState == Player.STATE_READY) {
                healthyMs += 2_000L
                if (healthyMs >= 10_000L) {
                    liveReconnectAttempt = 0
                    recoveryTriggeredForMedia = false
                    lastLiveErrorMessage = null
                    if (currentUrl == currentActiveMedia.primaryUrl) {
                        triedFallback = false
                    }
                }
                if (observedLiveActivity && lastLiveActivityAtMs > 0L) {
                    val idleElapsed = SystemClock.elapsedRealtime() - lastLiveActivityAtMs
                    if (idleElapsed >= 15_000L) {
                        observedLiveActivity = false
                        healthyMs = 0L
                        scheduleLiveReconnect(200L)
                    }
                }
            } else {
                healthyMs = 0L
            }
        }
    }

    // Poll playback position & periodically save watch progress for VOD/Series only
    LaunchedEffect(exoPlayer, activeMedia.streamId, isLive) {
        if (isLive) return@LaunchedEffect
        var tick = 0
        while (true) {
            if (!isScrubbing) {
                currentPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                durationMs = exoPlayer.duration.coerceAtLeast(0L)
            }
            tick++
            if (tick % 10 == 0 && exoPlayer.isPlaying) {
                onSaveProgress(exoPlayer.currentPosition, exoPlayer.duration)
            }
            delay(1000L)
        }
    }

    // Auto-hide VOD/Series controls after 2.5s when revealed
    LaunchedEffect(controlsVisible, isPlaying, isLive, showTracksDialog, showEpgDialog) {
        if (!isLive && controlsVisible && isPlaying && !showTracksDialog && !showEpgDialog) {
            delay(2500L)
            controlsVisible = false
        }
    }

    if (resumePromptPositionMs != null && !isLive) {
        ResumePlaybackDialog(
            positionMs = resumePromptPositionMs,
            onResume = {
                exoPlayer.seekTo(resumePromptPositionMs)
                onDismissResumePrompt()
            },
            onRestart = {
                exoPlayer.seekTo(0L)
                onDismissResumePrompt()
            }
        )
    }

    if (showTracksDialog) {
        TrackSelectorDialog(
            player = exoPlayer,
            onDismiss = { showTracksDialog = false }
        )
    }

    if (showEpgDialog) {
        EpgScheduleDialog(
            channelName = activeMedia.title,
            programs = epgPrograms,
            onDismiss = { showEpgDialog = false }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onPreviewKeyEvent { keyEvent ->
                val isConfirmKey = keyEvent.key == Key.DirectionCenter ||
                    keyEvent.key == Key.Enter ||
                    keyEvent.key == Key.NumPadEnter

                if (keyEvent.type == KeyEventType.KeyUp) {
                    if (suppressNextConfirmKeyUp && isConfirmKey) {
                        suppressNextConfirmKeyUp = false
                        return@onPreviewKeyEvent true
                    }
                    return@onPreviewKeyEvent false
                }
                if (keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false

                if (!isLive) {
                    if (keyEvent.key == Key.MediaPlayPause) {
                        if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                        return@onPreviewKeyEvent true
                    } else if (keyEvent.key == Key.MediaPlay) {
                        exoPlayer.play()
                        return@onPreviewKeyEvent true
                    } else if (keyEvent.key == Key.MediaPause) {
                        exoPlayer.pause()
                        return@onPreviewKeyEvent true
                    }
                    if (playbackError != null) {
                        return@onPreviewKeyEvent false
                    }
                    if (!controlsVisible) {
                        val reveals = isConfirmKey ||
                            keyEvent.key == Key.DirectionUp ||
                            keyEvent.key == Key.DirectionDown ||
                            keyEvent.key == Key.DirectionLeft ||
                            keyEvent.key == Key.DirectionRight
                        if (reveals) {
                            if (isConfirmKey) suppressNextConfirmKeyUp = true
                            controlsVisible = true
                            true
                        } else {
                            false
                        }
                    } else {
                        if (isConfirmKey) {
                            if (keyEvent.nativeKeyEvent.repeatCount == 0) {
                                suppressNextConfirmKeyUp = false
                            } else if (suppressNextConfirmKeyUp) {
                                return@onPreviewKeyEvent true
                            }
                        }
                        if (keyEvent.key == Key.Escape) {
                            controlsVisible = false
                            true
                        } else {
                            false
                        }
                    }
                } else {
                    when (liveOverlayMode) {
                        LiveOverlayMode.HIDDEN -> when (keyEvent.key) {
                            Key.DirectionCenter, Key.Enter, Key.NumPadEnter -> {
                                if (playbackError != null) {
                                    false
                                } else {
                                    suppressNextConfirmKeyUp = true
                                    zapBannerVisible = false
                                    liveOverlayMode = LiveOverlayMode.CHANNELS_ONLY
                                    true
                                }
                            }
                            Key.DirectionDown, Key.ChannelDown, Key.PageDown -> {
                                if (liveChannels.isNotEmpty()) {
                                    val curIdx = liveChannels.indexOfFirst { it.id == activeMedia.streamId }
                                    val nextIdx = if (curIdx < 0) 0 else (curIdx + 1) % liveChannels.size
                                    val nowMs = android.os.SystemClock.uptimeMillis()
                                    val rapidZap = keyEvent.nativeKeyEvent.repeatCount > 0 ||
                                        (nowMs - lastZapUptimeMs) < 100L
                                    lastZapUptimeMs = nowMs
                                    pendingZapDebounce = rapidZap
                                    onSwitchChannel(liveChannels[nextIdx])
                                    zapBannerSeq++
                                }
                                true
                            }
                            Key.DirectionUp, Key.ChannelUp, Key.PageUp -> {
                                if (liveChannels.isNotEmpty()) {
                                    val curIdx = liveChannels.indexOfFirst { it.id == activeMedia.streamId }
                                    val prevIdx = if (curIdx <= 0) liveChannels.lastIndex else curIdx - 1
                                    val nowMs = android.os.SystemClock.uptimeMillis()
                                    val rapidZap = keyEvent.nativeKeyEvent.repeatCount > 0 ||
                                        (nowMs - lastZapUptimeMs) < 100L
                                    lastZapUptimeMs = nowMs
                                    pendingZapDebounce = rapidZap
                                    onSwitchChannel(liveChannels[prevIdx])
                                    zapBannerSeq++
                                }
                                true
                            }
                            Key.DirectionLeft -> {
                                if (playbackError != null) {
                                    false
                                } else {
                                    zapBannerVisible = false
                                    liveOverlayMode = LiveOverlayMode.PACKAGES_AND_CHANNELS
                                    true
                                }
                            }
                            Key.DirectionRight -> {
                                if (playbackError != null) {
                                    false
                                } else {
                                    zapBannerVisible = false
                                    liveOverlayMode = LiveOverlayMode.CHANNELS_ONLY
                                    true
                                }
                            }
                            else -> false
                        }
                        LiveOverlayMode.CHANNELS_ONLY -> {
                            if (isConfirmKey) {
                                if (keyEvent.nativeKeyEvent.repeatCount == 0) {
                                    suppressNextConfirmKeyUp = false
                                } else if (suppressNextConfirmKeyUp) {
                                    return@onPreviewKeyEvent true
                                }
                            }
                            when (keyEvent.key) {
                                Key.DirectionLeft -> {
                                    if (rightDockOrMenuFocusActive) {
                                        false
                                    } else {
                                        liveOverlayMode = LiveOverlayMode.PACKAGES_AND_CHANNELS
                                        true
                                    }
                                }
                                Key.DirectionDown -> {
                                    if (!channelsFocusActive && !rightDockOrMenuFocusActive && liveChannels.isNotEmpty()) {
                                        val curIdx = liveChannels.indexOfFirst { it.id == activeMedia.streamId }
                                            .coerceAtLeast(0)
                                        channelStepTargetIdx = (curIdx + 1).coerceAtMost(liveChannels.lastIndex)
                                        channelStepFocusNonce++
                                        true
                                    } else {
                                        false
                                    }
                                }
                                Key.DirectionUp -> {
                                    if (!channelsFocusActive && !rightDockOrMenuFocusActive && liveChannels.isNotEmpty()) {
                                        val curIdx = liveChannels.indexOfFirst { it.id == activeMedia.streamId }
                                            .coerceAtLeast(0)
                                        channelStepTargetIdx = (curIdx - 1).coerceAtLeast(0)
                                        channelStepFocusNonce++
                                        true
                                    } else {
                                        false
                                    }
                                }
                                Key.Escape -> {
                                    if (rightDockOrMenuFocusActive) {
                                        false
                                    } else {
                                        liveOverlayMode = LiveOverlayMode.HIDDEN
                                        true
                                    }
                                }
                                else -> false
                            }
                        }
                        LiveOverlayMode.PACKAGES_AND_CHANNELS -> {
                            if (isConfirmKey) {
                                if (keyEvent.nativeKeyEvent.repeatCount == 0) {
                                    suppressNextConfirmKeyUp = false
                                } else if (suppressNextConfirmKeyUp) {
                                    return@onPreviewKeyEvent true
                                }
                            }
                            when (keyEvent.key) {
                                Key.Escape -> {
                                    if (rightDockOrMenuFocusActive) {
                                        false
                                    } else {
                                        liveOverlayMode = LiveOverlayMode.CHANNELS_ONLY
                                        true
                                    }
                                }
                                else -> false
                            }
                        }
                    }
                }
            }
            .focusRequester(rootFocusRequester)
            .focusProperties {
                canFocus = playbackError == null && if (isLive) {
                    liveOverlayMode == LiveOverlayMode.HIDDEN
                } else {
                    !controlsVisible
                }
            }
            .focusable()
            .pointerInput(isLive) {
                detectTapGestures {
                    suppressNextConfirmKeyUp = false
                    if (isLive) {
                        liveOverlayMode = if (liveOverlayMode == LiveOverlayMode.HIDDEN) {
                            LiveOverlayMode.CHANNELS_ONLY
                        } else {
                            LiveOverlayMode.HIDDEN
                        }
                    } else {
                        controlsVisible = !controlsVisible
                    }
                }
            }
            .testTag("player_root")
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                    setShutterBackgroundColor(android.graphics.Color.BLACK)
                    setKeepContentOnPlayerReset(isLive)
                    keepScreenOn = true
                    isClickable = false
                    isFocusable = false
                    isFocusableInTouchMode = false
                    descendantFocusability = android.view.ViewGroup.FOCUS_BLOCK_DESCENDANTS
                    player = exoPlayer
                    this.resizeMode = resizeMode
                }
            },
            update = { view ->
                if (view.player != exoPlayer) view.player = exoPlayer
                if (view.resizeMode != resizeMode) view.resizeMode = resizeMode
                view.setKeepContentOnPlayerReset(isLive)
            },
            modifier = Modifier.fillMaxSize()
        )

        if (showCenterSpinner && playbackError == null) {
            CircularProgressIndicator(
                color = LiveOrangeHighlight,
                modifier = Modifier
                    .align(Alignment.Center)
                    .testTag("player_loading_indicator")
            )
        }

        if (playbackError != null) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ObsidianCard.copy(alpha = 0.92f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ErrorOutline,
                        contentDescription = null,
                        tint = CrimsonPrimary,
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = stringResource(R.string.player_error_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        com.example.ui.components.TvConfirmButton(
                            onClick = {
                                playbackError = null
                                isBuffering = true
                                triedFallback = false
                                liveReconnectAttempt = 0
                                reconnectScheduled = false
                                lastLiveErrorMessage = null
                                if (currentActiveMedia.primaryUrl.isNotBlank()) {
                                    currentUrl = currentActiveMedia.primaryUrl
                                }
                                recoveryTriggeredForMedia = true
                                currentOnRecoverSession()
                            },
                            containerColor = LiveOrangeHighlight,
                            focusedContainerColor = Color(0xFFFFB74D),
                            contentColor = Color(0xFF1A0F04),
                            focusedContentColor = Color(0xFF1A0F04),
                            modifier = Modifier
                                .focusRequester(errorRetryFocusRequester)
                                .testTag("player_retry_button")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.player_retry), fontWeight = FontWeight.Bold)
                        }

                        if (activeMedia.fallbackUrl.isNotBlank() && activeMedia.fallbackUrl != currentUrl) {
                            val switchInteraction = remember { MutableInteractionSource() }
                            val switchFocused by switchInteraction.collectIsFocusedAsState()
                            OutlinedButton(
                                onClick = {
                                    playbackError = null
                                    currentUrl = activeMedia.fallbackUrl
                                },
                                interactionSource = switchInteraction,
                                border = BorderStroke(
                                    width = if (switchFocused) 2.2.dp else 1.2.dp,
                                    color = if (switchFocused) Color.White else LiveOrangeHighlight.copy(alpha = 0.7f)
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (switchFocused) LiveOrangeHighlight.copy(alpha = 0.28f) else Color.Transparent,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.testTag("player_switch_format_button")
                            ) {
                                Text(stringResource(R.string.player_switch_format), fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        if (isLive) {
            AnimatedVisibility(
                visible = zapBannerVisible && liveOverlayMode == LiveOverlayMode.HIDDEN,
                enter = fadeIn(tween(120)),
                exit = fadeOut(tween(180)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                val curIdx = remember(liveChannels, activeMedia.streamId) {
                    liveChannels.indexOfFirst { it.id == activeMedia.streamId }
                }
                LiveZapMiniBanner(
                    channelNumber = if (curIdx >= 0) curIdx + 1 else 0,
                    title = activeMedia.title,
                    icon = activeMedia.icon
                )
            }

            LiveTvPlayerOverlay(
                mode = liveOverlayMode,
                activeMedia = activeMedia,
                channels = liveChannels,
                categories = liveCategories,
                hiddenPackageIds = hiddenPackageIds,
                selectedPackageId = selectedPackageId,
                searchQuery = liveSearchQuery,
                showSearchBar = showLiveSearchBar,
                rightDockFocusRequester = rightDockFocusRequester,
                channelsFocusActive = channelsFocusActive,
                onChannelsFocusChanged = { channelsFocusActive = it },
                onRightDockOrMenuFocusChanged = { rightDockOrMenuFocusActive = it },
                channelStepFocusNonce = channelStepFocusNonce,
                channelStepTargetIdx = channelStepTargetIdx,
                onExpandPackages = { liveOverlayMode = LiveOverlayMode.PACKAGES_AND_CHANNELS },
                onCollapsePackages = { liveOverlayMode = LiveOverlayMode.CHANNELS_ONLY },
                onSelectPackage = { pkgId -> onSelectPackage(pkgId) },
                onSelectChannel = { channel ->
                    pendingZapDebounce = false
                    onSwitchChannel(channel)
                    showLiveSearchBar = false
                    if (liveSearchQuery.isNotEmpty()) onLiveSearchChange("")
                    liveOverlayMode = LiveOverlayMode.HIDDEN
                },
                onSearchChange = onLiveSearchChange,
                onToggleSearch = {
                    showLiveSearchBar = !showLiveSearchBar
                    if (!showLiveSearchBar) onLiveSearchChange("")
                },
                onShowEpg = { showEpgDialog = true },
                onToggleAspect = {
                    resizeMode = when (resizeMode) {
                        AspectRatioFrameLayout.RESIZE_MODE_FIT -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                        AspectRatioFrameLayout.RESIZE_MODE_FILL -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                        else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                    }
                },
                onShowTracks = { showTracksDialog = true },
                onBack = onBack
            )
        } else {
            AnimatedVisibility(
                visible = controlsVisible,
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(150)),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.72f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.82f)
                                )
                            )
                        )
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FocusableTopPlayerButton(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            testTag = "player_back_button",
                            onClick = onBack
                        )

                        Column(modifier = Modifier.weight(1f).padding(horizontal = 6.dp)) {
                            Text(
                                text = activeMedia.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (activeMedia.contentType == MediaContentType.SERIES && activeMedia.seasonNum > 0) {
                                Text(
                                    text = "S${activeMedia.seasonNum} • E${activeMedia.episodeNum}",
                                    fontFamily = OutfitFontFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AmberGold
                                )
                            }
                        }

                        FocusableTopPlayerButton(
                            icon = Icons.Filled.Subtitles,
                            contentDescription = stringResource(R.string.player_tracks),
                            testTag = "player_tracks_button",
                            onClick = { showTracksDialog = true }
                        )
                        FocusableTopPlayerButton(
                            icon = Icons.Filled.AspectRatio,
                            contentDescription = stringResource(R.string.player_aspect),
                            testTag = "player_aspect_button",
                            onClick = {
                                resizeMode = when (resizeMode) {
                                    AspectRatioFrameLayout.RESIZE_MODE_FIT -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                                    AspectRatioFrameLayout.RESIZE_MODE_FILL -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                    else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                                }
                            }
                        )
                        FocusableTopPlayerButton(
                            icon = Icons.Filled.ScreenRotation,
                            contentDescription = null,
                            testTag = "player_rotate_button",
                            onClick = {
                                val act = context.findActivity() ?: return@FocusableTopPlayerButton
                                val isLand = act.resources.configuration.orientation ==
                                    android.content.res.Configuration.ORIENTATION_LANDSCAPE
                                act.requestedOrientation = if (isLand) {
                                    ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
                                } else {
                                    ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                }
                            }
                        )
                    }

                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        val rewindInteraction = remember { MutableInteractionSource() }
                        val rewindFocused by rewindInteraction.collectIsFocusedAsState()
                        val rewindScale by animateFloatAsState(if (rewindFocused) 1.12f else 1f, label = "vod_rewind_scale")
                        IconButton(
                            onClick = {
                                val target = (exoPlayer.currentPosition - 30_000L).coerceAtLeast(0L)
                                exoPlayer.seekTo(target)
                            },
                            interactionSource = rewindInteraction,
                            modifier = Modifier
                                .size(56.dp)
                                .scale(rewindScale)
                                .clip(CircleShape)
                                .background(
                                    if (rewindFocused) LiveOrangeHighlight.copy(alpha = 0.65f)
                                    else Color.Black.copy(alpha = 0.55f)
                                )
                                .then(
                                    if (rewindFocused) Modifier.border(2.2.dp, LiveFocusRim, CircleShape)
                                    else Modifier
                                )
                                .testTag("player_rewind_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Replay30,
                                contentDescription = "-30s",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }

                        val playPauseInteraction = remember { MutableInteractionSource() }
                        val playPauseFocused by playPauseInteraction.collectIsFocusedAsState()
                        val playPauseScale by animateFloatAsState(if (playPauseFocused) 1.10f else 1f, label = "vod_play_scale")
                        IconButton(
                            onClick = {
                                if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                            },
                            interactionSource = playPauseInteraction,
                            modifier = Modifier
                                .size(68.dp)
                                .scale(playPauseScale)
                                .focusRequester(vodPlayPauseFocusRequester)
                                .clip(CircleShape)
                                .background(if (playPauseFocused) Color(0xFFFF3D3D) else CrimsonPrimary)
                                .border(
                                    width = if (playPauseFocused) 2.5.dp else 1.dp,
                                    color = if (playPauseFocused) Color.White else Color.White.copy(alpha = 0.25f),
                                    shape = CircleShape
                                )
                                .testTag("player_play_pause_button")
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(38.dp)
                            )
                        }

                        val forwardInteraction = remember { MutableInteractionSource() }
                        val forwardFocused by forwardInteraction.collectIsFocusedAsState()
                        val forwardScale by animateFloatAsState(if (forwardFocused) 1.12f else 1f, label = "vod_forward_scale")
                        IconButton(
                            onClick = {
                                val dur = exoPlayer.duration
                                val target = if (dur > 0) {
                                    (exoPlayer.currentPosition + 30_000L).coerceAtMost(dur)
                                } else {
                                    exoPlayer.currentPosition + 30_000L
                                }
                                exoPlayer.seekTo(target)
                            },
                            interactionSource = forwardInteraction,
                            modifier = Modifier
                                .size(56.dp)
                                .scale(forwardScale)
                                .clip(CircleShape)
                                .background(
                                    if (forwardFocused) LiveOrangeHighlight.copy(alpha = 0.65f)
                                    else Color.Black.copy(alpha = 0.55f)
                                )
                                .then(
                                    if (forwardFocused) Modifier.border(2.2.dp, LiveFocusRim, CircleShape)
                                    else Modifier
                                )
                                .testTag("player_forward_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Forward30,
                                contentDescription = "+30s",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                    ) {
                        if (nextEpisode != null && activeMedia.contentType == MediaContentType.SERIES) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                com.example.ui.components.TvConfirmButton(
                                    onClick = onPlayNextEpisode,
                                    containerColor = AmberGold,
                                    focusedContainerColor = Color(0xFFFFE082),
                                    contentColor = Color.Black,
                                    focusedContentColor = Color.Black,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.testTag("player_next_episode_button")
                                ) {
                                    Text(stringResource(R.string.player_next_episode), fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.Filled.SkipNext, contentDescription = null)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        val safeDuration = durationMs.coerceAtLeast(1L)
                        val sliderValue = if (isScrubbing) scrubPositionMs else currentPositionMs
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = FormatUtils.formatDurationMs(sliderValue),
                                fontFamily = OutfitFontFamily,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                            Slider(
                                value = sliderValue.toFloat(),
                                onValueChange = {
                                    isScrubbing = true
                                    scrubPositionMs = it.toLong()
                                },
                                onValueChangeFinished = {
                                    exoPlayer.seekTo(scrubPositionMs)
                                    currentPositionMs = scrubPositionMs
                                    isScrubbing = false
                                },
                                valueRange = 0f..safeDuration.toFloat(),
                                colors = SliderDefaults.colors(
                                    thumbColor = CrimsonPrimary,
                                    activeTrackColor = CrimsonPrimary,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 8.dp)
                                    .testTag("player_seek_slider")
                            )
                            Text(
                                text = FormatUtils.formatDurationMs(durationMs),
                                fontFamily = OutfitFontFamily,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FocusableTopPlayerButton(
    icon: ImageVector,
    contentDescription: String?,
    testTag: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    IconButton(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .then(
                if (isFocused) {
                    Modifier
                        .clip(CircleShape)
                        .background(LiveOrangeHighlight.copy(alpha = 0.45f))
                        .border(2.dp, LiveFocusRim, CircleShape)
                } else {
                    Modifier
                }
            )
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White
        )
    }
}

@kotlin.OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun LiveTvPlayerOverlay(
    mode: LiveOverlayMode,
    activeMedia: ActiveMediaItem,
    channels: List<ChannelItem>,
    categories: List<CategoryItem>,
    hiddenPackageIds: Set<String> = emptySet(),
    selectedPackageId: String,
    searchQuery: String,
    showSearchBar: Boolean,
    rightDockFocusRequester: FocusRequester,
    channelsFocusActive: Boolean,
    onChannelsFocusChanged: (Boolean) -> Unit,
    onRightDockOrMenuFocusChanged: (Boolean) -> Unit,
    channelStepFocusNonce: Int,
    channelStepTargetIdx: Int,
    onExpandPackages: () -> Unit,
    onCollapsePackages: () -> Unit,
    onSelectPackage: (String) -> Unit,
    onSelectChannel: (ChannelItem) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleSearch: () -> Unit,
    onShowEpg: () -> Unit,
    onToggleAspect: () -> Unit,
    onShowTracks: () -> Unit,
    onBack: () -> Unit
) {
    val showAny = mode != LiveOverlayMode.HIDDEN
    val showPackages = mode == LiveOverlayMode.PACKAGES_AND_CHANNELS
    val favLabel = stringResource(R.string.category_favorites)
    val allLabel = stringResource(R.string.category_all)

    val packageRows = remember(categories, hiddenPackageIds, favLabel, allLabel) {
        val items = buildList(categories.size + 2) {
            if (LIVE_PKG_FAVORITE !in hiddenPackageIds) {
                add(CategoryItem(categoryId = LIVE_PKG_FAVORITE, categoryName = favLabel, type = MediaContentType.LIVE))
            }
            if (LIVE_PKG_ALL !in hiddenPackageIds) {
                add(CategoryItem(categoryId = LIVE_PKG_ALL, categoryName = allLabel, type = MediaContentType.LIVE))
            }
            addAll(categories)
        }
        items.ifEmpty {
            listOf(CategoryItem(categoryId = LIVE_PKG_ALL, categoryName = allLabel, type = MediaContentType.LIVE))
        }
    }

    val packagesListState = rememberLazyListState()
    val channelsListState = rememberLazyListState()
    val activePackageFocusRequester = remember { FocusRequester() }
    val activeChannelFocusRequester = remember { FocusRequester() }
    val latestChannels by rememberUpdatedState(channels)
    val latestChannelsFocusActive by rememberUpdatedState(channelsFocusActive)

    val selectedPackageIndex = remember(packageRows, selectedPackageId) {
        packageRows.indexOfFirst { it.categoryId == selectedPackageId }.coerceAtLeast(0)
    }
    val selectedChannelIndex = remember(channels, activeMedia.streamId) {
        channels.indexOfFirst { it.id == activeMedia.streamId }.coerceAtLeast(0)
    }
    var focusedPackageIndex by remember(mode) { mutableIntStateOf(selectedPackageIndex) }
    var focusedChannelIndex by remember(mode) { mutableIntStateOf(selectedChannelIndex) }
    var pendingScrollToPackageId by remember { mutableStateOf<String?>(null) }
    val focusManager = LocalFocusManager.current
    val inputModeManager = LocalInputModeManager.current

    val focusPackagesList: () -> Boolean = {
        runCatching {
            inputModeManager.requestInputMode(InputMode.Keyboard)
            activePackageFocusRequester.requestFocus()
            true
        }.getOrElse {
            focusManager.moveFocus(FocusDirection.Left)
        }
    }

    val focusChannelsList: () -> Boolean = {
        runCatching {
            inputModeManager.requestInputMode(InputMode.Keyboard)
            activeChannelFocusRequester.requestFocus()
            true
        }.getOrDefault(false)
    }

    // Scroll & focus the exact active package or channel row cleanly when opening overlay
    LaunchedEffect(mode) {
        val pkgIdx = selectedPackageIndex.coerceIn(0, (packageRows.size - 1).coerceAtLeast(0))
        focusedPackageIndex = pkgIdx
        when (mode) {
            LiveOverlayMode.HIDDEN -> {
                pendingScrollToPackageId = null
                onChannelsFocusChanged(false)
            }
            LiveOverlayMode.CHANNELS_ONLY -> {
                if (latestChannels.isEmpty()) {
                    snapshotFlow { latestChannels.isNotEmpty() }.first { it }
                }
                val chList = latestChannels
                if (chList.isNotEmpty()) {
                    val chIdx = chList.indexOfFirst { it.id == activeMedia.streamId }
                        .coerceIn(0, chList.lastIndex)
                    focusedChannelIndex = chIdx
                    channelsListState.scrollToItem(chIdx)
                    for (attempt in 0 until 8) {
                        androidx.compose.runtime.withFrameNanos { }
                        if (latestChannelsFocusActive) break
                        val visible = channelsListState.layoutInfo.visibleItemsInfo.any { it.index == chIdx }
                        if (visible) {
                            runCatching { inputModeManager.requestInputMode(InputMode.Keyboard) }
                            runCatching { activeChannelFocusRequester.requestFocus() }
                        }
                    }
                }
            }
            LiveOverlayMode.PACKAGES_AND_CHANNELS -> {
                val chList = latestChannels
                if (chList.isNotEmpty()) {
                    focusedChannelIndex = chList.indexOfFirst { it.id == activeMedia.streamId }
                        .coerceIn(0, chList.lastIndex)
                }
                if (packageRows.isNotEmpty()) {
                    packagesListState.scrollToItem(pkgIdx)
                    for (attempt in 0 until 8) {
                        androidx.compose.runtime.withFrameNanos { }
                        val visible = packagesListState.layoutInfo.visibleItemsInfo.any { it.index == pkgIdx }
                        if (visible) {
                            runCatching { inputModeManager.requestInputMode(InputMode.Keyboard) }
                            if (runCatching { activePackageFocusRequester.requestFocus() }.isSuccess) break
                        }
                    }
                }
            }
        }
    }

    // Touch-mode safety net: if overlay was opened via finger tap so no channel row held focus yet,
    // pressing Down/Up focuses the exact adjacent channel row directly instead of jumping to the middle
    LaunchedEffect(channelStepFocusNonce) {
        if (channelStepFocusNonce <= 0 || mode != LiveOverlayMode.CHANNELS_ONLY) return@LaunchedEffect
        val chList = latestChannels
        if (chList.isEmpty()) return@LaunchedEffect
        val targetIdx = channelStepTargetIdx.coerceIn(0, chList.lastIndex)
        focusedChannelIndex = targetIdx
        val isVisible = channelsListState.layoutInfo.visibleItemsInfo.any { it.index == targetIdx }
        if (!isVisible) {
            channelsListState.scrollToItem(targetIdx)
        }
        for (attempt in 0 until 8) {
            androidx.compose.runtime.withFrameNanos { }
            if (latestChannelsFocusActive) break
            val visibleNow = channelsListState.layoutInfo.visibleItemsInfo.any { it.index == targetIdx }
            if (visibleNow) {
                runCatching { inputModeManager.requestInputMode(InputMode.Keyboard) }
                runCatching { activeChannelFocusRequester.requestFocus() }
            }
        }
    }

    // Scroll channel list only once the new package's filtered channels have arrived
    LaunchedEffect(selectedPackageId, channels) {
        if (!showAny) return@LaunchedEffect
        val pkgToScroll = pendingScrollToPackageId ?: return@LaunchedEffect
        if (pkgToScroll != selectedPackageId) return@LaunchedEffect
        if (channels.isEmpty()) {
            focusedChannelIndex = 0
            return@LaunchedEffect
        }
        val matchesNewPkg = selectedPackageId == LIVE_PKG_ALL ||
            selectedPackageId == LIVE_PKG_FAVORITE ||
            channels.all { it.categoryId == selectedPackageId }
        if (matchesNewPkg) {
            val targetIdx = channels.indexOfFirst { it.id == activeMedia.streamId }.coerceAtLeast(0)
            focusedChannelIndex = targetIdx
            channelsListState.scrollToItem(targetIdx)
            pendingScrollToPackageId = null
        }
    }

    var showDockMenu by remember(mode) { mutableStateOf(false) }
    var dockHasFocus by remember(mode) { mutableStateOf(false) }
    val dockMenuFocusRequester = remember { FocusRequester() }
    val searchFocusRequester = remember { FocusRequester() }
    var searchHasFocus by remember { mutableStateOf(false) }

    LaunchedEffect(dockHasFocus, showDockMenu, searchHasFocus) {
        onRightDockOrMenuFocusChanged(dockHasFocus || showDockMenu || searchHasFocus)
    }

    LaunchedEffect(showSearchBar) {
        if (showSearchBar) {
            androidx.compose.runtime.withFrameNanos { }
            runCatching { searchFocusRequester.requestFocus() }
        } else {
            searchHasFocus = false
        }
    }

    LaunchedEffect(showDockMenu) {
        if (showDockMenu) {
            androidx.compose.runtime.withFrameNanos { }
            runCatching { dockMenuFocusRequester.requestFocus() }
        }
    }

    BackHandler(enabled = showAny && showDockMenu) {
        showDockMenu = false
        runCatching { rightDockFocusRequester.requestFocus() }
    }

    if (!showAny) return

    val config = androidx.compose.ui.platform.LocalConfiguration.current
    val density = LocalDensity.current
    val isCompactWidth = config.screenWidthDp < 600
    val isCompactHeight = config.screenHeightDp < 480
    val curveDepth = if (isCompactWidth) 16.dp else 26.dp
    val seamGap = if (isCompactWidth) 6.dp else 10.dp
    val cornerRadius = if (isCompactWidth) 18.dp else 22.dp
    val packagesWidth = if (isCompactWidth) 160.dp else 238.dp
    val channelsWidth = if (showPackages) {
        if (isCompactWidth) 222.dp else 324.dp
    } else {
        if (isCompactWidth) 216.dp else 298.dp
    }
    val outerVerticalPadding = if (isCompactHeight) 10.dp else 18.dp
    val outerStartPadding = if (isCompactWidth) 6.dp else 14.dp

    val packagesShape = remember(density, cornerRadius, curveDepth) {
        GenericShape { size, _ ->
            val leftRadiusPx = with(density) { cornerRadius.toPx() }
            val curvePx = with(density) { curveDepth.toPx() }
            addPath(buildPackagesCurvedPath(size.width, size.height, leftRadiusPx, curvePx))
        }
    }
    val channelsShape = remember(density, showPackages, cornerRadius, curveDepth) {
        if (showPackages) {
            GenericShape { size, _ ->
                val rightRadiusPx = with(density) { cornerRadius.toPx() }
                val curvePx = with(density) { curveDepth.toPx() }
                addPath(buildChannelsInterlockingPath(size.width, size.height, rightRadiusPx, curvePx))
            }
        } else {
            RoundedCornerShape(cornerRadius)
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            Row(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxHeight()
                    .padding(start = outerStartPadding, top = outerVerticalPadding, bottom = outerVerticalPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(
                    if (showPackages) -(curveDepth - seamGap) else 0.dp
                )
            ) {
                if (showPackages) {
                    Box(
                        modifier = Modifier
                            .width(packagesWidth)
                            .fillMaxHeight()
                            .drawWithCache {
                                val rPx = cornerRadius.toPx()
                                val curvePx = curveDepth.toPx()
                                val borderStroke = Stroke(width = 1.25.dp.toPx())
                                val panelPath = buildPackagesCurvedPath(size.width, size.height, rPx, curvePx)
                                val leftFlare = Brush.radialGradient(
                                    colors = listOf(Color(0x70FFE196), Color(0x28FFD070), Color.Transparent),
                                    center = Offset(0f, size.height * 0.50f),
                                    radius = size.height * 0.25f
                                )
                                val rightFlare = Brush.radialGradient(
                                    colors = listOf(Color(0x78FFE39A), Color(0x30FFD275), Color.Transparent),
                                    center = Offset(size.width, size.height * 0.50f),
                                    radius = size.height * 0.27f
                                )
                                onDrawBehind {
                                    drawPath(path = panelPath, brush = LiveGlassFillBrush)
                                    drawPath(path = panelPath, brush = leftFlare)
                                    drawPath(path = panelPath, brush = rightFlare)
                                    drawPath(path = panelPath, brush = LiveGoldBorderBrush, style = borderStroke)
                                }
                            }
                            .clip(packagesShape)
                            .focusGroup()
                            .pointerInput(Unit) {
                                detectTapGestures { /* absorb taps inside packages panel */ }
                            }
                            .pointerInput(Unit) {
                                detectHorizontalDragGestures { _, dragAmount ->
                                    if (dragAmount < -22f) onCollapsePackages()
                                }
                            }
                            .onPreviewKeyEvent { ev ->
                                if (ev.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                                when (ev.key) {
                                    Key.DirectionRight -> focusChannelsList()
                                    Key.DirectionLeft -> true
                                    Key.DirectionUp -> focusedPackageIndex <= 0
                                    Key.DirectionDown -> focusedPackageIndex >= packageRows.lastIndex
                                    else -> false
                                }
                            }
                            .testTag("player_packages_overlay")
                    ) {
                        LazyColumn(
                            state = packagesListState,
                            contentPadding = PaddingValues(
                                top = 16.dp,
                                bottom = 16.dp,
                                end = if (isCompactWidth) 10.dp else 18.dp
                            ),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            val targetPkgFocusIdx = focusedPackageIndex.coerceIn(0, (packageRows.size - 1).coerceAtLeast(0))
                            itemsIndexed(
                                items = packageRows,
                                key = { _, cat -> cat.categoryId },
                                contentType = { _, _ -> "package_row" }
                            ) { idx, cat ->
                                val isSelected = selectedPackageId == cat.categoryId
                                val fr = if (idx == targetPkgFocusIdx) activePackageFocusRequester else null
                                val numLabel = remember(idx) { (idx + 1).toString().padStart(2, '0') }

                                LivePackageRow(
                                    numLabel = numLabel,
                                    name = cat.categoryName,
                                    isSelected = isSelected,
                                    showDividerBelow = !isSelected && idx < packageRows.lastIndex &&
                                        packageRows[idx + 1].categoryId != selectedPackageId,
                                    focusRequester = fr,
                                    onFocused = { focusedPackageIndex = idx },
                                    testTag = "player_package_row_${cat.categoryId}",
                                    onClick = {
                                        if (cat.categoryId != selectedPackageId) {
                                            pendingScrollToPackageId = cat.categoryId
                                        }
                                        onSelectPackage(cat.categoryId)
                                    }
                                )
                            }
                        }
                    }
                }

                // Floating Channels Card (concave-left blade interlocking with Packages when open)
                Column(
                    modifier = Modifier
                        .width(channelsWidth)
                        .fillMaxHeight()
                        .drawWithCache {
                            val rPx = cornerRadius.toPx()
                            val curvePx = curveDepth.toPx()
                            val borderStroke = Stroke(width = 1.25.dp.toPx())
                            val channelPath = if (showPackages) {
                                buildChannelsInterlockingPath(size.width, size.height, rPx, curvePx)
                            } else {
                                null
                            }
                            val corner = CornerRadius(rPx, rPx)
                            val leftFlare = Brush.radialGradient(
                                colors = listOf(Color(0x55FFD882), Color.Transparent),
                                center = Offset(if (showPackages) curvePx else 0f, size.height * 0.50f),
                                radius = size.height * 0.24f
                            )
                            onDrawBehind {
                                if (channelPath != null) {
                                    drawPath(path = channelPath, brush = LiveGlassFillBrush)
                                    drawPath(path = channelPath, brush = leftFlare)
                                    drawPath(path = channelPath, brush = LiveGoldBorderBrush, style = borderStroke)
                                } else {
                                    drawRoundRect(brush = LiveGlassFillBrush, cornerRadius = corner)
                                    drawRoundRect(brush = leftFlare, cornerRadius = corner)
                                    drawRoundRect(brush = LiveGoldBorderBrush, cornerRadius = corner, style = borderStroke)
                                }
                            }
                        }
                        .clip(channelsShape)
                        .focusGroup()
                        .onFocusChanged { onChannelsFocusChanged(it.hasFocus) }
                        .pointerInput(showPackages) {
                            detectHorizontalDragGestures { _, dragAmount ->
                                if (dragAmount > 22f && !showPackages) {
                                    onExpandPackages()
                                } else if (dragAmount < -22f && showPackages) {
                                    onCollapsePackages()
                                }
                            }
                        }
                        .onPreviewKeyEvent { ev ->
                            if (ev.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                            if (searchHasFocus) return@onPreviewKeyEvent false
                            when (ev.key) {
                                Key.DirectionLeft -> {
                                    if (!showPackages) {
                                        onExpandPackages()
                                        true
                                    } else {
                                        focusPackagesList()
                                    }
                                }
                                Key.DirectionRight -> {
                                    runCatching {
                                        rightDockFocusRequester.requestFocus()
                                        true
                                    }.getOrDefault(false)
                                }
                                Key.DirectionUp -> {
                                    if (focusedChannelIndex <= 0) {
                                        if (showSearchBar && !searchHasFocus) {
                                            runCatching {
                                                searchFocusRequester.requestFocus()
                                                true
                                            }.getOrDefault(true)
                                        } else {
                                            true
                                        }
                                    } else {
                                        false
                                    }
                                }
                                Key.DirectionDown -> focusedChannelIndex >= channels.lastIndex
                                else -> false
                            }
                        }
                        .testTag("player_channels_overlay")
                ) {
                    val innerStartOffset = if (showPackages) curveDepth + 2.dp else 0.dp
                    if (showSearchBar) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = innerStartOffset + 12.dp,
                                    end = 14.dp,
                                    top = 12.dp,
                                    bottom = 4.dp
                                )
                                .clip(RoundedCornerShape(50))
                                .background(if (searchHasFocus) Color(0xCC3C2B16) else Color(0xAA2F2314))
                                .border(
                                    width = if (searchHasFocus) 1.8.dp else 1.dp,
                                    color = if (searchHasFocus) LiveFocusRim else LiveOrangeHighlight.copy(alpha = 0.7f),
                                    shape = RoundedCornerShape(50)
                                )
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = LiveGoldIconTint,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = onSearchChange,
                                singleLine = true,
                                textStyle = TextStyle(color = Color.White, fontSize = 13.5.sp),
                                cursorBrush = SolidColor(LiveGoldIconTint),
                                modifier = Modifier
                                    .weight(1f)
                                    .focusRequester(searchFocusRequester)
                                    .onFocusChanged { searchHasFocus = it.hasFocus }
                                    .onPreviewKeyEvent { ev ->
                                        if (ev.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                                        when (ev.key) {
                                            Key.DirectionDown -> {
                                                if (channels.isNotEmpty()) {
                                                    focusedChannelIndex = 0
                                                    focusChannelsList()
                                                } else {
                                                    false
                                                }
                                            }
                                            Key.DirectionRight -> runCatching {
                                                rightDockFocusRequester.requestFocus()
                                                true
                                            }.getOrDefault(false)
                                            Key.Escape -> {
                                                onToggleSearch()
                                                focusChannelsList()
                                                true
                                            }
                                            else -> false
                                        }
                                    }
                                    .testTag("player_live_search_input")
                            )
                            if (searchQuery.isNotEmpty()) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.clear_search),
                                    tint = LiveGoldIconTint,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable { onSearchChange("") }
                                )
                            }
                        }
                    }

                    LazyColumn(
                        state = channelsListState,
                        contentPadding = PaddingValues(top = 12.dp, bottom = 12.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = innerStartOffset)
                            .pointerInput(Unit) {
                                detectTapGestures { /* absorb taps inside channels list */ }
                            }
                    ) {
                        val targetChFocusIdx = focusedChannelIndex.coerceIn(0, (channels.size - 1).coerceAtLeast(0))
                        itemsIndexed(
                            items = channels,
                            key = { _, ch -> ch.id },
                            contentType = { _, _ -> "channel_row" }
                        ) { idx, channel ->
                            val isCurrent = channel.id == activeMedia.streamId
                            val fr = if (idx == targetChFocusIdx) activeChannelFocusRequester else null
                            val numLabel = remember(idx) { (idx + 1).toString().padStart(3, '0') }

                            LiveChannelOverlayRow(
                                numLabel = numLabel,
                                channel = channel,
                                isCurrent = isCurrent,
                                channelsFocusActive = channelsFocusActive,
                                showDividerBelow = idx < channels.lastIndex &&
                                    !isCurrent &&
                                    channels[idx + 1].id != activeMedia.streamId,
                                focusRequester = fr,
                                onFocused = { focusedChannelIndex = idx },
                                testTag = "player_channel_row_${channel.id}",
                                onClick = { onSelectChannel(channel) }
                            )
                        }
                    }
                }
            }

            // Optional floating quick-menu popped beside the right dock when user taps Menu (3 lines)
            if (showDockMenu) {
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 74.dp)
                        .width(196.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(LiveGlassFillBrush)
                        .border(1.1.dp, LiveGoldBorderBrush, RoundedCornerShape(16.dp))
                        .padding(vertical = 6.dp)
                        .focusGroup()
                        .onPreviewKeyEvent { ev ->
                            if (ev.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                            when (ev.key) {
                                Key.DirectionRight, Key.Escape -> {
                                    showDockMenu = false
                                    runCatching { rightDockFocusRequester.requestFocus() }
                                    true
                                }
                                Key.DirectionLeft -> {
                                    showDockMenu = false
                                    focusChannelsList()
                                }
                                else -> false
                            }
                        }
                        .testTag("player_dock_quick_menu")
                ) {
                    LiveQuickMenuRow(
                        icon = Icons.AutoMirrored.Filled.ViewSidebar,
                        label = stringResource(R.string.packages_label),
                        testTag = "player_packages_toggle_button",
                        modifier = Modifier.focusRequester(dockMenuFocusRequester),
                        onClick = {
                            showDockMenu = false
                            if (showPackages) onCollapsePackages() else onExpandPackages()
                        }
                    )
                    LiveQuickMenuRow(
                        icon = Icons.Filled.Schedule,
                        label = stringResource(R.string.player_epg),
                        testTag = "player_epg_button",
                        onClick = {
                            showDockMenu = false
                            onShowEpg()
                        }
                    )
                    LiveQuickMenuRow(
                        icon = Icons.Filled.Subtitles,
                        label = stringResource(R.string.player_tracks),
                        testTag = "player_tracks_button",
                        onClick = {
                            showDockMenu = false
                            onShowTracks()
                        }
                    )
                    LiveQuickMenuRow(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        label = stringResource(R.string.back),
                        testTag = "player_back_button",
                        onClick = {
                            showDockMenu = false
                            onBack()
                        }
                    )
                }
            }

            // Right edge luxury vertical floating capsule with the 3 exact golden action icons
            val dockShape = RoundedCornerShape(topStart = 18.dp, bottomStart = 18.dp, topEnd = 6.dp, bottomEnd = 6.dp)
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 2.dp)
                    .clip(dockShape)
                    .background(LiveGlassFillBrush)
                    .border(1.1.dp, LiveGoldBorderBrush, dockShape)
                    .padding(horizontal = 4.dp, vertical = 10.dp)
                    .focusGroup()
                    .onFocusChanged { dockHasFocus = it.hasFocus }
                    .pointerInput(Unit) {
                        detectTapGestures { /* absorb taps inside right action dock */ }
                    }
                    .onPreviewKeyEvent { ev ->
                        if (ev.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                        when (ev.key) {
                            Key.DirectionLeft -> {
                                showDockMenu = false
                                if (channels.isNotEmpty()) {
                                    focusChannelsList()
                                } else if (!showPackages) {
                                    onExpandPackages()
                                    true
                                } else {
                                    focusPackagesList()
                                }
                            }
                            Key.DirectionRight -> true
                            else -> false
                        }
                    }
                    .testTag("player_right_dock"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiveDockButton(
                    icon = Icons.Filled.Search,
                    contentDescription = stringResource(R.string.search_button),
                    active = showSearchBar,
                    testTag = "player_dock_search",
                    focusRequester = rightDockFocusRequester,
                    onClick = {
                        showDockMenu = false
                        onToggleSearch()
                    }
                )
                LiveDockButton(
                    icon = Icons.Filled.Menu,
                    contentDescription = stringResource(R.string.packages_label),
                    active = showDockMenu,
                    testTag = "player_dock_menu",
                    onClick = { showDockMenu = !showDockMenu }
                )
                LiveDockButton(
                    icon = Icons.Filled.CropFree,
                    contentDescription = stringResource(R.string.player_aspect),
                    active = false,
                    testTag = "player_aspect_button",
                    onClick = {
                        showDockMenu = false
                        onToggleAspect()
                    }
                )
            }
        }
    }
}

@Composable
private fun LiveQuickMenuRow(
    icon: ImageVector,
    label: String,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(10.dp))
            .then(
                if (focused) Modifier.background(LiveChannelFocusedFill)
                else Modifier
            )
            .onDpadConfirmKeyDown(onConfirm = onClick)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (focused) Color(0xFF1A1308) else LiveGoldIconTint,
            modifier = Modifier.size(19.dp)
        )
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = if (focused) Color(0xFF1A1308) else LiveIvoryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LiveZapMiniBanner(
    channelNumber: Int,
    title: String,
    icon: String
) {
    val context = LocalContext.current
    val imageModel = remember(icon, context) {
        if (icon.isBlank()) null
        else ImageRequest.Builder(context)
            .data(icon)
            .memoryCacheKey(icon)
            .size(72, 72)
            .crossfade(false)
            .build()
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(LiveGlassFillBrush)
            .border(1.2.dp, LiveGoldBorderBrush, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("player_zap_banner")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (channelNumber > 0) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(LiveChannelFocusedFill)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = channelNumber.toString().padStart(3, '0'),
                        fontFamily = OutfitFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1308)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.2.dp, Color(0xFFD9B467), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (imageModel != null) {
                    AsyncImage(
                        model = imageModel,
                        contentDescription = title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(3.dp)
                            .clip(CircleShape)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.LiveTv,
                        contentDescription = title,
                        tint = Color(0xFF3A2A14),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = LiveIvoryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(CrimsonPrimary)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = stringResource(R.string.live_badge),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun LivePackageRow(
    numLabel: String,
    name: String,
    isSelected: Boolean,
    showDividerBelow: Boolean = false,
    focusRequester: FocusRequester?,
    onFocused: () -> Unit,
    testTag: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val rowFocused by interactionSource.collectIsFocusedAsState()
    val showPill = rowFocused || isSelected

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 2.5.dp)
                .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                .onFocusChanged {
                    if (it.isFocused) onFocused()
                }
                .clip(RoundedCornerShape(50))
                .then(
                    when {
                        rowFocused -> Modifier
                            .background(LivePackageFocusedFill)
                            .border(1.25.dp, LivePackageSelectedBorder, RoundedCornerShape(50))
                        isSelected -> Modifier
                            .background(LivePackageSelectedFill)
                            .border(1.dp, LivePackageSelectedBorder, RoundedCornerShape(50))
                        else -> Modifier
                    }
                )
                .onDpadConfirmKeyDown(onConfirm = onClick)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
                .testTag(testTag)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(43.dp)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = numLabel,
                    fontFamily = OutfitFontFamily,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Normal,
                    color = if (showPill) Color(0xFFEDD6A0) else LiveGoldTextMuted,
                    modifier = Modifier.width(30.dp)
                )
                Text(
                    text = name,
                    fontSize = 14.5.sp,
                    fontWeight = if (showPill) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (showPill) Color.White else LiveIvoryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (showDividerBelow && !showPill) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(0.6.dp)
                    .background(LiveRowDividerColor)
            )
        }
    }
}

@Composable
private fun LiveChannelOverlayRow(
    numLabel: String,
    channel: ChannelItem,
    isCurrent: Boolean,
    channelsFocusActive: Boolean = true,
    showDividerBelow: Boolean = false,
    focusRequester: FocusRequester?,
    onFocused: () -> Unit,
    testTag: String,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val rowFocused by interactionSource.collectIsFocusedAsState()
    val brightGoldHighlight = rowFocused || (isCurrent && !channelsFocusActive)
    val imageModel = remember(channel.icon, context) {
        if (channel.icon.isBlank()) null
        else ImageRequest.Builder(context)
            .data(channel.icon)
            .memoryCacheKey(channel.icon)
            .size(72, 72)
            .crossfade(false)
            .build()
    }
    val rowShape = RoundedCornerShape(10.dp)

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 2.dp)
                .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                .onFocusChanged {
                    if (it.isFocused) onFocused()
                }
                .clip(rowShape)
                .then(
                    when {
                        brightGoldHighlight -> Modifier
                            .background(LiveChannelFocusedFill)
                            .border(1.25.dp, LiveChannelFocusedBorder, rowShape)
                        isCurrent -> Modifier
                            .background(LiveChannelCurrentFill)
                            .border(1.dp, Color(0xFFD9B467), rowShape)
                        else -> Modifier
                    }
                )
                .onDpadConfirmKeyDown(onConfirm = onClick)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
                .testTag(testTag)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = numLabel,
                    fontFamily = OutfitFontFamily,
                    fontSize = 15.sp,
                    fontWeight = if (brightGoldHighlight) FontWeight.SemiBold else FontWeight.Normal,
                    color = when {
                        brightGoldHighlight -> Color(0xFF1A1308)
                        isCurrent -> Color(0xFFEDD6A0)
                        else -> LiveGoldTextMuted
                    },
                    modifier = Modifier.width(38.dp)
                )

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(
                            width = 1.2.dp,
                            color = if (brightGoldHighlight) Color(0xFF8F6623) else Color(0xFFD6B265),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (imageModel != null) {
                        AsyncImage(
                            model = imageModel,
                            contentDescription = channel.name,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(3.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.LiveTv,
                            contentDescription = channel.name,
                            tint = Color(0xFF3A2A14),
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = channel.name,
                    fontSize = 15.sp,
                    fontWeight = if (brightGoldHighlight || isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                    color = when {
                        brightGoldHighlight -> Color(0xFF1A1308)
                        isCurrent -> Color.White
                        else -> LiveIvoryText
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        if (showDividerBelow && !brightGoldHighlight) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(0.6.dp)
                    .background(LiveRowDividerColor)
            )
        }
    }
}

@Composable
private fun LiveDockButton(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    testTag: String,
    focusRequester: FocusRequester? = null,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    IconButton(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = Modifier
            .size(46.dp)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onDpadConfirmKeyDown(onConfirm = onClick)
            .then(
                when {
                    isFocused -> Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(LiveChannelFocusedFill)
                        .border(1.25.dp, LiveFocusRim, RoundedCornerShape(12.dp))
                    active -> Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x66C4923B))
                    else -> Modifier
                }
            )
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isFocused) Color(0xFF1A1308) else LiveGoldIconTint,
            modifier = Modifier.size(26.dp)
        )
    }
}

private fun buildPlaybackMediaItem(url: String, isLive: Boolean): MediaItem {
    val builder = MediaItem.Builder().setUri(url)
    if (isLive) {
        val path = Uri.parse(url).path.orEmpty()
        val isHls = path.endsWith(".m3u8", ignoreCase = true) ||
            url.contains(".m3u8", ignoreCase = true)
        if (isHls) {
            builder.setMimeType(MimeTypes.APPLICATION_M3U8)
        }
        builder.setLiveConfiguration(
            MediaItem.LiveConfiguration.Builder()
                .setTargetOffsetMs(if (isHls) 6_000L else 3_500L)
                .setMinOffsetMs(if (isHls) 2_000L else 1_000L)
                .setMaxOffsetMs(if (isHls) 30_000L else 20_000L)
                .setMaxPlaybackSpeed(if (isHls) 1.02f else 1.03f)
                .build()
        )
    }
    return builder.build()
}

