package com.example.presentation.blocks

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.domain.blocking.AdultContentFilterEngine
import com.example.domain.blocking.BlockerConfig
import com.example.ui.theme.AppBrandIcon
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.GoldPro
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.PureWhiteCta
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private data class ProCarouselSlideSpec(
    val title: String,
    val subtitle: String
)

private val PRO_CAROUSEL_SLIDES = listOf(
    ProCarouselSlideSpec(
        title = "Block Websites",
        subtitle = "Block distracting websites anytime and anywhere"
    ),
    ProCarouselSlideSpec(
        title = "Block Notifications",
        subtitle = "Avoid notification distractions during focus"
    ),
    ProCarouselSlideSpec(
        title = "Silence Distractions",
        subtitle = "Automatically sweep away noisy social pings"
    ),
    ProCarouselSlideSpec(
        title = "Uninstall Protection",
        subtitle = "Avoid bypassing app limits during focus"
    ),
    ProCarouselSlideSpec(
        title = "Settings Tamper Guard",
        subtitle = "Keeps strict mode active until your timer completes"
    ),
    ProCarouselSlideSpec(
        title = "Ultra focus",
        subtitle = "Achieve uninterrupted deep study sessions"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProFeatureShowcaseSheet(
    initialPage: Int = 0,
    onDismiss: () -> Unit,
    onUpgradeClick: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val pagerState = rememberPagerState(
        initialPage = initialPage.coerceIn(0, PRO_CAROUSEL_SLIDES.lastIndex),
        pageCount = { PRO_CAROUSEL_SLIDES.size }
    )

    // Gentle auto-advance while user watches slides (stops once user drags, resumes slowly)
    LaunchedEffect(pagerState.currentPage, pagerState.isScrollInProgress) {
        if (!pagerState.isScrollInProgress) {
            delay(3600L)
            val next = (pagerState.currentPage + 1) % PRO_CAROUSEL_SLIDES.size
            pagerState.animateScrollToPage(next, animationSpec = tween(520, easing = FastOutSlowInEasing))
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF141615),
        contentColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = 36.dp),
                pageSpacing = 14.dp,
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                val spec = PRO_CAROUSEL_SLIDES[page]
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Yellow-framed Regain-style interactive phone preview card
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(276.dp),
                        shape = RoundedCornerShape(26.dp),
                        color = Color(0xFF0A0D0B),
                        border = BorderStroke(2.2.dp, GoldPro)
                    ) {
                        AnimatedPhoneMockupContent(slideIndex = page)
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = spec.title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp
                        ),
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = spec.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF9AA39D),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Page indicator dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(PRO_CAROUSEL_SLIDES.size) { idx ->
                    val selected = idx == pagerState.currentPage
                    val dotWidth by animateDpAsState(
                        targetValue = if (selected) 18.dp else 6.dp,
                        animationSpec = tween(260),
                        label = "dot_width"
                    )
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(dotWidth)
                            .clip(CircleShape)
                            .background(if (selected) Color.White else Color.White.copy(alpha = 0.25f))
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Wide pure white CTA: "Upgrade to [PRO]"
            Button(
                onClick = {
                    onDismiss()
                    onUpgradeClick()
                },
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PureWhiteCta,
                    contentColor = ObsidianInk
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(54.dp)
            ) {
                Text(
                    text = "Upgrade to",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = ObsidianInk
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GoldPro
                ) {
                    Text(
                        text = "PRO",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        ),
                        color = ObsidianInk,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedPhoneMockupContent(slideIndex: Int) {
    val inf = rememberInfiniteTransition(label = "pro_slide_$slideIndex")
    val pulse by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse"
    )
    val drift by inf.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF141815), Color(0xFF090B0A))
                )
            )
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        when (slideIndex) {
            0 -> {
                // Slide 1: Block Websites - browser icon + typing URL pill + shield block indicator
                val typedChars = "https://instagram.com"
                var charIndex by remember { mutableStateOf(6) }
                LaunchedEffect(Unit) {
                    while (true) {
                        for (c in 6..typedChars.length) {
                            charIndex = c
                            delay(85L)
                        }
                        delay(900L)
                        charIndex = 6
                        delay(300L)
                    }
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AppBrandIcon(packageName = "com.android.chrome", fallbackLabel = "Chrome", size = 18.dp)
                            Text("Block Websites", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Image(
                            painter = painterResource(id = R.drawable.foxus_emblem),
                            contentDescription = "FoXus",
                            modifier = Modifier.size(18.dp).clip(CircleShape)
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.scale(1f + 0.05f * drift)) {
                            AppBrandIcon(packageName = BlockerConfig.PKG_INSTAGRAM, fallbackLabel = "Instagram", size = 50.dp)
                        }
                        Box(modifier = Modifier.scale(1f - 0.04f * drift)) {
                            AppBrandIcon(packageName = BlockerConfig.PKG_YOUTUBE, fallbackLabel = "YouTube", size = 44.dp)
                        }
                        Box(modifier = Modifier.scale(1f + 0.04f * drift)) {
                            AppBrandIcon(packageName = BlockerConfig.PKG_REDDIT, fallbackLabel = "Reddit", size = 44.dp)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF171B18),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = typedChars.take(charIndex) + "|",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFE5534B).copy(alpha = 0.18f)) {
                                Text(
                                    text = if (charIndex >= typedChars.length - 1) "Blocked" else "Add",
                                    color = if (charIndex >= typedChars.length - 1) Color(0xFFFF7B72) else EmeraldBright,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }

            1 -> {
                // Slide 2: Block Notifications - FoXus Shield + Bell Lock + orbiting real social app icons
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.foxus_emblem),
                            contentDescription = "FoXus",
                            modifier = Modifier.size(18.dp).clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("FoXus Shield", color = EmeraldBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size((84 + 54 * pulse).dp)
                                .alpha((1f - pulse) * 0.45f)
                                .border(1.5.dp, EmeraldBright, CircleShape)
                        )
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            modifier = Modifier.size(82.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsOff,
                                    contentDescription = null,
                                    tint = ObsidianInk,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .offset { IntOffset((drift * 3f).roundToInt(), 0) }
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = EmeraldBright,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = 6.dp, y = 6.dp)
                                .size(30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = ObsidianInk, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AppBrandIcon(packageName = BlockerConfig.PKG_INSTAGRAM, fallbackLabel = "Instagram", size = 28.dp)
                        AppBrandIcon(packageName = BlockerConfig.PKG_SNAPCHAT, fallbackLabel = "Snapchat", size = 28.dp)
                        AppBrandIcon(packageName = BlockerConfig.PKG_YOUTUBE, fallbackLabel = "YouTube", size = 28.dp)
                    }
                }
            }

            2 -> {
                // Slide 3: Silence Distractions - sweeping real app notification cards
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val cards = listOf(
                        Triple(BlockerConfig.PKG_INSTAGRAM, "Instagram", "Liked your recent story"),
                        Triple(BlockerConfig.PKG_YOUTUBE, "YouTube", "Trending video uploaded now"),
                        Triple(BlockerConfig.PKG_SNAPCHAT, "Snapchat", "New snap from friends")
                    )
                    cards.forEachIndexed { idx, (pkg, app, body) ->
                        val shift = ((pulse + idx * 0.18f) % 1f)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF281918),
                            border = BorderStroke(1.dp, Color(0xFFFF6B5B).copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset { IntOffset((shift * 70f).roundToInt(), 0) }
                                .alpha((1f - shift * 0.85f).coerceIn(0.15f, 1f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    AppBrandIcon(packageName = pkg, fallbackLabel = app, size = 28.dp)
                                    Column {
                                        Text(app, color = Color(0xFFFF8E82), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text(body, color = Color.White.copy(alpha = 0.72f), fontSize = 10.sp, maxLines = 1)
                                    }
                                }
                                Icon(Icons.Rounded.Block, contentDescription = null, tint = Color(0xFFFF8E82), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            3, 4 -> {
                // Slides 4 & 5: Uninstall Protection & Settings Tamper Guard featuring real FoXus Logo + Settings Icon
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .border(1.5.dp, EmeraldBright.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                        )
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color(0xFF0E2116),
                            border = BorderStroke(1.5.dp, EmeraldBright),
                            modifier = Modifier
                                .size(70.dp)
                                .scale(1f + 0.04f * drift)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Image(
                                    painter = painterResource(id = R.drawable.foxus_emblem),
                                    contentDescription = "FoXus Logo",
                                    modifier = Modifier.size(52.dp).clip(RoundedCornerShape(14.dp))
                                )
                            }
                        }
                        if (slideIndex == 4) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .offset(x = 8.dp, y = 8.dp)
                            ) {
                                AppBrandIcon(packageName = BlockerConfig.PKG_SETTINGS, fallbackLabel = "Settings", size = 28.dp)
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF1A221D),
                        border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(14.dp))
                            Text(
                                text = if (slideIndex == 3) "Strict mode active · FoXus locked" else "Tamper Guard · Settings protected",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            else -> {
                // Slide 6: Ultra Focus with FoXus logo & real app icons being locked out
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        AppBrandIcon(packageName = BlockerConfig.PKG_YOUTUBE, fallbackLabel = "YouTube", size = 24.dp)
                        AppBrandIcon(packageName = BlockerConfig.PKG_INSTAGRAM, fallbackLabel = "Instagram", size = 24.dp)
                        AppBrandIcon(packageName = BlockerConfig.PKG_FACEBOOK, fallbackLabel = "Facebook", size = 24.dp)
                        AppBrandIcon(packageName = BlockerConfig.PKG_SNAPCHAT, fallbackLabel = "Snapchat", size = 24.dp)
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF16271A),
                        border = BorderStroke(2.dp, EmeraldBright),
                        modifier = Modifier
                            .size(92.dp)
                            .scale(1f + 0.04f * drift)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.foxus_emblem),
                                contentDescription = "FoXus",
                                modifier = Modifier.size(28.dp).clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("01:59:58", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF1D2C20)
                    ) {
                        Text(
                            text = "Ultra focus ON · Zero distractions",
                            color = EmeraldBright,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BlockWebsitesDialog(
    blockedDomains: Set<String>,
    onAddDomain: (String) -> Unit,
    onRemoveDomain: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var domainInput by remember { mutableStateOf("") }
    val quickSuggestions = remember {
        listOf("instagram.com", "reddit.com", "twitter.com", "netflix.com", "youtube.com", "twitch.tv")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF141816),
        titleContentColor = Color.White,
        textContentColor = Color.White,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Block Websites", fontWeight = FontWeight.Bold)
                Surface(shape = RoundedCornerShape(6.dp), color = GoldPro) {
                    Text(
                        "PRO",
                        color = ObsidianInk,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Add any distracting website domain (e.g. instagram.com). FoXus blocks only these sites and keeps normal Chrome tabs open.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF9FA8A2)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = domainInput,
                        onValueChange = { domainInput = it },
                        placeholder = { Text("reddit.com", color = Color(0xFF6B736E)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldBright,
                            unfocusedBorderColor = Color(0xFF2B312D),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val normalized = AdultContentFilterEngine.normalizeWebsiteDomain(domainInput)
                            if (normalized.contains(".")) {
                                onAddDomain(normalized)
                                domainInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = ObsidianInk),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Text("Add", fontWeight = FontWeight.Bold)
                    }
                }

                // Quick add suggestions
                val availableSuggestions = quickSuggestions.filter { it !in blockedDomains }
                if (availableSuggestions.isNotEmpty()) {
                    Text("Suggested", style = MaterialTheme.typography.labelSmall, color = Color(0xFF9FA8A2))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        availableSuggestions.forEach { domain ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFF1E2420),
                                border = BorderStroke(1.dp, Color(0xFF2C342F)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onAddDomain(domain) }
                            ) {
                                Text(
                                    text = "+ $domain",
                                    color = EmeraldBright,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                if (blockedDomains.isNotEmpty()) {
                    Text("Active blocklist (${blockedDomains.size})", style = MaterialTheme.typography.labelSmall, color = Color(0xFF9FA8A2))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        blockedDomains.sorted().forEach { domain ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFF261D1C),
                                border = BorderStroke(1.dp, Color(0xFFE5534B).copy(alpha = 0.4f))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                                ) {
                                    Text(
                                        text = domain,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    IconButton(
                                        onClick = { onRemoveDomain(domain) },
                                        modifier = Modifier.size(20.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Close,
                                            contentDescription = "Remove",
                                            tint = Color(0xFFFF8E82),
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = EmeraldBright, fontWeight = FontWeight.Bold)
            }
        }
    )
}
