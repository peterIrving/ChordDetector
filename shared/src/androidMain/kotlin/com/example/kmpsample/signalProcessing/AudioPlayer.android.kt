package com.example.kmpsample.signalProcessing

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.annotation.RequiresPermission
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow


class AndroidAudioPlayer(override val sampleRate: Int, val context: Context): AudioPlayer {

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    override fun samples(): Flow<FloatArray> = callbackFlow {
        // This is actually taken care of by the try catch around the constructor below..
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            close(SecurityException("RECORD_AUDIO permission not granted"))
            return@callbackFlow
        }

        val minBufferSize = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )

        val audioRecord = try {
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                minBufferSize
            )
        } catch (e: SecurityException) {
            close(e)
            return@callbackFlow
        }
        if (audioRecord.state != AudioRecord.STATE_INITIALIZED) {
            close(IllegalStateException("AudioRecord failed to initialize"))
            return@callbackFlow
        }
        audioRecord.startRecording()

        /// TODO inject buffer size?
        val buffer = ByteArray(2048)
        val job = launch(Dispatchers.IO) {
            while (isActive) {
                val bytesRead = audioRecord.read(
                    buffer,
                    0,
                    buffer.size
                )
                if (bytesRead > 0) {
                    trySend(buffer.toFloatArray(bytesRead))
                }
            }
        }
        awaitClose {
            job.cancel()
            audioRecord.stop()
            audioRecord.release()
        }
    }


}

fun createAudioPlayer(requestedSampleRate: Int,  context: Context) = AndroidAudioPlayer(requestedSampleRate,context )
