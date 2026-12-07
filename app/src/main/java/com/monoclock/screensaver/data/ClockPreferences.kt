package com.monoclock.screensaver.data

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ClockPowerMode(val label: String, val badge: String, val description: String) {
    LIVE_SMOOTH(
        label = "Live Smooth",
        badge = "LIVE",
        description = "Smooth real-time orbital & hand animations while visible (0% when screen off)."
    ),
    ECO_1HZ(
        label = "1s Live Tick",
        badge = "1Hz",
        description = "Updates once every second for crisp ticking seconds with ultra-low CPU."
    ),
    ULTRA_1M(
        label = "Ultra Saver (1m)",
        badge = "ECO 1m",
        description = "Updates strictly once every 60 seconds (~0.0% idle CPU)."
    )
}

data class ClockSettings(
    val activeFaceId: String = "nothing_dot_stacked",
    val use24Hour: Boolean = true,
    val showSeconds: Boolean = true,
    val powerMode: ClockPowerMode = ClockPowerMode.LIVE_SMOOTH,
    val showBattery: Boolean = true,
    val showDate: Boolean = true,
    val burnInShift: Boolean = true,
    val screensaverBrightness: Float = 0.72f,
    val accentColorIndex: Int = 0,
    val faceAccentOverrides: Map<String, Int> = emptyMap(),
    val aodEnabled: Boolean = false,
    val aodAutoOffMinutes: Int = 15,
    val lockScreenTapToShow: Boolean = true,
    val lockScreenPeekSeconds: Int = 10,
    val shakeToMove: Boolean = true,
    val showMusicPill: Boolean = true,
    val showEdgeGlow: Boolean = true,
    val showWeatherPill: Boolean = true,
    val warpChargeRing: Boolean = true,
    val pocketGuard: Boolean = true,
    val spatialParallax: Boolean = true,
    val cityName: String = "",
    val weatherCondition: String = "AUTO",
    val weatherTemp: String = "",
    val customTagline: String = ""
) {
    val ultraBatterySaver: Boolean
        get() = powerMode == ClockPowerMode.ULTRA_1M

    fun accentIndexForFace(faceId: String): Int =
        faceAccentOverrides[faceId] ?: accentColorIndex

    fun resolveAccent(face: ClockFaceSpec): Int {
        val idx = faceAccentOverrides[face.id] ?: accentColorIndex
        return if (idx in 1 until ClockCatalog.accentPalette.size) {
            ClockCatalog.accentPalette[idx].color
        } else {
            face.defaultAccent
        }
    }

    fun effectiveShowSeconds(): Boolean =
        powerMode != ClockPowerMode.ULTRA_1M && showSeconds

    fun effectiveSmoothAnimation(): Boolean =
        powerMode == ClockPowerMode.LIVE_SMOOTH
}

