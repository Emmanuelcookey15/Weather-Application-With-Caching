package com.example.weatherapplication.di

import android.content.Context
import com.example.weatherapplication.data.WeatherMapper
import com.example.weatherapplication.data.db.WeatherDatabase
import com.example.weatherapplication.data.db.WeatherDao
import com.example.weatherapplication.data.model.DefaultCitySeeds
import com.example.weatherapplication.data.net.WeatherApi
import com.example.weatherapplication.data.repositories.IWeatherRepository
import com.example.weatherapplication.data.repositories.WeatherRepository

object AppModule {
    fun provideWeatherApi(): WeatherApi = WeatherApi.create()

    fun provideWeatherMapper(): WeatherMapper = WeatherMapper()

    fun provideWeatherDatabase(context: Context): WeatherDatabase = WeatherDatabase.getInstance(context)

    fun provideWeatherDao(database: WeatherDatabase): WeatherDao = database.weatherDao()

    fun provideWeatherRepository(
        api: WeatherApi,
        mapper: WeatherMapper,
        weatherDao: WeatherDao,
        apiKey: String,
    ): IWeatherRepository {
        return WeatherRepository(
            api = api,
            mapper = mapper,
            weatherDao = weatherDao,
            apiKey = apiKey,
            citySeeds = DefaultCitySeeds.items,
        )
    }
}
