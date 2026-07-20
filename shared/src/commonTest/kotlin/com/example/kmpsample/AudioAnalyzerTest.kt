package com.example.kmpsample

import com.example.kmpsample.signalProcessing.AudioAnalyzer
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals

class AudioAnalyzerTest {
    // How close two Doubles need to be to count as "equal" for these tests.
    // Floating point math (sin, sqrt, log10) never lands on an exact value,
    // so exact equality would make every test flaky.
    private val epsilon = 0.001

    @Test
    fun `rms of all zeros is zero`(){
        val silence = FloatArray(1024)
        val rms = AudioAnalyzer.rms(silence)
        assertEquals(0.0, rms, epsilon)
    }

    @Test
    fun `rms of a full-scale constant signal equals that constant`() {
        val fullScale = FloatArray(1024) {1f}
        val rms = AudioAnalyzer.rms(fullScale)
        assertEquals(1.0, rms, epsilon)
    }

    @Test
    fun `rms of a full-amplitude sine wave matches the closed form answer`() {
        // Known result: RMS of a sine wave with peak amplitude A is A / sqrt(2).
        // For a full-scale sine (A = 1.0), that's 1 / sqrt(2) ≈ 0.7071.

        val sampleRate = 44100
        val frequency = 440.0
        val peakAmplitude = 1.0

        val sineWave = FloatArray(1024) { i ->
            (peakAmplitude * sin(2.0 * PI * frequency * i /sampleRate)).toFloat()
        }

        val expect = peakAmplitude / sqrt(2.0)
        val result = AudioAnalyzer.rms(sineWave)

        assertEquals(expect, result, epsilon)
    }
}