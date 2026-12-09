package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.filled.VideoSettings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CatalogSeedData
import com.example.data.GlobalPreferences
import com.example.data.model.Channel
import com.example.data.model.LiveStream
import com.example.data.model.NotificationItem
import com.example.data.model.Playlist
import com.example.data.model.Subscription
import com.example.data.model.UiState
import com.example.data.model.UserPrivate
import com.example.data.model.Video
import com.example.data.model.WatchHistoryItem
import com.example.ui.components.AvatarCircle
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LiveStreamCard
import com.example.ui.components.VideoCard
import com.example.ui.components.formatCount
import com.example.ui.theme.SammyBlack
import com.example.ui.theme.SammyCard
import com.example.ui.theme.SammyRed
import com.example.ui.theme.SammySurface
import com.example.ui.theme.SammySurfaceElevated
import com.example.ui.theme.SammyTextMuted
import com.example.ui.theme.SammyTextSecondary
import com.example.ui.theme.SammyWhite

@Composable
fun SubscriptionsScreen(
    subscriptions: List<Subscription>,
    videosState: UiState<List<Video>>,
    liveStreamsState: UiState<List<LiveStream>>,
    playlists: List<Playlist>,
    watchHistory: List<WatchHistoryItem>,
    prefs: GlobalPreferences,
    onOpenVideo: (Video) -> Unit,
    onOpenLiveStream: (LiveStream) -> Unit,
    onCreatePlaylist: (String, String) -> Unit,
    onExploreCreators: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showNewPlaylistDialog by remember { mutableStateOf(false) }
    var newPlaylistTitle by remember { mutableStateOf("") }
    var newPlaylistDesc by remember { mutableStateOf("") }

    val subIds = subscriptions.map { it.channelId }.toSet()
    val allVideos = (videosState as? UiState.Success)?.data ?: emptyList()
    val subVideos = allVideos.filter { it.creatorId in subIds }
    val subLive = ((liveStreamsState as? UiState.Success)?.data ?: emptyList()).filter {
        it.creatorId in subIds && it.status == "live"
    }

    if (showNewPlaylistDialog) {
        AlertDialog(
            onDismissRequest = { showNewPlaylistDialog = false },
            title = { Text("Create Playlist") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newPlaylistTitle,
                        onValueChange = { newPlaylistTitle = it },
                        label = { Text("Playlist Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPlaylistDesc,
                        onValueChange = { newPlaylistDesc = it },
                        label = { Text("Description") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPlaylistTitle.isNotBlank()) {
                            onCreatePlaylist(newPlaylistTitle, newPlaylistDesc)
                            newPlaylistTitle = ""
                            newPlaylistDesc = ""
                            showNewPlaylistDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SammyRed, contentColor = SammyWhite)
                ) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showNewPlaylistDialog = false }) { Text("Cancel") } }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SammyBlack),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            TabRow(selectedTabIndex = selectedTab, containerColor = SammyBlack, contentColor = SammyRed) {
                listOf("Feed", "Playlists", "History").forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label, color = if (selectedTab == idx) SammyRed else SammyTextSecondary) }
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> {
                if (subscriptions.isEmpty()) {
                    item {
                        Box(modifier = Modifier.padding(16.dp)) {
                            EmptyStateCard(
                                icon = Icons.Filled.Subscriptions,
                                title = "No subscriptions yet",
                                subtitle = "Follow creators around the world to see their latest uploads and live streams here.",
                                actionLabel = "Discover Creators",
                                onAction = onExploreCreators
                            )
                        }
                    }
                } else {
                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(subscriptions, key = { it.channelId }) { sub ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    AvatarCircle(avatarUrl = sub.channelAvatarUrl, sizeDp = 54)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(sub.channelName, style = MaterialTheme.typography.labelSmall, color = SammyWhite)
                                }
                            }
                        }
                    }

                    if (subLive.isNotEmpty()) {
                        item {
                            SectionHeader(title = "Subscribed Creators Live Now")
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(subLive, key = { it.id }) { stream ->
                                    LiveStreamCard(stream = stream, onClick = { onOpenLiveStream(stream) })
                                }
                            }
                        }
                    }

                    if (subVideos.isEmpty()) {
                        item {
                            Box(modifier = Modifier.padding(16.dp)) {
                                EmptyStateCard(
                                    icon = Icons.Filled.Subscriptions,
                                    title = "No recent uploads from subscriptions",
                                    subtitle = "New videos from creators you follow will appear automatically."
                                )
                            }
                        }
                    } else {
                        items(subVideos, key = { it.id }) { video ->
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                VideoCard(video = video, timezoneId = prefs.timezone, onClick = { onOpenVideo(video) })
                            }
                        }
                    }
                }
            }

            1 -> {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("My Playlists (${playlists.size})", style = MaterialTheme.typography.titleLarge, color = SammyWhite)
                        Button(
                            onClick = { showNewPlaylistDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = SammyRed, contentColor = SammyWhite)
                        ) { Text("New Playlist") }
                    }
                }
                if (playlists.isEmpty()) {
                    item {
                        Box(modifier = Modifier.padding(16.dp)) {
                            EmptyStateCard(
                                icon = Icons.AutoMirrored.Filled.PlaylistPlay,
                                title = "No playlists created",
                                subtitle = "Organize your favorite videos and Shorts into custom playlists."
                            )
                        }
                    }
                } else {
                    items(playlists, key = { it.id }) { pl ->
                        Surface(
                            color = SammySurfaceElevated,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.AutoMirrored.Filled.PlaylistPlay, contentDescription = null, tint = SammyRed, modifier = Modifier.size(34.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(pl.title, style = MaterialTheme.typography.titleMedium, color = SammyWhite)
                                    Text("${pl.videoIds.size} videos • ${pl.description.ifBlank { "Personal playlist" }}", style = MaterialTheme.typography.bodySmall, color = SammyTextSecondary)
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                if (watchHistory.isEmpty()) {
                    item {
                        Box(modifier = Modifier.padding(16.dp)) {
                            EmptyStateCard(
                                icon = Icons.Filled.History,
                                title = "Watch history is empty",
                                subtitle = "Videos, movies, and series you watch will sync across your devices."
                            )
                        }
                    }
                } else {
                    items(watchHistory, key = { it.mediaId }) { item ->
                        Surface(
                            color = SammySurfaceElevated,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, style = MaterialTheme.typography.titleSmall, color = SammyWhite)
                                    Text(
                                        text = "${item.mediaType.uppercase()} • ${item.progressMs / 1000}s / ${(item.durationMs / 1000).coerceAtLeast(1)}s",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SammyTextSecondary
                                    )
                                }
                                Icon(Icons.Filled.History, contentDescription = null, tint = SammyRed)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    channel: Channel?,
    userPrivate: UserPrivate?,
    notifications: List<NotificationItem>,
    prefs: GlobalPreferences,
    isAdmin: Boolean,
    onOpenCreatorStudio: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onOpenNotifications: () -> Unit,
    onUpdateProfile: (
        displayName: String,
        handle: String,
        bio: String,
        country: String,
        language: String,
        avatarUrl: String,
        monetizationEnabled: Boolean
    ) -> Unit,
    onUpdateGlobalPrefs: (
        phone: String,
        language: String,
        currency: String,
        timezone: String,
        regionFilter: String,
        quality: String,
        subtitlesEnabled: Boolean
    ) -> Unit,
    onDeleteAccountData: () -> Unit,
    onSignOut: () -> Unit
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    var phone by remember(userPrivate) { mutableStateOf(userPrivate?.phone ?: "") }
    var language by remember(prefs.language) { mutableStateOf(prefs.language) }
    var currency by remember(prefs.currency) { mutableStateOf(prefs.currency) }
    var timezone by remember(prefs.timezone) { mutableStateOf(prefs.timezone) }
    var regionFilter by remember(prefs.regionFilter) { mutableStateOf(prefs.regionFilter) }
    var quality by remember(prefs.quality) { mutableStateOf(prefs.quality) }
    var subtitlesEnabled by remember(prefs.subtitlesEnabled) { mutableStateOf(prefs.subtitlesEnabled) }

    var showLangMenu by remember { mutableStateOf(false) }
    var showCurrMenu by remember { mutableStateOf(false) }
    var showTzMenu by remember { mutableStateOf(false) }
    var showQualityMenu by remember { mutableStateOf(false) }

    if (showEditDialog && channel != null) {
        EditProfileDialog(
            channel = channel,
            onDismiss = { showEditDialog = false },
            onSave = { name, handle, bio, country, lang, avatar, mon ->
                showEditDialog = false
                onUpdateProfile(name, handle, bio, country, lang, avatar, mon)
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Account Data?") },
            text = { Text("This deletes your private profile and creator channel records from Firestore and signs you out.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccountData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SammyRed, contentColor = SammyWhite)
                ) { Text("Delete & Sign Out") }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") } }
        )
    }

    val unreadCount = notifications.count { !it.readFlag }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SammyBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Profile Header Card
        item {
            Surface(color = SammySurfaceElevated, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarCircle(avatarUrl = channel?.avatarUrl ?: "", sizeDp = 64)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(channel?.displayName ?: "SammyStream Creator", style = MaterialTheme.typography.headlineSmall, color = SammyWhite)
                            Text(channel?.handle ?: "@creator", style = MaterialTheme.typography.bodySmall, color = SammyRed)
                            Text(
                                text = "${formatCount(channel?.subscriberCount ?: 0L)} subscribers • ${channel?.country ?: "Global"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SammyTextSecondary
                            )
                        }
                        OutlinedButton(onClick = { showEditDialog = true }, modifier = Modifier.testTag("edit_profile_button")) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp), tint = SammyWhite)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit", color = SammyWhite)
                        }
                    }
                    channel?.bio?.takeIf { it.isNotBlank() }?.let { bioText ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(bioText, style = MaterialTheme.typography.bodySmall, color = SammyTextSecondary)
                    }
                    userPrivate?.email?.takeIf { it.isNotBlank() }?.let { emailText ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Account: $emailText", style = MaterialTheme.typography.labelSmall, color = SammyTextMuted)
                    }
                }
            }
        }

        // Studio, Admin & Notifications Navigation Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onOpenCreatorStudio,
                    colors = ButtonDefaults.buttonColors(containerColor = SammyRed, contentColor = SammyWhite),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("open_creator_studio_button")
                ) {
                    Icon(Icons.Filled.VideoSettings, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open Creator Studio", fontWeight = FontWeight.Bold)
                }

                if (isAdmin) {
                    Button(
                        onClick = onOpenAdminDashboard,
                        colors = ButtonDefaults.buttonColors(containerColor = SammyCard, contentColor = SammyWhite),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("open_admin_dashboard_button")
                    ) {
                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = SammyRed)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Admin Dashboard (Moderation & Catalog)", fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedButton(
                    onClick = onOpenNotifications,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Notifications, contentDescription = null, tint = SammyRed)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Notifications ($unreadCount unread)", color = SammyWhite)
                }
            }
        }

        // Global Accessibility & Localization Settings
        item {
            Surface(color = SammySurface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Public, contentDescription = null, tint = SammyRed)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Global Accessibility & Playback", style = MaterialTheme.typography.titleMedium, color = SammyWhite)
                    }

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("International Phone (e.g. +1, +44, +234, +81)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedButton(onClick = { showLangMenu = true }, modifier = Modifier.fillMaxWidth()) {
                                Text("Lang: $language", color = SammyWhite)
                            }
                            DropdownMenu(expanded = showLangMenu, onDismissRequest = { showLangMenu = false }) {
                                CatalogSeedData.supportedLanguages.forEach { lang ->
                                    DropdownMenuItem(text = { Text(lang) }, onClick = {
                                        language = lang
                                        showLangMenu = false
                                    })
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedButton(onClick = { showCurrMenu = true }, modifier = Modifier.fillMaxWidth()) {
                                Text("Currency: $currency", color = SammyWhite)
                            }
                            DropdownMenu(expanded = showCurrMenu, onDismissRequest = { showCurrMenu = false }) {
                                CatalogSeedData.currencyRates.keys.forEach { curr ->
                                    DropdownMenuItem(text = { Text(curr) }, onClick = {
                                        currency = curr
                                        showCurrMenu = false
                                    })
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedButton(onClick = { showTzMenu = true }, modifier = Modifier.fillMaxWidth()) {
                                Text("TZ: ${timezone.substringAfterLast('/')}", color = SammyWhite)
                            }
                            DropdownMenu(expanded = showTzMenu, onDismissRequest = { showTzMenu = false }) {
                                CatalogSeedData.supportedTimezones.forEach { tz ->
                                    DropdownMenuItem(text = { Text(tz) }, onClick = {
                                        timezone = tz
                                        showTzMenu = false
                                    })
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedButton(onClick = { showQualityMenu = true }, modifier = Modifier.fillMaxWidth()) {
                                Text("Quality: ${quality.uppercase()}", color = SammyWhite)
                            }
                            DropdownMenu(expanded = showQualityMenu, onDismissRequest = { showQualityMenu = false }) {
                                listOf("auto", "1080p", "720p", "480p", "360p").forEach { q ->
                                    DropdownMenuItem(text = { Text(q.uppercase()) }, onClick = {
                                        quality = q
                                        showQualityMenu = false
                                    })
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Subtitles & Captions by Default", style = MaterialTheme.typography.bodyMedium, color = SammyWhite)
                        Switch(checked = subtitlesEnabled, onCheckedChange = { subtitlesEnabled = it })
                    }

                    Button(
                        onClick = {
                            onUpdateGlobalPrefs(phone, language, currency, timezone, regionFilter, quality, subtitlesEnabled)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SammyRed, contentColor = SammyWhite),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Global Settings")
                    }
                }
            }
        }

        // Security & Session Actions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = SammyWhite)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign Out", color = SammyWhite)
                }

                TextButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = SammyRed)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Delete Account Data", color = SammyRed)
                }
            }
        }
    }
}

