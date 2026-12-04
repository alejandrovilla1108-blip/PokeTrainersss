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

// Guarda, lee y borra el token y el id del entrenador
class TokenManager(context: Context) {
    private val appContext = context.applicationContext

    // Token de la sesión (se actualiza solo cuando cambia)
    val token: Flow<String?> = appContext.dataStore.data.map { prefs ->
        prefs[TOKEN]
    }

    // Id del entrenador que inició sesión
    val trainerId: Flow<Int?> = appContext.dataStore.data.map { prefs ->
        prefs[TRAINER_ID]
    }

    // Guarda el token y el id después de iniciar sesión o registrarse
    suspend fun save(token: String, trainerId: Int) {
        appContext.dataStore.edit { prefs ->
            prefs[TOKEN] = token
            prefs[TRAINER_ID] = trainerId
        }
    }

    // Borra toda la sesión (cerrar sesión, cuenta eliminada o token vencido)
    suspend fun clear() {
        appContext.dataStore.edit { prefs ->
            prefs.clear()
        }
    }

    // Se guardan los datos said
    private companion object {
        val TOKEN = stringPreferencesKey("access_token")
        val TRAINER_ID = intPreferencesKey("trainer_id")
    }
}