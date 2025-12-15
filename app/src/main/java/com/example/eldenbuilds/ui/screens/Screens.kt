package com.example.eldenbuilds.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.eldenbuilds.ui.components.EpicActionButton
import com.example.eldenbuilds.R
import com.example.eldenbuilds.Toolbar
import com.example.eldenbuilds.model.AppState
import com.example.eldenbuilds.model.Build
import com.example.eldenbuilds.ui.components.BuildItemCardMaster
import com.example.eldenbuilds.model.Comment
import com.example.eldenbuilds.ui.theme.BloodRed
import com.example.eldenbuilds.ui.theme.RuneBlue
import com.example.eldenbuilds.ui.utils.ScreenSize
import java.text.SimpleDateFormat
import java.util.Date
sealed class Screen(val route: String) {
    data object ElemList : Screen("elem_list")
    data object DetailItem : Screen("detail_item/{buildId}") {
        fun createRoute(buildId: Int) = "detail_item/$buildId"
    }
    data object FavList : Screen("fav_list")
    data object DetailFav : Screen("detail_fav/{buildId}") {
        fun createRoute(buildId: Int) = "detail_fav/$buildId"
    }
    data object Profile : Screen("profile")
    data object About : Screen("about")
}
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
                    onClick = { navController.navigate(Screen.DetailItem.createRoute(build.id)) },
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
fun BuildItemCard(
    build: Build,
    onClick: () -> Unit,
    onFavoriteToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = build.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Stat principal: ${build.mainStat}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            IconButton(onClick = onFavoriteToggle) {
                Icon(
                    imageVector = if (build.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = "Favorito",
                    tint = if (build.isFavorite) MaterialTheme.colorScheme.primary else Color.Gray
                )
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolbarMasterDetail(title: String) {
    TopAppBar(
        title = { Text(title, color = colorResource(id = R.color.golden)) },
        actions = {
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = colorResource(id = R.color.black)
        )
    )
}
@Composable
fun DetailItemScreenCompact(
    buildId: Int,
    navController: NavController,
    builds: SnapshotStateList<Build>
) {
    val build = builds.find { it.id == buildId }

    if (build == null) {
        Scaffold(topBar = { Toolbar(navController, "Error") }) { padding ->
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Build no encontrada o eliminada.", color = MaterialTheme.colorScheme.error)
            }
        }
        return
    }

    Scaffold(topBar = { Toolbar(navController, build.name) }) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            DetailItemContent(
                build = build,
                isMasterDetail = false,
                onFavoriteToggle = { build.isFavorite = !build.isFavorite }
            )
        }
    }
}
@Composable
fun DetailItemContent(build: Build, isMasterDetail: Boolean, onFavoriteToggle: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .padding(top = if (isMasterDetail) 0.dp else 0.dp)
            .verticalScroll(rememberScrollState())
    ) {
        if (!isMasterDetail) {
            Text(
                text = build.name,
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 32.sp),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        Text(
            text = "Puntuación de Sensatez: ${build.score}/100",
            style = MaterialTheme.typography.titleLarge,
            color = if (build.score >= 80) RuneBlue else BloodRed,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
        Text(
            text = "Arma Principal: ${build.mainWeapon}",
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            text = "Estadística Principal: ${build.mainStat}",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Descripción de la Build:",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = build.description,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(24.dp))
        EpicActionButton(
            text = if (build.isFavorite) "ELIMINAR DE FAVORITOS" else "AÑADIR A FAVORITOS",
            onClick = onFavoriteToggle,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
    }
}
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
                        onClick = { navController.navigate(Screen.DetailFav.createRoute(build.id)) },
                        onRemoveFavorite = { build.isFavorite = false } // Acción de eliminar
                    )
                }
            }
        }
    }
}
@Composable
fun FavoriteItemCard(
    build: Build,
    onClick: () -> Unit,
    onRemoveFavorite: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = build.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Puntuación: ${build.score}/100",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            IconButton(onClick = onRemoveFavorite) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Eliminar de Favoritos",
                    tint = BloodRed
                )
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
                        navController.navigate(Screen.Profile.route)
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

@SuppressLint("SimpleDateFormat")
@Composable
fun CommentItem(comment: Comment) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = comment.userId,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = SimpleDateFormat("dd/MM/yy").format(comment.timestamp), // Se eliminó .toString()
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray
            )
        }
        Text(text = comment.content, style = MaterialTheme.typography.bodyMedium)
        HorizontalDivider(modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
fun CommentDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var commentText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Añadir Comentario") },
        text = {
            OutlinedTextField(
                value = commentText,
                onValueChange = { commentText = it },
                label = { Text("Tu comentario") },
                maxLines = 4,
                modifier = Modifier
                    .height(120.dp)
                    .fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(commentText)
                },
                enabled = commentText.isNotBlank()
            ) {
                Text("Publicar")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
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