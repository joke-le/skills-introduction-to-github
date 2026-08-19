package com.schedulebutler.util

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("settings")

data class UserPreferences(
    val apiKey: String = "",
    val apiBaseUrl: String = "https://api.deepseek.com",
    val model: String = "deepseek-chat",
    val wakeHour: Int = 7,
    val sleepHour: Int = 23,
    val lunchStartHour: Int = 12,
    val lunchEndHour: Int = 13
)

class PreferencesStore(private val context: Context) {
    private val apiKeyKey = stringPreferencesKey("api_key")
    private val apiBaseUrlKey = stringPreferencesKey("api_base_url")
    private val modelKey = stringPreferencesKey("model")
    private val wakeHourKey = intPreferencesKey("wake_hour")
    private val sleepHourKey = intPreferencesKey("sleep_hour")
    private val lunchStartKey = intPreferencesKey("lunch_start")
    private val lunchEndKey = intPreferencesKey("lunch_end")

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            apiKey = prefs[apiKeyKey].orEmpty(),
            apiBaseUrl = prefs[apiBaseUrlKey] ?: "https://api.deepseek.com",
            model = prefs[modelKey] ?: "deepseek-chat",
            wakeHour = prefs[wakeHourKey] ?: 7,
            sleepHour = prefs[sleepHourKey] ?: 23,
            lunchStartHour = prefs[lunchStartKey] ?: 12,
            lunchEndHour = prefs[lunchEndKey] ?: 13
        )
    }

    suspend fun update(transform: (UserPreferences) -> UserPreferences) {
        context.dataStore.edit { prefs ->
            val current = UserPreferences(
                apiKey = prefs[apiKeyKey].orEmpty(),
                apiBaseUrl = prefs[apiBaseUrlKey] ?: "https://api.deepseek.com",
                model = prefs[modelKey] ?: "deepseek-chat",
                wakeHour = prefs[wakeHourKey] ?: 7,
                sleepHour = prefs[sleepHourKey] ?: 23,
                lunchStartHour = prefs[lunchStartKey] ?: 12,
                lunchEndHour = prefs[lunchEndKey] ?: 13
            )
            val updated = transform(current)
            prefs[apiKeyKey] = updated.apiKey
            prefs[apiBaseUrlKey] = updated.apiBaseUrl
            prefs[modelKey] = updated.model
            prefs[wakeHourKey] = updated.wakeHour
            prefs[sleepHourKey] = updated.sleepHour
            prefs[lunchStartKey] = updated.lunchStartHour
            prefs[lunchEndKey] = updated.lunchEndHour
        }
    }
}
