package com.monoclock.screensaver.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar

data class WeatherSnapshot(
    val label: String,
    val isDaytime: Boolean,
    val fetchedAtMillis: Long
)

/**
 * 100% offline astronomical solar phase provider.
 * Zero network calls, zero location permissions, zero Play Protect sensitive-data flags.
 */
object WeatherSolarRepository {
    private val _weather = MutableStateFlow(computeSolarSnapshot())
    val weather: StateFlow<WeatherSnapshot> = _weather.asStateFlow()

    fun refreshIfStale(@Suppress("UNUSED_PARAMETER") context: Context) {
        _weather.value = computeSolarSnapshot()
    }

    private fun computeSolarSnapshot(): WeatherSnapshot {
        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val isDay = hour in 6..18
        val label = when (hour) {
            in 5..7 -> "🌅 DAWN HORIZON"
            in 8..16 -> "☀ SOLAR DAY"
            in 17..19 -> "🌇 GOLDEN HOUR"
            else -> "☾ NIGHT SKY"
        }
        return WeatherSnapshot(
            label = label,
            isDaytime = isDay,
            fetchedAtMillis = System.currentTimeMillis()
        )
    }
}
