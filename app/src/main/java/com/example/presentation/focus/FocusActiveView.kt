package com.example.presentation.focus

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stop
import com.example.R
import com.example.domain.focus.FocusMusicTrack
import com.example.domain.focus.FocusThemeCatalog
import com.example.domain.focus.FocusWallpaperTheme
import com.example.presentation.TimerProfile
import com.example.presentation.tree.TreeSpeciesThumbnail
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.FocusMode
import com.example.domain.model.SessionState
import com.example.domain.tree.TreeCatalog
import com.example.domain.tree.TreeGrowthStage
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.DotMatrixTechnicalLabelStyle
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldElectric
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GoldPro
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.TimerDisplayStyle

private enum class ActiveFocusDrawer {
    NONE,
    STUDIO_MENU,
    MUSIC,
    THEMES
}

@Composable
fun FocusActiveView(
    remainingSeconds: Long,
    elapsedSeconds: Long = 0L,
    progress: Float,
    sessionState: SessionState,
    focusMode: FocusMode,
    timerProfile: TimerProfile = TimerProfile.STANDARD,
    pomodoroBreakMinutes: Int = 5,
    isPomodoroBreakActive: Boolean = false,
    wasRecovered: Boolean = false,
    movementEventsCount: Int,
    isStrictLockActive: Boolean = false,
    reducedMotion: Boolean = false,
    treeStyle: String = "PINE",
    activeTreeId: String = "tree_default",
    speciesStage: TreeGrowthStage = TreeGrowthStage.SEED,
    dayNightMode: String = "SYSTEM",
    selectedWallpaperId: String = "aurora",
    selectedMusicTrackId: String = "none",
    isProUnlocked: Boolean = false,
    blockedAppsCount: Int = 0,
    onSelectWallpaper: (FocusWallpaperTheme) -> Unit = {},
    onSelectMusicTrack: (FocusMusicTrack) -> Unit = {},
    onOpenGroupStudy: () -> Unit = {},
    onOpenBlockedApps: () -> Unit = {},
    onOpenProPaywall: () -> Unit = {},
    onEkuuTapSfx: () -> Unit = {},
    onPauseClicked: () -> Unit,
    onResumeClicked: () -> Unit,
    onEndSessionClicked: () -> Unit,
    onOpenLiveTutor: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isPaused = sessionState == SessionState.PAUSED
    val activeTree = remember(activeTreeId) { TreeCatalog.findById(activeTreeId) }
    val activeWallpaper = remember(selectedWallpaperId) { FocusThemeCatalog.findWallpaper(selectedWallpaperId) }
    val activeMusic = remember(selectedMusicTrackId) { FocusThemeCatalog.findTrack(selectedMusicTrackId) }
    val liveStage = remember(progress) { TreeGrowthStage.fromGrowthProgress(progress) }
    val timeFormatted = formatRemainingTime(remainingSeconds)
    val elapsedFormatted = formatRemainingTime(elapsedSeconds)
    val growthPercent = (progress.coerceIn(0f, 1f) * 100).toInt()
    val animatedArcProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
        label = "timer_arc_progress"
    )

    var activeDrawer by remember { mutableStateOf(ActiveFocusDrawer.NONE) }
    var previewTheme by remember { mutableStateOf<FocusWallpaperTheme?>(null) }
    var customBubbleIndex by remember { mutableIntStateOf(0) }

    val cheerMessages = remember(activeTree.name, isPaused, isPomodoroBreakActive, progress) {
        listOf(
            when {
                isPomodoroBreakActive -> "Take a calm ${pomodoroBreakMinutes}m breath before your next Pomodoro focus block."
                isPaused -> "Paused at $elapsedFormatted. Tap Resume whenever you're ready!"
                progress < 0.15f -> "Let's start strong! Stay locked in while your ${activeTree.name} grows."
                progress < 0.55f -> "You've made it halfway! Stay off distracting apps."
                else -> "Final stretch! Your ${activeTree.name} is blooming beautifully."
            },
            "Great to have you here — small focused minutes compound into big results.",
            "Stuck on a concept? Tap AI Tutor and we'll solve it step by step!",
            "Stay offline & win this block. Your Future Self is already proud of you!"
        )
    }
    val bubbleText = cheerMessages[customBubbleIndex % cheerMessages.size]

    val pauseInteraction = remember { MutableInteractionSource() }
    val isPausePressed by pauseInteraction.collectIsPressedAsState()
    val pauseScale by animateFloatAsState(
        targetValue = if (isPausePressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "pause_pill_scale"
    )
    val shouldFloatEkuu = !reducedMotion && !isPaused && com.example.ui.theme.LocalAppInForeground.current
    val ekuuBobY by if (shouldFloatEkuu) {
        val floatTransition = rememberInfiniteTransition(label = "ekuu_float")
        floatTransition.animateFloat(
            initialValue = -3f,
            targetValue = 3f,
            animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "ekuu_bob"
        )
    } else {
        remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    }

    FocusWallpaperBackdrop(
        wallpaper = activeWallpaper,
        isAnimated = !reducedMotion,
        isPaused = isPaused,
        modifier = modifier.testTag("focus_active_view")
    ) {
        // Full-bleed edge-to-edge living Tree & Grounded Full-Bottom Soil Layer
        val seedVar = when (treeStyle.uppercase()) {
            "OAK" -> 108L
            "CEDAR" -> 256L
            else -> 42L
        }
        ProceduralTreeGrowthCanvas(
            progress = progress,
            isPaused = isPaused,
            isNight = true,
            reducedMotion = reducedMotion,
            seedVariation = seedVar,
            treeId = activeTreeId,
            fillBottomSoil = true,
            wallpaperStyle = activeWallpaper.styleType,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(top = 278.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Top Group-Study CTA & Compact Mode Status Pill
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color(0x9E0D1711),
                    border = BorderStroke(1.dp, Color(0x28FFFFFF)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(28.dp))
                        .clickable { onOpenGroupStudy() }
                        .testTag("focus_create_group_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Create group with friends!",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                            maxLines = 1
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color(0xFFC8D6CE),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Compact live status badge + Music indicator
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0x880D1711),
                    border = BorderStroke(0.8.dp, Color(0x22FFFFFF)),
                    modifier = Modifier.testTag("session_mode_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (focusMode == FocusMode.PLACEMENT || isStrictLockActive) Icons.Rounded.Lock else Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = if (isStrictLockActive) GoldPro else EmeraldBright,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = when {
                                isPomodoroBreakActive -> "Pomodoro Break"
                                timerProfile == TimerProfile.POMODORO -> "Pomodoro · ${activeTree.name}"
                                focusMode == FocusMode.PLACEMENT -> "Position Locked · ${activeTree.name}"
                                else -> "Deep Focus · ${activeTree.name}"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color(0xFFE6EFE9),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (activeMusic.id != "none") {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = EmeraldElectric.copy(alpha = 0.22f),
                                modifier = Modifier.clickable { activeDrawer = ActiveFocusDrawer.MUSIC }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(11.dp))
                                    Text(activeMusic.title, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = EmeraldBright, maxLines = 1)
                                }
                            }
                        }
                        if (wasRecovered && !isPomodoroBreakActive) {
                            Text("Resumed", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = EmeraldBright)
                        }
                        if (isPaused) {
                            Text("Paused", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AmberWarning)
                        }
                    }
                }
            }

            // 2. Circular Sweep Progress Arc + Luminous Timer Orb
            Box(
                modifier = Modifier.size(214.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = 6.dp.toPx()
                    val pad = strokePx / 2f + 2.dp.toPx()
                    val arcSize = Size(size.width - pad * 2f, size.height - pad * 2f)
                    val topLeft = Offset(pad, pad)

                    drawArc(
                        color = Color(0x28FFFFFF),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )

                    val sweep = (animatedArcProgress * 360f).coerceIn(0f, 360f)
                    if (sweep > 0.5f) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = if (isPomodoroBreakActive) {
                                    listOf(GoldPro, AmberWarning, GoldPro)
                                } else {
                                    listOf(EmeraldElectric, EmeraldBright, Color(0xFFB5FF9E), EmeraldElectric)
                                }
                            ),
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )

                        val tipAngleRad = ((-90f + sweep) * PI / 180.0)
                        val radius = arcSize.width / 2f
                        val cx = size.width / 2f + cos(tipAngleRad).toFloat() * radius
                        val cy = size.height / 2f + sin(tipAngleRad).toFloat() * radius
                        drawCircle(
                            color = if (isPomodoroBreakActive) GoldPro else Color(0xFFD6FFD0),
                            radius = strokePx * 0.85f,
                            center = Offset(cx, cy)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(190.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0xCC112418),
                                    Color(0xE00A150E)
                                )
                            )
                        )
                        .border(1.dp, Color(0x2EFFFFFF), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = when {
                                isPomodoroBreakActive -> "POMODORO BREAK"
                                timerProfile == TimerProfile.POMODORO -> "POMODORO"
                                focusMode == FocusMode.PLACEMENT -> "PLACEMENT"
                                else -> "DEEP FOCUS"
                            },
                            style = DotMatrixTechnicalLabelStyle.copy(fontSize = 9.5.sp, letterSpacing = 1.0.sp),
                            color = Color(0xFFB5C9BC)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = timeFormatted,
                            style = TimerDisplayStyle.copy(
                                fontSize = if (timeFormatted.length > 5) 30.sp else 42.sp
                            ),
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Elapsed $elapsedFormatted",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium, fontSize = 11.sp),
                            color = Color(0xFF9FB8A8),
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0x28FFFFFF),
                            border = BorderStroke(0.7.dp, Color(0x28FFFFFF))
                        ) {
                            Text(
                                text = when {
                                    isPomodoroBreakActive -> "Rest · $growthPercent%"
                                    isPaused -> "Paused · $growthPercent%"
                                    else -> "${liveStage.displayName} · $growthPercent%"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 11.sp),
                                color = Color(0xFFEAF6EE),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // 3. Open Tree Viewing Window (tree itself renders full-bleed edge-to-edge behind HUD!)
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )

            // 4. Mid-Bottom Transparent Ekuu Character + Tappable Motivational Speech Bubble + AI Tutor Pill
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xB3101B14),
                        border = BorderStroke(1.dp, Color(0x28FFFFFF)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                customBubbleIndex++
                                onEkuuTapSfx()
                            }
                            .testTag("ekuu_focus_bubble")
                    ) {
                        AnimatedContent(targetState = bubbleText, label = "ekuu_quote") { txt ->
                            Text(
                                text = txt,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 17.sp
                                ),
                                color = Color(0xFFEDF6F0),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = GoldPro.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, GoldPro.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenLiveTutor() }
                            .testTag("live_ai_tutor_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = "Live AI Tutor", tint = GoldPro, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("AI Tutor", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldPro)
                        }
                    }
                }

                // Transparent unclipped floating Ekuu mascot (tap to cycle cheers & SFX)
                Image(
                    painter = painterResource(id = R.drawable.ekuu_cutout_idle),
                    contentDescription = "Ekuu Focus Companion — tap for encouragement",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(72.dp)
                        .offset(y = (if (reducedMotion) 0f else ekuuBobY).dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            customBubbleIndex++
                            onEkuuTapSfx()
                        }
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 5. Bottom Regain-Inspired Utility & Pause / Stop+Resume Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Bottom-left Menu Drawer (Music, Themes, Blocked Apps)
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .background(Color(0xA6101913))
                        .border(1.dp, GlassBorderSubtle, CircleShape)
                        .clickable {
                            onEkuuTapSfx()
                            activeDrawer = ActiveFocusDrawer.STUDIO_MENU
                        }
                        .testTag("focus_studio_menu_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = "Focus Music, Themes and Blocked Apps",
                        tint = Color(0xFFE5EFE8),
                        modifier = Modifier.size(21.dp)
                    )
                }

                // Center CTA: Pause pill OR Stop Focus + Resume split pills
                if (!isPaused) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = Color(0xB30D1711),
                        border = BorderStroke(1.dp, Color(0x33FFFFFF)),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .scale(pauseScale)
                            .clip(RoundedCornerShape(28.dp))
                            .clickable(
                                interactionSource = pauseInteraction,
                                indication = androidx.compose.material3.ripple()
                            ) { onPauseClicked() }
                            .testTag("pause_resume_button")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Pause, contentDescription = "Pause", tint = Color.White, modifier = Modifier.size(19.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pause", fontWeight = FontWeight.Bold, fontSize = 15.5.sp, color = Color.White)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(26.dp),
                            color = Color(0x99261314),
                            border = BorderStroke(1.dp, Color(0x55FF6B6B)),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .clip(RoundedCornerShape(26.dp))
                                .clickable(enabled = !isStrictLockActive) { onEndSessionClicked() }
                                .testTag("end_session_button")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isStrictLockActive) Icons.Rounded.Lock else Icons.Rounded.Stop,
                                    contentDescription = "Stop Focus",
                                    tint = Color(0xFFFF8A80),
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Stop", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFFFFB4AC))
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(26.dp),
                            color = Color.White,
                            modifier = Modifier
                                .weight(1.15f)
                                .height(52.dp)
                                .clip(RoundedCornerShape(26.dp))
                                .clickable { onResumeClicked() }
                                .testTag("pause_resume_button")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Resume", tint = ObsidianInk, modifier = Modifier.size(19.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Resume", fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = ObsidianInk)
                            }
                        }
                    }
                }

                // Bottom-right End-Session / Strict Lock Shield Orb
                val lockHighlight = if (isStrictLockActive || focusMode == FocusMode.PLACEMENT) GoldPro else EmeraldElectric
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    lockHighlight.copy(alpha = 0.30f),
                                    Color(0xB30D1711)
                                )
                            )
                        )
                        .border(1.dp, lockHighlight.copy(alpha = 0.45f), CircleShape)
                        .clickable {
                            if (isStrictLockActive) {
                                onOpenBlockedApps()
                            } else {
                                onEndSessionClicked()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isStrictLockActive || focusMode == FocusMode.PLACEMENT) Icons.Rounded.Lock else Icons.Rounded.Close,
                        contentDescription = if (isStrictLockActive) "Strict Mode Locked" else "End Session",
                        tint = lockHighlight,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Studio Menu / Music / Themes Bottom Sheets & Wallpaper Preview Dialog
        when (activeDrawer) {
            ActiveFocusDrawer.STUDIO_MENU -> {
                FocusStudioMenuSheet(
                    activeMusicTitle = activeMusic.title,
                    activeThemeTitle = activeWallpaper.title,
                    blockedCount = blockedAppsCount,
                    onDismiss = { activeDrawer = ActiveFocusDrawer.NONE },
                    onOpenMusic = { activeDrawer = ActiveFocusDrawer.MUSIC },
                    onOpenThemes = { activeDrawer = ActiveFocusDrawer.THEMES },
                    onOpenBlockedApps = {
                        activeDrawer = ActiveFocusDrawer.NONE
                        onOpenBlockedApps()
                    }
                )
            }
            ActiveFocusDrawer.MUSIC -> {
                FocusMusicPickerSheet(
                    selectedTrackId = selectedMusicTrackId,
                    isProUnlocked = isProUnlocked,
                    onSelectTrack = { track ->
                        onSelectMusicTrack(track)
                        activeDrawer = ActiveFocusDrawer.NONE
                    },
                    onOpenProPaywall = {
                        activeDrawer = ActiveFocusDrawer.NONE
                        onOpenProPaywall()
                    },
                    onDismiss = { activeDrawer = ActiveFocusDrawer.NONE }
                )
            }
            ActiveFocusDrawer.THEMES -> {
                FocusThemesSheet(
                    selectedWallpaperId = selectedWallpaperId,
                    isProUnlocked = isProUnlocked,
                    onSelectWallpaper = { theme ->
                        onSelectWallpaper(theme)
                        activeDrawer = ActiveFocusDrawer.NONE
                    },
                    onPreviewWallpaper = { theme -> previewTheme = theme },
                    onDismiss = { activeDrawer = ActiveFocusDrawer.NONE }
                )
            }
            ActiveFocusDrawer.NONE -> Unit
        }

        previewTheme?.let { theme ->
            FocusThemePreviewDialog(
                theme = theme,
                isProUnlocked = isProUnlocked,
                onDismiss = { previewTheme = null },
                onApply = {
                    onSelectWallpaper(theme)
                    previewTheme = null
                    activeDrawer = ActiveFocusDrawer.NONE
                },
                onUnlockPro = {
                    previewTheme = null
                    activeDrawer = ActiveFocusDrawer.NONE
                    onOpenProPaywall()
                }
            )
        }
    }
}

internal fun formatRemainingTime(remainingSeconds: Long): String {
    val safeSeconds = remainingSeconds.coerceAtLeast(0L)
    val hours = safeSeconds / 3600
    val minutes = (safeSeconds % 3600) / 60
    val seconds = safeSeconds % 60
    return if (hours > 0) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}

