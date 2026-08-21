package com.tanman.ytdlpmusic.library

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

interface HttpTransport {
    fun post(url: String, headers: Map<String, String>, jsonBody: String): String
}

class OkHttpTransport(private val client: OkHttpClient = OkHttpClient()) : HttpTransport {
    override fun post(url: String, headers: Map<String, String>, jsonBody: String): String {
        val body = jsonBody.toRequestBody("application/json".toMediaType())
        val requestBuilder = Request.Builder().url(url).post(body)
        headers.forEach { (key, value) -> requestBuilder.addHeader(key, value) }
        client.newCall(requestBuilder.build()).execute().use { response ->
            if (!response.isSuccessful) {
                throw LibraryAuthExpiredException("HTTP ${response.code}")
            }
            return response.body?.string() ?: throw LibraryAuthExpiredException("Empty response body")
        }
    }
}

class LibraryAuthExpiredException(message: String) : Exception(message)

class LibraryParseException(message: String) : Exception(message)
