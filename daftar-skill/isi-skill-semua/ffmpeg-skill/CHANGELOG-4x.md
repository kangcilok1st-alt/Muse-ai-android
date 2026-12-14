# Changelog 4.x (4.40.16 to 4.0.0)

Index to the full release notes for ffmpeg-skill 4.x: a short entry per release here, the full notes in the seven detail files at the end. Open a detail file for what a specific release changed, or why. `CHANGELOG.md` keeps the current release, still-current defaults and breaks, and a heading for every version; 4.40.16 and 4.8.0 are kept in full there and only pointed to here.

Defaults and counts are as of the release stating them, not current. Superseded below: tool count 42 (4.0.0) became 41 when `crop.py` folded into `fit.py` (4.21.0); `join.py --duration` refusal (4.26.0) partly reversed in 4.39.2 (`--transition none` accepted with a note, no `--transition` still refused); `overlay.py` emoji options deprecated 4.20.2, removed 4.22.3; AAC `-aac_coder twoloop` on FFmpeg 9.1+ (4.3.1) replaced by `fast` (4.26.2); Python 3.10 deprecated 4.38.0, removed in 5.0.0. Some fixes repeat across releases (MPEG-TS/PS seek 4.28.1/4.26.5, AVI/ASF refusal 4.26.4/4.26.3, sound clock 4.22.1/4.21.1, startup 4.6.2/4.6.1, guessed names 4.1.2/4.1.1); the detail files keep them verbatim.

## What 4.x established

- **Stability split (4.0.0).** 12 core tools `stable` for the whole major, the rest `beta`: a beta argument or output key may change in a minor after one minor in `deprecated`.
- **Defaults that changed.** `export.py` platform presets meet platform loudness (`--no-normalize` restores measure-and-report, 4.0.0); `join.py` joins end to end, `--transition fade` for the old 0.5 s crossfade (4.26.0, 4.39.2); unnamed speech refused rather than transcribed as English (4.0.0).
- **Refuse before ffmpeg, by name.** Unread options (4.40.8), out-of-range numbers (4.1.3), `--fps 0` (4.40.13), non-language codes (4.40.14), composite times with minutes/seconds ≥60 (4.40.5), containers that cannot hold the write (`.webm`, `.avi`/`.wmv`/`.asf`/`.flv` B-frames, `.mxf`, `.mpg` AAC; 4.8.4–4.26.4), split-output names (4.2.2), unknown extensions and unreadable inputs (4.0.0). A refusal names the option as typed (4.40.15).
- **Local files only.** `-protocol_whitelist file` on every input and optional `FFMPEG_SKILL_ROOTS` confinement (4.17.0); usage logging opt-in, local, no values or paths (4.28.0).
- **Measured, not claimed.** `placement` boxes (4.9.0), stream-copy `snapped_segments` (4.10.0), `wrote` first line (4.5.0), `--expect-changed`/`--expect-audio-changed`/`--expect-removed`/`--change-grid` (4.11.0–4.22.0), `render --compare-project` (4.20.0), loudness bands and stereo width (4.33.0).
- **Audio and editing additions.** Multi-track `--track` (4.7.0), J/L-cuts (4.6.0), word-timed cuts (4.12.0), `scenes --find` (4.27.0), true-peak limiting (4.32.0), `--pan` (4.35.0), parametric `--eq` (4.36.0), `--gain-envelope` (4.37.0), `--crop-path` (4.34.0), `--zoom` (4.16.0), PNG-sequence export (4.39.0), XMEML timeline export (4.40.6), NVENC `--hw` off macOS (4.31.0).

## Releases, newest first

### 4.40.16 to 4.37.1 — refusals named as typed, complex-script captions, audio beds

Full notes: [CHANGELOG-4x.detail-01-4-40-16-to-4-37-1.md](CHANGELOG-4x.detail-01-4-40-16-to-4-37-1.md).

