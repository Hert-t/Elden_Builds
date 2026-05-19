package com.example.eldenbuilds.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.compose.runtime.mutableStateListOf
import com.example.eldenbuilds.model.Build
import com.example.eldenbuilds.model.Comment

class BuildDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "elden_builds.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE favorite_builds (
                api_id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                description TEXT NOT NULL,
                score INTEGER NOT NULL,
                main_weapon TEXT NOT NULL,
                main_stat TEXT NOT NULL,
                category TEXT NOT NULL,
                weight REAL,
                attack_power TEXT NOT NULL,
                image_url TEXT
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE comments (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                api_id TEXT NOT NULL,
                user_name TEXT NOT NULL,
                content TEXT NOT NULL,
                timestamp INTEGER NOT NULL,
                FOREIGN KEY(api_id) REFERENCES favorite_builds(api_id) ON DELETE CASCADE
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS comments")
        db.execSQL("DROP TABLE IF EXISTS favorite_builds")
        onCreate(db)
    }

    override fun onConfigure(db: SQLiteDatabase) {
        db.setForeignKeyConstraintsEnabled(true)
    }

    fun getFavoriteIds(): Set<String> = readableDatabase.rawQuery(
        "SELECT api_id FROM favorite_builds",
        null
    ).use { cursor ->
        buildSet {
            while (cursor.moveToNext()) add(cursor.getString(0))
        }
    }

    fun getFavoriteBuilds(): List<Build> = readableDatabase.rawQuery(
        "SELECT api_id, name, description, score, main_weapon, main_stat, category, weight, attack_power, image_url FROM favorite_builds ORDER BY name",
        null
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                val apiId = cursor.getString(0)
                add(
                    Build(
                        id = kotlin.math.abs(apiId.hashCode()),
                        apiId = apiId,
                        name = cursor.getString(1),
                        description = cursor.getString(2),
                        score = cursor.getInt(3),
                        mainWeapon = cursor.getString(4),
                        mainStat = cursor.getString(5),
                        category = cursor.getString(6),
                        weight = if (cursor.isNull(7)) null else cursor.getDouble(7),
                        attackPower = cursor.getString(8),
                        imageUrl = if (cursor.isNull(9)) null else cursor.getString(9),
                        isFavorite = true,
                        comments = mutableStateListOf<Comment>().apply { addAll(getComments(apiId)) }
                    )
                )
            }
        }
    }

    fun saveFavorite(build: Build) {
        val values = ContentValues().apply {
            put("api_id", build.apiId)
            put("name", build.name)
            put("description", build.description)
            put("score", build.score)
            put("main_weapon", build.mainWeapon)
            put("main_stat", build.mainStat)
            put("category", build.category)
            put("weight", build.weight)
            put("attack_power", build.attackPower)
            put("image_url", build.imageUrl)
        }
        writableDatabase.insertWithOnConflict(
            "favorite_builds",
            null,
            values,
            SQLiteDatabase.CONFLICT_IGNORE
        )
    }

    fun deleteFavorite(apiId: String) {
        writableDatabase.delete("favorite_builds", "api_id = ?", arrayOf(apiId))
    }

    fun getComments(apiId: String): List<Comment> = readableDatabase.rawQuery(
        "SELECT id, user_name, content, timestamp FROM comments WHERE api_id = ? ORDER BY timestamp DESC",
        arrayOf(apiId)
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                add(
                    Comment(
                        id = cursor.getInt(0),
                        userId = cursor.getString(1),
                        content = cursor.getString(2),
                        timestamp = cursor.getLong(3)
                    )
                )
            }
        }
    }

    fun addComment(apiId: String, userName: String, content: String): Comment {
        val timestamp = System.currentTimeMillis()
        val values = ContentValues().apply {
            put("api_id", apiId)
            put("user_name", userName)
            put("content", content)
            put("timestamp", timestamp)
        }
        val id = writableDatabase.insert("comments", null, values).toInt()
        return Comment(id = id, userId = userName, content = content, timestamp = timestamp)
    }
}
