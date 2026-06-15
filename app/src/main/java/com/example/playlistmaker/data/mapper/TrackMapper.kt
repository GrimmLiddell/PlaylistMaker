package com.example.playlistmaker.data.mapper

import com.example.playlistmaker.data.db.TrackEntity
import com.example.playlistmaker.data.network.dto.TrackDto
import com.example.playlistmaker.domain.models.Track
import kotlin.math.absoluteValue

fun TrackEntity.toTrack(): Track {
    return Track(
        id = id,
        trackName = trackName,
        artistName = artistName,
        trackTimeMillis = trackTimeMillis,
        artworkUrl100 = artworkUrl100,
        collectionName = collectionName,
        releaseDate = releaseDate,
        primaryGenreName = primaryGenreName,
        country = country,
        isFavorite = isFavorite,
        playlistId = playlistId
    )
}

fun Track.toTrackEntity(): TrackEntity {
    return TrackEntity(
        id = id,
        trackName = trackName,
        artistName = artistName,
        trackTimeMillis = trackTimeMillis,
        artworkUrl100 = artworkUrl100,
        collectionName = collectionName,
        releaseDate = releaseDate,
        primaryGenreName = primaryGenreName,
        country = country,
        isFavorite = isFavorite,
        playlistId = playlistId
    )
}

fun TrackDto.toTrack(): Track {
    val safeTrackName = trackName ?: "Без названия"
    val safeArtistName = artistName ?: "Неизвестный исполнитель"

    return Track(
        id = trackId ?: "$safeTrackName$safeArtistName".hashCode().toLong().absoluteValue,
        trackName = safeTrackName,
        artistName = safeArtistName,
        trackTimeMillis = trackTimeMillis ?: 0L,
        artworkUrl100 = artworkUrl100,
        collectionName = collectionName,
        releaseDate = releaseDate,
        primaryGenreName = primaryGenreName,
        country = country
    )
}