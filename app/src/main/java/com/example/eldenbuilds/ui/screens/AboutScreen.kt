package com.example.eldenbuilds.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.eldenbuilds.Toolbar

data object About : Screen("about")
@Composable
fun AboutScreen(navController: NavController) {
    Scaffold(topBar = { Toolbar(navController, "Acerca de Elden Builds") }) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text("Temática", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Aplicación que es una red social para builds del juego Elden Ring.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            item { HorizontalDivider() }
            item {
                Text("Descripción", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Es una aplicación en la cual puedes publicar tu Build (armas y estadísticas). La aplicación calcula una 'Puntuación de Sensatez' y la publica para que otros usuarios puedan comentarla y sugerir mejoras.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            item { HorizontalDivider() }
            item {
                Text("Versión de la App", style = MaterialTheme.typography.titleLarge)
                Text("Elden Builds 1.0 (Compose)", style = MaterialTheme.typography.bodyLarge)
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}