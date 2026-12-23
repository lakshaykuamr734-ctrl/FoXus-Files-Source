package com.example.domain.blocking

enum class YouTubeBlockMode {
    BLOCK_ALL,
    ALLOW_ALL,
    STUDY_MODE
}

enum class BrowserBlockMode {
    SAFE_FILTER_ONLY,
    BLOCK_ALL,
    ALLOW_ALL
}

enum class AdultShieldLockMode(val label: String) {
    COOLDOWN_15M("15-Min Cooldown + Reason"),
    IRON_TIME_LOCK("Iron Will Timer Lock"),
    BUDDY_PIN_LOCK("Accountability Partner PIN")
}

enum class BlockReason(val title: String, val subtitle: String, val isStrictAdult: Boolean = false) {
    APP_BLOCKED_FOCUS(
        title = "is blocked during focus",
        subtitle = "Stay locked into your study session to grow your tree.",
        isStrictAdult = false
    ),
    APP_DAILY_LIMIT_EXCEEDED(
        title = "daily limit reached",
        subtitle = "You've reached today's time limit for this distracting app.",
        isStrictAdult = false
    ),
    YOUTUBE_SHORTS(
        title = "YouTube Shorts are blocked!",
        subtitle = "Short-form loops drain attention. Watch long-form study lectures instead.",
        isStrictAdult = false
    ),
    INSTAGRAM_REELS(
        title = "IG Reels are blocked!",
        subtitle = "Reels scrolling is paused so your dopamine stays protected.",
        isStrictAdult = false
    ),
    SNAPCHAT_SPOTLIGHT(
        title = "Snapchat Spotlight is blocked!",
        subtitle = "Short video feeds are paused while focus protection is active.",
        isStrictAdult = false
    ),
    FACEBOOK_REELS(
        title = "Facebook Reels are blocked!",
        subtitle = "Short video feeds are paused to keep your concentration sharp.",
        isStrictAdult = false
    ),
    YOUTUBE_DISTRACTING_CHANNEL(
        title = "Video paused in Study Mode",
        subtitle = "Only study lectures & approved channels are allowed during focus.",
        isStrictAdult = false
    ),
    ADULT_CONTENT(
        title = "Adult content is strictly blocked",
        subtitle = "FoXus Adult Shield protects your mind, dopamine baseline, and focus streak.",
        isStrictAdult = true
    ),
    WEBSITE_BLOCKED(
        title = "Website is blocked",
        subtitle = "This distracting website is on your FoXus Pro blocklist.",
        isStrictAdult = false
    ),
    DEVICE_ADMIN_PROTECTED(
        title = "Uninstall & Lock settings locked",
        subtitle = "Strict Mode is active. Finish your focus session before modifying device lock.",
        isStrictAdult = false
    )
}

