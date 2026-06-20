package com.ibrahim.applemusicclone.ui.screens.listennow
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ibrahim.applemusicclone.data.player.PreviewPlayerManager
import com.ibrahim.applemusicclone.domain.model.Album
import com.ibrahim.applemusicclone.domain.model.NowPlayingTrack
import com.ibrahim.applemusicclone.ui.components.music.BrowseSongItem
import com.ibrahim.applemusicclone.ui.components.music.FeaturedAlbumCard
import com.ibrahim.applemusicclone.ui.components.music.SectionHeader
import com.ibrahim.applemusicclone.ui.theme.AppleMusicPink
import com.ibrahim.applemusicclone.ui.theme.BackgroundGray

@Composable
fun ListenNowScreen(
    onAlbumClick: (Album) -> Unit = {},
    viewModel: ListenNowViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState() //ekran ViewModel’den tek bir ui state alıyor.
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundGray)
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Listen Now",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(
                            AppleMusicPink.copy(alpha = 0.12f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccountCircle,
                        contentDescription = "Profile",
                        tint = AppleMusicPink,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        when {
            uiState.isLoading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = AppleMusicPink)
                        //Loading ise ortada CircularProgressIndicator gösteriliyor.
                    }
                }
            }

            uiState.errorMessage != null -> {
                item {
                    Text(
                        text = uiState.errorMessage ?: "Unknown error",
                        color = Color.Red,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }
            //Hata varsa kırmızı yazı gösteriliyor.

            else -> {
                //Hata ve loading yoksa bölümler çiziliyor.



                // Top Albums
                item {
                    Column {
                        SectionHeader(
                            title = "Top Albums",
                            subtitle = "From Apple Music Charts",
                            actionText = "See All"
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        LazyRow(
                            state = rememberLazyListState(),
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(uiState.topAlbums.take(6)) { album ->
                                //gelen top albums listesinin ilk 6 elemanı kart olarak gösteriliyor.
                                FeaturedAlbumCard(
                                    title = album.name,
                                    artist = album.artistName,
                                    year = album.releaseYear.orEmpty(),
                                    artworkUrl = album.artworkUrl,
                                    onClick = { onAlbumClick(album) }
                                    //Burada ekran kendi içinde navigation yapmıyor.
                                    //Sadece albümü dışarı iletiyor.
                                    //Sonra AppNavigation bu callback’i alıp album detail route’una geçiyor.
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }






                // Top Songs
                item {
                    Column {
                        SectionHeader(
                            title = "Top Songs",
                            subtitle = "Play previews instantly",
                            actionText = "See All"
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp)
                        ) {
                            uiState.topSongs.take(4).forEach { song ->
                                BrowseSongItem(
                                    song = song,
                                    onClick = {
                                        PreviewPlayerManager.playPreview(
                                            context = context,
                                            track = NowPlayingTrack(
                                                id = song.id,
                                                title = song.name,
                                                artist = song.artistName,
                                                artworkUrl = song.artworkUrl,
                                                previewUrl = song.previewUrl
                                            )
                                            //SongChartItem → NowPlayingTrack dönüşüyor
                                            //PreviewPlayerManager’a gönderiliyor
                                            //preview çalmaya başlıyor
                                            //mini player state doluyor
                                            //mini player ekranda görünmeye başlıyor
                                        )
                                    }
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }






                // More For You
                item {
                    Column {
                        SectionHeader(
                            title = "More For You",
                            subtitle = "Albums you may like",
                            actionText = "See All"
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        LazyRow(
                            state = rememberLazyListState(),
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(uiState.topAlbums.drop(2).take(6)) { album ->
                                //farklı veri çağırmak yerine aynı data farklı konumda tekrar kullanıldı
                                FeaturedAlbumCard(
                                    title = album.name,
                                    artist = album.artistName,
                                    year = album.releaseYear.orEmpty(),
                                    artworkUrl = album.artworkUrl,
                                    onClick = { onAlbumClick(album) }
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }






                // Trending Now
                item {
                    Column {
                        SectionHeader(
                            title = "Trending Now",
                            subtitle = "Popular songs right now",
                            actionText = "See All"
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp)
                        ) {
                            uiState.topSongs.drop(2).take(4).forEach { song ->
                                BrowseSongItem(
                                    song = song,
                                    onClick = {
                                        PreviewPlayerManager.playPreview(
                                            context = context,
                                            track = NowPlayingTrack(
                                                id = song.id,
                                                title = song.name,
                                                artist = song.artistName,
                                                artworkUrl = song.artworkUrl,
                                                previewUrl = song.previewUrl
                                            )
                                        )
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