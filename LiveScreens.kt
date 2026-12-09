package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.CatalogSeedData
import com.example.data.GlobalPreferences
import com.example.data.model.Channel
import com.example.data.model.LiveChatMessage
import com.example.data.model.LiveStream
import com.example.data.model.Subscription
import com.example.data.model.UiState
import com.example.ui.components.AvatarCircle
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LiveBadge
import com.example.ui.components.LiveStreamCard
import com.example.ui.components.ReportDialog
import com.example.ui.components.SammyMediaPlayer
import com.example.ui.components.formatCount
import com.example.ui.theme.SammyBlack
import com.example.ui.theme.SammyCard
import com.example.ui.theme.SammyRed
import com.example.ui.theme.SammySuccess
import com.example.ui.theme.SammySurface
import com.example.ui.theme.SammySurfaceElevated
import com.example.ui.theme.SammyTextMuted
import com.example.ui.theme.SammyTextSecondary
import com.example.ui.theme.SammyWarning
import com.example.ui.theme.SammyWhite

@Composable
fun LiveHubScreen(
    liveStreamsState: UiState<List<LiveStream>>,
    onOpenStream: (LiveStream) -> Unit,
    onGoLiveClick: () -> Unit
) {
    val streams = (liveStreamsState as? UiState.Success)?.data ?: emptyList()
    val activeLive = streams.filter { it.status == "live" }
    val scheduled = streams.filter { it.status == "scheduled" }
    val past = streams.filter { it.status == "ended" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SammyBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Surface(
                color = SammySurfaceElevated,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_banner_live_stage),
                        contentDescription = "SammyStream Live Stage",
                        modifier = Modifier.matchParentSize(),
                        contentScale = ContentScale.Crop,
                        alpha = 0.3f
                    )
                    Column(modifier = Modifier.padding(18.dp)) {
                        LiveBadge()
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "SammyStream LIVE",
                            style = MaterialTheme.typography.headlineMedium,
                            color = SammyWhite
                        )
                        Text(
                            text = "Broadcast to the world with CameraX, real-time Firestore chat, viewer counters, and stream moderation.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SammyTextSecondary
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onGoLiveClick,
                            colors = ButtonDefaults.buttonColors(containerColor = SammyRed, contentColor = SammyWhite),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("go_live_cta_button")
                        ) {
                            Icon(Icons.Filled.RadioButtonChecked, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("GO LIVE", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        when (liveStreamsState) {
            is UiState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = SammyRed)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.LiveTv,
                        title = "Unable to load live broadcasts",
                        subtitle = liveStreamsState.message
                    )
                }
            }
            is UiState.Success -> {
                item {
                    Text("Live Now (${activeLive.size})", style = MaterialTheme.typography.titleLarge, color = SammyWhite)
                }
                if (activeLive.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.Videocam,
                            title = "No creators live right now",
                            subtitle = "Tap GO LIVE above to launch a live broadcast or schedule an upcoming event."
                        )
                    }
                } else {
                    items(activeLive, key = { it.id }) { stream ->
                        LiveStreamCard(
                            stream = stream,
                            onClick = { onOpenStream(stream) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if (scheduled.isNotEmpty()) {
                    item {
                        Text("Upcoming Scheduled Streams", style = MaterialTheme.typography.titleLarge, color = SammyWhite)
                    }
                    items(scheduled, key = { it.id }) { stream ->
                        LiveStreamCard(
                            stream = stream,
                            onClick = { onOpenStream(stream) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if (past.isNotEmpty()) {
                    item {
                        Text("Recent Broadcasts", style = MaterialTheme.typography.titleLarge, color = SammyWhite)
                    }
                    items(past.take(6), key = { it.id }) { stream ->
                        LiveStreamCard(
                            stream = stream,
                            onClick = { onOpenStream(stream) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GoLiveStudioScreen(
    currentUserId: String,
    activeStream: LiveStream?,
    liveChat: List<LiveChatMessage>,
    categories: List<String>,
    onBack: () -> Unit,
    onStartOrSchedule: (title: String, desc: String, cat: String, country: String, playbackUrl: String, scheduleOnly: Boolean) -> Unit,
    onEndStream: (String) -> Unit,
    onSendChat: (String, String) -> Unit,
    onBlockUser: (String, String) -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        hasCameraPermission = grants[Manifest.permission.CAMERA] == true || hasCameraPermission
        hasAudioPermission = grants[Manifest.permission.RECORD_AUDIO] == true || hasAudioPermission
    }

    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_FRONT) }
    var micMuted by remember { mutableStateOf(false) }

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Music & Live") }
    var selectedCountry by remember { mutableStateOf("Global") }
    var playbackUrl by remember { mutableStateOf("") }
    var showCatMenu by remember { mutableStateOf(false) }
    var chatDraft by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SammyBlack),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = SammyWhite)
                    }
                    Text("Live Broadcast Studio", style = MaterialTheme.typography.titleLarge, color = SammyWhite)
                }
                if (activeStream != null && activeStream.status == "live") {
                    LiveBadge()
                }
            }
        }

        // CameraX Preview Box
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(SammyCard)
            ) {
                if (hasCameraPermission) {
                    AndroidView(
                        factory = { ctx -> PreviewView(ctx) },
                        update = { previewView ->
                            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                            cameraProviderFuture.addListener({
                                try {
                                    val cameraProvider = cameraProviderFuture.get()
                                    val preview = Preview.Builder().build().also {
                                        it.surfaceProvider = previewView.surfaceProvider
                                    }
                                    val selector = CameraSelector.Builder()
                                        .requireLensFacing(lensFacing)
                                        .build()
                                    cameraProvider.unbindAll()
                                    cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview)
                                } catch (_: Exception) {
                                }
                            }, ContextCompat.getMainExecutor(context))
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Filled.Videocam, contentDescription = null, tint = SammyRed, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Camera & Mic Access Required", style = MaterialTheme.typography.titleMedium, color = SammyWhite)
                        Text(
                            "Grant camera and microphone permissions to preview and broadcast live.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SammyTextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                permissionLauncher.launch(
                                    arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SammyRed, contentColor = SammyWhite)
                        ) {
                            Text("Enable Camera & Mic")
                        }
                    }
                }

                // Camera & Mic controls overlay
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = SammyBlack.copy(alpha = 0.72f),
                        shape = CircleShape,
                        modifier = Modifier.clickable { micMuted = !micMuted }
                    ) {
                        Icon(
                            imageVector = if (micMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                            contentDescription = "Toggle mic",
                            tint = if (micMuted) SammyRed else SammyWhite,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Surface(
                        color = SammyBlack.copy(alpha = 0.72f),
                        shape = CircleShape,
                        modifier = Modifier.clickable {
                            lensFacing = if (lensFacing == CameraSelector.LENS_FACING_FRONT) {
                                CameraSelector.LENS_FACING_BACK
                            } else {
                                CameraSelector.LENS_FACING_FRONT
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Cameraswitch,
                            contentDescription = "Flip camera",
                            tint = SammyWhite,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }

        // Streaming Backend Transparency Card
        item {
            Surface(
                color = SammySurfaceElevated,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Live Infrastructure Status", style = MaterialTheme.typography.titleSmall, color = SammyWhite)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (playbackUrl.isNotBlank() || !activeStream?.playbackUrl.isNullOrBlank()) {
                            "Room synced to Firestore + external HLS/RTC playback URL active."
                        } else {
                            "Local CameraX + real-time Firestore live room/chat are active. To relay multi-viewer WebRTC/HLS video across devices, attach a LiveKit/Agora server token endpoint or HLS playback URL below."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = SammyTextSecondary
                    )
                }
            }
        }

        if (activeStream == null || activeStream.creatorId != currentUserId || activeStream.status == "ended") {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Stream Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("live_title_input")
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Stream Description") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = playbackUrl,
                        onValueChange = { playbackUrl = it },
                        label = { Text("HLS / LiveKit Stream Playback URL (optional)") },
                        placeholder = { Text("https://.../stream.m3u8") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedButton(onClick = { showCatMenu = true }, modifier = Modifier.fillMaxWidth()) {
                                Text(selectedCategory, color = SammyWhite)
                            }
                            DropdownMenu(expanded = showCatMenu, onDismissRequest = { showCatMenu = false }) {
                                categories.filter { it != "All" }.forEach { cat ->
                                    DropdownMenuItem(text = { Text(cat) }, onClick = {
                                        selectedCategory = cat
                                        showCatMenu = false
                                    })
                                }
                            }
                        }
                        OutlinedTextField(
                            value = selectedCountry,
                            onValueChange = { selectedCountry = it },
                            label = { Text("Country") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                if (title.trim().length >= 2) {
                                    onStartOrSchedule(title, description, selectedCategory, selectedCountry, playbackUrl, false)
                                }
                            },
                            enabled = title.trim().length >= 2,
                            colors = ButtonDefaults.buttonColors(containerColor = SammyRed, contentColor = SammyWhite),
                            modifier = Modifier.weight(1f).testTag("start_live_button")
                        ) {
                            Icon(Icons.Filled.RadioButtonChecked, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Start Broadcast")
                        }
                        OutlinedButton(
                            onClick = {
                                if (title.trim().length >= 2) {
                                    onStartOrSchedule(title, description, selectedCategory, selectedCountry, playbackUrl, true)
                                }
                            },
                            enabled = title.trim().length >= 2,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(18.dp), tint = SammyWhite)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Schedule", color = SammyWhite)
                        }
                    }
                }
            }
        } else {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(activeStream.title, style = MaterialTheme.typography.titleLarge, color = SammyWhite)
                    Text(
                        text = "Viewers: ${formatCount(activeStream.viewerCount)} • Reactions: ${formatCount(activeStream.reactionsCount)} • Audio: ${if (micMuted) "Muted" else if (hasAudioPermission) "Live" else "No Mic Permission"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SammySuccess
                    )
                    Button(
                        onClick = { onEndStream(activeStream.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = SammyRed, contentColor = SammyWhite),
                        modifier = Modifier.fillMaxWidth().testTag("end_live_button")
                    ) {
                        Icon(Icons.Filled.StopCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("End Live Broadcast")
                    }
                }
            }

            item {
                Text(
                    "Live Chat & Moderation",
                    style = MaterialTheme.typography.titleMedium,
                    color = SammyWhite,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            items(liveChat.takeLast(25), key = { it.id }) { msg ->
                LiveChatRow(
                    msg = msg,
                    canBlock = msg.senderId != currentUserId,
                    onBlock = { onBlockUser(msg.senderId, msg.senderName) }
                )
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = chatDraft,
                        onValueChange = { chatDraft = it },
                        placeholder = { Text("Reply to viewers…") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            if (chatDraft.isNotBlank()) {
                                onSendChat(activeStream.id, chatDraft)
                                chatDraft = ""
                            }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send chat", tint = SammyRed)
                    }
                }
            }
        }
    }
}

@Composable
fun LiveViewerScreen(
    stream: LiveStream,
    currentUserId: String,
    channels: List<Channel>,
    subscriptions: List<Subscription>,
    liveChat: List<LiveChatMessage>,
    prefs: GlobalPreferences,
    onBack: () -> Unit,
    onJoinLeave: (delta: Long) -> Unit,
    onSendChat: (message: String, isReaction: Boolean) -> Unit,
    onToggleSubscribe: (Channel) -> Unit,
    onReportStream: (reason: String, details: String) -> Unit,
    onBlockUser: (userId: String, name: String) -> Unit
) {
    BackHandler(onBack = onBack)

    DisposableEffect(stream.id) {
        if (stream.status == "live") onJoinLeave(1L)
        onDispose {
            if (stream.status == "live") onJoinLeave(-1L)
        }
    }

    var chatInput by remember { mutableStateOf("") }
    var showReportDialog by remember { mutableStateOf(false) }

    val creatorChannel = channels.find { it.id == stream.creatorId || it.ownerId == stream.creatorId }
        ?: Channel(id = stream.creatorId, ownerId = stream.creatorId, displayName = stream.creatorName, avatarUrl = stream.creatorAvatarUrl)
    val isSubscribed = subscriptions.any { it.channelId == creatorChannel.id }

    if (showReportDialog) {
        ReportDialog(
            targetTitle = stream.title,
            onDismiss = { showReportDialog = false },
            onSubmit = { reason, details ->
                showReportDialog = false
                onReportStream(reason, details)
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SammyBlack)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = SammyWhite)
                }
                if (stream.status == "live") LiveBadge()
                Spacer(modifier = Modifier.width(8.dp))
                Text("${formatCount(stream.viewerCount)} watching", style = MaterialTheme.typography.labelLarge, color = SammyWhite)
            }
            IconButton(onClick = { showReportDialog = true }) {
                Icon(Icons.Filled.Flag, contentDescription = "Report live stream", tint = SammyTextSecondary)
            }
        }

        if (stream.playbackUrl.isNotBlank()) {
            SammyMediaPlayer(
                streamUrl = stream.playbackUrl,
                quality = prefs.quality,
                subtitlesEnabled = prefs.subtitlesEnabled
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(SammySurfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_banner_live_stage),
                    contentDescription = stream.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    alpha = 0.35f
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                    LiveBadge()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(stream.title, style = MaterialTheme.typography.titleMedium, color = SammyWhite)
                    Text(
                        text = if (stream.status == "scheduled") "Scheduled broadcast — chat room is open" else "Broadcast room active — connect HLS/LiveKit URL in Studio for multi-device video relay",
                        style = MaterialTheme.typography.bodySmall,
                        color = SammyTextSecondary
                    )
                }
            }
        }

        Surface(color = SammySurface, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    AvatarCircle(avatarUrl = stream.creatorAvatarUrl, sizeDp = 40)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(stream.title, style = MaterialTheme.typography.titleSmall, color = SammyWhite)
                        Text("${stream.creatorName} • ${stream.category} • ${stream.country}", style = MaterialTheme.typography.bodySmall, color = SammyTextSecondary)
                    }
                }
                if (stream.creatorId != currentUserId) {
                    Button(
                        onClick = { onToggleSubscribe(creatorChannel) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSubscribed) SammyCard else SammyRed,
                            contentColor = SammyWhite
                        )
                    ) {
                        Text(if (isSubscribed) "Subscribed" else "Follow")
                    }
                }
            }
        }

        // Reaction Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("❤️", "🔥", "👏", "🎉").forEach { emoji ->
                Surface(
                    color = SammySurfaceElevated,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.clickable { onSendChat(emoji, true) }
                ) {
                    Text(emoji, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Text("${formatCount(stream.reactionsCount)} reactions", style = MaterialTheme.typography.labelSmall, color = SammyWarning)
        }

        // Real-time Live Chat
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(liveChat, key = { it.id }) { msg ->
                LiveChatRow(
                    msg = msg,
                    canBlock = msg.senderId != currentUserId,
                    onBlock = { onBlockUser(msg.senderId, msg.senderName) }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SammySurface)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = chatInput,
                onValueChange = { chatInput = it },
                placeholder = { Text("Say something in live chat…") },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("live_chat_input")
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (chatInput.isNotBlank()) {
                        onSendChat(chatInput, false)
                        chatInput = ""
                    }
                },
                modifier = Modifier.testTag("live_chat_send")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send live chat", tint = SammyRed)
            }
        }
    }
}

@Composable
private fun LiveChatRow(
    msg: LiveChatMessage,
    canBlock: Boolean,
    onBlock: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = msg.senderName,
                style = MaterialTheme.typography.labelMedium,
                color = SammyRed,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = msg.message,
                style = MaterialTheme.typography.bodyMedium,
                color = SammyWhite
            )
        }
        if (canBlock) {
            IconButton(onClick = onBlock, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Filled.Block, contentDescription = "Block user", tint = SammyTextMuted, modifier = Modifier.size(16.dp))
            }
        }
    }
}
