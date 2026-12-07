package com.monoclock.screensaver.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Calendar
import kotlin.math.roundToInt

data class WeatherSnapshot(
    val label: String,
    val isDaytime: Boolean,
    val fetchedAtMillis: Long
)

/**
 * Ultra-lightweight weather + solar horizon telemetry.
 * - Zero background timers or GPS polling.
 * - Refreshes at most once every 30 minutes only when a visible clock requests it.
 * - Gracefully falls back to solar daytime/nighttime calculation if offline or location not granted.
 */
object WeatherSolarRepository {
    private const val CACHE_TTL_MS = 30 * 60_000L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _weather = MutableStateFlow(fallbackSolarLabel())
    val weather: StateFlow<WeatherSnapshot> = _weather.asStateFlow()

    @Volatile
    private var fetchInProgress = false

    fun refreshIfStale(context: Context) {
        val now = System.currentTimeMillis()
        val current = _weather.value
        if (fetchInProgress || (now - current.fetchedAtMillis < CACHE_TTL_MS && current.fetchedAtMillis > 0L)) {
            return
        }

        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasCoarse) {
            _weather.value = fallbackSolarLabel()
            return
        }

        fetchInProgress = true
        scope.launch {
            try {
                val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                @Suppress("MissingPermission")
                val loc = lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                    ?: lm?.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)

                if (loc == null) {
                    _weather.value = fallbackSolarLabel()
                    return@launch
                }

                val url = URL(
                    "https://api.open-meteo.com/v1/forecast?latitude=${loc.latitude}&longitude=${loc.longitude}&current=temperature_2m,weather_code,is_day"
                )
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 4500
                    readTimeout = 4500
                    requestMethod = "GET"
                }
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                conn.disconnect()

                val cur = JSONObject(body).getJSONObject("current")
                val tempC = cur.getDouble("temperature_2m").roundToInt()
                val code = cur.getInt("weather_code")
                val isDay = cur.optInt("is_day", 1) == 1
                val cond = wmoLabel(code)
                val icon = if (isDay) "☀" else "☾"
                _weather.value = WeatherSnapshot(
                    label = "$icon ${tempC}°C  $cond",
                    isDaytime = isDay,
                    fetchedAtMillis = System.currentTimeMillis()
                )
            } catch (_: Throwable) {
                if (_weather.value.fetchedAtMillis == 0L) {
                    _weather.value = fallbackSolarLabel()
                }
            } finally {
                fetchInProgress = false
            }
        }
    }

    private fun fallbackSolarLabel(): WeatherSnapshot {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val isDay = hour in 6..18
        return WeatherSnapshot(
            label = if (isDay) "☀ SOLAR DAY" else "☾ NIGHT SKY",
            isDaytime = isDay,
            fetchedAtMillis = 0L
        )
    }

    private fun wmoLabel(code: Int): String = when (code) {
        0 -> "CLEAR"
        1, 2 -> "FAIR"
        3 -> "CLOUDY"
        45, 48 -> "MIST"
        51, 53, 55, 61, 63, 65, 80, 81, 82 -> "RAIN"
        71, 73, 75, 85, 86 -> "SNOW"
        95, 96, 99 -> "STORM"
        else -> "CLEAR"
    }
}
