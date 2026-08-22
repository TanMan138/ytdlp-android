package com.tanman.ytdlpmusic.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BrowseResponseParserTest {
    private fun loadFixture(name: String): String {
        return javaClass.classLoader!!.getResourceAsStream(name)!!.bufferedReader().readText()
    }

    @Test
    fun parsePlaylists_extractsIdTitleThumbnailAndCount() {
        val json = loadFixture("library_playlists_response.json")

        val playlists = BrowseResponseParser.parsePlaylists(json)

        assertEquals(1, playlists.size)
        val playlist = playlists[0]
        assertEquals("PLtest123", playlist.id)
        assertEquals("My Road Trip Mix", playlist.title)
        assertEquals("https://example.com/thumb2.jpg", playlist.thumbnailUrl)
        assertEquals(42, playlist.trackCount)
    }

    @Test
    fun parsePlaylists_skipsCreationTileAndMalformedItems() {
        // Item 0 is YouTube Music's "New playlist" creation tile (no navigationEndpoint at all).
        // Item 1 is a real-looking item that is missing browseId (malformed) and must be skipped.
        // Item 2 is a genuinely valid playlist and must be the only one returned.
        val json = """
            {
              "contents": {
                "singleColumnBrowseResultsRenderer": {
                  "tabs": [
                    {
                      "tabRenderer": {
                        "content": {
                          "sectionListRenderer": {
                            "contents": [
                              {
                                "gridRenderer": {
                                  "items": [
                                    {
                                      "musicTwoRowItemRenderer": {
                                        "title": { "runs": [ { "text": "New playlist" } ] }
                                      }
                                    },
                                    {
                                      "musicTwoRowItemRenderer": {
                                        "title": { "runs": [ { "text": "Malformed Playlist" } ] }
                                      }
                                    },
                                    {
                                      "musicTwoRowItemRenderer": {
                                        "title": {
                                          "runs": [
                                            {
                                              "text": "Valid Playlist",
                                              "navigationEndpoint": {
                                                "browseEndpoint": { "browseId": "VLPLvalid456" }
                                              }
                                            }
                                          ]
                                        }
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        }
                      }
                    }
                  ]
                }
              }
            }
        """.trimIndent()

        val playlists = BrowseResponseParser.parsePlaylists(json)

        assertEquals(1, playlists.size)
        assertEquals("PLvalid456", playlists[0].id)
        assertEquals("Valid Playlist", playlists[0].title)
    }

    @Test
    fun parsePlaylists_continuationPage_keepsAllItems_noCreationTileToSkip() {
        // Continuation pages never contain the "New playlist" creation tile, so with
        // isInitialPage = false, both real playlist items here must be returned - none dropped.
        val json = """
            {
              "continuationContents": {
                "gridContinuation": {
                  "items": [
                    {
                      "musicTwoRowItemRenderer": {
                        "title": {
                          "runs": [
                            {
                              "text": "Continuation Playlist One",
                              "navigationEndpoint": {
                                "browseEndpoint": { "browseId": "VLPLcont1" }
                              }
                            }
                          ]
                        }
                      }
                    },
                    {
                      "musicTwoRowItemRenderer": {
                        "title": {
                          "runs": [
                            {
                              "text": "Continuation Playlist Two",
                              "navigationEndpoint": {
                                "browseEndpoint": { "browseId": "VLPLcont2" }
                              }
                            }
                          ]
                        }
                      }
                    }
                  ]
                }
              }
            }
        """.trimIndent()

        val playlists = BrowseResponseParser.parsePlaylists(json, isInitialPage = false)

        assertEquals(2, playlists.size)
        assertEquals(setOf("PLcont1", "PLcont2"), playlists.map { it.id }.toSet())
    }

    @Test
    fun parseTracks_extractsVideoIdTitleArtistDurationThumbnail() {
        val json = loadFixture("playlist_tracks_response.json")

        val tracks = BrowseResponseParser.parseTracks(json)

        assertEquals(1, tracks.size)
        val track = tracks[0]
        assertEquals("abc123XYZ", track.videoId)
        assertEquals("Great Song Title", track.title)
        assertEquals("Cool Artist", track.artist)
        assertEquals("Great Album", track.album)
        assertEquals(225000L, track.durationMs)
        assertEquals("https://example.com/track_thumb.jpg", track.thumbnailUrl)
    }

    @Test
    fun parseTracks_fallsBackToArtist_whenBrowseEndpointHasNoRecognizedPageType() {
        // The "artist" flex column here has a browseEndpoint whose pageType is
        // MUSIC_PAGE_TYPE_USER_CHANNEL (e.g. an auto-generated "Topic" channel or uploader
        // channel), not MUSIC_PAGE_TYPE_ARTIST. The parser must still fall back to treating
        // any non-album browseEndpoint column as the artist, rather than dropping it.
        val json = """
            {
              "contents": {
                "singleColumnBrowseResultsRenderer": {
                  "tabs": [
                    {
                      "tabRenderer": {
                        "content": {
                          "sectionListRenderer": {
                            "contents": [
                              {
                                "musicPlaylistShelfRenderer": {
                                  "contents": [
                                    {
                                      "musicResponsiveListItemRenderer": {
                                        "overlay": {
                                          "musicItemThumbnailOverlayRenderer": {
                                            "content": {
                                              "musicPlayButtonRenderer": {
                                                "playNavigationEndpoint": {
                                                  "watchEndpoint": { "videoId": "fallback123" }
                                                }
                                              }
                                            }
                                          }
                                        },
                                        "flexColumns": [
                                          {
                                            "musicResponsiveListItemFlexColumnRenderer": {
                                              "text": {
                                                "runs": [
                                                  {
                                                    "text": "Fallback Song Title",
                                                    "navigationEndpoint": { "watchEndpoint": { "videoId": "fallback123" } }
                                                  }
                                                ]
                                              }
                                            }
                                          },
                                          {
                                            "musicResponsiveListItemFlexColumnRenderer": {
                                              "text": {
                                                "runs": [
                                                  {
                                                    "text": "Topic Channel Artist",
                                                    "navigationEndpoint": {
                                                      "browseEndpoint": {
                                                        "browseId": "UCtopicchannel",
                                                        "browseEndpointContextSupportedConfigs": {
                                                          "browseEndpointContextMusicConfig": { "pageType": "MUSIC_PAGE_TYPE_USER_CHANNEL" }
                                                        }
                                                      }
                                                    }
                                                  }
                                                ]
                                              }
                                            }
                                          }
                                        ]
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        }
                      }
                    }
                  ]
                }
              }
            }
        """.trimIndent()

        val tracks = BrowseResponseParser.parseTracks(json)

        assertEquals(1, tracks.size)
        assertEquals("fallback123", tracks[0].videoId)
        assertEquals("Fallback Song Title", tracks[0].title)
        assertEquals("Topic Channel Artist", tracks[0].artist)
    }

    @Test
    fun parsePlaylists_throwsLibraryParseException_whenNoRecognizableShape() {
        assertThrows(LibraryParseException::class.java) {
            BrowseResponseParser.parsePlaylists("""{"unexpected": "shape"}""")
        }
    }

    @Test
    fun parseTracks_throwsLibraryParseException_whenNoRecognizableShape() {
        assertThrows(LibraryParseException::class.java) {
            BrowseResponseParser.parseTracks("""{"unexpected": "shape"}""")
        }
    }

    @Test
    fun findContinuationToken_returnsNull_whenNoContinuationPresent() {
        val json = loadFixture("playlist_tracks_response.json")
        assertNull(BrowseResponseParser.findContinuationToken(json))
    }

    @Test
    fun findContinuationToken_returnsLegacyToken_whenOnlyLegacyShapePresent() {
        val json = loadFixture("playlist_tracks_legacy_continuation_response.json")
        assertEquals("LEGACY_TOKEN_123", BrowseResponseParser.findContinuationToken(json))
    }
}
