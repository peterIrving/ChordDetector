package com.example.kmpsample.pitchDetection

import kotlin.math.roundToLong

///TODO how to sync up the weights/notename logic in note mapper?
data class ChromaVector(val weights: List<Float>) // 12 elements, index 0=C ... 11=B

{
   fun activeNotes(threshold:Float = 0.67f): List<Pair<String, Float>> = weights
       .withIndex()
       .filter { (_, mag) -> mag >= threshold }
       .map {(index, mag) -> NoteMapper.noteNames[index] to mag }

    fun displayString(threshold: Float = 0.69f): String =
        activeNotes(threshold).joinToString(" | ") { (note, magnitude) -> "$note - $magnitude" }

}