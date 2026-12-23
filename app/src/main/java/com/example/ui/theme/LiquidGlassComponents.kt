package com.example.ui.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val LocalAppInForeground = androidx.compose.runtime.compositionLocalOf { true }

/**
 * Helper to detect whether the active theme is dark obsidian.
 */
@Composable
fun isObsidianDarkTheme(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.25f

/**
 * Reusable app-wide Stitch Obsidian-Emerald background component (`apple-emerald-bg`):
 * - Deep obsidian-black base (`#020803`)
 * - Subtle top and bottom emerald radial glows
 * - Two softly blurred green glow orbs (`fluidOrbA`, `fluidOrbB`) drifting smoothly
 *   in a continuous loop without blocking any touch events.
 */
@Composable
fun FoxusObsidianBackdrop(
    modifier: Modifier = Modifier,
    glowStrength: Float = 1f,
    animateOrbs: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isObsidianDarkTheme()
    val isWinter = LocalAppSeason.current == com.example.domain.theme.AppSeasonTheme.WINTER
    val shouldAnimate = animateOrbs && LocalAppInForeground.current
    val bgColor = when {
        isWinter -> WinterSkyTop
        isDark -> ObsidianBackdropBlack
        else -> ForestBackgroundLight
    }

    val orbATime: Float
    val orbBTime: Float
    if (shouldAnimate && !isWinter) {
        val infinite = rememberInfiniteTransition(label = "foxus_obsidian_orbs")
        val tA by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 6500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "fluid_orb_a"
        )
        val tB by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 8500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "fluid_orb_b"
        )
        orbATime = tA
        orbBTime = tB
    } else {
        orbATime = 0.25f
        orbBTime = 0.65f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        // Static Top & Bottom Radial Emerald Washes (cached per layout size, never blocks touches)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val topGlow = if (isWinter) {
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF144B73).copy(alpha = 0.55f * glowStrength), Color.Transparent),
                            center = Offset(w * 0.5f, 0f),
                            radius = (w * 0.95f).coerceAtLeast(1f)
                        )
                    } else if (isDark) {
                        Brush.radialGradient(
                            colors = listOf(
                                EmeraldTopRadialCore.copy(alpha = 0.24f * glowStrength),
                                Color.Transparent
                            ),
                            center = Offset(w * 0.5f, 0f),
                            radius = (h * 0.44f).coerceAtLeast(w * 0.72f).coerceAtLeast(1f)
                        )
                    } else {
                        Brush.radialGradient(
                            colors = listOf(Color(0x334ADE80), Color.Transparent),
                            center = Offset(w * 0.5f, 0f),
                            radius = (w * 0.85f).coerceAtLeast(1f)
                        )
                    }

                    val bottomGlow = if (isWinter) {
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF123452).copy(alpha = 0.35f * glowStrength), Color.Transparent),
                            center = Offset(w * 0.5f, h),
                            radius = (h * 0.48f).coerceAtLeast(w * 0.85f).coerceAtLeast(1f)
                        )
                    } else if (isDark) {
                        Brush.radialGradient(
                            colors = listOf(
                                EmeraldBottomRadialCore.copy(alpha = 0.38f * glowStrength),
                                EmeraldBottomRadialMid.copy(alpha = 0.65f * glowStrength),
                                Color.Transparent
                            ),
                            center = Offset(w * 0.5f, h),
                            radius = (h * 0.50f).coerceAtLeast(w * 0.92f).coerceAtLeast(1f)
                        )
                    } else null

                    onDrawBehind {
                        drawCircle(
                            brush = topGlow,
                            radius = (size.height * 0.44f).coerceAtLeast(size.width * 0.72f),
                            center = Offset(size.width * 0.5f, 0f)
                        )
                        if (bottomGlow != null) {
                            drawCircle(
                                brush = bottomGlow,
                                radius = (size.height * 0.50f).coerceAtLeast(size.width * 0.92f),
                                center = Offset(size.width * 0.5f, size.height)
                            )
                        }
                    }
                }
        )

        // Two Softly Blurred Drifting Green Glow Orbs (pure visual layer, never intercepts touches)
        if (!isWinter && isDark) {
            val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Modifier.blur(38.dp)
            } else {
                Modifier
            }
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .then(blurModifier)
            ) {
                val w = size.width
                val h = size.height

                // Orb A: (-38%, +6%, scale 0.92) <-> (+26%, -14%, scale 1.22)
                val shiftAX = (-0.28f + orbATime * 0.52f) * w * 0.42f
                val shiftAY = (0.04f - orbATime * 0.14f) * h * 0.42f
                val scaleA = 0.92f + orbATime * 0.30f
                val alphaA = (0.42f + orbATime * 0.22f) * glowStrength.coerceAtMost(1.25f)
                val centerA = Offset(w * 0.5f + shiftAX, h * 0.94f + shiftAY)
                val radiusA = (w * 0.52f * scaleA).coerceAtLeast(160f)

                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to FluidOrbACore.copy(alpha = alphaA * 0.85f),
                        0.42f to FluidOrbAMid.copy(alpha = alphaA * 0.55f),
                        0.74f to Color.Transparent,
                        1.0f to Color.Transparent,
                        center = centerA,
                        radius = radiusA
                    ),
                    radius = radiusA,
                    center = centerA
                )

                // Orb B: (+34%, -4%, scale 1.12) <-> (-30%, -18%, scale 0.94)
                val shiftBX = (0.28f - orbBTime * 0.54f) * w * 0.42f
                val shiftBY = (-0.02f - orbBTime * 0.14f) * h * 0.42f
                val scaleB = 1.12f - orbBTime * 0.18f
                val alphaB = (0.36f + (1f - orbBTime) * 0.22f) * glowStrength.coerceAtMost(1.25f)
                val centerB = Offset(w * 0.5f + shiftBX, h * 0.96f + shiftBY)
                val radiusB = (w * 0.44f * scaleB).coerceAtLeast(140f)

                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to FluidOrbBCore.copy(alpha = alphaB * 0.78f),
                        0.46f to FluidOrbBMid.copy(alpha = alphaB * 0.48f),
                        0.76f to Color.Transparent,
                        1.0f to Color.Transparent,
                        center = centerB,
                        radius = radiusB
                    ),
                    radius = radiusB,
                    center = centerB
                )
            }
        }

        if (isWinter) {
            WinterSnowfallOverlay(snowflakeCount = 18)
        }

        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
            content()
        }
    }
}

