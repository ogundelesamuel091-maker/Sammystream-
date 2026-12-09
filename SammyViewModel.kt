package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CatalogSeedData
import com.example.data.GlobalPreferences
import com.example.data.PreferencesManager
import com.example.data.SammyContentRepository
import com.example.data.SammyUserRepository
import com.example.data.model.CatalogMedia
import com.example.data.model.Category
import com.example.data.model.Channel
import com.example.data.model.Comment
import com.example.data.model.LiveChatMessage
import com.example.data.model.LiveStream
import com.example.data.model.NotificationItem
import com.example.data.model.Playlist
import com.example.data.model.Report
import com.example.data.model.Subscription
import com.example.data.model.UiState
import com.example.data.model.UserPrivate
import com.example.data.model.Video
import com.example.data.model.WatchHistoryItem
import com.example.data.model.WatchlistItem
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class SammyViewModel(
    private val userRepo: SammyUserRepository,
    private val contentRepo: SammyContentRepository,
    private val prefsManager: PreferencesManager,
    val currentUserId: String
) : ViewModel() {

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _blockedUserIds = MutableStateFlow<Set<String>>(emptySet())
    val blockedUserIds: StateFlow<Set<String>> = _blockedUserIds.asStateFlow()

    private val _likedVideoIds = MutableStateFlow<Set<String>>(emptySet())
    val likedVideoIds: StateFlow<Set<String>> = _likedVideoIds.asStateFlow()

    private val _dislikedVideoIds = MutableStateFlow<Set<String>>(emptySet())
    val dislikedVideoIds: StateFlow<Set<String>> = _dislikedVideoIds.asStateFlow()

    private val _activeVideoId = MutableStateFlow<String?>(null)
    private val _activeStreamId = MutableStateFlow<String?>(null)

    val globalPrefs: StateFlow<GlobalPreferences> = prefsManager.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), GlobalPreferences())

    val myChannel: StateFlow<Channel?> = userRepo.observeMyChannel(currentUserId)
        .safeCatchNull("myChannel")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    val userPrivate: StateFlow<UserPrivate?> = userRepo.observeUserPrivate(currentUserId)
        .safeCatchNull("userPrivate")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    val activeChannels: StateFlow<List<Channel>> = userRepo.observeActiveChannels()
        .safeCatchEmpty("activeChannels")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val subscriptions: StateFlow<List<Subscription>> = userRepo.observeSubscriptions(currentUserId)
        .safeCatchEmpty("subscriptions")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val watchlist: StateFlow<List<WatchlistItem>> = userRepo.observeWatchlist(currentUserId)
        .safeCatchEmpty("watchlist")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val watchHistory: StateFlow<List<WatchHistoryItem>> = userRepo.observeWatchHistory(currentUserId)
        .safeCatchEmpty("watchHistory")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val playlists: StateFlow<List<Playlist>> = userRepo.observePlaylists(currentUserId)
        .safeCatchEmpty("playlists")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val notifications: StateFlow<List<NotificationItem>> = userRepo.observeNotifications(currentUserId)
        .safeCatchEmpty("notifications")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val publishedVideosState: StateFlow<UiState<List<Video>>> = contentRepo.observePublishedVideos()
        .toUiState("ObserveVideos")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val myVideos: StateFlow<List<Video>> = contentRepo.observeCreatorVideos(currentUserId)
        .safeCatchEmpty("myVideos")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val liveStreamsState: StateFlow<UiState<List<LiveStream>>> = contentRepo.observeLiveStreams()
        .toUiState("ObserveLiveStreams")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val firestoreCatalog: StateFlow<List<CatalogMedia>> = contentRepo.observeCatalog()
        .safeCatchEmpty("catalog")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val fullCatalog: StateFlow<List<CatalogMedia>> = firestoreCatalog
        .map { remote ->
            val remoteIds = remote.map { it.id }.toSet()
            remote + CatalogSeedData.licensedCatalog.filterNot { it.id in remoteIds }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), CatalogSeedData.licensedCatalog)

    val categories: StateFlow<List<String>> = contentRepo.observeCategories()
        .safeCatchEmpty("categories")
        .map { remote ->
            val names = (CatalogSeedData.defaultCategories + remote.map { it.name }).distinct()
            names
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), CatalogSeedData.defaultCategories)

    val activeComments: StateFlow<List<Comment>> = _activeVideoId
        .flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList())
            else contentRepo.observeComments(id).safeCatchEmpty("comments")
        }
        .combine(_blockedUserIds) { comments, blocked ->
            comments.filterNot { it.authorId in blocked }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val activeLiveChat: StateFlow<List<LiveChatMessage>> = _activeStreamId
        .flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList())
            else contentRepo.observeLiveChat(id).safeCatchEmpty("liveChat")
        }
        .combine(_blockedUserIds) { msgs, blocked ->
            msgs.filterNot { it.senderId in blocked }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val adminReports: StateFlow<List<Report>> = _isAdmin
        .flatMapLatest { admin ->
            if (admin) contentRepo.observeAllReportsAdmin().safeCatchEmpty("adminReports")
            else contentRepo.observeMyReports(currentUserId).safeCatchEmpty("myReports")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    // Personalized recommendation engine combining subscriptions, watch history, region, and engagement
    val recommendedVideos: StateFlow<List<Video>> = combine(
        publishedVideosState,
        subscriptions,
        watchHistory,
        globalPrefs
    ) { videosUi, subs, history, prefs ->
        val videos = (videosUi as? UiState.Success)?.data ?: emptyList()
        val subIds = subs.map { it.channelId }.toSet()
        val watchedIds = history.map { it.mediaId }.toSet()
        videos.sortedByDescending { v ->
            var score = (v.viewsCount * 1.0) + (v.likesCount * 4.0)
            if (v.creatorId in subIds) score += 250.0
            if (prefs.regionFilter != "All Regions" && v.country.equals(prefs.regionFilter, ignoreCase = true)) score += 150.0
            if (v.language.equals(prefs.language, ignoreCase = true)) score += 80.0
            if (v.id in watchedIds) score -= 40.0
            score
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    init {
        viewModelScope.launch {
            Firebase.auth.currentUser?.let { user ->
                userRepo.ensureUserInitialized(user)
            }
            _isAdmin.value = contentRepo.checkIsAdmin(currentUserId)
        }
    }

    fun clearMessage() {
        _actionMessage.value = null
    }

    fun setSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun setSelectedCategory(cat: String) {
        _selectedCategory.value = cat
    }

    fun setActiveVideo(videoId: String?) {
        _activeVideoId.value = videoId
    }

    fun setActiveStream(streamId: String?) {
        _activeStreamId.value = streamId
    }

    fun blockUser(userId: String, displayName: String) {
        _blockedUserIds.value = _blockedUserIds.value + userId
        _actionMessage.value = "Blocked $displayName from your chat and comments."
    }

    fun updateGlobalPrefs(
        phone: String,
        language: String,
        currency: String,
        timezone: String,
        regionFilter: String,
        quality: String,
        subtitlesEnabled: Boolean
    ) {
        viewModelScope.launch {
            prefsManager.updatePreferences(language, currency, timezone, regionFilter, quality, subtitlesEnabled)
            userRepo.updatePrivateSettings(phone, language, currency, timezone, quality, subtitlesEnabled)
                .onSuccess { _actionMessage.value = "Global preferences saved." }
                .onFailure { _actionMessage.value = it.message ?: "Failed to save preferences." }
        }
    }

    fun updateChannelProfile(
        displayName: String,
        handle: String,
        bio: String,
        country: String,
        language: String,
        avatarUrl: String,
        monetizationEnabled: Boolean
    ) {
        viewModelScope.launch {
            userRepo.updateChannelProfile(displayName, handle, bio, country, language, avatarUrl, monetizationEnabled)
                .onSuccess { _actionMessage.value = "Creator channel updated." }
                .onFailure { _actionMessage.value = it.message ?: "Failed to update channel." }
        }
    }

    fun toggleSubscribe(channel: Channel) {
        val isSub = subscriptions.value.any { it.channelId == channel.id || it.channelId == channel.ownerId }
        viewModelScope.launch {
            userRepo.toggleSubscription(channel, isSub)
                .onSuccess {
                    _actionMessage.value = if (isSub) "Unsubscribed from ${channel.displayName}" else "Subscribed to ${channel.displayName}"
                }
                .onFailure { _actionMessage.value = it.message ?: "Subscription update failed." }
        }
    }

    fun toggleWatchlist(mediaId: String, mediaType: String, title: String, posterUrl: String) {
        val isSaved = watchlist.value.any { it.mediaId == mediaId }
        viewModelScope.launch {
            userRepo.toggleWatchlist(mediaId, mediaType, title, posterUrl, isSaved)
                .onSuccess {
                    _actionMessage.value = if (isSaved) "Removed from Watchlist" else "Saved to Watchlist"
                }
                .onFailure { _actionMessage.value = it.message ?: "Could not update Watchlist." }
        }
    }

    fun recordProgress(
        mediaId: String,
        mediaType: String,
        title: String,
        thumbnailUrl: String,
        progressMs: Long,
        durationMs: Long,
        seasonNumber: Int = 0,
        episodeNumber: Int = 0
    ) {
        viewModelScope.launch {
            userRepo.recordWatchProgress(mediaId, mediaType, title, thumbnailUrl, progressMs, durationMs, seasonNumber, episodeNumber)
        }
    }

    fun createPlaylist(title: String, description: String, initialVideoId: String? = null) {
        viewModelScope.launch {
            userRepo.createPlaylist(title, description, initialVideoId)
                .onSuccess { _actionMessage.value = "Playlist \"$title\" created." }
                .onFailure { _actionMessage.value = it.message ?: "Could not create playlist." }
        }
    }

    fun addVideoToPlaylist(playlist: Playlist, videoId: String) {
        viewModelScope.launch {
            userRepo.addVideoToPlaylist(playlist, videoId)
                .onSuccess { _actionMessage.value = "Added to ${playlist.title}" }
                .onFailure { _actionMessage.value = it.message ?: "Failed to add to playlist." }
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            userRepo.markNotificationRead(id)
        }
    }

    fun publishVideo(
        title: String,
        description: String,
        category: String,
        tagsRaw: String,
        country: String,
        language: String,
        videoUrl: String,
        thumbnailUrl: String,
        durationSec: Long,
        shortFormat: Boolean,
        visibility: String,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            val tags = tagsRaw.split(",").map { it.trim().removePrefix("#") }.filter { it.isNotBlank() }
            contentRepo.publishVideo(
                channel = myChannel.value,
                title = title,
                description = description,
                category = category,
                tags = tags,
                country = country,
                language = language,
                videoUrl = videoUrl,
                thumbnailUrl = thumbnailUrl,
                durationSec = durationSec,
                shortFormat = shortFormat,
                visibility = visibility
            ).onSuccess { newId ->
                userRepo.addSelfNotification(
                    title = "Upload Published",
                    body = "\"$title\" is now ${if (visibility == "published") "live on SammyStream" else "saved as private"}.",
                    type = "upload",
                    targetId = newId
                )
                _actionMessage.value = "Video published!"
                onComplete()
            }.onFailure {
                _actionMessage.value = it.message ?: "Upload failed."
            }
        }
    }

    fun updateVideoMetadata(
        videoId: String,
        title: String,
        description: String,
        category: String,
        thumbnailUrl: String,
        visibility: String
    ) {
        viewModelScope.launch {
            contentRepo.updateVideoMetadata(videoId, title, description, category, thumbnailUrl, visibility)
                .onSuccess { _actionMessage.value = "Video updated." }
                .onFailure { _actionMessage.value = it.message ?: "Update failed." }
        }
    }

    fun deleteVideo(videoId: String) {
        viewModelScope.launch {
            contentRepo.deleteVideo(videoId)
                .onSuccess { _actionMessage.value = "Video deleted." }
                .onFailure { _actionMessage.value = it.message ?: "Delete failed." }
        }
    }

    fun registerVideoView(videoId: String) {
        viewModelScope.launch {
            contentRepo.incrementVideoView(videoId)
        }
    }

    fun toggleLikeVideo(videoId: String) {
        val wasLiked = videoId in _likedVideoIds.value
        val wasDisliked = videoId in _dislikedVideoIds.value
        _likedVideoIds.value = if (wasLiked) _likedVideoIds.value - videoId else _likedVideoIds.value + videoId
        if (wasDisliked) _dislikedVideoIds.value = _dislikedVideoIds.value - videoId

        viewModelScope.launch {
            contentRepo.reactToVideo(
                videoId = videoId,
                likeDelta = if (wasLiked) -1L else 1L,
                dislikeDelta = if (wasDisliked) -1L else 0L
            )
        }
    }

    fun toggleDislikeVideo(videoId: String) {
        val wasDisliked = videoId in _dislikedVideoIds.value
        val wasLiked = videoId in _likedVideoIds.value
        _dislikedVideoIds.value = if (wasDisliked) _dislikedVideoIds.value - videoId else _dislikedVideoIds.value + videoId
        if (wasLiked) _likedVideoIds.value = _likedVideoIds.value - videoId

        viewModelScope.launch {
            contentRepo.reactToVideo(
                videoId = videoId,
                likeDelta = if (wasLiked) -1L else 0L,
                dislikeDelta = if (wasDisliked) -1L else 1L
            )
        }
    }

    fun postComment(videoId: String, text: String, parentCommentId: String = "") {
        viewModelScope.launch {
            contentRepo.addComment(videoId, myChannel.value, text, parentCommentId)
                .onSuccess { _actionMessage.value = "Comment posted." }
                .onFailure { _actionMessage.value = it.message ?: "Failed to post comment." }
        }
    }

    fun startOrScheduleLiveStream(
        title: String,
        description: String,
        category: String,
        country: String,
        playbackUrl: String,
        scheduleOnly: Boolean,
        onCreated: (String) -> Unit
    ) {
        viewModelScope.launch {
            contentRepo.startOrScheduleLiveStream(
                channel = myChannel.value,
                title = title,
                description = description,
                category = category,
                country = country,
                playbackUrl = playbackUrl,
                scheduleOnly = scheduleOnly
            ).onSuccess { streamId ->
                userRepo.addSelfNotification(
                    title = if (scheduleOnly) "Live Stream Scheduled" else "You Are LIVE",
                    body = "\"$title\" is now ${if (scheduleOnly) "scheduled" else "broadcasting on SammyStream LIVE"}.",
                    type = "live",
                    targetId = streamId
                )
                _actionMessage.value = if (scheduleOnly) "Stream scheduled!" else "Broadcast started!"
                onCreated(streamId)
            }.onFailure {
                _actionMessage.value = it.message ?: "Could not start broadcast."
            }
        }
    }

    fun updateLiveStatus(streamId: String, status: String) {
        viewModelScope.launch {
            contentRepo.updateLiveStreamStatus(streamId, status)
                .onSuccess { _actionMessage.value = "Live status updated to $status." }
                .onFailure { _actionMessage.value = it.message ?: "Status update failed." }
        }
    }

    fun sendLiveChat(streamId: String, message: String, isReaction: Boolean = false) {
        viewModelScope.launch {
            contentRepo.sendLiveChatMessage(streamId, myChannel.value, message, isReaction)
                .onFailure { _actionMessage.value = it.message ?: "Chat send failed." }
        }
    }

    fun joinOrLeaveLiveStream(streamId: String, delta: Long) {
        viewModelScope.launch {
            contentRepo.adjustLiveViewerCount(streamId, delta)
        }
    }

    fun submitReport(targetType: String, targetId: String, targetTitle: String, reason: String, details: String) {
        viewModelScope.launch {
            contentRepo.submitReport(targetType, targetId, targetTitle, reason, details)
                .onSuccess { _actionMessage.value = "Report submitted to SammyStream moderation." }
                .onFailure { _actionMessage.value = it.message ?: "Failed to submit report." }
        }
    }

    // --- ADMIN OPERATIONS ---

    fun adminPublishCatalogMedia(
        title: String,
        synopsis: String,
        mediaType: String,
        genresRaw: String,
        castRaw: String,
        country: String,
        releaseYear: Long,
        rating: String,
        durationMinutes: Long,
        streamUrl: String,
        posterUrl: String,
        licenseHolder: String
    ) {
        viewModelScope.launch {
            contentRepo.adminPublishCatalogMedia(
                title = title,
                synopsis = synopsis,
                mediaType = mediaType,
                genres = genresRaw.split(",").map { it.trim() }.filter { it.isNotBlank() },
                cast = castRaw.split(",").map { it.trim() }.filter { it.isNotBlank() },
                country = country,
                releaseYear = releaseYear,
                rating = rating,
                durationMinutes = durationMinutes,
                streamUrl = streamUrl,
                posterUrl = posterUrl,
                licenseHolder = licenseHolder
            ).onSuccess { _actionMessage.value = "Catalog title published." }
                .onFailure { _actionMessage.value = it.message ?: "Publish failed." }
        }
    }

    fun adminModerateVideo(videoId: String, visibility: String) {
        viewModelScope.launch {
            contentRepo.adminModerateVideo(videoId, visibility)
                .onSuccess { _actionMessage.value = "Video visibility set to $visibility." }
                .onFailure { _actionMessage.value = it.message ?: "Moderation failed." }
        }
    }

    fun adminSetChannelStatus(channelId: String, status: String) {
        viewModelScope.launch {
            contentRepo.adminSetChannelStatus(channelId, status)
                .onSuccess { _actionMessage.value = "Channel status updated to $status." }
                .onFailure { _actionMessage.value = it.message ?: "Account update failed." }
        }
    }

    fun adminResolveReport(reportId: String, status: String) {
        viewModelScope.launch {
            contentRepo.adminResolveReport(reportId, status)
                .onSuccess { _actionMessage.value = "Report marked $status." }
                .onFailure { _actionMessage.value = it.message ?: "Failed to update report." }
        }
    }

    fun adminAddCategory(name: String) {
        viewModelScope.launch {
            contentRepo.adminAddCategory(name)
                .onSuccess { _actionMessage.value = "Category \"$name\" added." }
                .onFailure { _actionMessage.value = it.message ?: "Category creation failed." }
        }
    }

    fun deleteAccountData(onDone: () -> Unit) {
        viewModelScope.launch {
            userRepo.deleteAccountData()
                .onSuccess { onDone() }
                .onFailure { _actionMessage.value = it.message ?: "Could not delete account data." }
        }
    }

    private fun <T> Flow<T>.toUiState(label: String): Flow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error in $label", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load $label"))
            }

    private fun <T> Flow<List<T>>.safeCatchEmpty(label: String): Flow<List<T>> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Stream error in $label", firestoreError ?: error)
            emit(emptyList())
        }

    private fun <T> Flow<T?>.safeCatchNull(label: String): Flow<T?> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Stream error in $label", firestoreError ?: error)
            emit(null)
        }

    private companion object {
        const val TAG = "SammyViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
