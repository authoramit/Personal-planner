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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalAstraColors
import com.example.ui.viewmodel.AstraViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcademicScreen(
    viewModel: AstraViewModel
) {
    val colors = LocalAstraColors.current
    val subjects by viewModel.currentSubjects.collectAsState()
    val allAssignments by viewModel.allAssignments.collectAsState()

    var showAddSubjectDialog by remember { mutableStateOf(false) }
    var subName by remember { mutableStateOf("") }
    var subTeacher by remember { mutableStateOf("") }
    var subCredits by remember { mutableStateOf("3") }

    var showAddAssignmentDialog by remember { mutableStateOf(false) }
    var selectedSubjectId by remember { mutableStateOf<Long?>(null) }
    var assignTitle by remember { mutableStateOf("") }
    var assignDaysOut by remember { mutableStateOf("3") }
    var assignNotes by remember { mutableStateOf("") }

    var showLogMarksDialog by remember { mutableStateOf(false) }
    var selectedSubjectForMarks by remember { mutableStateOf<com.example.data.Subject?>(null) }
    var internalScore by remember { mutableStateOf("") }
    var externalScore by remember { mutableStateOf("") }
    var subGpa by remember { mutableStateOf("") }

    val totalAttendancePresent = subjects.sumOf { it.attendancePresent }
    val totalAttendanceCount = subjects.sumOf { it.attendanceTotal }
    val attendancePct = if (totalAttendanceCount > 0) {
        (totalAttendancePresent.toFloat() / totalAttendanceCount) * 100
    } else {
        0.0f
    }

    val totalEarnedCredits = subjects.sumOf { it.credits }
    val averageGpa = if (subjects.isNotEmpty()) {
        subjects.sumOf { it.gpa } / subjects.size
    } else {
        0.0
    }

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
                    text = "ACADEMIC PORTAL & CURRICULUM",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.accentColor,
                    letterSpacing = 1.5.sp,
                    fontFamily = colors.fontFamily
                )
                Text(
                    text = "Semester Dashboard",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textColor,
                    fontFamily = colors.fontFamily
                )
            }

            Button(
                onClick = { showAddSubjectDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = colors.accentColor, contentColor = Color.Black),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Filled.School, contentDescription = "Add Course", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Subject", fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = colors.fontFamily)
            }
        }

        // Global Credit & GPA summaries
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GlassCard(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Badge, contentDescription = null, tint = colors.accentColor)
                    Column {
                        Text(text = "CGPA ESTIMATE", fontSize = 11.sp, color = colors.textColorSecondary, fontFamily = colors.fontFamily)
                        Text(text = String.format("%.2f", averageGpa), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.textColor, fontFamily = FontFamily.Monospace)
                    }
                }
            }

            GlassCard(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.EventNote, contentDescription = null, tint = colors.accentColor)
                    Column {
                        Text(text = "TOTAL CREDITS", fontSize = 11.sp, color = colors.textColorSecondary, fontFamily = colors.fontFamily)
                        Text(text = "$totalEarnedCredits Credits", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.textColor, fontFamily = colors.fontFamily)
                    }
                }
            }
        }

        if (subjects.isEmpty()) {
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
                    Icon(Icons.Filled.CastForEducation, contentDescription = "No Subjects", tint = colors.textColorSecondary, modifier = Modifier.size(52.dp))
                    Text(
                        text = "No academic subjects enrolled yet",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textColor,
                        fontFamily = colors.fontFamily
                    )
                    Text(
                        text = "Add your classes, timetables, track homework, calculate GPA, and monitor attendance thresholds.",
                        fontSize = 12.sp,
                        color = colors.textColorSecondary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        fontFamily = colors.fontFamily,
                        modifier = Modifier.widthIn(max = 350.dp)
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                subjects.forEach { subject ->
                    val subAttendancePct = if (subject.attendanceTotal > 0) {
                        (subject.attendancePresent.toFloat() / subject.attendanceTotal) * 100
                    } else {
                        100.0f
                    }

                    // Get assignments for this specific subject
                    val subjectAssignments = allAssignments.filter { it.subjectId == subject.id }

                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            // Row 1: Title and Credits
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column {
                                    Text(
                                        text = subject.name,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textColor,
                                        fontFamily = colors.fontFamily
                                    )
                                    Text(
                                        text = "Teacher: ${subject.teacher} // Credits: ${subject.credits}",
                                        fontSize = 12.sp,
                                        color = colors.textColorSecondary,
                                        fontFamily = colors.fontFamily
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(
                                        onClick = {
                                            selectedSubjectForMarks = subject
                                            internalScore = subject.internalMarks.toString()
                                            externalScore = subject.externalMarks.toString()
                                            subGpa = subject.gpa.toString()
                                            showLogMarksDialog = true
                                        }
                                    ) {
                                        Icon(Icons.Filled.Grade, contentDescription = "Grades", tint = colors.accentColor, modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(
                                        onClick = {
                                            selectedSubjectId = subject.id
                                            showAddAssignmentDialog = true
                                        }
                                    ) {
                                        Icon(Icons.Filled.AddAlert, contentDescription = "Add Homework", tint = colors.accentColor, modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(onClick = { viewModel.deleteSubject(subject) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = Color(0xFFFF5252).copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
                                    }
                                }
                            }

                            Divider(color = colors.textColorSecondary.copy(alpha = 0.1f))

                            // Row 2: Attendance Monitor
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "Attendance Status", fontSize = 11.sp, color = colors.textColorSecondary, fontFamily = colors.fontFamily)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = String.format("%.1f%%", subAttendancePct),
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (subAttendancePct >= 75) colors.accentColor else Color(0xFFFF5252),
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Text(text = "(${subject.attendancePresent}/${subject.attendanceTotal} sessions)", fontSize = 11.sp, color = colors.textColorSecondary, fontFamily = colors.fontFamily)
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { viewModel.updateAttendance(subject, true) },
                                        colors = ButtonDefaults.buttonColors(containerColor = colors.accentColor.copy(alpha = 0.15f), contentColor = colors.accentColor),
                                        shape = RoundedCornerShape(6.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Text("PRESENT", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Button(
                                        onClick = { viewModel.updateAttendance(subject, false) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.05f), contentColor = colors.textColor),
                                        shape = RoundedCornerShape(6.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Text("ABSENT", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            // Row 3: Grades Summary if logged
                            if (subject.internalMarks > 0 || subject.externalMarks > 0 || subject.gpa > 0) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(alpha = 0.02f))
                                        .padding(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(text = "Internal: ${subject.internalMarks} // External: ${subject.externalMarks}", fontSize = 11.sp, color = colors.textColorSecondary, fontFamily = colors.fontFamily)
                                        Text(text = "GPA: ${subject.gpa}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.accentColor, fontFamily = colors.fontFamily)
                                    }
                                }
                            }

                            // Row 4: Homework & Assignments List
                            if (subjectAssignments.isNotEmpty()) {
                                Text(
                                    text = "UPCOMING ASSIGNMENTS",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textColorSecondary,
                                    letterSpacing = 1.sp,
                                    fontFamily = colors.fontFamily
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    subjectAssignments.forEach { assignment ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(6.dp))
                                                .clickable { viewModel.toggleAssignment(assignment) }
                                                .padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (assignment.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                                contentDescription = "Toggle Complete",
                                                tint = if (assignment.isCompleted) colors.accentColor else colors.textColorSecondary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            
                                            Text(
                                                text = assignment.title,
                                                fontSize = 13.sp,
                                                color = if (assignment.isCompleted) colors.textColorSecondary else colors.textColor,
                                                fontFamily = colors.fontFamily,
                                                modifier = Modifier.weight(1f)
                                            )

                                            val dueStr = SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(assignment.dueDate))
                                            Text(text = "Due: $dueStr", fontSize = 11.sp, color = colors.textColorSecondary, fontFamily = colors.fontFamily)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- ADD SUBJECT DIALOG ---
    if (showAddSubjectDialog) {
        AlertDialog(
            onDismissRequest = { showAddSubjectDialog = false },
            title = { Text("Add New Subject / Course", color = colors.textColor, fontFamily = colors.fontFamily) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = subName,
                        onValueChange = { subName = it },
                        label = { Text("Course Name (e.g. Mathematics IV)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = subTeacher,
                        onValueChange = { subTeacher = it },
                        label = { Text("Professor / Teacher Name") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = subCredits,
                        onValueChange = { subCredits = it },
                        label = { Text("Credits Value (e.g. 3)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cred = subCredits.toIntOrNull() ?: 3
                        if (subName.isNotBlank()) {
                            viewModel.addSubject(subName, subTeacher, cred)
                            // reset
                            subName = ""
                            subTeacher = ""
                            subCredits = "3"
                            showAddSubjectDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accentColor, contentColor = Color.Black)
                ) {
                    Text("ADD COURSE")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddSubjectDialog = false }) {
                    Text("CANCEL", color = colors.textColorSecondary)
                }
            },
            containerColor = colors.cardBackground
        )
    }

    // --- ADD ASSIGNMENT DIALOG ---
    if (showAddAssignmentDialog) {
        AlertDialog(
            onDismissRequest = { showAddAssignmentDialog = false },
            title = { Text("Add Upcoming Assignment", color = colors.textColor, fontFamily = colors.fontFamily) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = assignTitle,
                        onValueChange = { assignTitle = it },
                        label = { Text("Homework Title / Topic") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = assignDaysOut,
                        onValueChange = { assignDaysOut = it },
                        label = { Text("Days until Deadline") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = assignNotes,
                        onValueChange = { assignNotes = it },
                        label = { Text("Submissions Notes (e.g. PDF Upload)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val subId = selectedSubjectId
                        val days = assignDaysOut.toLongOrNull() ?: 3L
                        if (subId != null && assignTitle.isNotBlank()) {
                            val targetMillis = System.currentTimeMillis() + (days * 24L * 60 * 60 * 1000)
                            viewModel.addAssignment(subId, assignTitle, targetMillis, assignNotes)
                            // reset
                            assignTitle = ""
                            assignDaysOut = "3"
                            assignNotes = ""
                            selectedSubjectId = null
                            showAddAssignmentDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accentColor, contentColor = Color.Black)
                ) {
                    Text("ADD ASSIGNMENT")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddAssignmentDialog = false }) {
                    Text("CANCEL", color = colors.textColorSecondary)
                }
            },
            containerColor = colors.cardBackground
        )
    }

    // --- LOG COURSE MARKS / GPA DIALOG ---
    if (showLogMarksDialog) {
        AlertDialog(
            onDismissRequest = { showLogMarksDialog = false },
            title = { Text("Record Exam Grades & Marks", color = colors.textColor, fontFamily = colors.fontFamily) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = internalScore,
                        onValueChange = { internalScore = it },
                        label = { Text("Internal Assessments Marks (out of 100)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = externalScore,
                        onValueChange = { externalScore = it },
                        label = { Text("External Semester Exam Score (out of 100)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = subGpa,
                        onValueChange = { subGpa = it },
                        label = { Text("Subject GPA Equivalent (e.g. 4.00)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val currentSub = selectedSubjectForMarks
                        val inter = internalScore.toDoubleOrNull() ?: 0.0
                        val exter = externalScore.toDoubleOrNull() ?: 0.0
                        val gpaVal = subGpa.toDoubleOrNull() ?: 0.0
                        
                        if (currentSub != null) {
                            viewModel.updateMarks(currentSub, inter, exter, gpaVal)
                            // reset
                            internalScore = ""
                            externalScore = ""
                            subGpa = ""
                            selectedSubjectForMarks = null
                            showLogMarksDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accentColor, contentColor = Color.Black)
                ) {
                    Text("SAVE MARKS SHEET")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogMarksDialog = false }) {
                    Text("CANCEL", color = colors.textColorSecondary)
                }
            },
            containerColor = colors.cardBackground
        )
    }
}
