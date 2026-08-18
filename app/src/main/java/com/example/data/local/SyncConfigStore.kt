package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// DataStore delegate (top-level, one instance per file)
private val Context.syncDataStore by preferencesDataStore(name = "sync_config")

data class SyncConfig(
    val webAppUrl: String = "",
    val apiKey: String = ""
)

/**
 * Persists the Google Apps Script sync configuration (Web-App-URL + API key)
 * so it survives app restarts. Pure Preferences DataStore, no migrations needed.
 */
class SyncConfigStore(private val context: Context) {

    private object Keys {
        val WEB_APP_URL = stringPreferencesKey("web_app_url")
        val API_KEY = stringPreferencesKey("api_key")
    }

    val config: Flow<SyncConfig> = context.syncDataStore.data.map { prefs ->
        SyncConfig(
            webAppUrl = prefs[Keys.WEB_APP_URL] ?: "",
            apiKey = prefs[Keys.API_KEY] ?: ""
        )
    }

    suspend fun save(webAppUrl: String, apiKey: String) {
        context.syncDataStore.edit { prefs ->
            prefs[Keys.WEB_APP_URL] = webAppUrl
            prefs[Keys.API_KEY] = apiKey
        }
    }
}
