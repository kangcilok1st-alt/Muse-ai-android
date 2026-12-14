# Changelog 1.x (1.26.0 to 1.0.0)

Index to the full release notes for ffmpeg-skill 1.x: a short entry per release here, the full notes in the seven detail files at the end. Open a detail file for what a specific release changed, or why. `CHANGELOG.md` keeps the current release, still-current defaults and breaks, and a heading for every version.

Defaults and tool counts below are as of the release stating them, not current. The count reached 42 with `broll.py` (1.4.0) and stayed 42 through 1.26.0 — later features went into existing tools, since a new tool under the 1.x guarantee would be permanent surface. No 1.x release carries a date. Two notes repeat or correct earlier ones: the audio-guards paragraph appears verbatim in both 1.13.0 and 1.12.0, and 1.12.0 corrects 1.11.1's eval-11 counts (agents did not read the reference files; the earlier counts matched file names inside SKILL.md).

## What 1.x established

- **Delivery as one table, then templates.** `scripts/_platforms.py` (1.14.0) describes each destination once — frame, fps, compliance spec, UI safe zone, caption defaults, export preset — and `check.py`/`export.py` derive from it. `render.py --template NAME` and the social pack build on it.
- **Captions fitted, wrapped and shaped, never rewritten.** Fonts by writing system, missing font fails the job (1.12.0); emoji PNG overlays and complex-script shaping via libass (1.15.0); phrase-aware wrapping (1.16.0); no breaks inside Thai runs or katakana words (1.16.1); size fitted before splitting (1.17.0); side margins from the horizontal safe zone (1.17.2). Cue text is burned as written.
- **Measured, then acted on; refusal over invention.** Beat grids and filler removal only where measured (1.17.0), chapter markers with placeholder `Chapter N` titles (1.16.0). Rejected with reasons recorded: `loudness.py --dialogue`, `audio.py --chapters` (1.13.0), fetched cover art (1.16.0), downloaded emoji assets (1.15.0).
- **The contract grew up.** `--plan` files executed after confirmation (1.6.0), verified-result reporting (1.7.0), `--codec`/`--quality` (1.8.0), one time grammar (1.9.0), deprecations and `result_v2` for 2.0 (1.5.0, 1.10.0), `--json-brief` and two-tier SKILL.md (1.11.0), MCP core-12 `tools/list` (1.18.3) and prompts (1.24.0).
- **Audits as releases.** Boundary sweep (561 runs), fifth audit, sixth/seventh reviews, evals 5–23b: output locks, even-dimension retry, subtitle tracks dropped-and-reported where a timeline move desyncs them, dry runs on real measurements, unknown project keys refused by name.

## Releases, newest first

### 1.26.0 to 1.17.0 — karaoke words, MCP surface, caption fitting, throughput

Full notes: [CHANGELOG-1x.detail-01-1-26-0-to-1-17-0.md](CHANGELOG-1x.detail-01-1-26-0-to-1-17-0.md).

