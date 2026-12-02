package com.example.data.local

import com.example.model.BibleVerseItem

internal data class CanonBookMeta(
    val number: Int,
    val name: String,
    val testament: String,
    val totalChapters: Int,
    val themeSummary: String
)

internal fun bibleVerse(
    book: String,
    chapter: Int,
    verse: Int,
    web: String,
    bsb: String,
    kjv: String,
    asv: String,
    bbe: String,
    ylt: String,
    dby: String,
    dra: String
): BibleVerseItem = BibleVerseItem(
    book = book,
    chapter = chapter,
    verse = verse,
    translations = mapOf(
        "WEB" to web,
        "BSB" to bsb,
        "KJV" to kjv,
        "ASV" to asv,
        "BBE" to bbe,
        "YLT" to ylt,
        "DBY" to dby,
        "DRA" to dra
    )
)

internal object BibleCanonMeta {
    val all66Books: List<CanonBookMeta> = listOf(
        // Old Testament (39 books)
        CanonBookMeta(1, "Genesis", "Old Testament", 50, "Creation, the Fall, and God's covenant promises to Abraham, Isaac, and Jacob."),
        CanonBookMeta(2, "Exodus", "Old Testament", 40, "Deliverance from Egypt, the Passover, and the covenant at Mount Sinai."),
        CanonBookMeta(3, "Leviticus", "Old Testament", 27, "Holiness, atonement, and worship in the presence of a holy God."),
        CanonBookMeta(4, "Numbers", "Old Testament", 36, "Israel's wilderness journey, God's faithfulness, and the priestly blessing."),
        CanonBookMeta(5, "Deuteronomy", "Old Testament", 34, "Moses' final call to love the Lord with all your heart, soul, and strength."),
        CanonBookMeta(6, "Joshua", "Old Testament", 24, "Courageous faith in entering the Promised Land and choosing to serve the Lord."),
        CanonBookMeta(7, "Judges", "Old Testament", 21, "God's mercy raising deliverers when Israel turns back to Him."),
        CanonBookMeta(8, "Ruth", "Old Testament", 4, "Loyal love, redemption, and providence uniting Ruth into David's lineage."),
        CanonBookMeta(9, "1 Samuel", "Old Testament", 31, "Samuel's prophetic call and God looking upon the heart to anoint David."),
        CanonBookMeta(10, "2 Samuel", "Old Testament", 24, "David's reign and God's everlasting covenant promise."),
        CanonBookMeta(11, "1 Kings", "Old Testament", 22, "Solomon's wisdom, the Temple, and Elijah's stand for the true God."),
        CanonBookMeta(12, "2 Kings", "Old Testament", 25, "Prophetic ministry of Elisha and the call to faithfulness amidst exile."),
        CanonBookMeta(13, "1 Chronicles", "Old Testament", 29, "Worship, thanksgiving, and David's prayer before the Lord."),
        CanonBookMeta(14, "2 Chronicles", "Old Testament", 36, "God's promise to hear and heal a humble, praying people."),
        CanonBookMeta(15, "Ezra", "Old Testament", 10, "Returning from exile to rebuild the temple and study God's Law."),
        CanonBookMeta(16, "Nehemiah", "Old Testament", 13, "Rebuilding Jerusalem's walls with prayer and the joy of the Lord."),
        CanonBookMeta(17, "Esther", "Old Testament", 10, "Providential courage 'for such a time as this' to preserve God's people."),
        CanonBookMeta(18, "Job", "Old Testament", 42, "Persevering faith through suffering and the majesty of the Redeemer."),
        CanonBookMeta(19, "Psalms", "Old Testament", 150, "Songs of praise, lament, trust, and thanksgiving across every season."),
        CanonBookMeta(20, "Proverbs", "Old Testament", 31, "Godly wisdom for daily decisions, speech, and trusting the Lord."),
        CanonBookMeta(21, "Ecclesiastes", "Old Testament", 12, "Every season under heaven and finding lasting purpose in fearing God."),
        CanonBookMeta(22, "Song of Solomon", "Old Testament", 8, "Poetry celebrating covenant love stronger than death."),
        CanonBookMeta(23, "Isaiah", "Old Testament", 66, "God's holiness, renewed strength, and the promised Suffering Servant."),
        CanonBookMeta(24, "Jeremiah", "Old Testament", 52, "Plans of hope and the promise of a New Covenant written on the heart."),
        CanonBookMeta(25, "Lamentations", "Old Testament", 5, "Great is God's faithfulness, with mercies new every morning."),
        CanonBookMeta(26, "Ezekiel", "Old Testament", 48, "A new heart and a new Spirit, and dry bones brought back to life."),
        CanonBookMeta(27, "Daniel", "Old Testament", 12, "Steadfast prayer and faith under pressure in Babylon."),
        CanonBookMeta(28, "Hosea", "Old Testament", 14, "God's unfailing covenant love and mercy calling His people home."),
        CanonBookMeta(29, "Joel", "Old Testament", 3, "Repentance and the promise of God pouring out His Spirit on all people."),
        CanonBookMeta(30, "Amos", "Old Testament", 9, "Seeking the Lord so justice rolls down like waters."),
        CanonBookMeta(31, "Obadiah", "Old Testament", 1, "God's justice and the triumph of the Lord's Kingdom."),
        CanonBookMeta(32, "Jonah", "Old Testament", 4, "God's compassion reaching even Nineveh when Jonah prays."),
        CanonBookMeta(33, "Micah", "Old Testament", 7, "To act justly, love mercy, and walk humbly with your God."),
        CanonBookMeta(34, "Nahum", "Old Testament", 3, "The Lord is good, a stronghold in the day of trouble."),
        CanonBookMeta(35, "Habakkuk", "Old Testament", 3, "The righteous live by faith and rejoice in the God of salvation."),
        CanonBookMeta(36, "Zephaniah", "Old Testament", 3, "The Lord your God is in your midst, rejoicing over you with singing."),
        CanonBookMeta(37, "Haggai", "Old Testament", 2, "Taking courage to rebuild God's house because His Spirit remains."),
        CanonBookMeta(38, "Zechariah", "Old Testament", 14, "Not by might nor by power, but by the Spirit of the Lord."),
        CanonBookMeta(39, "Malachi", "Old Testament", 4, "God's unchanging love and the rising Sun of Righteousness."),
        // New Testament (27 books)
        CanonBookMeta(40, "Matthew", "New Testament", 28, "Jesus the Messiah, the Sermon on the Mount, and the Great Commission."),
        CanonBookMeta(41, "Mark", "New Testament", 16, "The Servant King acting with compassion, power, and sacrificial love."),
        CanonBookMeta(42, "Luke", "New Testament", 24, "The Savior who seeks the lost, heals the broken, and brings great joy."),
        CanonBookMeta(43, "John", "New Testament", 21, "The Eternal Word made flesh so believers may have eternal life."),
        CanonBookMeta(44, "Acts", "New Testament", 28, "The Holy Spirit empowering the early church to the ends of the earth."),
        CanonBookMeta(45, "Romans", "New Testament", 16, "Justification by faith, life in the Spirit, and inseparable love."),
        CanonBookMeta(46, "1 Corinthians", "New Testament", 16, "Unity in Christ, spiritual gifts, love, and resurrection hope."),
        CanonBookMeta(47, "2 Corinthians", "New Testament", 13, "God's comfort in weakness and becoming a new creation in Christ."),
        CanonBookMeta(48, "Galatians", "New Testament", 6, "Freedom in Christ and bearing the fruit of the Spirit."),
        CanonBookMeta(49, "Ephesians", "New Testament", 6, "Saved by grace through faith, united in the Church, and clothed in God's armor."),
        CanonBookMeta(50, "Philippians", "New Testament", 4, "Joy in every circumstance, God's peace, and strength in Christ."),
        CanonBookMeta(51, "Colossians", "New Testament", 4, "The supremacy of Christ over all creation and doing everything in His name."),
        CanonBookMeta(52, "1 Thessalonians", "New Testament", 5, "Rejoicing always, praying continually, and encouraging one another in hope."),
        CanonBookMeta(53, "2 Thessalonians", "New Testament", 3, "Standing firm in faith while the Lord strengthens and guards you."),
        CanonBookMeta(54, "1 Timothy", "New Testament", 6, "Sound teaching, godliness with contentment, and fighting the good fight."),
        CanonBookMeta(55, "2 Timothy", "New Testament", 4, "A spirit of power, love, and self-control; finishing the race faithfully."),
        CanonBookMeta(56, "Titus", "New Testament", 3, "Saved by God's mercy to devote ourselves to what is good."),
        CanonBookMeta(57, "Philemon", "New Testament", 1, "Christian reconciliation welcoming a brother back in love."),
        CanonBookMeta(58, "Hebrews", "New Testament", 13, "Jesus our Great High Priest and fixing our eyes on the author of faith."),
        CanonBookMeta(59, "James", "New Testament", 5, "Wisdom from above, living faith in action, and patient perseverance."),
        CanonBookMeta(60, "1 Peter", "New Testament", 5, "Living hope in trials and casting all your anxieties on Him."),
        CanonBookMeta(61, "2 Peter", "New Testament", 3, "Growing in grace and knowledge while trusting God's promises."),
        CanonBookMeta(62, "1 John", "New Testament", 5, "Walking in the light, confessing sins, and abiding in God's love."),
        CanonBookMeta(63, "2 John", "New Testament", 1, "Walking together in truth and love."),
        CanonBookMeta(64, "3 John", "New Testament", 1, "Hospitality and faithfulness in supporting fellow believers."),
        CanonBookMeta(65, "Jude", "New Testament", 1, "Building yourselves up in faith and keeping yourselves in God's love."),
        CanonBookMeta(66, "Revelation", "New Testament", 22, "Christ victorious, the worship of heaven, and all things made new.")
    )

