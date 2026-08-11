package com.example.data.repository

import com.example.data.model.GardenState
import com.example.data.model.Habit
import com.example.data.model.UserProfile
import com.example.data.model.UserTask
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await

/**
 * Educational Firestore Repository:
 * Shows how to write, query, update, and delete documents in Firebase Firestore collections,
 * while maintaining a seamless local state flow as a fallback for offline or unconfigured states.
 */
class FirestoreRepository {
    private var db: FirebaseFirestore? = null

    // Local reactive state flows
    private val _tasks = MutableStateFlow<List<UserTask>>(getInitialSampleTasks())
    val tasks: StateFlow<List<UserTask>> = _tasks

    private val _habits = MutableStateFlow<List<Habit>>(getInitialSampleHabits())
    val habits: StateFlow<List<Habit>> = _habits

    private val _gardenState = MutableStateFlow(GardenState())
    val gardenState: StateFlow<GardenState> = _gardenState

    private val _userProfile = MutableStateFlow(UserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile

    init {
        try {
            db = FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            db = null
        }
    }

    // --- Task CRUD Operations ---
    suspend fun addTask(task: UserTask) {
        val currentList = _tasks.value.toMutableList()
        currentList.add(0, task)
        _tasks.value = currentList

        db?.let { firestore ->
            try {
                firestore.collection("tasks").document(task.id).set(task).await()
            } catch (e: Exception) {
                // Fallback to local
            }
        }
    }

    suspend fun updateTask(task: UserTask) {
        val currentList = _tasks.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == task.id }
        if (index != -1) {
            currentList[index] = task
            _tasks.value = currentList
        }

        db?.let { firestore ->
            try {
                firestore.collection("tasks").document(task.id).set(task).await()
            } catch (e: Exception) {
                // Fallback
            }
        }
    }

    suspend fun completeTask(task: UserTask) {
        val updatedTask = task.copy(isCompleted = !task.isCompleted)
        updateTask(updatedTask)

        // Award XP if completing
        if (updatedTask.isCompleted) {
            awardXp(task.xpValue)
            incrementCompletedTasksCount()
        }
    }

    suspend fun deleteTask(taskId: String) {
        _tasks.value = _tasks.value.filter { it.id != taskId }

        db?.let { firestore ->
            try {
                firestore.collection("tasks").document(taskId).delete().await()
            } catch (e: Exception) {
                // Fallback
            }
        }
    }

    // --- Habit CRUD Operations ---
    suspend fun addHabit(habit: Habit) {
        val currentList = _habits.value.toMutableList()
        currentList.add(0, habit)
        _habits.value = currentList

        db?.let { firestore ->
            try {
                firestore.collection("habits").document(habit.id).set(habit).await()
            } catch (e: Exception) {
                // Fallback
            }
        }
    }

    suspend fun toggleHabitCompletion(habit: Habit) {
        val isNowCompleted = !habit.isCompletedToday
        val newStreak = if (isNowCompleted) habit.streakDays + 1 else (habit.streakDays - 1).coerceAtLeast(0)
        val updatedHabit = habit.copy(
            isCompletedToday = isNowCompleted,
            streakDays = newStreak,
            lastCompletedTimestamp = if (isNowCompleted) System.currentTimeMillis() else habit.lastCompletedTimestamp
        )

        val currentList = _habits.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == habit.id }
        if (index != -1) {
            currentList[index] = updatedHabit
            _habits.value = currentList
        }

        if (isNowCompleted) {
            awardXp(habit.xpReward)
        }

