# Changelog 3.x (3.15.1 to 3.0.0)

Index to the full release notes for ffmpeg-skill 3.x: a short entry per release here, the full notes verbatim in the fourteen detail files at the end. Open a detail file for what a specific release changed, or why. `CHANGELOG.md` keeps the current release, still-current defaults and breaks, and a heading for every version.

Defaults and counts are as of the release stating them, not current. The count stayed 42. Superseded below: multi-clip `frame`-vs-`fit` (deferred 3.8.16/3.8.22) settled for `fit` in 3.10.0; 3.8.16's atempo/freeze/reverse leftovers fixed in 3.8.22; a refused data stream costing the subtitle track (3.8.23) ended in 3.10.1, whose open `cut -o x.mka` picture item ended with `.mka` audio-only (3.14.0/3.14.1); marketplace at the repository root (3.4.0) moved to the plugin branch in 3.4.1.

## What 3.x established

- **3.0 floors/defaults.** FFmpeg ≥6.1, Python ≥3.10, refused up front below; `contract_version` 2.0; `cut.py` keeps edit list and HEVC, `--vfr-guard sampled` (3.0.0).
- **Refuse before ffmpeg, by name.** Missing encoder/filter, out-of-range/non-finite numbers, unread flags, wrong-format files, audio-only output names, `.webm`/`.wma` encodes: named `reason`, dry runs included (3.4.0, 3.6.1, 3.7.0, 3.8.6, 3.8.9, 3.9.3, 3.10.1).
- **Nothing unmeasured stated.** `source_carry` kept/dropped (3.3.0), dropped tracks named, unmeasured reported `not_measured`, never a value/pass (3.6.7, 3.8.9); platform length/size guidance WARN, not FAIL (3.8.0).
- **Frame/sample-exact timing.** Late streams, VFR, windows, holds, joins, sound ends land on the frame/sample named, picture with sound (3.1.6, 3.6.3, 3.8.1–3.8.4, 3.8.12, 3.8.16, 3.8.22, 3.9.2).
- **Colour converted, tagged as converted.** Identity LUT exact, full-range/RGB/HDR-RGB converted not relabelled, alpha kept or its loss fails verification (3.1.6, 3.2.3, 3.8.2, 3.13.1).
- **Paths guarded like outputs.** Side/plan/temp/lock files and every project-named file; playlists, DASH/IMF, protocol URLs refused by content (3.1.5, 3.6.1, 3.6.2, 3.8.17, 3.8.19, 3.8.21).

## Releases, newest first

### 3.15.1 to 3.9.2 — setup, .mka audio, measured placement, VFR grids

Full notes: [CHANGELOG-3x.detail-01-3-15-1-to-3-9-2.md](CHANGELOG-3x.detail-01-3-15-1-to-3-9-2.md).

- **3.15.1** — CI checks stopping fixes fixing earlier fixes.
- **3.15.0** — `npx ffmpeg-skill setup` for a new machine.
- **3.14.1** — `.mka` output treated as audio.
- **3.14.0** — `look --compare-at`; Chinese wrap keeps two-character words; measured picture placement (export/render); `.mka` audio-only (FLAC/copy); loudness correction labelled; drop-frame cues, cue-rate warning; RTL caption order; release version not from PR title; MCP encode progress; Vietnamese fonts; `waveform --at`; crop-check sampled times.
- **3.13.2** — Subtitled Reels edit documented; `doctor` Whisper startup; image-sequence frames bound.
- **3.13.1** — HDR/BT.2020 RGB re-encoded with its output matrix (bt2020nc), not BT.601.
- **3.13.0** — MCP tool selection (`FFMPEG_SKILL_MCP_TOOLS`, named); `fit` retime details; opt-in edit review; `join` tab ffconcat.
- **3.12.2** — WAV by RIFF header; `doctor` FFmpeg licence; saved-plan side inputs bound.
- **3.12.1** — Open-GOP cut test diagnostics kept.
- **3.12.0** — `fit --fit crop` advisory `crop_check`; picture under audio filename refused; `render` crops per clip before joining.
- **3.11.3** — Execution guards documented; `cut` verifies copied-segment duration.
- **3.11.2** — Result claims require execution evidence.
- **3.11.1** — Export fixture seeded (test).
- **3.11.0** — `fit --duration` `large_speed_change` beyond 1.15×; dep bumps.
- **3.10.2** — Wrap never breaks a reduplicated ideograph (看看).
- **3.10.1** — Refused data stream costs only itself; `metadata` refuses container-incompatible copies; picture tools refuse audio extensions; `audio`/`loudness` keep late-sound lead as silence; `graphics` fades fit short windows. Left open: `caption` burn/`waveform` drop source subtitles.
- **3.10.0** — Multi-clip `render` size/timing from the `fit` object, render and timeline export alike.
- **3.9.3** — `.aif`/`.aiff`/`.caf` written PCM; `.wma` encode refused (copy kept); still to `export`/`join` refused, naming `insert.py`.
- **3.9.2** — VFR cut grid from the cut start; VFR `freeze --at 0`/`pad --start` keeps last frame.

