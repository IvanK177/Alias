package com.aliasparty.game.data.repository

import android.content.Context
import com.aliasparty.game.data.model.MatchHistoryEntry
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

interface MatchHistoryRepository {
    fun loadHistory(): List<MatchHistoryEntry>
    fun saveHistory(entries: List<MatchHistoryEntry>)

    companion object {
        const val MAX_HISTORY_ENTRIES = 100
    }
}

class InMemoryMatchHistoryRepository(
    initial: List<MatchHistoryEntry> = emptyList()
) : MatchHistoryRepository {
    private var items: List<MatchHistoryEntry> = initial.take(MatchHistoryRepository.MAX_HISTORY_ENTRIES)

    override fun loadHistory(): List<MatchHistoryEntry> = items

    override fun saveHistory(entries: List<MatchHistoryEntry>) {
        items = entries.take(MatchHistoryRepository.MAX_HISTORY_ENTRIES)
    }
}

class FileMatchHistoryRepository(
    context: Context,
    private val fileName: String = HISTORY_FILE_NAME
) : MatchHistoryRepository {

    private val historyFile = File(context.applicationContext.filesDir, fileName)
    private val json = Json {
        ignoreUnknownKeys = true
    }

    override fun loadHistory(): List<MatchHistoryEntry> {
        if (!historyFile.exists()) return emptyList()
        return runCatching {
            val content = historyFile.readText(Charsets.UTF_8)
            if (content.isBlank()) emptyList()
            else json.decodeFromString<List<MatchHistoryEntry>>(content)
                .take(MatchHistoryRepository.MAX_HISTORY_ENTRIES)
        }.getOrDefault(emptyList())
    }

    override fun saveHistory(entries: List<MatchHistoryEntry>) {
        val capped = entries.take(MatchHistoryRepository.MAX_HISTORY_ENTRIES)
        val encoded = runCatching { json.encodeToString(capped) }.getOrNull() ?: return
        runCatching {
            val parent = historyFile.parentFile
            if (parent != null && !parent.exists()) {
                parent.mkdirs()
            }
            val tempFile = File(parent ?: historyFile.parentFile, "$fileName.tmp")
            tempFile.writeText(encoded, Charsets.UTF_8)
            if (!tempFile.renameTo(historyFile)) {
                historyFile.writeText(encoded, Charsets.UTF_8)
                tempFile.delete()
            }
        }.onFailure {
            runCatching { historyFile.writeText(encoded, Charsets.UTF_8) }
        }
    }

    companion object {
        const val HISTORY_FILE_NAME = "match_history.json"
    }
}
