package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AstraDao {

    // --- User Profile ---
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(userProfile: UserProfile)

    // --- Workspaces ---
    @Query("SELECT * FROM workspaces ORDER BY id ASC")
    fun getAllWorkspaces(): Flow<List<Workspace>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkspace(workspace: Workspace): Long

    @Delete
    suspend fun deleteWorkspace(workspace: Workspace)

    // --- Tasks ---
    @Query("SELECT * FROM tasks WHERE workspaceId = :workspaceId ORDER BY isCompleted ASC, priority DESC, id DESC")
    fun getTasksForWorkspace(workspaceId: Long): Flow<List<Task>>

    @Query("SELECT * FROM tasks ORDER BY dueDate ASC")
    fun getAllTasks(): Flow<List<Task>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)

    // --- Habits ---
    @Query("SELECT * FROM habits WHERE workspaceId = :workspaceId ORDER BY id DESC")
    fun getHabitsForWorkspace(workspaceId: Long): Flow<List<Habit>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: Habit)

    @Delete
    suspend fun deleteHabit(habit: Habit)

    // --- Academic (Subjects & Assignments) ---
    @Query("SELECT * FROM subjects WHERE workspaceId = :workspaceId ORDER BY id DESC")
    fun getSubjectsForWorkspace(workspaceId: Long): Flow<List<Subject>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subject: Subject): Long

    @Delete
    suspend fun deleteSubject(subject: Subject)

    @Query("SELECT * FROM assignments WHERE subjectId = :subjectId ORDER BY dueDate ASC")
    fun getAssignmentsForSubject(subjectId: Long): Flow<List<Assignment>>

    @Query("SELECT * FROM assignments ORDER BY dueDate ASC")
    fun getAllAssignments(): Flow<List<Assignment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssignment(assignment: Assignment)

    @Delete
    suspend fun deleteAssignment(assignment: Assignment)

    // --- Countdowns ---
    @Query("SELECT * FROM countdowns ORDER BY targetDateTimeMillis ASC")
    fun getAllCountdowns(): Flow<List<Countdown>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCountdown(countdown: Countdown)

    @Delete
    suspend fun deleteCountdown(countdown: Countdown)

    // --- Timer Sessions ---
    @Query("SELECT * FROM timer_sessions WHERE workspaceId = :workspaceId ORDER BY timestampMillis DESC")
    fun getTimerSessionsForWorkspace(workspaceId: Long): Flow<List<TimerSession>>

    @Query("SELECT * FROM timer_sessions ORDER BY timestampMillis DESC")
    fun getAllTimerSessions(): Flow<List<TimerSession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimerSession(session: TimerSession)

    @Delete
    suspend fun deleteTimerSession(session: TimerSession)

    // --- Notes & Diary ---
    @Query("SELECT * FROM notes WHERE workspaceId = :workspaceId ORDER BY timestamp DESC")
    fun getNotesForWorkspace(workspaceId: Long): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE isDiaryEntry = 1 ORDER BY timestamp DESC")
    fun getAllDiaryEntries(): Flow<List<Note>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: Note)

    @Delete
    suspend fun deleteNote(note: Note)

    // --- Digital Garden State ---
    @Query("SELECT * FROM garden_state WHERE id = 1 LIMIT 1")
    fun getGardenState(): Flow<GardenState?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGardenState(state: GardenState)

    // --- Achievements ---
    @Query("SELECT * FROM achievements ORDER BY id ASC")
    fun getAllAchievements(): Flow<List<Achievement>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievement(achievement: Achievement)
}
