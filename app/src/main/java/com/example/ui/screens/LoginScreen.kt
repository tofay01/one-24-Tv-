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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.remote.NetworkModule
import com.example.data.repository.LoginErrorReason
import com.example.domain.model.ServerCredentials
import com.example.ui.components.One24BrandMark
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AuthUiState

@Composable
fun LoginScreen(
    savedCredentials: ServerCredentials,
    authState: AuthUiState,
    onLoginClick: (profileName: String, hostUrl: String, username: String, password: String) -> Unit,
    onLoginSuccess: () -> Unit,
    onClearError: () -> Unit
) {
    var profileName by rememberSaveable(savedCredentials.profileName) {
        mutableStateOf(savedCredentials.profileName)
    }
    var hostUrl by rememberSaveable(savedCredentials.hostUrl) {
        mutableStateOf(savedCredentials.hostUrl.ifBlank { NetworkModule.DEFAULT_HOST_URL })
    }
    var username by rememberSaveable(savedCredentials.username) {
        mutableStateOf(savedCredentials.username)
    }
    var password by rememberSaveable(savedCredentials.password) {
        mutableStateOf(savedCredentials.password)
    }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var showAdvancedServer by rememberSaveable { mutableStateOf(false) }
    var localEmptyError by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(authState) {
        if (authState is AuthUiState.Success) {
            onLoginSuccess()
        }
    }

    val isLoading = authState is AuthUiState.Loading

    val attemptLogin = {
        val cleanHost = hostUrl.trim().ifBlank { NetworkModule.DEFAULT_HOST_URL }
        val cleanUser = username.trim()
        val cleanPass = password.trim()
        if (cleanUser.isEmpty() || cleanPass.isEmpty()) {
            localEmptyError = true
        } else {
            localEmptyError = false
            onLoginClick(profileName, cleanHost, cleanUser, cleanPass)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground)
    ) {
        Image(
            painter = painterResource(id = R.drawable.one24_hero_banner_1795293568087),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.42f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF071126).copy(alpha = 0.72f),
                            ObsidianBackground.copy(alpha = 0.90f),
                            ObsidianBackground
                        )
                    )
                )
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
        ) {
            val isWideScreen = maxWidth >= 680.dp

            if (isWideScreen) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 32.dp, vertical = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ClassicBrandPanel(
                        modifier = Modifier.weight(1f, fill = false).widthIn(max = 380.dp)
                    )
                    ClassicLoginFormCard(
                        profileName = profileName,
                        onProfileNameChange = { profileName = it },
                        hostUrl = hostUrl,
                        onHostUrlChange = {
                            hostUrl = it
                            localEmptyError = false
                            if (authState is AuthUiState.Error) onClearError()
                        },
                        username = username,
                        onUsernameChange = {
                            username = it
                            localEmptyError = false
                            if (authState is AuthUiState.Error) onClearError()
                        },
                        password = password,
                        onPasswordChange = {
                            password = it
                            localEmptyError = false
                            if (authState is AuthUiState.Error) onClearError()
                        },
                        showPassword = showPassword,
                        onTogglePassword = { showPassword = !showPassword },
                        showAdvancedServer = showAdvancedServer,
                        onToggleAdvancedServer = { showAdvancedServer = !showAdvancedServer },
                        isLoading = isLoading,
                        localEmptyError = localEmptyError,
                        authState = authState,
                        onSubmit = attemptLogin,
                        modifier = Modifier.weight(1f, fill = false).widthIn(max = 460.dp)
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    One24BrandMark(compact = true)
                    Spacer(modifier = Modifier.height(6.dp))
                    ServerConnectedBadge()
                    Spacer(modifier = Modifier.height(14.dp))
                    ClassicLoginFormCard(
                        profileName = profileName,
                        onProfileNameChange = { profileName = it },
                        hostUrl = hostUrl,
                        onHostUrlChange = {
                            hostUrl = it
                            localEmptyError = false
                            if (authState is AuthUiState.Error) onClearError()
                        },
                        username = username,
                        onUsernameChange = {
                            username = it
                            localEmptyError = false
                            if (authState is AuthUiState.Error) onClearError()
                        },
                        password = password,
                        onPasswordChange = {
                            password = it
                            localEmptyError = false
                            if (authState is AuthUiState.Error) onClearError()
                        },
                        showPassword = showPassword,
                        onTogglePassword = { showPassword = !showPassword },
                        showAdvancedServer = showAdvancedServer,
                        onToggleAdvancedServer = { showAdvancedServer = !showAdvancedServer },
                        isLoading = isLoading,
                        localEmptyError = localEmptyError,
                        authState = authState,
                        onSubmit = attemptLogin,
                        modifier = Modifier.fillMaxWidth().widthIn(max = 480.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ClassicBrandPanel(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(28.dp))
                .border(2.dp, CrimsonPrimary.copy(alpha = 0.65f), RoundedCornerShape(28.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.one24_launcher_icon_1795293568934),
                contentDescription = stringResource(R.string.app_name),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        One24BrandMark()
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.brand_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(14.dp))
        ServerConnectedBadge()
    }
}

@Composable
private fun ServerConnectedBadge() {
    Surface(
        shape = RoundedCornerShape(50),
        color = EmeraldContainer.copy(alpha = 0.85f),
        modifier = Modifier.border(1.dp, EmeraldLive.copy(alpha = 0.45f), RoundedCornerShape(50))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(EmeraldLive)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.server_bound_badge),
                style = MaterialTheme.typography.labelMedium,
                color = EmeraldLive
            )
        }
    }
}

