package com.aliasparty.game.audio

data class RecordedRoundResult(
    val filePath: String,
    val durationMillis: Long
)

interface RoundRecorder {
    fun startRecording(fileName: String): Boolean
    fun pollMaxAmplitude(): Int
    fun stopRecording(): RecordedRoundResult?
    fun cancelAndDeleteCurrent()
    fun clearAllCache()
    fun release()
}

object NoOpRoundRecorder : RoundRecorder {
    override fun startRecording(fileName: String): Boolean = false
    override fun pollMaxAmplitude(): Int = 0
    override fun stopRecording(): RecordedRoundResult? = null
    override fun cancelAndDeleteCurrent() = Unit
    override fun clearAllCache() = Unit
    override fun release() = Unit
}
