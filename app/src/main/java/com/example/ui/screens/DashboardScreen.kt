package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.UserSettings
import com.example.domain.model.MediaContentType
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ClassicBlackBg = Color(0xFF04060A)
private val NeonCyanCore = Color(0xFF7BE3FF)
private val NeonCyanMid = Color(0xFF00AEFF)
private val NeonBlueGlow = Color(0xFF0066FF)
private val MintSettingsGreen = Color(0xFF23B59B)

@Composable
fun DashboardScreen(
    settings: UserSettings,
    liveCount: Int,
    vodCount: Int,
    seriesCount: Int,
    favoritesCount: Int,
    historyCount: Int,
    isRefreshing: Boolean,
    refreshMessage: String?,
    onConsumeRefreshMessage: () -> Unit,
    onOpenCatalog: (MediaContentType) -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenSettings: () -> Unit,
    onRefreshClick: () -> Unit,
    onResumeLastChannel: () -> Unit,
    onLogoutConfirm: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(refreshMessage) {
        if (refreshMessage != null) {
            snackbarHostState.showSnackbar(refreshMessage)
            onConsumeRefreshMessage()
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(stringResource(R.string.logout_confirm_title)) },
            text = { Text(stringResource(R.string.logout_confirm_msg)) },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogoutConfirm()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                    modifier = Modifier.testTag("dashboard_confirm_logout_button")
                ) {
                    Text(stringResource(R.string.confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    val unlimitedText = stringResource(R.string.unlimited_label)
    val expDateFormatted = remember(settings.accountDetails.expDateEpoch, unlimitedText) {
        val epoch = settings.accountDetails.expDateEpoch
        if (epoch <= 0L) {
            unlimitedText
        } else {
            runCatching {
                val sdf = SimpleDateFormat("MMMM dd, yyyy", Locale.forLanguageTag("ar"))
                sdf.format(Date(epoch * 1000L))
            }.getOrDefault(unlimitedText)
        }
    }

    Scaffold(
        containerColor = ClassicBlackBg,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF0A1424), ClassicBlackBg),
                        radius = 1200f
                    )
                )
                .padding(innerPadding)
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWide = maxWidth >= 520.dp

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 10.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 1. Classic Top Bar (subtle user left, centered white oNe 24 logo, 3 circular buttons right)
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                        ) {
                            // Top-left subtle user label
                            Text(
                                text = settings.credentials.profileName.ifBlank { settings.credentials.username },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary.copy(alpha = 0.75f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .widthIn(max = 110.dp)
                            )

                            // Top-center bold white "oNe 24" logo
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.align(Alignment.Center)
                            ) {
                                Text(
                                    text = "oNe",
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = if (isWide) 28.sp else 23.sp,
                                    color = Color.White,
                                    letterSpacing = (-0.5).sp
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "24",
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = if (isWide) 25.sp else 21.sp,
                                    color = Color.White
                                )
                            }

                            // Top-right 3 signature circular icon buttons
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.align(Alignment.CenterEnd)
                            ) {
                                TopCircleActionButton(
                                    icon = Icons.Filled.AccessTime,
                                    contentDescription = stringResource(R.string.section_continue_watching),
                                    ringColor = Color(0xFFDC3545),
                                    fillColor = Color(0xFF280D11),
                                    iconTint = Color.White,
                                    testTag = "dashboard_history_button",
                                    onClick = onOpenFavorites
                                )

                                TopCircleActionButton(
                                    icon = Icons.Filled.AccountCircle,
                                    contentDescription = stringResource(R.string.section_account),
                                    ringColor = Color(0xFFF3D58D),
                                    fillColor = Color(0xFF2D2411),
                                    iconTint = Color(0xFFFDE68A),
                                    testTag = "dashboard_account_pill",
                                    onClick = onOpenAccount
                                )

                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF261E0A))
                                        .border(2.dp, Color(0xFFFBBF24), CircleShape)
                                        .clickable(enabled = !isRefreshing, onClick = onRefreshClick)
                                        .testTag("dashboard_refresh_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isRefreshing) {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.dp,
                                            color = Color(0xFFFBBF24),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.Refresh,
                                            contentDescription = stringResource(R.string.action_refresh),
                                            tint = Color(0xFFFBBF24),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Refresh progress strip
                    AnimatedVisibility(visible = isRefreshing) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(ObsidianCard)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.refreshing_content),
                                style = MaterialTheme.typography.labelMedium,
                                color = AmberGold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth(),
                                color = NeonCyanMid
                            )
                        }
                    }

                    // 2. Signature Glowing Blue Wave Frame enclosing the 3 Iconic Cards
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        GlowingBlueWaveFrame(
                            modifier = Modifier
                                .matchParentSize()
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = if (isWide) 32.dp else 16.dp, vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                if (isWide) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .widthIn(max = 760.dp),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        ClassicIllustratedTile(
                                            title = stringResource(R.string.section_live_tv),
                                            drawableRes = R.drawable.img_tile_live_tv_1795347237019,
                                            accentColor = Color(0xFF48A8B3),
                                            count = liveCount,
                                            testTag = "card_live_tv",
                                            onClick = { onOpenCatalog(MediaContentType.LIVE) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(0.95f)
                                        )
                                        ClassicIllustratedTile(
                                            title = stringResource(R.string.section_movies),
                                            drawableRes = R.drawable.img_tile_movies_1795347236951,
                                            accentColor = Color(0xFFE8C149),
                                            count = vodCount,
                                            testTag = "card_movies",
                                            onClick = { onOpenCatalog(MediaContentType.VOD) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(0.95f)
                                        )
                                        ClassicIllustratedTile(
                                            title = stringResource(R.string.section_series),
                                            drawableRes = R.drawable.img_tile_series_1795347238759,
                                            accentColor = Color(0xFFC1362C),
                                            count = seriesCount,
                                            testTag = "card_series",
                                            onClick = { onOpenCatalog(MediaContentType.SERIES) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(0.95f)
                                        )
                                    }
                                } else {
                                    // Portrait phone: crisp 2-over-1 layout inside the glowing blue frame
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            ClassicIllustratedTile(
                                                title = stringResource(R.string.section_live_tv),
                                                drawableRes = R.drawable.img_tile_live_tv_1795347237019,
                                                accentColor = Color(0xFF48A8B3),
                                                count = liveCount,
                                                testTag = "card_live_tv",
                                                onClick = { onOpenCatalog(MediaContentType.LIVE) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(0.95f)
                                            )
                                            ClassicIllustratedTile(
                                                title = stringResource(R.string.section_movies),
                                                drawableRes = R.drawable.img_tile_movies_1795347236951,
                                                accentColor = Color(0xFFE8C149),
                                                count = vodCount,
                                                testTag = "card_movies",
                                                onClick = { onOpenCatalog(MediaContentType.VOD) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(0.95f)
                                            )
                                        }
                                        ClassicIllustratedTile(
                                            title = stringResource(R.string.section_series),
                                            drawableRes = R.drawable.img_tile_series_1795347238759,
                                            accentColor = Color(0xFFC1362C),
                                            count = seriesCount,
                                            testTag = "card_series",
                                            onClick = { onOpenCatalog(MediaContentType.SERIES) },
                                            modifier = Modifier
                                                .fillMaxWidth(0.5f)
                                                .aspectRatio(0.95f)
                                        )
                                    }
                                }
                            }

                            if (settings.lastChannelId.isNotBlank() && settings.lastChannelName.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = ObsidianSurfaceElevated.copy(alpha = 0.9f),
                                    modifier = Modifier
                                        .widthIn(max = 460.dp)
                                        .border(1.dp, NeonCyanMid.copy(alpha = 0.45f), RoundedCornerShape(50))
                                        .clip(RoundedCornerShape(50))
                                        .clickable(onClick = onResumeLastChannel)
                                        .testTag("dashboard_resume_last_channel")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (settings.lastChannelIcon.isNotBlank()) {
                                            AsyncImage(
                                                model = settings.lastChannelIcon,
                                                contentDescription = settings.lastChannelName,
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier
                                                    .size(26.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                        }
                                        Text(
                                            text = "${stringResource(R.string.continue_last_channel)}: ${settings.lastChannelName}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = stringResource(R.string.play_now),
                                            tint = NeonCyanCore,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3. Classic Bottom Bar (Favorites/Logout left, Expire center, Mint Green Settings right)
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.align(Alignment.CenterStart)
                            ) {
                                IconButton(
                                    onClick = onOpenFavorites,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("card_favorites")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Favorite,
                                        contentDescription = "${stringResource(R.string.section_favorites)} (${favoritesCount + historyCount})",
                                        tint = Color(0xFFF43F5E),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                IconButton(
                                    onClick = { showLogoutDialog = true },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("dashboard_logout_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Logout,
                                        contentDescription = stringResource(R.string.dashboard_logout),
                                        tint = TextSecondary,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }

                            Text(
                                text = "${stringResource(R.string.expire_prefix)} $expDateFormatted",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .clickable(onClick = onOpenAccount)
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                    .testTag("card_account")
                            )

                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .minimumInteractiveComponentSize()
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MintSettingsGreen)
                                    .border(1.5.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                                    .clickable(onClick = onOpenSettings)
                                    .testTag("dashboard_settings_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Settings,
                                    contentDescription = stringResource(R.string.section_settings),
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopCircleActionButton(
    icon: ImageVector,
    contentDescription: String,
    ringColor: Color,
    fillColor: Color,
    iconTint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(fillColor)
            .border(2.dp, ringColor, CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun ClassicIllustratedTile(
    title: String,
    drawableRes: Int,
    accentColor: Color,
    count: Int,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(targetValue = if (isFocused) 1.04f else 1f, label = "tile_scale")

    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(8.dp))
            .background(accentColor)
            .border(
                width = if (isFocused) 3.dp else 1.5.dp,
                color = if (isFocused) Color.White else ObsidianBorder.copy(alpha = 0.7f),
                shape = RoundedCornerShape(8.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        if (count > 0) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.58f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
            ) {
                Text(
                    text = "$count",
                    fontFamily = OutfitFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
        }

        // Signature dark semi-transparent caption bar at bottom
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.68f))
                .padding(horizontal = 6.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun GlowingBlueWaveFrame(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Top glowing curve: stays higher in the center, curves down near left/right edges
        val topPath = Path().apply {
            moveTo(0f, h * 0.24f)
            cubicTo(
                w * 0.14f, h * 0.24f,
                w * 0.16f, h * 0.04f,
                w * 0.30f, h * 0.04f
            )
            lineTo(w * 0.70f, h * 0.04f)
            cubicTo(
                w * 0.84f, h * 0.04f,
                w * 0.86f, h * 0.24f,
                w, h * 0.24f
            )
        }

        // Bottom glowing curve: symmetric mirror below the 3 cards
        val bottomPath = Path().apply {
            moveTo(0f, h * 0.76f)
            cubicTo(
                w * 0.14f, h * 0.76f,
                w * 0.16f, h * 0.96f,
                w * 0.30f, h * 0.96f
            )
            lineTo(w * 0.70f, h * 0.96f)
            cubicTo(
                w * 0.84f, h * 0.96f,
                w * 0.86f, h * 0.76f,
                w, h * 0.76f
            )
        }

        val glowBrush = Brush.horizontalGradient(
            colors = listOf(
                NeonBlueGlow.copy(alpha = 0.08f),
                NeonBlueGlow.copy(alpha = 0.45f),
                NeonCyanMid.copy(alpha = 0.55f),
                NeonBlueGlow.copy(alpha = 0.45f),
                NeonBlueGlow.copy(alpha = 0.08f)
            )
        )
        val midBrush = Brush.horizontalGradient(
            colors = listOf(
                NeonBlueGlow.copy(alpha = 0.15f),
                NeonCyanMid,
                NeonCyanCore,
                NeonCyanMid,
                NeonBlueGlow.copy(alpha = 0.15f)
            )
        )
        val coreBrush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                NeonCyanCore,
                Color.White.copy(alpha = 0.92f),
                NeonCyanCore,
                Color.Transparent
            )
        )

        listOf(topPath, bottomPath).forEach { path ->
            drawPath(
                path = path,
                brush = glowBrush,
                style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
            )
            drawPath(
                path = path,
                brush = midBrush,
                style = Stroke(width = 5.5.dp.toPx(), cap = StrokeCap.Round)
            )
            drawPath(
                path = path,
                brush = coreBrush,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}
