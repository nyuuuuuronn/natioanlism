package com.example.eibunsaku.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

private val Context.historyDataStore by preferencesDataStore(name = "history")

/**
 * Persists session history as a single JSON string in DataStore (spec 8.2).
 * Keeps the newest 50 records.
 */
class HistoryRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }
    private val key = stringPreferencesKey("sessions_json")

    val sessions = context.historyDataStore.data.map { prefs ->
        prefs[key]?.let { decode(it) } ?: emptyList()
    }

    suspend fun loadOnce(): List<SessionRecord> = sessions.first()

    suspend fun add(record: SessionRecord) {
        context.historyDataStore.edit { prefs ->
            val current = prefs[key]?.let { decode(it) } ?: emptyList()
            val updated = (listOf(record) + current).take(MAX_RECORDS)
            prefs[key] = json.encodeToString(updated)
        }
    }

    private fun decode(text: String): List<SessionRecord> =
        runCatching { json.decodeFromString<List<SessionRecord>>(text) }.getOrDefault(emptyList())

    companion object {
        private const val MAX_RECORDS = 50
    }
}
