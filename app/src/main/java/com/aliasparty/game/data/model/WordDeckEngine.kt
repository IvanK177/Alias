package com.aliasparty.game.data.model

import kotlin.random.Random

class WordDeckEngine {

    private var pool: List<WordItem> = emptyList()
    private val queue = ArrayDeque<WordItem>()
    private val shownWordIds = mutableSetOf<Int>()
    private var lastDrawnId: Int? = null

    fun configure(
        allWords: List<WordItem>,
        selectedCategories: Set<String>,
        random: Random = Random.Default
    ) {
        pool = allWords.filter { it.category in selectedCategories }
        queue.clear()
        shownWordIds.clear()
        lastDrawnId = null
        refillQueue(random)
    }

    fun drawNext(random: Random = Random.Default): WordItem? {
        if (pool.isEmpty()) return null

        while (true) {
            if (queue.isEmpty()) {
                // Entire pool exhausted: clear shown history and reshuffle seamlessly
                shownWordIds.clear()
                refillQueue(random)
            }
            val candidate = queue.removeFirstOrNull() ?: return null
            if (candidate.id !in shownWordIds) {
                shownWordIds.add(candidate.id)
                lastDrawnId = candidate.id
                return candidate
            }
        }
    }

    fun poolSize(): Int = pool.size

    fun shownCount(): Int = shownWordIds.size

    fun shownIdsSnapshot(): Set<Int> = shownWordIds.toSet()

    private fun refillQueue(random: Random) {
        if (pool.isEmpty()) return
        val shuffled = pool.shuffled(random).toMutableList()
        // Avoid immediate back-to-back repeat across cycle boundaries
        if (shuffled.size > 1 && lastDrawnId != null && shuffled.first().id == lastDrawnId) {
            val swapIndex = 1
            val temp = shuffled[0]
            shuffled[0] = shuffled[swapIndex]
            shuffled[swapIndex] = temp
        }
        queue.addAll(shuffled)
    }
}
