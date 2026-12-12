package com.example.ui.screens

import android.content.Context
import android.os.Build
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.text.method.PasswordTransformationMethod
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.editableText
import androidx.compose.ui.semantics.focused
import androidx.compose.ui.semantics.imeAction
import androidx.compose.ui.semantics.insertTextAtCursor
import androidx.compose.ui.semantics.isEditable
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onImeAction
import androidx.compose.ui.semantics.requestFocus
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setText
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.res.ResourcesCompat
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
import com.example.ui.components.Luxury3DGoldText
import com.example.ui.components.resolveAppLanguageCode
import com.example.ui.viewmodel.AuthUiState
import java.util.concurrent.atomic.AtomicBoolean

@Composable
fun LoginScreen(
    savedCredentials: ServerCredentials,
    authState: AuthUiState,
    selectedLanguage: String = "system",
    virtualMac: String = "",
    googleUserEmail: String? = null,
    isGoogleSignInLoading: Boolean = false,
    onGoogleSignInClick: () -> Unit = {},
    onLanguageChange: (String) -> Unit = {},
    onHostUrlChange: (String) -> Unit = {},
    onLoginClick: (profileName: String, hostUrl: String, username: String, password: String) -> Unit,
    onLoginSuccess: () -> Unit,
    onClearError: () -> Unit
) {
    var username by rememberSaveable { mutableStateOf(savedCredentials.username) }
    var password by rememberSaveable { mutableStateOf(savedCredentials.password) }
    val hiddenHostUrl = savedCredentials.hostUrl.ifBlank { NetworkModule.DEFAULT_HOST_URL }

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
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    var containerWidthPx by remember { mutableIntStateOf(0) }
    val widthDp = if (containerWidthPx > 0) {
        with(density) { containerWidthPx.toDp().value }
    } else {
        configuration.screenWidthDp.toFloat()
    }
    val isWideScreen = widthDp >= 640f
    val isTallPortrait = remember { configuration.screenHeightDp >= 520 }

    val attemptLogin = {
        val cleanUser = username.trim()
        val cleanPass = password.trim()
        if (cleanUser.isEmpty() || cleanPass.isEmpty()) {
            localEmptyError = true
        } else {
            localEmptyError = false
            onLoginClick(
                savedCredentials.profileName,
                hiddenHostUrl,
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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
                .onSizeChanged { containerWidthPx = it.width }
        ) {
            // Dedicated top-left bar for trilingual switcher pill so it never overlaps the login card
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF1A0D04).copy(alpha = 0.90f),
                        modifier = Modifier
                            .border(
                                1.dp,
                                LoginGoldBronze.copy(alpha = 0.72f),
                                RoundedCornerShape(50)
                            )
                            .testTag("login_lang_switcher")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val effectiveLanguage = resolveAppLanguageCode(selectedLanguage, configuration)
                            listOf(
                                "ar" to "العربية",
                                "fr" to "FR",
                                "en" to "EN"
                            ).forEach { (code, label) ->
                                val isSelected = effectiveLanguage.equals(code, ignoreCase = true)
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

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (isWideScreen) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 32.dp, vertical = 12.dp),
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
                                        virtualMac = virtualMac,
                                        googleUserEmail = googleUserEmail,
                                        isGoogleSignInLoading = isGoogleSignInLoading,
                                        onGoogleSignInClick = onGoogleSignInClick,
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
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Spacer(modifier = Modifier.height(4.dp))
                            if (isTallPortrait) {
                                GoldenBrandColumn(compact = true)
                                Spacer(modifier = Modifier.height(10.dp))
                            } else {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        GoldenOne24Medallion(size = 38.dp)
                                        Luxury3DGoldText(
                                            text = "ONE 24 TV ROYAL",
                                            fontSize = 15.sp,
                                            letterSpacing = 0.7.sp,
                                            depthDp = 1.4.dp,
                                            testTag = "login_brand_title"
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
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
                                virtualMac = virtualMac,
                                googleUserEmail = googleUserEmail,
                                isGoogleSignInLoading = isGoogleSignInLoading,
                                onGoogleSignInClick = onGoogleSignInClick,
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
    virtualMac: String,
    googleUserEmail: String?,
    isGoogleSignInLoading: Boolean,
    onGoogleSignInClick: () -> Unit,
    isLoading: Boolean,
    localEmptyError: Boolean,
    authState: AuthUiState,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val cardShape = RoundedCornerShape(22.dp)
    var passwordEditText by remember { mutableStateOf<EditText?>(null) }

    val submitInteraction = remember { MutableInteractionSource() }
    val toggleInteraction = remember { MutableInteractionSource() }

    val submitFocused by submitInteraction.collectIsFocusedAsState()
    val toggleFocused by toggleInteraction.collectIsFocusedAsState()
    val submitScale by animateFloatAsState(
        targetValue = if (submitFocused) 1.025f else 1f,
        label = "loginSubmitScale"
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

            if (virtualMac.isNotBlank()) {
                Spacer(modifier = Modifier.height(if (compact) 6.dp else 8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF140B03).copy(alpha = 0.78f))
                        .border(
                            1.dp,
                            LoginGoldBronze.copy(alpha = 0.45f),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                        .testTag("login_device_mac_badge"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Devices,
                        contentDescription = null,
                        tint = LoginGoldPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${stringResource(R.string.device_mac_label)}: $virtualMac",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFF6C667)
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (compact) 10.dp else 16.dp))

            // Username Field (Native EditText inside golden glass box for 100% Phone + TV IME reliability)
            GoldenNativeTextField(
                value = username,
                onValueChange = onUsernameChange,
                hint = stringResource(R.string.username_label),
                leadingIcon = Icons.Filled.Person,
                enabled = !isLoading,
                isPassword = false,
                showPassword = true,
                fieldTestTag = "login_username_input",
                onEditorAction = {
                    passwordEditText?.let { target ->
                        target.requestFocus()
                        val imm = target.context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                        imm?.showSoftInput(target, InputMethodManager.SHOW_IMPLICIT)
                    }
                }
            )

            Spacer(modifier = Modifier.height(if (compact) 8.dp else 14.dp))

            // Password Field
            GoldenNativeTextField(
                value = password,
                onValueChange = onPasswordChange,
                hint = stringResource(R.string.password_label),
                leadingIcon = Icons.Filled.Lock,
                enabled = !isLoading,
                isPassword = true,
                showPassword = showPassword,
                fieldTestTag = "login_password_input",
                onEditTextReady = { passwordEditText = it },
                onEditorAction = {
                    passwordEditText?.let { et ->
                        val imm = et.context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                        imm?.hideSoftInputFromWindow(et.windowToken, 0)
                    }
                    onSubmit()
                },
                trailingContent = {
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
                            tint = if (toggleFocused) LoginGoldHighlight else Color(0xFFF2DDA6),
                            contentDescription = stringResource(
                                if (showPassword) R.string.hide_password else R.string.show_password
                            )
                        )
                    }
                }
            )

            val errorText = when {
                localEmptyError -> stringResource(R.string.error_empty_fields)
                authState is AuthUiState.Error -> when (authState.reason) {
                    LoginErrorReason.INVALID_URL -> stringResource(R.string.error_connection_failed)
                    LoginErrorReason.INVALID_CREDENTIALS -> stringResource(R.string.error_invalid_credentials)
                    LoginErrorReason.EXPIRED_OR_DISABLED -> stringResource(R.string.error_account_expired)
                    LoginErrorReason.DEVICE_BOUND_OTHER -> stringResource(R.string.error_device_bound_other)
                    LoginErrorReason.GOOGLE_SIGN_IN_REQUIRED -> stringResource(R.string.error_google_signin_required)
                    LoginErrorReason.NETWORK_ERROR -> stringResource(R.string.error_connection_failed)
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
                            .padding(horizontal = 12.dp, vertical = 8.dp),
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
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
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

            Spacer(modifier = Modifier.height(if (compact) 8.dp else 12.dp))

            if (googleUserEmail.isNullOrBlank()) {
                val googleInteraction = remember { MutableInteractionSource() }
                val googleFocused by googleInteraction.collectIsFocusedAsState()
                val googleShape = RoundedCornerShape(12.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (compact) 44.dp else 48.dp)
                        .clip(googleShape)
                        .background(
                            if (googleFocused) Color(0xFF2D1908) else Color(0xFF140B03).copy(alpha = 0.88f)
                        )
                        .border(
                            width = if (googleFocused) 2.dp else 1.dp,
                            color = if (googleFocused) Color(0xFFFFE57F) else LoginGoldBronze.copy(alpha = 0.72f),
                            shape = googleShape
                        )
                        .clickable(
                            enabled = !isLoading && !isGoogleSignInLoading,
                            interactionSource = googleInteraction,
                            indication = LocalIndication.current,
                            onClick = onGoogleSignInClick
                        )
                        .testTag("google_sign_in_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isGoogleSignInLoading) {
                        CircularProgressIndicator(
                            color = LoginGoldPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccountCircle,
                                contentDescription = null,
                                tint = LoginGoldPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.google_sign_in_button),
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFF4D8)
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0E2416).copy(alpha = 0.75f))
                        .border(
                            1.dp,
                            Color(0xFF2ECC71).copy(alpha = 0.55f),
                            RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                        .testTag("google_linked_badge"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        tint = Color(0xFF2ECC71),
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = stringResource(R.string.google_signed_in_badge, googleUserEmail),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFD5F5E3)
                    )
                }
            }
        }
    }
}

@Composable
private fun GoldenNativeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    leadingIcon: ImageVector,
    enabled: Boolean,
    isPassword: Boolean,
    showPassword: Boolean,
    fieldTestTag: String,
    onEditorAction: () -> Unit,
    onEditTextReady: (EditText) -> Unit = {},
    trailingContent: (@Composable () -> Unit)? = null
) {
    var isFocused by remember { mutableStateOf(false) }
    var editTextRef by remember { mutableStateOf<EditText?>(null) }
    val syncingFromCompose = remember { AtomicBoolean(false) }
    val latestValue by rememberUpdatedState(value)
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val latestOnEditorAction by rememberUpdatedState(onEditorAction)
    val shape = RoundedCornerShape(12.dp)

    val focusAndShowKeyboard: () -> Unit = {
        editTextRef?.let { et ->
            et.requestFocus()
            et.post {
                val imm = et.context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                imm?.showSoftInput(et, InputMethodManager.SHOW_IMPLICIT)
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(shape)
            .background(
                if (isFocused) Color(0xFF1F1005).copy(alpha = 0.94f)
                else Color(0xFF0C0602).copy(alpha = 0.84f)
            )
            .border(
                width = if (isFocused) 1.8.dp else 1.2.dp,
                color = if (isFocused) Color(0xFFFFE57F) else LoginGoldBronze.copy(alpha = 0.78f),
                shape = shape
            )
            .padding(start = 14.dp, end = if (trailingContent != null) 4.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .clickable(
                    enabled = enabled,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = focusAndShowKeyboard
                )
                .padding(end = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = if (isFocused) LoginGoldHighlight else LoginGoldPrimary,
                modifier = Modifier.size(21.dp)
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .semantics(mergeDescendants = true) {
                    testTag = fieldTestTag
                    contentDescription = hint
                    editableText = AnnotatedString(latestValue)
                    isEditable = true
                    focused = isFocused
                    onImeAction(if (isPassword) ImeAction.Done else ImeAction.Next) {
                        latestOnEditorAction()
                        true
                    }
                    setText { newText ->
                        latestOnValueChange(newText.text)
                        true
                    }
                    insertTextAtCursor { newText ->
                        latestOnValueChange(latestValue + newText.text)
                        true
                    }
                    requestFocus {
                        editTextRef?.requestFocus() == true
                    }
                    onClick {
                        focusAndShowKeyboard()
                        true
                    }
                },
            contentAlignment = Alignment.CenterStart
        ) {
            AndroidView(
                factory = { ctx ->
                    EditText(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        background = null
                        setPadding(0, 0, 0, 0)
                        gravity = Gravity.CENTER_VERTICAL
                        maxLines = 1
                        isSingleLine = true
                        isFocusable = true
                        isFocusableInTouchMode = true
                        isClickable = true
                        isCursorVisible = true
                        setTextColor(android.graphics.Color.WHITE)
                        setHintTextColor(0xFFBBA992.toInt())
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f)
                        textAlignment = View.TEXT_ALIGNMENT_VIEW_START
                        textDirection = View.TEXT_DIRECTION_FIRST_STRONG
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO
                        }
                        val customFont = runCatching {
                            ResourcesCompat.getFont(ctx, R.font.plus_jakarta_sans)
                        }.getOrNull()
                        if (customFont != null) {
                            typeface = customFont
                        }

                        imeOptions = (if (isPassword) EditorInfo.IME_ACTION_DONE else EditorInfo.IME_ACTION_NEXT) or
                            EditorInfo.IME_FLAG_NO_EXTRACT_UI
                        inputType = if (isPassword) {
                            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                        } else {
                            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                        }
                        transformationMethod = if (isPassword && !showPassword) {
                            PasswordTransformationMethod.getInstance()
                        } else {
                            null
                        }
                        if (customFont != null) {
                            typeface = customFont
                        }

                        addTextChangedListener(object : TextWatcher {
                            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
                            override fun afterTextChanged(s: Editable?) {
                                if (!syncingFromCompose.get()) {
                                    latestOnValueChange(s?.toString().orEmpty())
                                }
                            }
                        })

                        setOnFocusChangeListener { v, hasFocus ->
                            isFocused = hasFocus
                            if (hasFocus && v is EditText) {
                                v.post {
                                    val imm = v.context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                                    imm?.showSoftInput(v, InputMethodManager.SHOW_IMPLICIT)
                                }
                            }
                        }

                        setOnClickListener { v ->
                            v.requestFocus()
                            val imm = v.context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                            imm?.showSoftInput(v, InputMethodManager.SHOW_IMPLICIT)
                        }

                        setOnKeyListener { v, keyCode, event ->
                            if (event.action == KeyEvent.ACTION_UP && keyCode == KeyEvent.KEYCODE_DPAD_CENTER) {
                                v.requestFocus()
                                val imm = v.context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                                imm?.showSoftInput(v, InputMethodManager.SHOW_IMPLICIT)
                                true
                            } else {
                                false
                            }
                        }

                        setOnEditorActionListener { _, actionId, event ->
                            val isAction = actionId == EditorInfo.IME_ACTION_NEXT ||
                                actionId == EditorInfo.IME_ACTION_DONE ||
                                (event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)
                            if (isAction) {
                                latestOnEditorAction()
                                true
                            } else {
                                false
                            }
                        }

                        editTextRef = this
                        onEditTextReady(this)
                    }
                },
                update = { editText ->
                    editTextRef = editText
                    onEditTextReady(editText)
                    if (editText.hint?.toString() != hint) {
                        editText.hint = hint
                    }
                    if (editText.isEnabled != enabled) {
                        editText.isEnabled = enabled
                    }
                    if (isPassword) {
                        val currentlyMasked = editText.transformationMethod is PasswordTransformationMethod
                        val shouldMask = !showPassword
                        if (currentlyMasked != shouldMask) {
                            val selStart = editText.selectionStart.coerceAtLeast(0)
                            val selEnd = editText.selectionEnd.coerceAtLeast(0)
                            val savedTypeface = editText.typeface
                            editText.inputType = if (showPassword) {
                                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                            } else {
                                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                            }
                            editText.transformationMethod = if (showPassword) {
                                null
                            } else {
                                PasswordTransformationMethod.getInstance()
                            }
                            if (savedTypeface != null) {
                                editText.typeface = savedTypeface
                            }
                            val maxLen = editText.text?.length ?: 0
                            editText.setSelection(selStart.coerceAtMost(maxLen), selEnd.coerceAtMost(maxLen))
                        }
                    }
                    if (editText.text?.toString() != value) {
                        syncingFromCompose.set(true)
                        editText.setText(value)
                        val len = editText.text?.length ?: 0
                        editText.setSelection(len)
                        syncingFromCompose.set(false)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        if (trailingContent != null) {
            trailingContent()
        }
    }
}