/**
 * Deep obsidian backdrop with Stitch emerald top/bottom radial glows and drifting green orbs.
 * Delegates to [FoxusObsidianBackdrop] so every screen in FoXus inherits the unified backdrop.
 */
@Composable
fun EmeraldAmbientBackdrop(
    modifier: Modifier = Modifier,
    glowStrength: Float = 1f,
    content: @Composable BoxScope.() -> Unit
) {
    FoxusObsidianBackdrop(
        modifier = modifier,
        glowStrength = glowStrength,
        animateOrbs = true,
        content = content
    )
}

/**
 * Full-bleed Emerald Aurora Borealis & Starry Night backdrop for Active Focus sessions.
 * Renders gentle breathing emerald aurora curtains, starfield dust, and mossy twilight silhouette.
 */
@Composable
fun EmeraldAuroraBackdrop(
    isAnimated: Boolean = true,
    isPaused: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isWinter = LocalAppSeason.current == com.example.domain.theme.AppSeasonTheme.WINTER
    val shouldAnimate = isAnimated && !isPaused && LocalAppInForeground.current
    val activePhase: Float
    val activeShimmer: Float

    if (shouldAnimate) {
        val infiniteTransition = rememberInfiniteTransition(label = "aurora_motion")
        val phase by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "aurora_phase"
        )
        val shimmer by infiniteTransition.animateFloat(
            initialValue = 0.78f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "aurora_shimmer"
        )
        activePhase = phase
        activeShimmer = shimmer
    } else {
        activePhase = 0.7f
        activeShimmer = 0.78f
    }

    val stars = remember {
        List(56) { i ->
            val sx = ((i * 73 + 17) % 100) / 100f
            val sy = ((i * 41 + 9) % 62) / 100f
            val r = if (i % 7 == 0) 2.2f else if (i % 3 == 0) 1.4f else 0.9f
            val alpha = 0.22f + ((i * 19) % 55) / 100f
            Triple(Offset(sx, sy), r, alpha)
        }
    }
    val ribbonPath = remember { Path() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF040A07))
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val skyBrush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF04140D),
                            Color(0xFF072315),
                            Color(0xFF061B12),
                            Color(0xFF030B07)
                        )
                    )
                    val ridgePath = Path().apply {
                        moveTo(0f, h)
                        lineTo(0f, h * 0.77f)
                        cubicTo(w * 0.26f, h * 0.72f, w * 0.58f, h * 0.80f, w, h * 0.74f)
                        lineTo(w, h)
                        close()
                    }
                    val ridgeBrush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0A2418).copy(alpha = 0.88f),
                            Color(0xFF05110B).copy(alpha = 0.96f),
                            Color(0xFF030805)
                        ),
                        startY = h * 0.72f,
                        endY = h
                    )
                    onDrawBehind {
                        drawRect(brush = skyBrush)
                        drawPath(path = ridgePath, brush = ridgeBrush)
                    }
                }
        ) {
            val w = size.width
            val h = size.height

            // 1. Broad emerald aurora glow wash
            val driftX = sin(activePhase) * w * 0.08f
            val driftY = cos(activePhase * 0.8f) * h * 0.025f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        EmeraldAuroraBright.copy(alpha = 0.42f * activeShimmer),
                        EmeraldAuroraTeal.copy(alpha = 0.24f * activeShimmer),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.35f + driftX, h * 0.52f + driftY),
                    radius = (w * 0.88f).coerceAtLeast(1f)
                ),
                radius = w * 0.88f,
                center = Offset(w * 0.35f + driftX, h * 0.52f + driftY)
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF3EF582).copy(alpha = 0.36f * activeShimmer),
                        Color(0xFF107A49).copy(alpha = 0.16f * activeShimmer),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.72f - driftX * 0.7f, h * 0.38f - driftY),
                    radius = (w * 0.78f).coerceAtLeast(1f)
                ),
                radius = w * 0.78f,
                center = Offset(w * 0.72f - driftX * 0.7f, h * 0.38f - driftY)
            )

            // 2. Flowing aurora ribbons (reusing cached Path instance)
            ribbonPath.reset()
            ribbonPath.moveTo(-w * 0.1f, h * 0.62f)
            ribbonPath.cubicTo(
                w * 0.22f + driftX, h * 0.36f + driftY,
                w * 0.58f - driftX, h * 0.68f - driftY,
                w * 1.1f, h * 0.44f
            )
            ribbonPath.lineTo(w * 1.1f, h * 0.74f)
            ribbonPath.cubicTo(
                w * 0.60f - driftX, h * 0.82f,
                w * 0.24f + driftX, h * 0.58f,
                -w * 0.1f, h * 0.76f
            )
            ribbonPath.close()
            drawPath(
                path = ribbonPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF5CF288).copy(alpha = 0.32f * activeShimmer),
                        Color(0xFF1AB866).copy(alpha = 0.14f * activeShimmer),
                        Color.Transparent
                    ),
                    startY = h * 0.34f,
                    endY = h * 0.78f
                )
            )

            // 3. Crisp night starfield
            stars.forEachIndexed { idx, (pos, radius, baseAlpha) ->
                val twinkle = if (isAnimated && !isPaused) {
                    0.7f + 0.3f * sin(activePhase * 2f + idx * 0.9f)
                } else 0.85f
                drawCircle(
                    color = Color(0xFFDFFFEA).copy(alpha = (baseAlpha * twinkle).coerceIn(0.08f, 0.85f)),
                    radius = radius.dp.toPx() * 0.55f,
                    center = Offset(pos.x * w, pos.y * h)
                )
            }
        }

        if (isWinter) {
            WinterSnowfallOverlay(snowflakeCount = 18)
        }

        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
            content()
        }
    }
}

