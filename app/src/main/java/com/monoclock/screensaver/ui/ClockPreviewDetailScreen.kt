package com.monoclock.screensaver.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monoclock.screensaver.data.ClockCatalog
import com.monoclock.screensaver.data.ClockFaceSpec
import com.monoclock.screensaver.data.ClockPowerMode
import com.monoclock.screensaver.data.ClockSettings

/**
 * Full-screen interactive live preview showing exactly how the clock face
 * appears on the main screen / lock screen / screensaver, with quick customization
 * and direct one-tap Apply controls.
 */
@Composable
fun ClockPreviewDetailScreen(
    face: ClockFaceSpec,
    settings: ClockSettings,
    tick: LiveTickSnapshot,
    onBack: () -> Unit,
    onUpdateSettings: ((ClockSettings) -> ClockSettings) -> Unit,
    onOpenApplySheet: () -> Unit,
    onLaunchStandby: () -> Unit
) {
    var controlsVisible by remember { mutableStateOf(true) }
    var simulateMainScreenChrome by remember { mutableStateOf(true) }
    var showWeatherEditor by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                controlsVisible = !controlsVisible
            }
    ) {
        // Exact Fullscreen Live Clock Render (supports live shake-to-move testing!)
        ClockFaceCanvasPreview(
            faceId = face.id,
            settings = settings,
            tick = tick,
            isPreviewCard = false,
            enableShake = true,
            modifier = Modifier.fillMaxSize()
        )

        // Optional Main/Lock Screen Frame Simulation Overlay
        if (simulateMainScreenChrome) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(16.dp)
            ) {
                Text(
                    text = "LIVE MAIN SCREEN PREVIEW",
                    color = Color.White.copy(alpha = 0.28f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.6.sp,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        }

        // Top Bar Controls
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xCC111319),
                    border = BorderStroke(1.dp, Color(0xFF282B36))
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(42.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xCC111319),
                        border = BorderStroke(1.dp, Color(0xFF282B36)),
                        modifier = Modifier.clickable {
                            simulateMainScreenChrome = !simulateMainScreenChrome
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (simulateMainScreenChrome) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Tap screen to hide UI",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        // Bottom Frosted Dock
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xEB0E1016))
                    .border(1.dp, Color(0xFF252834), RoundedCornerShape(26.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {} // Consume click so tapping dock doesn't hide controls
                    )
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = face.name,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = face.subtitle,
                            color = Color.White.copy(alpha = 0.58f),
                            fontSize = 12.sp
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFF11241B),
                        border = BorderStroke(1.dp, Color(0xFF214A37))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = Color(0xFF6EE7B7),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = settings.powerMode.badge,
                                color = Color(0xFF6EE7B7),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Per-face Accent Swatches (changes ONLY this clock face!)
                val currentFaceAccentIdx = settings.accentIndexForFace(face.id)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    itemsIndexed(ClockCatalog.accentPalette) { idx, opt ->
                        val selected = currentFaceAccentIdx == idx
                        val swatchColor = if (idx == 0) Color(face.defaultAccent) else Color(opt.color)
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(swatchColor)
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.25f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    onUpdateSettings { cur ->
                                        val nextMap = cur.faceAccentOverrides.toMutableMap()
                                        if (idx == 0) {
                                            nextMap.remove(face.id)
                                        } else {
                                            nextMap[face.id] = idx
                                        }
                                        cur.copy(faceAccentOverrides = nextMap)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = if (idx == 1 || idx == 3 || idx == 6 || idx == 7) Color.Black else Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Quick format & power toggles
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    QuickToggleChip(
                        label = if (settings.use24Hour) "24H" else "12H",
                        active = settings.use24Hour,
                        onClick = { onUpdateSettings { it.copy(use24Hour = !it.use24Hour) } }
                    )
                    QuickToggleChip(
                        label = settings.powerMode.badge,
                        active = true,
                        onClick = {
                            onUpdateSettings {
                                val entries = ClockPowerMode.entries
                                val next = entries[(entries.indexOf(it.powerMode) + 1) % entries.size]
                                it.copy(powerMode = next)
                            }
                        }
                    )
                    QuickToggleChip(
                        label = "Seconds",
                        active = settings.effectiveShowSeconds(),
                        onClick = {
                            onUpdateSettings {
                                if (it.ultraBatterySaver) {
                                    it.copy(powerMode = ClockPowerMode.LIVE_SMOOTH, showSeconds = true)
                                } else {
                                    it.copy(showSeconds = !it.showSeconds)
                                }
                            }
                        }
                    )
                    QuickToggleChip(
                        label = "Shake",
                        active = settings.shakeToMove,
                        onClick = { onUpdateSettings { it.copy(shakeToMove = !it.shakeToMove) } }
                    )
                    QuickToggleChip(
                        label = if (settings.cityName.isNotBlank()) settings.cityName.take(8) else "Weather",
                        active = settings.showWeatherPill,
                        onClick = { showWeatherEditor = true }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Primary Apply CTA Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onOpenApplySheet,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(vertical = 14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Apply Clock Face",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF191C24),
                        border = BorderStroke(1.dp, Color(0xFF2D3140)),
                        modifier = Modifier
                            .size(50.dp)
                            .clickable(onClick = onLaunchStandby)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Fullscreen,
                                contentDescription = "Run StandBy Now",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }

        if (showWeatherEditor) {
            AlertDialog(
                onDismissRequest = { showWeatherEditor = false },
                containerColor = Color(0xFF0E1016),
                titleContentColor = Color.White,
                title = {
                    Text(
                        text = "City, Weather & Tag HUD",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    WeatherCityHudEditor(
                        settings = settings,
                        onUpdate = onUpdateSettings
                    )
                },
                confirmButton = {
                    TextButton(onClick = { showWeatherEditor = false }) {
                        Text("Done", color = Color(0xFF6EE7B7), fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}

@Composable
private fun QuickToggleChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) Color(0xFF222633) else Color(0xFF14161D))
            .border(
                1.dp,
                if (active) Color.White.copy(alpha = 0.55f) else Color(0xFF252834),
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            color = if (active) Color.White else Color.White.copy(alpha = 0.56f),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