- **4.40.16** — Kept in full in `CHANGELOG.md` (`color --lut-strength` without `--lut` refused).
- **4.40.15** — A refusal names an option the way the caller typed it, every two-spelling option.
- **4.40.14** — A language code that is not one refused wherever read; `ja_JP` locale hint kept.
- **4.40.13** — `--fps 0` refused by every tool; `caption --auto-seconds 0`, `fit --max-speed 0` refused up front.
- **4.40.12** — Thai/Lao/Khmer/Myanmar/Indic captions burned via ASS `shaping=complex`; tone marks kept.
- **4.40.11** — Timeline refuses negative transition duration, non-positive fps/width/height, `speed: ""`; npm trusted publishing.
- **4.40.10** — `sync`/`multicam` `refine()` uses full overlap range for unequal-length clips.
- **4.40.9** — Cached Android screen recording pinned; decoded frame intervals checked offline.
- **4.40.8** — An option the call does not read refused instead of dropped (16 tools), named with what reads it.
- **4.40.7** — Side files rechecked under output lock before writing, written in place if existing.
- **4.40.6** — `render --export-timeline edit.xml` writes Final Cut Pro 7 XML (XMEML).
- **4.40.5** — Composite times refused when a field is not a plain number or minutes/seconds ≥60.
- **4.40.4** — CI: CodeQL on a PR only when shipped code changes.
- **4.40.3** — `--fps` takes a rational (`30000/1001`); rate written exactly.
- **4.40.2** — `audio --track-name`/`--track-lang` without `--track` label the input's own sound; docs source/size tracking.
- **4.40.1** — `setup --preview` lists destinations and FFmpeg action, installs nothing.
- **4.40.0** — `audio --music-start`/`--effects-start` place a bed, sample-aligned when rate known.
- **4.39.3** — Soft-subtitle muxing ignores brand karaoke default; explicit `--karaoke` still needs burn.
- **4.39.2** — `join --duration` with `--transition none` accepted again (ignored with note).
- **4.39.1** — Placement check reads each render once, not 256 times; corpus harness and tool counts fixed.
- **4.39.0** — `export --preset png-sequence`: numbered RGBA PNGs plus `manifest.json` with sha256s.
- **4.38.2** — Rate changes keep 20 kHz band; hard-driven true-peak limiter retries and holds ceiling.
- **4.38.1** — `check --content` black/frozen/silence rows say where (up to five spans).
- **4.38.0** — Python 3.10 deprecated, removed in 5.0.0; `doctor`/installer warn for 3.11+.
- **4.37.3** — Channel 0 with gain envelope: no false whole-track level mismatch.
- **4.37.2** — Help words from first-try round: `loudness` measures only, `--end`/`--crop-path`/`--gain-point` answers.
- **4.37.1** — `loudness --bands` window past the sound ends with it; late `--start` noted.

### 4.37.0 to 4.28.0 — gain, EQ, pan, crop-path, NVENC, usage log

Full notes: [CHANGELOG-4x.detail-02-4-37-0-to-4-28-0.md](CHANGELOG-4x.detail-02-4-37-0-to-4-28-0.md).

- **4.37.0** — `audio --gain-envelope`/`--gain-point` ride level per sample, main track or bed.
- **4.36.0** — `audio --eq`/`--eq-file`/`--eq-max-gain`: typed parametric EQ, refused not clamped.
- **4.35.0** — `audio --pan`/`--music-pan`/`--effects-pan` under `--pan-law`; stereo balanced, not summed.
- **4.34.0** — `fit --crop-path` moves crop window over time; unfollowable paths refused pre-run.
- **4.33.0** — `loudness --measure-only --bands` per-band levels, stereo width, per-channel.
- **4.32.0** — `audio --limit-mode true-peak` holds ceiling in dBTP at 4x rate; defect-ledger test class closed.
- **4.31.0** — `--hw` uses NVIDIA NVENC off macOS, VideoToolbox on it; CPU fallback reported.
- **4.30.0** — `silence` hint names threshold that finds pauses; with/without-skill benchmark and page.
- **4.29.1** — Stopped step removes its output lock; CI two-stage, changed area first, weekly next-FFmpeg.
- **4.29.0** — `speedramp --speed/--start/--end`; `try:` lines the parser takes; vertical safe zones raised; caption-delivery harness.
- **4.28.1** — MPEG-TS/PS seeks decode from keyframe; picture-alone times count from file start.
- **4.28.0** — Opt-in local usage log (`FFMPEG_SKILL_USAGE_LOG`); design decisions one file each.

