package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.TimeZone

private val Context.dataStore by preferencesDataStore(name = "sammystream_global_prefs")

data class GlobalPreferences(
    val language: String = "English",
    val currency: String = "USD",
    val timezone: String = TimeZone.getDefault().id,
    val regionFilter: String = "All Regions",
    val quality: String = "auto",
    val subtitlesEnabled: Boolean = true
)

class PreferencesManager(private val context: Context) {
    private val langKey = stringPreferencesKey("language")
    private val currencyKey = stringPreferencesKey("currency")
    private val timezoneKey = stringPreferencesKey("timezone")
    private val regionKey = stringPreferencesKey("region_filter")
    private val qualityKey = stringPreferencesKey("quality")
    private val subtitlesKey = booleanPreferencesKey("subtitles_enabled")

    val preferencesFlow: Flow<GlobalPreferences> = context.dataStore.data.map { prefs ->
        GlobalPreferences(
            language = prefs[langKey] ?: "English",
            currency = prefs[currencyKey] ?: "USD",
            timezone = prefs[timezoneKey] ?: TimeZone.getDefault().id,
            regionFilter = prefs[regionKey] ?: "All Regions",
            quality = prefs[qualityKey] ?: "auto",
            subtitlesEnabled = prefs[subtitlesKey] ?: true
        )
    }

    suspend fun updatePreferences(
        language: String? = null,
        currency: String? = null,
        timezone: String? = null,
        regionFilter: String? = null,
        quality: String? = null,
        subtitlesEnabled: Boolean? = null
    ) {
        context.dataStore.edit { prefs ->
            language?.let { prefs[langKey] = it }
            currency?.let { prefs[currencyKey] = it }
            timezone?.let { prefs[timezoneKey] = it }
            regionFilter?.let { prefs[regionKey] = it }
            quality?.let { prefs[qualityKey] = it }
            subtitlesEnabled?.let { prefs[subtitlesKey] = it }
        }
    }
}
