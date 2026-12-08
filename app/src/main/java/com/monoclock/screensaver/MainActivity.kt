package com.monoclock.screensaver

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.monoclock.screensaver.data.ClockCategory
import com.monoclock.screensaver.data.ClockFaceSpec
import com.monoclock.screensaver.data.ClockPreferences
import com.monoclock.screensaver.service.AodTriggerService
import com.monoclock.screensaver.service.AppShareHelper
import com.monoclock.screensaver.service.AppUpdateManager
import com.monoclock.screensaver.service.ApplyOutcome
import com.monoclock.screensaver.service.SystemApplyHelper
import com.monoclock.screensaver.service.UpdateState
import com.monoclock.screensaver.ui.AboutBottomSheet
import com.monoclock.screensaver.ui.ApplyOptionsBottomSheet
import com.monoclock.screensaver.ui.ClockGalleryScreen
import com.monoclock.screensaver.ui.ClockPreviewDetailScreen
import com.monoclock.screensaver.ui.SettingsBottomSheet
import com.monoclock.screensaver.ui.SplashIntroScreen
import com.monoclock.screensaver.ui.rememberLiveClockTick
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.BLACK),
            navigationBarStyle = SystemBarStyle.dark(Color.BLACK)
        )
        setContent {
            MonoClockApp()
        }
    }
}

