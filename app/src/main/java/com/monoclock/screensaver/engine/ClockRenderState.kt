package com.monoclock.screensaver.engine

import android.graphics.Color
import com.monoclock.screensaver.data.ClockCatalog
import com.monoclock.screensaver.data.ClockSettings
import java.util.Calendar
import java.util.Locale
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class ClockRenderState {
    private val calendar: Calendar = Calendar.getInstance()

    var nowMillis: Long = 0L
        private set
    var hour24: Int = 0
        private set
    var hour12: Int = 12
        private set
    var minute: Int = 0
        private set
    var second: Int = 0
        private set
    var secondFraction: Float = 0f
        private set
    var continuousSecond: Float = 0f
        private set
    var isPm: Boolean = false
        private set
    var dayOfWeekShort: String = "MON"
        private set
    var dayOfWeekFull: String = "Monday"
        private set
    var monthShort: String = "JAN"
        private set
    var monthFull: String = "January"
        private set
    var dayOfMonth: Int = 1
        private set
    var monthNumber: Int = 1
        private set
    var year: Int = 2026
        private set

    var hhStr: String = "00"
        private set
    var hhUnpadded: String = "0"
        private set
    var mmStr: String = "00"
        private set
    var ssStr: String = "00"
        private set
    var amPmStr: String = "AM"
        private set
    var dateUpper: String = "MON, 01 JAN"
        private set
    var dateFull: String = "Monday, 01 January"
        private set

    var batteryPercent: Int = 100
        private set
    var isCharging: Boolean = false
        private set

    var showSeconds: Boolean = false
        private set
    var showBattery: Boolean = true
        private set
    var showDate: Boolean = true
        private set
    var accentColor: Int = Color.WHITE
        private set

    var width: Float = 1080f
        private set
    var height: Float = 2400f
        private set
    var unit: Float = 1080f
        private set
    var cx: Float = 540f
        private set
    var cy: Float = 1200f
        private set
    var shiftX: Float = 0f
        private set
    var shiftY: Float = 0f
        private set
    var isPreviewCard: Boolean = false
        private set

    fun update(
        nowMillis: Long,
        batteryPercent: Int,
        isCharging: Boolean,
        settings: ClockSettings,
        faceId: String,
        width: Float,
        height: Float,
        isPreviewCard: Boolean
    ) {
        this.nowMillis = nowMillis
        this.batteryPercent = batteryPercent
        this.isCharging = isCharging
        this.width = width
        this.height = height
        this.unit = min(width, height)
        this.isPreviewCard = isPreviewCard

        val face = ClockCatalog.findById(faceId)
        this.accentColor = settings.resolveAccent(face)
        this.showSeconds = settings.effectiveShowSeconds() && face.supportsSeconds
        this.showBattery = settings.showBattery
        this.showDate = settings.showDate

        calendar.timeInMillis = nowMillis
        hour24 = calendar.get(Calendar.HOUR_OF_DAY)
        val rawHour12 = calendar.get(Calendar.HOUR)
        hour12 = if (rawHour12 == 0) 12 else rawHour12
        minute = calendar.get(Calendar.MINUTE)
        second = calendar.get(Calendar.SECOND)
        val millis = calendar.get(Calendar.MILLISECOND)
        secondFraction = millis / 1000f
        continuousSecond = if (showSeconds) second + secondFraction else second.toFloat()
        isPm = calendar.get(Calendar.AM_PM) == Calendar.PM
        amPmStr = if (isPm) "PM" else "AM"

        val displayHour = if (settings.use24Hour) hour24 else hour12
        hhStr = String.format(Locale.US, "%02d", displayHour)
        hhUnpadded = displayHour.toString()
        mmStr = String.format(Locale.US, "%02d", minute)
        ssStr = String.format(Locale.US, "%02d", second)

        dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)
        monthNumber = calendar.get(Calendar.MONTH) + 1
        year = calendar.get(Calendar.YEAR)

        dayOfWeekShort = calendar.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.SHORT, Locale.US)
            ?.uppercase(Locale.US) ?: "MON"
        dayOfWeekFull = calendar.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.LONG, Locale.US)
            ?: "Monday"
        monthShort = calendar.getDisplayName(Calendar.MONTH, Calendar.SHORT, Locale.US)
            ?.uppercase(Locale.US) ?: "JAN"
        monthFull = calendar.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale.US)
            ?: "January"

        dateUpper = String.format(Locale.US, "%s, %02d %s", dayOfWeekShort, dayOfMonth, monthShort)
        dateFull = String.format(Locale.US, "%s, %02d %s", dayOfWeekFull, dayOfMonth, monthFull)

        // Subtle deterministic OLED burn-in pixel shift (changes smoothly each minute)
        if (settings.burnInShift && !isPreviewCard) {
            val minuteIndex = (nowMillis / 60_000L).toDouble()
            val maxShift = (unit * 0.014f).coerceAtMost(14f)
            shiftX = (sin(minuteIndex * 0.37) * maxShift).toFloat()
            shiftY = (cos(minuteIndex * 0.23) * maxShift).toFloat()
        } else {
            shiftX = 0f
            shiftY = 0f
        }
        cx = width * 0.5f + shiftX
        cy = height * 0.5f + shiftY
    }
}
