package com.monoclock.screensaver.service

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class NowPlayingState(
    val title: String,
    val artist: String,
    val isPlaying: Boolean
)

/**
 * Lightweight in-app alert pulse state for Edge-Glow (no NotificationListenerService
 * permission required, keeping the app 100% free of sensitive-data flags).
 */
object MediaStateRepository {
    private val _nowPlaying = MutableStateFlow<NowPlayingState?>(null)
    val nowPlaying: StateFlow<NowPlayingState?> = _nowPlaying.asStateFlow()

    private val _alertPulseUntilMillis = MutableStateFlow(0L)
    val alertPulseUntilMillis: StateFlow<Long> = _alertPulseUntilMillis.asStateFlow()

    fun triggerAlertPulse(durationMs: Long = 10_000L) {
        _alertPulseUntilMillis.value = System.currentTimeMillis() + durationMs
    }

    fun togglePlayPause(): Boolean = false
}
