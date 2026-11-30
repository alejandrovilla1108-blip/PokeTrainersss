package com.example.poketrainer.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

class TokenManager(context: Context) {

    private val appContext = context.applicationContext

    val token: Flow<String?> = appContext.dataStore.data.map { prefs ->
        prefs[TOKEN]
    }

    val trainerId: Flow<Int?> = appContext.dataStore.data.map { prefs ->
        prefs[TRAINER_ID]
    }

    suspend fun save(token: String, trainerId: Int) {
        appContext.dataStore.edit { prefs ->
            prefs[TOKEN] = token
            prefs[TRAINER_ID] = trainerId
        }
    }

    suspend fun clear() {
        appContext.dataStore.edit { prefs ->
            prefs.clear()
        }
    }

    private companion object {
        val TOKEN = stringPreferencesKey("access_token")
        val TRAINER_ID = intPreferencesKey("trainer_id")
    }
}