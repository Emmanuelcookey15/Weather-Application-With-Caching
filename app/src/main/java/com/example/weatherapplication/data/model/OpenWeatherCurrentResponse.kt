package com.example.weatherapplication.data.model

import com.google.gson.annotations.SerializedName

data class OpenWeatherCurrentResponse(
    val weather: List<WeatherConditionDto> = emptyList(),
    val main: WeatherMainDto? = null,
    val wind: WindDto? = null,
    val sys: WeatherSystemDto? = null,
    val visibility: Int? = null,
    val name: String? = null,
)

data class WeatherConditionDto(
    val main: String? = null,
    val description: String? = null,
    val icon: String? = null,
)

data class WeatherMainDto(
    val temp: Double? = null,
    @SerializedName("feels_like") val feelsLike: Double? = null,
    @SerializedName("temp_min") val tempMin: Double? = null,
    @SerializedName("temp_max") val tempMax: Double? = null,
    val pressure: Int? = null,
    val humidity: Int? = null,
)

data class WindDto(
    val speed: Double? = null,
)

data class WeatherSystemDto(
    val country: String? = null,
    val sunrise: Long? = null,
    val sunset: Long? = null,
)
