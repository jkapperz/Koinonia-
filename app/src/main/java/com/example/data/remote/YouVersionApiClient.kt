package com.example.data.remote

import com.example.BuildConfig
import com.example.data.local.BibleCanonMeta
import com.example.model.BibleChapter
import com.example.model.BibleVerseItem
import com.example.model.YouVersionBibleVersion
import com.example.model.YouVersionBookMeta
import com.example.model.YouVersionErrorType
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class HttpResponsePayload(
    val statusCode: Int,
    val body: String,
    val retryAfterSeconds: Int? = null
)

sealed interface YouVersionResult<out T> {
    data class Success<T>(val data: T) : YouVersionResult<T>
    data class Failure(
        val errorType: YouVersionErrorType,
        val title: String,
        val message: String,
        val retryAfterSeconds: Int? = null
    ) : YouVersionResult<Nothing>
}

class YouVersionApiClient(
    private val backendBaseUrlProvider: () -> String = { BuildConfig.YOUVERSION_BACKEND_URL },
    private val authTokenProvider: suspend () -> String? = {
        runCatching { Firebase.auth.currentUser?.getIdToken(false)?.await()?.token }.getOrNull()
    },
    private val httpExecutor: suspend (url: String, headers: Map<String, String>) -> HttpResponsePayload = ::defaultHttpGet
) {

    companion object {
        val REQUESTED_TRANSLATION_CODES = listOf("KJV", "NIV", "NKJV", "NLT", "ESV", "AMP")

        suspend fun defaultHttpGet(url: String, headers: Map<String, String>): HttpResponsePayload =
            withContext(Dispatchers.IO) {
                val connection = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10_000
                    readTimeout = 12_000
                    headers.forEach { (k, v) -> setRequestProperty(k, v) }
                }
                try {
                    val status = connection.responseCode
                    val stream = if (status in 200..299) connection.inputStream else connection.errorStream
                    val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                    val retryAfter = connection.getHeaderField("Retry-After")?.toIntOrNull()
                    HttpResponsePayload(statusCode = status, body = body, retryAfterSeconds = retryAfter)
                } finally {
                    connection.disconnect()
                }
            }
    }

    fun isConfigured(): Boolean = backendBaseUrlProvider().trim().startsWith("https://") ||
        backendBaseUrlProvider().trim().startsWith("http://")

    suspend fun fetchEnglishTranslations(): YouVersionResult<List<YouVersionBibleVersion>> {
        return when (val res = executeBackendGet("/bibles?language_ranges=en")) {
            is YouVersionResult.Failure -> res
            is YouVersionResult.Success -> parseBibleList(res.data)
        }
    }

    suspend fun fetchBibleMetadata(bibleId: Int): YouVersionResult<YouVersionBibleVersion> {
        return when (val res = executeBackendGet("/bibles/$bibleId")) {
            is YouVersionResult.Failure -> res
            is YouVersionResult.Success -> {
                val obj = runCatching { JSONObject(res.data) }.getOrNull()
                    ?: return YouVersionResult.Failure(
                        YouVersionErrorType.NETWORK_FAILURE,
                        "Malformed Metadata Response",
                        "Could not read Bible metadata from backend."
                    )
                YouVersionResult.Success(parseBibleVersionObject(obj))
            }
        }
    }

    suspend fun fetchBibleIndex(bibleId: Int): YouVersionResult<List<YouVersionBookMeta>> {
        return when (val res = executeBackendGet("/bibles/$bibleId/index")) {
            is YouVersionResult.Failure -> res
            is YouVersionResult.Success -> parseIndexResponse(res.data)
        }
    }

    suspend fun fetchChapter(
        bibleId: Int,
        translationAbbr: String,
        bookName: String,
        chapterNumber: Int,
        versionMeta: YouVersionBibleVersion?
    ): YouVersionResult<BibleChapter> {
        val usfmBook = BibleCanonMeta.usfmForBook(bookName)
        val passageId = "$usfmBook.$chapterNumber"
        val path = "/bibles/$bibleId/passages/$passageId?format=html&include_headings=false&include_notes=false"

        return when (val htmlResult = executeBackendGet(path)) {
            is YouVersionResult.Failure -> htmlResult
            is YouVersionResult.Success -> {
                val parsedVerses = parseHtmlChapterVerses(
                    rawBody = htmlResult.data,
                    bookName = bookName,
                    chapterNumber = chapterNumber,
                    translationCode = translationAbbr
                )
                val finalVerses = if (parsedVerses.isNotEmpty()) {
                    parsedVerses
                } else {
                    val textPath = "/bibles/$bibleId/passages/$passageId?format=text"
                    when (val textRes = executeBackendGet(textPath)) {
                        is YouVersionResult.Success -> parsePlainTextChapterVerses(
                            rawBody = textRes.data,
                            bookName = bookName,
                            chapterNumber = chapterNumber,
                            translationCode = translationAbbr
                        )
                        is YouVersionResult.Failure -> emptyList()
                    }
                }

                if (finalVerses.isEmpty()) {
                    return YouVersionResult.Failure(
                        YouVersionErrorType.UNAVAILABLE_TRANSLATION,
                        "Passage Unavailable",
                        "$bookName $chapterNumber is unavailable in $translationAbbr under your current license."
                    )
                }

                val meta = BibleCanonMeta.all66Books.firstOrNull { it.name.equals(bookName, ignoreCase = true) }
                YouVersionResult.Success(
                    BibleChapter(
                        book = meta?.name ?: bookName,
                        chapter = chapterNumber,
                        summary = meta?.themeSummary ?: "$bookName $chapterNumber ($translationAbbr)",
                        verses = finalVerses,
                        isOfflineBundled = false,
                        isDownloadedLocal = false,
                        translationCode = translationAbbr,
                        copyrightAttribution = versionMeta?.displayCopyright,
                        publisherName = versionMeta?.publisherName,
                        publisherUrl = versionMeta?.publisherUrl,
                        promotionalContent = versionMeta?.promotionalContent,
                        offlinePermitted = versionMeta?.offlinePermitted ?: false,
                        isFromYouVersionApi = true
                    )
                )
            }
        }
    }

    suspend fun fetchSinglePassageText(
        bibleId: Int,
        usfmPassageId: String
    ): YouVersionResult<Pair<String, String>> {
        val path = "/bibles/$bibleId/passages/$usfmPassageId?format=text"
        return when (val res = executeBackendGet(path)) {
            is YouVersionResult.Failure -> res
            is YouVersionResult.Success -> {
                val obj = runCatching { JSONObject(res.data) }.getOrNull()
                    ?: return YouVersionResult.Failure(
                        YouVersionErrorType.NETWORK_FAILURE,
                        "Malformed Passage",
                        "Invalid JSON returned from Bible backend."
                    )
                val reference = obj.optString("reference", usfmPassageId)
                val content = obj.optString("content", "")
                    .replace(Regex("\\s+"), " ")
                    .trim()
                YouVersionResult.Success(reference to content)
            }
        }
    }

    suspend fun searchScripture(
        bibleId: Int,
        translationAbbr: String,
        query: String,
        testamentFilter: String = "All"
    ): YouVersionResult<List<BibleVerseItem>> {
        val trimmed = query.trim().take(100)
        if (trimmed.length < 2) return YouVersionResult.Success(emptyList())

        val encodedQuery = URLEncoder.encode(trimmed, "UTF-8")
        val path = "/search?bible_id=$bibleId&query=$encodedQuery&page_size=20"

        return when (val res = executeBackendGet(path)) {
            is YouVersionResult.Failure -> res
            is YouVersionResult.Success -> {
                val refs = parseSearchVerseReferences(res.data)
                    .filter { ref ->
                        val parsed = BibleCanonMeta.parseUsfmReference(ref) ?: return@filter false
                        val bookMeta = BibleCanonMeta.all66Books.firstOrNull { it.name == parsed.first }
                        testamentFilter == "All" || bookMeta?.testament == testamentFilter
                    }
                    .take(12)

                val verses = coroutineScope {
                    refs.map { usfm ->
                        async {
                            val parsed = BibleCanonMeta.parseUsfmReference(usfm) ?: return@async null
                            val passage = fetchSinglePassageText(bibleId, usfm)
                            val text = (passage as? YouVersionResult.Success)?.data?.second
                                ?: return@async null
                            if (text.isBlank()) return@async null
                            BibleVerseItem(
                                book = parsed.first,
                                chapter = parsed.second,
                                verse = parsed.third,
                                translations = mapOf(translationAbbr to text)
                            )
                        }
                    }.awaitAll().filterNotNull()
                }
                YouVersionResult.Success(verses)
            }
        }
    }

    private suspend fun executeBackendGet(relativePath: String): YouVersionResult<String> {
        val baseUrl = backendBaseUrlProvider().trim().trimEnd('/')
        if (!isConfigured()) {
            return YouVersionResult.Failure(
                errorType = YouVersionErrorType.MISSING_APP_KEY,
                title = "Bible Backend Not Configured",
                message = "Deploy the Firebase Cloud Functions Bible service and set its HTTPS URL."
            )
        }

        val token = authTokenProvider()
        if (token.isNullOrBlank()) {
            return YouVersionResult.Failure(
                errorType = YouVersionErrorType.INVALID_APP_KEY,
                title = "Sign In Required",
                message = "Sign in to Koinonia with Google to load licensed YouVersion translations."
            )
        }

        val url = baseUrl + relativePath
        val headers = mapOf(
            "Accept" to "application/json",
            "Authorization" to "Bearer $token"
        )

        val response = try {
            httpExecutor(url, headers)
        } catch (e: IOException) {
            return YouVersionResult.Failure(
                errorType = YouVersionErrorType.NETWORK_FAILURE,
                title = "Bible Backend Unreachable",
                message = "Could not reach Firebase Functions Bible service. Verify deployment and network connectivity, or read offline editions."
            )
        } catch (_: Exception) {
            return YouVersionResult.Failure(
                errorType = YouVersionErrorType.NETWORK_FAILURE,
                title = "Connection Error",
                message = "Unexpected error reaching the Firebase Functions Bible backend."
            )
        }

        return mapHttpResponse(response)
    }

    internal fun mapHttpResponse(response: HttpResponsePayload): YouVersionResult<String> {
        if (response.statusCode in 200..299) {
            return YouVersionResult.Success(response.body)
        }
        val parsedJson = runCatching { JSONObject(response.body) }.getOrNull()
        val errorCode = parsedJson?.optString("error").orEmpty()
        val apiMsg = parsedJson?.optString("message")?.ifBlank {
            parsedJson.optString("detail")
        }.orEmpty()

        return when {
            errorCode == "MISSING_APP_KEY" || response.statusCode == 503 -> YouVersionResult.Failure(
                errorType = YouVersionErrorType.MISSING_APP_KEY,
                title = "Server Secret Not Configured",
                message = apiMsg.ifBlank {
                    "Configure the YouVersion Platform secret in Firebase Cloud Functions and deploy the backend service."
                }
            )
            errorCode == "UNAUTHENTICATED" || errorCode == "INVALID_AUTH_TOKEN" -> YouVersionResult.Failure(
                errorType = YouVersionErrorType.INVALID_APP_KEY,
                title = "Session Expired",
                message = apiMsg.ifBlank { "Please sign in again to access licensed YouVersion Scripture." }
            )
            errorCode == "INVALID_APP_KEY" || response.statusCode == 401 -> YouVersionResult.Failure(
                errorType = YouVersionErrorType.INVALID_APP_KEY,
                title = "Invalid Server YouVersion Key",
                message = apiMsg.ifBlank { "The YouVersion key in Firebase Functions Secrets was rejected (HTTP 401)." }
            )
            errorCode == "MISSING_LICENSE" || response.statusCode == 403 -> YouVersionResult.Failure(
                errorType = YouVersionErrorType.MISSING_LICENSE,
                title = "Bible License Required",
                message = apiMsg.ifBlank { "Your YouVersion app is not licensed for this translation (HTTP 403). Accept the publisher license at platform.youversion.com." }
            )
            errorCode == "UNAVAILABLE_TRANSLATION_OR_PASSAGE" || response.statusCode == 404 || response.statusCode == 422 -> YouVersionResult.Failure(
                errorType = YouVersionErrorType.UNAVAILABLE_TRANSLATION,
                title = "Backend or Translation Unavailable",
                message = apiMsg.ifBlank { "The requested translation, passage, or Cloud Function endpoint was not found (HTTP ${response.statusCode})." }
            )
            errorCode == "RATE_LIMITED" || response.statusCode == 429 -> YouVersionResult.Failure(
                errorType = YouVersionErrorType.RATE_LIMITED,
                title = "Rate Limit Reached",
                message = apiMsg.ifBlank {
                    val waitHint = response.retryAfterSeconds?.let { " Retry in ${it}s." }.orEmpty()
                    "YouVersion API rate limit reached (HTTP 429).$waitHint"
                },
                retryAfterSeconds = response.retryAfterSeconds
            )
            else -> YouVersionResult.Failure(
                errorType = YouVersionErrorType.NETWORK_FAILURE,
                title = "Bible Backend Error (HTTP ${response.statusCode})",
                message = apiMsg.ifBlank { "Temporary service error from the YouVersion backend." }
            )
        }
    }

    internal fun parseBibleList(rawBody: String): YouVersionResult<List<YouVersionBibleVersion>> {
        return runCatching {
            val root = JSONObject(rawBody)
            val arr = root.optJSONArray("data") ?: return@runCatching emptyList()
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(parseBibleVersionObject(obj))
                }
            }.sortedBy { it.abbreviation }
        }.fold(
            onSuccess = { YouVersionResult.Success(it) },
            onFailure = {
                YouVersionResult.Failure(
                    YouVersionErrorType.NETWORK_FAILURE,
                    "Invalid Versions Payload",
                    "Unable to parse translations returned by the backend."
                )
            }
        )
    }

    private fun parseBibleVersionObject(obj: JSONObject): YouVersionBibleVersion {
        val abbr = obj.optString("localized_abbreviation")
            .ifBlank { obj.optString("abbreviation") }
            .trim()
            .uppercase()
        val title = obj.optString("localized_title")
            .ifBlank { obj.optString("title") }
            .trim()
        val copyright = obj.optString("copyright").takeIf { it.isNotBlank() && it != "null" }
        val promo = obj.optString("promotional_content").takeIf { it.isNotBlank() && it != "null" }
        val publisherName = obj.optString("publisher_name").takeIf { it.isNotBlank() && it != "null" }
        val publisherUrl = obj.optString("publisher_url").takeIf { it.isNotBlank() && it != "null" }

        val combinedLicenseText = listOfNotNull(copyright, promo, title).joinToString(" ").lowercase()
        val explicitApiFlag = obj.has("offline_permitted") && obj.optBoolean("offline_permitted", false)
        val isOpenPublicDomain = combinedLicenseText.contains("public domain") ||
            combinedLicenseText.contains("cc0") ||
            abbr in setOf("WEB", "BSB", "ASV", "YLT", "BBE", "DBY", "DRA")

        val offlinePermitted = explicitApiFlag || isOpenPublicDomain
        val offlineNote = obj.optString("offline_license_note").takeIf { it.isNotBlank() }
            ?: if (offlinePermitted) {
                "Offline storage permitted under open/public-domain license terms."
            } else {
                "Streaming only — offline download disabled unless your YouVersion publisher license explicitly authorizes local storage."
            }

        return YouVersionBibleVersion(
            id = obj.optInt("id"),
            abbreviation = abbr.ifBlank { "VER" },
            title = title.ifBlank { abbr },
            languageTag = obj.optString("language_tag", "en"),
            copyright = copyright,
            promotionalContent = promo,
            publisherName = publisherName,
            publisherUrl = publisherUrl,
            offlinePermitted = offlinePermitted,
            offlineLicenseNote = offlineNote
        )
    }

    private fun parseIndexResponse(rawBody: String): YouVersionResult<List<YouVersionBookMeta>> {
        return runCatching {
            val root = JSONObject(rawBody)
            val booksArr = root.optJSONArray("books") ?: return@runCatching emptyList()
            buildList {
                for (i in 0 until booksArr.length()) {
                    val b = booksArr.optJSONObject(i) ?: continue
                    val chaptersArr = b.optJSONArray("chapters")
                    add(
                        YouVersionBookMeta(
                            id = b.optString("id"),
                            title = b.optString("title"),
                            fullTitle = b.optString("full_title", b.optString("title")),
                            canon = b.optString("canon", "old_testament"),
                            chapterCount = chaptersArr?.length() ?: 1
                        )
                    )
                }
            }
        }.fold(
            onSuccess = { YouVersionResult.Success(it) },
            onFailure = {
                YouVersionResult.Failure(
                    YouVersionErrorType.NETWORK_FAILURE,
                    "Invalid Bible Index",
                    "Could not parse books and chapters index."
                )
            }
        )
    }

    internal fun parseHtmlChapterVerses(
        rawBody: String,
        bookName: String,
        chapterNumber: Int,
        translationCode: String
    ): List<BibleVerseItem> {
        val obj = runCatching { JSONObject(rawBody) }.getOrNull() ?: return emptyList()
        val html = obj.optString("content", "")
        if (html.isBlank()) return emptyList()

        val labelPattern = Regex("""<span[^>]*class="[^"]*yv-vlbl[^"]*"[^>]*>(\d+)</span>""", RegexOption.IGNORE_CASE)
        val matches = labelPattern.findAll(html).toList()
        if (matches.isEmpty()) return emptyList()

        val verses = mutableListOf<BibleVerseItem>()
        for (i in matches.indices) {
            val verseNum = matches[i].groupValues[1].toIntOrNull() ?: continue
            val contentStart = matches[i].range.last + 1
            val contentEnd = if (i + 1 < matches.size) matches[i + 1].range.first else html.length
            val rawChunk = html.substring(contentStart, contentEnd)
            val cleaned = stripHtmlAndNormalize(rawChunk)
            if (cleaned.isNotEmpty()) {
                verses.add(
                    BibleVerseItem(
                        book = bookName,
                        chapter = chapterNumber,
                        verse = verseNum,
                        translations = mapOf(translationCode to cleaned)
                    )
                )
            }
        }
        return verses
    }

    internal fun parsePlainTextChapterVerses(
        rawBody: String,
        bookName: String,
        chapterNumber: Int,
        translationCode: String
    ): List<BibleVerseItem> {
        val obj = runCatching { JSONObject(rawBody) }.getOrNull() ?: return emptyList()
        val content = obj.optString("content", "").trim()
        if (content.isBlank()) return emptyList()

        val markerRegex = Regex("""(?:\[(\d{1,3})]|(?:^|\n)(\d{1,3}))\s+""")
        val matches = markerRegex.findAll(content).toList()
        if (matches.isNotEmpty()) {
            val items = mutableListOf<BibleVerseItem>()
            for (i in matches.indices) {
                val verseNum = (matches[i].groupValues[1].ifBlank { matches[i].groupValues[2] }).toIntOrNull() ?: continue
                val start = matches[i].range.last + 1
                val end = if (i + 1 < matches.size) matches[i + 1].range.first else content.length
                val text = content.substring(start, end).replace(Regex("\\s+"), " ").trim()
                if (text.isNotEmpty()) {
                    items.add(
                        BibleVerseItem(
                            book = bookName,
                            chapter = chapterNumber,
                            verse = verseNum,
                            translations = mapOf(translationCode.ifBlank { "YV" } to text)
                        )
                    )
                }
            }
            if (items.isNotEmpty()) return items
        }

        return listOf(
            BibleVerseItem(
                book = bookName,
                chapter = chapterNumber,
                verse = 1,
                translations = mapOf(translationCode to content.replace(Regex("\\s+"), " "))
            )
        )
    }

    private fun parseSearchVerseReferences(rawBody: String): List<String> {
        val root = runCatching { JSONObject(rawBody) }.getOrNull() ?: return emptyList()
        val data = root.optJSONArray("data") ?: root.optJSONArray("results") ?: return emptyList()
        return buildList {
            for (i in 0 until data.length()) {
                val item = data.opt(i)
                when (item) {
                    is String -> add(item)
                    is JSONObject -> {
                        val ref = item.optString("passage_id")
                            .ifBlank { item.optString("reference") }
                            .ifBlank { item.optString("usfm") }
                            .ifBlank { item.optString("id") }
                        if (ref.isNotBlank()) add(ref)
                    }
                }
            }
        }
    }

    private fun stripHtmlAndNormalize(html: String): String {
        return html
            .replace(Regex("<sup[^>]*>.*?</sup>", RegexOption.DOT_MATCHES_ALL), "")
            .replace(Regex("<[^>]+>"), " ")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&ldquo;", "\"")
            .replace("&rdquo;", "\"")
            .replace("&lsquo;", "'")
            .replace("&rsquo;", "'")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}
