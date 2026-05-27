package com.example.weatherapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.weatherapplication.data.model.CityWeather
import com.example.weatherapplication.data.model.Resource
import com.example.weatherapplication.data.repositories.IWeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: IWeatherRepository,
) : ViewModel() {
    private val searchQuery = MutableStateFlow("")
    private val isRefreshing = MutableStateFlow(false)
    private val statusMessage = MutableStateFlow<String?>(null)
    private val isUsingCachedData = MutableStateFlow(false)

    val uiState = combine(
        repository.observeCities(),
        searchQuery,
        isRefreshing,
        statusMessage,
        isUsingCachedData,
    ) { cities, query, refreshing, message, usingCachedData ->
        MainUiState(
            cities = WeatherListFilter.apply(cities, query),
            searchQuery = query,
            isRefreshing = refreshing,
            statusMessage = message,
            isUsingCachedData = usingCachedData,
            hasConfiguredApiKey = repository.hasConfiguredApiKey(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(
            hasConfiguredApiKey = repository.hasConfiguredApiKey(),
        ),
    )

    init {
        viewModelScope.launch {
            repository.seedCitiesIfNeeded()
            refreshWeather()
        }
    }

    fun onSearchQueryChanged(query: String) {
        searchQuery.value = query
    }

    fun onFavoriteChanged(city: CityWeather, isFavorite: Boolean) {
        viewModelScope.launch {
            repository.setFavorite(city.cityId, isFavorite)
        }
    }

    fun refreshWeather() {
        if (isRefreshing.value) return

        viewModelScope.launch {
            isRefreshing.value = true
            when (val result = repository.fetchCities()) {
                is Resource.Success -> {
                    statusMessage.value = result.message
                    isUsingCachedData.value = false
                }
                is Resource.Error -> {
                    statusMessage.value = result.message
                    isUsingCachedData.value = result.isCachedData
                }
                is Resource.Loading -> Unit
            }
            isRefreshing.value = false
        }
    }

    companion object {
        fun factory(repository: IWeatherRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(
                    modelClass: Class<T>,
                    extras: CreationExtras,
                ): T {
                    return MainViewModel(repository) as T
                }
            }
        }
    }
}
