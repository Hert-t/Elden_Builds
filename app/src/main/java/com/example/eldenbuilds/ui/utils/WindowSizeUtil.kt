package com.example.eldenbuilds.ui.utils

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.activity.ComponentActivity
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi

enum class ScreenSize {
    COMPACT, // Móvil en vertical
    MEDIUM,  // Móvil grande o tablet en vertical
    EXPANDED // Tablet en horizontal o escritorio
}

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun calculateCurrentScreenSize(activity: ComponentActivity): ScreenSize {
    val windowSizeClass = calculateWindowSizeClass(activity = activity)

    return when (windowSizeClass.widthSizeClass) {
        WindowWidthSizeClass.Compact -> ScreenSize.COMPACT
        WindowWidthSizeClass.Medium -> ScreenSize.MEDIUM
        WindowWidthSizeClass.Expanded -> ScreenSize.EXPANDED
        else -> ScreenSize.COMPACT
    }
}