/**
 * Signature Dark Emerald Liquid Glass card with directional specular rim stroke
 * and layered translucent gradient fill (no muddy drop shadows).
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    highlighted: Boolean = false,
    accentBorderColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = isObsidianDarkTheme()
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }

    val fillBrush = remember(isDark, highlighted) {
        when {
            highlighted && isDark -> Brush.verticalGradient(
                colors = listOf(Color(0xE8162B1F), Color(0xF00B1510))
            )
            isDark -> Brush.verticalGradient(
                colors = listOf(Color(0xE6122119), Color(0xF20B1510))
            )
            highlighted -> Brush.verticalGradient(
                colors = listOf(Color(0xFFEDF8F1), Color(0xFFE2F2E8))
            )
            else -> Brush.verticalGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFF6FAF7))
            )
        }
    }

    val borderBrush = remember(isDark, highlighted, accentBorderColor) {
        when {
            accentBorderColor != null -> Brush.verticalGradient(
                colors = listOf(
                    accentBorderColor.copy(alpha = 0.65f),
                    accentBorderColor.copy(alpha = 0.18f)
                )
            )
            highlighted && isDark -> Brush.verticalGradient(
                colors = listOf(
                    EmeraldElectric.copy(alpha = 0.45f),
                    EmeraldElectric.copy(alpha = 0.12f)
                )
            )
            isDark -> Brush.verticalGradient(
                colors = listOf(GlassHairlineTop, GlassHairlineBottom)
            )
            else -> Brush.verticalGradient(
                colors = listOf(Color(0x22145A3E), Color(0x10145A3E))
            )
        }
    }

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.985f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "glass_card_press"
    )

    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.material3.ripple(),
            onClick = onClick
        )
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .scale(pressScale)
            .let { mod ->
                if (!isDark) {
                    mod.shadow(
                        elevation = 2.dp,
                        shape = shape,
                        ambientColor = Color(0x14145A3E),
                        spotColor = Color(0x10145A3E)
                    )
                } else {
                    mod
                }
            }
            .clip(shape)
            .background(fillBrush)
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .then(clickModifier)
    ) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            content()
        }
    }
}

/**
 * Dashed-border dark glass container inspired by Regain's creation & app-limit slots.
 */
