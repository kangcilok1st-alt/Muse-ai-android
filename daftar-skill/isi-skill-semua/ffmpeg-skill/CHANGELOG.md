# Changelog

> `main` moves ahead of the last published npm/GitHub release; a dependent repo should pin a tagged version, not `main`. See README § Development, "Releasing".

This file is the short form: the current release in full, the defaults and breaks that still govern a call today, and a heading for every version ever released. The full notes for each release live in the detail files listed at the end, verbatim, split by major version. A change records itself as a fragment, `changelog.d/<slug>.md` starting with `### Fixed`, `### Added` or `### Changed` (format in `changelog.d/README.md`), never as lines under the Unreleased heading; the release job folds the fragments into the new version's section and deletes them.

**Current line.** Latest release **4.40.16**. Python 3.10+ (standard library only) and FFmpeg/ffprobe 6.1+ are required; Python 3.10 is deprecated since 4.38.0 and 5.0.0 removes it, so use Python 3.11+. The test suite runs FFmpeg 6.x-9.x; a build outside those majors, a git/vendor build, or one whose version cannot be read adds an `ffmpeg_version_untested` warning and still runs (4.15.0). In 4.x the 12 core tools are `stable` for the whole major and the rest are `beta`: a beta argument or output key may change in a minor release after one minor listed in `deprecated` (4.0.0). `crop.py` is an alias of `fit.py --rect` and no longer counts as a tool (4.21.0); `overlay.py`'s `--emoji-assets`/`--emoji-scale`/`--emoji-max` were removed in 4.22.3 (`caption.py` and `graphics.py` keep theirs).

**Defaults and breaks still in force.** An existing output is refused without `--overwrite` (2.0.0). Re-encoding tools take `--quality`, not `--crf`; `export.py` keeps its own `--crf` (2.0.0). `probe`'s `hdr` is true only for PQ/HLG/Dolby Vision; `bt2020_or_hdr` carries the wider meaning (2.0.0). `cut.py` keeps the MP4 edit list on a single stream copy, re-encodes SDR HEVC as HEVC, and defaults `--vfr-guard` to `sampled` (3.0.0); a stream copy is verified against its keyframe-snapped span and reports `snapped_segments` (4.10.0). `export.py` platform presets meet the platform loudness by default; `--no-normalize` restores measure-and-report (4.0.0). `join.py` joins end to end by default (`--transition none`); pass `--transition fade` for the old 0.5 s crossfade, and a `--duration` beside `--transition none` is ignored with a note (4.26.0, 4.39.2). A `render.py` project's `transition` is still a 0.5 s fade unless it says otherwise. `silence.py --margin` defaults to 0.2 s (2.22.0). `check.py --platform` treats the table's duration and file-size limits as guidance (WARN); a limit the caller states with `--max-duration`/`--max-mb` still FAILs (3.8.0). Speech nobody named a language for is refused rather than transcribed as English by an English-only model (4.0.0). Migration tables for the majors are in `docs/contract.md` ("What 2.0 changed", "What 3.0 changed", "What 4.0 changed").

**Guards a caller meets.** Local files only: a URL or playlist input is refused, every ffmpeg/ffprobe input carries `-protocol_whitelist file`, and `FFMPEG_SKILL_ROOTS` can confine inputs and outputs to named directories (4.17.0). An option the chosen mode does not read is refused instead of dropped, with what makes a call read it (4.40.8); a numeric value outside its option's range is refused the same way (4.1.3), as are `--fps 0` (4.40.13), a language code that is not one (4.40.14), and a composite time whose minutes or seconds reach 60 (4.40.5). `--fps` takes a rational such as `30000/1001` and the rate is written exactly (4.40.3). A refusal names an option the way the caller typed it (4.40.15). A side file a tool writes itself is rechecked under its output lock before it is written, like an output (4.40.7). Containers that cannot hold what would be written (`.webm`, `.avi`/`.wmv`/`.asf`/`.flv` with B-frames, `.mxf`, `.mpg` with AAC) are refused before ffmpeg runs, naming `.mp4`, `.mov` or `.mkv` instead (3.7.0-4.26.4).

