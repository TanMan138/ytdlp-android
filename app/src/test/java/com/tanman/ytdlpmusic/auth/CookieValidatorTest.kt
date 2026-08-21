package com.tanman.ytdlpmusic.auth

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CookieValidatorTest {
    @Test
    fun isValid_returnsTrue_whenSapisidCookiePresent() {
        val cookie = "HSID=abc123; SAPISID=xyz789; SSID=def456"
        assertTrue(CookieValidator.isValid(cookie))
    }

    @Test
    fun isValid_returnsTrue_whenSecure3pApisidCookiePresent() {
        val cookie = "HSID=abc123; __Secure-3PAPISID=xyz789"
        assertTrue(CookieValidator.isValid(cookie))
    }

    @Test
    fun isValid_returnsFalse_whenNoAuthCookiesPresent() {
        val cookie = "NID=abc123; CONSENT=xyz789"
        assertFalse(CookieValidator.isValid(cookie))
    }

    @Test
    fun isValid_returnsFalse_whenCookieStringIsEmpty() {
        assertFalse(CookieValidator.isValid(""))
    }
}
