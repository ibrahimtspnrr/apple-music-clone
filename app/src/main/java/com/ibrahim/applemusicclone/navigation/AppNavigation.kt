package com.ibrahim.applemusicclone.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ibrahim.applemusicclone.data.player.PreviewPlayerManager
import com.ibrahim.applemusicclone.ui.components.MiniPlayerBar
import com.ibrahim.applemusicclone.ui.screens.albumdetail.AlbumDetailScreen
import com.ibrahim.applemusicclone.ui.screens.browse.BrowseScreen
import com.ibrahim.applemusicclone.ui.screens.library.LibraryScreen
import com.ibrahim.applemusicclone.ui.screens.listennow.ListenNowScreen
import com.ibrahim.applemusicclone.ui.screens.player.PlayerScreen
import com.ibrahim.applemusicclone.ui.screens.queue.QueueScreen
import com.ibrahim.applemusicclone.ui.screens.search.SearchScreen
import com.ibrahim.applemusicclone.ui.theme.AppleMusicPink
import com.ibrahim.applemusicclone.ui.theme.BackgroundGray
import com.ibrahim.applemusicclone.ui.theme.TextSecondary
import com.ibrahim.applemusicclone.ui.screens.library.LibraryPlaylistsScreen
import com.ibrahim.applemusicclone.ui.screens.library.LibraryArtistsScreen
import com.ibrahim.applemusicclone.ui.screens.library.LibraryAlbumsScreen
import com.ibrahim.applemusicclone.ui.screens.library.LibrarySongsScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController() //Navigation sisteminin kontrolcüsü burada oluşturuluyor.
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route//O an hangi ekranda olduğunu anlamak için back stack takip ediliyor.

    val showBottomBars =
        currentRoute != AppDestinations.PLAYER &&       //Burada tam ekran deneyim istenen sayfalarda:
                currentRoute != AppDestinations.QUEUE   //bottom navigation,mini player alanı gizleniyor.

    val currentTrack by PreviewPlayerManager.currentTrack.collectAsState() //eğer şu an seçili bir track varsa mini player göster
                                                                           //yoksa gösterme
    Scaffold(
        containerColor = BackgroundGray,
        bottomBar = {
            if (showBottomBars) {
                Column {
                    if (currentTrack != null) {  //Eğer çalan bir track varsa MiniPlayerBar gözükür yoksa gözükmez
                        MiniPlayerBar(
                            onClick = {  // Bu da mini player’a basınca full player ekranına geçişi sağlıyor.
                                navController.navigate(AppDestinations.PLAYER)
                            }
                        )
                    }

                    NavigationBar(  //Alt menü burada çiziliyor.
                        containerColor = BackgroundGray
                    ) {
                        val currentDestination = navBackStackEntry?.destination

                        bottomNavItems.forEach { item ->   //listedeki her item için navigation item oluşturuluyor.
                            val selected =
                                currentDestination?.hierarchy?.any { it.route == item.route } == true

                            NavigationBarItem(
                                selected = selected,   //seçili sekme renklendiriliyor
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(AppDestinations.LISTEN_NOW) {
                                            saveState = true
                                        }
                                        launchSingleTop = true  //tekrar aynı ekranı yığmamak için launchSingleTop = true
                                        restoreState = true  //state korumak için restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.title
                                    )
                                },
                                label = {
                                    Text(text = item.title)
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = AppleMusicPink,
                                    selectedTextColor = AppleMusicPink,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary,
                                    indicatorColor = Color.Transparent
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(  //Burada tüm ekranlar bağlanıyor.
            navController = navController,
            startDestination = AppDestinations.LISTEN_NOW,  // ilk ekran listen now
            modifier = Modifier.padding(innerPadding)
        ) {



            composable(AppDestinations.LISTEN_NOW) {
                ListenNowScreen(
                    onAlbumClick = { album ->
                        navController.navigate(
                            AppDestinations.createAlbumDetailDynamicRoute(album.id)
                        )
                    }
                )
            }


            composable(AppDestinations.BROWSE) {
                BrowseScreen(
                    onAlbumClick = { album ->
                        navController.navigate(
                            AppDestinations.createAlbumDetailDynamicRoute(album.id)
                        )
                    }
                )
            }



            composable(AppDestinations.LIBRARY) {
                LibraryScreen(
                    navController = navController,
                    onAlbumClick = { album ->
                        navController.navigate(
                            AppDestinations.createAlbumDetailDynamicRoute(album.id)
                        )
                    }
                )
            }


            composable(AppDestinations.SEARCH) {
                SearchScreen(
                    onAlbumClick = { album ->
                        navController.navigate(
                            AppDestinations.createAlbumDetailDynamicRoute(album.id)
                        )
                    }
                )
            }

            // buraya kadar olanlar ana ekranlarım , aşağıdakiler ise alt ekranlarım

            composable(
                route = AppDestinations.ALBUM_DETAIL_DYNAMIC,
                arguments = listOf(
                    navArgument("albumId") { type = NavType.StringType }  //Burada route’tan albumId alınıyor.
                )
            ) { backStackEntry ->
                val albumId = backStackEntry.arguments?.getString("albumId").orEmpty()

                AlbumDetailScreen(  //burada da id ile aldığım albüm ekranı açılıyor
                    albumId = albumId,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }



            composable(
                route = AppDestinations.PLAYER,  //Bu ekran animasyonlu açılıyor.Yukarıdan slide ile geliyor ve aşağı doğru kapanıyor.
                enterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Up,
                        animationSpec = tween(400)
                    )
                },
                exitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Down,
                        animationSpec = tween(400)
                    )
                },
                popEnterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Up,
                        animationSpec = tween(400)
                    )
                },
                popExitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Down,
                        animationSpec = tween(400)
                    )
                }
            ) {
                PlayerScreen(
                    onCollapseClick = {
                        navController.popBackStack()
                    },
                    onQueueClick = {
                        navController.navigate(AppDestinations.QUEUE)
                    }
                )
            }



            composable(AppDestinations.QUEUE) {  //Player içinden açılıyor ve geri basınca tekrar player’a dönüyor.
                QueueScreen(
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }


            composable(AppDestinations.LIBRARY_PLAYLISTS) {  //Playlists, Artists, Albums, Songs için ayrı alt sayfalar açılıyor.
                LibraryPlaylistsScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }



            composable(AppDestinations.LIBRARY_ARTISTS) {
                LibraryArtistsScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }



            composable(AppDestinations.LIBRARY_ALBUMS) {
                LibraryAlbumsScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }



            composable(AppDestinations.LIBRARY_SONGS) {
                LibrarySongsScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}