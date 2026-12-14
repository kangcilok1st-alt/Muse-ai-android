# Design decisions detail — 1.16 long-form, 1.17 throughput, editor handoff, captions, silence, GPU and speech engines

Decisions for 1.16 long-form, 1.17 throughput,
2.1 editor handoff, captions/bad-inputs/silence/joins, 2.6 GPU and 2.7 speech engine. Full
entries — behaviour, rationale, code, pinning test — are in the detail files at the end.
Report a decision only if its rationale no longer holds, naming the wrong sentence; edit the
detail file holding it and update the line here. Tool counts (42, not 43) are the 1.16–2.1
record, not a current claim.

## 1.16.0 — long-form delivery

- No `audiogram.py`: it extends `waveform.py` with additive `--image` (already owns
  showwaves/showspectrum, size/fps/colour, channels, encoder, FFmpeg-5.x `-t` cap); a composite
  is a `render.py` template chain. A new tool is permanent 1.x surface, a second spelling.
- Audiogram `--title`/`--srt`/`--text` are second processes (`graphics.py`, `caption.py`),
  launched since 2.2.4 via `run_tool()`/`child_args()`/`--json` (overwrite/timeout/fast/dry-run
  reach them; failures keep child's kind/code/hint). Intermediates are hidden pid siblings
  (`sibling_temp`, #408), removed on failure — never a caller's `<out>_vis`. Missing
  `--srt`/`--text` refused pre-encode; dry-run `--title` alone passes explicit `--end`.
- `--auto-chapters` in `metadata.py`; detectors moved byte-for-byte to `_common/probe.py`
  (no sibling imports); merge/keep/drop is pure `propose_chapters()` in `_common/decision.py`.
- Chapter timestamps are proposed, never named: titles are `Chapter N`,
  `"titles": "placeholder"`; naming needs content understanding, so a titling request is a
  refusal with the placeholder list offered.
- Only the `--srt FILE:lang` suffix form; no parallel `--lang en,ja` list (can misorder, two
  spellings). A single suffix-less `--srt` still honours `--language`.
- Japanese particle table (`は が を に で と の へ も や から まで より`) is a preference, not
  grammar: particles are enclitic, so prefer a break *after* one, forbid a break *before* one
  (do not strand at line start). Tunable data among fitting breaks; never widens a line or
  changes line count.
- R4 wrap scoring scores both directions: break before an article/preposition 0.2, after it
  0.8. One-sided scoring left greedy width to split phrases; both directions give one whole
  phrase per line (`A third line / the tool times for me`).

## 1.17.0 — throughput

- No new tool: beats→`scenes.py --beats`, filler→`silence.py --filler` (reuses
  `keep_ranges()`, aselect/concat), jobs→`batch.py --jobs`, cache→`render.py --cache`. A 43rd
  tool touches README×4, SKILL×2, package/plugin JSON, contract, references, MCP fixture,
  `TOOL_META`, count test.
- Caption floor 4.5% of frame height everywhere (`ass_units=13`/288 grid, 87 px at 1920):
  safely above ~3.5% mobile floor, not fitted to evals. No per-platform table until measured.
- One fitted caption size per file, not per cue (per-cue sizes look machine-made and break the
  readability/wrap lock); `--fit-size-scope cue` is the opt-in outlier escape, named in result.
- `--fit-size auto` default: `off` ships the four-line-cue defect dark, `on` would silently
  override a stated `--size 30`; `auto` changes only where the skill chose the number. A
  `brand.json` caption size counts as stated.
- `like`/`tipo`/`cioè`/`なんか` are discourse markers, not ordinary filler: first three out of
  defaults, reachable via `--filler-extra`; `なんか` is in the `ja` list (else the flag is
  useless for Japanese), warns on removal, `--filler-keep なんか` restores it. Chinese `啊`
  likewise out of `zh` (sentence-final particle), `--filler-extra 啊` opts in.
- No heuristic filler fallback without word timings: guessing at 0.3 s blips would cut real
  speech silently. Removal needs a measured `start < end`; otherwise refuse, naming `--words`
  and `--transcribe` (same rule as `--snap beats`).
- Render cache key includes the full `ffprobe -version` first line (not major.minor — libx264
  builds differ), skill version, contract version and forwarded flags: a different build
  misses rather than trusting a file it did not write. Cache is opt-in, no default directory.
- `batch.py --jobs` capped `min(N, cpu_count, 8)`, clamped with note (`jobs`/`jobs_requested`
  reported). `--timeout` is whole-batch only when stated or `--jobs > 1`; default sequential
  keeps per-item 1800 s (old folders must not start exiting 124).
- `--beats`/`--filler`/`--jobs`/`--cache` got no SKILL.md request row in 1.17.0 (existing rows
  route, scripts.md carries flags, SKILL.md near its 30,000-byte budget); caption size got one
  as a different answer to an already-routed request; rows for the rest were deferred
  pending eval-18 evidence that agents miss `--filler`/`--snap beats`.
- `--shots` flow: dependency-free 48x27 grayscale, 4 fps, 4x4 blocks, ±3 px — three labels,
  not a field. Zero-shift tie-break stops textureless blocks reading as motion; `agreement`
  separates pan from subject motion.
- `--audio-peaks` writes new `audio_peaks_db`; the long-standing `audio_peaks` `[{time, rms}]`
  keeps its unit and meaning (no key changes type/meaning under the stability guarantee).
- `--speech` reports `speech_music_ratio` (window ZCR over the file's median), not a speech/
  music label: a usable number, not a classifier; the calling agent decides what it means.
- `--speech-aware` composes via `keep_ranges()`/`merge_spans()`, two lists (remove/keep) so
  breaths aren't removed-then-restored; filler in a kept breath still cut. `BREATH_FLOOR`
  0.12 s needs a second shorter silencedetect pass.
- `sync.py` N-source adds optional `more_sources` (`nargs="*"`) instead of renaming `second`:
  an argparse dest is CLI surface and MCP property names derive from dests, so a rename would
  remove an MCP property. `args.sources = [second] + more_sources` built once after parsing.
- `sources` carries the single-source measurement additively (`sources[0]` = top-level
  `offset_seconds`/`confidence` at N=1) so multi-camera callers need no 2-source special case;
  no flat `second` key at N>1, where there is no single second source.
- `multicam.py --switch energy`: loudness every 0.25 s, plain argmax over cameras with video
  (auditable from `cuts`, no second voice-activity model); runs shorter than `--min-shot` fold
  into the next run (previous if last) — never invents or drops a measured switch.
- Multicam needs no render.py stage type: a switch list is already `clips[]` (src, in/out on
  that camera's timeline shifted by its offset). `--edl` writes plain `cut.py --segments`
  lines; camera index is already in JSON `cuts` (`[[start, end, camera], ...]`).

## 2.1.0 — handing the cut to an editor

- `--export-timeline` is a `render.py` option, not a 43rd tool: input and translation are
  render.py's own project reading/validation (`render.export_timeline()`, `_common/timeline.py`).
- Timeline matches project numbers: dissolves centred/trimmed, total = clips minus one
  transition per join. join.py offsets by video length (audio if >1 frame past picture), not
  container duration — renders match to the frame.
- What a timeline cannot carry is reported in `timeline.not_exported` + stderr, never dropped:
  captions, graphics, overlays, silence cut, fit, audio processing, loudness, export preset.
  No second caption/graphics renderer inside FCPXML.
- Sequence frame sized by fit.py's rule (`frame_from_preset()`→`frame_size()`, `aspect_ratio()`
  grammar, `16/9` refused); render delivers that size at any clip count (#506/#526, `fit`
  object beats `frame`). Remaining gap is picture: join.py pads before fit.py crops, so
  multi-clip `frame.fit: crop` keeps bars while the timeline states `fill`.
- Other-aspect clip: FCPXML states `adjust-conform` (`fill` for crop, `fit` for pad; missing
  reads as fit in the DTD); blur has no conform — fitted, blurred background in `not_exported`.
  EDL/OTIO have no conform field, so the reframe goes to `not_exported` with `frame.fit`.
  Each FCPXML asset carries its own source format; the sequence carries the frame's.
- Times read as render.py's stages read them: `clips[].in`/`out` via `parse_time()` at the
  source fps (`frame.fps` does not stand in; picture-less `hh:mm:ss:ff` needs `@fps`), chapter
  `at` with no fps. Unparseable time is `kind: input`, not a traceback.
- Non-object refused (`kind: input`, key named) only where read (sections to `--stop-after`,
  cut clip's `snap`); never-read values stay accepted as in 2.2.1. Both-path refusal deferred
  to a minor release.
- OTIO `source_range` is timeline length with speed in a `LinearTimeWarp` (core OTIO does not
  rescale by effects; speed-scaled source length measured 253 frames for a 225-frame cut).
- Verified: structure/arithmetic (OTIO library + adapters read back at right length; FCPXML
  hand-checked vs Apple 1.10 DTD, incl. `asset-clip` child order). Not verified: an editor
  opening it (none available; OTIO adapter ignores dissolves/markers/retiming). #143 checklist.

## Captions, bad inputs, silence, short inputs, plain joins (2.3.0 / 2.2.4 / 2.2.6 / 2.4.1)

- A caption burn that draws nothing is a refusal (`kind: input`), not a warning: no non-blank
  cue overlaps `[0, duration]`. Some cues outside is a warning with `cues_outside`; no probed
  duration counts every non-blank cue as drawn; `--mode mux` unchecked.
- A cue ends with its picture (#776): `--min-duration` and a cue's own end are held at the
  picture's end in burn and mux, all cue sources, each held cue noted; `caption.extended`
  counts only cues ending later than asked. A cue starting at/after the end keeps its times
  (`cues_outside` in a burn; not dropped from a mux). Later mux tracks keep their files' times.
- Whitespace-only text flags are missing, not text: `graphics.py` maps blank
  title/name/subtitle/text/top/bottom to unset; `overlay.py --text "  "` refused. Non-blank
  text drawn exactly as given.
- Every bad extra input refused together pre-ffmpeg, one `kind: input` with
  `problems: [{flag, path, reason}]` (audio beds; render sources incl. ffprobe; sync/multicam
  too-short). Dry-run too; not-yet-existing stays pending.
- A silent track warns by default, refuses only on request: whole-file peak, -50 dBFS
  threshold, `--on-silent warn|fail` (audio beds and, under `--duck`, the voice; join.py same
  default/threshold). Peak, not mean — a sparse effects track is not silent.
- Non-finite numbers are JSON strings: `print_json` maps ±inf to `"-inf"`/`"inf"`, NaN to
  `null`, `allow_nan=False`. A silent export's note says so; loudness is neither recommended
  nor run by `--normalize` for it.
- `check.py --content` is opt-in (full decode) with loose thresholds: black WARN >10%, FAIL
  ≥95%; frozen WARN longest span > max(3 s, 30%), FAIL ≥95%; silence WARN >50% below -50 dB,
  FAIL ≥95%. Only FAIL means almost certainly broken; default rows unchanged without the flag.
- `check.py`'s `audio` row flags a silent track (≤-50 dBFS peak) even without `--content`:
  FAIL under a loudness target, WARN with none (muted screen recording is legitimate).
- Short (<2 frames; audio-only 0.05 s) or repeated join inputs warn (`short_segments`/
  `duplicates` + notes), never refuse: a repeated intro/loop and a one-frame flash are real
  edits. `verified` and the ffmpeg command unchanged.
- Silent `waveform.py` input warns by default like audio.py (`--on-silent`, -50 dBFS);
  `verified` stays about the render, `silent` is the key to read; `--dry-run` says `null`.
- "Found no speech" is not "no engine": an engine that ran and returned no cue is
  `kind: input`, `reason: "no_speech"`, naming engine and input, not the deleted temp SRT.
- Plain `join.py` gives each clip one length (`clip_length`), as crossfade does: sound running
  >1 frame past picture holds the last frame (narration never cut), otherwise the tail is
  trimmed — no hole from a padded bed or AAC tail.
- Length is whole frames of the exact rate (first clip's `r_frame_rate`, e.g. 30000/1001, or
  `--fps`): picture nearest frame, sound past it rounded up, transition nearest (≥1);
  `trim=end_frame`, sample counts from running frame total, `acrossfade=ns` = xfade frames,
  offsets floored to microsecond, fps time base kept. Reports `clip_frames` etc. (#455/#468).

## 2.6.0 — the GPU

- `--hw` opt-in; delivery preset needs it explicitly. VideoToolbox 2–7× faster, 1.1–2.9×
  bytes (SDR), 1.9–3.5× (HDR) at same SSIM. `FFMPEG_SKILL_HW=1` moves re-encoders, not export
  presets; `render.py --hw` moves a project. Never auto by `--fast`/GPU (except next).
- No libx264/libx265 → VideoToolbox without `--hw`, presets included (#314): no CPU line to
  protect. Needs encoder list read lacking that CPU encoder, VT present, Apple Silicon.
  `hw.source: "auto"`; `--no-hw` not overridden; `FFMPEG_SKILL_HW=0` doesn't stop it; AV1/ProRes
  out; empty list proves nothing. `doctor`: `covered_by`, neither available nor missing.
- CRF→`-q:v` safe side, separate HDR curve (63−1.6/step; SDR H.264 75−2.2, HEVC 78−2.0),
  fitted CRF 18/23/28, GPU never below CPU SSIM (within noise); split `bt2020_or_hdr`, HEVC
  only. Psy tuning lowers CPU SSIM at equal visual quality.
- `--quality` on GPU is an approximation, said so in a `notes` line on every VT encode
  (encoder, `-q:v`, not CRF-equivalent, `--no-hw` for CRF); `verified` keeps its meaning —
  measured output properties, encoder-agnostic.
- VideoToolbox BT.709 tags go through `h264_metadata`/`hevc_metadata` bitstream filters (VUI
  after encoding, 49.9 dB), not `-colorspace` output options (real matrix conversion on
  untagged source, 24 dB).
- VT-refused job re-encoded on CPU once, result says so; no other failure retried. Retry only
  on VT's own signatures (encoder-open/compression-session, FFmpeg 5.1–master formats); bad
  graph/font/disk fails once naming the encoder. `hw.fallback` only on retry success; retry
  failure reports CPU error; one note per job; odd-dimension retry included.
- Encoder list is `ffmpeg -encoders` (the binary that encodes); `ffprobe -encoders` only
  under `--dry-run`, which promises never to run ffmpeg. Real run re-decides.
- HDR10 side data (mastering display, content light level) survives VideoToolbox on FFmpeg
  9.0; no note raised.
- HDR10 static metadata is passed explicitly to libx265/SVT-AV1 and measured on every output
  (#401): pre-7.0 FFmpeg drops it, so `probe()` reads `video.hdr10_static`, HDR lines restate
  it, `emit()` warns `hdr10_metadata_dropped` when a PQ output lacks what the source had.
- An `export.py` preset on GPU writes the preset's format (8-bit BT.709, SDR curve) even on
  HDR sources, and its CPU fallback is the preset's own line (BT.709 tags only where export
  adds them, not `prores`) — `--hw` must not change the delivered format.
- `--hw`/`--no-hw` are two booleans with separate dests (`hw`, `no_hw`, mutually exclusive):
  one shared dest published only `--no-hw` in the MCP schema. Generator refuses shared dests.
- Under `--dry-run`, `hw.used` is null and `encoder` is the planned encoder (`used` says what
  ran; a dry run ran nothing).
- Orchestrators pass GPU choice on, report stages (render/batch/waveform; failed stage's
  `encoder`/`hw` kept, batch `hw.used` null). Caches key on GPU setting (empty suffix all-CPU).
- Apple Silicon is the hardware, not the interpreter: Rosetta Python reports x86_64, so check
  `sysctl -n hw.optional.arm64`; `doctor`'s `hw.platform_ok` uses the same check. An x86_64
  ffmpeg refusing `-q:v` falls back to CPU with ffmpeg's line in the note.

## 2.7.0 — a second speech engine

- `auto` picks Parakeet only for English (tdt-0.6b-v2 English-only): `--language` decides,
  else whisper.cpp detector; undetected → Whisper first. No usable Whisper → English-only
  Parakeet not run (4.0.0, `english_only`/`engine_failed` refusal; needs `--language en`).
  whisper.cpp gets `-l auto` unnamed; `.en` Whisper models don't count for routing (gap: sole
  such model decodes undetected as English). Named `--engine parakeet-*` runs as asked;
  multilingual v3 runs under `auto`; an English-only named model does not run on unnamed
  speech. Parakeet 2.8% WER ~120×, whisper-turbo 2.4% ~39×.
- A Whisper engine that failed is a failure, not silence: faster-whisper model-load exceptions
  in its worker thread are logged "found but failed" and the next engine is tried; an engine
  returning no segment is still `no_speech`. Word timings give every Whisper engine its turn
  before Parakeet, as captions do.
- "No engine found" means none was found (install lines only then). Engines found but none
  transcribed: refusal names each (`engine_failed`/`english_only`, `engines[].detail` with the
  engine's own line, from stderr or parakeet-mlx stdout). Named `--engine` is
  `kind: missing_tool` only if not installed; installed-but-failed is `kind: input`.
- Transcribe returns what it used: `transcribe_result()`/`transcribe_words_result()` return a
  `Transcription` (cues, words, engine, facts, notes), nothing in module state; old
  `transcribe()`/`transcribe_words()` shapes kept.
- Skill code downloads nothing; an engine may fetch its model once (HF/OpenAI; audio local).
  `network: false` is the skill's code — faster-whisper fetches in-process first run
  (`HF_HUB_OFFLINE=1` pins cache); contract `model_downloads` names source/process.
- whisper.cpp `-mc 0` by default: conditioning looped a sentence ~300×, lost ~7 min; `-mc 0`
  removed loops, lowered WER (turbo 69.12→12.52), cost on gigaspeech/some cells. Two
  transcript commands only, not detection/other engines; no repetition detector; rejecting
  build = engine failure, next tried. Reverse if other material costs more than loops.
- `FFMPEG_SKILL_ASR_MODEL` names a model for the engine that can load it; `--model` goes where
  told. A Parakeet model in the variable is offered to Parakeet engines only (Whisper keeps
  `base`, so non-English calls do not fail); a Whisper name reaches Parakeet, which passes
  over it. `--model` beats `PARAKEET_MODEL`/`PARAKEET_CPP_MODEL`, so the variable does too.
  `doctor` prints no environment values; `transcription.model` names what ran.

## Detail Files

- `design-decisions.detail-02a-1-16-long-form-1-17-throughput.md` — full 1.16 entries and
  1.17 tool-count/caption-size/filler/cache/jobs/SKILL.md-row entries. Open with `muse.read`
  when changing audiogram, chapters, caption fitting, filler lists, cache key or batch jobs.
- `design-decisions.detail-02b-1-17-analysis-sync-multicam-2-1-editor.md` — full 1.17
  shots/peaks/speech/sync/multicam entries and all 2.1 editor-handoff entries. Open when
  changing analysis keys, sync/multicam shape, timeline export, frame sizing or conform.
- `design-decisions.detail-02c-captions-bad-input-silence-join.md` — full caption-burn/cue-end,
  bad-input, silence/check, short/repeated/silent and plain-join entries. Open when changing
  caption visibility, input refusal, silence thresholds, check rows or join lengths.
- `design-decisions.detail-02d-2-6-gpu-opt-in-quality.md` — full GPU opt-in, no-CPU-encoder,
  CRF→`-q:v` curves, quality note and BT.709-tag entries. Open when changing `--hw` defaults,
  encoder choice or quality mapping.
- `design-decisions.detail-02e-2-6-gpu-fallback-hdr-flags.md` — full VideoToolbox-refusal
  retry, encoder-list, HDR10, preset-format, hw-flag, dry-run, orchestration and Apple
  Silicon entries. Open when changing GPU fallback, HDR metadata or hw reporting.
- `design-decisions.detail-02f-2-7-speech-engine.md` — full Parakeet routing, engine-failure,
  download, `-mc 0` and model-variable entries. Open when changing speech-engine selection,
  refusal reasons or transcription defaults.
