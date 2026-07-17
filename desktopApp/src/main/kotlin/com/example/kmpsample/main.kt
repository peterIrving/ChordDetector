package com.example.kmpsample

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.kmpsample.signalProcessing.DBMeter
import com.example.kmpsample.signalProcessing.WindowedAudioSource
import kotlinx.coroutines.runBlocking

//fun main() = application {
//    Window(
//        onCloseRequest = ::exitApplication,
//        title = "KmpSample",
//    ) {
//        App()
//    }
//}
fun main() = runBlocking {
//    WindowedAudioSource().windows().collect { window ->
//        println("window: ${window.size} samples, first few: ${window.take(3)}")
//    }
    DBMeter().dbFlow().collect { db ->
        println("db: ${"%.1f".format(db)}")
    }
}