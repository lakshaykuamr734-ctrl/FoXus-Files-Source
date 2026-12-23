package com.example.blocking

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import android.os.Process
import android.provider.Settings
import android.text.TextUtils
import com.example.domain.blocking.AdultShieldLockMode
import com.example.domain.blocking.BlockerConfig
import com.example.domain.blocking.BrowserBlockMode
import com.example.domain.blocking.YouTubeBlockMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

data class UrgeJournalItem(
    val timestampMs: Long,
    val triggerLabel: String,
    val moodNote: String,
    val resisted: Boolean
)

data class AntiRelapseState(
    val lockMode: AdultShieldLockMode = AdultShieldLockMode.COOLDOWN_15M,
    val ironLockEndsAtMs: Long = 0L,
    val disableCooldownEndsAtMs: Long = 0L,
    val lateNightIronShieldEnabled: Boolean = true,
    val settingsTamperGuardEnabled: Boolean = true,
    val blockIncognitoTabsEnabled: Boolean = false,
    val hasBuddyPin: Boolean = false,
    val whyIQuitNote: String = "Protecting my focus, confidence, and future goals every single day.",
    val cleanStreakStartedAtMs: Long = 0L,
    val longestCleanDays: Int = 0,
    val urgesResistedCount: Int = 0,
    val urgeHistory: List<UrgeJournalItem> = emptyList(),
    val isPrivateDnsFamilyActive: Boolean = false,
    val privateDnsSpecifier: String = ""
)

data class InstalledAppItem(
    val packageName: String,
    val label: String
)

data class BlockingRuntimeSnapshot(
    val config: BlockerConfig = BlockerConfig(),
    val blockedAttemptsTotal: Int = 0,
    val adultBlockedTotal: Int = 0,
    val shortsBlockedTotal: Int = 0,
    val isUsageStatsGranted: Boolean = false,
    val isOverlayGranted: Boolean = false,
    val isAccessibilityGranted: Boolean = false,
    val isIgnoringBatteryOpt: Boolean = false,
    val antiRelapse: AntiRelapseState = AntiRelapseState()
)

/**
 * Synchronous SharedPreferences mirror of Focus blocking rules so the Android AccessibilityService
 * and UsageStats watchdog evaluate blocked packages, Shorts/Reels, YouTube Study Mode, and the
 * Adult Content Shield with sub-millisecond latency.
 */
object BlockerPrefsStore {
    private const val PREFS_NAME = "foxus_blocker_prefs"

    private const val KEY_FOCUS_ACTIVE = "focus_active"
    private const val KEY_STRICT_MODE = "strict_mode"
    private const val KEY_BLOCKED_PKGS = "blocked_pkgs"
    private const val KEY_EXCEEDED_PKGS = "exceeded_pkgs"
    private const val KEY_BLOCK_YT_SHORTS = "block_yt_shorts"
    private const val KEY_BLOCK_IG_REELS = "block_ig_reels"
    private const val KEY_BLOCK_SNAP_SPOT = "block_snap_spot"
    private const val KEY_BLOCK_FB_REELS = "block_fb_reels"
    private const val KEY_YT_MODE = "yt_mode"
    private const val KEY_YT_STRICT_WHITELIST = "yt_strict_whitelist"
    private const val KEY_YT_ALLOWED_CHANNELS = "yt_allowed_channels"
    private const val KEY_YT_BLOCKED_CHANNELS = "yt_blocked_channels"
    private const val KEY_ADULT_BLOCKER = "adult_blocker_enabled"
    private const val KEY_BROWSER_MODE = "browser_mode"
    private const val KEY_TOTAL_BLOCKED_COUNT = "total_blocked_count"
    private const val KEY_ADULT_BLOCKED_COUNT = "adult_blocked_count"
    private const val KEY_SHORTS_BLOCKED_COUNT = "shorts_blocked_count"

