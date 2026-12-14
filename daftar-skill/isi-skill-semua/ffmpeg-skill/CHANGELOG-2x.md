# Changelog 2.x (2.24.1 to 2.0.0)

Index to the full release notes for ffmpeg-skill 2.x: a short entry per release here, the full notes verbatim in the seven detail files at the end. Open a detail file for what a specific release changed, or why. `CHANGELOG.md` keeps the current release, still-current defaults and breaks, and a heading for every version.

Defaults, floors and counts below are as of the release stating them, not current. The count stayed 42; new features went into existing tools. Python 3.9 and FFmpeg 5.x worked throughout 2.x, deprecated for 3.0 (2.10.9, 2.14.0). Corrections in place below: `--margin` 0.15→0.2 s (2.22.0), intermediate `veryfast`→`superfast` (2.16.0), `--tonemap bt2390` removed as never working (2.23.1), "join always re-encodes" ended by `join.py --copy` (2.24.0), `cut.py` opt-ins `--edit-list`/`--keep-hevc`/`--vfr-guard sampled` became 3.0 defaults.

## What 2.x established

- **The 2.0 breaks.** Existing outputs refused without `--overwrite`; `--quality`, not `--crf` (`export.py` keeps its own); `probe` `hdr` = PQ/HLG/Dolby Vision only, `bt2020_or_hdr` the wider meaning; `result_v2` withdrawn (2.0.0).
- **Nothing happens silently.** Structured refusal `reason`/`details` and `diagnostics` for every fallback/skip/warning (2.11.0–2.12.0); silent/invisible/empty content caught, not verified (2.3.0); degraded never reported as asked-for (2.12.0).
- **Verified means measured.** Steps carry expected/measured/delta/tolerance/provenance, results list `unverified` (2.18.0); losing part of a stream fails verification (2.18.0, 2.21.1); lengths checked against an outside yardstick (2.20.0); `output_identity` pins a check to the file just written (2.24.0).
- **Local files, guarded paths.** Protocol/playlist/FIFO inputs, option-shaped outputs refused; side files guarded like outputs; helpers on PATH only (2.22.1–2.22.5); file text is data, never instructions.
- **Colour converted, not relabelled.** BT.601, RGB/JPEG/grid and drawn colours converted to tagged BT.709 (2.10.1–2.10.3); `--retag` rewrites and verifies stream tags (2.10.11).
- **Speech and hardware.** Parakeet beside Whisper (2.7.0), per-machine model (2.9.0), more filler languages (2.19.0); VideoToolbox `--hw`, measured quality curves, auto-used without libx264/libx265 (2.6.0, 2.8.6).

## Releases, newest first

### 2.24.1 to 2.21.0 — copy joins, size caps, repair, identity, content rows

Full notes: [CHANGELOG-2x.detail-01-2-24-1-to-2-21-0.md](CHANGELOG-2x.detail-01-2-24-1-to-2-21-0.md).

