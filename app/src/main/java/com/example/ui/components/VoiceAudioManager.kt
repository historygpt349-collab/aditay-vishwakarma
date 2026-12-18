package com.example.ui.components

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.PI
import kotlin.math.sin

class VoiceAudioManager(private val context: Context) {

    private var mediaRecorder: MediaRecorder? = null
    private var mediaPlayer: MediaPlayer? = null
    private var currentRecordFile: File? = null
    private var synthJob: Job? = null

    fun startRecording(hasMicPermission: Boolean): String? {
        if (!hasMicPermission) return null
        return try {
            val outFile = File(context.cacheDir, "voice_${System.currentTimeMillis()}.m4a")
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(outFile.absolutePath)
                prepare()
                start()
            }
            mediaRecorder = recorder
            currentRecordFile = outFile
            outFile.absolutePath
        } catch (_: Exception) {
            mediaRecorder = null
            currentRecordFile = null
            null
        }
    }

    fun stopRecording(): String? {
        return try {
            mediaRecorder?.apply {
                stop()
                release()
            }
            mediaRecorder = null
            val path = currentRecordFile?.takeIf { it.exists() && it.length() > 0 }?.absolutePath
            currentRecordFile = null
            path
        } catch (_: Exception) {
            mediaRecorder?.release()
            mediaRecorder = null
            currentRecordFile = null
            null
        }
    }

    fun cancelRecording() {
        try {
            mediaRecorder?.apply {
                stop()
                release()
            }
        } catch (_: Exception) {
        }
        mediaRecorder = null
        currentRecordFile?.delete()
        currentRecordFile = null
    }

    fun playVoiceNote(
        audioPath: String?,
        scope: CoroutineScope,
        onComplete: () -> Unit
    ) {
        stopPlayback()
        if (!audioPath.isNullOrBlank() && File(audioPath).exists()) {
            try {
                val player = MediaPlayer().apply {
                    setDataSource(audioPath)
                    setOnCompletionListener {
                        release()
                        mediaPlayer = null
                        onComplete()
                    }
                    prepare()
                    start()
                }
                mediaPlayer = player
                return
            } catch (_: Exception) {
                mediaPlayer = null
            }
        }

        // Clean harmonic synthesized chime fallback for demo voice notes
        synthJob = scope.launch(Dispatchers.IO) {
            playSynthScienceChime()
            withContext(Dispatchers.Main) {
                onComplete()
            }
        }
    }

    fun stopPlayback() {
        synthJob?.cancel()
        synthJob = null
        try {
            mediaPlayer?.apply {
                if (isPlaying) stop()
                release()
            }
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }

    private fun playSynthScienceChime() {
        try {
            val sampleRate = 22050
            val notes = doubleArrayOf(440.0, 554.37, 659.25, 587.33)
            val noteSamples = (sampleRate * 0.18).toInt()
            val totalSamples = noteSamples * notes.size
            val pcm = ShortArray(totalSamples)

            notes.forEachIndexed { noteIdx, freq ->
                val offset = noteIdx * noteSamples
                for (i in 0 until noteSamples) {
                    val env = sin(PI * i / noteSamples)
                    val sample = sin(2.0 * PI * freq * i / sampleRate) * env * 0.28
                    pcm[offset + i] = (sample * Short.MAX_VALUE).toInt().toShort()
                }
            }

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep((notes.size * 185L))
            track.stop()
            track.release()
        } catch (_: Exception) {
            try { Thread.sleep(750L) } catch (_: InterruptedException) {}
        }
    }
}
