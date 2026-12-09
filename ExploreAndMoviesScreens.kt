package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.data.model.EpisodeItem
import com.example.data.model.UiState
import com.example.data.model.Video
import com.example.data.model.WatchlistItem
import com.example.ui.components.AvatarCircle
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PosterCard
import com.example.ui.components.SammyMediaPlayer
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
fun ExploreScreen(
    searchQuery: String,
    selectedCategory: String,
    categories: List<String>,
    videosState: UiState<List<Video>>,
    catalog: List<CatalogMedia>,
    channels: List<Channel>,
    prefs: GlobalPreferences,
    onSearchChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onRegionChange: (String) -> Unit,
    onOpenVideo: (Video) -> Unit,
    onOpenCatalog: (CatalogMedia) -> Unit
) {
    var showRegionMenu by remember { mutableStateOf(false) }
    val videos = (videosState as? UiState.Success)?.data ?: emptyList()

    val filteredVideos = remember(videos, searchQuery, selectedCategory, prefs.regionFilter) {
        videos.filter { video ->
            val matchesQuery = searchQuery.isBlank() ||
                video.title.contains(searchQuery, ignoreCase = true) ||
                video.creatorName.contains(searchQuery, ignoreCase = true) ||
                video.tags.any { it.contains(searchQuery, ignoreCase = true) }
            val matchesCategory = selectedCategory == "All" ||
                selectedCategory == "Trending" ||
                video.category.equals(selectedCategory, ignoreCase = true)
            val matchesRegion = prefs.regionFilter == "All Regions" ||
                video.country.equals(prefs.regionFilter, ignoreCase = true)
            matchesQuery && matchesCategory && matchesRegion
        }
    }

    val shorts = filteredVideos.filter { it.shortFormat }
    val standardVideos = filteredVideos.filterNot { it.shortFormat }

    val matchingCatalog = remember(catalog, searchQuery, prefs.regionFilter) {
        catalog.filter { item ->
            val matchesQuery = searchQuery.isBlank() ||
                item.title.contains(searchQuery, ignoreCase = true) ||
                item.genres.any { it.contains(searchQuery, ignoreCase = true) } ||
                item.cast.any { it.contains(searchQuery, ignoreCase = true) }
            val matchesRegion = prefs.regionFilter == "All Regions" ||
                item.country.equals(prefs.regionFilter, ignoreCase = true)
            matchesQuery && matchesRegion
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SammyBlack),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search global videos, movies, tags, creators…") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("explore_search_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Regional Discovery", style = MaterialTheme.typography.titleSmall, color = SammyTextSecondary)
                    Box {
                        OutlinedButton(onClick = { showRegionMenu = true }) {
                            Icon(Icons.Filled.Public, contentDescription = null, modifier = Modifier.size(16.dp), tint = SammyRed)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(prefs.regionFilter, color = SammyWhite)
                        }
                        DropdownMenu(expanded = showRegionMenu, onDismissRequest = { showRegionMenu = false }) {
                            CatalogSeedData.supportedCountries.forEach { region ->
                                DropdownMenuItem(
                                    text = { Text(region) },
                                    onClick = {
                                        showRegionMenu = false
                                        onRegionChange(region)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    val selected = category == selectedCategory
                    FilterChip(
                        selected = selected,
                        onClick = { onCategoryChange(category) },
                        label = { Text(category) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SammyRed,
                            selectedLabelColor = SammyWhite
                        )
                    )
                }
            }
        }

        if (shorts.isNotEmpty()) {
            item {
                SectionHeader(title = "SammyStream Shorts")
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(shorts, key = { it.id }) { short ->
                        Box(
                            modifier = Modifier
                                .width(142.dp)
                                .aspectRatio(9f / 16f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(SammyCard)
                                .clickable { onOpenVideo(short) }
                        ) {
                            if (short.thumbnailUrl.isNotBlank()) {
                                AsyncImage(
                                    model = short.thumbnailUrl,
                                    contentDescription = short.title,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Image(
                                    painter = painterResource(id = com.example.R.drawable.img_poster_midnight_shibuya),
                                    contentDescription = short.title,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.verticalGradient(listOf(Color.Transparent, SammyBlack.copy(alpha = 0.85f))))
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = short.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SammyWhite,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${formatCount(short.viewsCount)} views",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SammyTextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        if (matchingCatalog.isNotEmpty()) {
            item {
                SectionHeader(title = "Cinema & Series Matches")
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(matchingCatalog, key = { it.id }) { item ->
                        PosterCard(media = item, onClick = { onOpenCatalog(item) })
                    }
                }
            }
        }

        if (channels.isNotEmpty() && searchQuery.isNotBlank()) {
            val matchedChannels = channels.filter {
                it.displayName.contains(searchQuery, ignoreCase = true) ||
                    it.handle.contains(searchQuery, ignoreCase = true)
            }
            if (matchedChannels.isNotEmpty()) {
                item {
                    SectionHeader(title = "Matching Creators")
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(matchedChannels, key = { it.id }) { ch ->
                            Surface(
                                color = SammySurfaceElevated,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AvatarCircle(avatarUrl = ch.avatarUrl, sizeDp = 40)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(ch.displayName, style = MaterialTheme.typography.titleSmall, color = SammyWhite)
                                        Text("${ch.handle} • ${formatCount(ch.subscriberCount)} subs", style = MaterialTheme.typography.bodySmall, color = SammyTextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(title = "Discover Videos")
        }

        if (standardVideos.isEmpty() && shorts.isEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    EmptyStateCard(
                        icon = Icons.Filled.Explore,
                        title = "No matching creator videos",
                        subtitle = "Try another keyword, genre, or switch Regional Discovery back to All Regions."
                    )
                }
            }
        } else {
            items(standardVideos, key = { it.id }) { video ->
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
fun MoviesScreen(
    catalog: List<CatalogMedia>,
    watchlist: List<WatchlistItem>,
    onOpenCatalog: (CatalogMedia) -> Unit,
    onPlayCatalog: (CatalogMedia) -> Unit,
    onToggleWatchlist: (CatalogMedia) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedGenre by remember { mutableStateOf("All") }

    val allGenres = remember(catalog) {
        listOf("All") + catalog.flatMap { it.genres }.distinct()
    }

    val filteredCatalog = remember(catalog, selectedTab, selectedGenre) {
        catalog.filter { item ->
            val tabMatch = when (selectedTab) {
                1 -> item.mediaType == "movie"
                2 -> item.mediaType == "series"
                else -> true
            }
            val genreMatch = selectedGenre == "All" || item.genres.contains(selectedGenre)
            tabMatch && genreMatch
        }
    }

    val savedCatalog = catalog.filter { media -> watchlist.any { it.mediaId == media.id } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SammyBlack),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = SammyBlack,
                contentColor = SammyRed
            ) {
                listOf("All Cinema", "Movies", "TV Series").forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label, color = if (selectedTab == idx) SammyRed else SammyTextSecondary) }
                    )
                }
            }
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(allGenres) { genre ->
                    FilterChip(
                        selected = selectedGenre == genre,
                        onClick = { selectedGenre = genre },
                        label = { Text(genre) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SammyRed,
                            selectedLabelColor = SammyWhite
                        )
                    )
                }
            }
        }

        if (savedCatalog.isNotEmpty()) {
            item {
                SectionHeader(title = "My Watchlist")
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(savedCatalog, key = { "wl_${it.id}" }) { item ->
                        PosterCard(media = item, onClick = { onOpenCatalog(item) })
                    }
                }
            }
        }

        if (filteredCatalog.isEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    EmptyStateCard(
                        icon = Icons.Filled.Movie,
                        title = "No titles match this genre",
                        subtitle = "Select another genre filter to browse licensed SammyStream Movies & Series."
                    )
                }
            }
        } else {
            items(filteredCatalog, key = { it.id }) { media ->
                val isSaved = watchlist.any { it.mediaId == media.id }
                Surface(
                    color = SammySurface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { onOpenCatalog(media) }
                ) {
                    Row(modifier = Modifier.padding(12.dp)) {
                        Box(
                            modifier = Modifier
                                .width(106.dp)
                                .aspectRatio(3f / 4f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SammyCard)
                        ) {
                            if (media.posterUrl.isNotBlank()) {
                                AsyncImage(
                                    model = media.posterUrl,
                                    contentDescription = media.title,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Image(
                                    painter = painterResource(id = CatalogSeedData.resolvePosterDrawable(media.localPosterKey)),
                                    contentDescription = media.title,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(color = SammyRed.copy(alpha = 0.2f), shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        text = if (media.mediaType == "series") "SERIES • ${media.seasonsCount}S" else "MOVIE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SammyRed,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("${media.releaseYear} • ${media.rating}", style = MaterialTheme.typography.labelSmall, color = SammyTextMuted)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(media.title, style = MaterialTheme.typography.titleMedium, color = SammyWhite)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = media.synopsis,
                                style = MaterialTheme.typography.bodySmall,
                                color = SammyTextSecondary,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onPlayCatalog(media) },
                                    colors = ButtonDefaults.buttonColors(containerColor = SammyRed, contentColor = SammyWhite),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Play")
                                }
                                IconButton(onClick = { onToggleWatchlist(media) }) {
                                    Icon(
                                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                        contentDescription = "Save to watchlist",
                                        tint = if (isSaved) SammyRed else SammyWhite
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CatalogDetailPlayerScreen(
    media: CatalogMedia,
    initialEpisode: EpisodeItem?,
    initialPositionMs: Long,
    isSaved: Boolean,
    prefs: GlobalPreferences,
    onBack: () -> Unit,
    onToggleWatchlist: () -> Unit,
    onQualityChange: (String) -> Unit,
    onToggleSubtitles: () -> Unit,
    onProgressSample: (posMs: Long, durMs: Long, season: Int, episode: Int) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedEpisode by remember(media.id, initialEpisode) {
        mutableStateOf(initialEpisode ?: media.episodes.firstOrNull())
    }
    var selectedAudio by remember(media.id) {
        mutableStateOf(media.audioLanguages.firstOrNull() ?: "English")
    }
    var selectedSubtitle by remember(media.id) {
        mutableStateOf(media.subtitleLanguages.firstOrNull() ?: "English")
    }
    var showAudioMenu by remember { mutableStateOf(false) }
    var showSubtitleMenu by remember { mutableStateOf(false) }

    val activeStreamUrl = selectedEpisode?.streamUrl?.ifBlank { media.streamUrl } ?: media.streamUrl

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SammyBlack),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("catalog_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = SammyWhite)
                }
                Text(
                    text = media.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = SammyWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        item {
            SammyMediaPlayer(
                streamUrl = activeStreamUrl,
                initialPositionMs = initialPositionMs,
                quality = prefs.quality,
                subtitlesEnabled = prefs.subtitlesEnabled,
                subtitleLabel = selectedSubtitle,
                onQualityChange = onQualityChange,
                onToggleSubtitles = onToggleSubtitles,
                onProgressSample = { pos, dur ->
                    onProgressSample(
                        pos,
                        dur,
                        selectedEpisode?.seasonNumber ?: 0,
                        selectedEpisode?.episodeNumber ?: 0
                    )
                }
            )
        }

        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (selectedEpisode != null) {
                        "${media.title} — S${selectedEpisode!!.seasonNumber} E${selectedEpisode!!.episodeNumber}: ${selectedEpisode!!.title}"
                    } else {
                        media.title
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    color = SammyWhite
                )
                Text(
                    text = "${media.releaseYear} • ${media.rating} • ${media.durationMinutes}m • ${media.country}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SammyTextSecondary
                )
                Text(
                    text = selectedEpisode?.synopsis ?: media.synopsis,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SammyWhite
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(onClick = onToggleWatchlist) {
                        Icon(
                            if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = null,
                            tint = if (isSaved) SammyRed else SammyWhite
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isSaved) "In Watchlist" else "Watchlist", color = SammyWhite)
                    }

                    Box {
                        OutlinedButton(onClick = { showAudioMenu = true }) {
                            Text("Audio: $selectedAudio", color = SammyWhite)
                        }
                        DropdownMenu(expanded = showAudioMenu, onDismissRequest = { showAudioMenu = false }) {
                            media.audioLanguages.forEach { lang ->
                                DropdownMenuItem(
                                    text = { Text(lang) },
                                    onClick = {
                                        selectedAudio = lang
                                        showAudioMenu = false
                                    }
                                )
                            }
                        }
                    }

                    Box {
                        OutlinedButton(onClick = { showSubtitleMenu = true }) {
                            Text("CC: $selectedSubtitle", color = SammyWhite)
                        }
                        DropdownMenu(expanded = showSubtitleMenu, onDismissRequest = { showSubtitleMenu = false }) {
                            media.subtitleLanguages.forEach { lang ->
                                DropdownMenuItem(
                                    text = { Text(lang) },
                                    onClick = {
                                        selectedSubtitle = lang
                                        showSubtitleMenu = false
                                    }
                                )
                            }
                        }
                    }
                }

                Surface(color = SammySurfaceElevated, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Cast: ${media.cast.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = SammyTextSecondary)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = SammyRed, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Licensed: ${media.licenseHolder}", style = MaterialTheme.typography.labelSmall, color = SammyTextMuted)
                        }
                    }
                }
            }
        }

        if (media.episodes.isNotEmpty()) {
            item {
                SectionHeader(title = "Seasons & Episodes")
            }
            items(media.episodes) { ep ->
                val isCurrent = ep == selectedEpisode
                Surface(
                    color = if (isCurrent) SammyRed.copy(alpha = 0.2f) else SammySurfaceElevated,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { selectedEpisode = ep }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isCurrent) SammyRed else SammyCard),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = "Play episode", tint = SammyWhite)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "S${ep.seasonNumber} E${ep.episodeNumber} • ${ep.title}",
                                style = MaterialTheme.typography.titleSmall,
                                color = SammyWhite,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold
                            )
                            Text(
                                text = ep.synopsis,
                                style = MaterialTheme.typography.bodySmall,
                                color = SammyTextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text("${ep.durationMinutes}m", style = MaterialTheme.typography.labelSmall, color = SammyTextMuted)
                    }
                }
            }
        }
    }
}
