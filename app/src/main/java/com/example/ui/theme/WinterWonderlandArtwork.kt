package com.example.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.domain.theme.AppSeasonTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val LocalAppSeason = compositionLocalOf { AppSeasonTheme.FOREST }

// Frosted Winter Wonderland Palette Tokens
val WinterSkyTop = Color(0xFF050C17)
val WinterSkyMid = Color(0xFF0A192B)
val WinterIceAccent = Color(0xFF8BE4FF)
val WinterFrostMint = Color(0xFFA8F7EA)
val WinterSantaCrimson = Color(0xFFE63946)
val WinterGoldWarm = Color(0xFFFFD166)

private data class SnowflakeSeed(
    val xRatio: Float,
    val yOffset: Float,
    val radius: Float,
    val speedMul: Float,
    val swayAmp: Float,
    val alpha: Float
)

/**
 * Lightweight 60fps falling snowflakes overlay (zero allocations per frame, pauses in background).
 */
@Composable
fun WinterSnowfallOverlay(
    modifier: Modifier = Modifier,
    snowflakeCount: Int = 24,
    reducedMotion: Boolean = false
) {
    val shouldAnimate = !reducedMotion && LocalAppInForeground.current
    val seeds = remember(snowflakeCount) {
        List(snowflakeCount) { i ->
            SnowflakeSeed(
                xRatio = ((i * 37 + 13) % 100) / 100f,
                yOffset = ((i * 53 + 7) % 100) / 100f,
                radius = 1.6f + (i % 4) * 0.9f,
                speedMul = 0.7f + (i % 3) * 0.28f,
                swayAmp = 6f + (i % 5) * 3f,
                alpha = 0.26f + (i % 4) * 0.14f
            )
        }
    }
    val progress: Float
    if (shouldAnimate) {
        val inf = rememberInfiniteTransition(label = "winter_snowfall")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 11000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "snow_cycle"
        )
        progress = p
    } else {
        progress = 0.25f
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        seeds.forEachIndexed { idx, s ->
            val yFrac = (s.yOffset + progress * s.speedMul) % 1f
            val y = yFrac * (h + 24f) - 12f
            val sway = sin((progress * 2f * PI + idx).toDouble()).toFloat() * s.swayAmp
            val x = (s.xRatio * w + sway).coerceIn(0f, w)
            drawCircle(
                color = Color(0xFFEAF8FF).copy(alpha = s.alpha),
                radius = s.radius,
                center = Offset(x, y)
            )
            if (idx % 5 == 0 && s.radius >= 3.2f) {
                drawCircle(
                    color = WinterIceAccent.copy(alpha = s.alpha * 0.45f),
                    radius = s.radius * 1.9f,
                    center = Offset(x, y)
                )
            }
        }
    }
}

/**
 * Friendly fluffy Yeti mascot waving cheerfully from the snowy ridge.
 */
