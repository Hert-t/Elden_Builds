package com.example.eldenbuilds.model

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList

class Build(
    val id: Int,
    val apiId: String,
    val name: String,
    val description: String,
    val score: Int,
    val mainWeapon: String,
    val mainStat: String,
    val category: String = "Build",
    val weight: Double? = null,
    val attackPower: String = "Sin datos",
    val imageUrl: String? = null,
    isFavorite: Boolean = false,
    val comments: MutableList<Comment> = mutableStateListOf()
) {
    var isFavorite by mutableStateOf(isFavorite)

    fun copy(
        id: Int = this.id,
        apiId: String = this.apiId,
        name: String = this.name,
        description: String = this.description,
        score: Int = this.score,
        mainWeapon: String = this.mainWeapon,
        mainStat: String = this.mainStat,
        category: String = this.category,
        weight: Double? = this.weight,
        attackPower: String = this.attackPower,
        imageUrl: String? = this.imageUrl,
        isFavorite: Boolean = this.isFavorite,
        comments: MutableList<Comment> = this.comments
    ) = Build(
        id = id,
        apiId = apiId,
        name = name,
        description = description,
        score = score,
        mainWeapon = mainWeapon,
        mainStat = mainStat,
        category = category,
        weight = weight,
        attackPower = attackPower,
        imageUrl = imageUrl,
        isFavorite = isFavorite,
        comments = comments
    )
}

data class Comment(
    val id: Int,
    val userId: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)



object AppState {
    var isLoggedIn: Boolean = false
    var userName: String = "Invasor Anonimo"
}
