package com.example.kmpsample.pitchDetection

/**
 * The twelve pitch classes of equal temperament, ordered so that [ordinal] doubles
 * as the chroma-vector index (0 = C ... 11 = B). This is the single source of truth
 * for note naming — chroma binning, chord templates, and display all index off it.
 */
enum class PitchClass(val displayName: String) {
    C("C"), Cs("C#"), D("D"), Ds("D#"), E("E"), F("F"),
    Fs("F#"), G("G"), Gs("G#"), A("A"), As("A#"), B("B");

    companion object {
        /** Pitch class of a MIDI note number, guarding against negative mod for very low notes. */
        fun ofMidi(midiNumber: Int): PitchClass = entries[((midiNumber % 12) + 12) % 12]
    }
}

/** A pitch class that survived a chroma threshold, paired with its (normalized) weight. */
data class ActiveNote(val pitch: PitchClass, val weight: Float)
