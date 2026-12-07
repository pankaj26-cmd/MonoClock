package com.monoclock.screensaver.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LockClock
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monoclock.screensaver.data.ClockCatalog
import com.monoclock.screensaver.data.ClockFaceSpec
import com.monoclock.screensaver.data.ClockPowerMode
import com.monoclock.screensaver.data.ClockSettings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplyOptionsBottomSheet(
    face: ClockFaceSpec,
    isAodActive: Boolean,
    isWallpaperActive: Boolean,
    isScreensaverActive: Boolean,
    onDismiss: () -> Unit,
    onApplyAod: () -> Unit,
    onApplyLiveWallpaper: () -> Unit,
    onApplyScreensaver: () -> Unit,
    onLaunchStandbyNow: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0E0F14),
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "Apply \"${face.name}\"",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Choose how you want this clock to appear on your phone.",
                color = Color.White.copy(alpha = 0.62f),
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            ApplyTargetCard(
                icon = Icons.Rounded.LockClock,
                accent = Color(0xFF6EE7B7),
                title = "Always-On Lock Screensaver",
                subtitle = if (isAodActive) {
                    "Active — updates immediately when you lock your screen"
                } else {
                    "Auto-shows this clock whenever your screen locks (double-tap to exit)"
                },
                badge = if (isAodActive) "ACTIVE" else "RECOMMENDED",
                onClick = onApplyAod
            )

            Spacer(modifier = Modifier.height(12.dp))

            ApplyTargetCard(
                icon = Icons.Rounded.Wallpaper,
                accent = Color(0xFFB8A4FF),
                title = "Home & Lock Live Wallpaper",
                subtitle = if (isWallpaperActive) {
                    "Active — switched your live wallpaper face immediately"
                } else {
                    "Set as your phone's animated Home & Lock Screen wallpaper"
                },
                badge = if (isWallpaperActive) "ACTIVE" else "DIRECT APPLY",
                onClick = onApplyLiveWallpaper
            )

            Spacer(modifier = Modifier.height(12.dp))

            ApplyTargetCard(
                icon = Icons.Rounded.Bedtime,
                accent = Color(0xFF7FE5FF),
                title = "Charging Screen Saver",
                subtitle = if (isScreensaverActive) {
                    "Active — runs automatically while charging/docked"
                } else {
                    "Android system Screen Saver (runs only when charging/docked)"
                },
                badge = if (isScreensaverActive) "ACTIVE" else "SYSTEM",
                onClick = onApplyScreensaver
            )

            Spacer(modifier = Modifier.height(12.dp))

            ApplyTargetCard(
                icon = Icons.Rounded.Fullscreen,
                accent = Color(0xFFFFD166),
                title = "Launch StandBy Mode Now",
                subtitle = "Open full-screen Always-On Desk Clock immediately",
                badge = "INSTANT",
                onClick = onLaunchStandbyNow
            )
        }
    }
}

