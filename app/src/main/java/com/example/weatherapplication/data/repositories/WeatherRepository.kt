package com.example.weatherapplication.data.repositories

import com.example.weatherapplication.data.WeatherMapper
import com.example.weatherapplication.data.db.WeatherDao
import com.example.weatherapplication.data.model.CitySeed
import com.example.weatherapplication.data.model.CityWeather
import com.example.weatherapplication.data.model.Resource
import com.example.weatherapplication.data.model.hasFreshData
import com.example.weatherapplication.data.net.WeatherApi
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class WeatherRepository(
    private val api: WeatherApi,
    private val mapper: WeatherMapper,
    private val weatherDao: WeatherDao,
    private val apiKey: String,
    private val citySeeds: List<CitySeed>,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : IWeatherRepository {
    private val seedMutex = Mutex()

    override fun observeCities(): Flow<List<CityWeather>> = weatherDao.observeCities()

    override fun observeCity(cityId: String): Flow<CityWeather?> = weatherDao.observeCity(cityId)

    override fun hasConfiguredApiKey(): Boolean = apiKey.isNotBlank()

    override suspend fun seedCitiesIfNeeded() = withContext(ioDispatcher) {
        seedMutex.withLock {
            if (weatherDao.getCount() == 0) {
                weatherDao.upsertCities(citySeeds.map(mapper::mapSeedToPlaceholder))
            }
        }
    }

    override suspend fun setFavorite(cityId: String, isFavorite: Boolean) = withContext(ioDispatcher) {
        weatherDao.setFavorite(cityId, isFavorite)
    }

    override suspend fun fetchCities(): Resource<List<CityWeather>> = fetchSeeds(citySeeds)

    override suspend fun fetchCity(cityId: String): Resource<CityWeather> {
        val seed = citySeeds.firstOrNull { it.cityId == cityId }
            ?: return Resource.Error("This city is no longer available.")

        return when (val result = fetchSeeds(listOf(seed))) {
            is Resource.Success -> {
                val city = weatherDao.getCity(cityId) ?: mapper.mapSeedToPlaceholder(seed)
                Resource.Success(data = city, message = result.message)
            }

            is Resource.Error -> {
                Resource.Error(
                    message = result.message,
                    data = weatherDao.getCity(cityId) ?: result.data?.firstOrNull(),
                    isCachedData = result.isCachedData,
                )
            }

            is Resource.Loading -> Resource.Loading(weatherDao.getCity(cityId))
        }
    }

    override suspend fun getFavoriteCityForNotification(): CityWeather? = withContext(ioDispatcher) {
        seedCitiesIfNeeded()
        val favoriteCity = weatherDao.getFavoriteCity() ?: return@withContext null
        if (!hasConfiguredApiKey()) {
            return@withContext favoriteCity
        }

        val seed = citySeeds.firstOrNull { it.cityId == favoriteCity.cityId }
            ?: return@withContext favoriteCity

        try {
            val refreshed = fetchWeather(seed, isFavorite = true)
            weatherDao.upsertCity(refreshed)
            refreshed
        } catch (error: Exception) {
            if (error is CancellationException) {
                throw error
            }
            weatherDao.getCity(favoriteCity.cityId) ?: favoriteCity
        }
    }

    private suspend fun fetchSeeds(seeds: List<CitySeed>): Resource<List<CityWeather>> = withContext(ioDispatcher) {
        seedCitiesIfNeeded()
        val currentCities = weatherDao.getAllCities()

        if (!hasConfiguredApiKey()) {
            return@withContext Resource.Error(
                message = "Add OPEN_WEATHER_API_KEY to local.properties or your shell environment.",
                data = currentCities,
                isCachedData = true,
            )
        }

        val existingCities = currentCities.associateBy(CityWeather::cityId)
        val refreshedCities = mutableListOf<CityWeather>()
        var hadFailures = false

        coroutineScope {
            seeds.map { seed ->
                async {
                    runCatching {
                        fetchWeather(
                            seed = seed,
                            isFavorite = existingCities[seed.cityId]?.isFavorite == true,
                        )
                    }
                }
            }.forEach { deferred ->
                val result = deferred.await()
                result.onSuccess(refreshedCities::add)
                    .onFailure { error ->
                        if (error is CancellationException) {
                            throw error
                        }
                        hadFailures = true
                    }
            }
        }

        if (refreshedCities.isNotEmpty()) {
            weatherDao.upsertCities(refreshedCities)
            val storedCities = weatherDao.getAllCities()
            return@withContext if (hadFailures) {
                Resource.Error(
                    message = "Some cities could not be refreshed. Showing the latest data available.",
                    data = storedCities,
                    isCachedData = true,
                )
            } else {
                Resource.Success(data = storedCities)
            }
        }

        val hasCachedWeather = existingCities.values.any { it.hasFreshData }
        if (hasCachedWeather) {
            Resource.Error(
                message = "Showing cached weather. Check your internet connection and refresh again.",
                data = currentCities,
                isCachedData = true,
            )
        } else {
            Resource.Error(
                message = "Weather data could not be loaded. Connect to the internet and try again.",
            )
        }
    }

    private suspend fun fetchWeather(
        seed: CitySeed,
        isFavorite: Boolean,
    ): CityWeather {
        val response = api.getCurrentWeather(
            latitude = seed.latitude,
            longitude = seed.longitude,
            apiKey = apiKey,
            units = "metric",
            language = Locale.getDefault().language,
        )
        return mapper.mapResponseToCityWeather(
            response = response,
            seed = seed,
            isFavorite = isFavorite,
            refreshedAtEpochMillis = System.currentTimeMillis(),
        )
    }
}