fun DrawScope.drawWinterYeti(
    cx: Float,
    groundY: Float,
    height: Float
) {
    val bodyR = height * 0.34f
    val headR = height * 0.24f
    val bodyCy = groundY - bodyR * 0.92f
    val headCy = bodyCy - bodyR * 0.86f

    // Soft snow shadow
    drawOval(
        color = Color(0x44030A14),
        topLeft = Offset(cx - bodyR * 1.05f, groundY - height * 0.05f),
        size = Size(bodyR * 2.1f, height * 0.10f)
    )

    // Left arm & waving right arm
    rotate(degrees = 20f, pivot = Offset(cx - bodyR * 0.72f, bodyCy - bodyR * 0.1f)) {
        drawRoundRect(
            color = Color(0xFFE3F4FF),
            topLeft = Offset(cx - bodyR * 1.15f, bodyCy - bodyR * 0.2f),
            size = Size(bodyR * 0.56f, bodyR * 0.30f),
            cornerRadius = CornerRadius(14f, 14f)
        )
    }
    rotate(degrees = -34f, pivot = Offset(cx + bodyR * 0.70f, bodyCy - bodyR * 0.2f)) {
        drawRoundRect(
            color = Color(0xFFEAF7FF),
            topLeft = Offset(cx + bodyR * 0.58f, bodyCy - bodyR * 0.35f),
            size = Size(bodyR * 0.60f, bodyR * 0.30f),
            cornerRadius = CornerRadius(14f, 14f)
        )
    }

    // Fluffy fur silhouette
    drawCircle(color = Color(0xFFCCE7F8), radius = bodyR * 1.06f, center = Offset(cx, bodyCy))
    drawCircle(color = Color(0xFFF2FAFF), radius = bodyR * 0.96f, center = Offset(cx, bodyCy - bodyR * 0.03f))
    drawCircle(color = Color(0xFFF5FBFF), radius = headR, center = Offset(cx, headCy))

    // Cute icy Yeti horns
    for (dir in listOf(-1f, 1f)) {
        val hornPath = Path().apply {
            moveTo(cx + dir * headR * 0.45f, headCy - headR * 0.65f)
            quadraticTo(
                cx + dir * headR * 0.92f, headCy - headR * 1.25f,
                cx + dir * headR * 0.65f, headCy - headR * 1.32f
            )
            quadraticTo(
                cx + dir * headR * 0.26f, headCy - headR * 0.95f,
                cx + dir * headR * 0.22f, headCy - headR * 0.78f
            )
            close()
        }
        drawPath(hornPath, color = Color(0xFF8BE4FF))
    }

    // Sky-blue Yeti face patch + warm eyes + rosy cheeks + cozy smile
    drawOval(
        color = Color(0xFFB3DEF7),
        topLeft = Offset(cx - headR * 0.66f, headCy - headR * 0.38f),
        size = Size(headR * 1.32f, headR * 0.88f)
    )
    drawCircle(color = Color(0xFF102236), radius = headR * 0.11f, center = Offset(cx - headR * 0.28f, headCy - headR * 0.08f))
    drawCircle(color = Color(0xFF102236), radius = headR * 0.11f, center = Offset(cx + headR * 0.28f, headCy - headR * 0.08f))
    drawCircle(color = Color.White, radius = headR * 0.035f, center = Offset(cx - headR * 0.25f, headCy - headR * 0.11f))
    drawCircle(color = Color.White, radius = headR * 0.035f, center = Offset(cx + headR * 0.31f, headCy - headR * 0.11f))
    drawCircle(color = Color(0xFFFF9CAE).copy(alpha = 0.65f), radius = headR * 0.12f, center = Offset(cx - headR * 0.44f, headCy + headR * 0.10f))
    drawCircle(color = Color(0xFFFF9CAE).copy(alpha = 0.65f), radius = headR * 0.12f, center = Offset(cx + headR * 0.44f, headCy + headR * 0.10f))
    drawArc(
        color = Color(0xFF102236),
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(cx - headR * 0.22f, headCy - headR * 0.02f),
        size = Size(headR * 0.44f, headR * 0.26f),
        style = Stroke(width = (height * 0.03f).coerceAtLeast(1.8f), cap = StrokeCap.Round)
    )
}

/**
 * Cheerful stacked Snowman with carrot nose, top hat, crimson knitted scarf & coal buttons.
 */
