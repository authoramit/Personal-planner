package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.theme.AstraTheme
import com.example.ui.viewmodel.AstraViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WelcomeWizard(
    viewModel: AstraViewModel,
    onFinished: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedTheme by remember { mutableStateOf("Liquid Glass") }
    var selectedAccentHex by remember { mutableStateOf("#00D2FF") }

    val themes = listOf("Liquid Glass", "Cyberpunk", "Forest", "Minimal", "AMOLED", "Pastel", "Artistic Flair")
    val accents = listOf(
        "#00D2FF" to "Sky Cyan",
        "#FF007F" to "Neon Rose",
        "#81C784" to "Moss Green",
        "#FFB74D" to "Sunset Amber",
        "#E040FB" to "Orchid Purple",
        "#FF8A80" to "Pastel Coral"
    )

    AstraTheme(themeName = selectedTheme, customAccentHex = selectedAccentHex) {
        val colors = com.example.ui.theme.LocalAstraColors.current

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.backgroundBrush)
                .drawBehind {
                    if (selectedTheme == "Artistic Flair") {
                        // Top-left radial glow (Blue)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x332563EB), Color.Transparent),
                                center = androidx.compose.ui.geometry.Offset(-size.width * 0.1f, -size.height * 0.1f),
                                radius = size.minDimension * 0.6f
                            ),
                            radius = size.minDimension * 0.6f,
                            center = androidx.compose.ui.geometry.Offset(-size.width * 0.1f, -size.height * 0.1f)
                        )
                        // Bottom-right radial glow (Purple)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x1F9333EA), Color.Transparent),
                                center = androidx.compose.ui.geometry.Offset(size.width * 1.1f, size.height * 1.1f),
                                radius = size.minDimension * 0.6f
                            ),
                            radius = size.minDimension * 0.6f,
                            center = androidx.compose.ui.geometry.Offset(size.width * 1.1f, size.height * 1.1f)
                        )
                    }
                }
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 500.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Headline
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "ASTRA OS",
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = colors.fontFamily,
                        color = colors.textColor,
                        textAlign = TextAlign.Center,
                        letterSpacing = 4.sp
                    )
                    Text(
                        text = "The Personal Operating System",
                        fontSize = 16.sp,
                        fontFamily = colors.fontFamily,
                        color = colors.textColorSecondary,
                        textAlign = TextAlign.Center
                    )
                }

                // Main card
                GlassCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Initialize Core Profile",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = colors.fontFamily,
                        color = colors.textColor,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Name Input
                    Text(
                        text = "WHAT SHOULD WE CALL YOU?",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = colors.fontFamily,
                        color = colors.textColorSecondary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        placeholder = { Text("Enter your name", color = colors.textColorSecondary.copy(alpha = 0.5f)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("username_input")
                            .padding(bottom = 20.dp),
                        singleLine = true
                    )

                    // Theme selector
                    Text(
                        text = "SELECT VISUAL SUBSYSTEM",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = colors.fontFamily,
                        color = colors.textColorSecondary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 20.dp)
                    ) {
                        themes.chunked(3).forEach { rowThemes ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowThemes.forEach { themeName ->
                                    val isSelected = themeName == selectedTheme
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (isSelected) colors.accentColor.copy(alpha = 0.2f)
                                                else Color.White.copy(alpha = 0.05f)
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (isSelected) colors.accentColor else Color.White.copy(alpha = 0.1f),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .clickable { selectedTheme = themeName }
                                            .padding(vertical = 12.dp, horizontal = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = themeName,
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            fontFamily = colors.fontFamily,
                                            color = if (isSelected) colors.accentColor else colors.textColor,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Accent Color selection
                    Text(
                        text = "CHOOSE SYSTEM ACCENT",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = colors.fontFamily,
                        color = colors.textColorSecondary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        accents.forEach { (hex, name) ->
                            val isSelected = hex == selectedAccentHex
                            val color = Color(android.graphics.Color.parseColor(hex))
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (isSelected) 3.dp else 0.dp,
                                        color = if (isSelected) colors.textColor else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedAccentHex = hex },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(colors.textColor)
                                    )
                                }
                            }
                        }
                    }

                    // Confirm Button
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                viewModel.completeOnboarding(name, selectedTheme, selectedAccentHex)
                                onFinished()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("submit_button"),
                        enabled = name.isNotBlank(),
                        shape = colors.cardShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accentColor,
                            disabledContainerColor = colors.accentColor.copy(alpha = 0.3f),
                            contentColor = if (selectedTheme == "Minimal") Color.White else Color.Black
                        )
                    ) {
                        Text(
                            text = "INITIALIZE CORE BOOT",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = colors.fontFamily
                        )
                    }
                }
            }
        }
    }
}
