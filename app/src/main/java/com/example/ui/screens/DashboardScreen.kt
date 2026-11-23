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
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Mail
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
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

private val NavyMidnightDeep = Color(0xFF040A14)
private val NavyMidnightCenter = Color(0xFF0A1629)
private val LuxuryBgDeep = Color(0xFF070402)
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
    var selectedTileIndex by remember { mutableIntStateOf(0) }
    val tileFocusRequesters = remember { List(3) { FocusRequester() } }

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
        containerColor = NavyMidnightDeep,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(NavyMidnightCenter, NavyMidnightDeep, LuxuryBgDeep),
                        radius = 1500f
                    )
                )
        ) {
            LuxuryNavyGoldWavesBackground(modifier = Modifier.fillMaxSize())

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                val containerHeight = maxHeight
                val isWide = maxWidth >= 520.dp
                val arrowSize = if (isWide) 40.dp else 28.dp
                val tileSpacing = if (isWide) 20.dp else 8.dp
                val tileWidth = if (isWide) {
                    minOf(
                        (maxWidth * 0.72f - 40.dp) / 3f,
                        containerHeight * 0.45f,
                        216.dp
                    ).coerceAtLeast(118.dp)
                } else {
                    ((maxWidth - 88.dp) / 3f).coerceIn(82.dp, 120.dp)
                }
                val tileHeight = tileWidth * (if (isWide) 0.90f else 0.96f)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = containerHeight)
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 1. Luxury Top Bar: no server label, centered uppercase ONE 24 TV, 3 golden circle icons right
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(
                                        SpanStyle(
                                            color = Color.White,
                                            fontWeight = FontWeight.Black
                                        )
                                    ) {
                                        append("ONE ")
                                    }
                                    withStyle(
                                        SpanStyle(
                                            color = GoldPrimary,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    ) {
                                        append("24")
                                    }
                                    withStyle(
                                        SpanStyle(
                                            color = Color.White,
                                            fontWeight = FontWeight.Black
                                        )
                                    ) {
                                        append(" TV")
                                    }
                                },
                                fontFamily = OutfitFontFamily,
                                fontSize = if (isWide) 28.sp else 22.sp,
                                letterSpacing = 1.sp,
                                maxLines = 1,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .testTag("dashboard_brand_title")
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(if (isWide) 10.dp else 6.dp),
                                modifier = Modifier.align(Alignment.CenterEnd)
                            ) {
                                GoldTopCircleButton(
                                    icon = Icons.Filled.AccessTime,
                                    contentDescription = stringResource(R.string.section_continue_watching),
                                    brightStyle = false,
                                    buttonSize = if (isWide) 38.dp else 32.dp,
                                    testTag = "dashboard_history_button",
                                    onClick = onOpenFavorites
                                )

                                GoldTopCircleButton(
                                    icon = Icons.Filled.Mail,
                                    contentDescription = stringResource(R.string.section_account),
                                    brightStyle = true,
                                    buttonSize = if (isWide) 38.dp else 32.dp,
                                    testTag = "dashboard_account_pill",
                                    onClick = onOpenAccount
                                )

                                val refreshCircleSize = if (isWide) 38.dp else 32.dp
                                Box(
                                    modifier = Modifier
                                        .size(refreshCircleSize)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                colors = listOf(Color(0xFF4F2B0B), Color(0xFF1A0D03))
                                            )
                                        )
                                        .border(1.5.dp, GoldPrimary, CircleShape)
                                        .clickable(enabled = !isRefreshing, onClick = onRefreshClick)
                                        .testTag("dashboard_refresh_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isRefreshing) {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.dp,
                                            color = GoldHighlight,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.Refresh,
                                            contentDescription = stringResource(R.string.action_refresh),
                                            tint = GoldHighlight,
                                            modifier = Modifier.size(if (isWide) 20.dp else 17.dp)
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

                    // 2. Center Carousel: Left Chevron + 3 Rounded-Oval Medallions + Right Chevron + Downward Triangle
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = if (isWide) 18.dp else 6.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                CarouselArrowButton(
                                    icon = Icons.Filled.ChevronLeft,
                                    contentDescription = stringResource(R.string.back),
                                    size = arrowSize,
                                    testTag = "dashboard_prev_tile_button",
                                    onClick = {
                                        val prev = (selectedTileIndex + 2) % 3
                                        selectedTileIndex = prev
                                        runCatching { tileFocusRequesters[prev].requestFocus() }
                                    }
                                )

                                Spacer(modifier = Modifier.width(if (isWide) 14.dp else 6.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(tileSpacing, Alignment.CenterHorizontally),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    LuxuryMedallionTile(
                                        title = stringResource(R.string.tile_live_tv),
                                        drawableRes = R.drawable.img_tile_v2_tv,
                                        isCompact = !isWide,
                                        isSelected = selectedTileIndex == 0,
                                        focusRequester = tileFocusRequesters[0],
                                        onFocused = { selectedTileIndex = 0 },
                                        testTag = "card_live_tv",
                                        onClick = {
                                            selectedTileIndex = 0
                                            onOpenCatalog(MediaContentType.LIVE)
                                        },
                                        tileWidth = tileWidth,
                                        tileHeight = tileHeight
                                    )
                                    LuxuryMedallionTile(
                                        title = stringResource(R.string.section_movies),
                                        drawableRes = R.drawable.img_tile_v2_movies,
                                        isCompact = !isWide,
                                        isSelected = selectedTileIndex == 1,
                                        focusRequester = tileFocusRequesters[1],
                                        onFocused = { selectedTileIndex = 1 },
                                        testTag = "card_movies",
                                        onClick = {
                                            selectedTileIndex = 1
                                            onOpenCatalog(MediaContentType.VOD)
                                        },
                                        tileWidth = tileWidth,
                                        tileHeight = tileHeight
                                    )
                                    LuxuryMedallionTile(
                                        title = stringResource(R.string.section_series),
                                        drawableRes = R.drawable.img_tile_v2_series,
                                        isCompact = !isWide,
                                        isSelected = selectedTileIndex == 2,
                                        focusRequester = tileFocusRequesters[2],
                                        onFocused = { selectedTileIndex = 2 },
                                        testTag = "card_series",
                                        onClick = {
                                            selectedTileIndex = 2
                                            onOpenCatalog(MediaContentType.SERIES)
                                        },
                                        tileWidth = tileWidth,
                                        tileHeight = tileHeight
                                    )
                                }

                                Spacer(modifier = Modifier.width(if (isWide) 14.dp else 6.dp))

                                CarouselArrowButton(
                                    icon = Icons.Filled.ChevronRight,
                                    contentDescription = stringResource(R.string.play_now),
                                    size = arrowSize,
                                    testTag = "dashboard_next_tile_button",
                                    onClick = {
                                        val next = (selectedTileIndex + 1) % 3
                                        selectedTileIndex = next
                                        runCatching { tileFocusRequesters[next].requestFocus() }
                                    }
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
                                    color = Color.White.copy(alpha = 0.95f),
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (isWide) {
                                    Spacer(modifier = Modifier.width(10.dp))
                                    GoldLineWithDot(leftDot = true, modifier = Modifier.width(68.dp))
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .minimumInteractiveComponentSize()
                                    .size(44.dp)
                                    .shadow(10.dp, CircleShape, ambientColor = GoldPrimary, spotColor = GoldPrimary)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(GoldHighlight, GoldPrimary, GoldBronze, Color(0xFF5A300A))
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
private fun CarouselArrowButton(
    icon: ImageVector,
    contentDescription: String,
    size: Dp,
    testTag: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = if (isFocused) {
                        listOf(GoldPrimary, GoldBronze)
                    } else {
                        listOf(Color(0xFF47280C), Color(0xFF1A0D03))
                    }
                )
            )
            .border(
                width = if (isFocused) 2.dp else 1.4.dp,
                color = if (isFocused) GoldHighlight else GoldPrimary.copy(alpha = 0.85f),
                shape = CircleShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(size * 0.62f)
        )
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
    buttonSize: Dp = 38.dp,
    testTag: String,
    onClick: () -> Unit
) {
    val bgBrush = if (brightStyle) {
        Brush.radialGradient(colors = listOf(GoldPrimary, GoldBronze, Color(0xFF5D3109)))
    } else {
        Brush.radialGradient(colors = listOf(Color(0xFF4F2B0B), Color(0xFF1A0D03)))
    }
    Box(
        modifier = Modifier
            .size(buttonSize)
            .clip(CircleShape)
            .background(bgBrush)
            .border(
                width = 1.5.dp,
                color = if (brightStyle) GoldHighlight else GoldPrimary.copy(alpha = 0.85f),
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
            modifier = Modifier.size(buttonSize * 0.52f)
        )
    }
}

@Composable
private fun LuxuryMedallionTile(
    title: String,
    drawableRes: Int,
    isCompact: Boolean,
    isSelected: Boolean,
    focusRequester: FocusRequester,
    onFocused: () -> Unit,
    testTag: String,
    onClick: () -> Unit,
    tileWidth: Dp,
    tileHeight: Dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val activeGlow = isFocused || isSelected
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.06f else if (isSelected) 1.02f else 1f,
        label = "medallion_scale"
    )
    val medallionShape = RoundedCornerShape(percent = 45)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .width(tileWidth)
                .height(tileHeight)
                .scale(scale)
                .then(
                    if (activeGlow) {
                        Modifier.shadow(
                            elevation = if (isFocused) 22.dp else 14.dp,
                            shape = medallionShape,
                            ambientColor = GoldHighlight,
                            spotColor = GoldPrimary
                        )
                    } else {
                        Modifier
                    }
                )
                .clip(medallionShape)
                .background(NavyMidnightCenter)
                .border(
                    width = if (isFocused) 3.dp else if (isSelected) 2.2.dp else 1.5.dp,
                    brush = Brush.linearGradient(
                        colors = if (activeGlow) {
                            listOf(GoldHighlight, GoldPrimary, Color(0xFFFFF3C8), GoldBronze, GoldHighlight)
                        } else {
                            listOf(GoldPrimary.copy(alpha = 0.85f), GoldDeep, GoldBronze)
                        }
                    ),
                    shape = medallionShape
                )
                .focusRequester(focusRequester)
                .onFocusChanged { if (it.isFocused) onFocused() }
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
                    .padding(bottom = if (isCompact) 22.dp else 34.dp)
            )

            // Diagonal glass highlight sheen across top-left half of medallion
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val sheenPath = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(w * 0.68f, 0f)
                    lineTo(w * 0.28f, h * 0.72f)
                    lineTo(0f, h * 0.72f)
                    close()
                }
                drawPath(
                    path = sheenPath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        start = Offset.Zero,
                        end = Offset(w * 0.55f, h * 0.65f)
                    )
                )
            }

            // Curved satin-bronze bottom caption ribbon
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(if (isCompact) 28.dp else 44.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val curvePath = Path().apply {
                        moveTo(0f, h * 0.18f)
                        quadraticTo(w * 0.5f, -h * 0.12f, w, h * 0.18f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(
                        path = curvePath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF512D0F).copy(alpha = 0.92f),
                                Color(0xFF281405).copy(alpha = 0.96f),
                                Color(0xFF140902).copy(alpha = 0.98f)
                            )
                        )
                    )
                    val rimPath = Path().apply {
                        moveTo(0f, h * 0.18f)
                        quadraticTo(w * 0.5f, -h * 0.12f, w, h * 0.18f)
                    }
                    drawPath(
                        path = rimPath,
                        color = GoldHighlight.copy(alpha = 0.68f),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        fontSize = if (isCompact) 10.sp else 13.5.sp,
                        lineHeight = if (isCompact) 12.sp else 16.sp,
                        color = Color(0xFFFFF7E2),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Golden downward triangle pointer directly below active medallion
        Box(
            modifier = Modifier.height(10.dp),
            contentAlignment = Alignment.Center
        ) {
            if (activeGlow) {
                Canvas(modifier = Modifier.size(width = 16.dp, height = 8.dp)) {
                    val tri = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(size.width, 0f)
                        lineTo(size.width * 0.5f, size.height)
                        close()
                    }
                    drawPath(
                        path = tri,
                        brush = Brush.verticalGradient(listOf(GoldHighlight, GoldPrimary))
                    )
                }
            }
        }
    }
}

