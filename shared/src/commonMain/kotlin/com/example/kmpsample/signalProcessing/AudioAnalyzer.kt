package com.example.kmpsample.signalProcessing

import kotlin.math.log10
import kotlin.math.sqrt

object AudioAnalyzer {
    /// TODO read more about this math
    fun rms(samples: FloatArray) : Double {
        val sum = samples.sumOf { (it * it).toDouble() }
        return sqrt(sum/samples.size)
    }

    fun toDb(rms: Double): Double {
        return 20 * log10(rms.coerceAtLeast(0.00001))
    }
}