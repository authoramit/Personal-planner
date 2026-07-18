package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalAstraColors
import com.example.ui.viewmodel.AstraViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    viewModel: AstraViewModel
) {
    val colors = LocalAstraColors.current
    val userProfile by viewModel.userProfile.collectAsState()
    val activeWorkspace by viewModel.currentWorkspace.collectAsState()

    val tasks by viewModel.currentTasks.collectAsState()
    val habits by viewModel.currentHabits.collectAsState()
    val countdowns by viewModel.countdowns.collectAsState()
    val subjects by viewModel.currentSubjects.collectAsState()
    val gardenState by viewModel.gardenState.collectAsState()

    var showQuickAddResult by remember { mutableStateOf<String?>(null) }

    // Scroll state for the dashboard grid
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- 1. Top Greeting Banner & Local Clock ---
        GreetingHeader(userName = userProfile?.name ?: "User", workspaceName = activeWorkspace?.name ?: "Main")

        // --- 2. Universal Intelligent Quick Add Box ---
        QuickAddWidget(
            onParse = { query ->
                val result = viewModel.parseAndExecuteQuickAdd(query)
                showQuickAddResult = result
            },
            resultMessage = showQuickAddResult,
            onClearResult = { showQuickAddResult = null }
        )

        // --- Responsive Widget Layout ---
        // Staggered columns that adjust gracefully for screen size (Compact vs tablet widths)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            maxItemsInEachRow = 2,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val itemModifier = Modifier
                .weight(1f)
                .widthIn(min = 280.dp)

            // --- Widget: Today's Tasks ---
            TodayTasksWidget(
                modifier = itemModifier,
                tasks = tasks.take(4),
                onToggle = { viewModel.toggleTask(it) },
                onAddFast = { title -> viewModel.addTask(title) }
            )

            // --- Widget: Active Habits ---
            TodayHabitsWidget(
                modifier = itemModifier,
                habits = habits.take(4),
                onIncrement = { habit -> viewModel.logHabitProgress(habit, 1) },
                onAddFast = { title -> viewModel.addHabit(title, "DAILY", 1, "times", "⚡", "General", "") }
            )

            // --- Widget: Pomodoro Timer ---
            PomodoroTimerWidget(
                modifier = itemModifier,
                onTimerFinished = { type, duration -> viewModel.logTimerSession(type, duration) }
            )

            // --- Widget: Digital Garden growth ---
            DigitalGardenWidget(
                modifier = itemModifier,
                gardenState = gardenState,
                onWater = { viewModel.waterGarden() }
            )

            // --- Widget: Countdowns & Deadlines ---
            CountdownsWidget(
                modifier = itemModifier,
                countdowns = countdowns.take(3),
                onAddFast = { title, days ->
                    val targetMillis = System.currentTimeMillis() + (days * 24L * 60 * 60 * 1000)
                    viewModel.addCountdown(title, targetMillis, "⏳")
                }
            )

            // --- Widget: Academic Overview ---
            AcademicWidget(
                modifier = itemModifier,
                subjects = subjects,
                onAddFast = { name -> viewModel.addSubject(name, "Instructor", 3) }
            )
        }
    }
}

// ==================== WIDGETS IMPLEMENTATIONS ====================

@Composable
fun GreetingHeader(userName: String, workspaceName: String) {
    val colors = LocalAstraColors.current
    var currentTime by remember { mutableStateOf("") }
    var currentDate by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            val timeSdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            val dateSdf = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault())
            currentTime = timeSdf.format(Date())
            currentDate = dateSdf.format(Date())
            delay(1000)
        }
    }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Astra OS // $workspaceName",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.accentColor,
                    fontFamily = colors.fontFamily,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Welcome back, $userName",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textColor,
                    fontFamily = colors.fontFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = currentDate,
                    fontSize = 13.sp,
                    color = colors.textColorSecondary,
                    fontFamily = colors.fontFamily
                )
            }
            
            // Big Beautiful Digital Clock
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = currentTime,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = colors.textColor,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "SYSTEM ONLINE",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF39FF14), // Cyber glow green
                    fontFamily = colors.fontFamily,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
