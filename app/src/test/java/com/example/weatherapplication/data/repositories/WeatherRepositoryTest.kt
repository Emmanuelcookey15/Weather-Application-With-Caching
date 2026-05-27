package com.example.weatherapplication.data.repositories

import com.example.weatherapplication.data.WeatherMapper
import com.example.weatherapplication.data.db.WeatherDao
import com.example.weatherapplication.data.model.CityWeather
import com.example.weatherapplication.data.model.DefaultCitySeeds
import com.example.weatherapplication.data.model.OpenWeatherCurrentResponse
import com.example.weatherapplication.data.model.Resource
import com.example.weatherapplication.data.model.WeatherConditionDto
import com.example.weatherapplication.data.model.WeatherMainDto
import com.example.weatherapplication.data.model.WeatherSystemDto
import com.example.weatherapplication.data.model.WindDto
import com.example.weatherapplication.data.net.WeatherApi
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherRepositoryTest {
    private val lagosSeed = DefaultCitySeeds.items.first { it.cityId == "lagos-ng" }
    private val mapper = WeatherMapper()

    @Test
    fun refreshAllUpdatesWeatherAndPreservesFavoriteState() = runTest {
        val existingCity = mapper.mapSeedToPlaceholder(lagosSeed).copy(
            isFavorite = true,
            temperatureCelsius = 24.0,
            lastUpdatedEpochMillis = 1_000L,
        )
        val weatherDao = FakeWeatherDao(listOf(existingCity))
        val apiService = FakeOpenWeatherApiService {
            OpenWeatherCurrentResponse(
                weather = listOf(
                    WeatherConditionDto(
                        main = "Clear",
                        description = "clear sky",
                        icon = "01d",
                    ),
                ),
                main = WeatherMainDto(
                    temp = 31.4,
                    feelsLike = 33.1,
                    tempMin = 29.0,
                    tempMax = 32.5,
                    pressure = 1008,
                    humidity = 79,
                ),
                wind = WindDto(speed = 4.7),
                sys = WeatherSystemDto(
                    country = "NG",
                    sunrise = 100L,
                    sunset = 200L,
                ),
                visibility = 8_000,
                name = "Lagos",
            )
        }

        val repository = WeatherRepository(
            weatherDao = weatherDao,
            api = apiService,
            mapper = mapper,
            apiKey = "test-key",
            citySeeds = listOf(lagosSeed),
            ioDispatcher = UnconfinedTestDispatcher(testScheduler),
        )

        val result = repository.fetchCities()
        val storedCity = requireNotNull(weatherDao.getCity(lagosSeed.cityId))

        assertTrue(result is Resource.Success)
        assertEquals(31.4, storedCity.temperatureCelsius ?: error("Temperature missing"), 0.0)
        assertTrue(storedCity.isFavorite)
        assertEquals("Clear", storedCity.condition)
    }

    @Test
    fun refreshAllFallsBackToCachedWeatherWhenApiFails() = runTest {
        val existingCity = mapper.mapSeedToPlaceholder(lagosSeed).copy(
            temperatureCelsius = 27.0,
            lastUpdatedEpochMillis = 10_000L,
        )
        val weatherDao = FakeWeatherDao(listOf(existingCity))
        val apiService = FakeOpenWeatherApiService {
            throw IOException("No internet")
        }

        val repository = WeatherRepository(
            weatherDao = weatherDao,
            api = apiService,
            mapper = mapper,
            apiKey = "test-key",
            citySeeds = listOf(lagosSeed),
            ioDispatcher = UnconfinedTestDispatcher(testScheduler),
        )

        val result = repository.fetchCities()
        val storedCity = requireNotNull(weatherDao.getCity(lagosSeed.cityId))

        assertTrue(result is Resource.Error)
        assertTrue((result as Resource.Error).isCachedData)
        assertEquals(27.0, storedCity.temperatureCelsius ?: error("Temperature missing"), 0.0)
    }

    @Test
    fun refreshAllSignalsMissingApiKeyAndSeedsPlaceholderCities() = runTest {
        val weatherDao = FakeWeatherDao()
        val apiService = FakeOpenWeatherApiService {
            throw AssertionError("API should not be called when the API key is missing.")
        }

        val repository = WeatherRepository(
            weatherDao = weatherDao,
            api = apiService,
            mapper = mapper,
            apiKey = "",
            citySeeds = listOf(lagosSeed),
            ioDispatcher = UnconfinedTestDispatcher(testScheduler),
        )

        val result = repository.fetchCities()

        assertTrue(result is Resource.Error)
        assertTrue((result as Resource.Error).isCachedData)
        assertEquals(1, weatherDao.getCount())
        assertEquals("Lagos", weatherDao.getCity(lagosSeed.cityId)?.name)
    }

    private class FakeOpenWeatherApiService(
        private val responder: suspend () -> OpenWeatherCurrentResponse,
    ) : WeatherApi {
        override suspend fun getCurrentWeather(
            latitude: Double,
            longitude: Double,
            apiKey: String,
            units: String,
            language: String,
        ): OpenWeatherCurrentResponse {
            return responder()
        }
    }

    private class FakeWeatherDao(
        initialCities: List<CityWeather> = emptyList(),
    ) : WeatherDao {
        private val state = MutableStateFlow(initialCities)

        override fun observeCities(): Flow<List<CityWeather>> = state

        override fun observeCity(cityId: String): Flow<CityWeather?> {
            return state.map { cities ->
                cities.firstOrNull { it.cityId == cityId }
            }
        }

        override suspend fun getAllCities(): List<CityWeather> = state.value

        override suspend fun getCity(cityId: String): CityWeather? {
            return state.value.firstOrNull { it.cityId == cityId }
        }

        override suspend fun getFavoriteCity(): CityWeather? {
            return state.value.filter(CityWeather::isFavorite).minByOrNull(CityWeather::name)
        }

        override suspend fun getCount(): Int = state.value.size

        override suspend fun upsertCities(cities: List<CityWeather>) {
            val merged = state.value.associateBy(CityWeather::cityId).toMutableMap()
            cities.forEach { city ->
                merged[city.cityId] = city
            }
            state.value = merged.values.toList()
        }

        override suspend fun upsertCity(city: CityWeather) {
            upsertCities(listOf(city))
        }

        override suspend fun setFavorite(cityId: String, isFavorite: Boolean) {
            state.value = state.value.map { city ->
                if (city.cityId == cityId) {
                    city.copy(isFavorite = isFavorite)
                } else {
                    city
                }
            }
        }
    }
}
