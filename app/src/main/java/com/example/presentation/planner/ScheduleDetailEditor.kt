package com.example.presentation.planner

import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.blocking.BlockerPrefsStore
import com.example.data.local.entity.FocusScheduleEntity
import com.example.domain.blocking.BlockerConfig
import com.example.presentation.blocks.ProFeatureShowcaseSheet
import com.example.ui.theme.AppBrandIcon
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldPillSwitch
import com.example.ui.theme.GoldPro
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.PureWhiteCta
import com.example.ui.theme.RedInterrupted
import com.example.R
import java.util.Locale

@Composable
internal fun RegainScheduleDetailScreen(
    initialSchedule: FocusScheduleEntity?,
    isProUnlocked: Boolean,
    onDismiss: () -> Unit,
    onSave: (FocusScheduleEntity) -> Unit,
    onDelete: ((FocusScheduleEntity) -> Unit)? = null,
    onStartNow: ((FocusScheduleEntity) -> Unit)? = null,
    onOpenBlockedAppsManager: () -> Unit = {},
    onOpenProPaywall: () -> Unit = {}
) {
    val context = LocalContext.current
    val runtimeSnapshot by BlockerPrefsStore.runtimeFlow.collectAsStateWithLifecycle()
    val blockedApps = runtimeSnapshot.config.blockedAppPackages

    var title by remember { mutableStateOf(initialSchedule?.title ?: "Morning Study") }
    var isEditingTitle by remember { mutableStateOf(false) }

    var fromHour by remember { mutableIntStateOf(initialSchedule?.startHour ?: 6) }
    var fromMinute by remember { mutableIntStateOf(initialSchedule?.startMinute ?: 0) }
    var durationMinutes by remember { mutableIntStateOf((initialSchedule?.durationMinutes ?: 120).coerceIn(5, 720)) }

    val initialEndTotal = ((fromHour * 60 + fromMinute + durationMinutes) % 1440)
    var toHour by remember { mutableIntStateOf(initialEndTotal / 60) }
    var toMinute by remember { mutableIntStateOf(initialEndTotal % 60) }

    val dayKeys = remember { listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun") }
    val dayLetters = remember { listOf("M", "T", "W", "T", "F", "S", "S") }
    var selectedDays by remember {
        mutableStateOf(
            initialSchedule?.daysOfWeek?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() }?.toSet()
                ?: setOf("Mon", "Tue", "Wed", "Thu", "Fri")
        )
    }

    var alarmReminderEnabled by remember { mutableStateOf(initialSchedule?.isEnabled ?: true) }
    var breakPreset by remember {
        mutableStateOf(
            if (initialSchedule?.timerProfile == "POMODORO") "5 min · 5 breaks" else "No breaks"
        )
    }
    var ultraFocusEnabled by remember {
        mutableStateOf(initialSchedule?.mode == "STRICT_LOCK")
    }
    var showBreaksPicker by remember { mutableStateOf(false) }
    var showReminderThemePicker by remember { mutableStateOf(false) }
    var selectedReminderQuoteIdx by remember { mutableIntStateOf(0) }
    var showProCarouselSheet by remember { mutableStateOf(false) }

    val reminderQuotes = remember {
        listOf(
            "Keep going,\nyou'll soon\nmake it",
            "Deep focus\nunlocks your\nfuture",
            "Stay calm,\nfinish this\nchapter"
        )
    }

    fun recomputeDuration(fH: Int, fM: Int, tH: Int, tM: Int): Int {
        val startTotal = fH * 60 + fM
        val endTotal = tH * 60 + tM
        val diff = if (endTotal > startTotal) endTotal - startTotal else (1440 - startTotal) + endTotal
        return diff.coerceIn(5, 720)
    }

    fun format12h(h24: Int, m: Int): String {
        val amPm = if (h24 < 12) "AM" else "PM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return String.format(Locale.US, "%02d:%02d %s", h12, m, amPm)
    }

    fun pickFromTime() {
        TimePickerDialog(
            context,
            { _, h, m ->
                fromHour = h
                fromMinute = m
                durationMinutes = recomputeDuration(fromHour, fromMinute, toHour, toMinute)
            },
            fromHour,
            fromMinute,
            false
        ).show()
    }

    fun pickToTime() {
        TimePickerDialog(
            context,
            { _, h, m ->
                toHour = h
                toMinute = m
                durationMinutes = recomputeDuration(fromHour, fromMinute, toHour, toMinute)
            },
            toHour,
            toMinute,
            false
        ).show()
    }

    fun buildEditedEntity(): FocusScheduleEntity = FocusScheduleEntity(
        id = initialSchedule?.id ?: 0L,
        title = title.trim().ifBlank { "Morning Study" },
        subjectTag = initialSchedule?.subjectTag ?: "Deep Study",
        startHour = fromHour,
        startMinute = fromMinute,
        durationMinutes = durationMinutes.coerceIn(5, 720),
        daysOfWeek = dayKeys.filter { selectedDays.contains(it) }.joinToString(",").ifBlank { "Mon,Tue,Wed,Thu,Fri" },
        scheduledDateKey = initialSchedule?.scheduledDateKey ?: "",
        mode = if (ultraFocusEnabled) "STRICT_LOCK" else (initialSchedule?.mode ?: "PLACEMENT"),
        timerProfile = if (breakPreset.startsWith("No")) "STANDARD" else "POMODORO",
        isEnabled = alarmReminderEnabled,
        createdAt = initialSchedule?.createdAt ?: System.currentTimeMillis()
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF0A0D0B)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                // Header: < Morning Study ✏️   [Play] [Delete]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                        if (isEditingTitle) {
                            BasicTextField(
                                value = title,
                                onValueChange = { title = it },
                                singleLine = true,
                                cursorBrush = SolidColor(EmeraldBright),
                                textStyle = TextStyle(
                                    color = Color.White,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp)
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { isEditingTitle = true }
                                    .padding(horizontal = 4.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = title.ifBlank { "Morning Study" },
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 19.sp
                                    ),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Edit Schedule Name",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (initialSchedule != null && onStartNow != null) {
                            IconButton(
                                onClick = { onStartNow(buildEditedEntity()) }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "Start Now",
                                    tint = EmeraldBright
                                )
                            }
                        }
                        if (initialSchedule != null && onDelete != null) {
                            IconButton(
                                onClick = { onDelete(initialSchedule) }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete Schedule",
                                    tint = RedInterrupted
                                )
                            }
                        }
                    }
                }

                // Body content matching Screenshot 2
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Card 1: From / To + Active days
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0xFF151816),
                        border = BorderStroke(1.dp, Color(0x14FFFFFF)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Left vertical timeline dots & dashed connector
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.width(18.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF8C948E))
                                    )
                                    Canvas(
                                        modifier = Modifier
                                            .width(2.dp)
                                            .height(34.dp)
                                    ) {
                                        drawLine(
                                            color = Color(0xFF606863),
                                            start = Offset(size.width / 2f, 2f),
                                            end = Offset(size.width / 2f, size.height - 2f),
                                            strokeWidth = 2.5f,
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .border(1.5.dp, Color(0xFF8C948E), CircleShape)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "From",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color(0xFF8C948E)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(18.dp),
                                            color = Color(0xFF202422),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(18.dp))
                                                .clickable { pickFromTime() }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = format12h(fromHour, fromMinute),
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                                    color = Color.White
                                                )
                                                Icon(
                                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                                    contentDescription = "Pick start time",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "To",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color(0xFF8C948E)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(18.dp),
                                            color = Color(0xFF202422),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(18.dp))
                                                .clickable { pickToTime() }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = format12h(toHour, toMinute),
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                                    color = Color.White
                                                )
                                                Icon(
                                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                                    contentDescription = "Pick end time",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = Color(0x16FFFFFF), thickness = 0.8.dp)

                            Text(
                                text = "Active days",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                dayKeys.forEachIndexed { idx, key ->
                                    val selected = key in selectedDays
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(if (selected) Color(0xFF254729) else Color(0xFF202422))
                                            .clickable {
                                                selectedDays = if (selected && selectedDays.size > 1) {
                                                    selectedDays - key
                                                } else {
                                                    selectedDays + key
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = dayLetters[idx],
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.sp
                                            ),
                                            color = if (selected) EmeraldBright else Color(0xFF8C948E)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Card 2: Alarm Reminder with mini preview card + Change link + Toggle switch
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0xFF151816),
                        border = BorderStroke(1.dp, Color(0x14FFFFFF)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                // Mini illustrated motivational preview card matching Screenshot 2
                                Box(
                                    modifier = Modifier
                                        .width(42.dp)
                                        .height(60.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF1B3420))
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.wallpaper_green_hills),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .width(20.dp)
                                            .height(60.dp)
                                            .background(Color(0xFFD66A2D))
                                    )
                                    Text(
                                        text = reminderQuotes[selectedReminderQuoteIdx],
                                        color = Color(0xFF1A140E),
                                        fontSize = 5.sp,
                                        lineHeight = 6.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .padding(horizontal = 4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Alarm Reminder",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 16.sp
                                        ),
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Change",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Medium,
                                            textDecoration = TextDecoration.Underline
                                        ),
                                        color = Color(0xFF8C948E),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable { showReminderThemePicker = true }
                                    )
                                }
                            }

                            EmeraldPillSwitch(
                                checked = alarmReminderEnabled,
                                onCheckedChange = { alarmReminderEnabled = it }
                            )
                        }
                    }

                    // Card 3: Breaks selector row
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF151816),
                        border = BorderStroke(1.dp, Color(0x14FFFFFF)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { showBreaksPicker = true }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Breaks",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp
                                ),
                                color = Color.White
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = breakPreset,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF9EA7A1)
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = Color(0xFF9EA7A1),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Bottom 2-column square feature cards (Blocked apps vs Yellow PRO Ultra focus) matching Screenshot 2
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Left card: Blocked apps
                        val displayPkgs = remember(blockedApps) {
                            val list = blockedApps.take(3)
                            if (list.isNotEmpty()) list else listOf(
                                BlockerConfig.PKG_YOUTUBE,
                                "com.android.chrome",
                                BlockerConfig.PKG_INSTAGRAM
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color(0xFF121C14),
                            border = BorderStroke(1.dp, Color(0x283A6340)),
                            modifier = Modifier
                                .weight(1f)
                                .height(152.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .clickable {
                                    onSave(buildEditedEntity())
                                    onOpenBlockedAppsManager()
                                }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color(0xFF162418), Color(0xFF0E1510))
                                        )
                                    )
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = EmeraldBright.copy(alpha = 0.2f),
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Shield,
                                                contentDescription = null,
                                                tint = EmeraldBright,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = Color(0xFF8C948E),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    // Overlapping app icons
                                    Box(modifier = Modifier.width(68.dp).height(26.dp)) {
                                        displayPkgs.forEachIndexed { idx, pkg ->
                                            Box(
                                                modifier = Modifier
                                                    .offset(x = (idx * 18).dp)
                                                    .size(26.dp)
                                                    .clip(CircleShape)
                                                    .border(1.5.dp, Color(0xFF162418), CircleShape)
                                            ) {
                                                AppBrandIcon(
                                                    packageName = pkg,
                                                    fallbackLabel = "App",
                                                    size = 26.dp,
                                                    preferBrandedVector = true
                                                )
                                            }
                                        }
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFF1C2C1F)
                                    ) {
                                        Text(
                                            text = "${blockedApps.size} apps",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = EmeraldBright,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Text(
                                        text = "Blocked apps",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        ),
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        // Right card: Bright Yellow PRO Ultra focus card matching Screenshot 2
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color(0xFFF8DC53),
                            border = if (ultraFocusEnabled) BorderStroke(2.dp, Color.White) else null,
                            modifier = Modifier
                                .weight(1f)
                                .height(152.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .clickable {
                                    if (isProUnlocked) {
                                        ultraFocusEnabled = !ultraFocusEnabled
                                        Toast.makeText(
                                            context,
                                            if (ultraFocusEnabled) "Ultra focus armed for this schedule" else "Ultra focus disabled",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        showProCarouselSheet = true
                                    }
                                }
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                // Subtle large lightning watermark on right side matching Screenshot 2
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = Color(0xFFEBCC3F),
                                    modifier = Modifier
                                        .size(116.dp)
                                        .align(Alignment.BottomEnd)
                                        .offset(x = 18.dp, y = 14.dp)
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = ObsidianInk
                                    ) {
                                        Text(
                                            text = if (ultraFocusEnabled && isProUnlocked) "ULTRA ON" else "PRO",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 11.sp
                                            ),
                                            color = GoldPro,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "Ultra focus",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 17.sp
                                            ),
                                            color = ObsidianInk
                                        )
                                        Text(
                                            text = "Achieve non stop focus",
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                            color = Color(0xFF3E3610),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                }

                // Bottom wide white Save CTA matching Screenshot 2
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Button(
                        onClick = { onSave(buildEditedEntity()) },
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PureWhiteCta,
                            contentColor = ObsidianInk
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        Text(
                            text = "Save",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = ObsidianInk
                        )
                    }
                }
            }
        }
    }

    if (showBreaksPicker) {
        val options = listOf("No breaks", "5 min · 2 breaks", "5 min · 5 breaks", "10 min · 3 breaks")
        AlertDialog(
            onDismissRequest = { showBreaksPicker = false },
            containerColor = Color(0xFF151816),
            title = { Text("Schedule Breaks", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    options.forEach { opt ->
                        val active = breakPreset == opt
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) Color(0xFF213726) else Color(0xFF1D211E),
                            border = BorderStroke(1.dp, if (active) EmeraldBright else Color(0x16FFFFFF)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    breakPreset = opt
                                    showBreaksPicker = false
                                }
                        ) {
                            Text(
                                text = opt,
                                color = if (active) EmeraldBright else Color.White,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBreaksPicker = false }) {
                    Text("Close", color = EmeraldBright)
                }
            }
        )
    }

    if (showReminderThemePicker) {
        AlertDialog(
            onDismissRequest = { showReminderThemePicker = false },
            containerColor = Color(0xFF151816),
            title = { Text("Alarm Reminder Card", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    reminderQuotes.forEachIndexed { idx, q ->
                        val active = idx == selectedReminderQuoteIdx
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) Color(0xFF213726) else Color(0xFF1D211E),
                            border = BorderStroke(1.dp, if (active) EmeraldBright else Color(0x16FFFFFF)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    selectedReminderQuoteIdx = idx
                                    showReminderThemePicker = false
                                }
                        ) {
                            Text(
                                text = q.replace("\n", " "),
                                color = if (active) EmeraldBright else Color.White,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showReminderThemePicker = false }) {
                    Text("Close", color = EmeraldBright)
                }
            }
        )
    }

    if (showProCarouselSheet) {
        ProFeatureShowcaseSheet(
            initialPage = 5,
            onDismiss = { showProCarouselSheet = false },
            onUpgradeClick = onOpenProPaywall
        )
    }
}
