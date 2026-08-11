package com.example.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// Response DTO for Open-Meteo REST API
data class OpenMeteoResponse(
    @Json(name = "current_weather") val currentWeather: CurrentWeatherDto?
)

data class CurrentWeatherDto(
    @Json(name = "temperature") val temperature: Float,
    @Json(name = "weathercode") val weatherCode: Int,
    @Json(name = "windspeed") val windSpeed: Float
)

/**
 * Educational REST API Interface:
 * Retrofit uses interface method declarations with annotations like @GET, @Query
 * to perform asynchronous HTTP network requests and map JSON to Kotlin DTO objects.
 */
interface WeatherApiService {
    @GET("v1/forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") latitude: Double = 37.7749,
        @Query("longitude") longitude: Double = -122.4194,
        @Query("current_weather") currentWeather: Boolean = true
    ): OpenMeteoResponse
}

object WeatherRetrofitClient {
    private const val BASE_URL = "https://api.open-meteo.com/"

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    val apiService: WeatherApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(WeatherApiService::class.java)
    }
}
