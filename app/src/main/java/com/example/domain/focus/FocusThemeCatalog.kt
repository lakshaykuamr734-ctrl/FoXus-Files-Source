package com.example.domain.focus

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class WallpaperStyleType {
    AURORA,
    PINE_FOREST,
    NIGHT_SKY,
    SNOW_PEAK,
    EMERALD_LEAVES,
    OCEAN_WAVES,
    AUTUMN_WOODS,
    GREEN_HILLS,
    SUNRISE_PEAK,
    SAKURA_NIGHT,
    MISTY_LAKE,
    STARRY_DESERT
}

data class TerrainSoilPalette(
    val backRidge: Color,
    val crestRim: Color,
    val topSoil: Color,
    val midSoil: Color,
    val deepEarth: Color,
    val floraTuft: Color,
    val accentBlossom: Color? = null
)

data class FocusWallpaperTheme(
    val id: String,
    val title: String,
    val subtitle: String,
    val isProOnly: Boolean,
    val styleType: WallpaperStyleType,
    @DrawableRes val wallpaperRes: Int,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color
)

data class FocusMusicTrack(
    val id: String,
    val title: String,
    val subtitle: String,
    val isProOnly: Boolean,
    @DrawableRes val coverRes: Int = 0,
    val rainLevel: Float = 0f,
    val brownLevel: Float = 0f,
    val whiteLevel: Float = 0f,
    val pinkLevel: Float = 0f,
    val windLevel: Float = 0f,
    val gamma40HzLevel: Float = 0f,
    val lofiPadLevel: Float = 0f,
    val birdsongLevel: Float = 0f
)

object FocusThemeCatalog {
    val wallpapers: List<FocusWallpaperTheme> = listOf(
        FocusWallpaperTheme(
            id = "aurora",
            title = "Aurora",
            subtitle = "Living emerald northern lights",
            isProOnly = false,
            styleType = WallpaperStyleType.AURORA,
            wallpaperRes = R.drawable.wallpaper_aurora,
            primaryColor = Color(0xFF040A07),
            secondaryColor = Color(0xFF0D2818),
            accentColor = Color(0xFF8DEB75)
        ),
        FocusWallpaperTheme(
            id = "pine_forest",
            title = "Pine Forest",
            subtitle = "Midnight mist & pines",
            isProOnly = false,
            styleType = WallpaperStyleType.PINE_FOREST,
            wallpaperRes = R.drawable.wallpaper_pine_forest,
            primaryColor = Color(0xFF060E0A),
            secondaryColor = Color(0xFF10241A),
            accentColor = Color(0xFF5CE1A1)
        ),
        FocusWallpaperTheme(
            id = "night_sky",
            title = "Night Sky",
            subtitle = "Quiet cosmos & starlight",
            isProOnly = false,
            styleType = WallpaperStyleType.NIGHT_SKY,
            wallpaperRes = R.drawable.wallpaper_night_sky,
            primaryColor = Color(0xFF050711),
            secondaryColor = Color(0xFF111833),
            accentColor = Color(0xFFA2C4FF)
        ),
        FocusWallpaperTheme(
            id = "snow_peak",
            title = "Snow Peak",
            subtitle = "Alpine glacier moonlight",
            isProOnly = true,
            styleType = WallpaperStyleType.SNOW_PEAK,
            wallpaperRes = R.drawable.wallpaper_snow_peak,
            primaryColor = Color(0xFF07111A),
            secondaryColor = Color(0xFF16324A),
            accentColor = Color(0xFF8ED8FF)
        ),
        FocusWallpaperTheme(
            id = "emerald_leaves",
            title = "Emerald Leaves",
            subtitle = "Canopy light bokeh",
            isProOnly = true,
            styleType = WallpaperStyleType.EMERALD_LEAVES,
            wallpaperRes = R.drawable.wallpaper_emerald_leaves,
            primaryColor = Color(0xFF05120B),
            secondaryColor = Color(0xFF133A22),
            accentColor = Color(0xFF9DF78A)
        ),
        FocusWallpaperTheme(
            id = "ocean_waves",
            title = "Ocean Waves",
            subtitle = "Calm Pacific horizon",
            isProOnly = true,
            styleType = WallpaperStyleType.OCEAN_WAVES,
            wallpaperRes = R.drawable.wallpaper_ocean_waves,
            primaryColor = Color(0xFF041016),
            secondaryColor = Color(0xFF0D3140),
            accentColor = Color(0xFF5EEAD4)
        ),
        FocusWallpaperTheme(
            id = "autumn_woods",
            title = "Autumn Woods",
            subtitle = "Amber ember stillness",
            isProOnly = true,
            styleType = WallpaperStyleType.AUTUMN_WOODS,
            wallpaperRes = R.drawable.wallpaper_autumn_woods,
            primaryColor = Color(0xFF130B07),
            secondaryColor = Color(0xFF331D12),
            accentColor = Color(0xFFFFB26B)
        ),
        FocusWallpaperTheme(
            id = "green_hills",
            title = "Green Hills",
            subtitle = "Velvet mossy slopes",
            isProOnly = true,
            styleType = WallpaperStyleType.GREEN_HILLS,
            wallpaperRes = R.drawable.wallpaper_green_hills,
            primaryColor = Color(0xFF08120B),
            secondaryColor = Color(0xFF1C351E),
            accentColor = Color(0xFFBEF264)
        ),
        FocusWallpaperTheme(
            id = "sunrise_peak",
            title = "Sunrise Peak",
            subtitle = "First golden ridge light",
            isProOnly = true,
            styleType = WallpaperStyleType.SUNRISE_PEAK,
            wallpaperRes = R.drawable.wallpaper_sunrise_peak,
            primaryColor = Color(0xFF140B14),
            secondaryColor = Color(0xFF3B1E2E),
            accentColor = Color(0xFFFFC857)
        ),
        FocusWallpaperTheme(
            id = "sakura_night",
            title = "Sakura Moonlit",
            subtitle = "Moonlit blossoms & tranquil pond",
            isProOnly = false,
            styleType = WallpaperStyleType.SAKURA_NIGHT,
            wallpaperRes = R.drawable.wallpaper_sakura_night,
            primaryColor = Color(0xFF0A0F1A),
            secondaryColor = Color(0xFF1D2436),
            accentColor = Color(0xFFF4A8C7)
        ),
        FocusWallpaperTheme(
            id = "misty_lake",
            title = "Misty Lake",
            subtitle = "Emerald dusk & alpine pines",
            isProOnly = true,
            styleType = WallpaperStyleType.MISTY_LAKE,
            wallpaperRes = R.drawable.wallpaper_misty_lake,
            primaryColor = Color(0xFF081012),
            secondaryColor = Color(0xFF162C28),
            accentColor = Color(0xFF7BE0B2)
        ),
        FocusWallpaperTheme(
            id = "starry_desert",
            title = "Starry Oasis",
            subtitle = "Milky Way moonlight over dunes",
            isProOnly = true,
            styleType = WallpaperStyleType.STARRY_DESERT,
            wallpaperRes = R.drawable.wallpaper_starry_desert,
            primaryColor = Color(0xFF070A16),
            secondaryColor = Color(0xFF151E38),
            accentColor = Color(0xFF9AB8FF)
        )
    )

