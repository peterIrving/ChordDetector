package com.example.kmpsample.pitchDetection

import com.example.kmpsample.signalProcessing.WindowedAudioSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull

class ChromaListener(
    private val windowedAudioSource: WindowedAudioSource = WindowedAudioSource(),
    private val chromaAnalyzer: ChromaAnalyzer = ChromaAnalyzer(),
    private val sampleRate: Int = 44100,
) {
    fun listen(): Flow<ChromaVector> = windowedAudioSource.windows().mapNotNull { window ->
        chromaAnalyzer.computeChroma(window, sampleRate)
    }
}