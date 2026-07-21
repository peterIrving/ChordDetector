package com.example.kmpsample.signalProcessing

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem

class JVMAudioPlayer(override val sampleRate: Int): AudioPlayer {
    override fun samples(): Flow<FloatArray> = callbackFlow {
        val format = AudioFormat(sampleRate.toFloat(), 16, 1, true, false)
        val line = AudioSystem.getTargetDataLine(format)
        line.open(format)
        line.start()

        val buffer = ByteArray(2048)
        val job = launch(Dispatchers.IO) {
            while(isActive) {
                val bytesRead = line.read(buffer, 0, buffer.size)
                if (bytesRead > 0) {
                    trySend(buffer.toFloatArray(bytesRead))
                }
            }
        }
        awaitClose {
            job.cancel()
            line.stop()
            line.close()
        }
    }
}
fun getAudioPlayer(requestedSampleRate: Int): AudioPlayer = JVMAudioPlayer(requestedSampleRate)
