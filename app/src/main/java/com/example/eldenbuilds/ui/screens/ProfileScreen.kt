package com.example.eldenbuilds.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.eldenbuilds.Toolbar
import com.example.eldenbuilds.model.AppState
import com.example.eldenbuilds.ui.components.EpicActionButton
import com.example.eldenbuilds.R

data object Profile : Screen("profile")

@Composable
fun ProfileScreen(navController: NavController) {
    var isLoggedIn by remember { mutableStateOf(AppState.isLoggedIn) }
    var userName by remember { mutableStateOf(AppState.userName) }

    Scaffold(topBar = { Toolbar(navController, stringResource(R.string.title_profile)) }) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(32.dp).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.AccountCircle, null, modifier = Modifier.size(96.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (isLoggedIn) userName else stringResource(R.string.profile_guest),
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(32.dp))

            EpicActionButton(
                text = stringResource(if (isLoggedIn) R.string.btn_logout else R.string.btn_login),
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