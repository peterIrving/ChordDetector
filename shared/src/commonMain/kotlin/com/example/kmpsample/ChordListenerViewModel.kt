package com.example.kmpsample

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kmpsample.chords.ChordMatch
import com.example.kmpsample.chords.ChordMatcher
import com.example.kmpsample.pitchDetection.ChromaListener
import com.example.kmpsample.pitchDetection.ChromaVector
import com.example.kmpsample.signalProcessing.WindowedAudioSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChordListenerViewState (
    val chordMatch: ChordMatch?,
    val chromaVector: ChromaVector?,
    // Provenance of the analyzed window — useful for logging/replay (see Frame).
    val captureTimeMs: Long,
    val sampleOffset: Long,
)

class ChordListenerViewModel(private val chromaListener: ChromaListener): ViewModel( ) {
    private val _state = MutableStateFlow<ChordListenerViewState?>(null)
    val state: StateFlow<ChordListenerViewState?> = _state.asStateFlow()

    private val chordMatcher = ChordMatcher()

    init {
        viewModelScope.launch {
            chromaListener.listen().collect { frame ->
                val match = chordMatcher.match(frame.value)
                if (match != null) {
                    _state.update {
                        ChordListenerViewState(match, frame.value, frame.captureTimeMs, frame.sampleOffset)
                    }
                }
            }
        }

    }
}