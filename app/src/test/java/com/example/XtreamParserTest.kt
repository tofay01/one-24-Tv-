package com.example

import com.example.data.remote.NetworkModule
import com.example.data.remote.XtreamParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class XtreamParserTest {

    @Test
    fun normalizeHostUrl_handlesMissingSchemeAndTrailingApiPath() {
        assertEquals(
            "http://example.com:8080",
            NetworkModule.normalizeHostUrl("  example.com:8080/ ")
        )
        assertEquals(
            "https://tv.example.com",
            NetworkModule.normalizeHostUrl("https://tv.example.com/player_api.php?username=abc")
        )
    }

    @Test
    fun parseAuthResponse_handlesStringAndIntAuthValues() {
        val json = """
            {
              "user_info": {
                "username": "user1",
                "auth": "1",
                "status": "Active",
                "exp_date": "1893456000",
                "is_trial": "0",
                "active_cons": 1,
                "max_connections": "2"
              },
              "server_info": {
                "url": "tv.example.com",
                "port": "8080",
                "server_protocol": "http"
              }
            }
        """.trimIndent()

        val details = XtreamParser.parseAuthResponse(json)
        assertEquals(1, details.auth)
        assertTrue(details.isActive)
        assertEquals("user1", details.username)
        assertEquals("2", details.maxConnections)
    }

    @Test
    fun parseSeriesInfo_handlesJsonObjectAndJsonArrayEpisodes() {
        val objectStyleJson = """
            {
              "info": {"name": "Test Series", "rating": "8.5"},
              "episodes": {
                "1": [
                  {"id": "101", "episode_num": 1, "title": "Pilot", "container_extension": "mp4"},
                  {"id": "102", "episode_num": 2, "title": "Second", "container_extension": "mkv"}
                ],
                "2": [
                  {"id": "201", "episode_num": 1, "title": "S2E1", "container_extension": "mp4"}
                ]
              }
            }
        """.trimIndent()

        val parsedObj = XtreamParser.parseSeriesInfo(objectStyleJson, "10", "Fallback", "")
        assertEquals(2, parsedObj.episodesBySeason.size)
        assertEquals(2, parsedObj.episodesBySeason[1]?.size)
        assertEquals("mkv", parsedObj.episodesBySeason[1]?.get(1)?.containerExtension)

        val arrayStyleJson = """
            {
              "info": {"name": "Array Series"},
              "episodes": [
                [
                  {"id": "301", "episode_num": 1, "season": 1, "title": "Ep 1", "container_extension": "mp4"}
                ]
              ]
            }
        """.trimIndent()

        val parsedArr = XtreamParser.parseSeriesInfo(arrayStyleJson, "20", "Fallback", "")
        assertEquals(1, parsedArr.episodesBySeason[1]?.size)
        assertEquals("301", parsedArr.episodesBySeason[1]?.firstOrNull()?.id)
    }
}
