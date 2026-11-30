package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.UserSettings
import com.example.ui.components.FormatUtils
import com.example.ui.components.LuxuryGeometricShardBackground
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen(
    settings: UserSettings,
    virtualMac: String = "",
    googleUserEmail: String? = null,
    onBack: () -> Unit
) {
    val details = settings.accountDetails
    val unlimited = stringResource(R.string.unlimited_label)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090502))
    ) {
        LuxuryGeometricShardBackground(modifier = Modifier.fillMaxSize())

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF170C04).copy(alpha = 0.86f)
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("account_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.back)
                            )
                        }
                    },
                    title = {
                        Text(
                            text = stringResource(R.string.section_account),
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
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF1A0E05).copy(alpha = 0.86f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .border(
                            1.dp,
                            Color(0xFFF5B951).copy(alpha = 0.38f),
                            RoundedCornerShape(20.dp)
                        )
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        AccountInfoRow(
                            label = stringResource(R.string.username_label),
                            value = settings.credentials.username
                        )
                        AccountDivider()
                        AccountInfoRow(
                            label = stringResource(R.string.account_status),
                            value = if (details.isActive) stringResource(R.string.status_active) else stringResource(R.string.status_expired),
                            valueColor = if (details.isActive) EmeraldLive else ErrorRed
                        )
                        AccountDivider()
                        AccountInfoRow(
                            label = stringResource(R.string.account_expiry),
                            value = FormatUtils.formatEpochDate(details.expDateEpoch, unlimited),
                            valueColor = AmberGold
                        )
                        AccountDivider()
                        AccountInfoRow(
                            label = stringResource(R.string.account_connections),
                            value = "${details.activeCons} / ${details.maxConnections}"
                        )
                        AccountDivider()
                        AccountInfoRow(
                            label = stringResource(R.string.account_created),
                            value = FormatUtils.formatEpochDate(details.createdAtEpoch, "-")
                        )
                        AccountDivider()
                        AccountInfoRow(
                            label = stringResource(R.string.account_trial),
                            value = stringResource(if (details.isTrial) R.string.yes_label else R.string.no_label)
                        )
                        if (details.timezone.isNotBlank()) {
                            AccountDivider()
                            AccountInfoRow(
                                label = stringResource(R.string.account_timezone),
                                value = details.timezone
                            )
                        }
                        if (virtualMac.isNotBlank()) {
                            AccountDivider()
                            AccountInfoRow(
                                label = stringResource(R.string.device_mac_label),
                                value = virtualMac,
                                valueColor = AmberGold,
                                valueTestTag = "account_virtual_mac_value"
                            )
                        }
                        if (!googleUserEmail.isNullOrBlank()) {
                            AccountDivider()
                            AccountInfoRow(
                                label = "Google",
                                value = googleUserEmail,
                                valueTestTag = "account_google_email_value"
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun AccountInfoRow(
    label: String,
    value: String,
    valueColor: Color = Color.White,
    valueTestTag: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = valueColor,
            modifier = if (valueTestTag != null) Modifier.testTag(valueTestTag) else Modifier
        )
    }
}

@Composable
private fun AccountDivider() {
    HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.5f))
}