@Composable
fun DashedGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    dashColor: Color = Color(0x38FFFFFF),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = isObsidianDarkTheme()
    val shape = RoundedCornerShape(cornerRadius)
    val effectiveDash = if (isDark) dashColor else Color(0x40145A3E)
    val bgColor = if (isDark) Color(0xCC0B1510) else Color(0xCCF3F8F5)

    val clickModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    Column(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .drawBehind {
                val stroke = Stroke(
                    width = 1.2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f), 0f)
                )
                drawRoundRect(
                    color = effectiveDash,
                    style = stroke,
                    cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
                )
            }
            .then(clickModifier),
        content = content
    )
}

/**
 * Signature high-contrast pure white pill CTA bar with optional glowing emerald play orb
 * (directly echoing the hero CTA aesthetic in the references).
 */
@Composable
fun WhitePillCtaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showPlayOrb: Boolean = true,
    leadingIcon: ImageVector? = null,
    testTagName: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.975f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "cta_scale"
    )
    val isDark = isObsidianDarkTheme()
    val containerColor = when {
        !enabled -> if (isDark) Color(0xFF262D28) else Color(0xFFD6DDD8)
        isDark -> PureWhiteCta
        else -> Color(0xFF0E1611)
    }
    val contentColor = when {
        !enabled -> TextMutedDark
        isDark -> ObsidianInk
        else -> PureWhiteCta
    }

    Surface(
        shape = RoundedCornerShape(32.dp),
        color = containerColor,
        shadowElevation = if (enabled) 10.dp else 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(62.dp)
            .scale(scale)
            .clip(RoundedCornerShape(32.dp))
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                role = Role.Button,
                onClick = onClick
            )
            .let { if (testTagName != null) it.testTag(testTagName) else it }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 24.dp, end = if (showPlayOrb) 8.dp else 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (showPlayOrb) Arrangement.SpaceBetween else Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = if (showPlayOrb) Modifier.weight(1f).padding(end = 10.dp) else Modifier
            ) {
                if (leadingIcon != null && !showPlayOrb) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        letterSpacing = 0.sp
                    ),
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (showPlayOrb) {
                Box(
                    modifier = Modifier
                        .size(width = 64.dp, height = 46.dp)
                        .clip(RoundedCornerShape(23.dp))
                        .background(
                            Brush.radialGradient(
                                colors = if (enabled) listOf(
                                    Color(0xFFA8F794),
                                    EmeraldElectric,
                                    Color(0xFF47C757)
                                ) else listOf(Color(0xFF3B433E), Color(0xFF2E3530))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = if (enabled) ObsidianInk else Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}

/**
 * Custom vibrant emerald pill switch matching the crisp dark/green switch style.
 */
@Composable
fun EmeraldPillSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isObsidianDarkTheme()
    val trackColor by animateColorAsState(
        targetValue = if (checked) EmeraldBright else if (isDark) Color(0xFF2A312D) else Color(0xFFCBD4CE),
        animationSpec = tween(220),
        label = "switch_track"
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) Color(0xFF0A2410) else if (isDark) Color(0xFF8C9890) else Color.White,
        animationSpec = tween(220),
        label = "switch_thumb"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "switch_offset"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(
                role = Role.Switch,
                onClick = { onCheckedChange(!checked) }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(50.dp)
                .height(28.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(trackColor)
                .padding(horizontal = 2.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(thumbColor)
            )
        }
    }
}

/**
 * Translucent dark glass pill badge for top-bar actions, streak indicators, and dot-matrix metrics.
 */
@Composable
fun GlassPillBadge(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconTint: Color = EmeraldElectric,
    textColor: Color? = null,
    onClick: (() -> Unit)? = null
) {
    val isDark = isObsidianDarkTheme()
    val bgColor = if (isDark) Color(0xCC171E1A) else Color(0xE6FFFFFF)
    val borderColor = if (isDark) GlassBorderSubtle else Color(0x20145A3E)
    val resolvedTextColor = textColor ?: MaterialTheme.colorScheme.onSurface

    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .then(clickMod)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = resolvedTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Grouped dark-glass settings container with 0.5dp hairline dividers between rows.
 */
@Composable
fun GroupedGlassContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        content = content
    )
}

@Composable
fun GroupedGlassRow(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    badgeText: String? = null,
    iconTint: Color? = null,
    titleColor: Color? = null,
    showDivider: Boolean = true,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val isDark = isObsidianDarkTheme()
    val defaultIconTint = iconTint ?: if (isDark) Color(0xFF7B8780) else MaterialTheme.colorScheme.primary
    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(clickMod)
                .padding(horizontal = 18.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = defaultIconTint,
                modifier = Modifier.size(21.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = titleColor ?: MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (badgeText != null) {
                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = if (isDark) Color(0xFF173D1E) else Color(0xFFD6F5DC),
                    modifier = Modifier.padding(start = 8.dp, end = 8.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.3.sp
                        ),
                        color = if (isDark) EmeraldBright else Color(0xFF145A3E),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        maxLines = 1
                    )
                }
            }

            if (trailing != null) {
                trailing()
            } else if (onClick != null) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 18.dp),
                thickness = 0.6.dp,
                color = if (isDark) GlassDivider else Color(0x14000000)
            )
        }
    }
}

