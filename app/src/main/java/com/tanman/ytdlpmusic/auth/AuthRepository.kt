package com.tanman.ytdlpmusic.auth

class AuthRepository(
    private val storage: AuthStorage,
    private val cookieProvider: CookieProvider
) {
    fun saveLogin(cookieString: String): Boolean {
        if (!CookieValidator.isValid(cookieString)) return false
        storage.save(AuthData(cookieString, System.currentTimeMillis()))
        return true
    }

    fun isAuthenticated(): Boolean = storage.load() != null

    fun getCookieString(): String? = storage.load()?.cookieString

    fun signOut() {
        storage.clear()
        cookieProvider.clearCookies()
    }
}
