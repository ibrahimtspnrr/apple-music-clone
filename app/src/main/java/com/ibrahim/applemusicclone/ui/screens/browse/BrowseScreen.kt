package com.ibrahim.applemusicclone.ui.screens.browse

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
fun BrowseScreen(
    viewModel: BrowseViewModel = viewModel(),
    onAlbumClick: (Album) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundGray)
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = "Browse",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold
                ),
                modifier = androidx.compose.ui.Modifier.padding(
                    horizontal = 20.dp,
                    vertical = 12.dp
                )
            )
        }

        when {
            uiState.isLoading -> {
                item {
                    CircularProgressIndicator(color = AppleMusicPink)
                }
            }

            uiState.errorMessage != null -> {
                item {
                    Text(
                        text = uiState.errorMessage ?: "Unknown error",
                        color = Color.Red,
                        modifier = androidx.compose.ui.Modifier.padding(horizontal = 20.dp)
                    )
                }
            }

            else -> {
                item {
                    Column {
                        SectionHeader(
                            title = "Top Songs",
                            subtitle = "From Apple Music Charts",
                            actionText = "See All"
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp)
                        ) {
                            uiState.topSongs.take(5).forEach { song ->//Burada ilk 5 şarkı gösteriliyor:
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

                item { Spacer(modifier = Modifier.height(8.dp)) }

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
                            items(uiState.topAlbums) { album ->
                                FeaturedAlbumCard( //ile yatay albüm listesi gösteriliyor.
                                    title = album.name,
                                    artist = album.artistName,
                                    year = album.releaseYear.orEmpty(),
                                    artworkUrl = album.artworkUrl,
                                    onClick = { onAlbumClick(album) }
                                    //onAlbumClick(album) ile navigation üst katmana bırakılıyor.
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}