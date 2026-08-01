package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.VideoEntity
import com.example.ui.theme.KidsPink
import com.example.ui.theme.KidsYellow
import com.example.ui.theme.YouTubeRed
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun VideoPlayerDialog(
    video: VideoEntity,
    relatedVideos: List<VideoEntity> = emptyList(),
    isKidMode: Boolean = false,
    onDismiss: () -> Unit,
    onVideoSelected: (VideoEntity) -> Unit = {}
) {
    var isPlaying by remember { mutableStateOf(true) }
    var currentPositionSeconds by remember { mutableStateOf(12f) }
    val totalDurationSeconds = 180f
    var isMuted by remember { mutableStateOf(false) }
    var kidStarReactionCount by remember { mutableStateOf(142) }
    var kidHeartReactionCount by remember { mutableStateOf(98) }
    var isStarred by remember { mutableStateOf(false) }

    // Simulated playback progress incrementer
    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            delay(1000L)
            if (currentPositionSeconds < totalDurationSeconds) {
                currentPositionSeconds += 1f
            } else {
                currentPositionSeconds = 0f
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = if (isKidMode) Color(0xFF121212) else Color.Black
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
            ) {
                // Top Action Header bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Player",
                            tint = Color.White
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isKidMode) KidsPink else YouTubeRed,
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text(
                                text = if (isKidMode) "YouTube Kids Player" else "YouTube Player",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Video Display Screen Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    // Video Thumbnail/Canvas Background
                    AsyncImage(
                        model = video.thumbnailUrl,
                        contentDescription = video.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    // Overlay darkening for player controls
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.35f))
                    )

                    // Animated Visualizer for video playback
                    if (isPlaying) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val time = currentPositionSeconds * 2
                            val barWidth = 8.dp.toPx()
                            val spacing = 12.dp.toPx()
                            val count = (size.width / (barWidth + spacing)).toInt()
                            
                            for (i in 0 until count) {
                                val h = (kotlin.math.sin(time + i) * 0.4 + 0.6) * (size.height * 0.25)
                                val x = i * (barWidth + spacing) + spacing
                                drawRect(
                                    color = if (isKidMode) Color(0xFFFF4081).copy(alpha = 0.4f) else Color.Red.copy(alpha = 0.4f),
                                    topLeft = Offset(x, size.height - h.toFloat()),
                                    size = androidx.compose.ui.geometry.Size(barWidth, h.toFloat())
                                )
                            }
                        }
                    }

                    // Play / Pause central button overlay
                    IconButton(
                        onClick = { isPlaying = !isPlaying },
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.6f))
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    // Bottom Player Controls Bar (Progress slider & Duration)
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.7f))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Slider(
                            value = currentPositionSeconds,
                            onValueChange = { currentPositionSeconds = it },
                            valueRange = 0f..totalDurationSeconds,
                            colors = SliderDefaults.colors(
                                thumbColor = if (isKidMode) KidsPink else YouTubeRed,
                                activeTrackColor = if (isKidMode) KidsPink else YouTubeRed,
                                inactiveTrackColor = Color.Gray
                            ),
                            modifier = Modifier.height(24.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = formatTime(currentPositionSeconds.toInt()) + " / " + video.duration,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )

                            Row {
                                IconButton(
                                    onClick = { isMuted = !isMuted },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                                        contentDescription = "Mute",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Video Meta & Description Section
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(if (isKidMode) Color(0xFF1E1E1E) else Color(0xFF0F0F0F))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = video.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = video.viewsCount,
                                    fontSize = 12.sp,
                                    color = Color.LightGray
                                )
                                Text(text = "•", color = Color.Gray)
                                Text(
                                    text = video.uploadedTimeAgo,
                                    fontSize = 12.sp,
                                    color = Color.LightGray
                                )
                                if (video.keywordTag.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isKidMode) Color(0xFF333333) else Color(0xFF272727)
                                    ) {
                                        Text(
                                            text = "#" + video.keywordTag,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            fontSize = 11.sp,
                                            color = if (isKidMode) KidsYellow else YouTubeRed,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            // Channel Profile Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(if (isKidMode) KidsPink else YouTubeRed),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = video.channelName.take(1).uppercase(),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = video.channelName,
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = "Verified Channel",
                                            color = Color.Gray,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                // Interactive Kid Reactions (Stars, Hearts)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            isStarred = !isStarred
                                            if (isStarred) kidStarReactionCount++ else kidStarReactionCount--
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isStarred) KidsYellow else Color(0xFF333333)
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(20.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = "Star",
                                            tint = if (isStarred) Color.Black else Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "$kidStarReactionCount",
                                            color = if (isStarred) Color.Black else Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            // Description Box
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF242424)
                            ) {
                                Text(
                                    text = video.description,
                                    modifier = Modifier.padding(12.dp),
                                    color = Color.LightGray,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }

                    // Next Recommended Safe Videos Section
                    item {
                        Text(
                            text = "Next Safe Videos for Kids",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    items(relatedVideos.filter { it.id != video.id }) { related ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onVideoSelected(related) }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(120.dp)
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.DarkGray)
                            ) {
                                AsyncImage(
                                    model = related.thumbnailUrl,
                                    contentDescription = related.title,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(4.dp),
                                    color = Color.Black.copy(alpha = 0.8f),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = related.duration,
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = related.title,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = related.channelName,
                                    color = Color.Gray,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatTime(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return String.format("%02d:%02d", m, s)
}
