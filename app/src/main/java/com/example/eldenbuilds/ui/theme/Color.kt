package com.example.eldenbuilds.ui.theme

import androidx.compose.ui.graphics.Color

val PrimaryGolden = Color(0xFFC9890F) // golden (Primario de la marca)
val OnPrimaryDark = Color(0xFFFFFFFF) // Texto sobre dorado
val PrimaryContainerDark = Color(0xFF4C3A00) // Contenedor primario (un dorado oscuro)
val BackgroundDark = Color(0xFF1A1A1A) // dark_background (Fondo de la app)
val SurfaceDark = Color(0xFF2B2B2B) // Superficie (para tarjetas, etc.)
val OnSurfaceDark = Color(0xFFFFFFFF) // Texto sobre superficie
val SecondaryDark = Color(0xFFD3A449) // Un dorado ligeramente diferente para énfasis
val ErrorRed = Color(0xFFCF6679) // Rojo estándar para errores

// Colores personalizados
val RuneBlue = Color(0xFF0C52A7)
val BloodRed = Color(0xFFA30000)

val DarkColorScheme = androidx.compose.material3.darkColorScheme(
    primary = PrimaryGolden,
    onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryContainerDark,
    background = BackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    secondary = SecondaryDark,
    error = ErrorRed,
)