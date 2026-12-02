package com.example.model

enum class BibleTranslation(
    val code: String,
    val fullName: String,
    val year: String,
    val style: String,
    val licenseSummary: String,
    val attribution: String,
    val apiTranslationSlug: String
) {
    WEB(
        code = "WEB",
        fullName = "World English Bible",
        year = "1997",
        style = "Modern • Clear Everyday English",
        licenseSummary = "Public Domain (No copyright restrictions; free for offline reading & sharing)",
        attribution = "eBible.org • Public Domain",
        apiTranslationSlug = "web"
    ),
    BSB(
        code = "BSB",
        fullName = "Berean Standard Bible",
        year = "2023",
        style = "Modern • Balanced & Readable",
        licenseSummary = "Public Domain Dedication (CC0 / Free worldwide non-commercial & ministry use)",
        attribution = "Berean Bible • Public Domain",
        apiTranslationSlug = "web"
    ),
    KJV(
        code = "KJV",
        fullName = "King James Version",
        year = "1769",
        style = "Classic • Historic Literary",
        licenseSummary = "Public Domain worldwide (1769 Oxford Standard Edition)",
        attribution = "Authorized 1769 Edition • Public Domain",
        apiTranslationSlug = "kjv"
    ),
    ASV(
        code = "ASV",
        fullName = "American Standard Version",
        year = "1901",
        style = "Study • Formal Literal",
        licenseSummary = "Public Domain (1901 Standard Edition; open offline study)",
        attribution = "1901 Edition • Public Domain",
        apiTranslationSlug = "asv"
    ),
    BBE(
        code = "BBE",
        fullName = "Bible in Basic English",
        year = "1965",
        style = "Simple • Easy Vocabulary",
        licenseSummary = "Public Domain (Basic English 1,000-word vocabulary text)",
        attribution = "1965 Basic English • Public Domain",
        apiTranslationSlug = "bbe"
    ),
    YLT(
        code = "YLT",
        fullName = "Young's Literal Translation",
        year = "1898",
        style = "Literal • Original Verb Tenses",
        licenseSummary = "Public Domain (Robert Young 1898 Revised Edition)",
        attribution = "Robert Young (1898) • Public Domain",
        apiTranslationSlug = "ylt"
    ),
    DBY(
        code = "DBY",
        fullName = "Darby Bible Translation",
        year = "1890",
        style = "Study • Grammatical Literal",
        licenseSummary = "Public Domain (John Nelson Darby 1890 Translation)",
        attribution = "J.N. Darby (1890) • Public Domain",
        apiTranslationSlug = "darby"
    ),
    DRA(
        code = "DRA",
        fullName = "Douay-Rheims Bible",
        year = "1899",
        style = "Classic • Traditional Liturgical",
        licenseSummary = "Public Domain (Challoner 1899 American Edition)",
        attribution = "Challoner Revision • Public Domain",
        apiTranslationSlug = "dra"
    )
}

data class BibleVerseItem(
    val book: String,
    val chapter: Int,
    val verse: Int,
    val translations: Map<String, String>
) {
    fun textFor(translationCode: String): String =
        translations[translationCode] ?: translations["WEB"] ?: translations.values.firstOrNull().orEmpty()

    val verseKey: String get() = "${book.replace(" ", "_")}_${chapter}_$verse"
    val reference: String get() = "$book $chapter:$verse"
}

enum class YouVersionErrorType {
    MISSING_APP_KEY,
    INVALID_APP_KEY,
    MISSING_LICENSE,
    UNAVAILABLE_TRANSLATION,
    RATE_LIMITED,
    NETWORK_FAILURE
}

data class YouVersionBibleVersion(
    val id: Int,
    val abbreviation: String,
    val title: String,
    val languageTag: String = "en",
    val copyright: String? = null,
    val promotionalContent: String? = null,
    val publisherName: String? = null,
    val publisherUrl: String? = null,
    val offlinePermitted: Boolean = false,
    val offlineLicenseNote: String = ""
) {
    val displayCopyright: String
        get() = copyright?.takeIf { it.isNotBlank() }
            ?: promotionalContent?.takeIf { it.isNotBlank() }
            ?: publisherName?.let { "Published by $it" }
            ?: "Licensed via YouVersion Platform"
}

sealed interface YouVersionConnectionState {
    data object Idle : YouVersionConnectionState
    data object Loading : YouVersionConnectionState
    data class Connected(
        val versions: List<YouVersionBibleVersion>,
        val usingServerProxy: Boolean
    ) : YouVersionConnectionState
    data class Disconnected(
        val errorType: YouVersionErrorType,
        val title: String,
        val message: String,
        val retryAfterSeconds: Int? = null
    ) : YouVersionConnectionState
}

data class YouVersionBookMeta(
    val id: String,
    val title: String,
    val fullTitle: String,
    val canon: String,
    val chapterCount: Int
)

data class BibleChapter(
    val book: String,
    val chapter: Int,
    val summary: String,
    val verses: List<BibleVerseItem>,
    val isOfflineBundled: Boolean = true,
    val isDownloadedLocal: Boolean = false,
    val translationCode: String = BibleTranslation.WEB.code,
    val copyrightAttribution: String? = null,
    val publisherName: String? = null,
    val publisherUrl: String? = null,
    val promotionalContent: String? = null,
    val offlinePermitted: Boolean = true,
    val isFromYouVersionApi: Boolean = false
)

data class BibleBookInfo(
    val number: Int,
    val name: String,
    val testament: String,
    val totalChapters: Int,
    val bundledChapters: List<Int>,
    val themeSummary: String,
    val usfmId: String = ""
) {
    val chapters: List<Int> get() = (1..totalChapters).toList()
}

data class OfflinePackStatus(
    val translation: BibleTranslation? = null,
    val code: String = translation?.code.orEmpty(),
    val fullName: String = translation?.fullName.orEmpty(),
    val licenseSummary: String = translation?.licenseSummary.orEmpty(),
    val attribution: String = translation?.attribution.orEmpty(),
    val publisherName: String? = null,
    val youVersionBibleId: Int? = null,
    val offlinePermitted: Boolean = true,
    val offlineRestrictionReason: String? = null,
    val bundledChaptersCount: Int,
    val downloadedChaptersCount: Int,
    val storageBytes: Long,
    val isDownloading: Boolean = false
)

data class ReadingPlanDay(
    val dayNumber: Int,
    val title: String,
    val devotional: String,
    val book: String,
    val chapter: Int,
    val focusVerse: Int
)

data class ReadingPlan(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val days: List<ReadingPlanDay>
)

enum class ReaderThemeMode(val key: String, val label: String) {
    PARCHMENT("parchment", "Warm Parchment"),
    PURE_LIGHT("light", "Crisp White"),
    SEPIA("sepia", "Classic Sepia"),
    VESPERS("vespers", "Midnight Vespers")
}

data class ReaderSettings(
    val translation: String = BibleTranslation.WEB.code,
    val selectedYouVersionBibleId: Int = 0,
    val fontSizeSp: Float = 18f,
    val serifFont: Boolean = true,
    val lineSpacingMultiplier: Float = 1.55f,
    val readerTheme: String = ReaderThemeMode.PARCHMENT.key,
    val offlineModeOnly: Boolean = false,
    val dailyVerseReminderEnabled: Boolean = true,
    val prayerReminderEnabled: Boolean = true,
    val eventReminderEnabled: Boolean = true,
    val reminderHour: Int = 7,
    val reminderMinute: Int = 30
)
