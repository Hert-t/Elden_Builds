package com.example.eldenbuilds.data

import com.example.eldenbuilds.model.Build
import androidx.compose.runtime.mutableStateListOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BuildRepository(
    private val apiClient: EldenApiClient,
    private val database: BuildDatabaseHelper
) {
    suspend fun loadApiBuilds(): List<Build> = withContext(Dispatchers.IO) {
        val favoriteIds = database.getFavoriteIds()
        val commentsByBuild = favoriteIds.associateWith { database.getComments(it) }
        apiClient.fetchWeapons().map { build ->
            build.copy(
                isFavorite = favoriteIds.contains(build.apiId),
                comments = mutableStateListOf<com.example.eldenbuilds.model.Comment>().apply {
                    addAll(commentsByBuild[build.apiId].orEmpty())
                }
            )
        }
    }

    suspend fun loadFavorites(): List<Build> = withContext(Dispatchers.IO) {
        database.getFavoriteBuilds()
    }

    suspend fun saveFavorite(build: Build): Boolean = withContext(Dispatchers.IO) {
        if (database.getFavoriteIds().contains(build.apiId)) {
            false
        } else {
            database.saveFavorite(build)
            true
        }
    }

    suspend fun deleteFavorite(build: Build) = withContext(Dispatchers.IO) {
        database.deleteFavorite(build.apiId)
    }

    suspend fun addComment(build: Build, userName: String, content: String) = withContext(Dispatchers.IO) {
        database.addComment(build.apiId, userName, content)
    }
}
