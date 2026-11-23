package com.example.ui.screens

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.net.Uri
import android.view.TextureView
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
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
import com.example.R
import com.example.ui.components.One24BrandMark
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.TextSecondary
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
    var navigated by remember { mutableStateOf(false) }
    var videoWidth by remember { mutableIntStateOf(1920) }
    var videoHeight by remember { mutableIntStateOf(1080) }
    var textureViewRef by remember { mutableStateOf<TextureView?>(null) }

    val logoScale = remember { Animatable(0.88f) }
    val logoAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        logoAlpha.animateTo(1f, animationSpec = tween(550, easing = FastOutSlowInEasing))
        logoScale.animateTo(1f, animationSpec = tween(650, easing = FastOutSlowInEasing))
    }

    // Watchdog timer: advance quickly if codec cannot render (e.g. headless), otherwise let full intro finish
    LaunchedEffect(Unit) {
        delay(4000L)
        if (!videoRendering) {
            introCompleted = true
        } else {
            delay(10_500L)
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
                // Never start decoding/playing before TextureView's SurfaceTexture is attached
                playWhenReady = false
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

                override fun onVideoSizeChanged(videoSize: VideoSize) {
                    if (videoSize.width > 0 && videoSize.height > 0) {
                        videoWidth = videoSize.width
                        videoHeight = videoSize.height
                        textureViewRef?.let { tv ->
                            applyFitVideoTransform(tv, videoSize.width, videoSize.height)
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
                    introCompleted = true
                }
            }
            val lifecycleObserver = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                        exoPlayer.pause()
                    }
                    Lifecycle.Event.ON_RESUME -> {
                        if (!introCompleted && textureViewRef?.isAvailable == true) {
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
                    textureViewRef?.let { exoPlayer.clearVideoTextureView(it) }
                    exoPlayer.clearVideoSurface()
                    exoPlayer.release()
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground)
            .testTag("splash_intro_root")
    ) {
        // Fallback visual canvas underneath video
        Image(
            painter = painterResource(id = R.drawable.one24_hero_banner_1795293568087),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (videoRendering) 0f else 0.5f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianBackground.copy(alpha = if (videoRendering) 0f else 0.5f),
                            ObsidianBackground.copy(alpha = if (videoRendering) 0f else 0.85f)
                        )
                    )
                )
        )

        if (exoPlayer != null) {
            AndroidView(
                factory = { ctx ->
                    TextureView(ctx).apply {
                        isOpaque = false
                        isFocusable = false
                        isFocusableInTouchMode = false
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        textureViewRef = this

                        val startPlaybackOnSurface = { tv: TextureView ->
                            exoPlayer.setVideoTextureView(tv)
                            applyFitVideoTransform(tv, videoWidth, videoHeight)
                            if (exoPlayer.playbackState == Player.STATE_IDLE) {
                                exoPlayer.prepare()
                            }
                            exoPlayer.playWhenReady = true
                        }

                        surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                            override fun onSurfaceTextureAvailable(
                                surface: SurfaceTexture,
                                width: Int,
                                height: Int
                            ) {
                                startPlaybackOnSurface(this@apply)
                            }

                            override fun onSurfaceTextureSizeChanged(
                                surface: SurfaceTexture,
                                width: Int,
                                height: Int
                            ) {
                                applyFitVideoTransform(this@apply, videoWidth, videoHeight)
                            }

                            override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
                                runCatching { exoPlayer.clearVideoTextureView(this@apply) }
                                return true
                            }

                            override fun onSurfaceTextureUpdated(surface: SurfaceTexture) = Unit
                        }

                        if (isAvailable) {
                            startPlaybackOnSurface(this)
                        }
                    }
                },
                update = { tv ->
                    textureViewRef = tv
                    applyFitVideoTransform(tv, videoWidth, videoHeight)
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Brand emblem shown cleanly before first video frame renders or as fallback
        if (!videoRendering) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .border(2.dp, CrimsonPrimary.copy(alpha = 0.6f), RoundedCornerShape(28.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_one24_icon),
                        contentDescription = stringResource(R.string.app_name),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
                One24BrandMark()
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.brand_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(22.dp))
                CircularProgressIndicator(
                    color = CrimsonPrimary,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(30.dp)
                )
            }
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

private fun applyFitVideoTransform(
    textureView: TextureView,
    videoWidth: Int,
    videoHeight: Int
) {
    val viewWidth = textureView.width.toFloat()
    val viewHeight = textureView.height.toFloat()
    if (viewWidth <= 0f || viewHeight <= 0f || videoWidth <= 0 || videoHeight <= 0) return

    val videoAspect = videoWidth.toFloat() / videoHeight.toFloat()
    val viewAspect = viewWidth / viewHeight

    val scaleX: Float
    val scaleY: Float
    if (videoAspect > viewAspect) {
        scaleX = 1f
        scaleY = (viewWidth / videoAspect) / viewHeight
    } else {
        scaleX = (viewHeight * videoAspect) / viewWidth
        scaleY = 1f
    }

    val matrix = Matrix()
    matrix.setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
    textureView.setTransform(matrix)
}
