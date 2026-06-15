package com.example.playlistmaker.data.network.dto

data class TracksSearchResponse(
    val resultCount: Int,
    val results: List<TrackDto>
)