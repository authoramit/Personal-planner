package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalAstraColors
import com.example.ui.viewmodel.AstraViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun GardenScreen(
    viewModel: AstraViewModel
) {
    val colors = LocalAstraColors.current
    val gardenState by viewModel.gardenState.collectAsState()
    val achievements by viewModel.achievements.collectAsState()

    val current = gardenState ?: com.example.data.GardenState()

    val environmentArt = when (current.environmentType) {
        "PLANT" -> "🌱"
        "GARDEN" -> "🏡🌻"
        "ISLAND" -> "🏝️🐚"
        "MOUNTAIN" -> "🏔️🦅"
        "GALAXY" -> "🌌🪐"
        else -> "🌱"
    }

    val environmentTitle = when (current.environmentType) {
        "PLANT" -> "Tiny Sprout"
        "GARDEN" -> "Vibrant Garden"
        "ISLAND" -> "Floating Island"
        "MOUNTAIN" -> "Sovereign Mountain"
        "GALAXY" -> "Nebula Star System"
        else -> "Tiny Sprout"
    }

    val environmentQuote = when (current.environmentType) {
        "PLANT" -> "Every magnificent forest begins as a small, humble seed."
        "GARDEN" -> "A collection of routines coming together to form a balanced life."
        "ISLAND" -> "A secluded realm of deep focus and offline mindfulness."
        "MOUNTAIN" -> "Rising high above trivial distractions with resolute productivity."
        "GALAXY" -> "An infinite system of cosmic knowledge and limitless self-growth."
        else -> "Every magnificent forest begins as a small, humble seed."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header
        Column {
            Text(
                text = "GAMIFIED ECOSYSTEM SYSTEM",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = colors.accentColor,
                letterSpacing = 1.5.sp,
                fontFamily = colors.fontFamily
            )
            Text(
                text = "Ecosystem & Trophy Room",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textColor,
                fontFamily = colors.fontFamily
            )
        }

        // --- SECTION 1: VISUAL DIGITAL GARDEN ---
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Large visual plant canvas container
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .background(Color.White.copy(alpha = 0.04f), CircleShape)
                        .border(1.dp, colors.accentColor.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = environmentArt, fontSize = 72.sp)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "$environmentTitle (Lvl ${current.level})",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textColor,
                        fontFamily = colors.fontFamily
                    )
                    Text(
                        text = environmentQuote,
                        fontSize = 13.sp,
                        color = colors.textColorSecondary,
                        textAlign = TextAlign.Center,
                        fontFamily = colors.fontFamily,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }

                // Progress Bar
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Ecosystem Growth progress", fontSize = 11.sp, color = colors.textColorSecondary, fontFamily = colors.fontFamily)
                        Text(text = "${(current.growthProgress * 100).toInt()}% to Level ${current.level + 1}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.accentColor, fontFamily = FontFamily.Monospace)
                    }

                    androidx.compose.material3.LinearProgressIndicator(
                        progress = current.growthProgress,
                        color = colors.accentColor,
                        trackColor = colors.textColorSecondary.copy(alpha = 0.1f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                    )
                }

                // Watering button
                Button(
                    onClick = { viewModel.waterGarden() },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accentColor, contentColor = Color.Black),
                    shape = colors.cardShape,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.WaterDrop, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "WATER PLANT (+10% GROWTH)", fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = colors.fontFamily)
                }
            }
        }

        // --- SECTION 2: TROPHY & ACHIEVEMENT WALL ---
        Text(
            text = "ACHIEVEMENT WALL",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textColorSecondary,
            letterSpacing = 1.5.sp,
            fontFamily = colors.fontFamily,
            modifier = Modifier.padding(top = 8.dp)
        )

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            achievements.forEach { achievement ->
                val unlockedDate = if (achievement.isUnlocked && achievement.unlockedAtTimestamp != null) {
                    SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(achievement.unlockedAtTimestamp))
                } else {
                    null
                }

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = if (achievement.isUnlocked) 8.dp else 2.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Badge Icon
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(
                                    if (achievement.isUnlocked) colors.accentColor.copy(alpha = 0.12f)
                                    else Color.White.copy(alpha = 0.04f),
                                    CircleShape
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (achievement.isUnlocked) colors.accentColor else Color.White.copy(alpha = 0.05f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (achievement.isUnlocked) achievement.badgeIcon else "🔒",
                                fontSize = 22.sp
                            )
                        }

                        // Details
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = achievement.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (achievement.isUnlocked) colors.textColor else colors.textColorSecondary,
                                fontFamily = colors.fontFamily
                            )
                            Text(
                                text = achievement.description,
                                fontSize = 12.sp,
                                color = colors.textColorSecondary,
                                fontFamily = colors.fontFamily
                            )
                            if (unlockedDate != null) {
                                Text(
                                    text = "Unlocked: $unlockedDate",
                                    fontSize = 10.sp,
                                    color = colors.accentColor,
                                    fontFamily = colors.fontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Lock indicator
                        Icon(
                            imageVector = if (achievement.isUnlocked) Icons.Filled.Star else Icons.Filled.Lock,
                            contentDescription = if (achievement.isUnlocked) "Unlocked" else "Locked",
                            tint = if (achievement.isUnlocked) colors.accentColor else colors.textColorSecondary.copy(alpha = 0.4f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
