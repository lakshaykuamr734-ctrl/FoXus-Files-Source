package com.example.domain.theme

import java.util.Calendar
import java.util.GregorianCalendar
import java.util.TimeZone

enum class AppSeasonTheme(
    val id: String,
    val displayName: String,
    val subtitle: String
) {
    WINTER(
        id = "winter",
        displayName = "Winter Wonderland",
        subtitle = "Snowfall, Yeti, Snowman, Santa & cozy gifts"
    ),
    FOREST(
        id = "forest",
        displayName = "Emerald Forest",
        subtitle = "Obsidian night canopy & bioluminescent emerald"
    );

    companion object {
        fun fromId(raw: String?): AppSeasonTheme? =
            entries.firstOrNull { it.id.equals(raw?.trim(), ignoreCase = true) }
    }
}

/**
 * Self-expiring 2-month Winter Seasonal Theme Gate (Dec 19, 2026 – Feb 19, 2027).
 * Once the 2-month window expires, Winter mode automatically disables itself and
 * disappears from user choices with zero app update / APK rebuild required.
 */
object SeasonalThemePolicy {

    val WINTER_START_MS: Long = GregorianCalendar(TimeZone.getTimeZone("UTC")).apply {
        set(2026, Calendar.DECEMBER, 19, 0, 0, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    val WINTER_END_MS: Long = GregorianCalendar(TimeZone.getTimeZone("UTC")).apply {
        set(2027, Calendar.FEBRUARY, 19, 23, 59, 59)
        set(Calendar.MILLISECOND, 999)
    }.timeInMillis

    fun isWinterThemeAvailable(nowMs: Long = System.currentTimeMillis()): Boolean =
        nowMs in WINTER_START_MS..WINTER_END_MS

    fun remainingWinterDays(nowMs: Long = System.currentTimeMillis()): Int {
        if (!isWinterThemeAvailable(nowMs)) return 0
        val diff = (WINTER_END_MS - nowMs).coerceAtLeast(0L)
        return ((diff / 86_400_000L).toInt() + 1).coerceAtLeast(1)
    }

    fun resolveEffectiveSeason(
        preferred: AppSeasonTheme?,
        nowMs: Long = System.currentTimeMillis()
    ): AppSeasonTheme {
        if (!isWinterThemeAvailable(nowMs)) {
            return AppSeasonTheme.FOREST
        }
        return preferred ?: AppSeasonTheme.WINTER
    }
}
