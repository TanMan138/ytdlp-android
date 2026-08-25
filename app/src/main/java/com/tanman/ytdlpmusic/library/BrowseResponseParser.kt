package com.tanman.ytdlpmusic.library

import org.json.JSONArray
import org.json.JSONObject

object BrowseResponseParser {
    fun parsePlaylists(json: String, isInitialPage: Boolean = true): List<LibraryPlaylist> {
        val root = JSONObject(json)
        val items = navigateToGridItems(root)
            ?: throw LibraryParseException("Could not locate playlist grid items in browse response")
        val results = mutableListOf<LibraryPlaylist>()
        // Index 0 of the INITIAL page is YouTube Music's "New playlist" creation tile, not a
        // real playlist; skip it. Continuation pages never contain this tile, so don't skip there.
        val startIndex = if (isInitialPage) 1 else 0
        for (i in startIndex until items.length()) {
            val item = items.optJSONObject(i)?.optJSONObject("musicTwoRowItemRenderer") ?: continue
            val playlist = parsePlaylistItem(item) ?: continue
            results.add(playlist)
        }
        return results
    }

    private fun navigateToGridItems(root: JSONObject): JSONArray? {
        navigateToInitialGridItems(root)?.let { return it }
        navigateToLegacyContinuationItems(root)?.let { return it }
        return navigateToActionsContinuationItems(root)
    }

    private fun navigateToInitialGridItems(root: JSONObject): JSONArray? {
        return root.optJSONObject("contents")
            ?.optJSONObject("singleColumnBrowseResultsRenderer")
            ?.optJSONArray("tabs")?.optJSONObject(0)
            ?.optJSONObject("tabRenderer")
            ?.optJSONObject("content")
            ?.optJSONObject("sectionListRenderer")
            ?.optJSONArray("contents")?.optJSONObject(0)
            ?.optJSONObject("gridRenderer")
            ?.optJSONArray("items")
    }

    private fun parsePlaylistItem(item: JSONObject): LibraryPlaylist? {
        val titleRuns = item.optJSONObject("title")?.optJSONArray("runs") ?: return null
        val firstRun = titleRuns.optJSONObject(0) ?: return null
        val title = firstRun.optString("text", null) ?: return null
        val browseId = firstRun.optJSONObject("navigationEndpoint")
            ?.optJSONObject("browseEndpoint")
            ?.optString("browseId", null) ?: return null
        val id = if (browseId.startsWith("VL")) browseId.substring(2) else browseId

        val thumbnails = item.optJSONObject("thumbnailRenderer")
            ?.optJSONObject("musicThumbnailRenderer")
            ?.optJSONObject("thumbnail")
            ?.optJSONArray("thumbnails")
        val thumbnailUrl = thumbnails?.let { it.optJSONObject(it.length() - 1)?.optString("url") }

        val subtitleRuns = item.optJSONObject("subtitle")?.optJSONArray("runs")
        var trackCount: Int? = null
        if (subtitleRuns != null && subtitleRuns.length() == 3) {
            val countText = subtitleRuns.optJSONObject(2)?.optString("text", "")
            trackCount = countText?.trim()?.split(" ")?.firstOrNull()?.toIntOrNull()
        }

        return LibraryPlaylist(id = id, title = title, thumbnailUrl = thumbnailUrl, trackCount = trackCount)
    }

    fun parseTracks(json: String): List<LibraryTrack> {
        val root = JSONObject(json)
        val items = navigateToShelfItems(root)
            ?: throw LibraryParseException("Could not locate track shelf items in browse response")
        val results = mutableListOf<LibraryTrack>()
        for (i in 0 until items.length()) {
            val item = items.optJSONObject(i)?.optJSONObject("musicResponsiveListItemRenderer") ?: continue
            val track = parseTrackItem(item) ?: continue
            results.add(track)
        }
        return results
    }

    private fun navigateToShelfItems(root: JSONObject): JSONArray? {
        navigateToInitialShelfItems(root)?.let { return it }
        navigateToTwoColumnShelfItems(root)?.let { return it }
        navigateToLegacyContinuationItems(root)?.let { return it }
        return navigateToActionsContinuationItems(root)
    }

    private fun navigateToInitialShelfItems(root: JSONObject): JSONArray? {
        return root.optJSONObject("contents")
            ?.optJSONObject("singleColumnBrowseResultsRenderer")
            ?.optJSONArray("tabs")?.optJSONObject(0)
            ?.optJSONObject("tabRenderer")
            ?.optJSONObject("content")
            ?.optJSONObject("sectionListRenderer")
            ?.optJSONArray("contents")?.optJSONObject(0)
            ?.optJSONObject("musicPlaylistShelfRenderer")
            ?.optJSONArray("contents")
    }

    // Liked Songs ("VLLM") is served as a two-column layout instead of the single-column shape
    // regular playlists use — same terminal musicPlaylistShelfRenderer.contents shape, different
    // path to reach it. Confirmed against a real live response (not a hand-built fixture).
    private fun navigateToTwoColumnShelfItems(root: JSONObject): JSONArray? {
        return root.optJSONObject("contents")
            ?.optJSONObject("twoColumnBrowseResultsRenderer")
            ?.optJSONObject("secondaryContents")
            ?.optJSONObject("sectionListRenderer")
            ?.optJSONArray("contents")?.optJSONObject(0)
            ?.optJSONObject("musicPlaylistShelfRenderer")
            ?.optJSONArray("contents")
    }

