package com.example.data

import com.example.data.model.CatalogMedia
import com.example.data.model.Category
import com.example.data.model.Channel
import com.example.data.model.Comment
import com.example.data.model.LiveChatMessage
import com.example.data.model.LiveStream
import com.example.data.model.Report
import com.example.data.model.Video
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class SammyContentRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("User must be signed in with Google.")

    fun observePublishedVideos(): Flow<List<Video>> =
        db.collection("videos")
            .whereEqualTo("visibility", "published")
            .snapshots()
            .map { snap ->
                snap.toObjects(Video::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    fun observeCreatorVideos(creatorId: String): Flow<List<Video>> =
        db.collection("videos")
            .whereEqualTo("creatorId", creatorId)
            .snapshots()
            .map { snap ->
                snap.toObjects(Video::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    fun observeComments(videoId: String): Flow<List<Comment>> =
        db.collection("videos").document(videoId).collection("comments")
            .whereEqualTo("videoId", videoId)
            .snapshots()
            .map { snap ->
                snap.toObjects(Comment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    fun observeCatalog(): Flow<List<CatalogMedia>> =
        db.collection("catalog")
            .whereEqualTo("licenseStatus", "licensed")
            .snapshots()
            .map { snap ->
                snap.toObjects(CatalogMedia::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observeLiveStreams(): Flow<List<LiveStream>> =
        db.collection("live_streams")
            .whereIn("status", listOf("live", "scheduled", "ended"))
            .snapshots()
            .map { snap ->
                snap.toObjects(LiveStream::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    fun observeLiveChat(streamId: String): Flow<List<LiveChatMessage>> =
        db.collection("live_streams").document(streamId).collection("chat")
            .whereEqualTo("streamId", streamId)
            .snapshots()
            .map { snap ->
                snap.toObjects(LiveChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.createdAt?.seconds ?: 0L }
            }

    fun observeCategories(): Flow<List<Category>> =
        db.collection("categories")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(Category::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.displayOrder }
            }

    fun observeMyReports(userId: String): Flow<List<Report>> =
        db.collection("reports")
            .whereEqualTo("reporterId", userId)
            .snapshots()
            .map { snap -> snap.toObjects(Report::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    // Admin-only stream (only collected when isAdmin == true)
    fun observeAllReportsAdmin(): Flow<List<Report>> =
        db.collection("reports")
            .snapshots()
            .map { snap ->
                snap.toObjects(Report::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    suspend fun checkIsAdmin(userId: String): Boolean {
        val email = auth.currentUser?.email
        val verified = auth.currentUser?.isEmailVerified == true
        if (email == "ogundelesamuel006@gmail.com" && verified) return true
        return try {
            db.collection("admins").document(userId).get().await().exists()
        } catch (_: Exception) {
            false
        }
    }

    suspend fun publishVideo(
        channel: Channel?,
        title: String,
        description: String,
        category: String,
        tags: List<String>,
        country: String,
        language: String,
        videoUrl: String,
        thumbnailUrl: String,
        durationSec: Long,
        shortFormat: Boolean,
        visibility: String
    ): Result<String> {
        val uid = requireUserId()
        val docRef = db.collection("videos").document()
        return try {
            require(title.trim().length in 2..140) { "Title must be 2–140 characters" }
            require(videoUrl.isNotBlank()) { "Video file or stream URL is required" }
            val creatorName = channel?.displayName?.ifBlank { null }
                ?: auth.currentUser?.displayName
                ?: "Sammy Creator"
            val payload = mapOf(
                "creatorId" to uid,
                "creatorName" to creatorName.take(80),
                "creatorAvatarUrl" to (channel?.avatarUrl ?: auth.currentUser?.photoUrl?.toString() ?: "").take(1000),
                "title" to title.trim(),
                "description" to description.trim().take(2000),
                "category" to category.trim().ifBlank { "Entertainment" }.take(48),
                "tags" to tags.map { it.trim().take(32) }.filter { it.isNotBlank() }.take(10),
                "country" to country.trim().ifBlank { "Global" }.take(64),
                "language" to language.trim().ifBlank { "English" }.take(32),
                "videoUrl" to videoUrl.trim().take(1500),
                "thumbnailUrl" to thumbnailUrl.trim().take(1500),
                "durationSec" to durationSec.coerceIn(1L, 86400L),
                "shortFormat" to shortFormat,
                "visibility" to if (visibility in listOf("published", "private")) visibility else "published",
                "viewsCount" to 0L,
                "likesCount" to 0L,
                "dislikesCount" to 0L,
                "commentsCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateVideoMetadata(
        videoId: String,
        title: String,
        description: String,
        category: String,
        thumbnailUrl: String,
        visibility: String
    ): Result<Unit> {
        requireUserId()
        val docRef = db.collection("videos").document(videoId)
        return try {
            require(title.trim().length in 2..140) { "Title must be 2–140 characters" }
            docRef.update(
                mapOf(
                    "title" to title.trim(),
                    "description" to description.trim().take(2000),
                    "category" to category.trim().take(48),
                    "thumbnailUrl" to thumbnailUrl.trim().take(1500),
                    "visibility" to if (visibility in listOf("published", "private")) visibility else "published",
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

    suspend fun deleteVideo(videoId: String): Result<Unit> {
        requireUserId()
        val docRef = db.collection("videos").document(videoId)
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

    suspend fun incrementVideoView(videoId: String): Result<Unit> {
        requireUserId()
        val docRef = db.collection("videos").document(videoId)
        return try {
            docRef.update(
                mapOf(
                    "viewsCount" to FieldValue.increment(1L),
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

    suspend fun reactToVideo(videoId: String, likeDelta: Long, dislikeDelta: Long): Result<Unit> {
        requireUserId()
        val docRef = db.collection("videos").document(videoId)
        return try {
            docRef.update(
                mapOf(
                    "likesCount" to FieldValue.increment(likeDelta.coerceIn(-1L, 1L)),
                    "dislikesCount" to FieldValue.increment(dislikeDelta.coerceIn(-1L, 1L)),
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

    suspend fun addComment(videoId: String, channel: Channel?, text: String, parentCommentId: String = ""): Result<Unit> {
        val uid = requireUserId()
        val videoRef = db.collection("videos").document(videoId)
        val commentRef = videoRef.collection("comments").document()
        return try {
            require(text.trim().length in 1..1000) { "Comment cannot be empty" }
            val authorName = channel?.displayName?.ifBlank { null }
                ?: auth.currentUser?.displayName
                ?: "Sammy Viewer"
            val payload = mutableMapOf<String, Any>(
                "videoId" to videoId,
                "authorId" to uid,
                "authorName" to authorName.take(80),
                "authorAvatarUrl" to (channel?.avatarUrl ?: auth.currentUser?.photoUrl?.toString() ?: "").take(1000),
                "text" to text.trim(),
                "likesCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp()
            )
            if (parentCommentId.isNotBlank()) {
                payload["parentCommentId"] = parentCommentId.take(128)
            }
            val batch = db.batch()
            batch.set(commentRef, payload)
            batch.update(
                videoRef,
                mapOf(
                    "commentsCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, commentRef.path)
            Result.failure(e)
        }
    }

    suspend fun startOrScheduleLiveStream(
        channel: Channel?,
        title: String,
        description: String,
        category: String,
        country: String,
        playbackUrl: String,
        scheduleOnly: Boolean
    ): Result<String> {
        val uid = requireUserId()
        val docRef = db.collection("live_streams").document()
        return try {
            require(title.trim().length in 2..140) { "Stream title must be 2–140 characters" }
            val creatorName = channel?.displayName?.ifBlank { null }
                ?: auth.currentUser?.displayName
                ?: "Sammy Creator"
            val payload = mutableMapOf<String, Any>(
                "creatorId" to uid,
                "creatorName" to creatorName.take(80),
                "creatorAvatarUrl" to (channel?.avatarUrl ?: auth.currentUser?.photoUrl?.toString() ?: "").take(1000),
                "title" to title.trim(),
                "description" to description.trim().take(1000),
                "category" to category.trim().ifBlank { "Music & Live" }.take(48),
                "country" to country.trim().ifBlank { "Global" }.take(64),
                "playbackUrl" to playbackUrl.trim().take(1500),
                "status" to if (scheduleOnly) "scheduled" else "live",
                "viewerCount" to 0L,
                "reactionsCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!scheduleOnly) {
                payload["startedAt"] = FieldValue.serverTimestamp()
            }
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateLiveStreamStatus(streamId: String, newStatus: String): Result<Unit> {
        requireUserId()
        val docRef = db.collection("live_streams").document(streamId)
        return try {
            val updates = mutableMapOf<String, Any>(
                "status" to newStatus,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (newStatus == "live") updates["startedAt"] = FieldValue.serverTimestamp()
            if (newStatus == "ended" || newStatus == "moderated") updates["endedAt"] = FieldValue.serverTimestamp()
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun sendLiveChatMessage(streamId: String, channel: Channel?, message: String, isReaction: Boolean = false): Result<Unit> {
        val uid = requireUserId()
        val streamRef = db.collection("live_streams").document(streamId)
        val chatRef = streamRef.collection("chat").document()
        return try {
            require(message.trim().length in 1..500) { "Message cannot be empty" }
            val senderName = channel?.displayName?.ifBlank { null }
                ?: auth.currentUser?.displayName
                ?: "Viewer"
            chatRef.set(
                mapOf(
                    "streamId" to streamId,
                    "senderId" to uid,
                    "senderName" to senderName.take(80),
                    "message" to message.trim(),
                    "messageType" to if (isReaction) "reaction" else "chat",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (isReaction) {
                streamRef.update(
                    mapOf(
                        "reactionsCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, chatRef.path)
            Result.failure(e)
        }
    }

    suspend fun adjustLiveViewerCount(streamId: String, delta: Long): Result<Unit> {
        requireUserId()
        val streamRef = db.collection("live_streams").document(streamId)
        return try {
            streamRef.update(
                mapOf(
                    "viewerCount" to FieldValue.increment(delta.coerceIn(-1L, 1L)),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, streamRef.path)
            Result.failure(e)
        }
    }

    suspend fun submitReport(
        targetType: String,
        targetId: String,
        targetTitle: String,
        reason: String,
        details: String
    ): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("reports").document()
        return try {
            require(reason.trim().length in 2..100) { "Please select a reason" }
            docRef.set(
                mapOf(
                    "reporterId" to uid,
                    "targetType" to targetType,
                    "targetId" to targetId.take(128),
                    "targetTitle" to targetTitle.trim().take(160),
                    "reason" to reason.trim(),
                    "details" to details.trim().take(1000),
                    "status" to "open",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- ADMIN ACTIONS ---

    suspend fun adminPublishCatalogMedia(
        title: String,
        synopsis: String,
        mediaType: String,
        genres: List<String>,
        cast: List<String>,
        country: String,
        releaseYear: Long,
        rating: String,
        durationMinutes: Long,
        streamUrl: String,
        posterUrl: String,
        licenseHolder: String
    ): Result<Unit> {
        requireUserId()
        val docRef = db.collection("catalog").document()
        return try {
            docRef.set(
                mapOf(
                    "title" to title.trim().take(140),
                    "synopsis" to synopsis.trim().take(2000),
                    "mediaType" to if (mediaType == "series") "series" else "movie",
                    "genres" to genres.take(6),
                    "cast" to cast.take(15),
                    "country" to country.trim().ifBlank { "Global" }.take(64),
                    "releaseYear" to releaseYear.coerceIn(1900L, 2100L),
                    "rating" to rating.trim().ifBlank { "PG-13" }.take(16),
                    "durationMinutes" to durationMinutes.coerceIn(1L, 600L),
                    "posterUrl" to posterUrl.trim().take(1500),
                    "backdropUrl" to posterUrl.trim().take(1500),
                    "streamUrl" to streamUrl.trim().take(1500),
                    "audioLanguages" to listOf("English", "Español"),
                    "subtitleLanguages" to listOf("English", "Español", "Français"),
                    "licenseHolder" to licenseHolder.trim().ifBlank { "SammyStream Licensed" }.take(120),
                    "licenseStatus" to "licensed",
                    "featured" to true,
                    "seasonsCount" to if (mediaType == "series") 1L else 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun adminModerateVideo(videoId: String, visibility: String): Result<Unit> {
        requireUserId()
        val docRef = db.collection("videos").document(videoId)
        return try {
            docRef.update(mapOf("visibility" to visibility, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun adminSetChannelStatus(channelId: String, status: String): Result<Unit> {
        requireUserId()
        val docRef = db.collection("channels").document(channelId)
        return try {
            docRef.update(mapOf("accountStatus" to status, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun adminResolveReport(reportId: String, status: String): Result<Unit> {
        requireUserId()
        val docRef = db.collection("reports").document(reportId)
        return try {
            docRef.update(mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun adminAddCategory(name: String): Result<Unit> {
        requireUserId()
        val slug = name.trim().lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "category" }
        val docRef = db.collection("categories").document(slug)
        return try {
            docRef.set(
                mapOf(
                    "name" to name.trim().take(48),
                    "slug" to slug.take(48),
                    "displayOrder" to 10L,
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }
}
