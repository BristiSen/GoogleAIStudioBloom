package com.example.data.model

/**
 * Educational Note on REST APIs & JSON:
 * This model holds parsed JSON data received from an external REST API over HTTP.
 * Modern apps parse JSON responses into strongly-typed Kotlin data objects.
 */
data class WeatherData(
    val cityName: String = "Garden City",
    val temperatureCelsius: Float = 22.5f,
    val condition: String = "Sunny",
    val iconEmoji: String = "☀️",
    val humidityPercent: Int = 60,
    val gardenEffect: String = "Perfect sunlight for garden growth! +5% XP bonus today."
)
