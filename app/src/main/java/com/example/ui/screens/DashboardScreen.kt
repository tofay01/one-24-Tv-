package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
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
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.OutfitFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val LuxuryBgDeep = Color(0xFF070301)
private val LuxuryBgWarm = Color(0xFF211004)
private val GoldHighlight = Color(0xFFFFE59E)
private val GoldPrimary = Color(0xFFF5B951)
private val GoldBronze = Color(0xFFC87B24)
private val GoldDeep = Color(0xFF5C2F08)
private val BronzeCardSurface = Color(0xFF1E1106)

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
    val activeLocale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val expDateFormatted = remember(settings.accountDetails.expDateEpoch, unlimitedText, activeLocale) {
        val epoch = settings.accountDetails.expDateEpoch
        if (epoch <= 0L) {
            unlimitedText
        } else {
            runCatching {
                val sdf = SimpleDateFormat("MMMM dd, yyyy", activeLocale)
                sdf.format(Date(epoch * 1000L))
            }.getOrDefault(unlimitedText)
        }
    }

    Scaffold(
        containerColor = LuxuryBgDeep,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(LuxuryBgWarm, Color(0xFF110702), LuxuryBgDeep),
                        radius = 1350f
                    )
                )
        ) {
            // Luxury gold sweeping ribbons & golden dust particles across entire screen
            LuxuryGoldWavesBackground(modifier = Modifier.fillMaxSize())

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                val containerHeight = maxHeight
                val isWide = maxWidth >= 520.dp
                val tileSize = if (isWide) {
                    minOf(
                        (maxWidth * 0.58f - 32.dp) / 3f,
                        containerHeight * 0.42f,
                        152.dp
                    ).coerceAtLeast(92.dp)
                } else {
                    ((maxWidth - 44.dp) / 3f).coerceIn(88.dp, 118.dp)
                }
                val tileSpacing = if (isWide) 18.dp else 10.dp

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = containerHeight)
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 1. Luxury Top Bar (username left, white oNe + gold 24 centered, 3 gold circles right)
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = settings.credentials.profileName.ifBlank { settings.credentials.username },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.84f),
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .widthIn(max = 115.dp)
                            )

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
                                    letterSpacing = (-0.8).sp
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "24",
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = if (isWide) 26.sp else 21.sp,
                                    color = GoldPrimary
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.align(Alignment.CenterEnd)
                            ) {
                                GoldTopCircleButton(
                                    icon = Icons.Filled.AccessTime,
                                    contentDescription = stringResource(R.string.section_continue_watching),
                                    brightStyle = true,
                                    testTag = "dashboard_history_button",
                                    onClick = onOpenFavorites
                                )

                                GoldTopCircleButton(
                                    icon = Icons.Filled.AccountCircle,
                                    contentDescription = stringResource(R.string.section_account),
                                    brightStyle = false,
                                    testTag = "dashboard_account_pill",
                                    onClick = onOpenAccount
                                )

                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                colors = listOf(Color(0xFF4A280A), Color(0xFF190C02))
                                            )
                                        )
                                        .border(1.5.dp, GoldBronze, CircleShape)
                                        .clickable(enabled = !isRefreshing, onClick = onRefreshClick)
                                        .testTag("dashboard_refresh_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isRefreshing) {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.dp,
                                            color = GoldPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.Refresh,
                                            contentDescription = stringResource(R.string.action_refresh),
                                            tint = GoldPrimary,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = isRefreshing) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(BronzeCardSurface.copy(alpha = 0.92f))
                                .border(1.dp, GoldBronze.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.refreshing_content),
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldHighlight
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth(),
                                color = GoldPrimary,
                                trackColor = GoldDeep
                            )
                        }
                    }

                    // 2. Center 3 Compact Gold-Rimmed Illustrated Cards
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = if (isWide) 24.dp else 10.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(tileSpacing, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LuxuryCategoryTile(
                                    title = stringResource(R.string.tile_live_tv),
                                    drawableRes = R.drawable.img_gold_tile_tv,
                                    backdropColor = Color(0xFF0E7A6D),
                                    isCompact = !isWide,
                                    defaultHighlight = false,
                                    testTag = "card_live_tv",
                                    onClick = { onOpenCatalog(MediaContentType.LIVE) },
                                    modifier = Modifier.size(tileSize)
                                )
                                LuxuryCategoryTile(
                                    title = stringResource(R.string.section_movies),
                                    drawableRes = R.drawable.img_gold_tile_movies,
                                    backdropColor = Color(0xFFD99526),
                                    isCompact = !isWide,
                                    defaultHighlight = true,
                                    testTag = "card_movies",
                                    onClick = { onOpenCatalog(MediaContentType.VOD) },
                                    modifier = Modifier.size(tileSize)
                                )
                                LuxuryCategoryTile(
                                    title = stringResource(R.string.section_series),
                                    drawableRes = R.drawable.img_gold_tile_series,
                                    backdropColor = Color(0xFFA82114),
                                    isCompact = !isWide,
                                    defaultHighlight = false,
                                    testTag = "card_series",
                                    onClick = { onOpenCatalog(MediaContentType.SERIES) },
                                    modifier = Modifier.size(tileSize)
                                )
                            }
                        }

                        if (settings.lastChannelId.isNotBlank() && settings.lastChannelName.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = BronzeCardSurface.copy(alpha = 0.88f),
                                modifier = Modifier
                                    .widthIn(max = 380.dp)
                                    .border(1.dp, GoldPrimary.copy(alpha = 0.55f), RoundedCornerShape(50))
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onResumeLastChannel)
                                    .testTag("dashboard_resume_last_channel")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (settings.lastChannelIcon.isNotBlank()) {
                                        AsyncImage(
                                            model = settings.lastChannelIcon,
                                            contentDescription = settings.lastChannelName,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(RoundedCornerShape(5.dp))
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
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = stringResource(R.string.play_now),
                                        tint = GoldHighlight,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 3. Luxury Bottom Bar (Favorites & Logout left, Gold-lined Expire center, Gold Settings cog right)
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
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
                                        tint = GoldPrimary.copy(alpha = 0.9f),
                                        modifier = Modifier.size(21.dp)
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
                                        tint = Color.White.copy(alpha = 0.72f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            // Center Expire label flanked by golden hairline + dot endcaps
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(horizontal = 72.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onOpenAccount)
                                    .padding(horizontal = 6.dp, vertical = 6.dp)
                                    .testTag("card_account")
                            ) {
                                if (isWide) {
                                    GoldLineWithDot(leftDot = false, modifier = Modifier.width(68.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                }
                                Text(
                                    text = "${stringResource(R.string.expire_prefix)} $expDateFormatted",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.94f),
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (isWide) {
                                    Spacer(modifier = Modifier.width(10.dp))
                                    GoldLineWithDot(leftDot = true, modifier = Modifier.width(68.dp))
                                }
                            }

                            // Bottom-right glossy golden circular Settings button
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .minimumInteractiveComponentSize()
                                    .size(44.dp)
                                    .shadow(8.dp, CircleShape, ambientColor = GoldPrimary, spotColor = GoldPrimary)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(GoldPrimary, GoldBronze, Color(0xFF6B3A0E))
                                        )
                                    )
                                    .border(1.5.dp, GoldHighlight, CircleShape)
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
private fun GoldLineWithDot(
    leftDot: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leftDot) {
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(GoldHighlight)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(GoldPrimary, Color.Transparent)
                        )
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, GoldPrimary)
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(GoldHighlight)
            )
        }
    }
}