fun QuickAddWidget(
    onParse: (String) -> Unit,
    resultMessage: String?,
    onClearResult: () -> Unit
) {
    val colors = LocalAstraColors.current
    var textInput by remember { mutableStateOf("") }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "UNIVERSAL QUICK ADD",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textColorSecondary,
            fontFamily = colors.fontFamily,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = textInput,
                onValueChange = { textInput = it },
                placeholder = { Text("e.g. Read Biology tomorrow at 7 PM or Gym every day", fontSize = 13.sp, color = colors.textColorSecondary.copy(alpha = 0.4f)) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("universal_quick_add_input"),
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(color = colors.textColor, fontSize = 14.sp)
            )

            Button(
                onClick = {
                    if (textInput.isNotBlank()) {
                        onParse(textInput)
                        textInput = ""
                    }
                },
                shape = colors.cardShape,
                colors = ButtonDefaults.buttonColors(containerColor = colors.accentColor, contentColor = Color.Black),
                modifier = Modifier.testTag("quick_add_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add")
            }
        }

        // Animated Parse Result Message
        if (resultMessage != null) {
            LaunchedEffect(resultMessage) {
                delay(4000)
                onClearResult()
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.accentColor.copy(alpha = 0.1f))
                    .border(1.dp, colors.accentColor.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = resultMessage,
                    fontSize = 12.sp,
                    color = colors.textColor,
                    fontFamily = colors.fontFamily,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    Icons.Filled.Close,
                    contentDescription = "Close",
                    tint = colors.textColor,
                    modifier = Modifier
                        .size(16.dp)
                        .clickable { onClearResult() }
                )
            }
        }
    }
}

