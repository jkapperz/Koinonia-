package com.example.data.local

import android.content.Context
import com.example.data.remote.YouVersionApiClient
import com.example.data.remote.YouVersionResult
import com.example.model.BibleChapter
import com.example.model.BibleTranslation
import com.example.model.BibleVerseItem
import com.example.model.OfflinePackStatus
import com.example.model.YouVersionBibleVersion
import com.example.model.YouVersionErrorType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

sealed interface ChapterLoadResult {
    data class Loaded(val chapter: BibleChapter) : ChapterLoadResult
    data class OfflineUnavailable(
        val book: String,
        val chapterNumber: Int,
        val reason: String,
        val nearestBundledChapter: Int?
    ) : ChapterLoadResult
    data class ApiError(
        val errorType: YouVersionErrorType,
        val title: String,
        val message: String,
        val book: String,
        val chapterNumber: Int,
        val retryAfterSeconds: Int? = null
    ) : ChapterLoadResult
}

class OfflineBibleRepository(
    private val context: Context?,
    private val youVersionClient: YouVersionApiClient = YouVersionApiClient(),
    private val customCacheRoot: File? = null
) {

    internal constructor(cacheRootDir: File, youVersionClient: YouVersionApiClient) : this(
        context = null,
        youVersionClient = youVersionClient,
        customCacheRoot = cacheRootDir
    )

    private val cacheRoot: File
        get() = (customCacheRoot ?: File(requireNotNull(context).filesDir, "offline_bibles")).apply {
            if (!exists()) mkdirs()
        }

    private fun chapterFile(cacheKey: String, book: String, chapter: Int): File {
        val dir = File(cacheRoot, cacheKey.uppercase()).apply {
            if (!exists()) mkdirs()
        }
        val safeBook = book.lowercase().replace(" ", "_")
        return File(dir, "${safeBook}_$chapter.json")
    }

    suspend fun loadChapter(
        book: String,
        chapterNumber: Int,
        translationCode: String,
        offlineModeOnly: Boolean,
        activeYouVersionVersion: YouVersionBibleVersion? = null
    ): ChapterLoadResult = withContext(Dispatchers.IO) {
        val meta = BibleCanonMeta.all66Books.firstOrNull { it.name.equals(book, ignoreCase = true) }
        val canonicalBook = meta?.name ?: book
        val nearestBundled = BibleCorpus.chapters
            .firstOrNull { it.book.equals(canonicalBook, ignoreCase = true) }
            ?.chapter

        // 1. If a licensed YouVersion version is selected, use YouVersion API + license-enforced cache
        if (activeYouVersionVersion != null) {
            val yvCacheKey = "YV_${activeYouVersionVersion.id}"
            if (activeYouVersionVersion.offlinePermitted) {
                val cachedYv = readCachedChapter(
                    book = canonicalBook,
                    chapterNumber = chapterNumber,
                    translationCode = activeYouVersionVersion.abbreviation,
                    cacheKey = yvCacheKey,
                    versionMeta = activeYouVersionVersion
                )
                if (cachedYv != null) {
                    return@withContext ChapterLoadResult.Loaded(cachedYv)
                }
            }

            if (offlineModeOnly) {
                val reason = if (!activeYouVersionVersion.offlinePermitted) {
                    "${activeYouVersionVersion.abbreviation} (${activeYouVersionVersion.title}) is streaming-only under its publisher license and cannot be stored for Offline Mode. Disable Offline Mode or switch to an open-license edition."
                } else {
                    "Offline Reading Mode is enabled and $canonicalBook $chapterNumber (${activeYouVersionVersion.abbreviation}) is not downloaded yet."
                }
                return@withContext ChapterLoadResult.OfflineUnavailable(
                    book = canonicalBook,
                    chapterNumber = chapterNumber,
                    reason = reason,
                    nearestBundledChapter = nearestBundled
                )
            }

            return@withContext when (
                val apiResult = youVersionClient.fetchChapter(
                    bibleId = activeYouVersionVersion.id,
                    translationAbbr = activeYouVersionVersion.abbreviation,
                    bookName = canonicalBook,
                    chapterNumber = chapterNumber,
                    versionMeta = activeYouVersionVersion
                )
            ) {
                is YouVersionResult.Success -> {
                    val loadedChapter = apiResult.data
                    // Only cache locally if the publisher license explicitly allows offline storage
                    if (activeYouVersionVersion.offlinePermitted) {
                        writeCachedChapter(yvCacheKey, loadedChapter, activeYouVersionVersion)
                        ChapterLoadResult.Loaded(loadedChapter.copy(isDownloadedLocal = true))
                    } else {
                        ChapterLoadResult.Loaded(loadedChapter.copy(isDownloadedLocal = false))
                    }
                }
                is YouVersionResult.Failure -> ChapterLoadResult.ApiError(
                    errorType = apiResult.errorType,
                    title = apiResult.title,
                    message = apiResult.message,
                    book = canonicalBook,
                    chapterNumber = chapterNumber,
                    retryAfterSeconds = apiResult.retryAfterSeconds
                )
            }
        }

        // 2. Fallback to bundled open-license offline corpus
        val bundled = BibleCorpus.findBundledChapter(canonicalBook, chapterNumber)
        if (bundled != null) {
            val fallbackTr = BibleTranslation.entries.firstOrNull { it.code == translationCode } ?: BibleTranslation.WEB
            return@withContext ChapterLoadResult.Loaded(
                bundled.copy(
                    isOfflineBundled = true,
                    isDownloadedLocal = true,
                    translationCode = fallbackTr.code,
                    copyrightAttribution = fallbackTr.licenseSummary,
                    publisherName = fallbackTr.attribution,
                    offlinePermitted = true,
                    isFromYouVersionApi = false
                )
            )
        }

        // 3. Check local downloaded public-domain cache
        val localCached = readCachedChapter(canonicalBook, chapterNumber, translationCode, translationCode, null)
        if (localCached != null) {
            return@withContext ChapterLoadResult.Loaded(localCached)
        }

        if (offlineModeOnly) {
            return@withContext ChapterLoadResult.OfflineUnavailable(
                book = canonicalBook,
                chapterNumber = chapterNumber,
                reason = "Offline Reading Mode is enabled and $canonicalBook $chapterNumber ($translationCode) has not been downloaded yet.",
                nearestBundledChapter = nearestBundled
            )
        }

        val fetched = fetchAndCachePublicDomainChapter(
            book = canonicalBook,
            chapterNumber = chapterNumber,
            translationCode = translationCode,
            summary = meta?.themeSummary ?: "Scripture reading from $canonicalBook $chapterNumber"
        )
        if (fetched != null) {
            ChapterLoadResult.Loaded(fetched)
        } else {
            ChapterLoadResult.OfflineUnavailable(
                book = canonicalBook,
                chapterNumber = chapterNumber,
                reason = "Unable to download $canonicalBook $chapterNumber ($translationCode). Check connection or read an offline chapter.",
                nearestBundledChapter = nearestBundled
            )
        }
    }

    suspend fun downloadBookForOffline(
        book: String,
        translationCode: String,
        youVersionVersion: YouVersionBibleVersion? = null,
        maxChaptersPerBatch: Int = 10,
        onProgress: (Int, Int) -> Unit = { _, _ -> }
    ): Pair<Int, String?> = withContext(Dispatchers.IO) {
        if (youVersionVersion != null && !youVersionVersion.offlinePermitted) {
            return@withContext 0 to youVersionVersion.offlineLicenseNote
        }

        val meta = BibleCanonMeta.all66Books.firstOrNull { it.name.equals(book, ignoreCase = true) }
            ?: return@withContext 0 to "Unknown book"
        val chaptersToFetch = (1..meta.totalChapters).take(maxChaptersPerBatch)
        var downloadedCount = 0

        if (youVersionVersion != null) {
            val cacheKey = "YV_${youVersionVersion.id}"
            chaptersToFetch.forEachIndexed { index, ch ->
                onProgress(index + 1, chaptersToFetch.size)
                if (chapterFile(cacheKey, meta.name, ch).exists()) {
                    downloadedCount++
                } else {
                    val res = youVersionClient.fetchChapter(
                        bibleId = youVersionVersion.id,
                        translationAbbr = youVersionVersion.abbreviation,
                        bookName = meta.name,
                        chapterNumber = ch,
                        versionMeta = youVersionVersion
                    )
                    if (res is YouVersionResult.Success) {
                        writeCachedChapter(cacheKey, res.data, youVersionVersion)
                        downloadedCount++
                    }
                }
            }
            return@withContext downloadedCount to null
        }

        chaptersToFetch.forEachIndexed { index, ch ->
            onProgress(index + 1, chaptersToFetch.size)
            val alreadyLocal = BibleCorpus.findBundledChapter(meta.name, ch) != null ||
                chapterFile(translationCode, meta.name, ch).exists()
            if (alreadyLocal) {
                downloadedCount++
            } else {
                val res = fetchAndCachePublicDomainChapter(meta.name, ch, translationCode, meta.themeSummary)
                if (res != null) downloadedCount++
            }
        }
        downloadedCount to null
    }

    suspend fun downloadEssentialPackForTranslation(
        translationCode: String,
        youVersionVersion: YouVersionBibleVersion? = null,
        onProgress: (Int, Int) -> Unit = { _, _ -> }
    ): Pair<Int, String?> = withContext(Dispatchers.IO) {
        if (youVersionVersion != null && !youVersionVersion.offlinePermitted) {
            return@withContext 0 to youVersionVersion.offlineLicenseNote
        }

        val targets = BibleCanonMeta.all66Books.map { meta -> meta.name to 1 }
        var success = 0

        if (youVersionVersion != null) {
            val cacheKey = "YV_${youVersionVersion.id}"
            targets.forEachIndexed { idx, (bookName, ch) ->
                onProgress(idx + 1, targets.size)
                if (chapterFile(cacheKey, bookName, ch).exists()) {
                    success++
                } else {
                    val res = youVersionClient.fetchChapter(
                        bibleId = youVersionVersion.id,
                        translationAbbr = youVersionVersion.abbreviation,
                        bookName = bookName,
                        chapterNumber = ch,
                        versionMeta = youVersionVersion
                    )
                    if (res is YouVersionResult.Success) {
                        writeCachedChapter(cacheKey, res.data, youVersionVersion)
                        success++
                    }
                }
            }
            return@withContext success to null
        }

        targets.forEachIndexed { idx, (bookName, ch) ->
            onProgress(idx + 1, targets.size)
            val alreadyLocal = BibleCorpus.findBundledChapter(bookName, ch) != null ||
                chapterFile(translationCode, bookName, ch).exists()
            if (alreadyLocal) {
                success++
            } else {
                val summary = BibleCanonMeta.all66Books.firstOrNull { it.name == bookName }?.themeSummary.orEmpty()
                if (fetchAndCachePublicDomainChapter(bookName, ch, translationCode, summary) != null) {
                    success++
                }
            }
        }
        success to null
    }

    suspend fun clearDownloadedTranslation(cacheKeyOrCode: String) = withContext(Dispatchers.IO) {
        val dir = File(cacheRoot, cacheKeyOrCode.uppercase())
        if (dir.exists()) {
            dir.deleteRecursively()
        }
    }

    suspend fun getOfflinePackStatuses(
        youVersionVersions: List<YouVersionBibleVersion> = emptyList()
    ): List<OfflinePackStatus> = withContext(Dispatchers.IO) {
        val bundledCount = BibleCorpus.chapters.size
        val yvPacks = youVersionVersions.map { yv ->
            val dir = File(cacheRoot, "YV_${yv.id}")
            val files = dir.listFiles()?.filter { it.isFile && it.extension == "json" }.orEmpty()
            OfflinePackStatus(
                translation = BibleTranslation.entries.firstOrNull { it.code.equals(yv.abbreviation, ignoreCase = true) },
                code = yv.abbreviation,
                fullName = yv.title,
                licenseSummary = yv.displayCopyright,
                attribution = yv.publisherName ?: yv.abbreviation,
                publisherName = yv.publisherName,
                youVersionBibleId = yv.id,
                offlinePermitted = yv.offlinePermitted,
                offlineRestrictionReason = if (yv.offlinePermitted) null else yv.offlineLicenseNote,
                bundledChaptersCount = 0,
                downloadedChaptersCount = files.size,
                storageBytes = files.sumOf { it.length() }
            )
        }

        val publicDomainPacks = BibleTranslation.entries.map { tr ->
            val dir = File(cacheRoot, tr.code)
            val files = dir.listFiles()?.filter { it.isFile && it.extension == "json" }.orEmpty()
            OfflinePackStatus(
                translation = tr,
                code = tr.code,
                fullName = tr.fullName,
                licenseSummary = tr.licenseSummary,
                attribution = tr.attribution,
                publisherName = tr.attribution,
                youVersionBibleId = null,
                offlinePermitted = true,
                offlineRestrictionReason = null,
                bundledChaptersCount = bundledCount,
                downloadedChaptersCount = files.size,
                storageBytes = files.sumOf { it.length() }
            )
        }

        yvPacks + publicDomainPacks
    }

    suspend fun searchScripture(
        query: String,
        translationCode: String,
        testamentFilter: String = "All",
        offlineModeOnly: Boolean = false,
        activeYouVersionVersion: YouVersionBibleVersion? = null
    ): Pair<List<BibleVerseItem>, String?> = withContext(Dispatchers.IO) {
        val q = query.trim()
        if (q.isEmpty()) return@withContext emptyList<BibleVerseItem>() to null

        var apiSearchNote: String? = null
        val yvResults = if (activeYouVersionVersion != null && !offlineModeOnly && q.length >= 2) {
            when (
                val apiSearch = youVersionClient.searchScripture(
                    bibleId = activeYouVersionVersion.id,
                    translationAbbr = activeYouVersionVersion.abbreviation,
                    query = q,
                    testamentFilter = testamentFilter
                )
            ) {
                is YouVersionResult.Success -> apiSearch.data
                is YouVersionResult.Failure -> {
                    apiSearchNote = apiSearch.message
                    emptyList()
                }
            }
        } else {
            emptyList()
        }

        val localResults = searchOfflineAndBundled(
            query = q,
            translationCode = translationCode,
            testamentFilter = testamentFilter,
            youVersionId = activeYouVersionVersion?.id
        )

        val merged = (yvResults + localResults).distinctBy { it.verseKey }.take(80)
        merged to apiSearchNote
    }

    suspend fun searchOfflineAndBundled(
        query: String,
        translationCode: String,
        testamentFilter: String = "All",
        youVersionId: Int? = null
    ): List<BibleVerseItem> = withContext(Dispatchers.IO) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return@withContext emptyList()

        val allowedBooks = BibleCanonMeta.all66Books
            .filter { testamentFilter == "All" || it.testament == testamentFilter }
            .map { it.name }
            .toSet()

        val bundledMatches = BibleCorpus.chapters
            .filter { it.book in allowedBooks }
            .flatMap { it.verses }
            .filter { verse ->
                verse.textFor(translationCode).lowercase().contains(q) ||
                    verse.reference.lowercase().contains(q) ||
                    verse.book.lowercase().contains(q)
            }

        val cacheFolderName = youVersionId?.let { "YV_$it" } ?: translationCode.uppercase()
        val dir = File(cacheRoot, cacheFolderName)
        val cachedMatches = mutableListOf<BibleVerseItem>()
        if (dir.exists()) {
            dir.listFiles()?.filter { it.isFile && it.extension == "json" }?.forEach { file ->
                val chap = parseChapterJson(file.readText(), translationCode, null)
                if (chap != null && chap.book in allowedBooks) {
                    chap.verses.filterTo(cachedMatches) { verse ->
                        verse.textFor(translationCode).lowercase().contains(q) ||
                            verse.reference.lowercase().contains(q) ||
                            verse.book.lowercase().contains(q)
                    }
                }
            }
        }

        (bundledMatches + cachedMatches)
            .distinctBy { it.verseKey }
            .take(80)
    }

    private fun readCachedChapter(
        book: String,
        chapterNumber: Int,
        translationCode: String,
        cacheKey: String,
        versionMeta: YouVersionBibleVersion?
    ): BibleChapter? {
        val file = chapterFile(cacheKey, book, chapterNumber)
        if (!file.exists()) return null
        return runCatching { parseChapterJson(file.readText(), translationCode, versionMeta) }.getOrNull()
    }

    private fun writeCachedChapter(
        cacheKey: String,
        chapter: BibleChapter,
        versionMeta: YouVersionBibleVersion
    ) {
        if (!versionMeta.offlinePermitted) return
        val storedArr = JSONArray()
        chapter.verses.forEach { v ->
            storedArr.put(JSONObject().apply {
                put("verse", v.verse)
                put("text", v.textFor(versionMeta.abbreviation))
            })
        }
        val payload = JSONObject().apply {
            put("book", chapter.book)
            put("chapter", chapter.chapter)
            put("translation", versionMeta.abbreviation)
            put("summary", chapter.summary)
            put("copyright", versionMeta.displayCopyright)
            put("publisher", versionMeta.publisherName ?: "")
            put("publisherUrl", versionMeta.publisherUrl ?: "")
            put("youVersionId", versionMeta.id)
            put("verses", storedArr)
        }
        chapterFile(cacheKey, chapter.book, chapter.chapter).writeText(payload.toString())
    }

    private fun parseChapterJson(
        rawJson: String,
        translationCode: String,
        versionMeta: YouVersionBibleVersion?
    ): BibleChapter? {
        return runCatching {
            val obj = JSONObject(rawJson)
            val book = obj.getString("book")
            val chapterNum = obj.getInt("chapter")
            val summary = obj.optString("summary", "Scripture from $book $chapterNum")
            val arr = obj.getJSONArray("verses")
            val code = obj.optString("translation", translationCode).ifBlank { translationCode }
            val verses = buildList {
                for (i in 0 until arr.length()) {
                    val vObj = arr.getJSONObject(i)
                    val verseNum = vObj.getInt("verse")
                    val text = vObj.getString("text").trim()
                    add(
                        BibleVerseItem(
                            book = book,
                            chapter = chapterNum,
                            verse = verseNum,
                            translations = mapOf(code to text)
                        )
                    )
                }
            }
            if (verses.isEmpty()) null
            else BibleChapter(
                book = book,
                chapter = chapterNum,
                summary = summary,
                verses = verses,
                isOfflineBundled = false,
                isDownloadedLocal = true,
                translationCode = code,
                copyrightAttribution = obj.optString("copyright").takeIf { it.isNotBlank() }
                    ?: versionMeta?.displayCopyright,
                publisherName = obj.optString("publisher").takeIf { it.isNotBlank() }
                    ?: versionMeta?.publisherName,
                publisherUrl = obj.optString("publisherUrl").takeIf { it.isNotBlank() }
                    ?: versionMeta?.publisherUrl,
                offlinePermitted = versionMeta?.offlinePermitted ?: true,
                isFromYouVersionApi = obj.optInt("youVersionId", 0) > 0
            )
        }.getOrNull()
    }

    private fun fetchAndCachePublicDomainChapter(
        book: String,
        chapterNumber: Int,
        translationCode: String,
        summary: String
    ): BibleChapter? {
        val tr = BibleTranslation.entries.firstOrNull { it.code == translationCode } ?: BibleTranslation.WEB
        val queryParam = URLEncoder.encode("$book $chapterNumber", "UTF-8")
        val endpoint = "https://bible-api.com/$queryParam?translation=${tr.apiTranslationSlug}"
        return runCatching {
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
                requestMethod = "GET"
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                conn.disconnect()
                return null
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()

            val json = JSONObject(body)
            val versesArr = json.optJSONArray("verses") ?: return null
            val storedArr = JSONArray()
            val verseItems = mutableListOf<BibleVerseItem>()
            for (i in 0 until versesArr.length()) {
                val item = versesArr.getJSONObject(i)
                val vNum = item.optInt("verse", i + 1)
                val vText = item.optString("text", "")
                    .replace("\n", " ")
                    .replace(Regex("\\s+"), " ")
                    .trim()
                if (vText.isNotEmpty()) {
                    storedArr.put(JSONObject().apply {
                        put("verse", vNum)
                        put("text", vText)
                    })
                    verseItems.add(
                        BibleVerseItem(
                            book = book,
                            chapter = chapterNumber,
                            verse = vNum,
                            translations = mapOf(translationCode to vText)
                        )
                    )
                }
            }
            if (verseItems.isEmpty()) return null

            val payload = JSONObject().apply {
                put("book", book)
                put("chapter", chapterNumber)
                put("translation", translationCode)
                put("summary", summary)
                put("copyright", tr.licenseSummary)
                put("publisher", tr.attribution)
                put("verses", storedArr)
            }
            chapterFile(translationCode, book, chapterNumber).writeText(payload.toString())

            BibleChapter(
                book = book,
                chapter = chapterNumber,
                summary = summary,
                verses = verseItems,
                isOfflineBundled = false,
                isDownloadedLocal = true,
                translationCode = translationCode,
                copyrightAttribution = tr.licenseSummary,
                publisherName = tr.attribution,
                offlinePermitted = true,
                isFromYouVersionApi = false
            )
        }.getOrNull()
    }
}
