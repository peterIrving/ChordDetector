# DSP concepts behind the pipeline

Reference for the signal-processing concepts this repo's audio pipeline is built on:
mic samples -> `RingBuffer` / `WindowedAudioSource` -> Hann window -> `FFT` ->
magnitude spectrum -> `ChromaAnalyzer` -> `ChordMatcher`.

## Window size vs. hop size
- Window size = how many samples are analyzed together in one FFT. Controls frequency
  resolution (Hz-per-bin = sampleRate / windowSize) and latency (bigger window = coarser
  time resolution, since you need to wait for that many samples to accumulate).
- Hop size = how far the window advances before the next analysis runs, i.e. how much new
  data is required before re-emitting. Independent from window size. Hop < window means
  overlapping windows (smoother output, more compute); hop == window means no overlap.

## Why you need a window of samples at all
- A single sample is one amplitude value at one instant — frequency is a measure of how
  fast a signal oscillates over time, so you need to observe multiple samples across a
  span of time to detect any oscillation pattern at all.

## Bins and bin-to-frequency
- FFT output bin `k` corresponds to frequency `k * sampleRate / windowSize`.
- Bigger window -> smaller Hz-per-bin -> finer ability to distinguish close pitches.

## Nyquist frequency, and why `FFT.magnitudes()` only returns N/2 bins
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

## Why the FFT requires a power-of-2 window size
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

## Why window (Hann) before FFT — spectral leakage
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

## Chroma vectors
- Folds all detected energy into 12 pitch classes (C, C#, D, ... B) regardless of octave,
  by mapping each bin's frequency to a MIDI number mod 12. Used because chord identity
  depends on which notes are present, not which octave they're in.

## Cosine similarity for chord matching
- Chord templates and the observed chroma vector are both 12-dimensional vectors. Cosine
  similarity measures the angle between them (not magnitude), which is why it fits here —
  it doesn't care how loud the input was, only whether energy landed on the same pitch
  classes as the template.

## Tuning the pipeline
The pipeline's behavior is set by a handful of constants — most in `ChromaAnalyzerConfig`
and `WindowedAudioSource`. They trade off frequency resolution, latency, compute, and
sensitivity. The important distinction: some knobs are **absolute** (depend on input
loudness / mic gain, so they behave differently per device) and some are not.

### Window size (`WindowedAudioSource`, default 4096)
- Bigger window -> finer frequency resolution (`sampleRate / windowSize` Hz per bin), but
  higher latency (you wait for more samples) and more compute per FFT.
- Smaller window -> lower latency and cheaper, but coarser bins — worse at separating close
  low notes. At 44100 Hz, 4096 samples ≈ 10.7 Hz/bin and ≈ 93 ms of audio per window.
- Must stay a power of 2 (radix-2 FFT).
- Rule of thumb: pick the smallest window that still resolves the lowest note you care about
  (e.g. a guitar low E is ~82 Hz — you need bins fine enough to place it).

### Hop size (currently uncontrolled — hop == incoming chunk size)
- Smaller hop -> more overlap between windows -> smoother output, more compute.
- Larger hop -> less compute, but more time between analyses (coarser time resolution).
- Adding an explicit hop is the main performance lever for long-running sessions; right now
  every incoming chunk re-emits a near-identical full window.

### Sample rate (`AudioPlayer`, 44100)
- Sets the Nyquist ceiling (`sampleRate / 2`) and, together with window size, the Hz-per-bin
  and window duration.
- It's threaded through the frequency math, so a device that negotiates a different rate
  (e.g. iOS returning 48000) self-corrects — the bin->frequency mapping stays right. This is
  **not** a consistency knob; changing it mainly shifts resolution/latency, not correctness.

### Silence gate (`silenceDbThreshold`, -50 dB)
- Windows quieter than this (by RMS in dB) are dropped before any FFT work. Raise it toward 0
  to ignore more quiet/background input; lower it (more negative) to analyze quieter signals.
- **Absolute / level-dependent** — it compares against real input loudness, which depends on
  mic gain. This is the single biggest source of cross-device inconsistency.

### Noise floor (`noiseFloor`, 2.0)
- Per-bin magnitude cutoff: bins weaker than this don't contribute to the chroma. Raise it to
  reject spurious low-energy bins (cleaner chroma, but may drop real quiet notes); lower it to
  include more (noisier chroma).
- Also **absolute** — FFT magnitude scale depends on input level and windowing, so like the
  silence gate it behaves differently across devices.

### Min frequency (`minFrequency`, 70 Hz)
- Bins below this frequency are ignored. Set it near the lowest note you expect (≈80 Hz for
  guitar) to cut DC offset and low-frequency rumble without discarding real notes.

### Input-level normalization (not present yet — the fix for cross-device consistency)
- Because the silence gate and noise floor are absolute, differing mic gain makes them fire
  differently on each device. Normalizing each window's amplitude (divide by peak or RMS, or a
  simple AGC) *before* the gates turns those thresholds into relative ones, so the same config
  ports across desktop and mobile. This is the honest fix for the platform inconsistency — not
  changing the sample rate.

### Chord templates (`ChordTemplates`)
- Currently binary present/absent per pitch class. You could weight root/third/fifth
  differently, or add more chord types. More templates = finer distinctions but a higher chance
  of near-ties in cosine similarity (lower confidence margins).

**A practical tuning order:** set window size for your resolution/latency need -> normalize input
level -> set the silence gate and noise floor against that normalized level -> set min frequency
to your instrument's range.
