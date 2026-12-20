package com.gmvp.parayan.audio

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import java.io.File

class AudioRecorderManager(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private var currentOutputPath: String? = null

    fun startRecording(fileName: String = "parayan_${System.currentTimeMillis()}.m4a"): String? {
        stopRecording()
        val outDir = File(context.filesDir, "recordings").apply { mkdirs() }
        val outFile = File(outDir, fileName)
        return runCatching {
            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mr.setAudioSource(MediaRecorder.AudioSource.MIC)
            mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            mr.setAudioSamplingRate(44100)
            mr.setAudioEncodingBitRate(96000)
            mr.setOutputFile(outFile.absolutePath)
            mr.prepare()
            mr.start()
            recorder = mr
            currentOutputPath = outFile.absolutePath
            outFile.absolutePath
        }.getOrNull()
    }

    fun stopRecording(): String? {
        val path = currentOutputPath
        runCatching {
            recorder?.stop()
            recorder?.release()
        }
        recorder = null
        currentOutputPath = null
        return path
    }

    fun playFile(path: String, onComplete: () -> Unit) {
        stopPlayback()
        runCatching {
            player = MediaPlayer().apply {
                setDataSource(path)
                setOnCompletionListener {
                    stopPlayback()
                    onComplete()
                }
                prepare()
                start()
            }
        }.onFailure {
            onComplete()
        }
    }

    fun stopPlayback() {
        runCatching {
            player?.stop()
            player?.release()
        }
        player = null
    }
}
