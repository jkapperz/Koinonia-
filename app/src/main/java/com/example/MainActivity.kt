package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.OfflineBibleRepository
import com.example.data.local.ReaderPreferencesDataStore
import com.example.data.remote.BibleSyncRepository
import com.example.data.remote.FellowshipRepository
import com.example.data.remote.UiState
import com.example.data.remote.YouVersionApiClient
import com.example.model.BibleVerseItem
import com.example.model.ReaderThemeMode
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOut
import com.example.ui.screens.BibleScreen
import com.example.ui.screens.FellowshipScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MeetingRoomScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.WatchScreen
import com.example.ui.theme.KoinoniaTheme
import com.example.viewmodel.BibleViewModel
import com.example.viewmodel.FellowshipViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_HOME = "home"
const val ROUTE_BIBLE = "bible"
const val ROUTE_FELLOWSHIP = "fellowship"
const val ROUTE_WATCH = "watch"
const val ROUTE_PROFILE = "profile"

private enum class MainTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME(ROUTE_HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    BIBLE(ROUTE_BIBLE, "Bible", Icons.Rounded.AutoStories, Icons.Outlined.AutoStories),
    FELLOWSHIP(ROUTE_FELLOWSHIP, "Fellowship", Icons.Rounded.Groups, Icons.Outlined.Groups),
    WATCH(ROUTE_WATCH, "Watch", Icons.Rounded.PlayCircle, Icons.Outlined.PlayCircle),
    PROFILE(ROUTE_PROFILE, "Profile", Icons.Rounded.Person, Icons.Outlined.Person)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KoinoniaTheme {
                AppRoot()
            }
        }
    }
}

@Composable
fun AppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            KoinoniaAuthenticatedApp(currentUser = user)
        }
    }
}

