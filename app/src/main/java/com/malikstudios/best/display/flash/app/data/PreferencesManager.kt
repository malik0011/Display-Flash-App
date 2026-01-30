package com.malikstudios.best.display.flash.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "flash_preferences")

class PreferencesManager(context: Context) {
    private val dataStore = context.dataStore

    companion object {
        private val BRIGHTNESS_KEY = floatPreferencesKey("brightness")
        private val TRANSPARENCY_KEY = floatPreferencesKey("transparency")
        private val COLOR_PRESET_KEY = intPreferencesKey("color_preset")
        private val SIZE_KEY = floatPreferencesKey("size")
    }

    val brightness: Flow<Float> = dataStore.data.map { preferences ->
        preferences[BRIGHTNESS_KEY] ?: 0.8f
    }

    val transparency: Flow<Float> = dataStore.data.map { preferences ->
        preferences[TRANSPARENCY_KEY] ?: 0.2f
    }

    val colorPreset: Flow<Int> = dataStore.data.map { preferences ->
        preferences[COLOR_PRESET_KEY] ?: 0
    }

    val size: Flow<Float> = dataStore.data.map { preferences ->
        preferences[SIZE_KEY] ?: 0.5f
    }

    suspend fun saveBrightness(value: Float) {
        dataStore.edit { preferences ->
            preferences[BRIGHTNESS_KEY] = value
        }
    }

    suspend fun saveTransparency(value: Float) {
        dataStore.edit { preferences ->
            preferences[TRANSPARENCY_KEY] = value
        }
    }

    suspend fun saveColorPreset(value: Int) {
        dataStore.edit { preferences ->
            preferences[COLOR_PRESET_KEY] = value
        }
    }

    suspend fun saveSize(value: Float) {
        dataStore.edit { preferences ->
            preferences[SIZE_KEY] = value
        }
    }
}
