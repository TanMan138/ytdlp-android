package com.tanman.ytdlpmusic.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

private class FakeCookieProvider(private val cookie: String?) : CookieProvider {
    override fun getCookie(url: String): String? = cookie
    override fun clearCookies() {}
}

class LoginCookieExtractorTest {
    @Test
    fun tryExtract_returnsCookie_whenValidAuthCookiePresent() {
        val provider = FakeCookieProvider("SAPISID=xyz789; HSID=abc")
        val result = LoginCookieExtractor.tryExtract(provider, "https://music.youtube.com")
        assertEquals("SAPISID=xyz789; HSID=abc", result)
    }

    @Test
    fun tryExtract_returnsNull_whenCookieHasNoAuthEntry() {
        val provider = FakeCookieProvider("NID=abc; CONSENT=xyz")
        val result = LoginCookieExtractor.tryExtract(provider, "https://music.youtube.com")
        assertNull(result)
    }

    @Test
    fun tryExtract_returnsNull_whenProviderHasNoCookieYet() {
        val provider = FakeCookieProvider(null)
        val result = LoginCookieExtractor.tryExtract(provider, "https://music.youtube.com")
        assertNull(result)
    }
}
