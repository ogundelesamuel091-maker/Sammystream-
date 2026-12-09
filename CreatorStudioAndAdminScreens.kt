package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CatalogSeedData
import com.example.data.GlobalPreferences
import com.example.data.model.Channel
import com.example.data.model.LiveStream
import com.example.data.model.NotificationItem
import com.example.data.model.Report
import com.example.data.model.Video
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.formatCount
import com.example.ui.theme.SammyBlack
import com.example.ui.theme.SammyCard
import com.example.ui.theme.SammyGold
import com.example.ui.theme.SammyRed
import com.example.ui.theme.SammySuccess
import com.example.ui.theme.SammySurface
import com.example.ui.theme.SammySurfaceElevated
import com.example.ui.theme.SammyTextMuted
import com.example.ui.theme.SammyTextSecondary
import com.example.ui.theme.SammyWhite

@Composable
fun CreatorStudioScreen(
    channel: Channel?,
    myVideos: List<Video>,
    myStreams: List<LiveStream>,
    prefs: GlobalPreferences,
    onBack: () -> Unit,
    onUploadNew: () -> Unit,
    onGoLive: () -> Unit,
    onEditVideo: (videoId: String, title: String, desc: String, category: String, thumb: String, visibility: String) -> Unit,
    onDeleteVideo: (String) -> Unit,
    onUpdateStreamStatus: (streamId: String, status: String) -> Unit
) {
    BackHandler(onBack = onBack)

    var editingVideo by remember { mutableStateOf<Video?>(null) }

    val totalViews = myVideos.sumOf { it.viewsCount }
    val totalLikes = myVideos.sumOf { it.likesCount }
    val estimatedUsd = (channel?.estimatedEarningsUsd ?: 0.0) + (totalViews * 0.0025)

    if (editingVideo != null) {
        val v = editingVideo!!
        var editTitle by remember { mutableStateOf(v.title) }
        var editDesc by remember { mutableStateOf(v.description) }
        var editCategory by remember { mutableStateOf(v.category) }
        var editThumb by remember { mutableStateOf(v.thumbnailUrl) }
        var editPublic by remember { mutableStateOf(v.visibility == "published") }

        AlertDialog(
            onDismissRequest = { editingVideo = null },
            title = { Text("Edit Video") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = editTitle, onValueChange = { editTitle = it }, label = { Text("Title") })
                    OutlinedTextField(value = editDesc, onValueChange = { editDesc = it }, label = { Text("Description") }, maxLines = 3)
                    OutlinedTextField(value = editCategory, onValueChange = { editCategory = it }, label = { Text("Category") })
                    OutlinedTextField(value = editThumb, onValueChange = { editThumb = it }, label = { Text("Thumbnail URL/URI") })
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Public")
                        Switch(checked = editPublic, onCheckedChange = { editPublic = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onEditVideo(v.id, editTitle, editDesc, editCategory, editThumb, if (editPublic) "published" else "private")
                        editingVideo = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SammyRed, contentColor = SammyWhite)
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingVideo = null }) { Text("Cancel") } }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SammyBlack),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = SammyWhite)
                }
                Text("Creator Studio", style = MaterialTheme.typography.titleLarge, color = SammyWhite)
            }
        }

        // Analytics Metrics Grid
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricCard("Subscribers", formatCount(channel?.subscriberCount ?: 0L), Modifier.weight(1f))
                    MetricCard("Total Views", formatCount(totalViews), Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricCard("Engagement", "${formatCount(totalLikes)} likes", Modifier.weight(1f))
                    MetricCard(
                        label = if (channel?.monetizationEnabled == true) "Est. Earnings" else "Monetization",
                        value = if (channel?.monetizationEnabled == true) {
                            CatalogSeedData.formatCurrency(estimatedUsd, prefs.currency)
                        } else {
                            "Disabled"
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onUploadNew,
                        colors = ButtonDefaults.buttonColors(containerColor = SammyRed, contentColor = SammyWhite),
                        modifier = Modifier.weight(1f)
                    ) { Text("Upload Video") }
                    OutlinedButton(onClick = onGoLive, modifier = Modifier.weight(1f)) {
                        Text("Go Live", color = SammyWhite)
                    }
                }
            }
        }

        item {
            SectionHeader(title = "Manage Videos (${myVideos.size})")
        }

        if (myVideos.isEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    EmptyStateCard(
                        icon = Icons.Filled.VideoLibrary,
                        title = "No videos uploaded yet",
                        subtitle = "Upload your first video to track views, comments, and estimated creator earnings.",
                        actionLabel = "Upload Video",
                        onAction = onUploadNew
                    )
                }
            }
        } else {
            items(myVideos, key = { it.id }) { video ->
                Surface(
                    color = SammySurfaceElevated,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(video.title, style = MaterialTheme.typography.titleSmall, color = SammyWhite)
                            Text(
                                "${video.visibility.uppercase()} • ${formatCount(video.viewsCount)} views • ${formatCount(video.commentsCount)} comments",
                                style = MaterialTheme.typography.bodySmall,
                                color = SammyTextSecondary
                            )
                        }
                        Row {
                            IconButton(onClick = { editingVideo = video }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit video", tint = SammyWhite)
                            }
                            IconButton(onClick = { onDeleteVideo(video.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete video", tint = SammyRed)
                            }
                        }
                    }
                }
            }
        }

        if (myStreams.isNotEmpty()) {
            item { SectionHeader(title = "Manage Live Broadcasts") }
            items(myStreams, key = { it.id }) { stream ->
                Surface(
                    color = SammySurface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stream.title, style = MaterialTheme.typography.titleSmall, color = SammyWhite)
                            Text("Status: ${stream.status.uppercase()} • ${stream.viewerCount} viewers", style = MaterialTheme.typography.bodySmall, color = SammyTextSecondary)
                        }
                        if (stream.status == "scheduled") {
                            Button(
                                onClick = { onUpdateStreamStatus(stream.id, "live") },
                                colors = ButtonDefaults.buttonColors(containerColor = SammyRed, contentColor = SammyWhite)
                            ) { Text("Start") }
                        } else if (stream.status == "live") {
                            OutlinedButton(onClick = { onUpdateStreamStatus(stream.id, "ended") }) {
                                Text("End", color = SammyRed)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(color = SammySurfaceElevated, shape = RoundedCornerShape(14.dp), modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = SammyTextSecondary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, color = SammyWhite, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun NotificationsScreen(
    notifications: List<NotificationItem>,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(SammyBlack),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = SammyWhite)
                }
                Text("Notifications", style = MaterialTheme.typography.titleLarge, color = SammyWhite)
            }
        }

        if (notifications.isEmpty()) {
            item {
                Box(modifier = Modifier.padding(16.dp)) {
                    EmptyStateCard(
                        icon = Icons.Filled.Notifications,
                        title = "You're all caught up",
                        subtitle = "Live alerts, creator uploads, and platform updates appear here."
                    )
                }
            }
        } else {
            items(notifications, key = { it.id }) { notif ->
                Surface(
                    color = if (notif.readFlag) SammySurface else SammySurfaceElevated,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(notif.title, style = MaterialTheme.typography.titleSmall, color = SammyWhite)
                            Text(notif.body, style = MaterialTheme.typography.bodySmall, color = SammyTextSecondary)
                        }
                        if (!notif.readFlag) {
                            IconButton(onClick = { onMarkRead(notif.id) }) {
                                Icon(Icons.Filled.MarkEmailRead, contentDescription = "Mark read", tint = SammyRed)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminDashboardScreen(
    isAdmin: Boolean,
    channels: List<Channel>,
    videos: List<Video>,
    liveStreams: List<LiveStream>,
    reports: List<Report>,
    categories: List<String>,
    onBack: () -> Unit,
    onResolveReport: (reportId: String, status: String) -> Unit,
    onModerateVideo: (videoId: String, visibility: String) -> Unit,
    onModerateStream: (streamId: String, status: String) -> Unit,
    onSetChannelStatus: (channelId: String, status: String) -> Unit,
    onPublishCatalogMedia: (
        title: String, synopsis: String, mediaType: String, genres: String, cast: String,
        country: String, year: Long, rating: String, mins: Long, streamUrl: String, posterUrl: String, licenseHolder: String
    ) -> Unit,
    onAddCategory: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(0) }
    var newCategory by remember { mutableStateOf("") }
    var catTitle by remember { mutableStateOf("") }
    var catSynopsis by remember { mutableStateOf("") }
    var catType by remember { mutableStateOf("movie") }
    var catGenres by remember { mutableStateOf("Action, Drama") }
    var catCast by remember { mutableStateOf("Lead Actor, Co-Star") }
    var catCountry by remember { mutableStateOf("Global") }
    var catStreamUrl by remember { mutableStateOf("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4") }
    var catLicense by remember { mutableStateOf("SammyStream Licensed") }

    if (!isAdmin) {
        Column(
            modifier = Modifier.fillMaxSize().background(SammyBlack).padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Administrator Access Restricted", style = MaterialTheme.typography.headlineSmall, color = SammyRed)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Role-based permissions are required to open the SammyStream Admin Dashboard.", color = SammyTextSecondary)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = SammyRed)) {
                Text("Return to Profile")
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(SammyBlack),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = SammyWhite)
                }
                Text("Admin Dashboard", style = MaterialTheme.typography.titleLarge, color = SammyWhite)
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricCard("Channels", channels.size.toString(), Modifier.weight(1f))
                MetricCard("Videos", videos.size.toString(), Modifier.weight(1f))
                MetricCard("Reports", reports.count { it.status == "open" }.toString(), Modifier.weight(1f))
            }
        }

        item {
            TabRow(selectedTabIndex = selectedTab, containerColor = SammyBlack, contentColor = SammyRed) {
                listOf("Moderation", "Users & Live", "Catalog").forEachIndexed { idx, label ->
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
                if (reports.isEmpty()) {
                    item {
                        Box(modifier = Modifier.padding(16.dp)) {
                            EmptyStateCard(
                                icon = Icons.Filled.CheckCircle,
                                title = "No moderation reports",
                                subtitle = "Reported videos, live streams, and comments will appear here for review."
                            )
                        }
                    }
                } else {
                    items(reports, key = { it.id }) { report ->
                        Surface(
                            color = SammySurfaceElevated,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Report, contentDescription = null, tint = SammyRed)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("${report.targetType.uppercase()}: ${report.targetTitle}", style = MaterialTheme.typography.titleSmall, color = SammyWhite)
                                }
                                Text("Reason: ${report.reason} • Status: ${report.status.uppercase()}", style = MaterialTheme.typography.bodySmall, color = SammyGold)
                                if (report.details.isNotBlank()) {
                                    Text(report.details, style = MaterialTheme.typography.bodySmall, color = SammyTextSecondary)
                                }
                                if (report.status == "open") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                if (report.targetType == "video") onModerateVideo(report.targetId, "removed")
                                                else if (report.targetType == "live_stream") onModerateStream(report.targetId, "moderated")
                                                onResolveReport(report.id, "resolved")
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = SammyRed, contentColor = SammyWhite)
                                        ) { Text("Take Down & Resolve") }
                                        OutlinedButton(onClick = { onResolveReport(report.id, "dismissed") }) {
                                            Text("Dismiss", color = SammyWhite)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                item { SectionHeader(title = "Manage Creator Channels") }
                items(channels, key = { it.id }) { ch ->
                    Surface(
                        color = SammySurfaceElevated,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ch.displayName, style = MaterialTheme.typography.titleSmall, color = SammyWhite)
                                Text("${ch.handle} • ${ch.accountStatus.uppercase()}", style = MaterialTheme.typography.bodySmall, color = SammyTextSecondary)
                            }
                            if (ch.accountStatus == "active") {
                                OutlinedButton(onClick = { onSetChannelStatus(ch.id, "suspended") }) {
                                    Text("Suspend", color = SammyRed)
                                }
                            } else {
                                Button(
                                    onClick = { onSetChannelStatus(ch.id, "active") },
                                    colors = ButtonDefaults.buttonColors(containerColor = SammySuccess)
                                ) { Text("Restore") }
                            }
                        }
                    }
                }

                item { SectionHeader(title = "Active Live Streams") }
                items(liveStreams.filter { it.status == "live" }, key = { "adm_${it.id}" }) { stream ->
                    Surface(
                        color = SammySurface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(stream.title, style = MaterialTheme.typography.titleSmall, color = SammyWhite)
                                Text("Host: ${stream.creatorName}", style = MaterialTheme.typography.bodySmall, color = SammyTextSecondary)
                            }
                            Button(
                                onClick = { onModerateStream(stream.id, "moderated") },
                                colors = ButtonDefaults.buttonColors(containerColor = SammyRed, contentColor = SammyWhite)
                            ) { Text("Moderate") }
                        }
                    }
                }
            }

            2 -> {
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Publish Licensed Movie / TV Series", style = MaterialTheme.typography.titleMedium, color = SammyWhite)
                        OutlinedTextField(value = catTitle, onValueChange = { catTitle = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = catSynopsis, onValueChange = { catSynopsis = it }, label = { Text("Synopsis") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { catType = if (catType == "movie") "series" else "movie" },
                                modifier = Modifier.weight(1f)
                            ) { Text("Type: ${catType.uppercase()}", color = SammyWhite) }
                            OutlinedTextField(value = catCountry, onValueChange = { catCountry = it }, label = { Text("Country") }, modifier = Modifier.weight(1f))
                        }
                        OutlinedTextField(value = catGenres, onValueChange = { catGenres = it }, label = { Text("Genres (comma separated)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = catCast, onValueChange = { catCast = it }, label = { Text("Cast (comma separated)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = catStreamUrl, onValueChange = { catStreamUrl = it }, label = { Text("Licensed Stream URL") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = catLicense, onValueChange = { catLicense = it }, label = { Text("License Holder") }, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                if (catTitle.isNotBlank() && catSynopsis.isNotBlank()) {
                                    onPublishCatalogMedia(catTitle, catSynopsis, catType, catGenres, catCast, catCountry, 2026L, "PG-13", 95L, catStreamUrl, "", catLicense)
                                    catTitle = ""
                                    catSynopsis = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SammyRed, contentColor = SammyWhite),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Publish to Licensed Catalog") }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Manage Platform Categories (${categories.size})", style = MaterialTheme.typography.titleMedium, color = SammyWhite)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = newCategory,
                                onValueChange = { newCategory = it },
                                label = { Text("New Category Name") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    if (newCategory.isNotBlank()) {
                                        onAddCategory(newCategory)
                                        newCategory = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SammyRed, contentColor = SammyWhite)
                            ) { Text("Add") }
                        }
                    }
                }
            }
        }
    }
}
