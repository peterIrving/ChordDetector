package com.example.kmpsample.pitchDetection

import com.example.kmpsample.signalProcessing.Frame
import com.example.kmpsample.signalProcessing.WindowedAudioSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapNotNull

class ChromaListener(
    private val windowedAudioSource: WindowedAudioSource,
    private val chromaAnalyzer: ChromaAnalyzer = ChromaAnalyzer(),
) {
    /** Each chroma carries the provenance of the window it came from (see [Frame]). */
    fun listen(): Flow<Frame<ChromaVector>> = windowedAudioSource.windows().mapNotNull { window ->
        chromaAnalyzer.computeChroma(window.samples, window.sampleRate)?.let { chroma ->
            Frame(chroma, window.captureTimeMs, window.sampleOffset)
        }
    }
}