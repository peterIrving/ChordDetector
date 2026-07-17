package com.example.kmpsample.signalProcessing

import kotlinx.coroutines.flow.Flow

interface AudioPlayer {
    fun samples(): Flow<FloatArray>
}

expect fun getAudioPlayer(): AudioPlayer;
fun ByteArray.toFloatArray(length: Int): FloatArray {
    val out = FloatArray(length / 2)
    for (i in out.indices) {
        val low = this[i * 2].toInt() and 0xFF
        val high = this[i * 2 + 1].toInt()
        val sample = ((high shl 8) or low).toShort()
        out[i] = sample / 32768f  // normalize 16-bit signed range to -1.0..1.0
    }
    return out
}