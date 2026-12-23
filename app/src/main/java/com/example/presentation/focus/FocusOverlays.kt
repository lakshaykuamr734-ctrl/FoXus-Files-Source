package com.example.presentation.focus

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.focus.FocusMusicTrack
import com.example.domain.focus.FocusThemeCatalog
import com.example.domain.focus.FocusWallpaperTheme
import com.example.domain.focus.WallpaperStyleType
import com.example.ui.theme.EmeraldAuroraBackdrop
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldElectric
import com.example.ui.theme.GoldPro
import com.example.ui.theme.ObsidianInk
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FocusWallpaperBackdrop(
    wallpaper: FocusWallpaperTheme,
    isAnimated: Boolean,
    isPaused: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "wallpaper_drift")
    val shimmer by infinite.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.20f,
        animationSpec = infiniteRepeatable(tween(7000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "drift_phase"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(wallpaper.primaryColor)
    ) {
        Image(
            painter = painterResource(id = wallpaper.wallpaperRes),
            contentDescription = wallpaper.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Calm obsidian vignette & subtle living highlight so timer & tree always pop cleanly
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x52000000),
                            wallpaper.accentColor.copy(alpha = if (isAnimated && !isPaused) shimmer * 0.45f else 0.05f),
                            Color(0x75030806)
                        )
                    )
                )
        )
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusStudioMenuSheet(
    activeMusicTitle: String,
    activeThemeTitle: String,
    blockedCount: Int,
    onDismiss: () -> Unit,
    onOpenMusic: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenBlockedApps: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color(0xFF101713),
        contentColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Focus Studio",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            StudioMenuRow(
                icon = Icons.Rounded.MusicNote,
                title = "Music",
                subtitle = activeMusicTitle,
                accent = EmeraldBright,
                onClick = onOpenMusic
            )
            HorizontalDivider(color = Color(0x16FFFFFF))
            StudioMenuRow(
                icon = Icons.Rounded.Palette,
                title = "Themes",
                subtitle = activeThemeTitle,
                accent = Color(0xFF7DD3FC),
                onClick = onOpenThemes
            )
            HorizontalDivider(color = Color(0x16FFFFFF))
            StudioMenuRow(
                icon = Icons.Rounded.Block,
                title = "Blocked Apps",
                subtitle = if (blockedCount > 0) "$blockedCount app(s) shielded during focus" else "Tap to choose distracting apps",
                accent = Color(0xFFFF8A80),
                onClick = onOpenBlockedApps
            )
        }
    }
}

