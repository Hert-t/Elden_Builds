package com.example.eldenbuilds.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.eldenbuilds.Toolbar
import com.example.eldenbuilds.data.ThemeMode
import com.example.eldenbuilds.data.UserPreferencesRepository
import com.example.eldenbuilds.data.UserSettings
import com.example.eldenbuilds.model.AppState
import com.example.eldenbuilds.ui.components.EpicActionButton
import kotlinx.coroutines.launch

data object Profile : Screen("profile")

@Composable
fun ProfileScreen(
    navController: NavController,
    userSettings: UserSettings,
    userPreferencesRepository: UserPreferencesRepository
) {
    var userName by remember { mutableStateOf(userSettings.userName) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(userSettings.userName) {
        userName = userSettings.userName
    }

    Scaffold(topBar = { Toolbar(navController, "Mi Perfil") }) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(32.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Filled.AccountCircle,
                contentDescription = "Perfil",
                modifier = Modifier.size(96.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = userSettings.userName,
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = userName,
                onValueChange = { userName = it },
                label = { Text("Nombre de usuario") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Tema de la aplicacion",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.align(Alignment.Start)
            )
            ThemeMode.entries.forEach { mode ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = userSettings.themeMode == mode,
                            onClick = {
                                scope.launch {
                                    userPreferencesRepository.saveThemeMode(mode)
                                }
                            },
                            role = Role.RadioButton
                        )
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = userSettings.themeMode == mode,
                        onClick = {
                            scope.launch {
                                userPreferencesRepository.saveThemeMode(mode)
                            }
                        }
                    )
                    Text(text = mode.label, style = MaterialTheme.typography.bodyLarge)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            EpicActionButton(
                text = "GUARDAR CONFIGURACION",
                onClick = {
                    scope.launch {
                        userPreferencesRepository.saveUserName(userName.trim())
                        AppState.userName = userName.trim().ifBlank { "Invasor Anonimo" }
                        AppState.isLoggedIn = true
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            )
        }
    }
}
