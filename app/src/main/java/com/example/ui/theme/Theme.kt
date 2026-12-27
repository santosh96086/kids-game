package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val KidsLightColorScheme = lightColorScheme(
    primary = SunnyOrange,
    onPrimary = Color.White,
    primaryContainer = HoneyCream,
    onPrimaryContainer = WarmCocoa,
    secondary = MeadowGreen,
    onSecondary = Color.White,
    secondaryContainer = MintMeadow,
    onSecondaryContainer = Color(0xFF0E4725),
    tertiary = SkyBlue,
    onTertiary = Color.White,
    tertiaryContainer = SoftSky,
    onTertiaryContainer = Color(0xFF0C3B75),
    background = CreamBackground,
    onBackground = WarmCocoa,
    surface = CloudSurface,
    onSurface = WarmCocoa,
    surfaceVariant = Color(0xFFFFF0D4),
    onSurfaceVariant = Color(0xFF6B533C),
    outline = SoftOutline,
    error = Color(0xFFE03E36),
    onError = Color.White,
)

private val KidsShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun AnimalVoiceTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = KidsLightColorScheme,
        typography = Typography,
        shapes = KidsShapes,
        content = content,
    )
}
