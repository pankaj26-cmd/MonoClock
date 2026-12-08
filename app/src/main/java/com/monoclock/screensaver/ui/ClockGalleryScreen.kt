package com.monoclock.screensaver.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monoclock.screensaver.data.ClockCatalog
import com.monoclock.screensaver.data.ClockCategory
import com.monoclock.screensaver.data.ClockFaceSpec
import com.monoclock.screensaver.data.ClockPowerMode
import com.monoclock.screensaver.data.ClockSettings
import com.monoclock.screensaver.service.UpdateState

@Composable
fun ClockGalleryScreen(
    settings: ClockSettings,
    tick: LiveTickSnapshot,
    selectedCategory: ClockCategory,
    onSelectCategory: (ClockCategory) -> Unit,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    gridState: LazyGridState = rememberLazyGridState(),
    categoryRowState: LazyListState = rememberLazyListState(),
    isAodActive: Boolean,
    isWallpaperActive: Boolean,
    isScreensaverActive: Boolean,
    updateState: UpdateState,
    onUpdateAction: () -> Unit,
    onSelectFace: (ClockFaceSpec) -> Unit,
    onQuickApplyFace: (ClockFaceSpec) -> Unit,
    onLaunchStandby: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val filteredFaces = remember(selectedCategory, searchQuery) {
        val byCat = if (selectedCategory == ClockCategory.ALL) {
            ClockCatalog.faces
        } else {
            ClockCatalog.faces.filter { it.category == selectedCategory }
        }
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            byCat
        } else {
            byCat.filter {
                it.name.contains(q, ignoreCase = true) ||
                    it.category.label.contains(q, ignoreCase = true) ||
                    it.subtitle.contains(q, ignoreCase = true)
            }
        }
    }
    val activeFace = remember(settings.activeFaceId) {
        ClockCatalog.findById(settings.activeFaceId)
    }
    val cardRenderSettings = remember(settings) {
        settings.copy(powerMode = ClockPowerMode.LIVE_SMOOTH, showSeconds = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050507))
            .statusBarsPadding()
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Dot emblem
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF13151B))
                    .border(1.dp, Color(0xFF282B36), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF3B30))
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "MonoClock",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.4.sp
                )
                Text(
                    text = "${ClockCatalog.faces.size} AMOLED Live Faces",
                    color = Color.White.copy(alpha = 0.54f),
                    fontSize = 12.sp
                )
            }

            // Eco / Power Pill
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (settings.ultraBatterySaver) Color(0xFF0F231A) else Color(0xFF1A1B23),
                border = BorderStroke(
                    1.dp,
                    if (settings.ultraBatterySaver) Color(0xFF1E4C37) else Color(0xFF2C2E3A)
                ),
                modifier = Modifier.clickable(onClick = onOpenSettings)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = if (settings.ultraBatterySaver) Color(0xFF6EE7B7) else Color(0xFFFFD166),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = settings.powerMode.badge,
                        color = if (settings.ultraBatterySaver) Color(0xFF6EE7B7) else Color(0xFF7FE5FF),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            IconButton(onClick = onOpenAbout, modifier = Modifier.size(38.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = "About & Share APK",
                    tint = Color.White.copy(alpha = 0.85f)
                )
            }

            IconButton(onClick = onOpenSettings, modifier = Modifier.size(38.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "Settings",
                    tint = Color.White
                )
            }
        }

        // Scrollable Gallery Grid (retains scroll position across preview back-navigation)
        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // In-app OTA update banner when a newer release is found
            if (updateState is UpdateState.Available ||
                updateState is UpdateState.Downloading ||
                updateState is UpdateState.ReadyToInstall
            ) {
                item(span = { GridItemSpan(2) }) {
                    InAppUpdateBanner(
                        state = updateState,
                        onClick = onUpdateAction
                    )
                }
            }

            // Active Hero Card spanning full width
            item(span = { GridItemSpan(2) }) {
                ActiveClockHeroCard(
                    face = activeFace,
                    settings = cardRenderSettings,
                    tick = tick,
                    isAodActive = isAodActive,
                    isWallpaperActive = isWallpaperActive,
                    isScreensaverActive = isScreensaverActive,
                    onPreview = { onSelectFace(activeFace) },
                    onApply = { onQuickApplyFace(activeFace) },
                    onStandby = onLaunchStandby
                )
            }

            // Search bar spanning full width
            item(span = { GridItemSpan(2) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF111319))
                        .border(1.dp, Color(0xFF222531), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.52f),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search ${ClockCatalog.faces.size} faces (Dragon, Black Hole, Elephant, Nothing...)",
                                color = Color.White.copy(alpha = 0.42f),
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                            cursorBrush = SolidColor(Color(0xFF6EE7B7)),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = Color.White.copy(alpha = 0.6f),
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { onSearchQueryChange("") }
                        )
                    }
                }
            }

            // Category Filter Chips spanning full width
            item(span = { GridItemSpan(2) }) {
                LazyRow(
                    state = categoryRowState,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 2.dp)
                ) {
                    items(ClockCategory.entries) { category ->
                        val isSelected = selectedCategory == category
                        val bg by animateColorAsState(
                            if (isSelected) Color.White else Color(0xFF13151B),
                            label = "chipBg"
                        )
                        val fg by animateColorAsState(
                            if (isSelected) Color.Black else Color.White.copy(alpha = 0.78f),
                            label = "chipFg"
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(bg)
                                .border(
                                    1.dp,
                                    if (isSelected) Color.White else Color(0xFF242733),
                                    RoundedCornerShape(999.dp)
                                )
                                .clickable { onSelectCategory(category) }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = if (category == ClockCategory.ALL) "All (${ClockCatalog.faces.size})" else category.label,
                                color = fg,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Live Clock Face Cards
            items(filteredFaces, key = { it.id }) { face ->
                val isActive = face.id == settings.activeFaceId
                ClockFaceGridCard(
                    face = face,
                    settings = cardRenderSettings,
                    tick = tick,
                    isActive = isActive,
                    onClick = { onSelectFace(face) }
                )
            }
        }
    }
}

