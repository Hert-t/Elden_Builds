package com.example.eldenbuilds.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.eldenbuilds.Toolbar
import com.example.eldenbuilds.model.Build
import com.example.eldenbuilds.ui.components.FavoriteItemCard
import com.example.eldenbuilds.R

data object FavList : Screen("fav_list")

@Composable
fun FavListScreen(navController: NavController, builds: SnapshotStateList<Build>) {
    val favoriteBuilds = builds.filter { it.isFavorite }
    var showDialog by remember { mutableStateOf(false) }
    var buildToRemove by remember { mutableStateOf<Build?>(null) }

    Scaffold(topBar = { Toolbar(navController, stringResource(R.string.title_fav_list)) }) { padding ->
        if (favoriteBuilds.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.fav_empty_state), style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding).padding(horizontal = 8.dp)) {
                items(favoriteBuilds) { build ->
                    FavoriteItemCard(
                        build = build,
                        onClick = { navController.navigate(DetailFav.createRoute(build.id)) },
                        onRemoveFavorite = {
                            buildToRemove = build
                            showDialog = true
                        }
                    )
                }
            }
        }
    }

    if (showDialog) {
        ConfirmationDialog(
            onConfirm = {
                buildToRemove?.isFavorite = false
                showDialog = false
                buildToRemove = null
            },
            onDismiss = {
                showDialog = false
                buildToRemove = null
            }
        )
    }
}

@Composable
private fun ConfirmationDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_delete_fav_title)) },
        text = { Text(stringResource(R.string.dialog_delete_fav_text)) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.dialog_accept)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.btn_cancel)) } }
    )
}