- **2.24.1** — Fixes to 2.24.0: `--compare` only frames both files have (RGB/sideways handled); `--expect-identity ""` refused; `join --copy` spans measured from packets, VP8/VP9 allowed, incompatible flags refused, dropped tracks reported; `cut --remove` outside file, `gif --max-mb`, non-constraining `--max-mb` refused; `--repair` damage counted per occurrence; `render --stop-after` keeps work dir.
- **2.24.0** — `export --preset copy --repair` remuxes damaged files; `--max-mb` two-pass size fit (<100 kb/s refused); `output_identity` + `check --expect-identity`; `check --compare` SSIM/PSNR, WARN <0.98; `join --copy --transition none` for matching clips, measured first; `cut --remove`; SKILL.md routing.
- **2.23.1** — `color.py --tonemap bt2390` removed (FFmpeg's CPU filter never had it; curves are `hable`/`mobius`/`reinhard`/`clip`/`linear`/`gamma`); `.fcpxml` read without entity expansion; cache SHA-1 marked non-security; `.snyk` policy.
- **2.23.0** — `check.py --content` single-frame `flashes` and flat `first frame` rows, WARN only.
- **2.22.5** — Playlist (by name or first bytes) and non-regular-file inputs refused; outputs starting with `-` refused; side files guarded like outputs (existing/input/hard link); file text is data, never instructions.
- **2.22.4** — `export.py` keeps subtitle/data streams (copied or converted; refused data stream retried away alone), reported `non_av_streams: {kept, dropped}`.
- **2.22.3** — Trail of Bits security review plugins enabled; nothing else.
- **2.22.2** — ffmpeg, ffprobe and helpers found on PATH only, never the current directory.
- **2.22.1** — Input/output with a protocol prefix (`tcp:`, `http://`, `file:`) refused; local files only. Drive letters, `pipe:` and `./name` still work.
- **2.22.0** — `silence.py --margin` default 0.2 s (was 0.15 s; `--margin 0.15` restores); `--timemap FILE` source-to-output map (JSON, or CSV by extension); `cut_points` RMS level at every cut, `cut_near_sound` warnings; README on what `verified` cannot tell you.
- **2.21.1** — Losing part of a stream is not `verified` (`streams` counts, `stream_lengths`, `decode` first/last second); MPEG-TS copy cut with no video re-encodes (`stream_lost`); printed `commands` shell-quoted safely.
- **2.21.0** — Verdict-thresholds table held to code by test; README "Why 42 tools?" (MCP core 12 + 30 by name); −50 dBFS and tolerances become named constants, values unchanged.

### 2.20.0 to 2.12.1 — measured lengths, fillers, unverified lists, thresholds

Full notes: [CHANGELOG-2x.detail-02-2-20-0-to-2-12-1.md](CHANGELOG-2x.detail-02-2-20-0-to-2-12-1.md).

- **2.20.0** — `join.py` reports `inputs_duration`/`transition_shortening` beside `expected_duration`; `silence.py` labels removed spans `digital` vs `below_threshold` (`silence_kinds`/`silence_breakdown`); `loudness.py` no longer lengthens sound through AAC; `export.py` measures its preset's length limit.
- **2.19.0** — Traditional Chinese fonts (`--lang zh-TW`/`zh-HK`/`zh-Hant`/`yue`); filler lists `ko`/`zh`/`ru`/`nl`/`pl`/`tr`; Japanese split-token fillers cut with pause guard; `--filler-extra "you know"` matches; whisper.cpp ja/zh token timings.
- **2.18.0** — Steps carry property/expected/measured/delta/tolerance/provenance, `attribution: unresolved`; `unverified` lists; cut losing video not verified; `audio_substituted` named; one true-peak tolerance (0.1 dB).
- **2.17.4** — Non-ASCII font paths on Windows (8.3/ASCII copy); `verify --timeout 0` = no limit; contract admits render audio-only; docs sweep (join re-encodes until 2.24.0); e2e tests parallel (936, 21 vs 35 min).
- **2.17.3** — README Paper section linking the Verification-Driven Coding paper (DOI 10.5281/zenodo.23720216); nothing else.
- **2.17.2** — `cut.py --segments` re-encode joins fade sound 20 ms each side (`--declick-ms`/`--no-declick`, stream copy unfaded); GitHub Pages site generated from repo Markdown, dead links fail the build; one-hour recording timings (hour-long export needs `--timeout 0` or `--fast`).
- **2.17.1** — Claude Code plugin marketplace added; install is `/plugin install ffmpeg-skill --marketplace kajisho5/ffmpeg-skill`.
- **2.17.0** — `check.py --content` `dropouts` row: digital-silence gaps ≤ −80 dBFS, 20 ms–1 s, WARN never FAIL; Sponsor badge restored.
- **2.16.1** — `contract --json` declares every `render.py` result key (`intermediate_preset`, `caption`, `snap`), test-enforced.
- **2.16.0** — `render.py --intermediate-preset` defaults to `superfast` (was `veryfast` in 2.15.0; `ultrafast` measured and rejected on SSIM).
- **2.15.0** — Stages before an encoding export use `veryfast` intermediates (`--intermediate-preset`; `medium` restores old behaviour; not without export, under `--fast`, or for `copy`); 30 s reels render 41.7 s vs 51.8 s, SSIM 0.997.
- **2.14.0** — FFmpeg 5.x deprecated: works in 2.x, `doctor`/installer warn, 3.0.0 requires 6.1.
- **2.13.0** — `overlay.py --place SRC_START-SRC_END@AT` (repeatable, with `--video`) lays ranges of one layer at chosen times in one pass; overlaps and `--start`/`--end`/`--fade` alongside refused.
- **2.12.1** — `look.py` contact-sheet timecodes add back the mid-slice seek; `docs/design-decisions.md` contents list, test-held; `npm run test:fast` contract suite alone.

### 2.12.0 to 2.10.8 — diagnostics, structured refusals, retag, CVE advice

Full notes: [CHANGELOG-2x.detail-03-2-12-0-to-2-10-8.md](CHANGELOG-2x.detail-03-2-12-0-to-2-10-8.md).

- **2.12.0** — Remaining fallbacks/skips/warnings become `diagnostics`, codes in contract; `font_used`; skipped counts; `encoder_missing` vs `encoder_list_unreadable`; MCP parse error −32700. Degraded ≠ asked-for: render `verified` = all stages, content check without platform, cache `miss_reasons`, export `trimmed`/unmeasured loudness fails, `camera_not_started`, report sections as steps, batch row error/verified/cache identity, verify keeps `kind`/`reason`.
- **2.11.0** — Stable `error.reason`/`details`; `diagnostics: {warnings, fallbacks, skipped}`; refused plan lists input fingerprints + audit log (`--audit-log`); `unbound_inputs`; output lock held to deadline, takeovers recorded.
- **2.10.11** — `--retag` rewrites stream colour description (bitstream filters), verifies tags, re-encodes via `setparams` if wrong; overlay multi-line text per-line on FFmpeg 8.0–8.1.0 (supersedes 2.10.9 warning).
- **2.10.10** — Python 3.9 deprecation dated 2.10.9, the release that shipped it, not 2.11.0.
- **2.10.9** — `doctor` `ffmpeg_security` table (checked 2026-10-22; CVE-2026-8461; advice only, nothing fetched); Python 3.9 deprecated, removed 3.0.0; FFmpeg 8.0.1 fixes: `pad.py` hang, `silence.py` broken `aselect`, multi-line `drawtext` box.
- **2.10.8** — README FAQ: Remotion comparison, filter graph not validated before a run (`--dry-run` prints, `--plan` fingerprints, `doctor` checks capabilities); MCP ToolAnnotations in `tools/list`.

### 2.10.7 to 2.8.5 — displayed size, delogo, BT.709 conversion, ASR model

Full notes: [CHANGELOG-2x.detail-04-2-10-7-to-2-8-5.md](CHANGELOG-2x.detail-04-2-10-7-to-2-8-5.md).

- **2.10.7** — Rotated files measured and composited at displayed size (`overlay.py` scale/margins, `broll.py`, `cropdetect.py` source size, `look.py --safe`); colour-emoji probe and Windows font paths survive colons/drive letters.
- **2.10.6** — PR title only (#343); its fixes are the 2.10.5 entries.
- **2.10.5** — `redact --mode delogo` (≥1 px inside frame, HDR refused; count 42); README FAQ scope; release-check full MCP catalogue; text `--scale` refused; MCP argv `--timeout 0`; `speedramp` last end honoured; Windows Store `python3` skipped; `cut --accurate` picture at 0; `Nirmala.ttc` hi/bn/ta.
- **2.10.4** — `join.py` clip picture starts at 0 like its sound; no one-frame hole from a late first video packet.
- **2.10.3** — Drawn colours land in tagged BT.709 (pads, text, boxes, backgrounds, waveform; ASS `YCbCr Matrix: None`; greys unchanged); untagged clips labelled BT.709 beside converted ones in join/multicam/broll/overlay `--video`.
- **2.10.2** — RGB pictures, JPEG stills, PNG sequences, logos, emoji PNGs and every `grid.py` cell converted to BT.709; logo composites in YUV, leaving video pixels alone; palette PNGs expanded first.
- **2.10.1** — BT.601 sources matrix-converted to BT.709 on every SDR re-encode, per input in joins; untagged/BT.709/HDR/copy/ProRes unchanged; `check.py` fix names `export.py`, `--retag` only relabels (supersedes 2.8.7's advice).
- **2.10.0** — `render.py` project `overlays[]` video layer (`"video"`, mapped to `overlay.py --video`, plus `chromakey*` keys), composited after `fit`, cache-keyed, `not_exported` in timelines; invalid combinations refused before stage one.
- **2.9.0** — `FFMPEG_SKILL_ASR_MODEL` per-machine speech model; `silence.py --filler --transcribe --model`; Parakeet model in the variable offered to Parakeet engines only, Whisper keeps `base`; `transcription.model` names what ran.
- **2.8.7** — `check.py` colour row reads the matrix tag (BT.601 matrix WARNs; BT.709-matrix-only passes worded as such); its `--retag bt709` fix advice superseded by 2.10.1.
- **2.8.6** — Build without libx264/libx265 encodes on VideoToolbox automatically (Apple Silicon; `hw.source: "auto"`); `doctor` `covered_by` agrees, `ok`/`usable` describe what will run.
- **2.8.5** — PR title only; substance is 2.8.4's whisper.cpp `-mc 0`.

### 2.8.4 to 2.8.0 — whisper decoding, ffmpeg-full, exact cut joins

Full notes: [CHANGELOG-2x.detail-05-2-8-4-to-2-8-0.md](CHANGELOG-2x.detail-05-2-8-4-to-2-8-0.md).

- **2.8.4** — `cut.py --segments --accurate` no longer hangs on a mid-stream colour-tag change (`-reinit_filter 0` per segment input; mid-stream frame-size change caveat recorded); whisper.cpp decoded with `-mc 0` (no previous-text context; repetition loops gone, word-weighted WER falls for base/small/large-v3-turbo, gigaspeech slightly worse).
- **2.8.3** — macOS: Homebrew keg-only `ffmpeg-full` preferred over lean `ffmpeg` on PATH (`doctor` `ffmpeg_path`/`ffmpeg_source`); `doctor` distinguishes absent drawtext from crashing drawtext.
- **2.8.2** — PR title only: macOS install hint says how to put keg-only `ffmpeg-full` on PATH.
- **2.8.1** — Wrapped titles on Windows (LF text files, CRLF normalised); `graphics.py` title/lower-third/hook layout follows line count; `silence.py --filler` uses the transcript's language, unknown language refused, not treated as English; speech language normalisation (`en-US`/`eng`/`English` → `en`, `--language auto` is none) with a recorded English-only-model gap; VideoToolbox `hw.fallback` reported by outcome.
- **2.8.0** — `cut --vfr-guard average|sampled|off` (default `average` then); segments past video end hold/re-cut; copy segment joins exact or re-cut (`join_check`, open-GOP/mismatched re-cut, rename only on pass); opt-in `--keep-hevc`/`--edit-list` (3.0 defaults later), `stored_preroll`/`av_start_skew`/`start_snapped`; microsecond `-ss`/`-t`; sub-frame cuts refused; `reencode_reason`, honest `hybrid`.

### 2.7.0 to 2.2.5 — Parakeet, VideoToolbox, boomerang, silent content

Full notes: [CHANGELOG-2x.detail-06-2-7-0-to-2-2-5.md](CHANGELOG-2x.detail-06-2-7-0-to-2-2-5.md).

- **2.7.0** — Parakeet engines for `--transcribe`; `auto` English→Parakeet else Whisper, assumed-English warned; `transcription` block; whisper.cpp `-l auto`; failed engines named (`engine_failed`/`english_only`/`no_speech`); model-download disclosure.
- **2.6.0** — VideoToolbox `--hw`/`--no-hw`; `FFMPEG_SKILL_HW=1` defaults all but export presets; measured CRF→`-q:v` curves (1.1–3.5× bytes); only its own refusal retries on CPU; results name `encoder`/`hw`; caches key on GPU; `doctor` `hw`; dry-run encoder list via ffprobe.
- **2.5.1** — `graphics.py` wrapped titles keep line breaks and centre per line; `overlay.py --text` keeps user newlines.
- **2.5.0** — `loop.py --boomerang` forward-then-backward, turnaround frames shown once, CFR by frame index, audio dropped with a note; ~2 GiB warning, <3 frames and >32767-frame cycles refused.
- **2.4.2** — `join.py --dry-run` plain cut with pending input notes placeholder trim lengths; restates 2.4.1's `expected_duration` change.
- **2.4.1** — Plain-cut join (`--transition none`) leaves no hole where sound outruns picture: one length for both streams, last frame held or sound trimmed, `expected_duration` counts those lengths.
- **2.4.0** — `join.py` `silent` entries carry `at`/`end`; `--allow-silent N[,N]` marks a planned pause (`intended: true`, no warning).
- **2.3.2** — `doctor` probes drawtext with the tools' `fontfile=`; raw docstrings kill `SyntaxWarning`; SKILL.md MCP count is the other 30, not 42.
- **2.3.1** — Plan `check` step honours `"content": true` with or without a platform.
- **2.3.0** — Valid-but-empty caught: silent join/audio/waveform inputs (`--on-silent`, −50 dBFS), no `-Infinity`/`NaN` JSON, invisible cues refused, whitespace text refused, `check --content` black/frozen/silence, silent track WARN/FAIL, `short_segments`/`duplicates`, ASR `no_speech`.
- **2.2.5** — `multicam.py --edl` is a plain cut list, not an editor EDL; timeline routing goes `--write-project` then `render.py --export-timeline`.

### 2.2.4 to 2.0.0 — sidecar guards, timelines, the 2.0 breaks

Full notes: [CHANGELOG-2x.detail-07-2-2-4-to-2-0-0.md](CHANGELOG-2x.detail-07-2-2-4-to-2-0-0.md).

- **2.2.4** — Caption sidecars refused without `--overwrite`, all outputs checked before ASR; waveform forwards shared flags, keeps child error kinds; audio/render name every bad input in one refusal.
- **2.2.3** — `--to-sdr` gamut-converts BT.2020 SDR (`sdr_path`); crossfaded joins keep sound with picture, `duration` verification, per-stream probe `duration`.
- **2.2.2** — `join --dry-run` plans pending inputs by extension (`pending`, `expected_duration: null`); `--export-timeline` FCPXML validates, string times parsed, non-object values refused by key, frame sized by `fit.py` rule. Known then: crop bars, `frame` vs `fit`, unread-section disagreement, batch intermediate naming.
- **2.2.1** — `render.py`, `caption.py --mode mux` and `sequence.py` name every bad input before any work (missing/empty/directory sources, missing subtitle tracks, numbering gaps).
- **2.2.0** — `join.py --list parts.txt` (relative paths, `#` comments, `file 'x.wav'` lines); every input checked first, all problems in one `kind: input` refusal (`problems[]`); `--on-missing skip` joins the rest (`skipped` key); empty list refused.
- **2.1.0** — `render --export-timeline` FCPXML/EDL/OTIO, centred dissolves at rendered length, rest in `not_exported`; verified via `opentimelineio` read-back, not in editors. BT.2020 SDR wording fixed.
- **2.0.0** — Removed `--crf` alias (`--quality` 18, proxy 30; export keeps `--crf`), MCP `json`/`progress`, `result_v2` withdrawn. Existing output refused without `--overwrite`; `hdr` PQ/HLG/DV only, `bt2020_or_hdr` wider; render refuses existing output first. Deprecations from 1.10.0 (2026-09-13), 90-day half waived.

## Detail Files

- [CHANGELOG-2x.detail-01-2-24-1-to-2-21-0.md](CHANGELOG-2x.detail-01-2-24-1-to-2-21-0.md) — 2.24.1 to 2.21.0: copy join, `--max-mb`, `--repair`, output identity, `--compare`, content rows, path guards, silence timemap. Open for a release in that range.
- [CHANGELOG-2x.detail-02-2-20-0-to-2-12-1.md](CHANGELOG-2x.detail-02-2-20-0-to-2-12-1.md) — 2.20.0 to 2.12.1: measured lengths, Traditional Chinese fonts, fillers, unverified lists, declick, intermediate preset, overlay `--place`. Open for a release in that range.
- [CHANGELOG-2x.detail-03-2-12-0-to-2-10-8.md](CHANGELOG-2x.detail-03-2-12-0-to-2-10-8.md) — 2.12.0 to 2.10.8: diagnostics, structured refusals, audit log, `--retag`, doctor CVE advisory, Python 3.9 deprecation. Open for a release in that range.
- [CHANGELOG-2x.detail-04-2-10-7-to-2-8-5.md](CHANGELOG-2x.detail-04-2-10-7-to-2-8-5.md) — 2.10.7 to 2.8.5: displayed size, `delogo`, BT.709 conversion, render video layer, ASR model, VideoToolbox auto-fallback. Open for a release in that range.
- [CHANGELOG-2x.detail-05-2-8-4-to-2-8-0.md](CHANGELOG-2x.detail-05-2-8-4-to-2-8-0.md) — 2.8.4 to 2.8.0: whisper.cpp `-mc 0`, Homebrew `ffmpeg-full`, filler language, exact `cut.py` segment joins and opt-ins. Open for a release in that range.
- [CHANGELOG-2x.detail-06-2-7-0-to-2-2-5.md](CHANGELOG-2x.detail-06-2-7-0-to-2-2-5.md) — 2.7.0 to 2.2.5: Parakeet, VideoToolbox `--hw`, boomerang, plain-cut joins, silent-content guards. Open for a release in that range.
- [CHANGELOG-2x.detail-07-2-2-4-to-2-0-0.md](CHANGELOG-2x.detail-07-2-2-4-to-2-0-0.md) — 2.2.4 to 2.0.0: sidecar guards, `--to-sdr` gamut path, pending-input dry runs, editor timelines, the 2.0 breaks. Open for a release in that range.
- [CHANGELOG.md](CHANGELOG.md) — the short form: current release, still-current defaults and breaks, guards, and the version index. Open it first.
- [CHANGELOG-4x.md](CHANGELOG-4x.md) — full notes for 4.40.16 to 4.0.0. Open it for a release in that major.
- [CHANGELOG-3x.md](CHANGELOG-3x.md) — full notes for 3.15.1 to 3.0.0. Open it for a release in that major.
- [CHANGELOG-1x.md](CHANGELOG-1x.md) — full notes for 1.26.0 to 1.0.0. Open it for a release in that major.
- [CHANGELOG-0x.md](CHANGELOG-0x.md) — full notes for 0.16.15 to 0.1.0. Open it for a release in that major.
