package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.CatalogSeedData
import com.example.data.GlobalPreferences
import com.example.data.model.CatalogMedia
import com.example.data.model.Channel
import com.example.data.model.LiveStream
import com.example.data.model.Subscription
import com.example.data.model.UiState
import com.example.data.model.Video
import com.example.data.model.WatchHistoryItem
import com.example.data.model.WatchlistItem
import com.example.ui.components.AvatarCircle
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LiveStreamCard
import com.example.ui.components.PosterCard
import com.example.ui.components.VideoCard
import com.example.ui.components.formatCount
import com.example.ui.theme.SammyBlack
import com.example.ui.theme.SammyCard
import com.example.ui.theme.SammyRed
import com.example.ui.theme.SammySurfaceElevated
import com.example.ui.theme.SammyTextMuted
import com.example.ui.theme.SammyTextSecondary
import com.example.ui.theme.SammyWhite

@Composable
fun HomeScreen(
    catalog: List<CatalogMedia>,
    recommendedVideos: List<Video>,
    videosState: UiState<List<Video>>,
    liveStreamsState: UiState<List<LiveStream>>,
    channels: List<Channel>,
    subscriptions: List<Subscription>,
    watchHistory: List<WatchHistoryItem>,
    watchlist: List<WatchlistItem>,
    prefs: GlobalPreferences,
    onSearchClick: () -> Unit,
    onOpenCatalogItem: (CatalogMedia) -> Unit,
    onPlayCatalogItem: (CatalogMedia) -> Unit,
    onToggleWatchlist: (CatalogMedia) -> Unit,
    onOpenVideo: (Video) -> Unit,
    onOpenLiveStream: (LiveStream) -> Unit,
    onGoLiveClick: () -> Unit,
    onToggleSubscribe: (Channel) -> Unit,
    onUploadClick: () -> Unit,
    onSeeAllMovies: () -> Unit,
    onSeeAllLive: () -> Unit
) {
    val featuredList = catalog.filter { it.featured }.ifEmpty { catalog.take(3) }
    val hero = featuredList.firstOrNull()
    val allVideos = (videosState as? UiState.Success)?.data ?: emptyList()
    val trendingVideos = allVideos.sortedByDescending { it.viewsCount + it.likesCount * 3 }.take(8)
    val recentVideos = allVideos.take(10)
    val liveList = (liveStreamsState as? UiState.Success)?.data?.filter { it.status == "live" || it.status == "scheduled" } ?: emptyList()
    val seriesList = catalog.filter { it.mediaType == "series" }
    val moviesList = catalog.filter { it.mediaType == "movie" }
    val subChannelIds = subscriptions.map { it.channelId }.toSet()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SammyBlack),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        // 1. Quick Search Bar pill
        item {
            Surface(
                color = SammySurfaceElevated,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable(onClick = onSearchClick)
                    .testTag("home_search_bar")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = SammyTextSecondary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Search movies, series, creators, live…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SammyTextMuted
                    )
                }
            }
        }

        // 2. Featured Movie Hero Banner
        if (hero != null) {
            item {
                val isSaved = watchlist.any { it.mediaId == hero.id }
                FeaturedHeroBanner(
                    media = hero,
                    isSaved = isSaved,
                    onPlay = { onPlayCatalogItem(hero) },
                    onDetails = { onOpenCatalogItem(hero) },
                    onToggleWatchlist = { onToggleWatchlist(hero) }
                )
            }
        }

        // 3. Continue Watching
        if (watchHistory.isNotEmpty()) {
            item {
                SectionHeader(title = "Continue Watching")
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(watchHistory, key = { it.mediaId }) { item ->
                        ContinueWatchingCard(
                            item = item,
                            onClick = {
                                val cat = catalog.find { it.id == item.mediaId }
                                val vid = allVideos.find { it.id == item.mediaId }
                                if (cat != null) onPlayCatalogItem(cat)
                                else if (vid != null) onOpenVideo(vid)
                            }
                        )
                    }
                }
            }
        }

        // 4. Popular Live Broadcasts
        item {
            SectionHeader(
                title = "Live Broadcasts",
                actionLabel = "See All",
                onAction = onSeeAllLive
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (liveList.isEmpty()) {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    EmptyStateCard(
                        icon = Icons.Filled.LiveTv,
                        title = "No live broadcasts right now",
                        subtitle = "Be the first creator to go live worldwide with real-time chat.",
                        actionLabel = "Go Live Now",
                        onAction = onGoLiveClick
                    )
                }
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(liveList, key = { it.id }) { stream ->
                        LiveStreamCard(stream = stream, onClick = { onOpenLiveStream(stream) })
                    }
                }
            }
        }

        // 5. Featured Movies & Recommended TV Series
        item {
            SectionHeader(
                title = "Featured Movies",
                actionLabel = "All Cinema",
                onAction = onSeeAllMovies
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(moviesList, key = { it.id }) { movie ->
                    PosterCard(media = movie, onClick = { onOpenCatalogItem(movie) })
                }
            }
        }

        if (seriesList.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Recommended TV Series",
                    actionLabel = "Browse Series",
                    onAction = onSeeAllMovies
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(seriesList, key = { it.id }) { series ->
                        PosterCard(media = series, onClick = { onOpenCatalogItem(series) })
                    }
                }
            }
        }

        // 6. Recommended Videos (Personalized)
        item {
            SectionHeader(title = "Recommended For You")
            Spacer(modifier = Modifier.height(10.dp))
            when (videosState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = SammyRed)
                    }
                }
                is UiState.Error -> {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        EmptyStateCard(
                            icon = Icons.Filled.VideoCall,
                            title = "Could not load videos",
                            subtitle = videosState.message
                        )
                    }
                }
                is UiState.Success -> {
                    if (recommendedVideos.isEmpty()) {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            EmptyStateCard(
                                icon = Icons.Filled.VideoCall,
                                title = "Creator Feed Ready",
                                subtitle = "Upload the first video or Short to SammyStream and reach global viewers.",
                                actionLabel = "Upload Video",
                                onAction = onUploadClick
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            recommendedVideos.take(4).forEach { video ->
                                VideoCard(
                                    video = video,
                                    timezoneId = prefs.timezone,
                                    onClick = { onOpenVideo(video) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 7. Popular Creators
        if (channels.isNotEmpty()) {
            item {
                SectionHeader(title = "Popular Creators")
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(channels.sortedByDescending { it.subscriberCount }.take(10), key = { it.id }) { channel ->
                        val isSub = channel.id in subChannelIds || channel.ownerId in subChannelIds
                        CreatorSpotlightCard(
                            channel = channel,
                            isSubscribed = isSub,
                            onToggleSubscribe = { onToggleSubscribe(channel) }
                        )
                    }
                }
            }
        }

        // 8. Trending & Recently Uploaded
        if (trendingVideos.isNotEmpty()) {
            item {
                SectionHeader(title = "Trending Videos")
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(trendingVideos, key = { it.id }) { video ->
                        Box(modifier = Modifier.width(280.dp)) {
                            VideoCard(
                                video = video,
                                timezoneId = prefs.timezone,
                                onClick = { onOpenVideo(video) }
                            )
                        }
                    }
                }
            }
        }

        if (recentVideos.size > 4) {
            item {
                SectionHeader(title = "Recently Uploaded")
            }
            items(recentVideos.drop(4), key = { "recent_${it.id}" }) { video ->
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    VideoCard(
                        video = video,
                        timezoneId = prefs.timezone,
                        onClick = { onOpenVideo(video) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FeaturedHeroBanner(
    media: CatalogMedia,
    isSaved: Boolean,
    onPlay: () -> Unit,
    onDetails: () -> Unit,
    onToggleWatchlist: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(236.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(SammyCard)
            .clickable(onClick = onDetails)
            .testTag("featured_hero_banner")
    ) {
        if (media.backdropUrl.isNotBlank()) {
            AsyncImage(
                model = media.backdropUrl,
                contentDescription = media.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Image(
                painter = painterResource(id = CatalogSeedData.resolvePosterDrawable(media.localBackdropKey)),
                contentDescription = media.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, SammyBlack.copy(alpha = 0.55f), SammyBlack.copy(alpha = 0.94f))
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        ) {
            Surface(color = SammyRed, shape = RoundedCornerShape(6.dp)) {
                Text(
                    text = "SAMMYSTREAM ORIGINAL",
                    style = MaterialTheme.typography.labelSmall,
                    color = SammyWhite,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = media.title,
                style = MaterialTheme.typography.headlineMedium,
                color = SammyWhite
            )
            Text(
                text = "${media.genres.joinToString(" • ")} • ${media.releaseYear} • ${media.rating}",
                style = MaterialTheme.typography.bodySmall,
                color = SammyTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onPlay,
                    colors = ButtonDefaults.buttonColors(containerColor = SammyRed, contentColor = SammyWhite),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("hero_play_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Watch Now", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onToggleWatchlist,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = "Watchlist",
                        tint = SammyWhite,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isSaved) "In Watchlist" else "Watchlist", color = SammyWhite)
                }
            }
        }
    }
}

@Composable
private fun ContinueWatchingCard(
    item: WatchHistoryItem,
    onClick: () -> Unit
) {
    val progress = if (item.durationMs > 0) (item.progressMs.toFloat() / item.durationMs.toFloat()).coerceIn(0f, 1f) else 0.15f
    Surface(
        color = SammySurfaceElevated,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .width(196.dp)
            .clickable(onClick = onClick)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(SammyCard)
            ) {
                if (item.thumbnailUrl.isNotBlank()) {
                    AsyncImage(
                        model = item.thumbnailUrl,
                        contentDescription = item.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Image(
                        painter = painterResource(id = com.example.R.drawable.img_hero_neon_horizon),
                        contentDescription = item.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                Surface(
                    color = SammyBlack.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Icon(
                        Icons.Filled.PlayArrow,
                        contentDescription = "Resume",
                        tint = SammyWhite,
                        modifier = Modifier.padding(6.dp)
                    )
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(3.dp),
                color = SammyRed,
                trackColor = SammyCard
            )
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = SammyWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val label = if (item.seasonNumber > 0) "S${item.seasonNumber} E${item.episodeNumber}" else item.mediaType.uppercase()
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = SammyTextMuted
                )
            }
        }
    }
}

@Composable
private fun CreatorSpotlightCard(
    channel: Channel,
    isSubscribed: Boolean,
    onToggleSubscribe: () -> Unit
) {
    Surface(
        color = SammySurfaceElevated,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.width(164.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AvatarCircle(avatarUrl = channel.avatarUrl, sizeDp = 52)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = channel.displayName,
                style = MaterialTheme.typography.titleSmall,
                color = SammyWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${formatCount(channel.subscriberCount)} subs • ${channel.country}",
                style = MaterialTheme.typography.bodySmall,
                color = SammyTextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onToggleSubscribe,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSubscribed) SammyCard else SammyRed,
                    contentColor = SammyWhite
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isSubscribed) "Subscribed" else "Subscribe",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = SammyWhite
        )
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel, color = SammyRed, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
