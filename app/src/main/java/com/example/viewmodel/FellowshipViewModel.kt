package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.remote.FellowshipRepository
import com.example.data.remote.UiState
import com.example.data.remote.unwrapFirestoreThrowable
import com.example.model.ChatMessage
import com.example.model.ChatRoom
import com.example.model.ChristianVideo
import com.example.model.Community
import com.example.model.FellowshipEvent
import com.example.model.FellowshipMeeting
import com.example.model.LivestreamMessage
import com.example.model.LivestreamSession
import com.example.model.MeetingMessage
import com.example.model.MeetingParticipant
import com.example.model.PrayerRequest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class FellowshipViewModel(
    private val repository: FellowshipRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _activeMeetingId = MutableStateFlow<String?>(null)
    val activeMeetingId: StateFlow<String?> = _activeMeetingId.asStateFlow()

    private val _activeChat = MutableStateFlow<ChatRoom?>(null)
    val activeChat: StateFlow<ChatRoom?> = _activeChat.asStateFlow()

    private val _activeLivestream = MutableStateFlow<LivestreamSession?>(null)
    val activeLivestream: StateFlow<LivestreamSession?> = _activeLivestream.asStateFlow()

    val prayersState: StateFlow<UiState<List<PrayerRequest>>> = repository.observePublicPrayers()
        .map<List<PrayerRequest>, UiState<List<PrayerRequest>>> { list ->
            UiState.Success(list.sortedByDescending { it.createdAt?.seconds ?: 0L })
        }
        .catch { e ->
            val root = unwrapFirestoreThrowable(e)
            Log.w(TAG, "Error observing prayers", root)
            emit(UiState.Error(root.message ?: "Failed to load prayers"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val communitiesState: StateFlow<UiState<List<Community>>> = repository.observeCommunities()
        .map<List<Community>, UiState<List<Community>>> { list ->
            UiState.Success(list.sortedByDescending { it.memberCount })
        }
        .catch { e ->
            val root = unwrapFirestoreThrowable(e)
            Log.w(TAG, "Error observing communities", root)
            emit(UiState.Error(root.message ?: "Failed to load communities"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val eventsState: StateFlow<UiState<List<FellowshipEvent>>> = repository.observeEvents()
        .map<List<FellowshipEvent>, UiState<List<FellowshipEvent>>> { list ->
            UiState.Success(list.sortedByDescending { it.createdAt?.seconds ?: 0L })
        }
        .catch { e ->
            val root = unwrapFirestoreThrowable(e)
            Log.w(TAG, "Error observing events", root)
            emit(UiState.Error(root.message ?: "Failed to load events"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val meetingsState: StateFlow<UiState<List<FellowshipMeeting>>> = repository.observeActiveMeetings()
        .map<List<FellowshipMeeting>, UiState<List<FellowshipMeeting>>> { list ->
            UiState.Success(list.sortedByDescending { it.createdAt?.seconds ?: 0L })
        }
        .catch { e ->
            val root = unwrapFirestoreThrowable(e)
            Log.w(TAG, "Error observing meetings", root)
            emit(UiState.Error(root.message ?: "Failed to load meetings"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val chatsState: StateFlow<UiState<List<ChatRoom>>> = repository.observeMyChats(currentUserId)
        .map<List<ChatRoom>, UiState<List<ChatRoom>>> { list ->
            UiState.Success(list.sortedByDescending { it.updatedAt?.seconds ?: 0L })
        }
        .catch { e ->
            val root = unwrapFirestoreThrowable(e)
            Log.w(TAG, "Error observing chats", root)
            emit(UiState.Error(root.message ?: "Failed to load chats"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val videosState: StateFlow<UiState<List<ChristianVideo>>> = repository.observeVideos()
        .map<List<ChristianVideo>, UiState<List<ChristianVideo>>> { list ->
            UiState.Success(list.sortedByDescending { it.createdAt?.seconds ?: 0L })
        }
        .catch { e ->
            val root = unwrapFirestoreThrowable(e)
            Log.w(TAG, "Error observing videos", root)
            emit(UiState.Error(root.message ?: "Failed to load videos"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val livestreamsState: StateFlow<UiState<List<LivestreamSession>>> = repository.observeLivestreams()
        .map<List<LivestreamSession>, UiState<List<LivestreamSession>>> { list ->
            UiState.Success(list.sortedByDescending { if (it.live) 1L else 0L })
        }
        .catch { e ->
            val root = unwrapFirestoreThrowable(e)
            Log.w(TAG, "Error observing livestreams", root)
            emit(UiState.Error(root.message ?: "Failed to load livestreams"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val activeMeetingParticipants: StateFlow<List<MeetingParticipant>> = _activeMeetingId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList())
            else repository.observeMeetingParticipants(id).catch { e ->
                unwrapFirestoreThrowable(e)
                emit(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeMeetingMessages: StateFlow<List<MeetingMessage>> = _activeMeetingId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList())
            else repository.observeMeetingMessages(id).map { list ->
                list.sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
            }.catch { e ->
                unwrapFirestoreThrowable(e)
                emit(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeChatMessages: StateFlow<List<ChatMessage>> = _activeChat
        .flatMapLatest { chat ->
            if (chat == null) flowOf(emptyList())
            else repository.observeChatMessages(chat.id, currentUserId).map { list ->
                list.sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
            }.catch { e ->
                unwrapFirestoreThrowable(e)
                emit(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeLivestreamMessages: StateFlow<List<LivestreamMessage>> = _activeLivestream
        .flatMapLatest { stream ->
            if (stream == null) flowOf(emptyList())
            else repository.observeLivestreamMessages(stream.id).map { list ->
                list.sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
            }.catch { e ->
                unwrapFirestoreThrowable(e)
                emit(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun clearBanner() {
        _statusBanner.value = null
    }

    // --- PRAYER ACTIONS ---
    fun createPrayer(title: String, body: String, category: String) = viewModelScope.launch {
        val res = repository.createPrayer(title, body, category)
        _statusBanner.value = if (res.isSuccess) "Prayer shared with fellowship" else res.exceptionOrNull()?.message
    }

    fun prayForRequest(prayerId: String) = viewModelScope.launch {
        val res = repository.prayForRequest(prayerId)
        _statusBanner.value = if (res.isSuccess) "Prayed! Amen" else res.exceptionOrNull()?.message
    }

    fun markPrayerAnswered(prayerId: String, praiseNote: String) = viewModelScope.launch {
        val res = repository.markPrayerAnswered(prayerId, praiseNote)
        _statusBanner.value = if (res.isSuccess) "Praise God! Marked as answered" else res.exceptionOrNull()?.message
    }

    // --- COMMUNITY & EVENT ACTIONS ---
    fun createCommunity(name: String, description: String, category: String, studyFocus: String?) =
        viewModelScope.launch {
            val res = repository.createCommunity(name, description, category, studyFocus)
            _statusBanner.value = if (res.isSuccess) "Community created" else res.exceptionOrNull()?.message
        }

    fun toggleJoinCommunity(community: Community) = viewModelScope.launch {
        repository.toggleJoinCommunity(community)
    }

    fun createEvent(
        title: String,
        description: String,
        category: String,
        location: String,
        timeLabel: String,
        meetingCode: String?
    ) = viewModelScope.launch {
        val res = repository.createEvent(title, description, category, location, timeLabel, meetingCode)
        _statusBanner.value = if (res.isSuccess) "Event published" else res.exceptionOrNull()?.message
    }

    fun toggleEventRsvp(event: FellowshipEvent) = viewModelScope.launch {
        val res = repository.toggleEventRsvp(event)
        if (res.isFailure) _statusBanner.value = res.exceptionOrNull()?.message
    }

    // --- MEETING ROOM ACTIONS ---
    fun createAndEnterMeeting(title: String, meetingType: String, onEntered: (FellowshipMeeting) -> Unit = {}) =
        viewModelScope.launch {
            val res = repository.createMeeting(title, meetingType)
            if (res.isSuccess) {
                val meeting = res.getOrThrow()
                _activeMeetingId.value = meeting.id
                onEntered(meeting)
            } else {
                _statusBanner.value = res.exceptionOrNull()?.message ?: "Could not start meeting"
            }
        }

    fun enterMeeting(meeting: FellowshipMeeting) = viewModelScope.launch {
        repository.joinMeetingAsParticipant(
            meetingId = meeting.id,
            hostRole = meeting.hostId == currentUserId,
            cameraOn = meeting.meetingType != "Voice"
        )
        _activeMeetingId.value = meeting.id
    }

    fun joinMeetingByCode(code: String, onJoined: (FellowshipMeeting) -> Unit = {}) = viewModelScope.launch {
        val res = repository.joinMeetingByCode(code)
        if (res.isSuccess) {
            val meeting = res.getOrThrow()
            _activeMeetingId.value = meeting.id
            onJoined(meeting)
        } else {
            _statusBanner.value = res.exceptionOrNull()?.message ?: "Meeting not found"
        }
    }

    fun leaveMeetingRoom() {
        _activeMeetingId.value = null
    }

    fun updateMyMeetingControls(meetingId: String, micMuted: Boolean, cameraOn: Boolean, handRaised: Boolean) =
        viewModelScope.launch {
            repository.updateMyMeetingState(meetingId, micMuted, cameraOn, handRaised)
        }

    fun hostMuteParticipant(meetingId: String, participantUid: String, mute: Boolean) =
        viewModelScope.launch {
            repository.hostMuteParticipant(meetingId, participantUid, mute)
        }

    fun toggleRecording(meeting: FellowshipMeeting) = viewModelScope.launch {
        repository.updateMeetingStage(meeting.id, recording = !meeting.recording)
    }

    fun toggleScreenShare(meeting: FellowshipMeeting) = viewModelScope.launch {
        repository.updateMeetingStage(meeting.id, screenSharing = !meeting.screenSharing)
    }

    fun shareVerseToMeeting(meetingId: String, verseRef: String, verseText: String) = viewModelScope.launch {
        repository.updateMeetingStage(meetingId, sharedVerseRef = verseRef, sharedVerseText = verseText)
        repository.sendMeetingMessage(meetingId, "Shared Scripture: $verseRef", verseRef, verseText)
    }

    fun sendMeetingMessage(meetingId: String, text: String) = viewModelScope.launch {
        repository.sendMeetingMessage(meetingId, text)
    }

    fun endMeeting(meetingId: String) = viewModelScope.launch {
        repository.updateMeetingStage(meetingId, endMeeting = true)
        _activeMeetingId.value = null
        _statusBanner.value = "Fellowship meeting ended"
    }

    // --- CHAT ACTIONS ---
    fun openChat(chat: ChatRoom?) {
        _activeChat.value = chat
    }

    fun createChatRoom(title: String, chatType: String, memberUids: List<String> = emptyList()) =
        viewModelScope.launch {
            val res = repository.createChatRoom(title, chatType, memberUids)
            if (res.isSuccess) {
                _activeChat.value = res.getOrThrow()
            } else {
                _statusBanner.value = res.exceptionOrNull()?.message
            }
        }

    fun sendChatMessage(
        chat: ChatRoom,
        messageType: String,
        text: String,
        verseRef: String? = null,
        verseText: String? = null,
        attachmentLabel: String? = null,
        voiceDurationSec: Long? = null,
        replyToId: String? = null,
        replyPreview: String? = null
    ) = viewModelScope.launch {
        val res = repository.sendChatMessage(
            chat, messageType, text, verseRef, verseText, attachmentLabel, voiceDurationSec, replyToId, replyPreview
        )
        if (res.isFailure) _statusBanner.value = res.exceptionOrNull()?.message
    }

    fun reactToMessage(chatId: String, message: ChatMessage, reaction: String) = viewModelScope.launch {
        repository.toggleChatReaction(chatId, message, reaction)
    }

    // --- VIDEO & LIVESTREAM ACTIONS ---
    fun publishVideo(
        title: String,
        description: String,
        category: String,
        durationLabel: String,
        shortForm: Boolean,
        thumbnailKey: String
    ) = viewModelScope.launch {
        val res = repository.publishVideo(title, description, category, durationLabel, shortForm, thumbnailKey)
        _statusBanner.value = if (res.isSuccess) "Video published to Koinonia" else res.exceptionOrNull()?.message
    }

    fun incrementVideoAmen(videoId: String) = viewModelScope.launch {
        repository.incrementVideoAmen(videoId)
    }

    fun openLivestream(stream: LivestreamSession?) {
        _activeLivestream.value = stream
    }

    fun startLivestream(title: String, category: String) = viewModelScope.launch {
        val res = repository.startLivestream(title, category)
        if (res.isSuccess) {
            _activeLivestream.value = res.getOrThrow()
        } else {
            _statusBanner.value = res.exceptionOrNull()?.message
        }
    }

    fun sendLivestreamMessage(streamId: String, text: String, kind: String) = viewModelScope.launch {
        repository.sendLivestreamMessage(streamId, text, kind)
    }

    fun endLivestream(streamId: String) = viewModelScope.launch {
        repository.endLivestream(streamId)
        _activeLivestream.value = null
    }

    private companion object {
        const val TAG = "FellowshipVM"
    }
}
