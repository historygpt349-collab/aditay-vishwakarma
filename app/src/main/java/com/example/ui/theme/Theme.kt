package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LifeParticlesLightScheme = lightColorScheme(
    primary = SkyPrimary,
    onPrimary = Color.White,
    primaryContainer = SkyContainer,
    onPrimaryContainer = OnSkyContainer,
    secondary = QuantumIndigo,
    onSecondary = Color.White,
    secondaryContainer = IndigoContainer,
    onSecondaryContainer = OnIndigoContainer,
    tertiary = EmeraldAccent,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = OnEmeraldContainer,
    background = CanvasBackground,
    onBackground = InkSlate,
    surface = SurfaceWhite,
    onSurface = InkSlate,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = SlateBody,
    outline = BorderHairline,
    outlineVariant = BorderSubtle,
    error = RoseHeart,
    onError = Color.White
)

val LifeParticlesShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LifeParticlesTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LifeParticlesLightScheme,
        typography = LifeParticlesTypography,
        shapes = LifeParticlesShapes,
        content = content
    )
}
