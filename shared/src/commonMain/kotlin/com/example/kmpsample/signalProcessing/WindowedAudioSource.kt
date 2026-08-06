package com.example.kmpsample.signalProcessing

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.transform
import kotlin.time.Clock

/**
 * @param captureTimeMs wall-clock time this window was emitted (epoch millis), for logging.
 * @param sampleOffset  index of this window's first sample within the stream — a clock-independent
 *                      timeline (`sampleOffset / sampleRate` = seconds since capture began).
 */
data class AudioWindow(
    val sampleRate: Int,
    val samples: FloatArray,
    val captureTimeMs: Long,
    val sampleOffset: Long,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is AudioWindow) return false
        return sampleRate == other.sampleRate &&
            captureTimeMs == other.captureTimeMs &&
            sampleOffset == other.sampleOffset &&
            samples.contentEquals(other.samples)
    }

    override fun hashCode(): Int {
        /// 31 is a JVM hashcode convention
        var result = sampleRate
        result = 31 * result + samples.contentHashCode()
        result = 31 * result + captureTimeMs.hashCode()
        result = 31 * result + sampleOffset.hashCode()
        return result
    }
}

class WindowedAudioSource(
    private val capture: AudioPlayer,
    private val windowSize: Int = 4096,
    // Injectable so tests can supply a deterministic clock instead of the wall clock.
    private val now: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) {
    private val ring = RingBuffer(windowSize)
    private var totalSamples = 0L

    fun windows(): Flow<AudioWindow> = capture.samples().transform { chunk ->
        /// Potential optimization. right now once, its full,
        // every sample emission henceforth will push a new audio window down the pipeline.
        // That may be more frequent than necessary
        ring.write(chunk)
        totalSamples += chunk.size
        if (ring.isFull) {
            emit(
                AudioWindow(
                    sampleRate = capture.sampleRate,
                    samples = ring.readWindow(),
                    captureTimeMs = now(),
                    // readWindow() returns the oldest `windowSize` samples still buffered.
                    sampleOffset = totalSamples - windowSize,
                )
            )
        }
    }
}