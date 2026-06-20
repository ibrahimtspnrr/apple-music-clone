package com.ibrahim.applemusicclone.ui.components.music

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Album
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.QueueMusic
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ibrahim.applemusicclone.ui.theme.AppleMusicPink
import com.ibrahim.applemusicclone.ui.theme.DividerGray
import com.ibrahim.applemusicclone.ui.theme.TextSecondary

private fun iconForTitle(title: String): ImageVector {
    //basınca ne oluyor?
    //LibraryScreen içinde:
    //Playlists → LIBRARY_PLAYLISTS
    //Artists → LIBRARY_ARTISTS
    //Albums → LIBRARY_ALBUMS
    //Songs → LIBRARY_SONGS
    //route’larına gidiyor.
    return when (title) {
        "Playlists" -> Icons.Outlined.QueueMusic
        "Artists" -> Icons.Outlined.Person
        "Albums" -> Icons.Outlined.Album
        "Songs" -> Icons.Outlined.MusicNote
        else -> Icons.Outlined.MusicNote
    }
}

@Composable
fun LibraryMenuItem(
    //Bu component Library ana menüsündeki satırlar için.
    title: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clickable { onClick() }
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = iconForTitle(title),
                contentDescription = title,
                tint = AppleMusicPink
            )

            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium
                ),
                modifier = Modifier.weight(1f)
            )

            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = "Go",
                tint = TextSecondary
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(start = 42.dp),
            color = DividerGray,
            thickness = 0.5.dp
        )
    }
}