@Composable
private fun GoldTopCircleButton(
    icon: ImageVector,
    contentDescription: String,
    brightStyle: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val bgBrush = if (brightStyle) {
        Brush.radialGradient(colors = listOf(GoldPrimary, GoldBronze, Color(0xFF63340B)))
    } else {
        Brush.radialGradient(colors = listOf(Color(0xFF5A310B), Color(0xFF211104)))
    }
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(bgBrush)
            .border(
                width = 1.5.dp,
                color = if (brightStyle) GoldHighlight else GoldBronze,
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (brightStyle) Color.White else GoldHighlight,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun LuxuryCategoryTile(
    title: String,
    drawableRes: Int,
    backdropColor: Color,
    isCompact: Boolean,
    defaultHighlight: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val activeGlow = isFocused || defaultHighlight
    val scale by animateFloatAsState(targetValue = if (isFocused) 1.07f else 1f, label = "gold_tile_scale")
    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .scale(scale)
            .then(
                if (activeGlow) {
                    Modifier.shadow(
                        elevation = if (isFocused) 20.dp else 12.dp,
                        shape = shape,
                        ambientColor = GoldHighlight,
                        spotColor = GoldPrimary
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .background(backdropColor)
            .border(
                width = if (isFocused) 3.dp else if (defaultHighlight) 2.dp else 1.25.dp,
                brush = Brush.linearGradient(
                    colors = if (activeGlow) {
                        listOf(GoldHighlight, GoldPrimary, GoldHighlight)
                    } else {
                        listOf(GoldPrimary.copy(alpha = 0.85f), GoldDeep, GoldBronze)
                    }
                ),
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .testTag(testTag)
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (isCompact) 24.dp else 30.dp)
        )

        // Dark translucent glossy curved caption strip at the bottom
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(if (isCompact) 32.dp else 40.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val curvePath = Path().apply {
                    moveTo(0f, h * 0.16f)
                    quadraticTo(w * 0.5f, -h * 0.14f, w, h * 0.16f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(
                    path = curvePath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF3A200B).copy(alpha = 0.90f),
                            Color(0xFF150A02).copy(alpha = 0.96f)
                        )
                    )
                )
                val rimPath = Path().apply {
                    moveTo(0f, h * 0.16f)
                    quadraticTo(w * 0.5f, -h * 0.14f, w, h * 0.16f)
                }
                drawPath(
                    path = rimPath,
                    color = GoldPrimary.copy(alpha = 0.55f),
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = title,
                        fontSize = if (isCompact) 11.5.sp else 13.5.sp,
                        lineHeight = if (isCompact) 14.sp else 16.sp,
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
}

@Composable
private fun LuxuryGoldWavesBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Upper sweeping golden wave ribbon
        val topRibbonFill = Path().apply {
            moveTo(0f, h * 0.21f)
            cubicTo(w * 0.20f, h * 0.08f, w * 0.36f, h * 0.25f, w * 0.54f, h * 0.18f)
            cubicTo(w * 0.72f, h * 0.11f, w * 0.88f, h * 0.16f, w, h * 0.26f)
            lineTo(w, h * 0.30f)
            cubicTo(w * 0.84f, h * 0.20f, w * 0.70f, h * 0.16f, w * 0.52f, h * 0.23f)
            cubicTo(w * 0.34f, h * 0.30f, w * 0.18f, h * 0.13f, 0f, h * 0.26f)
            close()
        }
        drawPath(
            path = topRibbonFill,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    GoldDeep.copy(alpha = 0.28f),
                    GoldBronze.copy(alpha = 0.38f),
                    GoldPrimary.copy(alpha = 0.22f),
                    GoldBronze.copy(alpha = 0.42f),
                    GoldDeep.copy(alpha = 0.24f)
                )
            )
        )

        val topStrokePath = Path().apply {
            moveTo(0f, h * 0.21f)
            cubicTo(w * 0.20f, h * 0.08f, w * 0.36f, h * 0.25f, w * 0.54f, h * 0.18f)
            cubicTo(w * 0.72f, h * 0.11f, w * 0.88f, h * 0.16f, w, h * 0.26f)
        }
        drawPath(
            path = topStrokePath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    GoldBronze.copy(alpha = 0.4f),
                    GoldHighlight.copy(alpha = 0.9f),
                    GoldBronze.copy(alpha = 0.4f),
                    GoldPrimary.copy(alpha = 0.8f),
                    GoldBronze.copy(alpha = 0.3f)
                )
            ),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )

        // Lower sweeping golden silk waves framing bottom bar
        val bottomRibbonFill = Path().apply {
            moveTo(0f, h * 0.78f)
            cubicTo(w * 0.24f, h * 0.90f, w * 0.44f, h * 0.82f, w * 0.68f, h * 0.79f)
            cubicTo(w * 0.84f, h * 0.77f, w * 0.92f, h * 0.65f, w, h * 0.60f)
            lineTo(w, h * 0.68f)
            cubicTo(w * 0.90f, h * 0.74f, w * 0.80f, h * 0.84f, w * 0.62f, h * 0.86f)
            cubicTo(w * 0.38f, h * 0.88f, w * 0.18f, h * 0.96f, 0f, h * 0.85f)
            close()
        }
        drawPath(
            path = bottomRibbonFill,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    GoldBronze.copy(alpha = 0.32f),
                    GoldDeep.copy(alpha = 0.24f),
                    GoldPrimary.copy(alpha = 0.38f),
                    GoldBronze.copy(alpha = 0.46f)
                )
            )
        )

        val bottomStroke1 = Path().apply {
            moveTo(0f, h * 0.78f)
            cubicTo(w * 0.24f, h * 0.90f, w * 0.44f, h * 0.82f, w * 0.68f, h * 0.79f)
            cubicTo(w * 0.84f, h * 0.77f, w * 0.92f, h * 0.65f, w, h * 0.60f)
        }
        drawPath(
            path = bottomStroke1,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    GoldPrimary.copy(alpha = 0.75f),
                    GoldBronze.copy(alpha = 0.4f),
                    GoldHighlight.copy(alpha = 0.92f),
                    GoldPrimary.copy(alpha = 0.7f)
                )
            ),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )

        val bottomStroke2 = Path().apply {
            moveTo(0f, h * 0.89f)
            cubicTo(w * 0.28f, h * 0.84f, w * 0.56f, h * 0.96f, w, h * 0.88f)
        }
        drawPath(
            path = bottomStroke2,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    GoldBronze.copy(alpha = 0.3f),
                    GoldHighlight.copy(alpha = 0.8f),
                    GoldBronze.copy(alpha = 0.4f)
                )
            ),
            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
        )

        // Subtle golden glitter / dust dots on lower-left and upper-right
        val dustOffsets = listOf(
            Offset(0.05f, 0.54f), Offset(0.08f, 0.59f), Offset(0.11f, 0.63f), Offset(0.04f, 0.67f),
            Offset(0.13f, 0.71f), Offset(0.07f, 0.74f), Offset(0.16f, 0.76f), Offset(0.09f, 0.49f),
            Offset(0.86f, 0.26f), Offset(0.90f, 0.30f), Offset(0.94f, 0.34f), Offset(0.88f, 0.38f),
            Offset(0.95f, 0.42f), Offset(0.82f, 0.22f), Offset(0.92f, 0.25f), Offset(0.96f, 0.48f)
        )
        dustOffsets.forEachIndexed { idx, rel ->
            drawCircle(
                color = if (idx % 2 == 0) GoldHighlight.copy(alpha = 0.48f) else GoldPrimary.copy(alpha = 0.35f),
                radius = if (idx % 3 == 0) 2.dp.toPx() else 1.3.dp.toPx(),
                center = Offset(w * rel.x, h * rel.y)
            )
        }
    }
}