### 4.27.0 to 4.22.2 — word find, container refusals, join default, emoji removal

Full notes: [CHANGELOG-4x.detail-03-4-27-0-to-4-22-2.md](CHANGELOG-4x.detail-03-4-27-0-to-4-22-2.md).

- **4.27.0** — `scenes --find "TEXT" --words` says when a word or phrase is said.
- **4.26.5** — MPEG-TS/PS seek from keyframe; `fit trim` fades on delivered frames; ProRes still leaves picture alone.
- **4.26.4** — `.avi`/`.wmv`/`.asf`/`.flv` B-frame and `.mpg` AAC outputs refused; NUT/FLV/TS lengths from packets.
- **4.26.3** — `.avi`/`.wmv`/`.asf` B-frame and `.mpg` AAC outputs refused; `.mxf` refusal reason corrected.
- **4.26.2** — FFmpeg 9.1+ AAC coder `fast`; Windows CI on 9.1.0; tests not resting on build promises.
- **4.26.1** — SKILL.md keeps only non-obvious request rows (35); all requests in `references/requests.md`.
- **4.26.0** — `join` joins end to end by default; `--transition fade` keeps old crossfade.
- **4.25.0** — Six use-case pages, Japanese README; ordinary edits ask for `--json-brief`.
- **4.24.0** — `render` template project encoded in one fused pass; `render_path` says fused/staged.
- **4.23.0** — `render --preview`, `cut --audition`, per-clip decisions, `fit` `placed` geometry.
- **4.22.5** — `caption` cue ends with the picture; held cues named in a note.
- **4.22.4** — Subtitle/timing readers take ASCII digits only, as FFmpeg does; others refused by name.
- **4.22.3** — `overlay` emoji options removed (deprecated 4.20.2); `deprecated_option` code leaves contract.
- **4.22.2** — Installer removes interrupted upgrade's `ffmpeg-skill.bak-<pid>`.

### 4.22.1 to 4.11.0 — file-clock sound, crop fold, roots, zoom, change scopes

Full notes: [CHANGELOG-4x.detail-04-4-22-1-to-4-11-0.md](CHANGELOG-4x.detail-04-4-22-1-to-4-11-0.md).

- **4.22.1** — Sound-only decode/render of MPEG-TS/PS counts from file start; `sync --replace-audio`, `loop` lead kept.
- **4.22.0** — `check --change-grid 32|64|96` finer tiles; `--change-floor` without `--expect-changed` refused.
- **4.21.1** — Sound-only decode of MPEG-TS/PS counts from file start; `sync --replace-audio` likewise.
- **4.21.0** — `crop.py` folded into `fit.py --rect`, kept as alias; tool count now 41.
- **4.20.3** — FCPXML formats state colour space, no frame-rate-less format names.
- **4.20.2** — `overlay` emoji options deprecated with warning; `try:` line is a command the tool accepts.
- **4.20.1** — A zero an option cannot take refused (`export --duration`, caption/graphics sizes).
- **4.20.0** — `render --compare-project`: change scope derived from two projects, FAIL fails render.
- **4.19.0** — `FFMPEG_SKILL_ENCODE` house encoder settings, `locked` refuses disagreement; `encode`/`preview` in result.
- **4.18.0** — `silence --audition` join clips plus index; `fit crop` window reported as `crop`.
- **4.17.0** — `-protocol_whitelist file` on every input; `FFMPEG_SKILL_ROOTS` confinement; SECURITY.md scope.
- **4.16.1** — Premultiplied BT.709 ProRes 4444 grade read with BT.709, not BT.601.
- **4.16.0** — `fit --zoom in|out` timed push-in/pull-out, frames and timestamps kept, `zoom.check` reported.
- **4.15.0** — Untested FFmpeg (outside 6.x–9.x, git/vendor, unreadable) warns `ffmpeg_version_untested`, still runs.
- **4.14.0** — `check --content` frame-timing row: gaps WARN, repeated times FAIL.
- **4.13.0** — `check --expect-removed` cut checked minus declared spans; audio compare on Matroska.
- **4.12.0** — `cut --words --word-segments` word-timed cuts with margins and onset search.
- **4.11.0** — `check --expect-audio-changed`: sound side of `--expect-changed`, 0.1 s windows.

