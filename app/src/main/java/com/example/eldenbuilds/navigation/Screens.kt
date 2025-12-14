package com.example.eldenbuilds.navigation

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
import androidx.compose.material3.Divider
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.eldenbuilds.EpicActionButton
import com.example.eldenbuilds.R
import com.example.eldenbuilds.Toolbar
import com.example.eldenbuilds.AppState
import com.example.eldenbuilds.Build
import com.example.eldenbuilds.Comment
import com.example.eldenbuilds.sampleBuilds
import com.example.eldenbuilds.ui.theme.BloodRed
import com.example.eldenbuilds.ui.theme.RuneBlue
import com.example.eldenbuilds.ui.utils.ScreenSize
import java.text.SimpleDateFormat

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

private val INITIAL_BUILD_ID = sampleBuilds.first().id

@Composable
fun ElemListScreen(
    navController: NavController,
    builds: SnapshotStateList<Build>,
    screenSize: ScreenSize
) {
    val selectedIdState = rememberSaveable { mutableStateOf(sampleBuilds.first().id) }

    if (screenSize == ScreenSize.COMPACT) {

        ElemListScreenCompact(navController, builds)

    } else {

        ElemListScreenMasterDetail(
            builds = builds,
            selectedBuildId = selectedIdState.value,
            onBuildSelected = { buildId -> selectedIdState.value = buildId }
        )
    }
}
@Composable
fun ElemListScreenMasterDetail(
    builds: SnapshotStateList<Build>,
    selectedBuildId: Int,
    onBuildSelected: (Int) -> Unit
) {
    val buildDetail = builds.find { it.id == selectedBuildId } ?: builds.first()

    Scaffold(topBar = { ToolbarMasterDetail("Elden Builds") }) { padding ->
        Row(modifier = Modifier.padding(padding).fillMaxSize()) {

            // PANEL MAESTRO (Lista - 40% del ancho)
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

            // PANEL DETALLE (70% del ancho)
            Column(
                modifier = Modifier
                    .weight(0.6f)
                    .fillMaxHeight()
                    .padding(horizontal = 16.dp)
            ) {
                // El contenido del detalle (DetailItemScreen) se integra directamente aquí
                DetailItemContent(build = buildDetail, isMasterDetail = true)
            }
        }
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

@Composable
fun BuildItemCardMaster(
    build: Build,
    isSelected: Boolean,
    onClick: () -> Unit,
    onFavoriteToggle: () -> Unit
) {
    val cardColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(if (isSelected) 4.dp else 1.dp)
    ) {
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
    val build = builds.find { it.id == buildId } ?: return

    Scaffold(topBar = { Toolbar(navController, build.name) }) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            DetailItemContent(build = build, isMasterDetail = false)
        }
    }
}
@Composable
fun DetailItemContent(build: Build, isMasterDetail: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = if (isMasterDetail) 0.dp else 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = build.name,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = if (isMasterDetail) 28.sp else 32.sp
            ),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Text(
            text = "Puntuación de Sensatez: ${build.score}/100",
            style = MaterialTheme.typography.titleLarge,
            color = if (build.score >= 80) RuneBlue else MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // ... (Resto de los datos detallados: Arma, Stat, Descripción) ...

        Spacer(modifier = Modifier.height(24.dp))

        // Botón de Favoritos (más discreto en modo detalle si la lista está visible)
        EpicActionButton(
            text = if (build.isFavorite) "ELIMINAR DE FAVORITOS" else "AÑADIR A FAVORITOS",
            onClick = { build.isFavorite = !build.isFavorite },
            modifier = Modifier.height(48.dp) // Un poco más pequeño
        )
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
                    // Tarjeta de favorito con botón de eliminar
                    FavoriteItemCard(
                        build = build,
                        onClick = { navController.navigate(Screen.DetailFav.createRoute(build.id)) },
                        onRemoveFavorite = { build.isFavorite = false }
                    )
                }
            }
        }
    }
}

