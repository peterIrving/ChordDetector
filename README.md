# README - Kotlin Multiplatform Real-Time Chord Detection

## Scope
Listens to a live microphone signal and identifies the chord being played in real time.
The entire DSP pipeline (mic -> windowing -> FFT -> chroma -> chord match) lives in shared
Kotlin `commonMain` and runs on all three targets. Only mic capture is platform-specific.

Platform status: all three targets run, but not equally polished. Desktop/JVM is the reference
and most reliable. iOS runs but is finnicky (the OS negotiates its own mic sample rate, see iOS
Platform Differences). Android runs via `AudioRecord` but is the least thoroughly tested.

This repo is a study in DSP pipeline staging — how a real-time audio signal chain is broken into
small, shared, testable stages. (For an architecture/BLE-focused sample, see the companion KMP
Bluetooth project.)

## Overview
Kotlin Multiplatform project targeting Desktop (JVM), iOS and Android. The signal-processing
chain is written once and shared — the only `expect`/`actual` boundary is the microphone, since
each platform exposes audio through a different native API. Everything downstream of the raw
sample stream is common code, and the UI is shared too (Compose Multiplatform), so each platform
module is just a thin host.

## The DSP pipeline
Each stage is a small, testable unit. Data flows as a coroutine `Flow`, one analysis window at a time:

```
mic samples          WindowedAudioSource        SpectrumAnalyzer            ChromaAnalyzer         ChordMatcher
Flow<FloatArray>  ->  RingBuffer (4096)     ->   silence gate -> Hann   ->   12-bin chroma    ->   cosine similarity
(AudioPlayer)        emits AudioWindow           -> FFT -> magnitudes        (pitch classes)       vs chord templates
```

### 1. Capture — `AudioPlayer` (expect/actual)
Emits a `Flow<FloatArray>` of raw PCM samples normalized to `-1.0..1.0`, plus the `sampleRate`.
This is the only platform-specific piece: `JVMAudioPlayer` (javax.sound.sampled), `AndroidAudioPlayer`
(`AudioRecord`), `IOSAudioPlayer` (`AVAudioEngine` input tap).

### 2. Windowing — `WindowedAudioSource` / `RingBuffer`
FFT needs a fixed block of samples, not a single amplitude — frequency is an oscillation over time,
so you have to observe a span of samples to measure it. Incoming chunks are written into a 4096-sample
`RingBuffer`; once full it emits an `AudioWindow` (samples + sampleRate + capture-time/sample-offset
provenance for logging). Window size sets the frequency resolution (`sampleRate / windowSize` Hz per bin).
Known limitation: hop size is currently uncontrolled — once the ring is full every incoming chunk
re-emits a near-identical window, so windows overlap ~90%+ and get fully re-analyzed. An explicit hop
size is the obvious optimization for long sessions on mobile.

### 3. Spectrum — `SpectrumAnalyzer` -> `HannWindow` -> `FFT`
- **Silence gate:** RMS -> dB; windows below `-50 dB` are dropped before any FFT work.
- **Hann window:** the FFT assumes the sample block loops forever. Real audio doesn't line up at the
  seam, and that discontinuity leaks false energy across bins (spectral leakage). A Hann taper fades both
  edges to zero first, trading a slightly wider peak for much less leakage.
- **FFT:** in-place radix-2 Cooley-Tukey (`FFT.kt`). Requires a power-of-2 size because it recursively
  splits the array into even/odd halves — checked with the `n and (n - 1) == 0` bit trick.
- **Magnitudes:** only the first `N/2` bins are returned. For real input the spectrum is mirror-symmetric,
  and Nyquist caps meaningful content at half the sample rate — the upper half is a redundant reflection.

### 4. Pitch classes — `ChromaAnalyzer` / `ChromaVector`
Chord identity depends on *which* notes are present, not their octave. Each magnitude bin is mapped to a
frequency, then to a MIDI number mod 12, folding all energy into a 12-element chroma vector (C, C#, ... B).
Bins below a min frequency / noise floor are skipped; the vector is normalized.

### 5. Chord match — `ChordMatcher` / `ChordTemplates`
The 12-d chroma is compared against a bank of chord templates (major / minor / maj7 / dom7 / min7 for each
of the 12 roots) using **cosine similarity** — it measures the angle between vectors, not magnitude, so it
ignores how loud the input was and only cares whether energy landed on the same pitch classes. Best match
wins, with the similarity score as a confidence.

## Project structure

### ./shared/src/commonMain/
The whole DSP pipeline, the `ChordListenerViewModel`, and the Compose Multiplatform UI (`App.kt`,
`ChordListenerView.kt`, `ChromaView.kt`). `signalProcessing/` (capture interface, ring buffer,
windowing, FFT, RMS/dB), `pitchDetection/` (spectrum, chroma, note mapping), `chords/` (templates,
matcher, cosine similarity). Platform-agnostic — this is the shared "core".

### ./shared/src/jvmMain/ · androidMain/ · iosMain/
The `actual` mic capture per platform. Everything else in the pipeline is inherited from `commonMain`.

### ./desktopApp/
Compose Desktop app. The reference target — the pipeline is proven here.

### ./androidApp/ · ./iosApp/
Thin platform hosts that embed the shared Compose UI — Android via an `Activity`, iOS via a SwiftUI
wrapper around `MainViewController` (`ComposeUIViewController`). No platform-specific screens.

#### Android Platform Differences
Mic capture requires the `RECORD_AUDIO` runtime permission. Capture is implemented (`AudioRecord`) but
not yet verified on a device.

#### iOS Platform Differences
`AVAudioSession` does not guarantee the requested sample rate — the OS picks its own, so `IOSAudioPlayer`
reads back the *actual* rate from the input node and carries that through the pipeline. This negotiation
is the main reason iOS behavior is currently finnicky.

## Running the app
- Desktop: `./gradlew :desktopApp:run`
- Android: open the project in Android Studio, sync gradle, run
- iOS: open `./iosApp/` in Xcode, run on a device (mic capture needs real hardware)

## Status / next steps
- All three targets run; desktop is the most reliable, mobile is rougher.
- Detection is input-level dependent: the silence gate (`-50 dB`) and noise floor are tuned for the
  desktop mic. Consistent cross-device results need input-level normalization and/or per-platform
  threshold tuning — not sample-rate changes. (See `docs/dsp_concepts.md` for the tunable knobs.)
- Explicit hop size to stop reprocessing near-identical windows (real CPU/battery win on long sessions).
- DSP-math unit tests (FFT of a pure sine lands in the expected bin; matcher IDs a synthetic C-major chroma).
