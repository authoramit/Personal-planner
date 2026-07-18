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
fun NotesDiaryScreen(
    viewModel: AstraViewModel
) {
    val colors = LocalAstraColors.current
    val notes by viewModel.currentNotes.collectAsState()
    val diaryEntries by viewModel.allDiaryEntries.collectAsState()

    var activeTab by remember { mutableStateOf("NOTES") } // NOTES, DIARY
    var searchQuery by remember { mutableStateOf("") }

    var showAddDialog by remember { mutableStateOf(false) }
    var inputTitle by remember { mutableStateOf("") }
    var inputContent by remember { mutableStateOf("") }
    var inputTags by remember { mutableStateOf("") }
    var selectedMood by remember { mutableStateOf("Calm") }

    val moodsList = listOf(
        "Happy" to "😊",
        "Calm" to "🧘",
        "Focused" to "⚡",
        "Tired" to "🛌",
        "Stressed" to "🤯"
    )

    // Filtered lists
    val filteredNotes = notes.filter { !it.isDiaryEntry && (it.title.contains(searchQuery, ignoreCase = true) || it.content.contains(searchQuery, ignoreCase = true)) }
    val filteredDiary = diaryEntries.filter { it.isDiaryEntry && (it.title.contains(searchQuery, ignoreCase = true) || it.content.contains(searchQuery, ignoreCase = true)) }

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
                    text = "KNOWLEDGE VAULT & JOURNAL",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.accentColor,
                    letterSpacing = 1.5.sp,
                    fontFamily = colors.fontFamily
                )
                Text(
                    text = if (activeTab == "NOTES") "Markdown Notes" else "Personal Diary",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textColor,
                    fontFamily = colors.fontFamily
                )
            }

            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = colors.accentColor, contentColor = Color.Black),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (activeTab == "NOTES") "Write Note" else "Log Day",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = colors.fontFamily
                )
            }
        }

        // Sub Navigation Tabs & Search Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Tab group
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("NOTES" to "Notes", "DIARY" to "Diary").forEach { (tabId, label) ->
                    val isTabActive = activeTab == tabId
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isTabActive) colors.accentColor.copy(alpha = 0.15f) else Color.Transparent)
                            .border(0.5.dp, if (isTabActive) colors.accentColor else Color.Transparent, RoundedCornerShape(8.dp))
                            .clickable { activeTab = tabId }
                            .padding(vertical = 8.dp, horizontal = 16.dp)
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isTabActive) colors.accentColor else colors.textColorSecondary,
                            fontFamily = colors.fontFamily
                        )
                    }
                }
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search vault...", fontSize = 12.sp, color = colors.textColorSecondary.copy(alpha = 0.4f)) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = colors.textColorSecondary, modifier = Modifier.size(16.dp)) },
                textStyle = LocalTextStyle.current.copy(color = colors.textColor, fontSize = 13.sp)
            )
        }

        // --- LIST VIEW ---
        val activeList = if (activeTab == "NOTES") filteredNotes else filteredDiary

        if (activeList.isEmpty()) {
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
                    Icon(
                        imageVector = if (activeTab == "NOTES") Icons.Filled.EditNote else Icons.Filled.HistoryEdu,
                        contentDescription = "Empty",
                        tint = colors.textColorSecondary,
                        modifier = Modifier.size(52.dp)
                    )
                    Text(
                        text = if (activeTab == "NOTES") "Workspace is clean" else "No diary logs found",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textColor,
                        fontFamily = colors.fontFamily
                    )
                    Text(
                        text = "Write local rich text blocks to structure notes, or journal thoughts along with mood indicators.",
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
                activeList.forEach { note ->
                    val dateStr = SimpleDateFormat("MMM d, yyyy // h:mm a", Locale.getDefault()).format(Date(note.timestamp))
                    
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (note.mood != null) {
                                            val emoji = moodsList.firstOrNull { it.first == note.mood }?.second ?: "🧘"
                                            Text(text = emoji, fontSize = 18.sp)
                                        }
                                        Text(
                                            text = note.title,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.textColor,
                                            fontFamily = colors.fontFamily,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = dateStr,
                                        fontSize = 10.sp,
                                        color = colors.textColorSecondary,
                                        fontFamily = colors.fontFamily
                                    )
                                }

                                IconButton(
                                    onClick = { viewModel.deleteNote(note) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = Color(0xFFFF5252).copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
                                }
                            }

                            Text(
                                text = note.content,
                                fontSize = 13.sp,
                                color = colors.textColor.copy(alpha = 0.9f),
                                fontFamily = colors.fontFamily,
                                lineHeight = 18.sp
                            )

                            if (note.tags.isNotEmpty()) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    note.tags.split(",").forEach { tag ->
                                        if (tag.trim().isNotEmpty()) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(colors.accentColor.copy(alpha = 0.08f))
                                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Text(text = "#${tag.trim()}", fontSize = 10.sp, color = colors.accentColor, fontFamily = colors.fontFamily)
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
    }

    // --- WRITE NOTE / JOURNAL DIALOG ---
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(
                    text = if (activeTab == "NOTES") "Write Workspace Note" else "Log Diary Thought",
                    color = colors.textColor,
                    fontFamily = colors.fontFamily
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = inputTitle,
                        onValueChange = { inputTitle = it },
                        label = { Text("Title / Topic") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Diary Specific Mood Selector
                    if (activeTab == "DIARY") {
                        Text("How are you feeling today?", fontSize = 12.sp, color = colors.textColorSecondary, fontFamily = colors.fontFamily)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            moodsList.forEach { (name, emoji) ->
                                val isSelected = selectedMood == name
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) colors.accentColor.copy(alpha = 0.2f) else Color.Transparent)
                                        .border(1.dp, if (isSelected) colors.accentColor else Color.Transparent, RoundedCornerShape(8.dp))
                                        .clickable { selectedMood = name }
                                        .padding(8.dp)
                                ) {
                                    Text(text = emoji, fontSize = 20.sp)
                                    Text(text = name, fontSize = 9.sp, color = colors.textColor, fontFamily = colors.fontFamily)
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = inputContent,
                        onValueChange = { inputContent = it },
                        label = { Text("Content / Markdown Text") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        maxLines = 10
                    )

                    OutlinedTextField(
                        value = inputTags,
                        onValueChange = { inputTags = it },
                        label = { Text("Tags (comma separated)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (inputTitle.isNotBlank() && inputContent.isNotBlank()) {
                            viewModel.addNote(
                                title = inputTitle,
                                content = inputContent,
                                tags = inputTags,
                                mood = if (activeTab == "DIARY") selectedMood else null,
                                isDiary = activeTab == "DIARY"
                            )
                            // reset
                            inputTitle = ""
                            inputContent = ""
                            inputTags = ""
                            selectedMood = "Calm"
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accentColor, contentColor = Color.Black)
                ) {
                    Text("SAVE ENTRY")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("CANCEL", color = colors.textColorSecondary)
                }
            },
            containerColor = colors.cardBackground
        )
    }
}
