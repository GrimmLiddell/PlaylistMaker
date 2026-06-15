package com.example.playlistmaker.ui.track

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.domain.models.Playlist
import com.example.playlistmaker.domain.models.Track
import com.example.playlistmaker.domain.repository.PlaylistsRepository
import com.example.playlistmaker.domain.repository.TracksRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TrackDetailsViewModel(
    private val trackId: Long,
    private val tracksRepository: TracksRepository,
    private val playlistsRepository: PlaylistsRepository
) : ViewModel() {

    private val _track = MutableStateFlow<Track?>(null)
    val track: StateFlow<Track?> = _track.asStateFlow()

    private val _playlists = MutableStateFlow<List<Playlist>>(emptyList())
    val playlists: StateFlow<List<Playlist>> = _playlists.asStateFlow()

    init {
        loadTrack()
        loadPlaylists()
    }

    private fun loadTrack() {
        viewModelScope.launch {
            _track.value = tracksRepository.getTrackById(trackId)
        }
    }

    private fun loadPlaylists() {
        viewModelScope.launch {
            playlistsRepository.getPlaylists().collect { list ->
                _playlists.value = list
            }
        }
    }

    fun toggleFavorite() {
        val currentTrack = _track.value ?: return

        viewModelScope.launch {
            tracksRepository.toggleFavorite(currentTrack)
            _track.value = tracksRepository.getTrackById(trackId)
        }
    }

    fun addToPlaylist(playlistId: Long) {
        val currentTrack = _track.value ?: return

        viewModelScope.launch {
            tracksRepository.addTrackToPlaylist(currentTrack, playlistId)
            _track.value = tracksRepository.getTrackById(trackId)
        }
    }

    companion object {
        fun factory(
            trackId: Long,
            tracksRepository: TracksRepository,
            playlistsRepository: PlaylistsRepository
        ): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return TrackDetailsViewModel(
                        trackId = trackId,
                        tracksRepository = tracksRepository,
                        playlistsRepository = playlistsRepository
                    ) as T
                }
            }
        }
    }
}