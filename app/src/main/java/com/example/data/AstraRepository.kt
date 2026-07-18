package com.example.data

import kotlinx.coroutines.flow.Flow

class AstraRepository(private val astraDao: AstraDao) {

    // --- User Profile ---
    val userProfile: Flow<UserProfile?> = astraDao.getUserProfile()

    suspend fun saveUserProfile(profile: UserProfile) {
        astraDao.insertUserProfile(profile)
    }

    // --- Workspaces ---
    val allWorkspaces: Flow<List<Workspace>> = astraDao.getAllWorkspaces()

    suspend fun insertWorkspace(workspace: Workspace): Long {
        return astraDao.insertWorkspace(workspace)
    }

    suspend fun deleteWorkspace(workspace: Workspace) {
        astraDao.deleteWorkspace(workspace)
    }

    // --- Tasks ---
    fun getTasksForWorkspace(workspaceId: Long): Flow<List<Task>> {
        return astraDao.getTasksForWorkspace(workspaceId)
    }

    val allTasks: Flow<List<Task>> = astraDao.getAllTasks()

    suspend fun insertTask(task: Task) {
        astraDao.insertTask(task)
    }

    suspend fun deleteTask(task: Task) {
        astraDao.deleteTask(task)
    }

    // --- Habits ---
    fun getHabitsForWorkspace(workspaceId: Long): Flow<List<Habit>> {
        return astraDao.getHabitsForWorkspace(workspaceId)
    }

    suspend fun insertHabit(habit: Habit) {
        astraDao.insertHabit(habit)
    }

    suspend fun deleteHabit(habit: Habit) {
        astraDao.deleteHabit(habit)
    }

    // --- Academic (Subjects & Assignments) ---
    fun getSubjectsForWorkspace(workspaceId: Long): Flow<List<Subject>> {
        return astraDao.getSubjectsForWorkspace(workspaceId)
    }

    suspend fun insertSubject(subject: Subject): Long {
        return astraDao.insertSubject(subject)
    }

    suspend fun deleteSubject(subject: Subject) {
        astraDao.deleteSubject(subject)
    }

    fun getAssignmentsForSubject(subjectId: Long): Flow<List<Assignment>> {
        return astraDao.getAssignmentsForSubject(subjectId)
    }

    val allAssignments: Flow<List<Assignment>> = astraDao.getAllAssignments()

    suspend fun insertAssignment(assignment: Assignment) {
        astraDao.insertAssignment(assignment)
    }

    suspend fun deleteAssignment(assignment: Assignment) {
        astraDao.deleteAssignment(assignment)
    }

    // --- Countdowns ---
    val allCountdowns: Flow<List<Countdown>> = astraDao.getAllCountdowns()

    suspend fun insertCountdown(countdown: Countdown) {
        astraDao.insertCountdown(countdown)
    }

    suspend fun deleteCountdown(countdown: Countdown) {
        astraDao.deleteCountdown(countdown)
    }

    // --- Timer Sessions ---
    fun getTimerSessionsForWorkspace(workspaceId: Long): Flow<List<TimerSession>> {
        return astraDao.getTimerSessionsForWorkspace(workspaceId)
    }

    val allTimerSessions: Flow<List<TimerSession>> = astraDao.getAllTimerSessions()

    suspend fun insertTimerSession(session: TimerSession) {
        astraDao.insertTimerSession(session)
    }

    suspend fun deleteTimerSession(session: TimerSession) {
        astraDao.deleteTimerSession(session)
    }

    // --- Notes & Diary ---
    fun getNotesForWorkspace(workspaceId: Long): Flow<List<Note>> {
        return astraDao.getNotesForWorkspace(workspaceId)
    }

    val allDiaryEntries: Flow<List<Note>> = astraDao.getAllDiaryEntries()

    suspend fun insertNote(note: Note) {
        astraDao.insertNote(note)
    }

    suspend fun deleteNote(note: Note) {
        astraDao.deleteNote(note)
    }

    // --- Digital Garden ---
    val gardenState: Flow<GardenState?> = astraDao.getGardenState()

    suspend fun saveGardenState(state: GardenState) {
        astraDao.insertGardenState(state)
    }

    // --- Achievements ---
    val allAchievements: Flow<List<Achievement>> = astraDao.getAllAchievements()

    suspend fun insertAchievement(achievement: Achievement) {
        astraDao.insertAchievement(achievement)
    }
}
