package com.example.kmpsample.signalProcessing

import kotlinx.coroutines.flow.Flow

class IOSAudioPlayer: AudioPlayer {
    override fun samples(): Flow<FloatArray> {
        TODO("Not yet implemented")
    }

}

actual fun getAudioPlayer(): AudioPlayer = IOSAudioPlayer()