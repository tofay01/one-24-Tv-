package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cached
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.rememberCoroutineScope
import com.example.BuildConfig
import com.example.R
import com.example.data.local.StarOverlayPresets
import com.example.data.local.UserSettings
import com.example.domain.model.CategoryItem
import com.example.domain.model.DeviceBinding
import com.example.ui.components.LuxuryGeometricShardBackground
import com.example.ui.components.TvConfirmButton
import com.example.ui.components.TvDialogDismissButton
import com.example.update.AppUpdateManager
import com.example.update.AppUpdateUiState
import com.example.update.RemoteAppUpdateInfo
import com.example.update.UpdateErrorReason
import kotlinx.coroutines.launch
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

private val SettingsObsidianBase = Color(0xFF090502)
private val SettingsTopBarBg = Color(0xFF170C04).copy(alpha = 0.86f)
private val SettingsCardSurface = Color(0xFF1A0E05).copy(alpha = 0.86f)
private val SettingsGoldBorder = Color(0xFFF5B951).copy(alpha = 0.35f)

private const val BOUQUETS_SECRET_CODE = "445566"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: UserSettings,
    liveCategories: List<CategoryItem>,
    isRefreshing: Boolean,
    isAdminUser: Boolean = false,
    boundDevices: List<DeviceBinding> = emptyList(),
    onAdminUnbindByUsername: (String, (Result<Unit>) -> Unit) -> Unit = { _, _ -> },
    onAdminUnbindById: (String, (Result<Unit>) -> Unit) -> Unit = { _, _ -> },
    onBack: () -> Unit,
    onLanguageChange: (String) -> Unit = {},
    onStreamFormatChange: (String) -> Unit,
    onTimeFormat24hChange: (Boolean) -> Unit,
    onAutoPlayLastChange: (Boolean) -> Unit,
    onParentalEnabledChange: (Boolean) -> Unit,
    onParentalPinChange: (String) -> Unit,
    onToggleCategoryLock: (CategoryItem) -> Unit,
    onOpenBouquets: () -> Unit = {},
    onUpdateHostUrl: (String) -> Unit = {},
    onStarOverlayAlphaChange: (Float) -> Unit = {},
    onStarOverlayColorChange: (Long) -> Unit = {},
    refreshMessage: String? = null,
    onConsumeRefreshMessage: () -> Unit = {},
    onClearCacheRefresh: () -> Unit,
    onLogoutConfirm: () -> Unit,
    updateState: AppUpdateUiState = AppUpdateUiState.Idle,
    onCheckForUpdate: (String) -> Unit = {},
    onDownloadUpdate: (RemoteAppUpdateInfo) -> Unit = {},
    onRetryInstallUpdate: () -> Unit = {}
) {
    var showPinDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showCategoryLocksDialog by remember { mutableStateOf(false) }
    var showBouquetsPinDialog by remember { mutableStateOf(false) }
    var showAdminLocksDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val uiScope = rememberCoroutineScope()
    val unbindSuccessMsg = stringResource(R.string.admin_unbind_success)
    val unbindFailedMsg = stringResource(R.string.admin_unbind_failed)

    LaunchedEffect(refreshMessage) {
        if (refreshMessage != null) {
            snackbarHostState.showSnackbar(refreshMessage)
            onConsumeRefreshMessage()
        }
    }

    if (showPinDialog) {
        ChangePinDialog(
            currentPin = settings.parentalPin,
            onSave = { newPin ->
                onParentalPinChange(newPin)
                showPinDialog = false
            },
            onDismiss = { showPinDialog = false }
        )
    }

    if (showBouquetsPinDialog) {
        BouquetsPasscodeDialog(
            onSuccess = {
                showBouquetsPinDialog = false
                onOpenBouquets()
            },
            onDismiss = { showBouquetsPinDialog = false }
        )
    }

    if (showAdminLocksDialog && isAdminUser) {
        AdminDeviceLocksDialog(
            boundDevices = boundDevices,
            onUnbindByUsername = { targetUser ->
                onAdminUnbindByUsername(targetUser) { res ->
                    uiScope.launch {
                        snackbarHostState.showSnackbar(if (res.isSuccess) unbindSuccessMsg else unbindFailedMsg)
                    }
                }
            },
            onUnbindById = { bindingId ->
                onAdminUnbindById(bindingId) { res ->
                    uiScope.launch {
                        snackbarHostState.showSnackbar(if (res.isSuccess) unbindSuccessMsg else unbindFailedMsg)
                    }
                }
            },
            onDismiss = { showAdminLocksDialog = false }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(stringResource(R.string.logout_confirm_title)) },
            text = { Text(stringResource(R.string.logout_confirm_msg)) },
            confirmButton = {
                TvConfirmButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogoutConfirm()
                    },
                    modifier = Modifier.testTag("confirm_logout_button")
                ) {
                    Text(stringResource(R.string.confirm), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TvDialogDismissButton(onClick = { showLogoutDialog = false }) {
                    Text(stringResource(R.string.cancel), fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    if (showCategoryLocksDialog) {
        AlertDialog(
            onDismissRequest = { showCategoryLocksDialog = false },
            title = { Text(stringResource(R.string.setting_parental_control)) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    liveCategories.forEach { cat ->
                        val rowInteraction = remember { MutableInteractionSource() }
                        val rowFocused by rowInteraction.collectIsFocusedAsState()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .then(
                                    if (rowFocused) {
                                        Modifier
                                            .background(Color(0xFFFF6D00).copy(alpha = 0.24f))
                                            .border(1.5.dp, Color(0xFFFFE57F), RoundedCornerShape(10.dp))
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable(
                                    interactionSource = rowInteraction,
                                    indication = LocalIndication.current
                                ) { onToggleCategoryLock(cat) }
                                .padding(vertical = 8.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = cat.categoryName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = if (cat.isLocked) Icons.Filled.Lock else Icons.Filled.LockOpen,
                                contentDescription = stringResource(
                                    if (cat.isLocked) R.string.unlock_category else R.string.lock_category
                                ),
                                tint = if (cat.isLocked) AmberGold else TextSecondary
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TvDialogDismissButton(onClick = { showCategoryLocksDialog = false }) {
                    Text(stringResource(R.string.confirm), fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SettingsObsidianBase)
    ) {
        LuxuryGeometricShardBackground(modifier = Modifier.fillMaxSize())

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SettingsTopBarBg),
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("settings_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.back)
                            )
                        }
                    },
                    title = {
                        Text(
                            text = stringResource(R.string.section_settings),
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val bouquetsInteraction = remember { MutableInteractionSource() }
                val bouquetsFocused by bouquetsInteraction.collectIsFocusedAsState()
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (bouquetsFocused) Color(0xFF421218) else SettingsCardSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(
                        width = if (bouquetsFocused) 2.5.dp else 1.dp,
                        color = if (bouquetsFocused) Color(0xFFFFE57F) else CrimsonPrimary.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clickable(
                        interactionSource = bouquetsInteraction,
                        indication = LocalIndication.current,
                        onClick = { showBouquetsPinDialog = true }
                    )
                    .testTag("settings_bouquets_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(CrimsonPrimary.copy(alpha = 0.22f))
                            .border(1.dp, CrimsonPrimary.copy(alpha = 0.7f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.setting_bouquets),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = stringResource(R.string.setting_bouquets_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = if (bouquetsFocused) Color(0xFFFFE57F) else TextSecondary
                    )
                }
            }

            if (isAdminUser) {
                val adminInteraction = remember { MutableInteractionSource() }
                val adminFocused by adminInteraction.collectIsFocusedAsState()
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (adminFocused) Color(0xFF3E2609) else SettingsCardSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .border(
                            width = if (adminFocused) 2.5.dp else 1.dp,
                            color = if (adminFocused) Color(0xFFFFE57F) else AmberGold.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .clickable(
                            interactionSource = adminInteraction,
                            indication = LocalIndication.current,
                            onClick = { showAdminLocksDialog = true }
                        )
                        .testTag("settings_admin_locks_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(AmberGold.copy(alpha = 0.2f))
                                .border(1.dp, AmberGold.copy(alpha = 0.7f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Devices,
                                contentDescription = null,
                                tint = AmberGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.admin_device_locks_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = stringResource(R.string.admin_device_locks_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = if (adminFocused) Color(0xFFFFE57F) else TextSecondary
                        )
                    }
                }
            }

            AppUpdateSettingsCard(
                savedRepo = settings.githubUpdateRepo,
                updateState = updateState,
                onCheckForUpdate = onCheckForUpdate,
                onDownloadUpdate = onDownloadUpdate,
                onRetryInstallUpdate = onRetryInstallUpdate
            )

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SettingsCardSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .border(1.dp, SettingsGoldBorder, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.setting_language),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "system" to stringResource(R.string.lang_system),
                            "ar" to stringResource(R.string.lang_ar),
                            "fr" to stringResource(R.string.lang_fr),
                            "en" to stringResource(R.string.lang_en)
                        ).forEach { (code, label) ->
                            val chipInteraction = remember { MutableInteractionSource() }
                            val chipFocused by chipInteraction.collectIsFocusedAsState()
                            val selected = settings.appLanguage.equals(code, ignoreCase = true)
                            FilterChip(
                                selected = selected,
                                onClick = { onLanguageChange(code) },
                                interactionSource = chipInteraction,
                                label = { Text(label) },
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = if (chipFocused) Color(0xFFFFE57F) else ObsidianBorder,
                                    selectedBorderColor = if (chipFocused) Color(0xFFFFE57F) else Color.Transparent,
                                    borderWidth = if (chipFocused) 2.5.dp else 1.dp,
                                    selectedBorderWidth = if (chipFocused) 2.5.dp else 0.dp
                                ),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = if (chipFocused) Color(0xFFFF6D00) else Color.Transparent,
                                    labelColor = Color.White,
                                    selectedContainerColor = if (chipFocused) Color(0xFFFF6D00) else Color(0xFF9A4D00),
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("lang_chip_$code")
                            )
                        }
                    }

                    HorizontalDivider(
                        color = ObsidianBorder.copy(alpha = 0.5f),
                        modifier = Modifier.padding(vertical = 12.dp)
                    )

                    Text(
                        text = stringResource(R.string.setting_stream_format),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("m3u8", "ts").forEach { fmt ->
                            val fmtInteraction = remember { MutableInteractionSource() }
                            val fmtFocused by fmtInteraction.collectIsFocusedAsState()
                            val fmtSelected = settings.streamFormat.equals(fmt, ignoreCase = true)
                            FilterChip(
                                selected = fmtSelected,
                                onClick = { onStreamFormatChange(fmt) },
                                interactionSource = fmtInteraction,
                                label = { Text(fmt.uppercase()) },
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = fmtSelected,
                                    borderColor = if (fmtFocused) Color(0xFFFFE57F) else ObsidianBorder,
                                    selectedBorderColor = if (fmtFocused) Color(0xFFFFE57F) else Color.Transparent,
                                    borderWidth = if (fmtFocused) 2.5.dp else 1.dp,
                                    selectedBorderWidth = if (fmtFocused) 2.5.dp else 0.dp
                                ),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = if (fmtFocused) Color(0xFFFF6D00) else Color.Transparent,
                                    labelColor = Color.White,
                                    selectedContainerColor = if (fmtFocused) Color(0xFFFF6D00) else CrimsonPrimary,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("stream_format_$fmt")
                            )
                        }
                    }

                    HorizontalDivider(
                        color = ObsidianBorder.copy(alpha = 0.5f),
                        modifier = Modifier.padding(vertical = 12.dp)
                    )

                    SettingsToggleRow(
                        title = stringResource(R.string.setting_time_format),
                        checked = settings.timeFormat24h,
                        onCheckedChange = onTimeFormat24hChange,
                        testTag = "switch_time_format"
                    )

                    HorizontalDivider(
                        color = ObsidianBorder.copy(alpha = 0.5f),
                        modifier = Modifier.padding(vertical = 12.dp)
                    )

                    SettingsToggleRow(
                        title = stringResource(R.string.setting_autoplay_last),
                        checked = settings.autoPlayLastChannel,
                        onCheckedChange = onAutoPlayLastChange,
                        testTag = "switch_autoplay_last"
                    )

                    HorizontalDivider(
                        color = ObsidianBorder.copy(alpha = 0.5f),
                        modifier = Modifier.padding(vertical = 12.dp)
                    )

                    SettingsToggleRow(
                        title = stringResource(R.string.setting_parental_control),
                        checked = settings.parentalEnabled,
                        onCheckedChange = onParentalEnabledChange,
                        testTag = "switch_parental"
                    )

                    if (settings.parentalEnabled) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TvOutlinedSettingsButton(
                                onClick = { showPinDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("change_pin_button")
                            ) {
                                Icon(Icons.Filled.Pin, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.setting_change_pin))
                            }
                            if (liveCategories.isNotEmpty()) {
                                TvOutlinedSettingsButton(
                                    onClick = { showCategoryLocksDialog = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("manage_locked_categories_button")
                                ) {
                                    Icon(Icons.Filled.Lock, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.lock_category))
                                }
                            }
                        }
                    }
                }
            }

            StarOverlaySettingsCard(
                alpha = settings.starCardOverlayAlpha,
                colorArgb = settings.starCardOverlayColorArgb,
                onAlphaChange = onStarOverlayAlphaChange,
                onColorChange = onStarOverlayColorChange
            )

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SettingsCardSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .border(1.dp, SettingsGoldBorder, RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TvOutlinedSettingsButton(
                        onClick = onClearCacheRefresh,
                        enabled = !isRefreshing,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("settings_clear_cache_button")
                    ) {
                        Icon(Icons.Filled.Cached, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.setting_clear_cache))
                    }

                    TvConfirmButton(
                        onClick = { showLogoutDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("settings_logout_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.setting_edit_server), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun AppUpdateSettingsCard(
    savedRepo: String,
    updateState: AppUpdateUiState,
    onCheckForUpdate: (String) -> Unit,
    onDownloadUpdate: (RemoteAppUpdateInfo) -> Unit,
    onRetryInstallUpdate: () -> Unit
) {
    val targetRepo = savedRepo.ifBlank { AppUpdateManager.DEFAULT_GITHUB_REPO }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SettingsCardSurface,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .border(1.dp, AmberGold.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
            .testTag("settings_updates_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(AmberGold.copy(alpha = 0.2f))
                        .border(1.dp, AmberGold.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.SystemUpdate,
                        contentDescription = null,
                        tint = AmberGold,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.setting_updates_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = stringResource(
                            R.string.setting_updates_current_version,
                            BuildConfig.VERSION_NAME,
                            BuildConfig.VERSION_CODE
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            when (updateState) {
                is AppUpdateUiState.Checking -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = AmberGold
                        )
                        Text(
                            text = stringResource(R.string.setting_updates_checking),
                            style = MaterialTheme.typography.bodySmall,
                            color = AmberGold
                        )
                    }
                }
                is AppUpdateUiState.UpToDate -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = Color(0xFF4CAF50),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.setting_updates_up_to_date),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF81C784)
                        )
                    }
                }
                is AppUpdateUiState.Available -> {
                    Text(
                        text = stringResource(
                            R.string.setting_updates_available_msg,
                            updateState.update.versionName
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberGold
                    )
                    TvConfirmButton(
                        onClick = { onDownloadUpdate(updateState.update) },
                        containerColor = AmberGold,
                        focusedContainerColor = Color(0xFFFFE082),
                        contentColor = Color(0xFF1A0D04),
                        focusedContentColor = Color(0xFF1A0D04),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_install_update_button")
                    ) {
                        Text(
                            text = stringResource(R.string.setting_updates_install_now),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                is AppUpdateUiState.Downloading -> {
                    Text(
                        text = stringResource(
                            R.string.setting_updates_downloading,
                            updateState.progressPercent
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberGold
                    )
                    LinearProgressIndicator(
                        progress = { updateState.progressPercent / 100f },
                        color = AmberGold,
                        trackColor = Color(0xFF332010),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                }
                is AppUpdateUiState.ReadyToInstall -> {
                    if (updateState.needsPermission) {
                        Text(
                            text = stringResource(R.string.setting_updates_permission_needed),
                            style = MaterialTheme.typography.bodySmall,
                            color = AmberGold
                        )
                    }
                    TvConfirmButton(
                        onClick = onRetryInstallUpdate,
                        containerColor = AmberGold,
                        focusedContainerColor = Color(0xFFFFE082),
                        contentColor = Color(0xFF1A0D04),
                        focusedContentColor = Color(0xFF1A0D04),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_retry_install_button")
                    ) {
                        Text(
                            text = stringResource(R.string.setting_updates_retry_install),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                is AppUpdateUiState.Error -> {
                    val errText = when (updateState.reason) {
                        UpdateErrorReason.REPO_MISSING -> stringResource(R.string.setting_updates_error_repo)
                        UpdateErrorReason.NETWORK_ERROR,
                        UpdateErrorReason.INVALID_APK -> stringResource(R.string.setting_updates_error_network)
                        UpdateErrorReason.SIGNATURE_MISMATCH -> stringResource(R.string.setting_updates_error_signature)
                        UpdateErrorReason.VERSION_DOWNGRADE -> stringResource(R.string.setting_updates_error_downgrade)
                        UpdateErrorReason.INSTALL_FAILED -> stringResource(R.string.setting_updates_error_install)
                    }
                    Text(
                        text = if (updateState.detail.isNotBlank() &&
                            updateState.reason != UpdateErrorReason.REPO_MISSING &&
                            updateState.reason != UpdateErrorReason.SIGNATURE_MISMATCH &&
                            updateState.reason != UpdateErrorReason.VERSION_DOWNGRADE
                        ) {
                            "$errText (${updateState.detail})"
                        } else {
                            errText
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFF8A80)
                    )
                }
                is AppUpdateUiState.Idle -> Unit
            }

            TvOutlinedSettingsButton(
                onClick = { onCheckForUpdate(targetRepo) },
                enabled = updateState !is AppUpdateUiState.Checking &&
                    updateState !is AppUpdateUiState.Downloading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("settings_check_update_button")
            ) {
                Icon(Icons.Filled.SystemUpdate, contentDescription = null, tint = AmberGold)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.setting_updates_check_button),
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun TvOutlinedSettingsButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        border = BorderStroke(
            width = if (focused) 2.2.dp else 1.dp,
            color = if (focused) Color(0xFFFFE57F) else ObsidianBorder
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (focused) Color(0xFFFF6D00).copy(alpha = 0.25f) else Color.Transparent,
            contentColor = Color.White
        ),
        modifier = modifier,
        content = content
    )
}

@Composable
private fun SettingsToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val switchInteraction = remember { MutableInteractionSource() }
    val switchFocused by switchInteraction.collectIsFocusedAsState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .then(
                if (switchFocused) {
                    Modifier
                        .background(Color(0xFFFF6D00).copy(alpha = 0.20f))
                        .border(1.5.dp, Color(0xFFFFE57F), RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                } else {
                    Modifier
                }
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            interactionSource = switchInteraction,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun StarOverlaySettingsCard(
    alpha: Float,
    colorArgb: Long,
    onAlphaChange: (Float) -> Unit,
    onColorChange: (Long) -> Unit
) {
    val clampedAlpha = alpha.coerceIn(0f, 1f)
    val overlayColor = Color(colorArgb)
    val alphaPercent = (clampedAlpha * 100f).roundToInt()

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SettingsCardSurface,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .border(1.dp, SettingsGoldBorder, RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF28190B))
                        .border(1.dp, SettingsGoldBorder, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(overlayColor.copy(alpha = clampedAlpha))
                    )
                    Icon(
                        imageVector = Icons.Filled.Palette,
                        contentDescription = null,
                        tint = if (colorArgb == 0xFFE6DEC8L && clampedAlpha > 0.55f) Color.Black else AmberGold,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = stringResource(R.string.setting_star_overlay_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.setting_star_overlay_opacity),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val decInteraction = remember { MutableInteractionSource() }
                    val decFocused by decInteraction.collectIsFocusedAsState()
                    val canDecrease = clampedAlpha > 0.005f
                    IconButton(
                        onClick = {
                            val nextStep = ((clampedAlpha * 10f).roundToInt() - 1).coerceIn(0, 10)
                            onAlphaChange(nextStep / 10f)
                        },
                        enabled = canDecrease,
                        interactionSource = decInteraction,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(
                                when {
                                    decFocused -> Color(0xFFFF6D00)
                                    canDecrease -> Color(0xFF331D0A)
                                    else -> Color(0xFF1D1208)
                                }
                            )
                            .border(
                                width = if (decFocused) 2.5.dp else 1.dp,
                                color = if (decFocused) Color(0xFFFFE57F) else ObsidianBorder,
                                shape = CircleShape
                            )
                            .testTag("star_overlay_decrease_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Remove,
                            contentDescription = stringResource(R.string.setting_star_overlay_decrease),
                            tint = if (canDecrease) Color.White else TextSecondary
                        )
                    }

                    Text(
                        text = "$alphaPercent%",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AmberGold,
                        modifier = Modifier
                            .widthIn(min = 48.dp)
                            .testTag("star_overlay_alpha_text")
                    )

                    val incInteraction = remember { MutableInteractionSource() }
                    val incFocused by incInteraction.collectIsFocusedAsState()
                    val canIncrease = clampedAlpha < 0.995f
                    IconButton(
                        onClick = {
                            val nextStep = ((clampedAlpha * 10f).roundToInt() + 1).coerceIn(0, 10)
                            onAlphaChange(nextStep / 10f)
                        },
                        enabled = canIncrease,
                        interactionSource = incInteraction,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(
                                when {
                                    incFocused -> Color(0xFFFF6D00)
                                    canIncrease -> Color(0xFF331D0A)
                                    else -> Color(0xFF1D1208)
                                }
                            )
                            .border(
                                width = if (incFocused) 2.5.dp else 1.dp,
                                color = if (incFocused) Color(0xFFFFE57F) else ObsidianBorder,
                                shape = CircleShape
                            )
                            .testTag("star_overlay_increase_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = stringResource(R.string.setting_star_overlay_increase),
                            tint = if (canIncrease) Color.White else TextSecondary
                        )
                    }
                }
            }

            HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.5f))

            Text(
                text = stringResource(R.string.setting_star_overlay_color),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .testTag("star_overlay_color_row"),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StarOverlayPresets.COLOR_OPTIONS_ARGB.forEachIndexed { idx, presetArgb ->
                    val swatchInteraction = remember { MutableInteractionSource() }
                    val swatchFocused by swatchInteraction.collectIsFocusedAsState()
                    val isSelected = presetArgb == colorArgb
                    val checkTint = if (presetArgb == 0xFFE6DEC8L) Color.Black else Color.White

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(presetArgb))
                            .border(
                                width = when {
                                    swatchFocused -> 3.dp
                                    isSelected -> 2.5.dp
                                    else -> 1.dp
                                },
                                color = when {
                                    swatchFocused -> Color(0xFFFFE57F)
                                    isSelected -> AmberGold
                                    else -> ObsidianBorder
                                },
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable(
                                interactionSource = swatchInteraction,
                                indication = LocalIndication.current,
                                onClick = { onColorChange(presetArgb) }
                            )
                            .testTag("star_overlay_color_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = stringResource(R.string.setting_star_overlay_color),
                                tint = checkTint,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BouquetsPasscodeDialog(
    onSuccess: () -> Unit,
    onDismiss: () -> Unit
) {
    var enteredCode by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    val inputFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        androidx.compose.runtime.withFrameNanos { }
        runCatching { inputFocusRequester.requestFocus() }
    }

    fun submitCode() {
        if (enteredCode == BOUQUETS_SECRET_CODE) {
            onSuccess()
        } else {
            isError = true
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.bouquets_pin_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.bouquets_pin_desc),
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = enteredCode,
                    onValueChange = { value ->
                        if (value.length <= 6 && value.all(Char::isDigit)) {
                            enteredCode = value
                            isError = false
                        }
                    },
                    label = { Text(stringResource(R.string.bouquets_pin_hint)) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { submitCode() }),
                    isError = isError,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(inputFocusRequester)
                        .testTag("bouquets_pin_input")
                )
                if (isError) {
                    Text(
                        text = stringResource(R.string.bouquets_pin_wrong),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TvConfirmButton(
                onClick = { submitCode() },
                modifier = Modifier.testTag("bouquets_pin_confirm_button")
            ) {
                Text(stringResource(R.string.confirm), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TvDialogDismissButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

@Composable
private fun ChangePinDialog(
    currentPin: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var oldPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.setting_change_pin)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = oldPin,
                    onValueChange = {
                        if (it.length <= 6 && it.all(Char::isDigit)) {
                            oldPin = it
                            error = false
                        }
                    },
                    label = { Text(stringResource(R.string.pin_old_label)) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    isError = error,
                    singleLine = true
                )
                OutlinedTextField(
                    value = newPin,
                    onValueChange = {
                        if (it.length <= 6 && it.all(Char::isDigit)) newPin = it
                    },
                    label = { Text(stringResource(R.string.pin_new_label)) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true
                )
                if (error) {
                    Text(
                        text = stringResource(R.string.pin_wrong),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TvConfirmButton(
                onClick = {
                    if (oldPin == currentPin && newPin.length >= 4) {
                        onSave(newPin)
                    } else {
                        error = true
                    }
                }
            ) {
                Text(stringResource(R.string.save), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TvDialogDismissButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

@Composable
private fun AdminDeviceLocksDialog(
    boundDevices: List<DeviceBinding>,
    onUnbindByUsername: (String) -> Unit,
    onUnbindById: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var usernameInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.admin_device_locks_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.admin_device_locks_desc),
                    style = MaterialTheme.typography.bodySmall
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = usernameInput,
                        onValueChange = { usernameInput = it },
                        label = { Text(stringResource(R.string.admin_unbind_username_hint)) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_unbind_username_input")
                    )
                    TvConfirmButton(
                        onClick = {
                            val target = usernameInput.trim()
                            if (target.isNotEmpty()) {
                                onUnbindByUsername(target)
                                usernameInput = ""
                            }
                        },
                        enabled = usernameInput.isNotBlank(),
                        modifier = Modifier.testTag("admin_unbind_username_button")
                    ) {
                        Text(stringResource(R.string.admin_unbind_button), fontWeight = FontWeight.Bold)
                    }
                }

                HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.5f))

                if (boundDevices.isEmpty()) {
                    Text(
                        text = stringResource(R.string.admin_bound_devices_empty),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        boundDevices.forEach { binding ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF1D1006))
                                    .border(1.dp, ObsidianBorder, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = binding.usernameHint.ifBlank { binding.id.take(10) },
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = binding.boundVirtualMac,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AmberGold
                                    )
                                    if (binding.deviceLabel.isNotBlank()) {
                                        Text(
                                            text = binding.deviceLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                val deleteInteraction = remember { MutableInteractionSource() }
                                val deleteFocused by deleteInteraction.collectIsFocusedAsState()
                                IconButton(
                                    onClick = { onUnbindById(binding.id) },
                                    interactionSource = deleteInteraction,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .then(
                                            if (deleteFocused) {
                                                Modifier
                                                    .background(CrimsonPrimary.copy(alpha = 0.28f))
                                                    .border(2.dp, Color(0xFFFFE57F), CircleShape)
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .testTag("admin_unbind_item_${binding.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = stringResource(R.string.admin_unbind_button),
                                        tint = CrimsonPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TvDialogDismissButton(onClick = onDismiss) {
                Text(stringResource(R.string.ok_label), fontWeight = FontWeight.Bold)
            }
        }
    )
}
