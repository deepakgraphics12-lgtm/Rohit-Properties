package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RohitLightColorScheme = lightColorScheme(
    primary = RoyalNavy,
    onPrimary = PureWhite,
    primaryContainer = RoyalNavyContainer,
    onPrimaryContainer = RoyalNavy,
    secondary = BurnishedGold,
    onSecondary = RoyalNavy,
    secondaryContainer = SoftGoldTint,
    onSecondaryContainer = RoyalNavy,
    tertiary = WhatsAppGreen,
    onTertiary = PureWhite,
    background = PureWhite,
    onBackground = InkCharcoal,
    surface = PureWhite,
    onSurface = InkCharcoal,
    surfaceVariant = SoftSurface,
    onSurfaceVariant = SlateMuted,
    outline = OutlineGold,
    outlineVariant = OutlineSubtle,
    error = ErrorCrimson,
    onError = PureWhite
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun RohitPropertyTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RohitLightColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
