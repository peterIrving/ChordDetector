package com.example.kmpsample.chords

import com.example.kmpsample.pitchDetection.ChromaVector

data class ChordMatch(val name: String, val confidence: Float)

class ChordMatcher(private val templates: Map<String, FloatArray> = defaultTemplates()) {

    fun match(chroma: ChromaVector): ChordMatch? {
        /// compare chroma weights to template
        val best = templates.entries.maxByOrNull { (_, template) ->
            cosineSimilarity(chroma.weights.toFloatArray(), template)
        } ?: return null

        /// compare chroma weights to apparent representation
        val confidence = cosineSimilarity(chroma.weights.toFloatArray(), best.value)
        return ChordMatch(best.key, confidence)
    }
    companion object {
        fun defaultTemplates() :  Map<String, FloatArray>{
            /// TODO refactor - super messy redefining notes here... or are roots/notes different
            val roots = listOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")
            val templates = mutableMapOf<String, FloatArray>()
            for (root in roots) {
                templates["$root major"] = ChordTemplates.majorTemplate(root)
                templates["$root minor"] = ChordTemplates.minorTemplate(root)
                templates["$root maj7"] = ChordTemplates.major7Template(root)
                templates["$root dom7"] = ChordTemplates.dom7Template(root)
                templates["$root min7"] = ChordTemplates.minor7Template(root)
            }
            return templates
        }
    }
}