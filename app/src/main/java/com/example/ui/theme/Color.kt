package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================================================
// FOCUSFOREST / FOXUS — STITCH OBSIDIAN & EMERALD LIQUID GLASS PALETTE
// Matches the exported Stitch design system: deep obsidian-black base (#020803),
// emerald top/bottom radial washes, bioluminescent #8DEB75 accents, and
// vertical white-to-silver headline gradient stops.
// ============================================================================

// Core Dark Obsidian & Emerald Liquid Glass Tokens (Permanent Obsidian Night Mode)
val ObsidianBackdropBlack = Color(0xFF020803) // Deep Stitch Obsidian-Black Canvas (.apple-emerald-bg)
val ObsidianVoid = Color(0xFF020803)          // App-wide Deep Obsidian Base (#020803)
val ObsidianCanvas = Color(0xFF050D08)        // Secondary Background / Surface (#050D08)
val ObsidianSurface = Color(0xFF07140D)       // Elevated Surface (#07140D)
val ObsidianSurfaceElevated = Color(0xFF0B1C12) // Surface Card (#0B1C12)
val ObsidianSelectedSurface = Color(0xFF122D1D) // Selected Card Surface (#122D1D)
val ObsidianGlassTop = Color(0xEB0E1A14)
val ObsidianGlassBottom = Color(0xF5020803)
val ObsidianPillSurface = Color(0xFF0D1813)

val EmeraldElectric = Color(0xFF8DEB75)       // Primary Accent (#8DEB75)
val EmeraldBright = Color(0xFF7BE362)         // Saturated Interactive Fill
val EmeraldSoft = Color(0xFFB4F5A4)
val EmeraldDeep = Color(0xFF033900)
val EmeraldMid = Color(0xFF0B6E00)
val EmeraldAura = Color(0xFF144012)
val EmeraldAuroraBright = Color(0xFF4BE87E)
val EmeraldAuroraTeal = Color(0xFF0FA87C)

// Exported Stitch Backdrop Radial & Drifting Glow Orb Stops
val EmeraldTopRadialCore = Color(0x38144012)    // rgba(20, 64, 18, 0.22)
val EmeraldBottomRadialCore = Color(0x5C104C0E) // rgba(16, 76, 14, 0.36)
val EmeraldBottomRadialMid = Color(0xD9031005)  // rgba(3, 16, 5, 0.85)
val FluidOrbACore = Color(0xD980F048)           // rgba(128, 240, 72, 0.85)
val FluidOrbAMid = Color(0x8538B422)            // rgba(56, 180, 34, 0.52)
val FluidOrbBCore = Color(0xC75CE036)           // rgba(92, 224, 54, 0.78)
val FluidOrbBMid = Color(0x701C8A18)            // rgba(28, 138, 24, 0.44)

// Exported Stitch Headline Gradient Stops (.headline-gradient & .headline-gradient-muted)
val HeadlineGradientTop = Color(0xFFFFFFFF)
val HeadlineGradientMid = Color(0xFFD4DDD2)
val HeadlineGradientBottom = Color(0xFFAEB9AC)
val HeadlineMutedGradientTop = Color(0xFFD8E0D6)
val HeadlineMutedGradientBottom = Color(0xFF98A696)

val PureWhiteCta = Color(0xFFF5F7F4)
val ObsidianInk = Color(0xFF050D08)
val TextPrimaryDark = Color(0xFFF5F7F4)       // Primary Text (#F5F7F4)
val TextSecondaryDark = Color(0xFFA4AF9C)     // Secondary Muted Text (#A4AF9C)
val TextMutedDark = Color(0xFF707A69)         // Subtle Text (#707A69)

val GlassHairlineTop = Color(0x28FFFFFF)
val GlassHairlineBottom = Color(0x188DEB75)
val GlassBorderSubtle = Color(0xFF193223)
val GlassBorderMuted = Color(0xFF254833)
val GlassDivider = Color(0x14FFFFFF)

val GoldPro = Color(0xFFF6D448)
val AmberBannerBg = Color(0x3652400B)
val AmberBannerBorder = Color(0x61D9B53B)

// Light Palette - Serene Emerald & Mineral Mist (for explicit DAY mode)
val ForestPrimaryLight = Color(0xFF145A3E)
val ForestOnPrimaryLight = Color(0xFFFFFFFF)
val ForestPrimaryContainerLight = Color(0xFFD6F0E1)
val ForestOnPrimaryContainerLight = Color(0xFF052417)

val ForestSecondaryLight = Color(0xFF5B6B5F)
val ForestOnSecondaryLight = Color(0xFFFFFFFF)
val ForestSecondaryContainerLight = Color(0xFFE7F0E9)
val ForestOnSecondaryContainerLight = Color(0xFF18231B)

val ForestTertiaryLight = Color(0xFF287D58)
val ForestOnTertiaryLight = Color(0xFFFFFFFF)
val ForestTertiaryContainerLight = Color(0xFFC0F2D8)
val ForestOnTertiaryContainerLight = Color(0xFF002114)

val ForestBackgroundLight = Color(0xFFF4F7F5)
val ForestSurfaceLight = Color(0xFFFFFFFF)
val ForestSurfaceVariantLight = Color(0xFFE9F0EC)
val ForestOnBackgroundLight = Color(0xFF101613)
val ForestOnSurfaceLight = Color(0xFF101613)
val ForestOnSurfaceVariantLight = Color(0xFF4F5C54)
val ForestOutlineLight = Color(0xFFCBD6CE)

// Dark Palette - Deep Obsidian Canopy & Bioluminescent Emerald
val ForestPrimaryDark = EmeraldElectric
val ForestOnPrimaryDark = ObsidianInk
val ForestPrimaryContainerDark = EmeraldDeep
val ForestOnPrimaryContainerDark = Color(0xFFC5EEB4)

val ForestSecondaryDark = Color(0xFFC5EEB4)
val ForestOnSecondaryDark = Color(0xFF092917)
val ForestSecondaryContainerDark = Color(0xFF17370F)
val ForestOnSecondaryContainerDark = Color(0xFFC5EEB4)

val ForestTertiaryDark = GoldPro
val ForestOnTertiaryDark = Color(0xFF241B00)
val ForestTertiaryContainerDark = Color(0xFF332908)
val ForestOnTertiaryContainerDark = Color(0xFFFFECB3)

val ForestBackgroundDark = ObsidianVoid
val ForestSurfaceDark = ObsidianSurface
val ForestSurfaceVariantDark = ObsidianSurfaceElevated
val ForestOnBackgroundDark = TextPrimaryDark
val ForestOnSurfaceDark = TextPrimaryDark
val ForestOnSurfaceVariantDark = TextSecondaryDark
val ForestOutlineDark = GlassBorderSubtle

// Special Accents
val AmberWarning = Color(0xFFFFA726)
val RedInterrupted = Color(0xFFEF5350)
val GoldAchievement = GoldPro
val LeafGreen = EmeraldBright
val SoftMist = Color(0x66FFFFFF)
