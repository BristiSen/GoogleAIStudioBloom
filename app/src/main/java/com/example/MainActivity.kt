package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.navigation.BloomBottomNavBar
import com.example.ui.screens.AskBloomBottomSheet
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.GardenScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.theme.BloomTheme
import com.example.ui.viewmodel.BloomViewModel
import com.example.ui.viewmodel.BottomTab

class MainActivity : ComponentActivity() {

    private val viewModel: BloomViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            BloomTheme {
                BloomApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun BloomApp(viewModel: BloomViewModel) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    val hasSeenOnboarding by viewModel.hasSeenOnboarding.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()

    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val gardenState by viewModel.gardenState.collectAsStateWithLifecycle()
    val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val habits by viewModel.habits.collectAsStateWithLifecycle()

    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isAiThinking by viewModel.isAiThinking.collectAsStateWithLifecycle()
    val userFeedback by viewModel.userFeedbackMessage.collectAsStateWithLifecycle()

    var showAskBloomSheet by remember { mutableStateOf(false) }

    // User Feedback Toast
    LaunchedEffect(userFeedback) {
        userFeedback?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearFeedbackMessage()
        }
    }

    if (!hasSeenOnboarding) {
        OnboardingScreen(
            onGetStarted = { viewModel.completeOnboarding() }
        )
    } else if (!isLoggedIn) {
        AuthScreen(
            onLogin = { email, pass -> viewModel.loginWithEmail(email, pass) },
            onRegister = { email, pass -> viewModel.registerWithEmail(email, pass) },
            onGuestLogin = { viewModel.loginAsGuest() }
        )
    } else {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                BloomBottomNavBar(
                    selectedTab = selectedTab,
                    onTabSelected = { viewModel.selectTab(it) }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (selectedTab) {
                    BottomTab.HOME -> {
                        HomeScreen(
                            userProfile = userProfile,
                            gardenState = gardenState,
                            weatherState = weatherState,
                            tasks = tasks,
                            onCompleteTask = { viewModel.completeTask(it) },
                            onWaterPlant = { viewModel.waterPlant() },
                            onOpenAskBloom = { showAskBloomSheet = true }
                        )
                    }
                    BottomTab.TASKS -> {
                        TasksScreen(
                            tasks = tasks,
                            habits = habits,
                            onAddTask = { title, desc, cat, xp, prio -> viewModel.addTask(title, desc, cat, xp, prio) },
                            onCompleteTask = { viewModel.completeTask(it) },
                            onDeleteTask = { viewModel.deleteTask(it) },
                            onAddHabit = { title, freq, xp -> viewModel.addHabit(title, freq, xp) },
                            onToggleHabit = { viewModel.toggleHabit(it) },
                            onDeleteHabit = { viewModel.deleteHabit(it) }
                        )
                    }
                    BottomTab.GARDEN -> {
                        GardenScreen(
                            gardenState = gardenState,
                            onWaterPlant = { viewModel.waterPlant() },
                            onFertilizePlant = { viewModel.fertilizePlant() },
                            onRefillItems = { viewModel.refillCareItems() }
                        )
                    }
                    BottomTab.PROGRESS -> {
                        ProgressScreen(
                            userProfile = userProfile,
                            gardenState = gardenState,
                            totalTasks = tasks.size,
                            completedTasks = tasks.count { it.isCompleted },
                            totalHabits = habits.size
                        )
                    }
                    BottomTab.PROFILE -> {
                        ProfileScreen(
                            userProfile = userProfile,
                            userEmail = userProfile.email.ifBlank { "sprout.student@bloom.app" },
                            onUpdateProfile = { name, avatar -> viewModel.updateProfile(name, avatar) },
                            onSignOut = { viewModel.signOut() }
                        )
                    }
                }
            }

            if (showAskBloomSheet) {
                AskBloomBottomSheet(
                    chatMessages = chatMessages,
                    isAiThinking = isAiThinking,
                    onSendPrompt = { prompt -> viewModel.sendAiPrompt(prompt) },
                    onDismiss = { showAskBloomSheet = false }
                )
            }
        }
    }
}
