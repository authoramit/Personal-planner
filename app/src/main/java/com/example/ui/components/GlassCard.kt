package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalAstraColors

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    elevation: Dp = 8.dp,
    borderStroke: BorderStroke? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val theme = LocalAstraColors.current
    
    val baseModifier = modifier
        .let { if (theme.isNeonGlow) it.shadow(elevation, theme.cardShape, ambientColor = theme.accentColor, spotColor = theme.accentColor) else it.shadow(elevation, theme.cardShape) }
        .clip(theme.cardShape)
        .background(theme.cardBackground)
        .let { 
            val border = borderStroke ?: BorderStroke(theme.cardBorderWidth, theme.cardBorderColor)
            it.border(border, theme.cardShape)
        }
        .let { 
            if (onClick != null) {
                it.clickable(onClick = onClick)
            } else {
                it
            }
        }
        .padding(16.dp)

    Column(
        modifier = baseModifier,
        content = content
    )
}
