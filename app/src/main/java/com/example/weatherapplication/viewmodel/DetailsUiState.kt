package com.example.weatherapplication.viewmodel

import com.example.weatherapplication.data.model.CityWeather

data class DetailsUiState(
    val city: CityWeather? = null,
    val isRefreshing: Boolean = false,
    val statusMessage: String? = null,
    val isUsingCachedData: Boolean = false,
)