### 3.9.1 to 3.8.20 — cache honesty, stills, subtitles, colour flags

Full notes: [CHANGELOG-3x.detail-02-3-9-1-to-3-8-20.md](CHANGELOG-3x.detail-02-3-9-1-to-3-8-20.md).

- **3.9.1** — `batch --dry-run` cached cuts apart from planned; `render --cache` re-keys at stage end (`cache_inputs_changed`).
- **3.9.0** — `fit` measured `picture` rectangle/share/scale/cropped; still-where-clip-needed refused; `look` past-end refused; `stabilize` RGB; `caption --fonts-dir` face reported.
- **3.8.23** — `cut` `audio_lead_dropped` warning; `crop`/`stabilize` keep+convert subtitles; `overlay --fade` out within window.
- **3.8.22** — `reverse` VFR in sync; atempo sound placed where retiming puts it (`speedramp`/`fit`/`audio`); `freeze` in VFR gap in sync.
- **3.8.21** — `render`/`waveform` missing filter/encoder refused before stage one; `cut --dry-run` `possible_reencode_reason`; `batch` step without `{out}` refused; `render` delivers caption SRT; cache keys side inputs/brand files; interrupted runs name kept files; second stop signal ignored.
- **3.8.20** — Colour flags take bare hex any first digit; seven digits after `0x`/`#` refused.

### 3.8.19 to 3.8.17 — side-input guards, stills, audit #465

Full notes: [CHANGELOG-3x.detail-03-3-8-19-to-3-8-17.md](CHANGELOG-3x.detail-03-3-8-19-to-3-8-17.md).

- **3.8.19** — Output named like a side input refused; `verify` cues/report collisions guarded; blurred pad small frames; `fit interpolate --fps` frames at N; `sequence` bad frame refused; side file vs brand font/logo refused.
- **3.8.18** — Stills fill `broll`/`grid`, still-only grid refused, `overlay` still main one picture; non-font refused; unknown brand key refused (`loudness` note-only); `report --pack` strict; unmeasured loudness pinned.
- **3.8.17** — Audit #465: `still_unreadable`; `render` `--json-brief` plans; SIGTERM before SIGKILL; unknown colour refused; `%` still names literal; hard-link/case output refused; stale-lock race closed; no leftover `out/`; caption wrap linear; MCP failure in `content`, ping/cancel, specs built once, `hdr` `strip_dovi`.

### 3.8.16 to 3.8.14 — VFR conform, exact positions, verify/JSON

Full notes: [CHANGELOG-3x.detail-04-3-8-16-to-3-8-14.md](CHANGELOG-3x.detail-04-3-8-16-to-3-8-14.md).

