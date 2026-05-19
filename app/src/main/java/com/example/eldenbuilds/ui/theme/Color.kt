package com.example.eldenbuilds.ui.theme

import androidx.compose.ui.graphics.Color

val PrimaryGolden = Color(0xFFC9890F)
val OnPrimaryDark = Color(0xFFFFFFFF)
val PrimaryContainerDark = Color(0xFF4C3A00)
val BackgroundDark = Color(0xFF1A1A1A)
val SurfaceDark = Color(0xFF2B2B2B)
val OnSurfaceDark = Color(0xFFFFFFFF)
val SecondaryDark = Color(0xFFD3A449)
val ErrorRed = Color(0xFFCF6679)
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

val LightColorScheme = androidx.compose.material3.lightColorScheme(
    primary = PrimaryGolden,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE08A),
    background = Color(0xFFFFFBF2),
    surface = Color(0xFFFFF4D7),
    onSurface = Color(0xFF211A10),
    secondary = Color(0xFF775A16),
    error = BloodRed,
)
