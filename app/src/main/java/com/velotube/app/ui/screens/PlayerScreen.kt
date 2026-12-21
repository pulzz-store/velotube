package com.velotube.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.velotube.app.data.models.StreamDetail
import com.velotube.app.data.models.VideoItem
import com.velotube.app.data.models.formatViews
import com.velotube.app.player.PlayerManager
import com.velotube.app.ui.components.VideoCard
import com.velotube.app.ui.theme.BackgroundDark
import com.velotube.app.ui.theme.SponsorGreen
import com.velotube.app.ui.theme.SurfaceVariantDark
import com.velotube.app.ui.theme.TextPrimary
import com.velotube.app.ui.theme.TextSecondary

@Composable
fun PlayerScreen(
    stream: StreamDetail,
    playerManager: PlayerManager,
    isSubscribed: Boolean,
    lastSkippedCategory: String?,
    onMinimize: () -> Unit,
    onEnterPip: () -> Unit,
    onToggleSubscribe: () -> Unit,
    onRelatedClick: (VideoItem) -> Unit
) {
    var showQualityMenu by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(Color.Black)
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = playerManager.exoPlayer
                        useController = true
                    }
                },
                update = { view ->
                    view.player = playerManager.exoPlayer
                },
                modifier = Modifier.fillMaxSize()
            )
            IconButton(
                onClick = onMinimize,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Minimize",
                    tint = Color.White
                )
            }
        }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item {
                Column(modifier = Modifier.padding(12.dp)) {
                    if (lastSkippedCategory != null) {
                        Row(
                            modifier = Modifier
                                .padding(bottom = 8.dp)
                                .background(SponsorGreen.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.SkipNext,
                                contentDescription = null,
                                tint = SponsorGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Segmen '$lastSkippedCategory' dilewati (SponsorBlock)",
                                color = SponsorGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Text(
                        text = stream.title,
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 22.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${formatViews(stream.viewCount)} • Tanpa Iklan",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = stream.channelAvatarUrl,
                            contentDescription = stream.channelName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(SurfaceVariantDark)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stream.channelName,
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Button(
                            onClick = onToggleSubscribe,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSubscribed) SurfaceVariantDark else Color.White,
                                contentColor = if (isSubscribed) TextPrimary else Color.Black
                            ),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(if (isSubscribed) "Mengikuti" else "Ikuti", fontSize = 13.sp)
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            AssistChip(
                                onClick = onEnterPip,
                                label = { Text("PiP") },
                                leadingIcon = {
                                    Icon(Icons.Default.PictureInPictureAlt, contentDescription = null)
                                }
                            )
                        }
                        if (stream.bestAudioUrl != null) {
                            item {
                                AssistChip(
                                    onClick = { playerManager.switchQuality(stream.bestAudioUrl) },
                                    label = { Text("Audio Latar") },
                                    leadingIcon = {
                                        Icon(Icons.Default.Headphones, contentDescription = null)
                                    }
                                )
                            }
                        }
                        if (stream.qualityOptions.isNotEmpty()) {
                            item {
                                Box {
                                    AssistChip(
                                        onClick = { showQualityMenu = true },
                                        label = { Text("Kualitas") }
                                    )
                                    DropdownMenu(
                                        expanded = showQualityMenu,
                                        onDismissRequest = { showQualityMenu = false }
                                    ) {
                                        stream.qualityOptions.forEach { option ->
                                            DropdownMenuItem(
                                                text = { Text(option.label) },
                                                onClick = {
                                                    playerManager.switchQuality(option.url)
                                                    showQualityMenu = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Video Terkait",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            items(stream.relatedVideos, key = { it.url }) { related ->
                VideoCard(video = related, onClick = { onRelatedClick(related) })
            }
        }
    }
}
