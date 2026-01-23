package com.example.eldenbuilds.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.eldenbuilds.Toolbar
import com.example.eldenbuilds.R

data object About : Screen("about")

@Composable
fun AboutScreen(navController: NavController) {
    Scaffold(topBar = { Toolbar(navController, stringResource(R.string.title_about)) }) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(stringResource(R.string.about_thematic_title), style = MaterialTheme.typography.titleLarge)
                Text(
                    stringResource(R.string.about_thematic_desc),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            item { HorizontalDivider() }
            item {
                Text(stringResource(R.string.about_description_title), style = MaterialTheme.typography.titleLarge)
                Text(
                    stringResource(R.string.about_description_desc),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            item { HorizontalDivider() }
            item {
                Text(stringResource(R.string.about_version_title), style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.about_version_val), style = MaterialTheme.typography.bodyLarge)
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}