# Deliberate behaviours (read before filing a bug)

Behaviours that look like defects but are decisions, with the reason and the test that pins
each one. Report one only if the rationale no longer holds, and say which sentence is wrong.
Check each entry against the tree, not this note. Three review rounds on 2026-09-12
re-reported several of these; that is why this file exists.

This is the short form: the principles that decide most reports, by subject. The full
entries — rationale, measurements, code and test names for all 134 sections through 4.20.1 —
are in the detail files at the end, moved there verbatim. Decisions after the last section
here are one file each in [design-decisions.d/](design-decisions.d/); a new decision is
added there, never here (its README says how). Search all together before reporting:
`grep -rn WORD docs/design-decisions.md design-decisions.detail-*.md docs/design-decisions.d/`.
When a decision changes, edit it in the file that holds it, in the same PR.

Where older and newer entries disagree, the newer wins: 3.0.0 floors and cut defaults
replace the 2.8.0 defaults and the Python 3.9 / FFmpeg 5.x deprecations; `superfast`
(2.16.0) replaces `veryfast` intermediates (2.15.0); join.py has no crossfade by default
(after 4.17.0); crop.py is an alias of fit.py (after 4.18.0); a timeline's size comes from
`fit` (after 3.9.3); an HDR/BT.2020 RGB source is converted with the matrix its line tags
(after 3.10.1 and 4.6.1).

<!-- contents:start -->
**By topic:**