@Composable
private fun LuxuryNavyGoldWavesBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Warm bronze ambient glows at top and bottom behind the golden silk ribbons
        drawRect(
            brush = Brush.verticalGradient(
                0.0f to Color(0xFF422108).copy(alpha = 0.72f),
                0.18f to Color(0xFF1D130B).copy(alpha = 0.42f),
                0.28f to Color.Transparent,
                0.72f to Color.Transparent,
                0.86f to Color(0xFF281506).copy(alpha = 0.55f),
                1.0f to Color(0xFF3E2008).copy(alpha = 0.78f)
            )
        )

        // Geometric thin golden wireframe lines in right/top-right midnight field
        val wireStroke = Stroke(width = 0.85.dp.toPx(), cap = StrokeCap.Round)
        val wireColor = GoldPrimary.copy(alpha = 0.22f)
        drawLine(wireColor, Offset(w * 0.58f, h * 0.20f), Offset(w * 0.85f, h * 0.34f), wireStroke.width)
        drawLine(wireColor, Offset(w * 0.85f, h * 0.34f), Offset(w * 0.74f, h * 0.16f), wireStroke.width)
        drawLine(wireColor, Offset(w * 0.74f, h * 0.16f), Offset(w * 0.96f, h * 0.24f), wireStroke.width)
        drawLine(wireColor, Offset(w * 0.78f, h * 0.66f), Offset(w * 0.95f, h * 0.74f), wireStroke.width)
        drawLine(wireColor, Offset(w * 0.68f, h * 0.78f), Offset(w * 0.88f, h * 0.62f), wireStroke.width)

        // Upper sweeping golden wave ribbon
        val topRibbonFill = Path().apply {
            moveTo(0f, h * 0.18f)
            cubicTo(w * 0.24f, h * 0.08f, w * 0.44f, h * 0.22f, w * 0.62f, h * 0.17f)
            cubicTo(w * 0.78f, h * 0.12f, w * 0.90f, h * 0.16f, w, h * 0.24f)
            lineTo(w, h * 0.28f)
            cubicTo(w * 0.88f, h * 0.20f, w * 0.74f, h * 0.16f, w * 0.58f, h * 0.21f)
            cubicTo(w * 0.38f, h * 0.27f, w * 0.20f, h * 0.13f, 0f, h * 0.23f)
            close()
        }
        drawPath(
            path = topRibbonFill,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    GoldDeep.copy(alpha = 0.32f),
                    GoldBronze.copy(alpha = 0.44f),
                    GoldPrimary.copy(alpha = 0.28f),
                    GoldBronze.copy(alpha = 0.46f),
                    GoldDeep.copy(alpha = 0.28f)
                )
            )
        )
        drawPath(
            path = Path().apply {
                moveTo(0f, h * 0.18f)
                cubicTo(w * 0.24f, h * 0.08f, w * 0.44f, h * 0.22f, w * 0.62f, h * 0.17f)
                cubicTo(w * 0.78f, h * 0.12f, w * 0.90f, h * 0.16f, w, h * 0.24f)
            },
            brush = Brush.horizontalGradient(
                colors = listOf(
                    GoldBronze.copy(alpha = 0.5f),
                    GoldHighlight.copy(alpha = 0.92f),
                    GoldPrimary.copy(alpha = 0.55f),
                    GoldHighlight.copy(alpha = 0.85f),
                    GoldBronze.copy(alpha = 0.4f)
                )
            ),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )

        // Secondary subtle upper inner curve (like gold cradle beneath ONE 24 TV)
        drawPath(
            path = Path().apply {
                moveTo(w * 0.14f, h * 0.02f)
                cubicTo(w * 0.36f, h * 0.18f, w * 0.64f, h * 0.18f, w * 0.86f, h * 0.02f)
            },
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, GoldHighlight.copy(alpha = 0.72f), Color.Transparent)
            ),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        )

        // Lower sweeping golden silk wave ribbon
        val bottomRibbonFill = Path().apply {
            moveTo(0f, h * 0.75f)
            cubicTo(w * 0.24f, h * 0.88f, w * 0.48f, h * 0.84f, w * 0.70f, h * 0.78f)
            cubicTo(w * 0.85f, h * 0.74f, w * 0.93f, h * 0.65f, w, h * 0.59f)
            lineTo(w, h * 0.68f)
            cubicTo(w * 0.90f, h * 0.74f, w * 0.80f, h * 0.84f, w * 0.62f, h * 0.86f)
            cubicTo(w * 0.38f, h * 0.89f, w * 0.18f, h * 0.95f, 0f, h * 0.84f)
            close()
        }
        drawPath(
            path = bottomRibbonFill,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    GoldBronze.copy(alpha = 0.36f),
                    GoldDeep.copy(alpha = 0.28f),
                    GoldPrimary.copy(alpha = 0.42f),
                    GoldBronze.copy(alpha = 0.48f)
                )
            )
        )
        drawPath(
            path = Path().apply {
                moveTo(0f, h * 0.75f)
                cubicTo(w * 0.24f, h * 0.88f, w * 0.48f, h * 0.84f, w * 0.70f, h * 0.78f)
                cubicTo(w * 0.85f, h * 0.74f, w * 0.93f, h * 0.65f, w, h * 0.59f)
            },
            brush = Brush.horizontalGradient(
                colors = listOf(
                    GoldPrimary.copy(alpha = 0.82f),
                    GoldBronze.copy(alpha = 0.45f),
                    GoldHighlight.copy(alpha = 0.94f),
                    GoldPrimary.copy(alpha = 0.76f)
                )
            ),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )

        drawPath(
            path = Path().apply {
                moveTo(0f, h * 0.88f)
                cubicTo(w * 0.30f, h * 0.83f, w * 0.58f, h * 0.95f, w, h * 0.86f)
            },
            brush = Brush.horizontalGradient(
                colors = listOf(
                    GoldBronze.copy(alpha = 0.32f),
                    GoldHighlight.copy(alpha = 0.82f),
                    GoldBronze.copy(alpha = 0.45f)
                )
            ),
            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
        )

        // Sparkling golden bokeh dust & stars across the midnight field
        val dustOffsets = listOf(
            Offset(0.04f, 0.28f), Offset(0.08f, 0.34f), Offset(0.11f, 0.25f), Offset(0.05f, 0.44f),
            Offset(0.09f, 0.56f), Offset(0.04f, 0.63f), Offset(0.12f, 0.69f), Offset(0.17f, 0.74f),
            Offset(0.32f, 0.26f), Offset(0.46f, 0.23f), Offset(0.55f, 0.25f), Offset(0.66f, 0.22f),
            Offset(0.36f, 0.73f), Offset(0.49f, 0.76f), Offset(0.61f, 0.72f), Offset(0.73f, 0.70f),
            Offset(0.84f, 0.27f), Offset(0.90f, 0.31f), Offset(0.95f, 0.36f), Offset(0.88f, 0.42f),
            Offset(0.94f, 0.48f), Offset(0.87f, 0.55f), Offset(0.92f, 0.60f), Offset(0.79f, 0.24f)
        )
        dustOffsets.forEachIndexed { idx, rel ->
            val center = Offset(w * rel.x, h * rel.y)
            if (idx % 4 == 0) {
                drawCircle(
                    color = GoldHighlight.copy(alpha = 0.16f),
                    radius = 6.dp.toPx(),
                    center = center
                )
            }
            drawCircle(
                color = if (idx % 2 == 0) GoldHighlight.copy(alpha = 0.65f) else GoldPrimary.copy(alpha = 0.42f),
                radius = if (idx % 3 == 0) 2.1.dp.toPx() else 1.2.dp.toPx(),
                center = center
            )
        }
    }
}
