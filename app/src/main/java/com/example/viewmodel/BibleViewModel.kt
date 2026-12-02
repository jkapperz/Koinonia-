package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.BibleCorpus
import com.example.data.local.ChapterLoadResult
import com.example.data.local.OfflineBibleRepository
import com.example.data.local.ReaderPreferencesDataStore
import com.example.data.remote.BibleSyncRepository
import com.example.data.remote.UiState
import com.example.data.remote.YouVersionApiClient
import com.example.data.remote.YouVersionResult
import com.example.data.remote.unwrapFirestoreThrowable
import com.example.model.BibleBookmark
import com.example.model.BibleChapter
import com.example.model.BibleHighlight
import com.example.model.BibleNote
import com.example.model.BibleTranslation
import com.example.model.BibleVerseItem
import com.example.model.OfflinePackStatus
import com.example.model.PublicProfile
import com.example.model.ReaderSettings
import com.example.model.ReadingPlan
import com.example.model.ReadingPlanProgress
import com.example.model.YouVersionBibleVersion
import com.example.model.YouVersionConnectionState
import com.example.model.YouVersionErrorType
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ChapterReaderState {
    data object Loading : ChapterReaderState
    data class Ready(val chapter: BibleChapter) : ChapterReaderState
    data class Unavailable(
        val book: String,
        val chapterNumber: Int,
        val reason: String,
        val nearestBundledChapter: Int?
    ) : ChapterReaderState
    data class ApiError(
        val errorType: YouVersionErrorType,
        val title: String,
        val message: String,
        val book: String,
        val chapterNumber: Int,
        val retryAfterSeconds: Int? = null
    ) : ChapterReaderState
}

