package com.tanman.ytdlpmusic.auth

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class EncryptedPrefsAuthStorage(context: Context) : AuthStorage {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs: SharedPreferences = createPrefs(context)

    private fun createPrefs(context: Context): SharedPreferences {
        return try {
            buildEncryptedPrefs(context)
        } catch (e: Exception) {
            context.deleteSharedPreferences(PREFS_FILE_NAME)
            buildEncryptedPrefs(context)
        }
    }

    private fun buildEncryptedPrefs(context: Context): SharedPreferences {
        return EncryptedSharedPreferences.create(
            context,
            PREFS_FILE_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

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
        const val PREFS_FILE_NAME = "auth_prefs"
        const val KEY_COOKIE = "cookie_string"
        const val KEY_CAPTURED_AT = "captured_at_millis"
    }
}
