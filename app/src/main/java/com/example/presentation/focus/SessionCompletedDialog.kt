package com.example.presentation.focus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.presentation.SessionCompletedResult
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.PureWhiteCta
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun SessionCompletedDialog(
    result: SessionCompletedResult,
    onDismiss: () -> Unit,
    onStartPomodoroBreak: () -> Unit = {},
    onViewInMyForest: () -> Unit = {},
    onSaveSession: (title: String, notes: String, tag: String, isProductive: Boolean, openCameraAfterSave: Boolean) -> Unit = { _, _, _, _, _ -> onDismiss() }
) {
    val defaultTitle = remember(result.session.endTime) {
        val hour = Calendar.getInstance().apply { timeInMillis = result.session.endTime }.get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Morning session"
            hour < 17 -> "Afternoon session"
            else -> "Evening session"
        }
    }
    var sessionTitle by remember(result.session.id) { mutableStateOf(defaultTitle) }
    var sessionNotes by remember(result.session.id) { mutableStateOf(result.session.note) }
    var selectedTag by remember(result.session.id) { mutableStateOf("Study") }
    var isProductive by remember(result.session.id) { mutableStateOf(true) }
    var captureStampAfterSave by remember(result.session.id) { mutableStateOf(false) }
    var showTagPicker by remember(result.session.id) { mutableStateOf(false) }

    val tags = remember { listOf("Study", "Exam Prep", "Math", "Science", "Coding", "Reading", "Work") }
    val timeRangeText = remember(result.session.startTime, result.session.endTime) {
        val fmt = SimpleDateFormat("h:mm a", Locale.getDefault())
        val s = fmt.format(Date(result.session.startTime))
        val e = fmt.format(Date(result.session.endTime))
        "$s - $e"
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .testTag("session_completed_dialog"),
            shape = RoundedCornerShape(30.dp),
            color = Color(0xFF0C0F0D),
            border = BorderStroke(1.dp, Color(0x1CFFFFFF))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Total focus",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF8C9790)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${result.session.plannedDurationMinutes}m",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 38.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.8).sp
                    ),
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = timeRangeText,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF8C9790)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Subtle inline species & XP pill
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF142119),
                    border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onViewInMyForest() }
                        .testTag("return_to_forest_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Eco, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(14.dp))
                        Text(
                            text = "${result.tree.species} · +${result.earnedXP} XP",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = EmeraldBright
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Clean Productive / Distracting toggle tiles (Regain style)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SessionQualityTile(
                        label = "Productive",
                        dotColor = EmeraldBright,
                        selected = isProductive,
                        onClick = { isProductive = true },
                        modifier = Modifier.weight(1f)
                    )
                    SessionQualityTile(
                        label = "Distracting",
                        dotColor = AmberWarning,
                        selected = !isProductive,
                        onClick = { isProductive = false },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Sleek borderless grouped rows (no noisy text field boxes)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF131614),
                    border = BorderStroke(1.dp, Color(0x16FFFFFF)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Title input row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WbSunny,
                                contentDescription = null,
                                tint = Color(0xFFFFCA58),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            BasicTextField(
                                value = sessionTitle,
                                onValueChange = { sessionTitle = it },
                                singleLine = true,
                                cursorBrush = SolidColor(EmeraldBright),
                                textStyle = TextStyle(
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                decorationBox = { inner ->
                                    if (sessionTitle.isEmpty()) {
                                        Text("Session title", color = Color(0xFF6B756F), fontSize = 15.sp)
                                    }
                                    inner()
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        HorizontalDivider(color = Color(0x12FFFFFF), thickness = 0.7.dp, modifier = Modifier.padding(horizontal = 16.dp))

                        // Notes input row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Notes,
                                contentDescription = null,
                                tint = Color(0xFF8C9790),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            BasicTextField(
                                value = sessionNotes,
                                onValueChange = { sessionNotes = it },
                                singleLine = false,
                                maxLines = 3,
                                cursorBrush = SolidColor(EmeraldBright),
                                textStyle = TextStyle(
                                    color = Color(0xFFE1E8E3),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Normal
                                ),
                                decorationBox = { inner ->
                                    if (sessionNotes.isEmpty()) {
                                        Text("Notes", color = Color(0xFF6B756F), fontSize = 14.sp)
                                    }
                                    inner()
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        HorizontalDivider(color = Color(0x12FFFFFF), thickness = 0.7.dp, modifier = Modifier.padding(horizontal = 16.dp))

                        // Tag selector row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showTagPicker = !showTagPicker }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalOffer,
                                    contentDescription = null,
                                    tint = Color(0xFF8C9790),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Tag",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFDCE3DF)
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldBright)
                                )
                                Text(
                                    text = selectedTag,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = Color.White
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = Color(0xFF8C9790),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        if (showTagPicker) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                tags.forEach { tag ->
                                    val active = tag == selectedTag
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (active) Color(0xFF213726) else Color(0xFF1A1E1B),
                                        border = BorderStroke(
                                            1.dp,
                                            if (active) EmeraldBright.copy(alpha = 0.7f) else Color(0x18FFFFFF)
                                        ),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable {
                                                selectedTag = tag
                                                showTagPicker = false
                                            }
                                    ) {
                                        Text(
                                            text = tag,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                                            ),
                                            color = if (active) EmeraldBright else Color(0xFFB8C2BC),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = Color(0x12FFFFFF), thickness = 0.7.dp, modifier = Modifier.padding(horizontal = 16.dp))

                        // Desk Stamp photo optional toggle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { captureStampAfterSave = !captureStampAfterSave }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.CameraAlt,
                                    contentDescription = null,
                                    tint = if (captureStampAfterSave) EmeraldBright else Color(0xFF8C9790),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Desk Stamp Photo",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFDCE3DF)
                                )
                            }
                            Text(
                                text = if (captureStampAfterSave) "Camera ready" else "Optional",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (captureStampAfterSave) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = if (captureStampAfterSave) EmeraldBright else Color(0xFF7D8781)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Pure white Save button
                Button(
                    onClick = {
                        onSaveSession(
                            sessionTitle.ifBlank { defaultTitle },
                            sessionNotes.trim(),
                            selectedTag,
                            isProductive,
                            captureStampAfterSave
                        )
                    },
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PureWhiteCta,
                        contentColor = ObsidianInk
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("save_completed_session_button")
                ) {
                    Text(
                        text = "Save",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = ObsidianInk
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Clean subtle Delete action
                Text(
                    text = "Delete",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                    color = Color(0xFFE0574D),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onDismiss() }
                        .padding(horizontal = 24.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun SessionQualityTile(
    label: String,
    dotColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) Color(0xFF171D19) else Color(0xFF111412),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) dotColor.copy(alpha = 0.65f) else Color(0x16FFFFFF)
        ),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                ),
                color = if (selected) Color.White else Color(0xFF96A19A)
            )
        }
    }
}