        db?.let { firestore ->
            try {
                firestore.collection("habits").document(habit.id).set(updatedHabit).await()
            } catch (e: Exception) {
                // Fallback
            }
        }
    }

    suspend fun deleteHabit(habitId: String) {
        _habits.value = _habits.value.filter { it.id != habitId }

        db?.let { firestore ->
            try {
                firestore.collection("habits").document(habitId).delete().await()
            } catch (e: Exception) {
                // Fallback
            }
        }
    }

    // --- Garden & XP Operations ---
    fun awardXp(amount: Int) {
        val current = _gardenState.value
        val newXp = current.totalXp + amount
        val newLevel = calculateLevel(newXp)

        val updated = current.copy(
            totalXp = newXp,
            level = newLevel,
            plantName = getPlantNameForLevel(newLevel, current.activePlantType)
        )
        _gardenState.value = updated

        // Sync with User Profile
        _userProfile.value = _userProfile.value.copy(
            totalXp = newXp,
            currentStreak = (current.streakDays + 1).coerceAtLeast(1)
        )
    }

    fun waterPlant() {
        val current = _gardenState.value
        if (current.waterCount > 0) {
            val newXp = current.totalXp + 15
            _gardenState.value = current.copy(
                waterCount = current.waterCount - 1,
                totalXp = newXp,
                level = calculateLevel(newXp)
            )
        }
    }

    fun fertilizePlant() {
        val current = _gardenState.value
        if (current.fertilizerCount > 0) {
            val newXp = current.totalXp + 30
            _gardenState.value = current.copy(
                fertilizerCount = current.fertilizerCount - 1,
                totalXp = newXp,
                level = calculateLevel(newXp)
            )
        }
    }

    fun refillCareItems() {
        _gardenState.value = _gardenState.value.copy(
            waterCount = 3,
            sunCount = 2,
            fertilizerCount = 1
        )
    }

    private fun incrementCompletedTasksCount() {
        val currentProfile = _userProfile.value
        _userProfile.value = currentProfile.copy(
            tasksCompleted = currentProfile.tasksCompleted + 1
        )
    }

    fun updateUserProfile(name: String, presetAvatar: String) {
        _userProfile.value = _userProfile.value.copy(
            displayName = name,
            avatarPreset = presetAvatar
        )
    }

    private fun calculateLevel(xp: Int): Int {
        return when {
            xp >= 1000 -> 5
            xp >= 600 -> 4
            xp >= 300 -> 3
            xp >= 100 -> 2
            else -> 1
        }
    }

    private fun getPlantNameForLevel(level: Int, plantType: String): String {
        return when (level) {
            1 -> "Sprout $plantType"
            2 -> "Seedling $plantType"
            3 -> "Budding $plantType"
            4 -> "Blooming $plantType"
            else -> "Royal $plantType Paradise"
        }
    }

    // --- Initial Cute Default Sample Data ---
    private fun getInitialSampleTasks(): List<UserTask> {
        return listOf(
            UserTask(
                title = "Review Kotlin Coroutines & Flows",
                description = "Read 15 minutes about async programming and state management",
                category = "Study",
                xpValue = 30,
                dueDate = "Today",
                priority = "High"
            ),
            UserTask(
                title = "Complete Math Assignment Ch. 4",
                description = "Practice matrix algebra problems 1 to 10",
                category = "Study",
                xpValue = 25,
                dueDate = "Today",
                priority = "Medium"
            ),
            UserTask(
                title = "Water Garden Sprout & Take Break",
                description = "Step outside for 10 minutes of fresh sunlight",
                category = "Personal",
                xpValue = 15,
                dueDate = "Today",
                priority = "Low",
                isCompleted = true
            )
        )
    }

    private fun getInitialSampleHabits(): List<Habit> {
        return listOf(
            Habit(
                title = "Drink 8 Glasses of Water 💧",
                frequency = "Daily",
                streakDays = 5,
                isCompletedToday = true,
                xpReward = 15
            ),
            Habit(
                title = "30-Min Focused Pomodoro Study 📚",
                frequency = "Daily",
                streakDays = 3,
                isCompletedToday = false,
                xpReward = 25
            ),
            Habit(
                title = "Evening Reflection & Gratitude 🌸",
                frequency = "Daily",
                streakDays = 7,
                isCompletedToday = false,
                xpReward = 20
            )
        )
    }
}