- [Time limits](#time-limits)
- [Dry run, measurement and pending inputs](#dry-run-measurement-and-pending-inputs)
- [Colour, geometry and range](#colour-geometry-and-range)
- [Outputs, files and refusal](#outputs-files-and-refusal)
- [Nothing happens silently; verified means measured](#nothing-happens-silently-verified-means-measured)
- [Time, cuts and joins](#time-cuts-and-joins)
- [Captions, text and speech](#captions-text-and-speech)
- [Delivery, GPU and encoders](#delivery-gpu-and-encoders)
- [Arguments, names and process](#arguments-names-and-process)
- [Detail Files](#detail-files)
- [After 4.17.0 — when a word is said: scenes.py --find (#692)](#after-4170--when-a-word-is-said-scenespy---find-692)

**By release, review or plan** (in the order they were added):



**After these:** one file per decision in [design-decisions.d/](design-decisions.d/), named by the date it was added.
<!-- contents:end -->

## Time limits

- **`FFMPEG_SKILL_TIMEOUT=0` (or `--timeout 0`) means no limit** on any encode or tool run,
  including the sibling-script and MCP outer ceilings; the short read-only version/stream/
  encoder queries keep a 120 s ceiling, because a hang there is a stall, not a long job.
  The 1800 s default protects an unattended agent; 0 is the documented opt-out.
- **The outer ceiling is 4x the per-call limit plus 60 s** — a tool runs several calls,
  each under its own limit; the outer ceiling only ends a child hung for a non-ffmpeg
  reason (SIGTERM, then SIGKILL 15 s later). An ffprobe call is `min(120 s, --timeout)`.
- A `--timeout` that is neither 0 nor waitable, and any non-finite number, is refused in
  one place (`finite_float` for every `type=float`, `parse_time()`).

## Dry run, measurement and pending inputs

- **Measurement passes run under `--dry-run`; only writes are skipped.** probe, check, sync,
  multicam, scenes, cropdetect, report, silence, loudness and stabilize measure for real —
  a plan built on a fake measurement is not a plan — as do a few named cases (multi-line
  `overlay --text` on FFmpeg 8.0–8.1.0, `metadata --auto-chapters`, `cut --snap beats`,
  render/batch stages). The contract lists them `analysis_only`. `verify` accepts
  `--dry-run`, ignores it, and says so.
- **A pending input has no length and no measurement.** A measurement whose input an earlier
  dry-run stage would have written is skipped and recorded
  (`diagnostics.skipped`/`measurement_input_pending`), never faked. `join.py --dry-run`
  plans on a not-yet-existing input whatever `--on-missing` says: named under `pending`,
  kind guessed from its extension, `expected_duration` null while any input is pending.
- Deliberate silence is not an error: `join.py --on-silent` defaults to `warn` at a
  -50 dBFS whole-file peak, and silent tracks, short/repeated join inputs and silent
  waveform inputs warn and refuse only on request. "Found no speech" is not "no engine";
  a failed Whisper engine is a failure, not silence.

## Colour, geometry and range

- **`hdr` is a real HDR signal** (PQ/HLG/Dolby Vision) since 2.0; tools route on
  `bt2020_or_hdr`, so BT.2020 SDR takes the 10-bit HEVC path with tags preserved rather
  than clipping into 8-bit BT.709. `--to-sdr` converts that gamut without a tone map; the
  tone map is for PQ, HLG, Dolby Vision and `--force`. `grid.py` alone composites HDR into
  8-bit SDR without one — an inspection sheet, and it says so.
- **The tag must be true of the pixels.** A BT.601 source is converted to the BT.709 it is
  tagged with; an untagged one is only relabelled (players take untagged SDR as BT.709).
  RGB is converted to BT.709 YUV by an explicit `scale` where it enters (FFmpeg's default
  is BT.601), palette PNGs expanded to RGB first, and an untagged picture meeting a
  converted one is labelled BT.709 so 7.1+ negotiation converts nothing. Drawn colours are
  drawn in BT.709 — by labelling on 7.1+, by an RGB island with masked merge before it, so
  untouched pixels stay bit-identical. Mixed or pre-7.1 drawn pictures are taken to limited
  range first. Not converted: stream copies, ProRes masters, HDR/BT.2020 on its own line.
- `--correct` goes through bt601 on both legs (709 loses ~5 dB more); `--lut` through
  BT.709 float RGB, because a LUT maps the RGB really shown. `--temperature 6500` adds no
  term. `--retag` rewrites the description the stream itself carries (codec `*_metadata`
  bitstream filter), checks stream and first-frame tags, and re-encodes — labelling frames
  with `setparams`, never output options — when it cannot. `check.py` WARNs on BT.601 and
  names `export.py`, not `--retag`: relabelling BT.601 pixels shifts their colours.
- **Geometry uses the displayed frame**: rotation/EXIF applied before measuring, square
  pixels at display aspect for tools that size/crop/place/draw, stored size and SAR kept by
  tools that only re-encode. An odd position is exact in luma, sharing its chroma pair. A
  mostly-bars picture is said (`picture_small_in_frame`), not changed; enlargements are
  Lanczos. Alpha is asked for, never inferred, a lost alpha fails verification, and legal
  levels are counted and judged on the worst frame.

## Outputs, files and refusal

- **An existing output is refused without `--overwrite`, dry runs included**, before ffmpeg
  runs, side files (`.srt`/`.ass`, `--timemap`, `--edl`) counted. A file this run or its
  child wrote is its own; the check repeats at replace time, so a file appearing at the
  target mid-run is refused, not overwritten. Writes go through a hidden sibling temp and
  are replaced only on success.
- **One file per `-o`.** Refused before ffmpeg: a name ffmpeg would expand, a
  playlist-shaped input, a media output with no extension or no muxer, a picture into an
  audio-only extension, an output named like a file the run reads. Outputs are named for
  the container written (`.webm` source → `.mp4`, Matroska audio `.mka`, `.aif`/`.caf`
  16-bit PCM, `.wma` copy-only); FLV is refused for B-frame video, as AVI is.
- **A flag value the tool cannot honour is refused, not ignored** — out of range,
  contradictory, a parameter of a switch that is off, an unknown batch key, an unread brand
  key. Every bad extra input is refused together. Numbers are checked in one place against
  the help's stated range, zero included; a value equal to the default is not checked.
- Every input carries `-protocol_whitelist file`; `FFMPEG_SKILL_ROOTS` bounds inputs and
  outputs and is off by default. `%`, dash-leading and colon paths and non-ASCII Windows
  font paths are handled as the files they name. An incomplete indexed input stops a media
  write (`kind: ffmpeg`, `input_incomplete`) without judging duration or corruption;
  explicit repair keeps its salvage behaviour. Subtitle/data tracks are kept where the
  timeline is untouched, dropped where retimed, both reported; a refused stream costs
  only itself.

## Nothing happens silently; verified means measured

- **Every refusal, skip, fallback or swallowed error leaves a structured record** in the
  `--json` document (`diagnostics`, contract-enum codes), not only prose. A refused plan
  lists every input; records are kept once per run, stderr lines print each time. No
  fallback retries after a classified ffmpeg failure; the one retry (VideoToolbox refused
  → CPU) says so.
- **`verified` is what the tool measured itself**, not a promise about intent; `unverified`
  is a fixed list per tool. A spec miss is `completed`, `verified: false`, exit 0, file
  kept. `retryable` is always `false`; an ffmpeg failure exits 1 whatever ffmpeg returned;
  the flat document is the 2.0 shape (`result_v2` withdrawn). An ordinary edit asks for
  `--json-brief`; the first line, `wrote`, restates measured fields for a reader.
- **Lengths and silences are checked against a yardstick the tool did not make**: export
  holds the written length to the preset maximum, loudness trims to the input, join reports
  the clips' total beside the joined length without failing on the difference, a stream
  ending early or decoding nothing fails. Platform upload limits are guidance (WARN);
  a caller's stated limit FAILs. Output identity is size and mtime, not a hash.
- **A declared change scope is measured, never detected** (`--expect-changed`,
  `--expect-audio-changed`, `--expect-removed`, `--compare-project`): tiles not SSIM, floor
  24 on the 32x18 grid (32/48 on finer `--change-grid`s), 0.1 s audio windows, "not
  compared" FAILs. What the output lost from its source is said (`source_carry`), once.
  `check.py --content` is opt-in and loose: dropouts, flashes, a flat first frame WARN;
  silence is reported, not verified.

## Time, cuts and joins

- **Both streams on one clock**: nothing rebases a stream to its own first sample, so a
  sound starting 0.3 s after its picture stays at 0.3. A window, start or length lands on
  the frame or sample it names — picture windows half a frame from the frames selected,
  sound trimmed to the sample, SMPTE `hh:mm:ss:ff` at the exact rate from the first frame.
  Time grammar: seconds, `mm:ss(.fff)`, `hh:mm:ss(.fff)`, SMPTE with optional `@fps`.
- **Cuts say what they did.** A re-encoded join is not a copy; `--segments` copies only
  identical parts, else re-cuts from the source (≤32 segments per call, Matroska/PCM, 20 ms
  fades). Copies snap to keyframes — an end to the keyframe at or after it — and are
  verified by demuxing against the span keyframes allow; where a copy begins is measured,
  not modelled. A smart cut re-encodes only partial GOPs, only reproducible H.264, and
  falls back saying why. Under one frame is refused; `--remove` is `--segments` reversed;
  join `--copy` is opt-in and a mismatch is refused, not re-encoded.
- Current defaults (3.0.0): a single MP4/MOV copy keeps its edit list, SDR HEVC stays HEVC,
  the VFR guard is `sampled` (`--no-edit-list`, `--no-keep-hevc`, `--vfr-guard average`
  restore 2.x). An accurate cut starts its picture at 0 and keeps one graph format
  (`-reinit_filter 0`), so an in-source tag change is a label.
- **Join is end to end by default**; a crossfade is asked for and `--duration` without one
  is refused. Each clip gets one whole-frame length. J/L cuts keep sync and shorten the
  join. VFR is conformed by `fps` in the graph; a VFR cut's grid lays from its start; a
  start hold/pad keeps its last frame whole. A still where a clip with a length is needed
  is refused, naming `insert.py`; `speed` 0 means no speed change.

## Captions, text and speech

- A burn that draws nothing is a refusal; a cue ends with its picture; whitespace-only text
  flags are missing. Caption floor 4.5 % of frame height, one fitted size per file,
  `--fit-size auto`. Colour emoji is a PNG overlay placed by the wrap's em table;
  `graphics.py`'s ASS route is per text; burnt-in text drops `'` and `%` (no reliable
  escape across CI's FFmpeg versions). Caption/overlay/graphics report measured
  `placement`; render keeps `rendered_placement` unverified. A caller's subtitle times,
  colours and LUTs are read in ASCII 0-9, as ffmpeg reads them.
- `auto` picks Parakeet only for English; whisper.cpp uses `-mc 0`; the skill's code
  downloads nothing, an engine may fetch its model once (faster-whisper runs in-process).
  Filler lists hold disfluencies only; no heuristic fallback without word timings.
  Word-timed cuts convert indices to seconds and nothing more — no editing policy is a
  default — with the onset measured both ways.

## Delivery, GPU and encoders

- **No new tool for a job an existing tool owns**: audiogram in `waveform.py`,
  `--export-timeline`/`--preview` on `render.py`, `--mode delogo` in `redact.py`, repair a
  flag on the copy preset, timed zoom on `fit.py`, audio tracks `audio.py --track`. A
  timeline matches the project's numbers, not a render's; what it cannot carry is reported.
- `--hw` is opt-in, delivery presets need it explicitly, and a build without libx264/265
  uses VideoToolbox without it. GPU `--quality` approximates CRF and says so; dry-run
  `hw.used` is null. House settings: one `FFMPEG_SKILL_ENCODE` variable in
  `apply_common()`, presets keep their codec/CRF, `locked` refuses conflicts. AAC is
  `-aac_coder fast` on FFmpeg 9.1+, to be removed when upstream ends. Intermediates are
  `superfast` only where an encoding export re-encodes them; a template render encodes once.
- A plan is a dry run plus fingerprints, executed only by `render.py`; cache keys read
  mtime in nanoseconds and the ffmpeg version. `batch.py --jobs` caps at
  `min(N, cpu_count, 8)`; an interrupted batch reports every item; `--watch` waits for a
  source to settle and replaces only its own output. The review page runs nothing.

## Arguments, names and process

- **One name per meaning, and a guessed name is answered** (2026-11-20): nothing renamed,
  the decided name added, shared names one type and one choice list, `try:` printed only
  when known and acceptable to the tool. SKILL.md keeps only rows a model needs; tool names
  stay. `--codec`/`--quality` resolve in one place; `--quality`/`--crf` are range-checked
  once in `apply_common()`.
- Floors since 3.0.0: Python 3.10 (stdlib only), FFmpeg/ffprobe 6.1 — older FFmpeg refused,
  older Python only reported. An untested FFmpeg major (6–9) is said, not refused. The
  doctor CVE advisory warns, never fails, never says "vulnerable", and is offline. No child
  gets the caller's stdin.
- `npm test` calls `python3`; the bump commit carries skip-CI; `release.yml` publishes the
  MCP Registry entry after npm and finishes a missed tag only by dispatch on that tag. The
  plugin tree is the npm tarball minus `bin/` plus manifest, `skills/` copy and icon, with
  no MCP registration. `setup` installs FFmpeg only via brew/winget/apt-get when it does
  not run, editing no profile. A recurring defect class gets a guard, not another fix.
- The 2026-09-13/14 external reviews and 1.16.0/1.17.0 records are history — raised,
  decided, deliberately not built — kept so none is re-proposed from scratch.

## Detail Files

Full entries, verbatim, in the order added. Open one with `muse.read` when a report touches
its sections, or grep across all of them. The final section follows this list, as the
contents index requires.

- [design-decisions.detail-01-topics-to-1-15.md](../design-decisions.detail-01-topics-to-1-15.md) — topic sections (time, dry run, colour, outputs, arguments, process), decided for 2.0, 3.0.0 floors, external reviews, 1.15.0 text.
- [design-decisions.detail-02-1-16-to-2-7.md](../design-decisions.detail-02-1-16-to-2-7.md) — 1.16.0 long-form, 1.17.0 throughput, editor handoff, captions, silence, joins, GPU, speech engine.
- [design-decisions.detail-03-2-8-to-2-10.md](../design-decisions.detail-03-2-8-to-2-10.md) — 2.8.0 cuts and defaults decided for 3.0, geometry, accurate cuts, delogo, video layers, FFmpeg 8.0.1, doctor advisory.
- [design-decisions.detail-04-2-11-to-3-1-5.md](../design-decisions.detail-04-2-11-to-3-1-5.md) — nothing happens silently, deprecations, intermediates, check rows, filler, yardsticks, join/copy, compare, export, one clock.
- [design-decisions.detail-05-3-1-5-to-3-3.md](../design-decisions.detail-05-3-1-5-to-3-3.md) — square pixels, delivery masters, legal levels, alpha path, smart cut, source carry, plugin install, change scope.
- [design-decisions.detail-06-compare-and-3-3-to-3-8-7.md](../design-decisions.detail-06-compare-and-3-3-to-3-8-7.md) — change scope for sound/cuts/projects, timed zoom, protocol roots, join default, non-finite numbers, MCP, sample exactness, flag refusals, render/batch audit.
- [design-decisions.detail-07-3-8-8-to-3-8-13.md](../design-decisions.detail-07-3-8-8-to-3-8-13.md) — audits: grouped issues, captions/text, compositing, frame/sample windows, cut points, audio/sync, frame size/colour, CI.
- [design-decisions.detail-08-3-8-14-to-3-8-20.md](../design-decisions.detail-08-3-8-14-to-3-8-20.md) — odd positions/CFR, shared code/MCP, leftovers, side inputs, brand colours, decided items of #510.
- [design-decisions.detail-09-3-8-21-to-3-9-3.md](../design-decisions.detail-09-3-8-21-to-3-9-3.md) — VFR reverse/speedramp/freeze, streams kept, stills, caches, VFR cut grid, audio extensions, timeline size.
- [design-decisions.detail-10-3-10-to-4-5.md](../design-decisions.detail-10-3-10-to-4-5.md) — refused streams, HDR RGB matrix, setup, file names, review page, one name per meaning, number ranges, AAC, stdin, guards, J/L cuts.
- [design-decisions.detail-11-4-6-to-4-17.md](../design-decisions.detail-11-4-6-to-4-17.md) — HDR RGB, audio tracks, placement, copy verification, word cuts, review materials, house encoders, crop in fit, change grid, ASCII digits, preview, brief document, SKILL.md rows.
- [design-decisions.detail-12-4-18-to-end.md](../design-decisions.detail-12-4-18-to-end.md) — FLV/lengths from packets, items of #696, scenes.py --find in full.

## After 4.17.0 — when a word is said: scenes.py --find (#692)

- `scenes.py --find TEXT --words FILE` reads the words file `cut.py --words` reads, with the
  same reader; no `--transcribe` here. Matching is on the words, normalised, never inside
  one; not said is an answer; the times are the words' own; `--find` runs nothing else;
  "when X appears" has no search. Full entry: design-decisions.detail-12-4-18-to-end.md,
  last section. Decisions after this one are files in design-decisions.d/.
