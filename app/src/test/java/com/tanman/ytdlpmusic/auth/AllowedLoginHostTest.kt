package com.tanman.ytdlpmusic.auth

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AllowedLoginHostTest {
    @Test
    fun isAllowed_returnsTrue_forMusicYoutube() {
        assertTrue(AllowedLoginHost.isAllowed("https://music.youtube.com/watch?v=abc"))
    }

    @Test
    fun isAllowed_returnsTrue_forWwwYoutube() {
        assertTrue(AllowedLoginHost.isAllowed("https://www.youtube.com/"))
    }

    @Test
    fun isAllowed_returnsTrue_forAccountsGoogle() {
        assertTrue(AllowedLoginHost.isAllowed("https://accounts.google.com/signin"))
    }

    @Test
    fun isAllowed_returnsTrue_forOtherGoogleSubdomain() {
        assertTrue(AllowedLoginHost.isAllowed("https://myaccount.google.com/security"))
    }

    @Test
    fun isAllowed_returnsFalse_forUnrelatedDomain() {
        assertFalse(AllowedLoginHost.isAllowed("https://evil.com/phishing"))
    }

    @Test
    fun isAllowed_returnsFalse_forSuffixBypassAttempt() {
        // google.com.evil.com contains "google.com" as a substring but is not a
        // real subdomain of google.com - the host itself is registered to evil.com.
        assertFalse(AllowedLoginHost.isAllowed("https://google.com.evil.com/"))
    }

    @Test
    fun isAllowed_returnsFalse_forMalformedUrl() {
        assertFalse(AllowedLoginHost.isAllowed("not a valid url"))
    }
}
