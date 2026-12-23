package com.example.presentation.settings

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.R
import com.example.domain.model.MovementSensitivity
import com.example.domain.tree.TreeCatalog
import com.example.domain.tutor.AcademicStream
import com.example.domain.tutor.CbseClassLevel
import com.example.domain.tutor.PrepTrack
import com.example.presentation.MainViewModel
import com.example.presentation.auth.FirebaseAuthCard
import com.example.presentation.onboarding.StitchAcademicOnboardingFlow
import com.example.presentation.profile.AchievementsAndRewardsPreviewCard
import com.example.presentation.profile.EditProfileDialog
import com.example.presentation.profile.ProfileOverviewCard
import com.example.ui.theme.BadgeNumericStyle
import com.example.ui.theme.EmeraldAmbientBackdrop
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldElectric
import com.example.ui.theme.EmeraldPillSwitch
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassDivider
import com.example.ui.theme.GroupedGlassContainer
import com.example.ui.theme.GroupedGlassRow
import com.example.blocking.BlockerPrefsStore
import com.example.notifications.ScheduleAlarmScheduler
import com.example.ui.theme.GoldPro
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.PureWhiteCta
import com.example.ui.theme.RedInterrupted
import com.example.ui.theme.ScreenHeader
import com.example.ui.theme.isObsidianDarkTheme

