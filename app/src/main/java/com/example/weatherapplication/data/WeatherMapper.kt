package com.example.weatherapplication.data

import com.example.weatherapplication.data.model.CitySeed
import com.example.weatherapplication.data.model.CityWeather
import com.example.weatherapplication.data.model.OpenWeatherCurrentResponse
import java.util.Locale

class WeatherMapper {
    fun mapSeedToPlaceholder(seed: CitySeed): CityWeather {
        return CityWeather(
            cityId = seed.cityId,
            name = seed.name,
            country = seed.country,
            latitude = seed.latitude,
            longitude = seed.longitude,
        )
    }

    fun mapResponseToCityWeather(
        response: OpenWeatherCurrentResponse,
        seed: CitySeed,
        isFavorite: Boolean,
        refreshedAtEpochMillis: Long,
    ): CityWeather {
        val condition = response.weather.firstOrNull()
        val normalizedDescription = condition?.description
            ?.replaceFirstChar { character ->
                if (character.isLowerCase()) {
                    character.titlecase(Locale.getDefault())
                } else {
                    character.toString()
                }
            }
            ?: "Weather details unavailable"

        return CityWeather(
            cityId = seed.cityId,
            name = response.name?.takeIf(String::isNotBlank) ?: seed.name,
            country = response.sys?.country ?: seed.country,
            latitude = seed.latitude,
            longitude = seed.longitude,
            temperatureCelsius = response.main?.temp,
            feelsLikeCelsius = response.main?.feelsLike,
            minTemperatureCelsius = response.main?.tempMin,
            maxTemperatureCelsius = response.main?.tempMax,
            humidityPercent = response.main?.humidity,
            pressureHpa = response.main?.pressure,
            windSpeedMetersPerSecond = response.wind?.speed,
            visibilityMeters = response.visibility,
            condition = condition?.main ?: "Unknown",
            description = normalizedDescription,
            iconCode = condition?.icon,
            sunriseEpochSeconds = response.sys?.sunrise,
            sunsetEpochSeconds = response.sys?.sunset,
            lastUpdatedEpochMillis = refreshedAtEpochMillis,
            isFavorite = isFavorite,
        )
    }
}
