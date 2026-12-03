package com.kelompok3.reelog.core

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.kelompok3.reelog.domain.model.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "reelog_session_prefs"
)

class SessionManager(context: Context) {

    private val dataStore = context.applicationContext.sessionDataStore

    val sessionFlow: Flow<UserSession> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            UserSession(
                token = prefs[KEY_AUTH_TOKEN].orEmpty(),
                userId = prefs[KEY_USER_ID] ?: -1,
                userName = prefs[KEY_USER_NAME].orEmpty()
            )
        }

    val authTokenFlow: Flow<String?> = sessionFlow.map { session ->
        session.token.takeIf { it.isNotBlank() }
    }

    suspend fun getAuthToken(): String? = authTokenFlow.firstOrNull()

    suspend fun getUserId(): Int? = sessionFlow.firstOrNull()?.userId?.takeIf { it > 0 }

    suspend fun saveSession(token: String, userId: Int, userName: String) {
        dataStore.edit { prefs ->
            prefs[KEY_AUTH_TOKEN] = token
            prefs[KEY_USER_ID] = userId
            prefs[KEY_USER_NAME] = userName
        }
    }

    suspend fun clearSession() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_AUTH_TOKEN)
            prefs.remove(KEY_USER_ID)
            prefs.remove(KEY_USER_NAME)
        }
    }

    private companion object {
        val KEY_AUTH_TOKEN = stringPreferencesKey("auth_token")
        val KEY_USER_ID = intPreferencesKey("user_id")
        val KEY_USER_NAME = stringPreferencesKey("user_name")
    }
}
