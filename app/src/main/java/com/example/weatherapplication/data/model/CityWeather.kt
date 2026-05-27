package com.example.weatherapplication.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "city_weather")
data class CityWeather(
    @PrimaryKey
    val cityId: String,
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val temperatureCelsius: Double? = null,
    val feelsLikeCelsius: Double? = null,
    val minTemperatureCelsius: Double? = null,
    val maxTemperatureCelsius: Double? = null,
    val humidityPercent: Int? = null,
    val pressureHpa: Int? = null,
    val windSpeedMetersPerSecond: Double? = null,
    val visibilityMeters: Int? = null,
    val condition: String = "Awaiting update",
    val description: String = "Connect to the internet to load weather.",
    val iconCode: String? = null,
    val sunriseEpochSeconds: Long? = null,
    val sunsetEpochSeconds: Long? = null,
    val lastUpdatedEpochMillis: Long = 0L,
    val isFavorite: Boolean = false,
)

val CityWeather.hasFreshData: Boolean
    get() = temperatureCelsius != null && lastUpdatedEpochMillis > 0L
