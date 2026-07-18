package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.AbsoluteCutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class AstraColors(
    val backgroundBrush: Brush,
    val cardBackground: Color,
    val cardBorderColor: Color,
    val textColor: Color,
    val textColorSecondary: Color,
    val accentColor: Color,
    val cardShape: Shape,
    val fontFamily: FontFamily,
    val blurIntensity: Dp,
    val isGlass: Boolean,
    val isNeonGlow: Boolean = false,
    val cardBorderWidth: Dp = 1.dp
)

val LocalAstraColors = staticCompositionLocalOf {
    AstraColors(
        backgroundBrush = Brush.verticalGradient(listOf(Color(0xFF0F0C1B), Color(0xFF15102A))),
        cardBackground = Color(0x22FFFFFF),
        cardBorderColor = Color(0x33FFFFFF),
        textColor = Color.White,
        textColorSecondary = Color(0x99FFFFFF),
        accentColor = Color(0xFF00D2FF),
        cardShape = RoundedCornerShape(20.dp),
        fontFamily = FontFamily.SansSerif,
        blurIntensity = 20.dp,
        isGlass = true
    )
}

@Composable
fun AstraTheme(
    themeName: String,
    customAccentHex: String? = null,
    content: @Composable () -> Unit
) {
    val baseAccent = if (customAccentHex != null) {
        try { Color(android.graphics.Color.parseColor(customAccentHex)) } catch (e: Exception) { Color(0xFF00D2FF) }
    } else {
        when (themeName) {
            "Liquid Glass" -> Color(0xFF00D2FF)
            "Cyberpunk" -> Color(0xFFFF007F)
            "Forest" -> Color(0xFF81C784)
            "Minimal" -> Color.White
            "AMOLED" -> Color(0xFFBB86FC)
            "Pastel" -> Color(0xFFFF8A80)
            "Artistic Flair" -> Color(0xFF60A5FA)
            else -> Color(0xFF00D2FF)
        }
    }

    val astraColors = when (themeName) {
        "Cyberpunk" -> AstraColors(
            backgroundBrush = Brush.verticalGradient(listOf(Color(0xFF020202), Color(0xFF090514))),
            cardBackground = Color(0xFF0C0C14),
            cardBorderColor = baseAccent,
            textColor = Color(0xFF39FF14), // Neon green text
            textColorSecondary = Color(0xFF00FFFF), // Cyan subtext
            accentColor = baseAccent,
            cardShape = AbsoluteCutCornerShape(6.dp),
            fontFamily = FontFamily.Monospace,
            blurIntensity = 0.dp,
            isGlass = false,
            isNeonGlow = true,
            cardBorderWidth = 1.5.dp
        )
        "Forest" -> AstraColors(
            backgroundBrush = Brush.verticalGradient(listOf(Color(0xFF1B2E1C), Color(0xFF0D170E))),
            cardBackground = Color(0x22FFFFFF),
            cardBorderColor = Color(0x2281C784),
            textColor = Color(0xFFE8F5E9),
            textColorSecondary = Color(0xAA81C784),
            accentColor = baseAccent,
            cardShape = RoundedCornerShape(24.dp),
            fontFamily = FontFamily.Serif,
            blurIntensity = 8.dp,
            isGlass = true,
            cardBorderWidth = 1.dp
        )
        "Minimal" -> AstraColors(
            backgroundBrush = Brush.verticalGradient(listOf(Color(0xFFF9F9F9), Color(0xFFFFFFFF))),
            cardBackground = Color(0x05000000),
            cardBorderColor = Color(0xFFE0E0E0),
            textColor = Color(0xFF111111),
            textColorSecondary = Color(0xFF666666),
            accentColor = Color(0xFF111111),
            cardShape = RoundedCornerShape(4.dp),
            fontFamily = FontFamily.SansSerif,
            blurIntensity = 0.dp,
            isGlass = false,
            cardBorderWidth = 1.dp
        )
        "AMOLED" -> AstraColors(
            backgroundBrush = Brush.verticalGradient(listOf(Color.Black, Color.Black)),
            cardBackground = Color.Black,
            cardBorderColor = Color(0x33FFFFFF),
            textColor = Color.White,
            textColorSecondary = Color(0x88FFFFFF),
            accentColor = baseAccent,
            cardShape = RoundedCornerShape(12.dp),
            fontFamily = FontFamily.SansSerif,
            blurIntensity = 0.dp,
            isGlass = false,
            cardBorderWidth = 1.dp
        )
        "Pastel" -> AstraColors(
            backgroundBrush = Brush.verticalGradient(listOf(Color(0xFFFFF9E6), Color(0xFFFFECEF))),
            cardBackground = Color(0x99FFFFFF),
            cardBorderColor = Color(0xFFFFCCD5),
            textColor = Color(0xFF4A3E3D),
            textColorSecondary = Color(0xFF8B7E7D),
            accentColor = baseAccent,
            cardShape = RoundedCornerShape(28.dp),
            fontFamily = FontFamily.SansSerif,
            blurIntensity = 4.dp,
            isGlass = true,
            cardBorderWidth = 2.dp
        )
        "Artistic Flair" -> AstraColors(
            backgroundBrush = Brush.verticalGradient(listOf(Color(0xFF0A0C10), Color(0xFF161922))),
            cardBackground = Color(0x12FFFFFF),
            cardBorderColor = Color(0x1BFFFFFF),
            textColor = Color(0xFFF1F5F9),
            textColorSecondary = Color(0xFF94A3B8),
            accentColor = baseAccent,
            cardShape = RoundedCornerShape(32.dp),
            fontFamily = FontFamily.Serif,
            blurIntensity = 24.dp,
            isGlass = true,
            cardBorderWidth = 1.dp
        )
        // "Liquid Glass" / Default
        else -> AstraColors(
            backgroundBrush = Brush.verticalGradient(listOf(Color(0xFF0A0816), Color(0xFF131026))),
            cardBackground = Color(0x11FFFFFF),
            cardBorderColor = Color(0x22FFFFFF),
            textColor = Color.White,
            textColorSecondary = Color(0x88FFFFFF),
            accentColor = baseAccent,
            cardShape = RoundedCornerShape(20.dp),
            fontFamily = FontFamily.SansSerif,
            blurIntensity = 20.dp,
            isGlass = true,
            cardBorderWidth = 1.dp
        )
    }

    CompositionLocalProvider(LocalAstraColors provides astraColors) {
        content()
    }
}
