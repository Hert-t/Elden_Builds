package com.example.eldenbuilds.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.eldenbuilds.Toolbar
import com.example.eldenbuilds.model.AppState
import com.example.eldenbuilds.model.Build
import com.example.eldenbuilds.model.Comment
import com.example.eldenbuilds.ui.components.BuildItemCard
import com.example.eldenbuilds.ui.components.BuildItemCardMaster
import com.example.eldenbuilds.ui.components.CommentDialog
import com.example.eldenbuilds.ui.components.CommentItem
import com.example.eldenbuilds.ui.components.ToolbarMasterDetail
import com.example.eldenbuilds.ui.theme.RuneBlue
import com.example.eldenbuilds.ui.utils.ScreenSize
import java.util.Date

data object ElemList : Screen("elem_list")

@Composable
fun ElemListScreen(
    navController: NavController,
    builds: SnapshotStateList<Build>,
    screenSize: ScreenSize
) {
    val initialId = builds.firstOrNull()?.id ?: 0
    val selectedIdState = rememberSaveable { mutableIntStateOf(initialId) }
    if (builds.isEmpty() && screenSize != ScreenSize.COMPACT) {
        Scaffold(topBar = { ToolbarMasterDetail("Elden Builds") }) { padding ->
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No hay Builds disponibles.")
            }
        }
        return
    }

    if (screenSize == ScreenSize.COMPACT) {
        ElemListScreenCompact(navController, builds)
    } else {
        ElemListScreenMasterDetail(
            builds = builds,
            selectedBuildId = selectedIdState.intValue,
            onBuildSelected = { buildId -> selectedIdState.intValue = buildId }
        )
    }
}
@Composable
fun ElemListScreenCompact(
    navController: NavController,
    builds: SnapshotStateList<Build>
) {
    Scaffold(topBar = { Toolbar(navController, "Lista de Builds") }) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).padding(horizontal = 8.dp),
            contentPadding = PaddingValues(top = 8.dp)
        ) {
            items(builds) { build ->
                BuildItemCard(
                    build = build,
                    onClick = { navController.navigate(DetailItem.createRoute(build.id)) },
                    onFavoriteToggle = { build.isFavorite = !build.isFavorite }
                )
            }
        }
    }
}
@Composable
fun ElemListScreenMasterDetail(
    builds: SnapshotStateList<Build>,
    selectedBuildId: Int,
    onBuildSelected: (Int) -> Unit
) {
    val buildDetail = builds.find { it.id == selectedBuildId } ?: builds.firstOrNull()

    Scaffold(topBar = { ToolbarMasterDetail("Elden Builds") }) { padding ->
        Row(modifier = Modifier.padding(padding).fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .weight(0.4f)
                    .fillMaxHeight()
                    .border(1.dp, Color.Gray.copy(alpha = 0.5f)),
                contentPadding = PaddingValues(8.dp)
            ) {
                items(builds) { build ->
                    BuildItemCardMaster(
                        build = build,
                        isSelected = build.id == selectedBuildId,
                        onClick = { onBuildSelected(build.id) },
                        onFavoriteToggle = { build.isFavorite = !build.isFavorite }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(0.6f)
                    .fillMaxHeight()
                    .padding(horizontal = 16.dp)
            ) {

                if (buildDetail != null) {
                    DetailItemContent(
                        build = buildDetail,
                        isMasterDetail = true,
                        onFavoriteToggle = { buildDetail.isFavorite = !buildDetail.isFavorite }
                    )
                } else {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Selecciona una Build de la lista.")
                    }
                }
            }
        }
    }
}

@Composable
fun DetailFavScreen(
    buildId: Int,
    navController: NavController,
    builds: SnapshotStateList<Build>
) {
    val build = builds.find { it.id == buildId }
    var showDialog by remember { mutableStateOf(false) }

    if (build == null) {
        Scaffold(topBar = { Toolbar(navController, "Error") }) { padding ->
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Build favorita no encontrada.", color = MaterialTheme.colorScheme.error)
            }
        }
        return
    }

    Scaffold(
        topBar = { Toolbar(navController, build.name) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (AppState.isLoggedIn) {
                        showDialog = true
                    } else {
                        navController.navigate(Profile.route)
                    }
                },
                containerColor = RuneBlue
            ) {
                Icon(Icons.Filled.AddComment, "Añadir Comentario")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
                .fillMaxSize()
        ) {
            Text(
                text = "Puntuación: ${build.score}/100",
                style = MaterialTheme.typography.headlineSmall,
                color = RuneBlue,
                modifier = Modifier.padding(top = 16.dp, bottom = 16.dp)
            )
            Text("Comentarios (${build.comments.size})", style = MaterialTheme.typography.titleMedium)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(build.comments) { comment ->
                    CommentItem(comment)
                }
            }
        }
    }

    if (showDialog) {
        CommentDialog(
            onDismiss = { showDialog = false },
            onConfirm = { commentContent ->
                val newComment = Comment(
                    id = (0..99999).random(),
                    userId = AppState.userName,
                    content = commentContent,
                    timestamp = Date().time
                )
                build.comments.add(newComment)
                showDialog = false
            }
        )
    }
}