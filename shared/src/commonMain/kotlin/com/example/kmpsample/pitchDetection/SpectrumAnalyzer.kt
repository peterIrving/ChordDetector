package com.example.kmpsample.pitchDetection

import com.example.kmpsample.signalProcessing.AudioAnalyzer
import com.example.kmpsample.signalProcessing.FFT
import com.example.kmpsample.signalProcessing.HannWindow

object SpectrumAnalyzer {

    fun magnitudeSpectrum( window: FloatArray, silenceDBThreshold: Double): FloatArray? {
        /// TODO i dont like this pattern
        val db = AudioAnalyzer.toDb(AudioAnalyzer.rms(window))
        if(db < silenceDBThreshold) return null

        val windowed = HannWindow.hann(window)
        val image = FloatArray(windowed.size)
        /// I wonder how passing windowed in edits windowed itself.
        FFT.transform(windowed, image)
        return FFT.magnitudes(windowed, image)
    }

    fun binToFrequency(bin: Int, sampleRate: Int, windowSize: Int): Double =
        bin * sampleRate.toDouble() / windowSize

    fun binToFrequency(bin: Double, sampleRate: Int, windowSize: Int): Double =
        bin * sampleRate.toDouble() / windowSize

}