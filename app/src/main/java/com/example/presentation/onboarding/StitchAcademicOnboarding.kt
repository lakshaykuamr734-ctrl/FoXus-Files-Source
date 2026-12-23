package com.example.presentation.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.tutor.AcademicStream
import com.example.domain.tutor.CbseClassLevel
import com.example.domain.tutor.PrepTrack
import com.example.domain.tutor.StudyCurriculumCatalog
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldElectric
import com.example.ui.theme.FoxusObsidianBackdrop
import com.example.ui.theme.GradientSplitHeadline
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class StitchAcademicStage {
    CHOOSE_PREPARATION,
    CBSE_CLASS_SELECT,
    CBSE_STREAM_SELECT,
    EXAM_CONFIRMATION,
    STUDY_SPACE_READY
}

private val StitchDeepBg = Color(0xFF07100C)
private val StitchSurface = Color(0xFF0E1B14)
private val StitchCardBg = Color(0xFF12231A)
private val StitchCardSelected = Color(0xFF163224)
private val StitchBorderSubtle = Color(0xFF233D2E)
private val StitchCreamInk = Color(0xFFF3F6F1)
private val StitchMutedInk = Color(0xFF9DB2A4)
private val StitchAccentGreen = Color(0xFF8DEB75)
private val StitchAmberAccent = Color(0xFFF6C76B)

