package com.ibrahim.applemusicclone.ui.screens.albumdetail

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.ibrahim.applemusicclone.data.player.PreviewPlayerManager
import com.ibrahim.applemusicclone.domain.model.NowPlayingTrack
import com.ibrahim.applemusicclone.ui.theme.AppleMusicPink
import com.ibrahim.applemusicclone.ui.theme.BackgroundGray
import com.ibrahim.applemusicclone.ui.theme.DividerGray
import com.ibrahim.applemusicclone.ui.theme.TextSecondary

@Composable
fun AlbumDetailScreen(
    //route ile gelen albumId’yi alıyor
    //LaunchedEffect(albumId) ile ilk açılışta viewModel.loadAlbum(albumId) çalıştırıyor
    //loading / error / success durumlarına göre farklı UI gösteriyor
    albumId: String,
    onBackClick: () -> Unit = {},
    viewModel: AlbumDetailViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(albumId) {
        viewModel.loadAlbum(albumId)
    }

    when {
        uiState.isLoading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BackgroundGray),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = AppleMusicPink)
            }
        }

        uiState.errorMessage != null -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BackgroundGray)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = uiState.errorMessage ?: "Unknown error",
                    color = Color.Red,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        uiState.album != null -> {  //başarılı durumda album gösteriliyor
            val album = uiState.album!!
            val context = LocalContext.current
            val queueTracks = album.tracks.map { track ->
                NowPlayingTrack(
                    //albüm içindeki tüm track listesi, playback sistemi için ortak modele dönüştürülüyor.
                    id = track.id,
                    title = track.name,
                    artist = album.artistName,
                    artworkUrl = album.artworkUrl,
                    previewUrl = track.previewUrl
                )
                //Play/Shuffle/track item click/aynı queue üzerinden çalışabiliyor.
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BackgroundGray)
                    .statusBarsPadding()
                    .verticalScroll(rememberScrollState())
            ) {
                // Top bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.align(Alignment.CenterStart),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChevronLeft,
                            contentDescription = "Back",
                            tint = AppleMusicPink
                        )
                        TextButton(onClick = onBackClick) { //geri dönüş butonu
                            Text(
                                text = "Back",
                                color = AppleMusicPink
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Outlined.MoreHoriz,
                        contentDescription = "More",  //aktif değil
                        tint = AppleMusicPink,
                        modifier = Modifier.align(Alignment.CenterEnd).padding(end = 12.dp)
                    )
                }

                // Artwork
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 48.dp)
                ) {
                    if (!album.artworkUrl.isNullOrBlank()) { //Varsa gerçek kapak gösteriliyor, yoksa gradient placeholder.
                        AsyncImage(
                            model = album.artworkUrl,
                            contentDescription = album.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(
                                    elevation = 24.dp,
                                    shape = RoundedCornerShape(16.dp),
                                    ambientColor = Color.Black.copy(alpha = 0.3f),
                                    spotColor = Color.Black.copy(alpha = 0.4f)
                                )
                                .clip(RoundedCornerShape(16.dp))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp)
                                .shadow(
                                    elevation = 24.dp,
                                    shape = RoundedCornerShape(16.dp)
                                )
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

                // Album info
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = album.name,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = album.artistName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        color = AppleMusicPink
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = album.releaseYear ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Play / Shuffle buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Play button
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                Color.White,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                if (queueTracks.isNotEmpty()) {
                                    PreviewPlayerManager.playQueue(  // play butonuna basılınca PreviewPlayerManager ile çalıyor.
                                        context = context,
                                        tracks = queueTracks,
                                        startIndex = 0
                                    )
                                }
                            }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PlayArrow,
                                contentDescription = "Play",
                                tint = AppleMusicPink,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Play",
                                color = AppleMusicPink,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }

                    // Shuffle button
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                Color.White,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                if (queueTracks.isNotEmpty()) {
                                    val shuffledTracks = queueTracks.shuffled() //karıştırılmış queue oluşturuluyor ve baştan çalınıyor.
                                    PreviewPlayerManager.playQueue(
                                        context = context,
                                        tracks = shuffledTracks,
                                        startIndex = 0
                                    )
                                }
                            }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Shuffle,
                                contentDescription = "Shuffle",
                                tint = AppleMusicPink,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Shuffle",
                                color = AppleMusicPink,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Track list
                Column( //Albüm içindeki her şarkı listeleniyor.
                    //Kullanıcı bir track’e basarsa:
                    //o şarkının index’i bulunuyor
                    //queue aynı kalıyor
                    //playback o index’ten başlıyor
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    album.tracks.forEachIndexed { index, song ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val selectedIndex =
                                        album.tracks.indexOfFirst { it.id == song.id }
                                    PreviewPlayerManager.playQueue(
                                        context = context,
                                        tracks = queueTracks,
                                        startIndex = if (selectedIndex >= 0) selectedIndex else 0
                                    )
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = (song.trackNumber ?: index + 1).toString(),
                                color = TextSecondary,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.width(28.dp)
                            )

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = song.name,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = album.artistName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1
                                )
                            }

                            Icon(
                                imageVector = Icons.Outlined.CloudDownload,
                                contentDescription = "Download",
                                tint = AppleMusicPink,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        HorizontalDivider(
                            color = DividerGray,
                            thickness = 0.5.dp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}