package com.tanman.ytdlpmusic.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeAuthStorage : AuthStorage {
    var stored: AuthData? = null
    override fun save(authData: AuthData) { stored = authData }
    override fun load(): AuthData? = stored
    override fun clear() { stored = null }
}

private class RecordingFakeCookieProvider : CookieProvider {
    var clearCookiesCalled = false
    override fun getCookie(url: String): String? = null
    override fun clearCookies() { clearCookiesCalled = true }
}

class AuthRepositoryTest {
    @Test
    fun saveLogin_returnsTrue_andPersists_whenCookieIsValid() {
        val storage = FakeAuthStorage()
        val repo = AuthRepository(storage, RecordingFakeCookieProvider())

        val result = repo.saveLogin("SAPISID=xyz789; HSID=abc")

        assertTrue(result)
        assertEquals("SAPISID=xyz789; HSID=abc", storage.stored?.cookieString)
    }

    @Test
    fun saveLogin_returnsFalse_andDoesNotPersist_whenCookieIsInvalid() {
        val storage = FakeAuthStorage()
        val repo = AuthRepository(storage, RecordingFakeCookieProvider())

        val result = repo.saveLogin("NID=abc; CONSENT=xyz")

        assertFalse(result)
        assertNull(storage.stored)
    }

    @Test
    fun isAuthenticated_reflectsStorageState() {
        val storage = FakeAuthStorage()
        val repo = AuthRepository(storage, RecordingFakeCookieProvider())

        assertFalse(repo.isAuthenticated())
        repo.saveLogin("SAPISID=xyz789")
        assertTrue(repo.isAuthenticated())
    }

    @Test
    fun getCookieString_returnsStoredCookie_orNullWhenAbsent() {
        val storage = FakeAuthStorage()
        val repo = AuthRepository(storage, RecordingFakeCookieProvider())

        assertNull(repo.getCookieString())
        repo.saveLogin("SAPISID=xyz789")
        assertEquals("SAPISID=xyz789", repo.getCookieString())
    }

    @Test
    fun signOut_clearsStorage() {
        val storage = FakeAuthStorage()
        val repo = AuthRepository(storage, RecordingFakeCookieProvider())
        repo.saveLogin("SAPISID=xyz789")

        repo.signOut()

        assertFalse(repo.isAuthenticated())
        assertNull(storage.stored)
    }

    @Test
    fun signOut_callsClearCookies_onCookieProvider() {
        val storage = FakeAuthStorage()
        val cookieProvider = RecordingFakeCookieProvider()
        val repo = AuthRepository(storage, cookieProvider)
        repo.saveLogin("SAPISID=xyz789")

        repo.signOut()

        assertTrue(cookieProvider.clearCookiesCalled)
    }
}