class ClockPreferences private constructor(private val appContext: Context) {

    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<ClockSettings> = _settings.asStateFlow()

    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        _settings.value = readSettings()
    }

    init {
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }

    fun reload() {
        _settings.value = readSettings()
    }

    private fun readSettings(): ClockSettings {
        val modeName = prefs.getString(KEY_POWER_MODE, ClockPowerMode.LIVE_SMOOTH.name)
        val powerMode = ClockPowerMode.entries.firstOrNull { it.name == modeName }
            ?: ClockPowerMode.LIVE_SMOOTH

        return ClockSettings(
            activeFaceId = prefs.getString(KEY_ACTIVE_FACE, "nothing_dot_stacked") ?: "nothing_dot_stacked",
            use24Hour = prefs.getBoolean(KEY_USE_24H, true),
            showSeconds = prefs.getBoolean(KEY_SHOW_SECONDS, true),
            powerMode = powerMode,
            showBattery = prefs.getBoolean(KEY_SHOW_BATTERY, true),
            showDate = prefs.getBoolean(KEY_SHOW_DATE, true),
            burnInShift = prefs.getBoolean(KEY_BURN_IN_SHIFT, true),
            screensaverBrightness = prefs.getFloat(KEY_BRIGHTNESS, 0.72f).coerceIn(0.10f, 1.0f),
            accentColorIndex = prefs.getInt(KEY_ACCENT_INDEX, 0),
            faceAccentOverrides = decodeOverrides(prefs.getString(KEY_FACE_ACCENTS, "") ?: ""),
            aodEnabled = prefs.getBoolean(KEY_AOD_ENABLED, false),
            aodAutoOffMinutes = prefs.getInt(KEY_AOD_AUTO_OFF, 15),
            lockScreenTapToShow = prefs.getBoolean(KEY_LOCK_TAP_SHOW, true),
            lockScreenPeekSeconds = prefs.getInt(KEY_LOCK_PEEK_SECONDS, 10),
            shakeToMove = prefs.getBoolean(KEY_SHAKE_TO_MOVE, true),
            showMusicPill = prefs.getBoolean(KEY_SHOW_MUSIC_PILL, true),
            showEdgeGlow = prefs.getBoolean(KEY_SHOW_EDGE_GLOW, true),
            showWeatherPill = prefs.getBoolean(KEY_SHOW_WEATHER_PILL, true),
            warpChargeRing = prefs.getBoolean(KEY_WARP_CHARGE_RING, true),
            pocketGuard = prefs.getBoolean(KEY_POCKET_GUARD, true),
            spatialParallax = prefs.getBoolean(KEY_SPATIAL_PARALLAX, true),
            cityName = prefs.getString(KEY_CITY_NAME, "") ?: "",
            weatherCondition = prefs.getString(KEY_WEATHER_COND, "AUTO") ?: "AUTO",
            weatherTemp = prefs.getString(KEY_WEATHER_TEMP, "") ?: "",
            customTagline = prefs.getString(KEY_CUSTOM_TAGLINE, "") ?: ""
        )
    }

    fun setActiveFace(faceId: String) {
        prefs.edit().putString(KEY_ACTIVE_FACE, faceId).commit()
        _settings.value = readSettings()
        notifyServices()
    }

    fun update(transform: (ClockSettings) -> ClockSettings) {
        val next = transform(_settings.value)
        prefs.edit()
            .putString(KEY_ACTIVE_FACE, next.activeFaceId)
            .putBoolean(KEY_USE_24H, next.use24Hour)
            .putBoolean(KEY_SHOW_SECONDS, next.showSeconds)
            .putString(KEY_POWER_MODE, next.powerMode.name)
            .putBoolean(KEY_SHOW_BATTERY, next.showBattery)
            .putBoolean(KEY_SHOW_DATE, next.showDate)
            .putBoolean(KEY_BURN_IN_SHIFT, next.burnInShift)
            .putFloat(KEY_BRIGHTNESS, next.screensaverBrightness)
            .putInt(KEY_ACCENT_INDEX, next.accentColorIndex)
            .putString(KEY_FACE_ACCENTS, encodeOverrides(next.faceAccentOverrides))
            .putBoolean(KEY_AOD_ENABLED, next.aodEnabled)
            .putInt(KEY_AOD_AUTO_OFF, next.aodAutoOffMinutes)
            .putBoolean(KEY_LOCK_TAP_SHOW, next.lockScreenTapToShow)
            .putInt(KEY_LOCK_PEEK_SECONDS, next.lockScreenPeekSeconds)
            .putBoolean(KEY_SHAKE_TO_MOVE, next.shakeToMove)
            .putBoolean(KEY_SHOW_MUSIC_PILL, next.showMusicPill)
            .putBoolean(KEY_SHOW_EDGE_GLOW, next.showEdgeGlow)
            .putBoolean(KEY_SHOW_WEATHER_PILL, next.showWeatherPill)
            .putBoolean(KEY_WARP_CHARGE_RING, next.warpChargeRing)
            .putBoolean(KEY_POCKET_GUARD, next.pocketGuard)
            .putBoolean(KEY_SPATIAL_PARALLAX, next.spatialParallax)
            .putString(KEY_CITY_NAME, next.cityName)
            .putString(KEY_WEATHER_COND, next.weatherCondition)
            .putString(KEY_WEATHER_TEMP, next.weatherTemp)
            .putString(KEY_CUSTOM_TAGLINE, next.customTagline)
            .commit()
        _settings.value = next
        notifyServices()
    }

    private fun notifyServices() {
        val intent = Intent(ACTION_CLOCK_SETTINGS_CHANGED).apply {
            setPackage(appContext.packageName)
        }
        appContext.sendBroadcast(intent)
    }

    private fun decodeOverrides(raw: String): Map<String, Int> {
        if (raw.isBlank()) return emptyMap()
        val out = LinkedHashMap<String, Int>()
        raw.split(';').forEach { entry ->
            val parts = entry.split('=')
            if (parts.size == 2) {
                val idx = parts[1].toIntOrNull()
                if (idx != null && parts[0].isNotBlank()) {
                    out[parts[0]] = idx
                }
            }
        }
        return out
    }

    private fun encodeOverrides(map: Map<String, Int>): String {
        if (map.isEmpty()) return ""
        return map.entries.joinToString(";") { "${it.key}=${it.value}" }
    }

    companion object {
        const val ACTION_CLOCK_SETTINGS_CHANGED = "com.monoclock.screensaver.ACTION_CLOCK_SETTINGS_CHANGED"

        private const val PREFS_NAME = "monoclock_prefs"
        private const val KEY_ACTIVE_FACE = "active_face_id"
        private const val KEY_USE_24H = "use_24h"
        private const val KEY_SHOW_SECONDS = "show_seconds"
        private const val KEY_POWER_MODE = "power_mode"
        private const val KEY_SHOW_BATTERY = "show_battery"
        private const val KEY_SHOW_DATE = "show_date"
        private const val KEY_BURN_IN_SHIFT = "burn_in_shift"
        private const val KEY_BRIGHTNESS = "screensaver_brightness"
        private const val KEY_ACCENT_INDEX = "accent_index"
        private const val KEY_FACE_ACCENTS = "face_accent_overrides"
        private const val KEY_AOD_ENABLED = "aod_enabled"
        private const val KEY_AOD_AUTO_OFF = "aod_auto_off_minutes"
        private const val KEY_LOCK_TAP_SHOW = "lock_screen_tap_to_show"
        private const val KEY_LOCK_PEEK_SECONDS = "lock_screen_peek_seconds"
        private const val KEY_SHAKE_TO_MOVE = "shake_to_move"
        private const val KEY_SHOW_MUSIC_PILL = "show_music_pill"
        private const val KEY_SHOW_EDGE_GLOW = "show_edge_glow"
        private const val KEY_SHOW_WEATHER_PILL = "show_weather_pill"
        private const val KEY_WARP_CHARGE_RING = "warp_charge_ring"
        private const val KEY_POCKET_GUARD = "pocket_guard"
        private const val KEY_SPATIAL_PARALLAX = "spatial_parallax"
        private const val KEY_CITY_NAME = "city_name"
        private const val KEY_WEATHER_COND = "weather_condition"
        private const val KEY_WEATHER_TEMP = "weather_temp"
        private const val KEY_CUSTOM_TAGLINE = "custom_tagline"

        @Volatile
        private var instance: ClockPreferences? = null

        fun getInstance(context: Context): ClockPreferences {
            return instance ?: synchronized(this) {
                instance ?: ClockPreferences(context.applicationContext).also { instance = it }
            }
        }
    }
}