- **3.8.16** — VFR conformed by `fps` filter, picture with sound; `overlay` named pixel exact; `fit crop` anchor kept, odd offset noted; one-clip timeline from `fit`.
- **3.8.15** — `export` extracted alpha to limited-range key luma.
- **3.8.14** — `verify` never overwrites inputs, stems/`out_dir` fixed, walks every media extension; `--json-brief` alone prints JSON; `redact` blur colour; eval second-edit; BT.2020 no-transfer not HLG; `color --to-sdr --force` honest; `fit trim` keeps tracks; `look -o` stem; extensionless output refused; `proxy` not wider; `sphere` square pixels; `stabilize --zoom` only zoom; youtube fps divisor cap; `export --max-mb --normalize` in budget; `probe --field` JSON; `contract --tool`; npm no bytecode; gallery/eval honesty.

### 3.8.13 to 3.8.11 — audio/sync/silence audit, exact windows, compositing

Full notes: [CHANGELOG-3x.detail-05-3-8-13-to-3-8-11.md](CHANGELOG-3x.detail-05-3-8-13-to-3-8-11.md).

- **3.8.13** — `audio --duck-amount` depth dB, limiter on mix, fade/bitrate/help fixed; `sync` confidence; `multicam` overlap/drift/project speed+transition; `scenes` highlights/sheet; analysis memory; beat-grid bound; `waveform` default name; `silence` margins/EDL/clock/max-cuts; `cut --smart`/late sound/`--remove`; over-long fades silent; Matroska `DURATION` as end; FFmpeg 9 WAV misread.
- **3.8.12** — Bounds keep the named frame (half-frame offsets); cutaway/mute/`sync` delay to the sample; `pad`/`freeze` sound by whole frames; `loop` gap fill.
- **3.8.11** — Compositing/time audit (`loop` crossfade, `background` angle, odd `redact`/`crop`, chapter track, `reverse` memory, sticker, grid labels, `broll` overlap, `freeze` subtitles); VFR `reverse`, `straighten` size, attachments kept, `source_carry` attachments/video streams, printed temp commands not re-runnable.

### 3.8.10 to 3.8.8 — captions audit, refuse-before-run, cache keys

Full notes: [CHANGELOG-3x.detail-06-3-8-10-to-3-8-8.md](CHANGELOG-3x.detail-06-3-8-10-to-3-8-8.md).

- **3.8.10** — Captions audit #457: eight scripts font-matched; fullwidth kinsoku; emoji placement/margins; karaoke first-word wait, `--offset` word timings, animate/word styles; mux no burn-in wrap; placeholder keeps overrides; `doctor` emoji `mono`; bold `font_used`; `--language` hint; SRT braces drawn.
- **3.8.9** — Missing encoder/filter refused pre-run incl. dry run; unmeasured never stated; emoji diagnostic matches route; wrong-format file refused by name.
- **3.8.8** — Cache keys ns mtimes + every project file (change once); `render` work dir per run; output named for content; caller text cannot add lines, lone-surrogate JSON refused; EDL limits; `render`/`batch` flag honesty.

### 3.8.7 to 3.8.3 — docs match code, range refusals, sample ends

Full notes: [CHANGELOG-3x.detail-07-3-8-7-to-3-8-3.md](CHANGELOG-3x.detail-07-3-8-7-to-3-8-3.md).

- **3.8.7** — Contract/SKILL/references/README match code: pending-input dry runs, schema keys test-held, descriptions, error kinds, old-FFmpeg hint, normalize list.
- **3.8.6** — Out-of-range values refused pre-run; `--timeout` 0–500000 s; `cropdetect --limit 1` top of range; unread flags refused; `audio --voice --denoise` strength; `caption mux --offset` all tracks; unread project/recipe values refused.
- **3.8.5** — Karaoke word-timing sidecar found after SRT layout.
- **3.8.4** — `fit trim` sound end, `broll`/`sync` delays to the sample.
- **3.8.3** — `overlay`/`waveform`/`loop`/`sync` sound ends, `pad`/`freeze` silence to the sample.

### 3.8.2 to 3.6.7 — alpha colour, no-length, guidance, audio flags, not-measured

