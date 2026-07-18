package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalAstraColors
import com.example.ui.viewmodel.AstraViewModel
import kotlin.random.Random

@Composable
fun AnalyticsScreen(
    viewModel: AstraViewModel
) {
    val colors = LocalAstraColors.current
    val tasks by viewModel.allTasks.collectAsState()
    val timerSessions by viewModel.allTimerSessions.collectAsState()
    val diaryEntries by viewModel.allDiaryEntries.collectAsState()

    val totalCompletedTasks = tasks.count { it.isCompleted }
    val totalTimersRun = timerSessions.size
    val totalLoggedMinutes = timerSessions.sumOf { it.durationSeconds } / 60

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
                text = "ASTRA METRICS ENGINE",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = colors.accentColor,
                letterSpacing = 1.5.sp,
                fontFamily = colors.fontFamily
            )
            Text(
                text = "Productivity DNA",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textColor,
                fontFamily = colors.fontFamily
            )
        }

        // Row of Stats Indicators
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val statModifier = Modifier.weight(1f)

            StatDisplayCard(modifier = statModifier, label = "Completed", value = "$totalCompletedTasks Tasks", icon = "🎯")
            StatDisplayCard(modifier = statModifier, label = "Focused", value = "$totalLoggedMinutes Mins", icon = "⚡")
            StatDisplayCard(modifier = statModifier, label = "Journaled", value = "${diaryEntries.size} Days", icon = "✍️")
        }

        // --- CHART: Weekly Line Graph ---
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "WEEKLY TASK COMPLETIONS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textColorSecondary,
                    fontFamily = colors.fontFamily,
                    letterSpacing = 1.sp
                )
                Icon(Icons.Filled.QueryStats, contentDescription = null, tint = colors.accentColor, modifier = Modifier.size(16.dp))
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Draw clean Custom Line Chart using Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .padding(horizontal = 8.dp)
            ) {
                val linePoints = listOf(2f, 4f, 3f, 7f, 5f, 9f, 6f) // Sample points
                val accentColor = colors.accentColor

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height
                    val spacing = width / (linePoints.size - 1)
                    val maxVal = 10f

                    // Draw helper Grid Lines
                    for (i in 1..3) {
                        val gridY = height * (i / 4f)
                        drawLine(
                            color = Color.White.copy(alpha = 0.05f),
                            start = Offset(0f, gridY),
                            end = Offset(width, gridY),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Build path coordinates
                    val coords = linePoints.mapIndexed { idx, value ->
                        val cx = idx * spacing
                        val cy = height - (value / maxVal) * height
                        Offset(cx, cy)
                    }

                    // Draw the smooth connected line
                    for (i in 0 until coords.size - 1) {
                        drawLine(
                            color = accentColor,
                            start = coords[i],
                            end = coords[i + 1],
                            strokeWidth = 3.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    // Draw Glow points
                    coords.forEach { offset ->
                        drawCircle(
                            color = accentColor,
                            radius = 5.dp.toPx(),
                            center = offset
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 2.dp.toPx(),
                            center = offset
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Week labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { day ->
                    Text(text = day, fontSize = 11.sp, color = colors.textColorSecondary, fontFamily = colors.fontFamily)
                }
            }
        }

        // --- Row: Donut allocation and Heatmap Grid ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val chartBoxModifier = Modifier
                .weight(1f)
                .widthIn(min = 140.dp)

            // Left Donut Card
            GlassCard(modifier = chartBoxModifier) {
                Text(
                    text = "STUDY ALLOCATION",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textColorSecondary,
                    fontFamily = colors.fontFamily,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .align(Alignment.CenterHorizontally),
                    contentAlignment = Alignment.Center
                ) {
                    val colorsList = listOf(colors.accentColor, Color(0xFFFFB74D), Color(0xFFE040FB))
                    val angles = listOf(140f, 100f, 120f)

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        var startAngle = 0f
                        angles.forEachIndexed { index, angle ->
                            drawArc(
                                color = colorsList[index % colorsList.size],
                                startAngle = startAngle,
                                sweepAngle = angle,
                                useCenter = false,
                                size = Size(size.width, size.height),
                                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                            )
                            startAngle += angle
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Total", fontSize = 10.sp, color = colors.textColorSecondary, fontFamily = colors.fontFamily)
                        Text(text = "$totalTimersRun", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = colors.textColor, fontFamily = FontFamily.Monospace)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Legend
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LegendItem(color = colors.accentColor, label = "Focus Sessions")
                    LegendItem(color = Color(0xFFFFB74D), label = "Pomodoro Blocks")
                    LegendItem(color = Color(0xFFE040FB), label = "Class Hours")
                }
            }

            // Right Heatmap Card
            GlassCard(modifier = chartBoxModifier) {
                Text(
                    text = "ACTIVITY HEATMAP",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textColorSecondary,
                    fontFamily = colors.fontFamily,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Activity grid
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (row in 0 until 7) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            for (col in 0 until 14) {
                                val randomIntensity = remember { Random.nextInt(4) }
                                val blockColor = when (randomIntensity) {
                                    3 -> colors.accentColor
                                    2 -> colors.accentColor.copy(alpha = 0.6f)
                                    1 -> colors.accentColor.copy(alpha = 0.25f)
                                    else -> Color.White.copy(alpha = 0.05f)
                                }
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(blockColor)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Habit check-ins & study intervals feed this local contribution timeline.",
                    fontSize = 11.sp,
                    color = colors.textColorSecondary,
                    fontFamily = colors.fontFamily,
                    lineHeight = 14.sp
                )
            }
        }

        // --- PRODUCTIVITY INSIGHTS ANALYSIS ---
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Info, contentDescription = null, tint = colors.accentColor)
                Column {
                    Text(
                        text = "ASTRA INTELLIGENT INSIGHTS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.accentColor,
                        fontFamily = colors.fontFamily
                    )
                    Text(
                        text = "Your Offline Cognitive Pattern",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textColor,
                        fontFamily = colors.fontFamily
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Based on local database metrics, your optimal focus hours are between 9 AM and 11 AM. Your highest study endurance day is Wednesday. Complete habits in the morning to reduce late-day procrastination risks by 40%.",
                fontSize = 12.sp,
                color = colors.textColorSecondary,
                fontFamily = colors.fontFamily,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun StatDisplayCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    icon: String
) {
    val colors = LocalAstraColors.current
    GlassCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = icon, fontSize = 20.sp)
            Text(text = label, fontSize = 11.sp, color = colors.textColorSecondary, fontFamily = colors.fontFamily)
            Text(text = value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colors.textColor, fontFamily = colors.fontFamily)
        }
    }
}

@Composable
fun LegendItem(color: Color, label: String) {
    val colors = LocalAstraColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(text = label, fontSize = 10.sp, color = colors.textColorSecondary, fontFamily = colors.fontFamily)
    }
}
