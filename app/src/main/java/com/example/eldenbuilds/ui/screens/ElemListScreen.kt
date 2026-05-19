package com.example.eldenbuilds.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import android.widget.Toast
import com.example.eldenbuilds.data.BuildRepository
import com.example.eldenbuilds.data.UserSettings
import com.example.eldenbuilds.Toolbar
import com.example.eldenbuilds.model.AppState
import com.example.eldenbuilds.model.Build
import com.example.eldenbuilds.ui.components.BuildItemCard
import com.example.eldenbuilds.ui.components.BuildItemCardMaster
import com.example.eldenbuilds.ui.components.CommentDialog
import com.example.eldenbuilds.ui.components.CommentItem
import com.example.eldenbuilds.ui.components.ToolbarMasterDetail
import com.example.eldenbuilds.ui.theme.RuneBlue
import com.example.eldenbuilds.ui.utils.ScreenSize
import kotlinx.coroutines.launch

data object ElemList : Screen("elem_list")

@Composable
fun ElemListScreen(
    navController: NavController,
    builds: SnapshotStateList<Build>,
    screenSize: ScreenSize,
    buildRepository: BuildRepository
) {
    // --- INICIO DE LÓGICA DE BÚSQUEDA ---
    var searchQuery by rememberSaveable { mutableStateOf("") }

    // Filtra la lista de builds según el texto de búsqueda (ignora mayúsculas/minúsculas)
    val filteredBuilds = remember(searchQuery, builds) {
        if (searchQuery.isBlank()) {
            builds
        } else {
            builds.filter { build ->
                // <<--- CAMBIO REALIZADO AQUÍ ---<<
                build.name.startsWith(searchQuery, ignoreCase = true)
            }
        }
    }
    // --- FIN DE LÓGICA DE BÚSQUEDA ---

    val initialId = filteredBuilds.firstOrNull()?.id ?: 0
    val selectedIdState = rememberSaveable { mutableIntStateOf(initialId) }

    if (builds.isEmpty() && screenSize != ScreenSize.COMPACT) {
        Scaffold(topBar = { ToolbarMasterDetail("Elden Builds") }) { padding ->
            Box(Modifier
                .padding(padding)
                .fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No hay Builds disponibles.")
            }
        }
        return
    }

    if (screenSize == ScreenSize.COMPACT) {
        // Pasamos la lista filtrada y los callbacks para la búsqueda
        ElemListScreenCompact(
            navController = navController,
            builds = filteredBuilds,
            searchQuery = searchQuery,
            onSearchQueryChange = { newQuery -> searchQuery = newQuery },
            buildRepository = buildRepository
        )
    } else {
        // Pasamos la lista filtrada y los callbacks para la búsqueda a la vista Master-Detail
        ElemListScreenMasterDetail(
            builds = filteredBuilds,
            searchQuery = searchQuery,
            onSearchQueryChange = { newQuery -> searchQuery = newQuery },
            selectedBuildId = selectedIdState.intValue,
            onBuildSelected = { buildId -> selectedIdState.intValue = buildId },
            buildRepository = buildRepository
        )
    }
}