@Composable
private fun ClassicLoginFormCard(
    profileName: String,
    onProfileNameChange: (String) -> Unit,
    hostUrl: String,
    onHostUrlChange: (String) -> Unit,
    username: String,
    onUsernameChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    showPassword: Boolean,
    onTogglePassword: () -> Unit,
    showAdvancedServer: Boolean,
    onToggleAdvancedServer: () -> Unit,
    isLoading: Boolean,
    localEmptyError: Boolean,
    authState: AuthUiState,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.border(1.dp, ObsidianBorder, RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        color = ObsidianCard.copy(alpha = 0.94f),
        tonalElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = stringResource(R.string.login_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.login_desc),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                OutlinedTextField(
                    value = username,
                    onValueChange = onUsernameChange,
                    label = { Text(stringResource(R.string.username_label)) },
                    leadingIcon = {
                        Icon(Icons.Filled.Person, contentDescription = null)
                    },
                    singleLine = true,
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_username_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = onPasswordChange,
                    label = { Text(stringResource(R.string.password_label)) },
                    leadingIcon = {
                        Icon(Icons.Filled.Lock, contentDescription = null)
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = onTogglePassword,
                            modifier = Modifier.testTag("login_password_toggle")
                        ) {
                            Icon(
                                imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = stringResource(
                                    if (showPassword) R.string.hide_password else R.string.show_password
                                )
                            )
                        }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_password_input")
                )
            }

            val errorText = when {
                localEmptyError -> stringResource(R.string.error_empty_fields)
                authState is AuthUiState.Error -> when (authState.reason) {
                    LoginErrorReason.INVALID_URL -> stringResource(R.string.error_connection_failed)
                    LoginErrorReason.INVALID_CREDENTIALS -> stringResource(R.string.error_invalid_credentials)
                    LoginErrorReason.EXPIRED_OR_DISABLED -> stringResource(R.string.error_account_expired)
                    LoginErrorReason.NETWORK_ERROR -> stringResource(R.string.error_connection_failed) +
                        if (authState.detail.isNotBlank()) " (${authState.detail})" else ""
                }
                else -> null
            }

            AnimatedVisibility(visible = errorText != null) {
                if (errorText != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.errorContainer)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = errorText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = onSubmit,
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrimsonPrimary,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("login_submit_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.connecting),
                        style = MaterialTheme.typography.titleMedium
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.login_button),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onToggleAdvancedServer)
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .testTag("login_toggle_server_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Dns,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.server_options_toggle),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = if (showAdvancedServer) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            AnimatedVisibility(visible = showAdvancedServer) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianSurfaceElevated.copy(alpha = 0.7f))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        OutlinedTextField(
                            value = hostUrl,
                            onValueChange = onHostUrlChange,
                            label = { Text(stringResource(R.string.host_url_label)) },
                            placeholder = { Text(stringResource(R.string.host_url_hint)) },
                            leadingIcon = {
                                Icon(Icons.Filled.Dns, contentDescription = null)
                            },
                            singleLine = true,
                            enabled = !isLoading,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Uri,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_host_input")
                        )
                    }

                    OutlinedTextField(
                        value = profileName,
                        onValueChange = onProfileNameChange,
                        label = { Text(stringResource(R.string.profile_name_label)) },
                        placeholder = { Text(stringResource(R.string.profile_name_hint)) },
                        leadingIcon = {
                            Icon(Icons.Filled.Badge, contentDescription = null)
                        },
                        singleLine = true,
                        enabled = !isLoading,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_profile_input")
                    )
                }
            }
        }
    }
}
