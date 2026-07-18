package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class AstraViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AstraRepository
    
    // --- Current Workspace & Navigation ---
    private val _currentWorkspace = MutableStateFlow<Workspace?>(null)
    val currentWorkspace: StateFlow<Workspace?> = _currentWorkspace.asStateFlow()

    private val _currentScreen = MutableStateFlow("dashboard") // dashboard, planner, habits, academic, notes, analytics, garden
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    // --- Core States ---
    val userProfile: StateFlow<UserProfile?>
    val workspaces: StateFlow<List<Workspace>>
    val countdowns: StateFlow<List<Countdown>>
    val allTimerSessions: StateFlow<List<TimerSession>>
    val allDiaryEntries: StateFlow<List<Note>>
    val allAssignments: StateFlow<List<Assignment>>
    val allTasks: StateFlow<List<Task>>
    val gardenState: StateFlow<GardenState?>
    val achievements: StateFlow<List<Achievement>>

    // --- Workspace-bound States ---
    val currentTasks: StateFlow<List<Task>>
    val currentHabits: StateFlow<List<Habit>>
    val currentSubjects: StateFlow<List<Subject>>
    val currentNotes: StateFlow<List<Note>>
    val currentTimerSessions: StateFlow<List<TimerSession>>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = AstraRepository(database.astraDao())

        userProfile = repository.userProfile.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), null
        )

        workspaces = repository.allWorkspaces.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )

        countdowns = repository.allCountdowns.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )

        allTimerSessions = repository.allTimerSessions.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )

        allDiaryEntries = repository.allDiaryEntries.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )

        allAssignments = repository.allAssignments.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )

        allTasks = repository.allTasks.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )

        gardenState = repository.gardenState.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), null
        )

        achievements = repository.allAchievements.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )

        // React to current workspace changes to bind specific sets of tasks, habits, etc.
        currentTasks = _currentWorkspace.flatMapLatest { ws ->
            if (ws != null) repository.getTasksForWorkspace(ws.id) else flowOf(emptyList())
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        currentHabits = _currentWorkspace.flatMapLatest { ws ->
            if (ws != null) repository.getHabitsForWorkspace(ws.id) else flowOf(emptyList())
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        currentSubjects = _currentWorkspace.flatMapLatest { ws ->
            if (ws != null) repository.getSubjectsForWorkspace(ws.id) else flowOf(emptyList())
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        currentNotes = _currentWorkspace.flatMapLatest { ws ->
            if (ws != null) repository.getNotesForWorkspace(ws.id) else flowOf(emptyList())
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        currentTimerSessions = _currentWorkspace.flatMapLatest { ws ->
            if (ws != null) repository.getTimerSessionsForWorkspace(ws.id) else flowOf(emptyList())
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Setup default workspace if none active
        viewModelScope.launch {
            workspaces.collect { list ->
                if (list.isNotEmpty() && _currentWorkspace.value == null) {
                    _currentWorkspace.value = list.first()
                }
            }
        }
    }

    fun selectWorkspace(workspace: Workspace) {
        _currentWorkspace.value = workspace
    }

    fun navigateTo(screen: String) {
        _currentScreen.value = screen
    }

    // --- Profile Onboarding ---
    fun completeOnboarding(name: String, theme: String, accentHex: String) {
        viewModelScope.launch {
            // Save User Profile
            val profile = UserProfile(
                id = 1,
                name = name,
                preferredTheme = theme,
                accentColorHex = accentHex,
                isFirstLaunch = false
            )
            repository.saveUserProfile(profile)

            // Setup default Workspaces
            val ws1 = Workspace(name = "Study", icon = "📚", themeName = theme, accentColorHex = accentHex)
            val ws2 = Workspace(name = "Work", icon = "💼", themeName = theme, accentColorHex = accentHex)
            val ws3 = Workspace(name = "Fitness", icon = "🏋", themeName = theme, accentColorHex = accentHex)
            val ws4 = Workspace(name = "Reading", icon = "📖", themeName = theme, accentColorHex = accentHex)
            val ws5 = Workspace(name = "Focus", icon = "🧘", themeName = theme, accentColorHex = accentHex)
            
            val studyId = repository.insertWorkspace(ws1)
            repository.insertWorkspace(ws2)
            repository.insertWorkspace(ws3)
            repository.insertWorkspace(ws4)
            repository.insertWorkspace(ws5)

            // Insert initial default garden state
            repository.saveGardenState(GardenState(id = 1, environmentType = "PLANT", growthProgress = 0.15f, level = 1))

            // Insert a few standard Achievements
            repository.insertAchievement(Achievement(title = "First Steps", description = "Completed onboarding in Astra OS", badgeIcon = "🏆", isUnlocked = true, unlockedAtTimestamp = System.currentTimeMillis()))
            repository.insertAchievement(Achievement(title = "Zen Master", description = "Complete a 25-minute Pomodoro timer session", badgeIcon = "🧘", isUnlocked = false))
            repository.insertAchievement(Achievement(title = "Academics First", description = "Add your first subject and log attendance", badgeIcon = "🎓", isUnlocked = false))
            repository.insertAchievement(Achievement(title = "Consistent Gardener", description = "Water your digital plant 3 days in a row", badgeIcon = "🌱", isUnlocked = false))
            repository.insertAchievement(Achievement(title = "Productive Streak", description = "Reach a 5-day habit completion streak", badgeIcon = "⚡", isUnlocked = false))

            // Pre-populate an initial Task & Note in the Study workspace to welcome the user
            repository.insertTask(Task(workspaceId = studyId, title = "Explore Astra OS dashboard widgets", isCompleted = false, priority = 2, category = "Intro"))
            repository.insertNote(Note(workspaceId = studyId, title = "My Vision for Astra OS", content = "Welcome to your offline personal operating system. Here I can organize my studies, habits, log diary entries, and track local productivity.", isDiaryEntry = false))
        }
    }

    // --- Workspace Management ---
    fun addWorkspace(name: String, icon: String, theme: String, accentHex: String) {
        viewModelScope.launch {
            val newWs = Workspace(name = name, icon = icon, themeName = theme, accentColorHex = accentHex)
            val id = repository.insertWorkspace(newWs)
            if (_currentWorkspace.value == null) {
                _currentWorkspace.value = newWs.copy(id = id)
            }
        }
    }

    fun updateTheme(themeName: String, accentHex: String) {
        viewModelScope.launch {
            val profile = userProfile.value ?: UserProfile()
            repository.saveUserProfile(profile.copy(preferredTheme = themeName, accentColorHex = accentHex))
            _currentWorkspace.value?.let { ws ->
                repository.insertWorkspace(ws.copy(themeName = themeName, accentColorHex = accentHex))
            }
        }
    }

    // --- Task Manager ---
    fun addTask(title: String, dueDateMillis: Long? = null, timeBlockStart: String? = null, timeBlockEnd: String? = null, priority: Int = 1, category: String = "General") {
        val wsId = _currentWorkspace.value?.id ?: return
        viewModelScope.launch {
            repository.insertTask(Task(workspaceId = wsId, title = title, dueDate = dueDateMillis, timeBlockStart = timeBlockStart, timeBlockEnd = timeBlockEnd, priority = priority, category = category))
            checkAndUnlockTaskAchievements()
        }
    }

    fun toggleTask(task: Task) {
        viewModelScope.launch {
            val updated = task.copy(isCompleted = !task.isCompleted)
            repository.insertTask(updated)
            if (updated.isCompleted) {
                growGarden(0.02f)
            }
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    // --- Habit Tracker ---
    fun addHabit(title: String, interval: String, targetQuantity: Int, unit: String, emoji: String, category: String, notes: String) {
        val wsId = _currentWorkspace.value?.id ?: return
        viewModelScope.launch {
            repository.insertHabit(Habit(workspaceId = wsId, title = title, intervalType = interval, targetQuantity = targetQuantity, currentQuantity = 0, unit = unit, emoji = emoji, category = category, notes = notes))
        }
    }

    fun logHabitProgress(habit: Habit, delta: Int) {
        viewModelScope.launch {
            val newQuantity = (habit.currentQuantity + delta).coerceAtLeast(0)
            val isCompletedNow = newQuantity >= habit.targetQuantity
            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            
            // Rebuild history JSON
            val historySet = mutableSetOf<String>()
            if (habit.historyDatesJson.isNotEmpty()) {
                val cleaned = habit.historyDatesJson.replace("[", "").replace("]", "").replace("\"", "")
                if (cleaned.isNotEmpty()) {
                    historySet.addAll(cleaned.split(",").map { it.trim() })
                }
            }
            
            if (isCompletedNow) {
                historySet.add(todayStr)
            } else {
                historySet.remove(todayStr)
            }
            
            val newHistoryJson = "[\"" + historySet.joinToString("\",\"") + "\"]"
            val lastCompleted = if (isCompletedNow) todayStr else habit.lastCompletedDate
            
            // Calculate simple streak
            var streak = habit.streak
            if (isCompletedNow && habit.lastCompletedDate != todayStr) {
                streak += 1
            } else if (!isCompletedNow && habit.lastCompletedDate == todayStr) {
                streak = (streak - 1).coerceAtLeast(0)
            }

            val updated = habit.copy(
                currentQuantity = newQuantity,
                streak = streak,
                lastCompletedDate = lastCompleted,
                historyDatesJson = if (historySet.isEmpty()) "[]" else newHistoryJson
            )
            repository.insertHabit(updated)
            
            if (isCompletedNow) {
                growGarden(0.05f)
                checkAndUnlockHabitAchievements(streak)
            }
        }
    }

    fun deleteHabit(habit: Habit) {
        viewModelScope.launch {
            repository.deleteHabit(habit)
        }
    }

    // --- Academic Manager ---
    fun addSubject(name: String, teacher: String, credits: Int, timetableJson: String = "[]") {
        val wsId = _currentWorkspace.value?.id ?: return
        viewModelScope.launch {
            repository.insertSubject(Subject(workspaceId = wsId, name = name, teacher = teacher, credits = credits, timetableJson = timetableJson))
            unlockAchievement("Academics First")
        }
    }

    fun updateAttendance(subject: Subject, isPresent: Boolean) {
        viewModelScope.launch {
            val updated = subject.copy(
                attendancePresent = subject.attendancePresent + (if (isPresent) 1 else 0),
                attendanceTotal = subject.attendanceTotal + 1
            )
            repository.insertSubject(updated)
        }
    }

    fun updateMarks(subject: Subject, internal: Double, external: Double, gpa: Double) {
        viewModelScope.launch {
            val updated = subject.copy(internalMarks = internal, externalMarks = external, gpa = gpa)
            repository.insertSubject(updated)
        }
    }

    fun deleteSubject(subject: Subject) {
        viewModelScope.launch {
            repository.deleteSubject(subject)
        }
    }

    fun addAssignment(subjectId: Long, title: String, dueDate: Long, notes: String) {
        viewModelScope.launch {
            repository.insertAssignment(Assignment(subjectId = subjectId, title = title, dueDate = dueDate, notes = notes))
        }
    }

    fun toggleAssignment(assignment: Assignment) {
        viewModelScope.launch {
            repository.insertAssignment(assignment.copy(isCompleted = !assignment.isCompleted))
            growGarden(0.03f)
        }
    }

    fun deleteAssignment(assignment: Assignment) {
        viewModelScope.launch {
            repository.deleteAssignment(assignment)
        }
    }

    // --- Countdown Manager ---
    fun addCountdown(title: String, targetMillis: Long, emoji: String) {
        viewModelScope.launch {
            repository.insertCountdown(Countdown(title = title, targetDateTimeMillis = targetMillis, emoji = emoji))
        }
    }

    fun deleteCountdown(countdown: Countdown) {
        viewModelScope.launch {
            repository.deleteCountdown(countdown)
        }
    }

    // --- Timer Manager ---
    fun logTimerSession(timerType: String, durationSeconds: Long) {
        val wsId = _currentWorkspace.value?.id ?: return
        viewModelScope.launch {
            repository.insertTimerSession(TimerSession(workspaceId = wsId, timerType = timerType, durationSeconds = durationSeconds))
            growGarden((durationSeconds / 300f) * 0.01f) // e.g. 25m = 1500s = +0.05f growth
            if (timerType == "POMODORO" && durationSeconds >= 1500) {
                unlockAchievement("Zen Master")
            }
        }
    }

    // --- Notes & Diary ---
    fun addNote(title: String, content: String, tags: String, mood: String? = null, isDiary: Boolean = false) {
        val wsId = _currentWorkspace.value?.id ?: return
        viewModelScope.launch {
            repository.insertNote(Note(workspaceId = wsId, title = title, content = content, tags = tags, mood = mood, isDiaryEntry = isDiary))
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            repository.deleteNote(note)
        }
    }

    // --- Digital Garden growth ---
    fun waterGarden() {
        viewModelScope.launch {
            growGarden(0.1f)
            unlockAchievement("Consistent Gardener")
        }
    }

    private suspend fun growGarden(amount: Float) {
        val current = gardenState.value ?: GardenState()
        var newProgress = current.growthProgress + amount
        var newLevel = current.level
        var newType = current.environmentType

        if (newProgress >= 1.0f) {
            newProgress -= 1.0f
            newLevel += 1
            newType = when (newLevel) {
                2 -> "GARDEN"
                3 -> "ISLAND"
                4 -> "MOUNTAIN"
                5 -> "GALAXY"
                else -> current.environmentType
            }
        }
        repository.saveGardenState(current.copy(
            growthProgress = newProgress.coerceIn(0f, 1f),
            level = newLevel,
            environmentType = newType,
            lastWateredTimestamp = System.currentTimeMillis()
        ))
    }

    // --- Achievement Helpers ---
    private suspend fun unlockAchievement(title: String) {
        val list = achievements.value
        val index = list.indexOfFirst { it.title == title }
        if (index != -1 && !list[index].isUnlocked) {
            repository.insertAchievement(list[index].copy(isUnlocked = true, unlockedAtTimestamp = System.currentTimeMillis()))
        }
    }

    private suspend fun checkAndUnlockTaskAchievements() {
        // e.g. if completed task count matches some milestones
    }

    private suspend fun checkAndUnlockHabitAchievements(streak: Int) {
        if (streak >= 5) {
            unlockAchievement("Productive Streak")
        }
    }

    // --- Offline Natural Language parsing ---
    fun parseAndExecuteQuickAdd(input: String): String {
        if (input.trim().isEmpty()) return "Input is empty."
        
        val lowercaseInput = input.lowercase()
        val wsId = _currentWorkspace.value?.id ?: return "No active workspace select."

        return try {
            when {
                // Countdown pattern: "countdown exam in 10 days" or "countdown trip on [date]"
                lowercaseInput.startsWith("countdown ") -> {
                    val prompt = input.substring(10).trim()
                    val daysMatch = Regex("in (\\d+) days").find(lowercaseInput)
                    if (daysMatch != null) {
                        val days = daysMatch.groupValues[1].toInt()
                        val targetMillis = System.currentTimeMillis() + (days * 24L * 60 * 60 * 1000)
                        val title = prompt.split(" in ").first()
                        viewModelScope.launch {
                            repository.insertCountdown(Countdown(title = title, targetDateTimeMillis = targetMillis, emoji = "⏳"))
                        }
                        "Created Countdown: '$title' in $days days."
                    } else {
                        val targetMillis = System.currentTimeMillis() + (7 * 24L * 60 * 60 * 1000) // Default 7 days
                        viewModelScope.launch {
                            repository.insertCountdown(Countdown(title = prompt, targetDateTimeMillis = targetMillis, emoji = "⏳"))
                        }
                        "Created Countdown: '$prompt' in 7 days (default)."
                    }
                }
                
                // Habit pattern: "every day", "habit", "read every day"
                lowercaseInput.contains("every day") || lowercaseInput.contains("every week") || lowercaseInput.startsWith("habit ") -> {
                    val title = input.replace("every day", "", ignoreCase = true)
                                     .replace("every week", "", ignoreCase = true)
                                     .replace("habit", "", ignoreCase = true).trim()
                    val interval = if (lowercaseInput.contains("week")) "WEEKLY" else "DAILY"
                    viewModelScope.launch {
                        repository.insertHabit(
                            Habit(workspaceId = wsId, title = title, intervalType = interval, targetQuantity = 1, unit = "times", emoji = "⚡")
                        )
                    }
                    "Created Habit: '$title' repeating $interval."
                }
                
                // Diary pattern: "diary happy today", "diary [text]"
                lowercaseInput.startsWith("diary ") -> {
                    val body = input.substring(6).trim()
                    val moods = listOf("happy", "calm", "sad", "focused", "tired", "stressed")
                    val detectedMood = moods.firstOrNull { lowercaseInput.contains(it) } ?: "Calm"
                    val cleanedBody = body.replace(detectedMood, "", ignoreCase = true).trim()
                    viewModelScope.launch {
                        repository.insertNote(
                            Note(workspaceId = wsId, title = "Diary Entry", content = cleanedBody, mood = detectedMood.capitalize(), isDiaryEntry = true)
                        )
                    }
                    "Created Diary Entry with mood: $detectedMood."
                }

                // Default is Task: e.g. "Read Biology tomorrow at 7 PM"
                else -> {
                    val hasTomorrow = lowercaseInput.contains("tomorrow")
                    val hasAt = lowercaseInput.contains(" at ")
                    
                    var dueDate: Long? = null
                    var timeStart: String? = null
                    var timeEnd: String? = null
                    
                    if (hasTomorrow) {
                        val calendar = Calendar.getInstance()
                        calendar.add(Calendar.DAY_OF_YEAR, 1)
                        dueDate = calendar.timeInMillis
                    }
                    
                    if (hasAt) {
                        val timeRegex = Regex("at (\\d+)\\s*(pm|am)", RegexOption.IGNORE_CASE)
                        val match = timeRegex.find(lowercaseInput)
                        if (match != null) {
                            val hourStr = match.groupValues[1]
                            val ampm = match.groupValues[2].lowercase()
                            var hour = hourStr.toInt()
                            if (ampm == "pm" && hour < 12) hour += 12
                            if (ampm == "am" && hour == 12) hour = 0
                            timeStart = String.format("%02d:00", hour)
                            timeEnd = String.format("%02d:00", (hour + 1) % 24)
                        }
                    }
                    
                    var cleanTitle = input
                    if (hasTomorrow) cleanTitle = cleanTitle.replace("tomorrow", "", ignoreCase = true)
                    if (hasAt) {
                        val atIndex = lowercaseInput.indexOf(" at ")
                        if (atIndex != -1) {
                            cleanTitle = cleanTitle.substring(0, atIndex)
                        }
                    }
                    cleanTitle = cleanTitle.trim()

                    viewModelScope.launch {
                        repository.insertTask(
                            Task(
                                workspaceId = wsId,
                                title = cleanTitle,
                                dueDate = dueDate ?: System.currentTimeMillis(),
                                timeBlockStart = timeStart,
                                timeBlockEnd = timeEnd,
                                priority = 1,
                                category = "NLI"
                            )
                        )
                    }
                    "Created Task: '$cleanTitle'" + 
                    (if (hasTomorrow) " scheduled for tomorrow" else "") +
                    (if (timeStart != null) " at $timeStart" else "") + "."
                }
            }
        } catch (e: Exception) {
            "Error parsing Quick Add: ${e.localizedMessage}"
        }
    }
}
