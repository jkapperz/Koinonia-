package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.BookmarkRemove
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.data.local.BibleCorpus
import com.example.data.remote.YouVersionApiClient
import com.example.model.BibleBookInfo
import com.example.model.BibleBookmark
import com.example.model.BibleHighlight
import com.example.model.BibleNote
import com.example.model.BibleTranslation
import com.example.model.BibleVerseItem
import com.example.model.OfflinePackStatus
import com.example.model.ReaderSettings
import com.example.model.ReaderThemeMode
import com.example.model.YouVersionBibleVersion
import com.example.model.YouVersionConnectionState
import com.example.ui.theme.HighlightGold
import com.example.ui.theme.HighlightRose
import com.example.ui.theme.HighlightSage
import com.example.ui.theme.HighlightSky
import com.example.ui.theme.JakartaSansFontFamily
import com.example.ui.theme.LoraFontFamily
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun BibleBookPickerSheet(
    currentBook: String,
    currentChapter: Int,
    onSelectChapter: (String, Int) -> Unit,
    onDownloadBookOffline: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var testamentFilter by remember { mutableStateOf("All") }
    var bookQuery by remember { mutableStateOf("") }
    var expandedBook by remember { mutableStateOf(currentBook) }

    val filteredBooks = remember(testamentFilter, bookQuery) {
        BibleCorpus.books.filter { book ->
            val matchesTestament = testamentFilter == "All" || book.testament == testamentFilter
            val matchesQuery = bookQuery.isBlank() ||
                book.name.contains(bookQuery.trim(), ignoreCase = true)
            matchesTestament && matchesQuery
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text("All 66 Books of the Bible", style = MaterialTheme.typography.titleLarge)
            Text(
                "39 Old Testament • 27 New Testament • Select any book & chapter",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = bookQuery,
                onValueChange = { bookQuery = it },
                label = { Text("Filter books (e.g. Ruth, Psalms, Romans)") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("bible_book_filter_input")
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("All", "Old Testament", "New Testament")) { filter ->
                    val label = when (filter) {
                        "Old Testament" -> "Old Testament (39)"
                        "New Testament" -> "New Testament (27)"
                        else -> "All Books (66)"
                    }
                    FilterChip(
                        selected = testamentFilter == filter,
                        onClick = { testamentFilter = filter },
                        label = { Text(label) }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyColumn(
                modifier = Modifier.height(410.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredBooks, key = { it.name }) { book ->
                    val isExpanded = expandedBook == book.name
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (book.name == currentBook) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedBook = if (isExpanded) "" else book.name }
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${book.number}. ${book.name}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${book.testament} • ${book.totalChapters} chapters (${book.bundledChapters.size} pre-loaded offline)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = if (isExpanded) "Hide" else "Chapters",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (isExpanded) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = book.themeSummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(8.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    book.chapters.forEach { ch ->
                                        val isCurrent = book.name == currentBook && ch == currentChapter
                                        val isBundled = ch in book.bundledChapters
                                        FilterChip(
                                            selected = isCurrent,
                                            onClick = { onSelectChapter(book.name, ch) },
                                            leadingIcon = if (isBundled) {
                                                {
                                                    Icon(
                                                        Icons.Rounded.OfflinePin,
                                                        contentDescription = "Available offline",
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                            } else null,
                                            label = { Text("$ch") }
                                        )
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                TextButton(onClick = { onDownloadBookOffline(book.name) }) {
                                    Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Cache ${book.name} chapters offline")
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BibleSearchSheet(
    searchQuery: String,
    testamentFilter: String,
    translation: String,
    results: List<BibleVerseItem>,
    searchStatusNote: String? = null,
    isUsingYouVersionSearch: Boolean = false,
    onSearchQueryChange: (String) -> Unit,
    onTestamentFilterChange: (String) -> Unit,
    onJumpToBook: (BibleBookInfo) -> Unit,
    onSelectVerse: (BibleVerseItem) -> Unit,
    onDismiss: () -> Unit
) {
    val matchingBooks = remember(searchQuery, testamentFilter) {
        val q = searchQuery.trim()
        if (q.length < 2) emptyList()
        else BibleCorpus.books.filter {
            (testamentFilter == "All" || it.testament == testamentFilter) &&
                it.name.contains(q, ignoreCase = true)
        }.take(4)
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text("Search Scripture ($translation)", style = MaterialTheme.typography.titleLarge)
            Text(
                text = if (isUsingYouVersionSearch) {
                    "Searching licensed YouVersion Scripture & local library"
                } else {
                    "Searching offline & downloaded Bibles"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!searchStatusNote.isNullOrBlank()) {
                Spacer(Modifier.height(6.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Text(
                        text = searchStatusNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                label = { Text("Keyword, verse ref, or book (e.g. peace, John 3)") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("bible_search_input")
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("All", "Old Testament", "New Testament")) { filter ->
                    FilterChip(
                        selected = testamentFilter == filter,
                        onClick = { onTestamentFilterChange(filter) },
                        label = { Text(filter) }
                    )
                }
            }
            if (searchQuery.isBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Suggested Keywords",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("peace", "love", "shepherd", "faith", "light", "grace", "wisdom")) { kw ->
                        FilterChip(
                            selected = false,
                            onClick = { onSearchQueryChange(kw) },
                            label = { Text(kw) }
                        )
                    }
                }
            } else {
                Spacer(Modifier.height(6.dp))
                Text(
                    "${results.size} verse match${if (results.size == 1) "" else "es"} across offline & downloaded Bibles",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier.height(340.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (matchingBooks.isNotEmpty()) {
                    items(matchingBooks, key = { "book_${it.name}" }) { book ->
                        Card(
                            onClick = { onJumpToBook(book) },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Open Book: ${book.name}", style = MaterialTheme.typography.labelLarge)
                                    Text("${book.testament} • ${book.totalChapters} chapters", style = MaterialTheme.typography.bodySmall)
                                }
                                Text("Go", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
                items(results, key = { it.verseKey }) { verse ->
                    val text = verse.textFor(translation)
                    val q = searchQuery.trim()
                    Card(
                        onClick = { onSelectVerse(verse) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(verse.reference, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = highlightKeyword(text, q, MaterialTheme.colorScheme.primary),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
        }
    }
}

private fun highlightKeyword(text: String, keyword: String, accentColor: Color) = buildAnnotatedString {
    if (keyword.isBlank()) {
        append(text)
        return@buildAnnotatedString
    }
    val lowerText = text.lowercase()
    val lowerKey = keyword.lowercase()
    var start = 0
    while (start < text.length) {
        val idx = lowerText.indexOf(lowerKey, start)
        if (idx < 0) {
            append(text.substring(start))
            break
        }
        if (idx > start) append(text.substring(start, idx))
        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = accentColor)) {
            append(text.substring(idx, idx + keyword.length))
        }
        start = idx + keyword.length
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun BibleVersionsSheet(
    activeTranslation: String,
    previewVerse: BibleVerseItem?,
    youVersionState: YouVersionConnectionState = YouVersionConnectionState.Idle,
    selectedYouVersionBibleId: Int = 0,
    onSelectTranslation: (String) -> Unit,
    onSelectYouVersionVersion: (YouVersionBibleVersion) -> Unit = {},
    onRetryYouVersion: () -> Unit = {},
    onOpenOfflineManager: () -> Unit,
    onDismiss: () -> Unit
) {
    val yvVersions = (youVersionState as? YouVersionConnectionState.Connected)?.versions.orEmpty()

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Bible Versions & Licenses", style = MaterialTheme.typography.titleLarge)
                    Text(
                        when (youVersionState) {
                            is YouVersionConnectionState.Connected ->
                                "${youVersionState.versions.size} authorized YouVersion translations"
                            YouVersionConnectionState.Loading ->
                                "Checking authorized translations on YouVersion..."
                            else ->
                                "Public-domain offline editions (${BibleCorpus.translations.size})"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = {
                    onDismiss()
                    onOpenOfflineManager()
                }) {
                    Text("Offline & Licenses")
                }
            }
            Spacer(Modifier.height(8.dp))

            // Requested translations entitlement check (only displays authorized translations, never invented IDs)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Requested Translations Entitlement Status",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        YouVersionApiClient.REQUESTED_TRANSLATION_CODES.forEach { code ->
                            val authorized = yvVersions.firstOrNull {
                                it.abbreviation.equals(code, ignoreCase = true)
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (authorized != null) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }
                            ) {
                                Text(
                                    text = if (authorized != null) "$code • Licensed (#${authorized.id})" else "$code • Not Licensed",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (authorized != null) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))

            when (youVersionState) {
                YouVersionConnectionState.Loading -> {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text("Fetching English translations from YouVersion API...", style = MaterialTheme.typography.bodySmall)
                    }
                }
                is YouVersionConnectionState.Disconnected -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    youVersionState.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                            Text(
                                youVersionState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            TextButton(onClick = onRetryYouVersion) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Retry YouVersion Connection")
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                else -> Unit
            }

            LazyColumn(
                modifier = Modifier.height(360.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (yvVersions.isNotEmpty()) {
                    item {
                        Text(
                            "Authorized YouVersion Translations (${yvVersions.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    items(yvVersions, key = { "yv_${it.id}" }) { version ->
                        val isSelected = selectedYouVersionBibleId == version.id
                        Card(
                            onClick = { onSelectYouVersionVersion(version) },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("yv_version_option_${version.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Surface(
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = version.abbreviation,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                        Column {
                                            Text(version.title, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                text = buildString {
                                                    append("YouVersion ID #${version.id}")
                                                    version.publisherName?.let { append(" • $it") }
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (isSelected) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = "Selected version",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Text(
                                    text = version.displayCopyright,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = if (version.offlinePermitted) {
                                        "Offline caching permitted"
                                    } else {
                                        "Streaming only (publisher license restricts offline storage)"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (version.offlinePermitted) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.secondary
                                    }
                                )
                            }
                        }
                    }
                    item {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Offline Open-License Editions",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                items(BibleCorpus.translations, key = { it.code }) { tr ->
                    val isSelected = selectedYouVersionBibleId == 0 && tr.code == activeTranslation
                    Card(
                        onClick = { onSelectTranslation(tr.code) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bible_version_option_${tr.code}")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = tr.code,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Column {
                                        Text(tr.fullName, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "${tr.year} • ${tr.style}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (isSelected) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = "Selected version",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Text(
                                text = "License: ${tr.attribution}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (previewVerse != null) {
                                Text(
                                    text = "${previewVerse.reference}: \"${previewVerse.textFor(tr.code)}\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun OfflineBiblesManagerSheet(
    settings: ReaderSettings,
    packs: List<OfflinePackStatus>,
    downloadingPackCode: String?,
    downloadProgressText: String?,
    onToggleOfflineMode: (Boolean) -> Unit,
    onDownloadPack: (OfflinePackStatus) -> Unit,
    onClearPack: (OfflinePackStatus) -> Unit,
    onSelectTranslation: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val totalBytes = remember(packs) { packs.sumOf { it.storageBytes } }
    val totalKb = (totalBytes / 1024L).coerceAtLeast(if (totalBytes > 0L) 1L else 0L)

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Offline Bible Library & Licensing", style = MaterialTheme.typography.titleLarge)

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Offline Reading Mode", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Read strictly from permitted offline & downloaded Bibles ($totalKb KB stored locally).",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Switch(
                        checked = settings.offlineModeOnly,
                        onCheckedChange = onToggleOfflineMode,
                        modifier = Modifier.testTag("offline_mode_switch")
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Rounded.Gavel, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        "Licensing Compliance: Koinonia only permits offline downloads for translations whose YouVersion or public-domain license explicitly authorizes local storage. Restricted versions remain streaming-only.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (downloadingPackCode != null && downloadProgressText != null) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(downloadProgressText, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }

            LazyColumn(
                modifier = Modifier.height(320.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(packs, key = { "${it.youVersionBibleId ?: "local"}_${it.code}" }) { pack ->
                    val sizeKb = (pack.storageBytes / 1024L).coerceAtLeast(if (pack.downloadedChaptersCount > 0) 1L else 0L)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = buildString {
                                        append("${pack.code} — ${pack.fullName}")
                                        pack.youVersionBibleId?.let { append(" (#$it)") }
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.weight(1f)
                                )
                                if (pack.code == settings.translation) {
                                    Text("ACTIVE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                            Text(pack.licenseSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (pack.offlinePermitted) {
                                Text(
                                    "Offline: ${pack.bundledChaptersCount} bundled + ${pack.downloadedChaptersCount} downloaded chapters ($sizeKb KB)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onDownloadPack(pack) },
                                        enabled = downloadingPackCode == null
                                    ) {
                                        Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Download 66-Book Pack")
                                    }
                                    if (pack.downloadedChaptersCount > 0) {
                                        OutlinedButton(onClick = { onClearPack(pack) }) {
                                            Text("Clear")
                                        }
                                    }
                                    if (pack.code != settings.translation) {
                                        TextButton(onClick = { onSelectTranslation(pack.code) }) {
                                            Text("Use")
                                        }
                                    }
                                }
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        pack.offlineRestrictionReason ?: "Streaming only under publisher license",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CompareVerseSheet(
    verse: BibleVerseItem,
    settings: ReaderSettings,
    onSelectTranslation: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text("Compare • ${verse.reference}", style = MaterialTheme.typography.titleLarge)
            Text(
                "Tap any version below to make it your active reading translation",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier.height(420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(BibleCorpus.translations, key = { it.code }) { tr ->
                    val isActive = tr.code == settings.translation
                    Card(
                        onClick = { onSelectTranslation(tr.code) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isActive) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${tr.code} — ${tr.fullName}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (isActive) {
                                    Text("ACTIVE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                            Text(
                                text = verse.textFor(tr.code),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = if (settings.serifFont) LoraFontFamily else JakartaSansFontFamily
                                )
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ReaderAppearanceSheet(
    settings: ReaderSettings,
    onUpdateFontSize: (Float) -> Unit,
    onUpdateLineSpacing: (Float) -> Unit,
    onUpdateSerifFont: (Boolean) -> Unit,
    onUpdateReaderTheme: (String) -> Unit,
    onUpdateTranslation: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Reading Experience", style = MaterialTheme.typography.titleLarge)
            Column {
                Text("Font Size: ${settings.fontSizeSp.toInt()}sp", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = settings.fontSizeSp,
                    onValueChange = onUpdateFontSize,
                    valueRange = 14f..26f
                )
            }
            Column {
                Text(
                    "Line Spacing: ${String.format(Locale.US, "%.2f", settings.lineSpacingMultiplier)}x",
                    style = MaterialTheme.typography.labelLarge
                )
                Slider(
                    value = settings.lineSpacingMultiplier,
                    onValueChange = onUpdateLineSpacing,
                    valueRange = 1.25f..1.95f
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Editorial Serif Font (Lora)", style = MaterialTheme.typography.titleSmall)
                Switch(checked = settings.serifFont, onCheckedChange = onUpdateSerifFont)
            }
            Text("Paper Theme", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ReaderThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = settings.readerTheme == mode.key,
                        onClick = { onUpdateReaderTheme(mode.key) },
                        label = { Text(mode.label.substringBefore(" ")) }
                    )
                }
            }
            Text("Bible Version (${settings.translation})", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(BibleTranslation.entries, key = { it.code }) { tr ->
                    FilterChip(
                        selected = settings.translation == tr.code,
                        onClick = { onUpdateTranslation(tr.code) },
                        label = { Text(tr.code) }
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
internal fun StudyVaultTab(
    notes: List<BibleNote>,
    bookmarks: List<BibleBookmark>,
    highlights: List<BibleHighlight>,
    onOpenChapter: (String, Int) -> Unit,
    onEditNote: (BibleNote) -> Unit,
    onDeleteNote: (String) -> Unit,
    onRemoveBookmark: (BibleBookmark) -> Unit,
    onRemoveHighlight: (BibleHighlight) -> Unit
) {
    var filterIndex by remember { mutableIntStateOf(0) } // 0=All, 1=Bookmarks, 2=Highlights, 3=Notes

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(selected = filterIndex == 0, onClick = { filterIndex = 0 }, label = { Text("All") })
                    }
                    item {
                        FilterChip(selected = filterIndex == 1, onClick = { filterIndex = 1 }, label = { Text("Bookmarks (${bookmarks.size})") })
                    }
                    item {
                        FilterChip(selected = filterIndex == 2, onClick = { filterIndex = 2 }, label = { Text("Highlights (${highlights.size})") })
                    }
                    item {
                        FilterChip(selected = filterIndex == 3, onClick = { filterIndex = 3 }, label = { Text("Notes (${notes.size})") })
                    }
                }
            }

            if (filterIndex == 0 || filterIndex == 3) {
                item { Text("Personal Study Notes", style = MaterialTheme.typography.titleLarge) }
                if (notes.isEmpty()) {
                    item { EmptyVaultCard("No notes yet", "Tap any verse while reading to write a personal Bible study note.") }
                } else {
                    items(notes, key = { "note_${it.id}" }) { note ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .clickable { onOpenChapter(note.book, note.chapter.toInt()) }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${note.book} ${note.chapter}:${note.verse}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(note.title, style = MaterialTheme.typography.titleMedium)
                                    Spacer(Modifier.height(4.dp))
                                    Text(note.body, style = MaterialTheme.typography.bodyMedium)
                                }
                                IconButton(onClick = { onEditNote(note) }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit note")
                                }
                                IconButton(onClick = { onDeleteNote(note.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete note")
                                }
                            }
                        }
                    }
                }
            }

            if (filterIndex == 0 || filterIndex == 1) {
                item {
                    Spacer(Modifier.height(4.dp))
                    Text("Bookmarked Verses", style = MaterialTheme.typography.titleLarge)
                }
                if (bookmarks.isEmpty()) {
                    item { EmptyVaultCard("No bookmarks yet", "Bookmark favourite Scriptures to revisit them anytime.") }
                } else {
                    items(bookmarks, key = { "bm_${it.id}" }) { bm ->
                        Card(
                            onClick = { onOpenChapter(bm.book, bm.chapter.toInt()) },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${bm.book} ${bm.chapter}:${bm.verse} • ${bm.translation}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(bm.verseText, style = MaterialTheme.typography.bodyMedium)
                                }
                                IconButton(onClick = { onRemoveBookmark(bm) }) {
                                    Icon(Icons.Rounded.BookmarkRemove, contentDescription = "Remove bookmark")
                                }
                            }
                        }
                    }
                }
            }

            if (filterIndex == 0 || filterIndex == 2) {
                item {
                    Spacer(Modifier.height(4.dp))
                    Text("Highlighted Scriptures", style = MaterialTheme.typography.titleLarge)
                }
                if (highlights.isEmpty()) {
                    item { EmptyVaultCard("No highlights yet", "Tap any verse while reading to highlight it in Gold, Sage, Sky, or Rose.") }
                } else {
                    items(highlights, key = { "hl_${it.id}" }) { hl ->
                        val swatch = when (hl.colorName) {
                            "Gold" -> HighlightGold
                            "Sage" -> HighlightSage
                            "Sky" -> HighlightSky
                            else -> HighlightRose
                        }
                        Card(
                            onClick = { onOpenChapter(hl.book, hl.chapter.toInt()) },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 4.dp)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${hl.book} ${hl.chapter}:${hl.verse} • ${hl.colorName}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(hl.verseText, style = MaterialTheme.typography.bodyMedium)
                                }
                                IconButton(onClick = { onRemoveHighlight(hl) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove highlight")
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
internal fun EmptyVaultCard(title: String, subtitle: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
