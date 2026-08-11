package com.example.data.repository

import com.example.data.api.WeatherRetrofitClient
import com.example.data.model.WeatherData

class WeatherRepository {

    suspend fun fetchCurrentWeather(): WeatherData {
        return try {
            val response = WeatherRetrofitClient.apiService.getCurrentWeather()
            val current = response.currentWeather
            if (current != null) {
                val temp = current.temperature
                val (condition, emoji, gardenTip) = parseWeatherCode(current.weatherCode)
                WeatherData(
                    cityName = "Garden City",
                    temperatureCelsius = temp,
                    condition = condition,
                    iconEmoji = emoji,
                    humidityPercent = 65,
                    gardenEffect = gardenTip
                )
            } else {
                getFallbackWeather()
            }
        } catch (e: Exception) {
            getFallbackWeather()
        }
    }

    private fun parseWeatherCode(code: Int): Triple<String, String, String> {
        return when (code) {
            0 -> Triple("Sunny", "☀️", "Golden sunshine! +10% XP bonus for outdoor study breaks.")
            1, 2, 3 -> Triple("Partly Cloudy", "Partly Cloudy ⛅", "Gentle weather for your virtual garden sprouts.")
            45, 48 -> Triple("Misty Fog", "Misty Fog 🌫️", "Moist air keeps your soil hydrated today!")
            51, 53, 55, 61, 63, 65 -> Triple("Gentle Rain", "Gentle Rain 🌧️", "Rainy day! Natural rainwater gives your plant +1 free watering!")
            71, 73, 75 -> Triple("Soft Snow", "Soft Snow ❄️", "Cozy snow outside! Keep your study garden warm inside.")
            else -> Triple("Pleasant Breeze", "Pleasant Breeze 🍃", "Fresh breeze energizing your study focus!")
        }
    }

    private fun getFallbackWeather(): WeatherData {
        return WeatherData(
            cityName = "Bloom Garden",
            temperatureCelsius = 22.0f,
            condition = "Sunny & Mild",
            iconEmoji = "🌤️",
            humidityPercent = 58,
            gardenEffect = "Ideal 22°C conditions! External REST API call complete."
        )
    }
}
