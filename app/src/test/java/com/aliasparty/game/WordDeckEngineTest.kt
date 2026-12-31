package com.aliasparty.game

import com.aliasparty.game.data.model.GameCategories
import com.aliasparty.game.data.model.WordDeckEngine
import com.aliasparty.game.data.model.WordItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.random.Random

class WordDeckEngineTest {

    private val words = listOf(
        WordItem(1, "Дедлайн", 1, listOf("срок", "успеть", "время"), GameCategories.LIFE),
        WordItem(2, "Ипотека", 2, listOf("банк", "кредит", "квартира"), GameCategories.LIFE),
        WordItem(3, "Аниме", 1, listOf("Япония", "манга", "мультик"), GameCategories.CINEMA_MUSIC),
        WordItem(4, "Кринж", 2, listOf("стыд", "неловко", "испанский"), GameCategories.GENERATION_GAP),
        WordItem(5, "Сарказм", 2, listOf("ирония", "насмешка", "шутка"), GameCategories.HARDCORE)
    )

    @Test
    fun `combines selected decks and draws every word once before reshuffling`() {
        val engine = WordDeckEngine()
        val rng = Random(42)
        val selected = setOf(GameCategories.LIFE, GameCategories.GENERATION_GAP)
        engine.configure(words, selected, rng)

        assertEquals(3, engine.poolSize())
        val firstCycle = (1..3).map {
            val w = engine.drawNext(rng)
            assertNotNull(w)
            w!!
        }
        assertEquals(setOf(1, 2, 4), firstCycle.map { it.id }.toSet())
        assertEquals(3, engine.shownCount())

        // Reshuffles seamlessly after exhaustion without repeating last drawn word immediately
        val nextWord = engine.drawNext(rng)!!
        assertNotEquals(firstCycle.last().id, nextWord.id)
        assertEquals(1, engine.shownCount())
    }

    @Test
    fun `empty selected categories produce empty pool and null draw`() {
        val engine = WordDeckEngine()
        engine.configure(words, emptySet(), Random(1))
        assertEquals(0, engine.poolSize())
        assertNull(engine.drawNext(Random(1)))
    }
}
