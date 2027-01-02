package com.example

import com.example.blocker.YouTubeBlockerUtils
import com.example.blocker.YouTubeBlockerUtils.BlockReasonType
import org.junit.Assert.assertEquals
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

    @Test
    fun blocksAdultDomainsSubdomainsAndAdultTlds() {
        assertTrue(YouTubeBlockerUtils.isBlockedAdultUrl("pornhub.com"))
        assertTrue(YouTubeBlockerUtils.isBlockedAdultUrl("https://m.xvideos.com/video123/test"))
        assertTrue(YouTubeBlockerUtils.isBlockedAdultUrl("www.xnxx.com"))
        assertTrue(YouTubeBlockerUtils.isBlockedAdultUrl("https://chaturbate.com/room"))
        assertTrue(YouTubeBlockerUtils.isBlockedAdultUrl("rule34.xxx"))
        assertTrue(YouTubeBlockerUtils.isBlockedAdultUrl("example.porn"))
        assertTrue(YouTubeBlockerUtils.isBlockedAdultUrl("sub.adultsite.adult"))
        assertTrue(YouTubeBlockerUtils.isBlockedAdultUrl("https://free-sex-videos.example.org"))
        assertTrue(YouTubeBlockerUtils.isBlockedAdultUrl("onlyfans.com/creator"))
    }

    @Test
    fun avoidsFalsePositivesOnBenignDomainsAndQueries() {
        assertFalse(YouTubeBlockerUtils.isBlockedAdultUrl("google.com"))
        assertFalse(YouTubeBlockerUtils.isBlockedAdultUrl("https://www.sussex.ac.uk/study"))
        assertFalse(YouTubeBlockerUtils.isBlockedAdultUrl("https://essex.gov.uk"))
        assertFalse(YouTubeBlockerUtils.isBlockedAdultUrl("https://middlesex.gov.uk/info"))
        assertFalse(YouTubeBlockerUtils.isBlockedAdultUrl("youtube tutorial"))
        assertFalse(YouTubeBlockerUtils.isBlockedAdultUrl("what is middlesex"))
        assertFalse(YouTubeBlockerUtils.isBlockedAdultUrl("https://en.wikipedia.org/wiki/Sussex"))
        assertFalse(YouTubeBlockerUtils.isBlockedAdultUrl(""))
        assertFalse(YouTubeBlockerUtils.isBlockedAdultUrl(null))
    }

    @Test
    fun detectBlockedUrlPrioritizesAdultAndClassifiesProperly() {
        assertEquals(BlockReasonType.ADULT_WEBSITE, YouTubeBlockerUtils.detectBlockedUrl("https://www.pornhub.com"))
        assertEquals(BlockReasonType.ADULT_WEBSITE, YouTubeBlockerUtils.detectBlockedUrl("nhentai.net/g/123"))
        assertEquals(BlockReasonType.YOUTUBE_WEBSITE, YouTubeBlockerUtils.detectBlockedUrl("https://m.youtube.com"))
        assertEquals(BlockReasonType.NONE, YouTubeBlockerUtils.detectBlockedUrl("https://developer.android.com"))
        assertEquals(BlockReasonType.NONE, YouTubeBlockerUtils.detectBlockedUrl("how to study better"))
    }
}
