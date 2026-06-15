package com.example.playlistmaker.ui.track

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.playlistmaker.domain.models.Playlist
import com.example.playlistmaker.domain.models.Track

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackDetailsScreen(
    viewModel: TrackDetailsViewModel,
    onBackClick: () -> Unit
) {
    val track by viewModel.track.collectAsState()
    val playlists by viewModel.playlists.collectAsState()
    var showPlaylistsSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Button(
            onClick = onBackClick,
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            Text("Назад")
        }

        if (track == null) {
            Text("Трек не найден.")
        } else {
            TrackDetailsContent(
                track = track!!,
                onFavoriteClick = viewModel::toggleFavorite,
                onAddToPlaylistClick = { showPlaylistsSheet = true }
            )
        }
    }

    if (showPlaylistsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPlaylistsSheet = false },
            sheetState = sheetState
        ) {
            PlaylistsBottomSheetContent(
                playlists = playlists,
                onPlaylistClick = { playlist ->
                    viewModel.addToPlaylist(playlist.id)
                    showPlaylistsSheet = false
                }
            )
        }
    }
}

@Composable
private fun TrackDetailsContent(
    track: Track,
    onFavoriteClick: () -> Unit,
    onAddToPlaylistClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        if (track.artworkUrl100.isNullOrBlank()) {
            Spacer(
                modifier = Modifier
                    .size(180.dp)
                    .background(Color.LightGray)
            )
        } else {
            AsyncImage(
                model = track.artworkUrl100,
                contentDescription = track.trackName,
                placeholder = ColorPainter(Color.LightGray),
                error = ColorPainter(Color.LightGray),
                modifier = Modifier.size(180.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = track.trackName,
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = track.artistName,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Gray,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        TrackInfoRow("Длительность", track.trackTime)
        TrackInfoRow("Альбом", track.collectionName ?: "—")
        TrackInfoRow("Год", track.releaseDate?.take(4) ?: "—")
        TrackInfoRow("Жанр", track.primaryGenreName ?: "—")
        TrackInfoRow("Страна", track.country ?: "—")

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onFavoriteClick
            ) {
                Icon(
                    imageVector = if (track.isFavorite) {
                        Icons.Default.Favorite
                    } else {
                        Icons.Default.FavoriteBorder
                    },
                    contentDescription = "Добавить в избранное"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (track.isFavorite) {
                        "Удалить из избранного"
                    } else {
                        "В избранное"
                    }
                )
            }

            Button(
                onClick = onAddToPlaylistClick
            ) {
                Icon(
                    imageVector = Icons.Default.PlaylistAdd,
                    contentDescription = "Добавить в плейлист"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("В плейлист")
            }
        }
    }
}

@Composable
private fun TrackInfoRow(
    title: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = title,
            color = Color.Gray,
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = value,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PlaylistsBottomSheetContent(
    playlists: List<Playlist>,
    onPlaylistClick: (Playlist) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
    ) {
        Text(
            text = "Выберите плейлист",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (playlists.isEmpty()) {
            Text("Плейлистов пока нет.")
        } else {
            LazyColumn {
                items(
                    items = playlists,
                    key = { it.id }
                ) { playlist ->
                    TextButton(
                        onClick = { onPlaylistClick(playlist) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = playlist.name,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    HorizontalDivider()
                }
            }
        }
    }
}