@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onBlocksClicked: () -> Unit = {},
    onOpenTreeCollection: () -> Unit = {},
    onOpenAchievementsRewards: (initialTab: Int) -> Unit = {},
    onOpenProPaywall: () -> Unit = {},
    onOpenOwnerAdmin: () -> Unit = {},
    onOpenHistory: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val cloudSyncStatus by viewModel.cloudSyncStatus.collectAsStateWithLifecycle()
    val customDisplayName by viewModel.profileDisplayName.collectAsStateWithLifecycle()
    val studyGoalNote by viewModel.profileStudyGoalNote.collectAsStateWithLifecycle()
    val avatarTreeId by viewModel.profileAvatarTreeId.collectAsStateWithLifecycle()
    val dailyGoalMinutes by viewModel.dailyGoalMinutesFlow.collectAsStateWithLifecycle()
    val progress by viewModel.forestProgress.collectAsStateWithLifecycle()
    val analytics by viewModel.analyticsSummary.collectAsStateWithLifecycle()
    val plannerStats by viewModel.plannerStats.collectAsStateWithLifecycle()
    val rewardsSummary by viewModel.rewardsSummary.collectAsStateWithLifecycle()
    val achievements by viewModel.achievements.collectAsStateWithLifecycle()
    val allSessions by viewModel.allSessions.collectAsStateWithLifecycle()
    val allTrees by viewModel.allTrees.collectAsStateWithLifecycle()
    val ownedTrees by viewModel.ownedTrees
    val activeTreeId by viewModel.activeTreeId
    val isProUnlocked by viewModel.isProUnlocked.collectAsStateWithLifecycle()
    val isVerifiedOwner by viewModel.isAdminUser.collectAsStateWithLifecycle()
    val ownerBilling by viewModel.ownerBillingConfig.collectAsStateWithLifecycle()
    val seasonTheme by viewModel.seasonTheme.collectAsStateWithLifecycle()
    val isWinterThemeAvailable by viewModel.isWinterThemeAvailable.collectAsStateWithLifecycle()
    val remainingWinterDays by viewModel.remainingWinterDays.collectAsStateWithLifecycle()
    val prepTrackRaw by viewModel.prepTrackFlow.collectAsStateWithLifecycle()
    val prepClassRaw by viewModel.prepClassFlow.collectAsStateWithLifecycle()
    val prepStreamRaw by viewModel.prepStreamFlow.collectAsStateWithLifecycle()

    val isDark = isObsidianDarkTheme()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isDeviceOwner = remember(context) { viewModel.lockManager.isDeviceOwner(context) }
    val clipboard = LocalClipboardManager.current

    var showResetDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showAcademicTrackDialog by remember { mutableStateOf(false) }
    var showNotificationsSubDialog by remember { mutableStateOf(false) }
    var showPermissionsSubDialog by remember { mutableStateOf(false) }
    var showLegalDialog by remember { mutableStateOf(false) }
    var restoreStatusMessage by remember { mutableStateOf<String?>(null) }
    var motivationalEnabled by remember {
        mutableStateOf(com.example.blocking.BlockerPrefsStore.isMotivationalNotificationsEnabled(context))
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                viewModel.refreshDistractionCapabilities()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refreshDistractionCapabilities()
    }

    val lockState = uiState.lockState
    val ownedTreeItems = remember(ownedTrees) {
        com.example.domain.tree.TreeCatalog.ALL_TREES.filter { ownedTrees.contains(it.id) }
    }

    fun openAppNotificationSettings() {
        try {
            val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                }
            } else {
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                }
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    fun openDndPolicySettings() {
        try {
            val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    fun openAppDetailsSettings() {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    fun shareProductivityReport() {
        try {
            val report = viewModel.buildProductivityExportSummary()
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "FoXus Productivity Report")
                putExtra(Intent.EXTRA_TEXT, report)
            }
            val chooser = Intent.createChooser(sendIntent, "Export FoXus Data")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (_: Exception) {}
    }

    EmeraldAmbientBackdrop(modifier = modifier.testTag("settings_screen")) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(top = 14.dp, bottom = 128.dp, start = 20.dp, end = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top Bar Header
            item(key = "settings_header") {
                ScreenHeader(
                    title = "Settings",
                    subtitle = "Choose a category to manage FoXus preferences.",
                    trailing = {
                        Text(
                            text = "v${BuildConfig.VERSION_NAME}",
                            style = BadgeNumericStyle.copy(fontSize = 11.5.sp),
                            color = EmeraldElectric,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                )
            }

            // Unified Profile Overview Card
            item(key = "profile_overview") {
                ProfileOverviewCard(
                    authUser = authState.user,
                    customDisplayName = customDisplayName,
                    studyGoalNote = studyGoalNote,
                    avatarTreeId = avatarTreeId,
                    cloudSyncStatus = cloudSyncStatus,
                    isProUnlocked = isProUnlocked,
                    progress = progress,
                    analytics = analytics,
                    plannerStats = plannerStats,
                    rewardsSummary = rewardsSummary,
                    achievements = achievements,
                    onEditProfileClicked = { showEditProfileDialog = true },
                    onCustomizeAvatarClicked = { showEditProfileDialog = true },
                    onSyncNowClicked = { viewModel.syncCloudNow() },
                    onSignOutClicked = { viewModel.signOut() }
                )
            }

            // Regain-Inspired Ekuu Mascot PRO Banner Card
            item(key = "regain_style_pro_card") {
                val proExpiresAtMs by viewModel.proExpiresAtMs.collectAsStateWithLifecycle()
                val remainingDays = remember(proExpiresAtMs) {
                    if (proExpiresAtMs <= 0L) null
                    else (((proExpiresAtMs - System.currentTimeMillis()) + 86_399_999L) / 86_400_000L).coerceAtLeast(1L)
                }
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFF101813),
                    border = BorderStroke(1.dp, if (isProUnlocked) Color(0x458DEB75) else Color(0x38FFC857)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onOpenProPaywall() }
                        .testTag("foxus_pro_entry_row")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f).padding(end = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "FoXus",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = Color.White
                                )
                                Surface(shape = RoundedCornerShape(8.dp), color = GoldPro) {
                                    Text(
                                        text = "PRO",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp,
                                        color = ObsidianInk,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = when {
                                    isProUnlocked && remainingDays != null ->
                                        "Active · $remainingDays day(s) remaining on your PRO access."
                                    isProUnlocked ->
                                        "Active · Strict lock, Pomodoro & Ekuu Coach unlocked."
                                    else ->
                                        "Unlock 2x focus with Strict Mode, Pomodoro & Ekuu Coach."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFA7B3AC)
                            )
                            Text(
                                text = if (isProUnlocked) "Manage Subscription / Redeem Code" else "Upgrade to Pro",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF8DEB75)
                            )
                        }
                        Image(
                            painter = painterResource(id = R.drawable.ekuu_cutout_pro_2x),
                            contentDescription = "Ekuu FoXus PRO Guide",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(88.dp)
                        )
                    }
                }
            }

            // Admin Console entry (owner only)
            if (isVerifiedOwner) {
                item(key = "admin_entry") {
                    adminEntryCard(onOpenOwnerAdmin = onOpenOwnerAdmin)
                }
            }

            // 1. Account & Profile
            item(key = "account_section_label") {
                SectionLabel("Account & Profile")
            }
            item(key = "account_achievements") {
                AchievementsAndRewardsPreviewCard(
                    achievements = achievements,
                    rewardsSummary = rewardsSummary,
                    onOpenAchievements = { onOpenAchievementsRewards(0) },
                    onOpenRewards = { onOpenAchievementsRewards(1) }
                )
            }

            // 2. Quick Settings Sub-Categories (Subscription Restore, Notifications & Alarms, Permissions)
            item(key = "subscription_section_label") {
                SectionLabel("Settings Categories")
            }
            item(key = "subscription_container") {
                val exactAlarmOk = ScheduleAlarmScheduler.canScheduleExactAlarms(context)
                val cameraOk = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                val accessibilityOk = BlockerPrefsStore.hasAccessibilityPermission(context)
                val overlayOk = BlockerPrefsStore.hasOverlayPermission(context)
                val usageStatsOk = BlockerPrefsStore.hasUsageStatsPermission(context)
                val readyPerms = listOf(
                    lockState.areNotificationsGranted,
                    exactAlarmOk,
                    usageStatsOk,
                    accessibilityOk,
                    overlayOk,
                    cameraOk
                ).count { it }
                GroupedGlassContainer {
                    val activeTrack = PrepTrack.fromId(prepTrackRaw)
                    val activeClass = CbseClassLevel.fromId(prepClassRaw)
                    val activeStream = AcademicStream.fromId(prepStreamRaw)
                    val trackSummary = when {
                        activeTrack != PrepTrack.CBSE -> "${activeTrack.title} · ${activeTrack.coreSubjectsLine}"
                        activeClass.requiresStream -> "CBSE · ${activeClass.title} · ${activeStream.shortTitle}"
                        else -> "CBSE · ${activeClass.title}"
                    }
                    GroupedGlassRow(
                        icon = Icons.Rounded.School,
                        iconTint = com.example.ui.theme.EmeraldBright,
                        title = "Study Track & Target Exam",
                        subtitle = trackSummary,
                        badgeText = activeTrack.title,
                        showDivider = true,
                        onClick = { showAcademicTrackDialog = true }
                    )
                    GroupedGlassRow(
                        icon = Icons.Rounded.Notifications,
                        iconTint = if (lockState.areNotificationsGranted && exactAlarmOk) com.example.ui.theme.EmeraldBright else Color(0xFFFFA726),
                        title = "Notifications & Alarms",
                        subtitle = "Manage schedule alarms, reminders, DND & focus alerts",
                        badgeText = if (exactAlarmOk && lockState.areNotificationsGranted) "ALL ON" else "CONFIGURE",
                        showDivider = true,
                        onClick = { showNotificationsSubDialog = true }
                    )
                    GroupedGlassRow(
                        icon = Icons.Rounded.Security,
                        iconTint = if (readyPerms >= 5) com.example.ui.theme.EmeraldBright else Color(0xFFFFA726),
                        title = "Permissions",
                        subtitle = "$readyPerms/6 system permissions granted (Usage, Accessibility, Camera, Alarms)",
                        badgeText = "OPEN",
                        showDivider = true,
                        onClick = { showPermissionsSubDialog = true }
                    )
                    GroupedGlassRow(
                        icon = Icons.Rounded.Refresh,
                        iconTint = com.example.ui.theme.EmeraldElectric,
                        title = "Restore Purchases",
                        subtitle = restoreStatusMessage ?: "Verify Google Play & cloud entitlements for active PRO access",
                        badgeText = "RESTORE",
                        showDivider = false,
                        onClick = {
                            restoreStatusMessage = "Checking Google Play purchases..."
                            viewModel.restorePlayPurchases { _, msg ->
                                restoreStatusMessage = msg
                            }
                        }
                    )
                }
            }

            // 4. Focus Preferences
            item(key = "focus_section_label") {
                SectionLabel("Focus Preferences")
            }
            item(key = "focus_container") {
                GroupedGlassContainer {
                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Flag,
                                contentDescription = null,
                                tint = com.example.ui.theme.EmeraldBright,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Daily Focus Goal",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(60, 90, 120, 180).forEach { goalMin ->
                                SettingsOptionChip(
                                    label = if (goalMin % 60 == 0) "${goalMin / 60}h" else "${goalMin}m",
                                    selected = dailyGoalMinutes == goalMin,
                                    onClick = { viewModel.updateDailyGoalMinutes(goalMin) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    SettingsDivider()

                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = com.example.ui.theme.EmeraldElectric,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Default Focus Duration",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(15, 25, 45, 60).forEach { minutes ->
                                SettingsOptionChip(
                                    label = "${minutes}m",
                                    selected = uiState.selectedDurationMinutes == minutes,
                                    onClick = { viewModel.updateDefaultDuration(minutes) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    SettingsDivider()

                    GroupedGlassRow(
                        icon = Icons.Rounded.Lock,
                        title = "Default to Placement Mode",
                        subtitle = "Automatically select phone stillness tracking",
                        trailing = {
                            EmeraldPillSwitch(
                                checked = uiState.selectedMode == com.example.domain.model.FocusMode.PLACEMENT,
                                onCheckedChange = { viewModel.updatePlacementDefault(it) }
                            )
                        }
                    )

                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = null,
                                tint = Color(0xFFA5AEA8),
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Movement Sensitivity",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MovementSensitivity.values().forEach { sens ->
                                SettingsOptionChip(
                                    label = sens.displayName,
                                    selected = uiState.sensitivity == sens,
                                    onClick = { viewModel.updateSensitivity(sens) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    SettingsDivider()

                    GroupedGlassRow(
                        icon = Icons.Rounded.Refresh,
                        title = "Auto-Resume on Restored",
                        subtitle = "Resume automatically when phone returns to position",
                        trailing = {
                            EmeraldPillSwitch(
                                checked = uiState.autoResume,
                                onCheckedChange = { viewModel.updateAutoResume(it) }
                            )
                        }
                    )

                    GroupedGlassRow(
                        icon = Icons.Rounded.LightMode,
                        title = "Keep Screen Awake",
                        subtitle = "Prevent sleep during active timer sessions",
                        showDivider = false,
                        trailing = {
                            EmeraldPillSwitch(
                                checked = uiState.keepScreenAwakeEnabled,
                                onCheckedChange = { viewModel.updateKeepScreenAwake(it) }
                            )
                        }
                    )
                }
            }

            // 4.5 Seasonal Theme Switcher (automatically unavailable once 2-month Winter window ends)
            if (isWinterThemeAvailable) {
                item(key = "seasonal_theme_label") {
                    SectionLabel("Seasonal Theme")
                }
                item(key = "seasonal_theme_container") {
                    GroupedGlassContainer {
                        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                            Text(
                                text = "Winter Wonderland Edition",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Switch freely between snowy Winter Wonderland and Emerald Forest ($remainingWinterDays days remaining).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SettingsOptionChip(
                                    label = "Winter Wonderland",
                                    selected = seasonTheme == com.example.domain.theme.AppSeasonTheme.WINTER,
                                    onClick = { viewModel.setSeasonTheme(com.example.domain.theme.AppSeasonTheme.WINTER) },
                                    modifier = Modifier.weight(1f)
                                )
                                SettingsOptionChip(
                                    label = "Emerald Forest",
                                    selected = seasonTheme == com.example.domain.theme.AppSeasonTheme.FOREST,
                                    onClick = { viewModel.setSeasonTheme(com.example.domain.theme.AppSeasonTheme.FOREST) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // 5. Sound & Haptics
            item(key = "sound_section_label") {
                SectionLabel("Sound & Haptics")
            }
            item(key = "sound_container") {
                GroupedGlassContainer {
                    GroupedGlassRow(
                        icon = Icons.Rounded.Vibration,
                        title = "Haptic Vibration",
                        subtitle = "Tactile pulse on lock, move, and restore",
                        trailing = {
                            EmeraldPillSwitch(
                                checked = uiState.vibrationEnabled,
                                onCheckedChange = { viewModel.updateVibration(it) }
                            )
                        }
                    )
                    GroupedGlassRow(
                        icon = Icons.Rounded.Notifications,
                        title = "Movement Alert Chime",
                        subtitle = "Audio cue if phone moves during focus",
                        badgeText = "TEST",
                        onClick = { viewModel.soundManager.playWarningChime(true) },
                        trailing = {
                            EmeraldPillSwitch(
                                checked = uiState.warningSoundEnabled,
                                onCheckedChange = { viewModel.updateWarningSound(it) }
                            )
                        }
                    )
                    GroupedGlassRow(
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        title = "Completion Chime",
                        subtitle = "Harmonious E-major chime when session completes",
                        badgeText = "TEST",
                        onClick = { viewModel.soundManager.playCompletionChime(true) },
                        trailing = {
                            EmeraldPillSwitch(
                                checked = uiState.completionSoundEnabled,
                                onCheckedChange = { viewModel.updateCompletionSound(it) }
                            )
                        }
                    )
                    GroupedGlassRow(
                        icon = Icons.Rounded.GraphicEq,
                        title = "Ambient Forest Breeze",
                        subtitle = "Soft synthesized breeze during active sessions",
                        showDivider = false,
                        trailing = {
                            EmeraldPillSwitch(
                                checked = uiState.ambientSoundEnabled,
                                onCheckedChange = { viewModel.updateAmbientSound(it) }
                            )
                        }
                    )
                }
            }

            // 6. Appearance
            item(key = "appearance_section_label") {
                SectionLabel("Appearance & Visuals")
            }
            item(key = "appearance_container") {
                GroupedGlassContainer {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = com.example.ui.theme.EmeraldElectric,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "OLED Night Theme",
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Permanent pitch-black glass interface",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = com.example.ui.theme.EmeraldBright.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "PERMANENT",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = com.example.ui.theme.EmeraldBright,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    SettingsDivider()

                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Park,
                                    contentDescription = null,
                                    tint = com.example.ui.theme.EmeraldBright,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Active Tree Species",
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "Collection (${ownedTreeItems.size}/${TreeCatalog.ALL_TREES.size})",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = com.example.ui.theme.EmeraldElectric,
                                modifier = Modifier.clickable { onOpenTreeCollection() }
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ownedTreeItems.forEach { item ->
                                SettingsOptionChip(
                                    label = item.speciesBaseName,
                                    selected = activeTreeId == item.id,
                                    onClick = { viewModel.selectActiveTree(item.id) }
                                )
                            }
                        }
                    }

                    SettingsDivider()

                    GroupedGlassRow(
                        icon = Icons.Rounded.Tune,
                        title = "Reduced Motion",
                        subtitle = "Minimizes canvas animation for extra responsiveness & battery",
                        trailing = {
                            EmeraldPillSwitch(
                                checked = uiState.reducedMotion,
                                onCheckedChange = { viewModel.updateReducedMotion(it) }
                            )
                        }
                    )
                }
            }

            // 7. Data & Backup
            item(key = "data_section_label") {
                SectionLabel("Data & Backup")
            }
            item(key = "data_container") {
                GroupedGlassContainer {
                    GroupedGlassRow(
                        icon = Icons.Rounded.Storage,
                        title = "Local Data Inventory",
                        subtitle = "${allSessions.size} sessions · ${allTrees.size} planted trees · ${plannerStats.totalTasks} study tasks · ${ownedTrees.size} unlocked species"
                    )

                    GroupedGlassRow(
                        icon = Icons.Rounded.Share,
                        iconTint = com.example.ui.theme.EmeraldElectric,
                        title = "Export Productivity Report",
                        subtitle = "Share or save your real focus history, stats & tasks",
                        onClick = { shareProductivityReport() },
                        modifier = Modifier.testTag("export_productivity_report_button")
                    )

                    GroupedGlassRow(
                        icon = Icons.Rounded.DeleteForever,
                        iconTint = com.example.ui.theme.RedInterrupted,
                        title = "Clear Forest, History & Achievements",
                        titleColor = com.example.ui.theme.RedInterrupted,
                        subtitle = "Permanently reset planted trees, history & unlocked milestones",
                        showDivider = false,
                        onClick = { showResetDialog = true }
                    )
                }
            }

            // 7b. Privacy & Permissions
            item(key = "privacy_section_label") {
                SectionLabel("Privacy & Permissions")
            }
            item(key = "privacy_container") {
                GroupedGlassContainer {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = com.example.ui.theme.EmeraldElectric,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "100% On-Device Sensor Processing",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = com.example.ui.theme.EmeraldElectric
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Camera and motion sensors run strictly on your device to verify placement stillness. Zero camera frames, photos, or sensor logs are uploaded.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        val liveCameraGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Camera: ${if (liveCameraGranted) "Granted" else "Not Granted"} · Notif: ${if (lockState.areNotificationsGranted) "On" else "Off"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = { showPermissionsSubDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Text("All Permissions", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            // 8. App Info
            item(key = "appinfo_section_label") {
                SectionLabel("Creator & App Information")
            }
            item(key = "appinfo_container") {
                LiquidGlassCard(highlighted = true, cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            com.example.presentation.profile.ProfileAvatarView(
                                displayInitial = "L",
                                avatarTreeId = com.example.domain.profile.CartoonAvatarCatalog.encode("cool_shades", "sunny_yellow"),
                                size = 48.dp,
                                isSignedIn = true
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Made by Lakshay Kumar",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Owner, Creator & Lead Developer · FoXus",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = com.example.ui.theme.EmeraldBright
                                )
                            }
                            if (isVerifiedOwner) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = com.example.ui.theme.EmeraldBright,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onOpenOwnerAdmin() }
                                        .testTag("owner_admin_console_entry")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AdminPanelSettings,
                                            contentDescription = "Admin Console",
                                            tint = ObsidianInk,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Admin Console",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = ObsidianInk
                                        )
                                    }
                                }
                            }
                        }
                        HorizontalDivider(color = GlassDivider, thickness = 0.6.dp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF04140B),
                                border = BorderStroke(1.dp, com.example.ui.theme.EmeraldElectric.copy(alpha = 0.4f)),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.foxus_logo_full),
                                    contentDescription = "FoXus Brand Logo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "FoXus — Focus · Study · Grow",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Version ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = com.example.ui.theme.EmeraldElectric
                                )
                            }
                        }
                        Text(
                            text = "FoXus v${BuildConfig.VERSION_NAME} · Privacy-First Student Productivity",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val remoteUpdate by viewModel.appUpdateConfig.collectAsStateWithLifecycle()
                        val updateReady = remoteUpdate.latestVersionCode > BuildConfig.VERSION_CODE &&
                            remoteUpdate.apkDownloadUrl.isNotBlank()
                        var isCheckingUpdates by remember { mutableStateOf(false) }
                        var checkUpdateMessage by remember { mutableStateOf<String?>(null) }
                        GroupedGlassRow(
                            icon = Icons.Rounded.Refresh,
                            iconTint = if (updateReady) Color(0xFFFBBF24) else com.example.ui.theme.EmeraldBright,
                            title = "Check for App Updates",
                            subtitle = when {
                                isCheckingUpdates -> "Checking Firebase for latest FoXus release..."
                                checkUpdateMessage != null -> checkUpdateMessage!!
                                updateReady -> "Update available: v${remoteUpdate.latestVersionName} (${remoteUpdate.latestVersionCode})"
                                else -> "Running latest build v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
                            },
                            badgeText = when {
                                isCheckingUpdates -> "..."
                                updateReady -> "UPDATE"
                                else -> "CHECK"
                            },
                            showDivider = false,
                            onClick = {
                                if (!isCheckingUpdates) {
                                    isCheckingUpdates = true
                                    checkUpdateMessage = null
                                    viewModel.checkForAppUpdatesNow { res ->
                                        isCheckingUpdates = false
                                        val cfg = res.getOrNull()
                                        checkUpdateMessage = when {
                                            res.isFailure -> res.exceptionOrNull()?.localizedMessage
                                                ?: "Could not check updates. Verify internet."
                                            cfg != null && cfg.latestVersionCode > BuildConfig.VERSION_CODE && cfg.apkDownloadUrl.isBlank() ->
                                                "v${cfg.latestVersionName} found, but Admin APK link is missing."
                                            cfg != null && cfg.latestVersionCode > BuildConfig.VERSION_CODE ->
                                                "Opening update prompt for v${cfg.latestVersionName}..."
                                            else ->
                                                "You're already up to date (v${BuildConfig.VERSION_NAME})"
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
            }

            // 8b. Support & Community (real links only — Share URL, WhatsApp Feedback, Privacy Policy & T&C)
            item(key = "support_section_label") {
                SectionLabel("Support & Community")
            }
            item(key = "support_container") {
                GroupedGlassContainer {
                    GroupedGlassRow(
                        icon = Icons.Rounded.Share,
                        iconTint = com.example.ui.theme.EmeraldBright,
                        title = "Share FoXus with a friend",
                        subtitle = "Share https://foxus-web.netlify.app",
                        onClick = {
                            runCatching {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Stay focused and build real study momentum with FoXus! Try it here: https://foxus-web.netlify.app"
                                    )
                                }
                                context.startActivity(
                                    Intent.createChooser(shareIntent, "Share FoXus").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            }
                        },
                        modifier = Modifier.testTag("share_foxus_button")
                    )
                    GroupedGlassRow(
                        icon = Icons.Rounded.Send,
                        iconTint = Color(0xFF25D366),
                        title = "Feedback on WhatsApp",
                        subtitle = "Chat with us (+91 8595520745)",
                        onClick = {
                            runCatching {
                                val waIntent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://wa.me/918595520745?text=Hi%20FoXus%20Team%2C%20I%20wanted%20to%20share%20feedback%20on%20FoXus%3A%20")
                                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                context.startActivity(waIntent)
                            }
                        },
                        modifier = Modifier.testTag("whatsapp_feedback_button")
                    )
                    GroupedGlassRow(
                        icon = Icons.Rounded.Info,
                        title = "Legal",
                        subtitle = "Privacy Policy & Terms and Conditions",
                        showDivider = false,
                        onClick = { showLegalDialog = true },
                        modifier = Modifier.testTag("legal_button")
                    )
                }
            }
        }

        // Sub-Category Dialog 1: Notifications & Alarms
        if (showNotificationsSubDialog) {
            val exactAlarmOk = ScheduleAlarmScheduler.canScheduleExactAlarms(context)
            AlertDialog(
                onDismissRequest = { showNotificationsSubDialog = false },
                containerColor = Color(0xFF0E1611),
                title = {
                    Text(
                        text = "Notifications & Alarms",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GroupedGlassRow(
                            icon = Icons.Rounded.Notifications,
                            iconTint = if (lockState.areNotificationsGranted) com.example.ui.theme.EmeraldBright else RedInterrupted,
                            title = "App Notifications",
                            subtitle = if (lockState.areNotificationsGranted) "Allowed" else "Tap to enable notifications",
                            badgeText = if (lockState.areNotificationsGranted) "ON" else "ALLOW",
                            onClick = {
                                if (!lockState.areNotificationsGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    openAppNotificationSettings()
                                }
                            }
                        )
                        GroupedGlassRow(
                            icon = Icons.Rounded.Timer,
                            iconTint = if (exactAlarmOk) com.example.ui.theme.EmeraldBright else Color(0xFFFFA726),
                            title = "Exact Schedule Alarms",
                            subtitle = if (exactAlarmOk) "Ready for exact study alarms" else "Tap to grant Alarms & Reminders access",
                            badgeText = if (exactAlarmOk) "READY" else "GRANT",
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        ScheduleAlarmScheduler.buildExactAlarmSettingsIntent(context)
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                }
                            }
                        )
                        GroupedGlassRow(
                            icon = Icons.Rounded.Notifications,
                            iconTint = com.example.ui.theme.EmeraldElectric,
                            title = "Daily Study Nudges",
                            subtitle = "Motivational reminders every 6h (tap row to test)",
                            onClick = { viewModel.sendMotivationalNotificationPreview() },
                            trailing = {
                                EmeraldPillSwitch(
                                    checked = motivationalEnabled,
                                    onCheckedChange = { enabled ->
                                        motivationalEnabled = enabled
                                        viewModel.updateMotivationalNotifications(enabled)
                                    }
                                )
                            }
                        )
                        GroupedGlassRow(
                            icon = Icons.Rounded.DoNotDisturbOn,
                            title = "Priority Do Not Disturb",
                            subtitle = if (lockState.isDndPermissionGranted) "DND permission ready" else "Tap to allow DND override during focus",
                            showDivider = false,
                            onClick = { openDndPolicySettings() },
                            trailing = {
                                EmeraldPillSwitch(
                                    checked = uiState.dndDuringFocusEnabled,
                                    onCheckedChange = { enabled ->
                                        viewModel.updateDndDuringFocus(enabled)
                                        if (enabled && !lockState.isDndPermissionGranted) openDndPolicySettings()
                                    }
                                )
                            }
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showNotificationsSubDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = PureWhiteCta, contentColor = ObsidianInk)
                    ) {
                        Text("Done", fontWeight = FontWeight.Bold)
                    }
                },
                shape = RoundedCornerShape(24.dp)
            )
        }

        // Sub-Category Dialog 2: System Permissions Center
        if (showPermissionsSubDialog) {
            val exactAlarmOk = ScheduleAlarmScheduler.canScheduleExactAlarms(context)
            val cameraOk = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
            val accessibilityOk = BlockerPrefsStore.hasAccessibilityPermission(context)
            val overlayOk = BlockerPrefsStore.hasOverlayPermission(context)
            val batteryOk = BlockerPrefsStore.isIgnoringBatteryOptimizations(context)

            AlertDialog(
                onDismissRequest = { showPermissionsSubDialog = false },
                containerColor = Color(0xFF0E1611),
                title = {
                    Text(
                        text = "System Permissions",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GroupedGlassRow(
                            icon = Icons.Rounded.Notifications,
                            iconTint = if (lockState.areNotificationsGranted) com.example.ui.theme.EmeraldBright else Color(0xFFFFA726),
                            title = "Notifications",
                            subtitle = if (lockState.areNotificationsGranted) "Granted" else "Tap to allow",
                            badgeText = if (lockState.areNotificationsGranted) "OK" else "GRANT",
                            onClick = { openAppNotificationSettings() }
                        )
                        GroupedGlassRow(
                            icon = Icons.Rounded.Timer,
                            iconTint = if (exactAlarmOk) com.example.ui.theme.EmeraldBright else Color(0xFFFFA726),
                            title = "Exact Alarms & Reminders",
                            subtitle = if (exactAlarmOk) "Granted" else "Tap to allow",
                            badgeText = if (exactAlarmOk) "OK" else "GRANT",
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        ScheduleAlarmScheduler.buildExactAlarmSettingsIntent(context)
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                }
                            }
                        )
                        val usageStatsOk = BlockerPrefsStore.hasUsageStatsPermission(context)
                        GroupedGlassRow(
                            icon = Icons.Rounded.Storage,
                            iconTint = if (usageStatsOk) com.example.ui.theme.EmeraldBright else Color(0xFFFFA726),
                            title = "Usage Access (App Blocker)",
                            subtitle = if (usageStatsOk) "Granted" else "Tap to enable Usage Access",
                            badgeText = if (usageStatsOk) "OK" else "GRANT",
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                }
                            }
                        )
                        GroupedGlassRow(
                            icon = Icons.Rounded.Shield,
                            iconTint = if (accessibilityOk) com.example.ui.theme.EmeraldBright else Color(0xFFFFA726),
                            title = "Accessibility Service",
                            subtitle = if (accessibilityOk) "Active" else "Tap to enable FoXus Blocker",
                            badgeText = if (accessibilityOk) "OK" else "ENABLE",
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                }
                            }
                        )
                        GroupedGlassRow(
                            icon = Icons.Rounded.Lock,
                            iconTint = if (overlayOk) com.example.ui.theme.EmeraldBright else Color(0xFFFFA726),
                            title = "Display Over Other Apps",
                            subtitle = if (overlayOk) "Granted" else "Tap to allow shield overlay",
                            badgeText = if (overlayOk) "OK" else "GRANT",
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                }
                            }
                        )
                        GroupedGlassRow(
                            icon = Icons.Rounded.Security,
                            iconTint = if (cameraOk && batteryOk) com.example.ui.theme.EmeraldBright else Color(0xFFFFA726),
                            title = "Camera & App Settings",
                            subtitle = "Camera: ${if (cameraOk) "Granted" else "Missing"} · Battery Exempt: ${if (batteryOk) "Yes" else "No"}",
                            badgeText = "OPEN",
                            showDivider = false,
                            onClick = { openAppDetailsSettings() }
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showPermissionsSubDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = PureWhiteCta, contentColor = ObsidianInk)
                    ) {
                        Text("Close", fontWeight = FontWeight.Bold)
                    }
                },
                shape = RoundedCornerShape(24.dp)
            )
        }

        // Academic Track Selector (Stitch Flow)
        if (showAcademicTrackDialog) {
            Dialog(
                onDismissRequest = { showAcademicTrackDialog = false },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                StitchAcademicOnboardingFlow(
                    initialTrack = PrepTrack.fromId(prepTrackRaw),
                    initialClass = CbseClassLevel.fromId(prepClassRaw),
                    initialStream = AcademicStream.fromId(prepStreamRaw),
                    onDismissOrBack = { showAcademicTrackDialog = false },
                    onCompleted = { track, cls, stream ->
                        viewModel.saveAcademicProfile(track.id, cls.id, stream.id)
                        showAcademicTrackDialog = false
                    }
                )
            }
        }

        // Legal Modal: Privacy Policy & Terms and Conditions
        if (showLegalDialog) {
            AlertDialog(
                onDismissRequest = { showLegalDialog = false },
                containerColor = Color(0xFF0E1611),
                title = {
                    Text(
                        text = "Privacy Policy & Terms",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "1. Privacy Policy",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF8DEB75)
                        )
                        Text(
                            text = "• On-Device Sensor & Blocker Privacy: Camera stillness detection, motion sensors, Usage Access, and Accessibility app blocking execute 100% locally on your device. No camera frames, keystrokes, or personal app contents are collected or uploaded.\n• Account & Cloud Sync: When you sign in with Google/Firebase, FoXus stores your display name, email, focus minutes, study tasks, and tree progress in Firebase to keep your data synced.\n• AI Study Coach: Prompts sent to Ekuu AI Coach are processed solely to generate study explanations and schedule help.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD5E2DA)
                        )
                        Text(
                            text = "2. Terms & Conditions",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF8DEB75)
                        )
                        Text(
                            text = "• FoXus PRO & Vouchers: PRO subscriptions and single-use FoXus vouchers grant time-limited access according to their stated plan duration (e.g. 15 Days or 1 Month). Sharing or unauthorized tampering is prohibited.\n• Support & Refunds: Contact support via WhatsApp at +91 8595520745 or visit https://foxus-web.netlify.app.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD5E2DA)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showLegalDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = PureWhiteCta, contentColor = ObsidianInk)
                    ) {
                        Text("I Understand", fontWeight = FontWeight.Bold)
                    }
                },
                shape = RoundedCornerShape(24.dp)
            )
        }

        // Edit Profile Dialog
        if (showEditProfileDialog) {
            EditProfileDialog(
                initialName = customDisplayName.ifBlank { authState.user?.displayName.orEmpty() },
                initialStudyNote = studyGoalNote,
                initialAvatarTreeId = avatarTreeId,
                photoUrl = authState.user?.photoUrl,
                avatarSeed = authState.user?.uid ?: customDisplayName,
                ownedTreeIds = ownedTrees,
                onSave = { name, note, treeAvatar ->
                    viewModel.saveProfileDetails(name, note, treeAvatar)
                    showEditProfileDialog = false
                },
                onDismiss = { showEditProfileDialog = false }
            )
        }

        // Reset Dialog
        if (showResetDialog) {
            AlertDialog(
                onDismissRequest = { showResetDialog = false },
                containerColor = MaterialTheme.colorScheme.surface,
                title = { Text("Reset forest & history?", fontWeight = FontWeight.Bold) },
                text = { Text("This will permanently remove all your grown trees, focus statistics, achievements, and session records.") },
                confirmButton = {
                    Button(
                        onClick = {
                            showResetDialog = false
                            viewModel.clearAllUserData()
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RedInterrupted)
                    ) {
                        Text("Reset Everything", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = { showResetDialog = false },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Cancel")
                    }
                },
                shape = RoundedCornerShape(26.dp)
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        ),
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        color = GlassDivider,
        thickness = 0.6.dp
    )
}

