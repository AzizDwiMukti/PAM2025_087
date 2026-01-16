package com.example.toko_kita.session

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SessionManager(private val context: Context) {

    companion object {
        private val KEY_USER_ID = longPreferencesKey("user_id")
        private val KEY_ROLE = stringPreferencesKey("role")
    }

    // ✅ user id (dipakai untuk auto-login)
    val userIdFlow: Flow<Long?> =
        context.dataStore.data.map { prefs ->
            prefs[KEY_USER_ID]
        }

    // ✅ role user (OWNER / EMPLOYEE)
    val roleFlow: Flow<String?> =
        context.dataStore.data.map { prefs ->
            prefs[KEY_ROLE]
        }

    // ✅ helper: apakah user sudah login
    val isLoggedInFlow: Flow<Boolean> =
        userIdFlow.map { it != null }

    // ✅ simpan session saat login
    suspend fun saveSession(userId: Long, role: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_USER_ID] = userId
            prefs[KEY_ROLE] = role
        }
    }

    // ✅ logout
    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
