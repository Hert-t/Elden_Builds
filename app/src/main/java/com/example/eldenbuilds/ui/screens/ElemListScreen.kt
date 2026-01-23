package com.example.eldenbuilds.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.eldenbuilds.Toolbar
import com.example.eldenbuilds.model.Build
import com.example.eldenbuilds.ui.components.*
import com.example.eldenbuilds.ui.utils.ScreenSize
import com.example.eldenbuilds.R

data object ElemList : Screen("elem_list")

@Composable
fun ElemListScreen(navController: NavController, builds: SnapshotStateList<Build>, screenSize: ScreenSize) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    
    val filteredBuilds = remember(searchQuery, builds) {
        if (searchQuery.isBlank()) builds
        else builds.filter { it.name.startsWith(searchQuery, ignoreCase = true) }
    }

    val initialId = filteredBuilds.firstOrNull()?.id ?: 0
    val selectedIdState = rememberSaveable { mutableIntStateOf(initialId) }

    if (builds.isEmpty() && screenSize != ScreenSize.COMPACT) {
        Scaffold(topBar = { ToolbarMasterDetail(stringResource(R.string.app_name)) }) { padding ->
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.empty_list))
            }
        }
        return
    }

    if (screenSize == ScreenSize.COMPACT) {
        ElemListScreenCompact(
            navController = navController,
            builds = filteredBuilds,
            searchQuery = searchQuery,
            onSearchQueryChange = { searchQuery = it }
        )
    } else {
        ElemListScreenMasterDetail(
            builds = filteredBuilds,
            searchQuery = searchQuery,
            onSearchQueryChange = { searchQuery = it },
            selectedBuildId = selectedIdState.intValue,
            onBuildSelected = { selectedIdState.intValue = it }
        )
    }
}

@Composable
fun ElemListScreenCompact(navController: NavController, builds: List<Build>, searchQuery: String, onSearchQueryChange: (String) -> Unit) {
    Scaffold(topBar = { Toolbar(navController, stringResource(R.string.title_detail_list)) }) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            TextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                placeholder = { Text(stringResource(R.string.search_placeholder)) },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) { Icon(Icons.Default.Clear, null) }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.extraLarge
            )

            if (builds.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(if (searchQuery.isBlank()) stringResource(R.string.empty_list) else stringResource(R.string.no_results))
                }
            } else {
                LazyColumn(modifier = Modifier.padding(horizontal = 8.dp)) {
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
    }
}

@Composable
fun ElemListScreenMasterDetail(builds: List<Build>, searchQuery: String, onSearchQueryChange: (String) -> Unit, selectedBuildId: Int, onBuildSelected: (Int) -> Unit) {
    val buildDetail = builds.find { it.id == selectedBuildId } ?: builds.firstOrNull()

    Scaffold(topBar = { ToolbarMasterDetail(stringResource(R.string.app_name)) }) { padding ->
        Row(modifier = Modifier.padding(padding).fillMaxSize()) {
            Column(modifier = Modifier.weight(0.4f).fillMaxHeight().border(1.dp, Color.Gray.copy(alpha = 0.5f))) {
                TextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    placeholder = { Text(stringResource(R.string.search_placeholder_short)) },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    singleLine = true
                )
                LazyColumn(contentPadding = PaddingValues(8.dp)) {
                    items(builds) { build ->
                        BuildItemCardMaster(
                            build = build,
                            isSelected = build.id == selectedBuildId,
                            onClick = { onBuildSelected(build.id) },
                            onFavoriteToggle = { build.isFavorite = !build.isFavorite }
                        )
                    }
                }
            }
            Column(modifier = Modifier.weight(0.6f).fillMaxHeight().padding(horizontal = 16.dp)) {
                if (buildDetail != null) {
                    DetailItemContent(build = buildDetail, isMasterDetail = true, onFavoriteToggle = { buildDetail.isFavorite = !buildDetail.isFavorite })
                } else {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(if(searchQuery.isBlank()) stringResource(R.string.master_detail_empty) else stringResource(R.string.no_results))
                    }
                }
            }
        }
    }
}