@Composable
private fun KoinoniaAuthenticatedApp(currentUser: FirebaseUser) {
    val uid = currentUser.uid
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val bibleViewModel: BibleViewModel = viewModel(
        key = "bible_$uid",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                val yvClient = YouVersionApiClient()
                BibleViewModel(
                    repository = BibleSyncRepository(db),
                    prefs = ReaderPreferencesDataStore(app),
                    offlineRepo = OfflineBibleRepository(app, yvClient),
                    youVersionClient = yvClient,
                    currentUserId = uid,
                    currentUser = currentUser
                )
            }
        }
    )

    val fellowshipViewModel: FellowshipViewModel = viewModel(
        key = "fellowship_$uid",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                FellowshipViewModel(
                    repository = FellowshipRepository(db),
                    currentUserId = uid
                )
            }
        }
    )

    val readerSettings by bibleViewModel.readerSettings.collectAsStateWithLifecycle()
    val selectedBook by bibleViewModel.selectedBook.collectAsStateWithLifecycle()
    val selectedChapterNumber by bibleViewModel.selectedChapter.collectAsStateWithLifecycle()
    val chapterReaderState by bibleViewModel.chapterReaderState.collectAsStateWithLifecycle()
    val youVersionState by bibleViewModel.youVersionState.collectAsStateWithLifecycle()
    val searchQuery by bibleViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchTestamentFilter by bibleViewModel.searchTestamentFilter.collectAsStateWithLifecycle()
    val searchResults by bibleViewModel.searchResults.collectAsStateWithLifecycle()
    val searchStatusNote by bibleViewModel.searchStatusNote.collectAsStateWithLifecycle()
    val offlinePacks by bibleViewModel.offlinePacks.collectAsStateWithLifecycle()
    val downloadingPackCode by bibleViewModel.downloadingPackCode.collectAsStateWithLifecycle()
    val downloadProgressText by bibleViewModel.downloadProgressText.collectAsStateWithLifecycle()
    val highlightsState by bibleViewModel.highlightsState.collectAsStateWithLifecycle()
    val bookmarksState by bibleViewModel.bookmarksState.collectAsStateWithLifecycle()
    val notesState by bibleViewModel.notesState.collectAsStateWithLifecycle()
    val plansState by bibleViewModel.readingPlansState.collectAsStateWithLifecycle()
    val profilesState by bibleViewModel.publicProfilesState.collectAsStateWithLifecycle()
    val bibleBanner by bibleViewModel.actionBanner.collectAsStateWithLifecycle()

    val prayersState by fellowshipViewModel.prayersState.collectAsStateWithLifecycle()
    val communitiesState by fellowshipViewModel.communitiesState.collectAsStateWithLifecycle()
    val eventsState by fellowshipViewModel.eventsState.collectAsStateWithLifecycle()
    val meetingsState by fellowshipViewModel.meetingsState.collectAsStateWithLifecycle()
    val chatsState by fellowshipViewModel.chatsState.collectAsStateWithLifecycle()
    val videosState by fellowshipViewModel.videosState.collectAsStateWithLifecycle()
    val livestreamsState by fellowshipViewModel.livestreamsState.collectAsStateWithLifecycle()

    val activeMeetingId by fellowshipViewModel.activeMeetingId.collectAsStateWithLifecycle()
    val meetingParticipants by fellowshipViewModel.activeMeetingParticipants.collectAsStateWithLifecycle()
    val meetingMessages by fellowshipViewModel.activeMeetingMessages.collectAsStateWithLifecycle()
    val activeChat by fellowshipViewModel.activeChat.collectAsStateWithLifecycle()
    val activeChatMessages by fellowshipViewModel.activeChatMessages.collectAsStateWithLifecycle()
    val activeLivestream by fellowshipViewModel.activeLivestream.collectAsStateWithLifecycle()
    val livestreamMessages by fellowshipViewModel.activeLivestreamMessages.collectAsStateWithLifecycle()
    val fellowshipBanner by fellowshipViewModel.statusBanner.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableStateOf(MainTab.HOME) }
    var fellowshipSubTab by remember { mutableIntStateOf(0) }
    var verseToShare by remember { mutableStateOf<BibleVerseItem?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(bibleBanner) {
        bibleBanner?.let {
            snackbarHostState.showSnackbar(it)
            bibleViewModel.clearBanner()
        }
    }

    LaunchedEffect(fellowshipBanner) {
        fellowshipBanner?.let {
            snackbarHostState.showSnackbar(it)
            fellowshipViewModel.clearBanner()
        }
    }

    if (selectedTab != MainTab.HOME && activeMeetingId == null && activeChat == null && activeLivestream == null) {
        BackHandler { selectedTab = MainTab.HOME }
    }

    val activeMeetings = (meetingsState as? UiState.Success)?.data.orEmpty()
    val activeMeeting = activeMeetingId?.let { id -> activeMeetings.firstOrNull { it.id == id } }

    KoinoniaTheme(
        darkTheme = readerSettings.readerTheme == ReaderThemeMode.VESPERS.key ||
            androidx.compose.foundation.isSystemInDarkTheme()
    ) {
        if (activeMeeting != null) {
            MeetingRoomScreen(
                meeting = activeMeeting,
                currentUserId = uid,
                activeTranslation = readerSettings.translation,
                participants = meetingParticipants,
                messages = meetingMessages,
                onUpdateControls = { mic, cam, hand ->
                    fellowshipViewModel.updateMyMeetingControls(activeMeeting.id, mic, cam, hand)
                },
                onHostMuteParticipant = { targetUid, mute ->
                    fellowshipViewModel.hostMuteParticipant(activeMeeting.id, targetUid, mute)
                },
                onToggleRecording = { fellowshipViewModel.toggleRecording(activeMeeting) },
                onToggleScreenShare = { fellowshipViewModel.toggleScreenShare(activeMeeting) },
                onShareVerse = { ref, text ->
                    fellowshipViewModel.shareVerseToMeeting(activeMeeting.id, ref, text)
                },
                onSendChat = { msg -> fellowshipViewModel.sendMeetingMessage(activeMeeting.id, msg) },
                onLeave = { fellowshipViewModel.leaveMeetingRoom() },
                onEndMeeting = { fellowshipViewModel.endMeeting(activeMeeting.id) }
            )
            return@KoinoniaTheme
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!useRail && activeChat == null && activeLivestream == null) {
                        NavigationBar(windowInsets = WindowInsets.navigationBars) {
                            MainTab.entries.forEach { tab ->
                                val isSelected = selectedTab == tab
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { selectedTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail && activeChat == null && activeLivestream == null) {
                        NavigationRail {
                            MainTab.entries.forEach { tab ->
                                val isSelected = selectedTab == tab
                                NavigationRailItem(
                                    selected = isSelected,
                                    onClick = { selectedTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag("rail_${tab.route}")
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        when (selectedTab) {
                            MainTab.HOME -> {
                                HomeScreen(
                                    displayName = currentUser.displayName ?: "Believer",
                                    readerSettings = readerSettings,
                                    youVersionState = youVersionState,
                                    bookmarksState = bookmarksState,
                                    plansState = plansState,
                                    meetingsState = meetingsState,
                                    prayersState = prayersState,
                                    eventsState = eventsState,
                                    livestreamsState = livestreamsState,
                                    onOpenBibleChapter = { book, chapter ->
                                        bibleViewModel.selectChapter(book, chapter)
                                        selectedTab = MainTab.BIBLE
                                    },
                                    onUpdateTranslation = { bibleViewModel.switchToFallbackOfflineTranslation(it) },
                                    onSelectYouVersionVersion = { bibleViewModel.selectYouVersionTranslation(it) },
                                    onRetryYouVersion = { bibleViewModel.refreshYouVersionTranslations() },
                                    onToggleDailyBookmark = { verse, bookmarked ->
                                        bibleViewModel.toggleBookmark(verse, readerSettings.translation, bookmarked)
                                    },
                                    onStartMeeting = { title, type ->
                                        fellowshipViewModel.createAndEnterMeeting(title, type)
                                    },
                                    onJoinMeetingByCode = { code ->
                                        fellowshipViewModel.joinMeetingByCode(code)
                                    },
                                    onEnterMeeting = { meeting ->
                                        fellowshipViewModel.enterMeeting(meeting)
                                    },
                                    onPrayForRequest = { prayerId ->
                                        fellowshipViewModel.prayForRequest(prayerId)
                                    },
                                    onOpenFellowshipTab = { subTab ->
                                        fellowshipSubTab = subTab
                                        selectedTab = MainTab.FELLOWSHIP
                                    },
                                    onOpenLivestream = { stream ->
                                        fellowshipViewModel.openLivestream(stream)
                                        selectedTab = MainTab.WATCH
                                    }
                                )
                            }

                            MainTab.BIBLE -> {
                                BibleScreen(
                                    selectedBook = selectedBook,
                                    selectedChapterNumber = selectedChapterNumber,
                                    chapterReaderState = chapterReaderState,
                                    youVersionState = youVersionState,
                                    settings = readerSettings,
                                    searchQuery = searchQuery,
                                    searchTestamentFilter = searchTestamentFilter,
                                    searchResults = searchResults,
                                    searchStatusNote = searchStatusNote,
                                    offlinePacks = offlinePacks,
                                    downloadingPackCode = downloadingPackCode,
                                    downloadProgressText = downloadProgressText,
                                    highlightsState = highlightsState,
                                    bookmarksState = bookmarksState,
                                    notesState = notesState,
                                    plansState = plansState,
                                    onSelectChapter = { book, chap -> bibleViewModel.selectChapter(book, chap) },
                                    onRetryLoadChapter = { bibleViewModel.retryLoadChapter() },
                                    onSearchQueryChange = { bibleViewModel.updateSearchQuery(it) },
                                    onSearchTestamentFilterChange = { bibleViewModel.updateSearchTestamentFilter(it) },
                                    onUpdateTranslation = { bibleViewModel.updateTranslation(it) },
                                    onSelectYouVersionVersion = { bibleViewModel.selectYouVersionTranslation(it) },
                                    onRetryYouVersion = { bibleViewModel.refreshYouVersionTranslations() },
                                    onSwitchFallbackTranslation = { bibleViewModel.switchToFallbackOfflineTranslation(it) },
                                    onToggleOfflineMode = { bibleViewModel.updateOfflineModeOnly(it) },
                                    onDownloadPack = { bibleViewModel.downloadPackForTranslation(it) },
                                    onDownloadBookOffline = { book ->
                                        bibleViewModel.downloadCurrentBookOffline(book)
                                    },
                                    onClearPack = { bibleViewModel.clearDownloadedPack(it) },
                                    onUpdateFontSize = { bibleViewModel.updateFontSize(it) },
                                    onUpdateSerifFont = { bibleViewModel.updateSerifFont(it) },
                                    onUpdateLineSpacing = { bibleViewModel.updateLineSpacing(it) },
                                    onUpdateReaderTheme = { bibleViewModel.updateReaderTheme(it) },
                                    onHighlightVerse = { verse, color ->
                                        bibleViewModel.setHighlight(verse, readerSettings.translation, color)
                                    },
                                    onToggleBookmark = { verse, bookmarked ->
                                        bibleViewModel.toggleBookmark(verse, readerSettings.translation, bookmarked)
                                    },
                                    onSaveNote = { verse, title, body ->
                                        bibleViewModel.saveNote(verse, title, body)
                                    },
                                    onDeleteNote = { bibleViewModel.deleteNote(it) },
                                    onTogglePlanDay = { plan, day -> bibleViewModel.togglePlanDay(plan, day) },
                                    onShareVerseToFellowship = { verse -> verseToShare = verse }
                                )
                            }

                            MainTab.FELLOWSHIP -> {
                                FellowshipScreen(
                                    selectedSubTab = fellowshipSubTab,
                                    onSelectSubTab = { fellowshipSubTab = it },
                                    currentUserId = uid,
                                    activeTranslation = readerSettings.translation,
                                    meetingsState = meetingsState,
                                    chatsState = chatsState,
                                    activeChat = activeChat,
                                    activeChatMessages = activeChatMessages,
                                    prayersState = prayersState,
                                    communitiesState = communitiesState,
                                    eventsState = eventsState,
                                    onCreateMeeting = { title, type ->
                                        fellowshipViewModel.createAndEnterMeeting(title, type)
                                    },
                                    onJoinMeetingByCode = { code ->
                                        fellowshipViewModel.joinMeetingByCode(code)
                                    },
                                    onEnterMeeting = { meeting ->
                                        fellowshipViewModel.enterMeeting(meeting)
                                    },
                                    onOpenChat = { chat -> fellowshipViewModel.openChat(chat) },
                                    onCreateChat = { title, type ->
                                        fellowshipViewModel.createChatRoom(title, type)
                                    },
                                    onSendChatMessage = { chat, type, text, vRef, vText, attach, dur, rId, rPrev ->
                                        fellowshipViewModel.sendChatMessage(chat, type, text, vRef, vText, attach, dur, rId, rPrev)
                                    },
                                    onReactChatMessage = { chatId, msg, emoji ->
                                        fellowshipViewModel.reactToMessage(chatId, msg, emoji)
                                    },
                                    onCreatePrayer = { title, body, cat ->
                                        fellowshipViewModel.createPrayer(title, body, cat)
                                    },
                                    onPrayForRequest = { fellowshipViewModel.prayForRequest(it) },
                                    onMarkPrayerAnswered = { id, praise ->
                                        fellowshipViewModel.markPrayerAnswered(id, praise)
                                    },
                                    onCreateCommunity = { name, desc, cat, study ->
                                        fellowshipViewModel.createCommunity(name, desc, cat, study)
                                    },
                                    onToggleJoinCommunity = { fellowshipViewModel.toggleJoinCommunity(it) },
                                    onCreateEvent = { title, desc, cat, loc, time, code ->
                                        fellowshipViewModel.createEvent(title, desc, cat, loc, time, code)
                                    },
                                    onToggleEventRsvp = { fellowshipViewModel.toggleEventRsvp(it) }
                                )
                            }

                            MainTab.WATCH -> {
                                WatchScreen(
                                    videosState = videosState,
                                    livestreamsState = livestreamsState,
                                    activeLivestream = activeLivestream,
                                    livestreamMessages = livestreamMessages,
                                    currentUserId = uid,
                                    onPublishVideo = { title, desc, cat, dur, shortForm, thumb ->
                                        fellowshipViewModel.publishVideo(title, desc, cat, dur, shortForm, thumb)
                                    },
                                    onIncrementVideoAmen = { fellowshipViewModel.incrementVideoAmen(it) },
                                    onOpenLivestream = { fellowshipViewModel.openLivestream(it) },
                                    onStartLivestream = { title, cat -> fellowshipViewModel.startLivestream(title, cat) },
                                    onSendLivestreamMessage = { id, text, kind ->
                                        fellowshipViewModel.sendLivestreamMessage(id, text, kind)
                                    },
                                    onEndLivestream = { fellowshipViewModel.endLivestream(it) }
                                )
                            }

                            MainTab.PROFILE -> {
                                ProfileScreen(
                                    currentUserId = uid,
                                    fallbackDisplayName = currentUser.displayName ?: "Believer",
                                    fallbackPhotoUrl = currentUser.photoUrl?.toString(),
                                    profilesState = profilesState,
                                    bookmarksState = bookmarksState,
                                    notesState = notesState,
                                    readerSettings = readerSettings,
                                    onUpdateProfile = { name, bio, verse, church, photo ->
                                        bibleViewModel.updateProfile(name, bio, verse, church, photo)
                                    },
                                    onToggleFollow = { targetUid, follow ->
                                        bibleViewModel.toggleFollow(targetUid, follow)
                                    },
                                    onMessageBeliever = { person ->
                                        fellowshipViewModel.createChatRoom(
                                            title = person.displayName,
                                            chatType = "Direct",
                                            memberUids = listOf(person.userId)
                                        )
                                        fellowshipSubTab = 1
                                        selectedTab = MainTab.FELLOWSHIP
                                    },
                                    onUpdateReminders = { daily, prayer, events, hour, min ->
                                        bibleViewModel.updateReminderSettings(daily, prayer, events, hour, min)
                                    },
                                    onSignOut = {
                                        signOut(credentialManager = credentialManager, scope = scope)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        verseToShare?.let { verse ->
            val chats = (chatsState as? UiState.Success)?.data.orEmpty()
            AlertDialog(
                onDismissRequest = { verseToShare = null },
                title = { Text("Share ${verse.reference}") },
                text = {
                    val targetChat = chats.firstOrNull()
                    if (targetChat != null) {
                        Text("Send this verse to \"${targetChat.title}\" chat?")
                    } else {
                        Text("Create a new Fellowship Chat and share ${verse.reference} there?")
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        val existingChat = chats.firstOrNull()
                        if (existingChat != null) {
                            fellowshipViewModel.sendChatMessage(
                                chat = existingChat,
                                messageType = "verse",
                                text = "Shared ${verse.reference}",
                                verseRef = verse.reference,
                                verseText = verse.textFor(readerSettings.translation)
                            )
                            fellowshipViewModel.openChat(existingChat)
                        } else {
                            fellowshipViewModel.createChatRoom("Scripture Sharing", "Group")
                        }
                        fellowshipSubTab = 1
                        selectedTab = MainTab.FELLOWSHIP
                        verseToShare = null
                    }) {
                        Text("Send")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { verseToShare = null }) { Text("Cancel") }
                }
            )
        }
    }
}
