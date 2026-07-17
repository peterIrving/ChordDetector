package com.example.kmpsample.signalProcessing

// Read window is different from buffer. Buffer is incomming info, read window is the proccessed info
class RingBuffer(private val capacity: Int) {
    private val buffer = FloatArray(capacity)
    private var writePos = 0
    private var available = 0

    val isFull: Boolean get() = available == capacity

    fun write(samples: FloatArray){
        for (s in samples) {

            buffer[writePos] = s
            // loops back to starting position if buffer fills up?
            writePos = (writePos + 1) % capacity
            if (available < capacity) available++
        }
    }

    // TODO: current behavior = max-overlap sliding window (hop size == incoming chunk size,
    // not something I control). Fine for smooth dB metering, but wasteful/redundant once
    // doing heavier analysis (FFT etc), since near-identical windows get reprocessed on
    // every chunk. Revisit: add explicit hopSize param, only emit once `available` samples
    // since last emission >= hopSize, instead of emitting on every `isFull()` check.
    fun readWindow(): FloatArray {
        // return capacity-sized array in correct order, starting from oldest
        val out = FloatArray(capacity)
        for (i in 0 until capacity) {
            // honestly over my head
            out[i] = buffer[(writePos + i) % capacity]
        }
        return out
    }
}