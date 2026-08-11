package com.example.data.model

data class UserProfile(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "Sprout Gardener",
    val photoUrl: String? = null,
    val avatarPreset: String = "🌸", // Preset emoji avatar or image URL
    val totalXp: Int = 50,
    val tasksCompleted: Int = 2,
    val habitsMaintained: Int = 1,
    val currentStreak: Int = 3,
    val memberSince: String = "August 2026"
)