data class BlockerConfig(
    val isFocusSessionActive: Boolean = false,
    val isStrictMode: Boolean = false,
    val blockedAppPackages: Set<String> = DEFAULT_BLOCKED_APPS,
    val exceededLimitPackages: Set<String> = emptySet(),
    val blockYouTubeShorts: Boolean = true,
    val blockInstagramReels: Boolean = true,
    val blockSnapchatSpotlight: Boolean = true,
    val blockFacebookReels: Boolean = true,
    val youtubeMode: YouTubeBlockMode = YouTubeBlockMode.STUDY_MODE,
    val strictWhitelistOnly: Boolean = false,
    val allowedStudyChannels: Set<String> = DEFAULT_STUDY_CHANNELS,
    val blockedYouTubeChannels: Set<String> = DEFAULT_DISTRACTING_CHANNELS,
    val adultContentBlockerEnabled: Boolean = true,
    val browserMode: BrowserBlockMode = BrowserBlockMode.SAFE_FILTER_ONLY,
    val adultLockMode: AdultShieldLockMode = AdultShieldLockMode.COOLDOWN_15M,
    val adultLockEndsAtMs: Long = 0L,
    val lateNightIronShieldEnabled: Boolean = true,
    val settingsTamperGuardEnabled: Boolean = true,
    val blockIncognitoTabsEnabled: Boolean = false,
    val buddyPinHash: String = "",
    val blockedWebsiteDomains: Set<String> = emptySet(),
    val blockSplitScreenEnabled: Boolean = false,
    val blockFloatingWindowEnabled: Boolean = false
) {
    fun isAdultTimeLockActive(nowMs: Long = System.currentTimeMillis()): Boolean =
        adultLockMode == AdultShieldLockMode.IRON_TIME_LOCK && adultLockEndsAtMs > nowMs

    fun isLateNightLockWindow(hourOfDay24: Int): Boolean =
        lateNightIronShieldEnabled && (hourOfDay24 >= 22 || hourOfDay24 < 6)

    fun isAdultShieldProtectedNow(
        nowMs: Long = System.currentTimeMillis(),
        hourOfDay24: Int = java.util.Calendar.getInstance().apply { timeInMillis = nowMs }.get(java.util.Calendar.HOUR_OF_DAY)
    ): Boolean {
        if (!adultContentBlockerEnabled) return false
        return isAdultTimeLockActive(nowMs) ||
            (adultLockMode == AdultShieldLockMode.BUDDY_PIN_LOCK && buddyPinHash.isNotBlank()) ||
            isLateNightLockWindow(hourOfDay24)
    }

    companion object {
        const val PKG_YOUTUBE = "com.google.android.youtube"
        const val PKG_INSTAGRAM = "com.instagram.android"
        const val PKG_SNAPCHAT = "com.snapchat.android"
        const val PKG_FACEBOOK = "com.facebook.katana"
        const val PKG_REDDIT = "com.reddit.frontpage"
        const val PKG_TIKTOK = "com.zhiliaoapp.musically"
        const val PKG_TWITTER = "com.twitter.android"
        const val PKG_SETTINGS = "com.android.settings"
        const val PKG_PACKAGE_INSTALLER = "com.google.android.packageinstaller"
        const val PKG_ANDROID_INSTALLER = "com.android.packageinstaller"

        val BROWSER_PACKAGES: Set<String> = setOf(
            "com.android.chrome",
            "com.chrome.beta",
            "com.chrome.dev",
            "com.sec.android.app.sbrowser",
            "org.mozilla.firefox",
            "org.mozilla.fenix",
            "com.brave.browser",
            "com.opera.browser",
            "com.opera.mini.native",
            "com.microsoft.emmx",
            "com.duckduckgo.mobile.android",
            "com.UCMobile.intl",
            "com.google.android.googlequicksearchbox"
        )

        val DEFAULT_BLOCKED_APPS: Set<String> = setOf(
            PKG_INSTAGRAM,
            PKG_SNAPCHAT,
            PKG_FACEBOOK,
            PKG_REDDIT,
            PKG_TIKTOK,
            PKG_TWITTER
        )

        val DEFAULT_STUDY_CHANNELS: Set<String> = setOf(
            "physics wallah",
            "pw",
            "khan academy",
            "unacademy",
            "3blue1brown",
            "mit opencourseware",
            "gate smashers",
            "apni kaksha",
            "mohit tyagi",
            "vedantu",
            "allen",
            "byju",
            "crashcourse",
            "freecodecamp",
            "neso academy",
            "organic chemistry tutor",
            "magnet brains",
            "dear sir",
            "edumantra",
            "rajat arora",
            "sunil panda",
            "commerce baba",
            "codewithharry",
            "apna college",
            "striver",
            "take u forward"
        )

        val DEFAULT_DISTRACTING_CHANNELS: Set<String> = setOf(
            "carryminati",
            "triggered insaan",
            "mrbeast",
            "total gaming",
            "techno gamerz",
            "sourav joshi",
            "bb ki vines",
            "ashish chanchlani",
            "round2hell",
            "harsh beniwal",
            "elvish yadav",
            "fukra insaan",
            "mythpat",
            "slayy point",
            "t-series",
            "set india",
            "sony sab",
            "goldmines"
        )
    }
}

object AdultContentFilterEngine {
    private val ADULT_DOMAIN_TOKENS = listOf(
        "pornhub", "xvideos", "xnxx", "xhamster", "redtube", "youporn", "tube8",
        "spankbang", "eporner", "hqporner", "tnaflix", "beeg", "txxx", "drtuber",
        "brazzers", "bangbros", "realitykings", "naughtyamerica", "mofos", "vixen",
        "onlyfans", "fansly", "chaturbate", "stripchat", "bongacams", "livejasmin",
        "cam4", "myfreecams", "camsoda", "rule34", "nhentai", "hentaihaven",
        "hanime", "e-hentai", "gelbooru", "danbooru", "fakku", "tsumino",
        "porntrex", "motherless", "thumbzilla", "sexvid", "xnxx2", "xnxx3",
        "fuq.com", "sunporno", "alotporn", "4tube", "pornone", "anysex",
        "fapello", "erome", "simpcity", "coomer", "kemono", "leakgirls", "xxnx"
    )