/**
 * Hero Focus Goal Ring directly inspired by Screenshot 7:
 * Thick smoked-glass track ring, animated glowing emerald progress arc,
 * 12-o'clock circular emerald arrow badge, and bold Dot-Matrix center readout.
 */
@Composable
fun FocusGoalRing(
    focusedMinutes: Int,
    goalMinutes: Int = 120,
    modifier: Modifier = Modifier,
    ringSize: Dp = 196.dp,
    orbScaleX: Float = 1f,
    orbScaleY: Float = 1f,
    orbRotationDeg: Float = 0f
) {
    val isDark = isObsidianDarkTheme()
    val isWinter = LocalAppSeason.current == com.example.domain.theme.AppSeasonTheme.WINTER
    val rawRatio = (focusedMinutes.toFloat() / goalMinutes.coerceAtLeast(1)).coerceIn(0f, 1f)
    val animatedSweep by animateFloatAsState(
        targetValue = (rawRatio * 360f).coerceAtLeast(if (focusedMinutes > 0) 14f else 0f),
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "goal_ring_sweep"
    )

    val formattedValue = if (focusedMinutes >= 60) {
        val h = focusedMinutes / 60
        val m = focusedMinutes % 60
        if (m > 0) "${h}h ${m}m" else "${h}h"
    } else {
        "${focusedMinutes}m"
    }

    val goalLabel = if (goalMinutes >= 60) {
        val gh = goalMinutes / 60
        val gm = goalMinutes % 60
        if (gm > 0) "Focus goal ${gh}h ${gm}m" else "Focus goal ${gh}h"
    } else {
        "Focus goal ${goalMinutes}m"
    }

    val sweepBrush = remember(isWinter) {
        if (isWinter) {
            Brush.sweepGradient(
                colors = listOf(
                    WinterIceAccent,
                    WinterFrostMint,
                    Color(0xFF66B8FF),
                    WinterIceAccent
                )
            )
        } else {
            Brush.sweepGradient(
                colors = listOf(
                    EmeraldBright,
                    EmeraldElectric,
                    EmeraldAuroraTeal,
                    EmeraldBright
                )
            )
        }
    }
    val trackColor = when {
        isWinter -> Color(0xFF172738)
        isDark -> Color(0xFF1D2420)
        else -> Color(0xFFD9E6DE)
    }
    val discColor = when {
        isWinter -> Color(0xCC09131F)
        isDark -> Color(0xCC0D120F)
        else -> Color(0xFFF0F6F2)
    }
    val ringHaloColor = if (isWinter) WinterIceAccent.copy(alpha = 0.24f) else EmeraldAura.copy(alpha = 0.24f)
    val badgeAccentColor = if (isWinter) WinterIceAccent else EmeraldBright

    Box(
        modifier = modifier.size(ringSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
            val strokePx = 22.dp.toPx()
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            val topLeft = Offset(strokePx / 2f, strokePx / 2f)

            // Outer ambient halo
            if (isDark) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ringHaloColor,
                            Color.Transparent
                        )
                    ),
                    radius = size.minDimension * 0.62f
                )
            }

            // Inner deep disc
            drawCircle(
                color = discColor,
                radius = (size.minDimension - strokePx * 2f) / 2f
            )

            // Smoked glass ring track
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Animated bioluminescent emerald progress arc
            if (animatedSweep > 0f) {
                drawArc(
                    brush = sweepBrush,
                    startAngle = -90f,
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }

        // 12-o'clock signature circular emerald badge with arrow (stretches into capsule on time collect)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 11.dp)
                .width(28.dp * orbScaleX.coerceIn(0.8f, 2.0f))
                .height(28.dp * orbScaleY.coerceIn(0.75f, 1.3f))
                .graphicsLayer {
                    rotationZ = orbRotationDeg
                }
                .clip(CircleShape)
                .background(badgeAccentColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = ObsidianInk,
                modifier = Modifier.size(16.dp)
            )
        }

        // Center clean Plus Jakarta Sans focus readout + Inter goal label
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = formattedValue,
                style = HeroMetricStyle.copy(
                    fontSize = if (formattedValue.length > 4) 28.sp else 34.sp
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                softWrap = false
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = goalLabel,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

/**
 * Floating Split Glass Bottom Navigation Dock inspired by Screenshots 2, 3, 4 & 7.
 * Left dark-glass capsule holds the 4 primary tabs; right detached glass capsule holds Settings.
 */
data class DockNavItem(
    val title: String,
    val icon: ImageVector,
    val tag: String,
    val tabIndex: Int
)

@Composable
fun FloatingSplitGlassDock(
    primaryItems: List<DockNavItem>,
    detachedItem: DockNavItem,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isObsidianDarkTheme()
    val capsuleFill = if (isDark) Color(0xEE0B1510) else Color(0xF5FFFFFF)
    val capsuleBorder = if (isDark) Brush.verticalGradient(
        listOf(Color(0x2BFFFFFF), Color(0x188DEB75))
    ) else Brush.verticalGradient(
        listOf(Color(0x22145A3E), Color(0x12145A3E))
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp)
            .testTag("bottom_nav_bar"),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Primary 4-tab capsule
        Row(
            modifier = Modifier
                .weight(1f)
                .height(68.dp)
                .let { mod ->
                    if (!isDark) {
                        mod.shadow(
                            elevation = 8.dp,
                            shape = RoundedCornerShape(30.dp),
                            ambientColor = Color(0x22000000),
                            spotColor = Color(0x18000000)
                        )
                    } else mod
                }
                .clip(RoundedCornerShape(30.dp))
                .background(capsuleFill)
                .border(1.dp, capsuleBorder, RoundedCornerShape(30.dp))
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            primaryItems.forEach { item ->
                DockItemCell(
                    item = item,
                    selected = selectedIndex == item.tabIndex,
                    onClick = { onSelect(item.tabIndex) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Detached right capsule (Settings)
        Box(
            modifier = Modifier
                .size(width = 76.dp, height = 68.dp)
                .let { mod ->
                    if (!isDark) {
                        mod.shadow(
                            elevation = 8.dp,
                            shape = RoundedCornerShape(28.dp),
                            ambientColor = Color(0x22000000),
                            spotColor = Color(0x18000000)
                        )
                    } else mod
                }
                .clip(RoundedCornerShape(28.dp))
                .background(capsuleFill)
                .border(1.dp, capsuleBorder, RoundedCornerShape(28.dp)),
            contentAlignment = Alignment.Center
        ) {
            DockItemCell(
                item = detachedItem,
                selected = selectedIndex == detachedItem.tabIndex,
                onClick = { onSelect(detachedItem.tabIndex) },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/**
 * Consistent top screen header for Focus, Insights, History, and Settings screens.
 */
@Composable
fun ScreenHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = if (trailing != null) 12.dp else 0.dp)
        ) {
            val (boldHead, regularTail) = splitHeadlineParts(title)
            if (regularTail.isNotEmpty()) {
                GradientSplitHeadline(
                    boldPart = boldHead,
                    regularPart = regularTail,
                    style = MaterialTheme.typography.headlineLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                GradientHeadlineText(
                    text = title,
                    style = MaterialTheme.typography.headlineLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (trailing != null) {
            trailing()
        }
    }
}

/**
 * Polished reusable empty state glass card with optional CTA action.
 */
@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    LiquidGlassCard(
        cornerRadius = 24.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 40.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(EmeraldElectric.copy(alpha = 0.14f))
                    .border(1.dp, EmeraldElectric.copy(alpha = 0.25f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = EmeraldElectric,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = EmeraldElectric.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, EmeraldElectric.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onAction)
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = EmeraldElectric,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

/**
 * Polished reusable inline loading state glass banner.
 */
@Composable
fun LoadingStateBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = EmeraldElectric.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, EmeraldElectric.copy(alpha = 0.22f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = EmeraldElectric
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/**
 * Polished reusable inline error state banner.
 */
@Composable
fun ErrorStateBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = RedInterrupted.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, RedInterrupted.copy(alpha = 0.36f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = RedInterrupted,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun DockItemCell(
    item: DockNavItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isObsidianDarkTheme()
    val activeColor = if (isDark) EmeraldBright else ForestPrimaryLight
    val inactiveColor = if (isDark) Color(0xFFE3EAE5) else Color(0xFF49564E)

    val tint by animateColorAsState(
        targetValue = if (selected) activeColor else inactiveColor,
        animationSpec = tween(200),
        label = "dock_tint"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.12f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "dock_scale"
    )

    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp)
            .testTag(item.tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = item.title,
            tint = tint,
            modifier = Modifier
                .size(22.dp)
                .scale(iconScale)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                letterSpacing = 0.sp
            ),
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