@Composable
private fun StudioMenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text(subtitle, color = Color(0xFF93A59B), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = Color(0xFF788B81))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusMusicPickerSheet(
    selectedTrackId: String,
    isProUnlocked: Boolean,
    onSelectTrack: (FocusMusicTrack) -> Unit,
    onOpenProPaywall: () -> Unit,
    onDismiss: () -> Unit
) {
    val freeTracks = FocusThemeCatalog.musicTracks.filter { !it.isProOnly }
    val proTracks = FocusThemeCatalog.musicTracks.filter { it.isProOnly }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color(0xFF101713),
        contentColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Select Focus Music", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
            }

            freeTracks.forEach { track ->
                val selected = track.id == selectedTrackId
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) Color(0xFF1B2B22) else Color.Transparent,
                    border = if (selected) BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.45f)) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectTrack(track) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (track.coverRes != 0) {
                            Image(
                                painter = painterResource(id = track.coverRes),
                                contentDescription = track.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF1B241F)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VolumeOff,
                                    contentDescription = null,
                                    tint = if (selected) EmeraldBright else Color(0xFF9EB0A6),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(track.title, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                            Text(track.subtitle, color = Color(0xFF83968C), fontSize = 11.5.sp)
                        }
                        Icon(
                            imageVector = if (selected) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (selected) EmeraldBright else Color(0xFF56665E),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Science-Backed Music", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                Surface(shape = RoundedCornerShape(8.dp), color = GoldPro) {
                    Text(
                        text = if (isProUnlocked) "PRO UNLOCKED" else "PRO",
                        color = ObsidianInk,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                proTracks.forEach { track ->
                    val selected = track.id == selectedTrackId
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) Color(0xFF1D3324) else Color(0xFF18221C),
                        border = BorderStroke(
                            1.dp,
                            when {
                                selected -> EmeraldBright
                                !isProUnlocked -> GoldPro.copy(alpha = 0.35f)
                                else -> Color(0x28FFFFFF)
                            }
                        ),
                        modifier = Modifier
                            .width(142.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                if (isProUnlocked) onSelectTrack(track) else onOpenProPaywall()
                            }
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(74.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            ) {
                                if (track.coverRes != 0) {
                                    Image(
                                        painter = painterResource(id = track.coverRes),
                                        contentDescription = track.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                if (!isProUnlocked) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color(0xB8000000),
                                        modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)
                                    ) {
                                        Icon(Icons.Rounded.Lock, contentDescription = "Pro", tint = GoldPro, modifier = Modifier.padding(4.dp).size(12.dp))
                                    }
                                } else if (selected) {
                                    Surface(
                                        shape = CircleShape,
                                        color = EmeraldBright,
                                        modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Active", tint = ObsidianInk, modifier = Modifier.padding(2.dp).size(14.dp))
                                    }
                                }
                            }
                            Text(track.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(track.subtitle, color = Color(0xFF93A59B), fontSize = 11.sp, maxLines = 2, lineHeight = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusThemesSheet(
    selectedWallpaperId: String,
    isProUnlocked: Boolean,
    onSelectWallpaper: (FocusWallpaperTheme) -> Unit,
    onPreviewWallpaper: (FocusWallpaperTheme) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color(0xFF101713),
        contentColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp)
        ) {
            Text("Focus Themes", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Choose an atmosphere behind your growing tree", fontSize = 12.sp, color = Color(0xFF91A399))
            Spacer(modifier = Modifier.height(14.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 8.dp),
                modifier = Modifier.height(380.dp)
            ) {
                items(FocusThemeCatalog.wallpapers, key = { it.id }) { theme ->
                    val isSelected = theme.id == selectedWallpaperId
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onPreviewWallpaper(theme) }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.76f)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) EmeraldBright else Color(0x28FFFFFF),
                                    shape = RoundedCornerShape(14.dp)
                                )
                        ) {
                            FocusWallpaperBackdrop(
                                wallpaper = theme,
                                isAnimated = false,
                                isPaused = false,
                                modifier = Modifier.fillMaxSize()
                            ) {}
                            if (theme.isProOnly && !isProUnlocked) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xB8000000),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                ) {
                                    Icon(Icons.Rounded.Lock, contentDescription = "PRO", tint = GoldPro, modifier = Modifier.padding(5.dp).size(12.dp))
                                }
                            } else if (isSelected) {
                                Surface(
                                    shape = CircleShape,
                                    color = EmeraldBright,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Active", tint = ObsidianInk, modifier = Modifier.padding(2.dp).size(14.dp))
                                }
                            }
                        }
                        Text(
                            text = theme.title,
                            fontSize = 11.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) EmeraldBright else Color(0xFFDDE8E1),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FocusThemePreviewDialog(
    theme: FocusWallpaperTheme,
    isProUnlocked: Boolean,
    onDismiss: () -> Unit,
    onApply: () -> Unit,
    onUnlockPro: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        FocusWallpaperBackdrop(
            wallpaper = theme,
            isAnimated = true,
            isPaused = false,
            modifier = Modifier.fillMaxSize()
        ) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 42.dp, end = 20.dp)
                    .clip(CircleShape)
                    .background(Color(0x88000000))
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Close preview", tint = Color.White)
            }

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = theme.accentColor, modifier = Modifier.size(34.dp))
                Text(theme.title, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                Text(theme.subtitle, color = Color(0xFFC5D5CB), fontSize = 14.sp)
            }

            val lockedForUser = theme.isProOnly && !isProUnlocked
            Button(
                onClick = { if (lockedForUser) onUnlockPro() else onApply() },
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (lockedForUser) GoldPro else Color.White,
                    contentColor = ObsidianInk
                ),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 34.dp)
                    .height(54.dp)
            ) {
                Text(
                    text = if (lockedForUser) "Unlock with FoXus PRO" else "Apply",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}