    // Match explicit domains with boundary separators so regular Chrome words/articles never false-trigger
    private val ADULT_DOMAIN_REGEX = Regex(
        pattern = "(?:^|[\\s/:.?=&_\\-@])(${ADULT_DOMAIN_TOKENS.joinToString("|") { Regex.escape(it) }})(?=$|[\\s/:.?=&_\\-])",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    private val EXPLICIT_QUERY_REGEX = Regex(
        pattern = "\\b(porn|porno|pornography|xxx|xvideos|xnxx|xhamster|hentai|nsfw|blowjob|handjob|milf|bdsm|camgirl|onlyfans\\s*leak|sex\\s*video|hardcore\\s*sex|nude\\s*girl|naked\\s*girl|desi\\s*mms|desisex|bhabhi\\s*sex|stepmom\\s*sex|incest\\s*porn|incest\\s*sex|threesome|creampie|cumshot|gangbang|anal\\s*sex|erotic\\s*video|escort\\s*service)\\b",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    private val SAFE_EDUCATIONAL_REGEX = Regex(
        pattern = "\\b(sex\\s+education|reproduction\\s+chapter|ncert|biology|anatomy|medical\\s+lecture|exam\\s+prep|breast\\s+cancer)\\b",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    fun isAdultTextOrUrl(rawUrlOrQuery: String, pageTitle: String = ""): Boolean {
        val combined = "$rawUrlOrQuery $pageTitle".trim()
        if (combined.length < 3) return false
        val lower = combined.lowercase()

        if (ADULT_DOMAIN_REGEX.containsMatchIn(lower)) {
            return true
        }

        // Explicit search queries (allow clear biology/NCERT terms when no explicit porn term matched)
        if (EXPLICIT_QUERY_REGEX.containsMatchIn(lower)) {
            if (SAFE_EDUCATIONAL_REGEX.containsMatchIn(lower) &&
                !lower.contains("porn") && !lower.contains("xxx") && !lower.contains("video")
            ) {
                return false
            }
            return true
        }
        return false
    }

    /**
     * Evaluates a live browser window safely:
     * - Opening Chrome/browser for normal work (New Tab / Google Discover / ChatGPT / Docs) stays allowed.
     * - Prioritizes address/search bar inputs (`addressBarTexts`) for URL & search-word detection.
     * - Only checks visible page body for clear adult domain strings so news articles never trigger false blocks.
     */
    fun evaluateBrowserScreen(
        addressBarTexts: List<String>,
        pageTexts: List<String>,
        viewIds: List<String>,
        blockIncognitoTabs: Boolean
    ): Boolean {
        if (blockIncognitoTabs) {
            val lowerIds = viewIds.joinToString(" ").lowercase()
            val lowerText = (addressBarTexts + pageTexts).joinToString(" ").lowercase()
            if (lowerIds.contains("incognito") ||
                lowerText.contains("you've gone incognito") ||
                lowerText.contains("you’ve gone incognito") ||
                lowerText.contains("close all incognito tabs")
            ) {
                return true
            }
        }

        val urlBarJoined = addressBarTexts.joinToString(" ").trim()
        if (urlBarJoined.isNotEmpty() && isAdultTextOrUrl(urlBarJoined)) {
            return true
        }

        // Fallback when OS does not expose separate editable addressBar view IDs (or unit tests passing textNodes)
        val joinedPage = pageTexts.joinToString(" ").trim()
        if (joinedPage.isBlank()) return false
        return if (addressBarTexts.isEmpty()) {
            // Avoid blocking Chrome Home / Google Discover feed chrome on ambiguous single phrases; require explicit domain or explicit porn query
            isAdultTextOrUrl(joinedPage)
        } else {
            // When address bar IS visible cleanly and didn't trigger, only trigger on unmistakable adult domains in page title
            ADULT_DOMAIN_REGEX.containsMatchIn(joinedPage.lowercase())
        }
    }

    fun normalizeWebsiteDomain(raw: String): String {
        val cleaned = raw.trim().lowercase()
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore("/")
            .substringBefore("?")
            .substringBefore("#")
            .trim()
        return cleaned
    }

    fun matchesBlockedWebsite(
        addressBarTexts: List<String>,
        pageTexts: List<String>,
        blockedDomains: Set<String>
    ): Boolean {
        if (blockedDomains.isEmpty()) return false
        val normalizedTargets = blockedDomains.map { normalizeWebsiteDomain(it) }.filter { it.contains(".") }
        if (normalizedTargets.isEmpty()) return false
        val urlBarJoined = addressBarTexts.joinToString(" ").lowercase()
        val haystack = if (urlBarJoined.isNotBlank()) urlBarJoined else pageTexts.joinToString(" ").lowercase()
        if (haystack.isBlank()) return false
        return normalizedTargets.any { domain ->
            val escaped = Regex.escape(domain)
            Regex("(?:^|[\\s/:.?=&_\\-@])(?:www\\.)?$escaped(?=$|[\\s/:.?=&_\\-])", RegexOption.IGNORE_CASE)
                .containsMatchIn(haystack)
        }
    }
}

object YouTubeStudyFilterEngine {
    private val EDUCATIONAL_TITLE_KEYWORDS = listOf(
        "lecture", "chapter", "ncert", "cbse", "icse", "jee", "neet", "upsc", "gate",
        "physics", "chemistry", "maths", "mathematics", "calculus", "algebra", "trigonometry",
        "accountancy", "accounts", "economics", "business studies", "commerce", "finance",
        "biology", "history", "geography", "polity", "coding", "programming", "python",
        "java", "kotlin", "c++", "data structures", "algorithm", "tutorial", "one shot",
        "marathon", "revision", "pyq", "mcq", "sample paper", "board exam", "syllabus",
        "class 10", "class 11", "class 12", "bcom", "ca foundation", "course", "lesson"
    )

    private val DISTRACTING_CONTENT_KEYWORDS = listOf(
        "roast", "prank", "funny moments", "trolling", "rage quit", "live stream",
        "valorant", "bgmi", "pubg", "free fire", "minecraft", "gta v", "gta 5",
        "official music video", "song teaser", "movie trailer", "comedy sketch",
        "stand up comedy", "reaction video", "diss track", "unboxing", "vlog"
    )

    fun evaluateYouTubeContent(
        config: BlockerConfig,
        viewIds: List<String>,
        textNodes: List<String>
    ): BlockReason? {
        if (config.youtubeMode == YouTubeBlockMode.BLOCK_ALL && config.isFocusSessionActive) {
            return BlockReason.APP_BLOCKED_FOCUS
        }

        val normalizedIds = viewIds.map { it.lowercase() }
        val isShortsView = normalizedIds.any { id ->
            id.contains("reel_player") ||
                id.contains("reel_recycler") ||
                id.contains("shorts_player") ||
                id.contains("shorts_pivot") ||
                id.contains("reel_progress_bar")
        }
        if (config.blockYouTubeShorts && isShortsView) {
            return BlockReason.YOUTUBE_SHORTS
        }

        if (config.youtubeMode != YouTubeBlockMode.STUDY_MODE) return null
        if (!config.isFocusSessionActive) return null

        val joinedText = textNodes.joinToString(" | ").lowercase()
        if (joinedText.isBlank()) return null

        // Never block Home/Search/Subscriptions navigation chrome; only evaluate active watch/video screens
        val isWatchScreen = normalizedIds.any {
            it.contains("watch_player") || it.contains("player_view") || it.contains("video_title") || it.contains("channel_name")
        }
        if (!isWatchScreen && textNodes.none { it.length > 18 }) return null

        val matchesAllowedChannel = config.allowedStudyChannels.any { channel ->
            channel.isNotBlank() && joinedText.contains(channel.lowercase())
        }
        val matchesEducationalTopic = EDUCATIONAL_TITLE_KEYWORDS.any { kw ->
            joinedText.contains(kw)
        }
        if (matchesAllowedChannel || (!config.strictWhitelistOnly && matchesEducationalTopic)) {
            return null
        }

        val matchesBlockedChannel = config.blockedYouTubeChannels.any { ch ->
            ch.isNotBlank() && joinedText.contains(ch.lowercase())
        }
        val matchesDistractingKeyword = DISTRACTING_CONTENT_KEYWORDS.any { kw ->
            joinedText.contains(kw)
        }
        if (matchesBlockedChannel || matchesDistractingKeyword || config.strictWhitelistOnly) {
            return BlockReason.YOUTUBE_DISTRACTING_CHANNEL
        }
        return null
    }
}

object AppBlockerDecisionEngine {

    fun evaluateForegroundEvent(
        config: BlockerConfig,
        packageName: String,
        viewIds: List<String>,
        textNodes: List<String>,
        addressBarTexts: List<String> = emptyList(),
        nowMs: Long = System.currentTimeMillis()
    ): BlockReason? {
        if (packageName.isBlank()) return null

        // 1. Protect against disabling Accessibility / Device Admin / Force-Stop / Uninstall during Strict Focus OR locked Adult Shield
        val tamperGuardActive = (config.isFocusSessionActive && config.isStrictMode) ||
            (config.settingsTamperGuardEnabled && config.isAdultShieldProtectedNow(nowMs))
        if (tamperGuardActive) {
            if (packageName == BlockerConfig.PKG_PACKAGE_INSTALLER ||
                packageName == BlockerConfig.PKG_ANDROID_INSTALLER
            ) {
                val text = textNodes.joinToString(" ").lowercase()
                if (text.contains("foxus") && (text.contains("uninstall") || text.contains("remove"))) {
                    return BlockReason.DEVICE_ADMIN_PROTECTED
                }
            }
            if (packageName == BlockerConfig.PKG_SETTINGS) {
                val text = textNodes.joinToString(" ").lowercase()
                if ((text.contains("foxus") || text.contains("accessibility")) &&
                    (text.contains("deactivate") || text.contains("device admin") || text.contains("uninstall") ||
                        text.contains("force stop") || text.contains("use foxus") || text.contains("turn off"))
                ) {
                    return BlockReason.DEVICE_ADMIN_PROTECTED
                }
            }
        }

        // 2. Adult Content Shield (only triggers on adult sites / explicit words searched or opened—normal Chrome stays free!)
        if (config.adultContentBlockerEnabled && packageName in BlockerConfig.BROWSER_PACKAGES) {
            if (AdultContentFilterEngine.evaluateBrowserScreen(
                    addressBarTexts = addressBarTexts,
                    pageTexts = textNodes,
                    viewIds = viewIds,
                    blockIncognitoTabs = config.blockIncognitoTabsEnabled
                )
            ) {
                return BlockReason.ADULT_CONTENT
            }
        }

        // 2b. PRO Block Websites custom domain blocklist (only triggers when user navigates to a blocked domain)
        if (config.blockedWebsiteDomains.isNotEmpty() && packageName in BlockerConfig.BROWSER_PACKAGES) {
            if (AdultContentFilterEngine.matchesBlockedWebsite(
                    addressBarTexts = addressBarTexts,
                    pageTexts = textNodes,
                    blockedDomains = config.blockedWebsiteDomains
                )
            ) {
                return BlockReason.WEBSITE_BLOCKED
            }
        }

        // 3. Explicit per-app Focus blocking for ANY app added by user (including YouTube, Chrome, Instagram, etc.)
        if (config.isFocusSessionActive && packageName in config.blockedAppPackages) {
            return BlockReason.APP_BLOCKED_FOCUS
        }

        // 4. Browser app policy during Focus
        if (packageName in BlockerConfig.BROWSER_PACKAGES && config.isFocusSessionActive) {
            if (config.browserMode == BrowserBlockMode.BLOCK_ALL) {
                return BlockReason.APP_BLOCKED_FOCUS
            }
        }

        // 5. Daily limit exceeded (works even outside active focus)
        if (packageName in config.exceededLimitPackages) {
            return BlockReason.APP_DAILY_LIMIT_EXCEEDED
        }

        // 6. YouTube granular rules (Shorts / Study Mode channels)
        if (packageName == BlockerConfig.PKG_YOUTUBE) {
            YouTubeStudyFilterEngine.evaluateYouTubeContent(config, viewIds, textNodes)?.let {
                return it
            }
            if (config.youtubeMode == YouTubeBlockMode.ALLOW_ALL) {
                return null
            }
        }

        // 7. Reels / Spotlight short-video filters even outside focus when enabled
        val lowerIds = viewIds.map { it.lowercase() }
        if (packageName == BlockerConfig.PKG_INSTAGRAM && config.blockInstagramReels) {
            if (lowerIds.any { it.contains("clips_viewer") || it.contains("reel") }) {
                return BlockReason.INSTAGRAM_REELS
            }
        }
        if (packageName == BlockerConfig.PKG_SNAPCHAT && config.blockSnapchatSpotlight) {
            if (lowerIds.any { it.contains("spotlight") || it.contains("discover_feed") }) {
                return BlockReason.SNAPCHAT_SPOTLIGHT
            }
        }
        if (packageName == BlockerConfig.PKG_FACEBOOK && config.blockFacebookReels) {
            if (lowerIds.any { it.contains("reels") }) {
                return BlockReason.FACEBOOK_REELS
            }
        }

        return null
    }
}
