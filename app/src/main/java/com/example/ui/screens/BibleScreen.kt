package com.example.ui.screens

import android.content.Intent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BibleCorpus
import com.example.data.remote.UiState
import com.example.model.BibleBookmark
import com.example.model.BibleHighlight
import com.example.model.BibleNote
import com.example.model.BibleVerseItem
import com.example.model.OfflinePackStatus
import com.example.model.ReaderSettings
import com.example.model.ReaderThemeMode
import com.example.model.ReadingPlan
import com.example.model.ReadingPlanProgress
import com.example.model.YouVersionBibleVersion
import com.example.model.YouVersionConnectionState
import com.example.ui.theme.HighlightGold
import com.example.ui.theme.HighlightRose
import com.example.ui.theme.HighlightSage
import com.example.ui.theme.HighlightSky
import com.example.ui.theme.JakartaSansFontFamily
import com.example.ui.theme.LoraFontFamily
import com.example.viewmodel.ChapterReaderState
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibleScreen(
    selectedBook: String,
    selectedChapterNumber: Int,
    chapterReaderState: ChapterReaderState,
    youVersionState: YouVersionConnectionState = YouVersionConnectionState.Idle,
    settings: ReaderSettings,
    searchQuery: String,
    searchTestamentFilter: String,
    searchResults: List<BibleVerseItem>,
    searchStatusNote: String? = null,
    offlinePacks: List<OfflinePackStatus>,
    downloadingPackCode: String?,
    downloadProgressText: String?,
    highlightsState: UiState<List<BibleHighlight>>,
    bookmarksState: UiState<List<BibleBookmark>>,
    notesState: UiState<List<BibleNote>>,
    plansState: UiState<List<ReadingPlanProgress>>,
    onSelectChapter: (String, Int) -> Unit,
    onRetryLoadChapter: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSearchTestamentFilterChange: (String) -> Unit,
    onUpdateTranslation: (String) -> Unit,
    onSelectYouVersionVersion: (YouVersionBibleVersion) -> Unit = {},
    onRetryYouVersion: () -> Unit = {},
    onSwitchFallbackTranslation: (String) -> Unit = {},
    onToggleOfflineMode: (Boolean) -> Unit,
    onDownloadPack: (OfflinePackStatus) -> Unit,
    onDownloadBookOffline: (String) -> Unit,
    onClearPack: (OfflinePackStatus) -> Unit,
    onUpdateFontSize: (Float) -> Unit,
    onUpdateSerifFont: (Boolean) -> Unit,
    onUpdateLineSpacing: (Float) -> Unit,
    onUpdateReaderTheme: (String) -> Unit,
    onHighlightVerse: (BibleVerseItem, String?) -> Unit,
    onToggleBookmark: (BibleVerseItem, Boolean) -> Unit,
    onSaveNote: (BibleVerseItem, String, String) -> Unit,
    onDeleteNote: (String) -> Unit,
    onTogglePlanDay: (ReadingPlan, Int) -> Unit,
    onShareVerseToFellowship: (BibleVerseItem) -> Unit
) {
    val context = LocalContext.current
    var selectedSubTab by remember { mutableIntStateOf(0) } // 0=Read, 1=Plans, 2=Study Library
    var showBookPicker by remember { mutableStateOf(false) }
    var showTranslationSheet by remember { mutableStateOf(false) }
    var showSearchSheet by remember { mutableStateOf(false) }
    var showAppearanceSheet by remember { mutableStateOf(false) }
    var showOfflineSheet by remember { mutableStateOf(false) }
    var selectedVerseForAction by remember { mutableStateOf<BibleVerseItem?>(null) }
    var compareVerseTarget by remember { mutableStateOf<BibleVerseItem?>(null) }
    var verseForNoteDialog by remember { mutableStateOf<BibleVerseItem?>(null) }

    val activeChapter = (chapterReaderState as? ChapterReaderState.Ready)?.chapter

    // Real Android TextToSpeech Audio Bible
    var ttsReady by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) }
    var spokenVerseNumber by remember { mutableStateOf<Int?>(null) }
    var speechRate by remember { mutableFloatStateOf(1.0f) }

    val tts = remember {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                instance?.language = Locale.US
                ttsReady = true
            }
        }
        instance
    }

    DisposableEffect(tts) {
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                spokenVerseNumber = utteranceId?.removePrefix("v_")?.toIntOrNull()
            }

            override fun onDone(utteranceId: String?) {
                val lastVerse = (chapterReaderState as? ChapterReaderState.Ready)?.chapter?.verses?.lastOrNull()?.verse
                if (lastVerse != null && utteranceId == "v_$lastVerse") {
                    isSpeaking = false
                    spokenVerseNumber = null
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                isSpeaking = false
                spokenVerseNumber = null
            }
        })
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    fun startAudioBibleFrom(startVerse: Int? = null) {
        val chapter = activeChapter ?: return
        if (!ttsReady) return
        tts.stop()
        tts.setSpeechRate(speechRate)
        val versesToRead = if (startVerse == null) chapter.verses else chapter.verses.filter { it.verse >= startVerse }
        versesToRead.forEachIndexed { idx, v ->
            val mode = if (idx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            tts.speak(v.textFor(settings.translation), mode, null, "v_${v.verse}")
        }
        isSpeaking = versesToRead.isNotEmpty()
    }

    fun stopAudioBible() {
        tts.stop()
        isSpeaking = false
        spokenVerseNumber = null
    }

    val highlights = (highlightsState as? UiState.Success)?.data.orEmpty()
    val bookmarks = (bookmarksState as? UiState.Success)?.data.orEmpty()
    val notes = (notesState as? UiState.Success)?.data.orEmpty()
    val plansProgress = (plansState as? UiState.Success)?.data.orEmpty()

    val readerColors = when (settings.readerTheme) {
        ReaderThemeMode.PURE_LIGHT.key -> Color(0xFFFFFFFF) to Color(0xFF191C1A)
        ReaderThemeMode.SEPIA.key -> Color(0xFFF4ECD8) to Color(0xFF3B2F23)
        ReaderThemeMode.VESPERS.key -> Color(0xFF121716) to Color(0xFFEBE7DD)
        else -> MaterialTheme.colorScheme.background to MaterialTheme.colorScheme.onBackground
    }

    val currentBookIndex = BibleCorpus.books.indexOfFirst { it.name.equals(selectedBook, ignoreCase = true) }
        .coerceAtLeast(0)
    val currentBookInfo = BibleCorpus.books[currentBookIndex]

    fun navigateAdjacentChapter(delta: Int) {
        stopAudioBible()
        val targetChap = selectedChapterNumber + delta
        if (targetChap in 1..currentBookInfo.totalChapters) {
            onSelectChapter(currentBookInfo.name, targetChap)
        } else if (delta > 0 && currentBookIndex + 1 < BibleCorpus.books.size) {
            val nextBook = BibleCorpus.books[currentBookIndex + 1]
            onSelectChapter(nextBook.name, 1)
        } else if (delta < 0 && currentBookIndex - 1 >= 0) {
            val prevBook = BibleCorpus.books[currentBookIndex - 1]
            onSelectChapter(prevBook.name, prevBook.totalChapters)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (selectedSubTab == 0) readerColors.first else MaterialTheme.colorScheme.background)
    ) {
        SecondaryTabRow(selectedTabIndex = selectedSubTab) {
            Tab(
                selected = selectedSubTab == 0,
                onClick = { selectedSubTab = 0 },
                text = { Text("Read") }
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { selectedSubTab = 1 },
                text = { Text("Plans") }
            )
            Tab(
                selected = selectedSubTab == 2,
                onClick = { selectedSubTab = 2 },
                text = { Text("Library (${notes.size + bookmarks.size + highlights.size})") }
            )
        }

        when (selectedSubTab) {
            0 -> {
                Surface(
                    tonalElevation = 2.dp,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilledTonalButton(
                                onClick = { showBookPicker = true },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("bible_book_picker_button")
                            ) {
                                Text("$selectedBook $selectedChapterNumber")
                                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            OutlinedButton(
                                onClick = { showTranslationSheet = true },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("bible_translation_toggle")
                            ) {
                                Text(settings.translation)
                                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Choose Bible version", modifier = Modifier.size(16.dp))
                            }
                        }

                        Row {
                            IconButton(
                                onClick = { showSearchSheet = true },
                                modifier = Modifier.testTag("bible_search_button")
                            ) {
                                Icon(Icons.Rounded.Search, contentDescription = "Search Bible")
                            }
                            IconButton(
                                onClick = { if (isSpeaking) stopAudioBible() else startAudioBibleFrom() },
                                modifier = Modifier.testTag("bible_audio_button")
                            ) {
                                Icon(
                                    imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.Headphones,
                                    contentDescription = if (isSpeaking) "Stop Audio Bible" else "Listen to Audio Bible",
                                    tint = if (isSpeaking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(
                                onClick = { showOfflineSheet = true },
                                modifier = Modifier.testTag("bible_offline_button")
                            ) {
                                Icon(
                                    imageVector = if (settings.offlineModeOnly) Icons.Rounded.CloudOff else Icons.Rounded.OfflinePin,
                                    contentDescription = "Offline reading and licensing",
                                    tint = if (settings.offlineModeOnly) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            val isDarkReader = settings.readerTheme == ReaderThemeMode.VESPERS.key
                            IconButton(
                                onClick = {
                                    onUpdateReaderTheme(
                                        if (isDarkReader) ReaderThemeMode.PARCHMENT.key else ReaderThemeMode.VESPERS.key
                                    )
                                },
                                modifier = Modifier.testTag("bible_theme_toggle_button")
                            ) {
                                Icon(
                                    imageVector = if (isDarkReader) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                    contentDescription = if (isDarkReader) "Switch to Light reading mode" else "Switch to Dark reading mode"
                                )
                            }
                            IconButton(
                                onClick = { showAppearanceSheet = true },
                                modifier = Modifier.testTag("bible_appearance_button")
                            ) {
                                Icon(Icons.Rounded.FormatSize, contentDescription = "Customize reading appearance")
                            }
                        }
                    }
                }

                if (youVersionState is YouVersionConnectionState.Disconnected) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${youVersionState.title} • Reading public-domain fallback",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton(onClick = { showTranslationSheet = true }) {
                                    Text("Licenses")
                                }
                                TextButton(onClick = onRetryYouVersion) {
                                    Text("Retry")
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = isSpeaking) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Audio Bible • Reading $selectedBook $selectedChapterNumber:${spokenVerseNumber ?: 1}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = {
                                    speechRate = when (speechRate) {
                                        1.0f -> 1.25f
                                        1.25f -> 0.85f
                                        else -> 1.0f
                                    }
                                    startAudioBibleFrom(spokenVerseNumber)
                                }) {
                                    Text("${speechRate}x")
                                }
                                TextButton(onClick = { stopAudioBible() }) {
                                    Text("Stop")
                                }
                            }
                        }
                    }
                }

                when (chapterReaderState) {
                    ChapterReaderState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator()
                                Text(
                                    "Loading $selectedBook $selectedChapterNumber (${settings.translation})...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = readerColors.second
                                )
                            }
                        }
                    }

                    is ChapterReaderState.Unavailable -> {
                        Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        "${chapterReaderState.book} ${chapterReaderState.chapterNumber} Offline",
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                    Text(
                                        chapterReaderState.reason,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (chapterReaderState.nearestBundledChapter != null) {
                                        Button(
                                            onClick = {
                                                onSelectChapter(chapterReaderState.book, chapterReaderState.nearestBundledChapter)
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Open Offline ${chapterReaderState.book} ${chapterReaderState.nearestBundledChapter}")
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (settings.offlineModeOnly) {
                                            OutlinedButton(
                                                onClick = { onToggleOfflineMode(false) },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Go Online")
                                            }
                                        } else {
                                            OutlinedButton(
                                                onClick = onRetryLoadChapter,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Retry")
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = { showOfflineSheet = true },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Offline Bibles")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    is ChapterReaderState.ApiError -> {
                        Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                        Text(chapterReaderState.title, style = MaterialTheme.typography.titleLarge)
                                    }
                                    Text(
                                        chapterReaderState.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = onRetryLoadChapter,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Retry")
                                        }
                                        OutlinedButton(
                                            onClick = { onSwitchFallbackTranslation("WEB") },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Use Offline WEB")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    is ChapterReaderState.Ready -> {
                        val chapter = chapterReaderState.chapter
                        val offlineLabel = when {
                            chapter.isFromYouVersionApi && chapter.isDownloadedLocal -> "YouVersion • Licensed Offline"
                            chapter.isFromYouVersionApi -> "YouVersion API • Streaming"
                            settings.offlineModeOnly -> "Offline Mode • Saved Locally"
                            chapter.isOfflineBundled -> "Bundled Offline • All 66 Books"
                            chapter.isDownloadedLocal -> "Downloaded & Cached Offline"
                            else -> "Public Domain Edition"
                        }
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                            val fontFamily: FontFamily = if (settings.serifFont) LoraFontFamily else JakartaSansFontFamily
                            LazyColumn(
                                modifier = Modifier
                                    .widthIn(max = 680.dp)
                                    .fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item {
                                    Text(
                                        text = "${chapter.book} ${chapter.chapter}",
                                        style = MaterialTheme.typography.displayLarge.copy(fontFamily = LoraFontFamily),
                                        color = readerColors.second
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "${chapter.summary} • $offlineLabel",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = readerColors.second.copy(alpha = 0.72f)
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    HorizontalDivider(color = readerColors.second.copy(alpha = 0.14f))
                                }

                                items(chapter.verses, key = { it.verseKey }) { verse ->
                                    val highlight = highlights.firstOrNull { it.verseKey == verse.verseKey }
                                    val isBookmarked = bookmarks.any { it.verseKey == verse.verseKey }
                                    val hasNote = notes.any { it.verseKey == verse.verseKey }
                                    val isBeingSpoken = spokenVerseNumber == verse.verse

                                    val bgTint = when {
                                        isBeingSpoken -> MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                        highlight?.colorName == "Gold" -> HighlightGold
                                        highlight?.colorName == "Sage" -> HighlightSage
                                        highlight?.colorName == "Sky" -> HighlightSky
                                        highlight?.colorName == "Rose" -> HighlightRose
                                        else -> Color.Transparent
                                    }

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(bgTint)
                                            .clickable { selectedVerseForAction = verse }
                                            .padding(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = buildAnnotatedString {
                                                withStyle(
                                                    SpanStyle(
                                                        color = MaterialTheme.colorScheme.secondary,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = (settings.fontSizeSp * 0.72f).sp
                                                    )
                                                ) {
                                                    append("${verse.verse}  ")
                                                }
                                                withStyle(
                                                    SpanStyle(
                                                        color = readerColors.second,
                                                        fontFamily = fontFamily,
                                                        fontSize = settings.fontSizeSp.sp
                                                    )
                                                ) {
                                                    append(verse.textFor(settings.translation))
                                                }
                                            },
                                            lineHeight = (settings.fontSizeSp * settings.lineSpacingMultiplier).sp
                                        )

                                        if (isBookmarked || hasNote) {
                                            Row(
                                                modifier = Modifier.padding(top = 4.dp),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (isBookmarked) {
                                                    Icon(
                                                        Icons.Rounded.Bookmark,
                                                        contentDescription = "Bookmarked",
                                                        tint = MaterialTheme.colorScheme.secondary,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                }
                                                if (hasNote) {
                                                    Icon(
                                                        Icons.Rounded.EditNote,
                                                        contentDescription = "Has personal note",
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                item {
                                    if (!chapter.copyrightAttribution.isNullOrBlank() || !chapter.publisherName.isNullOrBlank()) {
                                        Card(
                                            colors = CardDefaults.cardColors(
                                                containerColor = readerColors.second.copy(alpha = 0.06f)
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Rounded.Gavel,
                                                        contentDescription = null,
                                                        tint = readerColors.second.copy(alpha = 0.72f),
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                    Text(
                                                        text = "${chapter.translationCode} Publisher & Copyright Attribution",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = readerColors.second
                                                    )
                                                }
                                                chapter.copyrightAttribution?.let {
                                                    Text(
                                                        text = it,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = readerColors.second.copy(alpha = 0.78f)
                                                    )
                                                }
                                                if (!chapter.publisherName.isNullOrBlank() || !chapter.publisherUrl.isNullOrBlank()) {
                                                    Text(
                                                        text = listOfNotNull(chapter.publisherName, chapter.publisherUrl).joinToString(" • "),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = readerColors.second.copy(alpha = 0.65f)
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(Modifier.height(10.dp))
                                    }
                                    HorizontalDivider(color = readerColors.second.copy(alpha = 0.14f))
                                    Spacer(Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        OutlinedButton(
                                            onClick = { navigateAdjacentChapter(-1) },
                                            enabled = currentBookIndex > 0 || selectedChapterNumber > 1,
                                            modifier = Modifier.testTag("prev_chapter_button")
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Previous")
                                        }
                                        FilledTonalButton(
                                            onClick = { navigateAdjacentChapter(1) },
                                            enabled = currentBookIndex < BibleCorpus.books.lastIndex || selectedChapterNumber < currentBookInfo.totalChapters,
                                            modifier = Modifier.testTag("next_chapter_button")
                                        ) {
                                            Text("Next Chapter")
                                            Spacer(Modifier.width(6.dp))
                                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    Spacer(Modifier.height(28.dp))
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    LazyColumn(
                        modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(BibleCorpus.readingPlans, key = { it.id }) { plan ->
                            val progress = plansProgress.firstOrNull { it.planId == plan.id }
                            val completed = progress?.completedDays.orEmpty().map { it.toInt() }.toSet()
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        plan.category.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Text(plan.title, style = MaterialTheme.typography.titleLarge)
                                    Text(
                                        plan.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    LinearProgressIndicator(
                                        progress = { completed.size.toFloat() / plan.days.size.toFloat() },
                                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50))
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    plan.days.forEach { day ->
                                        val isDone = day.dayNumber in completed
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable {
                                                    onSelectChapter(day.book, day.chapter)
                                                    selectedSubTab = 0
                                                }
                                                .padding(vertical = 8.dp, horizontal = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            IconButton(
                                                onClick = { onTogglePlanDay(plan, day.dayNumber) },
                                                modifier = Modifier.size(40.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                                    contentDescription = "Toggle day complete",
                                                    tint = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Day ${day.dayNumber}: ${day.title}",
                                                    style = MaterialTheme.typography.titleSmall
                                                )
                                                Text(
                                                    text = "${day.book} ${day.chapter}:${day.focusVerse} — ${day.devotional}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                StudyVaultTab(
                    notes = notes,
                    bookmarks = bookmarks,
                    highlights = highlights,
                    onOpenChapter = { book, ch ->
                        onSelectChapter(book, ch)
                        selectedSubTab = 0
                    },
                    onEditNote = { note ->
                        verseForNoteDialog = BibleVerseItem(
                            book = note.book,
                            chapter = note.chapter.toInt(),
                            verse = note.verse.toInt(),
                            translations = mapOf(settings.translation to "")
                        )
                    },
                    onDeleteNote = onDeleteNote,
                    onRemoveBookmark = { bm ->
                        onToggleBookmark(
                            BibleVerseItem(
                                book = bm.book,
                                chapter = bm.chapter.toInt(),
                                verse = bm.verse.toInt(),
                                translations = mapOf(bm.translation to bm.verseText)
                            ),
                            true
                        )
                    },
                    onRemoveHighlight = { hl ->
                        onHighlightVerse(
                            BibleVerseItem(
                                book = hl.book,
                                chapter = hl.chapter.toInt(),
                                verse = hl.verse.toInt(),
                                translations = mapOf(hl.translation to hl.verseText)
                            ),
                            null
                        )
                    }
                )
            }
        }
    }

    if (showBookPicker) {
        BibleBookPickerSheet(
            currentBook = selectedBook,
            currentChapter = selectedChapterNumber,
            onSelectChapter = { book, ch ->
                stopAudioBible()
                onSelectChapter(book, ch)
                showBookPicker = false
            },
            onDownloadBookOffline = { bookName ->
                onDownloadBookOffline(bookName)
            },
            onDismiss = { showBookPicker = false }
        )
    }

    if (showSearchSheet) {
        BibleSearchSheet(
            searchQuery = searchQuery,
            testamentFilter = searchTestamentFilter,
            translation = settings.translation,
            results = searchResults,
            searchStatusNote = searchStatusNote,
            isUsingYouVersionSearch = youVersionState is YouVersionConnectionState.Connected && !settings.offlineModeOnly,
            onSearchQueryChange = onSearchQueryChange,
            onTestamentFilterChange = onSearchTestamentFilterChange,
            onJumpToBook = { book ->
                onSelectChapter(book.name, book.bundledChapters.firstOrNull() ?: 1)
                showSearchSheet = false
                selectedSubTab = 0
            },
            onSelectVerse = { verse ->
                onSelectChapter(verse.book, verse.chapter)
                showSearchSheet = false
                selectedSubTab = 0
            },
            onDismiss = { showSearchSheet = false }
        )
    }

    if (showAppearanceSheet) {
        ReaderAppearanceSheet(
            settings = settings,
            onUpdateFontSize = onUpdateFontSize,
            onUpdateLineSpacing = onUpdateLineSpacing,
            onUpdateSerifFont = onUpdateSerifFont,
            onUpdateReaderTheme = onUpdateReaderTheme,
            onUpdateTranslation = { code ->
                stopAudioBible()
                onUpdateTranslation(code)
            },
            onDismiss = { showAppearanceSheet = false }
        )
    }

    if (showTranslationSheet) {
        BibleVersionsSheet(
            activeTranslation = settings.translation,
            previewVerse = activeChapter?.verses?.firstOrNull(),
            youVersionState = youVersionState,
            selectedYouVersionBibleId = settings.selectedYouVersionBibleId,
            onSelectTranslation = { code ->
                stopAudioBible()
                onSwitchFallbackTranslation(code)
                showTranslationSheet = false
            },
            onSelectYouVersionVersion = { version ->
                stopAudioBible()
                onSelectYouVersionVersion(version)
                showTranslationSheet = false
            },
            onRetryYouVersion = onRetryYouVersion,
            onOpenOfflineManager = { showOfflineSheet = true },
            onDismiss = { showTranslationSheet = false }
        )
    }

    if (showOfflineSheet) {
        OfflineBiblesManagerSheet(
            settings = settings,
            packs = offlinePacks,
            downloadingPackCode = downloadingPackCode,
            downloadProgressText = downloadProgressText,
            onToggleOfflineMode = onToggleOfflineMode,
            onDownloadPack = onDownloadPack,
            onClearPack = onClearPack,
            onSelectTranslation = { code ->
                stopAudioBible()
                onUpdateTranslation(code)
            },
            onDismiss = { showOfflineSheet = false }
        )
    }

    compareVerseTarget?.let { verse ->
        CompareVerseSheet(
            verse = verse,
            settings = settings,
            onSelectTranslation = { code ->
                stopAudioBible()
                onUpdateTranslation(code)
                compareVerseTarget = null
            },
            onDismiss = { compareVerseTarget = null }
        )
    }

    selectedVerseForAction?.let { verse ->
        val isBookmarked = bookmarks.any { it.verseKey == verse.verseKey }
        ModalBottomSheet(onDismissRequest = { selectedVerseForAction = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "${verse.reference} • ${settings.translation}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    verse.textFor(settings.translation),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text("Highlight", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(
                        "Gold" to HighlightGold,
                        "Sage" to HighlightSage,
                        "Sky" to HighlightSky,
                        "Rose" to HighlightRose
                    ).forEach { (name, color) ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(color.copy(alpha = 0.85f))
                                .clickable {
                                    onHighlightVerse(verse, name)
                                    selectedVerseForAction = null
                                }
                        ) {
                            Text(name.take(1), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    OutlinedButton(onClick = {
                        onHighlightVerse(verse, null)
                        selectedVerseForAction = null
                    }) {
                        Text("Clear")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = {
                            onToggleBookmark(verse, isBookmarked)
                            selectedVerseForAction = null
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isBookmarked) "Saved" else "Bookmark")
                    }
                    FilledTonalButton(
                        onClick = {
                            verseForNoteDialog = verse
                            selectedVerseForAction = null
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Note")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            startAudioBibleFrom(verse.verse)
                            selectedVerseForAction = null
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Headphones, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Listen")
                    }
                    OutlinedButton(
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "\"${verse.textFor(settings.translation)}\" — ${verse.reference} (${settings.translation})"
                                )
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share Verse"))
                            selectedVerseForAction = null
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share")
                    }
                }

                OutlinedButton(
                    onClick = {
                        compareVerseTarget = verse
                        selectedVerseForAction = null
                    },
                    modifier = Modifier.fillMaxWidth().testTag("compare_verse_versions")
                ) {
                    Icon(Icons.Rounded.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Compare All ${BibleCorpus.translations.size} Bible Versions")
                }

                Button(
                    onClick = {
                        onShareVerseToFellowship(verse)
                        selectedVerseForAction = null
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Send to Fellowship Chat or Meeting")
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    verseForNoteDialog?.let { verse ->
        val existing = notes.firstOrNull { it.verseKey == verse.verseKey }
        var noteTitle by remember(verse.verseKey) { mutableStateOf(existing?.title ?: verse.reference) }
        var noteBody by remember(verse.verseKey) { mutableStateOf(existing?.body.orEmpty()) }
        AlertDialog(
            onDismissRequest = { verseForNoteDialog = null },
            title = { Text("Study Note • ${verse.reference}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = noteTitle,
                        onValueChange = { noteTitle = it },
                        label = { Text("Note Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = noteBody,
                        onValueChange = { noteBody = it },
                        label = { Text("Your reflection or takeaway") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveNote(verse, noteTitle, noteBody)
                        verseForNoteDialog = null
                    },
                    enabled = noteBody.isNotBlank()
                ) {
                    Text("Save Note")
                }
            },
            dismissButton = {
                TextButton(onClick = { verseForNoteDialog = null }) { Text("Cancel") }
            }
        )
    }
}
