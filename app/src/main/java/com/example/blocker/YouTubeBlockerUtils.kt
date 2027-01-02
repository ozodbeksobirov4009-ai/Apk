package com.example.blocker

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.text.TextUtils

object YouTubeBlockerUtils {
    const val EXTRA_YOUTUBE_BLOCKED = "extra_youtube_blocked"
    const val EXTRA_BLOCK_TYPE = "extra_block_type"
    const val EXTRA_BLOCK_REASON = "extra_youtube_block_reason"
    const val EXTRA_BLOCK_PENALTY = "extra_youtube_block_penalty"

    const val BLOCK_TYPE_YOUTUBE = "youtube"
    const val BLOCK_TYPE_ADULT = "adult"
    const val ADULT_SITE_PENALTY_POINTS = 50

    enum class BlockReasonType {
        NONE,
        YOUTUBE_APP,
        YOUTUBE_WEBSITE,
        ADULT_WEBSITE
    }

    val BLOCKED_YOUTUBE_PACKAGES: Set<String> = setOf(
        "com.google.android.youtube",
        "com.google.android.apps.youtube.kids",
        "com.google.android.apps.youtube.music",
        "app.revanced.android.youtube",
        "app.rvx.android.youtube",
        "com.vanced.android.youtube",
        "com.google.android.youtube.tv"
    )

    val KNOWN_BROWSER_PACKAGES: Set<String> = setOf(
        "com.android.chrome",
        "com.chrome.beta",
        "com.chrome.dev",
        "com.chrome.canary",
        "com.sec.android.app.sbrowser",
        "org.mozilla.firefox",
        "org.mozilla.fenix",
        "org.mozilla.focus",
        "com.microsoft.emmx",
        "com.opera.browser",
        "com.opera.mini.native",
        "com.opera.gx",
        "com.brave.browser",
        "com.duckduckgo.mobile.android",
        "com.yandex.browser",
        "com.kiwibrowser.browser",
        "com.vivaldi.browser",
        "com.mi.globalbrowser",
        "com.UCMobile.intl",
        "com.android.browser"
    )

    val BROWSER_URL_BAR_IDS: Map<String, List<String>> = mapOf(
        "com.android.chrome" to listOf("com.android.chrome:id/url_bar"),
        "com.chrome.beta" to listOf("com.chrome.beta:id/url_bar"),
        "com.chrome.dev" to listOf("com.chrome.dev:id/url_bar"),
        "com.chrome.canary" to listOf("com.chrome.canary:id/url_bar"),
        "com.sec.android.app.sbrowser" to listOf(
            "com.sec.android.app.sbrowser:id/location_bar_edit_text",
            "com.sec.android.app.sbrowser:id/location_bar_text"
        ),
        "org.mozilla.firefox" to listOf(
            "org.mozilla.firefox:id/mozac_browser_toolbar_url_view",
            "org.mozilla.firefox:id/url_bar_title"
        ),
        "org.mozilla.fenix" to listOf(
            "org.mozilla.fenix:id/mozac_browser_toolbar_url_view",
            "org.mozilla.fenix:id/url_bar_title"
        ),
        "org.mozilla.focus" to listOf(
            "org.mozilla.focus:id/mozac_browser_toolbar_url_view",
            "org.mozilla.focus:id/display_url"
        ),
        "com.microsoft.emmx" to listOf("com.microsoft.emmx:id/url_bar"),
        "com.opera.browser" to listOf(
            "com.opera.browser:id/url_field",
            "com.opera.browser:id/url_bar"
        ),
        "com.opera.mini.native" to listOf(
            "com.opera.mini.native:id/url_field",
            "com.opera.mini.native:id/url_bar"
        ),
        "com.opera.gx" to listOf("com.opera.gx:id/url_field"),
        "com.brave.browser" to listOf("com.brave.browser:id/url_bar"),
        "com.duckduckgo.mobile.android" to listOf("com.duckduckgo.mobile.android:id/omnibarTextInput"),
        "com.yandex.browser" to listOf(
            "com.yandex.browser:id/bro_omnibar_address_title_text",
            "com.yandex.browser:id/bro_omnibar_address_title_edit"
        ),
        "com.kiwibrowser.browser" to listOf("com.kiwibrowser.browser:id/url_bar"),
        "com.vivaldi.browser" to listOf("com.vivaldi.browser:id/url_bar"),
        "com.mi.globalbrowser" to listOf("com.mi.globalbrowser:id/url"),
        "com.UCMobile.intl" to listOf("com.UCMobile.intl:id/url_bar"),
        "com.android.browser" to listOf("com.android.browser:id/url")
    )