@Composable
fun ElemListScreenCompact(
    navController: NavController,
    builds: List<Build>, // Se cambia a List para aceptar la lista filtrada
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    buildRepository: BuildRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Scaffold(topBar = { Toolbar(navController, "Lista de Builds") }) { padding ->
        // Usamos una Column para apilar la barra de búsqueda y la lista
        Column(modifier = Modifier.padding(padding)) {
            // --- INICIO DE LA BARRA DE BÚSQUEDA ---
            TextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                placeholder = { Text("Buscar build por nombre...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Icono de búsqueda") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Limpiar búsqueda")
                        }
                    }
                },
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = MaterialTheme.shapes.extraLarge
            )
            // --- FIN DE LA BARRA DE BÚSQUEDA ---

            if (builds.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (searchQuery.isBlank()) "No hay builds disponibles."
                        else "No se encontraron resultados."
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 8.dp)
                ) {
                    items(builds) { build ->
                        BuildItemCard(
                            build = build,
                            onClick = { navController.navigate(DetailItem.createRoute(build.id)) },
                            onFavoriteToggle = {
                                scope.launch {
                                    if (build.isFavorite) {
                                        Toast.makeText(context, "Esta build ya esta guardada como favorita.", Toast.LENGTH_SHORT).show()
                                    } else if (buildRepository.saveFavorite(build)) {
                                        build.isFavorite = true
                                        Toast.makeText(context, "Build guardada en favoritos.", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ElemListScreenMasterDetail(
    builds: List<Build>, // <<-- CORREGIDO: Acepta List<Build>
    searchQuery: String, // <<-- NUEVO
    onSearchQueryChange: (String) -> Unit, // <<-- NUEVO
    selectedBuildId: Int,
    onBuildSelected: (Int) -> Unit,
    buildRepository: BuildRepository
) {
    val buildDetail = builds.find { it.id == selectedBuildId } ?: builds.firstOrNull()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val saveFavorite: (Build) -> Unit = { build ->
        scope.launch {
            if (build.isFavorite) {
                Toast.makeText(context, "Esta build ya esta guardada como favorita.", Toast.LENGTH_SHORT).show()
            } else if (buildRepository.saveFavorite(build)) {
                build.isFavorite = true
                Toast.makeText(context, "Build guardada en favoritos.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(topBar = { ToolbarMasterDetail("Elden Builds") }) { padding ->
        Row(modifier = Modifier
            .padding(padding)
            .fillMaxSize()) {
            // --- Columna Izquierda (Lista) ---
            Column(
                modifier = Modifier
                    .weight(0.4f)
                    .fillMaxHeight()
                    .border(1.dp, Color.Gray.copy(alpha = 0.5f))
            ) {
                // --- INICIO BARRA DE BÚSQUEDA MASTER-DETAIL ---
                TextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    placeholder = { Text("Buscar...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Icono de búsqueda") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Limpiar búsqueda")
                            }
                        }
                    },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    shape = MaterialTheme.shapes.medium
                )

                LazyColumn(
                    contentPadding = PaddingValues(8.dp)
                ) {
                    items(builds) { build ->
                        BuildItemCardMaster(
                            build = build,
                            isSelected = build.id == selectedBuildId,
                            onClick = { onBuildSelected(build.id) },
                            onFavoriteToggle = { saveFavorite(build) }
                        )
                    }
                }
            }

            // --- Columna Derecha (Detalle) ---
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
                        onFavoriteToggle = { saveFavorite(buildDetail) }
                    )
                } else {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            if(searchQuery.isBlank()) "Selecciona una Build de la lista."
                            else "No se encontraron resultados."
                        )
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
    builds: SnapshotStateList<Build>,
    buildRepository: BuildRepository,
    userSettings: UserSettings
) {
    val build = builds.find { it.id == buildId }
    var showDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    if (build == null) {
        Scaffold(topBar = { Toolbar(navController, "Error") }) { padding ->
            Box(Modifier
                .padding(padding)
                .fillMaxSize(), contentAlignment = Alignment.Center) {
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
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            item {
                Text(
                    text = build.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                )
                Text(
                    text = "Puntuacion: ${build.score}/100",
                    style = MaterialTheme.typography.headlineSmall,
                    color = RuneBlue,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Text("Arma Principal: ${build.mainWeapon}", style = MaterialTheme.typography.bodyLarge)
                Text("Estadistica Principal: ${build.mainStat}", style = MaterialTheme.typography.bodyLarge)
                Text("Categoria: ${build.category}", style = MaterialTheme.typography.bodyLarge)
                Text("Peso: ${build.weight ?: "Sin datos"}", style = MaterialTheme.typography.bodyLarge)
                Text("Ataque: ${build.attackPower}", style = MaterialTheme.typography.bodyLarge)

                Text(
                    text = "Descripcion:",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
                )
                Text(
                    text = build.description,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                Text("Comentarios (${build.comments.size})", style = MaterialTheme.typography.titleMedium)
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                if (build.comments.isEmpty()) {
                    Text(
                        text = "No hay comentarios todavia.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
            items(build.comments) { comment ->
                CommentItem(comment)
            }
        }
    }
    if (showDialog) {
        CommentDialog(
            onDismiss = { showDialog = false },
            onConfirm = { commentContent ->
                scope.launch {
                    val newComment = buildRepository.addComment(
                        build = build,
                        userName = userSettings.userName,
                        content = commentContent.trim()
                    )
                    build.comments.add(0, newComment)
                    showDialog = false
                }
            }
        )
    }
}