    // Anti-relapse & Adult Blocker lock persistence
    private const val KEY_ADULT_LOCK_MODE = "adult_lock_mode"
    private const val KEY_ADULT_LOCK_ENDS_AT = "adult_lock_ends_at"
    private const val KEY_DISABLE_COOLDOWN_ENDS_AT = "disable_cooldown_ends_at"
    private const val KEY_LATE_NIGHT_IRON_SHIELD = "late_night_iron_shield"
    private const val KEY_SETTINGS_TAMPER_GUARD = "settings_tamper_guard"
    private const val KEY_BLOCK_INCOGNITO_TABS = "block_incognito_tabs"
    private const val KEY_BUDDY_PIN_HASH = "buddy_pin_hash"
    private const val KEY_BLOCKED_WEBSITES = "blocked_website_domains"
    private const val KEY_BLOCK_SPLIT_SCREEN = "block_split_screen"
    private const val KEY_BLOCK_FLOATING_WINDOW = "block_floating_window"
    private const val KEY_WHY_I_QUIT_NOTE = "why_i_quit_note"
    private const val KEY_CLEAN_STREAK_START_MS = "clean_streak_start_ms"
    private const val KEY_LONGEST_CLEAN_DAYS = "longest_clean_days"
    private const val KEY_URGES_RESISTED = "urges_resisted_count"
    private const val KEY_URGE_JOURNAL_JSON = "urge_journal_json"

    // Owner Pro / Billing configuration (synced from Firestore app_config/billing & Owner Admin Console)
    private const val KEY_OWNER_UPI_ID = "owner_upi_id"
    private const val KEY_OWNER_PAYEE_NAME = "owner_payee_name"
    private const val KEY_PRO_YEARLY_INR = "pro_yearly_inr"
    private const val KEY_PRO_MONTHLY_INR = "pro_monthly_inr"
    private const val KEY_IS_PRO_UNLOCKED = "is_pro_unlocked"
    private const val KEY_PRO_PLAN_LABEL = "pro_plan_label"
    private const val KEY_PRO_EXPIRES_AT_MS = "pro_expires_at_ms"
    private const val KEY_MOTIVATIONAL_NOTIFS_ENABLED = "motivational_notifs_enabled"
    private const val KEY_GH_REPO_SLUG = "owner_gh_repo_slug"
    private const val KEY_GH_TOKEN = "owner_gh_token"
    private const val KEY_LAST_NOTIFIED_UPDATE_KEY = "last_notified_update_key"
    private const val KEY_SEASON_THEME = "seasonal_app_theme"

    private val _runtimeFlow = MutableStateFlow(BlockingRuntimeSnapshot())
    val runtimeFlow: StateFlow<BlockingRuntimeSnapshot> = _runtimeFlow.asStateFlow()

    fun refreshRuntime(context: Context): BlockingRuntimeSnapshot {
        val cfg = loadConfig(context)
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val snap = BlockingRuntimeSnapshot(
            config = cfg,
            blockedAttemptsTotal = p.getInt(KEY_TOTAL_BLOCKED_COUNT, 0),
            adultBlockedTotal = p.getInt(KEY_ADULT_BLOCKED_COUNT, 0),
            shortsBlockedTotal = p.getInt(KEY_SHORTS_BLOCKED_COUNT, 0),
            isUsageStatsGranted = hasUsageStatsPermission(context),
            isOverlayGranted = hasOverlayPermission(context),
            isAccessibilityGranted = hasAccessibilityPermission(context),
            isIgnoringBatteryOpt = isIgnoringBatteryOptimizations(context),
            antiRelapse = loadAntiRelapseState(context)
        )
        _runtimeFlow.value = snap
        return snap
    }

