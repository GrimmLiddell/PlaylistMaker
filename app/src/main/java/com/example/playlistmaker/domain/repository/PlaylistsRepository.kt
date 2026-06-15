package com.example.playlistmaker.domain.repository

import com.example.playlistmaker.domain.models.Playlist
import kotlinx.coroutines.flow.Flow

interface PlaylistsRepository {

    fun getPlaylists(): Flow<List<Playlist>>

    fun getPlaylistById(playlistId: Long): Flow<Playlist?>

    suspend fun createPlaylist(name: String, description: String)

    suspend fun deletePlaylistById(playlistId: Long)
}