# Changelog 0.x (0.16.15 to 0.1.0)

Index to the full release notes for ffmpeg-skill 0.x. This file gives a short entry per release; the full notes live in the seven detail files listed at the end. Open a detail file when you need what a specific 0.x release changed, or why. `CHANGELOG.md` keeps the current release, the still-current defaults and breaks, and a heading for every version.

Tool counts, defaults and "only mode" claims in these notes are as of the release that states them, not current: the set grew from 8 tools at 0.1.0 to 21 at 0.10.0, 28 at 0.11.0, 29 at 0.13.0, 34 at 0.14.0, 39 at 0.15.0 and 40 at 0.16.0 (`grid.py`), and several behaviours below were superseded inside 0.x itself (caption burn-only by `--mode mux` in 0.12.0, manual release tagging by the automated pipeline verified in 0.16.12). There are no sections for 0.16.8 or 0.16.6. Only three releases carry dates in the notes: 0.10.0 (2026-09-06), 0.11.0 and 0.12.0 (both 2026-09-07).

## What 0.x established

- **Typed flags only, never a caller-supplied filter graph.** Named, range-checked options; no raw `ffmpeg`/`filter_complex` fallback (0.10.0). Late 0.15–0.16 releases mostly close places free-form text still reached a filter graph unescaped: colour flags (0.15.2), `--font` fallbacks (0.15.3), `drawtext` `;`/`'`/`%` (0.16.1), caption delimiters (0.16.2, 0.16.3), `batch.py` recipe script names (0.16.10).
- **Mechanical work here, judgement with the calling agent.** The skill executes explicit parameters and verifies the result; it does not decide cuts, highlights, framing or looks (0.10.0, examples 0.11.0).
- **Fail loudly, and unknown is not missing.** `verify_output()` became the single success criterion for writing tools in 0.11.0; capability detection gained an `unknown` state distinct from `missing` in 0.9.1, per-tool `usable` in 0.10.0, and a real one-frame `drawtext` render in `doctor` in 0.12.5. An unmeasurable loudness reports WARN, never a silent PASS (0.16.4).
- **Preserve streams, or say what was dropped.** HDR stays HDR through re-encodes (0.4.1); subtitle/data streams survive picture-only edits in `fit`/`color`/`graphics`/`overlay`, with `dropped_non_av_streams` in `--json` when they cannot (0.12.1), and existing subtitle tracks survive `caption --mode mux` (0.12.2). Multi-track audio is selected explicitly with `--audio-stream`, never by ffmpeg's heuristic (0.12.0).
- **A machine-readable contract.** `contract --json`/`doctor` arrived in 0.9.0 (`contract_version` 1.0, separate from the skill version; additive changes keep it), then `provides` (0.10.0), `capability_map` (0.11.0), `error.code`/`retryable`, `gpu_encoders` and `fonts` (0.12.0). MCP `tools/list` is derived from the contract, not hand-written (0.9.0).
- **Measured, not assumed.** Real-device corpus and benchmarks (0.8.0), independently-graded agent evals (0.8.1–0.8.4), tests pinning docs and tool counts against the live code (0.10.0–0.12.0).

## Releases, newest first

### 0.16.15 to 0.16.5 — automated releases, then audit fixes

Full notes: [CHANGELOG-0x.detail-01-0-16-15-to-0-16-5.md](CHANGELOG-0x.detail-01-0-16-15-to-0-16-5.md).

