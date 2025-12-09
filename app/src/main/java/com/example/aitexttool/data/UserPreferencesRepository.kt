package com.example.aitexttool.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

// Extension property to create DataStore
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_settings")

class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.dataStore

    private object PreferencesKeys {
        val API_KEY = stringPreferencesKey("api_key")
        val BASE_URL = stringPreferencesKey("base_url")
        val MODEL_NAME = stringPreferencesKey("model_name")
    }

    /**
     * Get the user settings as a Flow.
     */
    val userSettingsFlow: Flow<UserSettings> = dataStore.data
        .map { preferences ->
            val apiKey = preferences[PreferencesKeys.API_KEY] ?: ""
            val baseUrl = preferences[PreferencesKeys.BASE_URL] ?: "https://api.deepseek.com/v1/"
            val modelName = preferences[PreferencesKeys.MODEL_NAME] ?: "deepseek-chat"
            
            UserSettings(apiKey, baseUrl, modelName)
        }

    /**
     * Update the user settings.
     */
    suspend fun saveSettings(apiKey: String, baseUrl: String, modelName: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.API_KEY] = apiKey
            preferences[PreferencesKeys.BASE_URL] = baseUrl
            preferences[PreferencesKeys.MODEL_NAME] = modelName
        }
    }
    
    /**
     * Update only the API Key
     */
    suspend fun saveApiKey(apiKey: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.API_KEY] = apiKey
        }
    }
}
