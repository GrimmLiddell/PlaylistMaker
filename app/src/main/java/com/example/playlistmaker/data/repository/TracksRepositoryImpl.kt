package com.example.playlistmaker.data.repository

import com.example.playlistmaker.data.db.TrackDao
import com.example.playlistmaker.data.mapper.toTrack
import com.example.playlistmaker.data.mapper.toTrackEntity
import com.example.playlistmaker.data.network.NetworkClient
import com.example.playlistmaker.domain.models.Track
import com.example.playlistmaker.domain.repository.TracksRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TracksRepositoryImpl(
    private val trackDao: TrackDao,
    private val networkClient: NetworkClient
) : TracksRepository {

    override suspend fun searchTracks(expression: String): List<Track> {
        if (expression.isBlank()) {
            return emptyList()
        }

        val foundTracks = networkClient.searchTracks(expression).map { dto ->
            dto.toTrack()
        }

        foundTracks.forEach { track ->
            val savedTrack = trackDao.getTrackById(track.id)

            if (savedTrack == null) {
                trackDao.insertTrack(track.toTrackEntity())
            } else {
                val updatedTrack = track.copy(
                    isFavorite = savedTrack.isFavorite,
                    playlistId = savedTrack.playlistId
                )
                trackDao.insertTrack(updatedTrack.toTrackEntity())
            }
        }

        return foundTracks.map { track ->
            trackDao.getTrackById(track.id)?.toTrack() ?: track
        }
    }

    override fun getFavoriteTracks(): Flow<List<Track>> {
        return trackDao.getFavoriteTracks().map { tracks ->
            tracks.map { it.toTrack() }
        }
    }

    override fun getTracksByPlaylistId(playlistId: Long): Flow<List<Track>> {
        return trackDao.getTracksByPlaylistId(playlistId).map { tracks ->
            tracks.map { it.toTrack() }
        }
    }

    override suspend fun getTrackById(trackId: Long): Track? {
        return trackDao.getTrackById(trackId)?.toTrack()
    }

    override suspend fun saveTrack(track: Track) {
        trackDao.insertTrack(track.toTrackEntity())
    }

    override suspend fun toggleFavorite(track: Track) {
        val newValue = !track.isFavorite
        val savedTrack = track.copy(isFavorite = newValue)
        trackDao.insertTrack(savedTrack.toTrackEntity())
    }

    override suspend fun addTrackToPlaylist(track: Track, playlistId: Long) {
        val savedTrack = track.copy(playlistId = playlistId)
        trackDao.insertTrack(savedTrack.toTrackEntity())
    }

    override suspend fun removeTrackFromPlaylist(trackId: Long) {
        trackDao.updatePlaylistId(trackId, null)
    }

    override suspend fun deleteTracksByPlaylistId(playlistId: Long) {
        trackDao.deleteTracksByPlaylistId(playlistId)
    }
}