package com.example.kmpsample

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.kmpsample.chords.ChordMatcher
import com.example.kmpsample.pitchDetection.ChromaAnalyzer
import com.example.kmpsample.pitchDetection.ChromaListener
import com.example.kmpsample.pitchDetection.PitchListener
import com.example.kmpsample.pitchDetection.StablePitchListener
import com.example.kmpsample.signalProcessing.DBMeter
import com.example.kmpsample.signalProcessing.FFT
import com.example.kmpsample.signalProcessing.HannWindow
import com.example.kmpsample.signalProcessing.WindowedAudioSource
import kotlinx.coroutines.runBlocking

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "KmpSample",
    ) {
        App()
    }
}
//fun main() = runBlocking {
////    WindowedAudioSource().windows().collect { window ->
////        println("window: ${window.size} samples, first few: ${window.take(3)}")
////    }
//    DBMeter().dbFlow().collect { db ->
//        println("db: ${"%.1f".format(db)}")
//    }
//}

//fun main() {
//    val sampleRate = 44100
//    val n = 1024
//    val testFrequency = 440.0 // A4
//
//    val real = FloatArray(n) { i ->
//        kotlin.math.sin(2.0 * Math.PI * testFrequency * i / sampleRate).toFloat()
//    }
//    val windowed = HannWindow.hann(real)
//    val imag = FloatArray(n) // starts at zero
//
//    FFT.transform(windowed, imag)
//    val mags = FFT.magnitudes(windowed, imag)
//
//    val peakBin = mags.indices.maxBy { mags[it] }
//    val peakFrequency = peakBin * sampleRate.toDouble() / n
//
//    println("Peak bin: $peakBin, peak frequency: ${peakFrequency}Hz (expected ~440Hz)")
//}
//
//fun main() = runBlocking {
//    val source = WindowedAudioSource();
//    StablePitchListener(PitchListener(source)).listen().collect { note ->
//        if(note != null) println("Note: $note")
//    }
//}
//
//fun main() = runBlocking {
//    ChromaListener().listen().collect { chromaVector ->
//        val chordMatch = ChordMatcher().match(chromaVector)
//        if (chordMatch != null) println(chordMatch.name + " ${chordMatch.confidence}")
//    }
//}
