package com.velotube.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BackgroundDark = Color(0xFF0F0F0F)
val SurfaceDark = Color(0xFF1F1F1F)
val SurfaceVariantDark = Color(0xFF272727)
val BrandRed = Color(0xFFFF0033)
val TextPrimary = Color(0xFFF1F1F1)
val TextSecondary = Color(0xFFAAAAAA)
val SponsorGreen = Color(0xFF2BA640)

private val VeloTubeColorScheme = darkColorScheme(
    primary = BrandRed,
    onPrimary = Color.White,
    background = BackgroundDark,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondary
)

@Composable
fun VeloTubeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VeloTubeColorScheme,
        content = content
    )
}
