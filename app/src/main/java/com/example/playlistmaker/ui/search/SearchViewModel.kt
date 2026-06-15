package com.example.playlistmaker.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.domain.repository.SearchHistoryRepository
import com.example.playlistmaker.domain.repository.TracksRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SearchViewModel(
    private val tracksRepository: TracksRepository,
    private val searchHistoryRepository: SearchHistoryRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _state = MutableStateFlow<SearchState>(SearchState.Initial)
    val state: StateFlow<SearchState> = _state.asStateFlow()

    val history: StateFlow<List<String>> = searchHistoryRepository.history
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private var searchJob: Job? = null

    fun onQueryChange(value: String) {
        _query.value = value

        searchJob?.cancel()

        if (value.isBlank()) {
            _state.value = SearchState.Initial
            return
        }

        searchJob = viewModelScope.launch {
            delay(500)
            search()
        }
    }

    fun setQueryFromHistory(value: String) {
        _query.value = value
        search()
    }

    fun clearQuery() {
        searchJob?.cancel()
        _query.value = ""
        _state.value = SearchState.Initial
    }

    fun clearHistory() {
        viewModelScope.launch {
            searchHistoryRepository.clearHistory()
        }
    }

    fun search() {
        val currentQuery = _query.value.trim()

        if (currentQuery.isBlank()) {
            _state.value = SearchState.Initial
            return
        }

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _state.value = SearchState.Searching

            try {
                val tracks = tracksRepository.searchTracks(currentQuery)

                searchHistoryRepository.addQuery(currentQuery)

                _state.value = if (tracks.isEmpty()) {
                    SearchState.Empty
                } else {
                    SearchState.Success(tracks)
                }
            } catch (exception: Exception) {
                _state.value = SearchState.Fail(
                    message = "Ошибка загрузки. Проверьте подключение к интернету."
                )
            }
        }
    }

    companion object {
        fun factory(
            tracksRepository: TracksRepository,
            searchHistoryRepository: SearchHistoryRepository
        ): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SearchViewModel(
                        tracksRepository = tracksRepository,
                        searchHistoryRepository = searchHistoryRepository
                    ) as T
                }
            }
        }
    }
}