package com.aliasparty.game.audio

import com.aliasparty.game.data.model.SoundPack

enum class SoundEvent {
    CORRECT,
    SKIP,
    TICK,
    COUNTDOWN_3S,
    TENSION_PULSE,
    ROUND_END,
    EXPLOSION
}

interface SoundEngine {
    fun setSoundPack(pack: SoundPack)
    fun play(event: SoundEvent, rate: Float = 1.0f, volume: Float = 1.0f)
    fun release()
}

object NoOpSoundEngine : SoundEngine {
    override fun setSoundPack(pack: SoundPack) = Unit
    override fun play(event: SoundEvent, rate: Float, volume: Float) = Unit
    override fun release() = Unit
}
