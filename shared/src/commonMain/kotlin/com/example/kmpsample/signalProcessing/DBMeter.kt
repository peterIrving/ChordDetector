package com.example.kmpsample.signalProcessing

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DBMeter(private val source: WindowedAudioSource = WindowedAudioSource()) {
    fun dbFlow(): Flow<Double> = source.windows().map {
        AudioAnalyzer.toDb(AudioAnalyzer.rms(it))
    }
}