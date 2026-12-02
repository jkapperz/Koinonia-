package com.example.data.remote

import com.example.model.BibleBookmark
import com.example.model.BibleHighlight
import com.example.model.BibleNote
import com.example.model.BibleVerseItem
import com.example.model.PublicProfile
import com.example.model.ReadingPlan
import com.example.model.ReadingPlanProgress
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class BibleSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        val displayName = (user.displayName?.takeIf { it.isNotBlank() } ?: "Believer").take(80)
        val photoUrl = user.photoUrl?.toString()?.take(500)
        val email = user.email?.take(200)
        return try {
            val privateRef = db.collection("users").document(uid)
            val privateSnap = privateRef.get().await()
            if (!privateSnap.exists()) {
                val privatePayload = mapOf(
                    "userId" to uid,
                    "email" to email,
                    "displayName" to displayName,
                    "photoUrl" to photoUrl,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                privateRef.set(privatePayload).await()
            }

            val publicRef = db.collection("public_profiles").document(uid)
            val publicSnap = publicRef.get().await()
            if (!publicSnap.exists()) {
                val publicPayload = mapOf(
                    "userId" to uid,
                    "displayName" to displayName,
                    "photoUrl" to photoUrl,
                    "bio" to "Growing in Christ through Scripture, prayer, and fellowship.",
                    "favoriteVerse" to "Philippians 4:7",
                    "churchName" to "Koinonia Fellowship",
                    "visibility" to "public",
                    "followersCount" to 0L,
                    "followingCount" to 0L,
                    "prayersOfferedCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                publicRef.set(publicPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "public_profiles/$uid")
            Result.failure(e)
        }
    }

    fun observePublicProfiles(): Flow<List<PublicProfile>> = flow {
        val uid = requireUserId()
        val path = "public_profiles"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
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

    suspend fun updateMyProfile(
        displayName: String,
        bio: String,
        favoriteVerse: String,
        churchName: String,
        photoUrl: String?
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "public_profiles/$uid"
        return try {
            val cleanName = displayName.trim().ifBlank { "Believer" }.take(80)
            val updates = mutableMapOf<String, Any>(
                "displayName" to cleanName,
                "bio" to bio.trim().take(300),
                "favoriteVerse" to favoriteVerse.trim().take(200),
                "churchName" to churchName.trim().take(120),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!photoUrl.isNullOrBlank()) {
                updates["photoUrl"] = photoUrl.take(500)
            }
            db.collection("public_profiles").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFollow(targetUserId: String, follow: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (targetUserId == uid) return Result.success(Unit)
        return try {
            val delta = if (follow) 1L else -1L
            db.collection("public_profiles").document(targetUserId).update(
                mapOf(
                    "followersCount" to FieldValue.increment(delta),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("public_profiles").document(uid).update(
                mapOf(
                    "followingCount" to FieldValue.increment(delta),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "public_profiles/$targetUserId")
            Result.failure(e)
        }
    }

    fun observeHighlights(userId: String): Flow<List<BibleHighlight>> =
        observeUserSubcollection(userId, "highlights", BibleHighlight::class.java)

    fun observeBookmarks(userId: String): Flow<List<BibleBookmark>> =
        observeUserSubcollection(userId, "bookmarks", BibleBookmark::class.java)

    fun observeNotes(userId: String): Flow<List<BibleNote>> =
        observeUserSubcollection(userId, "notes", BibleNote::class.java)

    fun observeReadingPlans(userId: String): Flow<List<ReadingPlanProgress>> =
        observeUserSubcollection(userId, "reading_plans", ReadingPlanProgress::class.java)

    private fun <T : Any> observeUserSubcollection(
        userId: String,
        subcollection: String,
        clazz: Class<T>
    ): Flow<List<T>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "User mismatch" }
        val path = "users/$userId/$subcollection"
        emitAll(
            db.collection("users").document(userId).collection(subcollection)
                .snapshots()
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

    suspend fun setHighlight(
        verse: BibleVerseItem,
        translation: String,
        colorName: String?
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docId = verse.verseKey
        val docRef = db.collection("users").document(uid).collection("highlights").document(docId)
        return try {
            if (colorName == null) {
                docRef.delete().await()
            } else {
                val existing = docRef.get().await()
                if (existing.exists()) {
                    docRef.update(
                        mapOf(
                            "colorName" to colorName,
                            "translation" to translation,
                            "verseText" to verse.textFor(translation).take(1500),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    docRef.set(
                        mapOf(
                            "userId" to uid,
                            "verseKey" to verse.verseKey,
                            "book" to verse.book,
                            "chapter" to verse.chapter.toLong(),
                            "verse" to verse.verse.toLong(),
                            "translation" to translation,
                            "colorName" to colorName,
                            "verseText" to verse.textFor(translation).take(1500),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleBookmark(
        verse: BibleVerseItem,
        translation: String,
        currentlyBookmarked: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("users").document(uid).collection("bookmarks").document(verse.verseKey)
        return try {
            if (currentlyBookmarked) {
                docRef.delete().await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "verseKey" to verse.verseKey,
                        "book" to verse.book,
                        "chapter" to verse.chapter.toLong(),
                        "verse" to verse.verse.toLong(),
                        "translation" to translation,
                        "verseText" to verse.textFor(translation).take(1500),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveNote(
        verse: BibleVerseItem,
        title: String,
        body: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanTitle = title.trim().ifBlank { verse.reference }.take(120)
        val cleanBody = body.trim().take(2000)
        if (cleanBody.isEmpty()) return Result.failure(IllegalArgumentException("Note cannot be empty"))
        val docRef = db.collection("users").document(uid).collection("notes").document(verse.verseKey)
        return try {
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "title" to cleanTitle,
                        "body" to cleanBody,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "verseKey" to verse.verseKey,
                        "book" to verse.book,
                        "chapter" to verse.chapter.toLong(),
                        "verse" to verse.verse.toLong(),
                        "title" to cleanTitle,
                        "body" to cleanBody,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteNote(noteId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("users").document(uid).collection("notes").document(noteId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun togglePlanDay(plan: ReadingPlan, dayNumber: Int): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("users").document(uid).collection("reading_plans").document(plan.id)
        return try {
            val snap = docRef.get().await()
            if (snap.exists()) {
                val current = snap.toObject(ReadingPlanProgress::class.java)
                val existingDays = current?.completedDays ?: emptyList()
                val updatedDays = if (dayNumber.toLong() in existingDays) {
                    existingDays - dayNumber.toLong()
                } else {
                    (existingDays + dayNumber.toLong()).distinct().sorted()
                }
                val nextDay = (updatedDays.maxOrNull()?.plus(1L) ?: 1L).coerceAtMost(plan.days.size.toLong())
                docRef.update(
                    mapOf(
                        "completedDays" to updatedDays,
                        "currentDay" to nextDay,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "planId" to plan.id,
                        "title" to plan.title.take(120),
                        "completedDays" to listOf(dayNumber.toLong()),
                        "totalDays" to plan.days.size.toLong(),
                        "currentDay" to (dayNumber + 1).coerceAtMost(plan.days.size).toLong(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }
}
