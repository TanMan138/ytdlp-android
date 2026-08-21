package com.tanman.ytdlpmusic.library

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BrowseRequestBuilderTest {
    @Test
    fun buildUrl_returnsCorrectEndpointWithKey() {
        val url = BrowseRequestBuilder.buildUrl()
        assertEquals(
            "https://music.youtube.com/youtubei/v1/browse?alt=json&key=AIzaSyC9XL3ZjWddXya6X74dJoCTL-WEYFDNX30",
            url
        )
    }

    @Test
    fun buildHeaders_includesAuthorizationAndCookie() {
        val headers = BrowseRequestBuilder.buildHeaders("Cookie=value", "SAPISIDHASH 123_abc")

        assertEquals("Cookie=value", headers["cookie"])
        assertEquals("SAPISIDHASH 123_abc", headers["authorization"])
        assertEquals("https://music.youtube.com", headers["origin"])
        assertEquals("application/json", headers["content-type"])
    }

    @Test
    fun buildBody_withBrowseId_includesBrowseIdAndContext() {
        val body = JSONObject(BrowseRequestBuilder.buildBody(browseId = "FEmusic_liked_playlists"))

        assertEquals("FEmusic_liked_playlists", body.getString("browseId"))
        val context = body.getJSONObject("context")
        assertEquals("WEB_REMIX", context.getJSONObject("client").getString("clientName"))
        assertTrue(context.getJSONObject("client").getString("clientVersion").startsWith("1."))
    }

    @Test
    fun buildBody_withContinuation_includesContinuationNotBrowseId() {
        val body = JSONObject(BrowseRequestBuilder.buildBody(continuation = "TOKEN123"))

        assertEquals("TOKEN123", body.getString("continuation"))
        assertTrue(!body.has("browseId"))
    }
}
