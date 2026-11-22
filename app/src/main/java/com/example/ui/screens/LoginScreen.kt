package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.remote.NetworkModule
import com.example.data.repository.LoginErrorReason
import com.example.domain.model.ServerCredentials
import com.example.ui.components.GoldenBrandColumn
import com.example.ui.components.GoldenOne24Medallion
import com.example.ui.components.GoldenSilkBackdrop
import com.example.ui.components.LoginBgDeep
import com.example.ui.components.LoginBgWarm
import com.example.ui.components.LoginGoldBronze
import com.example.ui.components.LoginGoldHighlight
import com.example.ui.components.LoginGoldPrimary
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.viewmodel.AuthUiState

@Composable
fun LoginScreen(
    savedCredentials: ServerCredentials,
    authState: AuthUiState,
    selectedLanguage: String = "ar",
    onLanguageChange: (String) -> Unit = {},
    onLoginClick: (profileName: String, hostUrl: String, username: String, password: String) -> Unit,
    onLoginSuccess: () -> Unit,
    onClearError: () -> Unit
) {
    var username by rememberSaveable { mutableStateOf(savedCredentials.username) }
    var password by rememberSaveable { mutableStateOf(savedCredentials.password) }

    // Populate saved credentials once if fields are still untouched
    LaunchedEffect(savedCredentials.username, savedCredentials.password) {
        if (username.isEmpty() && savedCredentials.username.isNotEmpty()) {
            username = savedCredentials.username
        }
        if (password.isEmpty() && savedCredentials.password.isNotEmpty()) {
            password = savedCredentials.password
        }
    }

    var showPassword by rememberSaveable { mutableStateOf(false) }
    var localEmptyError by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(authState) {
        if (authState is AuthUiState.Success) {
            onLoginSuccess()
        }
    }

    val isLoading = authState is AuthUiState.Loading
    val activeLayoutDirection = LocalLayoutDirection.current

    val attemptLogin = {
        val cleanUser = username.trim()
        val cleanPass = password.trim()
        if (cleanUser.isEmpty() || cleanPass.isEmpty()) {
            localEmptyError = true
        } else {
            localEmptyError = false
            onLoginClick(
                savedCredentials.profileName,
                NetworkModule.DEFAULT_HOST_URL,
                cleanUser,
                cleanPass
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(LoginBgWarm, Color(0xFF110702), LoginBgDeep),
                    radius = 1400f
                )
            )
    ) {
        // Faint dark cinema gallery texture at low alpha like the golden reference backdrop
        Image(
            painter = painterResource(id = R.drawable.one24_hero_banner_1795293568087),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.15f)
        )

        // Warm vignette & golden silk waves
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            LoginBgDeep.copy(alpha = 0.72f),
                            Color.Transparent,
                            LoginBgDeep.copy(alpha = 0.72f)
                        )
                    )
                )
        )
        GoldenSilkBackdrop(modifier = Modifier.fillMaxSize())

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
        ) {
            val isWideScreen = maxWidth >= 640.dp
            // Capture initial screen height class before keyboard shrinks imePadding so the form never swaps branches while typing
            val isTallPortrait = remember { maxHeight >= 520.dp }

            if (isWideScreen) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 32.dp, vertical = 22.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides activeLayoutDirection) {
                                GoldenBrandColumn(
                                    compact = false,
                                    modifier = Modifier
                                        .weight(1f, fill = false)
                                        .widthIn(max = 360.dp)
                                )
                            }
                            CompositionLocalProvider(LocalLayoutDirection provides activeLayoutDirection) {
                                GoldenLoginFormCard(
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
                                    isLoading = isLoading,
                                    localEmptyError = localEmptyError,
                                    authState = authState,
                                    onSubmit = attemptLogin,
                                    modifier = Modifier
                                        .weight(1f, fill = false)
                                        .widthIn(max = 470.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Spacer(modifier = Modifier.height(if (isTallPortrait) 26.dp else 18.dp))
                        if (isTallPortrait) {
                            GoldenBrandColumn(compact = true)
                            Spacer(modifier = Modifier.height(10.dp))
                        } else {
                            GoldenOne24Medallion(size = 58.dp)
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                        GoldenLoginFormCard(
                            compact = true,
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
                            isLoading = isLoading,
                            localEmptyError = localEmptyError,
                            authState = authState,
                            onSubmit = attemptLogin,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 460.dp)
                        )
                    }
                }
            }

            // Compact trilingual switcher pill in top-end corner
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF1A0D04).copy(alpha = 0.88f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .border(
                            1.dp,
                            LoginGoldBronze.copy(alpha = 0.72f),
                            RoundedCornerShape(50)
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(
                            "ar" to "العربية",
                            "fr" to "FR",
                            "en" to "EN"
                        ).forEach { (code, label) ->
                            val isSelected = selectedLanguage.equals(code, ignoreCase = true)
                            val interaction = remember { MutableInteractionSource() }
                            val focused by interaction.collectIsFocusedAsState()
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        when {
                                            focused -> Color(0xFFFF6D00)
                                            isSelected -> LoginGoldPrimary
                                            else -> Color.Transparent
                                        }
                                    )
                                    .then(
                                        if (focused) Modifier.border(1.5.dp, Color(0xFFFFE57F), RoundedCornerShape(50))
                                        else Modifier
                                    )
                                    .clickable(
                                        interactionSource = interaction,
                                        indication = LocalIndication.current
                                    ) { onLanguageChange(code) }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                                    .testTag("login_lang_$code")
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isSelected || focused) FontWeight.Bold else FontWeight.Medium,
                                    color = when {
                                        focused -> Color.White
                                        isSelected -> Color(0xFF160B02)
                                        else -> Color(0xFFE7DBC8)
                                    }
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
private fun GoldenLoginFormCard(
    username: String,
    onUsernameChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    showPassword: Boolean,
    onTogglePassword: () -> Unit,
    isLoading: Boolean,
    localEmptyError: Boolean,
    authState: AuthUiState,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val cardShape = RoundedCornerShape(22.dp)
    val keyboardController = LocalSoftwareKeyboardController.current
    val usernameFocus = remember { FocusRequester() }
    val passwordFocus = remember { FocusRequester() }

    val usernameInteraction = remember { MutableInteractionSource() }
    val passwordInteraction = remember { MutableInteractionSource() }
    val submitInteraction = remember { MutableInteractionSource() }
    val toggleInteraction = remember { MutableInteractionSource() }

    val submitFocused by submitInteraction.collectIsFocusedAsState()
    val toggleFocused by toggleInteraction.collectIsFocusedAsState()
    val submitScale by animateFloatAsState(
        targetValue = if (submitFocused) 1.025f else 1f,
        label = "loginSubmitScale"
    )

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color(0xFF1F1005).copy(alpha = 0.94f),
        unfocusedContainerColor = Color(0xFF0C0602).copy(alpha = 0.84f),
        disabledContainerColor = Color(0xFF0C0602).copy(alpha = 0.55f),
        focusedBorderColor = Color(0xFFFFE57F),
        unfocusedBorderColor = LoginGoldBronze.copy(alpha = 0.78f),
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        cursorColor = LoginGoldPrimary,
        focusedLeadingIconColor = LoginGoldHighlight,
        unfocusedLeadingIconColor = LoginGoldPrimary,
        focusedTrailingIconColor = LoginGoldHighlight,
        unfocusedTrailingIconColor = Color(0xFFF2DDA6),
        focusedPlaceholderColor = Color(0xFFCCB89E),
        unfocusedPlaceholderColor = Color(0xFFBBA992)
    )

    val inputTextStyle = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        color = Color.White,
        fontSize = 15.5.sp,
        fontWeight = FontWeight.Medium,
        textDirection = TextDirection.ContentOrLtr
    )

    Box(
        modifier = modifier
            .shadow(22.dp, cardShape, ambientColor = LoginGoldBronze, spotColor = LoginGoldPrimary)
            .clip(cardShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF2B1707).copy(alpha = 0.90f),
                        Color(0xFF160B03).copy(alpha = 0.94f),
                        Color(0xFF0E0602).copy(alpha = 0.96f)
                    )
                )
            )
            .border(
                width = 1.8.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        LoginGoldHighlight,
                        LoginGoldBronze,
                        Color(0xFFFFF1BF),
                        LoginGoldBronze,
                        LoginGoldHighlight
                    )
                ),
                shape = cardShape
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (compact) 16.dp else 22.dp, vertical = if (compact) 14.dp else 22.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.PersonAdd,
                    contentDescription = null,
                    tint = LoginGoldPrimary,
                    modifier = Modifier.size(if (compact) 24.dp else 28.dp)
                )
                Text(
                    text = stringResource(R.string.login_title),
                    fontSize = if (compact) 20.sp else 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFFF4D8)
                )
            }

            Spacer(modifier = Modifier.height(if (compact) 6.dp else 10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                LoginGoldHighlight.copy(alpha = 0.85f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Spacer(modifier = Modifier.height(if (compact) 6.dp else 12.dp))

            Text(
                text = stringResource(R.string.login_desc),
                fontSize = if (compact) 12.sp else 13.5.sp,
                lineHeight = if (compact) 16.sp else 19.sp,
                color = Color(0xFFE7DAC6)
            )

            Spacer(modifier = Modifier.height(if (compact) 10.dp else 18.dp))

            // Username Field
            OutlinedTextField(
                value = username,
                onValueChange = onUsernameChange,
                textStyle = inputTextStyle,
                placeholder = {
                    Text(
                        text = stringResource(R.string.username_label),
                        fontSize = 14.5.sp
                    )
                },
                leadingIcon = {
                    Icon(Icons.Filled.Person, contentDescription = null)
                },
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                interactionSource = usernameInteraction,
                singleLine = true,
                enabled = !isLoading,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { passwordFocus.requestFocus() }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(usernameFocus)
                    .onPreviewKeyEvent { ev ->
                        if (ev.type == KeyEventType.KeyDown &&
                            (ev.key == Key.DirectionCenter || ev.key == Key.Enter || ev.key == Key.NumPadEnter)
                        ) {
                            keyboardController?.show()
                        }
                        false
                    }
                    .testTag("login_username_input")
            )

            Spacer(modifier = Modifier.height(if (compact) 8.dp else 14.dp))

            // Password Field
            OutlinedTextField(
                value = password,
                onValueChange = onPasswordChange,
                textStyle = inputTextStyle,
                placeholder = {
                    Text(
                        text = stringResource(R.string.password_label),
                        fontSize = 14.5.sp
                    )
                },
                leadingIcon = {
                    Icon(Icons.Filled.Lock, contentDescription = null)
                },
                trailingIcon = {
                    IconButton(
                        onClick = onTogglePassword,
                        interactionSource = toggleInteraction,
                        modifier = Modifier
                            .then(
                                if (toggleFocused) {
                                    Modifier.border(1.5.dp, Color(0xFFFFE57F), RoundedCornerShape(50))
                                } else {
                                    Modifier
                                }
                            )
                            .testTag("login_password_toggle")
                    ) {
                        Icon(
                            imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = stringResource(
                                if (showPassword) R.string.hide_password else R.string.show_password
                            )
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                interactionSource = passwordInteraction,
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                enabled = !isLoading,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        keyboardController?.hide()
                        onSubmit()
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(passwordFocus)
                    .onPreviewKeyEvent { ev ->
                        if (ev.type == KeyEventType.KeyDown &&
                            (ev.key == Key.DirectionCenter || ev.key == Key.Enter || ev.key == Key.NumPadEnter)
                        ) {
                            keyboardController?.show()
                        }
                        false
                    }
                    .testTag("login_password_input")
            )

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
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.errorContainer)
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = errorText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(if (compact) 12.dp else 20.dp))

            // Golden Metallic Submit Button
            val buttonShape = RoundedCornerShape(12.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compact) 46.dp else 54.dp)
                    .scale(submitScale)
                    .shadow(
                        elevation = if (submitFocused) 16.dp else 8.dp,
                        shape = buttonShape,
                        ambientColor = LoginGoldPrimary,
                        spotColor = LoginGoldHighlight
                    )
                    .clip(buttonShape)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = if (submitFocused) {
                                listOf(Color(0xFFFF8F00), Color(0xFFFFE082), Color(0xFFFF9100))
                            } else {
                                listOf(Color(0xFFD28120), Color(0xFFF6C667), Color(0xFFFBE19C), Color(0xFFD58625))
                            }
                        )
                    )
                    .border(
                        width = if (submitFocused) 2.5.dp else 1.dp,
                        color = if (submitFocused) Color(0xFFFFF8D6) else LoginGoldHighlight.copy(alpha = 0.7f),
                        shape = buttonShape
                    )
                    .clickable(
                        enabled = !isLoading,
                        interactionSource = submitInteraction,
                        indication = LocalIndication.current,
                        onClick = onSubmit
                    )
                    .testTag("login_submit_button"),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFF140A02),
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.connecting),
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF140A02)
                        )
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = Color(0xFF140A02),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.login_button),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF140A02)
                        )
                    }
                }
            }
        }
    }
}