fun DrawScope.drawWinterSnowman(
    cx: Float,
    groundY: Float,
    height: Float
) {
    val rBot = height * 0.26f
    val rMid = height * 0.20f
    val rTop = height * 0.15f
    val yBot = groundY - rBot * 0.90f
    val yMid = yBot - rBot * 0.78f - rMid * 0.75f
    val yTop = yMid - rMid * 0.78f - rTop * 0.75f

    drawOval(
        color = Color(0x44030A14),
        topLeft = Offset(cx - rBot * 1.1f, groundY - height * 0.04f),
        size = Size(rBot * 2.2f, height * 0.08f)
    )

    // Twig arms
    drawLine(
        color = Color(0xFF6B4C35),
        start = Offset(cx - rMid * 0.85f, yMid),
        end = Offset(cx - rMid * 1.65f, yMid - rMid * 0.55f),
        strokeWidth = (height * 0.028f).coerceAtLeast(1.5f),
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFF6B4C35),
        start = Offset(cx + rMid * 0.85f, yMid),
        end = Offset(cx + rMid * 1.65f, yMid - rMid * 0.45f),
        strokeWidth = (height * 0.028f).coerceAtLeast(1.5f),
        cap = StrokeCap.Round
    )

    // Three snowballs
    drawCircle(color = Color(0xFFDFF2FF), radius = rBot, center = Offset(cx, yBot))
    drawCircle(color = Color(0xFFEEF9FF), radius = rMid, center = Offset(cx, yMid))
    drawCircle(color = Color(0xFFFFFFFF), radius = rTop, center = Offset(cx, yTop))

    // Crimson winter scarf
    drawRoundRect(
        color = WinterSantaCrimson,
        topLeft = Offset(cx - rTop * 0.92f, yTop + rTop * 0.65f),
        size = Size(rTop * 1.84f, rTop * 0.42f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawRoundRect(
        color = Color(0xFFC92835),
        topLeft = Offset(cx + rTop * 0.15f, yTop + rTop * 0.88f),
        size = Size(rTop * 0.42f, rMid * 0.85f),
        cornerRadius = CornerRadius(6f, 6f)
    )

    // Coal buttons
    for (b in -1..0) {
        drawCircle(color = Color(0xFF1A222D), radius = rMid * 0.10f, center = Offset(cx, yMid + b * rMid * 0.40f + rMid * 0.16f))
    }

    // Face: coal eyes + orange carrot nose
    drawCircle(color = Color(0xFF1A222D), radius = rTop * 0.11f, center = Offset(cx - rTop * 0.30f, yTop - rTop * 0.16f))
    drawCircle(color = Color(0xFF1A222D), radius = rTop * 0.11f, center = Offset(cx + rTop * 0.30f, yTop - rTop * 0.16f))
    val carrot = Path().apply {
        moveTo(cx, yTop - rTop * 0.04f)
        lineTo(cx + rTop * 0.72f, yTop + rTop * 0.08f)
        lineTo(cx, yTop + rTop * 0.18f)
        close()
    }
    drawPath(carrot, color = Color(0xFFFF8826))

    // Top hat
    drawRoundRect(
        color = Color(0xFF171E28),
        topLeft = Offset(cx - rTop * 1.05f, yTop - rTop * 0.96f),
        size = Size(rTop * 2.1f, rTop * 0.24f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = Color(0xFF1F2836),
        topLeft = Offset(cx - rTop * 0.68f, yTop - rTop * 1.72f),
        size = Size(rTop * 1.36f, rTop * 0.82f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRect(
        color = WinterSantaCrimson,
        topLeft = Offset(cx - rTop * 0.68f, yTop - rTop * 1.08f),
        size = Size(rTop * 1.36f, rTop * 0.14f)
    )
}

/**
 * Cheerful Santa Claus figurine in crimson winter coat, fluffy beard, and gift sack.
 */
fun DrawScope.drawSantaClausStanding(
    cx: Float,
    groundY: Float,
    height: Float
) {
    val bodyW = height * 0.44f
    val bodyH = height * 0.46f
    val headR = height * 0.16f
    val torsoTop = groundY - bodyH - height * 0.06f
    val headCy = torsoTop - headR * 0.62f

    // Gift sack beside Santa
    drawOval(
        color = Color(0xFF8C5327),
        topLeft = Offset(cx + bodyW * 0.28f, groundY - height * 0.40f),
        size = Size(bodyW * 0.56f, height * 0.38f)
    )
    drawOval(
        color = WinterGoldWarm,
        topLeft = Offset(cx + bodyW * 0.46f, groundY - height * 0.42f),
        size = Size(bodyW * 0.20f, height * 0.07f)
    )

    // Crimson coat
    drawRoundRect(
        color = WinterSantaCrimson,
        topLeft = Offset(cx - bodyW / 2f, torsoTop),
        size = Size(bodyW, bodyH),
        cornerRadius = CornerRadius(bodyW * 0.38f, bodyW * 0.38f)
    )
    // Black belt + gold buckle
    drawRect(
        color = Color(0xFF14181E),
        topLeft = Offset(cx - bodyW * 0.48f, torsoTop + bodyH * 0.52f),
        size = Size(bodyW * 0.96f, bodyH * 0.14f)
    )
    drawRoundRect(
        color = WinterGoldWarm,
        topLeft = Offset(cx - bodyW * 0.14f, torsoTop + bodyH * 0.49f),
        size = Size(bodyW * 0.28f, bodyH * 0.20f),
        cornerRadius = CornerRadius(3f, 3f),
        style = Stroke(width = 2.5f)
    )

    // Boots
    drawCircle(color = Color(0xFF111418), radius = height * 0.065f, center = Offset(cx - bodyW * 0.24f, groundY - height * 0.04f))
    drawCircle(color = Color(0xFF111418), radius = height * 0.065f, center = Offset(cx + bodyW * 0.24f, groundY - height * 0.04f))

    // Face & beard
    drawCircle(color = Color(0xFFFFD8C2), radius = headR, center = Offset(cx, headCy))
    drawOval(
        color = Color.White,
        topLeft = Offset(cx - headR * 1.05f, headCy + headR * 0.12f),
        size = Size(headR * 2.1f, headR * 1.45f)
    )
    drawCircle(color = Color(0xFF18202C), radius = headR * 0.12f, center = Offset(cx - headR * 0.34f, headCy - headR * 0.10f))
    drawCircle(color = Color(0xFF18202C), radius = headR * 0.12f, center = Offset(cx + headR * 0.34f, headCy - headR * 0.10f))

    // Santa Hat
    val hatPath = Path().apply {
        moveTo(cx - headR * 1.05f, headCy - headR * 0.36f)
        lineTo(cx + headR * 0.15f, headCy - headR * 1.75f)
        lineTo(cx + headR * 1.05f, headCy - headR * 0.36f)
        close()
    }
    drawPath(hatPath, color = WinterSantaCrimson)
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(cx - headR * 1.12f, headCy - headR * 0.56f),
        size = Size(headR * 2.24f, headR * 0.38f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawCircle(color = Color.White, radius = headR * 0.28f, center = Offset(cx + headR * 0.15f, headCy - headR * 1.78f))
}

/**
 * Festive wrapped Gift Boxes & Christmas Socks along snowy pines.
 */
fun DrawScope.drawSantasGiftBoxes(
    cx: Float,
    groundY: Float,
    scaleSize: Float
) {
    val box1W = scaleSize * 0.55f
    val box1H = scaleSize * 0.48f
    drawRoundRect(
        color = WinterSantaCrimson,
        topLeft = Offset(cx - box1W, groundY - box1H),
        size = Size(box1W, box1H),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRect(
        color = WinterGoldWarm,
        topLeft = Offset(cx - box1W * 0.58f, groundY - box1H),
        size = Size(box1W * 0.16f, box1H)
    )
    drawRect(
        color = WinterGoldWarm,
        topLeft = Offset(cx - box1W, groundY - box1H * 0.58f),
        size = Size(box1W, box1H * 0.16f)
    )

    val box2W = scaleSize * 0.44f
    val box2H = scaleSize * 0.38f
    drawRoundRect(
        color = Color(0xFF2EC4B6),
        topLeft = Offset(cx + scaleSize * 0.06f, groundY - box2H),
        size = Size(box2W, box2H),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRect(
        color = Color.White,
        topLeft = Offset(cx + scaleSize * 0.06f + box2W * 0.42f, groundY - box2H),
        size = Size(box2W * 0.16f, box2H)
    )
    // Gift bow loops
    drawCircle(color = WinterGoldWarm, radius = scaleSize * 0.09f, center = Offset(cx - box1W * 0.62f, groundY - box1H - 3f))
    drawCircle(color = WinterGoldWarm, radius = scaleSize * 0.09f, center = Offset(cx - box1W * 0.38f, groundY - box1H - 3f))
}

/**
 * Festive red & emerald knitted Christmas socks (stockings) hanging cleanly.
 */
fun DrawScope.drawChristmasSocksGarland(
    startX: Float,
    topY: Float,
    sockHeight: Float
) {
    val colors = listOf(WinterSantaCrimson, Color(0xFF26A66B), WinterSantaCrimson)
    colors.forEachIndexed { idx, sockColor ->
        val sx = startX + idx * (sockHeight * 1.15f)
        val cuffH = sockHeight * 0.24f
        val shaftW = sockHeight * 0.42f
        // Sock shaft
        drawRoundRect(
            color = sockColor,
            topLeft = Offset(sx, topY + cuffH * 0.6f),
            size = Size(shaftW, sockHeight * 0.68f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        // Foot toe
        drawRoundRect(
            color = sockColor,
            topLeft = Offset(sx, topY + sockHeight * 0.56f),
            size = Size(shaftW * 1.48f, sockHeight * 0.34f),
            cornerRadius = CornerRadius(12f, 12f)
        )
        // Fluffy white fur cuff
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(sx - 2f, topY),
            size = Size(shaftW + 4f, cuffH),
            cornerRadius = CornerRadius(6f, 6f)
        )
    }
}

/**
 * Gliding moonlit Santa sleigh silhouette across Winter skies.
 */
fun DrawScope.drawSantaSleighSilhouette(
    centerX: Float,
    centerY: Float,
    width: Float
) {
    val sleighH = width * 0.24f
    // Sleigh runner & basket
    drawLine(
        color = WinterGoldWarm.copy(alpha = 0.85f),
        start = Offset(centerX - width * 0.42f, centerY + sleighH * 0.45f),
        end = Offset(centerX + width * 0.04f, centerY + sleighH * 0.45f),
        strokeWidth = 2.2f,
        cap = StrokeCap.Round
    )
    drawRoundRect(
        color = WinterSantaCrimson.copy(alpha = 0.90f),
        topLeft = Offset(centerX - width * 0.40f, centerY - sleighH * 0.1f),
        size = Size(width * 0.34f, sleighH * 0.45f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    // Mini Santa inside sleigh
    drawCircle(
        color = WinterSantaCrimson,
        radius = sleighH * 0.26f,
        center = Offset(centerX - width * 0.24f, centerY - sleighH * 0.28f)
    )
    // Lead reindeer silhouette & glowing red nose
    drawCircle(
        color = Color(0xFFD7B899),
        radius = sleighH * 0.20f,
        center = Offset(centerX + width * 0.28f, centerY + sleighH * 0.12f)
    )
    drawCircle(
        color = WinterSantaCrimson,
        radius = sleighH * 0.09f,
        center = Offset(centerX + width * 0.40f, centerY + sleighH * 0.06f)
    )
    drawLine(
        color = WinterGoldWarm.copy(alpha = 0.6f),
        start = Offset(centerX - width * 0.08f, centerY + sleighH * 0.08f),
        end = Offset(centerX + width * 0.24f, centerY + sleighH * 0.12f),
        strokeWidth = 1.4f
    )
}

/**
 * Compact Snowman + Yeti frost scene brush helper for frosted winter card surfaces.
 */
fun winterCardBackdropBrush(): Brush = Brush.verticalGradient(
    colors = listOf(WinterSkyTop, WinterSkyMid, Color(0xFF07111D))
)
