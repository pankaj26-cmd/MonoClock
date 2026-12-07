package com.monoclock.screensaver.engine

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Handler
import android.os.Looper
import java.util.concurrent.CopyOnWriteArraySet

/**
 * Shared adaptive tick dispatcher.
 *
 * - Minute mode (60s): 0.0% CPU between minute boundaries (Ultra Battery Saver)
 * - 1Hz mode (1s): 1 frame/second for idle screensavers with seconds enabled
 * - Smooth mode (~30fps): ONLY used while the in-app gallery/preview is actively open on screen
 */
class ClockTickScheduler private constructor(private val appContext: Context) {

    interface Listener {
        fun onClockTick(nowMillis: Long, batteryPercent: Int, isCharging: Boolean)
    }

    private val handler = Handler(Looper.getMainLooper())
    private val minuteListeners = CopyOnWriteArraySet<Listener>()
    private val secondListeners = CopyOnWriteArraySet<Listener>()
    private val smoothListeners = CopyOnWriteArraySet<Listener>()

    private var batteryPercent: Int = 100
    private var isCharging: Boolean = false
    private var receiversRegistered = false

    private val systemTimeBatteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_BATTERY_CHANGED -> updateBatteryFromIntent(intent)
                Intent.ACTION_TIME_TICK,
                Intent.ACTION_TIME_CHANGED,
                Intent.ACTION_TIMEZONE_CHANGED -> {
                    dispatchAll(includeMinutes = true)
                    reschedule()
                }
            }
        }
    }

    private var lastMinuteBucket = -1L
    private var lastSecondBucket = -1L

    private val tickRunnable = Runnable {
        val now = System.currentTimeMillis()
        val minuteBucket = now / 60_000L
        val secondBucket = now / 1000L

        for (l in smoothListeners) {
            l.onClockTick(now, batteryPercent, isCharging)
        }
        if (secondBucket != lastSecondBucket) {
            lastSecondBucket = secondBucket
            for (l in secondListeners) {
                l.onClockTick(now, batteryPercent, isCharging)
            }
        }
        if (minuteBucket != lastMinuteBucket) {
            lastMinuteBucket = minuteBucket
            for (l in minuteListeners) {
                l.onClockTick(now, batteryPercent, isCharging)
            }
        }
        reschedule()
    }

    fun register(
        listener: Listener,
        needsPerSecond: Boolean,
        needsSmooth: Boolean = false
    ) {
        minuteListeners.remove(listener)
        secondListeners.remove(listener)
        smoothListeners.remove(listener)
        when {
            needsSmooth -> smoothListeners.add(listener)
            needsPerSecond -> secondListeners.add(listener)
            else -> minuteListeners.add(listener)
        }
        ensureReceivers()
        listener.onClockTick(System.currentTimeMillis(), batteryPercent, isCharging)
        reschedule()
    }

    fun unregister(listener: Listener) {
        minuteListeners.remove(listener)
        secondListeners.remove(listener)
        smoothListeners.remove(listener)
        if (minuteListeners.isEmpty() && secondListeners.isEmpty() && smoothListeners.isEmpty()) {
            handler.removeCallbacks(tickRunnable)
            unregisterReceivers()
        } else {
            reschedule()
        }
    }

    private fun ensureReceivers() {
        if (receiversRegistered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_BATTERY_CHANGED)
        }
        val stickyBattery = appContext.registerReceiver(systemTimeBatteryReceiver, filter)
        if (stickyBattery != null) {
            updateBatteryFromIntent(stickyBattery)
        }
        receiversRegistered = true
    }

    private fun unregisterReceivers() {
        if (!receiversRegistered) return
        try {
            appContext.unregisterReceiver(systemTimeBatteryReceiver)
        } catch (_: IllegalArgumentException) {
        }
        receiversRegistered = false
    }

    private fun updateBatteryFromIntent(intent: Intent) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        if (level >= 0 && scale > 0) {
            batteryPercent = ((level * 100f) / scale).toInt().coerceIn(0, 100)
        }
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
    }

    private fun dispatchAll(includeMinutes: Boolean) {
        val now = System.currentTimeMillis()
        for (l in smoothListeners) {
            l.onClockTick(now, batteryPercent, isCharging)
        }
        for (l in secondListeners) {
            l.onClockTick(now, batteryPercent, isCharging)
        }
        if (includeMinutes) {
            for (l in minuteListeners) {
                l.onClockTick(now, batteryPercent, isCharging)
            }
        }
    }

    private fun reschedule() {
        handler.removeCallbacks(tickRunnable)
        if (smoothListeners.isEmpty() && secondListeners.isEmpty() && minuteListeners.isEmpty()) return

        val now = System.currentTimeMillis()
        val delayMs = when {
            smoothListeners.isNotEmpty() -> 45L // ~22fps fluid orbital motion with low CPU draw
            secondListeners.isNotEmpty() -> (1000L - (now % 1000L)).coerceIn(50L, 1000L)
            else -> (60_000L - (now % 60_000L)).coerceIn(250L, 60_000L)
        }
        handler.postDelayed(tickRunnable, delayMs)
    }

    companion object {
        @Volatile
        private var instance: ClockTickScheduler? = null

        fun getInstance(context: Context): ClockTickScheduler {
            return instance ?: synchronized(this) {
                instance ?: ClockTickScheduler(context.applicationContext).also { instance = it }
            }
        }
    }
}
