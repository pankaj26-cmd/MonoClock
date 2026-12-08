package com.monoclock.screensaver.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.WatchLater
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monoclock.screensaver.data.ClockCatalog
import com.monoclock.screensaver.service.AppShareHelper
import com.monoclock.screensaver.service.AppUpdateManager
import com.monoclock.screensaver.service.UpdateState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutBottomSheet(
    onDismiss: () -> Unit,
    onShareError: (String) -> Unit
) {
    val context = LocalContext.current
    val versionInfo = remember(context) { AppShareHelper.getAppVersionInfo(context) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var isPreparingApk by remember { mutableStateOf(false) }
    val updateState by AppUpdateManager.state.collectAsState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0E0F14),
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(bottom = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // App Emblem
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF15171F))
                    .border(1.5.dp, Color(0xFF2B2F3D), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF3B30))
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "MonoClock",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "AMOLED Live Clock & Screensaver",
                color = Color.White.copy(alpha = 0.58f),
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Version & Build Pill
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xFF151821),
                border = BorderStroke(1.dp, Color(0xFF282C3A))
            ) {
                Text(
                    text = "Version ${versionInfo.versionName}  (Build ${versionInfo.versionCode})",
                    color = Color(0xFF6EE7B7),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Info Highlights Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF14161D))
                    .border(1.dp, Color(0xFF242733), RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AboutInfoRow(
                    icon = Icons.Rounded.WatchLater,
                    accent = Color(0xFFB8A4FF),
                    title = "${ClockCatalog.faces.size} Live AMOLED Clock Faces",
                    subtitle = "Dot-matrix, analog, typography, cosmos & planetary styles"
                )
                AboutInfoRow(
                    icon = Icons.Rounded.Bolt,
                    accent = Color(0xFF6EE7B7),
                    title = "Zero-Drain Battery Engine",
                    subtitle = "Pure #000000 OLED black with minute-aligned idle refresh"
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // In-app Software Update Card
            val st = updateState
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF14161D))
                    .border(
                        1.dp,
                        if (st is UpdateState.Available || st is UpdateState.ReadyToInstall) Color(0xFF21523C) else Color(0xFF242733),
                        RoundedCornerShape(18.dp)
                    )
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = Color(0xFF6EE7B7),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        val title = when (st) {
                            is UpdateState.Available -> "New Version v${st.info.versionName} Available"
                            is UpdateState.Downloading -> "Downloading v${st.info.versionName} (${st.progressPercent}%)"
                            is UpdateState.ReadyToInstall -> "v${st.info.versionName} Downloaded & Ready"
                            is UpdateState.Checking -> "Checking for updates..."
                            is UpdateState.UpToDate -> "You're on the latest version (v${st.currentVersion})"
                            is UpdateState.Error -> "Update Check Failed"
                            UpdateState.Idle -> "App Updates (GitHub Direct)"
                        }
                        val sub = when (st) {
                            is UpdateState.Available -> st.info.releaseNotes.ifBlank { "Tap below to install directly." }
                            is UpdateState.Downloading -> "Fetching signed MonoClock release APK..."
                            is UpdateState.ReadyToInstall -> "Tap Install to launch Android installer."
                            is UpdateState.Error -> st.message
                            else -> "Checks GitHub releases for new clock faces & fixes."
                        }
                        Text(text = title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(text = sub, color = Color.White.copy(alpha = 0.58f), fontSize = 11.sp)
                    }
                }
                if (st is UpdateState.Downloading) {
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { (st.progressPercent / 100f).coerceIn(0f, 1f) },
                        color = Color(0xFF6EE7B7),
                        trackColor = Color(0xFF232632),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                } else {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            when (st) {
                                is UpdateState.Available -> scope.launch {
                                    AppUpdateManager.downloadAndInstall(context, st.info)
                                }
                                is UpdateState.ReadyToInstall -> {
                                    AppUpdateManager.installApk(context, st.info, st.apkFile)
                                }
                                else -> scope.launch {
                                    AppUpdateManager.checkForUpdates(context, userInitiated = true)
                                }
                            }
                        },
                        enabled = st !is UpdateState.Checking,
                        border = BorderStroke(1.dp, Color(0xFF33384A)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val btnLabel = when (st) {
                            is UpdateState.Available -> "Download & Install v${st.info.versionName}"
                            is UpdateState.ReadyToInstall -> "Install Update Now"
                            is UpdateState.Checking -> "Checking..."
                            else -> "Check for Updates"
                        }
                        Text(
                            text = btnLabel,
                            color = Color(0xFF6EE7B7),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Direct Share Current APK Button
            Button(
                onClick = {
                    if (isPreparingApk) return@Button
                    isPreparingApk = true
                    scope.launch {
                        val result = AppShareHelper.shareCurrentApk(context)
                        isPreparingApk = false
                        result.onFailure { err ->
                            onShareError(err.message ?: "Unable to prepare APK for sharing")
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(vertical = 15.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isPreparingApk) {
                    CircularProgressIndicator(
                        color = Color.Black,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Preparing MonoClock-v${versionInfo.versionName}.apk...",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Share App APK (v${versionInfo.versionName})",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Send directly via WhatsApp, Telegram, Gmail, Drive, or Quick Share",
                color = Color.White.copy(alpha = 0.48f),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun AboutInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    title: String,
    subtitle: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.56f),
                fontSize = 11.sp
            )
        }
    }
}
