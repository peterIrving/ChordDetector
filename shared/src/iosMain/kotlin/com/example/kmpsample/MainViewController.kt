package com.example.kmpsample

import androidx.compose.ui.window.ComposeUIViewController
import com.example.kmpsample.signalProcessing.getAudioPlayer

fun MainViewController() = ComposeUIViewController {
    val audioPlayer = getAudioPlayer(44100)
    App(audioPlayer)
}