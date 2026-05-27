package com.example.weatherapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.weatherapplication.data.model.Resource
import com.example.weatherapplication.data.repositories.IWeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DetailsViewModel(
    private val repository: IWeatherRepository,
    private val cityId: String,
) : ViewModel() {
    private val isRefreshing = MutableStateFlow(false)
    private val statusMessage = MutableStateFlow<String?>(null)
    private val isUsingCachedData = MutableStateFlow(false)

    val uiState = combine(
        repository.observeCity(cityId),
        isRefreshing,
        statusMessage,
        isUsingCachedData,
    ) { city, refreshing, message, usingCachedData ->
        DetailsUiState(
            city = city,
            isRefreshing = refreshing,
            statusMessage = message,
            isUsingCachedData = usingCachedData,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DetailsUiState(),
    )

    init {
        viewModelScope.launch {
            repository.seedCitiesIfNeeded()
            refreshWeather()
        }
    }

    fun refreshWeather() {
        if (isRefreshing.value) return

        viewModelScope.launch {
            isRefreshing.value = true
            when (val result = repository.fetchCity(cityId)) {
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
        fun factory(
            repository: IWeatherRepository,
            cityId: String,
        ): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(
                    modelClass: Class<T>,
                    extras: CreationExtras,
                ): T {
                    return DetailsViewModel(repository, cityId) as T
                }
            }
        }
    }
}
