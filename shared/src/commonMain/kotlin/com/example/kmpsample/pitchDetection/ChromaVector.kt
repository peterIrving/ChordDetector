package com.example.kmpsample.pitchDetection

data class ChromaVector(val weights: List<Float>) { // 12 elements, index 0=C ... 11=B
    init {
        require(weights.size == 12) { "ChromaVector needs 12 weights (one per pitch class), got ${weights.size}" }
    }

    fun activeNotes(threshold: Float = 0.67f): List<ActiveNote> = weights
        .withIndex()
        .filter { (_, mag) -> mag >= threshold }
        .map { (index, mag) -> ActiveNote(PitchClass.entries[index], mag) }

    fun displayString(threshold: Float = 0.69f): String =
        activeNotes(threshold).joinToString(" | ") { (pitch, magnitude) -> "${pitch.displayName} - $magnitude" }
}