- **0.16.15** — Automated release: bump `actions/setup-python` 5 to 7 (#131).
- **0.16.14** — Automated release: Dependabot, CodeQL, PR-labeling, CI concurrency, and more (#130).
- **0.16.13** — Automated release: auto-bump the release version too, not just tag/release/npm publish (#129).
- **0.16.12** — No functional changes; a fresh untagged version to verify the fully-automated release pipeline (tag, GitHub Release, npm publish) end to end after 0.16.11's publish failed on an invalid `NPM_TOKEN`.
- **0.16.11** — AAC requirements in the contract made conditional on the output extension (`audio`/`loudness`/`join`/`export`); `batch.py` cache key folds in the referenced project file and the cache write is atomic; `render.py`'s default work directory gets a PID suffix; `bin/install.js` swaps a scratch copy into place instead of deleting the old install first.
- **0.16.10** — Security: `batch.py` recipe steps validated against the real scripts in `scripts/`, closing arbitrary script execution via absolute path or `../`. Also: `fit.py --aspect`-only no longer upscales past the source, `background.py --gradient` pins `speed`/`seed` so a static background stays static, `caption.py` malformed-timestamp fallback keeps only the cue text, `freeze.py` pads audio by the frame-rounded hold, `cut.py` refuses negative `--start`/`--end`.
- **0.16.9** — MCP stdio server no longer crashes on a non-object JSON-RPC line (`42`, `null`, `[1,2,3]`); such lines are skipped.
- **0.16.7** — `render.py` single-clip fit inherits and forwards `height`; `multicam.py --fix-drift` trims audio before the `asetrate`/`aresample` rescale, not after.
- **0.16.5** — `silence.py` picks its audio codec from the output extension, so audio-only WAV works; `--fps <= 0` refused in `crop`/`denoise`/`redact`/`sphere`/`straighten`/`join`/`multicam`; `color.py --lut-strength 0` means no LUT (it previously graded at 100%) and out-of-range values are refused; `verify.py` disambiguates same-basename inputs instead of overwriting.

### 0.16.4 to 0.15.0 — silent failures, delimiter injection, grid

Full notes: [CHANGELOG-0x.detail-02-0-16-4-to-0-15-0.md](CHANGELOG-0x.detail-02-0-16-4-to-0-15-0.md).

- **0.16.4** — `check.py` reports WARN when loudness cannot be measured instead of silently passing; `multicam.py --auto <= 0` refused instead of looping forever; `batch.py` refuses a fixed-`ext` recipe whose sources would collide on one output path, before processing any file.
- **0.16.3** — `caption.py`: `{`/`}` dropped from cue text so it cannot act as an ASS override block; blank lines inside a cue collapsed so `write_srt()` cannot split one cue into two malformed blocks.
- **0.16.2** — `caption.py --font` sanitised by a new `ass_font_name()` (drops `, : \ '` and control characters) for the ASS `Style:` line and `force_style` list.
- **0.16.1** — `escape_drawtext()`: `;` escaped, and `'`/`%`/control characters dropped outright because no escape survives every call shape and ffmpeg build; `grid.py --pad` now pads the selected audio track with silence to match the held last frame.
- **0.16.0** — New `grid.py`: `--cols`×`--rows` clips letterboxed into one grid, filename labels by default, no audio unless `--audio-from`, shortest clip by default or `--pad` to the longest.
- **0.15.3** — Filter-graph injection via the `--font` fallback in `overlay.py`/`graphics.py` (when `fc-match` is absent) fixed with `escape_drawtext()`.
- **0.15.2** — Filter-graph injection via colour flags fixed: `validate_color()` in `_common.py` applied to every colour-like flag reaching a filter graph unescaped; `caption.py` was already safe.
- **0.15.1** — `freeze.py --at 0` no longer crashes on an empty head segment; `waveform.py --audio-stream` actually wired into the filter graph; `loop.py` uses `video_args()`/`cfr_args()` and gains `--crf`/`--preset`; `cropdetect` registered in `DRY_RUN_ANALYSIS`.
- **0.15.0** — Five tools: `straighten.py`, `freeze.py`, `pad.py`, `speedramp.py`, `loop.py` (39 tools total).

### 0.14.0 to 0.12.1 — five more tools, sphere, stream preservation

Full notes: [CHANGELOG-0x.detail-03-0-14-0-to-0-12-1.md](CHANGELOG-0x.detail-03-0-14-0-to-0-12-1.md).

- **0.14.0** — Five tools: `cropdetect.py`, `deinterlace.py`, `denoise.py`, `redact.py`, `waveform.py` (34 tools total).
- **0.13.0** — New `sphere.py`: flat-viewport extraction from 360/spherical video via `v360` (29 tools total).
- **0.12.6** — `.npmignore` stops shipping `__pycache__` in the npm tarball (913.7 kB / 64 files to 496.8 kB / 40 files).
- **0.12.5** — Windows `drawtext` fontconfig crash (#100): `look`/`scenes --sheet`/`overlay --text`/`graphics` resolve a concrete `fontfile=` by default, `doctor` renders one frame through `drawtext` instead of trusting `-filters`, `scenes.py --sheet` gains `--no-timecode`.
- **0.12.4** — `stabilize.py` gains `--tripod` (virtual tripod) and `--crop {keep,black}` (#96).
- **0.12.3** — `color.py --correct` gains `--gamma`, `--lift`/`--gain`, `--levels-in/out-black/white` and `--curves PRESET`, closing the downstream colour-grading skill's unsupported-operations gap.
- **0.12.2** — `caption.py --mode mux` keeps the input's existing subtitle track(s), so chaining it per language builds a multi-language set instead of keeping only the last (#93).
- **0.12.1** — Stream-preservation audit: `fit.py`, `color.py`, `graphics.py` and `overlay.py` keep subtitle/data streams (stream-copied, with a video+audio-only fallback reported as `dropped_non_av_streams`); burn-mode captions, `audio.py` to a video container, `join`/`multicam`/`sync` and attachments deliberately left as-is (#91). Two review regressions fixed before shipping: `overlay.py` `-shortest` truncating to a short subtitle, and `fit.py --method speed` desyncing a copied subtitle.

### 0.12.0 — hardening pass (2026-09-07)

Full notes: [CHANGELOG-0x.detail-04-0-12-0.md](CHANGELOG-0x.detail-04-0-12-0.md). No new tools; `contract_version` unchanged, every contract addition additive.

- A tool can no longer overwrite its own input through a same-file-different-string output path (`realpath` check in `run()`), and a failed run leaves no partial output file behind.
- `color.py --retag`'s re-encode fallback tries to keep subtitle/data streams and reports `reencoded`/`dropped_non_av_streams`; `sync.py`'s re-encode metadata corrected to conditional.
- Failures gain `error.code` and `error.retryable` (always `false`); `loudness.py --json` gains the post-normalization `result` measurement.
- `--audio-stream N` extended to `overlay.py`, `graphics.py`, `color.py`, explicit audio mapping in `fit.py` (#62), and to all four `caption.py` paths (#55); `caption.py --text` accepts SMPTE non-drop-frame timecode cues (#54) and gains `--mode mux`, a soft subtitle stream instead of burn-in (#51).
- `doctor --json` gains informational `fonts` and `gpu_encoders` fields, neither gating `ok`/`usable`; `probe.py` gains `subtitle_stream_details` (#63).
- Doc-vs-implementation drift fixed with regression tests pinning the docs to the code: dry-run exception set (`sync`/`multicam`/`scenes`/`report` analyse, `verify` ignores the flag), workflow step 0 (`doctor`/`contract`), mechanical-vs-judgement tiers for looking at the picture, Windows `python3`→`python`→`py` fallback, a wrong eval case replaced, prose tool counts checked against the real list (#50).
- `--dry-run`'s probe stub no longer fabricates 1920×1080/30 fps dimensions; zero/unknown source dimensions fall back instead of dividing by zero (#77). Non-ASCII filenames covered end to end; `references/process-pitfalls.md` and `CONTRIBUTING.md` added; GPU encoding noted as off the roadmap without a real-hardware-verified design; `overlay.py --image` on audio-less video covered by test.

### 0.11.0 — eleven gaps closed, fail loudly (2026-09-07)

Full notes: [CHANGELOG-0x.detail-05-0-11-0.md](CHANGELOG-0x.detail-05-0-11-0.md). 28 tools total, up from 21.

- New tools and modes: `crop.py` (exact pixel rectangle), `insert.py` (still to timed clip, plus Ken Burns `--zoom`/`--pan`), `fit.py --rotate`/`--flip` and `--height`, `overlay.py --video` (picture-in-picture) and `--chromakey`, `reverse.py`, `stabilize.py`, `sequence.py`, `background.py`, `proxy.py`.
- `verify_output()` is the single success criterion for every writing tool: exists, non-empty, ffprobe-readable; output problems report `kind: "output"`, failure JSON carries `exit_code` and `commands`, `fit.py --fps 0` is an error.
- `contract --json` gains the hand-authored `capability_map` (abstract capability to tool, descriptive only); `doctor` reports its own `version`, clarifies `ok` vs per-tool `usable`, names the Windows remedy (`winget install Gyan.FFmpeg`), and times out its introspection calls at 10 s.
- `join.py` joining two or more audio-less clips fixed (synthetic silent-input index was inferred from argv length); contract tests run on Windows CI, which surfaced an installer `HOME`/`USERPROFILE` bug; `cut.py` keyframe-snap duration divergence pinned by test.
- Docs: mechanical-vs-judgement worked examples, `references/ci-platform-pitfalls.md` for per-OS ffmpeg/CI behaviour.

### 0.10.0 to 0.9.0 — doctor, contract, typed colour

Full notes: [CHANGELOG-0x.detail-06-0-10-0-to-0-9-0.md](CHANGELOG-0x.detail-06-0-10-0-to-0-9-0.md).

- **0.10.0** (2026-09-06) — `doctor --json` per-tool `usable`; contract `reencodes_video`/`reencodes_audio` per tool and top-level `provides`; SKILL.md "what this skill does and does not decide" with a no-raw-ffmpeg rule and a language-matching instruction; `check.py` plain-language `reason`; `cut.py --json` requested-vs-actual provenance (`mode`, `keyframe_snapped`, deltas); `render.py` check stage sets the exit code; `export.py --preset copy`; `scenes.py --rank-by`; `fit.py --crop-x`/`--crop-y`; Windows filter-path double escaping, `overlay.py --image` bounded by `-t`, UTF-8 console, macOS `ffmpeg-full` hints; `multicam.py` low-confidence warning; sync is audio sync, not lip sync.
- **0.9.2** — `color.py --correct`: typed primary correction (`--exposure`, `--contrast`, `--saturation`, `--temperature`, `--tint`), one fixed four-filter chain, input/output level measurements in `--json`.
- **0.9.1** — FFmpeg 8 capability detection (flag-width-independent parsing, `unknown` state, exit 2 for required-but-unknown); `audio.py` extraction by output extension, `--audio-stream`, typed dynamics (`--compress`/`--limit`/`--gate`); `join.py` audio-only inputs; `cut.py` codec follows the output extension, sample-accurate audio trims, `precision`/`duration_error_ms`/`reencoded` reported; `probe.py` gains `audio_streams`.
- **0.9.0** — Machine-readable execution contract: `contract --json` with one ToolSpec per script and `doctor`; `--json` results carry `status`, failures carry `error.kind`/`message`; `--dry-run` writes no generated SRT/HTML; MCP `tools/list` derived from the contract and includes `batch`; installer copies `package.json` and answers `contract`/`doctor`. No media behaviour changed.

### 0.8.5 to 0.1.0 — audio-only, evals, and the original tool set

Full notes: [CHANGELOG-0x.detail-07-0-8-5-to-0-1-0.md](CHANGELOG-0x.detail-07-0-8-5-to-0-1-0.md).

- **0.8.5** — Audio-only inputs spelled out in SKILL.md (which scripts take WAV/FLAC/MP3/M4A/OGG/Opus, output extension picks the codec); six audio-only eval prompts; GitHub Sponsors.
- **0.8.4** — 24-prompt evaluation run three times (72 runs) with independent grading: routing and honesty 72/72, report format 71/72. `overlay.py --fade` without `--start`/`--end` fades at the clip ends; `--dry-run` no longer prints "wrote" for an unwritten file.
- **0.8.3** — `_common.py` flag state becomes an explicit `Context`; `sync.py` overlap constants named with their benchmark rationale; trigger tests 20/20.
- **0.8.2** — Second 24-prompt agent evaluation (routing 24/24); `caption.py --text` writes the SRT beside the output; `probe.py` takes the common flags; `audio.py --music-fade-out` fades only the bed; CJK font guidance.
- **0.8.1** — SKILL.md rewritten for the agent (402 to 169 lines), per-script reference moved to `references/scripts.md` and device notes to `references/devices.md`; mean commands per job 9.0 to 7.7. Fixes from transcripts: `check.py` untagged H.264, `look.py --at` timecode stamp, loudness-boost pitfall.
- **0.8.0** — Validation release: real-device corpus (`tests/corpus.py`) and ground-truth benchmarks; `sync.py` normalised cross-correlation with runner-up-aware confidence, `scenes.py` one-frame-spike cut detection with `--ratio`, silent-input loudness reported instead of crashing.
- **0.7.0** — `mcp/server.py` (whole toolkit as an MCP stdio server), `batch.py` (recipe/project over a folder, content-hash cache, `--watch`), `caption.py --transcribe` local speech-to-text bridge; 49 end-to-end tests.
- **0.6.0** — `graphics.py` motion-graphics templates, `brand.json` support across `caption`/`overlay`/`graphics`/`render`, `report.py` HTML delivery report; 46 tests.
- **0.5.0** — `render.py` declarative `project.json` edits, `scenes.py`, `check.py` pre-delivery compliance, `evals/` routing tasks, 3-OS CI workflow; `join.py --width` keeps the first clip's aspect.
- **0.4.1** — From a real iPhone Dolby Vision clip: HDR sources stay HDR through every re-encode, audio maps the first stream only, `probe.py --analyze` normalises 10-/12-bit levels, `look.py` tone-maps HDR frames, `verify.py` gains an "hdr preserved" check.
- **0.4.0** — `verify.py` real-footage kit, `multicam.py`, `probe.py` Dolby Vision detection and `--analyze`, `color.py --strip-dovi`, karaoke timing follows speech energy, `--progress`/`--fast` everywhere; 38 tests.
- **0.3.0** — `look.py` contact sheets, `silence.py`, `join.py` transitions with automatic normalisation, `--dry-run` and `--json` on every script.
- **0.2.0** — `color.py` (HDR-to-SDR tone mapping, LUTs, retagging), `audio.py` (voice clean-up, ducking, downmix), `sync.py` drift correction, `caption.py --animate`/`--karaoke`, `fit.py --smooth`, VFR conformed to CFR automatically, `probe.py` HDR fields.
- **0.1.0** — Initial release: `probe`, `cut`, `caption`, `fit`, `sync`, `loudness`, `overlay`, `export`; npx installer, demo and tests.

## Detail Files

- [CHANGELOG-0x.detail-01-0-16-15-to-0-16-5.md](CHANGELOG-0x.detail-01-0-16-15-to-0-16-5.md) — full notes for 0.16.15 to 0.16.5: automated releases, the batch/render/installer reliability fixes, and the arbitrary-script-execution fix. Open it for a release in that range.
- [CHANGELOG-0x.detail-02-0-16-4-to-0-15-0.md](CHANGELOG-0x.detail-02-0-16-4-to-0-15-0.md) — full notes for 0.16.4 to 0.15.0: silent-failure fixes, caption/drawtext delimiter injection, `grid.py`, and the colour/font injection fixes. Open it for a release in that range.
- [CHANGELOG-0x.detail-03-0-14-0-to-0-12-1.md](CHANGELOG-0x.detail-03-0-14-0-to-0-12-1.md) — full notes for 0.14.0 to 0.12.1: the cropdetect/deinterlace/denoise/redact/waveform and sphere tools, Windows drawtext, stabilize and colour-correction options, and stream preservation. Open it for a release in that range.
- [CHANGELOG-0x.detail-04-0-12-0.md](CHANGELOG-0x.detail-04-0-12-0.md) — full notes for 0.12.0, the hardening pass: input-overwrite and partial-output safety, error taxonomy, `--audio-stream`, caption mux and SMPTE cues, `doctor` fonts/GPU fields, doc-drift tests. Open it for anything 0.12.0 changed.
- [CHANGELOG-0x.detail-05-0-11-0.md](CHANGELOG-0x.detail-05-0-11-0.md) — full notes for 0.11.0: crop/insert/rotate-flip/PiP/chromakey/reverse/stabilize/sequence/background/proxy, fail-loudly output verification, `capability_map`. Open it for anything 0.11.0 changed.
- [CHANGELOG-0x.detail-06-0-10-0-to-0-9-0.md](CHANGELOG-0x.detail-06-0-10-0-to-0-9-0.md) — full notes for 0.10.0 to 0.9.0: per-tool doctor usability, re-encode declarations, typed colour correction, FFmpeg 8 detection, and the first contract. Open it for a release in that range.
- [CHANGELOG-0x.detail-07-0-8-5-to-0-1-0.md](CHANGELOG-0x.detail-07-0-8-5-to-0-1-0.md) — full notes for 0.8.5 to 0.1.0: audio-only support, the agent evals, corpus validation, MCP/batch/graphics/render, HDR handling, and the initial tool set. Open it for a release in that range.
- [CHANGELOG.md](CHANGELOG.md) — the short form: current release, still-current defaults and breaks, guards, and the version index. Open it first for anything current.
- [CHANGELOG-4x.md](CHANGELOG-4x.md) — full notes for 4.40.16 to 4.0.0. Open it for a release in that major.
- [CHANGELOG-3x.md](CHANGELOG-3x.md) — full notes for 3.15.1 to 3.0.0. Open it for a release in that major.
- [CHANGELOG-2x.md](CHANGELOG-2x.md) — full notes for 2.24.1 to 2.0.0. Open it for a release in that major.
- [CHANGELOG-1x.md](CHANGELOG-1x.md) — full notes for 1.26.0 to 1.0.0. Open it for a release in that major.