**Feature families a caller can rely on.** Audio: `--limit-mode true-peak` (4.32.0), `--pan`/`--music-pan`/`--effects-pan` (4.35.0), parametric `--eq` (4.36.0), `--gain-envelope`/`--gain-point` (4.37.0), `--music-start`/`--effects-start` (4.40.0), multi-track `--track` with names and languages (4.7.0, labels without `--track` since 4.40.2), `--tempo`/`--length-samples`/`--sample-rate`/`--channel` (3.7.0). Measurement: `loudness.py --measure-only --bands` with stereo width (4.33.0), `check.py --expect-changed`/`--expect-audio-changed`/`--expect-removed` and `--change-grid` (3.4.0-4.22.0), `caption.py`/`overlay.py`/`graphics.py` measured `placement` (4.9.0), `fit.py` picture geometry and `crop_check` (3.9.0, 3.12.0). Editing: `fit.py --crop-path` (4.34.0) and `--zoom` (4.16.0), `cut.py --words --word-segments` (4.12.0), `scenes.py --find` (4.27.0), `join.py --audio-lead`/`--audio-lag` J- and L-cuts (4.6.0), `export.py --preset png-sequence` (4.39.0), `render.py --export-timeline edit.xml` XMEML beside FCPXML/EDL/OTIO (4.40.6), `render.py --preview`, `cut.py --audition`, `silence.py --audition` (4.18.0-4.23.0), `render.py --compare-project` (4.20.0). Platform: `--hw` is VideoToolbox on macOS and NVENC elsewhere (4.31.0); `FFMPEG_SKILL_ENCODE` holds house encoder settings, `locked` refuses a call that disagrees (4.19.0); vertical safe zones clear the status bar, header and icon column (4.29.0); `setup --preview` lists destinations without installing (4.40.1); usage logging is opt-in and local (`FFMPEG_SKILL_USAGE_LOG`, 4.28.0); Thai, Lao, Khmer, Myanmar and Indic captions burn with `shaping=complex` so tone marks survive (4.40.12).

**Version index.** Every heading below is a released version, newest first. The notes under a heading are in that major's detail file (see the end of this file), except Unreleased and 4.40.16 above the index and 4.8.0, which is kept in full in place because the release-fragment test reads its shape from this file. The headings themselves stay here so the release tooling, the deprecation-window test and a reader scanning versions all see the whole line in one place.

## Unreleased

(nothing yet)

## 4.40.16

_Automated release: version and notes generated from pull requests merged since 4.40.15._

### Fixed

