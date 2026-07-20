package com.example.kmpsample.chords

import kotlin.math.sqrt

class ChordTemplates {
    private val noteIndex = mapOf(
        "C" to 0, "C#" to 1, "D" to 2, "D#" to 3, "E" to 4, "F" to 5,
        "F#" to 6, "G" to 7, "G#" to 8, "A" to 9, "A#" to 10, "B" to 11
    )

    fun majorTemplate(note: String): FloatArray = chordTemplate(note, intArrayOf(0, 4, 7))
    fun minorTemplate(note: String): FloatArray = chordTemplate(note, intArrayOf(0, 3, 7))

    private fun chordTemplate(root: String, intervals: IntArray): FloatArray {
        val rootIndex = noteIndex.getValue(root)
        val template = FloatArray(12)
        for (interval in intervals) {
            template[(rootIndex + interval) % 12] = 1f;
        }
        return template;
    }
}

fun cosineSimilarity(a: FloatArray, b: FloatArray): Float {
    var dot = 0f; var normA = 0f; var normB = 0F
    for (i in a.indices){
        dot += a[i] * b[i]
        normA += a[i] * a[i]
        normB += b[i] * b[i]
    }
    if(normA == 0f || normB == 0f) return 0f
    return dot / (sqrt(normA) * sqrt(normB))
}
