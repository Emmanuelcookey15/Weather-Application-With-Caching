package com.example.weatherapplication.data.repositories

import com.example.weatherapplication.data.model.CityWeather
import com.example.weatherapplication.data.model.Resource
import kotlinx.coroutines.flow.Flow

interface IWeatherRepository {
    fun observeCities(): Flow<List<CityWeather>>

    fun observeCity(cityId: String): Flow<CityWeather?>

    suspend fun seedCitiesIfNeeded()

    suspend fun setFavorite(cityId: String, isFavorite: Boolean)

    suspend fun fetchCities(): Resource<List<CityWeather>>

    suspend fun fetchCity(cityId: String): Resource<CityWeather>

    suspend fun getFavoriteCityForNotification(): CityWeather?

    fun hasConfiguredApiKey(): Boolean
}