@Composable
private fun SettingsOptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) EmeraldElectric else Color(0xFF121C16),
        border = BorderStroke(
            1.dp,
            if (selected) EmeraldElectric else GlassBorderSubtle
        ),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (selected) ObsidianInk else Color.White,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun adminEntryCard(onOpenOwnerAdmin: () -> Unit) {
    LiquidGlassCard(highlighted = true, cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                com.example.presentation.profile.ProfileAvatarView(
                    displayInitial = "L",
                    avatarTreeId = com.example.domain.profile.CartoonAvatarCatalog.encode("cool_shades", "sunny_yellow"),
                    size = 48.dp,
                    isSignedIn = true
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Made by Lakshay Kumar",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Owner, Creator & Lead Developer · FoXus",
                        style = MaterialTheme.typography.bodySmall,
                        color = com.example.ui.theme.EmeraldBright
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = com.example.ui.theme.EmeraldBright,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onOpenOwnerAdmin() }
                        .testTag("owner_admin_console_entry")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = "Admin Console",
                            tint = ObsidianInk,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Admin Console",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ObsidianInk
                        )
                    }
                }
            }
            HorizontalDivider(color = GlassDivider, thickness = 0.6.dp)
            Text(
                text = "Owner-only dashboard for users, payments, vouchers, transfers & system.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}