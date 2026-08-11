package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.GardenState
import com.example.data.model.GeminiMessage
import com.example.data.model.Habit
import com.example.data.model.MessageSender
import com.example.data.model.UserProfile
import com.example.data.model.UserTask
import com.example.data.model.WeatherData
import com.example.data.notification.NotificationHelper
import com.example.data.repository.AuthRepository
import com.example.data.repository.FirestoreRepository
import com.example.data.repository.GeminiRepository
import com.example.data.repository.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class BottomTab {
    HOME, TASKS, GARDEN, PROGRESS, PROFILE
}

class BloomViewModel(application: Application) : AndroidViewModel(application) {

    private val authRepository = AuthRepository()
    private val firestoreRepository = FirestoreRepository()
    private val weatherRepository = WeatherRepository()
    private val geminiRepository = GeminiRepository()
    private val notificationHelper = NotificationHelper(application)

    // UI States
    val tasks: StateFlow<List<UserTask>> = firestoreRepository.tasks
    val habits: StateFlow<List<Habit>> = firestoreRepository.habits
    val gardenState: StateFlow<GardenState> = firestoreRepository.gardenState
    val userProfile: StateFlow<UserProfile> = firestoreRepository.userProfile

    private val _weatherState = MutableStateFlow(WeatherData())
    val weatherState: StateFlow<WeatherData> = _weatherState.asStateFlow()

    private val _selectedTab = MutableStateFlow(BottomTab.HOME)
    val selectedTab: StateFlow<BottomTab> = _selectedTab.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _hasSeenOnboarding = MutableStateFlow(false)
    val hasSeenOnboarding: StateFlow<Boolean> = _hasSeenOnboarding.asStateFlow()

    // Gemini Chat State
    private val _chatMessages = MutableStateFlow<List<GeminiMessage>>(
        listOf(
            GeminiMessage(
                sender = MessageSender.BLOOM_AI,
                text = "Hello! I'm Bloom 🌸, your virtual garden study assistant. Ask me anything about study schedules, exam prep, or productivity!"
            )
        )
    )
    val chatMessages: StateFlow<List<GeminiMessage>> = _chatMessages.asStateFlow()

    private val _isAiThinking = MutableStateFlow(false)
    val isAiThinking: StateFlow<Boolean> = _isAiThinking.asStateFlow()

    // Toast / Message notification feedback for user
    private val _userFeedbackMessage = MutableStateFlow<String?>(null)
    val userFeedbackMessage: StateFlow<String?> = _userFeedbackMessage.asStateFlow()

    init {
        checkAuthStatus()
        loadWeatherData()
    }

    private fun checkAuthStatus() {
        _isLoggedIn.value = authRepository.isUserLoggedIn()
    }

    private fun loadWeatherData() {
        viewModelScope.launch {
            _weatherState.value = weatherRepository.fetchCurrentWeather()
        }
    }

    fun completeOnboarding() {
        _hasSeenOnboarding.value = true
    }

    fun selectTab(tab: BottomTab) {
        _selectedTab.value = tab
    }

    // --- Authentication Actions ---
    fun registerWithEmail(email: String, pass: String) {
        viewModelScope.launch {
            val result = authRepository.registerUser(email, pass)
            if (result.isSuccess) {
                _isLoggedIn.value = true
                _userFeedbackMessage.value = "Welcome to Bloom Garden! 🌱"
            }
        }
    }

    fun loginWithEmail(email: String, pass: String) {
        viewModelScope.launch {
            val result = authRepository.loginUser(email, pass)
            if (result.isSuccess) {
                _isLoggedIn.value = true
                _userFeedbackMessage.value = "Welcome back, Gardener! 🌸"
            }
        }
    }

    fun loginAsGuest() {
        authRepository.loginAsGuest()
        _isLoggedIn.value = true
        _userFeedbackMessage.value = "Logged in as Guest Gardener 🌱"
    }

    fun signOut() {
        authRepository.signOut()
        _isLoggedIn.value = false
        _userFeedbackMessage.value = "Signed out successfully."
    }

    // --- Tasks Actions ---
    fun addTask(title: String, description: String, category: String, xpValue: Int, priority: String) {
        if (title.isBlank()) return
        val task = UserTask(
            title = title.trim(),
            description = description.trim(),
            category = category,
            xpValue = xpValue,
            priority = priority
        )
        viewModelScope.launch {
            firestoreRepository.addTask(task)
            _userFeedbackMessage.value = "Task created! +$xpValue potential XP 🌱"
        }
    }

    fun completeTask(task: UserTask) {
        viewModelScope.launch {
            firestoreRepository.completeTask(task)
            if (!task.isCompleted) {
                _userFeedbackMessage.value = "Great job! +${task.xpValue} XP earned! 🌟"
                notificationHelper.sendTaskReminderNotification("Task completed: ${task.title}")
            }
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            firestoreRepository.deleteTask(taskId)
            _userFeedbackMessage.value = "Task deleted."
        }
    }

    // --- Habit Actions ---
    fun addHabit(title: String, frequency: String, xpReward: Int) {
        if (title.isBlank()) return
        val habit = Habit(
            title = title.trim(),
            frequency = frequency,
            xpReward = xpReward
        )
        viewModelScope.launch {
            firestoreRepository.addHabit(habit)
            _userFeedbackMessage.value = "Habit added! Keep up the daily streak 🔥"
        }
    }

    fun toggleHabit(habit: Habit) {
        viewModelScope.launch {
            firestoreRepository.toggleHabitCompletion(habit)
            if (!habit.isCompletedToday) {
                _userFeedbackMessage.value = "Habit done! Streak updated & +${habit.xpReward} XP! 🔥"
                notificationHelper.sendHabitReminderNotification(habit.title)
            }
        }
    }

    fun deleteHabit(habitId: String) {
        viewModelScope.launch {
            firestoreRepository.deleteHabit(habitId)
            _userFeedbackMessage.value = "Habit removed."
        }
    }

    // --- Garden Actions ---
    fun waterPlant() {
        firestoreRepository.waterPlant()
        _userFeedbackMessage.value = "Plink! Plant watered! +15 XP 💧"
    }

    fun fertilizePlant() {
        firestoreRepository.fertilizePlant()
        _userFeedbackMessage.value = "Nourished with plant food! +30 XP ✨"
    }

    fun refillCareItems() {
        firestoreRepository.refillCareItems()
        _userFeedbackMessage.value = "Watering can & fertilizer refilled! 💦"
    }

    // --- Profile Actions ---
    fun updateProfile(name: String, presetAvatar: String) {
        firestoreRepository.updateUserProfile(name, presetAvatar)
        _userFeedbackMessage.value = "Profile updated! 🌸"
    }

    // --- Gemini AI Actions ---
    fun sendAiPrompt(promptText: String) {
        if (promptText.isBlank() || _isAiThinking.value) return

        val userMsg = GeminiMessage(sender = MessageSender.USER, text = promptText.trim())
        _chatMessages.value = _chatMessages.value + userMsg
        _isAiThinking.value = true

        viewModelScope.launch {
            val responseText = geminiRepository.askBloomAi(promptText.trim())
            val aiMsg = GeminiMessage(sender = MessageSender.BLOOM_AI, text = responseText)
            _chatMessages.value = _chatMessages.value + aiMsg
            _isAiThinking.value = false
        }
    }

    fun clearFeedbackMessage() {
        _userFeedbackMessage.value = null
    }
}
