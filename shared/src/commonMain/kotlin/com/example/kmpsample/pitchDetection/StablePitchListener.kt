package com.example.kmpsample.pitchDetection

import androidx.compose.ui.util.fastFirstOrNull
import com.example.kmpsample.signalProcessing.WindowedAudioSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/// try to write myself
class StablePitchListener(
    private val pitchListener: PitchListener = PitchListener(
        WindowedAudioSource()
        )
) {
    private val minReportThreshold = 7;
    private val windowSize = 10;

    fun listen(): Flow<String?> {
        val recentlyReported = ArrayDeque<String?>()

         return pitchListener.noteFlow().map { note ->
            recentlyReported.addFirst(note)
            if(recentlyReported.size > windowSize) recentlyReported.removeLast()

//            val recentNoteCount = recentlyReported.count()
//            if(recentNoteCount>minReportThreshold) note else null
             val mostCommon  = recentlyReported.filterNotNull()
                 .groupingBy { it }
                 .eachCount()
                 .maxByOrNull { it.value }

             if (mostCommon != null && mostCommon.value > minReportThreshold) mostCommon.key else null
        }
    }
}