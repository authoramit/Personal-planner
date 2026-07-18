package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val preferredTheme: String = "Liquid Glass",
    val accentColorHex: String = "#00D2FF",
    val isFirstLaunch: Boolean = true
)

@Entity(tableName = "workspaces")
data class Workspace(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val icon: String,
    val themeName: String = "Liquid Glass",
    val accentColorHex: String = "#00D2FF"
)

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workspaceId: Long,
    val title: String,
    val isCompleted: Boolean = false,
    val dueDate: Long? = null,
    val timeBlockStart: String? = null, // e.g., "09:00"
    val timeBlockEnd: String? = null,   // e.g., "10:30"
    val priority: Int = 1,               // 0 = Low, 1 = Medium, 2 = High
    val category: String = "General",
    val notes: String = ""
)

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workspaceId: Long,
    val title: String,
    val intervalType: String = "DAILY",  // DAILY, WEEKLY, MONTHLY
    val targetQuantity: Int = 1,
    val currentQuantity: Int = 0,
    val unit: String = "times",
    val streak: Int = 0,
    val emoji: String = "✨",
    val category: String = "General",
    val historyDatesJson: String = "[]", // e.g. ["2026-07-17"]
    val lastCompletedDate: String? = null,
    val notes: String = ""
)

@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workspaceId: Long,
    val name: String,
    val teacher: String = "",
    val credits: Int = 3,
    val attendancePresent: Int = 0,
    val attendanceTotal: Int = 0,
    val internalMarks: Double = 0.0,
    val externalMarks: Double = 0.0,
    val gpa: Double = 0.0,
    val timetableJson: String = "[]"     // JSON slot details
)

@Entity(tableName = "assignments")
data class Assignment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long,
    val title: String,
    val dueDate: Long,
    val isCompleted: Boolean = false,
    val notes: String = ""
)

@Entity(tableName = "countdowns")
data class Countdown(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val targetDateTimeMillis: Long,
    val emoji: String = "⏳"
)

@Entity(tableName = "timer_sessions")
data class TimerSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workspaceId: Long,
    val timerType: String,               // POMODORO, FOCUS, STOPWATCH
    val durationSeconds: Long,
    val timestampMillis: Long = System.currentTimeMillis(),
    val category: String = "General"
)

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workspaceId: Long,
    val title: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val mood: String? = null,             // e.g. "Happy", "Calm", "Focused" (for diary)
    val tags: String = "",               // Comma-separated tags
    val isDiaryEntry: Boolean = false
)

@Entity(tableName = "garden_state")
data class GardenState(
    @PrimaryKey val id: Int = 1,
    val environmentType: String = "PLANT", // PLANT, GARDEN, ISLAND, etc.
    val growthProgress: Float = 0.1f,     // 0.0 to 1.0
    val level: Int = 1,
    val lastWateredTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "achievements")
data class Achievement(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val badgeIcon: String,
    val isUnlocked: Boolean = false,
    val unlockedAtTimestamp: Long? = null
)
