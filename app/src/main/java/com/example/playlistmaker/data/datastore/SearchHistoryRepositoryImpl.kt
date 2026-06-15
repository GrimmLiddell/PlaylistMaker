package com.example.playlistmaker.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.playlistmaker.domain.repository.SearchHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.searchHistoryDataStore by preferencesDataStore(
    name = "search_history"
)

class SearchHistoryRepositoryImpl(
    private val context: Context
) : SearchHistoryRepository {

    private val historyKey = stringPreferencesKey("history")

    override val history: Flow<List<String>> = context.searchHistoryDataStore.data.map { preferences ->
        preferences[historyKey]
            ?.split(SEPARATOR)
            ?.filter { it.isNotBlank() }
            ?: emptyList()
    }

    override suspend fun addQuery(query: String) {
        val cleanQuery = query.trim()

        if (cleanQuery.isBlank()) {
            return
        }

        val currentHistory = history.first()
            .filterNot { it.equals(cleanQuery, ignoreCase = true) }
            .toMutableList()

        currentHistory.add(0, cleanQuery)

        val limitedHistory = currentHistory.take(MAX_HISTORY_SIZE)

        context.searchHistoryDataStore.edit { preferences ->
            preferences[historyKey] = limitedHistory.joinToString(SEPARATOR)
        }
    }

    override suspend fun clearHistory() {
        context.searchHistoryDataStore.edit { preferences ->
            preferences.remove(historyKey)
        }
    }

    companion object {
        private const val MAX_HISTORY_SIZE = 10
        private const val SEPARATOR = "|||"
    }
}