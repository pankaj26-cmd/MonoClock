package com.monoclock.screensaver.service

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class NowPlayingState(
    val title: String,
    val artist: String,
    val isPlaying: Boolean
)

/**
 * Purely event-driven Media & Alert state bus (0% polling).
 */
object MediaStateRepository {
    private val _nowPlaying = MutableStateFlow<NowPlayingState?>(null)
    val nowPlaying: StateFlow<NowPlayingState?> = _nowPlaying.asStateFlow()

    private val _alertPulseUntilMillis = MutableStateFlow(0L)
    val alertPulseUntilMillis: StateFlow<Long> = _alertPulseUntilMillis.asStateFlow()

    @Volatile
    private var activeController: MediaController? = null

    fun updateMedia(controller: MediaController?, state: NowPlayingState?) {
        activeController = controller
        _nowPlaying.value = state
    }

    fun triggerAlertPulse(durationMs: Long = 10_000L) {
        _alertPulseUntilMillis.value = System.currentTimeMillis() + durationMs
    }

    fun togglePlayPause(): Boolean {
        val controller = activeController ?: return false
        val playing = controller.playbackState?.state == PlaybackState.STATE_PLAYING
        return try {
            if (playing) {
                controller.transportControls.pause()
            } else {
                controller.transportControls.play()
            }
            true
        } catch (_: Throwable) {
            false
        }
    }

    fun isNotificationAccessGranted(context: Context): Boolean {
        return try {
            val enabled = android.provider.Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            ) ?: return false
            enabled.contains(context.packageName)
        } catch (_: Throwable) {
            false
        }
    }
}

/**
 * Zero-polling Notification & MediaSession listener.
 * Updates Now-Playing metadata & triggers 10-second Edge-Glow alert bursts on new notifications.
 */
class MonoMediaListenerService : NotificationListenerService() {

    private var sessionManager: MediaSessionManager? = null
    private var currentController: MediaController? = null

    private val sessionsChangedListener =
        MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
            bindBestController(controllers)
        }

    private val controllerCallback = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) {
            publishCurrentState()
        }

        override fun onPlaybackStateChanged(state: PlaybackState?) {
            publishCurrentState()
        }

        override fun onSessionDestroyed() {
            currentController = null
            MediaStateRepository.updateMedia(null, null)
        }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        val manager = getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
        sessionManager = manager
        val component = ComponentName(this, MonoMediaListenerService::class.java)
        try {
            manager?.addOnActiveSessionsChangedListener(sessionsChangedListener, component)
            bindBestController(manager?.getActiveSessions(component))
        } catch (_: SecurityException) {
        }
    }

    override fun onListenerDisconnected() {
        unbindCurrentController()
        try {
            sessionManager?.removeOnActiveSessionsChangedListener(sessionsChangedListener)
        } catch (_: Throwable) {
        }
        MediaStateRepository.updateMedia(null, null)
        super.onListenerDisconnected()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        if (sbn.packageName == packageName) return
        val flags = sbn.notification.flags
        val isOngoing = (flags and Notification.FLAG_ONGOING_EVENT) != 0
        if (!isOngoing) {
            MediaStateRepository.triggerAlertPulse(10_000L)
        }
    }

    private fun bindBestController(controllers: List<MediaController>?) {
        val next = controllers?.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: controllers?.firstOrNull()

        if (next?.sessionToken != currentController?.sessionToken) {
            unbindCurrentController()
            currentController = next
            next?.registerCallback(controllerCallback)
        }
        publishCurrentState()
    }

    private fun unbindCurrentController() {
        try {
            currentController?.unregisterCallback(controllerCallback)
        } catch (_: Throwable) {
        }
        currentController = null
    }

    private fun publishCurrentState() {
        val controller = currentController
        if (controller == null) {
            MediaStateRepository.updateMedia(null, null)
            return
        }
        val meta = controller.metadata
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
            ?: ""
        if (title.isBlank()) {
            MediaStateRepository.updateMedia(controller, null)
            return
        }
        val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: ""
        val isPlaying = controller.playbackState?.state == PlaybackState.STATE_PLAYING
        MediaStateRepository.updateMedia(
            controller = controller,
            state = NowPlayingState(
                title = title,
                artist = artist,
                isPlaying = isPlaying
            )
        )
    }
}