    fun loadConfig(context: Context): BlockerConfig {
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val ytMode = p.getString(KEY_YT_MODE, YouTubeBlockMode.STUDY_MODE.name)?.let {
            runCatching { YouTubeBlockMode.valueOf(it) }.getOrNull()
        } ?: YouTubeBlockMode.STUDY_MODE
        val browserMode = p.getString(KEY_BROWSER_MODE, BrowserBlockMode.SAFE_FILTER_ONLY.name)?.let {
            runCatching { BrowserBlockMode.valueOf(it) }.getOrNull()
        } ?: BrowserBlockMode.SAFE_FILTER_ONLY
        val lockMode = p.getString(KEY_ADULT_LOCK_MODE, AdultShieldLockMode.COOLDOWN_15M.name)?.let {
            runCatching { AdultShieldLockMode.valueOf(it) }.getOrNull()
        } ?: AdultShieldLockMode.COOLDOWN_15M

        return BlockerConfig(
            isFocusSessionActive = p.getBoolean(KEY_FOCUS_ACTIVE, false),
            isStrictMode = p.getBoolean(KEY_STRICT_MODE, false),
            blockedAppPackages = p.getStringSet(KEY_BLOCKED_PKGS, BlockerConfig.DEFAULT_BLOCKED_APPS)
                ?: BlockerConfig.DEFAULT_BLOCKED_APPS,
            exceededLimitPackages = p.getStringSet(KEY_EXCEEDED_PKGS, emptySet()) ?: emptySet(),
            blockYouTubeShorts = p.getBoolean(KEY_BLOCK_YT_SHORTS, true),
            blockInstagramReels = p.getBoolean(KEY_BLOCK_IG_REELS, true),
            blockSnapchatSpotlight = p.getBoolean(KEY_BLOCK_SNAP_SPOT, true),
            blockFacebookReels = p.getBoolean(KEY_BLOCK_FB_REELS, true),
            youtubeMode = ytMode,
            strictWhitelistOnly = p.getBoolean(KEY_YT_STRICT_WHITELIST, false),
            allowedStudyChannels = p.getStringSet(KEY_YT_ALLOWED_CHANNELS, BlockerConfig.DEFAULT_STUDY_CHANNELS)
                ?: BlockerConfig.DEFAULT_STUDY_CHANNELS,
            blockedYouTubeChannels = p.getStringSet(KEY_YT_BLOCKED_CHANNELS, BlockerConfig.DEFAULT_DISTRACTING_CHANNELS)
                ?: BlockerConfig.DEFAULT_DISTRACTING_CHANNELS,
            adultContentBlockerEnabled = p.getBoolean(KEY_ADULT_BLOCKER, true),
            browserMode = browserMode,
            adultLockMode = lockMode,
            adultLockEndsAtMs = p.getLong(KEY_ADULT_LOCK_ENDS_AT, 0L),
            lateNightIronShieldEnabled = p.getBoolean(KEY_LATE_NIGHT_IRON_SHIELD, true),
            settingsTamperGuardEnabled = p.getBoolean(KEY_SETTINGS_TAMPER_GUARD, true),
            blockIncognitoTabsEnabled = p.getBoolean(KEY_BLOCK_INCOGNITO_TABS, false),
            buddyPinHash = p.getString(KEY_BUDDY_PIN_HASH, "").orEmpty(),
            blockedWebsiteDomains = p.getStringSet(KEY_BLOCKED_WEBSITES, emptySet()) ?: emptySet(),
            blockSplitScreenEnabled = p.getBoolean(KEY_BLOCK_SPLIT_SCREEN, false),
            blockFloatingWindowEnabled = p.getBoolean(KEY_BLOCK_FLOATING_WINDOW, false)
        )
    }

