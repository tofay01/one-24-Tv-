package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun Modifier.onDpadConfirmKeyDown(
    enabled: Boolean = true,
    onConfirm: () -> Unit
): Modifier = composed {
    val currentEnabled by rememberUpdatedState(enabled)
    val currentOnConfirm by rememberUpdatedState(onConfirm)
    var consumedConfirmDown by remember { mutableStateOf(false) }

    onPreviewKeyEvent { ev ->
        val isConfirm = ev.key == Key.DirectionCenter ||
            ev.key == Key.Enter ||
            ev.key == Key.NumPadEnter
        if (!isConfirm) return@onPreviewKeyEvent false
        when (ev.type) {
            KeyEventType.KeyDown -> {
                if (!currentEnabled) return@onPreviewKeyEvent false
                if (ev.nativeKeyEvent.repeatCount == 0) {
                    consumedConfirmDown = true
                    currentOnConfirm()
                }
                true
            }
            KeyEventType.KeyUp -> {
                if (consumedConfirmDown) {
                    consumedConfirmDown = false
                    true
                } else {
                    false
                }
            }
            else -> false
        }
    }
}

fun Modifier.onDpadConfirmKeyUp(
    enabled: Boolean = true,
    onConfirm: () -> Unit
): Modifier = composed {
    val currentEnabled by rememberUpdatedState(enabled)
    val currentOnConfirm by rememberUpdatedState(onConfirm)
    var pressedConfirmDown by remember { mutableStateOf(false) }

    onPreviewKeyEvent { ev ->
        val isConfirm = ev.key == Key.DirectionCenter ||
            ev.key == Key.Enter ||
            ev.key == Key.NumPadEnter
        if (!isConfirm) return@onPreviewKeyEvent false
        when (ev.type) {
            KeyEventType.KeyDown -> {
                if (!currentEnabled) return@onPreviewKeyEvent false
                if (ev.nativeKeyEvent.repeatCount == 0) {
                    pressedConfirmDown = true
                }
                true
            }
            KeyEventType.KeyUp -> {
                if (pressedConfirmDown) {
                    pressedConfirmDown = false
                    if (currentEnabled) {
                        currentOnConfirm()
                    }
                    true
                } else {
                    false
                }
            }
            else -> false
        }
    }
}

@Composable
fun TvConfirmButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = CrimsonPrimary,
    focusedContainerColor: Color = Color(0xFFFF3D00),
    contentColor: Color = Color.White,
    focusedContentColor: Color = Color.White,
    shape: Shape = RoundedCornerShape(14.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.07f else 1f,
        label = "tv_confirm_btn_scale"
    )
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = shape,
        border = BorderStroke(
            width = if (isFocused) 3.dp else 1.dp,
            color = if (isFocused) Color(0xFFFFF59D) else Color.White.copy(alpha = 0.25f)
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isFocused) focusedContainerColor else containerColor,
            contentColor = if (isFocused) focusedContentColor else contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.42f),
            disabledContentColor = contentColor.copy(alpha = 0.55f)
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
        modifier = modifier
            .scale(scale)
            .then(
                if (isFocused) {
                    Modifier.shadow(
                        elevation = 16.dp,
                        shape = shape,
                        ambientColor = Color(0xFFFFE57F),
                        spotColor = Color(0xFFFFE57F)
                    )
                } else {
                    Modifier
                }
            ),
        content = content
    )
}

@Composable
fun TvDialogDismissButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(14.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1f,
        label = "tv_dismiss_btn_scale"
    )
    TextButton(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = shape,
        border = if (isFocused) BorderStroke(2.5.dp, Color(0xFFFFF59D)) else null,
        colors = ButtonDefaults.textButtonColors(
            containerColor = if (isFocused) Color(0xFF4B2809) else Color.Transparent,
            contentColor = if (isFocused) Color.White else Color(0xFFE7DAC6)
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        modifier = modifier.scale(scale),
        content = content
    )
}

@Composable
fun One24BrandMark(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(if (compact) 40.dp else 54.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_one24_icon),
                contentDescription = stringResource(R.string.app_name),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "ONE ",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Black,
                style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            Text(
                text = "24",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.ExtraBold,
                style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                color = CrimsonPrimary
            )
            Text(
                text = " Tv GOLD",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Black,
                style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
        }
    }
}

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ParentalPinDialog(
    title: String = stringResource(R.string.pin_enter_title),
    description: String = stringResource(R.string.pin_enter_desc),
    onConfirm: (String) -> Boolean,
    onDismiss: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = null,
                tint = AmberGold
            )
        },
        title = { Text(text = title) },
        text = {
            Column {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = pin,
                    onValueChange = {
                        if (it.length <= 6 && it.all(Char::isDigit)) {
                            pin = it
                            isError = false
                        }
                    },
                    singleLine = true,
                    isError = isError,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    label = { Text("PIN") },
                    supportingText = if (isError) {
                        { Text(stringResource(R.string.pin_wrong)) }
                    } else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("parental_pin_input")
                )
            }
        },
        confirmButton = {
            TvConfirmButton(
                onClick = {
                    if (!onConfirm(pin)) {
                        isError = true
                    }
                },
                modifier = Modifier.testTag("parental_pin_confirm_button")
            ) {
                Text(stringResource(R.string.confirm), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TvDialogDismissButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("parental_pin_cancel_button")
            ) {
                Text(stringResource(R.string.cancel), fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

object FormatUtils {
    fun formatEpochDate(epochSeconds: Long, unlimitedLabel: String): String {
        if (epochSeconds <= 0L) return unlimitedLabel
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            sdf.format(Date(epochSeconds * 1000L))
        } catch (_: Throwable) {
            unlimitedLabel
        }
    }

    fun formatDurationMs(ms: Long): String {
        if (ms <= 0L) return "00:00"
        val totalSeconds = ms / 1000L
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0L) {
            String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }
}
