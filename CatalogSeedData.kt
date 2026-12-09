package com.example.data

import com.example.R
import com.example.data.model.CatalogMedia
import com.example.data.model.EpisodeItem

object CatalogSeedData {

    val supportedCountries = listOf(
        "All Regions", "Global", "United States", "United Kingdom", "Nigeria",
        "Japan", "South Korea", "India", "Brazil", "France", "Germany", "Canada"
    )

    val supportedLanguages = listOf(
        "English", "Español", "Français", "日本語", "한국어",
        "Português", "Deutsch", "हिन्दी", "Yorùbá", "العربية"
    )

    val currencyRates = mapOf(
        "USD" to ("$" to 1.0),
        "EUR" to ("€" to 0.92),
        "GBP" to ("£" to 0.79),
        "NGN" to ("₦" to 1580.0),
        "JPY" to ("¥" to 152.0),
        "INR" to ("₹" to 84.5),
        "BRL" to ("R$" to 5.75),
        "CAD" to ("CA$" to 1.39)
    )

    val supportedTimezones = listOf(
        "UTC",
        "America/New_York",
        "America/Los_Angeles",
        "Europe/London",
        "Europe/Paris",
        "Africa/Lagos",
        "Asia/Tokyo",
        "Asia/Seoul",
        "Asia/Kolkata",
        "America/Sao_Paulo"
    )

    val defaultCategories = listOf(
        "All", "Trending", "Music & Live", "Sci-Fi & Tech", "Cinema",
        "Gaming", "Documentary", "Comedy", "Sports", "Creators"
    )

    fun formatCurrency(usdAmount: Double, currencyCode: String): String {
        val (symbol, rate) = currencyRates[currencyCode] ?: ("$" to 1.0)
        val converted = usdAmount * rate
        return if (rate >= 100) {
            "$symbol${"%,.0f".format(converted)}"
        } else {
            "$symbol${"%,.2f".format(converted)}"
        }
    }

    fun resolvePosterDrawable(key: String): Int = when (key) {
        "img_hero_neon_horizon" -> R.drawable.img_hero_neon_horizon
        "img_poster_atlantic_echoes" -> R.drawable.img_poster_atlantic_echoes
        "img_poster_midnight_shibuya" -> R.drawable.img_poster_midnight_shibuya
        "img_banner_live_stage" -> R.drawable.img_banner_live_stage
        else -> R.drawable.img_hero_neon_horizon
    }

