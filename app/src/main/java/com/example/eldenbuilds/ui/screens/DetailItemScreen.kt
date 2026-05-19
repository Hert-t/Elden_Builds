package com.example.eldenbuilds.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.eldenbuilds.Toolbar
import com.example.eldenbuilds.data.BuildRepository
import com.example.eldenbuilds.model.AppState
import com.example.eldenbuilds.model.Build
import com.example.eldenbuilds.model.Comment
import com.example.eldenbuilds.ui.components.EpicActionButton
import com.example.eldenbuilds.ui.theme.BloodRed
import com.example.eldenbuilds.ui.theme.RuneBlue
import kotlinx.coroutines.launch

data object DetailItem : Screen("detail_item/{buildId}") {
    fun createRoute(buildId: Int) = "detail_item/$buildId"
}

data object DetailFav : Screen("detail_fav/{buildId}") {
    fun createRoute(buildId: Int) = "detail_fav/$buildId"
}

@Composable
fun DetailItemScreenCompact(
    buildId: Int,
    navController: NavController,
    builds: SnapshotStateList<Build>,
    buildRepository: BuildRepository
) {
    val build = builds.find { it.id == buildId }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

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

@Composable
fun DetailItemContent(build: Build, isMasterDetail: Boolean, onFavoriteToggle: () -> Unit) {
    var newComment by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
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
            text = "Puntuacion de Sensatez: ${build.score}/100",
            style = MaterialTheme.typography.titleLarge,
            color = if (build.score >= 80) RuneBlue else BloodRed,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
        Text("Arma Principal: ${build.mainWeapon}", style = MaterialTheme.typography.bodyLarge)
        Text("Estadistica Principal: ${build.mainStat}", style = MaterialTheme.typography.bodyLarge)
        Text("Categoria: ${build.category}", style = MaterialTheme.typography.bodyLarge)
        Text("Peso: ${build.weight ?: "Sin datos"}", style = MaterialTheme.typography.bodyLarge)
        Text("Ataque: ${build.attackPower}", style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Descripcion de la Build:",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(text = build.description, style = MaterialTheme.typography.bodyMedium)

        Spacer(modifier = Modifier.height(24.dp))
        EpicActionButton(
            text = if (build.isFavorite) "YA ESTA EN FAVORITOS" else "ANADIR A FAVORITOS",
            onClick = onFavoriteToggle,
            modifier = Modifier.fillMaxWidth().height(48.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        Text(
            text = "Comentarios",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        OutlinedTextField(
            value = newComment,
            onValueChange = { newComment = it },
            label = { Text("Anade un comentario") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = {
                if (newComment.isNotBlank()) {
                    build.comments.add(
                        Comment(
                            id = (build.comments.maxOfOrNull { it.id } ?: 0) + 1,
                            userId = AppState.userName,
                            content = newComment.trim()
                        )
                    )
                    newComment = ""
                }
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Publicar")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (build.comments.isEmpty()) {
            Text(
                text = "No hay comentarios todavia. Se el primero.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 8.dp)
            )
        } else {
            build.comments.forEach { comment ->
                Column(modifier = Modifier.padding(vertical = 8.dp).fillMaxWidth()) {
                    Text(
                        text = "${comment.userId} - ${java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(java.util.Date(comment.timestamp))}",
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        text = comment.content,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                HorizontalDivider()
            }
        }
    }
}