@Composable
fun TodayTasksWidget(
    modifier: Modifier = Modifier,
    tasks: List<com.example.data.Task>,
    onToggle: (com.example.data.Task) -> Unit,
    onAddFast: (String) -> Unit
) {
    val colors = LocalAstraColors.current
    var fastTaskTitle by remember { mutableStateOf("") }

    GlassCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "TODAY'S TASKS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textColorSecondary,
                fontFamily = colors.fontFamily,
                letterSpacing = 1.5.sp
            )
            Icon(Icons.Filled.List, contentDescription = "Tasks", tint = colors.accentColor, modifier = Modifier.size(16.dp))
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (tasks.isEmpty()) {
            Text(
                text = "No tasks planned. Add one below!",
                fontSize = 13.sp,
                color = colors.textColorSecondary.copy(alpha = 0.6f),
                fontFamily = colors.fontFamily,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                tasks.forEach { task ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onToggle(task) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (task.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                            contentDescription = "Toggle",
                            tint = if (task.isCompleted) colors.accentColor else colors.textColorSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = task.title,
                            fontSize = 14.sp,
                            color = if (task.isCompleted) colors.textColorSecondary else colors.textColor,
                            fontFamily = colors.fontFamily,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = fastTaskTitle,
                onValueChange = { fastTaskTitle = it },
                placeholder = { Text("Add rapid task...", fontSize = 12.sp, color = colors.textColorSecondary.copy(alpha = 0.5f)) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(color = colors.textColor, fontSize = 12.sp)
            )
            Button(
                onClick = {
                    if (fastTaskTitle.isNotBlank()) {
                        onAddFast(fastTaskTitle)
                        fastTaskTitle = ""
                    }
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.accentColor, contentColor = Color.Black),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Text("ADD", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun TodayHabitsWidget(
    modifier: Modifier = Modifier,
    habits: List<com.example.data.Habit>,
    onIncrement: (com.example.data.Habit) -> Unit,
    onAddFast: (String) -> Unit
) {
    val colors = LocalAstraColors.current
    var fastHabitTitle by remember { mutableStateOf("") }

    GlassCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "HABITS & ROUTINES",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textColorSecondary,
                fontFamily = colors.fontFamily,
                letterSpacing = 1.5.sp
            )
            Icon(Icons.Filled.DirectionsRun, contentDescription = "Habits", tint = colors.accentColor, modifier = Modifier.size(16.dp))
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (habits.isEmpty()) {
            Text(
                text = "No habits tracked yet. Define one!",
                fontSize = 13.sp,
                color = colors.textColorSecondary.copy(alpha = 0.6f),
                fontFamily = colors.fontFamily,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                habits.forEach { habit ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.02f))
                            .border(0.5.dp, colors.textColorSecondary.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                            .clickable { onIncrement(habit) }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = habit.emoji, fontSize = 16.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = habit.title,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textColor,
                                fontFamily = colors.fontFamily
                            )
                            Text(
                                text = "Streak: ${habit.streak}d // Progress: ${habit.currentQuantity}/${habit.targetQuantity}",
                                fontSize = 10.sp,
                                color = colors.textColorSecondary,
                                fontFamily = colors.fontFamily
                            )
                        }
                        
                        // Custom circular checkbox button showing completion status
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (habit.currentQuantity >= habit.targetQuantity) colors.accentColor else Color.Transparent)
                                .border(1.dp, colors.accentColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (habit.currentQuantity >= habit.targetQuantity) {
                                Icon(Icons.Filled.Check, contentDescription = "Done", tint = Color.Black, modifier = Modifier.size(14.dp))
                            } else {
                                Icon(Icons.Filled.Add, contentDescription = "Add progress", tint = colors.accentColor, modifier = Modifier.size(12.dp))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = fastHabitTitle,
                onValueChange = { fastHabitTitle = it },
                placeholder = { Text("New habit name...", fontSize = 12.sp, color = colors.textColorSecondary.copy(alpha = 0.5f)) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(color = colors.textColor, fontSize = 12.sp)
            )
            Button(
                onClick = {
                    if (fastHabitTitle.isNotBlank()) {
                        onAddFast(fastHabitTitle)
                        fastHabitTitle = ""
                    }
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.accentColor, contentColor = Color.Black),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Text("NEW", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun PomodoroTimerWidget(
    modifier: Modifier = Modifier,
    onTimerFinished: (String, Long) -> Unit
) {
    val colors = LocalAstraColors.current
    var remainingSeconds by remember { mutableStateOf(1500L) } // 25 minutes default
    var isRunning by remember { mutableStateOf(false) }
    var currentTimerMode by remember { mutableStateOf("POMODORO") } // POMODORO, BREAK

    LaunchedEffect(isRunning, remainingSeconds) {
        if (isRunning && remainingSeconds > 0) {
            delay(1000)
            remainingSeconds -= 1
            if (remainingSeconds == 0L) {
                isRunning = false
                onTimerFinished(currentTimerMode, if (currentTimerMode == "POMODORO") 1500L else 300L)
                remainingSeconds = if (currentTimerMode == "POMODORO") 300L else 1500L
                currentTimerMode = if (currentTimerMode == "POMODORO") "BREAK" else "POMODORO"
            }
        }
    }

    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val formattedTime = String.format("%02d:%02d", minutes, seconds)
    val progress = remainingSeconds.toFloat() / (if (currentTimerMode == "POMODORO") 1500f else 300f)

    GlassCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "STUDY TIMER & POMODORO",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textColorSecondary,
                fontFamily = colors.fontFamily,
                letterSpacing = 1.5.sp
            )
            Icon(Icons.Filled.Timer, contentDescription = "Timer", tint = colors.accentColor, modifier = Modifier.size(16.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Mode Tabs
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("POMODORO", "BREAK").forEach { mode ->
                    val isActive = currentTimerMode == mode
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isActive) colors.accentColor.copy(alpha = 0.15f) else Color.Transparent)
                            .border(0.5.dp, if (isActive) colors.accentColor else Color.Transparent, RoundedCornerShape(8.dp))
                            .clickable {
                                isRunning = false
                                currentTimerMode = mode
                                remainingSeconds = if (mode == "POMODORO") 1500L else 300L
                            }
                            .padding(vertical = 6.dp, horizontal = 16.dp)
                    ) {
                        Text(
                            text = mode,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isActive) colors.accentColor else colors.textColorSecondary,
                            fontFamily = colors.fontFamily
                        )
                    }
                }
            }

            // Beautiful progress circular bar & digital clock
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = progress,
                    modifier = Modifier.fillMaxSize(),
                    color = colors.accentColor,
                    trackColor = colors.textColorSecondary.copy(alpha = 0.1f),
                    strokeWidth = 6.dp
                )
                Text(
                    text = formattedTime,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textColor,
                    fontFamily = FontFamily.Monospace
                )
            }

            // Play / Pause controls
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        isRunning = false
                        remainingSeconds = if (currentTimerMode == "POMODORO") 1500L else 300L
                    },
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.05f), CircleShape)
                        .size(36.dp)
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Reset", tint = colors.textColorSecondary, modifier = Modifier.size(18.dp))
                }

                Button(
                    onClick = { isRunning = !isRunning },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accentColor, contentColor = Color.Black),
                    modifier = Modifier.height(44.dp)
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isRunning) "Pause" else "Start"
                    )
                }
            }
        }
    }
}

