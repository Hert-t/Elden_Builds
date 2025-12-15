package com.example.eldenbuilds.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.eldenbuilds.Toolbar
import com.example.eldenbuilds.model.Build
import com.example.eldenbuilds.ui.components.FavoriteItemCard

data object FavList : Screen("fav_list")

@Composable
fun FavListScreen(
    navController: NavController,
    builds: SnapshotStateList<Build>
) {
    val favoriteBuilds = builds.filter { it.isFavorite }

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
                        onRemoveFavorite = { build.isFavorite = false } // Acción de eliminar
                    )
                }
            }
        }
    }
}