@Composable
private fun ApplyTargetCard(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String,
    badge: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF15171E))
            .border(1.dp, Color(0xFF252834), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(accent.copy(alpha = 0.16f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badge,
                        color = accent,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.58f),
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    settings: ClockSettings,
    hasOverlayPermission: Boolean,
    appVersionLabel: String,
    onUpdate: ((ClockSettings) -> ClockSettings) -> Unit,
    onToggleAod: (Boolean) -> Unit,
    onOpenAbout: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0E0F14),
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "Power & Clock Settings",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))

            val refreshLabel = when (settings.powerMode) {
                ClockPowerMode.LIVE_SMOOTH -> "Live Smooth (~22fps while visible) • 0% when screen off"
                ClockPowerMode.ECO_1HZ -> "1 frame / sec (1Hz while visible) • 0% when screen off"
                ClockPowerMode.ULTRA_1M -> "1 frame / 60s • ~0.0% idle CPU"
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF102019))
                    .border(1.dp, Color(0xFF1E4434), RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = Color(0xFF6EE7B7),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Active Power Profile",
                        color = Color(0xFF6EE7B7),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = refreshLabel,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            SettingsSwitchRow(
                title = "Always-On Lock Screensaver",
                subtitle = if (hasOverlayPermission) {
                    "Automatically displays applied clock when screen locks."
                } else {
                    "Tap to grant 'Display over other apps' so clock opens on lock."
                },
                checked = settings.aodEnabled && hasOverlayPermission,
                onCheckedChange = onToggleAod
            )

            SettingsSwitchRow(
                title = "Single-Tap / Lock-Screen Wake",
                subtitle = "Shows screensaver clock for ${settings.lockScreenPeekSeconds}s on lock wake or wallpaper tap, then auto-closes to save battery.",
                checked = settings.lockScreenTapToShow,
                onCheckedChange = { checked ->
                    onUpdate { it.copy(lockScreenTapToShow = checked) }
                }
            )

            Text(
                text = "Single-Tap Auto-Hide Duration",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(5, 10, 20, 30).forEach { secs ->
                    val selected = settings.lockScreenPeekSeconds == secs
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) Color.White else Color(0xFF171921))
                            .border(
                                1.dp,
                                if (selected) Color.White else Color(0xFF282B36),
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { onUpdate { it.copy(lockScreenPeekSeconds = secs) } }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "${secs}s",
                            color = if (selected) Color.Black else Color.White.copy(alpha = 0.78f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))

            SettingsSwitchRow(
                title = "Shake Device to Move Clock",
                subtitle = "Playfully glides & bounces the clock face around the screen on shake (0% idle drain).",
                checked = settings.shakeToMove,
                onCheckedChange = { checked ->
                    onUpdate { it.copy(shakeToMove = checked) }
                }
            )

            SettingsSwitchRow(
                title = "Spatial Tilt Parallax",
                subtitle = "Subtle 3D depth movement as you tilt your phone.",
                checked = settings.spatialParallax,
                onCheckedChange = { checked ->
                    onUpdate { it.copy(spatialParallax = checked) }
                }
            )

            SettingsSwitchRow(
                title = "Pocket Guard (Proximity Auto-Sleep)",
                subtitle = "Automatically turns off AOD screen when placed in a pocket or face-down.",
                checked = settings.pocketGuard,
                onCheckedChange = { checked ->
                    onUpdate { it.copy(pocketGuard = checked) }
                }
            )

            SettingsSwitchRow(
                title = "Edge-Glow Charging Rim",
                subtitle = "Glowing neon screen rim while charging (pure black AMOLED center).",
                checked = settings.showEdgeGlow,
                onCheckedChange = { checked ->
                    onUpdate { it.copy(showEdgeGlow = checked) }
                }
            )

            SettingsSwitchRow(
                title = "City & Weather HUD Pill",
                subtitle = "Shows your city, temperature & sky/weather icon at top of screen.",
                checked = settings.showWeatherPill,
                onCheckedChange = { checked ->
                    onUpdate { it.copy(showWeatherPill = checked) }
                }
            )

            WeatherCityHudEditor(
                settings = settings,
                onUpdate = onUpdate
            )

            SettingsSwitchRow(
                title = "Warp Charge Segmented Banner",
                subtitle = "Shows live fast-charge telemetry when plugged in.",
                checked = settings.warpChargeRing,
                onCheckedChange = { checked ->
                    onUpdate { it.copy(warpChargeRing = checked) }
                }
            )

            // Auto-off timer options for AOD battery protection
            Text(
                text = "AOD Auto-Off Timer (Battery Guard)",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 6.dp, bottom = 8.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(5 to "5 min", 15 to "15 min", 30 to "30 min", 0 to "Always").forEach { (mins, label) ->
                    val selected = settings.aodAutoOffMinutes == mins
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) Color.White else Color(0xFF171921))
                            .border(
                                1.dp,
                                if (selected) Color.White else Color(0xFF282B36),
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { onUpdate { it.copy(aodAutoOffMinutes = mins) } }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = label,
                            color = if (selected) Color.Black else Color.White.copy(alpha = 0.78f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Live Animation & Battery Mode",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 6.dp, bottom = 8.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ClockPowerMode.entries.forEach { mode ->
                    val selected = settings.powerMode == mode
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) Color.White else Color(0xFF171921))
                            .border(
                                1.dp,
                                if (selected) Color.White else Color(0xFF282B36),
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { onUpdate { it.copy(powerMode = mode) } }
                            .padding(horizontal = 11.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = mode.label,
                            color = if (selected) Color.Black else Color.White.copy(alpha = 0.8f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            Text(
                text = settings.powerMode.description,
                color = Color.White.copy(alpha = 0.56f),
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 6.dp, bottom = 10.dp)
            )

            SettingsSwitchRow(
                title = "AMOLED Burn-In Pixel Shift",
                subtitle = "Subtly shifts clock pixels every minute to protect OLED screens.",
                checked = settings.burnInShift,
                onCheckedChange = { checked ->
                    onUpdate { it.copy(burnInShift = checked) }
                }
            )

            SettingsSwitchRow(
                title = "Show Seconds",
                subtitle = if (settings.ultraBatterySaver) {
                    "Paused while Ultra Battery Saver is ON"
                } else {
                    "Shows sweeping / ticking seconds (1Hz refresh)"
                },
                checked = settings.showSeconds && !settings.ultraBatterySaver,
                enabled = !settings.ultraBatterySaver,
                onCheckedChange = { checked ->
                    onUpdate { it.copy(showSeconds = checked) }
                }
            )

            SettingsSwitchRow(
                title = "24-Hour Clock Format",
                subtitle = "Display 00:00–23:59 instead of 12-hour AM/PM",
                checked = settings.use24Hour,
                onCheckedChange = { checked ->
                    onUpdate { it.copy(use24Hour = checked) }
                }
            )

            SettingsSwitchRow(
                title = "Show Date",
                subtitle = "Display weekday and date on clock faces",
                checked = settings.showDate,
                onCheckedChange = { checked ->
                    onUpdate { it.copy(showDate = checked) }
                }
            )

            SettingsSwitchRow(
                title = "Show Battery Level",
                subtitle = "Event-driven battery percentage (zero polling)",
                checked = settings.showBattery,
                onCheckedChange = { checked ->
                    onUpdate { it.copy(showBattery = checked) }
                }
            )

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Screensaver Brightness",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${(settings.screensaverBrightness * 100).toInt()}%",
                    color = Color(0xFF6EE7B7),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Slider(
                value = settings.screensaverBrightness,
                onValueChange = { valNext ->
                    onUpdate { it.copy(screensaverBrightness = valNext) }
                },
                valueRange = 0.12f..1.0f,
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = Color(0xFF6EE7B7),
                    inactiveTrackColor = Color(0xFF232530)
                )
            )

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Global Accent Color",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                itemsIndexed(ClockCatalog.accentPalette) { idx, opt ->
                    val selected = settings.accentColorIndex == idx
                    val swatchColor = if (idx == 0) Color(0xFF2B2E3A) else Color(opt.color)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onUpdate { cur ->
                                    if (idx == 0) {
                                        cur.copy(accentColorIndex = 0, faceAccentOverrides = emptyMap())
                                    } else {
                                        cur.copy(accentColorIndex = idx)
                                    }
                                }
                            }
                            .padding(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(swatchColor)
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.25f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = if (idx == 1) Color.Black else Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = opt.label,
                            color = Color.White.copy(alpha = if (selected) 1f else 0.55f),
                            fontSize = 10.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF15171E))
                    .border(1.dp, Color(0xFF252834), RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenAbout)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = Color(0xFF6EE7B7),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "About MonoClock & Share APK",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Current version: $appVersionLabel",
                        color = Color.White.copy(alpha = 0.58f),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = if (enabled) Color.White else Color.White.copy(alpha = 0.45f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = Color.White.copy(alpha = if (enabled) 0.56f else 0.35f),
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = Color(0xFF6EE7B7),
                uncheckedThumbColor = Color.White.copy(alpha = 0.7f),
                uncheckedTrackColor = Color(0xFF232530)
            )
        )
    }
}

