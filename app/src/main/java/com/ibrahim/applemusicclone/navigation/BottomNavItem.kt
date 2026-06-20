package com.ibrahim.applemusicclone.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.ui.graphics.vector.ImageVector

data class BottomNavItem(
    val title: String,
    val route: String,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(
        title = "Listen Now",
        route = AppDestinations.LISTEN_NOW,
        icon = Icons.Outlined.Home
    ),
    BottomNavItem(
        title = "Browse",
        route = AppDestinations.BROWSE,
        icon = Icons.Outlined.GridView
    ),
    BottomNavItem(
        title = "Library",
        route = AppDestinations.LIBRARY,
        icon = Icons.Outlined.LibraryMusic
    ),
    BottomNavItem(
        title = "Search",
        route = AppDestinations.SEARCH,
        icon = Icons.Outlined.Search
    )
)