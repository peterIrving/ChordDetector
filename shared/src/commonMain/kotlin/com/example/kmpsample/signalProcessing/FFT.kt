
package com.example.kmpsample.signalProcessing

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * In-place radix-2 Cooley-Tukey FFT.
 * real.size and imag.size must be equal and a power of 2.
 * On return, real/imag contain the frequency-domain result.
 */
object FFT {

    fun transform(real: FloatArray, imag: FloatArray) {
        val n = real.size
        require(n == imag.size) { "real and imag must be same size" }
        require(n and (n - 1) == 0) { "size must be a power of 2, was $n" }

        if (n <= 1) return

        bitReverseReorder(real, imag)

        // Cooley-Tukey: build up from size-2 DFTs to size-n
        var size = 2
        while (size <= n) {
            val halfSize = size / 2
            val angleStep = -2.0 * PI / size

            var start = 0
            while (start < n) {
                for (k in 0 until halfSize) {
                    val angle = angleStep * k
                    val cosA = cos(angle).toFloat()
                    val sinA = sin(angle).toFloat()

                    val evenIndex = start + k
                    val oddIndex = start + k + halfSize

                    val evenReal = real[evenIndex]
                    val evenImag = imag[evenIndex]

                    val oddReal = real[oddIndex]
                    val oddImag = imag[oddIndex]

                    // twiddle factor multiply: (oddReal + i*oddImag) * (cosA + i*sinA)
                    val twiddledReal = oddReal * cosA - oddImag * sinA
                    val twiddledImag = oddReal * sinA + oddImag * cosA

                    real[evenIndex] = evenReal + twiddledReal
                    imag[evenIndex] = evenImag + twiddledImag
                    real[oddIndex] = evenReal - twiddledReal
                    imag[oddIndex] = evenImag - twiddledImag
                }
                start += size
            }
            size *= 2
        }
    }

    private fun bitReverseReorder(real: FloatArray, imag: FloatArray) {
        val n = real.size
        var j = 0
        for (i in 0 until n - 1) {
            if (i < j) {
                real[i] = real[j].also { real[j] = real[i] }
                imag[i] = imag[j].also { imag[j] = imag[i] }
            }
            var m = n shr 1
            while (m in 1..j) {
                j -= m
                m = m shr 1
            }
            j += m
        }
    }

    /** Magnitude spectrum: sqrt(real^2 + imag^2) per bin. Only first n/2 bins are meaningful (Nyquist). */
    fun magnitudes(real: FloatArray, imag: FloatArray): FloatArray {
        val n = real.size / 2
        return FloatArray(n) { i ->
            kotlin.math.sqrt(real[i] * real[i] + imag[i] * imag[i])
        }
    }
}
