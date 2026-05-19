package com.example.eldenbuilds.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userDataStore by preferencesDataStore(name = "user_settings")

enum class ThemeMode(val label: String) {
    SYSTEM("Sistema"),
    LIGHT("Claro"),
    DARK("Oscuro")
}

data class UserSettings(
    val userName: String = "Invasor Anonimo",
    val themeMode: ThemeMode = ThemeMode.SYSTEM
)

class UserPreferencesRepository(private val context: Context) {
    private val userNameKey = stringPreferencesKey("user_name")
    private val themeModeKey = stringPreferencesKey("theme_mode")

    val settings: Flow<UserSettings> = context.userDataStore.data.map { preferences ->
        UserSettings(
            userName = preferences[userNameKey] ?: "Invasor Anonimo",
            themeMode = preferences[themeModeKey]?.let { stored ->
                ThemeMode.entries.find { it.name == stored }
            } ?: ThemeMode.SYSTEM
        )
    }

    suspend fun saveUserName(userName: String) {
        context.userDataStore.edit { preferences ->
            preferences[userNameKey] = userName.ifBlank { "Invasor Anonimo" }
        }
    }

    suspend fun saveThemeMode(themeMode: ThemeMode) {
        context.userDataStore.edit { preferences ->
            preferences[themeModeKey] = themeMode.name
        }
    }
}
