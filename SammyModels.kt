package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class Channel(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val handle: String = "",
    val displayName: String = "",
    val bio: String = "",
    val avatarUrl: String = "",
    val bannerUrl: String = "",
    val country: String = "Global",
    val primaryLanguage: String = "English",
    val subscriberCount: Long = 0L,
    val totalViews: Long = 0L,
    val monetizationEnabled: Boolean = false,
    val estimatedEarningsUsd: Double = 0.0,
    val accountStatus: String = "active",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserPrivate(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val phone: String = "",
    val preferredLanguage: String = "English",
    val preferredCurrency: String = "USD",
    val timezone: String = "UTC",
    val preferredQuality: String = "auto",
    val subtitlesEnabled: Boolean = true,
    val role: String = "user",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Subscription(
    @DocumentId val id: String = "",
    val userId: String = "",
    val channelId: String = "",
    val channelName: String = "",
    val channelAvatarUrl: String = "",
    val notificationsEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WatchlistItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val mediaId: String = "",
    val mediaType: String = "movie",
    val title: String = "",
    val posterUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WatchHistoryItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val mediaId: String = "",
    val mediaType: String = "video",
    val title: String = "",
    val thumbnailUrl: String = "",
    val progressMs: Long = 0L,
    val durationMs: Long = 0L,
    val seasonNumber: Long = 0L,
    val episodeNumber: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Playlist(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val videoIds: List<String> = emptyList(),
    val publicVisible: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val notificationType: String = "system",
    val targetId: String = "",
    val readFlag: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Video(
    @DocumentId val id: String = "",
    val creatorId: String = "",
    val creatorName: String = "",
    val creatorAvatarUrl: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "Entertainment",
    val tags: List<String> = emptyList(),
    val country: String = "Global",
    val language: String = "English",
    val videoUrl: String = "",
    val thumbnailUrl: String = "",
    val durationSec: Long = 60L,
    val shortFormat: Boolean = false,
    val visibility: String = "published",
    val viewsCount: Long = 0L,
    val likesCount: Long = 0L,
    val dislikesCount: Long = 0L,
    val commentsCount: Long = 0L,
    val drawableResName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Comment(
    @DocumentId val id: String = "",
    val videoId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorAvatarUrl: String = "",
    val text: String = "",
    val parentCommentId: String = "",
    val likesCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CatalogMedia(
    @DocumentId val id: String = "",
    val title: String = "",
    val synopsis: String = "",
    val mediaType: String = "movie",
    val genres: List<String> = emptyList(),
    val cast: List<String> = emptyList(),
    val country: String = "Global",
    val releaseYear: Long = 2026L,
    val rating: String = "PG-13",
    val durationMinutes: Long = 100L,
    val posterUrl: String = "",
    val backdropUrl: String = "",
    val streamUrl: String = "",
    val audioLanguages: List<String> = listOf("English"),
    val subtitleLanguages: List<String> = listOf("English", "Spanish", "French"),
    val licenseHolder: String = "SammyStream Originals",
    val licenseStatus: String = "licensed",
    val featured: Boolean = false,
    val seasonsCount: Long = 0L,
    val localPosterKey: String = "",
    val localBackdropKey: String = "",
    val episodes: List<EpisodeItem> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class EpisodeItem(
    val seasonNumber: Int = 1,
    val episodeNumber: Int = 1,
    val title: String = "",
    val synopsis: String = "",
    val durationMinutes: Int = 42,
    val streamUrl: String = ""
)

@Keep
@IgnoreExtraProperties
data class LiveStream(
    @DocumentId val id: String = "",
    val creatorId: String = "",
    val creatorName: String = "",
    val creatorAvatarUrl: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "Music & Live",
    val country: String = "Global",
    val thumbnailUrl: String = "",
    val playbackUrl: String = "",
    val status: String = "live",
    val viewerCount: Long = 0L,
    val reactionsCount: Long = 0L,
    val scheduledAt: Timestamp? = null,
    val startedAt: Timestamp? = null,
    val endedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LiveChatMessage(
    @DocumentId val id: String = "",
    val streamId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val message: String = "",
    val messageType: String = "chat",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Report(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val targetType: String = "video",
    val targetId: String = "",
    val targetTitle: String = "",
    val reason: String = "",
    val details: String = "",
    val status: String = "open",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Category(
    @DocumentId val id: String = "",
    val name: String = "",
    val slug: String = "",
    val displayOrder: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
)
