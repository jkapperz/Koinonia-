package com.example.data.remote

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
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class FellowshipRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun currentName(): String =
        auth.currentUser?.displayName?.takeIf { it.isNotBlank() }?.take(80) ?: "Believer"

    private fun currentPhoto(): String? =
        auth.currentUser?.photoUrl?.toString()?.take(500)

    private fun <T : Any> observeQuery(
        path: String,
        query: Query,
        clazz: Class<T>
    ): Flow<List<T>> = flow {
        val uid = requireUserId()
        emitAll(
            query.snapshots()
                .map { snap -> snap.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    // --- PRAYER WALL ---

    fun observePublicPrayers(): Flow<List<PrayerRequest>> = observeQuery(
        path = "prayers",
        query = db.collection("prayers").whereEqualTo("visibility", "public"),
        clazz = PrayerRequest::class.java
    )

    suspend fun createPrayer(
        title: String,
        body: String,
        category: String,
        communityId: String? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanTitle = title.trim().take(120)
        val cleanBody = body.trim().take(1500)
        if (cleanTitle.isEmpty() || cleanBody.isEmpty()) {
            return Result.failure(IllegalArgumentException("Title and prayer request are required"))
        }
        val docRef = db.collection("prayers").document()
        return try {
            val payload = mapOf(
                "authorId" to uid,
                "authorName" to currentName(),
                "authorPhotoUrl" to currentPhoto(),
                "title" to cleanTitle,
                "body" to cleanBody,
                "category" to category.take(40),
                "communityId" to communityId?.take(128),
                "visibility" to "public",
                "answered" to false,
                "prayedCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun prayForRequest(prayerId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("prayers").document(prayerId)
        return try {
            docRef.update(
                mapOf(
                    "prayedCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("public_profiles").document(uid).update(
                mapOf(
                    "prayersOfferedCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun markPrayerAnswered(prayerId: String, praiseNote: String): Result<Unit> {
        auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("prayers").document(prayerId)
        return try {
            val updates = mutableMapOf<String, Any>(
                "answered" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (praiseNote.isNotBlank()) {
                updates["praiseNote"] = praiseNote.trim().take(1000)
            }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- COMMUNITIES ---

    fun observeCommunities(): Flow<List<Community>> = observeQuery(
        path = "communities",
        query = db.collection("communities").whereEqualTo("visibility", "public"),
        clazz = Community::class.java
    )

    suspend fun createCommunity(
        name: String,
        description: String,
        category: String,
        studyFocus: String?
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanName = name.trim().take(100)
        val cleanDesc = description.trim().take(600)
        if (cleanName.length < 2 || cleanDesc.length < 2) {
            return Result.failure(IllegalArgumentException("Name and description are required"))
        }
        val docRef = db.collection("communities").document()
        return try {
            val payload = mapOf(
                "ownerId" to uid,
                "ownerName" to currentName(),
                "name" to cleanName,
                "description" to cleanDesc,
                "category" to category.take(40),
                "visibility" to "public",
                "memberCount" to 1L,
                "memberUids" to listOf(uid),
                "announcement" to "Welcome to $cleanName! Let's grow together in the Word.",
                "studyFocus" to studyFocus?.trim()?.takeIf { it.isNotBlank() }?.take(200),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleJoinCommunity(community: Community): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("communities").document(community.id)
        return try {
            val isMember = uid in community.memberUids
            val updatedMembers = if (isMember) {
                (community.memberUids - uid).ifEmpty { listOf(community.ownerId) }
            } else {
                (community.memberUids + uid).distinct().take(50)
            }
            docRef.update(
                mapOf(
                    "memberUids" to updatedMembers,
                    "memberCount" to updatedMembers.size.toLong().coerceAtLeast(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- EVENTS ---

    fun observeEvents(): Flow<List<FellowshipEvent>> = observeQuery(
        path = "events",
        query = db.collection("events").whereEqualTo("visibility", "public"),
        clazz = FellowshipEvent::class.java
    )

    suspend fun createEvent(
        title: String,
        description: String,
        category: String,
        locationOrLink: String,
        eventTimeLabel: String,
        meetingCode: String? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanTitle = title.trim().take(120)
        val cleanDesc = description.trim().take(800)
        if (cleanTitle.length < 2 || cleanDesc.length < 2) {
            return Result.failure(IllegalArgumentException("Title and description required"))
        }
        val docRef = db.collection("events").document()
        return try {
            val payload = mapOf(
                "hostId" to uid,
                "hostName" to currentName(),
                "title" to cleanTitle,
                "description" to cleanDesc,
                "category" to category.take(40),
                "locationOrLink" to locationOrLink.trim().ifBlank { "Online in Koinonia" }.take(200),
                "meetingCode" to meetingCode?.trim()?.takeIf { it.isNotBlank() }?.take(32),
                "eventTimeLabel" to eventTimeLabel.trim().ifBlank { "Sunday 10:00 AM" }.take(80),
                "visibility" to "public",
                "rsvpCount" to 1L,
                "rsvpUids" to listOf(uid),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleEventRsvp(event: FellowshipEvent): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("events").document(event.id)
        return try {
            val updated = if (uid in event.rsvpUids) {
                event.rsvpUids - uid
            } else {
                (event.rsvpUids + uid).distinct().take(100)
            }
            docRef.update(
                mapOf(
                    "rsvpUids" to updated,
                    "rsvpCount" to updated.size.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- VIDEO & VOICE FELLOWSHIP MEETINGS ---

    fun observeActiveMeetings(): Flow<List<FellowshipMeeting>> = observeQuery(
        path = "meetings",
        query = db.collection("meetings").whereEqualTo("status", "active"),
        clazz = FellowshipMeeting::class.java
    )

    fun observeMeetingParticipants(meetingId: String): Flow<List<MeetingParticipant>> = observeQuery(
        path = "meetings/$meetingId/participants",
        query = db.collection("meetings").document(meetingId).collection("participants")
            .whereEqualTo("meetingId", meetingId),
        clazz = MeetingParticipant::class.java
    )

    fun observeMeetingMessages(meetingId: String): Flow<List<MeetingMessage>> = observeQuery(
        path = "meetings/$meetingId/messages",
        query = db.collection("meetings").document(meetingId).collection("messages")
            .whereEqualTo("meetingId", meetingId),
        clazz = MeetingMessage::class.java
    )

    suspend fun createMeeting(
        title: String,
        meetingType: String,
        communityId: String? = null
    ): Result<FellowshipMeeting> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanTitle = title.trim().ifBlank { "Christian Fellowship Room" }.take(120)
        val code = "KOIN-${Random.nextInt(1000, 9999)}"
        val docRef = db.collection("meetings").document()
        return try {
            val payload = mapOf(
                "hostId" to uid,
                "hostName" to currentName(),
                "title" to cleanTitle,
                "meetingType" to meetingType.take(40),
                "meetingCode" to code,
                "communityId" to communityId?.take(128),
                "status" to "active",
                "recording" to false,
                "screenSharing" to false,
                "participantUids" to listOf(uid),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            joinMeetingAsParticipant(docRef.id, hostRole = true, cameraOn = meetingType != "Voice").getOrThrow()
            val created = FellowshipMeeting(
                id = docRef.id,
                hostId = uid,
                hostName = currentName(),
                title = cleanTitle,
                meetingType = meetingType,
                meetingCode = code,
                communityId = communityId,
                status = "active",
                participantUids = listOf(uid)
            )
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun joinMeetingByCode(code: String): Result<FellowshipMeeting> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val normalized = code.trim().uppercase()
        if (normalized.length < 4) return Result.failure(IllegalArgumentException("Enter a valid meeting code"))
        return try {
            val snap = db.collection("meetings")
                .whereEqualTo("meetingCode", normalized)
                .whereEqualTo("status", "active")
                .get()
                .await()
            val doc = snap.documents.firstOrNull()
                ?: return Result.failure(IllegalStateException("No active meeting found for code $normalized"))
            val meeting = doc.toObject(FellowshipMeeting::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Meeting unavailable"))
            val updatedUids = (meeting.participantUids + uid).distinct().take(50)
            doc.reference.update(
                mapOf(
                    "participantUids" to updatedUids,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            joinMeetingAsParticipant(doc.id, hostRole = meeting.hostId == uid, cameraOn = meeting.meetingType != "Voice")
            Result.success(meeting.copy(participantUids = updatedUids))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "meetings")
            Result.failure(e)
        }
    }

    suspend fun joinMeetingAsParticipant(
        meetingId: String,
        hostRole: Boolean,
        cameraOn: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val partRef = db.collection("meetings").document(meetingId).collection("participants").document(uid)
        return try {
            val existing = partRef.get().await()
            if (existing.exists()) {
                partRef.update(
                    mapOf(
                        "micMuted" to false,
                        "cameraOn" to cameraOn,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to currentName(),
                    "photoUrl" to currentPhoto(),
                    "meetingId" to meetingId,
                    "micMuted" to false,
                    "cameraOn" to cameraOn,
                    "handRaised" to false,
                    "hostRole" to hostRole,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                partRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, partRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateMyMeetingState(
        meetingId: String,
        micMuted: Boolean,
        cameraOn: Boolean,
        handRaised: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val partRef = db.collection("meetings").document(meetingId).collection("participants").document(uid)
        return try {
            partRef.update(
                mapOf(
                    "micMuted" to micMuted,
                    "cameraOn" to cameraOn,
                    "handRaised" to handRaised,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, partRef.path)
            Result.failure(e)
        }
    }

    suspend fun hostMuteParticipant(meetingId: String, participantUid: String, mute: Boolean): Result<Unit> {
        auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val partRef = db.collection("meetings").document(meetingId).collection("participants").document(participantUid)
        return try {
            partRef.update(
                mapOf(
                    "micMuted" to mute,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, partRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateMeetingStage(
        meetingId: String,
        recording: Boolean? = null,
        screenSharing: Boolean? = null,
        sharedVerseRef: String? = null,
        sharedVerseText: String? = null,
        endMeeting: Boolean = false
    ): Result<Unit> {
        auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("meetings").document(meetingId)
        return try {
            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            if (recording != null) updates["recording"] = recording
            if (screenSharing != null) updates["screenSharing"] = screenSharing
            if (sharedVerseRef != null) updates["sharedVerseRef"] = sharedVerseRef.take(100)
            if (sharedVerseText != null) updates["sharedVerseText"] = sharedVerseText.take(1500)
            if (endMeeting) updates["status"] = "ended"
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun sendMeetingMessage(
        meetingId: String,
        text: String,
        verseRef: String? = null,
        verseText: String? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanText = text.trim().take(1000)
        if (cleanText.isEmpty()) return Result.failure(IllegalArgumentException("Message cannot be empty"))
        val msgRef = db.collection("meetings").document(meetingId).collection("messages").document()
        return try {
            val payload = mapOf(
                "meetingId" to meetingId,
                "senderId" to uid,
                "senderName" to currentName(),
                "text" to cleanText,
                "verseRef" to verseRef?.take(100),
                "verseText" to verseText?.take(1500),
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            msgRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, msgRef.path)
            Result.failure(e)
        }
    }

    // --- CHRISTIAN CHAT ---

    fun observeMyChats(userId: String): Flow<List<ChatRoom>> = observeQuery(
        path = "chats",
        query = db.collection("chats").whereArrayContains("memberUids", userId),
        clazz = ChatRoom::class.java
    )

    fun observeChatMessages(chatId: String, userId: String): Flow<List<ChatMessage>> = observeQuery(
        path = "chats/$chatId/messages",
        query = db.collection("chats").document(chatId).collection("messages")
            .whereArrayContains("memberUids", userId),
        clazz = ChatMessage::class.java
    )

    suspend fun createChatRoom(
        title: String,
        chatType: String,
        memberUids: List<String>
    ): Result<ChatRoom> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanTitle = title.trim().ifBlank { "Fellowship Chat" }.take(100)
        val allMembers = (memberUids + uid).distinct().take(50)
        val docRef = db.collection("chats").document()
        return try {
            val payload = mapOf(
                "title" to cleanTitle,
                "chatType" to chatType.take(32),
                "creatorId" to uid,
                "memberUids" to allMembers,
                "lastMessage" to "Chat started in Christ's love",
                "lastSenderName" to currentName(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(
                ChatRoom(
                    id = docRef.id,
                    title = cleanTitle,
                    chatType = chatType,
                    creatorId = uid,
                    memberUids = allMembers,
                    lastMessage = "Chat started in Christ's love",
                    lastSenderName = currentName()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun sendChatMessage(
        chat: ChatRoom,
        messageType: String,
        text: String,
        verseRef: String? = null,
        verseText: String? = null,
        attachmentLabel: String? = null,
        voiceDurationSec: Long? = null,
        replyToId: String? = null,
        replyPreview: String? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanText = text.trim().take(2000)
        val msgRef = db.collection("chats").document(chat.id).collection("messages").document()
        return try {
            val payload = mapOf(
                "chatId" to chat.id,
                "senderId" to uid,
                "senderName" to currentName(),
                "senderPhotoUrl" to currentPhoto(),
                "memberUids" to chat.memberUids,
                "messageType" to messageType,
                "text" to cleanText,
                "verseRef" to verseRef?.take(100),
                "verseText" to verseText?.take(1500),
                "attachmentLabel" to attachmentLabel?.take(200),
                "voiceDurationSec" to voiceDurationSec,
                "replyToId" to replyToId?.take(128),
                "replyPreview" to replyPreview?.take(200),
                "reactions" to emptyList<String>(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            msgRef.set(payload).await()

            val summary = when (messageType) {
                "verse" -> "Shared ${verseRef ?: "Scripture"}"
                "voice" -> "Voice message (${voiceDurationSec ?: 0}s)"
                "image" -> "Shared a photo"
                "document" -> "Shared document: ${attachmentLabel ?: "File"}"
                else -> cleanText
            }.take(500)

            db.collection("chats").document(chat.id).update(
                mapOf(
                    "lastMessage" to summary,
                    "lastSenderName" to currentName(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, msgRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleChatReaction(chatId: String, message: ChatMessage, reaction: String): Result<Unit> {
        auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val msgRef = db.collection("chats").document(chatId).collection("messages").document(message.id)
        return try {
            val updated = (message.reactions + reaction).take(30)
            msgRef.update(
                mapOf(
                    "reactions" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, msgRef.path)
            Result.failure(e)
        }
    }

    // --- CHRISTIAN VIDEO CONTENT & LIVESTREAMS ---

    fun observeVideos(): Flow<List<ChristianVideo>> = observeQuery(
        path = "videos",
        query = db.collection("videos").whereEqualTo("visibility", "public"),
        clazz = ChristianVideo::class.java
    )

    fun observeLivestreams(): Flow<List<LivestreamSession>> = observeQuery(
        path = "livestreams",
        query = db.collection("livestreams").whereEqualTo("visibility", "public"),
        clazz = LivestreamSession::class.java
    )

    fun observeLivestreamMessages(streamId: String): Flow<List<LivestreamMessage>> = observeQuery(
        path = "livestreams/$streamId/messages",
        query = db.collection("livestreams").document(streamId).collection("messages")
            .whereEqualTo("visibility", "public"),
        clazz = LivestreamMessage::class.java
    )

    suspend fun publishVideo(
        title: String,
        description: String,
        category: String,
        durationLabel: String,
        shortForm: Boolean,
        thumbnailKey: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanTitle = title.trim().take(120)
        if (cleanTitle.length < 2) return Result.failure(IllegalArgumentException("Video title required"))
        val docRef = db.collection("videos").document()
        return try {
            val payload = mapOf(
                "creatorId" to uid,
                "creatorName" to currentName(),
                "title" to cleanTitle,
                "description" to description.trim().take(1000),
                "category" to category.take(40),
                "durationLabel" to durationLabel.ifBlank { if (shortForm) "0:58" else "24:15" }.take(24),
                "shortForm" to shortForm,
                "thumbnailKey" to thumbnailKey.take(64),
                "visibility" to "public",
                "viewsCount" to 1L,
                "amenCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun incrementVideoAmen(videoId: String): Result<Unit> {
        auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("videos").document(videoId)
        return try {
            docRef.update(
                mapOf(
                    "amenCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun startLivestream(title: String, category: String): Result<LivestreamSession> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanTitle = title.trim().ifBlank { "Sunday Worship & Word" }.take(120)
        val docRef = db.collection("livestreams").document()
        return try {
            val payload = mapOf(
                "hostId" to uid,
                "hostName" to currentName(),
                "title" to cleanTitle,
                "category" to category.take(40),
                "visibility" to "public",
                "live" to true,
                "viewerCount" to 1L,
                "amenCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(
                LivestreamSession(
                    id = docRef.id,
                    hostId = uid,
                    hostName = currentName(),
                    title = cleanTitle,
                    category = category,
                    live = true
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun sendLivestreamMessage(streamId: String, text: String, kind: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanText = text.trim().take(500)
        if (cleanText.isEmpty()) return Result.failure(IllegalArgumentException("Message cannot be empty"))
        val msgRef = db.collection("livestreams").document(streamId).collection("messages").document()
        return try {
            msgRef.set(
                mapOf(
                    "streamId" to streamId,
                    "senderId" to uid,
                    "senderName" to currentName(),
                    "text" to cleanText,
                    "messageKind" to kind,
                    "visibility" to "public",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (kind == "amen") {
                db.collection("livestreams").document(streamId).update(
                    mapOf(
                        "amenCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, msgRef.path)
            Result.failure(e)
        }
    }

    suspend fun endLivestream(streamId: String): Result<Unit> {
        auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("livestreams").document(streamId)
        return try {
            docRef.update(
                mapOf(
                    "live" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }
}
