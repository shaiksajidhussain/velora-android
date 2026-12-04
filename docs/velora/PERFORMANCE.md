# VELORA Android: performance notes

**These numbers are from the Android emulator. They say nothing about battery life or real-device speed.**

Setup: AVD *Medium Phone API 36.1* (arm64, 2 GB RAM) on a Mac that was also running Gradle. The emulator was memory-starved (load average about 33, kswapd active), so all timings are noisy.

## Cold start (`am start -W`, 3 runs each)

| Build | Wait time |
|---|---|
| Upstream BitChord (baseline, prod debug) | 73.9 s, 39.2 s, 36.0 s |
| VELORA (prod debug) | 17.2 s, 45.1 s, 39.3 s |

These are dominated by the starved emulator. No difference between the builds can be claimed from them.

## Now Playing, Vinyl Studio, song playing (10 s windows, warm app)

| State | Frames | Janky | App CPU |
|---|---|---|---|
| First build: record turning as a free-running animation (right after launch) | 519 | 18.7% | 76% |
| Record turns **off** (title marquee still scrolling, upstream) | 689–709 | 0.4–2.5% | 20–28% |
| Record turns at **30 fps** (current) | 675 | 2.2% | 35% |

What changed: the record now steps at 30 fps (as on iOS). It stops under Battery Saver, when the player is collapsed, when the song is paused, and when animations are reduced. The scrolling title is upstream behaviour and draws frames in every layout.

Memory, the same session: PSS about 440 MB on the emulator. That includes the debug build, a music stream and artwork caches.

## alpha.1 → alpha.2 (release builds, 10 s windows)

Setup: the same AVD started with `-cores 4 -memory 4096` (command-line only; the AVD file is unchanged). The alpha.1 startup ANRs came from the old one-core setup: the render thread waited 12.9 s for CPU while main was blocked on it.

| Scenario | alpha.1 frames / CPU | alpha.2 frames / CPU |
|---|---|---|
| Home, idle | 613 / 30% | 159 / 13% |
| Home, song playing | 611 / 33% | 87 / 12% |
| Player open, song paused | few frames / 43–67% | 1 frame / 1% |
| App in background, screen off | 0 / 3–4% | 0 / 3–4% |
| Cold start | 0.6–3.2 s (noisy) | 0.6–3.2 s (noisy) |

What changed: Home no longer runs the artwork drift, station loops or motion covers (they kept Home at 60 fps while idle). The title marquee holds 3 s before its first scroll and rests 8 s between scrolls. It doesn't scroll under Battery Saver. Turning Vinyl on or off made no measurable CPU difference. Refresh rate is left to the system: upstream's high-refresh mode is opt-in and off by default. The only wake lock is ExoPlayer's partial lock during playback. Network use couldn't be measured reliably (the reading was 0 KB).

## Rules the code follows

- Backgrounds are still images. Each is rendered once and cached (at most four). Liquid and Liquid Metal are blurred once (14 pt and 28 pt Gaussian, as on iOS) when rendered, never per frame.
- Nothing decorative animates continuously. The only VELORA animations are the launch splash (about 1 s, once per process) and the vinyl turn (above).
- No shaders. No live blur beyond upstream's existing glass.
- The artwork palette is read only when Adaptive Artwork or Artwork Adaptive needs it.
- The day/night schedule wakes once per change of period, not on a timer tick.

Still to do: measure frame time and battery on a physical phone.
