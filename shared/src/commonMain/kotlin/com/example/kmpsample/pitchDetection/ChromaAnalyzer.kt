package com.example.kmpsample.pitchDetection

import kotlin.math.log2
import kotlin.math.roundToInt



data class ChromaAnalyzerConfig (
    val silenceDbThreshold: Double = -50.0,
    val minFrequency: Double = 70.0
)

class ChromaAnalyzer(val config: ChromaAnalyzerConfig = ChromaAnalyzerConfig()) {
    fun computeChroma(window: FloatArray, sampleRate: Int) : ChromaVector? {
        val mags = SpectrumAnalyzer.magnitudeSpectrum(window, config.silenceDbThreshold) ?: return null

        val chroma = FloatArray(12)

        for (bin in 1 until mags.size) {
            val frequency = SpectrumAnalyzer.binToFrequency(bin, sampleRate, window.size)
            if (frequency < config.minFrequency) continue

            val pitch = frequencyToPitchClass(frequency)
            chroma[pitch] += mags[bin]
        }

        return ChromaVector(normalize(chroma))
    }

    private fun frequencyToPitchClass(frequency: Double): Int {
        // Same formula NoteMapper uses to get a MIDI number, just without
        // converting to octave afterward — we only want the note name (mod 12).
        val midiNumber = (69 + 12 * log2(frequency / 440.0)).roundToInt()
        return ((midiNumber % 12) + 12) % 12 // guard against negative mod for very low frequencies
    }

    private fun normalize(chroma: FloatArray): List<Float> {
        val max = chroma.maxOrNull() ?: 0f
        if (max == 0f) return chroma.toList() // all-silent window, nothing to scale
        return chroma.map { it / max }
    }
}