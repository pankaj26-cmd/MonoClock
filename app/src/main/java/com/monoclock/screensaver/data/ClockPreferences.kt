package com.monoclock.screensaver.data

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ClockSettings(
    val activeFaceId: String = "nothing_dot_stacked",
    val use24Hour: Boolean = true,
    val showSeconds: Boolean = false,
    val ultraBatterySaver: Boolean = true,
    val showBattery: Boolean = true,
    val showDate: Boolean = true,
    val burnInShift: Boolean = true,
    val screensaverBrightness: Float = 0.65f,
    val accentColorIndex: Int = 0,
    val aodEnabled: Boolean = false,
    val aodAutoOffMinutes: Int = 15,
    val lockScreenTapToShow: Boolean = true,
    val shakeToMove: Boolean = true,
    val showMusicPill: Boolean = true,
    val showEdgeGlow: Boolean = true,
    val showWeatherPill: Boolean = true,
    val warpChargeRing: Boolean = true,
    val pocketGuard: Boolean = true,
    val spatialParallax: Boolean = true
) {
    fun resolveAccent(face: ClockFaceSpec): Int {
        return if (accentColorIndex in 1 until ClockCatalog.accentPalette.size) {
            ClockCatalog.accentPalette[accentColorIndex].color
        } else {
            face.defaultAccent
        }
    }

    /**
     * When Ultra Battery Saver is ON, we refresh strictly once every 60 seconds
     * (0% CPU between minute boundaries), ignoring per-second animations.
     */
    fun effectiveShowSeconds(): Boolean = showSeconds && !ultraBatterySaver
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
        return ClockSettings(
            activeFaceId = prefs.getString(KEY_ACTIVE_FACE, "nothing_dot_stacked") ?: "nothing_dot_stacked",
            use24Hour = prefs.getBoolean(KEY_USE_24H, true),
            showSeconds = prefs.getBoolean(KEY_SHOW_SECONDS, false),
            ultraBatterySaver = prefs.getBoolean(KEY_ULTRA_BATTERY, true),
            showBattery = prefs.getBoolean(KEY_SHOW_BATTERY, true),
            showDate = prefs.getBoolean(KEY_SHOW_DATE, true),
            burnInShift = prefs.getBoolean(KEY_BURN_IN_SHIFT, true),
            screensaverBrightness = prefs.getFloat(KEY_BRIGHTNESS, 0.65f).coerceIn(0.10f, 1.0f),
            accentColorIndex = prefs.getInt(KEY_ACCENT_INDEX, 0),
            aodEnabled = prefs.getBoolean(KEY_AOD_ENABLED, false),
            aodAutoOffMinutes = prefs.getInt(KEY_AOD_AUTO_OFF, 15),
            lockScreenTapToShow = prefs.getBoolean(KEY_LOCK_TAP_SHOW, true),
            shakeToMove = prefs.getBoolean(KEY_SHAKE_TO_MOVE, true),
            showMusicPill = prefs.getBoolean(KEY_SHOW_MUSIC_PILL, true),
            showEdgeGlow = prefs.getBoolean(KEY_SHOW_EDGE_GLOW, true),
            showWeatherPill = prefs.getBoolean(KEY_SHOW_WEATHER_PILL, true),
            warpChargeRing = prefs.getBoolean(KEY_WARP_CHARGE_RING, true),
            pocketGuard = prefs.getBoolean(KEY_POCKET_GUARD, true),
            spatialParallax = prefs.getBoolean(KEY_SPATIAL_PARALLAX, true)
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
            .putBoolean(KEY_ULTRA_BATTERY, next.ultraBatterySaver)
            .putBoolean(KEY_SHOW_BATTERY, next.showBattery)
            .putBoolean(KEY_SHOW_DATE, next.showDate)
            .putBoolean(KEY_BURN_IN_SHIFT, next.burnInShift)
            .putFloat(KEY_BRIGHTNESS, next.screensaverBrightness)
            .putInt(KEY_ACCENT_INDEX, next.accentColorIndex)
            .putBoolean(KEY_AOD_ENABLED, next.aodEnabled)
            .putInt(KEY_AOD_AUTO_OFF, next.aodAutoOffMinutes)
            .putBoolean(KEY_LOCK_TAP_SHOW, next.lockScreenTapToShow)
            .putBoolean(KEY_SHAKE_TO_MOVE, next.shakeToMove)
            .putBoolean(KEY_SHOW_MUSIC_PILL, next.showMusicPill)
            .putBoolean(KEY_SHOW_EDGE_GLOW, next.showEdgeGlow)
            .putBoolean(KEY_SHOW_WEATHER_PILL, next.showWeatherPill)
            .putBoolean(KEY_WARP_CHARGE_RING, next.warpChargeRing)
            .putBoolean(KEY_POCKET_GUARD, next.pocketGuard)
            .putBoolean(KEY_SPATIAL_PARALLAX, next.spatialParallax)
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

    companion object {
        const val ACTION_CLOCK_SETTINGS_CHANGED = "com.monoclock.screensaver.ACTION_CLOCK_SETTINGS_CHANGED"

        private const val PREFS_NAME = "monoclock_prefs"
        private const val KEY_ACTIVE_FACE = "active_face_id"
        private const val KEY_USE_24H = "use_24h"
        private const val KEY_SHOW_SECONDS = "show_seconds"
        private const val KEY_ULTRA_BATTERY = "ultra_battery_saver"
        private const val KEY_SHOW_BATTERY = "show_battery"
        private const val KEY_SHOW_DATE = "show_date"
        private const val KEY_BURN_IN_SHIFT = "burn_in_shift"
        private const val KEY_BRIGHTNESS = "screensaver_brightness"
        private const val KEY_ACCENT_INDEX = "accent_index"
        private const val KEY_AOD_ENABLED = "aod_enabled"
        private const val KEY_AOD_AUTO_OFF = "aod_auto_off_minutes"
        private const val KEY_LOCK_TAP_SHOW = "lock_screen_tap_to_show"
        private const val KEY_SHAKE_TO_MOVE = "shake_to_move"
        private const val KEY_SHOW_MUSIC_PILL = "show_music_pill"
        private const val KEY_SHOW_EDGE_GLOW = "show_edge_glow"
        private const val KEY_SHOW_WEATHER_PILL = "show_weather_pill"
        private const val KEY_WARP_CHARGE_RING = "warp_charge_ring"
        private const val KEY_POCKET_GUARD = "pocket_guard"
        private const val KEY_SPATIAL_PARALLAX = "spatial_parallax"

        @Volatile
        private var instance: ClockPreferences? = null

        fun getInstance(context: Context): ClockPreferences {
            return instance ?: synchronized(this) {
                instance ?: ClockPreferences(context.applicationContext).also { instance = it }
            }
        }
    }
}
