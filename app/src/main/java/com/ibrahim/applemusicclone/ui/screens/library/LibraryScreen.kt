package com.ibrahim.applemusicclone.ui.screens.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.ibrahim.applemusicclone.domain.model.Album
import com.ibrahim.applemusicclone.ui.components.music.LibraryMenuItem
import com.ibrahim.applemusicclone.ui.components.music.RecentlyAddedCard
import com.ibrahim.applemusicclone.ui.theme.AppleMusicPink
import com.ibrahim.applemusicclone.ui.theme.BackgroundGray
import com.ibrahim.applemusicclone.ui.theme.TextSecondary
import com.ibrahim.applemusicclone.navigation.AppDestinations


@Composable
fun LibraryScreen(
    navController: NavController,
    onAlbumClick: (Album) -> Unit = {},
    viewModel: LibraryViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundGray)
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 8.dp,
            bottom = 32.dp
        ),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item(span = { GridItemSpan(2) }) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Library",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "Edit",
                    color = AppleMusicPink,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }

        // Menu items
        item(span = { GridItemSpan(2) }) {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                LibraryMenuItem(
                    title = "Playlists",
                    onClick = { navController.navigate(AppDestinations.LIBRARY_PLAYLISTS) }
                )
                LibraryMenuItem(
                    title = "Artists",
                    onClick = { navController.navigate(AppDestinations.LIBRARY_ARTISTS) }
                )
                LibraryMenuItem(
                    title = "Albums",
                    onClick = { navController.navigate(AppDestinations.LIBRARY_ALBUMS) }
                )
                LibraryMenuItem(
                    title = "Songs",
                    onClick = { navController.navigate(AppDestinations.LIBRARY_SONGS) }
                )
            }
        }

        // Recently Added header
        item(span = { GridItemSpan(2) }) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recently Added",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
                if (uiState.recentAlbums.isNotEmpty()) {
                    Text(
                        text = "See All",
                        color = AppleMusicPink,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
        }

        when {
            uiState.isLoading -> {
                item(span = { GridItemSpan(2) }) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = AppleMusicPink)
                    }
                }
            }

            uiState.errorMessage != null -> {
                item(span = { GridItemSpan(2) }) {
                    Text(
                        text = uiState.errorMessage ?: "Unknown error",
                        color = Color.Red,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }

            uiState.recentAlbums.isEmpty() -> {
                item(span = { GridItemSpan(2) }) {
                    Text(
                        text = "No albums found",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }

            else -> {
                items(uiState.recentAlbums) { album ->
                    RecentlyAddedCard(
                        title = album.name,
                        artist = album.artistName,
                        artworkUrl = album.artworkUrl.orEmpty(),
                        onClick = { onAlbumClick(album) }
                    )
                }
            }
        }
    }
}