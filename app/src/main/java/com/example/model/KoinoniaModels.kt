package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class PublicProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val photoUrl: String? = null,
    val bio: String? = null,
    val favoriteVerse: String? = null,
    val churchName: String? = null,
    val visibility: String = "public",
    val followersCount: Long = 0L,
    val followingCount: Long = 0L,
    val prayersOfferedCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BibleHighlight(
    @DocumentId val id: String = "",
    val userId: String = "",
    val verseKey: String = "",
    val book: String = "",
    val chapter: Long = 1L,
    val verse: Long = 1L,
    val translation: String = "WEB",
    val colorName: String = "Gold",
    val verseText: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BibleBookmark(
    @DocumentId val id: String = "",
    val userId: String = "",
    val verseKey: String = "",
    val book: String = "",
    val chapter: Long = 1L,
    val verse: Long = 1L,
    val translation: String = "WEB",
    val verseText: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BibleNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val verseKey: String = "",
    val book: String = "",
    val chapter: Long = 1L,
    val verse: Long = 1L,
    val title: String = "",
    val body: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReadingPlanProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val planId: String = "",
    val title: String = "",
    val completedDays: List<Long> = emptyList(),
    val totalDays: Long = 7L,
    val currentDay: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PrayerRequest(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorPhotoUrl: String? = null,
    val title: String = "",
    val body: String = "",
    val category: String = "Guidance",
    val communityId: String? = null,
    val visibility: String = "public",
    val answered: Boolean = false,
    val praiseNote: String? = null,
    val prayedCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Community(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val name: String = "",
    val description: String = "",
    val category: String = "Church",
    val visibility: String = "public",
    val memberCount: Long = 1L,
    val memberUids: List<String> = emptyList(),
    val announcement: String? = null,
    val studyFocus: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FellowshipEvent(
    @DocumentId val id: String = "",
    val hostId: String = "",
    val hostName: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "Bible Study",
    val communityId: String? = null,
    val locationOrLink: String = "",
    val meetingCode: String? = null,
    val eventTimeLabel: String = "",
    val visibility: String = "public",
    val rsvpCount: Long = 0L,
    val rsvpUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FellowshipMeeting(
    @DocumentId val id: String = "",
    val hostId: String = "",
    val hostName: String = "",
    val title: String = "",
    val meetingType: String = "Video",
    val meetingCode: String = "",
    val communityId: String? = null,
    val status: String = "active",
    val recording: Boolean = false,
    val screenSharing: Boolean = false,
    val sharedVerseRef: String? = null,
    val sharedVerseText: String? = null,
    val participantUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MeetingParticipant(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val photoUrl: String? = null,
    val meetingId: String = "",
    val micMuted: Boolean = false,
    val cameraOn: Boolean = true,
    val handRaised: Boolean = false,
    val hostRole: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MeetingMessage(
    @DocumentId val id: String = "",
    val meetingId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val verseRef: String? = null,
    val verseText: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatRoom(
    @DocumentId val id: String = "",
    val title: String = "",
    val chatType: String = "Group",
    val creatorId: String = "",
    val memberUids: List<String> = emptyList(),
    val lastMessage: String = "",
    val lastSenderName: String = "",
    val linkedMeetingCode: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val chatId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderPhotoUrl: String? = null,
    val memberUids: List<String> = emptyList(),
    val messageType: String = "text",
    val text: String = "",
    val verseRef: String? = null,
    val verseText: String? = null,
    val attachmentLabel: String? = null,
    val voiceDurationSec: Long? = null,
    val replyToId: String? = null,
    val replyPreview: String? = null,
    val reactions: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChristianVideo(
    @DocumentId val id: String = "",
    val creatorId: String = "",
    val creatorName: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "Sermon",
    val durationLabel: String = "12:40",
    val shortForm: Boolean = false,
    val thumbnailKey: String = "worship",
    val mediaUrl: String? = null,
    val visibility: String = "public",
    val viewsCount: Long = 0L,
    val amenCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LivestreamSession(
    @DocumentId val id: String = "",
    val hostId: String = "",
    val hostName: String = "",
    val title: String = "",
    val category: String = "Church Service",
    val visibility: String = "public",
    val live: Boolean = true,
    val viewerCount: Long = 1L,
    val amenCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LivestreamMessage(
    @DocumentId val id: String = "",
    val streamId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val messageKind: String = "chat",
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null
)