- `color.py --lut-strength` without `--lut` is refused instead of ignored. The check that finds an option one mode reads and another drops now tries a value inside each option's stated range, so it sees options like this one.
- Refuse color --lut-strength without --lut, and try ranged options inside their range (#886)

## 4.40.15

## 4.40.14

## 4.40.13

## 4.40.12

## 4.40.11

## 4.40.10

## 4.40.9

## 4.40.8

## 4.40.7

## 4.40.6

## 4.40.5

## 4.40.4

## 4.40.3

## 4.40.2

## 4.40.1

## 4.40.0

## 4.39.3

## 4.39.2

## 4.39.1

## 4.39.0

## 4.38.2

## 4.38.1

## 4.38.0

## 4.37.3

## 4.37.2

## 4.37.1

## 4.37.0

## 4.36.0

## 4.35.0

## 4.34.0

## 4.33.0

## 4.32.0

## 4.31.0

## 4.30.0

## 4.29.1

## 4.29.0

## 4.28.1

## 4.28.0

## 4.27.0

## 4.26.5

## 4.26.4

## 4.26.3

## 4.26.2

## 4.26.1

## 4.26.0

## 4.25.0

## 4.24.0

## 4.23.0

## 4.22.5

## 4.22.4

## 4.22.3

## 4.22.2

## 4.22.1

## 4.22.0

## 4.21.1

## 4.21.0

## 4.20.3

## 4.20.2

## 4.20.1

## 4.20.0

## 4.19.0

## 4.18.0

## 4.17.0

## 4.16.1

## 4.16.0

## 4.15.0

## 4.14.0

## 4.13.0

## 4.12.0

## 4.11.0

## 4.10.0

## 4.9.0

## 4.8.4

## 4.8.3

## 4.8.2

## 4.8.1

## 4.8.0

_Automated release: version and notes generated from pull requests merged since 4.7.1._

### Fixed

- Captions and titles keep text-default pictographs such as 🌡 and 🍽 in the drawn text.
  Adding the emoji presentation selector (U+FE0F) still sends them through emoji handling (#696).

- Keep the colours of BT.709 and untagged SDR clips when mixing them in either order with
  grid, join, broll or multicam (#696).

### Added

- **`color.py --source-alpha-mode straight|premultiplied`, for a premultiplied source graded with `--keep-alpha`** (#453).
  `premultiplied` divides the colour by the alpha in RGB before the grade and multiplies it again after, so an
  offset or a non-linear grade no longer lifts or darkens partly transparent edges; the alpha is untouched.
  `straight` (default) is today's command. The result and its `alpha` step name the mode (`source_alpha_mode`);
  without `--keep-alpha` the flag is refused (`source_alpha_mode_needs_keep_alpha`). The premultiplied write
  (`--alpha-mode premultiplied`, every tool that has it) now multiplies in 16-bit RGB instead of 8-bit.
- ci: the release reads main's own commits (--first-parent), not a merged branch's (#734)
- fix: preserve colors when mixing tagged BT.709 and untagged clips (#709)
- feat: add agents plugin marketplace and Codex plugin (#673)
- fix: evals/run.py fills a slot with a whole name, not a word that contains it ("execute" ran cut) (#718)
- feat: measure, apply and verify reference pacing (#733)
- Test decoding of MP4 sweep outputs (#720)
- docs: document plugin and extension lifecycle (#726)
- test: pin selected-channel stereo PCM level and document the upmix (#727)
- test: check Japanese broadcast audio levels after delivery (#728)
- fix: preserve text-default pictographs in captions and titles (#725)
- Merge pull request #715 from kajisho5/claude/ffmpeg-skill-repo-setup-cn8xm4

## 4.7.1

## 4.7.0

## 4.6.5

## 4.6.4

## 4.6.3

## 4.6.2

## 4.6.1

## 4.6.0

## 4.5.3

## 4.5.2

## 4.5.1

## 4.5.0

## 4.4.2

## 4.4.1

## 4.4.0

## 4.3.6

## 4.3.5

## 4.3.4

## 4.3.3

## 4.3.2

## 4.3.1

## 4.3.0

## 4.2.2

## 4.2.1

## 4.2.0

## 4.1.3

## 4.1.2

## 4.1.1

## 4.1.0

## 4.0.1

## 4.0.0

## 3.15.1

## 3.15.0

## 3.14.1

## 3.14.0

## 3.13.2

## 3.13.1

## 3.13.0

## 3.12.2

## 3.12.1

## 3.12.0

## 3.11.3

## 3.11.2

## 3.11.1

## 3.11.0

## 3.10.2

## 3.10.1

## 3.10.0

## 3.9.3

## 3.9.2

## 3.9.1

## 3.9.0

## 3.8.23

## 3.8.22

## 3.8.21

## 3.8.20

## 3.8.19

## 3.8.18

## 3.8.17

## 3.8.16

## 3.8.15

## 3.8.14

## 3.8.13

## 3.8.12

## 3.8.11

## 3.8.10

## 3.8.9

## 3.8.8

## 3.8.7

## 3.8.6

## 3.8.5

## 3.8.4

## 3.8.3

## 3.8.2

## 3.8.1

## 3.8.0

## 3.7.0

## 3.6.7

## 3.6.6

## 3.6.5

## 3.6.4

## 3.6.3

## 3.6.2

## 3.6.1

## 3.6.0

## 3.5.0

## 3.4.3

## 3.4.2

## 3.4.1

## 3.4.0

## 3.3.0

## 3.2.3

## 3.2.2

## 3.2.1

## 3.2.0

## 3.1.8

## 3.1.7

## 3.1.6

## 3.1.5

## 3.1.4

## 3.1.3

## 3.1.2

## 3.1.1

## 3.1.0

## 3.0.0

## 2.24.1

## 2.24.0

## 2.23.1

## 2.23.0

## 2.22.5

## 2.22.4

## 2.22.3

## 2.22.2

## 2.22.1

## 2.22.0

## 2.21.1

## 2.21.0

## 2.20.0

## 2.19.0

## 2.18.0

## 2.17.4

## 2.17.3

## 2.17.2

## 2.17.1

## 2.17.0

## 2.16.1

## 2.16.0

## 2.15.0

## 2.14.0

## 2.13.0

## 2.12.1

## 2.12.0

## 2.11.0

## 2.10.11

## 2.10.10

## 2.10.9

## 2.10.8

## 2.10.7

## 2.10.6

## 2.10.5

## 2.10.4

## 2.10.3

## 2.10.2

## 2.10.1

## 2.10.0

## 2.9.0

## 2.8.7

## 2.8.6

## 2.8.5

## 2.8.4

## 2.8.3

## 2.8.2

## 2.8.1

## 2.8.0

## 2.7.0

## 2.6.0

## 2.5.1

## 2.5.0

## 2.4.2

## 2.4.1

## 2.4.0

## 2.3.2

## 2.3.1

## 2.3.0

## 2.2.5

## 2.2.4

## 2.2.3

## 2.2.2

## 2.2.1

## 2.2.0

## 2.1.0

## 2.0.0

## 1.26.0

## 1.25.0

## 1.24.1

## 1.24.0

## 1.23.0

## 1.22.0

## 1.21.0

## 1.20.0

## 1.19.3

## 1.19.2

## 1.19.1

## 1.19.0

## 1.18.4

## 1.18.3

## 1.18.2

## 1.18.1

## 1.18.0

## 1.17.3

## 1.17.2

## 1.17.1

## 1.17.0

## 1.16.1

## 1.16.0

## 1.15.1

## 1.15.0

## 1.14.0

## 1.13.0

## 1.12.0

## 1.11.1

## 1.11.0

## 1.10.1

## 1.10.0

## 1.9.1

## 1.9.0

## 1.8.1

## 1.8.0

## 1.7.2

## 1.7.1

## 1.7.0

## 1.6.0

## 1.5.2

## 1.5.1

## 1.5.0

## 1.4.15

## 1.4.14

## 1.4.13

## 1.4.12

## 1.4.11

## 1.4.10

## 1.4.9

## 1.4.8

## 1.4.7

## 1.4.6

## 1.4.5

## 1.4.4

## 1.4.3

## 1.4.2

## 1.4.1

## 1.4.0

## 1.3.1

## 1.3.0

## 1.2.0

## 1.1.1

## 1.1.0

## 1.0.4

## 1.0.3

## 1.0.2

## 1.0.1

## 1.0.0

## 0.16.15

## 0.16.14

## 0.16.13

## 0.16.12 — verify the fully-automated release pipeline end to end

## 0.16.11 — fix a contract/reality mismatch on AAC, three batch.py/render.py reliability bugs, and a non-atomic installer

## 0.16.10 — fix batch.py arbitrary script execution, and four fit/background/caption/freeze correctness bugs

## 0.16.9 — fix the MCP server crashing on a non-object JSON-RPC line

## 0.16.7 — fix a silently-dropped render.py fit height and a multicam.py drift-trim ordering bug

## 0.16.5 — fix silence.py breaking on audio-only WAV, unvalidated --fps, and a LUT-strength inversion in color.py

## 0.16.4 — fix a silent false-PASS in check.py, an infinite loop in multicam.py, and a silent output collision in batch.py

## 0.16.3 — fix two more caption.py delimiter bugs: ASS override injection, SRT blank-line split

## 0.16.2 — fix caption.py's --font not sanitised for ASS Style/force_style

## 0.16.1 — fix two more escape_drawtext() gaps, and grid.py --pad's audio

## 0.16.0 — add grid.py

## 0.15.3 — fix a real filter-graph injection via --font fallback

## 0.15.2 — fix a real filter-graph injection via colour flags

## 0.15.1 — bug-check pass on the 39-tool set

## 0.15.0 — 5 more tools: straighten, freeze, pad, speedramp, loop

## 0.14.0 — 5 new tools: cropdetect, deinterlace, denoise, redact, waveform

## 0.13.0 — add `sphere.py`: flat-viewport extraction from 360/spherical video

## 0.12.6 — stop shipping `__pycache__` in the npm tarball

## 0.12.5 — fix Windows `drawtext` crash (#100), and 4 smaller review findings

## 0.12.4 — `stabilize.py` gains `--tripod` and `--crop` (#96)

## 0.12.3 — `color.py --correct` gains gamma, lift/gain, levels and curves

## 0.12.2 — `caption.py --mode mux` no longer drops the input's existing subtitle track(s)

## 0.12.1 — Stream-preservation audit: subtitle/data streams no longer silently dropped by picture-only edits

## 0.12.0 — 2026-09-07 — Hardening pass: stream/input safety, contract-vs-implementation drift, SKILL.md/eval consistency

## 0.11.0 — 2026-09-07 — Pixel crop, still-to-clip, rotate/flip/PiP/reverse/chromakey/stabilize/sequence/Ken Burns, fail-loudly output verification, capability map

## 0.10.0 — 2026-09-06 — FFmpeg 8+/Windows compatibility, per-tool doctor/contract usability, provenance and honesty fixes

## 0.9.2 — typed primary colour correction

## 0.9.1 — FFmpeg 8 capability detection; audio extraction, audio join, sample-accurate trims, typed dynamics

## 0.9.0 — machine-readable execution contract

## 0.8.5 — audio-only inputs, spelled out

## 0.8.4 — three repeats, independent grading

## 0.8.3 — internals and triggering

## 0.8.2 — second agent-run evaluation

## 0.8.1 — skill craft

## 0.8.0 — validation release

## 0.7.0

## 0.6.0

## 0.5.0

## 0.4.1

## 0.4.0

## 0.3.0

## 0.2.0

## 0.1.0

## Detail Files

- [CHANGELOG-4x.md](CHANGELOG-4x.md) — full notes for 4.40.16 to 4.0.0, verbatim except 4.40.16 and 4.8.0, which are kept in full above. Open it for what a 4.x release changed: the stability split, the join default, the crop fold, the audio and measurement additions, and every fix since.
- [CHANGELOG-3x.md](CHANGELOG-3x.md) — full notes for 3.15.1 to 3.0.0. Open it for the 3.0 removals (Python 3.9, FFmpeg 5.x), the cut defaults, and the long 3.8.x audit fixes.
- [CHANGELOG-2x.md](CHANGELOG-2x.md) — full notes for 2.24.1 to 2.0.0. Open it for the 2.0 removals, the verification and diagnostics work, and the colour, sync and security fixes.
- [CHANGELOG-1x.md](CHANGELOG-1x.md) — full notes for 1.26.0 to 1.0.0. Open it for how the delivery templates, caption fitting, filler removal and the contract grew, and for the 1.0.0 accidental-major note.
- [CHANGELOG-0x.md](CHANGELOG-0x.md) — full notes for 0.16.15 to 0.1.0. Open it for the early tool set, the first contract and doctor, and the original security fixes.
