package com.tanman.ytdlpmusic.auth

interface AuthStorage {
    fun save(authData: AuthData)
    fun load(): AuthData?
    fun clear()
}
