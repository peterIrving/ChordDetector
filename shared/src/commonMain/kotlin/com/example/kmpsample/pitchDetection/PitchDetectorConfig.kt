package com.example.kmpsample.pitchDetection

data class PitchDetectorConfig(
    val silenceDbThreshold: Double = -50.0,
    val hpsDownsampleFactors: Int = 5,
    val minFrequency: Double = 70.0,
    val maxFrequency: Double = 1200.0
)