    // Licensed Creative Commons / Blender Foundation open-cinema streams for genuine Media3 ExoPlayer playback
    val licensedCatalog: List<CatalogMedia> = listOf(
        CatalogMedia(
            id = "ss_orig_neon_horizon",
            title = "Neon Horizon",
            synopsis = "In a rain-soaked megacity of 2089, a rogue broadcast engineer uncovers a hidden orbital relay that connects disconnected communities across the globe.",
            mediaType = "movie",
            genres = listOf("Sci-Fi", "Thriller", "Cyberpunk"),
            cast = listOf("Kaito Takahashi", "Amara Okafor", "Elena Rostova", "Marcus Vance"),
            country = "United States",
            releaseYear = 2026L,
            rating = "PG-13",
            durationMinutes = 112L,
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
            audioLanguages = listOf("English", "日本語", "Español", "Français"),
            subtitleLanguages = listOf("English", "Español", "Français", "日本語", "Deutsch", "Português"),
            licenseHolder = "SammyStream Originals (CC-BY Open Cinema)",
            licenseStatus = "licensed",
            featured = true,
            seasonsCount = 0L,
            localPosterKey = "img_hero_neon_horizon",
            localBackdropKey = "img_hero_neon_horizon"
        ),
        CatalogMedia(
            id = "ss_orig_midnight_shibuya",
            title = "Midnight Shibuya",
            synopsis = "An anthology crime-mystery series following night-shift musicians, couriers, and detectives whose paths cross beneath Tokyo's crimson lanterns.",
            mediaType = "series",
            genres = listOf("Drama", "Mystery", "Crime"),
            cast = listOf("Haruka Sato", "Renjiro Mori", "Chloe Laurent"),
            country = "Japan",
            releaseYear = 2026L,
            rating = "TV-14",
            durationMinutes = 48L,
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
            audioLanguages = listOf("日本語", "English", "한국어"),
            subtitleLanguages = listOf("English", "日本語", "한국어", "Español", "Français"),
            licenseHolder = "SammyStream Tokyo Studios (Licensed)",
            licenseStatus = "licensed",
            featured = true,
            seasonsCount = 2L,
            localPosterKey = "img_poster_midnight_shibuya",
            localBackdropKey = "img_poster_midnight_shibuya",
            episodes = listOf(
                EpisodeItem(1, 1, "Red Lantern Frequency", "A late-night radio host receives an encrypted voice note from Shibuya Crossing.", 46, "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4"),
                EpisodeItem(1, 2, "Rain on Center Gai", "Detective Mori traces the audio signature to an underground vinyl bar.", 44, "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4"),
                EpisodeItem(1, 3, "Last Train to Shinjuku", "The courier network rallies to protect a witness before sunrise.", 49, "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"),
                EpisodeItem(2, 1, "Neon Encore", "Six months later, a new broadcast appears on pirate frequencies.", 51, "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4")
            )
        ),
        CatalogMedia(
            id = "ss_orig_atlantic_echoes",
            title = "Echoes of the Atlantic",
            synopsis = "Two coastal archivists journey from Lagos to Lisbon to preserve vanishing maritime folk songs before a historic lighthouse closes forever.",
            mediaType = "movie",
            genres = listOf("Drama", "Music", "Adventure"),
            cast = listOf("Tunde Adebayo", "Inês Ferreira", "Mateo Silva"),
            country = "Nigeria",
            releaseYear = 2025L,
            rating = "PG",
            durationMinutes = 98L,
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            audioLanguages = listOf("English", "Português", "Yorùbá"),
            subtitleLanguages = listOf("English", "Português", "Français", "Español"),
            licenseHolder = "SammyStream Global Cinema (Licensed)",
            licenseStatus = "licensed",
            featured = true,
            seasonsCount = 0L,
            localPosterKey = "img_poster_atlantic_echoes",
            localBackdropKey = "img_poster_atlantic_echoes"
        ),
        CatalogMedia(
            id = "ss_orig_stage_unplugged",
            title = "Creator Hub: World Tour",
            synopsis = "Behind-the-scenes docuseries capturing independent artists building global audiences from bedroom studios to sold-out arena stages.",
            mediaType = "series",
            genres = listOf("Documentary", "Music & Live"),
            cast = listOf("Lina Park", "Sammy Collective", "Devon Brooks"),
            country = "United Kingdom",
            releaseYear = 2026L,
            rating = "TV-PG",
            durationMinutes = 42L,
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
            audioLanguages = listOf("English", "Español", "한국어"),
            subtitleLanguages = listOf("English", "Español", "Deutsch", "日本語"),
            licenseHolder = "SammyStream Studios (Licensed)",
            licenseStatus = "licensed",
            featured = false,
            seasonsCount = 1L,
            localPosterKey = "img_banner_live_stage",
            localBackdropKey = "img_banner_live_stage",
            episodes = listOf(
                EpisodeItem(1, 1, "London Soundcheck", "Inside the 48-hour rehearsal before the global livestream premiere.", 41, "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"),
                EpisodeItem(1, 2, "Seoul Rooftop Session", "Collaborating with synth producers across borders in real time.", 39, "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4")
            )
        ),
        CatalogMedia(
            id = "ss_orig_elephants_dream",
            title = "The Clockwork Machine",
            synopsis = "An experimental animated sci-fi short feature exploring memory, mechanical worlds, and human connection.",
            mediaType = "movie",
            genres = listOf("Sci-Fi", "Animation"),
            cast = listOf("Cas Jansen", "Tygo Gernandt"),
            country = "Germany",
            releaseYear = 2024L,
            rating = "PG",
            durationMinutes = 65L,
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
            audioLanguages = listOf("English", "Deutsch", "Français"),
            subtitleLanguages = listOf("English", "Deutsch", "Español"),
            licenseHolder = "Orange Open Movie Project (CC-BY)",
            licenseStatus = "licensed",
            featured = false,
            seasonsCount = 0L,
            localPosterKey = "img_hero_neon_horizon",
            localBackdropKey = "img_hero_neon_horizon"
        )
    )
}
