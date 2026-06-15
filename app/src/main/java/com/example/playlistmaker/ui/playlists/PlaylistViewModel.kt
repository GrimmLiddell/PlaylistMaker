package com.example.playlistmaker.ui.playlists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.domain.models.Playlist
import com.example.playlistmaker.domain.repository.PlaylistsRepository
import com.example.playlistmaker.domain.repository.TracksRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlaylistViewModel(
    playlistId: Long,
    private val playlistsRepository: PlaylistsRepository,
    private val tracksRepository: TracksRepository
) : ViewModel() {

    val playlist: StateFlow<Playlist?> = playlistsRepository
        .getPlaylistById(playlistId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun removeTrack(trackId: Long) {
        viewModelScope.launch {
            tracksRepository.removeTrackFromPlaylist(trackId)
        }
    }

    fun deletePlaylist(
        playlistId: Long,
        onDeleted: () -> Unit
    ) {
        viewModelScope.launch {
            playlistsRepository.deletePlaylistById(playlistId)
            onDeleted()
        }
    }

    companion object {
        fun factory(
            playlistId: Long,
            playlistsRepository: PlaylistsRepository,
            tracksRepository: TracksRepository
        ): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PlaylistViewModel(
                        playlistId = playlistId,
                        playlistsRepository = playlistsRepository,
                        tracksRepository = tracksRepository
                    ) as T
                }
            }
        }
    }
}