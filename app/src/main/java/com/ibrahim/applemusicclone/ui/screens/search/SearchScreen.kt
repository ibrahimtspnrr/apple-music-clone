package com.ibrahim.applemusicclone.ui.screens.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import com.ibrahim.applemusicclone.ui.components.music.SearchResultAlbumItem
import com.ibrahim.applemusicclone.ui.components.music.SearchResultArtistItem
import com.ibrahim.applemusicclone.ui.components.music.SearchResultSongItem
import com.ibrahim.applemusicclone.ui.theme.AppleMusicPink
import com.ibrahim.applemusicclone.ui.theme.BackgroundGray
import com.ibrahim.applemusicclone.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: SearchViewModel = viewModel(),
    onAlbumClick: (Album) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val tabs = listOf(
        SearchTab.ALBUMS,
        SearchTab.SONGS,
        SearchTab.ARTISTS
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundGray)
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // Title
        item {
            Text(
                text = "Search",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(
                    horizontal = 20.dp,
                    vertical = 12.dp
                )
            )
        }

        // Search field
        item {
            TextField(
                value = uiState.query,
                onValueChange = viewModel::onQueryChange, //kullanıcı yazdıkça çalışıyor. doğruda viewModel’de arama yapılıyor.
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Search",
                        tint = TextSecondary
                    )
                },
                placeholder = {
                    Text(
                        text = "Artists, Songs, Albums",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyLarge
                    )
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    disabledContainerColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    cursorColor = AppleMusicPink,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black
                )
            )
        }

        // Tabs
        item {
            PrimaryTabRow(
                selectedTabIndex = tabs.indexOf(uiState.selectedTab),
                containerColor = BackgroundGray,
                contentColor = AppleMusicPink,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                tabs.forEach { tab ->
                    Tab(
                        selected = uiState.selectedTab == tab,
                        onClick = { viewModel.onTabSelected(tab) },
                        text = {
                            Text(
                                text = when (tab) {
                                    SearchTab.ALBUMS -> "Albums"
                                    SearchTab.SONGS -> "Songs"
                                    SearchTab.ARTISTS -> "Artists"
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (uiState.selectedTab == tab)
                                        FontWeight.SemiBold else FontWeight.Normal
                                )
                            )
                        }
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
                            .padding(48.dp),
                        contentAlignment = androidx.compose.ui.Alignment.Center
                    ) {
                        CircularProgressIndicator(color = AppleMusicPink)
                    }
                }
            }

            uiState.errorMessage != null -> {
                item {
                    Text(
                        text = uiState.errorMessage ?: "Unknown error",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Red,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }

            uiState.query.isBlank() -> { // boş ise gözüken metin burada
                item {
                    Text(
                        text = "Type something to search.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }

            uiState.selectedTab == SearchTab.ALBUMS && uiState.albums.isEmpty() -> { //boş ise gözüken metin burada
                item {
                    Text(
                        text = "No albums found",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }

            uiState.selectedTab == SearchTab.SONGS && uiState.songs.isEmpty() -> {//boş ise gözüken metin burada
                item {
                    Text(
                        text = "No songs found",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }

            uiState.selectedTab == SearchTab.ARTISTS && uiState.artists.isEmpty() -> {//boş ise gözüken metin burada
                item {
                    Text(
                        text = "No artists found",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }

            uiState.selectedTab == SearchTab.ALBUMS -> {
                items(uiState.albums) { album ->
                    SearchResultAlbumItem(  //Albüm listesi aranıyor
                        album = album,
                        onClick = { onAlbumClick(album) },
                        //SearchResultAlbumItem içindeki onClick dışarı veriliyor:
                        //Sonra AppNavigation album detail route’una götürüyor.
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }

            uiState.selectedTab == SearchTab.SONGS -> {
                items(uiState.songs) { song ->
                    SearchResultSongItem( //Şarkı listesi aranıyor
                        song = song,
                        onClick = {
                            PreviewPlayerManager.playPreview(
                                // search ekranı da preview oynatabiliyor.
                                context = context,
                                track = NowPlayingTrack(
                                    id = song.id,
                                    title = song.name,
                                    artist = song.artistName,
                                    artworkUrl = song.artworkUrl,
                                    previewUrl = song.previewUrl
                                )
                            )
                        },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }

            uiState.selectedTab == SearchTab.ARTISTS -> {
                items(uiState.artists) { artist ->
                    SearchResultArtistItem(  //Artist listesi aranıyor
                        artist = artist,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }
        }
    }
}