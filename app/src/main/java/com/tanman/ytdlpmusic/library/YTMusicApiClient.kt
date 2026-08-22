package com.tanman.ytdlpmusic.library

open class YTMusicApiClient(
    private val transport: HttpTransport,
    private val cookieString: String
) {
    open fun fetchLibraryPlaylists(): List<LibraryPlaylist> {
        val results = mutableListOf<LibraryPlaylist>()
        var continuation: String? = null
        var browseId: String? = "FEmusic_liked_playlists"
        var pageCount = 0
        while (true) {
            val isInitialPage = continuation == null
            val json = sendBrowseRequest(browseId, continuation)
            val pageItems = BrowseResponseParser.parsePlaylists(json, isInitialPage = isInitialPage)
            results.addAll(pageItems)
            continuation = BrowseResponseParser.findContinuationToken(json)
            pageCount++
            if (continuation == null) break
            if (pageItems.isEmpty()) break
            if (pageCount >= MAX_PAGES) break
            browseId = null
        }
        return results
    }

    open fun fetchLikedSongs(): List<LibraryTrack> = fetchPlaylistTracks("LM")

    open fun fetchPlaylistTracks(playlistId: String): List<LibraryTrack> {
        val results = mutableListOf<LibraryTrack>()
        var continuation: String? = null
        var browseId: String? = when {
            playlistId == "LM" -> playlistId
            playlistId.startsWith("VL") -> playlistId
            else -> "VL$playlistId"
        }
        var pageCount = 0
        while (true) {
            val json = sendBrowseRequest(browseId, continuation)
            val pageItems = BrowseResponseParser.parseTracks(json)
            results.addAll(pageItems)
            continuation = BrowseResponseParser.findContinuationToken(json)
            pageCount++
            if (continuation == null) break
            if (pageItems.isEmpty()) break
            if (pageCount >= MAX_PAGES) break
            browseId = null
        }
        return results
    }

    private companion object {
        const val MAX_PAGES = 200
    }

    private fun sendBrowseRequest(browseId: String?, continuation: String?): String {
        val sapisid = SapisidHasher.extractSapisid(cookieString)
            ?: throw LibraryAuthExpiredException("No SAPISID cookie present")
        val timestamp = System.currentTimeMillis() / 1000
        val authorization = SapisidHasher.compute(sapisid, timestamp, "https://music.youtube.com")
        val headers = BrowseRequestBuilder.buildHeaders(cookieString, authorization)
        val body = BrowseRequestBuilder.buildBody(browseId = browseId, continuation = continuation)
        return transport.post(BrowseRequestBuilder.buildUrl(), headers, body)
    }
}
