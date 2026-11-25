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

    @Test
    fun streamingParsers_handleBomKeyedObjectsAndCategoryIds_andRejectHtml() {
        val catsWithBomAndObject = "\uFEFF" + """
            {
              "0": {"category_id": "10", "category_name": "Sports"},
              "1": {"id": "20", "name": "News"}
            }
        """.trimIndent()
        val cats = XtreamParser.parseCategories(catsWithBomAndObject, com.example.domain.model.MediaContentType.LIVE)
        assertEquals(2, cats.size)
        assertEquals("10", cats[0].categoryId)
        assertEquals("Sports", cats[0].categoryName)
        assertEquals("20", cats[1].categoryId)
        assertEquals("News", cats[1].categoryName)

        val streamsWithCategoryIds = "\uFEFF" + """
            [
              {"num": 1, "name": "beIN 1", "stream_id": 501, "category_id": "", "category_ids": [10, 99]},
              {"num": 2, "name": "News HD", "id": "502", "category_ids": ["20"]}
            ]
        """.trimIndent()
        val streams = XtreamParser.parseLiveStreams(streamsWithCategoryIds)
        assertEquals(2, streams.size)
        assertEquals("501", streams[0].id)
        assertEquals("10", streams[0].categoryId)
        assertEquals("502", streams[1].id)
        assertEquals("20", streams[1].categoryId)

        val htmlBlocked = "<!DOCTYPE html><html><title>Attention Required! | Cloudflare</title></html>"
        org.junit.Assert.assertNull(
            XtreamParser.parseCategoriesStream(
                java.io.StringReader(htmlBlocked),
                com.example.domain.model.MediaContentType.LIVE
            )
        )
    }

    @Test
    fun loginAndSync_retriesWithFallbackUserAgentWhenFirstReturns403() = kotlinx.coroutines.runBlocking {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(
            ctx,
            com.example.data.local.AppDatabase::class.java
        ).allowMainThreadQueries().build()
        val prefs = com.example.data.local.UserPreferencesRepository(ctx)

        val fakeApi = object : com.example.data.remote.XtreamApiService {
            override suspend fun callApi(
                url: String,
                params: Map<String, String>,
                userAgent: String
            ): retrofit2.Response<okhttp3.ResponseBody> {
                if (userAgent == NetworkModule.IPTV_USER_AGENT) {
                    return retrofit2.Response.error(
                        403,
                        okhttp3.ResponseBody.create(null, "<html>403 Forbidden</html>")
                    )
                }
                val action = params["action"].orEmpty()
                val json = when (action) {
                    "" -> """{"user_info":{"username":"u1","auth":1,"status":"Active"},"server_info":{"url":"20272028.com","port":"2095","server_protocol":"http"}}"""
                    "get_live_categories" -> """[{"category_id":"1","category_name":"Arabic"}]"""
                    "get_live_streams" -> """[{"stream_id":10,"name":"Ch 1","category_id":"1","num":1}]"""
                    "get_vod_categories" -> """[]"""
                    "get_vod_streams" -> """[]"""
                    "get_series_categories" -> """[]"""
                    "get_series" -> """[]"""
                    else -> """[]"""
                }
                return retrofit2.Response.success(okhttp3.ResponseBody.create(null, json))
            }
        }

        try {
            val repo = com.example.data.repository.IptvRepository(fakeApi, db.iptvDao(), prefs)
            val result = repo.loginAndSync(
                com.example.domain.model.ServerCredentials(
                    hostUrl = "http://20272028.com:2095",
                    username = "u1",
                    password = "p1"
                )
            )
            assertTrue(result is com.example.data.repository.LoginResult.Success)
            val sKey = NetworkModule.buildServerKey("http://20272028.com:2095", "u1")
            assertEquals(1, db.iptvDao().getChannelCount(sKey, com.example.domain.model.MediaContentType.LIVE.name))
        } finally {
            db.close()
        }
    }
}

