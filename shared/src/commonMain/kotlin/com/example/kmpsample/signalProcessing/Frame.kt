package com.example.kmpsample.signalProcessing

/**
 * A pipeline value tagged with the provenance of the [AudioWindow] it was derived from.
 *
 * Every DSP result traces back to exactly one captured window, so timing metadata lives
 * here at the stage boundary rather than being baked into each domain type. That keeps the
 * domain types (ChromaVector, ChordMatch) as clean values while still letting callers log,
 * measure per-stage latency, or replay a recorded session deterministically.
 *
 * @param captureTimeMs wall-clock time the source window was emitted (epoch millis) — for logs.
 * @param sampleOffset  index of the window's first sample within the stream — a drift-free,
 *                      clock-independent timeline (`sampleOffset / sampleRate` = seconds).
 */
data class Frame<T>(
    val value: T,
    val captureTimeMs: Long,
    val sampleOffset: Long,
)
