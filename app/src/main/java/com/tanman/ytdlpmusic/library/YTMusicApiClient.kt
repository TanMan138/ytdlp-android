package com.tanman.ytdlpmusic.library

class YTMusicApiClient(
    private val transport: HttpTransport,
    private val cookieString: String
) {
    fun fetchLibraryPlaylists(): List<LibraryPlaylist> {
        val results = mutableListOf<LibraryPlaylist>()
        var continuation: String? = null
        var browseId: String? = "FEmusic_liked_playlists"
        while (true) {
            val json = sendBrowseRequest(browseId, continuation)
            results.addAll(BrowseResponseParser.parsePlaylists(json))
            continuation = BrowseResponseParser.findContinuationToken(json)
            if (continuation == null) break
            browseId = null
        }
        return results
    }

    fun fetchLikedSongs(): List<LibraryTrack> = fetchPlaylistTracks("LM")

    fun fetchPlaylistTracks(playlistId: String): List<LibraryTrack> {
        val results = mutableListOf<LibraryTrack>()
        var continuation: String? = null
        var browseId: String? = if (playlistId.startsWith("VL")) playlistId else "VL$playlistId"
        while (true) {
            val json = sendBrowseRequest(browseId, continuation)
            results.addAll(BrowseResponseParser.parseTracks(json))
            continuation = BrowseResponseParser.findContinuationToken(json)
            if (continuation == null) break
            browseId = null
        }
        return results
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
