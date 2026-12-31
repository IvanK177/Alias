package com.aliasparty.game

import com.aliasparty.game.data.model.GameCategories
import com.aliasparty.game.data.repository.parseGameDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class GameDataValidationTest {

    private fun loadAssetsJson(): String {
        val candidates = listOf(
            File("src/main/assets/game_data.json"),
            File("app/src/main/assets/game_data.json")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate game_data.json from ${File(".").absolutePath}")
        return file.readText(Charsets.UTF_8)
    }

    @Test
    fun `game data json has 6 valid categories, 1200 unique words, hardcore points 2-3, taboo words, and modifiers`() {
        val db = parseGameDatabase(loadAssetsJson())

        assertEquals(6, GameCategories.ALL.size)
        val categories = db.words.map { it.category }.toSet()
        assertEquals(GameCategories.ALL.toSet(), categories)

        assertEquals(
            "Total words should be 1200, got ${db.words.size}",
            1200,
            db.words.size
        )

        GameCategories.ALL.forEach { category ->
            val count = db.words.count { it.category == category }
            assertEquals(
                "Category '$category' should have exactly 200 words, got $count",
                200,
                count
            )
        }

        val ids = db.words.map { it.id }
        assertEquals("Word IDs must be unique", ids.size, ids.toSet().size)

        val wordsLower = db.words.map { it.word.lowercase() }
        assertEquals("Words should be unique", wordsLower.size, wordsLower.toSet().size)

        val cyrillicRegex = Regex("[А-Яа-яЁё]")
        db.words.forEach { item ->
            assertTrue("Word must not be blank (id=${item.id})", item.word.isNotBlank())
            assertTrue("Word must contain Cyrillic (id=${item.id})", cyrillicRegex.containsMatchIn(item.word))
            assertTrue("Points must be in 1..3 (id=${item.id})", item.points in 1..3)
            if (item.category == GameCategories.HARDCORE) {
                assertTrue(
                    "Hardcore word must be 2 or 3 points (id=${item.id}, word=${item.word})",
                    item.points in 2..3
                )
            }
            assertEquals("Word must have exactly 3 taboo words (id=${item.id})", 3, item.taboo.size)
            assertEquals(
                "Taboo words must be unique (id=${item.id})",
                3,
                item.taboo.map { it.lowercase() }.toSet().size
            )
            item.taboo.forEach { taboo ->
                assertTrue("Taboo word must not be blank (id=${item.id})", taboo.isNotBlank())
                assertTrue(
                    "Taboo word must not equal main word (id=${item.id})",
                    !taboo.equals(item.word, ignoreCase = true)
                )
            }
        }

        assertEquals("Must have exactly 15 modifiers", 15, db.modifiers.size)
        db.modifiers.forEach { modifier ->
            assertTrue("Modifier title must not be blank", modifier.title.isNotBlank())
            assertTrue("Modifier description must not be blank", modifier.description.isNotBlank())
            assertTrue("Modifier title must contain Cyrillic", cyrillicRegex.containsMatchIn(modifier.title))
        }
    }
}