Full notes: [CHANGELOG-3x.detail-08-3-8-2-to-3-6-7.md](CHANGELOG-3x.detail-08-3-8-2-to-3-6-7.md).

- **3.8.2** — `--keep-alpha` RGB source BT.709 YUV tagged so; LUT/premultiplied/overlay siblings.
- **3.8.1** — No-length input refused (`input_length()`, remux hint); `grid`/`broll`/`multicam` sound to sample.
- **3.8.0** — `check --platform` length/size guidance WARN `basis`, exit code changes; caller limits still FAIL; `export` still trims.
- **3.7.0** — `audio --tempo`/`--length-samples`/`--sample-rate`/`--channel`; `gbr`/`bt470*` tags respelled; silent VP9/AV1 `.webm` allowed; limiter latency; sample-exact pad/trim; H.264/AAC `.webm` refused.
- **3.6.7** — Tests order-independent; sweep every one-file tool; CI release/Pages; installer; docs/evals; unmeasured reported not measured everywhere.

### 3.6.6 to 3.6.3 — probed streams, one reader, output recheck, join frames

Full notes: [CHANGELOG-3x.detail-09-3-6-6-to-3-6-3.md](CHANGELOG-3x.detail-09-3-6-6-to-3-6-3.md).

- **3.6.6** — Tools write the probed picture/sound (`probed_maps()`), measurements read the same.
- **3.6.5** — One text/JSON reader (BOM, line ends); SRT by timing line; deep/wrong-type JSON refused; whisper word shapes tolerated.
- **3.6.4** — Output rechecked under lock before replace; `sequence` exact frame grid/rates; tagged-unpublished release recovery (not tags ≤3.6.3).
- **3.6.3** — `join` whole frames/samples, xfade on frame, short-clip rate; release waits npm version, not `latest`.

### 3.6.2 to 3.6.1 — security, audit highs, manifest refusals

Full notes: [CHANGELOG-3x.detail-10-3-6-2-to-3-6-1.md](CHANGELOG-3x.detail-10-3-6-2-to-3-6-1.md).

- **3.6.2** — Actions pinned, per-job write scopes, SRI, parser fuzzing; MCP read-only `--plan` refused, writers destructive; structured value never an option; `batch` side files/watch settling; text symbols not emoji; wrap keeps space, Korean at spaces; SRT markup styled; `speedramp`/`sync` timing; uppercase `.MOV`/`.MP4`; timecode moves; ITU downmix no clip; `--to-sdr` peak to white; overlay opacity YUV; 10-bit overlays; sentence flags named; binary-search lookup.
- **3.6.1** — DASH/IMF/`subfile,` refused by content; concat line-break paths refused; exclusive temps; `render` output vs any project file; colour six hex digits.

### 3.6.0 to 3.3.0 — silence margins, plugin, expect-changed, source_carry

Full notes: [CHANGELOG-3x.detail-11-3-6-0-to-3-3-0.md](CHANGELOG-3x.detail-11-3-6-0-to-3-3-0.md).

- **3.6.0** — `silence --sentence-min-silence`/`--sentence-margin-tail` from transcript punctuation.
- **3.5.0** — `silence --margin-lead`/`--margin-tail`; MCP Registry live, release-published (OIDC/Sigstore).
- **3.4.3** — Plugin listing name/links/`PRIVACY.md`.
- **3.4.2** — Plugin icon picture chunks only.
- **3.4.1** — Plugin icon shipped, no installer in plugin tree; marketplace plugin-branch subdir, 2.7 MB; Claude Code ≥2.1.69.
- **3.4.0** — `check --expect-changed` `change_scope`; `nan`/`inf` refused every numeric flag/time; plugin branch subdir.
- **3.3.0** — `source_carry` kept/dropped + warning; `npx ffmpeg-skill mcp`; `tests/sweep.py`; Codex/Gemini/Cursor discovery; `plugin` branch; `caption --srt --position`; odd-size JPEG/clip; release PR by merge SHA.

### 3.2.3 to 3.1.8 — alpha, legal levels, smart cut, delivery, orchestration

