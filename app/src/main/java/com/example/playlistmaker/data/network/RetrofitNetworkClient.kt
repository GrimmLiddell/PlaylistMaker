package com.example.playlistmaker.data.network

import com.example.playlistmaker.data.network.dto.TrackDto

class RetrofitNetworkClient(
    private val api: ITunesApi
) : NetworkClient {

    override suspend fun searchTracks(expression: String): List<TrackDto> {
        return api.searchTracks(term = expression).results
    }
}