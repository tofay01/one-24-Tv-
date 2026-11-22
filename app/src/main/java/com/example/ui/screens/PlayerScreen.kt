package com.example.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Forward30
import androidx.compose.material.icons.filled.LiveTv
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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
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
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.example.R
import com.example.data.remote.NetworkModule
import com.example.domain.model.CategoryItem
import com.example.domain.model.ChannelItem
import com.example.domain.model.EpgProgram
import com.example.domain.model.EpisodeItem
import com.example.domain.model.MediaContentType
import com.example.ui.components.FormatUtils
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

private val LiveOrangeHighlight = Color(0xFFF57C00)
private val LiveOrangeFocused = Color(0xFFFF6D00)
private val LiveOverlayDarkPanel = Color.Black.copy(alpha = 0.78f)
private val LivePackagesDarkPanel = Color.Black.copy(alpha = 0.84f)

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    activeMedia: ActiveMediaItem,
    epgPrograms: List<EpgProgram>,
    liveChannels: List<ChannelItem>,
    liveCategories: List<CategoryItem> = emptyList(),
    selectedPackageId: String = LIVE_PKG_ALL,
    liveSearchQuery: String = "",
    initialShowChannels: Boolean = false,
    resumePromptPositionMs: Long?,
    nextEpisode: EpisodeItem?,
    onBack: () -> Unit,
    onSwitchChannel: (ChannelItem) -> Unit,
    onSelectPackage: (String) -> Unit = {},
    onLiveSearchChange: (String) -> Unit = {},
    onPlayNextEpisode: () -> Unit,
    onDismissResumePrompt: () -> Unit,
    onSaveProgress: (Long, Long) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isLive = activeMedia.contentType == MediaContentType.LIVE

    val exoPlayer = remember(context) {
        val dataSourceFactory = OkHttpDataSource.Factory(NetworkModule.okHttpClient)
        val mediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory)
        val trackSelector = DefaultTrackSelector(context)
        ExoPlayer.Builder(context)
            .setMediaSourceFactory(mediaSourceFactory)
            .setTrackSelector(trackSelector)
            .build()
            .apply {
                playWhenReady = true
            }
    }

    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var playbackError by remember { mutableStateOf<String?>(null) }
    var triedFallback by remember(activeMedia.streamId, activeMedia.primaryUrl) { mutableStateOf(false) }
    var currentUrl by remember(activeMedia.streamId, activeMedia.primaryUrl) {
        mutableStateOf(activeMedia.primaryUrl)
    }

    var currentPositionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubPositionMs by remember { mutableLongStateOf(0L) }

    var controlsVisible by remember { mutableStateOf(!isLive) }
    var liveOverlayMode by remember(isLive, initialShowChannels) {
        mutableStateOf(
            if (isLive && initialShowChannels) LiveOverlayMode.CHANNELS_ONLY
            else LiveOverlayMode.HIDDEN
        )
    }
    var showLiveSearchBar by remember { mutableStateOf(false) }

    var resizeMode by remember { mutableIntStateOf(AspectRatioFrameLayout.RESIZE_MODE_FIT) }
    var showTracksDialog by remember { mutableStateOf(false) }
    var showEpgDialog by remember { mutableStateOf(false) }

    val channelsListFocusRequester = remember { FocusRequester() }
    val packagesListFocusRequester = remember { FocusRequester() }
    val rootFocusRequester = remember { FocusRequester() }

    BackHandler(enabled = isLive && liveOverlayMode != LiveOverlayMode.HIDDEN) {
        liveOverlayMode = when (liveOverlayMode) {
            LiveOverlayMode.PACKAGES_AND_CHANNELS -> LiveOverlayMode.CHANNELS_ONLY
            LiveOverlayMode.CHANNELS_ONLY -> LiveOverlayMode.HIDDEN
            LiveOverlayMode.HIDDEN -> LiveOverlayMode.HIDDEN
        }
    }

    LaunchedEffect(liveOverlayMode) {
        when (liveOverlayMode) {
            LiveOverlayMode.CHANNELS_ONLY -> runCatching { channelsListFocusRequester.requestFocus() }
            LiveOverlayMode.PACKAGES_AND_CHANNELS -> runCatching { packagesListFocusRequester.requestFocus() }
            LiveOverlayMode.HIDDEN -> runCatching { rootFocusRequester.requestFocus() }
        }
    }

    // Load active media URL into ExoPlayer
    LaunchedEffect(currentUrl) {
        if (currentUrl.isNotBlank()) {
            playbackError = null
            isBuffering = true
            exoPlayer.setMediaItem(MediaItem.fromUri(currentUrl))
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        }
    }

    // Player listener
    DisposableEffect(exoPlayer, activeMedia.fallbackUrl) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    playbackError = null
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                val fb = activeMedia.fallbackUrl
                if (!triedFallback && fb.isNotBlank() && fb != currentUrl) {
                    triedFallback = true
                    currentUrl = fb
                } else {
                    isBuffering = false
                    playbackError = error.localizedMessage ?: "Playback failed"
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
        }
    }

    // Lifecycle management & release ExoPlayer
    DisposableEffect(lifecycleOwner, exoPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                onSaveProgress(exoPlayer.currentPosition, exoPlayer.duration)
                exoPlayer.pause()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            onSaveProgress(exoPlayer.currentPosition, exoPlayer.duration)
            exoPlayer.release()
            (context as? Activity)?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    // Poll playback position & periodically save watch progress
    LaunchedEffect(exoPlayer, activeMedia.streamId) {
        var tick = 0
        while (true) {
            if (!isScrubbing) {
                currentPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                durationMs = exoPlayer.duration.coerceAtLeast(0L)
            }
            tick++
            if (tick % 10 == 0 && !isLive && exoPlayer.isPlaying) {
                onSaveProgress(exoPlayer.currentPosition, exoPlayer.duration)
            }
            delay(1000L)
        }
    }

    // Auto-hide VOD/Series controls after 4.5s
    LaunchedEffect(controlsVisible, isPlaying, isLive) {
        if (!isLive && controlsVisible && isPlaying && !showTracksDialog && !showEpgDialog) {
            delay(4500L)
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
            .focusRequester(rootFocusRequester)
            .focusable()
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type != KeyEventType.KeyDown || !isLive) return@onPreviewKeyEvent false
                when (keyEvent.key) {
                    Key.DirectionCenter, Key.Enter -> {
                        if (liveOverlayMode == LiveOverlayMode.HIDDEN) {
                            liveOverlayMode = LiveOverlayMode.CHANNELS_ONLY
                            true
                        } else {
                            false
                        }
                    }
                    Key.DirectionLeft -> {
                        when (liveOverlayMode) {
                            LiveOverlayMode.HIDDEN -> {
                                liveOverlayMode = LiveOverlayMode.PACKAGES_AND_CHANNELS
                                true
                            }
                            LiveOverlayMode.CHANNELS_ONLY -> {
                                liveOverlayMode = LiveOverlayMode.PACKAGES_AND_CHANNELS
                                true
                            }
                            LiveOverlayMode.PACKAGES_AND_CHANNELS -> false
                        }
                    }
                    Key.DirectionRight -> {
                        if (liveOverlayMode == LiveOverlayMode.PACKAGES_AND_CHANNELS) {
                            runCatching { channelsListFocusRequester.requestFocus() }
                            true
                        } else {
                            false
                        }
                    }
                    else -> false
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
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
            .testTag("player_root")
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    keepScreenOn = true
                    player = exoPlayer
                    this.resizeMode = resizeMode
                }
            },
            update = { view ->
                if (view.player != exoPlayer) view.player = exoPlayer
                if (view.resizeMode != resizeMode) view.resizeMode = resizeMode
            },
            modifier = Modifier.fillMaxSize()
        )

        if (isBuffering && playbackError == null) {
            CircularProgressIndicator(
                color = LiveOrangeHighlight,
                modifier = Modifier.align(Alignment.Center)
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
                        Button(
                            onClick = {
                                playbackError = null
                                isBuffering = true
                                exoPlayer.setMediaItem(MediaItem.fromUri(currentUrl))
                                exoPlayer.prepare()
                                exoPlayer.play()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = LiveOrangeHighlight),
                            modifier = Modifier.testTag("player_retry_button")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.player_retry))
                        }

                        if (activeMedia.fallbackUrl.isNotBlank() && activeMedia.fallbackUrl != currentUrl) {
                            OutlinedButton(
                                onClick = {
                                    playbackError = null
                                    currentUrl = activeMedia.fallbackUrl
                                },
                                modifier = Modifier.testTag("player_switch_format_button")
                            ) {
                                Text(stringResource(R.string.player_switch_format))
                            }
                        }
                    }
                }
            }
        }

        // LIVE TV OVERLAY: Left Channels list (+ Left-triggered Packages list) + Right floating dock
        if (isLive) {
            LiveTvPlayerOverlay(
                mode = liveOverlayMode,
                activeMedia = activeMedia,
                channels = liveChannels,
                categories = liveCategories,
                selectedPackageId = selectedPackageId,
                searchQuery = liveSearchQuery,
                showSearchBar = showLiveSearchBar,
                channelsListFocusRequester = channelsListFocusRequester,
                packagesListFocusRequester = packagesListFocusRequester,
                onExpandPackages = { liveOverlayMode = LiveOverlayMode.PACKAGES_AND_CHANNELS },
                onCollapsePackages = { liveOverlayMode = LiveOverlayMode.CHANNELS_ONLY },
                onSelectPackage = { pkgId -> onSelectPackage(pkgId) },
                onSelectChannel = { channel -> onSwitchChannel(channel) },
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
            // VOD & SERIES FULL PLAYER CONTROLS
            AnimatedVisibility(
                visible = controlsVisible,
                enter = fadeIn(),
                exit = fadeOut(),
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
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("player_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.back),
                                tint = Color.White
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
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

                        IconButton(
                            onClick = { showTracksDialog = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("player_tracks_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Subtitles,
                                contentDescription = stringResource(R.string.player_tracks),
                                tint = Color.White
                            )
                        }

                        IconButton(
                            onClick = {
                                resizeMode = when (resizeMode) {
                                    AspectRatioFrameLayout.RESIZE_MODE_FIT -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                                    AspectRatioFrameLayout.RESIZE_MODE_FILL -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                    else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("player_aspect_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AspectRatio,
                                contentDescription = stringResource(R.string.player_aspect),
                                tint = Color.White
                            )
                        }

                        IconButton(
                            onClick = {
                                val act = context as? Activity ?: return@IconButton
                                val isLand = act.resources.configuration.orientation ==
                                    android.content.res.Configuration.ORIENTATION_LANDSCAPE
                                act.requestedOrientation = if (isLand) {
                                    ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
                                } else {
                                    ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("player_rotate_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ScreenRotation,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        IconButton(
                            onClick = {
                                val target = (exoPlayer.currentPosition - 30_000L).coerceAtLeast(0L)
                                exoPlayer.seekTo(target)
                            },
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.55f))
                                .testTag("player_rewind_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Replay30,
                                contentDescription = "-30s",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                            },
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(CrimsonPrimary)
                                .testTag("player_play_pause_button")
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(38.dp)
                            )
                        }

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
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.55f))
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
                                Button(
                                    onClick = onPlayNextEpisode,
                                    colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = Color.Black),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.testTag("player_next_episode_button")
                                ) {
                                    Text(stringResource(R.string.player_next_episode))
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
private fun LiveTvPlayerOverlay(
    mode: LiveOverlayMode,
    activeMedia: ActiveMediaItem,
    channels: List<ChannelItem>,
    categories: List<CategoryItem>,
    selectedPackageId: String,
    searchQuery: String,
    showSearchBar: Boolean,
    channelsListFocusRequester: FocusRequester,
    packagesListFocusRequester: FocusRequester,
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

    val packageRows = remember(categories) {
        buildList {
            add(CategoryItem(categoryId = LIVE_PKG_FAVORITE, categoryName = "Favorite", type = MediaContentType.LIVE))
            add(CategoryItem(categoryId = LIVE_PKG_ALL, categoryName = "All", type = MediaContentType.LIVE))
            addAll(categories)
        }
    }

    AnimatedVisibility(
        visible = showAny,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = Modifier.fillMaxSize()
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                val isCompact = maxWidth < 600.dp
                val packagesWidth = if (isCompact) 142.dp else 196.dp
                val channelsWidth = if (isCompact) {
                    if (showPackages) 178.dp else 224.dp
                } else {
                    256.dp
                }

                // Left side: Packages Column (slides in when user presses Left or taps Packages) + Channels Column
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .fillMaxHeight()
                ) {
                    AnimatedVisibility(
                        visible = showPackages,
                        enter = slideInHorizontally(initialOffsetX = { -it }) + fadeIn(),
                        exit = slideOutHorizontally(targetOffsetX = { -it }) + fadeOut()
                    ) {
                        Column(
                            modifier = Modifier
                                .width(packagesWidth)
                                .fillMaxHeight()
                                .background(LivePackagesDarkPanel)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {}
                                .testTag("player_packages_overlay")
                        ) {
                            LazyColumn(
                                contentPadding = PaddingValues(vertical = 4.dp),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .focusRequester(packagesListFocusRequester)
                            ) {
                                itemsIndexed(
                                    items = packageRows,
                                    key = { _, cat -> cat.categoryId }
                                ) { idx, cat ->
                                    val isSelected = selectedPackageId == cat.categoryId
                                    var rowFocused by remember { mutableStateOf(false) }
                                    val numLabel = String.format("%02d", idx + 1)

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(44.dp)
                                            .background(
                                                when {
                                                    rowFocused -> LiveOrangeFocused
                                                    isSelected -> LiveOrangeHighlight
                                                    else -> Color.Transparent
                                                }
                                            )
                                            .onFocusChanged { rowFocused = it.isFocused }
                                            .focusable()
                                            .clickable { onSelectPackage(cat.categoryId) }
                                            .padding(horizontal = 10.dp)
                                            .testTag("player_package_row_${cat.categoryId}"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = numLabel,
                                            fontFamily = OutfitFontFamily,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color.White.copy(alpha = if (isSelected || rowFocused) 1f else 0.85f),
                                            modifier = Modifier.width(26.dp)
                                        )
                                        Text(
                                            text = cat.categoryName,
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected || rowFocused) FontWeight.Bold else FontWeight.Medium,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f), thickness = 0.5.dp)
                                }
                            }
                        }
                    }

                    if (showPackages) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .fillMaxHeight()
                                .background(Color.White.copy(alpha = 0.16f))
                        )
                    }

                    // Channels Column
                    Column(
                        modifier = Modifier
                            .width(channelsWidth)
                            .fillMaxHeight()
                            .background(LiveOverlayDarkPanel)
                            .pointerInput(showPackages) {
                                detectHorizontalDragGestures { _, dragAmount ->
                                    if (dragAmount > 22f && !showPackages) {
                                        onExpandPackages()
                                    } else if (dragAmount < -22f && showPackages) {
                                        onCollapsePackages()
                                    }
                                }
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {}
                            .testTag("player_channels_overlay")
                    ) {
                        // Subtle top touch-friendly bar to toggle Packages even without a remote
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.55f))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        if (showPackages) LiveOrangeHighlight else Color.White.copy(alpha = 0.14f)
                                    )
                                    .clickable {
                                        if (showPackages) onCollapsePackages() else onExpandPackages()
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .testTag("player_packages_toggle_button"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = stringResource(R.string.packages_label),
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(R.string.packages_label),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            Text(
                                text = "${channels.size}",
                                fontFamily = OutfitFontFamily,
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                        }

                        if (showSearchBar) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = onSearchChange,
                                    singleLine = true,
                                    textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                                    cursorBrush = SolidColor(LiveOrangeHighlight),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("player_live_search_input")
                                )
                                if (searchQuery.isNotEmpty()) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = stringResource(R.string.clear_search),
                                        tint = Color.White,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { onSearchChange("") }
                                    )
                                }
                            }
                        }

                        LazyColumn(
                            contentPadding = PaddingValues(vertical = 2.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .focusRequester(channelsListFocusRequester)
                        ) {
                            itemsIndexed(
                                items = channels,
                                key = { _, ch -> ch.id }
                            ) { idx, channel ->
                                val isCurrent = channel.id == activeMedia.streamId
                                var rowFocused by remember { mutableStateOf(false) }
                                val numLabel = String.format("%03d", idx + 1)

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp)
                                        .background(
                                            when {
                                                rowFocused -> LiveOrangeFocused
                                                isCurrent -> LiveOrangeHighlight
                                                else -> Color.Transparent
                                            }
                                        )
                                        .onFocusChanged { rowFocused = it.isFocused }
                                        .focusable()
                                        .clickable { onSelectChannel(channel) }
                                        .padding(horizontal = 8.dp)
                                        .testTag("player_channel_row_${channel.id}"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = numLabel,
                                        fontFamily = OutfitFontFamily,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.White.copy(alpha = if (isCurrent || rowFocused) 1f else 0.85f),
                                        modifier = Modifier.width(34.dp)
                                    )

                                    Box(
                                        modifier = Modifier
                                            .width(42.dp)
                                            .height(26.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(Color.White.copy(alpha = 0.92f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (channel.icon.isNotBlank()) {
                                            AsyncImage(
                                                model = channel.icon,
                                                contentDescription = channel.name,
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(2.dp)
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Filled.LiveTv,
                                                contentDescription = channel.name,
                                                tint = Color(0xFF333333),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Text(
                                        text = channel.name,
                                        fontSize = 13.sp,
                                        fontWeight = if (isCurrent || rowFocused) FontWeight.Bold else FontWeight.Medium,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                HorizontalDivider(color = Color.White.copy(alpha = 0.08f), thickness = 0.5.dp)
                            }
                        }
                    }
                }

                // Right edge compact floating translucent vertical action dock (Search, EPG, Aspect, Tracks, Back)
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 10.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(LiveOverlayDarkPanel)
                        .border(0.75.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(6.dp))
                        .padding(vertical = 4.dp)
                        .testTag("player_right_dock"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onToggleSearch,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("player_dock_search")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = stringResource(R.string.search_button),
                            tint = if (showSearchBar) LiveOrangeHighlight else Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    IconButton(
                        onClick = onShowEpg,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("player_epg_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = stringResource(R.string.player_epg),
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleAspect,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("player_aspect_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AspectRatio,
                            contentDescription = stringResource(R.string.player_aspect),
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    IconButton(
                        onClick = onShowTracks,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("player_tracks_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Subtitles,
                            contentDescription = stringResource(R.string.player_tracks),
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("player_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}
