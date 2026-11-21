package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tv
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.UserSettings
import com.example.domain.model.MediaContentType
import com.example.ui.components.FormatUtils
import com.example.ui.components.One24BrandMark
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.SkyInfo
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }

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

    val clockFormatted = remember(nowMillis, settings.timeFormat24h) {
        val pattern = if (settings.timeFormat24h) "HH:mm" else "hh:mm a"
        SimpleDateFormat(pattern, Locale.getDefault()).format(Date(nowMillis))
    }
    val dateFormatted = remember(nowMillis) {
        SimpleDateFormat("EEE, MMM dd, yyyy", Locale.ENGLISH).format(Date(nowMillis))
    }
    val unlimitedText = stringResource(R.string.unlimited_label)
    val expDateFormatted = remember(settings.accountDetails.expDateEpoch, unlimitedText) {
        FormatUtils.formatEpochDate(settings.accountDetails.expDateEpoch, unlimitedText)
    }

    Scaffold(
        containerColor = ObsidianBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Subtle classic dark-cinema backdrop matching Splash/Login aesthetic
            Image(
                painter = painterResource(id = R.drawable.one24_hero_banner_1795293568087),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.16f)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF071126).copy(alpha = 0.85f),
                                ObsidianBackground.copy(alpha = 0.94f),
                                ObsidianBackground
                            )
                        )
                    )
            )

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWide = maxWidth >= 600.dp
                // Use 6-unit grid on wide screens (3 hero cards * 2 cols; 4 secondary cards or Row)
                val columns = if (isWide) 6 else 2

                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Classic XCIPTV Top Bar: Logo + Live Clock/Date + Utility Icons
                    item(span = { GridItemSpan(columns) }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            One24BrandMark(compact = true)

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ObsidianSurfaceElevated.copy(alpha = 0.9f),
                                    modifier = Modifier.border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.End,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = clockFormatted,
                                            fontFamily = OutfitFontFamily,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White
                                        )
                                        if (isWide) {
                                            Text(
                                                text = dateFormatted,
                                                fontFamily = OutfitFontFamily,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                IconButton(
                                    onClick = onRefreshClick,
                                    enabled = !isRefreshing,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("dashboard_refresh_button")
                                ) {
                                    if (isRefreshing) {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.dp,
                                            color = AmberGold,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.Refresh,
                                            contentDescription = stringResource(R.string.action_refresh),
                                            tint = Color.White
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = onOpenAccount,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("dashboard_account_pill")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AccountCircle,
                                        contentDescription = stringResource(R.string.section_account),
                                        tint = SkyInfo
                                    )
                                }

                                IconButton(
                                    onClick = onOpenSettings,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("dashboard_settings_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Settings,
                                        contentDescription = stringResource(R.string.section_settings),
                                        tint = Color.White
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
                                        tint = CrimsonPrimary
                                    )
                                }
                            }
                        }
                    }

                    // Refresh progress banner
                    if (isRefreshing) {
                        item(span = { GridItemSpan(columns) }) {
                            AnimatedVisibility(visible = isRefreshing) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ObsidianCard)
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.refreshing_content),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = AmberGold
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    LinearProgressIndicator(
                                        modifier = Modifier.fillMaxWidth(),
                                        color = CrimsonPrimary
                                    )
                                }
                            }
                        }
                    }

                    // 3 Iconic Classic Hero Tiles: LIVE TV, MOVIES, SERIES
                    item(span = { GridItemSpan(2) }) {
                        ClassicHeroTile(
                            title = stringResource(R.string.section_live_tv),
                            subtitle = "LIVE TV",
                            countText = "$liveCount",
                            icon = Icons.Filled.LiveTv,
                            accentColor = CrimsonPrimary,
                            gradientColors = listOf(Color(0xFF0E2954), Color(0xFF3E0A14)),
                            testTag = "card_live_tv",
                            onClick = { onOpenCatalog(MediaContentType.LIVE) },
                            modifier = Modifier.height(if (isWide) 186.dp else 148.dp)
                        )
                    }

                    item(span = { GridItemSpan(if (isWide) 2 else 1) }) {
                        ClassicHeroTile(
                            title = stringResource(R.string.section_movies),
                            subtitle = "MOVIES",
                            countText = "$vodCount",
                            icon = Icons.Filled.Movie,
                            accentColor = AmberGold,
                            gradientColors = listOf(Color(0xFF0E2954), Color(0xFF362409)),
                            testTag = "card_movies",
                            onClick = { onOpenCatalog(MediaContentType.VOD) },
                            modifier = Modifier.height(if (isWide) 186.dp else 148.dp)
                        )
                    }

                    item(span = { GridItemSpan(if (isWide) 2 else 1) }) {
                        ClassicHeroTile(
                            title = stringResource(R.string.section_series),
                            subtitle = "SERIES",
                            countText = "$seriesCount",
                            icon = Icons.Filled.Tv,
                            accentColor = SkyInfo,
                            gradientColors = listOf(Color(0xFF0E2954), Color(0xFF0B2F4A)),
                            testTag = "card_series",
                            onClick = { onOpenCatalog(MediaContentType.SERIES) },
                            modifier = Modifier.height(if (isWide) 186.dp else 148.dp)
                        )
                    }

                    // Resume Last Channel Strip (if user previously watched a channel)
                    if (settings.lastChannelId.isNotBlank() && settings.lastChannelName.isNotBlank()) {
                        item(span = { GridItemSpan(columns) }) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ObsidianSurfaceElevated.copy(alpha = 0.9f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, CrimsonPrimary.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(onClick = onResumeLastChannel)
                                    .testTag("dashboard_resume_last_channel")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (settings.lastChannelIcon.isNotBlank()) {
                                        AsyncImage(
                                            model = settings.lastChannelIcon,
                                            contentDescription = settings.lastChannelName,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color.Black.copy(alpha = 0.35f))
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stringResource(R.string.continue_last_channel),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = AmberGold
                                        )
                                        Text(
                                            text = settings.lastChannelName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(CrimsonPrimary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = stringResource(R.string.play_now),
                                            tint = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Classic Secondary Action Strip (EPG, Favorites, Continue Watching, Account)
                    item(span = { GridItemSpan(columns) }) {
                        if (isWide) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ClassicUtilityTile(
                                    title = stringResource(R.string.section_epg),
                                    badge = "EPG",
                                    icon = Icons.Filled.CalendarMonth,
                                    accentColor = SkyInfo,
                                    testTag = "card_epg",
                                    onClick = { onOpenCatalog(MediaContentType.LIVE) },
                                    modifier = Modifier.weight(1f)
                                )
                                ClassicUtilityTile(
                                    title = stringResource(R.string.section_favorites),
                                    badge = "$favoritesCount",
                                    icon = Icons.Filled.Favorite,
                                    accentColor = Color(0xFFF43F5E),
                                    testTag = "card_favorites",
                                    onClick = onOpenFavorites,
                                    modifier = Modifier.weight(1f)
                                )
                                ClassicUtilityTile(
                                    title = stringResource(R.string.section_continue_watching),
                                    badge = "$historyCount",
                                    icon = Icons.Filled.History,
                                    accentColor = AmberGold,
                                    testTag = "card_continue_watching",
                                    onClick = onOpenFavorites,
                                    modifier = Modifier.weight(1f)
                                )
                                ClassicUtilityTile(
                                    title = stringResource(R.string.section_account),
                                    badge = "${settings.accountDetails.activeCons}/${settings.accountDetails.maxConnections}",
                                    icon = Icons.Filled.AccountCircle,
                                    accentColor = EmeraldLive,
                                    testTag = "card_account",
                                    onClick = onOpenAccount,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ClassicUtilityTile(
                                        title = stringResource(R.string.section_epg),
                                        badge = "EPG",
                                        icon = Icons.Filled.CalendarMonth,
                                        accentColor = SkyInfo,
                                        testTag = "card_epg",
                                        onClick = { onOpenCatalog(MediaContentType.LIVE) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    ClassicUtilityTile(
                                        title = stringResource(R.string.section_favorites),
                                        badge = "$favoritesCount",
                                        icon = Icons.Filled.Favorite,
                                        accentColor = Color(0xFFF43F5E),
                                        testTag = "card_favorites",
                                        onClick = onOpenFavorites,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ClassicUtilityTile(
                                        title = stringResource(R.string.section_continue_watching),
                                        badge = "$historyCount",
                                        icon = Icons.Filled.History,
                                        accentColor = AmberGold,
                                        testTag = "card_continue_watching",
                                        onClick = onOpenFavorites,
                                        modifier = Modifier.weight(1f)
                                    )
                                    ClassicUtilityTile(
                                        title = stringResource(R.string.section_account),
                                        badge = "${settings.accountDetails.activeCons}/${settings.accountDetails.maxConnections}",
                                        icon = Icons.Filled.AccountCircle,
                                        accentColor = EmeraldLive,
                                        testTag = "card_account",
                                        onClick = onOpenAccount,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    // Classic Footer Status Strip (matching txt_expire in CategoriesActivity)
                    item(span = { GridItemSpan(columns) }) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ObsidianCard.copy(alpha = 0.88f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
                                .clickable(onClick = onOpenAccount)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = settings.credentials.profileName.ifBlank { settings.credentials.username },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${stringResource(R.string.account_expiry)}: $expDateFormatted",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }

                                val isActive = settings.accountDetails.isActive
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isActive) EmeraldContainer else ErrorContainer
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(if (isActive) EmeraldLive else ErrorRed)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isActive) {
                                                stringResource(R.string.status_active)
                                            } else {
                                                stringResource(R.string.status_expired)
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isActive) EmeraldLive else ErrorRed
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClassicHeroTile(
    title: String,
    subtitle: String,
    countText: String,
    icon: ImageVector,
    accentColor: Color,
    gradientColors: List<Color>,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(colors = gradientColors))
            .border(1.5.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accentColor.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.4f)
                ) {
                    Text(
                        text = countText,
                        fontFamily = OutfitFontFamily,
                        style = MaterialTheme.typography.labelLarge,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Column {
                Text(
                    text = subtitle,
                    fontFamily = OutfitFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor.copy(alpha = 0.9f),
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ClassicUtilityTile(
    title: String,
    badge: String,
    icon: ImageVector,
    accentColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianCard.copy(alpha = 0.92f),
        modifier = modifier
            .height(92.dp)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = badge,
                    fontFamily = OutfitFontFamily,
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
