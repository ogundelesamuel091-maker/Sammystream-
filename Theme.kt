package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SammyDarkColorScheme = darkColorScheme(
    primary = SammyRed,
    onPrimary = SammyWhite,
    primaryContainer = SammyRedContainer,
    onPrimaryContainer = SammyWhite,
    secondary = SammyRedBright,
    onSecondary = SammyWhite,
    secondaryContainer = SammySurfaceElevated,
    onSecondaryContainer = SammyWhite,
    tertiary = SammyGold,
    onTertiary = SammyBlack,
    background = SammyBlack,
    onBackground = SammyWhite,
    surface = SammySurface,
    onSurface = SammyWhite,
    surfaceVariant = SammyCard,
    onSurfaceVariant = SammyTextSecondary,
    outline = SammyOutline,
    outlineVariant = SammySurfaceElevated,
    error = SammyRedBright,
    onError = SammyWhite
)

val SammyShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SammyStreamTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SammyDarkColorScheme,
        typography = SammyTypography,
        shapes = SammyShapes,
        content = content
    )
}
