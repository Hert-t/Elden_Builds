package com.example.eldenbuilds.model
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.example.eldenbuilds.R
data class Build(
    val id: Int,
    val name: String,
    val description: Int,
    val score: Int,
    val mainWeapon: String,
    val mainStat: Int,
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
        description = R.string.build_magia_desc,
        score = 92,
        mainWeapon = "Carian Regal Scepter",
        mainStat = R.string.stat_int,
    ),
    Build(
        id = 2,
        name = "Sangre de Samurai",
        description = R.string.build_samurai_desc,
        score = 85,
        mainWeapon = "Rivers of Blood",
        mainStat = R.string.stat_dex_arc,
    ),
    Build(
        id = 3,
        name = "Fuerza Pura Colosal",
        description = R.string.build_fuerza_desc,
        score = 78,
        mainWeapon = "Greatsword",
        mainStat = R.string.stat_str,
    )
)

object AppState {
    var isLoggedIn: Boolean = false
    var userName: String = "Invasor Anónimo"
}