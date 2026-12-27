package com.example.blocker

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.text.TextUtils

object YouTubeBlockerUtils {
    const val EXTRA_YOUTUBE_BLOCKED = "extra_youtube_blocked"
    const val EXTRA_BLOCK_REASON = "extra_youtube_block_reason"
    const val EXTRA_BLOCK_PENALTY = "extra_youtube_block_penalty"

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

    private val BLOCKED_HOST_REGEX = Regex(
        """^(?:https?://)?(?:[a-z0-9-]+\.)*(?:youtube\.com|youtu\.be|youtube-nocookie\.com|youtube\.googleapis\.com)(?:[/:?#].*)?$""",
        RegexOption.IGNORE_CASE
    )

    private val EMBEDDED_URL_REGEX = Regex(
        """(?:https?://)?(?:[a-z0-9-]+\.)*(?:youtube\.com|youtu\.be|youtube-nocookie\.com)(?:/[^\s]*)?""",
        RegexOption.IGNORE_CASE
    )

    fun isBlockedYouTubePackage(packageName: String?): Boolean {
        if (packageName.isNullOrBlank()) return false
        return packageName in BLOCKED_YOUTUBE_PACKAGES
    }

    /**
     * Checks whether a browser address bar text points to a YouTube domain.
     * Avoids false positives on plain search sentences like "how to focus".
     */
    fun isBlockedYouTubeUrl(rawText: String?): Boolean {
        if (rawText.isNullOrBlank()) return false
        val cleaned = rawText.trim().lowercase()
        if (cleaned.length > 2048) return false

        // Ignore plain multi-word search queries unless they contain an explicit URL scheme or domain token
        if (cleaned.contains(' ') && !cleaned.contains("http://") && !cleaned.contains("https://")) {
            return false
        }

        // Direct full-bar host match (e.g., "m.youtube.com/watch?v=...", "youtube.com", "youtu.be/abc")
        if (BLOCKED_HOST_REGEX.matches(cleaned)) return true

        // Fallback if browser displays prefixed scheme/path without spaces
        val firstToken = cleaned.substringBefore(' ')
        return EMBEDDED_URL_REGEX.matches(firstToken)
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
