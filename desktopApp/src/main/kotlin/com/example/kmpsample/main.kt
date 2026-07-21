package com.example.kmpsample

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.kmpsample.signalProcessing.getAudioPlayer
import kotlinx.coroutines.runBlocking

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "KmpSample",
    ) {
        App(getAudioPlayer(44100))
    }
}