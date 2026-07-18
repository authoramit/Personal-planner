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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerScreen(
    viewModel: AstraViewModel
) {
    val colors = LocalAstraColors.current
    val tasks by viewModel.currentTasks.collectAsState()

    var selectedCalendar by remember { mutableStateOf(Calendar.getInstance()) }
    var selectedDate by remember { mutableStateOf(Calendar.getInstance()) }

    var showAddTaskDialog by remember { mutableStateOf(false) }
    var newTaskTitle by remember { mutableStateOf("") }
    var newTaskTimeStart by remember { mutableStateOf("09:00") }
    var newTaskTimeEnd by remember { mutableStateOf("10:00") }
    var newTaskPriority by remember { mutableStateOf(1) } // Medium
    var newTaskCategory by remember { mutableStateOf("General") }

    val daysInMonth = selectedCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOfWeek = selectedCalendar.let {
        val temp = it.clone() as Calendar
        temp.set(Calendar.DAY_OF_MONTH, 1)
        temp.get(Calendar.DAY_OF_WEEK)
    }

    val monthYearFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    val daySdf = SimpleDateFormat("yyyyMMdd", Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Calendar Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "TIME-BLOCKING PLANNER",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.accentColor,
                    letterSpacing = 1.5.sp,
                    fontFamily = colors.fontFamily
                )
                Text(
                    text = monthYearFormat.format(selectedCalendar.time),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textColor,
                    fontFamily = colors.fontFamily
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = {
                        val temp = selectedCalendar.clone() as Calendar
                        temp.add(Calendar.MONTH, -1)
                        selectedCalendar = temp
                    },
                    modifier = Modifier.background(Color.White.copy(alpha = 0.05f), CircleShape)
                ) {
                    Icon(Icons.Filled.ChevronLeft, contentDescription = "Prev", tint = colors.textColor)
                }
                IconButton(
                    onClick = {
                        val temp = selectedCalendar.clone() as Calendar
                        temp.add(Calendar.MONTH, 1)
                        selectedCalendar = temp
                    },
                    modifier = Modifier.background(Color.White.copy(alpha = 0.05f), CircleShape)
                ) {
                    Icon(Icons.Filled.ChevronRight, contentDescription = "Next", tint = colors.textColor)
                }
            }
        }

        // --- CALENDAR GRID ---
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            // Days of the Week header
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                val daysOfWeek = listOf("S", "M", "T", "W", "T", "F", "S")
                daysOfWeek.forEach { day ->
                    Text(
                        text = day,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = colors.textColorSecondary,
                        fontFamily = colors.fontFamily
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Calendar dates
            val totalCells = 42
            val dayOffset = firstDayOfWeek - 1

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (row in 0 until 6) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (col in 0 until 7) {
                            val cellIndex = row * 7 + col
                            val dayNumber = cellIndex - dayOffset + 1
                            val isValidDay = dayNumber in 1..daysInMonth

                            if (isValidDay) {
                                val currentCellCal = selectedCalendar.clone() as Calendar
                                currentCellCal.set(Calendar.DAY_OF_MONTH, dayNumber)

                                val isSelected = daySdf.format(currentCellCal.time) == daySdf.format(selectedDate.time)
                                val hasTasks = tasks.any {
                                    it.dueDate != null && daySdf.format(Date(it.dueDate)) == daySdf.format(currentCellCal.time)
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (isSelected) colors.accentColor
                                            else if (hasTasks) colors.accentColor.copy(alpha = 0.08f)
                                            else Color.White.copy(alpha = 0.02f)
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) colors.accentColor
                                            else if (hasTasks) colors.accentColor.copy(alpha = 0.2f)
                                            else Color.Transparent,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            selectedDate = currentCellCal
                                        }
                                        .padding(4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = dayNumber.toString(),
                                            fontSize = 14.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) Color.Black else colors.textColor,
                                            fontFamily = colors.fontFamily
                                        )
                                        if (hasTasks && !isSelected) {
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .clip(CircleShape)
                                                    .background(colors.accentColor)
                                            )
                                        }
                                    }
                                }
                            } else {
                                Box(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // --- SELECTED DATE SCHEDULE & TIME-BLOCKS ---
        val selectedDateStr = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(selectedDate.time)
        val selectedDayTasks = tasks.filter {
            it.dueDate != null && daySdf.format(Date(it.dueDate)) == daySdf.format(selectedDate.time)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Schedule: $selectedDateStr",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textColor,
                fontFamily = colors.fontFamily
            )

            Button(
                onClick = { showAddTaskDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = colors.accentColor, contentColor = Color.Black),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add block", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Block Time", fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = colors.fontFamily)
            }
        }

        if (selectedDayTasks.isEmpty()) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = "No events", tint = colors.textColorSecondary, modifier = Modifier.size(40.dp))
                    Text(
                        text = "Your calendar is clean for this day.",
                        fontSize = 14.sp,
                        color = colors.textColorSecondary,
                        fontFamily = colors.fontFamily
                    )
                    Text(
                        text = "Add a structured time-blocking event to maximize focus.",
                        fontSize = 11.sp,
                        color = colors.textColorSecondary.copy(alpha = 0.6f),
                        fontFamily = colors.fontFamily
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Display time-blocked events sorted by startTime
                val timeBlocked = selectedDayTasks.filter { it.timeBlockStart != null }.sortedBy { it.timeBlockStart }
                val unscheduled = selectedDayTasks.filter { it.timeBlockStart == null }

                if (timeBlocked.isNotEmpty()) {
                    Text(
                        text = "TIME-BLOCKED INTERVALS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textColorSecondary,
                        letterSpacing = 1.sp,
                        fontFamily = colors.fontFamily
                    )
                    
                    timeBlocked.forEach { task ->
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Time details block
                                Column(
                                    modifier = Modifier
                                        .width(70.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(colors.accentColor.copy(alpha = 0.12f))
                                        .padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = task.timeBlockStart ?: "00:00",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.accentColor,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Icon(Icons.Filled.ArrowDownward, contentDescription = "To", tint = colors.accentColor, modifier = Modifier.size(10.dp))
                                    Text(
                                        text = task.timeBlockEnd ?: "00:00",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.accentColor,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textColor,
                                        fontFamily = colors.fontFamily
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color.White.copy(alpha = 0.05f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(text = task.category, fontSize = 10.sp, color = colors.textColorSecondary)
                                        }
                                        val priorityText = when (task.priority) {
                                            2 -> "High"
                                            0 -> "Low"
                                            else -> "Medium"
                                        }
                                        Text(text = "Priority: $priorityText", fontSize = 10.sp, color = colors.textColorSecondary)
                                    }
                                }

                                IconButton(onClick = { viewModel.toggleTask(task) }) {
                                    Icon(
                                        imageVector = if (task.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                        contentDescription = "Complete",
                                        tint = if (task.isCompleted) colors.accentColor else colors.textColorSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                if (unscheduled.isNotEmpty()) {
                    Text(
                        text = "OTHER DEADLINES TODAY",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textColorSecondary,
                        letterSpacing = 1.sp,
                        fontFamily = colors.fontFamily,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    
                    unscheduled.forEach { task ->
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Assignment, contentDescription = null, tint = colors.textColorSecondary)

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textColor,
                                        fontFamily = colors.fontFamily
                                    )
                                    Text(text = "All day task // ${task.category}", fontSize = 11.sp, color = colors.textColorSecondary)
                                }

                                IconButton(onClick = { viewModel.toggleTask(task) }) {
                                    Icon(
                                        imageVector = if (task.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                        contentDescription = "Complete",
                                        tint = if (task.isCompleted) colors.accentColor else colors.textColorSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- DIALOG FOR ADDING TIME-BLOCK TASK ---
    if (showAddTaskDialog) {
        AlertDialog(
            onDismissRequest = { showAddTaskDialog = false },
            title = { Text("Block New Time-Slot", color = colors.textColor, fontFamily = colors.fontFamily) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = newTaskTitle,
                        onValueChange = { newTaskTitle = it },
                        label = { Text("Task Title") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newTaskTimeStart,
                            onValueChange = { newTaskTimeStart = it },
                            label = { Text("Start (e.g. 09:00)") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = newTaskTimeEnd,
                            onValueChange = { newTaskTimeEnd = it },
                            label = { Text("End (e.g. 10:30)") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = newTaskCategory,
                        onValueChange = { newTaskCategory = it },
                        label = { Text("Category (e.g. Study, Work)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Priority selection
                    Text("Priority", fontSize = 12.sp, color = colors.textColorSecondary, fontFamily = colors.fontFamily)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0 to "Low", 1 to "Medium", 2 to "High").forEach { (level, name) ->
                            val isSelected = newTaskPriority == level
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) colors.accentColor.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f))
                                    .border(1.dp, if (isSelected) colors.accentColor else Color.Transparent, RoundedCornerShape(8.dp))
                                    .clickable { newTaskPriority = level }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = name,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) colors.accentColor else colors.textColor,
                                    fontFamily = colors.fontFamily
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newTaskTitle.isNotBlank()) {
                            viewModel.addTask(
                                title = newTaskTitle,
                                dueDateMillis = selectedDate.timeInMillis,
                                timeBlockStart = newTaskTimeStart,
                                timeBlockEnd = newTaskTimeEnd,
                                priority = newTaskPriority,
                                category = newTaskCategory
                            )
                            // reset
                            newTaskTitle = ""
                            newTaskTimeStart = "09:00"
                            newTaskTimeEnd = "10:00"
                            newTaskPriority = 1
                            newTaskCategory = "General"
                            showAddTaskDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accentColor, contentColor = Color.Black)
                ) {
                    Text("ADD TIME-BLOCK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTaskDialog = false }) {
                    Text("CANCEL", color = colors.textColorSecondary)
                }
            },
            containerColor = colors.cardBackground
        )
    }
}