    val musicTracks: List<FocusMusicTrack> = listOf(
        FocusMusicTrack(
            id = "none",
            title = "No music",
            subtitle = "Pure quiet focus",
            isProOnly = false,
            coverRes = 0
        ),
        // Free Pure Relaxing Study Melodies (zero white/brown/pink/wind noise)
        FocusMusicTrack(
            id = "lofi_beats",
            title = "Felt Study Piano",
            subtitle = "Warm gentle piano chords",
            isProOnly = false,
            coverRes = R.drawable.cover_lofi_beats,
            lofiPadLevel = 0.88f
        ),
        FocusMusicTrack(
            id = "calm_sunset",
            title = "Sunset Warm Pads",
            subtitle = "Slow calming ambient drift",
            isProOnly = false,
            coverRes = R.drawable.cover_deep_focus,
            lofiPadLevel = 0.74f
        ),
        FocusMusicTrack(
            id = "acoustic_harp",
            title = "Evening Acoustic Drift",
            subtitle = "Soft plucked calm harmony",
            isProOnly = false,
            coverRes = R.drawable.cover_rain_focus,
            lofiPadLevel = 0.80f
        ),
        FocusMusicTrack(
            id = "cafe_jazz",
            title = "Midnight Rhodes",
            subtitle = "Silky jazz study chords",
            isProOnly = false,
            coverRes = R.drawable.cover_cafe_jazz,
            lofiPadLevel = 0.92f
        ),
        // Science-Backed PRO Relaxing Soundscapes (melodic + subtle 40Hz/10Hz clarity, zero static hiss)
        FocusMusicTrack(
            id = "alpha_flow",
            title = "Alpha Calm Harmony",
            subtitle = "Peaceful flow state melody",
            isProOnly = true,
            coverRes = R.drawable.cover_white_noise,
            gamma40HzLevel = 0.25f,
            lofiPadLevel = 0.82f
        ),
        FocusMusicTrack(
            id = "theta_zen",
            title = "Deep Zen Bowls",
            subtitle = "Meditative sustained tones",
            isProOnly = true,
            coverRes = R.drawable.cover_brown_noise,
            lofiPadLevel = 0.78f
        ),
        FocusMusicTrack(
            id = "serene_chimes",
            title = "Serene Wind Chimes",
            subtitle = "Delicate crystal study bells",
            isProOnly = true,
            coverRes = R.drawable.cover_pink_noise,
            lofiPadLevel = 0.84f
        ),
        FocusMusicTrack(
            id = "binaural_music",
            title = "Binaural · Music",
            subtitle = "40Hz Gamma gentle melody",
            isProOnly = true,
            coverRes = R.drawable.cover_binaural_music,
            gamma40HzLevel = 0.45f,
            lofiPadLevel = 0.82f
        ),
        FocusMusicTrack(
            id = "binaural_birdsong",
            title = "Dawn Birdsong & Harp",
            subtitle = "Morning forest birds + serene pad",
            isProOnly = true,
            coverRes = R.drawable.cover_binaural_birdsong,
            gamma40HzLevel = 0.25f,
            lofiPadLevel = 0.52f,
            birdsongLevel = 0.82f
        )
    )

