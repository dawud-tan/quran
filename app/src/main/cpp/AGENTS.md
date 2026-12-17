# Native T3 alarm tone

`NadaT3.java` calls `libnada_t3.so` through JNI. `nada_t3.cpp` runs the Oboe stream with `oboe::Usage::Alarm` so alarm volume controls it independently of media volume. `gelombang_t3.{h,cpp}` holds the waveform and must remain compilable with plain C++17, free of Oboe, JNI and Android.

- Keep `android.buildFeatures.prefab = true` and `-DANDROID_STL=c++_shared` in the app build. Oboe's AAR provides the CMake package through prefab. If `find_package(oboe REQUIRED CONFIG)` fails, check prefab before changing package lookup paths. Build all four ABIs with `./gradlew :app:buildCMakeDebug --console=plain` and follow the APK and JNI checks in [app/AGENTS.md](../../../AGENTS.md).
- `POLA` is the single source for the ISO 8201/NFPA 72 T3 pattern: 0.5 s on, 0.5 off, 0.5 on, 0.5 off, 0.5 on and 1.5 off, for four seconds per cycle. `FREKUENSI` is the deliberate 520 Hz low tone for waking sleepers. Keep it integral. If `520/sampleRate` reduces to `p/q`, phase at frame `n` is `(n*p) mod q`, and the wave repeats at 1200 frames at 48 kHz and 2205 at 44.1 kHz. Preserve the integer phase so each burst is bit-identical.
- Match the cosine Fourier form in Nayuki's `GenerateSquareWave.java`: `a_k = sin(k*d*pi)*2/(k*pi)` and `x = a_0 + sum(a_k*cos(k*phi))`. This starts the burst on the plateau. Preserve the harmonic count `sampleRate/(frequency*2)`, the band limit below Nyquist, high-to-low summation with Neumaier compensation, and the 5 ms edge fades. Keep `-ffast-math` off to preserve compensation.
- `AMPLITUDO = 0.5` matches the reference. Nominal peak is about 0.5896 (1.179× Gibbs overshoot) and burst RMS about 0.4947. The old clipped OGGs had RMS 0.78, about 4 dB louder. If changing loudness, adjust `AMPLITUDO` and check peak headroom. About 0.84 is the clipping threshold.
- Build the burst buffer in `mulai()` on the calling thread. In `onAudioReady` copy buffered chunks or fill silence. Keep locks, allocation, logging, per-frame synthesis and Java callbacks out of the audio thread.
- `mulai(putaran)` returns exact duration in milliseconds for Java's delayed continuation. With `NadaT3.TANPA_BATAS` it returns 0 and loops until `berhenti()`. A negative result means the stream failed to open. The header's unconditional 45-cycle comment is stale. The service uses 45 cycles when non-subuh stop controls are unavailable, one for subuh, and unlimited playback otherwise.
- Make rhythm and frequency changes through `POLA` and `FREKUENSI`, then rerun the offline check. The Claude note that these edits suffice for a sixth prayer conflicts with the app's schedule/settings layout guidance. See [app/src/main/AGENTS.md](../AGENTS.md) before changing prayer count.

## Offline waveform check

After changing the waveform, follow the rendering recipe under “Verifying the tone without a device” in the [original build verifier](../../../../.claude/agents/build-verifier.md#verifying-the-tone-without-a-device). The recipe is a C++ harness and numerical reference. Create scratch files with the environment's file tools. Build the harness with `g++ -std=c++17 -O2 -Wall -Wextra` and the native source directory on the include path. Render one cycle of raw float32 at both 48000 and 44100 Hz and measure with NumPy. Report measured values.

| Property | Reference |
| --- | --- |
| Cycle length | Exactly 4.000000 s |
| Peak and burst RMS | About 0.5896 and 0.4947 |
| Odd harmonics | Within 0.01 dB of `20*log10(1/k)` through the highest harmonic below Nyquist |
| Even harmonics | Below −170 dB |
| Above Nyquist | Below −180 dB |
| Burst DC | Below 1e-5 |

For synthesis changes, also compare against the Nayuki formula sample by sample. The recorded reference difference outside the 5 ms fades is at most 2.98e-8 (about a quarter of a float ULP). The fades differ by up to 0.58 by design. The harness checks a single cycle. Follow [alarm device verification](../java/com/quran/kiblat/salat/alarm/AGENTS.md#device-verification) to check actual playback and routing.