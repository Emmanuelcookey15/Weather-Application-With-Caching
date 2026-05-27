package com.example.weatherapplication.viewmodel

import com.example.weatherapplication.data.model.CityWeather
import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherListFilterTest {
    @Test
    fun favoritesStayAtTheTopAfterSorting() {
        val cities = listOf(
            sampleCity(cityId = "tokyo", name = "Tokyo", country = "JP"),
            sampleCity(cityId = "lagos", name = "Lagos", country = "NG", isFavorite = true),
            sampleCity(cityId = "nairobi", name = "Nairobi", country = "KE"),
        )

        val result = WeatherListFilter.apply(cities, query = "")

        assertEquals(listOf("lagos", "nairobi", "tokyo"), result.map(CityWeather::cityId))
    }

    @Test
    fun searchMatchesCityAndCountryIgnoringCase() {
        val cities = listOf(
            sampleCity(cityId = "lagos", name = "Lagos", country = "NG"),
            sampleCity(cityId = "new-york", name = "New York", country = "US"),
            sampleCity(cityId = "tokyo", name = "Tokyo", country = "JP"),
        )

        val cityResult = WeatherListFilter.apply(cities, query = "new")
        val countryResult = WeatherListFilter.apply(cities, query = "jp")

        assertEquals(listOf("new-york"), cityResult.map(CityWeather::cityId))
        assertEquals(listOf("tokyo"), countryResult.map(CityWeather::cityId))
    }

    private fun sampleCity(
        cityId: String,
        name: String,
        country: String,
        isFavorite: Boolean = false,
    ) = CityWeather(
        cityId = cityId,
        name = name,
        country = country,
        latitude = 0.0,
        longitude = 0.0,
        isFavorite = isFavorite,
    )
}
