package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val DandoonLightColorScheme = lightColorScheme(
    primary = MintPrimary,
    onPrimary = Color.White,
    primaryContainer = MintContainer,
    onPrimaryContainer = OnMintContainer,
    secondary = AquaSecondary,
    onSecondary = Color.White,
    secondaryContainer = AquaContainer,
    onSecondaryContainer = OnAquaContainer,
    tertiary = BerryPop,
    onTertiary = Color.White,
    tertiaryContainer = BerryContainer,
    onTertiaryContainer = OnBerryContainer,
    background = CreamCanvas,
    onBackground = DeepNavyText,
    surface = SoftWhiteCard,
    onSurface = DeepNavyText,
    surfaceVariant = MintSurfaceVariant,
    onSurfaceVariant = MutedTealText,
    outline = SoftOutline,
    outlineVariant = SoftOutline
)

val DandoonShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun DandoonShadTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = DandoonLightColorScheme,
            typography = AppTypography,
            shapes = DandoonShapes,
            content = content
        )
    }
}
