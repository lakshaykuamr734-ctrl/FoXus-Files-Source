package com.example.presentation.blocks

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.blocking.AntiRelapseState
import com.example.blocking.BlockerPrefsStore
import com.example.domain.blocking.AdultShieldLockMode
import com.example.domain.blocking.BlockerConfig
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldElectric
import com.example.ui.theme.EmeraldPillSwitch
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassDivider
import com.example.ui.theme.GoldPro
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.PureWhiteCta
import com.example.ui.theme.RedInterrupted
import kotlinx.coroutines.delay
import java.util.Calendar

@Composable
fun UrgeRescueSosBanner(
    whyIQuitNote: String,
    onOpenUrgeRescue: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF1A1215),
        border = BorderStroke(1.2.dp, Color(0x70FF6B6B)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onOpenUrgeRescue)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF281217), Color(0xFF18151B))
                    )
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(0x33FF6B6B)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.SelfImprovement, contentDescription = null, tint = Color(0xFFFF8A80), modifier = Modifier.size(24.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "Having an Urge? Tap Emergency Reset",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                    color = Color.White
                )
                Text(
                    text = whyIQuitNote,
                    fontSize = 11.5.sp,
                    color = Color(0xFFD5BFC2),
                    maxLines = 2
                )
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFFF6B6B)
            ) {
                Text(
                    text = "SOS",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = ObsidianInk,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun CleanStreakRecoveryCard(
    antiRelapse: AntiRelapseState,
    onEditWhyIQuit: () -> Unit,
    onLogTriggerOrReset: (resisted: Boolean) -> Unit
) {
    var nowMs by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            nowMs = System.currentTimeMillis()
        }
    }
    val elapsedMs = (nowMs - antiRelapse.cleanStreakStartedAtMs).coerceAtLeast(0L)
    val days = (elapsedMs / 86_400_000L).toInt()
    val hours = ((elapsedMs % 86_400_000L) / 3_600_000L).toInt()

    val nextMilestone = when {
        days < 1 -> 1
        days < 3 -> 3
        days < 7 -> 7
        days < 14 -> 14
        days < 30 -> 30
        else -> 90
    }
    val progress = (elapsedMs.toFloat() / (nextMilestone * 86_400_000L).toFloat()).coerceIn(0.03f, 1f)

    LiquidGlassCard(
        highlighted = true,
        accentBorderColor = EmeraldBright.copy(alpha = 0.45f),
        cornerRadius = 22.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(22.dp))
                    Column {
                        Text(
                            text = "Clean Streak · $days Days ${hours}h",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                        Text(
                            text = "Best: ${maxOf(days, antiRelapse.longestCleanDays)}d · Urges defeated: ${antiRelapse.urgesResistedCount}",
                            fontSize = 11.5.sp,
                            color = Color(0xFFA0B3A8)
                        )
                    }
                }
                Surface(shape = RoundedCornerShape(10.dp), color = EmeraldBright.copy(alpha = 0.16f)) {
                    Text(
                        text = "Goal: ${nextMilestone}d",
                        color = EmeraldBright,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                color = EmeraldBright,
                trackColor = Color(0xFF1A2820),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp))
            )

            // Personal "Why I Started" Commitment Box
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF121C16),
                border = BorderStroke(1.dp, Color(0x22FFFFFF)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onEditWhyIQuit)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = GoldPro, modifier = Modifier.size(16.dp))
                    Text(
                        text = "\"${antiRelapse.whyIQuitNote}\"",
                        fontSize = 12.sp,
                        color = Color(0xFFE3ECE6),
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit Why I Quit", tint = EmeraldBright, modifier = Modifier.size(15.dp))
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onLogTriggerOrReset(true) },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.5f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("+ Log Win", color = EmeraldBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = { onLogTriggerOrReset(false) },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0x38FF8A80)),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Color(0xFFFF8A80), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset Streak", color = Color(0xFFFF8A80), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun AdultShieldControlCard(
    config: BlockerConfig,
    antiRelapse: AntiRelapseState,
    onRequestDisableAttempt: () -> Unit,
    onEnableShield: () -> Unit,
    onOpenIronLockPicker: () -> Unit,
    onOpenBuddyPinSetup: () -> Unit,
    onSetCooldownMode: () -> Unit,
    onToggleLateNightShield: (Boolean) -> Unit,
    onToggleTamperGuard: (Boolean) -> Unit,
    onToggleIncognitoBlock: (Boolean) -> Unit
) {
    val context = LocalContext.current
    var nowMs by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(antiRelapse.ironLockEndsAtMs, antiRelapse.disableCooldownEndsAtMs) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val ironRemainingMs = (antiRelapse.ironLockEndsAtMs - nowMs).coerceAtLeast(0L)
    val isIronLocked = antiRelapse.lockMode == AdultShieldLockMode.IRON_TIME_LOCK && ironRemainingMs > 0L
    val cooldownRemainingMs = (antiRelapse.disableCooldownEndsAtMs - nowMs).coerceAtLeast(0L)
    val currentHour = Calendar.getInstance().apply { timeInMillis = nowMs }.get(Calendar.HOUR_OF_DAY)
    val isLateNightActive = config.isLateNightLockWindow(currentHour) && config.adultContentBlockerEnabled

    LiquidGlassCard(
        highlighted = config.adultContentBlockerEnabled,
        accentBorderColor = if (config.adultContentBlockerEnabled) RedInterrupted.copy(alpha = 0.65f) else null,
        cornerRadius = 22.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(RedInterrupted.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = RedInterrupted, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Adult Blocker · 24/7",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Blocks explicit sites & searches (normal Chrome stays open)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                EmeraldPillSwitch(
                    checked = config.adultContentBlockerEnabled,
                    onCheckedChange = { wantEnable ->
                        if (wantEnable) {
                            onEnableShield()
                        } else {
                            onRequestDisableAttempt()
                        }
                    }
                )
            }

            // Active Lock Status Badge
            if (config.adultContentBlockerEnabled) {
                val badgeText = when {
                    isIronLocked -> {
                        val d = ironRemainingMs / 86_400_000L
                        val h = (ironRemainingMs % 86_400_000L) / 3_600_000L
                        "IRON WILL LOCKED · ${d}d ${h}h remaining (cannot turn off)"
                    }
                    isLateNightActive -> "LATE-NIGHT LOCK ACTIVE (10 PM – 6 AM)"
                    antiRelapse.lockMode == AdultShieldLockMode.BUDDY_PIN_LOCK && antiRelapse.hasBuddyPin ->
                        "BUDDY PIN LOCK ACTIVE (Partner PIN required to turn off)"
                    cooldownRemainingMs > 0L -> {
                        val mins = cooldownRemainingMs / 60_000L
                        val secs = (cooldownRemainingMs % 60_000L) / 1000L
                        "COOLDOWN WAITING · ${mins}m ${secs}s before unlock"
                    }
                    antiRelapse.disableCooldownEndsAtMs > 0L && cooldownRemainingMs == 0L ->
                        "Cooldown complete — tap switch to confirm or cancel below"
                    else -> "15-MIN COOLDOWN FRICTION PROTECTED"
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isIronLocked || isLateNightActive) Color(0x308DEB75) else Color(0x28FF8A80),
                    border = BorderStroke(1.dp, if (isIronLocked || isLateNightActive) EmeraldBright.copy(alpha = 0.45f) else AmberWarning.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(15.dp))
                        Text(
                            text = badgeText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (antiRelapse.disableCooldownEndsAtMs > 0L) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { BlockerPrefsStore.cancelDisableCooldown(context) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, EmeraldBright),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Stay Strong · Cancel", color = EmeraldBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        if (cooldownRemainingMs == 0L) {
                            Button(
                                onClick = {
                                    BlockerPrefsStore.finalizeCooldownDisableIfReady(context)
                                    Toast.makeText(context, "Protection paused. You can re-enable anytime.", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF422222), contentColor = Color(0xFFFFB4AC))
                            ) {
                                Text("Confirm OFF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Lock Mode Selector Chips
            Text(
                text = "Choose Blocker Lock Mode",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFFC3D1C9)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LockModeChip(
                    label = "15m Cooldown",
                    selected = antiRelapse.lockMode == AdultShieldLockMode.COOLDOWN_15M,
                    onClick = {
                        if (isIronLocked) {
                            Toast.makeText(context, "Locked until Iron Will timer finishes!", Toast.LENGTH_SHORT).show()
                        } else {
                            onSetCooldownMode()
                        }
                    }
                )
                LockModeChip(
                    label = if (isIronLocked) "Iron Lock ACTIVE" else "Iron Lock (3–30d)",
                    selected = antiRelapse.lockMode == AdultShieldLockMode.IRON_TIME_LOCK,
                    onClick = onOpenIronLockPicker
                )
                LockModeChip(
                    label = if (antiRelapse.hasBuddyPin) "Buddy PIN ACTIVE" else "Buddy PIN",
                    selected = antiRelapse.lockMode == AdultShieldLockMode.BUDDY_PIN_LOCK && antiRelapse.hasBuddyPin,
                    onClick = {
                        if (isIronLocked) {
                            Toast.makeText(context, "Locked until Iron Will timer finishes!", Toast.LENGTH_SHORT).show()
                        } else {
                            onOpenBuddyPinSetup()
                        }
                    }
                )
            }

            HorizontalDivider(color = GlassDivider)

            AntiTamperToggleRow(
                icon = Icons.Rounded.NightlightRound,
                title = "Late-Night Iron Shield (10 PM – 6 AM)",
                subtitle = "Blocks turning off Adult Shield during late-night hours",
                checked = antiRelapse.lateNightIronShieldEnabled,
                onCheckedChange = { want ->
                    if (!want && isIronLocked) {
                        Toast.makeText(context, "Cannot disable during active Iron Lock.", Toast.LENGTH_SHORT).show()
                    } else {
                        onToggleLateNightShield(want)
                    }
                }
            )
            AntiTamperToggleRow(
                icon = Icons.Rounded.Shield,
                title = "Settings & Force-Stop Guard (24/7)",
                subtitle = "Blocks turning off FoXus Accessibility or uninstalling while locked",
                checked = antiRelapse.settingsTamperGuardEnabled,
                onCheckedChange = { want ->
                    if (!want && isIronLocked) {
                        Toast.makeText(context, "Cannot disable during active Iron Lock.", Toast.LENGTH_SHORT).show()
                    } else {
                        onToggleTamperGuard(want)
                    }
                }
            )
            AntiTamperToggleRow(
                icon = Icons.Rounded.Lock,
                title = "Block Incognito / Private Tabs",
                subtitle = "Instantly closes Incognito tabs in Chrome & browsers",
                checked = antiRelapse.blockIncognitoTabsEnabled,
                onCheckedChange = onToggleIncognitoBlock
            )
        }
    }
}

@Composable
fun PrivateDnsShieldCard(
    antiRelapse: AntiRelapseState
) {
    val context = LocalContext.current
    val host = "family.cloudflare-dns.com"
    LiquidGlassCard(
        highlighted = antiRelapse.isPrivateDnsFamilyActive,
        accentBorderColor = if (antiRelapse.isPrivateDnsFamilyActive) EmeraldBright.copy(alpha = 0.5f) else AmberWarning.copy(alpha = 0.45f),
        cornerRadius = 22.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF17262B)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Dns, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (antiRelapse.isPrivateDnsFamilyActive) "Private DNS Adult Filter Active" else "System-Wide Private DNS Shield",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = Color.White
                        )
                        Text(
                            text = if (antiRelapse.isPrivateDnsFamilyActive) {
                                "Active (${antiRelapse.privateDnsSpecifier}) · Blocks 18+ inside Reddit, Telegram & every browser"
                            } else {
                                "Set Private DNS hostname to '$host' in Android Network Settings to block 18+ sites system-wide"
                            },
                            fontSize = 11.5.sp,
                            color = Color(0xFF9FB2A7)
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        runCatching {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("Private DNS Host", host))
                        }
                        Toast.makeText(context, "Copied: $host", Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Copy Host", color = EmeraldBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Button(
                    onClick = {
                        val intents = listOf(
                            Intent("android.settings.PRIVATE_DNS_SETTINGS"),
                            Intent(Settings.ACTION_WIRELESS_SETTINGS)
                        )
                        for (i in intents) {
                            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            if (runCatching { context.startActivity(i) }.isSuccess) break
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PureWhiteCta, contentColor = ObsidianInk),
                    modifier = Modifier.weight(1.1f)
                ) {
                    Text("Open DNS Settings", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun UrgeRescueModalDialog(
    whyIQuitNote: String,
    onResistedUrge: (trigger: String) -> Unit,
    onDismiss: () -> Unit
) {
    var secondsLeft by remember { mutableIntStateOf(90) }
    var selectedTrigger by remember { mutableStateOf("Late Night / Boredom") }

    LaunchedEffect(Unit) {
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
    }

    val cycle = (90 - secondsLeft) % 14
    val (breathPhase, targetScale) = when {
        cycle < 4 -> "Inhale Deeply (4s)..." to 1.24f
        cycle < 8 -> "Hold Calmly (4s)..." to 1.24f
        else -> "Exhale Slowly (6s)..." to 0.86f
    }
    val breathScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "urge_breath_scale"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xF80A120E),
            border = BorderStroke(1.5.dp, EmeraldBright.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth(0.93f)
                .padding(10.dp)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "90-Second Dopamine Reset",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 21.sp,
                    color = Color.White
                )
                Text(
                    text = "Urges are temporary brain waves—they pass within minutes when you pause instead of acting.",
                    fontSize = 12.5.sp,
                    color = Color(0xFF9EB0A6),
                    textAlign = TextAlign.Center
                )

                // Pulsing Breathing Orb
                Box(
                    modifier = Modifier
                        .size(134.dp)
                        .scale(breathScale)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(EmeraldBright.copy(alpha = 0.35f), Color(0xFF10281B))
                            )
                        )
                        .border(2.dp, EmeraldBright, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${secondsLeft}s", fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, color = Color.White)
                        Text(breathPhase, fontSize = 10.5.sp, color = EmeraldBright, fontWeight = FontWeight.SemiBold)
                    }
                }

                // Personal Future-Self Note
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF141F19),
                    border = BorderStroke(1.dp, GoldPro.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("YOUR PERSONAL PROMISE", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = GoldPro)
                        Text("\"$whyIQuitNote\"", fontSize = 13.5.sp, fontWeight = FontWeight.Medium, color = Color.White)
                    }
                }

                // Physical Action Shift Chips
                Text("Do ONE action right now:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD5E2DA))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                    Text("1. Put phone face-down & do 15–20 pushups", fontSize = 12.sp, color = Color(0xFFB3C3BA))
                    Text("2. Drink 1 full glass of cold water", fontSize = 12.sp, color = Color(0xFFB3C3BA))
                    Text("3. Step out of the room for 2 minutes", fontSize = 12.sp, color = Color(0xFFB3C3BA))
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Late Night / Boredom", "Stress / Exam Pressure", "Instagram Reels", "Loneliness").forEach { trig ->
                        val active = selectedTrigger == trig
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) EmeraldBright else Color(0xFF141D18),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedTrigger = trig }
                        ) {
                            Text(
                                text = trig,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) ObsidianInk else Color(0xFFC5D3CB),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Button(
                    onClick = { onResistedUrge(selectedTrigger) },
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = ObsidianInk),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("I Stayed Strong! (+1 Win)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                TextButton(onClick = onDismiss) {
                    Text("Close", color = Color(0xFF91A399))
                }
            }
        }
    }
}