    private val BLOCKED_ADULT_DOMAINS: Set<String> = setOf(
        "pornhub.com", "pornhub.org", "pornhub.net", "pornhub.ru", "pornhubpremium.com",
        "xvideos.com", "xvideos2.com", "xvideos3.com", "xvideos.es",
        "xnxx.com", "xnxx2.com", "xnxx3.com", "xnxx.tv", "xnxx.health",
        "xhamster.com", "xhamster.desi", "xhamster.one", "xhamster2.com", "xhamster3.com",
        "xhamster19.com", "xhamsterlive.com",
        "redtube.com", "youporn.com", "tube8.com", "spankbang.com", "eporner.com",
        "pornone.com", "txxx.com", "hclips.com", "upornia.com", "beeg.com",
        "hqporner.com", "hqporner.net", "tnaflix.com", "vporn.com", "drtuber.com",
        "sunporno.com", "fapello.com", "onlyfans.com", "fansly.com",
        "chaturbate.com", "stripchat.com", "bongacams.com", "cam4.com", "myfreecams.com",
        "camsoda.com", "livejasmin.com", "flirt4free.com", "cams.com", "streamate.com",
        "imlive.com", "jerkmate.com",
        "rule34.xxx", "nhentai.net", "hanime.tv", "hentaihaven.xxx", "e-hentai.org",
        "exhentai.org", "gelbooru.com", "danbooru.donmai.us", "3dhentai.co", "hentaigasm.com",
        "tbib.org", "sankakucomplex.com", "e621.net", "paheal.net", "xbooru.com",
        "konachan.com", "yande.re", "luscious.net", "multporn.net",
        "brazzers.com", "bangbros.com", "realitykings.com", "naughtyamerica.com",
        "mofos.com", "blacked.com", "tushy.com", "vixen.com", "evilangel.com", "kink.com",
        "motherless.com", "heavy-r.com", "efukt.com", "daftsex.com", "sxyprn.com",
        "javhd.com", "missav.com", "jable.tv", "vjav.com", "supjav.com", "avgle.com",
        "thisav.com", "netflav.com",
        "porntrex.com", "porngo.com", "4tube.com", "anyporn.com", "gotporn.com",
        "pornhat.com", "porndig.com", "porndoe.com", "thumbzilla.com", "youjizz.com",
        "erome.com", "coomer.su", "kemono.su", "simpcity.su", "f95zone.to",
        "literotica.com", "adultfriendfinder.com", "ashleymadison.com", "fetlife.com",
        "sex.com", "porn.com", "xxx.com", "adulttime.com", "manyvids.com",
        "clips4sale.com", "iwantclips.com", "loyalfans.com", "pornpics.com", "imagefap.com",
        "porn00.org", "runbabe.com", "fuq.com", "xtube.com", "empflix.com",
        "slutload.com", "keezmovies.com", "extremetube.com", "nuvid.com", "drporn.com",
        "tubegalore.com", "pornerbros.com", "watchmygf.me", "theync.com", "kaotic.com",
        "bestgore.fun", "crazyshit.com", "sexvid.xxx", "xxxvideo.com", "freeporn.com",
        "hdporn.com", "fullporn.com", "pornhd.com", "pornhd3x.tv", "veporn.com",
        "ok.xxx", "zbporn.com", "fapvid.com", "faponic.com", "scrolller.com", "redgifs.com"
    )

    private val BLOCKED_ADULT_TLDS: Set<String> = setOf("xxx", "porn", "adult", "sex")

    private val ADULT_HOST_SUBSTRINGS: List<String> = listOf(
        "pornhub", "xvideos", "xnxx", "xhamster", "redtube", "youporn",
        "spankbang", "eporner", "chaturbate", "stripchat", "bongacams",
        "myfreecams", "camsoda", "livejasmin", "onlyfans", "fansly",
        "rule34", "nhentai", "hanime", "hentai", "brazzers", "bangbros",
        "naughtyamerica", "realitykings", "sexvid", "sexvideo", "sextube",
        "sexcam", "sexchat", "sexsite", "camgirl", "javhd", "missav",
        "porno", "porn", "fapello", "fapvid", "faponic", "erome",
        "motherless", "redgifs", "literotica", "adulttime", "adultfriendfinder",
        "ashleymadison", "manyvids", "clips4sale", "iwantclips", "loyalfans",
        "jerkmate", "streamate", "imlive", "escort", "nsfw", "tube8",
        "tnaflix", "vporn", "drtuber", "txxx", "hclips", "upornia",
        "youjizz", "thumbzilla", "imagefap", "sankakucomplex", "gelbooru",
        "danbooru", "xbooru", "e621", "simpcity", "daftsex", "sxyprn",
        "crazyshit", "theync", "kaotic", "supjav", "netflav", "avgle", "thisav"
    )

    private val ADULT_EXACT_HOST_LABELS: Set<String> = setOf(
        "xxx", "sex", "fap", "nude", "nudes", "boobs", "pussy", "milf",
        "bdsm", "fetish", "erotic", "erotica", "cam4", "beeg", "jable",
        "vjav", "coomer", "kemono", "fuq", "xtube"
    )

    private val BLOCKED_HOST_REGEX = Regex(
        """^(?:https?://)?(?:[a-z0-9-]+\.)*(?:youtube\.com|youtu\.be|youtube-nocookie\.com|youtube\.googleapis\.com)(?:[/:?#].*)?$""",
        RegexOption.IGNORE_CASE
    )

