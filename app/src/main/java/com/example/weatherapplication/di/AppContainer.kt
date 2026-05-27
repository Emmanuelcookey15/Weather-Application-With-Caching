package com.example.weatherapplication.di

import android.content.Context
import com.example.weatherapplication.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(
    context: Context,
) {
    private val applicationContext = context.applicationContext
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val weatherMapper by lazy {
        AppModule.provideWeatherMapper()
    }

    private val weatherDatabase by lazy {
        AppModule.provideWeatherDatabase(applicationContext)
    }

    private val weatherDao by lazy {
        AppModule.provideWeatherDao(weatherDatabase)
    }

    private val weatherApi by lazy {
        AppModule.provideWeatherApi()
    }

    val weatherRepository by lazy {
        AppModule.provideWeatherRepository(
            api = weatherApi,
            mapper = weatherMapper,
            weatherDao = weatherDao,
            apiKey = BuildConfig.OPEN_WEATHER_API_KEY,
        )
    }

    fun primeLocalCache() {
        applicationScope.launch {
            weatherRepository.seedCitiesIfNeeded()
        }
    }
}
