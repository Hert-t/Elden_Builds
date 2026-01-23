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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.eldenbuilds.Toolbar
import com.example.eldenbuilds.model.AppState
import com.example.eldenbuilds.model.Build
import com.example.eldenbuilds.model.Comment
import com.example.eldenbuilds.ui.components.EpicActionButton
import com.example.eldenbuilds.ui.theme.BloodRed
import com.example.eldenbuilds.ui.theme.RuneBlue
import com.example.eldenbuilds.R
import java.text.SimpleDateFormat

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
    var showDialog by remember { mutableStateOf(false) }

    if (build == null) {
        Scaffold(topBar = { Toolbar(navController, stringResource(R.string.title_error)) }) { padding ->
            Box(Modifier
                .padding(padding)
                .fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.build_not_found), color = MaterialTheme.colorScheme.error)
            }
        }
        return
    }

    Scaffold(topBar = { Toolbar(navController, build.name) }) { padding ->
        Column(modifier = Modifier
            .padding(padding)
            .fillMaxSize()) {
            DetailItemContent(
                build = build,
                isMasterDetail = false,
                onFavoriteToggle = {
                    if (build.isFavorite) {
                        showDialog = true
                    } else {
                        build.isFavorite = true
                    }
                }
            )
        }
    }

    if (showDialog) {
        ConfirmationDialog(
            onConfirm = {
                build.isFavorite = false
                showDialog = false
            },
            onDismiss = {
                showDialog = false
            }
        )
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
            text = "${stringResource(R.string.label_sensatez)}: ${build.score}/100",
            style = MaterialTheme.typography.titleLarge,
            color = if (build.score >= 80) RuneBlue else BloodRed,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
        Text(
            text = "${stringResource(R.string.label_main_weapon)}: ${build.mainWeapon}",
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            text = "${stringResource(R.string.label_main_stat)}: ${stringResource(build.mainStat) }",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.label_description),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = stringResource(build.description),
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(24.dp))
        EpicActionButton(
            text = stringResource(if (build.isFavorite) R.string.btn_remove_fav else R.string.btn_add_fav),
            onClick = onFavoriteToggle ,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        Text(
            text = stringResource(R.string.comments_header),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        OutlinedTextField(
            value = newComment,
            onValueChange = { newComment = it },
            label = { Text(stringResource(R.string.comment_placeholder)) },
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
            Text(stringResource(R.string.btn_publish))
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (build.comments.isEmpty()) {
            Text(
                text = stringResource(R.string.comment_empty_state),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(vertical = 8.dp)
            )
        } else {
            build.comments.forEach { comment ->
                Column(modifier = Modifier.padding(vertical = 8.dp).fillMaxWidth()) {
                    Text(
                        text = "${comment.userId} - ${SimpleDateFormat("dd/MM/yyyy HH:mm").format(java.util.Date(comment.timestamp))}",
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

@Composable
private fun ConfirmationDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_delete_fav_title)) },
        text = { Text(stringResource(R.string.dialog_delete_fav_text)) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.dialog_accept)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.btn_cancel)) }
        }
    )
}