@Composable
private fun MonoClockApp() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val prefs = remember(context) { ClockPreferences.getInstance(context) }
    val settings by prefs.settings.collectAsState()

    var showSplash by remember { mutableStateOf(true) }
    var previewFace by remember { mutableStateOf<ClockFaceSpec?>(null) }
    var applyTargetFace by remember { mutableStateOf<ClockFaceSpec?>(null) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showAboutSheet by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(ClockCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    val galleryGridState = rememberLazyGridState()
    val categoryRowState = rememberLazyListState()
    val versionInfo = remember(context) { AppShareHelper.getAppVersionInfo(context) }
    val updateState by AppUpdateManager.state.collectAsState()

    var isAodActive by remember { mutableStateOf(SystemApplyHelper.isAodActive(context)) }
    var isWallpaperActive by remember { mutableStateOf(SystemApplyHelper.isLiveWallpaperActive(context)) }
    var isScreensaverActive by remember { mutableStateOf(SystemApplyHelper.isSystemScreensaverActive(context)) }
    var hasOverlayPermission by remember { mutableStateOf(SystemApplyHelper.canDrawOverlays(context)) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    fun refreshSystemStatusAndSyncAod() {
        hasOverlayPermission = SystemApplyHelper.canDrawOverlays(context)
        isAodActive = SystemApplyHelper.isAodActive(context)
        isWallpaperActive = SystemApplyHelper.isLiveWallpaperActive(context)
        isScreensaverActive = SystemApplyHelper.isSystemScreensaverActive(context)
        val activeSettings = prefs.settings.value
        if ((activeSettings.aodEnabled || activeSettings.lockScreenTapToShow) && hasOverlayPermission) {
            AodTriggerService.syncServiceState(context, enabled = true)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshSystemStatusAndSyncAod()
                AppUpdateManager.resumePendingInstallIfPermitted(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    if (showSplash) {
        SplashIntroScreen(
            onFinished = { showSplash = false }
        )
        return
    }

    LaunchedEffect(Unit) {
        AppUpdateManager.autoCheckOncePerSession(context)
    }

    val inGallery = previewFace == null
    val tick = rememberLiveClockTick(
        needsPerSecond = if (inGallery) true else settings.effectiveShowSeconds(),
        needsSmooth = inGallery || settings.effectiveSmoothAnimation()
    )

    BackHandler(enabled = previewFace != null) {
        previewFace = null
    }

    fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Black,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding()
            )
        }
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = previewFace,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "screenTransition"
            ) { selected ->
                if (selected == null) {
                    ClockGalleryScreen(
                        settings = settings,
                        tick = tick,
                        selectedCategory = selectedCategory,
                        onSelectCategory = { nextCat ->
                            if (selectedCategory != nextCat) {
                                selectedCategory = nextCat
                                scope.launch { galleryGridState.scrollToItem(0) }
                            }
                        },
                        searchQuery = searchQuery,
                        onSearchQueryChange = { searchQuery = it },
                        gridState = galleryGridState,
                        categoryRowState = categoryRowState,
                        isAodActive = isAodActive,
                        isWallpaperActive = isWallpaperActive,
                        isScreensaverActive = isScreensaverActive,
                        updateState = updateState,
                        onUpdateAction = {
                            when (val st = updateState) {
                                is UpdateState.Available -> scope.launch {
                                    AppUpdateManager.downloadAndInstall(context, st.info)
                                }
                                is UpdateState.ReadyToInstall -> {
                                    AppUpdateManager.installApk(context, st.info, st.apkFile)
                                }
                                is UpdateState.Error -> scope.launch {
                                    AppUpdateManager.checkForUpdates(context, userInitiated = true)
                                }
                                else -> showAboutSheet = true
                            }
                        },
                        onSelectFace = { face ->
                            previewFace = face
                        },
                        onQuickApplyFace = { face ->
                            applyTargetFace = face
                        },
                        onLaunchStandby = {
                            SystemApplyHelper.launchStandbyNow(context, settings.activeFaceId)
                        },
                        onOpenSettings = { showSettingsSheet = true },
                        onOpenAbout = { showAboutSheet = true }
                    )
                } else {
                    ClockPreviewDetailScreen(
                        face = selected,
                        settings = settings,
                        tick = tick,
                        onBack = { previewFace = null },
                        onUpdateSettings = { transform -> prefs.update(transform) },
                        onOpenApplySheet = {
                            applyTargetFace = selected
                        },
                        onLaunchStandby = {
                            SystemApplyHelper.launchStandbyNow(context, selected.id)
                        }
                    )
                }
            }
        }
    }

    val faceToApply = applyTargetFace
    if (faceToApply != null) {
        ApplyOptionsBottomSheet(
            face = faceToApply,
            isAodActive = isAodActive,
            isWallpaperActive = isWallpaperActive,
            isScreensaverActive = isScreensaverActive,
            onDismiss = { applyTargetFace = null },
            onApplyAod = {
                requestNotificationPermissionIfNeeded()
                val outcome = SystemApplyHelper.applyAsAodScreensaver(context, faceToApply.id)
                applyTargetFace = null
                refreshSystemStatusAndSyncAod()
                scope.launch {
                    val msg = when (outcome) {
                        ApplyOutcome.UPDATED_LIVE_IMMEDIATELY ->
                            "${faceToApply.name} is active! Lock your screen to see it."
                        ApplyOutcome.NEEDS_OVERLAY_PERMISSION ->
                            "Enable 'Allow display over other apps' for MonoClock so it opens when locked."
                        else -> "Unable to open overlay settings on this device."
                    }
                    snackbarHostState.showSnackbar(msg)
                }
            },
            onApplyLiveWallpaper = {
                val outcome = SystemApplyHelper.applyAsLiveWallpaper(context, faceToApply.id)
                applyTargetFace = null
                refreshSystemStatusAndSyncAod()
                scope.launch {
                    val msg = when (outcome) {
                        ApplyOutcome.UPDATED_LIVE_IMMEDIATELY ->
                            "${faceToApply.name} updated live on your screen!"
                        ApplyOutcome.OPENED_SYSTEM_PICKER ->
                            "Tap \"Set wallpaper\" to apply ${faceToApply.name} live."
                        else ->
                            "Live Wallpaper picker not supported on this device."
                    }
                    snackbarHostState.showSnackbar(msg)
                }
            },
            onApplyScreensaver = {
                val outcome = SystemApplyHelper.applyAsScreensaver(context, faceToApply.id)
                applyTargetFace = null
                refreshSystemStatusAndSyncAod()
                scope.launch {
                    val msg = when (outcome) {
                        ApplyOutcome.UPDATED_LIVE_IMMEDIATELY ->
                            "${faceToApply.name} applied to Charging Screen Saver!"
                        ApplyOutcome.OPENED_SYSTEM_PICKER ->
                            "Select \"MonoClock Live Saver\" in Screen Saver settings."
                        else ->
                            "Screen Saver settings not available on this device. Use Always-On Lock Screensaver instead."
                    }
                    snackbarHostState.showSnackbar(msg)
                }
            },
            onLaunchStandbyNow = {
                applyTargetFace = null
                SystemApplyHelper.launchStandbyNow(context, faceToApply.id)
            }
        )
    }

    if (showSettingsSheet) {
        SettingsBottomSheet(
            settings = settings,
            hasOverlayPermission = hasOverlayPermission,
            appVersionLabel = "v${versionInfo.versionName} (${versionInfo.versionCode})",
            onUpdate = { transform -> prefs.update(transform) },
            onToggleAod = { enabled ->
                if (enabled) {
                    requestNotificationPermissionIfNeeded()
                    val outcome = SystemApplyHelper.applyAsAodScreensaver(context, settings.activeFaceId)
                    refreshSystemStatusAndSyncAod()
                    if (outcome == ApplyOutcome.NEEDS_OVERLAY_PERMISSION) {
                        scope.launch {
                            snackbarHostState.showSnackbar("Allow 'Display over other apps' for MonoClock.")
                        }
                    }
                } else {
                    prefs.update { it.copy(aodEnabled = false) }
                    if (!prefs.settings.value.lockScreenTapToShow) {
                        AodTriggerService.syncServiceState(context, enabled = false)
                    }
                    refreshSystemStatusAndSyncAod()
                }
            },
            onOpenAbout = {
                showSettingsSheet = false
                showAboutSheet = true
            },
            onDismiss = { showSettingsSheet = false }
        )
    }

    if (showAboutSheet) {
        AboutBottomSheet(
            onDismiss = { showAboutSheet = false },
            onShareError = { msg ->
                showAboutSheet = false
                scope.launch { snackbarHostState.showSnackbar(msg) }
            }
        )
    }
}
