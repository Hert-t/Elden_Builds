package com.example.eldenbuilds.data

import com.example.eldenbuilds.model.Build
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.abs

class EldenApiClient {
    fun fetchWeapons(): List<Build> {
        val url = URL("https://eldenring.fanapis.com/api/weapons?limit=40")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 10000
            readTimeout = 10000
            requestMethod = "GET"
        }

        return connection.inputStream.bufferedReader().use { reader ->
            val root = JSONObject(reader.readText())
            val data = root.getJSONArray("data")
            List(data.length()) { index ->
                val item = data.getJSONObject(index)
                val apiId = item.getString("id")
                val attack = item.optJSONArray("attack")
                val attackSummary = if (attack != null && attack.length() > 0) {
                    (0 until attack.length()).joinToString { attackIndex ->
                        val attackItem = attack.getJSONObject(attackIndex)
                        "${attackItem.optString("name")}: ${attackItem.optInt("amount")}"
                    }
                } else {
                    "Sin datos"
                }
                val required = item.optJSONArray("requiredAttributes")
                val mainStat = if (required != null && required.length() > 0) {
                    (0 until required.length()).joinToString { attrIndex ->
                        val attr = required.getJSONObject(attrIndex)
                        "${attr.optString("name")} ${attr.optInt("amount")}"
                    }
                } else {
                    "Sin requisitos"
                }

                Build(
                    id = abs(apiId.hashCode()),
                    apiId = apiId,
                    name = item.optString("name", "Arma sin nombre"),
                    description = item.optString("description", "Sin descripcion disponible."),
                    score = (item.optDouble("weight", 0.0) * 10).toInt().coerceIn(10, 100),
                    mainWeapon = item.optString("name", "Sin arma"),
                    mainStat = mainStat,
                    category = item.optString("category", "Arma"),
                    weight = item.optDouble("weight", Double.NaN).takeIf { !it.isNaN() },
                    attackPower = attackSummary,
                    imageUrl = item.optString("image").takeIf { it.isNotBlank() }
                )
            }
        }.also {
            connection.disconnect()
        }
    }
}
