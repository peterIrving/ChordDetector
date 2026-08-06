package com.example.kmpsample.chords

import com.example.kmpsample.pitchDetection.PitchClass

object  ChordTemplates {

    // This doesn't scale well - advanced chord detection would be super annoying
    // if I want to track individual notes, this templating could be too rigid
    // but a multi-note guitar tuner only has to worry about standard tuning frequencies
    fun majorTemplate(root: PitchClass): FloatArray = chordTemplate(root, intArrayOf(0, 4, 7))
    fun major7Template(root: PitchClass): FloatArray = chordTemplate(root, intArrayOf(0, 4, 7, 11))
    fun dom7Template(root: PitchClass): FloatArray = chordTemplate(root, intArrayOf(0, 4, 7, 10))
    fun minorTemplate(root: PitchClass): FloatArray = chordTemplate(root, intArrayOf(0, 3, 7))
    fun minor7Template(root: PitchClass): FloatArray = chordTemplate(root, intArrayOf(0, 3, 7, 10))


    private fun chordTemplate(root: PitchClass, intervals: IntArray): FloatArray {
        val template = FloatArray(12)
        for (interval in intervals) {
            template[(root.ordinal + interval) % 12] = 1f
        }
        return template
    }
}