@Composable
private fun InAppUpdateBanner(
    state: UpdateState,
    onClick: () -> Unit
) {
    val accent = Color(0xFF6EE7B7)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF0E1D16))
            .border(1.dp, Color(0xFF21523C), RoundedCornerShape(18.dp))
            .clickable(enabled = state !is UpdateState.Downloading, onClick = onClick)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.SystemUpdate,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                val (title, subtitle) = when (state) {
                    is UpdateState.Available ->
                        "New Version v${state.info.versionName} Available" to
                            (state.info.releaseNotes.ifBlank { "Tap to download & install directly inside MonoClock" })
                    is UpdateState.Downloading ->
                        "Downloading v${state.info.versionName} (${state.progressPercent}%)" to
                            "Installing directly as soon as download finishes..."
                    is UpdateState.ReadyToInstall ->
                        "Update v${state.info.versionName} Ready" to
                            (if (state.awaitingInstallPermission) "Tap to allow & finish installing" else "Tap to install now")
                    else -> "" to ""
                }
                Text(
                    text = title,
                    color = accent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (state is UpdateState.Available || state is UpdateState.ReadyToInstall) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent)
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = if (state is UpdateState.ReadyToInstall) "Install" else "Update",
                        color = Color.Black,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        if (state is UpdateState.Downloading) {
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { (state.progressPercent / 100f).coerceIn(0f, 1f) },
                color = accent,
                trackColor = Color(0xFF1D3329),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(999.dp))
            )
        }
    }
}

@Composable
private fun ActiveClockHeroCard(
    face: ClockFaceSpec,
    settings: ClockSettings,
    tick: LiveTickSnapshot,
    isAodActive: Boolean,
    isWallpaperActive: Boolean,
    isScreensaverActive: Boolean,
    onPreview: () -> Unit,
    onApply: () -> Unit,
    onStandby: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF12141B), Color(0xFF0A0B0F))
                )
            )
            .border(1.dp, Color(0xFF232632), RoundedCornerShape(22.dp))
            .clickable(onClick = onPreview)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Miniature live phone preview
        Box(
            modifier = Modifier
                .width(74.dp)
                .aspectRatio(0.54f)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.Black)
                .border(1.5.dp, Color(0xFF2E3240), RoundedCornerShape(14.dp))
        ) {
            ClockFaceCanvasPreview(
                faceId = face.id,
                settings = settings,
                tick = tick,
                isPreviewCard = true,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF6EE7B7))
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "CURRENTLY SELECTED",
                    color = Color(0xFF6EE7B7),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = face.name,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            val activeModes = buildList {
                if (isAodActive) add("Always-On")
                if (isWallpaperActive) add("Wallpaper")
                if (isScreensaverActive) add("Screensaver")
            }
            val statusText = if (activeModes.isNotEmpty()) {
                "${activeModes.joinToString(" & ")} Active"
            } else {
                "Tap Apply to activate on Lock/Home or Screensaver"
            }
            Text(
                text = statusText,
                color = Color.White.copy(alpha = 0.62f),
                fontSize = 12.sp,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onApply,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(999.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Text(
                        text = "Apply",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFF1A1C24),
                    border = BorderStroke(1.dp, Color(0xFF2D3140)),
                    modifier = Modifier
                        .height(34.dp)
                        .clickable(onClick = onStandby)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Fullscreen,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "StandBy",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClockFaceGridCard(
    face: ClockFaceSpec,
    settings: ClockSettings,
    tick: LiveTickSnapshot,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (isActive) Color(0xFF6EE7B7) else Color(0xFF1F222C)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.55f)
            .clip(RoundedCornerShape(22.dp))
            .background(Color.Black)
            .border(if (isActive) 2.dp else 1.dp, borderColor, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    ) {
        // Pure AMOLED Live Clock Canvas
        ClockFaceCanvasPreview(
            faceId = face.id,
            settings = settings,
            tick = tick,
            isPreviewCard = true,
            modifier = Modifier.fillMaxSize()
        )

        // Active Badge Top Right
        if (isActive) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xFF0E241B).copy(alpha = 0.92f))
                    .border(1.dp, Color(0xFF6EE7B7).copy(alpha = 0.6f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF6EE7B7),
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "ACTIVE",
                    color = Color(0xFF6EE7B7),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                )
            }
        }

        // Bottom Frosted Label Bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f))
                    )
                )
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Text(
                text = face.name,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = face.category.label,
                color = Color.White.copy(alpha = 0.55f),
                fontSize = 10.sp
            )
        }
    }
}
