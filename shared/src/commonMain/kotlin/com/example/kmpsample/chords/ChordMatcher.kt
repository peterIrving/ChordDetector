package com.example.kmpsample.chords

import com.example.kmpsample.pitchDetection.ChromaVector
import com.example.kmpsample.pitchDetection.PitchClass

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
            val templates = mutableMapOf<String, FloatArray>()
            for (root in PitchClass.entries) {
                val name = root.displayName
                templates["$name major"] = ChordTemplates.majorTemplate(root)
                templates["$name minor"] = ChordTemplates.minorTemplate(root)
                templates["$name maj7"] = ChordTemplates.major7Template(root)
                templates["$name dom7"] = ChordTemplates.dom7Template(root)
                templates["$name min7"] = ChordTemplates.minor7Template(root)
            }
            return templates
        }
    }
}