    fun findWallpaper(id: String): FocusWallpaperTheme =
        wallpapers.firstOrNull { it.id == id } ?: wallpapers.first()

    fun findTrack(id: String): FocusMusicTrack =
        musicTracks.firstOrNull { it.id == id } ?: musicTracks.first()

    fun soilPaletteFor(styleType: WallpaperStyleType): TerrainSoilPalette = when (styleType) {
        WallpaperStyleType.SNOW_PEAK -> TerrainSoilPalette(
            backRidge = Color(0xFF1B2E3E),
            crestRim = Color(0xFFA8DCFA),
            topSoil = Color(0xFF284359),
            midSoil = Color(0xFF162736),
            deepEarth = Color(0xFF09121A),
            floraTuft = Color(0xFF8CCCF0),
            accentBlossom = Color(0xFFE6F6FF)
        )
        WallpaperStyleType.OCEAN_WAVES -> TerrainSoilPalette(
            backRidge = Color(0xFF0B2329),
            crestRim = Color(0xFF5EEAD4),
            topSoil = Color(0xFF173D44),
            midSoil = Color(0xFF0E252B),
            deepEarth = Color(0xFF051116),
            floraTuft = Color(0xFF4CD3BC)
        )
        WallpaperStyleType.AUTUMN_WOODS -> TerrainSoilPalette(
            backRidge = Color(0xFF29140C),
            crestRim = Color(0xFFE8944A),
            topSoil = Color(0xFF432113),
            midSoil = Color(0xFF26140C),
            deepEarth = Color(0xFF0E0705),
            floraTuft = Color(0xFFF0A256),
            accentBlossom = Color(0xFFFFB26B)
        )
        WallpaperStyleType.SUNRISE_PEAK -> TerrainSoilPalette(
            backRidge = Color(0xFF241320),
            crestRim = Color(0xFFF6BC66),
            topSoil = Color(0xFF3E2031),
            midSoil = Color(0xFF23131E),
            deepEarth = Color(0xFF0C070D),
            floraTuft = Color(0xFFE8A960)
        )
        WallpaperStyleType.SAKURA_NIGHT -> TerrainSoilPalette(
            backRidge = Color(0xFF141D28),
            crestRim = Color(0xFFEE9EC1),
            topSoil = Color(0xFF22303A),
            midSoil = Color(0xFF141D25),
            deepEarth = Color(0xFF070A10),
            floraTuft = Color(0xFF7BB895),
            accentBlossom = Color(0xFFF7B2D0)
        )
        WallpaperStyleType.MISTY_LAKE -> TerrainSoilPalette(
            backRidge = Color(0xFF12241E),
            crestRim = Color(0xFF7CE0B4),
            topSoil = Color(0xFF1E3B30),
            midSoil = Color(0xFF13251F),
            deepEarth = Color(0xFF070F0C),
            floraTuft = Color(0xFF6CCF9E)
        )
        WallpaperStyleType.STARRY_DESERT -> TerrainSoilPalette(
            backRidge = Color(0xFF141A2D),
            crestRim = Color(0xFF99B6F5),
            topSoil = Color(0xFF242B44),
            midSoil = Color(0xFF161C2E),
            deepEarth = Color(0xFF070A14),
            floraTuft = Color(0xFF7EB498),
            accentBlossom = Color(0xFFD6E5FF)
        )
        WallpaperStyleType.NIGHT_SKY -> TerrainSoilPalette(
            backRidge = Color(0xFF11182C),
            crestRim = Color(0xFF93B8FF),
            topSoil = Color(0xFF1C2742),
            midSoil = Color(0xFF11182B),
            deepEarth = Color(0xFF060912),
            floraTuft = Color(0xFF6DA6E6)
        )
        else -> TerrainSoilPalette(
            backRidge = Color(0xFF0D2116),
            crestRim = Color(0xFF76E28E),
            topSoil = Color(0xFF1A3A26),
            midSoil = Color(0xFF112418),
            deepEarth = Color(0xFF060D08),
            floraTuft = Color(0xFF5DC87E)
        )
    }
}