// Componente de tarjeta de favorito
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f)),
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
                    tint = BloodRed // Usamos el color personalizado para acción de eliminar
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
    val showDialog = remember { mutableStateOf(false) }

    if (build == null) {
        Text("Build no encontrada", modifier = Modifier.padding(16.dp))
        return
    }

    Scaffold(
        topBar = { Toolbar(navController, build.name) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (AppState.isLoggedIn) {
                        showDialog.value = true
                    } else {
                        // En un entorno real, usar Toast o Snackbar para avisar
                        navController.navigate(Screen.Profile.route)
                    }
                },
                containerColor = RuneBlue
            ) {
                Icon(Icons.Filled.AddComment, "Añadir Comentario")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            // Sección de Detalles de la Build (similar a DetailItemScreen)
            Text(
                text = "Puntuación: ${build.score}/100",
                style = MaterialTheme.typography.headlineSmall,
                color = RuneBlue,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Text("Comentarios (${build.comments.size})", style = MaterialTheme.typography.titleMedium)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Lista de Comentarios
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(build.comments) { comment ->
                    CommentItem(comment)
                }
            }
        }
    }

    if (showDialog.value) {
        CommentDialog(
            onDismiss = { showDialog.value = false },
            onConfirm = { newComment ->
                build.comments.add(newComment)
                showDialog.value = false
            }
        )
    }
}

@SuppressLint("SimpleDateFormat")
@Composable
fun CommentItem(comment: Comment) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = comment.userId,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(text = comment.content, style = MaterialTheme.typography.bodySmall)
        Text(
            text = SimpleDateFormat("dd/MM/yy").format(comment.timestamp).toString(),
            style = MaterialTheme.typography.labelSmall,
            color = Color.Gray
        )
    }
}

// Implementación mínima del diálogo de comentario
@Composable
fun CommentDialog(onDismiss: () -> Unit, onConfirm: (Comment) -> Unit) {
    val commentText = remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Añadir Comentario") },
        text = {
            OutlinedTextField(
                value = commentText.value,
                onValueChange = { commentText.value = it },
                label = { Text("Tu comentario") }
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val newComment = Comment(
                        id = (0..99999).random(),
                        userId = AppState.userName,
                        content = commentText.value
                    )
                    onConfirm(newComment)
                },
                enabled = commentText.value.isNotBlank()
            ) {
                Text("Publicar")
            }
        }
    )
}

@Composable
fun ProfileScreen(navController: NavController) {
    val isLoggedIn = remember { mutableStateOf(AppState.isLoggedIn) }
    val userName = remember { mutableStateOf(AppState.userName) }

    Scaffold(topBar = { Toolbar(navController, "Mi Perfil") }) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(32.dp)
                .fillMaxWidth(),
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
                text = if (isLoggedIn.value) userName.value else "Inicia Sesión para Comentar",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(32.dp))

            EpicActionButton(
                text = if (isLoggedIn.value) "CERRAR SESIÓN" else "INICIAR SESIÓN",
                onClick = {
                    isLoggedIn.value = !isLoggedIn.value
                    if (isLoggedIn.value) {
                        userName.value = "Tarnished_Pro" // Simulación de login
                    } else {
                        userName.value = "Invasor Anónimo"
                    }
                    AppState.isLoggedIn = isLoggedIn.value
                    AppState.userName = userName.value
                }
            )
        }
    }
}

@Composable
fun AboutScreen(navController: NavController) {
    Scaffold(topBar = { Toolbar(navController, "Acerca de Elden Builds") }) { padding ->
        // Este contenido ya lo tienes en tu función Greeting, se reubica aquí.
        LazyColumn(
            modifier = Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text("Temática", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Aplicación que es una red social para un juego",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            item { HorizontalDivider() }
            item {
                Text("Descripción", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Es una aplicación la cual pones tu build del elden ring (Armas y estadísticas) y en base a ello da una puntuación para saber si tiene sentido la build. También la app publica tu build al público para que la gente pueda verla y comentar cómo mejorarla.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            item { Divider() }
            item {
                Text("Versión de la app", style = MaterialTheme.typography.titleLarge)
                Text("Elden Builds 0.1", style = MaterialTheme.typography.bodyLarge)
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
            item {
            }
        }
    }
}