    private val EMBEDDED_URL_REGEX = Regex(
        """(?:https?://)?(?:[a-z0-9-]+\.)*(?:youtube\.com|youtu\.be|youtube-nocookie\.com)(?:/[^\s]*)?""",
        RegexOption.IGNORE_CASE
    )

    private val VALID_HOST_REGEX = Regex("""^[a-z0-9](?:[a-z0-9-]*[a-z0-9])?(?:\.[a-z0-9](?:[a-z0-9-]*[a-z0-9])?)+$""")

    fun isBlockedYouTubePackage(packageName: String?): Boolean {
        if (packageName.isNullOrBlank()) return false
        return packageName in BLOCKED_YOUTUBE_PACKAGES
    }

    /**
     * Extracts a clean lowercase hostname from a browser address bar string.
     * Returns null for plain multi-word search queries without an explicit scheme.
     */
    fun extractHost(rawText: String?): String? {
        if (rawText.isNullOrBlank()) return null
        val cleaned = rawText.trim().lowercase()
        if (cleaned.length > 2048) return null

        val hasScheme = cleaned.startsWith("http://") || cleaned.startsWith("https://")
        if (cleaned.contains(' ') && !hasScheme) {
            return null
        }

        val firstToken = cleaned.substringBefore(' ')
        val withoutScheme = firstToken
            .removePrefix("https://")
            .removePrefix("http://")
            .substringAfterLast('@', missingDelimiterValue = firstToken.removePrefix("https://").removePrefix("http://"))

        val authority = withoutScheme
            .substringBefore('/')
            .substringBefore('?')
            .substringBefore('#')
            .substringBefore(':')
            .trimEnd('.')

        if (authority.isEmpty() || !authority.contains('.')) return null
        if (!VALID_HOST_REGEX.matches(authority)) return null
        return authority
    }

    /**
     * Detects known and likely 18+ adult websites using:
     * 1) exact domain/subdomain match,
     * 2) unambiguous adult TLDs (.xxx, .porn, .adult, .sex),
     * 3) safe hostname-only explicit keyword matching (never matches benign words like sussex/essex/middlesex).
     */
    fun isBlockedAdultUrl(rawText: String?): Boolean {
        val host = extractHost(rawText) ?: return false

        // 1. Exact domain or subdomain match
        if (BLOCKED_ADULT_DOMAINS.any { domain -> host == domain || host.endsWith(".$domain") }) {
            return true
        }

        val labels = host.split('.')
        val tld = labels.lastOrNull() ?: return false

        // 2. Unambiguous adult TLDs
        if (tld in BLOCKED_ADULT_TLDS) {
            return true
        }

        // 3. Hostname label keyword checks (exclude TLD from substring match to avoid surprises)
        val nonTldLabels = if (labels.size > 1) labels.dropLast(1) else labels
        for (label in nonTldLabels) {
            if (ADULT_HOST_SUBSTRINGS.any { kw -> label.contains(kw) }) {
                return true
            }
            val subTokens = label.split('-')
            if (subTokens.any { token -> token in ADULT_EXACT_HOST_LABELS }) {
                return true
            }
            if (label.startsWith("xxx") || label.endsWith("xxx")) {
                return true
            }
        }

        return false
    }

    /**
     * Classifies a browser address bar string. Always checks 18+ sites FIRST so permanent
     * adult-site blocking can never be bypassed even when YouTube blocking is turned off.
     */
    fun detectBlockedUrl(rawText: String?): BlockReasonType {
        if (rawText.isNullOrBlank()) return BlockReasonType.NONE
        if (isBlockedAdultUrl(rawText)) return BlockReasonType.ADULT_WEBSITE

        val cleaned = rawText.trim().lowercase()
        if (cleaned.length > 2048) return BlockReasonType.NONE

        if (cleaned.contains(' ') && !cleaned.contains("http://") && !cleaned.contains("https://")) {
            return BlockReasonType.NONE
        }

        if (BLOCKED_HOST_REGEX.matches(cleaned)) return BlockReasonType.YOUTUBE_WEBSITE

        val firstToken = cleaned.substringBefore(' ')
        if (EMBEDDED_URL_REGEX.matches(firstToken)) return BlockReasonType.YOUTUBE_WEBSITE

        return BlockReasonType.NONE
    }

    /**
     * Checks whether a browser address bar text points to a YouTube domain.
     * Avoids false positives on plain search sentences like "how to focus".
     */
    fun isBlockedYouTubeUrl(rawText: String?): Boolean {
        return detectBlockedUrl(rawText) == BlockReasonType.YOUTUBE_WEBSITE
    }

    fun isAccessibilityServiceEnabled(context: Context): Boolean {
        val expected = ComponentName(context, YouTubeBlockerService::class.java)
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val splitter = TextUtils.SimpleStringSplitter(':')
        splitter.setString(enabledServices)
        while (splitter.hasNext()) {
            val item = splitter.next()
            val component = ComponentName.unflattenFromString(item)
            if (component != null && component == expected) {
                return true
            }
        }
        return false
    }

    fun openAccessibilitySettings(context: Context) {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    }

    fun openAppInfoSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    }
}