@Composable
fun StitchAcademicOnboardingFlow(
    initialTrack: PrepTrack = PrepTrack.CBSE,
    initialClass: CbseClassLevel = CbseClassLevel.CLASS_12,
    initialStream: AcademicStream = AcademicStream.COMMERCE,
    onDismissOrBack: (() -> Unit)? = null,
    onCompleted: (PrepTrack, CbseClassLevel, AcademicStream) -> Unit
) {
    var stage by remember { mutableStateOf(StitchAcademicStage.CHOOSE_PREPARATION) }
    var selectedTrack by remember(initialTrack) { mutableStateOf(initialTrack) }
    var selectedClass by remember(initialClass) { mutableStateOf(initialClass) }
    var selectedStream by remember(initialStream) { mutableStateOf(initialStream) }

    val totalDots = when (selectedTrack) {
        PrepTrack.CBSE -> if (selectedClass.requiresStream) 4 else 3
        else -> 3
    }
    val currentDotIndex = when (stage) {
        StitchAcademicStage.CHOOSE_PREPARATION -> 0
        StitchAcademicStage.CBSE_CLASS_SELECT, StitchAcademicStage.EXAM_CONFIRMATION -> 1
        StitchAcademicStage.CBSE_STREAM_SELECT -> 2
        StitchAcademicStage.STUDY_SPACE_READY -> totalDots - 1
    }

    FoxusObsidianBackdrop {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            val isTablet = maxWidth >= 600.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (isTablet) 32.dp else 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
            // Centered column capped for tablets & expansive phones
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                // Top Header Bar: Back button + Step pills + FoXus Study badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val canGoBack = stage != StitchAcademicStage.CHOOSE_PREPARATION || onDismissOrBack != null
                    if (canGoBack) {
                        IconButton(
                            onClick = {
                                when (stage) {
                                    StitchAcademicStage.CHOOSE_PREPARATION -> onDismissOrBack?.invoke()
                                    StitchAcademicStage.CBSE_CLASS_SELECT,
                                    StitchAcademicStage.EXAM_CONFIRMATION -> stage = StitchAcademicStage.CHOOSE_PREPARATION
                                    StitchAcademicStage.CBSE_STREAM_SELECT -> stage = StitchAcademicStage.CBSE_CLASS_SELECT
                                    StitchAcademicStage.STUDY_SPACE_READY -> {
                                        stage = when {
                                            selectedTrack != PrepTrack.CBSE -> StitchAcademicStage.EXAM_CONFIRMATION
                                            selectedClass.requiresStream -> StitchAcademicStage.CBSE_STREAM_SELECT
                                            else -> StitchAcademicStage.CBSE_CLASS_SELECT
                                        }
                                    }
                                }
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(StitchSurface)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = StitchCreamInk,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.size(40.dp))
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(totalDots) { idx ->
                            val isActive = idx == currentDotIndex
                            val isDone = idx < currentDotIndex
                            Box(
                                modifier = Modifier
                                    .width(if (isActive) 28.dp else 10.dp)
                                    .height(7.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isActive -> StitchAccentGreen
                                            isDone -> StitchAccentGreen.copy(alpha = 0.45f)
                                            else -> StitchBorderSubtle
                                        }
                                    )
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = StitchSurface,
                        border = BorderStroke(1.dp, StitchBorderSubtle)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = StitchAccentGreen,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "FoXus AI",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = StitchCreamInk
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                AnimatedContent(
                    targetState = stage,
                    modifier = Modifier.weight(1f),
                    transitionSpec = {
                        (slideInHorizontally(tween(260)) { it / 5 } + fadeIn(tween(220))) togetherWith
                            (slideOutHorizontally(tween(220)) { -it / 6 } + fadeOut(tween(180)))
                    },
                    label = "stitch_stage"
                ) { activeStage ->
                    when (activeStage) {
                        StitchAcademicStage.CHOOSE_PREPARATION -> {
                            ChoosePreparationStage(
                                selectedTrack = selectedTrack,
                                isTablet = isTablet,
                                onSelectTrack = { selectedTrack = it },
                                onContinue = {
                                    stage = if (selectedTrack == PrepTrack.CBSE) {
                                        StitchAcademicStage.CBSE_CLASS_SELECT
                                    } else {
                                        StitchAcademicStage.EXAM_CONFIRMATION
                                    }
                                }
                            )
                        }

                        StitchAcademicStage.CBSE_CLASS_SELECT -> {
                            CbseClassDialStage(
                                selectedClass = selectedClass,
                                isTablet = isTablet,
                                onSelectClass = { selectedClass = it },
                                onContinue = {
                                    stage = if (selectedClass.requiresStream) {
                                        StitchAcademicStage.CBSE_STREAM_SELECT
                                    } else {
                                        StitchAcademicStage.STUDY_SPACE_READY
                                    }
                                }
                            )
                        }

                        StitchAcademicStage.CBSE_STREAM_SELECT -> {
                            CbseStreamStage(
                                selectedClass = selectedClass,
                                selectedStream = selectedStream,
                                isTablet = isTablet,
                                onSelectStream = { selectedStream = it },
                                onContinue = { stage = StitchAcademicStage.STUDY_SPACE_READY }
                            )
                        }

                        StitchAcademicStage.EXAM_CONFIRMATION -> {
                            ExamConfirmationStage(
                                track = selectedTrack,
                                onConfirm = { stage = StitchAcademicStage.STUDY_SPACE_READY }
                            )
                        }

                        StitchAcademicStage.STUDY_SPACE_READY -> {
                            StudySpaceReadyStage(
                                track = selectedTrack,
                                classLevel = selectedClass,
                                stream = selectedStream,
                                onStart = { onCompleted(selectedTrack, selectedClass, selectedStream) }
                            )
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun ChoosePreparationStage(
    selectedTrack: PrepTrack,
    isTablet: Boolean,
    onSelectTrack: (PrepTrack) -> Unit,
    onContinue: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GradientSplitHeadline(
                boldPart = "Which preparation\n",
                regularPart = "are you doing?",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = if (isTablet) 32.sp else 28.sp,
                    lineHeight = if (isTablet) 38.sp else 34.sp,
                    letterSpacing = (-0.75).sp
                )
            )
            Text(
                text = "Choose your active goal so your Focus AI Tutor loads exact NCERT / entrance books, chapters & visual notes.",
                style = MaterialTheme.typography.bodyMedium,
                color = StitchMutedInk,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            val tracks = PrepTrack.entries
            if (isTablet) {
                // 2x2 grid on tablets
                for (rowIdx in tracks.indices step 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PrepTrackCard(
                            track = tracks[rowIdx],
                            selected = selectedTrack == tracks[rowIdx],
                            modifier = Modifier.weight(1f),
                            onClick = { onSelectTrack(tracks[rowIdx]) }
                        )
                        if (rowIdx + 1 < tracks.size) {
                            PrepTrackCard(
                                track = tracks[rowIdx + 1],
                                selected = selectedTrack == tracks[rowIdx + 1],
                                modifier = Modifier.weight(1f),
                                onClick = { onSelectTrack(tracks[rowIdx + 1]) }
                            )
                        }
                    }
                }
            } else {
                tracks.forEach { track ->
                    PrepTrackCard(
                        track = track,
                        selected = selectedTrack == track,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onSelectTrack(track) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        StitchPrimaryCtaButton(
            label = if (selectedTrack == PrepTrack.CBSE) "Select CBSE Class" else "Continue with ${selectedTrack.title}",
            onClick = onContinue
        )
        Spacer(modifier = Modifier.height(14.dp))
    }
}

@Composable
private fun PrepTrackCard(
    track: PrepTrack,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val sealRes = when (track) {
        PrepTrack.NEET -> R.drawable.stitch_neet_seal
        PrepTrack.JEE -> R.drawable.stitch_jee_seal
        PrepTrack.CBSE -> R.drawable.stitch_cbse_seal
        PrepTrack.CUET -> R.drawable.stitch_cuet_seal
    }
    val cardBg by animateColorAsState(
        targetValue = if (selected) StitchCardSelected else StitchCardBg,
        label = "track_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) StitchAccentGreen else StitchBorderSubtle,
        label = "track_border"
    )

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = cardBg,
        border = BorderStroke(if (selected) 1.75.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF0A140F),
                border = BorderStroke(1.dp, borderColor.copy(alpha = 0.4f)),
                modifier = Modifier.size(56.dp)
            ) {
                Image(
                    painter = painterResource(id = sealRes),
                    contentDescription = track.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = track.title,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = StitchCreamInk
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (selected) StitchAccentGreen.copy(alpha = 0.18f) else Color(0xFF1A2F24)
                    ) {
                        Text(
                            text = track.badge,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) StitchAccentGreen else StitchMutedInk,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = track.subtitle,
                    fontSize = 12.5.sp,
                    color = StitchMutedInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = track.coreSubjectsLine,
                    fontSize = 11.sp,
                    color = if (selected) StitchAccentGreen.copy(alpha = 0.9f) else StitchMutedInk.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (selected) StitchAccentGreen else Color.Transparent)
                    .then(
                        if (!selected) Modifier.background(StitchBorderSubtle.copy(alpha = 0.45f))
                        else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = ObsidianInk,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CbseClassDialStage(
    selectedClass: CbseClassLevel,
    isTablet: Boolean,
    onSelectClass: (CbseClassLevel) -> Unit,
    onContinue: () -> Unit
) {
    val classes = CbseClassLevel.entries
    val selectedIdx = classes.indexOf(selectedClass).coerceAtLeast(0)
    // Quadrant angles: IX = -135 deg, X = -45 deg, XI = +45 deg, XII = +135 deg
    val dialAngles = remember { listOf(-135f, -45f, 45f, 135f) }
    val animatedNeedleAngle by animateFloatAsState(
        targetValue = dialAngles[selectedIdx],
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "cbse_dial_needle"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                GradientSplitHeadline(
                    boldPart = "Lock in ",
                    regularPart = "your class",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = if (isTablet) 30.sp else 26.sp,
                        lineHeight = 32.sp,
                        letterSpacing = (-0.65).sp
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Rotate the dial or tap your class card below to load your exact NCERT books.",
                    style = MaterialTheme.typography.bodySmall,
                    color = StitchMutedInk
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Precision circular dial inspired by Stitch Screen 2
            Box(
                modifier = Modifier
                    .size(if (isTablet) 216.dp else 188.dp)
                    .pointerInput(Unit) {
                        detectTapGestures { tapOffset ->
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val dx = tapOffset.x - cx
                            val dy = tapOffset.y - cy
                            val rawDeg = (atan2(dy.toDouble(), dx.toDouble()) * 180.0 / PI).toFloat()
                            val chosen = when {
                                rawDeg < -90f -> CbseClassLevel.CLASS_9
                                rawDeg < 0f -> CbseClassLevel.CLASS_10
                                rawDeg < 90f -> CbseClassLevel.CLASS_11
                                else -> CbseClassLevel.CLASS_12
                            }
                            onSelectClass(chosen)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val c = center
                    val outerR = size.minDimension * 0.44f
                    val innerR = size.minDimension * 0.30f

                    // Outer dark brushed ring
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color(0xFF193527), Color(0xFF0A1510)),
                            center = c,
                            radius = outerR * 1.15f
                        ),
                        radius = outerR,
                        center = c
                    )
                    drawCircle(
                        color = StitchBorderSubtle,
                        radius = outerR,
                        center = c,
                        style = Stroke(width = 2.dp.toPx())
                    )

                    // Tick marks around circumference
                    for (deg in 0 until 360 step 15) {
                        val rad = Math.toRadians(deg.toDouble())
                        val isMajor = deg % 90 == 45
                        val r1 = outerR * (if (isMajor) 0.80f else 0.88f)
                        val r2 = outerR * 0.96f
                        drawLine(
                            color = if (isMajor) StitchAccentGreen.copy(alpha = 0.85f) else StitchMutedInk.copy(alpha = 0.3f),
                            start = Offset(c.x + (r1 * cos(rad)).toFloat(), c.y + (r1 * sin(rad)).toFloat()),
                            end = Offset(c.x + (r2 * cos(rad)).toFloat(), c.y + (r2 * sin(rad)).toFloat()),
                            strokeWidth = if (isMajor) 2.5.dp.toPx() else 1.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    // Active sweep arc & glowing knob
                    val rad = Math.toRadians(animatedNeedleAngle.toDouble())
                    val knobCenter = Offset(
                        x = c.x + (outerR * 0.72f * cos(rad)).toFloat(),
                        y = c.y + (outerR * 0.72f * sin(rad)).toFloat()
                    )
                    drawLine(
                        color = StitchAccentGreen.copy(alpha = 0.5f),
                        start = c,
                        end = knobCenter,
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = StitchAccentGreen.copy(alpha = 0.25f),
                        radius = 16.dp.toPx(),
                        center = knobCenter
                    )
                    drawCircle(
                        color = StitchAccentGreen,
                        radius = 8.dp.toPx(),
                        center = knobCenter
                    )

                    // Center recessed medallion
                    drawCircle(
                        color = Color(0xFF0A140F),
                        radius = innerR,
                        center = c
                    )
                    drawCircle(
                        color = StitchAccentGreen.copy(alpha = 0.45f),
                        radius = innerR,
                        center = c,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = selectedClass.shortNum,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 36.sp,
                        color = StitchCreamInk
                    )
                    Text(
                        text = "CLASS ${selectedClass.roman}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = StitchAccentGreen
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Four distinct boxes for Class 9, 10, 11, 12 (explicitly requested by user!)
            val rowModifier = Modifier.fillMaxWidth()
            Row(
                modifier = rowModifier,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                classes.forEach { cls ->
                    val isSel = cls == selectedClass
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectClass(cls) },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSel) StitchCardSelected else StitchCardBg,
                        border = BorderStroke(if (isSel) 1.6.dp else 1.dp, if (isSel) StitchAccentGreen else StitchBorderSubtle)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = cls.title,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (isTablet) 14.sp else 13.sp,
                                color = if (isSel) StitchAccentGreen else StitchCreamInk
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = cls.tag,
                                fontSize = 10.sp,
                                color = StitchMutedInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Class Blueprint Preview Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = StitchSurface,
                border = BorderStroke(1.dp, StitchBorderSubtle)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = selectedClass.blueprintTitle,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = StitchCreamInk
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = StitchAccentGreen.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = selectedClass.blueprintBadge,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = StitchAccentGreen,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = selectedClass.blueprintDesc,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        color = StitchMutedInk
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        StitchPrimaryCtaButton(
            label = if (selectedClass.requiresStream) "Choose Your Stream" else "Prepare Study Space",
            onClick = onContinue
        )
        Spacer(modifier = Modifier.height(14.dp))
    }
}

@Composable
private fun CbseStreamStage(
    selectedClass: CbseClassLevel,
    selectedStream: AcademicStream,
    isTablet: Boolean,
    onSelectStream: (AcademicStream) -> Unit,
    onContinue: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = StitchAccentGreen.copy(alpha = 0.14f)
            ) {
                Text(
                    text = "${selectedClass.title} · Senior Secondary Stream",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = StitchAccentGreen,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }

            GradientSplitHeadline(
                boldPart = "Choose ",
                regularPart = "your stream",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = if (isTablet) 30.sp else 27.sp,
                    lineHeight = 33.sp,
                    letterSpacing = (-0.65).sp
                )
            )
            Text(
                text = "Your AI Tutor will separate each subject by its official NCERT books (for example, Economics -> Macroeconomics & Indian Economic Development).",
                style = MaterialTheme.typography.bodySmall,
                color = StitchMutedInk,
                lineHeight = 19.sp
            )

            AcademicStream.entries.forEach { stream ->
                val isSel = stream == selectedStream
                val streamIcon = when (stream) {
                    AcademicStream.COMMERCE -> Icons.Rounded.AccountBalance
                    AcademicStream.SCIENCE -> Icons.Rounded.Science
                    AcademicStream.ARTS -> Icons.Rounded.Palette
                }
                val subjects = remember(selectedClass, stream) {
                    StudyCurriculumCatalog.getSubjectsFor(PrepTrack.CBSE, selectedClass, stream)
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onSelectStream(stream) },
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSel) StitchCardSelected else StitchCardBg,
                    border = BorderStroke(if (isSel) 1.75.dp else 1.dp, if (isSel) StitchAccentGreen else StitchBorderSubtle)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSel) StitchAccentGreen.copy(alpha = 0.18f) else Color(0xFF0A1510),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = streamIcon,
                                        contentDescription = null,
                                        tint = if (isSel) StitchAccentGreen else StitchMutedInk,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stream.title,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = StitchCreamInk
                                )
                                Text(
                                    text = stream.subtitle,
                                    fontSize = 12.sp,
                                    color = StitchMutedInk
                                )
                            }
                            if (isSel) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = StitchAccentGreen,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            subjects.take(3).forEach { subj ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFF0B1711)
                                ) {
                                    Text(
                                        text = "${subj.name} (${subj.books.size} books)",
                                        fontSize = 10.5.sp,
                                        color = if (isSel) StitchCreamInk else StitchMutedInk,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        StitchPrimaryCtaButton(
            label = "Continue with ${selectedStream.shortTitle}",
            onClick = onContinue
        )
        Spacer(modifier = Modifier.height(14.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExamConfirmationStage(
    track: PrepTrack,
    onConfirm: () -> Unit
) {
    val sealRes = when (track) {
        PrepTrack.NEET -> R.drawable.stitch_neet_seal
        PrepTrack.JEE -> R.drawable.stitch_jee_seal
        PrepTrack.CBSE -> R.drawable.stitch_cbse_seal
        PrepTrack.CUET -> R.drawable.stitch_cuet_seal
    }
    val subjects = remember(track) {
        StudyCurriculumCatalog.getSubjectsFor(track, CbseClassLevel.CLASS_12, AcademicStream.COMMERCE)
    }

    val floatAnim = rememberInfiniteTransition(label = "sticker_float")
    val bob by floatAnim.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bob"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Hero Seal + Floating Stitch Stickers
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.stitch_headphones),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset { IntOffset(16.dp.roundToPx(), (8.dp.roundToPx() + bob.roundToInt())) }
                        .size(64.dp)
                        .graphicsLayer { rotationZ = -10f }
                )
                Image(
                    painter = painterResource(id = R.drawable.stitch_coffee_mug),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset { IntOffset((-16).dp.roundToPx(), (16.dp.roundToPx() - bob.roundToInt())) }
                        .size(58.dp)
                        .graphicsLayer { rotationZ = 12f }
                )
                Image(
                    painter = painterResource(id = R.drawable.stitch_notebook),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset { IntOffset((-20).dp.roundToPx(), ((-4).dp.roundToPx() + bob.roundToInt())) }
                        .size(60.dp)
                        .graphicsLayer { rotationZ = 8f }
                )

                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = StitchCardSelected,
                    border = BorderStroke(2.dp, StitchAccentGreen),
                    modifier = Modifier.size(132.dp)
                ) {
                    Image(
                        painter = painterResource(id = sealRes),
                        contentDescription = track.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp)
                            .clip(RoundedCornerShape(20.dp))
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = CircleShape,
                color = StitchAccentGreen.copy(alpha = 0.16f)
            ) {
                Text(
                    text = "${track.title} TRACK LOCKED IN",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = StitchAccentGreen,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            val (confirmBold, confirmReg) = when (track) {
                PrepTrack.NEET -> "Precision " to "Medical Prep"
                PrepTrack.JEE -> "High-Rank " to "JEE Blueprint"
                PrepTrack.CUET -> "Central " to "University UG Ready"
                PrepTrack.CBSE -> "CBSE " to "Board Mastery"
            }
            GradientSplitHeadline(
                boldPart = confirmBold,
                regularPart = confirmReg,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 26.sp,
                    lineHeight = 32.sp,
                    letterSpacing = (-0.6).sp
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Your Live AI Tutor will exclusively show ${track.title} books, visual diagram sheets, formulas & high-yield PYQ quizzes during every focus session.",
                fontSize = 13.sp,
                color = StitchMutedInk,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                subjects.forEach { subj ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = StitchCardBg,
                        border = BorderStroke(1.dp, StitchBorderSubtle)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = null,
                                tint = StitchAccentGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${subj.name} · ${subj.books.size} books",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = StitchCreamInk
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        StitchPrimaryCtaButton(
            label = "Confirm ${track.title} & Continue",
            onClick = onConfirm
        )
        Spacer(modifier = Modifier.height(14.dp))
    }
}

@Composable
private fun StudySpaceReadyStage(
    track: PrepTrack,
    classLevel: CbseClassLevel,
    stream: AcademicStream,
    onStart: () -> Unit
) {
    val subjects = remember(track, classLevel, stream) {
        StudyCurriculumCatalog.getSubjectsFor(track, classLevel, stream)
    }
    val totalBooks = remember(subjects) { subjects.sumOf { it.books.size } }
    val totalChapters = remember(subjects) { subjects.sumOf { s -> s.books.sumOf { it.chapters.size } } }
    val trackDisplay = when {
        track != PrepTrack.CBSE -> "${track.title} (${track.badge})"
        classLevel.requiresStream -> "CBSE · ${classLevel.title} · ${stream.shortTitle}"
        else -> "CBSE · ${classLevel.title}"
    }

    val spinAnim = rememberInfiniteTransition(label = "ready_glow")
    val pulse by spinAnim.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.stitch_headphones),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = 24.dp, y = (-12).dp)
                        .size(58.dp)
                )
                Image(
                    painter = painterResource(id = R.drawable.stitch_coffee_mug),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .offset(x = (-24).dp, y = 14.dp)
                        .size(54.dp)
                )

                Surface(
                    shape = CircleShape,
                    color = StitchAccentGreen.copy(alpha = 0.18f),
                    border = BorderStroke(2.dp, StitchAccentGreen),
                    modifier = Modifier
                        .size(96.dp)
                        .graphicsLayer {
                            scaleX = pulse
                            scaleY = pulse
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.School,
                            contentDescription = null,
                            tint = StitchAccentGreen,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            GradientSplitHeadline(
                boldPart = "Your study space\n",
                regularPart = "is ready.",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 28.sp,
                    lineHeight = 34.sp,
                    letterSpacing = (-0.7).sp
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Instant book-by-book visual infographic notes are preloaded offline — zero waiting, zero errors.",
                fontSize = 13.sp,
                color = StitchMutedInk,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 14.dp)
            )

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = StitchCardBg,
                border = BorderStroke(1.2.dp, StitchBorderSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ACTIVE ACADEMIC TRACK",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = StitchAccentGreen
                        )
                        Text(
                            text = "${subjects.size} Subjects · $totalBooks Books",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StitchAmberAccent
                        )
                    }

                    Text(
                        text = trackDisplay,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = StitchCreamInk
                    )

                    subjects.take(4).forEach { subj ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = StitchAccentGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${subj.name}: ${subj.books.joinToString(" · ") { it.shortLabel }}",
                                fontSize = 12.5.sp,
                                color = StitchCreamInk.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF0A140F),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Preloaded Visual Chapters & MCQs",
                                fontSize = 11.5.sp,
                                color = StitchMutedInk
                            )
                            Text(
                                text = "$totalChapters Ready",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = StitchAccentGreen
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        StitchPrimaryCtaButton(
            label = "Enter Study Forest",
            onClick = onStart
        )
        Spacer(modifier = Modifier.height(14.dp))
    }
}

@Composable
private fun StitchPrimaryCtaButton(
    label: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = StitchCreamInk,
            contentColor = ObsidianInk
        )
    ) {
        Text(
            text = label,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.5.sp
        )
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
    }
}
