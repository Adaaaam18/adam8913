package com.example.model

import androidx.annotation.DrawableRes

enum class HubTab(val label: String) {
    HUB("Hub"),
    SUPPORT("Support"),
    CHANNELS("Channels"),
    VIDEOS("Videos"),
}

data class ChannelProfile(
    val channelName: String = "NEXUS GG",
    val tagline: String = "High-FPS PC Builds, Pro Setups & Next-Gen Tech",
    val avatarPath: String? = null,
)

data class SupportTier(
    val amountEgp: Int,
    val title: String,
    val perk: String,
    val badge: String? = null,
)

enum class PaymentMethod(val displayName: String) {
    ORANGE_CASH("Orange Cash"),
}

enum class SocialPlatform {
    YOUTUBE,
    TIKTOK,
    DISCORD,
    INSTAGRAM,
}

data class SocialChannel(
    val platform: SocialPlatform,
    val name: String,
    val handle: String,
    val ctaLabel: String,
    val statsLabel: String,
    val description: String,
    val url: String,
)

enum class VideoPlatform(val label: String) {
    ALL("All"),
    YOUTUBE("YouTube"),
    TIKTOK("TikTok"),
}

data class VideoItem(
    val id: String,
    val title: String,
    val platform: VideoPlatform,
    val duration: String,
    val views: String,
    val publishedAgo: String,
    val category: String,
    @DrawableRes val thumbnailResId: Int? = null,
    val url: String,
)