@Composable
fun DisableCooldownReasonDialog(
    onStartCooldown: () -> Unit,
    onDismiss: () -> Unit
) {
    var reason by remember { mutableStateOf("") }
    val valid = reason.trim().length >= 20
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF101914),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Timer, contentDescription = null, tint = AmberWarning)
                Text("15-Minute Friction Wait", fontWeight = FontWeight.Bold, color = Color.White)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "To prevent impulsive relapse, Adult Blocker requires a 15-minute cooldown before pausing. Write honestly why you want to disable protection:",
                    fontSize = 12.5.sp,
                    color = Color(0xFFB5C4BB)
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Type at least 20 characters...") },
                    minLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldBright,
                        unfocusedBorderColor = Color(0x33FFFFFF),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("${reason.trim().length} / 20 characters", fontSize = 11.sp, color = if (valid) EmeraldBright else AmberWarning)
            }
        },
        confirmButton = {
            Button(
                enabled = valid,
                onClick = onStartCooldown,
                colors = ButtonDefaults.buttonColors(containerColor = AmberWarning, contentColor = ObsidianInk)
            ) {
                Text("Start 15m Cooldown", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = ObsidianInk)
            ) {
                Text("Stay Protected", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun IronLockDaysPickerDialog(
    onSelectDays: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF101914),
        title = { Text("Activate Iron Will Time-Lock", fontWeight = FontWeight.Bold, color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Once activated, the Adult Blocker switch is locked ON and cannot be disabled until your chosen timer ends.",
                    fontSize = 12.5.sp,
                    color = Color(0xFFB5C4BB)
                )
                listOf(3 to "3 Days · Urge Reset", 7 to "7 Days · Weekly Shield", 14 to "14 Days · Deep Rewire", 30 to "30 Days · Monk Mode").forEach { (d, label) ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF15251C),
                        border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectDays(d) }
                    ) {
                        Text(
                            text = label,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Color(0xFF91A399)) }
        }
    )
}

