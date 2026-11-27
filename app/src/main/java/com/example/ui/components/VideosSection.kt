package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.VideoItem
import com.example.model.VideoPlatform
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TikTokCyan
import com.example.ui.theme.TikTokPink
import com.example.ui.theme.YouTubeRed

@Composable
fun VideosSection(
    videos: List<VideoItem>,
    selectedFilter: VideoPlatform,
    onSelectFilter: (VideoPlatform) -> Unit,
    onVideoClick: (VideoItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        HubSectionHeader(
            eyebrow = "Latest Videos Showcase",
            title = "Featured Drops & Clips",
            subtitle = "Long-form PC builds & tech reviews on YouTube plus rapid-fire tips on TikTok.",
            accentColor = TikTokPink,
            badgeText = "${videos.size} VIDEOS",
        )

        // Filter Chips
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            VideoPlatform.entries.forEach { platform ->
                val selected = platform == selectedFilter
                val accent = when (platform) {
                    VideoPlatform.YOUTUBE -> YouTubeRed
                    VideoPlatform.TIKTOK -> TikTokCyan
                    VideoPlatform.ALL -> ElectricCyan
                }
                FilterChip(
                    selected = selected,
                    onClick = { onSelectFilter(platform) },
                    label = {
                        Text(
                            text = platform.label,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = ObsidianSurface,
                        labelColor = TextSecondary,
                        selectedContainerColor = accent.copy(alpha = 0.2f),
                        selectedLabelColor = accent,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = ObsidianOutline,
                        selectedBorderColor = accent,
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("video_filter_${platform.name.lowercase()}"),
                )
            }
        }

        // Responsive Grid (1 column on narrow screens, 2 columns on wider phones/tablets)
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val columns = if (maxWidth >= 520.dp) 2 else 1
            val rows = videos.chunked(columns)

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                rows.forEach { rowVideos ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        rowVideos.forEach { video ->
                            VideoShowcaseCard(
                                video = video,
                                onClick = { onVideoClick(video) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (rowVideos.size < columns) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VideoShowcaseCard(
    video: VideoItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isYouTube = video.platform == VideoPlatform.YOUTUBE
    val platformAccent = if (isYouTube) YouTubeRed else TikTokPink

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, ObsidianOutline),
        modifier = modifier
            .fillMaxWidth()
            .testTag("video_card_${video.id}"),
    ) {
        Column {
            // Thumbnail Box (16:9)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(ObsidianSurfaceHigh)
            ) {
                if (video.thumbnailResId != null) {
                    Image(
                        painter = painterResource(id = video.thumbnailResId),
                        contentDescription = video.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    // Stylized Cyber Waveform Artwork for TikTok Clips
                    TikTokClipArtwork(
                        accentPrimary = TikTokCyan,
                        accentSecondary = TikTokPink,
                        categoryLabel = video.category,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                // Bottom contrast gradient
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.15f),
                                    Color.Transparent,
                                    ObsidianBg.copy(alpha = 0.78f),
                                )
                            )
                        )
                )

                // Top-left Platform Badge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(platformAccent.copy(alpha = 0.92f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = if (isYouTube) Icons.Filled.PlayArrow else Icons.Filled.MusicNote,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = video.platform.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                // Top-right Category Pill
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(ObsidianBg.copy(alpha = 0.8f))
                        .border(1.dp, ObsidianOutline, RoundedCornerShape(50))
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = video.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                    )
                }

                // Center Play Circle
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(ObsidianBg.copy(alpha = 0.78f))
                        .border(1.5.dp, Color.White.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Play ${video.title}",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp),
                    )
                }

                // Bottom-right Duration Pill
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(ObsidianBg.copy(alpha = 0.88f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = video.duration,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = TextPrimary,
                    )
                }
            }

            // Video Metadata
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Visibility,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "${video.views} • ${video.publishedAgo}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                        )
                    }

                    Text(
                        text = "Watch →",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricCyan,
                    )
                }
            }
        }
    }
}

@Composable
private fun TikTokClipArtwork(
    accentPrimary: Color,
    accentSecondary: Color,
    categoryLabel: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                listOf(
                    Color(0xFF0D1428),
                    Color(0xFF1A1033),
                    Color(0xFF102534),
                )
            )
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accentPrimary.copy(alpha = 0.3f), Color.Transparent),
                    center = Offset(w * 0.25f, h * 0.3f),
                    radius = w * 0.45f,
                ),
                center = Offset(w * 0.25f, h * 0.3f),
                radius = w * 0.45f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accentSecondary.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(w * 0.8f, h * 0.75f),
                    radius = w * 0.4f,
                ),
                center = Offset(w * 0.8f, h * 0.75f),
                radius = w * 0.4f,
            )

            val barCount = 18
            val spacing = w / (barCount + 2)
            for (i in 1..barCount) {
                val x = i * spacing
                val barHeight = ((i * 37 % 7) + 2) * (h * 0.06f)
                drawLine(
                    color = if (i % 2 == 0) accentPrimary.copy(alpha = 0.28f) else NeonViolet.copy(alpha = 0.28f),
                    start = Offset(x, h * 0.5f - barHeight / 2f),
                    end = Offset(x, h * 0.5f + barHeight / 2f),
                    strokeWidth = 4.dp.toPx(),
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        ) {
            Text(
                text = "#${categoryLabel.replace(" ", "")}",
                style = MaterialTheme.typography.labelSmall,
                color = accentPrimary,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoPreviewBottomSheet(
    video: VideoItem,
    onDismiss: () -> Unit,
    onFeedbackMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isYouTube = video.platform == VideoPlatform.YOUTUBE
    val accent = if (isYouTube) YouTubeRed else TikTokPink

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(accent.copy(alpha = 0.2f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = video.platform.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                    )
                }
                Text(
                    text = "${video.duration} • ${video.views} • ${video.publishedAgo}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                )
            }

            Text(
                text = video.title,
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
            )

            Text(
                text = "Tap below to watch this featured ${video.platform.label} drop directly on the platform.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    openExternalUrl(context, video.url, onFeedbackMessage)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = Color.White,
                ),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("watch_video_external_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Watch on ${video.platform.label}",
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            OutlinedButton(
                onClick = onDismiss,
                border = BorderStroke(1.dp, ObsidianOutline),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize(),
            ) {
                Text(
                    text = "Close",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary,
                )
            }
        }
    }
}
