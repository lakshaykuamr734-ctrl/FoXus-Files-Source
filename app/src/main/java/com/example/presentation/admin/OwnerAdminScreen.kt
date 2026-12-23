package com.example.presentation.admin

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.blocking.BlockerPrefsStore
import com.example.data.sync.AppUpdateConfig
import com.example.data.sync.OwnerBillingConfig
import com.example.domain.admin.OtaUpdateUrlHelper
import com.example.domain.admin.OwnerAdminPolicy
import com.example.domain.voucher.FoxusVoucherFormat
import com.example.presentation.MainViewModel
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldElectric
import com.example.ui.theme.EmeraldPillSwitch
import com.example.ui.theme.ErrorStateBanner
import com.example.ui.theme.FoxusObsidianBackdrop
import com.example.ui.theme.GradientSplitHeadline
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GoldPro
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.PureWhiteCta
import com.example.ui.theme.RedInterrupted
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val AdminSurfaceCard = Color(0xFF0E1612)
private val AdminSurfaceElevated = Color(0xFF141E18)
private val AdminBorderHairline = Color(0x22FFFFFF)
private val AdminAccentGreen = Color(0xFF8DEB75)
private val AdminMutedText = Color(0xFF8F9E95)

@Composable
fun OwnerAdminScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val adminState by viewModel.adminConsoleState.collectAsStateWithLifecycle()
    val isAdminUser by viewModel.isAdminUser.collectAsStateWithLifecycle()
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val ownerBilling by viewModel.ownerBillingConfig.collectAsStateWithLifecycle()
    val remoteUpdateCfg by viewModel.appUpdateConfig.collectAsStateWithLifecycle()
    val playBillingState by viewModel.playBillingState.collectAsStateWithLifecycle()
    val blockerRuntime by BlockerPrefsStore.runtimeFlow.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val autoVerifyNotifEnabled = remember(context) {
        com.example.notifications.OwnerUpiNotificationListener.isNotificationAccessEnabled(context)
    }
    val mufinPayPkg = remember(context) {
        com.example.notifications.OwnerUpiNotificationListener.findInstalledMufinPayPackage(context)
    }

    // 0: Overview, 1: Users, 2: Payments, 3: Vouchers, 4: Access & System
    var selectedTab by remember { mutableIntStateOf(0) }
    var userSearchQuery by remember { mutableStateOf("") }
    var userTierFilter by remember { mutableStateOf("ALL") }
    var voucherFilter by remember { mutableStateOf("ACTIVE") } // ACTIVE, USED, ALL

    // Collapsible accordion states to avoid vertical clutter
    var billingConfigExpanded by remember { mutableStateOf(false) }
    var otaConfigExpanded by remember { mutableStateOf(false) }
    var telemetryExpanded by remember { mutableStateOf(false) }

    // Form states
    var transferFromInput by remember { mutableStateOf("") }
    var transferToInput by remember { mutableStateOf("") }
    var transferNoteInput by remember { mutableStateOf("") }
    var promoteAdminEmailInput by remember { mutableStateOf("") }

    var upiIdInput by remember(ownerBilling.upiId) { mutableStateOf(ownerBilling.upiId) }
    var payeeNameInput by remember(ownerBilling.payeeName) { mutableStateOf(ownerBilling.payeeName) }
    var merchantCodeInput by remember(ownerBilling.merchantCode) { mutableStateOf(ownerBilling.merchantCode) }
    var yearlyPriceInput by remember(ownerBilling.yearlyPriceInr) { mutableStateOf(ownerBilling.yearlyPriceInr.toString()) }
    var monthlyPriceInput by remember(ownerBilling.monthlyPriceInr) { mutableStateOf(ownerBilling.monthlyPriceInr.toString()) }
    var promoEnabledInput by remember(ownerBilling.promoEnabled) { mutableStateOf(ownerBilling.promoEnabled) }
    var promoDiscountInput by remember(ownerBilling.promoDiscountPercent) { mutableStateOf(ownerBilling.promoDiscountPercent.toString()) }
    var promoDurationHoursInput by remember { mutableStateOf("24") }
    var receiptWebhookInput by remember(ownerBilling.receiptWebhookUrl) { mutableStateOf(ownerBilling.receiptWebhookUrl) }
    var ownerEmailInput by remember(ownerBilling.ownerNotificationEmail) { mutableStateOf(ownerBilling.ownerNotificationEmail) }
    var razorpayKeyInput by remember(ownerBilling.razorpayKeyId) { mutableStateOf(ownerBilling.razorpayKeyId) }
    var razorpayLinkInput by remember(ownerBilling.razorpayPaymentLink) { mutableStateOf(ownerBilling.razorpayPaymentLink) }
    var officialQrBase64Input by remember(ownerBilling.officialQrBase64) { mutableStateOf(ownerBilling.officialQrBase64) }
    var realtimeVoiceUrlInput by remember(adminState.realtimeVoiceEndpointUrl) { mutableStateOf(adminState.realtimeVoiceEndpointUrl) }
    var realtimeVoiceStatusMsg by remember { mutableStateOf<String?>(null) }

    var savedBanner by remember { mutableStateOf(false) }
    var scriptCopiedBanner by remember { mutableStateOf(false) }
    var voucherCopiedBanner by remember { mutableStateOf(false) }
    var rulesCopiedBanner by remember { mutableStateOf(false) }

    var customVoucherCodeInput by remember { mutableStateOf("") }
    var customVoucherDaysInput by remember { mutableStateOf("30") }

    var updateVersionCodeInput by remember(remoteUpdateCfg.latestVersionCode) {
        mutableStateOf((remoteUpdateCfg.latestVersionCode.takeIf { it > 0 } ?: (BuildConfig.VERSION_CODE + 1)).toString())
    }
    var updateVersionNameInput by remember(remoteUpdateCfg.latestVersionName) {
        mutableStateOf(remoteUpdateCfg.latestVersionName.ifBlank { BuildConfig.VERSION_NAME })
    }
    var updateApkUrlInput by remember(remoteUpdateCfg.apkDownloadUrl) { mutableStateOf(remoteUpdateCfg.apkDownloadUrl) }
    var updateNotesInput by remember(remoteUpdateCfg.releaseNotes) { mutableStateOf(remoteUpdateCfg.releaseNotes) }
    var updateForce by remember(remoteUpdateCfg.forceUpdate) { mutableStateOf(remoteUpdateCfg.forceUpdate) }
    var updatePublishMsg by remember { mutableStateOf<String?>(null) }
    var pickedApkUri by remember { mutableStateOf<Uri?>(null) }
    var pickedApkLabel by remember { mutableStateOf<String?>(null) }
    var githubRepoInput by remember { mutableStateOf(BlockerPrefsStore.getGitHubRepoSlug(context)) }
    var githubTokenInput by remember { mutableStateOf(BlockerPrefsStore.getGitHubToken(context)) }
    var isUploadingApk by remember { mutableStateOf(false) }
    var uploadProgress by remember { mutableStateOf(0f) }

    val qrPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val raw = android.graphics.BitmapFactory.decodeStream(stream)
                    if (raw != null) {
                        val maxSide = maxOf(raw.width, raw.height).coerceAtLeast(1)
                        val scale = if (maxSide > 420) 420f / maxSide.toFloat() else 1f
                        val scaled = if (scale < 1f) {
                            android.graphics.Bitmap.createScaledBitmap(
                                raw,
                                (raw.width * scale).toInt().coerceAtLeast(1),
                                (raw.height * scale).toInt().coerceAtLeast(1),
                                true
                            )
                        } else raw
                        val bos = java.io.ByteArrayOutputStream()
                        scaled.compress(android.graphics.Bitmap.CompressFormat.JPEG, 78, bos)
                        officialQrBase64Input = android.util.Base64.encodeToString(bos.toByteArray(), android.util.Base64.NO_WRAP)
                        savedBanner = false
                    }
                }
            }
        }
    }

    val apkPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            pickedApkUri = uri
            pickedApkLabel = uri.lastPathSegment?.substringAfterLast('/') ?: "Selected APK"
            updatePublishMsg = "APK selected: $pickedApkLabel"
        }
    }

    LaunchedEffect(isAdminUser) {
        if (isAdminUser) viewModel.refreshAdminDashboard()
    }

    LaunchedEffect(adminState.transferResultMessage) {
        val msg = adminState.transferResultMessage.orEmpty()
        if (msg.isNotBlank() && !msg.contains("denied", ignoreCase = true) &&
            !msg.contains("not found", ignoreCase = true) &&
            !msg.contains("fail", ignoreCase = true) &&
            !msg.contains("cannot", ignoreCase = true) &&
            !msg.contains("already", ignoreCase = true) &&
            !msg.contains("Error", ignoreCase = true)
        ) {
            transferFromInput = ""
            transferToInput = ""
            transferNoteInput = ""
        }
    }

    val darkBackdrop = Brush.verticalGradient(
        colors = listOf(Color(0xFF0A140F), Color(0xFF07100C), Color(0xFF040705))
    )

    if (!isAdminUser) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(darkBackdrop)
                .padding(24.dp)
                .testTag("owner_admin_denied_screen"),
            contentAlignment = Alignment.Center
        ) {
            AdminCard(highlighted = false) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = RedInterrupted, modifier = Modifier.size(38.dp))
                    Text(
                        text = "Administrator Access Required",
                        fontFamily = PlusJakartaSansFontFamily,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = "Protected by Firebase RBAC. Sign in with an authorized owner or promoted admin email.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AdminMutedText
                    )
                    Button(
                        onClick = onBack,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PureWhiteCta, contentColor = ObsidianInk)
                    ) {
                        Text("Go Back", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    FoxusObsidianBackdrop(
        modifier = modifier.testTag("owner_admin_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(top = 12.dp, bottom = 36.dp, start = 18.dp, end = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Crisp Executive Header
            item(key = "admin_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = CircleShape,
                            color = AdminSurfaceElevated,
                            border = BorderStroke(1.dp, AdminBorderHairline),
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .clickable { onBack() }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                GradientSplitHeadline(
                                    boldPart = "Admin ",
                                    regularPart = "Console",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontSize = 20.sp,
                                        letterSpacing = (-0.4).sp
                                    )
                                )
                                Surface(shape = RoundedCornerShape(6.dp), color = GoldPro) {
                                    Text("ADMIN", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = ObsidianInk, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                            Text(
                                text = authState.user?.email ?: OwnerAdminPolicy.OWNER_DISPLAY_NAME,
                                style = MaterialTheme.typography.labelSmall,
                                color = AdminMutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AdminSurfaceElevated,
                        border = BorderStroke(1.dp, AdminBorderHairline),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { viewModel.refreshAdminDashboard() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = AdminAccentGreen, modifier = Modifier.size(16.dp))
                            Text("Sync", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        }
                    }
                }
            }

            // Segmented Tab Strip
            item(key = "admin_tabs") {
                val pendingCount = adminState.pendingClaims.count { it.status == "PENDING" }
                val tabs = listOf(
                    "Overview",
                    "Users (${adminState.users.size})",
                    if (pendingCount > 0) "Payments ($pendingCount)" else "Payments",
                    "Vouchers (${adminState.vouchers.size})",
                    "Access & System"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEachIndexed { idx, label ->
                        val active = selectedTab == idx
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) PureWhiteCta else AdminSurfaceCard,
                            border = BorderStroke(1.dp, if (active) PureWhiteCta else AdminBorderHairline),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedTab = idx }
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (active) ObsidianInk else Color(0xFFD0DAD3),
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            if (adminState.isLoading) {
                item(key = "admin_loading") {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().height(2.5.dp).clip(RoundedCornerShape(2.dp)),
                        color = AdminAccentGreen,
                        trackColor = Color(0x1CFFFFFF)
                    )
                }
            }

            // Friendly PERMISSION_DENIED helper
            adminState.errorMessage?.let { err ->
                item(key = "admin_error") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ErrorStateBanner(message = err)
                        if (err.contains("PERMISSION_DENIED", ignoreCase = true) || err.contains("permission", ignoreCase = true)) {
                            AdminCard(highlighted = true) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Firestore Rules Update Required",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = AmberWarning
                                    )
                                    Text(
                                        text = "Copy the updated rules below (includes case-insensitive owner matching, admin_emails & single-use vouchers) and publish in Firebase Console.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AdminMutedText
                                    )
                                    Button(
                                        onClick = {
                                            clipboard.setText(
                                                AnnotatedString(
                                                    OwnerAdminPolicy.buildFirestoreSecurityRules(
                                                        currentEmail = authState.user?.email,
                                                        currentUid = authState.user?.uid
                                                    )
                                                )
                                            )
                                            rulesCopiedBanner = true
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = AdminAccentGreen, contentColor = ObsidianInk),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (rulesCopiedBanner) "Rules Copied! Publish in Firebase Console" else "Copy Updated Firestore Rules",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            when (selectedTab) {
                // ================================================================================
                // TAB 0 — OVERVIEW
                // ================================================================================
                0 -> {
                    item(key = "overview_kpis") {
                        val proCount = adminState.users.count { it.proUnlocked }
                        val freeCount = (adminState.users.size - proCount).coerceAtLeast(0)
                        val pendingClaimsCount = adminState.pendingClaims.count { it.status == "PENDING" }
                        val totalHours = adminState.users.sumOf { it.totalFocusMinutes } / 60L

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                AdminKpiTile("Total Users", "${adminState.users.size}", "$freeCount free", Modifier.weight(1f)) { selectedTab = 1 }
                                AdminKpiTile("Active PRO", "$proCount", "${adminState.vouchers.count { !it.isRedeemed && it.isActive }} vouchers left", Modifier.weight(1f), GoldPro) { selectedTab = 3 }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                AdminKpiTile(
                                    "Pending Claims",
                                    "$pendingClaimsCount",
                                    if (pendingClaimsCount > 0) "Needs review" else "All clear",
                                    Modifier.weight(1f),
                                    if (pendingClaimsCount > 0) AmberWarning else AdminAccentGreen
                                ) { selectedTab = 2 }
                                AdminKpiTile("Total Study", "${totalHours}h", "${adminState.rooms.size} live rooms", Modifier.weight(1f)) { selectedTab = 4 }
                            }
                        }
                    }

                    item(key = "overview_quick_status") {
                        AdminCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Live Billing & Access Summary", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("UPI: ${ownerBilling.upiId}", style = MaterialTheme.typography.labelSmall, color = AdminMutedText)
                                    Text("1 Mo: ₹${ownerBilling.monthlyPriceInr} · 1 Yr: ₹${ownerBilling.yearlyPriceInr}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = AdminAccentGreen)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Promoted Admins: ${adminState.promotedAdmins.size}", style = MaterialTheme.typography.labelSmall, color = AdminMutedText)
                                    Text(if (ownerBilling.promoEnabled) "${ownerBilling.promoDiscountPercent}% Promo ON" else "Promo OFF", style = MaterialTheme.typography.labelSmall, color = if (ownerBilling.promoEnabled) GoldPro else AdminMutedText)
                                }
                            }
                        }
                    }

                    item(key = "overview_audit_hdr") {
                        SectionTitle("Recent Admin Activity (${adminState.auditLogs.size})")
                    }
                    if (adminState.auditLogs.isEmpty()) {
                        item(key = "overview_audit_empty") {
                            AdminCard {
                                Text(
                                    text = "No audit events recorded yet.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AdminMutedText,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(adminState.auditLogs.take(6), key = { "ov_${it.id}" }) { log ->
                            AdminCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(log.action, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = AdminAccentGreen)
                                        Text(log.details, style = MaterialTheme.typography.bodySmall, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(log.targetEmail.ifBlank { log.targetUid.take(8) }, style = MaterialTheme.typography.labelSmall, color = GoldPro)
                                }
                            }
                        }
                    }
                }

                // ================================================================================
                // TAB 1 — USERS
                // ================================================================================
                1 -> {
                    item(key = "users_search") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = userSearchQuery,
                                onValueChange = { userSearchQuery = it },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = AdminAccentGreen) },
                                placeholder = { Text("Search users by name, email or UID...") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(
                                    "ALL" to "All (${adminState.users.size})",
                                    "PRO" to "PRO (${adminState.users.count { it.proUnlocked }})",
                                    "FREE" to "Free (${adminState.users.count { !it.proUnlocked }})"
                                ).forEach { (key, label) ->
                                    val sel = userTierFilter == key
                                    FilterChipPill(label = label, selected = sel) { userTierFilter = key }
                                }
                            }
                        }
                    }

                    val filteredUsers = adminState.users.filter { user ->
                        val matchesTier = when (userTierFilter) {
                            "PRO" -> user.proUnlocked
                            "FREE" -> !user.proUnlocked
                            else -> true
                        }
                        val q = userSearchQuery.trim()
                        val matchesQuery = q.isBlank() ||
                            user.displayName.contains(q, ignoreCase = true) ||
                            user.email.contains(q, ignoreCase = true) ||
                            user.uid.contains(q, ignoreCase = true)
                        matchesTier && matchesQuery
                    }

                    if (filteredUsers.isEmpty()) {
                        item(key = "users_empty") {
                            AdminCard {
                                Text(
                                    text = if (adminState.isLoading) "Loading user directory..." else "No users match \"$userSearchQuery\".",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AdminMutedText,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(filteredUsers, key = { it.uid }) { user ->
                            AdminCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(if (user.proUnlocked) GoldPro.copy(alpha = 0.2f) else AdminSurfaceElevated),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = user.displayName.take(1).uppercase(),
                                                fontWeight = FontWeight.Bold,
                                                color = if (user.proUnlocked) GoldPro else Color.White
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text(
                                                    text = user.displayName,
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (user.proUnlocked) {
                                                    Surface(shape = RoundedCornerShape(5.dp), color = GoldPro) {
                                                        Text("PRO", fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold, color = ObsidianInk, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                                                    }
                                                }
                                            }
                                            Text(
                                                text = user.email.ifBlank { user.uid },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = AdminAccentGreen,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${user.totalFocusMinutes}m · Lvl ${user.forestLevel} · ${user.treeCount} trees",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = AdminMutedText
                                            )
                                        }
                                    }
                                    EmeraldPillSwitch(
                                        checked = user.proUnlocked,
                                        onCheckedChange = { unlocked -> viewModel.adminToggleUserPro(user.uid, unlocked) }
                                    )
                                }
                            }
                        }
                    }
                }

                // ================================================================================
                // TAB 2 — PAYMENTS (Pending Queue First + Collapsible Billing Setup)
                // ================================================================================
                2 -> {
                    item(key = "payments_claims_hdr") {
                        SectionTitle("Payment Requests (${adminState.pendingClaims.count { it.status == "PENDING" }} pending)")
                    }
                    if (adminState.pendingClaims.isEmpty()) {
                        item(key = "no_claims") {
                            AdminCard {
                                Text(
                                    text = "No UPI payment requests submitted yet.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AdminMutedText,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(adminState.pendingClaims, key = { it.claimId }) { claim ->
                            AdminCard(highlighted = claim.status == "PENDING") {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${claim.displayName} • ₹${claim.amountInr}", fontWeight = FontWeight.Bold, color = Color.White)
                                        Text("${claim.planLabel} · UTR: ${claim.utrNumber}", style = MaterialTheme.typography.labelSmall, color = AdminAccentGreen)
                                        Text(claim.email, style = MaterialTheme.typography.labelSmall, color = AdminMutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    if (claim.status == "PENDING") {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            OutlinedButton(
                                                onClick = { viewModel.adminResolveUpiClaim(claim.claimId, claim.uid, false) },
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Text("Decline", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RedInterrupted)
                                            }
                                            Button(
                                                onClick = { viewModel.adminResolveUpiClaim(claim.claimId, claim.uid, true) },
                                                shape = RoundedCornerShape(10.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = AdminAccentGreen, contentColor = ObsidianInk),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                Text("Approve", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    } else {
                                        Text(claim.status, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = AdminMutedText)
                                    }
                                }
                            }
                        }
                    }

                    // Collapsible Payment & Promo Configuration
                    item(key = "payments_config_accordion") {
                        AdminCard {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                AccordionHeaderRow(
                                    icon = Icons.Rounded.Payment,
                                    title = "UPI, Pricing, Promo & Receipt Settings",
                                    subtitle = "UPI: ${ownerBilling.upiId} · ₹${ownerBilling.monthlyPriceInr}/mo",
                                    expanded = billingConfigExpanded
                                ) { billingConfigExpanded = !billingConfigExpanded }

                                AnimatedVisibility(visible = billingConfigExpanded) {
                                    Column(
                                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OutlinedTextField(value = upiIdInput, onValueChange = { upiIdInput = it; savedBanner = false }, label = { Text("Owner UPI ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                        OutlinedTextField(value = payeeNameInput, onValueChange = { payeeNameInput = it; savedBanner = false }, label = { Text("Payee Display Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                        OutlinedTextField(value = merchantCodeInput, onValueChange = { merchantCodeInput = it.filter(Char::isDigit).take(4); savedBanner = false }, label = { Text("MCC (Optional)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            OutlinedTextField(value = monthlyPriceInput, onValueChange = { monthlyPriceInput = it.filter(Char::isDigit) }, label = { Text("1 Month (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                                            OutlinedTextField(value = yearlyPriceInput, onValueChange = { yearlyPriceInput = it.filter(Char::isDigit) }, label = { Text("Yearly (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                                        }
                                        OutlinedTextField(value = ownerEmailInput, onValueChange = { ownerEmailInput = it; savedBanner = false }, label = { Text("Owner Alert Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                        OutlinedTextField(value = receiptWebhookInput, onValueChange = { receiptWebhookInput = it; savedBanner = false }, label = { Text("Apps Script Webhook URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                        OutlinedTextField(value = razorpayKeyInput, onValueChange = { razorpayKeyInput = it; savedBanner = false }, label = { Text("Razorpay Key ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                        OutlinedTextField(value = razorpayLinkInput, onValueChange = { razorpayLinkInput = it; savedBanner = false }, label = { Text("Payment Link URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            OutlinedButton(onClick = { qrPickerLauncher.launch("image/*") }, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                                                Text(if (officialQrBase64Input.isNotBlank()) "Change QR Image" else "Upload QR Image", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                            if (officialQrBase64Input.isNotBlank()) {
                                                OutlinedButton(onClick = { officialQrBase64Input = ""; savedBanner = false }, shape = RoundedCornerShape(12.dp)) {
                                                    Text("Clear", fontSize = 11.sp, color = AmberWarning)
                                                }
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                clipboard.setText(AnnotatedString(OwnerAdminPolicy.GOOGLE_APPS_SCRIPT_EMAIL_TEMPLATE))
                                                scriptCopiedBanner = true
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(if (scriptCopiedBanner) "Script Copied!" else "Copy Free Gmail Receipt Script", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("Show Promo Banner", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = Color.White)
                                                Text("Controls Home & Paywall discount countdown", style = MaterialTheme.typography.labelSmall, color = AdminMutedText)
                                            }
                                            EmeraldPillSwitch(checked = promoEnabledInput, onCheckedChange = { promoEnabledInput = it; savedBanner = false })
                                        }
                                        if (promoEnabledInput) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                OutlinedTextField(value = promoDiscountInput, onValueChange = { promoDiscountInput = it.filter(Char::isDigit); savedBanner = false }, label = { Text("Discount %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                                                OutlinedTextField(value = promoDurationHoursInput, onValueChange = { promoDurationHoursInput = it.filter(Char::isDigit); savedBanner = false }, label = { Text("Hours (0=No Timer)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                                            }
                                        }
                                        Button(
                                            onClick = {
                                                val hoursVal = promoDurationHoursInput.toLongOrNull() ?: 0L
                                                val promoEnds = if (promoEnabledInput && hoursVal > 0L) System.currentTimeMillis() + hoursVal * 3600_000L else 0L
                                                viewModel.saveOwnerBillingConfig(
                                                    OwnerBillingConfig(
                                                        upiId = upiIdInput.trim(),
                                                        payeeName = payeeNameInput.trim().ifBlank { "Lakshay Kumar" },
                                                        merchantCode = merchantCodeInput.trim(),
                                                        yearlyPriceInr = yearlyPriceInput.toIntOrNull() ?: 299,
                                                        monthlyPriceInr = monthlyPriceInput.toIntOrNull() ?: 99,
                                                        promoEnabled = promoEnabledInput,
                                                        promoDiscountPercent = (promoDiscountInput.toIntOrNull() ?: 70).coerceIn(5, 95),
                                                        promoEndsAtEpochMs = promoEnds,
                                                        receiptWebhookUrl = receiptWebhookInput.trim(),
                                                        ownerNotificationEmail = ownerEmailInput.trim().ifBlank { "lakshaykumar734@gmail.com" },
                                                        razorpayKeyId = razorpayKeyInput.trim(),
                                                        razorpayPaymentLink = razorpayLinkInput.trim(),
                                                        officialQrBase64 = officialQrBase64Input.trim()
                                                    )
                                                )
                                                savedBanner = true
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = PureWhiteCta, contentColor = ObsidianInk),
                                            modifier = Modifier.fillMaxWidth()
                                        ) { Text("Save Billing Settings", fontWeight = FontWeight.Bold) }
                                        if (savedBanner) {
                                            Text("Saved payment config to Firestore.", style = MaterialTheme.typography.labelSmall, color = AdminAccentGreen)
                                        }

                                        androidx.compose.material3.HorizontalDivider(color = GlassBorderSubtle, modifier = Modifier.padding(vertical = 8.dp))
                                        Text("Realtime Voice 2.0 Server (OpenAI WebRTC)", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
                                        Text(
                                            text = "Deploy backend/openai-realtime-token with OPENAI_API_KEY and paste its HTTPS /realtime/session URL here.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AdminMutedText
                                        )
                                        OutlinedTextField(
                                            value = realtimeVoiceUrlInput,
                                            onValueChange = { realtimeVoiceUrlInput = it; realtimeVoiceStatusMsg = null },
                                            label = { Text("Realtime Token Endpoint URL (https://.../realtime/session)") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        OutlinedButton(
                                            onClick = {
                                                viewModel.saveRealtimeVoiceEndpoint(realtimeVoiceUrlInput) { res ->
                                                    realtimeVoiceStatusMsg = if (res.isSuccess) {
                                                        "Saved app_config/realtime_voice.tokenEndpointUrl to Firestore!"
                                                    } else {
                                                        res.exceptionOrNull()?.localizedMessage ?: "Failed to save endpoint URL."
                                                    }
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Save Realtime Voice URL", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                        realtimeVoiceStatusMsg?.let { msg ->
                                            Text(
                                                text = msg,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (msg.startsWith("Saved")) AdminAccentGreen else RedInterrupted
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // MufinPay & Google Play Compact Diagnostics
                    item(key = "payments_mufin_play") {
                        AdminCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("MufinPay Auto-Verify", fontWeight = FontWeight.Bold, color = Color.White)
                                    Surface(shape = RoundedCornerShape(8.dp), color = if (autoVerifyNotifEnabled) AdminAccentGreen.copy(alpha = 0.2f) else Color(0x28FFA726)) {
                                        Text(
                                            text = if (autoVerifyNotifEnabled) "ACTIVE" else "SETUP NEEDED",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (autoVerifyNotifEnabled) AdminAccentGreen else AmberWarning,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            runCatching {
                                                context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Listener Settings", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                                    if (mufinPayPkg != null) {
                                        OutlinedButton(
                                            onClick = {
                                                runCatching {
                                                    context.packageManager.getLaunchIntentForPackage(mufinPayPkg)?.let {
                                                        it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                        context.startActivity(it)
                                                    }
                                                }
                                            }
                                        ) { Text("Open MufinPay", fontSize = 11.sp, color = GoldPro) }
                                    }
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(Icons.Rounded.ShoppingBag, contentDescription = null, tint = AdminAccentGreen, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Play Billing: ${playBillingState.statusLabel}", style = MaterialTheme.typography.labelSmall, color = AdminMutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Text(
                                        text = "Reconnect",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = AdminAccentGreen,
                                        modifier = Modifier.clickable { viewModel.reconnectPlayBilling() }.padding(6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // ================================================================================
                // TAB 3 — VOUCHERS (Dedicated, Clean Single-Use & Custom Voucher Manager)
                // ================================================================================
                3 -> {
                    val autoVouchers = adminState.vouchers.filter { !it.batchId.startsWith("CUSTOM-") }
                    val totalAutoVouchers = autoVouchers.size
                    val availableVouchers = adminState.vouchers.count { !it.isRedeemed && it.isActive }
                    val redeemedVouchers = adminState.vouchers.count { it.isRedeemed || !it.isActive }

                    item(key = "vouchers_batch_card") {
                        AdminCard(highlighted = true) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.Key, contentDescription = null, tint = GoldPro)
                                    Column {
                                        Text("Single-Use FoXus Vouchers", fontWeight = FontWeight.Bold, color = Color.White)
                                        Text("Batch of 50 (25 × 1 Month + 25 × 15 Days) · Auto-deactivates after 1 use", style = MaterialTheme.typography.labelSmall, color = AdminMutedText)
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    AdminKpiTile("Auto Batch", "$totalAutoVouchers/50", "", Modifier.weight(1f)) {}
                                    AdminKpiTile("Available", "$availableVouchers", "", Modifier.weight(1f), AdminAccentGreen) {}
                                    AdminKpiTile("Used", "$redeemedVouchers", "", Modifier.weight(1f), AdminMutedText) {}
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    Button(
                                        onClick = {
                                            voucherCopiedBanner = false
                                            viewModel.generateFoxusVouchers()
                                        },
                                        enabled = !adminState.isGeneratingVouchers && totalAutoVouchers < 50,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldPro, contentColor = ObsidianInk),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = when {
                                                adminState.isGeneratingVouchers -> "Generating..."
                                                totalAutoVouchers == 0 -> "Generate 50 Codes"
                                                totalAutoVouchers >= 50 -> "50 Ready"
                                                else -> "Fill 50 (${50 - totalAutoVouchers})"
                                            },
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    if (availableVouchers > 0) {
                                        OutlinedButton(
                                            onClick = {
                                                val unused = adminState.vouchers
                                                    .filter { !it.isRedeemed && it.isActive }
                                                    .joinToString("\n") { "${it.displayCode} (${it.durationDays}d PRO)" }
                                                clipboard.setText(AnnotatedString(unused))
                                                voucherCopiedBanner = true
                                                viewModel.clearVoucherActionMessage()
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = if (voucherCopiedBanner) "Copied!" else "Copy Unused",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (voucherCopiedBanner) AdminAccentGreen else Color.White
                                            )
                                        }
                                    }
                                }
                                adminState.voucherActionMessage?.let { msg ->
                                    val isPermErr = msg.contains("PERMISSION_DENIED", ignoreCase = true) || msg.contains("permission", ignoreCase = true)
                                    Text(msg, style = MaterialTheme.typography.labelSmall, color = if (isPermErr || msg.startsWith("Error")) AmberWarning else AdminAccentGreen)
                                    if (isPermErr) {
                                        Button(
                                            onClick = {
                                                clipboard.setText(AnnotatedString(OwnerAdminPolicy.buildFirestoreSecurityRules(authState.user?.email, authState.user?.uid)))
                                                rulesCopiedBanner = true
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = AmberWarning, contentColor = ObsidianInk),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(if (rulesCopiedBanner) "Rules Copied! Publish in Firebase" else "Copy Firestore Rules to Fix PERMISSION_DENIED", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Custom Code Creator
                    item(key = "vouchers_custom_creator") {
                        AdminCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Create Custom Voucher Code", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = customVoucherCodeInput,
                                        onValueChange = { customVoucherCodeInput = FoxusVoucherFormat.formatAsTyped(it) },
                                        label = { Text("Code (e.g. MYSTIC10 or LAKSH-DLSDD-2455)") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = customVoucherDaysInput,
                                        onValueChange = { customVoucherDaysInput = it.filter(Char::isDigit).take(4) },
                                        label = { Text("Days") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.width(84.dp)
                                    )
                                }
                                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(7 to "7d", 15 to "15d", 30 to "1 Mo", 90 to "3 Mo", 365 to "1 Yr").forEach { (days, title) ->
                                        FilterChipPill(label = title, selected = customVoucherDaysInput.toIntOrNull() == days) {
                                            customVoucherDaysInput = days.toString()
                                        }
                                    }
                                }
                                val parsedDays = (customVoucherDaysInput.toIntOrNull() ?: 30).coerceIn(1, 3650)
                                Button(
                                    onClick = {
                                        viewModel.generateCustomFoxusVoucher(customVoucherCodeInput.trim(), parsedDays)
                                        customVoucherCodeInput = ""
                                    },
                                    enabled = FoxusVoucherFormat.isValidShape(customVoucherCodeInput) && !adminState.isGeneratingVouchers,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = AdminAccentGreen, contentColor = ObsidianInk),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Create Custom Code (${parsedDays}d PRO)", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Filter strip + individual flat lazy items (no nested scroll lag!)
                    item(key = "vouchers_list_filter") {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            SectionTitle("Voucher Directory")
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("ACTIVE" to "Unused ($availableVouchers)", "USED" to "Used ($redeemedVouchers)", "ALL" to "All").forEach { (k, lbl) ->
                                    FilterChipPill(label = lbl, selected = voucherFilter == k) { voucherFilter = k }
                                }
                            }
                        }
                    }

                    val shownVouchers = adminState.vouchers.filter { v ->
                        when (voucherFilter) {
                            "ACTIVE" -> !v.isRedeemed && v.isActive
                            "USED" -> v.isRedeemed || !v.isActive
                            else -> true
                        }
                    }.sortedWith(compareBy({ it.isRedeemed || !it.isActive }, { it.createdAtMs }))

                    if (shownVouchers.isEmpty()) {
                        item(key = "vouchers_empty_list") {
                            AdminCard {
                                Text(
                                    text = "No vouchers in \"$voucherFilter\" filter yet.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AdminMutedText,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(shownVouchers, key = { "v_${it.code}" }) { voucher ->
                            val isConsumed = voucher.isRedeemed || !voucher.isActive
                            AdminCard(highlighted = !isConsumed) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = !isConsumed) {
                                            clipboard.setText(AnnotatedString(voucher.displayCode))
                                            voucherCopiedBanner = true
                                        }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = voucher.displayCode,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold),
                                            color = if (isConsumed) AdminMutedText else Color.White
                                        )
                                        Text(
                                            text = if (isConsumed) {
                                                "Used by ${voucher.redeemedByName.ifBlank { voucher.redeemedByEmail.ifBlank { voucher.redeemedBy } }} · ${voucher.durationDays}d"
                                            } else {
                                                "${voucher.durationDays} Days PRO · Single-Use"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isConsumed) AdminMutedText else AdminAccentGreen
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isConsumed) Color(0x14FFFFFF) else GoldPro.copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = if (isConsumed) "USED" else "COPY",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (isConsumed) AdminMutedText else GoldPro,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ================================================================================
                // TAB 4 — ACCESS & SYSTEM (Admin Roles, PRO Transfer, OTA Updates, Rooms)
                // ================================================================================
                4 -> {
                    item(key = "access_delegate_admin") {
                        AdminCard(highlighted = true) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = AdminAccentGreen)
                                    Text("Delegate Admin Access (Any Gmail)", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                Text(
                                    text = "Promoted Gmail accounts immediately unlock Admin Console & Firestore admin rights.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AdminMutedText
                                )
                                OutlinedTextField(
                                    value = promoteAdminEmailInput,
                                    onValueChange = { promoteAdminEmailInput = it; viewModel.clearAdminRoleMessage() },
                                    label = { Text("Gmail Address (e.g. partner@gmail.com)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        viewModel.grantAdminByEmail(promoteAdminEmailInput.trim())
                                        promoteAdminEmailInput = ""
                                    },
                                    enabled = promoteAdminEmailInput.contains("@") && !adminState.isUpdatingAdminRole,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = AdminAccentGreen, contentColor = ObsidianInk),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(if (adminState.isUpdatingAdminRole) "Updating..." else "Grant Admin Permission", fontWeight = FontWeight.Bold)
                                }
                                adminState.adminRoleActionMessage?.let { msg ->
                                    Text(msg, style = MaterialTheme.typography.labelSmall, color = if (msg.startsWith("Error")) RedInterrupted else AdminAccentGreen)
                                }
                                adminState.promotedAdmins.forEach { promoted ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(AdminSurfaceElevated)
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(promoted.email, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = Color.White)
                                            if (promoted.grantedByEmail.isNotBlank()) {
                                                Text("By ${promoted.grantedByEmail}", style = MaterialTheme.typography.labelSmall, color = AdminMutedText)
                                            }
                                        }
                                        Text(
                                            text = "Revoke",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = RedInterrupted,
                                            modifier = Modifier.clickable { viewModel.revokeAdminByEmail(promoted.email) }.padding(6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "access_pro_transfer") {
                        AdminCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = GoldPro)
                                    Text("Transfer or Grant PRO", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                OutlinedTextField(value = transferFromInput, onValueChange = { transferFromInput = it }, label = { Text("From Email / UID (blank = Direct Grant)") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = transferToInput, onValueChange = { transferToInput = it }, label = { Text("Destination Email or UID *") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = transferNoteInput, onValueChange = { transferNoteInput = it }, label = { Text("Audit Reason / Note") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = { viewModel.adminTransferPro(transferFromInput, transferToInput, transferNoteInput) },
                                    enabled = transferToInput.isNotBlank() && !adminState.isTransferringPro,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = PureWhiteCta, contentColor = ObsidianInk),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(if (adminState.isTransferringPro) "Transferring..." else "Execute PRO Transfer", fontWeight = FontWeight.Bold)
                                }
                                adminState.transferResultMessage?.let { msg ->
                                    val isErr = msg.contains("denied", ignoreCase = true) || msg.contains("fail", ignoreCase = true) || msg.contains("not found", ignoreCase = true)
                                    Text(msg, style = MaterialTheme.typography.labelSmall, color = if (isErr) RedInterrupted else AdminAccentGreen)
                                }
                            }
                        }
                    }

                    item(key = "system_ota_accordion") {
                        AdminCard {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                AccordionHeaderRow(
                                    icon = Icons.Rounded.SystemUpdate,
                                    title = "Push App Update (OTA)",
                                    subtitle = "Live v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                                    expanded = otaConfigExpanded
                                ) { otaConfigExpanded = !otaConfigExpanded }

                                AnimatedVisibility(visible = otaConfigExpanded) {
                                    Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedTextField(value = updateVersionCodeInput, onValueChange = { updateVersionCodeInput = it.filter(Char::isDigit) }, label = { Text("Version Code") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                                            OutlinedTextField(value = updateVersionNameInput, onValueChange = { updateVersionNameInput = it }, label = { Text("Version Name") }, singleLine = true, modifier = Modifier.weight(1f))
                                        }
                                        OutlinedTextField(value = githubRepoInput, onValueChange = { githubRepoInput = it }, label = { Text("GitHub Repo (user/repo)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                        OutlinedTextField(value = githubTokenInput, onValueChange = { githubTokenInput = it }, label = { Text("GitHub Token (device-local)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                        OutlinedButton(onClick = { apkPickerLauncher.launch(arrayOf("*/*")) }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                            Text(pickedApkLabel ?: "Pick APK File", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                        if (pickedApkUri != null) {
                                            Button(
                                                enabled = !isUploadingApk,
                                                onClick = {
                                                    val uri = pickedApkUri ?: return@Button
                                                    isUploadingApk = true
                                                    uploadProgress = 0.05f
                                                    viewModel.uploadApkUriAndPushUpdate(
                                                        apkUri = uri,
                                                        repoSlug = githubRepoInput,
                                                        githubToken = githubTokenInput,
                                                        versionCode = (updateVersionCodeInput.toIntOrNull() ?: BuildConfig.VERSION_CODE).coerceAtLeast(BuildConfig.VERSION_CODE),
                                                        versionName = updateVersionNameInput.trim().ifBlank { BuildConfig.VERSION_NAME },
                                                        releaseNotes = updateNotesInput.trim(),
                                                        forceUpdate = updateForce,
                                                        onProgress = { uploadProgress = it },
                                                        onResult = { res ->
                                                            isUploadingApk = false
                                                            updatePublishMsg = if (res.isSuccess) {
                                                                updateApkUrlInput = res.getOrNull().orEmpty()
                                                                "APK uploaded & pushed live!"
                                                            } else res.exceptionOrNull()?.localizedMessage ?: "Upload failed."
                                                        }
                                                    )
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = GoldPro, contentColor = ObsidianInk),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(if (isUploadingApk) "Uploading ${(uploadProgress * 100).toInt()}%..." else "Upload & Push APK", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        OutlinedTextField(value = updateApkUrlInput, onValueChange = { updateApkUrlInput = OtaUpdateUrlHelper.normalizeFreeHostUrl(it) }, label = { Text("Direct APK URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                        OutlinedTextField(value = updateNotesInput, onValueChange = { updateNotesInput = it }, label = { Text("Release Notes") }, modifier = Modifier.fillMaxWidth())
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text("Force Required Update", style = MaterialTheme.typography.bodySmall, color = Color.White)
                                            EmeraldPillSwitch(checked = updateForce, onCheckedChange = { updateForce = it })
                                        }
                                        Button(
                                            onClick = {
                                                viewModel.publishAppUpdateConfig(
                                                    AppUpdateConfig(
                                                        latestVersionCode = updateVersionCodeInput.toIntOrNull() ?: BuildConfig.VERSION_CODE,
                                                        latestVersionName = updateVersionNameInput.trim().ifBlank { BuildConfig.VERSION_NAME },
                                                        apkDownloadUrl = updateApkUrlInput.trim(),
                                                        releaseNotes = updateNotesInput.trim(),
                                                        forceUpdate = updateForce
                                                    )
                                                ) { res ->
                                                    updatePublishMsg = if (res.isSuccess) "Update pushed live!" else res.exceptionOrNull()?.localizedMessage ?: "Push failed."
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = PureWhiteCta, contentColor = ObsidianInk),
                                            modifier = Modifier.fillMaxWidth()
                                        ) { Text("Push Config to All Devices", fontWeight = FontWeight.Bold) }
                                        updatePublishMsg?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = AdminAccentGreen) }
                                    }
                                }
                            }
                        }
                    }

                    item(key = "system_rules_telemetry") {
                        AdminCard {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                AccordionHeaderRow(
                                    icon = Icons.Rounded.Security,
                                    title = "Security Rules, Blocker Stats & Rooms",
                                    subtitle = "${adminState.rooms.size} live rooms · ${blockerRuntime.blockedAttemptsTotal} shields",
                                    expanded = telemetryExpanded
                                ) { telemetryExpanded = !telemetryExpanded }

                                AnimatedVisibility(visible = telemetryExpanded) {
                                    Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text(
                                            text = "Adult: ${blockerRuntime.adultBlockedTotal} · Shorts/Reels: ${blockerRuntime.shortsBlockedTotal} · Total Blocked: ${blockerRuntime.blockedAttemptsTotal}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AdminAccentGreen
                                        )
                                        OutlinedButton(
                                            onClick = {
                                                clipboard.setText(AnnotatedString(OwnerAdminPolicy.buildFirestoreSecurityRules(authState.user?.email, authState.user?.uid)))
                                                rulesCopiedBanner = true
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(if (rulesCopiedBanner) "Firestore Rules Copied!" else "Copy Complete Firestore Rules", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                        if (adminState.rooms.isNotEmpty()) {
                                            Text("Live Study Rooms (${adminState.rooms.size})", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                                            adminState.rooms.forEach { room ->
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Text("${room.roomName} (${room.roomCode})", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                                    Text("${room.durationMinutes}m · ${room.status.name}", style = MaterialTheme.typography.labelSmall, color = AdminAccentGreen)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCard(
    highlighted: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = AdminSurfaceCard,
        border = BorderStroke(
            width = 1.dp,
            color = if (highlighted) AdminAccentGreen.copy(alpha = 0.35f) else AdminBorderHairline
        ),
        modifier = modifier.fillMaxWidth(),
        content = content
    )
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        fontFamily = PlusJakartaSansFontFamily,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = Color.White,
        modifier = Modifier.padding(top = 4.dp)
    )
}

@Composable
private fun AdminKpiTile(
    label: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier,
    accent: Color = Color.White,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = AdminSurfaceCard,
        border = BorderStroke(1.dp, AdminBorderHairline),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = AdminMutedText)
            Text(
                text = value,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            if (sub.isNotBlank()) {
                Text(sub, style = MaterialTheme.typography.labelSmall, color = AdminMutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) AdminAccentGreen else AdminSurfaceElevated,
        border = BorderStroke(1.dp, if (selected) AdminAccentGreen else AdminBorderHairline),
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (selected) ObsidianInk else Color(0xFFD0DAD3),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun AccordionHeaderRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(icon, contentDescription = null, tint = AdminAccentGreen, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = AdminMutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Icon(
            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
            contentDescription = if (expanded) "Collapse" else "Expand",
            tint = AdminMutedText
        )
    }
}

private fun formatVoucherTime(epochMs: Long): String {
    if (epochMs <= 0L) return ""
    return try {
        SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(epochMs))
    } catch (_: Exception) {
        ""
    }
}
