package com.example.kmpsample.pitchDetection

class PitchDetector(private val config:PitchDetectorConfig = PitchDetectorConfig()) {
    fun detectFrequency (
        window: FloatArray,
        sampleRate: Int,
    ): Double? {
        val mags = SpectrumAnalyzer.magnitudeSpectrum(window, config.silenceDbThreshold) ?: return null

        val hps = harmonicProductSpectrum(mags)
        val peakBin = hps.indices.maxByOrNull { hps[it] } ?: return null
        if(peakBin <=0) return null

        val interpolatedBin = parabolicInterpolate(mags, peakBin)

        val frequency = SpectrumAnalyzer.binToFrequency( interpolatedBin, sampleRate,  window.size)

        return frequency.takeIf { it.isFinite() && it in config.minFrequency..config.maxFrequency }
    }

    // a true fundamental has energy at 1x, 2x, 3x, 4x,
    // multiply those bins together reinforces the fundamental bin
    private fun harmonicProductSpectrum(mags: FloatArray) : FloatArray {
        val hps = mags.copyOf()
        for (harmonic in 2..config.hpsDownsampleFactors) {
            for (bin in hps.indices) {
                val sourceBin = bin * harmonic
                hps[bin] *= if (sourceBin < mags.size) mags[sourceBin] else 0f
            }
        }
        return hps
    }

    private fun parabolicInterpolate(magnitudes: FloatArray, peakBin: Int): Double {
        if (peakBin <= 0 || peakBin >= magnitudes.size - 1) return peakBin.toDouble()
        val left = magnitudes[peakBin-1]
        val center = magnitudes[peakBin]
        val right = magnitudes[peakBin+1]
        val denom = left - 2 * center + right
        if (denom == 0f) return peakBin.toDouble()
        val offset = 0.5 * (left - right) / denom
        return peakBin + offset
    }
}