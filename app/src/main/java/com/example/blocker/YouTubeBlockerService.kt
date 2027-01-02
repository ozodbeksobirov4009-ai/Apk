package com.example.blocker

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.example.IntizomApplication
import com.example.MainActivity
import com.example.notifications.NotificationHelper
import com.example.utils.SoundAndHapticHelper
import com.example.widget.IntizomWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class YouTubeBlockerService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile
    private var blockerEnabled: Boolean = true

    @Volatile
    private var penaltyPoints: Int = 30

    @Volatile
    private var soundPref = com.example.domain.SoundPreference.CHIME

    @Volatile
    private var hapticsEnabled: Boolean = true

    @Volatile
    private var lastBlockTimestampMs: Long = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        val app = application as? IntizomApplication ?: return
        serviceScope.launch {
            app.prefs.settingsFlow.collectLatest { settings ->
                blockerEnabled = settings.youtubeBlockerEnabled
                penaltyPoints = settings.youtubePenaltyPoints.coerceIn(5, 200)
                soundPref = settings.soundPreference
                hapticsEnabled = settings.hapticsEnabled
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val pkg = event.packageName?.toString() ?: return

        // Never interfere with INTIZOM itself or system UI/Settings
        if (pkg == packageName || pkg == "com.android.systemui" || pkg == "com.android.settings") {
            return
        }

        val now = System.currentTimeMillis()
        if (now - lastBlockTimestampMs < BLOCK_COOLDOWN_MS) {
            return
        }

        // 1. Direct YouTube app detection (respects YouTube toggle)
        if (blockerEnabled && YouTubeBlockerUtils.isBlockedYouTubePackage(pkg)) {
            enforceBlock(
                reason = "YouTube ilovasi ochildi",
                isBrowserWebsite = false,
                isAdultSite = false
            )
            return
        }

        // 2. Browser website detection:
        //    - 18+ adult sites are ALWAYS blocked unconditionally (cannot be turned off)
        //    - YouTube sites respect the YouTube toggle
        if (pkg in YouTubeBlockerUtils.KNOWN_BROWSER_PACKAGES) {
            val root = rootInActiveWindow ?: return
            when (findBlockedUrlInBrowser(root, pkg)) {
                YouTubeBlockerUtils.BlockReasonType.ADULT_WEBSITE -> {
                    enforceBlock(
                        reason = "18+ saytga kirishga urinish",
                        isBrowserWebsite = true,
                        isAdultSite = true
                    )
                }
                YouTubeBlockerUtils.BlockReasonType.YOUTUBE_WEBSITE -> {
                    if (blockerEnabled) {
                        enforceBlock(
                            reason = "Brauzerda YouTube sayti ochildi",
                            isBrowserWebsite = true,
                            isAdultSite = false
                        )
                    }
                }
                else -> Unit
            }
        }
    }

    private fun findBlockedUrlInBrowser(
        root: AccessibilityNodeInfo,
        browserPackage: String
    ): YouTubeBlockerUtils.BlockReasonType {
        val candidateIds = YouTubeBlockerUtils.BROWSER_URL_BAR_IDS[browserPackage].orEmpty()
        for (id in candidateIds) {
            val nodes = runCatching { root.findAccessibilityNodeInfosByViewId(id) }.getOrNull()
            if (!nodes.isNullOrEmpty()) {
                for (node in nodes) {
                    val result = YouTubeBlockerUtils.detectBlockedUrl(node.text?.toString())
                    if (result != YouTubeBlockerUtils.BlockReasonType.NONE) {
                        return result
                    }
                }
            }
        }

        // Lightweight fallback traversal for unknown browser address bar IDs
        val stack = ArrayDeque<AccessibilityNodeInfo>()
        stack.addLast(root)
        var inspected = 0
        while (stack.isNotEmpty() && inspected < MAX_FALLBACK_NODES) {
            val node = stack.removeLast()
            inspected++
            val resId = node.viewIdResourceName?.lowercase().orEmpty()
            val isAddressField = resId.contains("url") ||
                resId.contains("address") ||
                resId.contains("omnibar") ||
                resId.contains("location_bar")
            if (isAddressField) {
                val result = YouTubeBlockerUtils.detectBlockedUrl(node.text?.toString())
                if (result != YouTubeBlockerUtils.BlockReasonType.NONE) {
                    return result
                }
            }
            val childCount = node.childCount
            for (i in 0 until childCount) {
                val child = node.getChild(i) ?: continue
                if (stack.size < MAX_FALLBACK_NODES) {
                    stack.addLast(child)
                }
            }
        }
        return YouTubeBlockerUtils.BlockReasonType.NONE
    }

    private fun enforceBlock(
        reason: String,
        isBrowserWebsite: Boolean,
        isAdultSite: Boolean
    ) {
        val now = System.currentTimeMillis()
        if (now - lastBlockTimestampMs < BLOCK_COOLDOWN_MS) return
        lastBlockTimestampMs = now

        val appliedPenalty = if (isAdultSite) {
            maxOf(penaltyPoints.coerceIn(5, 200), YouTubeBlockerUtils.ADULT_SITE_PENALTY_POINTS)
        } else {
            penaltyPoints.coerceIn(5, 200)
        }

        // Immediately kick user out of blocked page/app
        if (isBrowserWebsite) {
            performGlobalAction(GLOBAL_ACTION_BACK)
            mainHandler.postDelayed({
                performGlobalAction(GLOBAL_ACTION_HOME)
                launchIntizomAlert(reason, appliedPenalty, isAdultSite)
            }, 90L)
        } else {
            performGlobalAction(GLOBAL_ACTION_HOME)
            mainHandler.postDelayed({
                launchIntizomAlert(reason, appliedPenalty, isAdultSite)
            }, 90L)
        }

        // Apply penalty, sound/haptics, notification, and widget refresh
        val app = application as? IntizomApplication ?: return
        serviceScope.launch {
            runCatching {
                if (isAdultSite) {
                    app.repository.recordAdultSiteViolation(reason, appliedPenalty)
                } else {
                    app.repository.recordYouTubeViolation(reason, appliedPenalty)
                }
                SoundAndHapticHelper.playPenaltyFeedback(app, soundPref, hapticsEnabled)
                NotificationHelper.showYouTubeBlockedWarning(
                    context = app,
                    reason = reason,
                    penaltyPoints = appliedPenalty,
                    isAdultSite = isAdultSite
                )
                IntizomWidgetProvider.refreshAllWidgets(app)
            }
        }
    }

    private fun launchIntizomAlert(
        reason: String,
        penaltyPoints: Int,
        isAdultSite: Boolean
    ) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(YouTubeBlockerUtils.EXTRA_YOUTUBE_BLOCKED, true)
            putExtra(
                YouTubeBlockerUtils.EXTRA_BLOCK_TYPE,
                if (isAdultSite) YouTubeBlockerUtils.BLOCK_TYPE_ADULT else YouTubeBlockerUtils.BLOCK_TYPE_YOUTUBE
            )
            putExtra(YouTubeBlockerUtils.EXTRA_BLOCK_REASON, reason)
            putExtra(YouTubeBlockerUtils.EXTRA_BLOCK_PENALTY, penaltyPoints)
        }
        runCatching { startActivity(intent) }
    }

    override fun onInterrupt() {
        // Required AccessibilityService callback
    }

    override fun onDestroy() {
        serviceScope.cancel()
        mainHandler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    companion object {
        private const val BLOCK_COOLDOWN_MS = 4500L
        private const val MAX_FALLBACK_NODES = 55
    }
}
