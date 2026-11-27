package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.ChannelProfile
import com.example.model.SocialChannel
import com.example.model.SocialPlatform
import com.example.ui.theme.DiscordBlurple
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.InstaPayMint
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TikTokPink
import com.example.ui.theme.YouTubeRed
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HeroSection(
    profile: ChannelProfile,
    socialChannels: List<SocialChannel>,
    onPickAvatarClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onJumpToAllSocials: () -> Unit,
    onFeedbackMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ObsidianBg)
    ) {
        // Sleek Gaming Banner + Overlapping Editable Circular Avatar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(232.dp)
        ) {
            // Banner Background Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_banner),
                    contentDescription = stringResource(R.string.hero_banner_desc),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )

                // Subtle Cyber Grid & Gradient Overlay for Contrast
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val step = 36.dp.toPx()
                    val gridColor = ElectricCyan.copy(alpha = 0.06f)
                    var x = 0f
                    while (x < size.width) {
                        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                        x += step
                    }
                    var y = 0f
                    while (y < size.height) {
                        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                        y += step
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianBg.copy(alpha = 0.55f),
                                    Color.Transparent,
                                    ObsidianBg.copy(alpha = 0.92f),
                                    ObsidianBg,
                                )
                            )
                        )
                )

                // Top Bar Controls inside safe status bar area
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ObsidianSurface.copy(alpha = 0.85f),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            InstaPayMint.copy(alpha = 0.5f)
                        ),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(InstaPayMint)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "CREATOR HUB",
                                style = MaterialTheme.typography.labelSmall,
                                color = InstaPayMint,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    Surface(
                        onClick = onEditProfileClick,
                        shape = RoundedCornerShape(50),
                        color = ObsidianSurface.copy(alpha = 0.88f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianOutline),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("edit_channel_button"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = stringResource(R.string.customize_channel_desc),
                                tint = ElectricCyan,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Edit Hub",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary,
                            )
                        }
                    }
                }
            }

            // Overlapping Circular Editable Avatar
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 20.dp)
                    .size(108.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(ElectricCyan, NeonViolet, TikTokPink)
                            )
                        )
                        .padding(3.dp)
                        .clip(CircleShape)
                        .background(ObsidianSurface)
                        .clickable(onClick = onPickAvatarClick)
                        .testTag("channel_avatar_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    val customFile = profile.avatarPath?.let { File(it) }
                    if (customFile != null && customFile.exists()) {
                        AsyncImage(
                            model = customFile,
                            contentDescription = stringResource(R.string.channel_avatar_desc),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.img_channel_avatar),
                            contentDescription = stringResource(R.string.channel_avatar_desc),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }

                // Floating Photo Picker Badge
                Surface(
                    onClick = onPickAvatarClick,
                    shape = CircleShape,
                    color = ElectricCyan,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 2.dp, y = 2.dp)
                        .size(36.dp)
                        .border(2.dp, ObsidianBg, CircleShape)
                        .testTag("edit_avatar_badge"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.CameraAlt,
                            contentDescription = stringResource(R.string.edit_avatar_desc),
                            tint = ObsidianBg,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            // Hint pill next to Avatar for easy avatar replacement
            Surface(
                onClick = onPickAvatarClick,
                shape = RoundedCornerShape(50),
                color = ObsidianSurfaceHigh.copy(alpha = 0.92f),
                border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 8.dp)
                    .testTag("replace_avatar_pill"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CameraAlt,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Replace Logo",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricCyan,
                    )
                }
            }
        }

        // Channel Title, Tagline, Stats & Quick Subscribe/Follow Buttons
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = profile.channelName,
                    style = MaterialTheme.typography.displaySmall,
                    color = TextPrimary,
                )
                Icon(
                    imageVector = Icons.Filled.Verified,
                    contentDescription = "Verified Creator",
                    tint = ElectricCyan,
                    modifier = Modifier.size(22.dp),
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = profile.tagline,
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Quick Stats Strip
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatBadgePill(label = "142K YouTube", accentColor = YouTubeRed)
                StatBadgePill(label = "380K TikTok", accentColor = TikTokPink)
                StatBadgePill(label = "18.5K Discord", accentColor = DiscordBlurple)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Subscribe / Follow CTA Row
            val ytChannel = socialChannels.firstOrNull { it.platform == SocialPlatform.YOUTUBE }
            val ttChannel = socialChannels.firstOrNull { it.platform == SocialPlatform.TIKTOK }
            val dcChannel = socialChannels.firstOrNull { it.platform == SocialPlatform.DISCORD }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (ytChannel != null) {
                    Button(
                        onClick = {
                            openExternalUrl(context, ytChannel.url, onFeedbackMessage)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = YouTubeRed,
                            contentColor = Color.White,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("hero_youtube_subscribe_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Subscribe",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }

                if (ttChannel != null) {
                    OutlinedButton(
                        onClick = {
                            openExternalUrl(context, ttChannel.url, onFeedbackMessage)
                        },
                        border = androidx.compose.foundation.BorderStroke(
                            1.2.dp,
                            Brush.horizontalGradient(listOf(ElectricCyan, TikTokPink)),
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = ObsidianSurfaceHigh,
                            contentColor = TextPrimary,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("hero_tiktok_follow_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MusicNote,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "TikTok",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }

                if (dcChannel != null) {
                    OutlinedButton(
                        onClick = {
                            openExternalUrl(context, dcChannel.url, onFeedbackMessage)
                        },
                        border = androidx.compose.foundation.BorderStroke(
                            1.2.dp,
                            SolidColor(DiscordBlurple.copy(alpha = 0.75f)),
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = DiscordBlurple.copy(alpha = 0.16f),
                            contentColor = Color(0xFFDCE0FF),
                        ),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("hero_discord_join_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Forum,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Discord",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }

                OutlinedButton(
                    onClick = onJumpToAllSocials,
                    border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianOutline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = ObsidianSurface,
                        contentColor = TextSecondary,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("hero_all_socials_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "All Socials",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}
