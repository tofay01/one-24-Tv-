package com.example.ui.screens

import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.TextureView
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import com.example.R
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianBorder
import com.example.ui.viewmodel.SplashDestination
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
fun SplashIntroScreen(
    destination: SplashDestination,
    onNavigateToLogin: () -> Unit,
    onNavigateToDashboard: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var introCompleted by remember { mutableStateOf(false) }
    var videoRendering by remember { mutableStateOf(false) }
    var playerErrored by remember { mutableStateOf(false) }
    var navigated by remember { mutableStateOf(false) }
    var videoAspectRatio by remember { mutableFloatStateOf(16f / 9f) }

    // TextureView participates directly in Compose hardware-layer compositing so the final intro
    // frames scale & dissolve cleanly into the main UI with zero SurfaceView black-flash gap.
    val skipButtonAlpha by animateFloatAsState(
        targetValue = if (introCompleted) 0f else 1f,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "skip_button_alpha"
    )
    val videoRevealAlpha by animateFloatAsState(
        targetValue = if (videoRendering) 1f else 0f,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "intro_video_reveal"
    )

    // Fast watchdog timer: advance promptly if codec cannot render (e.g. headless), otherwise let intro finish
    LaunchedEffect(Unit) {
        delay(1_400L)
        if (!videoRendering) {
            introCompleted = true
        } else {
            delay(13_600L)
            introCompleted = true
        }
    }

    LaunchedEffect(playerErrored) {
        if (playerErrored && !introCompleted) {
            delay(350L)
            introCompleted = true
        }
    }

    val exoPlayer = remember(context) {
        runCatching {
            ExoPlayer.Builder(context.applicationContext).build().apply {
                val introUri = Uri.parse("android.resource://${context.packageName}/${R.raw.intro}")
                setMediaItem(MediaItem.fromUri(introUri))
                volume = 1f
                repeatMode = Player.REPEAT_MODE_OFF
                playWhenReady = true
                prepare()
            }
        }.getOrNull()
    }

    // Begin cross-dissolve slightly before trailing black frames at the very end of the intro video
    LaunchedEffect(exoPlayer, videoRendering, introCompleted) {
        if (exoPlayer == null || !videoRendering || introCompleted) return@LaunchedEffect
        while (!introCompleted) {
            val dur = exoPlayer.duration
            val pos = exoPlayer.currentPosition
            if (dur > 600L && pos >= dur - 220L) {
                introCompleted = true
                break
            }
            delay(45L)
        }
    }

    LaunchedEffect(introCompleted, destination) {
        if (introCompleted && !navigated && destination != SplashDestination.Checking) {
            navigated = true
            exoPlayer?.let { player ->
                runCatching { player.volume = 0.25f }
            }
            when (destination) {
                SplashDestination.ToLogin -> onNavigateToLogin()
                SplashDestination.ToDashboard -> onNavigateToDashboard()
                SplashDestination.Checking -> Unit
            }
        }
    }

    DisposableEffect(exoPlayer, lifecycleOwner) {
        if (exoPlayer == null) {
            onDispose { }
        } else {
            val listener = object : Player.Listener {
                override fun onRenderedFirstFrame() {
                    videoRendering = true
                }

                override fun onVideoSizeChanged(videoSize: VideoSize) {
                    if (videoSize.width > 0 && videoSize.height > 0) {
                        val ratio = (videoSize.width * videoSize.pixelWidthHeightRatio) / videoSize.height.toFloat()
                        if (ratio > 0f && !ratio.isNaN()) {
                            videoAspectRatio = ratio
                        }
                    }
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) {
                        introCompleted = true
                    }
                }

                override fun onPlayerError(error: PlaybackException) {
                    videoRendering = false
                    playerErrored = true
                }
            }
            val lifecycleObserver = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                        exoPlayer.pause()
                    }
                    Lifecycle.Event.ON_RESUME -> {
                        if (!introCompleted) {
                            exoPlayer.playWhenReady = true
                        }
                    }
                    else -> Unit
                }
            }
            exoPlayer.addListener(listener)
            lifecycleOwner.lifecycle.addObserver(lifecycleObserver)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
                exoPlayer.removeListener(listener)
                runCatching {
                    exoPlayer.volume = 0f
                    exoPlayer.playWhenReady = false
                    exoPlayer.setVideoTextureView(null)
                }
                // Release decoder asynchronously right after the transition frame commits so
                // incoming Dashboard/Login UI animates cleanly at 60fps without teardown jank.
                Handler(Looper.getMainLooper()).post {
                    runCatching {
                        exoPlayer.stop()
                        exoPlayer.release()
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("splash_intro_root")
    ) {
        if (exoPlayer != null) {
            AndroidView(
                factory = { ctx ->
                    val textureView = TextureView(ctx).apply {
                        isOpaque = true
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            Gravity.CENTER
                        )
                    }
                    AspectRatioFrameLayout(ctx).apply {
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                        setAspectRatio(videoAspectRatio)
                        keepScreenOn = true
                        isClickable = false
                        isFocusable = false
                        isFocusableInTouchMode = false
                        descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        addView(textureView)
                        tag = textureView
                        exoPlayer.setVideoTextureView(textureView)
                    }
                },
                update = { container ->
                    container.setAspectRatio(videoAspectRatio)
                    val tv = container.tag as? TextureView
                    if (tv != null) {
                        exoPlayer.setVideoTextureView(tv)
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = videoRevealAlpha }
            )
        }

        // Subtle obsidian/gold edge vignette so skip pill stays crisp over bright frames
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.72f to Color.Transparent,
                        1.0f to Color(0x99070402)
                    )
                )
        )

        OutlinedButton(
            onClick = { introCompleted = true },
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = ObsidianBackground.copy(alpha = 0.72f),
                contentColor = Color.White
            ),
            border = BorderStroke(1.dp, ObsidianBorder),
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(20.dp)
                .graphicsLayer { alpha = skipButtonAlpha }
                .testTag("splash_skip_button")
        ) {
            Text(
                text = stringResource(R.string.skip_intro),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
