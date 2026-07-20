package com.example.kmpsample.signalProcessing

import kotlin.math.PI
import kotlin.math.cos

object HannWindow {
        fun hann(samples: FloatArray): FloatArray {
            val n = samples.size
            return FloatArray(n) { i ->
                val multiplier = 0.5f * (1f - cos(2.0 * PI * i / (n - 1)).toFloat())
                samples[i] * multiplier
        }
    }
}