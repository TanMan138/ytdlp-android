package com.tanman.ytdlpmusic.auth

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class EncryptedPrefsAuthStorage(context: Context) : AuthStorage {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "auth_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    override fun save(authData: AuthData) {
        prefs.edit()
            .putString(KEY_COOKIE, authData.cookieString)
            .putLong(KEY_CAPTURED_AT, authData.capturedAtMillis)
            .apply()
    }

    override fun load(): AuthData? {
        val cookie = prefs.getString(KEY_COOKIE, null) ?: return null
        val capturedAt = prefs.getLong(KEY_CAPTURED_AT, 0L)
        return AuthData(cookie, capturedAt)
    }

    override fun clear() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val KEY_COOKIE = "cookie_string"
        const val KEY_CAPTURED_AT = "captured_at_millis"
    }
}
