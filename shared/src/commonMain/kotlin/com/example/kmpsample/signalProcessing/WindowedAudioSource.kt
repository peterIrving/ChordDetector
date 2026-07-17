package com.example.kmpsample.signalProcessing

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.transform

class WindowedAudioSource(
    private val capture: AudioPlayer = getAudioPlayer(),
    windowSize: Int = 1024
) {
    private val ring = RingBuffer(windowSize)
    fun windows(): Flow<FloatArray> = capture.samples().transform {
        ring.write(it)
        if (ring.isFull) emit(ring.readWindow())
    }
}