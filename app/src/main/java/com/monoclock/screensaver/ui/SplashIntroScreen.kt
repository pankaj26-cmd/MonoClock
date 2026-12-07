package com.monoclock.screensaver.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

/**
 * 2.5-second animated launch splash showing the MonoClock icon + app name.
 */
@Composable
fun SplashIntroScreen(
    onFinished: () -> Unit
) {
    val ringSweep = remember { Animatable(0f) }
    val handProgress = remember { Animatable(0f) }
    val iconScale = remember { Animatable(0.76f) }
    val textAlpha = remember { Animatable(0f) }
    val textOffsetY = remember { Animatable(24f) }
    val exitAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        launch {
            iconScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing)
            )
        }
        launch {
            ringSweep.animateTo(
                targetValue = 285f,
                animationSpec = tween(durationMillis = 1050, easing = FastOutSlowInEasing)
            )
        }
        launch {
            delay(180)
            handProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing)
            )
        }
        launch {
            delay(480)
            textAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 650, easing = LinearOutSlowInEasing)
            )
        }
        launch {
            delay(480)
            textOffsetY.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
            )
        }

        // Hold cleanly so the user enjoys the animation for ~2.5 seconds total
        delay(2150)
        exitAlpha.animateTo(0f, animationSpec = tween(durationMillis = 350))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .alpha(exitAlpha.value)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Canvas(
                modifier = Modifier
                    .size(132.dp)
                    .graphicsLayer {
                        scaleX = iconScale.value
                        scaleY = iconScale.value
                    }
            ) {
                val r = size.minDimension * 0.36f
                val center = Offset(size.width / 2f, size.height / 2f)

                // Subtle outer dot halo
                for (i in 0 until 24) {
                    val rad = Math.toRadians(i * 15.0 - 90.0)
                    val dotAlpha = if (i * 15f <= ringSweep.value) 0.35f else 0.06f
                    drawCircle(
                        color = Color.White.copy(alpha = dotAlpha),
                        radius = 1.6.dp.toPx(),
                        center = Offset(
                            center.x + (r * 1.24f * cos(rad)).toFloat(),
                            center.y + (r * 1.24f * sin(rad)).toFloat()
                        )
                    )
                }

                // Sweeping outer orbital arc
                drawArc(
                    color = Color.White,
                    startAngle = -90f,
                    sweepAngle = ringSweep.value,
                    useCenter = false,
                    topLeft = Offset(center.x - r, center.y - r),
                    size = Size(r * 2f, r * 2f),
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                )

                // Iconic Nothing Red dot at 12 o'clock
                drawCircle(
                    color = Color(0xFFFF3B30),
                    radius = 4.2.dp.toPx(),
                    center = Offset(center.x, center.y - r)
                )

                // Sweeping hands landing on 10:10
                val p = handProgress.value
                val hourDeg = -90.0 + (-60.0 * p) // lands near 10 o'clock (-150 deg)
                val minDeg = -90.0 + (60.0 * p)   // lands near 2 o'clock (-30 deg)
                val hRad = Math.toRadians(hourDeg)
                val mRad = Math.toRadians(minDeg)

                drawLine(
                    color = Color.White,
                    start = center,
                    end = Offset(
                        center.x + (r * 0.48f * cos(hRad)).toFloat(),
                        center.y + (r * 0.48f * sin(hRad)).toFloat()
                    ),
                    strokeWidth = 4.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color.White,
                    start = center,
                    end = Offset(
                        center.x + (r * 0.72f * cos(mRad)).toFloat(),
                        center.y + (r * 0.72f * sin(mRad)).toFloat()
                    ),
                    strokeWidth = 3.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = Color.White,
                    radius = 3.5.dp.toPx(),
                    center = center
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    alpha = textAlpha.value
                    translationY = textOffsetY.value
                }
            ) {
                Text(
                    text = "MONOCLOCK",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 6.sp,
                    fontFamily = FontFamily.SansSerif
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "AMOLED LIVE SCREENSAVER",
                    color = Color.White.copy(alpha = 0.56f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 2.6.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .background(
                            color = Color(0xFF14161B),
                            shape = RoundedCornerShape(999.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "ZERO-DRAIN AMOLED ENGINE",
                        color = Color(0xFF6EE7B7),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.4.sp
                    )
                }
            }
        }
    }
}
