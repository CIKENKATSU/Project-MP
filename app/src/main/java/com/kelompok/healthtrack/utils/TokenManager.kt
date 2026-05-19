package com.kelompok.healthtrack.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.google.gson.Gson
import com.kelompok.healthtrack.data.model.UserProfile
import com.kelompok.healthtrack.data.model.RegisterRequest

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_prefs")

class TokenManager(private val context: Context) {

    companion object {
        private val TOKEN_KEY = stringPreferencesKey("jwt_token")
        private val USER_PROFILE_KEY = stringPreferencesKey("user_profile")
        private val REGISTERED_USER_KEY = stringPreferencesKey("registered_user")
    }

    private val gson = Gson()

    suspend fun saveToken(token: String) {
        context.dataStore.edit { preferences ->
            preferences[TOKEN_KEY] = token
        }
    }

    suspend fun getToken(): String? {
        return context.dataStore.data.map { preferences ->
            preferences[TOKEN_KEY]
        }.let { flow ->
            // In a real app, you might want a more robust way to get a single value
            // But for simplicity in ViewModel init:
            null 
        }
    }

    val tokenFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[TOKEN_KEY]
    }

    suspend fun clearToken() {
        context.dataStore.edit { preferences ->
            preferences.remove(TOKEN_KEY)
        }
    }

    // Menyimpan profil pengguna
    suspend fun saveUserProfile(userProfile: UserProfile) {
        context.dataStore.edit { preferences ->
            preferences[USER_PROFILE_KEY] = gson.toJson(userProfile)
        }
    }

    // Mendapatkan profil pengguna yang tersimpan
    val userProfileFlow: Flow<UserProfile?> = context.dataStore.data.map { preferences ->
        val profileJson = preferences[USER_PROFILE_KEY]
        if (profileJson != null) {
            try {
                gson.fromJson(profileJson, UserProfile::class.java)
            } catch (e: Exception) {
                null
            }
        } else {
            null
        }
    }

    // Menyimpan data registrasi pengguna
    suspend fun saveRegisteredUser(user: RegisterRequest) {
        context.dataStore.edit { preferences ->
            preferences[REGISTERED_USER_KEY] = gson.toJson(user)
        }
    }

    // Mendapatkan data registrasi pengguna yang tersimpan
    val registeredUserFlow: Flow<RegisterRequest?> = context.dataStore.data.map { preferences ->
        val userJson = preferences[REGISTERED_USER_KEY]
        if (userJson != null) {
            try {
                gson.fromJson(userJson, RegisterRequest::class.java)
            } catch (e: Exception) {
                null
            }
        } else {
            null
        }
    }

    suspend fun clearUserData() {
        context.dataStore.edit { preferences ->
            preferences.remove(USER_PROFILE_KEY)
            preferences.remove(REGISTERED_USER_KEY)
        }
    }
}