Full notes: [CHANGELOG-3x.detail-12-3-2-3-to-3-1-8.md](CHANGELOG-3x.detail-12-3-2-3-to-3-1-8.md).

- **3.2.3** — `--keep-alpha` grading/compositing, `background --transparent`; lost alpha fails verification; `check --levels`, `color --legalize`; `cut --smart`; `probe --keyframes-near`; `doctor` decoders.
- **3.2.2** — `scenes --beats` audio-only, grid ≤1 ms on click tracks.
- **3.2.1** — `audio --denoise-strength` 20..60.
- **3.2.0** — `look --guides`; `export` key-fill/alpha/DNxHR masters; `loudness --versions`; `loop --crossfade` + `seam`.
- **3.1.8** — `render` export+chapters; metadata `+faststart`; `.webm` default output `.mp4`; `batch` work dirs/no-write/case collisions; no blind re-encode; kept file named on stop; probe timeout.

### 3.1.7 to 3.1.5 — filler/timeline, colour/sync audit, side-file guards

Full notes: [CHANGELOG-3x.detail-13-3-1-7-to-3-1-5.md](CHANGELOG-3x.detail-13-3-1-7-to-3-1-5.md).

- **3.1.7** — Filler margin around silences only; transcripts on file clock; `no_speech`; no-audio caption refused; timeline timecode/rate/clamp/chapters; mux track conversion; SRT grammar copy; Windows fonts; contract keys/reasons.
- **3.1.6** — `freeze`/`reverse` FFmpeg 7+; identity LUT; full-range mixing/drawing; untagged BT.709 in previews; 6500 K identity; `grid 1x1` refused; late-stream sync across tools; non-square pixels displayed; text wraps; sheet stamps; grid labels; `freeze --at` frame; EXIF rotation; `straighten` crop; one-frame `speedramp` refused.
- **3.1.5** — Side files/`--plan` output-guarded; `%` names literal; backslash/space paths escaped; `x:name` refused off Windows.

### 3.1.4 to 3.0.0 — HDR10, escaping, lean builds, 3.0 breaks

Full notes: [CHANGELOG-3x.detail-14-3-1-4-to-3-0-0.md](CHANGELOG-3x.detail-14-3-1-4-to-3-0-0.md).

- **3.1.4** — HDR10 static metadata to x265/SVT-AV1, loss measured; notes escaped.
- **3.1.3** — Control chars escaped in messages; `audio_tracks_dropped` every tool; grid/scenes sheet without drawtext.
- **3.1.2** — No-libass `filter_missing` pre-run; `look` without drawtext; tofu emoji `libass_glyph`; SRT as `--text` refused; `cut` dropped tracks; SKILL.md into `references/`.
- **3.1.1** — Pages landing page; AI-footage demos; Whisper filler priming.
- **3.1.0** — ffmpeg failure reasons named; `asr_engine_missing`; no orphan ffmpeg; no blind re-encode; silent-template loudness skip; CI three machines.
- **3.0.0** — FFmpeg ≥6.1/Python ≥3.10 refused below, `doctor` `unsupported`; `probe` `timecode`; `cut` edit-list/HEVC/`--vfr-guard sampled` defaults, `precision`/`keyframe_snapped` meanings; TS sampled-guard fix. 42 tools, `contract_version` 2.0, deprecation waiver in `docs/contract.md`.

## Detail Files