### 4.10.0 to 4.4.2 — copy spans, placement, tracks, colour tags, guards

Full notes: [CHANGELOG-4x.detail-05-4-10-0-to-4-4-2.md](CHANGELOG-4x.detail-05-4-10-0-to-4-4-2.md).

- **4.10.0** — Stream copy verified against keyframe-snapped span; `snapped_segments`, `copy_drift_large`.
- **4.9.0** — `caption`/`overlay`/`graphics` report measured `placement` box and `touches_edge`.
- **4.8.4** — `.mxf` re-encode output refused pre-run; changelog fragments under `changelog.d/`.
- **4.8.3** — Stream-copy `cut` of MXF keeps start timecode.
- **4.8.2** — Deeper picture written as 8-bit says so in `notes`, measured on written file.
- **4.8.1** — `fit` advises on flagged interlaced input; one file per defect-ledger entry.
- **4.8.0** — Kept in full in `CHANGELOG.md` (pictographs, BT.709 mixing, `--source-alpha-mode`).
- **4.7.1** — Per-test output directories isolated under `tests/out`.
- **4.7.0** — `audio --track` several named, language-tagged tracks in `.mov`/`.mkv`/`.mp4`.
- **4.6.5** — Mixing tools get FFmpeg 9 BT.709 relabel; colour-class guard runs every tool.
- **4.6.4** — BT.709 line over HDR: container tags agree with stream on FFmpeg 9.
- **4.6.3** — HDR/BT.2020 RGB converted with tagged matrix; 10-bit lines keep HDR tags.
- **4.6.2** — Faster tool startup (lazy xml import); `audio --duck` deterministic.
- **4.6.1** — Faster tool startup (lazy xml import), no output change.
- **4.6.0** — `join --audio-lead`/`--audio-lag` J- and L-cuts at every boundary.
- **4.5.3** — Chapters move with kept ranges; `chapters_not_retimed` warning; defect-class guards.
- **4.5.2** — Crop keeping under half the picture warned; chapters follow time changes.
- **4.5.1** — Forced `--fps` relabels timecode; `audio` keeps picture first; `broll` keeps 5.1.
- **4.5.0** — `wrote` first result line says what was written and where it misses.
- **4.4.2** — `font_used.substituted` is `null` where no face was established.

### 4.4.1 to 4.1.3 — frame-exact positions, corrected commands, range refusals

Full notes: [CHANGELOG-4x.detail-06-4-4-1-to-4-1-3.md](CHANGELOG-4x.detail-06-4-4-1-to-4-1-3.md).

- **4.4.1** — Millisecond position is its frame in `freeze`/`broll`/`speedramp`; one ordinary edit is one call.
- **4.4.0** — `audio --mute`, `fit` fades, `export --duration`; small 9:16 frame said; enlargement is Lanczos.
- **4.3.6** — MCP on Windows answers while pipe open; millisecond cut on its frame; option help completed.
- **4.3.5** — `look --at` no longer enlarges the frame.
- **4.3.4** — Picture mostly bars warned `picture_small_in_frame`; file unchanged.
- **4.3.3** — Unestablished fonts-dir selections left unresolved.
- **4.3.2** — Incomplete indexed input fails before partial output is accepted.
- **4.3.1** — FFmpeg 9.1+ AAC written with `-aac_coder twoloop` (superseded by `fast`, 4.26.2).
- **4.3.0** — Wrong call answered with corrected `try:` command; `proxy --height`, `redact --rect`, `metadata --chapter`.
- **4.2.2** — Output ffmpeg would split into its own names refused; unreachable range checks removed.
- **4.2.1** — Half frame rounds up in timeline; `render --cache --dry-run` leaves disk alone; `join --copy` span read whole.
- **4.2.0** — Options take the name people reach for as second spellings; older spellings keep working.
- **4.1.3** — Number outside an option's range refused on every tool; edge-value probe is a skill.

