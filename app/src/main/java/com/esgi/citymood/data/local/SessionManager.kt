package com.esgi.citymood.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "citymood_session")

class SessionManager(private val context: Context) {

    private val loggedInUserIdKey = longPreferencesKey("logged_in_user_id")

    val loggedInUserId: Flow<Long?> = context.sessionDataStore.data.map { preferences ->
        preferences[loggedInUserIdKey]
    }

    suspend fun saveSession(userId: Long) {
        context.sessionDataStore.edit { preferences ->
            preferences[loggedInUserIdKey] = userId
        }
    }

    suspend fun clearSession() {
        context.sessionDataStore.edit { preferences ->
            preferences.remove(loggedInUserIdKey)
        }
    }
}
