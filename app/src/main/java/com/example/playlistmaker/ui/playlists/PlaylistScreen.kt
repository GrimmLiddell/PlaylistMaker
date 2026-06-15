package com.example.playlistmaker.ui.playlists

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.playlistmaker.ui.common.TrackListItem

@Composable
fun PlaylistScreen(
    viewModel: PlaylistViewModel,
    onBackClick: () -> Unit
) {
    val playlist by viewModel.playlist.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Button(
            onClick = onBackClick,
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Назад")
        }

        if (playlist == null) {
            Text(
                text = "Плейлист не найден.",
                modifier = Modifier.padding(16.dp)
            )
        } else {
            val currentPlaylist = playlist!!

            Text(
                text = currentPlaylist.name,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Text(
                text = currentPlaylist.description.ifBlank { "Без описания" },
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            Text(
                text = "Треков: ${currentPlaylist.tracks.size}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Button(
                onClick = { showDeleteDialog = true },
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Удалить плейлист"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Удалить плейлист")
            }

            if (currentPlaylist.tracks.isEmpty()) {
                Text(
                    text = "В плейлисте пока нет треков.",
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                LazyColumn {
                    items(
                        items = currentPlaylist.tracks,
                        key = { it.id }
                    ) { track ->
                        TrackListItem(
                            track = track,
                            onClick = {}
                        )

                        HorizontalDivider()
                    }
                }
            }

            if (showDeleteDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text("Удалить плейлист?") },
                    text = { Text("Плейлист будет удалён из списка и базы данных.") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showDeleteDialog = false
                                viewModel.deletePlaylist(
                                    playlistId = currentPlaylist.id,
                                    onDeleted = onBackClick
                                )
                            }
                        ) {
                            Text("Удалить")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteDialog = false }) {
                            Text("Отмена")
                        }
                    }
                )
            }
        }
    }
}
