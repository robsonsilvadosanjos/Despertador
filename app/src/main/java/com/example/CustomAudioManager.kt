package com.example

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class ImportedAudioResult(
    val filePath: String,
    val displayName: String
)

object CustomAudioManager {
    private const val AUDIO_DIR = "alarm_audio"
    private const val CUSTOM_AUDIO_FILE = "custom_wake_audio.mp3"
    private const val MAX_AUDIO_BYTES = 25L * 1024L * 1024L // 25 MB safety limit

    suspend fun importAudioFromUri(
        context: Context,
        uri: Uri
    ): Result<ImportedAudioResult> = withContext(Dispatchers.IO) {
        var destFile: File? = null
        try {
            val resolver = context.contentResolver
            val displayName = queryDisplayName(context, uri) ?: "audio_despertador.mp3"

            val dir = File(context.filesDir, AUDIO_DIR)
            if (!dir.exists()) {
                dir.mkdirs()
            }
            val tempFile = File(dir, "$CUSTOM_AUDIO_FILE.tmp")
            val finalFile = File(dir, CUSTOM_AUDIO_FILE)
            destFile = tempFile

            var totalBytes = 0L
            resolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(8192)
                    var read: Int
                    while (input.read(buffer).also { read = it } != -1) {
                        totalBytes += read
                        if (totalBytes > MAX_AUDIO_BYTES) {
                            throw IllegalStateException("O arquivo é muito grande (máximo 25 MB).")
                        }
                        output.write(buffer, 0, read)
                    }
                    output.flush()
                }
            } ?: return@withContext Result.failure(
                IllegalStateException("Não foi possível abrir o arquivo selecionado.")
            )

            if (totalBytes == 0L) {
                tempFile.delete()
                return@withContext Result.failure(
                    IllegalStateException("O arquivo de áudio está vazio.")
                )
            }

            if (finalFile.exists()) {
                finalFile.delete()
            }
            if (!tempFile.renameTo(finalFile)) {
                tempFile.copyTo(finalFile, overwrite = true)
                tempFile.delete()
            }

            Result.success(
                ImportedAudioResult(
                    filePath = finalFile.absolutePath,
                    displayName = displayName
                )
            )
        } catch (e: Exception) {
            destFile?.takeIf { it.exists() }?.delete()
            Result.failure(e)
        }
    }

    fun deleteCustomAudio(context: Context) {
        try {
            val file = File(File(context.filesDir, AUDIO_DIR), CUSTOM_AUDIO_FILE)
            if (file.exists()) {
                file.delete()
            }
        } catch (_: Exception) {
        }
    }

    fun getValidAudioFile(path: String): File? {
        if (path.isBlank()) return null
        val file = File(path)
        return if (file.exists() && file.length() > 0L) file else null
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx)?.takeIf { it.isNotBlank() } else null
                } else {
                    null
                }
            }
        } catch (_: Exception) {
            null
        }
    }
}

class AudioPreviewPlayer {
    private var mediaPlayer: MediaPlayer? = null

    fun play(
        audioFile: File,
        onCompletion: (() -> Unit)? = null,
        onError: (() -> Unit)? = null
    ) {
        stop()
        try {
            val player = MediaPlayer()
            mediaPlayer = player
            player.apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(audioFile.absolutePath)
                setOnPreparedListener { mp ->
                    if (mediaPlayer === mp) {
                        mp.start()
                    }
                }
                setOnCompletionListener { mp ->
                    if (mediaPlayer === mp) {
                        stop()
                        onCompletion?.invoke()
                    }
                }
                setOnErrorListener { mp, _, _ ->
                    if (mediaPlayer === mp) {
                        stop()
                        onError?.invoke()
                    }
                    true
                }
                prepareAsync()
            }
        } catch (_: Exception) {
            stop()
            onError?.invoke()
        }
    }

    fun stop() {
        val player = mediaPlayer
        mediaPlayer = null
        try {
            player?.let {
                if (it.isPlaying) {
                    it.stop()
                }
                it.reset()
                it.release()
            }
        } catch (_: Exception) {
            try {
                player?.release()
            } catch (_: Exception) {
            }
        }
    }
}
