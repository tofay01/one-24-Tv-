package com.example.ui.screens

import android.net.Uri
import android.view.ViewGroup
import androidx.annotation.OptIn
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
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

    // Watchdog timer: advance quickly if codec cannot render (e.g. headless), otherwise let full intro finish
    LaunchedEffect(Unit) {
        delay(2200L)
        if (!videoRendering) {
            introCompleted = true
        } else {
            delay(12_800L)
            introCompleted = true
        }
    }

    LaunchedEffect(playerErrored) {
        if (playerErrored && !introCompleted) {
            delay(1200L)
            introCompleted = true
        }
    }

    LaunchedEffect(introCompleted, destination) {
        if (introCompleted && !navigated) {
            when (destination) {
                SplashDestination.ToLogin -> {
                    navigated = true
                    onNavigateToLogin()
                }
                SplashDestination.ToDashboard -> {
                    navigated = true
                    onNavigateToDashboard()
                }
                SplashDestination.Checking -> Unit
            }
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

    DisposableEffect(exoPlayer, lifecycleOwner) {
        if (exoPlayer == null) {
            onDispose { }
        } else {
            val listener = object : Player.Listener {
                override fun onRenderedFirstFrame() {
                    videoRendering = true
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
                    exoPlayer.stop()
                    exoPlayer.clearVideoSurface()
                    exoPlayer.release()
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
                    PlayerView(ctx).apply {
                        useController = false
                        setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                        setShutterBackgroundColor(android.graphics.Color.BLACK)
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                        keepScreenOn = true
                        isClickable = false
                        isFocusable = false
                        isFocusableInTouchMode = false
                        descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        player = exoPlayer
                    }
                },
                update = { view ->
                    if (view.player != exoPlayer) view.player = exoPlayer
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        OutlinedButton(
            onClick = { introCompleted = true },
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = ObsidianBackground.copy(alpha = 0.72f),
                contentColor = Color.White
            ),
            border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianBorder),
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(20.dp)
                .testTag("splash_skip_button")
        ) {
            Text(
                text = stringResource(R.string.skip_intro),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

