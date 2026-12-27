package com.example

import com.example.blocker.YouTubeBlockerUtils
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class YouTubeBlockerUtilsTest {

    @Test
    fun blocksKnownYouTubePackages() {
        assertTrue(YouTubeBlockerUtils.isBlockedYouTubePackage("com.google.android.youtube"))
        assertTrue(YouTubeBlockerUtils.isBlockedYouTubePackage("com.google.android.apps.youtube.music"))
        assertTrue(YouTubeBlockerUtils.isBlockedYouTubePackage("com.google.android.apps.youtube.kids"))
        assertTrue(YouTubeBlockerUtils.isBlockedYouTubePackage("app.revanced.android.youtube"))
        assertFalse(YouTubeBlockerUtils.isBlockedYouTubePackage("com.aistudio.intizom.kqzmxw"))
        assertFalse(YouTubeBlockerUtils.isBlockedYouTubePackage("com.android.chrome"))
    }

    @Test
    fun blocksYouTubeUrlsAndShortLinks() {
        assertTrue(YouTubeBlockerUtils.isBlockedYouTubeUrl("youtube.com"))
        assertTrue(YouTubeBlockerUtils.isBlockedYouTubeUrl("m.youtube.com/watch?v=dQw4w9WgXcQ"))
        assertTrue(YouTubeBlockerUtils.isBlockedYouTubeUrl("https://www.youtube.com/shorts/abc123"))
        assertTrue(YouTubeBlockerUtils.isBlockedYouTubeUrl("music.youtube.com"))
        assertTrue(YouTubeBlockerUtils.isBlockedYouTubeUrl("youtu.be/xyz987"))
        assertTrue(YouTubeBlockerUtils.isBlockedYouTubeUrl("https://www.youtube-nocookie.com/embed/123"))
    }

    @Test
    fun allowsNormalSitesAndPlainSearches() {
        assertFalse(YouTubeBlockerUtils.isBlockedYouTubeUrl("google.com"))
        assertFalse(YouTubeBlockerUtils.isBlockedYouTubeUrl("https://en.wikipedia.org/wiki/Discipline"))
        assertFalse(YouTubeBlockerUtils.isBlockedYouTubeUrl("how to block youtube on android"))
        assertFalse(YouTubeBlockerUtils.isBlockedYouTubeUrl("notyoutube.com"))
        assertFalse(YouTubeBlockerUtils.isBlockedYouTubeUrl(""))
        assertFalse(YouTubeBlockerUtils.isBlockedYouTubeUrl(null))
    }
}
