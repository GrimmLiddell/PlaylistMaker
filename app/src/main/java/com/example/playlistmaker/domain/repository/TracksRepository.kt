package com.example.playlistmaker.domain.repository

import com.example.playlistmaker.domain.models.Track
import kotlinx.coroutines.flow.Flow

interface TracksRepository {

    suspend fun searchTracks(expression: String): List<Track>

    fun getFavoriteTracks(): Flow<List<Track>>

    fun getTracksByPlaylistId(playlistId: Long): Flow<List<Track>>

    suspend fun getTrackById(trackId: Long): Track?

    suspend fun saveTrack(track: Track)

    suspend fun toggleFavorite(track: Track)

    suspend fun addTrackToPlaylist(track: Track, playlistId: Long)

    suspend fun removeTrackFromPlaylist(trackId: Long)

    suspend fun deleteTracksByPlaylistId(playlistId: Long)
}