package tg.univlome.locationdevoiture.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Champ texte moderne pour l'authentification avec animation
 */
@Composable
fun ModernAuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions(),
    keyboardActions: KeyboardActions = KeyboardActions(),
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    errorMessage: String? = null
) {
    val isDarkTheme = isSystemInDarkTheme()
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> MaterialTheme.colorScheme.error
            isFocused -> MaterialTheme.colorScheme.primary
            else -> if (isDarkTheme) Color(0xFF424242) else Color(0xFFE0E0E0)
        },
        animationSpec = tween(200)
    )

    val borderWidth by animateDpAsState(
        targetValue = if (isFocused) 2.dp else 1.5.dp,
        animationSpec = tween(200)
    )

    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .shadow(
                    elevation = if (isFocused) 8.dp else 2.dp,
                    shape = RoundedCornerShape(14.dp),
                    clip = false
                )
                .background(
                    color = if (isError) {
                        if (isDarkTheme) Color(0xFF5F2C2C) else Color(0xFFFCE4EC)
                    } else {
                        if (isDarkTheme) Color(0xFF363636) else Color.White
                    },
                    shape = RoundedCornerShape(14.dp)
                )
                .border(
                    width = borderWidth,
                    color = borderColor,
                    shape = RoundedCornerShape(14.dp)
                )
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isFocused) MaterialTheme.colorScheme.primary else if (isDarkTheme) Color(0xFF9E9E9E) else Color(0xFF9E9E9E),
                    modifier = Modifier.size(24.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    textStyle = TextStyle(
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    visualTransformation = visualTransformation,
                    singleLine = true,
                    interactionSource = interactionSource,
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (value.isEmpty()) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFBDBDBD)
                                )
                            }
                            innerTextField()
                        }
                    }
                )

                if (trailingIcon != null) {
                    trailingIcon()
                }
            }
        }

        if (isError && errorMessage != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 16.dp)
            )
        }
    }
}

/**
 * Bouton gradient premium pour l'authentification
 */
@Composable
fun PremiumAuthButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    gradient: Brush? = null
) {
    val isDarkTheme = isSystemInDarkTheme()

    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(14.dp),
                clip = false
            ),
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = if (isDarkTheme) Color(0xFF505050) else Color(0xFFE0E0E0)
        ),
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = gradient ?: Brush.linearGradient(
                        colors = if (isDarkTheme) {
                            listOf(
                                Color(0xFF42A5F5),
                                Color(0xFF1E88E5)
                            )
                        } else {
                            listOf(
                                Color(0xFF1976D2),
                                Color(0xFF1565C0)
                            )
                        }
                    ),
                    shape = RoundedCornerShape(14.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontSize = 16.sp
                )
            }
        }
    }
}

/**
 * Diviseur avec texte pour les écrans d'authentification
 */
@Composable
fun DividerWithText(text: String, modifier: Modifier = Modifier) {
    val isDarkTheme = isSystemInDarkTheme()
    val dividerColor = if (isDarkTheme) Color(0xFF424242) else Color(0xFFE0E0E0)
    val textColor = if (isDarkTheme) Color(0xFFB0B0B0) else Color(0xFF9E9E9E)

    Row(
        modifier = modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Divider(
            modifier = Modifier
                .weight(1f)
                .height(1.dp),
            color = dividerColor
        )

        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp),
            style = MaterialTheme.typography.bodySmall,
            color = textColor
        )

        Divider(
            modifier = Modifier
                .weight(1f)
                .height(1.dp),
            color = dividerColor
        )
    }
}

/**
 * En-tête élégant pour les écrans d'authentification
 */
@Composable
fun AuthHeader(
    title: String,
    subtitle: String,
    icon: String = "🚗",
    modifier: Modifier = Modifier
) {
    val isDarkTheme = isSystemInDarkTheme()

    Column(
        modifier = modifier
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Gradient background circle for icon
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(
                    brush = Brush.linearGradient(
                        colors = if (isDarkTheme) {
                            listOf(
                                Color(0xFF42A5F5).copy(alpha = 0.2f),
                                Color(0xFFFF9100).copy(alpha = 0.2f)
                            )
                        } else {
                            listOf(
                                Color(0xFF1976D2).copy(alpha = 0.1f),
                                Color(0xFFFF6F00).copy(alpha = 0.1f)
                            )
                        }
                    ),
                    shape = RoundedCornerShape(20.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = icon,
                fontSize = 44.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFF9E9E9E),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

/**
 * Indicateur de force du mot de passe
 */
@Composable
fun PasswordStrengthIndicator(
    password: String,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = isSystemInDarkTheme()
    val strength = calculatePasswordStrength(password)
    val strengthColor = when (strength) {
        PasswordStrength.WEAK -> Color(0xFFB00020)
        PasswordStrength.MEDIUM -> Color(0xFFFFC107)
        PasswordStrength.STRONG -> Color(0xFF4CAF50)
    }
    val strengthText = when (strength) {
        PasswordStrength.WEAK -> "Faible"
        PasswordStrength.MEDIUM -> "Moyen"
        PasswordStrength.STRONG -> "Fort"
    }
    val emptyColor = if (isDarkTheme) Color(0xFF424242) else Color(0xFFE0E0E0)

    Row(
        modifier = modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        repeat(3) { index ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .background(
                        color = if (index < strength.value) strengthColor else emptyColor,
                        shape = RoundedCornerShape(2.dp)
                    )
            )
        }

        Text(
            text = strengthText,
            style = MaterialTheme.typography.labelSmall,
            color = strengthColor
        )
    }
}

enum class PasswordStrength(val value: Int) {
    WEAK(1),
    MEDIUM(2),
    STRONG(3)
}

private fun calculatePasswordStrength(password: String): PasswordStrength {
    var strength = 0
    if (password.length >= 8) strength++
    if (password.any { it.isUpperCase() } && password.any { it.isLowerCase() }) strength++
    if (password.any { it.isDigit() } || password.any { !it.isLetterOrDigit() }) strength++

    return when (strength) {
        0, 1 -> PasswordStrength.WEAK
        2 -> PasswordStrength.MEDIUM
        else -> PasswordStrength.STRONG
    }
}

/**
 * Checkbox élégant pour les conditions
 */
@Composable
fun AcceptanceCheckbox(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = isSystemInDarkTheme()
    val textColor = if (isDarkTheme) Color(0xFFB0B0B0) else Color(0xFF616161)
    val uncheckedColor = if (isDarkTheme) Color(0xFF757575) else Color(0xFFBDBDBD)

    Row(
        modifier = modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.size(24.dp),
            colors = CheckboxDefaults.colors(
                checkedColor = MaterialTheme.colorScheme.primary,
                uncheckedColor = uncheckedColor
            )
        )

        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = textColor,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}

