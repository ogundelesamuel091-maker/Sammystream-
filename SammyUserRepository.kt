package com.example.data

import com.example.data.model.Channel
import com.example.data.model.NotificationItem
import com.example.data.model.Playlist
import com.example.data.model.Subscription
import com.example.data.model.UserPrivate
import com.example.data.model.WatchHistoryItem
import com.example.data.model.WatchlistItem
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.TimeZone

class SammyUserRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("User must be signed in with Google.")

    suspend fun ensureUserInitialized(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        val privatePath = "users_private/$uid"
        val channelPath = "channels/$uid"
        return try {
            val privateRef = db.collection("users_private").document(uid)
            val privateSnap = privateRef.get().await()
            if (!privateSnap.exists()) {
                val privatePayload = mapOf(
                    "userId" to uid,
                    "email" to (user.email ?: ""),
                    "preferredLanguage" to "English",
                    "preferredCurrency" to "USD",
                    "timezone" to TimeZone.getDefault().id.take(60),
                    "preferredQuality" to "auto",
                    "subtitlesEnabled" to true,
                    "role" to "user",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                privateRef.set(privatePayload).await()
            }

            val channelRef = db.collection("channels").document(uid)
            val channelSnap = channelRef.get().await()
            if (!channelSnap.exists()) {
                val baseName = user.displayName?.takeIf { it.isNotBlank() } ?: "Sammy Creator"
                val cleanHandle = "@" + baseName.lowercase().replace(Regex("[^a-z0-9]"), "").take(20).ifEmpty { "creator" } + uid.take(4)
                val channelPayload = mapOf(
                    "ownerId" to uid,
                    "handle" to cleanHandle,
                    "displayName" to baseName.take(80),
                    "bio" to "Creator on SammyStream. Watch. Stream. Create. Connect.",
                    "avatarUrl" to (user.photoUrl?.toString() ?: ""),
                    "country" to "Global",
                    "primaryLanguage" to "English",
                    "subscriberCount" to 0L,
                    "totalViews" to 0L,
                    "monetizationEnabled" to false,
                    "estimatedEarningsUsd" to 0.0,
                    "accountStatus" to "active",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                channelRef.set(channelPayload).await()

                val welcomeNotifId = "welcome_${uid.take(16)}"
                db.collection("users_private").document(uid)
                    .collection("notifications").document(welcomeNotifId)
                    .set(
                        mapOf(
                            "userId" to uid,
                            "title" to "Welcome to SammyStream",
                            "body" to "Your global creator channel is live. Upload videos, explore cinema, or broadcast live!",
                            "notificationType" to "system",
                            "targetId" to uid,
                            "readFlag" to false,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "$privatePath / $channelPath")
            Result.failure(e)
        }
    }

    fun observeMyChannel(userId: String): Flow<Channel?> =
        db.collection("channels").document(userId)
            .snapshots()
            .map { it.toObject(Channel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeActiveChannels(): Flow<List<Channel>> =
        db.collection("channels")
            .whereEqualTo("accountStatus", "active")
            .snapshots()
            .map { snap -> snap.toObjects(Channel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeUserPrivate(userId: String): Flow<UserPrivate?> =
        db.collection("users_private").document(userId)
            .snapshots()
            .map { it.toObject(UserPrivate::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeSubscriptions(userId: String): Flow<List<Subscription>> = flow {
        emitAll(
            db.collection("users_private").document(userId).collection("subscriptions")
                .snapshots()
                .map { it.toObjects(Subscription::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        )
    }

    fun observeWatchlist(userId: String): Flow<List<WatchlistItem>> =
        db.collection("users_private").document(userId).collection("watchlist")
            .snapshots()
            .map { it.toObjects(WatchlistItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeWatchHistory(userId: String): Flow<List<WatchHistoryItem>> =
        db.collection("users_private").document(userId).collection("watch_history")
            .snapshots()
            .map { snap ->
                snap.toObjects(WatchHistoryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.updatedAt?.seconds ?: 0L }
            }

    fun observePlaylists(userId: String): Flow<List<Playlist>> =
        db.collection("users_private").document(userId).collection("playlists")
            .snapshots()
            .map { it.toObjects(Playlist::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeNotifications(userId: String): Flow<List<NotificationItem>> =
        db.collection("users_private").document(userId).collection("notifications")
            .snapshots()
            .map { snap ->
                snap.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    suspend fun updateChannelProfile(
        displayName: String,
        handle: String,
        bio: String,
        country: String,
        primaryLanguage: String,
        avatarUrl: String,
        monetizationEnabled: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "channels/$uid"
        return try {
            require(displayName.trim().length in 1..80) { "Display name must be 1–80 characters" }
            val formattedHandle = handle.trim().let { if (it.startsWith("@")) it else "@$it" }
            require(formattedHandle.length in 2..40) { "Handle must be 2–40 characters" }
            db.collection("channels").document(uid).update(
                mapOf(
                    "displayName" to displayName.trim(),
                    "handle" to formattedHandle,
                    "bio" to bio.trim().take(500),
                    "country" to country.trim().ifBlank { "Global" },
                    "primaryLanguage" to primaryLanguage.trim().ifBlank { "English" },
                    "avatarUrl" to avatarUrl.trim().take(1000),
                    "monetizationEnabled" to monetizationEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePrivateSettings(
        phone: String,
        language: String,
        currency: String,
        timezone: String,
        quality: String,
        subtitlesEnabled: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users_private/$uid"
        return try {
            db.collection("users_private").document(uid).update(
                mapOf(
                    "phone" to phone.trim().take(32),
                    "preferredLanguage" to language.take(32),
                    "preferredCurrency" to currency.take(8),
                    "timezone" to timezone.take(64),
                    "preferredQuality" to quality,
                    "subtitlesEnabled" to subtitlesEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleSubscription(channel: Channel, currentlySubscribed: Boolean): Result<Unit> {
        val uid = requireUserId()
        val channelId = channel.id.ifBlank { channel.ownerId }
        val subRef = db.collection("users_private").document(uid).collection("subscriptions").document(channelId)
        val chanRef = db.collection("channels").document(channelId)
        return try {
            val batch = db.batch()
            if (currentlySubscribed) {
                batch.delete(subRef)
                if (channel.subscriberCount > 0L) {
                    batch.update(
                        chanRef,
                        mapOf(
                            "subscriberCount" to FieldValue.increment(-1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            } else {
                batch.set(
                    subRef,
                    mapOf(
                        "userId" to uid,
                        "channelId" to channelId,
                        "channelName" to channel.displayName.take(80),
                        "channelAvatarUrl" to channel.avatarUrl.take(1000),
                        "notificationsEnabled" to true,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    chanRef,
                    mapOf(
                        "subscriberCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, subRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleWatchlist(
        mediaId: String,
        mediaType: String,
        title: String,
        posterUrl: String,
        isSaved: Boolean
    ): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("users_private").document(uid).collection("watchlist").document(mediaId)
        return try {
            if (isSaved) {
                docRef.delete().await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "mediaId" to mediaId,
                        "mediaType" to mediaType,
                        "title" to title.take(160),
                        "posterUrl" to posterUrl.take(1000),
                        "createdAt" to FieldValue.serverTimestamp()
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

    suspend fun recordWatchProgress(
        mediaId: String,
        mediaType: String,
        title: String,
        thumbnailUrl: String,
        progressMs: Long,
        durationMs: Long,
        seasonNumber: Int = 0,
        episodeNumber: Int = 0
    ): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("users_private").document(uid).collection("watch_history").document(mediaId)
        return try {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "mediaId" to mediaId,
                    "mediaType" to mediaType,
                    "title" to title.take(160),
                    "thumbnailUrl" to thumbnailUrl.take(1000),
                    "progressMs" to progressMs.coerceAtLeast(0L),
                    "durationMs" to durationMs.coerceAtLeast(0L),
                    "seasonNumber" to seasonNumber.coerceIn(0, 100),
                    "episodeNumber" to episodeNumber.coerceIn(0, 1000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun createPlaylist(title: String, description: String, initialVideoId: String? = null): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("users_private").document(uid).collection("playlists").document()
        return try {
            require(title.trim().length in 1..100) { "Playlist title must be 1–100 characters" }
            val videoIds = if (initialVideoId != null) listOf(initialVideoId) else emptyList()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to title.trim(),
                    "description" to description.trim().take(400),
                    "videoIds" to videoIds,
                    "publicVisible" to true,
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

    suspend fun addVideoToPlaylist(playlist: Playlist, videoId: String): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("users_private").document(uid).collection("playlists").document(playlist.id)
        return try {
            if (playlist.videoIds.contains(videoId) || playlist.videoIds.size >= 50) {
                return Result.success(Unit)
            }
            val updatedIds = playlist.videoIds + videoId
            docRef.update(
                mapOf(
                    "videoIds" to updatedIds,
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

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("users_private").document(uid).collection("notifications").document(notificationId)
        return try {
            docRef.update(mapOf("readFlag" to true)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun addSelfNotification(title: String, body: String, type: String, targetId: String): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("users_private").document(uid).collection("notifications").document()
        return try {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to title.take(120),
                    "body" to body.take(400),
                    "notificationType" to type,
                    "targetId" to targetId.take(128),
                    "readFlag" to false,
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

    suspend fun deleteAccountData(): Result<Unit> {
        val uid = requireUserId()
        return try {
            db.collection("users_private").document(uid).delete().await()
            db.collection("channels").document(uid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users_private/$uid")
            Result.failure(e)
        }
    }
}
