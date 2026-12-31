package com.aliasparty.game.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.aliasparty.game.R
import com.aliasparty.game.data.model.SoundPack

/**
 * SoundPool-backed manager for game audio packs.
 *
 * To customize audio, replace any placeholder `.wav` file in `app/src/main/res/raw/`
 * with your own `.mp3` or `.wav` keeping the exact same base filename (no code changes needed):
 *
 * | Event         | CLASSIC pack          | MEMES pack          |
 * |---------------|-----------------------|---------------------|
 * | CORRECT       | classic_correct       | meme_correct        |
 * | SKIP          | classic_skip          | meme_skip           |
 * | TICK          | classic_tick          | meme_tick           |
 * | COUNTDOWN_3S  | classic_countdown_3s  | meme_countdown_3s   |
 * | TENSION_PULSE | classic_tension       | meme_tension        |
 * | ROUND_END     | classic_round_end     | meme_round_end      |
 * | EXPLOSION     | classic_explosion     | meme_explosion      |
 */
class SoundPoolManager(
    context: Context
) : SoundEngine {

    private val audioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(audioAttributes)
        .build()

    private val soundIds = mutableMapOf<Pair<SoundPack, SoundEvent>, Int>()
    private val loadedIds = mutableSetOf<Int>()

    @Volatile
    private var currentPack: SoundPack = SoundPack.CLASSIC

    @Volatile
    private var isReleased: Boolean = false

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                loadedIds.add(sampleId)
            }
        }

        val appContext = context.applicationContext
        val resources = mapOf(
            (SoundPack.CLASSIC to SoundEvent.CORRECT) to R.raw.classic_correct,
            (SoundPack.CLASSIC to SoundEvent.SKIP) to R.raw.classic_skip,
            (SoundPack.CLASSIC to SoundEvent.TICK) to R.raw.classic_tick,
            (SoundPack.CLASSIC to SoundEvent.COUNTDOWN_3S) to R.raw.classic_countdown_3s,
            (SoundPack.CLASSIC to SoundEvent.TENSION_PULSE) to R.raw.classic_tension,
            (SoundPack.CLASSIC to SoundEvent.ROUND_END) to R.raw.classic_round_end,
            (SoundPack.CLASSIC to SoundEvent.EXPLOSION) to R.raw.classic_explosion,
            (SoundPack.MEMES to SoundEvent.CORRECT) to R.raw.meme_correct,
            (SoundPack.MEMES to SoundEvent.SKIP) to R.raw.meme_skip,
            (SoundPack.MEMES to SoundEvent.TICK) to R.raw.meme_tick,
            (SoundPack.MEMES to SoundEvent.COUNTDOWN_3S) to R.raw.meme_countdown_3s,
            (SoundPack.MEMES to SoundEvent.TENSION_PULSE) to R.raw.meme_tension,
            (SoundPack.MEMES to SoundEvent.ROUND_END) to R.raw.meme_round_end,
            (SoundPack.MEMES to SoundEvent.EXPLOSION) to R.raw.meme_explosion
        )

        resources.forEach { (key, resId) ->
            val id = runCatching { soundPool.load(appContext, resId, 1) }.getOrDefault(0)
            if (id != 0) {
                soundIds[key] = id
            }
        }
    }

    override fun setSoundPack(pack: SoundPack) {
        currentPack = pack
    }

    override fun play(event: SoundEvent, rate: Float, volume: Float) {
        val pack = currentPack
        if (isReleased || pack == SoundPack.MUTE) return
        val sampleId = soundIds[pack to event] ?: return
        if (sampleId !in loadedIds) return

        val clampedRate = rate.coerceIn(0.5f, 2.0f)
        val clampedVolume = volume.coerceIn(0.0f, 1.0f)
        runCatching {
            soundPool.play(sampleId, clampedVolume, clampedVolume, 1, 0, clampedRate)
        }
    }

    override fun release() {
        if (isReleased) return
        isReleased = true
        runCatching { soundPool.release() }
        soundIds.clear()
        loadedIds.clear()
    }
}
