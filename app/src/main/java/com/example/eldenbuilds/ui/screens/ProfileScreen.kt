package com.example.eldenbuilds.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.eldenbuilds.Toolbar
import com.example.eldenbuilds.model.AppState
import com.example.eldenbuilds.ui.components.EpicActionButton

data object Profile : Screen("profile")
@Composable
fun ProfileScreen(navController: NavController) {
    var isLoggedIn by remember { mutableStateOf(AppState.isLoggedIn) }
    var userName by remember { mutableStateOf(AppState.userName) }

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
                text = if (isLoggedIn) userName else "Inicia Sesión para Comentar",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(32.dp))

            EpicActionButton(
                text = if (isLoggedIn) "CERRAR SESIÓN" else "INICIAR SESIÓN",
                onClick = {
                    if (isLoggedIn) {
                        isLoggedIn = false
                        userName = "Invasor Anónimo"
                    } else {
                        isLoggedIn = true
                        userName = "Tarnished_Pro"
                    }
                    AppState.isLoggedIn = isLoggedIn
                    AppState.userName = userName
                }
            )
        }
    }
}