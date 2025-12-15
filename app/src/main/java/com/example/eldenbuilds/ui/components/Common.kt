package com.example.eldenbuilds.ui.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import com.example.eldenbuilds.R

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