    fun updateFocusSessionState(context: Context, isActive: Boolean, isStrictMode: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_FOCUS_ACTIVE, isActive)
            .putBoolean(KEY_STRICT_MODE, isStrictMode)
            .apply()
        refreshRuntime(context)
    }

    fun updateConfig(context: Context, transform: (BlockerConfig) -> BlockerConfig) {
        val next = transform(loadConfig(context))
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_FOCUS_ACTIVE, next.isFocusSessionActive)
            .putBoolean(KEY_STRICT_MODE, next.isStrictMode)
            .putStringSet(KEY_BLOCKED_PKGS, next.blockedAppPackages.toSet())
            .putStringSet(KEY_EXCEEDED_PKGS, next.exceededLimitPackages.toSet())
            .putBoolean(KEY_BLOCK_YT_SHORTS, next.blockYouTubeShorts)
            .putBoolean(KEY_BLOCK_IG_REELS, next.blockInstagramReels)
            .putBoolean(KEY_BLOCK_SNAP_SPOT, next.blockSnapchatSpotlight)
            .putBoolean(KEY_BLOCK_FB_REELS, next.blockFacebookReels)
            .putString(KEY_YT_MODE, next.youtubeMode.name)
            .putBoolean(KEY_YT_STRICT_WHITELIST, next.strictWhitelistOnly)
            .putStringSet(KEY_YT_ALLOWED_CHANNELS, next.allowedStudyChannels.toSet())
            .putStringSet(KEY_YT_BLOCKED_CHANNELS, next.blockedYouTubeChannels.toSet())
            .putBoolean(KEY_ADULT_BLOCKER, next.adultContentBlockerEnabled)
            .putString(KEY_BROWSER_MODE, next.browserMode.name)
            .putString(KEY_ADULT_LOCK_MODE, next.adultLockMode.name)
            .putLong(KEY_ADULT_LOCK_ENDS_AT, next.adultLockEndsAtMs)
            .putBoolean(KEY_LATE_NIGHT_IRON_SHIELD, next.lateNightIronShieldEnabled)
            .putBoolean(KEY_SETTINGS_TAMPER_GUARD, next.settingsTamperGuardEnabled)
            .putBoolean(KEY_BLOCK_INCOGNITO_TABS, next.blockIncognitoTabsEnabled)
            .putStringSet(KEY_BLOCKED_WEBSITES, next.blockedWebsiteDomains.toSet())
            .putBoolean(KEY_BLOCK_SPLIT_SCREEN, next.blockSplitScreenEnabled)
            .putBoolean(KEY_BLOCK_FLOATING_WINDOW, next.blockFloatingWindowEnabled)
            .apply()
        refreshRuntime(context)
    }

    fun loadAntiRelapseState(context: Context): AntiRelapseState {
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        var streakStart = p.getLong(KEY_CLEAN_STREAK_START_MS, 0L)
        if (streakStart <= 0L) {
            streakStart = now
            p.edit().putLong(KEY_CLEAN_STREAK_START_MS, streakStart).apply()
        }
        val currentCleanDays = ((now - streakStart).coerceAtLeast(0L) / 86_400_000L).toInt()
        val storedBest = p.getInt(KEY_LONGEST_CLEAN_DAYS, 0)
        val bestDays = maxOf(storedBest, currentCleanDays)
        if (bestDays > storedBest) {
            p.edit().putInt(KEY_LONGEST_CLEAN_DAYS, bestDays).apply()
        }

        val lockMode = p.getString(KEY_ADULT_LOCK_MODE, AdultShieldLockMode.COOLDOWN_15M.name)?.let {
            runCatching { AdultShieldLockMode.valueOf(it) }.getOrNull()
        } ?: AdultShieldLockMode.COOLDOWN_15M

        val dnsSpec = runCatching {
            Settings.Global.getString(context.contentResolver, "private_dns_specifier").orEmpty()
        }.getOrDefault("")
        val dnsMode = runCatching {
            Settings.Global.getString(context.contentResolver, "private_dns_mode").orEmpty()
        }.getOrDefault("")
        val lowerDns = dnsSpec.lowercase()
        val isFamilyDns = dnsMode.equals("hostname", ignoreCase = true) &&
            (lowerDns.contains("family") || lowerDns.contains("adult") || lowerDns.contains("1.1.1.3") || lowerDns.contains("adguard") || lowerDns.contains("cleanbrowsing") || lowerDns.contains("opendns"))

        return AntiRelapseState(
            lockMode = lockMode,
            ironLockEndsAtMs = p.getLong(KEY_ADULT_LOCK_ENDS_AT, 0L),
            disableCooldownEndsAtMs = p.getLong(KEY_DISABLE_COOLDOWN_ENDS_AT, 0L),
            lateNightIronShieldEnabled = p.getBoolean(KEY_LATE_NIGHT_IRON_SHIELD, true),
            settingsTamperGuardEnabled = p.getBoolean(KEY_SETTINGS_TAMPER_GUARD, true),
            blockIncognitoTabsEnabled = p.getBoolean(KEY_BLOCK_INCOGNITO_TABS, false),
            hasBuddyPin = p.getString(KEY_BUDDY_PIN_HASH, "").orEmpty().isNotBlank(),
            whyIQuitNote = p.getString(KEY_WHY_I_QUIT_NOTE, "")?.takeIf { it.isNotBlank() }
                ?: "Protecting my focus, confidence, and future goals every single day.",
            cleanStreakStartedAtMs = streakStart,
            longestCleanDays = bestDays,
            urgesResistedCount = p.getInt(KEY_URGES_RESISTED, 0),
            urgeHistory = parseUrgeHistory(p.getString(KEY_URGE_JOURNAL_JSON, null)),
            isPrivateDnsFamilyActive = isFamilyDns,
            privateDnsSpecifier = dnsSpec
        )
    }

    fun activateIronTimeLock(context: Context, days: Int) {
        val endsAt = System.currentTimeMillis() + days.coerceIn(1, 30) * 86_400_000L
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_ADULT_BLOCKER, true)
            .putString(KEY_ADULT_LOCK_MODE, AdultShieldLockMode.IRON_TIME_LOCK.name)
            .putLong(KEY_ADULT_LOCK_ENDS_AT, endsAt)
            .putLong(KEY_DISABLE_COOLDOWN_ENDS_AT, 0L)
            .apply()
        refreshRuntime(context)
    }

    fun setBuddyPinLock(context: Context, pin: String) {
        val clean = pin.trim()
        if (clean.length < 4) return
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_ADULT_BLOCKER, true)
            .putString(KEY_ADULT_LOCK_MODE, AdultShieldLockMode.BUDDY_PIN_LOCK.name)
            .putString(KEY_BUDDY_PIN_HASH, sha256(clean))
            .putLong(KEY_DISABLE_COOLDOWN_ENDS_AT, 0L)
            .apply()
        refreshRuntime(context)
    }

    fun verifyAndUnlockBuddyPin(context: Context, enteredPin: String): Boolean {
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val storedHash = p.getString(KEY_BUDDY_PIN_HASH, "").orEmpty()
        if (storedHash.isBlank() || sha256(enteredPin.trim()) != storedHash) return false
        p.edit()
            .putString(KEY_BUDDY_PIN_HASH, "")
            .putString(KEY_ADULT_LOCK_MODE, AdultShieldLockMode.COOLDOWN_15M.name)
            .putBoolean(KEY_ADULT_BLOCKER, false)
            .apply()
        refreshRuntime(context)
        return true
    }

    fun startDisableCooldown15m(context: Context) {
        val endsAt = System.currentTimeMillis() + 15L * 60_000L
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putLong(KEY_DISABLE_COOLDOWN_ENDS_AT, endsAt)
            .apply()
        refreshRuntime(context)
    }

    fun cancelDisableCooldown(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putLong(KEY_DISABLE_COOLDOWN_ENDS_AT, 0L)
            .putBoolean(KEY_ADULT_BLOCKER, true)
            .apply()
        refreshRuntime(context)
    }

    fun finalizeCooldownDisableIfReady(context: Context): Boolean {
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val endsAt = p.getLong(KEY_DISABLE_COOLDOWN_ENDS_AT, 0L)
        if (endsAt <= 0L || System.currentTimeMillis() < endsAt) return false
        p.edit()
            .putLong(KEY_DISABLE_COOLDOWN_ENDS_AT, 0L)
            .putBoolean(KEY_ADULT_BLOCKER, false)
            .apply()
        refreshRuntime(context)
        return true
    }

    fun setWhyIQuitNote(context: Context, note: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_WHY_I_QUIT_NOTE, note.trim())
            .apply()
        refreshRuntime(context)
    }

    fun recordUrgeEvent(context: Context, triggerLabel: String, moodNote: String, resisted: Boolean) {
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        val existing = parseUrgeHistory(p.getString(KEY_URGE_JOURNAL_JSON, null))
        val updated = (listOf(UrgeJournalItem(now, triggerLabel.ifBlank { "Late Urge" }, moodNote.trim(), resisted)) + existing).take(40)
        val arr = JSONArray()
        updated.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("ts", item.timestampMs)
                    put("trigger", item.triggerLabel)
                    put("note", item.moodNote)
                    put("resisted", item.resisted)
                }
            )
        }
        val edit = p.edit().putString(KEY_URGE_JOURNAL_JSON, arr.toString())
        if (resisted) {
            edit.putInt(KEY_URGES_RESISTED, p.getInt(KEY_URGES_RESISTED, 0) + 1)
        } else {
            // Shame-free relapse reset while preserving longestCleanDays record
            val prevStart = p.getLong(KEY_CLEAN_STREAK_START_MS, now)
            val prevDays = ((now - prevStart).coerceAtLeast(0L) / 86_400_000L).toInt()
            val best = maxOf(p.getInt(KEY_LONGEST_CLEAN_DAYS, 0), prevDays)
            edit.putInt(KEY_LONGEST_CLEAN_DAYS, best)
            edit.putLong(KEY_CLEAN_STREAK_START_MS, now)
        }
        edit.apply()
        refreshRuntime(context)
    }

    private fun parseUrgeHistory(raw: String?): List<UrgeJournalItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        UrgeJournalItem(
                            timestampMs = o.optLong("ts", 0L),
                            triggerLabel = o.optString("trigger", "Urge"),
                            moodNote = o.optString("note", ""),
                            resisted = o.optBoolean("resisted", true)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun sha256(raw: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun recordBlockedAttempt(context: Context, isAdult: Boolean, isShortsOrReels: Boolean) {
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = p.edit()
            .putInt(KEY_TOTAL_BLOCKED_COUNT, p.getInt(KEY_TOTAL_BLOCKED_COUNT, 0) + 1)
        if (isAdult) {
            editor.putInt(KEY_ADULT_BLOCKED_COUNT, p.getInt(KEY_ADULT_BLOCKED_COUNT, 0) + 1)
        }
        if (isShortsOrReels) {
            editor.putInt(KEY_SHORTS_BLOCKED_COUNT, p.getInt(KEY_SHORTS_BLOCKED_COUNT, 0) + 1)
        }
        editor.apply()
        refreshRuntime(context)
    }

    fun saveOwnerPaymentConfig(
        context: Context,
        upiId: String,
        payeeName: String,
        yearlyInr: Int,
        monthlyInr: Int
    ) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_OWNER_UPI_ID, upiId.trim())
            .putString(KEY_OWNER_PAYEE_NAME, payeeName.trim().ifBlank { "Lakshay Kumar" })
            .putInt(KEY_PRO_YEARLY_INR, yearlyInr.coerceIn(1, 99999))
            .putInt(KEY_PRO_MONTHLY_INR, monthlyInr.coerceIn(1, 99999))
            .apply()
    }

    fun getOwnerUpiId(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_OWNER_UPI_ID, com.example.domain.admin.OwnerAdminPolicy.DEFAULT_OWNER_UPI_ID)
            .orEmpty()
            .ifBlank { com.example.domain.admin.OwnerAdminPolicy.DEFAULT_OWNER_UPI_ID }

    fun getOwnerPayeeName(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_OWNER_PAYEE_NAME, "Lakshay Kumar")
            .orEmpty()
            .ifBlank { "Lakshay Kumar" }

    fun getProYearlyInr(context: Context): Int =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_PRO_YEARLY_INR, 299)

    fun getProMonthlyInr(context: Context): Int =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_PRO_MONTHLY_INR, 99)

    fun setProUnlocked(
        context: Context,
        unlocked: Boolean,
        planLabel: String = "",
        expiresAtMs: Long = 0L
    ) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_IS_PRO_UNLOCKED, unlocked)
            .putString(KEY_PRO_PLAN_LABEL, planLabel)
            .putLong(KEY_PRO_EXPIRES_AT_MS, if (unlocked) expiresAtMs else 0L)
            .apply()
    }

    fun isProUnlocked(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val rawUnlocked = prefs.getBoolean(KEY_IS_PRO_UNLOCKED, false)
        if (!rawUnlocked) return false
        val expiresAt = prefs.getLong(KEY_PRO_EXPIRES_AT_MS, 0L)
        if (expiresAt > 0L && System.currentTimeMillis() > expiresAt) {
            prefs.edit()
                .putBoolean(KEY_IS_PRO_UNLOCKED, false)
                .putString(KEY_PRO_PLAN_LABEL, "")
                .putLong(KEY_PRO_EXPIRES_AT_MS, 0L)
                .apply()
            return false
        }
        return true
    }

    fun getProExpiresAtMs(context: Context): Long =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getLong(KEY_PRO_EXPIRES_AT_MS, 0L)

    fun getProRemainingDays(context: Context): Int? {
        val expiresAt = getProExpiresAtMs(context)
        if (expiresAt <= 0L) return null
        val diffMs = expiresAt - System.currentTimeMillis()
        if (diffMs <= 0L) return 0
        return ((diffMs + 86_399_999L) / 86_400_000L).toInt().coerceAtLeast(1)
    }

    fun getProPlanLabel(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_PRO_PLAN_LABEL, "")
            .orEmpty()

    fun isMotivationalNotificationsEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_MOTIVATIONAL_NOTIFS_ENABLED, true)

    fun setMotivationalNotificationsEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_MOTIVATIONAL_NOTIFS_ENABLED, enabled)
            .apply()
    }

    fun saveGitHubReleaseConfig(context: Context, repoSlug: String, token: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_GH_REPO_SLUG, repoSlug.trim())
            .putString(KEY_GH_TOKEN, token.trim())
            .apply()
    }

    fun getGitHubRepoSlug(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_GH_REPO_SLUG, "")
            .orEmpty()

    fun getGitHubToken(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_GH_TOKEN, "")
            .orEmpty()

    fun getLastNotifiedAppUpdateKey(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LAST_NOTIFIED_UPDATE_KEY, "")
            .orEmpty()

    fun setLastNotifiedAppUpdateKey(context: Context, updateKey: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_LAST_NOTIFIED_UPDATE_KEY, updateKey)
            .apply()
    }

    fun getPreferredSeasonTheme(context: Context): com.example.domain.theme.AppSeasonTheme? {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_SEASON_THEME, null)
        return com.example.domain.theme.AppSeasonTheme.fromId(raw)
    }

    fun setPreferredSeasonTheme(context: Context, theme: com.example.domain.theme.AppSeasonTheme) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_SEASON_THEME, theme.id)
            .apply()
    }

    fun hasUsageStatsPermission(context: Context): Boolean {
        return try {
            val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
            val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                appOps.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
            } else {
                @Suppress("DEPRECATION")
                appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
            }
            mode == AppOpsManager.MODE_ALLOWED
        } catch (_: Exception) {
            false
        }
    }

    fun hasOverlayPermission(context: Context): Boolean {
        return try {
            Settings.canDrawOverlays(context)
        } catch (_: Exception) {
            false
        }
    }

    fun hasAccessibilityPermission(context: Context): Boolean {
        return try {
            val expectedComponent = ComponentName(context, FoXusBlockerAccessibilityService::class.java)
            val enabledServices = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false
            val splitter = TextUtils.SimpleStringSplitter(':')
            splitter.setString(enabledServices)
            while (splitter.hasNext()) {
                val componentName = ComponentName.unflattenFromString(splitter.next())
                if (componentName == expectedComponent) return true
            }
            false
        } catch (_: Exception) {
            false
        }
    }

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        return try {
            val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return true
            pm.isIgnoringBatteryOptimizations(context.packageName)
        } catch (_: Exception) {
            true
        }
    }

    fun queryForegroundAppViaUsageStats(context: Context): String? {
        if (!hasUsageStatsPermission(context)) return null
        return try {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager ?: return null
            val now = System.currentTimeMillis()
            val events = usm.queryEvents(now - 8_000L, now)
            val event = UsageEvents.Event()
            var latestResumedPkg: String? = null
            var latestTime = 0L
            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                val isForeground = event.eventType == UsageEvents.Event.ACTIVITY_RESUMED ||
                    event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND
                if (isForeground && event.timeStamp >= latestTime && !event.packageName.isNullOrBlank()) {
                    latestTime = event.timeStamp
                    latestResumedPkg = event.packageName
                }
            }
            if (!latestResumedPkg.isNullOrBlank()) {
                latestResumedPkg
            } else {
                val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, now - 10_000L, now)
                stats?.maxByOrNull { it.lastTimeUsed }?.packageName
            }
        } catch (_: Exception) {
            null
        }
    }

    fun getLaunchableInstalledApps(context: Context): List<InstalledAppItem> {
        return try {
            val pm = context.packageManager
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, 0)
            }
            val priorityPkgs = setOf(
                BlockerConfig.PKG_YOUTUBE,
                BlockerConfig.PKG_INSTAGRAM,
                BlockerConfig.PKG_SNAPCHAT,
                BlockerConfig.PKG_FACEBOOK,
                BlockerConfig.PKG_REDDIT,
                BlockerConfig.PKG_TWITTER,
                BlockerConfig.PKG_TIKTOK,
                "com.android.chrome"
            )
            resolveInfos
                .mapNotNull { info ->
                    val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                    if (pkg == context.packageName) return@mapNotNull null
                    val label = info.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() } ?: pkg
                    InstalledAppItem(packageName = pkg, label = label)
                }
                .distinctBy { it.packageName }
                .sortedWith(
                    compareByDescending<InstalledAppItem> { it.packageName in priorityPkgs }
                        .thenBy { it.label.lowercase() }
                )
        } catch (_: Exception) {
            emptyList()
        }
    }
}
