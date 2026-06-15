package com.example.playlistmaker.data.repository

import com.example.playlistmaker.data.db.PlaylistDao
import com.example.playlistmaker.data.db.PlaylistEntity
import com.example.playlistmaker.data.db.TrackDao
import com.example.playlistmaker.data.mapper.toPlaylist
import com.example.playlistmaker.data.mapper.toTrack
import com.example.playlistmaker.domain.models.Playlist
import com.example.playlistmaker.domain.repository.PlaylistsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class PlaylistsRepositoryImpl(
    private val playlistDao: PlaylistDao,
    private val trackDao: TrackDao
) : PlaylistsRepository {

    override fun getPlaylists(): Flow<List<Playlist>> {
        return combine(
            playlistDao.getPlaylists(),
            trackDao.getAllTracks()
        ) { playlists, tracks ->
            playlists.map { playlist ->
                playlist.toPlaylist(
                    tracks = tracks
                        .filter { it.playlistId == playlist.id }
                        .map { it.toTrack() }
                )
            }
        }
    }

    override fun getPlaylistById(playlistId: Long): Flow<Playlist?> {
        return combine(
            playlistDao.getPlaylistById(playlistId),
            trackDao.getTracksByPlaylistId(playlistId)
        ) { playlist, tracks ->
            playlist?.toPlaylist(
                tracks = tracks.map { it.toTrack() }
            )
        }
    }

    override suspend fun createPlaylist(name: String, description: String) {
        playlistDao.insertPlaylist(
            PlaylistEntity(
                name = name,
                description = description
            )
        )
    }

    override suspend fun deletePlaylistById(playlistId: Long) {
        trackDao.deleteTracksByPlaylistId(playlistId)
        playlistDao.deletePlaylistById(playlistId)
    }
}