package com.ateflaw.legaldeadlines.data.service

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReleaseUpdateServiceTest {

    @Test
    fun readsTheTagAndTheReleasePage() {
        val release = ReleaseUpdateService.parseRelease(
            """
            {"tag_name":"v1.1.6","html_url":"https://github.com/matef-hub/Egyptian-Legal-Deadlines-Calculator/releases/tag/v1.1.6",
             "draft":false,"prerelease":false}
            """.trimIndent()
        )
        assertEquals("1.1.6", release?.versionName)
        assertEquals(
            "https://github.com/matef-hub/Egyptian-Legal-Deadlines-Calculator/releases/tag/v1.1.6",
            release?.pageUrl
        )
    }

    @Test
    fun draftsAndPrereleasesAreIgnored() {
        assertNull(
            ReleaseUpdateService.parseRelease(
                """{"tag_name":"v1.2.0","html_url":"https://github.com/matef-hub/x/releases/tag/v1.2.0","draft":true}"""
            )
        )
        assertNull(
            ReleaseUpdateService.parseRelease(
                """{"tag_name":"v1.2.0","html_url":"https://github.com/matef-hub/x/releases/tag/v1.2.0","prerelease":true}"""
            )
        )
    }

    @Test
    fun aPageOutsideGithubIsRejected() {
        assertNull(
            ReleaseUpdateService.parseRelease(
                """{"tag_name":"v1.2.0","html_url":"https://example.com/download/v1.2.0.apk"}"""
            )
        )
    }

    @Test
    fun aBrokenPayloadIsIgnored() {
        assertNull(ReleaseUpdateService.parseRelease("not json at all"))
        assertNull(ReleaseUpdateService.parseRelease("""{"tag_name":"","html_url":"https://github.com/x/y"}"""))
    }
}
