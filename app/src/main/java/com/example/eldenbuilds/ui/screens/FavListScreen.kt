package com.example.eldenbuilds.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.eldenbuilds.data.BuildRepository
import com.example.eldenbuilds.Toolbar
import com.example.eldenbuilds.model.Build
import com.example.eldenbuilds.ui.components.FavoriteItemCard
import kotlinx.coroutines.launch

data object FavList : Screen("fav_list")

@Composable
fun FavListScreen(
    navController: NavController,
    builds: SnapshotStateList<Build>,
    buildRepository: BuildRepository
) {
    val favoriteBuilds = builds.filter { it.isFavorite }
    val scope = rememberCoroutineScope()

    // Estados para controlar el diálogo de confirmación
    var showDialog by remember { mutableStateOf(false) }
    var buildToRemove by remember { mutableStateOf<Build?>(null) }

    Scaffold(topBar = { Toolbar(navController, "Mis Builds Favoritas") }) { padding ->
        if (favoriteBuilds.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Aún no tienes builds favoritas.", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).padding(horizontal = 8.dp),
                contentPadding = PaddingValues(top = 8.dp)
            ) {
                items(favoriteBuilds) { build ->
                    FavoriteItemCard(
                        build = build,
                        onClick = { navController.navigate(DetailFav.createRoute(build.id)) },
                        onRemoveFavorite = {
                            // Al pulsar, guardamos la build y mostramos el diálogo
                            buildToRemove = build
                            showDialog = true
                        }
                    )
                }
            }
        }
    }

    // Muestra el diálogo si showDialog es true
    if (showDialog) {
        ConfirmationDialog(
            onConfirm = {
                buildToRemove?.let { build ->
                    scope.launch {
                        buildRepository.deleteFavorite(build)
                        build.isFavorite = false
                        showDialog = false
                        buildToRemove = null
                    }
                }
            },
            onDismiss = {
                showDialog = false
                buildToRemove = null
            }
        )
    }
}

@Composable
private fun ConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Eliminar favorito") },
        text = { Text("¿Estás seguro de que quieres eliminar esta build de tus favoritos?") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Aceptar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
