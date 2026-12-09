package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CatalogSeedData
import com.example.data.GlobalPreferences
import com.example.data.model.Channel
import com.example.data.model.Comment
import com.example.data.model.Playlist
import com.example.data.model.Subscription
import com.example.data.model.Video
import com.example.data.model.WatchlistItem
import com.example.ui.components.AvatarCircle
import com.example.ui.components.ReportDialog
import com.example.ui.components.SammyMediaPlayer
import com.example.ui.components.formatCount
import com.example.ui.components.formatLocalizedTime
import com.example.ui.theme.SammyBlack
import com.example.ui.theme.SammyCard
import com.example.ui.theme.SammyRed
import com.example.ui.theme.SammySurface
import com.example.ui.theme.SammySurfaceElevated
import com.example.ui.theme.SammyTextMuted
import com.example.ui.theme.SammyTextSecondary
import com.example.ui.theme.SammyWhite

@Composable
fun UploadScreen(
    categories: List<String>,
    onPublish: (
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
        visibility: String
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Entertainment") }
    var tagsRaw by remember { mutableStateOf("sammystream, global") }
    var country by remember { mutableStateOf("Global") }
    var language by remember { mutableStateOf("English") }
    var videoUrl by remember { mutableStateOf("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4") }
    var thumbnailUrl by remember { mutableStateOf("") }
    var isShort by remember { mutableStateOf(false) }
    var isPublic by remember { mutableStateOf(true) }
    var showCategoryMenu by remember { mutableStateOf(false) }

    // Zero-permission Android Photo Picker (Google Play policy compliant)
    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            videoUrl = uri.toString()
        }
    }

    val thumbnailPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            thumbnailUrl = uri.toString()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SammyBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Upload to SammyStream", style = MaterialTheme.typography.headlineMedium, color = SammyWhite)
            Text(
                "Share videos or vertical Shorts with viewers worldwide.",
                style = MaterialTheme.typography.bodySmall,
                color = SammyTextSecondary
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                    },
                    modifier = Modifier.weight(1f).testTag("pick_video_button")
                ) {
                    Icon(Icons.Filled.VideoFile, contentDescription = null, tint = SammyRed)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pick Video", color = SammyWhite)
                }
                OutlinedButton(
                    onClick = {
                        thumbnailPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.weight(1f).testTag("pick_thumbnail_button")
                ) {
                    Icon(Icons.Filled.Image, contentDescription = null, tint = SammyRed)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pick Thumbnail", color = SammyWhite)
                }
            }
        }

        item {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Video Title *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("upload_title_input")
            )
        }

        item {
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = videoUrl,
                onValueChange = { videoUrl = it },
                label = { Text("Video File URI or Cloud Stream URL *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = thumbnailUrl,
                onValueChange = { thumbnailUrl = it },
                label = { Text("Thumbnail URI or URL (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(onClick = { showCategoryMenu = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(category, color = SammyWhite)
                    }
                    DropdownMenu(expanded = showCategoryMenu, onDismissRequest = { showCategoryMenu = false }) {
                        categories.filter { it != "All" }.forEach { cat ->
                            DropdownMenuItem(text = { Text(cat) }, onClick = {
                                category = cat
                                showCategoryMenu = false
                            })
                        }
                    }
                }
                OutlinedTextField(
                    value = tagsRaw,
                    onValueChange = { tagsRaw = it },
                    label = { Text("Tags (comma separated)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = country,
                    onValueChange = { country = it },
                    label = { Text("Country") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = language,
                    onValueChange = { language = it },
                    label = { Text("Language") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Surface(color = SammySurfaceElevated, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Vertical Short Format", style = MaterialTheme.typography.titleSmall, color = SammyWhite)
                            Text("Appear in SammyStream Shorts carousel", style = MaterialTheme.typography.bodySmall, color = SammyTextSecondary)
                        }
                        Switch(checked = isShort, onCheckedChange = { isShort = it })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Public Visibility", style = MaterialTheme.typography.titleSmall, color = SammyWhite)
                            Text("Publish immediately to global feed", style = MaterialTheme.typography.bodySmall, color = SammyTextSecondary)
                        }
                        Switch(checked = isPublic, onCheckedChange = { isPublic = it })
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    onPublish(
                        title,
                        description,
                        category,
                        tagsRaw,
                        country,
                        language,
                        videoUrl,
                        thumbnailUrl,
                        if (isShort) 45L else 180L,
                        isShort,
                        if (isPublic) "published" else "private"
                    )
                },
                enabled = title.trim().length >= 2 && videoUrl.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = SammyRed, contentColor = SammyWhite),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("publish_video_button")
            ) {
                Icon(Icons.Filled.CloudUpload, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Publish Video", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun VideoPlayerScreen(
    video: Video,
    currentUserId: String,
    channels: List<Channel>,
    subscriptions: List<Subscription>,
    watchlist: List<WatchlistItem>,
    playlists: List<Playlist>,
    comments: List<Comment>,
    isLiked: Boolean,
    isDisliked: Boolean,
    prefs: GlobalPreferences,
    onBack: () -> Unit,
    onRegisterView: () -> Unit,
    onLike: () -> Unit,
    onDislike: () -> Unit,
    onToggleSubscribe: (Channel) -> Unit,
    onToggleWatchlist: () -> Unit,
    onAddToPlaylist: (Playlist) -> Unit,
    onCreatePlaylist: (String, String) -> Unit,
    onPostComment: (text: String, parentCommentId: String) -> Unit,
    onBlockUser: (userId: String, name: String) -> Unit,
    onReportVideo: (reason: String, details: String) -> Unit,
    onQualityChange: (String) -> Unit,
    onToggleSubtitles: () -> Unit,
    onProgressSample: (posMs: Long, durMs: Long) -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    LaunchedEffect(video.id) {
        onRegisterView()
    }

    var commentDraft by remember { mutableStateOf("") }
    var replyingTo by remember { mutableStateOf<Comment?>(null) }
    var showReportDialog by remember { mutableStateOf(false) }
    var showPlaylistDialog by remember { mutableStateOf(false) }
    var newPlaylistTitle by remember { mutableStateOf("") }

    val creatorChannel = channels.find { it.id == video.creatorId || it.ownerId == video.creatorId }
        ?: Channel(id = video.creatorId, ownerId = video.creatorId, displayName = video.creatorName, avatarUrl = video.creatorAvatarUrl)
    val isSubscribed = subscriptions.any { it.channelId == creatorChannel.id }
    val isSaved = watchlist.any { it.mediaId == video.id }

    if (showReportDialog) {
        ReportDialog(
            targetTitle = video.title,
            onDismiss = { showReportDialog = false },
            onSubmit = { reason, details ->
                showReportDialog = false
                onReportVideo(reason, details)
            }
        )
    }

    if (showPlaylistDialog) {
        AlertDialog(
            onDismissRequest = { showPlaylistDialog = false },
            title = { Text("Save to Playlist") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    playlists.forEach { pl ->
                        Surface(
                            color = SammySurfaceElevated,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onAddToPlaylist(pl)
                                    showPlaylistDialog = false
                                }
                        ) {
                            Text(
                                "${pl.title} (${pl.videoIds.size} videos)",
                                modifier = Modifier.padding(12.dp),
                                color = SammyWhite
                            )
                        }
                    }
                    OutlinedTextField(
                        value = newPlaylistTitle,
                        onValueChange = { newPlaylistTitle = it },
                        label = { Text("Or create new playlist") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPlaylistTitle.isNotBlank()) {
                            onCreatePlaylist(newPlaylistTitle, "")
                            newPlaylistTitle = ""
                            showPlaylistDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SammyRed, contentColor = SammyWhite)
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPlaylistDialog = false }) { Text("Close") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SammyBlack),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("video_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = SammyWhite)
                }
                Text(video.category, style = MaterialTheme.typography.titleMedium, color = SammyTextSecondary)
            }
        }

        item {
            SammyMediaPlayer(
                streamUrl = video.videoUrl,
                quality = prefs.quality,
                subtitlesEnabled = prefs.subtitlesEnabled,
                subtitleLabel = video.language,
                onQualityChange = onQualityChange,
                onToggleSubtitles = onToggleSubtitles,
                onProgressSample = onProgressSample
            )
        }

        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(video.title, style = MaterialTheme.typography.headlineSmall, color = SammyWhite)
                Text(
                    text = "${formatCount(video.viewsCount)} views • ${video.country} • ${formatLocalizedTime(video.createdAt, prefs.timezone)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SammyTextSecondary
                )

                // Creator row + Subscribe
                Surface(color = SammySurface, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            AvatarCircle(avatarUrl = video.creatorAvatarUrl, sizeDp = 40)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(video.creatorName, style = MaterialTheme.typography.titleSmall, color = SammyWhite)
                                Text(
                                    "${formatCount(creatorChannel.subscriberCount)} subscribers",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SammyTextMuted
                                )
                            }
                        }
                        if (video.creatorId != currentUserId) {
                            Button(
                                onClick = { onToggleSubscribe(creatorChannel) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSubscribed) SammyCard else SammyRed,
                                    contentColor = SammyWhite
                                )
                            ) {
                                Text(if (isSubscribed) "Subscribed" else "Subscribe")
                            }
                        }
                    }
                }

                // Action Pills (Like, Dislike, Share, Save, Playlist, Report)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(onClick = onLike, modifier = Modifier.weight(1f).testTag("video_like_button")) {
                        Icon(Icons.Filled.ThumbUp, contentDescription = "Like", tint = if (isLiked) SammyRed else SammyWhite, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(formatCount(video.likesCount), color = SammyWhite)
                    }
                    OutlinedButton(onClick = onDislike, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.ThumbDown, contentDescription = "Dislike", tint = if (isDisliked) SammyRed else SammyWhite, modifier = Modifier.size(16.dp))
                    }
                    OutlinedButton(onClick = onToggleWatchlist, modifier = Modifier.weight(1f)) {
                        Icon(if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder, contentDescription = "Save", tint = if (isSaved) SammyRed else SammyWhite, modifier = Modifier.size(16.dp))
                    }
                    OutlinedButton(onClick = { showPlaylistDialog = true }) {
                        Icon(Icons.AutoMirrored.Filled.PlaylistAdd, contentDescription = "Playlist", tint = SammyWhite, modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Watch \"${video.title}\" by ${video.creatorName} on SammyStream!")
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share via"))
                        }
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "Share", tint = SammyWhite)
                    }
                    IconButton(onClick = { showReportDialog = true }) {
                        Icon(Icons.Filled.Flag, contentDescription = "Report", tint = SammyTextMuted)
                    }
                }

                if (video.description.isNotBlank()) {
                    Text(video.description, style = MaterialTheme.typography.bodyMedium, color = SammyTextSecondary)
                }
            }
        }

        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("Comments (${comments.size})", style = MaterialTheme.typography.titleMedium, color = SammyWhite)
                Spacer(modifier = Modifier.height(8.dp))
                if (replyingTo != null) {
                    Text(
                        text = "Replying to ${replyingTo!!.authorName} (tap to cancel)",
                        style = MaterialTheme.typography.labelSmall,
                        color = SammyRed,
                        modifier = Modifier.clickable { replyingTo = null }
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = commentDraft,
                        onValueChange = { commentDraft = it },
                        placeholder = { Text("Add a comment…") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("comment_input")
                    )
                    IconButton(
                        onClick = {
                            if (commentDraft.isNotBlank()) {
                                val prefix = replyingTo?.let { "@${it.authorName} " } ?: ""
                                onPostComment(prefix + commentDraft, replyingTo?.id ?: "")
                                commentDraft = ""
                                replyingTo = null
                            }
                        },
                        modifier = Modifier.testTag("comment_send_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Post comment", tint = SammyRed)
                    }
                }
            }
        }

        items(comments, key = { it.id }) { comment ->
            Surface(
                color = SammySurfaceElevated,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                    AvatarCircle(avatarUrl = comment.authorAvatarUrl, sizeDp = 32)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(comment.authorName, style = MaterialTheme.typography.labelMedium, color = SammyWhite, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(comment.text, style = MaterialTheme.typography.bodyMedium, color = SammyTextSecondary)
                    }
                    IconButton(onClick = { replyingTo = comment }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.AutoMirrored.Filled.Reply, contentDescription = "Reply", tint = SammyTextMuted, modifier = Modifier.size(16.dp))
                    }
                    if (comment.authorId != currentUserId) {
                        IconButton(onClick = { onBlockUser(comment.authorId, comment.authorName) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Filled.Block, contentDescription = "Block user", tint = SammyTextMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}
