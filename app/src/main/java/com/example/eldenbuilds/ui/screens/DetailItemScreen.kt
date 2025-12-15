package com.example.eldenbuilds.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.eldenbuilds.Toolbar
import com.example.eldenbuilds.model.Build
import com.example.eldenbuilds.ui.components.EpicActionButton
import com.example.eldenbuilds.ui.theme.BloodRed
import com.example.eldenbuilds.ui.theme.RuneBlue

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