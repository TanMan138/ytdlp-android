package com.tanman.ytdlpmusic.library

import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object BrowseRequestBuilder {
    private const val YTM_DOMAIN = "https://music.youtube.com"
    private const val API_KEY = "AIzaSyC9XL3ZjWddXya6X74dJoCTL-WEYFDNX30"
    private const val USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:88.0) Gecko/20100101 Firefox/88.0"

    fun buildUrl(): String {
        return "$YTM_DOMAIN/youtubei/v1/browse?alt=json&key=$API_KEY"
    }

    fun buildHeaders(cookieString: String, authorization: String): Map<String, String> {
        return mapOf(
            "cookie" to cookieString,
            "authorization" to authorization,
            "origin" to YTM_DOMAIN,
            "x-origin" to YTM_DOMAIN,
            "x-goog-authuser" to "0",
            "user-agent" to USER_AGENT,
            "content-type" to "application/json"
        )
    }

    fun buildBody(browseId: String? = null, continuation: String? = null): String {
        val clientVersionDate = SimpleDateFormat("yyyyMMdd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date())

        val json = JSONObject()
        if (browseId != null) json.put("browseId", browseId)
        if (continuation != null) json.put("continuation", continuation)

        val context = JSONObject()
        val client = JSONObject()
        client.put("clientName", "WEB_REMIX")
        client.put("clientVersion", "1.$clientVersionDate.01.00")
        context.put("client", client)
        context.put("user", JSONObject())
        json.put("context", context)

        return json.toString()
    }
}