@OptIn(ExperimentalCoroutinesApi::class)
class BibleViewModel(
    private val repository: BibleSyncRepository,
    private val prefs: ReaderPreferencesDataStore,
    private val offlineRepo: OfflineBibleRepository,
    private val youVersionClient: YouVersionApiClient = YouVersionApiClient(),
    private val currentUserId: String,
    currentUser: FirebaseUser?
) : ViewModel() {

    private val _selectedBook = MutableStateFlow("John")
    val selectedBook: StateFlow<String> = _selectedBook.asStateFlow()

    private val _selectedChapter = MutableStateFlow(3)
    val selectedChapter: StateFlow<Int> = _selectedChapter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchTestamentFilter = MutableStateFlow("All")
    val searchTestamentFilter: StateFlow<String> = _searchTestamentFilter.asStateFlow()

    private val _searchStatusNote = MutableStateFlow<String?>(null)
    val searchStatusNote: StateFlow<String?> = _searchStatusNote.asStateFlow()

    private val _actionBanner = MutableStateFlow<String?>(null)
    val actionBanner: StateFlow<String?> = _actionBanner.asStateFlow()

    private val _reloadTrigger = MutableStateFlow(0)
    private val _offlinePacks = MutableStateFlow<List<OfflinePackStatus>>(emptyList())
    val offlinePacks: StateFlow<List<OfflinePackStatus>> = _offlinePacks.asStateFlow()

    private val _downloadingPackCode = MutableStateFlow<String?>(null)
    val downloadingPackCode: StateFlow<String?> = _downloadingPackCode.asStateFlow()

    private val _downloadProgressText = MutableStateFlow<String?>(null)
    val downloadProgressText: StateFlow<String?> = _downloadProgressText.asStateFlow()

    private val _youVersionState = MutableStateFlow<YouVersionConnectionState>(YouVersionConnectionState.Idle)
    val youVersionState: StateFlow<YouVersionConnectionState> = _youVersionState.asStateFlow()

    val readerSettings: StateFlow<ReaderSettings> = prefs.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ReaderSettings())

    val activeYouVersionVersion: StateFlow<YouVersionBibleVersion?> = combine(
        _youVersionState,
        readerSettings
    ) { conn, settings ->
        val versions = (conn as? YouVersionConnectionState.Connected)?.versions.orEmpty()
        if (versions.isEmpty()) {
            null
        } else {
            versions.firstOrNull { it.id == settings.selectedYouVersionBibleId }
                ?: versions.firstOrNull { it.abbreviation.equals(settings.translation, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val chapterReaderState: StateFlow<ChapterReaderState> = combine(
        _selectedBook,
        _selectedChapter,
        readerSettings.map { Triple(it.translation, it.offlineModeOnly, it.selectedYouVersionBibleId) }.distinctUntilChanged(),
        activeYouVersionVersion,
        _reloadTrigger
    ) { book, chap, (translation, offlineOnly, _), activeYv, _ ->
        ReaderLoadKey(book, chap, translation, offlineOnly, activeYv)
    }.flatMapLatest { key ->
        flow {
            if (key.activeYv == null) {
                val bundled = BibleCorpus.findBundledChapter(key.book, key.chapter)
                if (bundled != null) {
                    val tr = BibleTranslation.entries.firstOrNull { it.code == key.translation } ?: BibleTranslation.WEB
                    emit(
                        ChapterReaderState.Ready(
                            bundled.copy(
                                isOfflineBundled = true,
                                isDownloadedLocal = true,
                                translationCode = tr.code,
                                copyrightAttribution = tr.licenseSummary,
                                publisherName = tr.attribution,
                                offlinePermitted = true,
                                isFromYouVersionApi = false
                            )
                        )
                    )
                    return@flow
                }
            }

            emit(ChapterReaderState.Loading)
            when (
                val result = offlineRepo.loadChapter(
                    book = key.book,
                    chapterNumber = key.chapter,
                    translationCode = key.translation,
                    offlineModeOnly = key.offlineOnly,
                    activeYouVersionVersion = key.activeYv
                )
            ) {
                is ChapterLoadResult.Loaded -> emit(ChapterReaderState.Ready(result.chapter))
                is ChapterLoadResult.OfflineUnavailable -> emit(
                    ChapterReaderState.Unavailable(
                        book = result.book,
                        chapterNumber = result.chapterNumber,
                        reason = result.reason,
                        nearestBundledChapter = result.nearestBundledChapter
                    )
                )
                is ChapterLoadResult.ApiError -> emit(
                    ChapterReaderState.ApiError(
                        errorType = result.errorType,
                        title = result.title,
                        message = result.message,
                        book = result.book,
                        chapterNumber = result.chapterNumber,
                        retryAfterSeconds = result.retryAfterSeconds
                    )
                )
            }
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        ChapterReaderState.Ready(BibleCorpus.getChapter("John", 3))
    )

    val searchResults: StateFlow<List<BibleVerseItem>> = combine(
        _searchQuery,
        _searchTestamentFilter,
        readerSettings.map { it.translation to it.offlineModeOnly }.distinctUntilChanged(),
        activeYouVersionVersion,
        _reloadTrigger
    ) { query, testament, (translation, offlineOnly), activeYv, _ ->
        SearchLoadKey(query, testament, translation, offlineOnly, activeYv)
    }.flatMapLatest { key ->
        flow {
            val (results, note) = offlineRepo.searchScripture(
                query = key.query,
                translationCode = key.translation,
                testamentFilter = key.testament,
                offlineModeOnly = key.offlineOnly,
                activeYouVersionVersion = key.activeYv
            )
            _searchStatusNote.value = note
            emit(results)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val highlightsState: StateFlow<UiState<List<BibleHighlight>>> = repository.observeHighlights(currentUserId)
        .map<List<BibleHighlight>, UiState<List<BibleHighlight>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreThrowable(error)
            Log.w(TAG, "Error observing highlights", root)
            emit(UiState.Error(root.message ?: "Failed to load highlights"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val bookmarksState: StateFlow<UiState<List<BibleBookmark>>> = repository.observeBookmarks(currentUserId)
        .map<List<BibleBookmark>, UiState<List<BibleBookmark>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreThrowable(error)
            Log.w(TAG, "Error observing bookmarks", root)
            emit(UiState.Error(root.message ?: "Failed to load bookmarks"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val notesState: StateFlow<UiState<List<BibleNote>>> = repository.observeNotes(currentUserId)
        .map<List<BibleNote>, UiState<List<BibleNote>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreThrowable(error)
            Log.w(TAG, "Error observing notes", root)
            emit(UiState.Error(root.message ?: "Failed to load notes"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val readingPlansState: StateFlow<UiState<List<ReadingPlanProgress>>> = repository.observeReadingPlans(currentUserId)
        .map<List<ReadingPlanProgress>, UiState<List<ReadingPlanProgress>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreThrowable(error)
            Log.w(TAG, "Error observing reading plans", root)
            emit(UiState.Error(root.message ?: "Failed to load reading plans"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val publicProfilesState: StateFlow<UiState<List<PublicProfile>>> = repository.observePublicProfiles()
        .map<List<PublicProfile>, UiState<List<PublicProfile>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreThrowable(error)
            Log.w(TAG, "Error observing public profiles", root)
            emit(UiState.Error(root.message ?: "Failed to load community profiles"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    init {
        if (currentUser != null) {
            viewModelScope.launch {
                repository.ensureUserProfile(currentUser)
            }
        }
        refreshYouVersionTranslations()
    }

    fun refreshYouVersionTranslations() = viewModelScope.launch {
        _youVersionState.value = YouVersionConnectionState.Loading
        when (val result = youVersionClient.fetchEnglishTranslations()) {
            is YouVersionResult.Success -> {
                val versions = result.data
                _youVersionState.value = YouVersionConnectionState.Connected(
                    versions = versions,
                    usingServerProxy = true
                )
                val currentId = readerSettings.value.selectedYouVersionBibleId
                if (currentId == 0 && versions.isNotEmpty()) {
                    val preferred = versions.firstOrNull {
                        it.abbreviation.equals(readerSettings.value.translation, ignoreCase = true)
                    } ?: versions.first()
                    prefs.updateYouVersionBibleSelection(preferred.id, preferred.abbreviation)
                }
                _offlinePacks.value = offlineRepo.getOfflinePackStatuses(versions)
            }
            is YouVersionResult.Failure -> {
                _youVersionState.value = YouVersionConnectionState.Disconnected(
                    errorType = result.errorType,
                    title = result.title,
                    message = result.message,
                    retryAfterSeconds = result.retryAfterSeconds
                )
                _offlinePacks.value = offlineRepo.getOfflinePackStatuses(emptyList())
            }
        }
    }

    fun selectYouVersionTranslation(version: YouVersionBibleVersion) = viewModelScope.launch {
        prefs.updateYouVersionBibleSelection(version.id, version.abbreviation)
        // Fetch detailed metadata (copyright/publisher) for selected Bible ID if needed
        val metaRes = youVersionClient.fetchBibleMetadata(version.id)
        if (metaRes is YouVersionResult.Success) {
            val currentConn = _youVersionState.value
            if (currentConn is YouVersionConnectionState.Connected) {
                val updatedList = currentConn.versions.map {
                    if (it.id == version.id) metaRes.data else it
                }
                _youVersionState.value = currentConn.copy(versions = updatedList)
                _offlinePacks.value = offlineRepo.getOfflinePackStatuses(updatedList)
            }
        }
        _reloadTrigger.value += 1
    }

    fun switchToFallbackOfflineTranslation(code: String) = viewModelScope.launch {
        prefs.updateYouVersionBibleSelection(bibleId = 0, abbreviation = code)
        _reloadTrigger.value += 1
    }

    fun selectChapter(book: String, chapter: Int) {
        _selectedBook.value = book
        _selectedChapter.value = chapter
    }

    fun retryLoadChapter() {
        _reloadTrigger.value += 1
        refreshOfflinePacks()
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateSearchTestamentFilter(filter: String) {
        _searchTestamentFilter.value = filter
    }

    fun clearBanner() {
        _actionBanner.value = null
    }

    fun updateTranslation(code: String) = viewModelScope.launch {
        val versions = (_youVersionState.value as? YouVersionConnectionState.Connected)?.versions.orEmpty()
        val matchingYv = versions.firstOrNull { it.abbreviation.equals(code, ignoreCase = true) }
        if (matchingYv != null) {
            selectYouVersionTranslation(matchingYv)
        } else {
            prefs.updateYouVersionBibleSelection(bibleId = 0, abbreviation = code)
        }
    }

    fun updateOfflineModeOnly(offlineOnly: Boolean) = viewModelScope.launch {
        prefs.updateOfflineModeOnly(offlineOnly)
        _actionBanner.value = if (offlineOnly) {
            "Offline Reading Mode enabled"
        } else {
            "Online YouVersion streaming & licensed caching enabled"
        }
    }

    fun refreshOfflinePacks() = viewModelScope.launch {
        val versions = (_youVersionState.value as? YouVersionConnectionState.Connected)?.versions.orEmpty()
        _offlinePacks.value = offlineRepo.getOfflinePackStatuses(versions)
    }

    fun downloadPackForTranslation(pack: OfflinePackStatus) {
        if (_downloadingPackCode.value != null) return
        if (!pack.offlinePermitted) {
            _actionBanner.value = pack.offlineRestrictionReason
                ?: "${pack.code} offline storage is restricted by publisher license"
            return
        }
        viewModelScope.launch {
            val versions = (_youVersionState.value as? YouVersionConnectionState.Connected)?.versions.orEmpty()
            val yvMeta = pack.youVersionBibleId?.let { id -> versions.firstOrNull { it.id == id } }
            _downloadingPackCode.value = pack.code
            _downloadProgressText.value = "Preparing ${pack.code} offline pack..."
            val (count, errorNote) = offlineRepo.downloadEssentialPackForTranslation(
                translationCode = pack.code,
                youVersionVersion = yvMeta
            ) { done, total ->
                _downloadProgressText.value = "Downloading ${pack.code} ($done/$total books)..."
            }
            _downloadingPackCode.value = null
            _downloadProgressText.value = null
            refreshOfflinePacks()
            _reloadTrigger.value += 1
            _actionBanner.value = when {
                errorNote != null -> errorNote
                count > 0 -> "${pack.code} offline pack ready ($count chapters cached locally)"
                else -> "Could not reach Bible server; bundled offline chapters remain available"
            }
        }
    }

    fun downloadCurrentBookOffline(bookName: String) {
        if (_downloadingPackCode.value != null) return
        val yvMeta = activeYouVersionVersion.value
        val code = yvMeta?.abbreviation ?: readerSettings.value.translation
        if (yvMeta != null && !yvMeta.offlinePermitted) {
            _actionBanner.value = yvMeta.offlineLicenseNote
            return
        }
        viewModelScope.launch {
            _downloadingPackCode.value = code
            _downloadProgressText.value = "Caching $bookName ($code)..."
            val (count, errorNote) = offlineRepo.downloadBookForOffline(
                book = bookName,
                translationCode = code,
                youVersionVersion = yvMeta
            ) { done, total ->
                _downloadProgressText.value = "Downloading $bookName ($done/$total chapters)..."
            }
            _downloadingPackCode.value = null
            _downloadProgressText.value = null
            refreshOfflinePacks()
            _reloadTrigger.value += 1
            _actionBanner.value = when {
                errorNote != null -> errorNote
                count > 0 -> "Saved $count chapters of $bookName for offline reading"
                else -> "Unable to download $bookName right now"
            }
        }
    }

    fun clearDownloadedPack(pack: OfflinePackStatus) = viewModelScope.launch {
        val key = pack.youVersionBibleId?.let { "YV_$it" } ?: pack.code
        offlineRepo.clearDownloadedTranslation(key)
        refreshOfflinePacks()
        _reloadTrigger.value += 1
        _actionBanner.value = "Removed downloaded ${pack.code} cache"
    }

    fun updateFontSize(sizeSp: Float) = viewModelScope.launch {
        prefs.updateFontSize(sizeSp)
    }

    fun updateSerifFont(serif: Boolean) = viewModelScope.launch {
        prefs.updateSerifFont(serif)
    }

    fun updateLineSpacing(multiplier: Float) = viewModelScope.launch {
        prefs.updateLineSpacing(multiplier)
    }

    fun updateReaderTheme(themeKey: String) = viewModelScope.launch {
        prefs.updateReaderTheme(themeKey)
    }

    fun updateReminderSettings(
        dailyVerse: Boolean,
        prayer: Boolean,
        events: Boolean,
        hour: Int,
        minute: Int
    ) = viewModelScope.launch {
        prefs.updateReminders(dailyVerse, prayer, events, hour, minute)
        _actionBanner.value = "Reminder preferences saved"
    }

    fun setHighlight(verse: BibleVerseItem, translation: String, colorName: String?) = viewModelScope.launch {
        val result = repository.setHighlight(verse, translation, colorName)
        _actionBanner.value = if (result.isSuccess) {
            if (colorName == null) "Highlight removed" else "Highlighted ${verse.reference} ($colorName)"
        } else {
            result.exceptionOrNull()?.message ?: "Could not save highlight"
        }
    }

    fun toggleBookmark(verse: BibleVerseItem, translation: String, bookmarked: Boolean) = viewModelScope.launch {
        val result = repository.toggleBookmark(verse, translation, bookmarked)
        _actionBanner.value = if (result.isSuccess) {
            if (bookmarked) "Removed bookmark" else "Bookmarked ${verse.reference}"
        } else {
            result.exceptionOrNull()?.message ?: "Could not update bookmark"
        }
    }

    fun saveNote(verse: BibleVerseItem, title: String, body: String) = viewModelScope.launch {
        val result = repository.saveNote(verse, title, body)
        _actionBanner.value = if (result.isSuccess) {
            "Saved study note for ${verse.reference}"
        } else {
            result.exceptionOrNull()?.message ?: "Could not save note"
        }
    }

    fun deleteNote(noteId: String) = viewModelScope.launch {
        val result = repository.deleteNote(noteId)
        _actionBanner.value = if (result.isSuccess) {
            "Deleted study note"
        } else {
            result.exceptionOrNull()?.message ?: "Could not delete note"
        }
    }

    fun togglePlanDay(plan: ReadingPlan, dayNumber: Int) = viewModelScope.launch {
        val result = repository.togglePlanDay(plan, dayNumber)
        if (result.isFailure) {
            _actionBanner.value = result.exceptionOrNull()?.message ?: "Could not update reading plan"
        }
    }

    fun updateProfile(
        displayName: String,
        bio: String,
        favoriteVerse: String,
        churchName: String,
        photoUrl: String?
    ) = viewModelScope.launch {
        val result = repository.updateMyProfile(displayName, bio, favoriteVerse, churchName, photoUrl)
        _actionBanner.value = if (result.isSuccess) {
            "Profile updated"
        } else {
            result.exceptionOrNull()?.message ?: "Failed to update profile"
        }
    }

    fun toggleFollow(targetUid: String, follow: Boolean) = viewModelScope.launch {
        repository.toggleFollow(targetUid, follow)
    }

    private data class ReaderLoadKey(
        val book: String,
        val chapter: Int,
        val translation: String,
        val offlineOnly: Boolean,
        val activeYv: YouVersionBibleVersion?
    )

    private data class SearchLoadKey(
        val query: String,
        val testament: String,
        val translation: String,
        val offlineOnly: Boolean,
        val activeYv: YouVersionBibleVersion?
    )

    private companion object {
        const val TAG = "BibleViewModel"
    }
}
