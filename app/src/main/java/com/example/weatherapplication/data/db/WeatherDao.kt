package com.example.weatherapplication.data.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.weatherapplication.data.model.CityWeather
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherDao {
    @Query("SELECT * FROM city_weather ORDER BY name ASC")
    fun observeCities(): Flow<List<CityWeather>>

    @Query("SELECT * FROM city_weather WHERE cityId = :cityId LIMIT 1")
    fun observeCity(cityId: String): Flow<CityWeather?>

    @Query("SELECT * FROM city_weather ORDER BY name ASC")
    suspend fun getAllCities(): List<CityWeather>

    @Query("SELECT * FROM city_weather WHERE cityId = :cityId LIMIT 1")
    suspend fun getCity(cityId: String): CityWeather?

    @Query("SELECT * FROM city_weather WHERE isFavorite = 1 ORDER BY name ASC LIMIT 1")
    suspend fun getFavoriteCity(): CityWeather?

    @Query("SELECT COUNT(*) FROM city_weather")
    suspend fun getCount(): Int

    @Upsert
    suspend fun upsertCities(cities: List<CityWeather>)

    @Upsert
    suspend fun upsertCity(city: CityWeather)

    @Query("UPDATE city_weather SET isFavorite = :isFavorite WHERE cityId = :cityId")
    suspend fun setFavorite(cityId: String, isFavorite: Boolean)
}
