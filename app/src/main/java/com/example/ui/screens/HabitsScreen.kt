package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalAstraColors
import com.example.ui.viewmodel.AstraViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsScreen(
    viewModel: AstraViewModel
) {
    val colors = LocalAstraColors.current
    val habits by viewModel.currentHabits.collectAsState()

    var showAddHabitDialog by remember { mutableStateOf(false) }
    var habitTitle by remember { mutableStateOf("") }
    var habitEmoji by remember { mutableStateOf("🌱") }
    var habitInterval by remember { mutableStateOf("DAILY") } // DAILY, WEEKLY, MONTHLY
    var habitTargetQty by remember { mutableStateOf("1") }
    var habitUnit by remember { mutableStateOf("times") }
    var habitCategory by remember { mutableStateOf("Health") }
    var habitNotes by remember { mutableStateOf("") }

    val emojis = listOf("🌱", "🏃", "📖", "🧘", "🥛", "🍎", "💻", "💪", "🛌", "🎨")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "ROUTINES & BEHAVIORS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.accentColor,
                    letterSpacing = 1.5.sp,
                    fontFamily = colors.fontFamily
                )
                Text(
                    text = "Habit Tracker",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textColor,
                    fontFamily = colors.fontFamily
                )
            }

            Button(
                onClick = { showAddHabitDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = colors.accentColor, contentColor = Color.Black),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add Habit", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Create Habit", fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = colors.fontFamily)
            }
        }

        if (habits.isEmpty()) {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Filled.SelfImprovement, contentDescription = "No Habits", tint = colors.textColorSecondary, modifier = Modifier.size(52.dp))
                    Text(
                        text = "Build Your Ultimate Routine",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textColor,
                        fontFamily = colors.fontFamily
                    )
                    Text(
                        text = "Consistency grows your Digital Garden. Create daily habits to water your plants and level up your ecosystem.",
                        fontSize = 12.sp,
                        color = colors.textColorSecondary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        fontFamily = colors.fontFamily,
                        modifier = Modifier.widthIn(max = 350.dp)
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                habits.forEach { habit ->
                    val isCompleted = habit.currentQuantity >= habit.targetQuantity

                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Emoji block
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(Color.White.copy(alpha = 0.04f), CircleShape)
                                    .border(0.5.dp, colors.textColorSecondary.copy(alpha = 0.15f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = habit.emoji, fontSize = 22.sp)
                            }

                            // Details
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = habit.title,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textColor,
                                        fontFamily = colors.fontFamily
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(colors.accentColor.copy(alpha = 0.1f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = habit.intervalType, fontSize = 9.sp, color = colors.accentColor, fontFamily = colors.fontFamily)
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(4.dp))
                                
                                Text(
                                    text = "Progress: ${habit.currentQuantity}/${habit.targetQuantity} ${habit.unit} // Category: ${habit.category}",
                                    fontSize = 12.sp,
                                    color = colors.textColorSecondary,
                                    fontFamily = colors.fontFamily
                                )
                                if (habit.notes.isNotEmpty()) {
                                    Text(
                                        text = habit.notes,
                                        fontSize = 11.sp,
                                        color = colors.textColorSecondary.copy(alpha = 0.7f),
                                        fontFamily = colors.fontFamily
                                    )
                                }
                            }

                            // Streaks widget
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "🔥 ${habit.streak}d",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (habit.streak > 0) Color(0xFFFFB74D) else colors.textColorSecondary,
                                    fontFamily = colors.fontFamily
                                )
                                Text(text = "Streak", fontSize = 9.sp, color = colors.textColorSecondary, fontFamily = colors.fontFamily)
                            }

                            // Controls (Increment & Delete)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(
                                    onClick = { viewModel.logHabitProgress(habit, 1) }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(if (isCompleted) colors.accentColor else Color.White.copy(alpha = 0.05f))
                                            .border(1.dp, colors.accentColor, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isCompleted) Icons.Filled.Check else Icons.Filled.Add,
                                            contentDescription = "Increment",
                                            tint = if (isCompleted) Color.Black else colors.accentColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                IconButton(onClick = { viewModel.deleteHabit(habit) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = Color(0xFFFF5252).copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- CREATE NEW HABIT DIALOG ---
    if (showAddHabitDialog) {
        AlertDialog(
            onDismissRequest = { showAddHabitDialog = false },
            title = { Text("Create Custom Habit", color = colors.textColor, fontFamily = colors.fontFamily) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = habitTitle,
                        onValueChange = { habitTitle = it },
                        label = { Text("What habit do you want to build?") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Emoji select
                    Text("Select Emoji Symbol", fontSize = 12.sp, color = colors.textColorSecondary, fontFamily = colors.fontFamily)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        emojis.forEach { emo ->
                            val isSelected = habitEmoji == emo
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) colors.accentColor.copy(alpha = 0.2f) else Color.Transparent)
                                    .border(1.dp, if (isSelected) colors.accentColor else Color.Transparent, CircleShape)
                                    .clickable { habitEmoji = emo },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = emo, fontSize = 16.sp)
                            }
                        }
                    }

                    // Interval Selection
                    Text("Repeat Interval", fontSize = 12.sp, color = colors.textColorSecondary, fontFamily = colors.fontFamily)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("DAILY", "WEEKLY", "MONTHLY").forEach { interval ->
                            val isSelected = habitInterval == interval
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) colors.accentColor.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f))
                                    .border(1.dp, if (isSelected) colors.accentColor else Color.Transparent, RoundedCornerShape(8.dp))
                                    .clickable { habitInterval = interval }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = interval,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) colors.accentColor else colors.textColor,
                                    fontFamily = colors.fontFamily
                                )
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = habitTargetQty,
                            onValueChange = { habitTargetQty = it },
                            label = { Text("Target Quantity") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = habitUnit,
                            onValueChange = { habitUnit = it },
                            label = { Text("Unit (e.g. glass, mins)") },
                            modifier = Modifier.weight(1.2f)
                        )
                    }

                    OutlinedTextField(
                        value = habitCategory,
                        onValueChange = { habitCategory = it },
                        label = { Text("Category (e.g. Wellness, Study)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = habitNotes,
                        onValueChange = { habitNotes = it },
                        label = { Text("Motivation / Reminder Notes") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val qty = habitTargetQty.toIntOrNull() ?: 1
                        if (habitTitle.isNotBlank()) {
                            viewModel.addHabit(
                                title = habitTitle,
                                interval = habitInterval,
                                targetQuantity = qty,
                                unit = habitUnit,
                                emoji = habitEmoji,
                                category = habitCategory,
                                notes = habitNotes
                            )
                            // reset
                            habitTitle = ""
                            habitEmoji = "🌱"
                            habitInterval = "DAILY"
                            habitTargetQty = "1"
                            habitUnit = "times"
                            habitCategory = "Health"
                            habitNotes = ""
                            showAddHabitDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accentColor, contentColor = Color.Black)
                ) {
                    Text("CREATE HABIT")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddHabitDialog = false }) {
                    Text("CANCEL", color = colors.textColorSecondary)
                }
            },
            containerColor = colors.cardBackground
        )
    }
}
