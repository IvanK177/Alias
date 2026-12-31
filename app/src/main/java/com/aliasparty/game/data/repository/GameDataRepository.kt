package com.aliasparty.game.data.repository

import android.content.Context
import com.aliasparty.game.data.model.GameDatabase
import kotlinx.serialization.json.Json

interface GameDataRepository {
    fun loadGameDatabase(): GameDatabase
}

class AssetGameDataRepository(
    private val context: Context,
    private val fileName: String = GAME_DATA_FILE_NAME
) : GameDataRepository {

    override fun loadGameDatabase(): GameDatabase {
        val jsonText = context.assets.open(fileName).bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        return parseGameDatabase(jsonText)
    }

    companion object {
        const val GAME_DATA_FILE_NAME = "game_data.json"
    }
}

private val gameJson = Json {
    ignoreUnknownKeys = true
}

fun parseGameDatabase(jsonText: String): GameDatabase =
    gameJson.decodeFromString<GameDatabase>(jsonText)
