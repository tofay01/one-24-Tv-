package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Cached
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.UserSettings
import com.example.domain.model.CategoryItem
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: UserSettings,
    liveCategories: List<CategoryItem>,
    isRefreshing: Boolean,
    onBack: () -> Unit,
    onLanguageChange: (String) -> Unit = {},
    onStreamFormatChange: (String) -> Unit,
    onTimeFormat24hChange: (Boolean) -> Unit,
    onAutoPlayLastChange: (Boolean) -> Unit,
    onParentalEnabledChange: (Boolean) -> Unit,
    onParentalPinChange: (String) -> Unit,
    onToggleCategoryLock: (CategoryItem) -> Unit,
    onClearCacheRefresh: () -> Unit,
    onLogoutConfirm: () -> Unit
) {
    var showPinDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showCategoryLocksDialog by remember { mutableStateOf(false) }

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
                    modifier = Modifier.testTag("confirm_logout_button")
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
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleCategoryLock(cat) }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = cat.categoryName,
                                style = MaterialTheme.typography.bodyMedium,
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
                TextButton(onClick = { showCategoryLocksDialog = false }) {
                    Text(stringResource(R.string.confirm))
                }
            }
        )
    }

    Scaffold(
        containerColor = ObsidianBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ObsidianSurface),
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
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ObsidianCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(20.dp))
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
                            OutlinedButton(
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
                                OutlinedButton(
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

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ObsidianCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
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

                    Button(
                        onClick = { showLogoutDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CrimsonPrimary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("settings_logout_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.setting_edit_server))
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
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
            modifier = Modifier.testTag(testTag)
        )
    }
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
            Button(
                onClick = {
                    if (oldPin == currentPin && newPin.length >= 4) {
                        onSave(newPin)
                    } else {
                        error = true
                    }
                }
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
