package com.ateflaw.legaldeadlines.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppVersionTest {

    @Test
    fun versionsCompareAsNumbersNotStrings() {
        assertTrue(AppVersion.isNewer("1.1.10", "1.1.9"))
        assertFalse(AppVersion.isNewer("1.1.9", "1.1.10"))
        assertTrue(AppVersion.isNewer("2", "1.9.9"))
        assertTrue(AppVersion.isNewer("1.10", "1.9"))
    }

    @Test
    fun theSameVersionIsNotNewer() {
        assertFalse(AppVersion.isNewer("1.1.5", "1.1.5"))
        assertFalse(AppVersion.isNewer("1.1", "1.1.0"))
        assertEquals(0, AppVersion.compare("1.1.5", "1.1.5"))
    }

    @Test
    fun theTagPrefixAndSuffixesAreIgnored() {
        assertEquals("1.1.6", AppVersion.normalize("v1.1.6"))
        assertEquals("1.1.6", AppVersion.normalize(" V1.1.6 "))
        assertEquals("1.1.6", AppVersion.normalize("1.1.6-beta"))
        assertTrue(AppVersion.isNewer("v1.2", "1.1.5"))
    }
}