@Composable
internal fun WeatherCityHudEditor(
    settings: ClockSettings,
    onUpdate: ((ClockSettings) -> ClockSettings) -> Unit
) {
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedBorderColor = Color(0xFF6EE7B7),
        unfocusedBorderColor = Color(0xFF2B2F3C),
        focusedLabelColor = Color(0xFF6EE7B7),
        unfocusedLabelColor = Color.White.copy(alpha = 0.55f),
        cursorColor = Color(0xFF6EE7B7)
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF14161D))
            .border(1.dp, Color(0xFF252834), RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Text(
            text = "City Name, Weather & Personal Note",
            color = Color(0xFF6EE7B7),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = settings.cityName,
                onValueChange = { v -> onUpdate { it.copy(cityName = v.take(22), showWeatherPill = true) } },
                label = { Text("City Name", fontSize = 11.sp) },
                placeholder = { Text("e.g. Tokyo", fontSize = 12.sp) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1.35f)
            )
            OutlinedTextField(
                value = settings.weatherTemp,
                onValueChange = { v -> onUpdate { it.copy(weatherTemp = v.take(10), showWeatherPill = true) } },
                label = { Text("Temp", fontSize = 11.sp) },
                placeholder = { Text("24°C", fontSize = 12.sp) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(0.85f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val quickCities = listOf("New Delhi", "Mumbai", "Tokyo", "London", "New York", "Dubai", "Paris")
            itemsIndexed(quickCities) { _, city ->
                val active = settings.cityName.equals(city, ignoreCase = true)
                HudChip(
                    label = city,
                    selected = active,
                    onClick = { onUpdate { it.copy(cityName = if (active) "" else city, showWeatherPill = true) } }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val conditions = listOf(
                "AUTO" to "Auto Sky",
                "SUNNY" to "Sunny",
                "CLOUDY" to "Cloudy",
                "RAIN" to "Rain",
                "STORM" to "Storm",
                "SNOW" to "Snow",
                "NIGHT" to "Night"
            )
            itemsIndexed(conditions) { _, (code, label) ->
                val active = settings.weatherCondition == code
                HudChip(
                    label = label,
                    selected = active,
                    onClick = { onUpdate { it.copy(weatherCondition = code, showWeatherPill = true) } }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = settings.customTagline,
            onValueChange = { v -> onUpdate { it.copy(customTagline = v.take(28)) } },
            label = { Text("Personal Label / Quote (Optional)", fontSize = 11.sp) },
            placeholder = { Text("e.g. Stay Focused / Your Name", fontSize = 12.sp) },
            singleLine = true,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun HudChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) Color.White else Color(0xFF1D202A))
            .border(1.dp, if (selected) Color.White else Color(0xFF2D3140), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            color = if (selected) Color.Black else Color.White.copy(alpha = 0.78f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