@Composable
private fun EditProfileDialog(
    channel: Channel,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, Boolean) -> Unit
) {
    var displayName by remember { mutableStateOf(channel.displayName) }
    var handle by remember { mutableStateOf(channel.handle) }
    var bio by remember { mutableStateOf(channel.bio) }
    var country by remember { mutableStateOf(channel.country) }
    var language by remember { mutableStateOf(channel.primaryLanguage) }
    var avatarUrl by remember { mutableStateOf(channel.avatarUrl) }
    var monetization by remember { mutableStateOf(channel.monetizationEnabled) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) avatarUrl = uri.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Creator Channel") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Pick Profile Picture")
                }
                OutlinedTextField(value = displayName, onValueChange = { displayName = it }, label = { Text("Display Name") }, singleLine = true)
                OutlinedTextField(value = handle, onValueChange = { handle = it }, label = { Text("Channel @handle") }, singleLine = true)
                OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") }, maxLines = 3)
                OutlinedTextField(value = country, onValueChange = { country = it }, label = { Text("Country") }, singleLine = true)
                OutlinedTextField(value = language, onValueChange = { language = it }, label = { Text("Primary Language") }, singleLine = true)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Enable Monetization", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = monetization, onCheckedChange = { monetization = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(displayName, handle, bio, country, language, avatarUrl, monetization) },
                colors = ButtonDefaults.buttonColors(containerColor = SammyRed, contentColor = SammyWhite)
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