- [CHANGELOG-3x.detail-01-3-15-1-to-3-9-2.md](CHANGELOG-3x.detail-01-3-15-1-to-3-9-2.md) — 3.15.1 to 3.9.2: setup, `.mka` audio, measured placement, VFR grids. Open for a release in that range.
- [CHANGELOG-3x.detail-02-3-9-1-to-3-8-20.md](CHANGELOG-3x.detail-02-3-9-1-to-3-8-20.md) — 3.9.1 to 3.8.20: cache honesty, stills, subtitles, colour flags. Open for a release in that range.
- [CHANGELOG-3x.detail-03-3-8-19-to-3-8-17.md](CHANGELOG-3x.detail-03-3-8-19-to-3-8-17.md) — 3.8.19 to 3.8.17: side-input guards, stills, audit #465. Open for a release in that range.
- [CHANGELOG-3x.detail-04-3-8-16-to-3-8-14.md](CHANGELOG-3x.detail-04-3-8-16-to-3-8-14.md) — 3.8.16 to 3.8.14: VFR conform, exact positions, verify/JSON. Open for a release in that range.
- [CHANGELOG-3x.detail-05-3-8-13-to-3-8-11.md](CHANGELOG-3x.detail-05-3-8-13-to-3-8-11.md) — 3.8.13 to 3.8.11: audio/sync/silence audit, exact windows, compositing. Open for a release in that range.
- [CHANGELOG-3x.detail-06-3-8-10-to-3-8-8.md](CHANGELOG-3x.detail-06-3-8-10-to-3-8-8.md) — 3.8.10 to 3.8.8: captions audit, refuse-before-run, cache keys. Open for a release in that range.
- [CHANGELOG-3x.detail-07-3-8-7-to-3-8-3.md](CHANGELOG-3x.detail-07-3-8-7-to-3-8-3.md) — 3.8.7 to 3.8.3: docs match code, range refusals, sample ends. Open for a release in that range.
- [CHANGELOG-3x.detail-08-3-8-2-to-3-6-7.md](CHANGELOG-3x.detail-08-3-8-2-to-3-6-7.md) — 3.8.2 to 3.6.7: alpha colour, no-length, guidance, audio flags, not-measured. Open for a release in that range.
- [CHANGELOG-3x.detail-09-3-6-6-to-3-6-3.md](CHANGELOG-3x.detail-09-3-6-6-to-3-6-3.md) — 3.6.6 to 3.6.3: probed streams, one reader, output recheck, join frames. Open for a release in that range.
- [CHANGELOG-3x.detail-10-3-6-2-to-3-6-1.md](CHANGELOG-3x.detail-10-3-6-2-to-3-6-1.md) — 3.6.2 to 3.6.1: security, audit highs, manifest refusals. Open for a release in that range.
- [CHANGELOG-3x.detail-11-3-6-0-to-3-3-0.md](CHANGELOG-3x.detail-11-3-6-0-to-3-3-0.md) — 3.6.0 to 3.3.0: silence margins, plugin, expect-changed, `source_carry`. Open for a release in that range.
- [CHANGELOG-3x.detail-12-3-2-3-to-3-1-8.md](CHANGELOG-3x.detail-12-3-2-3-to-3-1-8.md) — 3.2.3 to 3.1.8: alpha, legal levels, smart cut, delivery, orchestration. Open for a release in that range.
- [CHANGELOG-3x.detail-13-3-1-7-to-3-1-5.md](CHANGELOG-3x.detail-13-3-1-7-to-3-1-5.md) — 3.1.7 to 3.1.5: filler/timeline, colour/sync audit, side-file guards. Open for a release in that range.
- [CHANGELOG-3x.detail-14-3-1-4-to-3-0-0.md](CHANGELOG-3x.detail-14-3-1-4-to-3-0-0.md) — 3.1.4 to 3.0.0: HDR10, escaping, lean builds, 3.0 breaks. Open for a release in that range.
- [CHANGELOG.md](CHANGELOG.md) — short form: current release, still-current defaults/breaks, version index. Open first.
- [CHANGELOG-4x.md](CHANGELOG-4x.md) — 4.40.16 to 4.0.0, open for a release in that major.
- [CHANGELOG-2x.md](CHANGELOG-2x.md) — 2.24.1 to 2.0.0, open for a release in that major.
- [CHANGELOG-1x.md](CHANGELOG-1x.md) — 1.26.0 to 1.0.0, open for a release in that major.
- [CHANGELOG-0x.md](CHANGELOG-0x.md) — 0.16.15 to 0.1.0, open for a release in that major.
