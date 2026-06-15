package com.example.playlistmaker.data.network

import com.example.playlistmaker.data.network.dto.TrackDto

interface NetworkClient {

    suspend fun searchTracks(expression: String): List<TrackDto>
}