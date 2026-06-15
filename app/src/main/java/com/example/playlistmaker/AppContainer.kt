package com.example.playlistmaker

import android.content.Context
import com.example.playlistmaker.data.datastore.SearchHistoryRepositoryImpl
import com.example.playlistmaker.data.db.AppDatabase
import com.example.playlistmaker.data.network.ITunesApi
import com.example.playlistmaker.data.network.RetrofitNetworkClient
import com.example.playlistmaker.data.repository.PlaylistsRepositoryImpl
import com.example.playlistmaker.data.repository.TracksRepositoryImpl
import com.example.playlistmaker.domain.repository.PlaylistsRepository
import com.example.playlistmaker.domain.repository.SearchHistoryRepository
import com.example.playlistmaker.domain.repository.TracksRepository
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AppContainer(context: Context) {

    private val database = AppDatabase.getInstance(context)

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://itunes.apple.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val iTunesApi = retrofit.create(ITunesApi::class.java)

    private val networkClient = RetrofitNetworkClient(
        api = iTunesApi
    )

    val tracksRepository: TracksRepository = TracksRepositoryImpl(
        trackDao = database.trackDao(),
        networkClient = networkClient
    )

    val playlistsRepository: PlaylistsRepository = PlaylistsRepositoryImpl(
        playlistDao = database.playlistDao(),
        trackDao = database.trackDao()
    )

    val searchHistoryRepository: SearchHistoryRepository = SearchHistoryRepositoryImpl(
        context = context.applicationContext
    )
}