### 4.1.2 to 4.0.0 — guessed names, showcase, the 4.0 break

Full notes: [CHANGELOG-4x.detail-07-4-1-2-to-4-0-0.md](CHANGELOG-4x.detail-07-4-1-2-to-4-0-0.md).

- **4.1.2** — Shortened shared option names refused; guessed names answered; stumbles recorded and replayed.
- **4.1.1** — Guessed option name answered with the right one; stumbles recorded; one name per meaning decided.
- **4.1.0** — Review page ground; showcase and gallery rebuilt on real 1080p footage, English/Japanese.
- **4.0.1** — Pages 4.0 look and showcase; current logo files; release after hand-bumped major published again.
- **4.0.0** — Third deliberate break: stability split (12 stable, 30 beta), review page, platform loudness by default, unnamed speech refused, loudnorm timing, ignored-flag and input-name refusals. Migration in `docs/contract.md`, "What 4.0 changed".

## Detail Files

- [CHANGELOG-4x.detail-01-4-40-16-to-4-37-1.md](CHANGELOG-4x.detail-01-4-40-16-to-4-37-1.md) — 4.40.16 to 4.37.1: refusals named as typed, complex-script captions, audio beds. Open for a release in that range.
- [CHANGELOG-4x.detail-02-4-37-0-to-4-28-0.md](CHANGELOG-4x.detail-02-4-37-0-to-4-28-0.md) — 4.37.0 to 4.28.0: gain, EQ, pan, crop-path, NVENC, usage log. Open for a release in that range.
- [CHANGELOG-4x.detail-03-4-27-0-to-4-22-2.md](CHANGELOG-4x.detail-03-4-27-0-to-4-22-2.md) — 4.27.0 to 4.22.2: word find, container refusals, join default, emoji removal. Open for a release in that range.
- [CHANGELOG-4x.detail-04-4-22-1-to-4-11-0.md](CHANGELOG-4x.detail-04-4-22-1-to-4-11-0.md) — 4.22.1 to 4.11.0: file-clock sound, crop fold, roots, zoom, change scopes. Open for a release in that range.
- [CHANGELOG-4x.detail-05-4-10-0-to-4-4-2.md](CHANGELOG-4x.detail-05-4-10-0-to-4-4-2.md) — 4.10.0 to 4.4.2: copy spans, placement, tracks, colour tags, guards. Open for a release in that range.
- [CHANGELOG-4x.detail-06-4-4-1-to-4-1-3.md](CHANGELOG-4x.detail-06-4-4-1-to-4-1-3.md) — 4.4.1 to 4.1.3: frame-exact positions, corrected commands, range refusals. Open for a release in that range.
- [CHANGELOG-4x.detail-07-4-1-2-to-4-0-0.md](CHANGELOG-4x.detail-07-4-1-2-to-4-0-0.md) — 4.1.2 to 4.0.0: guessed names, showcase, the 4.0 break. Open for a release in that range.
- [CHANGELOG.md](CHANGELOG.md) — short form: current release, still-current defaults/breaks, version index. Open first.
- [CHANGELOG-3x.md](CHANGELOG-3x.md) — 3.15.1 to 3.0.0, open for a release in that major.
- [CHANGELOG-2x.md](CHANGELOG-2x.md) — 2.24.1 to 2.0.0, open for a release in that major.
- [CHANGELOG-1x.md](CHANGELOG-1x.md) — 1.26.0 to 1.0.0, open for a release in that major.
- [CHANGELOG-0x.md](CHANGELOG-0x.md) — 0.16.15 to 0.1.0, open for a release in that major.
