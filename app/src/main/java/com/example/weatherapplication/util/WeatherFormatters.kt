package com.example.weatherapplication.util

import com.example.weatherapplication.data.model.CityWeather
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private val timeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
private val updatedFormatter = DateTimeFormatter.ofPattern("EEE, h:mm a", Locale.getDefault())

fun Double?.formatTemperature(): String = this?.roundToInt()?.let { "$it°C" } ?: "--"

fun Double?.formatWindSpeed(): String = this?.let {
    String.format(Locale.getDefault(), "%.1f m/s", it)
} ?: "--"

fun Int?.formatHumidity(): String = this?.let { "$it%" } ?: "--"

fun Int?.formatPressure(): String = this?.let { "$it hPa" } ?: "--"

fun Int?.formatVisibility(): String = this?.let {
    String.format(Locale.getDefault(), "%.1f km", it / 1000.0)
} ?: "--"

fun Long?.formatClockTime(zoneId: ZoneId = ZoneId.systemDefault()): String {
    return if (this == null) {
        "--"
    } else {
        Instant.ofEpochSecond(this).atZone(zoneId).format(timeFormatter)
    }
}

fun Long.formatLastUpdated(zoneId: ZoneId = ZoneId.systemDefault()): String {
    return if (this <= 0L) {
        "Waiting for first sync"
    } else {
        Instant.ofEpochMilli(this).atZone(zoneId).format(updatedFormatter)
    }
}

fun CityWeather.formatTemperatureRange(): String {
    return if (minTemperatureCelsius != null && maxTemperatureCelsius != null) {
        "${minTemperatureCelsius.roundToInt()}° / ${maxTemperatureCelsius.roundToInt()}°"
    } else {
        "No range yet"
    }
}

fun String?.toWeatherEmoji(): String {
    return when {
        this == null -> "⛅"
        this.startsWith("01") -> "☀️"
        this.startsWith("02") -> "🌤️"
        this.startsWith("03") || this.startsWith("04") -> "☁️"
        this.startsWith("09") || this.startsWith("10") -> "🌧️"
        this.startsWith("11") -> "⛈️"
        this.startsWith("13") -> "❄️"
        this.startsWith("50") -> "🌫️"
        else -> "⛅"
    }
}
