package com.example.presentation.focus

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.theme.AppSeasonTheme
import com.example.presentation.MainViewModel
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.FocusGoalRing
import com.example.ui.theme.LocalAppSeason
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.WinterGoldWarm
import com.example.ui.theme.WinterIceAccent
import com.example.ui.theme.WinterSnowfallOverlay
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Global Time-Collect Circle Animation Overlay:
 * Floats "+Xm" into the 12-o'clock arrow orb, fires a circular shockwave + radial particle burst,
 * sweeps the progress ring & odometer cleanly from previousTodayMinutes -> totalTodayMinutes,
 * and shows crisp above-nav-bar CTAs.
 */
@Composable
fun TimeCollectCelebrationOverlay(
    event: MainViewModel.PendingTimeCollectEvent?,
    dailyGoalMinutes: Int,
    onPlayDropSfx: () -> Unit,
    onPlayImpactSfx: () -> Unit,
    onCaptureStamp: (MainViewModel.PendingTimeCollectEvent) -> Unit,
    onContinue: () -> Unit
) {
    val isWinter = LocalAppSeason.current == AppSeasonTheme.WINTER
    val accentColor = if (isWinter) WinterIceAccent else EmeraldBright

    AnimatedVisibility(
        visible = event != null,
        enter = fadeIn(tween(240)),
        exit = fadeOut(tween(220))
    ) {
        event?.let { collect ->
            val startMins = collect.previousTodayMinutes.coerceAtLeast(0)
            val targetMins = (startMins + collect.focusMinutes).coerceAtLeast(collect.focusMinutes)
            var displayedMinutes by remember(collect.sessionId) { mutableIntStateOf(startMins) }

            val dropProgress = remember(collect.sessionId) { Animatable(0f) }
            val orbSquash = remember(collect.sessionId) { Animatable(0f) }
            val shockwaveProgress = remember(collect.sessionId) { Animatable(0f) }
            val counterFraction = remember(collect.sessionId) { Animatable(0f) }
            val messageReveal = remember(collect.sessionId) { Animatable(0f) }

            LaunchedEffect(collect.sessionId) {
                displayedMinutes = startMins
                delay(180L)
                // Phase 1: Floating "+Xm" capsule drops cleanly into the top orb
                onPlayDropSfx()
                dropProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 540, easing = FastOutSlowInEasing)
                )
                // Phase 2: Impact — orb stretches, shockwave ring + starburst particles expand
                onPlayImpactSfx()
                orbSquash.snapTo(1f)
                orbSquash.animateTo(0f, tween(durationMillis = 480, easing = LinearOutSlowInEasing))
            }

            LaunchedEffect(collect.sessionId) {
                delay(720L)
                shockwaveProgress.animateTo(1f, tween(durationMillis = 900, easing = LinearOutSlowInEasing))
            }

            LaunchedEffect(collect.sessionId) {
                delay(720L)
                counterFraction.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 960, easing = FastOutSlowInEasing)
                )
            }

            LaunchedEffect(counterFraction.value, startMins, targetMins) {
                displayedMinutes = startMins + ((targetMins - startMins) * counterFraction.value).roundToInt()
            }

            LaunchedEffect(collect.sessionId) {
                delay(980L)
                messageReveal.animateTo(1f, tween(durationMillis = 480, easing = FastOutSlowInEasing))
            }

            val orbScaleX = 1f + 0.72f * orbSquash.value
            val orbScaleY = 1f - 0.10f * orbSquash.value
            val orbRot = -8f * orbSquash.value
            val dropOffsetY = (dropProgress.value * 76f).dp
            val dropScale = 1f - (0.42f * dropProgress.value)
            val dropAlpha = if (dropProgress.value > 0.84f) ((1f - dropProgress.value) / 0.16f).coerceIn(0f, 1f) else 1f

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colorStops = if (isWinter) {
                                arrayOf(
                                    0.0f to Color(0xFA0F263D),
                                    0.48f to Color(0xFC060E1A),
                                    1.0f to Color(0xFF03070D)
                                )
                            } else {
                                arrayOf(
                                    0.0f to Color(0xFA0E2618),
                                    0.48f to Color(0xFC060C08),
                                    1.0f to Color(0xFF030504)
                                )
                            },
                            radius = 840f
                        )
                    )
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .clickable(enabled = false) {}
                    .testTag("time_collect_banner")
            ) {
                if (isWinter) {
                    WinterSnowfallOverlay(snowflakeCount = 26)
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 24.dp, end = 24.dp, top = 22.dp, bottom = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Spacer(modifier = Modifier.height(12.dp))

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .height(80.dp)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = if (isWinter) Color(0xFF10283E) else Color(0xFF142A1C),
                                border = BorderStroke(1.6.dp, accentColor),
                                modifier = Modifier
                                    .offset(y = dropOffsetY)
                                    .graphicsLayer {
                                        scaleX = dropScale
                                        scaleY = dropScale
                                        alpha = dropAlpha
                                    }
                            ) {
                                Text(
                                    text = "+${collect.focusMinutes}m",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 19.sp,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 9.dp)
                                )
                            }
                        }

                        Box(contentAlignment = Alignment.Center) {
                            FocusGoalRing(
                                focusedMinutes = displayedMinutes,
                                goalMinutes = dailyGoalMinutes,
                                ringSize = 222.dp,
                                orbScaleX = orbScaleX,
                                orbScaleY = orbScaleY,
                                orbRotationDeg = orbRot
                            )

                            val sw = shockwaveProgress.value
                            if (sw > 0.01f && sw < 0.99f) {
                                Canvas(modifier = Modifier.size(268.dp)) {
                                    // Expanding ripple ring from center of FocusGoalRing
                                    val rippleAlpha = (1f - sw).coerceIn(0f, 1f) * 0.55f
                                    drawCircle(
                                        color = accentColor.copy(alpha = rippleAlpha),
                                        radius = (88.dp.toPx() + 42.dp.toPx() * sw),
                                        style = Stroke(width = (3.5f * (1f - sw)).dp.toPx().coerceAtLeast(1f))
                                    )
                                    // 12 Radial diamond sparkles from the 12-o'clock badge
                                    val topOrbCenter = Offset(size.width / 2f, 24.dp.toPx())
                                    val maxDist = 56.dp.toPx() * sw
                                    val dotAlpha = (1f - sw).coerceIn(0f, 1f)
                                    for (k in 0 until 12) {
                                        val rad = (k * (2.0 * PI / 12.0))
                                        val dx = cos(rad).toFloat() * maxDist
                                        val dy = sin(rad).toFloat() * maxDist
                                        val pColor = when {
                                            k % 3 == 0 -> accentColor.copy(alpha = dotAlpha)
                                            k % 3 == 1 -> WinterGoldWarm.copy(alpha = dotAlpha)
                                            else -> Color.White.copy(alpha = dotAlpha)
                                        }
                                        drawCircle(
                                            color = pColor,
                                            radius = (4.8f - 2.6f * sw).dp.toPx(),
                                            center = Offset(topOrbCenter.x + dx, topOrbCenter.y + dy)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(28.dp))

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .alpha(messageReveal.value)
                                .offset(y = ((1f - messageReveal.value) * 14f).dp)
                        ) {
                            Text(
                                text = "Time collected: +${collect.focusMinutes}m",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (startMins == 0) "You've started — that's the hardest part" else "Another solid brick in your focus streak",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
                                color = accentColor,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Bottom Dual Pills clearly elevated above system navigation bar
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 18.dp)
                            .alpha(messageReveal.value),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onCaptureStamp(collect) },
                            shape = RoundedCornerShape(28.dp),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isWinter) Color(0xFF0E2033) else Color(0xFF101D16)
                            ),
                            modifier = Modifier.fillMaxWidth().height(52.dp)
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Capture Desk Stamp", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        }
                        Button(
                            onClick = onContinue,
                            shape = RoundedCornerShape(28.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = ObsidianInk),
                            modifier = Modifier.fillMaxWidth().height(54.dp)
                        ) {
                            Text(
                                text = if (collect.openCameraAfterCollect) "Continue to Desk Camera" else "Continue",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