@Composable
fun DigitalGardenWidget(
    modifier: Modifier = Modifier,
    gardenState: com.example.data.GardenState?,
    onWater: () -> Unit
) {
    val colors = LocalAstraColors.current
    val current = gardenState ?: com.example.data.GardenState()

    // Map garden environments to emojis/descriptions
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

    GlassCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "DIGITAL GARDEN ENGINE",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textColorSecondary,
                fontFamily = colors.fontFamily,
                letterSpacing = 1.5.sp
            )
            Icon(Icons.Filled.LocalFlorist, contentDescription = "Garden", tint = colors.accentColor, modifier = Modifier.size(16.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Virtual Plant graphic
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .background(Color.White.copy(alpha = 0.05f), CircleShape)
                    .border(0.5.dp, colors.textColorSecondary.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = environmentArt, fontSize = 34.sp)
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$environmentTitle (Lvl ${current.level})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textColor,
                    fontFamily = colors.fontFamily
                )
                Text(
                    text = "Habit streaks feed this system. Growth progress: ${(current.growthProgress * 100).toInt()}%",
                    fontSize = 11.sp,
                    color = colors.textColorSecondary,
                    fontFamily = colors.fontFamily,
                    lineHeight = 15.sp
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Progress Bar
                LinearProgressIndicator(
                    progress = current.growthProgress,
                    color = colors.accentColor,
                    trackColor = colors.textColorSecondary.copy(alpha = 0.1f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onWater,
            shape = colors.cardShape,
            colors = ButtonDefaults.buttonColors(containerColor = colors.accentColor, contentColor = Color.Black),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Outlined.WaterDrop, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("WATER PLANT (+10% GROWTH)", fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = colors.fontFamily)
        }
    }
}

@Composable
fun CountdownsWidget(
    modifier: Modifier = Modifier,
    countdowns: List<com.example.data.Countdown>,
    onAddFast: (String, Int) -> Unit
) {
    val colors = LocalAstraColors.current
    var fastTitle by remember { mutableStateOf("") }
    var fastDaysStr by remember { mutableStateOf("") }

    GlassCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "COUNTDOWNS & DEADLINES",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textColorSecondary,
                fontFamily = colors.fontFamily,
                letterSpacing = 1.5.sp
            )
            Icon(Icons.Filled.Event, contentDescription = "Countdowns", tint = colors.accentColor, modifier = Modifier.size(16.dp))
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (countdowns.isEmpty()) {
            Text(
                text = "No target countdown milestones set.",
                fontSize = 13.sp,
                color = colors.textColorSecondary.copy(alpha = 0.6f),
                fontFamily = colors.fontFamily,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                countdowns.forEach { countdown ->
                    val diff = countdown.targetDateTimeMillis - System.currentTimeMillis()
                    val daysRemaining = (diff / (24L * 60 * 60 * 1000)).coerceAtLeast(0)
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.02f))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = countdown.emoji, fontSize = 16.sp)
                        Text(
                            text = countdown.title,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textColor,
                            fontFamily = colors.fontFamily,
                            modifier = Modifier.weight(1f)
                        )
                        
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(colors.accentColor.copy(alpha = 0.15f))
                                .border(0.5.dp, colors.accentColor, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "$daysRemaining days left",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.accentColor,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = fastTitle,
                onValueChange = { fastTitle = it },
                placeholder = { Text("Milestone Name...", fontSize = 11.sp, color = colors.textColorSecondary.copy(alpha = 0.5f)) },
                modifier = Modifier.weight(1.5f),
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(color = colors.textColor, fontSize = 11.sp)
            )
            OutlinedTextField(
                value = fastDaysStr,
                onValueChange = { fastDaysStr = it },
                placeholder = { Text("Days", fontSize = 11.sp, color = colors.textColorSecondary.copy(alpha = 0.5f)) },
                modifier = Modifier.weight(0.8f),
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(color = colors.textColor, fontSize = 11.sp)
            )
            Button(
                onClick = {
                    val days = fastDaysStr.toIntOrNull() ?: 1
                    if (fastTitle.isNotBlank()) {
                        onAddFast(fastTitle, days)
                        fastTitle = ""
                        fastDaysStr = ""
                    }
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.accentColor, contentColor = Color.Black),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Text("SET", fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AcademicWidget(
    modifier: Modifier = Modifier,
    subjects: List<com.example.data.Subject>,
    onAddFast: (String) -> Unit
) {
    val colors = LocalAstraColors.current
    var fastSubName by remember { mutableStateOf("") }

    val totalAttendancePresent = subjects.sumOf { it.attendancePresent }
    val totalAttendanceCount = subjects.sumOf { it.attendanceTotal }
    val attendancePct = if (totalAttendanceCount > 0) {
        (totalAttendancePresent.toFloat() / totalAttendanceCount) * 100
    } else {
        0.0f
    }

    val averageGpa = if (subjects.isNotEmpty()) {
        subjects.sumOf { it.gpa } / subjects.size
    } else {
        0.0
    }

    GlassCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SEMESTER OVERVIEW",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textColorSecondary,
                fontFamily = colors.fontFamily,
                letterSpacing = 1.5.sp
            )
            Icon(Icons.Filled.School, contentDescription = "Academics", tint = colors.accentColor, modifier = Modifier.size(16.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Stats 1: Attendance
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.03f))
                    .border(0.5.dp, colors.textColorSecondary.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "Attendance", fontSize = 11.sp, color = colors.textColorSecondary, fontFamily = colors.fontFamily)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = String.format("%.1f%%", attendancePct),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (attendancePct >= 75) colors.textColor else Color(0xFFFF5252),
                    fontFamily = FontFamily.Monospace
                )
                Text(text = "$totalAttendancePresent/$totalAttendanceCount present", fontSize = 9.sp, color = colors.textColorSecondary, fontFamily = colors.fontFamily)
            }

            // Stats 2: GPA
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.03f))
                    .border(0.5.dp, colors.textColorSecondary.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "Average GPA", fontSize = 11.sp, color = colors.textColorSecondary, fontFamily = colors.fontFamily)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = String.format("%.2f", averageGpa),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.accentColor,
                    fontFamily = FontFamily.Monospace
                )
                Text(text = "from ${subjects.size} subjects", fontSize = 9.sp, color = colors.textColorSecondary, fontFamily = colors.fontFamily)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = fastSubName,
                onValueChange = { fastSubName = it },
                placeholder = { Text("Quick subject, e.g. Biology", fontSize = 11.sp, color = colors.textColorSecondary.copy(alpha = 0.5f)) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(color = colors.textColor, fontSize = 11.sp)
            )
            Button(
                onClick = {
                    if (fastSubName.isNotBlank()) {
                        onAddFast(fastSubName)
                        fastSubName = ""
                    }
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.accentColor, contentColor = Color.Black),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Text("ADD SUB", fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
