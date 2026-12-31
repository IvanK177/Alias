package com.aliasparty.game.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class ClipAudioPlayer {

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    private val _playingMomentId = MutableStateFlow<String?>(null)
    val playingMomentId: StateFlow<String?> = _playingMomentId.asStateFlow()

    private val _currentPositionMillis = MutableStateFlow(0L)
    val currentPositionMillis: StateFlow<Long> = _currentPositionMillis.asStateFlow()

    fun togglePlay(
        momentId: String,
        filePath: String,
        startMillis: Long,
        endMillis: Long,
        scope: CoroutineScope
    ) {
        if (_playingMomentId.value == momentId) {
            stop()
            return
        }

        stop()
        val file = File(filePath)
        if (!file.exists() || file.length() == 0L) return

        val safeStart = startMillis.coerceAtLeast(0L)
        val safeEnd = endMillis.coerceAtLeast(safeStart + 250L)

        runCatching {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(file.absolutePath)
                setOnCompletionListener { stop() }
                setOnErrorListener { _, _, _ ->
                    stop()
                    true
                }
                prepare()
                seekTo(safeStart.toInt())
                start()
            }

            mediaPlayer = player
            _playingMomentId.value = momentId
            _currentPositionMillis.value = safeStart

            progressJob = scope.launch {
                while (_playingMomentId.value == momentId) {
                    val active = mediaPlayer ?: break
                    val pos = runCatching { active.currentPosition.toLong() }.getOrDefault(safeEnd)
                    _currentPositionMillis.value = pos.coerceIn(safeStart, safeEnd)
                    if (pos >= safeEnd) {
                        stop()
                        break
                    }
                    delay(60L)
                }
            }
        }.onFailure {
            stop()
        }
    }

    fun stop() {
        progressJob?.cancel()
        progressJob = null
        val active = mediaPlayer
        mediaPlayer = null
        if (active != null) {
            runCatching {
                if (active.isPlaying) {
                    active.stop()
                }
            }
            runCatching { active.reset() }
            runCatching { active.release() }
        }
        _playingMomentId.value = null
        _currentPositionMillis.value = 0L
    }

    fun release() {
        stop()
    }
}
