package com.example.weatherapplication.viewmodel

import com.example.weatherapplication.data.model.CityWeather
import java.util.Locale

data class MainUiState(
    val cities: List<CityWeather> = emptyList(),
    val searchQuery: String = "",
    val isRefreshing: Boolean = false,
    val statusMessage: String? = null,
    val isUsingCachedData: Boolean = false,
    val hasConfiguredApiKey: Boolean = true,
)

object WeatherListFilter {
    fun apply(
        cities: List<CityWeather>,
        query: String,
    ): List<CityWeather> {
        val normalizedQuery = query.trim().lowercase(Locale.getDefault())
        return cities
            .sortedWith(
                compareByDescending<CityWeather> { it.isFavorite }
                    .thenBy { it.name.lowercase(Locale.getDefault()) },
            )
            .filter { city ->
                normalizedQuery.isBlank() ||
                    city.name.lowercase(Locale.getDefault()).contains(normalizedQuery) ||
                    city.country.lowercase(Locale.getDefault()).contains(normalizedQuery)
            }
    }
}
