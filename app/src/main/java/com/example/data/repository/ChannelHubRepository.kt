package com.example.data.repository

import android.net.Uri
import com.example.R
import com.example.data.local.SupporterDao
import com.example.data.local.SupporterMessageEntity
import com.example.data.preferences.ChannelPreferencesRepository
import com.example.model.ChannelProfile
import com.example.model.SocialChannel
import com.example.model.SocialPlatform
import com.example.model.SupportTier
import com.example.model.VideoItem
import com.example.model.VideoPlatform
import kotlinx.coroutines.flow.Flow

class ChannelHubRepository(
    private val supporterDao: SupporterDao,
    private val preferencesRepository: ChannelPreferencesRepository,
) {
    val channelProfile: Flow<ChannelProfile> = preferencesRepository.channelProfileFlow

    val supporterMessages: Flow<List<SupporterMessageEntity>> = supporterDao.getAllMessages()

    suspend fun addSupporterMessage(
        name: String,
        message: String,
        amountEgp: Int,
        paymentMethod: String,
    ) {
        supporterDao.insertMessage(
            SupporterMessageEntity(
                supporterName = name.trim(),
                message = message.trim(),
                amountEgp = amountEgp,
                paymentMethod = paymentMethod,
            )
        )
    }

    suspend fun deleteSupporterMessage(id: Int) {
        supporterDao.deleteMessageById(id)
    }

    suspend fun saveCustomAvatar(uri: Uri): Boolean {
        return preferencesRepository.saveCustomAvatarFromUri(uri)
    }

    suspend fun resetAvatar() {
        preferencesRepository.resetAvatarToDefault()
    }

    suspend fun updateChannelDetails(
        channelName: String,
        tagline: String,
    ) {
        preferencesRepository.updateChannelDetails(
            channelName = channelName,
            tagline = tagline,
        )
    }

    fun getSupportTiers(): List<SupportTier> = listOf(
        SupportTier(
            amountEgp = 5,
            title = "Quick GG",
            perk = "Fuel the stream with a quick boost",
        ),
        SupportTier(
            amountEgp = 15,
            title = "RGB Boost",
            perk = "Powers a GPU benchmark test",
        ),
        SupportTier(
            amountEgp = 50,
            title = "Pro Rig Tier",
            perk = "Name shoutout in our next video",
            badge = "POPULAR",
        ),
        SupportTier(
            amountEgp = 100,
            title = "Legend Sponsor",
            perk = "VIP Discord badge & build Q&A priority",
            badge = "VIP",
        ),
    )

    fun getSocialChannels(): List<SocialChannel> = listOf(
        SocialChannel(
            platform = SocialPlatform.YOUTUBE,
            name = "YouTube",
            handle = "@NexusGGTech",
            ctaLabel = "Subscribe",
            statsLabel = "142K Subscribers",
            description = "Custom liquid-cooled PC builds, GPU deep-dives & 4K desk setup tours every week.",
            url = "https://www.youtube.com/@NexusGGTech",
        ),
        SocialChannel(
            platform = SocialPlatform.TIKTOK,
            name = "TikTok",
            handle = "@nexusgg.clips",
            ctaLabel = "Follow",
            statsLabel = "380K Followers",
            description = "Daily 60-second FPS optimization hacks, BIOS tricks & satisfying RGB build clips.",
            url = "https://www.tiktok.com/@nexusgg.clips",
        ),
        SocialChannel(
            platform = SocialPlatform.DISCORD,
            name = "Discord",
            handle = "discord.gg/nexusgg",
            ctaLabel = "Join Server",
            statsLabel = "18.5K Members",
            description = "24/7 hardware advice, custom PC part lists, squad finder & supporter giveaways.",
            url = "https://discord.com",
        ),
        SocialChannel(
            platform = SocialPlatform.INSTAGRAM,
            name = "Instagram",
            handle = "@nexusgg.studio",
            ctaLabel = "Follow",
            statsLabel = "64K Followers",
            description = "Behind-the-scenes studio photos, gear unboxings & weekly setup polls.",
            url = "https://www.instagram.com",
        ),
    )

    fun getFeaturedVideos(): List<VideoItem> = listOf(
        VideoItem(
            id = "yt_1",
            title = "Building a Stealth Dual-Loop 4K Gaming Beast (Full Benchmarks)",
            platform = VideoPlatform.YOUTUBE,
            duration = "18:42",
            views = "214K views",
            publishedAgo = "2 days ago",
            category = "PC Build",
            thumbnailResId = R.drawable.img_video_pc_build,
            url = "https://www.youtube.com",
        ),
        VideoItem(
            id = "yt_2",
            title = "2026 Ultimate Minimalist Cyber Desk Setup Tour & Cable Guide",
            platform = VideoPlatform.YOUTUBE,
            duration = "14:15",
            views = "168K views",
            publishedAgo = "1 week ago",
            category = "Setup Tour",
            thumbnailResId = R.drawable.img_video_desk_tour,
            url = "https://www.youtube.com",
        ),
        VideoItem(
            id = "tt_1",
            title = "3 Windows 11 Tweaks That Boosted My Frame Time by 22%",
            platform = VideoPlatform.TIKTOK,
            duration = "00:54",
            views = "590K views",
            publishedAgo = "3 days ago",
            category = "FPS Tips",
            thumbnailResId = null,
            url = "https://www.tiktok.com",
        ),
        VideoItem(
            id = "tt_2",
            title = "Budget Mechanical Keyboard Mod Under 400 EGP — Sound Test!",
            platform = VideoPlatform.TIKTOK,
            duration = "00:48",
            views = "412K views",
            publishedAgo = "5 days ago",
            category = "Tech Mod",
            thumbnailResId = null,
            url = "https://www.tiktok.com",
        ),
        VideoItem(
            id = "yt_3",
            title = "OLED vs Mini-LED 240Hz Monitors: Honest Gaming Verdict",
            platform = VideoPlatform.YOUTUBE,
            duration = "12:08",
            views = "95K views",
            publishedAgo = "2 weeks ago",
            category = "Review",
            thumbnailResId = R.drawable.img_hero_banner,
            url = "https://www.youtube.com",
        ),
        VideoItem(
            id = "tt_3",
            title = "POV: Late Night Thermal Paste Repaste & Airflow Check",
            platform = VideoPlatform.TIKTOK,
            duration = "00:39",
            views = "284K views",
            publishedAgo = "1 week ago",
            category = "Shorts",
            thumbnailResId = null,
            url = "https://www.tiktok.com",
        ),
    )
}
