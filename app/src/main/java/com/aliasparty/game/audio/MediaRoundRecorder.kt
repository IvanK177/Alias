package com.aliasparty.game.audio

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.os.Build
import androidx.core.content.ContextCompat
import java.io.File

class MediaRoundRecorder(
    context: Context
) : RoundRecorder {

    private val appContext = context.applicationContext
    private val cacheDir: File = File(appContext.cacheDir, CACHE_FOLDER_NAME)

    private var recorder: MediaRecorder? = null
    private var currentFile: File? = null
    private var startedAtMillis: Long = 0L

    override fun startRecording(fileName: String): Boolean {
        if (!hasRecordPermission()) return false
        cancelAndDeleteCurrent()

        return runCatching {
            if (!cacheDir.exists()) {
                cacheDir.mkdirs()
            }
            val outputFile = File(cacheDir, fileName)
            val newRecorder = createMediaRecorder()
            newRecorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(44_100)
                setAudioEncodingBitRate(128_000)
                setOutputFile(outputFile.absolutePath)
                prepare()
                start()
            }
            recorder = newRecorder
            currentFile = outputFile
            startedAtMillis = System.currentTimeMillis()
            true
        }.getOrElse {
            cleanupRecorder()
            currentFile?.delete()
            currentFile = null
            false
        }
    }

    override fun pollMaxAmplitude(): Int {
        val active = recorder ?: return 0
        return runCatching { active.maxAmplitude }.getOrDefault(0)
    }

    override fun stopRecording(): RecordedRoundResult? {
        val active = recorder ?: return null
        val file = currentFile
        val elapsed = (System.currentTimeMillis() - startedAtMillis).coerceAtLeast(0L)

        var stoppedCleanly = false
        try {
            active.stop()
            stoppedCleanly = true
        } catch (_: RuntimeException) {
            // Too short or no valid audio frames received
        } finally {
            runCatching { active.reset() }
            runCatching { active.release() }
            recorder = null
            currentFile = null
        }

        return if (stoppedCleanly && file != null && file.exists() && file.length() > 0L) {
            RecordedRoundResult(filePath = file.absolutePath, durationMillis = elapsed)
        } else {
            file?.delete()
            null
        }
    }

    override fun cancelAndDeleteCurrent() {
        val file = currentFile
        cleanupRecorder()
        file?.delete()
        currentFile = null
    }

    override fun clearAllCache() {
        cancelAndDeleteCurrent()
        runCatching {
            if (cacheDir.exists()) {
                cacheDir.listFiles()?.forEach { it.delete() }
            }
        }
    }

    override fun release() {
        cleanupRecorder()
    }

    private fun cleanupRecorder() {
        val active = recorder ?: return
        runCatching { active.stop() }
        runCatching { active.reset() }
        runCatching { active.release() }
        recorder = null
    }

    private fun hasRecordPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

    private fun createMediaRecorder(): MediaRecorder =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(appContext)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }

    companion object {
        const val CACHE_FOLDER_NAME = "golden_moments"
    }
}
