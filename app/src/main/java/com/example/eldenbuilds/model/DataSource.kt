package com.example.eldenbuilds.model
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList

data class Build(
    val id: Int,
    val name: String,
    val description: String,
    val score: Int,
    val mainWeapon: String,
    val mainStat: String,
    var isFavorite: Boolean = false,
    val comments: MutableList<Comment> = mutableStateListOf()

)


data class Comment(
    val id: Int,
    val userId: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)


val sampleBuilds: SnapshotStateList<Build> = mutableStateListOf(
    Build(
        id = 1,
        name = "Magia Glintstone",
        description = "Build enfocada en Inteligencia para hechizos de cristal. Usa el bastón de Carian Regal Scepter.",
        score = 92,
        mainWeapon = "Carian Regal Scepter",
        mainStat = "Inteligencia",
    ),
    Build(
        id = 2,
        name = "Sangre de Samurai",
        description = "Uso intensivo de la Katana Rivers of Blood para causar daño por hemorragia. Requiere destreza y arcana.",
        score = 85,
        mainWeapon = "Rivers of Blood",
        mainStat = "Destreza/Arcana",
    ),
    Build(
        id = 3,
        name = "Fuerza Pura Colosal",
        description = "Build pesada con el Colossal Greatsword. Mucha resistencia y fuerza. Lento pero demoledor.",
        score = 78,
        mainWeapon = "Greatsword",
        mainStat = "Fuerza",
    )
)

object AppState {
    var isLoggedIn: Boolean = false
    var userName: String = "Invasor Anónimo"
}