package com.example.kmpsample

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kmpsample.pitchDetection.ChromaListener
import com.example.kmpsample.signalProcessing.AudioPlayer
import com.example.kmpsample.signalProcessing.WindowedAudioSource
import org.jetbrains.compose.resources.painterResource

import kmpsample.shared.generated.resources.Res
import kmpsample.shared.generated.resources.compose_multiplatform

@Composable
//@Preview - cant preview with injected objects
fun App(audioPlayer: AudioPlayer) {
    MaterialTheme {
        val chromaListener = ChromaListener(WindowedAudioSource(audioPlayer))
        val viewModel = remember { ChordListenerViewModel(chromaListener) }
        ChordListenerView(viewModel)
    }
}