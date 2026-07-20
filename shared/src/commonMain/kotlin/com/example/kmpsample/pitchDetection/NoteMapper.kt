package com.example.kmpsample.pitchDetection

import kotlin.math.log2
import kotlin.math.roundToInt

object NoteMapper {
    val noteNames = listOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")
    private const val A4_FREQUENCY = 440.0
    private const val A4_MIDI_NUMBER = 69 // standard MIDI note number for A4

    fun frequencyToNoteName(frequency: Double): String {
        val midiNumber = (A4_MIDI_NUMBER + 12 * log2(frequency/A4_FREQUENCY)).roundToInt()
        val noteIndex = ((midiNumber % 12) + 12) % 12
        val octave = midiNumber / 12 - 1
        return "${noteNames[noteIndex]}$octave"
    }

}