    private val bookUsfmOrder = listOf(
        "GEN", "EXO", "LEV", "NUM", "DEU", "JOS", "JDG", "RUT", "1SA", "2SA",
        "1KI", "2KI", "1CH", "2CH", "EZR", "NEH", "EST", "JOB", "PSA", "PRO",
        "ECC", "SNG", "ISA", "JER", "LAM", "EZK", "DAN", "HOS", "JOL", "AMO",
        "OBA", "JON", "MIC", "NAM", "HAB", "ZEP", "HAG", "ZEC", "MAL",
        "MAT", "MRK", "LUK", "JHN", "ACT", "ROM", "1CO", "2CO", "GAL", "EPH",
        "PHP", "COL", "1TH", "2TH", "1TI", "2TI", "TIT", "PHM", "HEB", "JAS",
        "1PE", "2PE", "1JN", "2JN", "3JN", "JUD", "REV"
    )

    private val nameToUsfm: Map<String, String> by lazy {
        all66Books.mapIndexed { idx, meta ->
            meta.name.lowercase() to bookUsfmOrder.getOrElse(idx) { "GEN" }
        }.toMap()
    }

    private val usfmToBook: Map<String, CanonBookMeta> by lazy {
        all66Books.mapIndexed { idx, meta ->
            bookUsfmOrder.getOrElse(idx) { "GEN" } to meta
        }.toMap()
    }

    fun usfmForBook(bookName: String): String =
        nameToUsfm[bookName.trim().lowercase()] ?: "JHN"

    fun bookForUsfm(usfmBookId: String): CanonBookMeta? =
        usfmToBook[usfmBookId.trim().uppercase()]

    fun parseUsfmReference(usfmRef: String): Triple<String, Int, Int>? {
        val parts = usfmRef.trim().split(".")
        if (parts.size < 2) return null
        val book = bookForUsfm(parts[0]) ?: return null
        val chapter = parts[1].toIntOrNull() ?: return null
        val verseRaw = parts.getOrNull(2)?.substringBefore("-")?.toIntOrNull() ?: 1
        return Triple(book.name, chapter, verseRaw)
    }
}

