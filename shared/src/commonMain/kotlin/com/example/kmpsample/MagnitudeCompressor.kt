package com.example.kmpsample

import kotlin.math.pow

// commonMain, signalProcessing package
object MagnitudeCompressor {

    /** Log compression: flattens loud values much more than quiet ones. */
    fun logCompress(magnitude: Float): Float =
        kotlin.math.ln(1f + magnitude)

    /** Power-law compression: gentler than log, tunable via exponent. */
    fun powerCompress(magnitude: Float, exponent: Float = 0.5f): Float =
        magnitude.coerceAtLeast(0f).let { kotlin.math.abs(it).pow(exponent) }
}