@Composable
fun BuddyPinDialog(
    isSettingNewPin: Boolean,
    onConfirmPin: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var pinInput by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF101914),
        title = {
            Text(
                text = if (isSettingNewPin) "Set Accountability Buddy PIN" else "Enter Buddy PIN to Unlock",
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isSettingNewPin) {
                        "Ask a trusted friend or sibling to enter a secret 4–6 digit PIN. Adult Blocker cannot turn off without this PIN."
                    } else {
                        "Enter your Accountability Partner's secret PIN to unlock Adult Blocker."
                    },
                    fontSize = 12.5.sp,
                    color = Color(0xFFB5C4BB)
                )
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) pinInput = it },
                    label = { Text("4–6 digit numeric PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = pinInput.length >= 4,
                onClick = { onConfirmPin(pinInput) },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = ObsidianInk)
            ) {
                Text(if (isSettingNewPin) "Lock with PIN" else "Unlock", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Color(0xFF91A399)) }
        }
    )
}

@Composable
fun WhyIQuitEditorDialog(
    initialNote: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember(initialNote) { mutableStateOf(initialNote) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF101914),
        title = { Text("Your 'Why I Started' Promise", fontWeight = FontWeight.Bold, color = Color.White) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Write a clear message to yourself during urges...") },
                minLines = 3,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldBright,
                    unfocusedBorderColor = Color(0x33FFFFFF),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                enabled = text.isNotBlank(),
                onClick = { onSave(text) },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = ObsidianInk)
            ) {
                Text("Save Promise", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Color(0xFF91A399)) }
        }
    )
}

@Composable
private fun LockModeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) EmeraldBright else Color(0xFF131E18),
        border = BorderStroke(1.dp, if (selected) EmeraldBright else GlassBorderSubtle),
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) ObsidianInk else Color(0xFFD5E1DA),
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun AntiTamperToggleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f).padding(end = 8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = if (checked) EmeraldBright else Color(0xFF7D8E84), modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                Text(subtitle, fontSize = 11.sp, color = Color(0xFF91A399))
            }
        }
        EmeraldPillSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