    // Shared by navigateToGridItems and navigateToShelfItems: the legacy continuation-page shape
    // uses the same set of renderer type keys (legacyContinuationTypeKeys, also used by
    // findLegacyContinuationToken) but different renderers store their items under either
    // "contents" or "items", so both are tried.
    private fun navigateToLegacyContinuationItems(root: JSONObject): JSONArray? {
        val continuationContents = root.optJSONObject("continuationContents") ?: return null
        for (typeKey in legacyContinuationTypeKeys) {
            val container = continuationContents.optJSONObject(typeKey) ?: continue
            container.optJSONArray("contents")?.let { return it }
            container.optJSONArray("items")?.let { return it }
        }
        return null
    }

    // Shared by navigateToGridItems and navigateToShelfItems: the 2025-style continuation-page shape.
    private fun navigateToActionsContinuationItems(root: JSONObject): JSONArray? {
        val actions = root.optJSONArray("onResponseReceivedActions") ?: return null
        return actions.optJSONObject(0)
            ?.optJSONObject("appendContinuationItemsAction")
            ?.optJSONArray("continuationItems")
    }

    private fun parseTrackItem(item: JSONObject): LibraryTrack? {
        val videoId = item.optJSONObject("overlay")
            ?.optJSONObject("musicItemThumbnailOverlayRenderer")
            ?.optJSONObject("content")
            ?.optJSONObject("musicPlayButtonRenderer")
            ?.optJSONObject("playNavigationEndpoint")
            ?.optJSONObject("watchEndpoint")
            ?.optString("videoId", null) ?: return null

        val flexColumns = item.optJSONArray("flexColumns") ?: return null
        var title: String? = null
        var artist: String? = null
        var album: String? = null
        for (i in 0 until flexColumns.length()) {
            val column = flexColumns.optJSONObject(i)
                ?.optJSONObject("musicResponsiveListItemFlexColumnRenderer")
                ?.optJSONObject("text")
                ?.optJSONArray("runs")?.optJSONObject(0) ?: continue
            val text = column.optString("text", null) ?: continue
            val navEndpoint = column.optJSONObject("navigationEndpoint")
            val pageType = navEndpoint?.optJSONObject("browseEndpoint")
                ?.optJSONObject("browseEndpointContextSupportedConfigs")
                ?.optJSONObject("browseEndpointContextMusicConfig")
                ?.optString("pageType")
            when {
                navEndpoint?.has("watchEndpoint") == true -> title = text
                pageType == "MUSIC_PAGE_TYPE_ALBUM" -> album = text
                navEndpoint?.has("browseEndpoint") == true -> artist = text
            }
        }
        if (title == null) return null

        val durationText = item.optJSONArray("fixedColumns")
            ?.optJSONObject(0)
            ?.optJSONObject("musicResponsiveListItemFixedColumnRenderer")
            ?.optJSONObject("text")
            ?.optString("simpleText")
        val durationMs = durationText?.let { parseDurationToMs(it) }

        val thumbnails = item.optJSONObject("thumbnail")
            ?.optJSONObject("musicThumbnailRenderer")
            ?.optJSONObject("thumbnail")
            ?.optJSONArray("thumbnails")
        val thumbnailUrl = thumbnails?.optJSONObject(0)?.optString("url")

        return LibraryTrack(
            videoId = videoId,
            title = title,
            artist = artist ?: "",
            album = album,
            durationMs = durationMs,
            thumbnailUrl = thumbnailUrl
        )
    }

    private fun parseDurationToMs(text: String): Long? {
        val parts = text.trim().split(":").mapNotNull { it.toIntOrNull() }
        if (parts.isEmpty()) return null
        var seconds = 0L
        for (part in parts) {
            seconds = seconds * 60 + part
        }
        return seconds * 1000
    }

    fun findContinuationToken(json: String): String? {
        val root = JSONObject(json)
        findContinuationTokenFromActions(root)?.let { return it }
        return findLegacyContinuationToken(root)
    }

    private fun findContinuationTokenFromActions(root: JSONObject): String? {
        val actions = root.optJSONArray("onResponseReceivedActions") ?: return null
        val continuationItems = actions.optJSONObject(0)
            ?.optJSONObject("appendContinuationItemsAction")
            ?.optJSONArray("continuationItems") ?: return null
        val lastItem = continuationItems.optJSONObject(continuationItems.length() - 1) ?: return null
        return lastItem.optJSONObject("continuationItemRenderer")
            ?.optJSONObject("continuationEndpoint")
            ?.optJSONObject("continuationCommand")
            ?.optString("token")
    }

    private val legacyContinuationTypeKeys = listOf(
        "musicPlaylistShelfContinuation",
        "musicShelfContinuation",
        "gridContinuation"
    )

    private fun findLegacyContinuationToken(root: JSONObject): String? {
        val continuationContents = root.optJSONObject("continuationContents") ?: return null
        for (typeKey in legacyContinuationTypeKeys) {
            val continuation = continuationContents.optJSONObject(typeKey)
                ?.optJSONArray("continuations")
                ?.optJSONObject(0) ?: continue
            for (key in continuation.keys()) {
                if (!key.endsWith("ContinuationData")) continue
                val token = continuation.optJSONObject(key)?.optString("continuation")
                if (!token.isNullOrEmpty()) return token
            }
        }
        return null
    }
}
