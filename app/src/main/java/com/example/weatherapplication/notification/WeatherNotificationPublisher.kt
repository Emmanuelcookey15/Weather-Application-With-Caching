package com.example.weatherapplication.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.weatherapplication.R
import com.example.weatherapplication.data.model.CityWeather
import com.example.weatherapplication.view.activities.MainActivity
import kotlin.math.roundToInt

object WeatherNotificationPublisher {
    private const val CHANNEL_ID = "favorite-city-weather"
    private const val CHANNEL_NAME = "Favorite City Weather"
    private const val CHANNEL_DESCRIPTION = "Hourly weather updates for your top favorite city."
    private const val NOTIFICATION_ID = 1001

    fun showFavoriteCityWeather(context: Context, cityWeather: CityWeather) {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        createChannelIfNeeded(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_CITY_ID, cityWeather.cityId)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            cityWeather.cityId.hashCode(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val temperature = cityWeather.temperatureCelsius?.roundToInt()?.let { "$it°C" }
            ?: "No temperature yet"
        val freshnessSuffix = if (
            cityWeather.lastUpdatedEpochMillis > 0L &&
            System.currentTimeMillis() - cityWeather.lastUpdatedEpochMillis > 60 * 60 * 1000L
        ) {
            " (cached)"
        } else {
            ""
        }
        val contentText = "$temperature • ${cityWeather.description}$freshnessSuffix"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentTitle("${cityWeather.name}: ${cityWeather.condition}")
            .setContentText(contentText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(contentText))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setColor(ContextCompat.getColor(context, R.color.seed))
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }

    private fun createChannelIfNeeded(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (notificationManager.getNotificationChannel(CHANNEL_ID) != null) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = CHANNEL_DESCRIPTION
        }

        notificationManager.createNotificationChannel(channel)
    }
}
