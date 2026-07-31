package com.example.kmpsample.signalProcessing

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.transform

data class AudioWindow(val sampleRate: Int, val samples: FloatArray) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is AudioWindow) return false
        return sampleRate == other.sampleRate && samples.contentEquals(other.samples)
    }

    override fun hashCode(): Int {
        /// 31 is a JVM hashcode convention
        return (31 * sampleRate) + samples.contentHashCode()
    }
}

class WindowedAudioSource(
    private val capture: AudioPlayer,
    windowSize: Int = 4096
) {
    private val ring = RingBuffer(windowSize)
    fun windows(): Flow<AudioWindow> = capture.samples().transform {
        /// Potential optimization. right now once, its full,
        // every sample emission henceforth will push a new audio window down the pipeline.
        // That may be more frequent than necessary
        ring.write(it)
        if (ring.isFull) {
            emit(
                AudioWindow(
                    capture.sampleRate,
                    ring.readWindow()
                )
            )
        }
    }
}