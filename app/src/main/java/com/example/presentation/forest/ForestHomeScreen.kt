package com.example.presentation.forest

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import com.example.presentation.tree.TreeArtworkCanvas
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.Tree
import com.example.domain.tree.TreeCatalog
import com.example.domain.tree.TreeGrowthStage
import com.example.presentation.MainViewModel
import com.example.presentation.tree.TreeSpeciesThumbnail
import com.example.ui.theme.AmberBannerBg
import com.example.ui.theme.AmberBannerBorder
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BadgeNumericStyle
import com.example.ui.theme.CardMetricStyle
import com.example.ui.theme.DotMatrixTechnicalLabelStyle
import com.example.ui.theme.EmeraldAmbientBackdrop
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldElectric
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GoldPro
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.drawChristmasSocksGarland
import com.example.ui.theme.drawSantaClausStanding
import com.example.ui.theme.drawSantaSleighSilhouette
import com.example.ui.theme.drawSantasGiftBoxes
import com.example.ui.theme.drawWinterSnowman
import com.example.ui.theme.drawWinterYeti
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import com.example.ui.theme.RedInterrupted
import com.example.ui.theme.WhitePillCtaButton
import com.example.ui.theme.FocusGoalRing
import com.example.ui.theme.isObsidianDarkTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ForestHomeScreen(
    viewModel: MainViewModel,
    isCanvasActive: Boolean = true,
    onStartFocusClicked: () -> Unit,
    onTreesCatalogClicked: () -> Unit = {},
    onAiCoachClicked: () -> Unit = {},
    onSanctuaryClicked: () -> Unit = {},
    onBlocksClicked: () -> Unit = {},
    onProfileClicked: () -> Unit = {},
    onOpenProPaywall: () -> Unit = {},
    onOpenScheduleTab: () -> Unit = {},
    onOpenStampBook: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val progress by viewModel.forestProgress.collectAsStateWithLifecycle()
    val allTrees by viewModel.allTrees.collectAsStateWithLifecycle()
    val todayStats by viewModel.todayStats.collectAsStateWithLifecycle()
    val reducedMotion by viewModel.reducedMotionFlow.collectAsStateWithLifecycle()
    val dailyGoalMinutes by viewModel.dailyGoalMinutesFlow.collectAsStateWithLifecycle()
    val lockState by viewModel.lockManager.lockState.collectAsStateWithLifecycle()
    val selectedMode by viewModel.selectedModeFlow.collectAsStateWithLifecycle()
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val cloudSyncStatus by viewModel.cloudSyncStatus.collectAsStateWithLifecycle()
    val customDisplayName by viewModel.profileDisplayName.collectAsStateWithLifecycle()
    val avatarTreeId by viewModel.profileAvatarTreeId.collectAsStateWithLifecycle()
    val ownedTrees by viewModel.ownedTrees
    val isDark = isObsidianDarkTheme()

    val isNightMode = isDark

    val totalTreesCount = maxOf(allTrees.size, progress.treeCount)
    val todayMinutes = todayStats?.focusedMinutes ?: 0
    var selectedTreeForDetails by remember { mutableStateOf<Tree?>(null) }
    var forestFilterActiveOnly by remember { mutableStateOf(false) }
    var forestPage by remember { mutableStateOf(0) }
    val allSessions by viewModel.allSessions.collectAsStateWithLifecycle()
    val focusJourney by viewModel.focusJourney.collectAsStateWithLifecycle()
    val activeSpeciesGrowth by viewModel.activeSpeciesGrowth.collectAsStateWithLifecycle()
    val isProUnlocked by viewModel.isProUnlocked.collectAsStateWithLifecycle()
    val ownerBilling by viewModel.ownerBillingConfig.collectAsStateWithLifecycle()
    val studySchedules by viewModel.studySchedules.collectAsStateWithLifecycle()
    val soundMix by viewModel.soundManager.sanctuaryMix.collectAsStateWithLifecycle()
    val stampEntries by viewModel.stampEntries.collectAsStateWithLifecycle()
    val seasonTheme by viewModel.seasonTheme.collectAsStateWithLifecycle()
    val isWinterThemeAvailable by viewModel.isWinterThemeAvailable.collectAsStateWithLifecycle()
    val remainingWinterDays by viewModel.remainingWinterDays.collectAsStateWithLifecycle()
    val scrollToMyForest by viewModel.scrollToMyForestEvent.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()
    val activeTreeId by viewModel.activeTreeId
    val activeCatalogTree = remember(activeTreeId) { TreeCatalog.findById(activeTreeId) }
    var nowMs by remember { mutableStateOf(System.currentTimeMillis()) }
    androidx.compose.runtime.LaunchedEffect(ownerBilling.promoEnabled, ownerBilling.promoEndsAtEpochMs) {
        while (ownerBilling.promoEnabled && ownerBilling.promoEndsAtEpochMs > System.currentTimeMillis()) {
            nowMs = System.currentTimeMillis()
            kotlinx.coroutines.delay(1000L)
        }
    }
    val nextUpcomingSchedule = remember(studySchedules, nowMs) {
        studySchedules
            .filter { it.isEnabled }
            .mapNotNull { sc ->
                com.example.notifications.ScheduleAlarmScheduler.computeNextTriggerMillis(sc, nowMs)
                    ?.let { sc to it }
            }
            .minByOrNull { it.second }
            ?.first
    }

    val userInitial = remember(customDisplayName, authState.user) {
        val raw = customDisplayName.takeIf { it.isNotBlank() }
            ?: authState.user?.displayName?.takeIf { it.isNotBlank() }
            ?: authState.user?.email?.takeIf { it.isNotBlank() }
            ?: "F"
        raw.first().uppercaseChar().toString()
    }

    LaunchedEffect(scrollToMyForest, isProUnlocked) {
        if (scrollToMyForest) {
            val targetIdx = if (!isProUnlocked) 5 else 4
            runCatching { listState.animateScrollToItem(targetIdx) }
            viewModel.consumeScrollToMyForest()
        }
    }

    EmeraldAmbientBackdrop(modifier = modifier.testTag("forest_home_screen")) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(top = 14.dp, bottom = 128.dp, start = 20.dp, end = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Clean Regain-inspired Top Bar: Avatar + corner PRO badge on left, LVL + Sanctuary + Trees stacked cleanly on right
            item(key = "forest_top_bar") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    // Top-Left: Profile Avatar + PRO badge immediately to the right of profile picture
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clickable { onProfileClicked() }
                                .testTag("forest_auth_badge"),
                            contentAlignment = Alignment.Center
                        ) {
                            com.example.presentation.profile.ProfileAvatarView(
                                displayInitial = userInitial,
                                photoUrl = authState.user?.photoUrl,
                                avatarTreeId = avatarTreeId,
                                avatarSeed = authState.user?.uid ?: userInitial,
                                size = 44.dp,
                                isSignedIn = authState.user != null
                            )
                            if (authState.user != null) {
                                val dotColor = when (cloudSyncStatus) {
                                    is com.example.data.sync.CloudSyncStatus.Synced -> EmeraldBright
                                    is com.example.data.sync.CloudSyncStatus.Syncing -> EmeraldElectric
                                    is com.example.data.sync.CloudSyncStatus.OfflinePending -> AmberWarning
                                    is com.example.data.sync.CloudSyncStatus.SyncError -> RedInterrupted
                                    com.example.data.sync.CloudSyncStatus.LocalOnly -> Color(0xFF849189)
                                }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(2.dp)
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                        .border(1.5.dp, ObsidianSurface, CircleShape)
                                )
                            }
                        }

                        if (isProUnlocked) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = GoldPro,
                                modifier = Modifier.padding(start = 2.dp)
                            ) {
                                Text(
                                    text = "PRO",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 9.sp
                                    ),
                                    color = ObsidianInk,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    // Top-Right: Yellow Pro Upgrade Orb + LVL pill, with Sanctuary Headphones + Trees Shield right underneath
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color(0xFF101914),
                                border = BorderStroke(1.dp, Color(0x288DEB75)),
                                modifier = Modifier
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onTreesCatalogClicked() }
                                    .testTag("forest_trees_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Eco,
                                        contentDescription = "Tree Collection",
                                        tint = Color(0xFF8DEB75),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "LVL ${progress.forestLevel}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            // Regain-inspired glowing yellow circular PRO upgrade button
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(Color(0xFF42360A), Color(0xFF1A1607))
                                        )
                                    )
                                    .border(1.2.dp, Color(0x88F8DC53), CircleShape)
                                    .clickable { onOpenProPaywall() }
                                    .testTag("forest_top_upgrade_orb"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.HourglassBottom,
                                    contentDescription = if (isProUnlocked) "FoXus PRO Active" else "Upgrade to FoXus PRO",
                                    tint = Color(0xFFF8DC53),
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (soundMix.isPlaying) Color(0xFF8DEB75).copy(alpha = 0.24f) else Color(0xFF111914)
                                    )
                                    .border(
                                        1.dp,
                                        if (soundMix.isPlaying) Color(0xFF8DEB75) else Color(0x28FFFFFF),
                                        CircleShape
                                    )
                                    .clickable { onSanctuaryClicked() }
                                    .testTag("forest_sanctuary_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Headphones,
                                    contentDescription = "Deep Flow Sanctuary",
                                    tint = if (soundMix.isPlaying) Color(0xFF8DEB75) else Color(0xFFDCE4DF),
                                    modifier = Modifier.size(17.dp)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF18150C))
                                    .border(1.dp, GoldPro.copy(alpha = 0.45f), CircleShape)
                                    .clickable { onTreesCatalogClicked() }
                                    .testTag("forest_level_badge"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = "Trees & Grove Shield",
                                    tint = GoldPro,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 2. Centerpiece Focus Goal Ring + Subtle Streak Pill cleanly positioned underneath
            item(key = "forest_goal_ring") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FocusGoalRing(
                        focusedMinutes = todayMinutes,
                        goalMinutes = dailyGoalMinutes,
                        ringSize = 196.dp
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF111814),
                        border = BorderStroke(1.dp, Color(0x1EFFFFFF)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                coroutineScope.launch {
                                    val targetIdx = if (!isProUnlocked) 5 else 4
                                    runCatching { listState.animateScrollToItem(targetIdx) }
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = "Streak",
                                tint = if (progress.currentStreakDays > 0) AmberWarning else Color(0xFF849189),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${progress.currentStreakDays}d streak · $totalTreesCount ${if (totalTreesCount == 1) "tree" else "trees"}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color(0xFFD5DED8)
                            )
                        }
                    }

                    // 2-Month Seasonal Winter Theme Card + Switcher (automatically hides after 2 months!)
                    if (isWinterThemeAvailable) {
                        val isWinterSelected = seasonTheme == com.example.domain.theme.AppSeasonTheme.WINTER
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (isWinterSelected) Color(0xFF0A192A) else Color(0xFF101914),
                            border = BorderStroke(
                                1.dp,
                                if (isWinterSelected) com.example.ui.theme.WinterIceAccent.copy(alpha = 0.45f) else Color(0x22FFFFFF)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isWinterSelected) "Winter Wonderland" else "Emerald Forest",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White
                                        )
                                        Text(
                                            text = "Seasonal theme · $remainingWinterDays days remaining",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isWinterSelected) com.example.ui.theme.WinterIceAccent else Color(0xFF93A198)
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isWinterSelected) com.example.ui.theme.WinterIceAccent else Color(0xFF1A2530),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { viewModel.setSeasonTheme(com.example.domain.theme.AppSeasonTheme.WINTER) }
                                        ) {
                                            Text(
                                                text = "Winter",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (isWinterSelected) Color(0xFF04101C) else Color(0xFFB8CCE0),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (!isWinterSelected) EmeraldBright else Color(0xFF13221A),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { viewModel.setSeasonTheme(com.example.domain.theme.AppSeasonTheme.FOREST) }
                                        ) {
                                            Text(
                                                text = "Forest",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (!isWinterSelected) ObsidianInk else Color(0xFFA8C2B2),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }

                                if (isWinterSelected) {
                                    // Crisp frosted panoramic miniature artwork: Santa Sleigh, Yeti, Snowman, Santa Claus, Socks & Gifts
                                    Canvas(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(74.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(com.example.ui.theme.winterCardBackdropBrush())
                                    ) {
                                        val cw = size.width
                                        val ch = size.height
                                        val snowGround = ch * 0.88f
                                        drawRect(
                                            color = Color(0xFFE7F5FF),
                                            topLeft = Offset(0f, snowGround),
                                            size = Size(cw, ch - snowGround)
                                        )
                                        drawSantaSleighSilhouette(cw * 0.28f, ch * 0.26f, cw * 0.22f)
                                        drawChristmasSocksGarland(cw * 0.64f, ch * 0.08f, ch * 0.24f)
                                        drawWinterYeti(cw * 0.16f, snowGround, ch * 0.56f)
                                        drawWinterSnowman(cw * 0.42f, snowGround, ch * 0.58f)
                                        drawSantasGiftBoxes(cw * 0.62f, snowGround, ch * 0.42f)
                                        drawSantaClausStanding(cw * 0.82f, snowGround, ch * 0.62f)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Premium PRO Promo Banner (Reference 2 — uses genuine OwnerBillingConfig, no fake countdown)
            if (!isProUnlocked) {
                item(key = "forest_pro_promo_banner") {
                    val hasLiveCountdown = ownerBilling.promoEnabled && ownerBilling.promoEndsAtEpochMs > nowMs
                    val discountPct = ownerBilling.promoDiscountPercent.coerceIn(5, 95)
                    val promoShape = RoundedCornerShape(18.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(promoShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF3E3107), Color(0xFF4A3B09), Color(0xFF342A07))
                                )
                            )
                            .border(1.dp, AmberBannerBorder, promoShape)
                            .clickable { onOpenProPaywall() }
                            .testTag("forest_pro_promo_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(shape = RoundedCornerShape(8.dp), color = GoldPro) {
                                    Text(
                                        text = "PRO",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp,
                                        color = ObsidianInk,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = "Claim $discountPct% off",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color(0xFFF7F7F4),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (hasLiveCountdown) {
                                    val remSec = ((ownerBilling.promoEndsAtEpochMs - nowMs) / 1000L).coerceAtLeast(0L)
                                    val h = remSec / 3600L
                                    val m = (remSec % 3600L) / 60L
                                    val s = remSec % 60L
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0x55221B05)
                                    ) {
                                        Text(
                                            text = String.format(Locale.US, "%02d : %02d : %02d", h, m, s),
                                            style = BadgeNumericStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                                            color = Color(0xFFFFE082),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0x45221B05)
                                    ) {
                                        Text(
                                            text = "₹${ownerBilling.yearlyPriceInr}/yr",
                                            style = BadgeNumericStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                            color = GoldPro,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = "Open FoXus PRO",
                                    tint = Color(0xFFD9C789),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Duplicate Focus Breakdown Card removed as requested — centerpiece circle + subtle streak displays today's progress cleanly.

            // 4.5 Regain-style Stamp Book Card directly visible on Home Screen (Screenshot 1 match)
            item(key = "forest_stamp_book_card") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF141715),
                    border = BorderStroke(1.dp, Color(0x18FFFFFF)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onOpenStampBook() }
                        .testTag("forest_stamp_book_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 18.dp, end = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Stamp Book",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = "${stampEntries.size} ${if (stampEntries.size == 1) "stamp" else "stamps"} collected",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                color = Color(0xFF8B948E)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        // Miniature My Stamps notebook cover matching Screenshot 1
                        Box(
                            modifier = Modifier
                                .width(66.dp)
                                .height(74.dp)
                                .offset(y = 10.dp)
                                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 10.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFF9189F6), Color(0xFF6B5CE0))
                                    )
                                )
                        ) {
                            // Vertical binder strip on left edge of mini notebook
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(7.dp)
                                    .background(Color(0x28000000))
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(start = 11.dp, top = 8.dp, end = 6.dp, bottom = 6.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "My\nStamps",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    lineHeight = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Rounded.HourglassBottom,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.25f),
                                    modifier = Modifier
                                        .size(16.dp)
                                        .align(Alignment.End)
                                )
                            }
                        }
                    }
                }
            }

            // 5. Upcoming Schedule + Primary "Start focus timer" Pill CTA (Reference 2 hierarchy)
            item(key = "forest_upcoming_and_start_cta") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LiquidGlassCard(
                        cornerRadius = 20.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenScheduleTab() }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Upcoming schedule",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF8C9790)
                            )
                            if (nextUpcomingSchedule != null) {
                                val startsIn = com.example.notifications.ScheduleAlarmScheduler.formatStartsInCountdown(nextUpcomingSchedule, nowMs)
                                val timeRange = com.example.notifications.ScheduleAlarmScheduler.formatTimeRange12h(
                                    nextUpcomingSchedule.startHour,
                                    nextUpcomingSchedule.startMinute,
                                    nextUpcomingSchedule.durationMinutes
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = nextUpcomingSchedule.title,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "$timeRange · ${nextUpcomingSchedule.daysOfWeek}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF98A39C),
                                            maxLines = 1
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFF1A241E)
                                    ) {
                                        Text(
                                            text = startsIn,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = EmeraldElectric,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "No upcoming schedule — tap to create",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFB3BEB7)
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = "Open Schedules",
                                        tint = EmeraldElectric,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    WhitePillCtaButton(
                        text = "Start focus timer",
                        onClick = onStartFocusClicked,
                        showPlayOrb = true,
                        testTagName = "start_focus_button"
                    )
                }
            }

            // 6. Active Tree Species Selector Bar (calm obsidian surface)
            item(key = "forest_tree_banner") {
                val shape = RoundedCornerShape(20.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(
                            if (isDark) Brush.horizontalGradient(
                                colors = listOf(Color(0xFF0E1B14), Color(0xFF132219))
                            ) else Brush.horizontalGradient(
                                colors = listOf(Color(0xFFFFF8E1), Color(0xFFFFF2C2))
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = if (isDark) GlassBorderSubtle else Color(0x55D4A017),
                            shape = shape
                        )
                        .clickable { onTreesCatalogClicked() }
                        .testTag("forest_tree_collection_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(activeCatalogTree.palette.primaryFoliage.copy(alpha = 0.16f))
                                    .border(1.dp, activeCatalogTree.palette.primaryFoliage.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                TreeSpeciesThumbnail(
                                    tree = activeCatalogTree,
                                    stage = activeSpeciesGrowth.stage,
                                    stageProgress = activeSpeciesGrowth.stageProgress,
                                    isNight = isNightMode,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = activeCatalogTree.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Stage ${activeSpeciesGrowth.stage.stageNumber}/5 • ${activeSpeciesGrowth.stage.displayName} (${activeSpeciesGrowth.completedMinutes}m)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = EmeraldElectric.copy(alpha = 0.14f),
                                modifier = Modifier.testTag("view_trees_action_pill")
                            ) {
                                Text(
                                    text = "${ownedTrees.size.toString().padStart(2, '0')} / ${TreeCatalog.ALL_TREES.size.toString().padStart(2, '0')}",
                                    style = BadgeNumericStyle.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = EmeraldElectric,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Open Tree Collection",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // 5. Interactive Stylized Miniature 2.5D Forest Diorama (responsive to active tree & growth stages!)
            item(key = "forest_diorama") {
                val filteredBySpecies = remember(allTrees, forestFilterActiveOnly, activeCatalogTree.id) {
                    if (forestFilterActiveOnly) {
                        allTrees.filter {
                            TreeCatalog.findBySpeciesOrId(it.species.ifBlank { it.treeId }).id == activeCatalogTree.id
                        }
                    } else {
                        allTrees
                    }
                }
                val pageSize = 15
                val totalPages = ((filteredBySpecies.size - 1).coerceAtLeast(0) / pageSize) + 1
                val safePage = forestPage.coerceIn(0, (totalPages - 1).coerceAtLeast(0))
                val displayedTrees = remember(filteredBySpecies, safePage) {
                    if (filteredBySpecies.isEmpty()) emptyList()
                    else filteredBySpecies.drop(safePage * pageSize).take(pageSize)
                }

                val sanctuaryShape = RoundedCornerShape(28.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(355.dp)
                        .clip(sanctuaryShape)
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                listOf(Color(0x36FFFFFF), EmeraldElectric.copy(alpha = 0.25f))
                            ),
                            shape = sanctuaryShape
                        )
                ) {
                    LivingForestCanvas(
                        trees = displayedTrees,
                        treeCount = if (forestFilterActiveOnly || displayedTrees.isNotEmpty()) displayedTrees.size else totalTreesCount,
                        forestLevel = progress.forestLevel,
                        isNight = isNightMode,
                        selectedTreeId = selectedTreeForDetails?.id,
                        onTreeTapped = { tree ->
                            selectedTreeForDetails = tree
                        },
                        activeCatalogItem = activeCatalogTree,
                        activeSpeciesStage = activeSpeciesGrowth.stage,
                        activeSpeciesStageProgress = activeSpeciesGrowth.stageProgress,
                        reducedMotion = reducedMotion || !isCanvasActive,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Top-Left Sanctuary Title Pill
                    Surface(
                        color = Color(0xAA0C1410),
                        border = BorderStroke(1.dp, GlassBorderSubtle),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Park,
                                contentDescription = null,
                                tint = EmeraldElectric,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "My Forest (${allTrees.size})",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }

                    // Top-Right Diorama View Toggle + Inspect Hint
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (allTrees.isNotEmpty()) {
                            Surface(
                                color = if (forestFilterActiveOnly) EmeraldElectric.copy(alpha = 0.24f) else Color(0xAA0C1410),
                                border = BorderStroke(1.dp, EmeraldElectric.copy(alpha = 0.35f)),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        forestFilterActiveOnly = !forestFilterActiveOnly
                                        forestPage = 0
                                    }
                            ) {
                                Text(
                                    text = if (forestFilterActiveOnly) activeCatalogTree.speciesBaseName else "All Grove",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (forestFilterActiveOnly) EmeraldBright else Color(0xFFE8F5E9),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            Surface(
                                color = Color(0xAA0C1410),
                                border = BorderStroke(1.dp, EmeraldElectric.copy(alpha = 0.25f)),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.TouchApp,
                                        contentDescription = null,
                                        tint = EmeraldElectric,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Tap tree",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFE8F5E9)
                                    )
                                }
                            }
                        }
                    }

                    // Bottom Vignette + Active Species / Grove Page Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(78.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0xCC07100C))
                                )
                            ),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        if (totalPages > 1) {
                            Row(
                                modifier = Modifier.padding(bottom = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = Color(0xCC0B1510),
                                    border = BorderStroke(1.dp, GlassBorderSubtle),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(enabled = safePage > 0) { forestPage = (safePage - 1).coerceAtLeast(0) }
                                ) {
                                    Text(
                                        text = "Prev",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (safePage > 0) EmeraldBright else Color(0xFF6B7770),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                                Text(
                                    text = "Grove ${safePage + 1} / $totalPages",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFFDCE7DF)
                                )
                                Surface(
                                    color = Color(0xCC0B1510),
                                    border = BorderStroke(1.dp, GlassBorderSubtle),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(enabled = safePage < totalPages - 1) { forestPage = (safePage + 1).coerceAtMost(totalPages - 1) }
                                ) {
                                    Text(
                                        text = "Next",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (safePage < totalPages - 1) EmeraldBright else Color(0xFF6B7770),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        } else if (allTrees.isEmpty()) {
                            Surface(
                                color = Color(0xCC0B1510),
                                border = BorderStroke(1.dp, GlassBorderSubtle),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.padding(bottom = 14.dp)
                            ) {
                                Text(
                                    text = "${activeCatalogTree.name} • ${activeSpeciesGrowth.stage.displayName} • Focus to grow",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFDCE7DF),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 6. My Focus Journey Card (Liquid Glass Restyled)
            item(key = "forest_journey_card") {
                FocusJourneyCard(
                    journeyState = focusJourney,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 7. Secondary Quick Action: Ekuu AI Coach with Female Forest Guardian Avatar
            item(key = "forest_primary_actions") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF101813),
                    border = BorderStroke(1.dp, Color(0x288DEB75)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onAiCoachClicked() }
                        .testTag("forest_ai_coach_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.ekuu_cutout_idle),
                                contentDescription = "Ekuu AI Coach",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Ekuu (AI Coach)",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = "Study coach, voice talk & schedule tips",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF93A198)
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open Ekuu (Coach)",
                            tint = Color(0xFF8DEB75),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    // Interactive Tree Inspector Modal Dialog (100% preserved)
    selectedTreeForDetails?.let { tree ->
        val speciesIdentifier = tree.species.ifBlank { tree.treeId }
        val catalogItem = TreeCatalog.findBySpeciesOrId(speciesIdentifier)
        val treeStage = resolveForestPlantedTreeStage(tree)
        val speciesGrowth = com.example.domain.tree.TreeGrowthProgressionEngine.calculateSpeciesProgress(
            treeId = catalogItem.id,
            sessions = allSessions,
            trees = allTrees
        )
        val matchingSession = allSessions.find { it.id == tree.createdFromSessionId || it.startTime == tree.completedAt }

        val dateFormat = remember { SimpleDateFormat("MMMM d, yyyy • h:mm a", Locale.getDefault()) }
        val completionDateStr = if (tree.completedAt > 0L) {
            dateFormat.format(Date(tree.completedAt))
        } else if (matchingSession != null) {
            dateFormat.format(Date(matchingSession.endTime))
        } else {
            "Completed Focus Session"
        }

        val durationMins = if (tree.sessionDurationMinutes > 0) {
            tree.sessionDurationMinutes
        } else {
            matchingSession?.plannedDurationMinutes ?: 25
        }

        val focusReason = matchingSession?.note?.takeIf { it.isNotBlank() }
            ?: if (matchingSession != null) "${matchingSession.mode.name} Mode" else "Deep Focus Session"

        AlertDialog(
            onDismissRequest = { selectedTreeForDetails = null },
            containerColor = MaterialTheme.colorScheme.surface,
            icon = {
                Surface(
                    color = catalogItem.palette.primaryFoliage.copy(alpha = 0.14f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, catalogItem.palette.primaryFoliage.copy(alpha = 0.35f)),
                    modifier = Modifier.size(92.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        TreeArtworkCanvas(
                            tree = catalogItem,
                            modifier = Modifier.size(80.dp),
                            stage = treeStage,
                            isNight = true,
                            isAnimated = true
                        )
                    }
                }
            },
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = catalogItem.name,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (tree.completionStatus.equals("COMPLETED", ignoreCase = true)) {
                            "Full Grown Tree • Species Stage ${speciesGrowth.stage.stageNumber}/5 (${speciesGrowth.stage.displayName})"
                        } else {
                            "Stage ${treeStage.stageNumber}/5 • ${treeStage.displayName}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = catalogItem.poeticDescription,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 4.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Duration: ",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$durationMins minutes",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = EmeraldBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Completed: ",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = completionDateStr,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Spa,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Focus: ",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = focusReason,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { selectedTreeForDetails = null },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("dismiss_tree_details_button")
                ) {
                    Text("Close", fontWeight = FontWeight.Bold, color = EmeraldElectric)
                }
            },
            shape = RoundedCornerShape(26.dp)
        )
    }
}