- **1.26.0** — Docs/evals only: eval 23b coverage for `--karaoke-style word` and the `+faststart` fixes; repo-local code-review skill; regex-only eval runner. Opus-grader/trigger-judge blocked on model access.
- **1.25.0** — `-movflags +faststart` on the remaining MP4 stream-copy paths (#279).
- **1.24.1** — `caption.py --karaoke-style word` (one ASS event per word, active word scaled/emboldened, past/upcoming colours); loudness stream-copy regains `+faststart`; SKILL.md table regrouped by intent.
- **1.24.0** — MCP prompts capability, five workflow recipes (#272).
- **1.23.0** — MCP `tools/list` descriptions one line; structured-arguments note moved to `initialize`.
- **1.22.0** — `batch.py` reports `cut.py`'s stream-copy vs hybrid re-encode rate across a folder.
- **1.21.0** — `contract --json` per-tool examples parsed from SKILL.md's table; demos for `--shots`, `--speech-aware`, `--motion-centre`, `--switch energy`; eval-set expansions.
- **1.20.0** — `look.py --ink` measures non-background pixels per PNG.
- **1.19.3 / 1.19.2** — `graphics.py` slices an unbreakable overlong word at the column edge, matching `caption.py`; SKILL.md rows fixed.
- **1.19.1** — `--filler` no longer jump-cuts unrelated silence gaps.
- **1.19.0** — `multicam.py --write-project` reproduces its cut decision as a `render.py` project.
- **1.18.4** — Caption word wider than the column breaks at the edge instead of clipping; `scratchpad/` gitignored.
- **1.18.3** — MCP default `tools/list` is the core 12, opt-in for the full 42.
- **1.18.2 / 1.18.1** — README/SKILL.md routing for the five 1.18.0 flags (`scenes`/`cropdetect`/`silence`/`sync`/`multicam`); margin write-up moved to 1.17.2.
- **1.18.0** — Measured analysis and multicam at scale (#246); `_common/text.py` split into fonts/emoji/drawtext/wrap, no behaviour change. The note is one line and names no flags; the routing fixes above name only the five tools.
- **1.17.3** — SKILL.md: cue text burned as written; keep template max-lines, let size drop.
- **1.17.2** — Caption ASS side margins from the horizontal safe zone, not vertical `--margin` (since 1.14; TikTok gave libass a 240 px column, one word per line). Fitter budget is exactly `play_w - MarginL - MarginR`; `--fit-size off` fixture re-pinned.
- **1.17.1** — Caption size fitted on the template path too (`"fit_size": "on"`; explicit `fit_size`/brand size wins, `"off"` reproduces 1.17.0 byte for byte); project captions accept `fit_size`/`min_size`/`fit_size_scope`; SKILL.md routes 1.17 features; partial result is `Done:` plus shortfall in `Notes:`; `text_unchanged` reported. Child output decoded UTF-8, never the code page (#234: cp932 made `probe.py` exit 0 unmeasured); empty ffprobe output refuses `kind: input`.
- **1.17.0** — `caption.py --fit-size auto|on|off`, `--min-size` (4.5 %-of-height floor), `--fit-size-scope`: size fitted before splitting, text never rewritten, `fit_exhausted` below the floor, `off` restores 1.16.1 byte for byte. `scenes.py --beats`; `cut.py --snap beats` refuses below confidence. `silence.py --filler` only where an engine measured the word (en/ja/es/de/fr/pt/it; `like`/`tipo`/`cioè` excluded); no word timestamps = refusal by name. `batch.py --jobs N|auto` capped `min(N, cpu_count, 8)`. `render.py --cache DIR`/`--from STAGE`, no default cache. ASR/SRT code moved to `_common/asr.py`.

### 1.16.1 to 1.15.1 — long-form delivery, phrase-aware captions, `_common` package

Full notes: [CHANGELOG-1x.detail-02-1-16-1-to-1-15-1.md](CHANGELOG-1x.detail-02-1-16-1-to-1-15-1.md).

- **1.16.1** — Never break inside a Thai run (break at a writer's space/`|`, else stay long) or a katakana word; `overlong` count with the fix named.
- **1.16.0** — Audiogram (`waveform.py --image`, `render.py --template audiogram`; no new tool), `metadata.py --auto-chapters` (placeholder titles, `-c copy`, two decodes), multi-language subtitle tracks in one `caption.py --mode mux` (repeatable `--srt :lang`, ISO-639-2 for MP4/MOV, `.mkv` past two tracks), informational `check.py` `subtitles` row. Phrase-aware wrapping by default (`--wrap measured` restores 1.15.1). Fixes: audiogram `--fps`/`--platform`, unasked mux `default` track, `verified` under `--dry-run`, MPEG-4 subtitle titles `null`.
- **1.15.1** — Refactor only: `_common.py` (3072 lines) becomes the `_common/` package behind a facade re-exporting all 184 names; tests split by tool group. Contract JSON, MCP `tools/list`, all 42 `--help` byte-identical to 1.15.0.

### 1.15.0 — emoji and complex-script shaping

Full notes: [CHANGELOG-1x.detail-03-1-15-0.md](CHANGELOG-1x.detail-03-1-15-0.md).

- Emoji (`--emoji auto|color|png|mono|none`, `--emoji-assets/scale/max` on caption/graphics/overlay): colour route is a PNG overlay (drawtext cannot load CBDT/sbix faces); local assets only, nothing downloaded; exact box reserved with alpha-hidden `\fsp`. `doctor` `.fonts.emoji`, `libass_color` from a render probe.
- `graphics.py --text-render auto|ass|drawtext`: shaping scripts (`hi bn ta te kn ml gu pa si th lo km my`) via libass; pinned drawtext with one is a refusal. `overlay.py --text` refuses shaping scripts. `bn`/`ta`/`lo` join detected scripts.
- `'`/`%` survive drawn text via `textfile=…:expansion=none`, superseding the drop-both decision. No orphan lines; ZWJ no longer starts an emoji cluster; emoji PNGs last the whole cue; RTL emoji placed from the rendered end; private temp files, `--dry-run` writes nothing.
- Known then, P2 carried forward (not a current claim): non-raw docstring, `geq` demo placeholders, dead branch, unused parameter, harmless command reorder. SKILL.md 30,000-byte budget test-enforced.

### 1.14.0 to 1.12.0 — delivery templates, audio bed, fonts by script

Full notes: [CHANGELOG-1x.detail-04-1-14-0-to-1-12-0.md](CHANGELOG-1x.detail-04-1-14-0-to-1-12-0.md).

- **1.14.0** — Delivery table (`_platforms.py`, count stays 42) and templates (`render.py --template tiktok|reels|shorts|youtube-shorts|youtube|x|linkedin|facebook|podcast`, `--list-templates`, `--write-project`, social pack `--template all` with `<stem>_pack.md`, `planned` under `--dry-run`). Per-destination presets (`youtube-hdr` refuses SDR, `youtube-av1`, `check --platform facebook`). Safe-zone margins via `--platform` (TikTok 22 %/14 %, Reels 20 %/12 %, Shorts 18 %/12 %, feed 5 %), `look.py --safe`, `fit.py --fit blur`, `graphics.py --template sticker|hook|meme`.
- **1.13.0** — `audio.py --voice light|medium|strong` (bare = `medium`, old chain byte for byte; MCP `{"voice": true}` still works), sayable duck parameters, `--stereo-widen` (refuses mono/>2ch without `--downmix`), never-ducked `--effects` stem, loudness LRA both sides, podcast rows that never FAIL. Project `audio.stems` and `chapters` (last stage before `check`, validated first). Not shipped: `loudness --dialogue`, `audio --chapters`.
- **1.12.0** — Fonts by script (ja/zh/ko/ar/he/hi/th/ru/el): covering font resolved, none = `kind: input` failure, no fontconfig = `unknown` not `missing`, explicit/brand font kept; `--lang` for Han-only text; `doctor` per-script fonts. Measured-width caption wrap, `--max-lines` 2, `--min-duration` 1.0, `--offset`; cue files never edited in place; karaoke uses real word timings. Corrects 1.11.1's eval counts.

### 1.11.1 to 1.7.0 — token diet, deprecations, encoders, verified results

Full notes: [CHANGELOG-1x.detail-05-1-11-1-to-1-7-0.md](CHANGELOG-1x.detail-05-1-11-1-to-1-7-0.md).

- **1.11.1** — SKILL.md stops sending agents to references/`doctor` every job (eval 11: 72.2k vs 68.7k tokens/run; counts corrected in 1.12.0).
- **1.11.0** — Two-tier SKILL.md (37.8 → 29.1 KB, no rule removed), `--json-brief` on every tool (`--json` unchanged), short plain `doctor`.
- **1.10.1** — Unknown project keys refused naming the nearest valid key; `--crf` warning covers abbreviations; `'zz': not a time`; lean MCP stability scoped to names/`required`.
- **1.10.0** — Deprecated for 2.0.0 removal, working in 1.x: v1 success keys beside `result_v2`, `--crf` alias (`export.py` keeps its own), MCP `json`/`progress`, wide `probe.hdr` (use `hdr_signal`), overwrite-with-warning. Optional `ctx=` on `run`/`emit`/`die`/`info`.
- **1.9.1** — `@fps` in cue files, one `@` only; `time_arg()` in metadata/multicam/speedramp.
- **1.9.0** — One time grammar (`hh:mm:ss:ff@fps` everywhere); `probe.hdr_signal`; `render.py` `--normalize` on by default for platform presets without a `loudness` stage.
- **1.8.1** — `export --normalize` private temp name (no longer destroys `<output>_loudnorm.<ext>`); prores without `-o` refused with `.mov` hint; `cut --codec` switches to `--accurate` and says so.
- **1.8.0** — `--codec h264|hevc|av1|prores` + `--quality` on re-encoding tools, one resolver: hevc HDR Main10, av1 SVT-AV1/libaom, prores 422 HQ `.mov`/`.mkv`, h264 refuses HDR; `export.py` refuses `--codec`.
- **1.7.2** — `check.py` without `--platform` assumes youtube, judgement rows WARN not FAIL; render export `normalize` forwarded.
- **1.7.1** — `export --normalize` fixes a missed platform spec in one call; render frame size from export preset; report language = request language.
- **1.7.0** — Writing tools report `verification`/`verified` (loudness miss = `completed`, `verified: false`). Plan edges: analysis `--plan` written at exit, `verify --plan` refused, argv/filter files fingerprinted.

### 1.6.0 to 1.4.6 — plans, result_v2, boundary sweep, audits

Full notes: [CHANGELOG-1x.detail-06-1-6-0-to-1-4-6.md](CHANGELOG-1x.detail-06-1-6-0-to-1-4-6.md).

- **1.6.0** — `--plan FILE` everywhere; `render.py FILE` executes it, refusing changed inputs.
- **1.5.2** — `overlay --fade` without `--end` is fade-in only; export presets report measured `loudness`; `cut.py` `lossless_alternative`.
- **1.5.1** — Render refuses output = own clip source; `fit --method trim` drops/reports subtitles; transcribe writes nothing under `--dry-run`, sidecar next to output; `batch --watch` Ctrl-C clean.
- **1.5.0** — Opt-in `result_v2` (`FFMPEG_SKILL_RESULT_V2=1`) previews the 2.0 shape.
- **1.4.15** — ffmpeg failure always exits 1 (`ffmpeg_returncode` in JSON); subtitle track kept or `dropped_non_av_streams: true` where the timeline moves.
- **1.4.14** — Boundary sweep (561 runs): output lock, even-dimension retry, cut/pad subtitle drops reported, unwritable dir `kind: input` before ffmpeg, HDR refused by `color --correct`/`--lut` (`--force` overrides).
- **1.4.13** — No re-encode at clip `speed` 1.0; newline-safe `commands`; 16-bit levels; `--analyze-seconds` ≤ 900; shorter help trims MCP list 118 → 112 KB.
- **1.4.12** — Fifth audit: `bit_depth`, mono left alone, replace-audio length, missing-duration formatting, karaoke `\kf`, render copy guards, 5.1 joins, vendor ffprobe versions. Then-recorded: BT.2020 SDR on HDR path until 2.0, `escape_drawtext` drops `'`/`%` (superseded 1.15.0), overwrite warns until 2.0.
- **1.4.11** — Directory/nonexistent-dir outputs `kind: input` before ffmpeg; batch outdir no longer doubles.
- **1.4.10** — `loudness.py` holds `--tp` in the written file (bitrate, then ceiling lowered); SIGINT/SIGTERM stop ffmpeg, `kind: interrupted` 130/143; apostrophe filter paths intact.
- **1.4.9** — `--dry-run` writes no side files; SMPTE via input fps everywhere, bad time `kind: input`; `cut --segments` refuses output = input; `dependencies` PRs never release.
- **1.4.8** — Windows concat forward slashes; SMPTE agree at 29.97/59.94; installer swap safe; HDR join/broll/grid; Windows font search.
- **1.4.7** — Dry runs measure for real (`analysis_only`); shared flags reach children; guarded cue/recipe reads.
- **1.4.6** — `docs/design-decisions.md` + `AGENTS.md`; counts read 42, count test widened; sibling-run wall-clock ceiling 4× `--timeout` + 60 s; npm ships agent-facing references only.

### 1.4.5 to 1.0.0 — guards, timeouts, two tools, the accidental major

Full notes: [CHANGELOG-1x.detail-07-1-4-5-to-1-0-0.md](CHANGELOG-1x.detail-07-1-4-5-to-1-0-0.md).

- **1.4.5** — `--preset` enum, `--crf` 0–51 checked first; silence `hint`, cut `nearest_keyframes`, `error.hint`; `broll --pad-color` validated; MCP `structuredContent` failures; render re-raises stage failures.
- **1.4.4** — Failed check/render/batch/verify: `status: failed`, `kind: verification`, detail kept; analysis under `--timeout`.
- **1.4.3** — Failed run never costs an existing output (sibling temp, replace on success); `--timeout` under `--progress`.
- **1.4.2** — `color --correct` no longer desaturates bt709 sources (#159).
- **1.4.1** — `--timeout` everywhere (default 1800 s; `kind: timeout`, exit 124) and `--overwrite` (warns; `FFMPEG_SKILL_NO_OVERWRITE=1` refuses, 2.0 default). Music bed never shortens video.
- **1.4.0** — New `broll.py` (#158); count 42 from here through 1.26.0.
- **1.3.1** — SKILL.md frontmatter valid strict YAML (#161).
- **1.3.0** — New `metadata.py`: chapters and tags, streams copied (#157).
- **1.2.0** — `--pad-fill blur` on `fit.py`/`export.py` (#155).
- **1.1.1** — FFmpeg 5.x fixes; CI on 5.1.1 and 7.1 (#156).
- **1.1.0** — Claude Code plugin manifest; 1.x stability/deprecation policy, pinned surface, verified npm publishes; chore-only merges stop releasing.
- **1.0.4** — Automation never auto-bumps major, stops chore-only releases (#145).
- **1.0.3** — Codex install path, stale tool count, two silent CI holes (#136).
- **1.0.2 / 1.0.1** — CI dependency bumps only.
- **1.0.0** — **Accidental major:** 1.0.0–1.0.2 change nothing over 0.16.15; three CI bumps mislabelled `major` (fixed #145), kept because npm versions cannot be reused. Treat 1.0.x as 0.16.x renamed.

## Detail Files

- [CHANGELOG-1x.detail-01-1-26-0-to-1-17-0.md](CHANGELOG-1x.detail-01-1-26-0-to-1-17-0.md) — 1.26.0 to 1.17.0: karaoke word, `+faststart`, MCP prompts/core-12, measured analysis, caption margins/fit-size, beats, filler, `batch --jobs`, `render --cache`. Open for a release in that range.
- [CHANGELOG-1x.detail-02-1-16-1-to-1-15-1.md](CHANGELOG-1x.detail-02-1-16-1-to-1-15-1.md) — 1.16.1 to 1.15.1: Thai/katakana breaks, audiogram, auto-chapters, multi-language tracks, phrase-aware wrap, `_common` package. Open for a release in that range.
- [CHANGELOG-1x.detail-03-1-15-0.md](CHANGELOG-1x.detail-03-1-15-0.md) — 1.15.0: emoji overlays, libass shaping, `'`/`%` kept, orphan/ZWJ fixes, P2 list known then. Open for anything 1.15.0 changed.
- [CHANGELOG-1x.detail-04-1-14-0-to-1-12-0.md](CHANGELOG-1x.detail-04-1-14-0-to-1-12-0.md) — 1.14.0 to 1.12.0: delivery table/templates, social pack, safe zones, audio bed, fonts by script. Open for a release in that range.
- [CHANGELOG-1x.detail-05-1-11-1-to-1-7-0.md](CHANGELOG-1x.detail-05-1-11-1-to-1-7-0.md) — 1.11.1 to 1.7.0: token diet, `--json-brief`, deprecations, time grammar, `--codec`/`--quality`, verified results. Open for a release in that range.
- [CHANGELOG-1x.detail-06-1-6-0-to-1-4-6.md](CHANGELOG-1x.detail-06-1-6-0-to-1-4-6.md) — 1.6.0 to 1.4.6: `--plan`, `result_v2`, boundary sweep/audit, output locks, true-peak holding, signals, design-decisions. Open for a release in that range.
- [CHANGELOG-1x.detail-07-1-4-5-to-1-0-0.md](CHANGELOG-1x.detail-07-1-4-5-to-1-0-0.md) — 1.4.5 to 1.0.0: validation, verification failures, output safety, `--timeout`/`--overwrite`, `broll.py`, `metadata.py`, accidental major. Open for a release in that range.
- [CHANGELOG.md](CHANGELOG.md) — short form: current release, still-current defaults/breaks, guards, version index. Open first for anything current.
- [CHANGELOG-4x.md](CHANGELOG-4x.md) — full notes for 4.40.16 to 4.0.0. Open for a release in that major.
- [CHANGELOG-3x.md](CHANGELOG-3x.md) — full notes for 3.15.1 to 3.0.0. Open for a release in that major.
- [CHANGELOG-2x.md](CHANGELOG-2x.md) — full notes for 2.24.1 to 2.0.0. Open for a release in that major.
- [CHANGELOG-0x.md](CHANGELOG-0x.md) — full notes for 0.16.15 to 0.1.0. Open for a release in that major.
