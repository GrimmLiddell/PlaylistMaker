package com.example.playlistmaker.ui.search

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import com.example.playlistmaker.domain.models.Track
import com.example.playlistmaker.ui.common.TrackListItem

@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    onBackClick: () -> Unit,
    onTrackClick: (Track) -> Unit
) {
    val query by viewModel.query.collectAsState()
    val state by viewModel.state.collectAsState()
    val history by viewModel.history.collectAsState()
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Button(
            onClick = onBackClick,
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Назад")
        }

        Text(
            text = "Поиск",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        OutlinedTextField(
            value = query,
            onValueChange = viewModel::onQueryChange,
            placeholder = { Text("Поиск") },
            singleLine = true,
            leadingIcon = {
                IconButton(
                    onClick = {
                        keyboardController?.hide()
                        viewModel.search()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Искать"
                    )
                }
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            keyboardController?.hide()
                            viewModel.clearQuery()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Очистить"
                        )
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )

        when (val currentState = state) {
            SearchState.Initial -> {
                if (history.isEmpty()) {
                    Text(
                        text = "Введите название трека для поиска.",
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    Text(
                        text = "История поиска",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )

                    LazyColumn {
                        items(history) { queryFromHistory ->
                            TextButton(
                                onClick = {
                                    keyboardController?.hide()
                                    viewModel.setQueryFromHistory(queryFromHistory)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = queryFromHistory,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            HorizontalDivider()
                        }
                    }

                    Button(
                        onClick = viewModel::clearHistory,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text("Очистить историю")
                    }
                }
            }

            SearchState.Searching -> {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(24.dp)
                )
            }

            SearchState.Empty -> {
                Text(
                    text = "Ничего не найдено.",
                    modifier = Modifier.padding(16.dp)
                )
            }

            is SearchState.Fail -> {
                Text(
                    text = currentState.message,
                    modifier = Modifier.padding(16.dp)
                )

                Button(
                    onClick = viewModel::search,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Text("Обновить")
                }
            }

            is SearchState.Success -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = currentState.tracks,
                        key = { it.id }
                    ) { track ->
                        TrackListItem(
                            track = track,
                            onClick = { onTrackClick(track) }
                        )
                    }
                }
            }
        }
    }
}