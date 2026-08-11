package com.example.data.model

import java.util.UUID

data class Habit(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val frequency: String = "Daily", // Daily, Weekly
    val streakDays: Int = 0,
    val isCompletedToday: Boolean = false,
    val xpReward: Int = 15,
    val reminderTime: String = "08:00 AM",
    val isReminderEnabled: Boolean = true,
    val lastCompletedTimestamp: Long = 0L
)
