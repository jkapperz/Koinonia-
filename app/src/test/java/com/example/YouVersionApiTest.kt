package com.example

import com.example.data.local.BibleCanonMeta
import com.example.data.local.OfflineBibleRepository
import com.example.data.remote.HttpResponsePayload
import com.example.data.remote.YouVersionApiClient
import com.example.data.remote.YouVersionResult
import com.example.model.YouVersionBibleVersion
import com.example.model.YouVersionErrorType
import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.net.InetSocketAddress

class YouVersionApiTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun `BuildConfig contains no YouVersion API key and exposes public backend URL`() {
        val fieldNames = BuildConfig::class.java.declaredFields.map { it.name }.toSet()
        assertFalse("APK BuildConfig must never contain YVP_APP_KEY", fieldNames.contains("YVP_APP_KEY"))
        assertFalse("APK BuildConfig must not contain YVP_PROXY_URL", fieldNames.contains("YVP_PROXY_URL"))
        assertTrue(fieldNames.contains("YOUVERSION_BACKEND_URL"))
        assertTrue(BuildConfig.YOUVERSION_BACKEND_URL.startsWith("https://"))
    }

    @Test
    fun `usfm book mapping and reference parsing covers OT and NT`() {
        assertEquals("GEN", BibleCanonMeta.usfmForBook("Genesis"))
        assertEquals("JHN", BibleCanonMeta.usfmForBook("John"))
        assertEquals("1CO", BibleCanonMeta.usfmForBook("1 Corinthians"))
        assertEquals("REV", BibleCanonMeta.usfmForBook("Revelation"))

        val parsed = BibleCanonMeta.parseUsfmReference("JHN.3.16")
        assertNotNull(parsed)
        assertEquals("John", parsed!!.first)
        assertEquals(3, parsed.second)
        assertEquals(16, parsed.third)
    }

    @Test
    fun `error status codes map cleanly to typed backend and license failures`() = runTest {
        val fakeClient = { status: Int, code: String, retryAfter: Int? ->
            YouVersionApiClient(
                backendBaseUrlProvider = { "https://backend.example/youversionApi" },
                authTokenProvider = { "firebase_id_token" },
                httpExecutor = { _, headers ->
                    assertEquals("Bearer firebase_id_token", headers["Authorization"])
                    assertNull("Android client must never send X-YVP-App-Key", headers["X-YVP-App-Key"])
                    HttpResponsePayload(
                        statusCode = status,
                        body = """{"error":"$code","message":"Status $status"}""",
                        retryAfterSeconds = retryAfter
                    )
                }
            )
        }

        val missingSecret = fakeClient(503, "MISSING_APP_KEY", null).fetchEnglishTranslations() as YouVersionResult.Failure
        assertEquals(YouVersionErrorType.MISSING_APP_KEY, missingSecret.errorType)

        val unauth = fakeClient(401, "INVALID_APP_KEY", null).fetchEnglishTranslations() as YouVersionResult.Failure
        assertEquals(YouVersionErrorType.INVALID_APP_KEY, unauth.errorType)

        val forbidden = fakeClient(403, "MISSING_LICENSE", null).fetchEnglishTranslations() as YouVersionResult.Failure
        assertEquals(YouVersionErrorType.MISSING_LICENSE, forbidden.errorType)

        val notFound = fakeClient(404, "UNAVAILABLE_TRANSLATION_OR_PASSAGE", null).fetchEnglishTranslations() as YouVersionResult.Failure
        assertEquals(YouVersionErrorType.UNAVAILABLE_TRANSLATION, notFound.errorType)

        val rateLimited = fakeClient(429, "RATE_LIMITED", 30).fetchEnglishTranslations() as YouVersionResult.Failure
        assertEquals(YouVersionErrorType.RATE_LIMITED, rateLimited.errorType)
        assertEquals(30, rateLimited.retryAfterSeconds)
    }

    @Test
    fun `end to end HTTP connection to backend retrieves translations, chapter passages, and enforces offline rules`() = runTest {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            val authHeader = exchange.requestHeaders.getFirst("Authorization")
            val yvpHeader = exchange.requestHeaders.getFirst("X-YVP-App-Key")
            if (yvpHeader != null || authHeader != "Bearer test_firebase_jwt") {
                val err = """{"error":"UNAUTHENTICATED","message":"Invalid auth"}""".toByteArray()
                exchange.sendResponseHeaders(401, err.size.toLong())
                exchange.responseBody.use { it.write(err) }
                return@createContext
            }

            val path = exchange.requestURI.path
            val body = when {
                path == "/bibles" -> """
                    {
                      "data": [
                        {
                          "id": 111,
                          "abbreviation": "NIV",
                          "title": "New International Version",
                          "language_tag": "en",
                          "copyright": "Copyright 2011 by Biblica, Inc.",
                          "publisher_name": "Biblica, Inc.",
                          "offline_permitted": false,
                          "offline_license_note": "Streaming only — publisher license restricts offline caching."
                        },
                        {
                          "id": 3034,
                          "abbreviation": "BSB",
                          "title": "Berean Standard Bible",
                          "language_tag": "en",
                          "copyright": "Public Domain Dedication (CC0)",
                          "publisher_name": "Bible Hub",
                          "offline_permitted": true
                        }
                      ]
                    }
                """.trimIndent()
                path.startsWith("/bibles/111/passages/JHN.3") ->
                    """{"id":"JHN.3","reference":"John 3","content":"<span class=\"yv-vlbl\">16</span>For God so loved the world...<span class=\"yv-vlbl\">17</span>For God did not send His Son..."}"""
                path.startsWith("/bibles/3034/passages/JHN.3.16") ->
                    """{"id":"JHN.3.16","reference":"John 3:16","content":"For God so loved the world that He gave His one and only Son."}"""
                path == "/search" ->
                    """{"data":[{"passage_id":"JHN.3.16"}]}"""
                else -> """{"error":"UNAVAILABLE_TRANSLATION_OR_PASSAGE"}"""
            }.toByteArray()

            val code = if (body.decodeToString().contains("UNAVAILABLE_TRANSLATION_OR_PASSAGE")) 404 else 200
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.sendResponseHeaders(code, body.size.toLong())
            exchange.responseBody.use { it.write(body) }
        }
        server.start()

        try {
            val baseUrl = "http://127.0.0.1:${server.address.port}"
            val client = YouVersionApiClient(
                backendBaseUrlProvider = { baseUrl },
                authTokenProvider = { "test_firebase_jwt" }
            )

            val versionsResult = client.fetchEnglishTranslations() as YouVersionResult.Success
            assertEquals(2, versionsResult.data.size)

            val niv = versionsResult.data.first { it.abbreviation == "NIV" }
            val bsb = versionsResult.data.first { it.abbreviation == "BSB" }
            assertFalse(niv.offlinePermitted)
            assertTrue(bsb.offlinePermitted)

            val chapterRes = client.fetchChapter(
                bibleId = niv.id,
                translationAbbr = niv.abbreviation,
                bookName = "John",
                chapterNumber = 3,
                versionMeta = niv
            ) as YouVersionResult.Success
            assertEquals(2, chapterRes.data.verses.size)
            assertEquals(16, chapterRes.data.verses[0].verse)
            assertFalse(chapterRes.data.offlinePermitted)

            val searchRes = client.searchScripture(
                bibleId = bsb.id,
                translationAbbr = bsb.abbreviation,
                query = "loved the world"
            ) as YouVersionResult.Success
            assertEquals(1, searchRes.data.size)
            assertEquals("John 3:16", searchRes.data.first().reference)

            val repo = OfflineBibleRepository(tempFolder.newFolder("offline_bibles"), client)
            val (downloadedRestricted, restrictedReason) = repo.downloadEssentialPackForTranslation(
                translationCode = "NIV",
                youVersionVersion = YouVersionBibleVersion(
                    id = 111,
                    abbreviation = "NIV",
                    title = "New International Version",
                    offlinePermitted = false,
                    offlineLicenseNote = "Streaming only"
                )
            )
            assertEquals(0, downloadedRestricted)
            assertNotNull(restrictedReason)
        } finally {
            server.stop(0)
        }
    }
}
