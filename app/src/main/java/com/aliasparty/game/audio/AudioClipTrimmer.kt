package com.aliasparty.game.audio

import android.content.Context
import android.content.Intent
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer

suspend fun trimAudioClip(
    context: Context,
    sourcePath: String,
    startMillis: Long,
    endMillis: Long,
    filePrefix: String
): Result<File> = withContext(Dispatchers.IO) {
    runCatching {
        val sourceFile = File(sourcePath)
        require(sourceFile.exists() && sourceFile.length() > 0L) {
            "Исходная запись не найдена"
        }

        val safeStartUs = (startMillis.coerceAtLeast(0L)) * 1000L
        val safeEndUs = (endMillis.coerceAtLeast(startMillis + 500L)) * 1000L

        val outDir = File(context.cacheDir, MediaRoundRecorder.CACHE_FOLDER_NAME)
        if (!outDir.exists()) outDir.mkdirs()
        val safePrefix = filePrefix.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(32)
        val outputFile = File(outDir, "clip_${safePrefix}_${System.currentTimeMillis()}.m4a")

        val extractor = MediaExtractor()
        var muxer: MediaMuxer? = null
        var muxerStarted = false
        var writtenSamples = 0

        try {
            extractor.setDataSource(sourceFile.absolutePath)
            val audioTrackIndex = (0 until extractor.trackCount).firstOrNull { index ->
                val format = extractor.getTrackFormat(index)
                val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
                mime.startsWith("audio/")
            } ?: error("В записи не найдена аудиодорожка")

            extractor.selectTrack(audioTrackIndex)
            val trackFormat = extractor.getTrackFormat(audioTrackIndex)
            val maxInputSize = if (trackFormat.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) {
                trackFormat.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE).coerceAtLeast(64 * 1024)
            } else {
                256 * 1024
            }

            muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            val outputTrackIndex = muxer.addTrack(trackFormat)
            muxer.start()
            muxerStarted = true

            extractor.seekTo(safeStartUs, MediaExtractor.SEEK_TO_CLOSEST_SYNC)

            val buffer = ByteBuffer.allocate(maxInputSize)
            val bufferInfo = MediaCodec.BufferInfo()
            var firstSampleTimeUs = -1L

            while (true) {
                buffer.clear()
                val sampleSize = extractor.readSampleData(buffer, 0)
                if (sampleSize < 0) break

                val sampleTimeUs = extractor.sampleTime
                if (sampleTimeUs > safeEndUs) break

                if (sampleTimeUs >= safeStartUs || writtenSamples > 0) {
                    if (firstSampleTimeUs < 0L) {
                        firstSampleTimeUs = sampleTimeUs
                    }
                    bufferInfo.offset = 0
                    bufferInfo.size = sampleSize
                    bufferInfo.presentationTimeUs = (sampleTimeUs - firstSampleTimeUs).coerceAtLeast(0L)
                    bufferInfo.flags = if (extractor.sampleFlags and MediaExtractor.SAMPLE_FLAG_SYNC != 0) {
                        MediaCodec.BUFFER_FLAG_KEY_FRAME
                    } else {
                        0
                    }
                    muxer.writeSampleData(outputTrackIndex, buffer, bufferInfo)
                    writtenSamples++
                }

                extractor.advance()
            }
        } finally {
            runCatching { extractor.release() }
            if (muxer != null) {
                if (muxerStarted && writtenSamples > 0) {
                    runCatching { muxer.stop() }
                }
                runCatching { muxer.release() }
            }
        }

        if (writtenSamples == 0 || !outputFile.exists() || outputFile.length() == 0L) {
            outputFile.delete()
            error("Не удалось вырезать выбранный фрагмент")
        }

        outputFile
    }
}

fun shareAudioClip(
    context: Context,
    clipFile: File,
    momentTitle: String
) {
    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        clipFile
    )
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "audio/mp4"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, "Золотой момент «Алиас+»: $momentTitle")
        putExtra(Intent.EXTRA_TEXT, "Золотой момент из игры «Алиас+» — $momentTitle")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val chooser = Intent.createChooser(shareIntent, "Поделиться клипом")
    context.startActivity(chooser)
}
