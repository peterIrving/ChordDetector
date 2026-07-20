package com.example.kmpsample.pitchDetection

import com.example.kmpsample.signalProcessing.WindowedAudioSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.transform

class PitchListener(
    private val source: WindowedAudioSource,
    private val sampleRate: Int = 44100
) {
    fun noteFlow(): Flow<String?> = source.windows().map { window ->
        PitchDetector().detectFrequency(window, sampleRate)?.let { freq ->
            NoteMapper.frequencyToNoteName(freq)
        }
    }
}