# DSP Interview Prep

Concepts to be able to explain unaided (no notes), in the context of this codebase's
audio pipeline: mic samples -> `RingBuffer`/`WindowedAudioSource` -> Hann window ->
`FFT` -> magnitude spectrum -> `PitchDetector` (HPS) / `ChromaAnalyzer` -> `ChordMatcher`.

## Open items / follow-ups

- **Hop size is currently uncontrolled and likely a real bottleneck.** `RingBuffer.isFull`
  stays `true` forever once the buffer first fills, so every incoming mic chunk (much
  smaller than the 4096-sample window) triggers a brand-new full window emission. Effective
  hop size = whatever chunk size the platform's mic API delivers, not something we choose.
  Consecutive emitted windows end up overlapping by ~90%+ of their samples, so a full
  FFT + HPS + chroma computation reruns on nearly-identical data on every chunk. Worth
  implementing an explicit hop size (only emit a new window once >= hopSize new samples
  have arrived since the last emission) — this is a real CPU/battery cost on mobile,
  especially relevant for long-running (10+ minute) recording sessions.

- **Note-name/type duplication across files makes the codebase harder to reason about.**
  Four separate lists all encode the same 12 note names and have to stay in sync by
  convention: `NoteMapper.noteNames`, `ChordMatcher`'s `roots`, `ChordTemplates.noteIndex`,
  and `ChromaView`'s `noteLabels`. Separately, `FloatArray` is reused to mean at least four
  different things (raw time-domain samples, magnitude spectrum, 12-element chroma/pitch-class
  vector, chord template) with nothing in the type system distinguishing them at a call site.
  Worth consolidating to one source of truth for note names and giving the 12-element
  pitch-class vectors their own type. Good example of "how do you improve a codebase you
  already shipped" if that comes up.

## Concepts

### Window size vs. hop size
- Window size = how many samples are analyzed together in one FFT. Controls frequency
  resolution (Hz-per-bin = sampleRate / windowSize) and latency (bigger window = coarser
  time resolution, since you need to wait for that many samples to accumulate).
- Hop size = how far the window advances before the next analysis runs, i.e. how much new
  data is required before re-emitting. Independent from window size. Hop < window means
  overlapping windows (smoother output, more compute); hop == window means no overlap.

### Why you need a window of samples at all
- A single sample is one amplitude value at one instant — frequency is a measure of how
  fast a signal oscillates over time, so you need to observe multiple samples across a
  span of time to detect any oscillation pattern at all.

### Bins and bin-to-frequency
- FFT output bin `k` corresponds to frequency `k * sampleRate / windowSize`.
- Bigger window -> smaller Hz-per-bin -> finer ability to distinguish close pitches.

### Nyquist frequency, and why `FFT.magnitudes()` only returns N/2 bins
- Sampling theorem: with a fixed sample rate (44100 Hz here), the highest frequency you can
  ever accurately represent is half the sample rate (22050 Hz) — the Nyquist frequency. You
  need at least 2 samples per cycle to detect that oscillation happened at all; anything
  faster either isn't captured or gets misread as a slower frequency ("aliasing"). This is a
  hard physical ceiling on what the samples can describe, not a code choice.
- Separately, for **real-valued** input (actual mic amplitudes, no imaginary component), FFT
  output is always symmetric: bin `N-k` is the complex conjugate (mirror image) of bin `k`.
  So the second half of the output array is a redundant reflection of the first half, not new
  frequency content. That's why `magnitudes()` only bothers returning `real.size / 2` — the
  first half already covers 0 Hz up to Nyquist, and the rest is a mirror.

### Why the FFT requires a power-of-2 window size
- This is a radix-2 Cooley-Tukey FFT (see `bitReverseReorder` + the doubling `size` loop in
  `FFT.transform`): it works by recursively splitting the array in half — even-indexed
  samples vs. odd-indexed — then splitting each half in half again, down to individual
  samples, then combining back up. That only divides evenly at every level when N is a power
  of 2. A non-power-of-2 size (e.g. 4000) would hit an odd count partway through the
  recursive split and break the even/odd bit-reversal scheme. (Real-world usage often just
  zero-pads up to the next power of 2 rather than using a slower "mixed-radix" FFT that
  handles arbitrary sizes.)
- The code checks this with `n and (n - 1) == 0` — a standard bit trick (also used in things
  like hashmap capacity checks), not something specific to FFT: a power of 2 in binary is a
  single `1` bit followed by zeros (e.g. 4096 = `0001 0000 0000 0000`). Subtracting 1 flips
  that `1` to `0` and every trailing `0` to `1` (borrow cascades through the zeros, same as
  decimal `4000 - 1 = 3999`), giving `0000 1111 1111 1111`. ANDing the two together finds no
  overlapping `1` bits only when there was exactly one `1` bit to start — i.e., only when N
  was a power of 2. Any other N has more than one `1` bit, so some overlap survives the AND
  and the result is nonzero.

### Harmonic Product Spectrum (HPS)
- A true fundamental frequency has energy not just at its own bin but at integer multiples
  (2x, 3x, 4x...) — harmonics. Downsampling the spectrum by each harmonic factor and
  multiplying them together reinforces the fundamental's bin and suppresses spurious peaks.

### Parabolic interpolation
- The true peak frequency rarely lands exactly on a bin center. Fitting a parabola through
  the peak bin and its two neighbors gives a sub-bin estimate of where the true peak sits,
  sharpening frequency accuracy beyond the FFT's bin resolution.

### Why window (Hann) before FFT — spectral leakage
- The FFT mathematically assumes the window of samples repeats forever (loops back on
  itself). A real audio slice almost never has matching amplitude at its very start and end,
  so that assumed "loop" has an abrupt jump at the seam. A sudden jump is itself a
  high-frequency event, so the FFT spreads (leaks) energy across many bins that aren't
  actually present in the real signal — this blurs the spectrum and hurts pitch/chroma
  accuracy. Called **spectral leakage**.
- The Hann window (`0.5 * (1 - cos(2*pi*i/(n-1)))`) is a raised-cosine taper: `0` at the
  first sample, `1` in the middle, `0` at the last sample. Multiplying samples by this curve
  fades both edges of the window toward zero before the FFT runs, so there's no more sharp
  discontinuity when it "loops." Tradeoff: slightly wider/blurrier main peak in exchange for
  much less false energy leaking into neighboring bins — net win for spectral clarity.

### Chroma vectors
- Folds all detected energy into 12 pitch classes (C, C#, D, ... B) regardless of octave,
  by mapping each bin's frequency to a MIDI number mod 12. Used because chord identity
  depends on which notes are present, not which octave they're in.

### Cosine similarity for chord matching
- Chord templates and the observed chroma vector are both 12-dimensional vectors. Cosine
  similarity measures the angle between them (not magnitude), which is why it fits here —
  it doesn't care how loud the input was, only whether energy landed on the same pitch
  classes as the template.
