package com.tanman.ytdlpmusic.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.security.MessageDigest

class SapisidHasherTest {
    @Test
    fun compute_returnsCorrectlyFormattedHash() {
        val sapisid = "abc123"
        val timestamp = 1700000000L
        val origin = "https://music.youtube.com"

        val result = SapisidHasher.compute(sapisid, timestamp, origin)

        val expectedInput = "$timestamp $sapisid $origin"
        val digest = MessageDigest.getInstance("SHA-1").digest(expectedInput.toByteArray(Charsets.UTF_8))
        val expectedHex = digest.joinToString("") { "%02x".format(it) }
        assertEquals("SAPISIDHASH ${timestamp}_$expectedHex", result)
    }

    @Test
    fun extractSapisid_findsSecure3pApisidCookie() {
        val cookie = "HSID=abc; __Secure-3PAPISID=xyz789; SSID=def"
        assertEquals("xyz789", SapisidHasher.extractSapisid(cookie))
    }

    @Test
    fun extractSapisid_returnsNull_whenCookieAbsent() {
        val cookie = "HSID=abc; SSID=def"
        assertNull(SapisidHasher.extractSapisid(cookie))
    }

    @Test
    fun extractSapisid_fallsBackToSapisid_whenSecure3pApisidAbsent() {
        val cookie = "HSID=abc; SAPISID=plainvalue; SSID=def"
        assertEquals("plainvalue", SapisidHasher.extractSapisid(cookie))
    }

    @Test
    fun extractSapisid_prefersSecure3pApisid_whenBothPresent() {
        val cookie = "SAPISID=plainvalue; __Secure-3PAPISID=securevalue"
        assertEquals("securevalue", SapisidHasher.extractSapisid(cookie))
    }
}
