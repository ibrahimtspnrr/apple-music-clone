package com.ibrahim.applemusicclone.ui.screens.player

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Airplay
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.QueueMusic
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.RepeatOne
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.VolumeDown
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.ibrahim.applemusicclone.data.player.PreviewPlayerManager
import com.ibrahim.applemusicclone.data.player.RepeatMode
import com.ibrahim.applemusicclone.data.util.extractDominantColor

@Composable
fun PlayerScreen(
    onCollapseClick: () -> Unit = {},
    onQueueClick: () -> Unit = {}
) {
    //bu ekran kendi ViewModel’ine ihtiyaç duymadan player manager’daki ortak state ile çalışıyor.
    val context = LocalContext.current

    val currentTrack by PreviewPlayerManager.currentTrack.collectAsState()
    val isPlaying by PreviewPlayerManager.isPlaying.collectAsState()
    val currentPositionMs by PreviewPlayerManager.currentPositionMs.collectAsState()
    val durationMs by PreviewPlayerManager.durationMs.collectAsState()
    val volume by PreviewPlayerManager.volume.collectAsState()
    val isShuffleOn by PreviewPlayerManager.isShuffleOn.collectAsState()
    val repeatMode by PreviewPlayerManager.repeatMode.collectAsState()

    val defaultColor = Color(0xFF4A3F5C)
    var dominantColor by remember { mutableStateOf(defaultColor) }

    LaunchedEffect(currentTrack?.artworkUrl) {  //çalan şarkının artwork’ünden baskın renk alınıyor.
        dominantColor = extractDominantColor(
            context = context,
            imageUrl = currentTrack?.artworkUrl,
            defaultColor = defaultColor
        )
    }

    val animatedColorTop by animateColorAsState(  // üst gradient rengi dominantColor a göre animasyonlu değişiyor.
        targetValue = dominantColor,
        animationSpec = tween(durationMillis = 800),
        label = "backgroundTop"
    )

    val animatedColorBottom by animateColorAsState( //alt gradient rengi dominantColor a göre animasyonlu değişiyor.
        targetValue = dominantColor.copy(alpha = 0.75f),
        animationSpec = tween(durationMillis = 800),
        label = "backgroundBottom"
    )

    val progressValue = if (durationMs > 0) {
        currentPositionMs.toFloat() / durationMs.toFloat()
    } else 0f

    val title = currentTrack?.title ?: "No Track Selected"
    val artist = currentTrack?.artist ?: "—"
    val artworkUrl = currentTrack?.artworkUrl

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(animatedColorTop, animatedColorBottom)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 28.dp)
    ) {
        // Top bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(width = 36.dp, height = 4.dp)
                    .background(Color.White.copy(alpha = 0.4f), RoundedCornerShape(50))
            )
            Icon(
                imageVector = Icons.Outlined.KeyboardArrowDown,
                contentDescription = "Collapse",
                tint = Color.White.copy(alpha = 0.8f),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(28.dp)
                    .clickable { onCollapseClick() }  //ile player kapanıyor.
            )
            Icon(
                imageVector = Icons.Outlined.MoreHoriz,
                contentDescription = "More",             //akif değil
                tint = Color.White.copy(alpha = 0.8f),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(28.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Artwork
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            if (!artworkUrl.isNullOrBlank()) {
                AsyncImage(
                    model = artworkUrl,
                    contentDescription = title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 32.dp,
                            shape = RoundedCornerShape(16.dp),
                            ambientColor = Color.Black.copy(alpha = 0.5f),
                            spotColor = Color.Black.copy(alpha = 0.6f)
                        )
                        .clip(RoundedCornerShape(16.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .shadow(elevation = 32.dp, shape = RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF3F1D4F),
                                    Color(0xFF8A3E54),
                                    Color(0xFFD27A3A)
                                )
                            )
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Title + favorite
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = artist,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Outlined.FavoriteBorder,
                contentDescription = "Favorite",   //aktif değil
                tint = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.size(26.dp)
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        // Progress slider
        Column(modifier = Modifier.fillMaxWidth()) {
            Slider(
                value = progressValue.coerceIn(0f, 1f),
                onValueChange = { newValue ->
                    if (durationMs > 0) {
                        PreviewPlayerManager.seekTo((durationMs * newValue).toLong())
                    }
                },
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = Color.White,
                    inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatTime(currentPositionMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.6f)
                )
                Text(
                    text = if (durationMs > 0) {
                        "-${formatTime((durationMs - currentPositionMs).coerceAtLeast(0L))}"
                    } else "-0:00",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }
        }


        Spacer(modifier = Modifier.weight(0.2f))

        // Playback controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.FastRewind,
                contentDescription = "Previous",
                tint = Color.White,
                modifier = Modifier
                    .size(40.dp)
                    .clickable { PreviewPlayerManager.playPrevious() }  //önceki şarkıya geçme işlemi burada yapılıyor
            )
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .background(Color.White.copy(alpha = 0.15f), CircleShape)
                    .clickable { PreviewPlayerManager.togglePlayPause() }, //play/pause işlemi burada yapılıyor
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = "Play Pause",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }
            Icon(
                imageVector = Icons.Filled.FastForward,
                contentDescription = "Next",
                tint = Color.White,
                modifier = Modifier
                    .size(40.dp)
                    .clickable { PreviewPlayerManager.playNext() } //sonraki şarkıya geçme işlemi burada yapılıyor
            )
        }

        Spacer(modifier = Modifier.weight(1.8f))

        // Volume slider
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.VolumeDown,
                contentDescription = "Volume Down",
                tint = Color.White.copy(alpha = 0.6f),
                modifier = Modifier.size(16.dp)
            )
            Slider(
                value = volume,
                onValueChange = { PreviewPlayerManager.setVolume(it) }, //ses seviyesi değiştiriyor
                modifier = Modifier.weight(1f),
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = Color.White,
                    inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                )
            )
            Icon(
                imageVector = Icons.Outlined.VolumeUp,
                contentDescription = "Volume Up",
                tint = Color.White.copy(alpha = 0.6f),
                modifier = Modifier.size(16.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Bottom controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Shuffle,
                contentDescription = "Shuffle",
                tint = if (isShuffleOn) Color.White else Color.White.copy(alpha = 0.4f),
                modifier = Modifier
                    .size(24.dp)
                    .clickable { PreviewPlayerManager.toggleShuffle() }//shuffle işlemi burada yapılıyor
            )
            Icon(
                imageVector = Icons.Outlined.Airplay,
                contentDescription = "AirPlay",
                tint = Color.White.copy(alpha = 0.6f),
                modifier = Modifier.size(24.dp)
            )
            Icon(
                imageVector = when (repeatMode) {
                    RepeatMode.ONE -> Icons.Outlined.RepeatOne
                    else -> Icons.Outlined.Repeat
                },
                contentDescription = "Repeat",
                tint = when (repeatMode) {
                    RepeatMode.NONE -> Color.White.copy(alpha = 0.4f)
                    else -> Color.White
                },
                modifier = Modifier
                    .size(24.dp)
                    .clickable { PreviewPlayerManager.toggleRepeat() }//repeat işlemi burada yapılıyor
            )
            Icon(
                imageVector = Icons.Outlined.QueueMusic,
                contentDescription = "Queue",
                tint = Color.White.copy(alpha = 0.6f),
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onQueueClick() } //queue ekranına geçiş işlemi burada yapılıyor
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

private fun formatTime(ms: Long): String {
    val totalSeconds = (ms / 1000).toInt()
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}