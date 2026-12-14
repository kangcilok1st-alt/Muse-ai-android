<p align="center"><b>Give your coding agent a video editor.</b><br>
Claude Code, Cursor, Codex or any MCP client edits your footage with local FFmpeg, then checks its own output.<br>
No cloud · No API keys · Python standard library · <a href="SECURITY.md#what-you-install-and-what-it-touches">What you install and what it touches</a></p>

<p align="center"><a href="https://kajisho5.github.io/ffmpeg-skill/"><b>Website</b></a> · <a href="#quick-start"><b>Quick start</b></a> · <a href="docs/use-cases/README.md"><b>Use cases</b></a> · <a href="docs/demos.md">Demos</a> · <a href="#tools">Tools</a> · <a href="#mcp">MCP</a> · <a href="https://www.npmjs.com/package/ffmpeg-skill">npm</a> · <b>English</b> · <a href="README.ja.md">日本語</a></p>

<p align="center"><a href="https://kajisho5.github.io/ffmpeg-skill/"><img src="brand/og.png" width="720" alt="ffmpeg-skill v4: Edit. Measure. Ship. 41 local FFmpeg tools, 12 stable; your agent does the work. A card shows final.mp4 measured: 59.98 s, 1080x1920, 30 fps, -14.0 LUFS, verified."></a></p>

<p align="center"><b>Use cases:</b> <a href="docs/use-cases/vertical-short.md">vertical short</a> · <a href="docs/use-cases/audiogram.md">audiogram</a> · <a href="docs/use-cases/phone-clip.md">phone clip</a> · <a href="docs/use-cases/cut-down.md">cut-down</a> · <a href="docs/use-cases/platforms.md">platforms</a> · <a href="docs/use-cases/two-cameras.md">two cameras</a></p>

```bash
npx ffmpeg-skill
```

This is the short form of the `ffmpeg-skill` README; the full text is in the detail files at the end (open with `muse.read`). An [Agent Skill](https://docs.anthropic.com/en/docs/agents-and-tools/agent-skills) for agents reading `SKILL.md`: probe → edit losslessly where possible → check → verify, **41 tools** over `ffmpeg`/`ffprobe`, all MCP-callable (`tools/list` core 12, `FFMPEG_SKILL_MCP_FULL=1` all 41) under a machine-readable contract. Offline if `ffmpeg`+`python3` on PATH; input-matching destinations refused, `--overwrite` to replace, typed options only, source+output probed before success. Demos: [docs/demos.md](docs/demos.md) (Veo footage, synthetic sound).

> **SPEC**: `input_schema` is derived at run time from the CLI's own `argparse` parser, never hand-authored; CI fails on drift. → [below](#what-is-spec)

### Review page

`npx ffmpeg-skill review project.json --result run.json` writes one local HTML file: sources, steps with checks, result in a phone frame with safe area, timeline. Number a clip/caption, write the change, copy the built instruction back to your agent. Nothing uploaded; EN/JA/KO/ZH.

## Standalone, and in an ecosystem

**Standalone:** local, no key/account/other repo. In [kajisho5](https://github.com/kajisho5)'s ecosystem it is the *hands* (cut/measure/export, JSON), not the *brain* (cut points, approval, caption wording — cues as written). Planning/graphs/Remotion: sibling skills (`video-production-agent`, `video-editing-skill`, `remotion-ffmpeg-skill`…); dependency one way.

## Why

Agents guess fps, codecs and re-encodes and report "done" unchecked. Here: probe first; structured tools, no shell; a readable contract; verification plus a contact sheet when the picture changed; local first. Optional local transcription (Parakeet/whisper) only when installed (`caption.py --transcribe`, `silence.py --transcribe`), else refuse with install lines; `--engine`/`--model` or `FFMPEG_SKILL_ASR_ENGINE`/`FFMPEG_SKILL_ASR_MODEL` (default auto/`base`). Audio never uploaded; models download on first run.

## Paper

Kajiyama, S. (2026). *What Is Verification-Driven Coding?* Zenodo. https://doi.org/10.5281/zenodo.23720216 — scores this skill only partially conformant.

## Quick start

`npx ffmpeg-skill setup` installs for every agent found (`~/.claude`, `~/.cursor`, `~/.codex`, `~/.agents`; Claude Code if none), installs FFmpeg if missing (`brew install ffmpeg-full`, `winget install --id Gyan.FFmpeg -e`, `sudo apt-get install -y ffmpeg`, printed first; `--no-ffmpeg` never runs a package manager), ends with `doctor` and returns its exit status (with no package manager it installs the skill, reports FFmpeg missing, exits non-zero). Needs Node 16+, Python 3.10+; installs neither.

```bash
npx ffmpeg-skill setup
```

One step at a time:

```bash
# 0. FFmpeg itself, once (Ubuntu/Debian shown; macOS and Windows are in the Install table below)
sudo apt install ffmpeg

# 1. install the skill for Claude Code (Cursor: --cursor, Codex: --codex, all three: --all)
npx ffmpeg-skill

# 2. check the machine: ffmpeg, ffprobe and every FFmpeg component the tools need
npx ffmpeg-skill doctor

# 3. (for agent frameworks) read the machine-readable contract
npx ffmpeg-skill contract --json | head -40
```

Speech captions need a local engine (`pip install faster-whisper`). Re-run `npx ffmpeg-skill` to refresh. `doctor` `ok` ≠ per-tool `usable`. Then ask your agent; it probes, edits, checks, looks, reports measured values.

### Deliver to a platform

```bash
python3 $S/render.py talk.mp4 --template tiktok --cues cues.txt
```

Fills `templates/tiktok.json`: 9:16, UI-safe word-pop captions, −14 LUFS, preset, check; `"fit_size": "on"`. Templates `tiktok` `reels` `shorts` `youtube-shorts` `youtube` `x` `linkedin` `facebook` `podcast` `audiogram`; `--template all` = seven video destinations + pack table. Shell use:

```bash
S=~/.claude/skills/ffmpeg-skill/scripts
python3 $S/probe.py input.mp4 --compact
python3 $S/fit.py input.mp4 --duration 60 --method trim --aspect 9:16 --dry-run    # plan a trim and reframe
python3 $S/export.py input.mp4 --preset reels --json                 # structured result with a probe of the output
```

Windows Git Bash: substitute `python`/`py` for `python3` if needed (installer/`doctor` handle it). More: [examples](examples/README.md), `npm run demo`.

## How it works

Agent reads `SKILL.md`, runs a typed tool, checks its structured result; MCP exposes the same tools from the contract, no own table. [Diagrams](references/architecture.md).

## Design principles

1. **Probe first** — duration, fps/VFR, size, rotation, bit depth, HDR/Dolby Vision, colour, audio; never decide from the file name.
2. **Lossless when possible** — `cut.py`/`loudness.py` copy untouched streams; `join.py` re-encodes to conform/crossfade (`--copy --transition none` copies matches).
3. **Plan before render** — `--dry-run`, `--plan FILE` (fingerprinted; `render`/`verify` refuse `--plan`), `--json`, `--fast`, `--progress`, `--timeout`, `--overwrite`.
4. **Contract** — all 41 tools plus `crop` alias (`alias_of`): schemas, role, capabilities, verification, `mutates_input: false`, `provides` ids. [docs/contract.md](docs/contract.md)
5. **Contract-derived MCP** — `mcp/server.py` builds `tools/list` from the contract; drift fails a byte-identical test.
6. **Capability detection** — `doctor` reads `ffmpeg -encoders/-decoders/-filters/-bsfs` before a job fails inside ffmpeg.
7. **Unknown is not missing** — unreadable listing ⇒ `unknown`, never `missing` or silently `available`.
8. **Verify** — probe output; picture changed ⇒ agent inspects `look.py` sheet (`Look:` line). No face/subject detection; anchors/ranking are the agent's.
9. **One label** — `Done:`, `Failed:`, or `Done:` with shortfall in `Notes:`.
10. **Keep originals** — never overwrite input; default output `<input>_<operation>.<ext>`; inputs hash-tested.

## Tools

41 public tools, Python 3.10+ stdlib, `--help`/`--dry-run`/`--json`/`--plan FILE`/`--json-brief`; re-encoders take `--codec`/`--quality`/`--hw` (except export/render/batch); flexible time grammar. Full flags: detail file, [references/scripts.md](references/scripts.md).

**Analysis and inspection**

| Tool | Does |
|---|---|
| `probe.py` | duration, fps/VFR, size, codecs, HDR/DV, colour, audio; `--analyze` Log |
| `scenes.py` | cuts, peaks, highlight proxies, sheet, `--beats`, `--shots`, `--speech`, `--find` phrase |
| `look.py` | contact sheet/frames/compare PNG; `--safe`, `--guides` |

**Editing**

| Tool | Does |
|---|---|
| `cut.py` | segments, copy-first, `--accurate`, `--smart`, `--remove`, `--snap beats`, `precision` |
| `join.py` | concat/crossfade conformed clips; `--list`, `--copy`, J/L-cuts |
| `silence.py` | remove dead air; `--list`, `--timemap`, `--filler`, `--speech-aware` |
| `fit.py` | duration/aspect/size, pad/crop/blur, `--rect` (`crop.py`), `--crop-path`, rotate/flip |
| `cropdetect.py` | letterbox rectangle for `fit.py --rect`; `--motion-centre`; analysis only |
| `deinterlace.py` | `yadif`, `--mode`, `--parity` |
| `denoise.py` | `hqdn3d` grain reduction, `--strength` |
| `redact.py` | blur/pixelate/`delogo` a given box; finds nothing |
| `sphere.py` | 360 viewport by yaw/pitch/roll/FOV; no tracking |
| `straighten.py` | arbitrary-angle rotate, `--fit crop/pad` |
| `insert.py` | still → silent clip, exact size/fps, Ken Burns |
| `background.py` | solid/gradient clip, no input; `--transparent` alpha |
| `reverse.py` | reverse video and audio |
| `stabilize.py` | two-pass vidstab |
| `sequence.py` | numbered/glob stills → video |
| `waveform.py` | waveform/spectrum video, `--at` PNG, `--image` audiogram |
| `freeze.py` | hold a frame (`--at`, `--hold`, insert/extend) |
| `pad.py` | black/silent timeline padding start/end |
| `speedramp.py` | per-span constant speeds |
| `loop.py` | repeat `--times`/to `--duration`; `--crossfade`, `--boomerang` |
| `broll.py` | B-roll window over A-roll; A length/audio kept |
| `metadata.py` | chapters/tags, streams copied; `--auto-chapters` |
| `grid.py` | `--cols`×`--rows` labelled clip grid |

**Audio**

| Tool | Does |
|---|---|
| `audio.py` | voice clean-up, typed dynamics/EQ/envelope, ducked beds, pan, tempo, extract, multi-track |
| `sync.py` | cross-correlation offset (1 ms) + drift; 2+ recordings |
| `loudness.py` | two-pass `loudnorm` −14 LUFS/−1 dBTP, copied video, re-measured; `--versions` |

**Picture**

| Tool | Does |
|---|---|
| `caption.py` | burn/mux SRT/ASS, safe wrap, karaoke, `--fit-size`, script fonts, `--transcribe` |
| `overlay.py` | logo/title `--text`, PiP, chromakey, `--place`, `--keep-alpha` |
| `graphics.py` | lower-thirds, cards, bars, stickers from brand kit; `--keep-alpha` |
| `color.py` | HDR→SDR, DV strip, LUT, correction, `--legalize`, `--keep-alpha` |

**Delivery**

| Tool | Does |
|---|---|
| `export.py` | platform/master presets; `--normalize`, `--max-mb`, `copy --repair` |
| `proxy.py` | small analysis proxy (`--width`, `--quality`, `--fps`) |
| `check.py` | PASS/WARN/FAIL vs specs; `--content`, `--compare`, `--levels` |
| `report.py` | HTML delivery report; `--pack` |

**Orchestration**

| Tool | Does |
|---|---|
| `render.py` | whole edit from `project.json` (`--init`, `--stop-after`, `--cache DIR`/`--from STAGE`, `fit_size`/`min_size`/`fit_size_scope`, `--template NAME INPUT`); `--export-timeline edit.fcpxml\|.xml\|.edl\|.otio` — in `.xml`, when only one side of a picture dissolve has sound, that sound is cut rather than crossfaded and timeline `notes` says so; `not_exported` names the rest; `video` layer sized to final frame |
| `batch.py` | recipe/project over a folder, hash cache, `--watch`, `--jobs N` |
| `multicam.py` | audio-align cameras, switch list or `--switch energy`, `--min-shot`, `--edl` |
| `verify.py` | toolchain on real device files, PASS/FAIL per step |

Also: `mcp/server.py`, `scripts/_contract.py` (`contract --json`, `doctor`).

## Audio is a first-class input

WAV/FLAC/MP3/M4A/OGG/Opus/MKA use the same `probe`/`cut`/`join`/`silence`/`loudness`/`audio`/`sync`/`check --platform podcast`; extension picks codec (`.wav` PCM, `.flac`/`.mka` FLAC, `.mp3`, `.m4a` AAC; `.mkv` with picture; `.wma` copy). Audio extension on video extracts sound (`--audio-stream N`); picture tools refuse audio ("input has no video stream"). `cut.py --accurate` is sample-exact with `precision`/`duration_error_ms`. Dynamics/EQ/beds/envelopes are typed, range-checked flags. Podcast: `-I -16 --tp -1.5`. `scenes.py` on audio is `audio_only: true`, no `--sheet`/`--shots`.

## Built for agents

### What is SPEC?

Author [kajisho5](https://github.com/kajisho5)'s pattern: `input_schema` derives at run time from the script's `argparse` parser (`_capture_parser()` intercepts `parse_args()`); the rest of `ToolSpec` is hand-authored `TOOL_META`. `SKILL.md` is two-tier, MCP carries no schema, `tests/test_contract.py` fails CI on drift (catches, doesn't fix). A new flag updates schema + MCP with no second edit.

### Machine-readable contract

```bash
npx ffmpeg-skill contract --json            # or: python3 scripts/_contract.py --json
npx ffmpeg-skill contract --json --static   # without environment detection
npx ffmpeg-skill contract --json --tool cut # one tool's entry under `tools` (repeatable): ~60 KB, not ~950 KB
```

Per tool: `input_schema`, `output_schema`, `role`, `capabilities`, `supports_*`, `verification`, `mutates_input: false`, `stability` (`stable` 12/`beta` 29), `idempotency_hint`; plus `deprecated`/`removed`, `contract_version` 2.0, failure JSON (`error.reason`/`error.details`, `diagnostics`), no shell. `--tool` = one entry. [docs/contract.md](docs/contract.md)

### MCP

```json
{"mcpServers": {"ffmpeg-skill": {"command": "python3", "args": ["/Users/you/.claude/skills/ffmpeg-skill/mcp/server.py"],
  "env": {"FFMPEG_SKILL_ROOTS": "/Users/you/Videos"}}}}
```

`FFMPEG_SKILL_ROOTS` (recommended) confines paths (`path_outside_roots`). Stdio JSON-RPC, no tool table; core 12 listed (`render look caption export check fit cut audio loudness graphics silence probe`), all 41 FULL=1, aliases callable; `tools/call` structured→argv (raw `argv` non-canonical). `progressToken` ⇒ progress notifications; `-` values pass as `--flag=value`; `probe`/`check`/`cropdetect` read-only. Prompts `reel podcast multicam delivery_check hdr`; `FFMPEG_SKILL_MCP_TOOLS` for a small list. Sizes 12≈75.4 kB, 41≈193.8 kB.

### Capability detection

```bash
npx ffmpeg-skill doctor          # human-readable
npx ffmpeg-skill doctor --json   # available / missing / missing_optional / unknown / detection / errors / tools / gpu_encoders / ffmpeg_security / ffmpeg_tested
npx ffmpeg-skill doctor --usage  # counts from the local usage record, when FFMPEG_SKILL_USAGE_LOG turned it on
```

`available`/`missing`/`unknown` per capability, exit 0/1/2; fonts (`fonts.scripts`); per-tool `tools` `usable`/`fix` apart from `ok` (e.g. `caption` without libass); `gpu_encoders` build-only. GPU opt-in `--hw`/`FFMPEG_SKILL_HW=1`: VideoToolbox/NVENC-SDR, AV1 SVT; no-x264/x265 builds auto-VT (`hw.source: "auto"`); refusal falls back (`hw.fallback`). VT 2–7× faster, larger files — hence opt-in. `ffmpeg_security`: dated CVE table (2026-10-22), warning only, nothing fetched. Usage record off by default (`FFMPEG_SKILL_USAGE_LOG=1`, names/codes only, local). [PRIVACY.md](PRIVACY.md)

## Gotchas and best practices

Full list in detail file; agent version in [SKILL.md](SKILL.md).

- **VFR:** probe flags it; re-encoders conform fps; `cut.py` goes frame-accurate (`--vfr-guard`).
- **Copy cuts snap to keyframes** (≤1 GOP); re-encode past 0.5 s (`--tolerance`, `-1` lossless). `.mp4`/`.mov` copy keeps edit list. `--smart` re-encodes only partial GOPs (H.264).
- **HDR stays HDR;** `--to-sdr` deliberately; presets SDR + warn. **Loudness** −14/−1, podcast `-I -16 --tp -1.5`, broadcast `-I -23`; ≤−40 LUFS is room tone.
- **Alpha only when asked** (`--keep-alpha`/`--drop-alpha`). **Legal levels measured** (`--levels`/`--legalize`).
- **Reframe before text;** 16:9→9:16 loses 70% width — `--crop-x`/`-y` or blur-pad, look first.
- **Captions:** phrase wrap, text unrewritten, `--fit-size` (explicit size wins), emoji assets for colour, script font or fail.
- **Beats/fillers need measurement** — refuse rather than invent. **Batch** `--jobs` ≤ min(N,cores,8); render cache version-keyed.
- **Silence empty:** −35 dBFS default, hint/`--list`. **Sync** <0.3 confidence suspect; >10 min `--fix-drift`.
- **Bad inputs/outputs named** in `diagnostics`; never silent overwrite. **Long masters:** raise `--timeout`. **Long chains:** one `render.py` project.

## FAQ

### Can I pass raw ffmpeg arguments, or a filter_complex?

No — scripts accept only their typed flags (parser = contract = MCP schema); MCP `argv` is the script's flags, never ffmpeg/shell. `doctor` reports needed filters (`ffmpeg -filters`/`-encoders`/`-bsfs`) first. `-vf` is not accepted.

### What if I need an option no tool exposes?

Use FFmpeg directly now; open an issue (option, footage, result) for a typed flag with tests in CLI+MCP.

### Why 41 tools? Isn't that overkill?

Each job promises and measures something different; unreadable values fail `not_measured`. Agents see core 12 (bold), call the other 29 by name, FULL=1 lists all 41.

<!-- why42:start -->
| Group | MCP default / all | Tools |
|---|---|---|
| Analysis and inspection | 2 / 3 | **probe**, **look**, scenes |
| Editing | 3 / 23 | **cut**, **fit**, **silence**, join, cropdetect, deinterlace, denoise, redact, sphere, straighten, insert, background, reverse, stabilize, sequence, waveform, freeze, pad, speedramp, loop, broll, metadata, grid |
| Audio | 2 / 3 | **audio**, **loudness**, sync |
| Picture | 2 / 4 | **caption**, **graphics**, overlay, color |
| Delivery | 2 / 4 | **export**, **check**, proxy, report |
| Orchestration | 1 / 4 | **render**, batch, multicam, verify |
| **Total** | **12 / 41** | |
<!-- why42:end -->

Without them agents hand-write raw ffmpeg where mistakes exit 0 (vidstab passes, HDR tags, xfade conforming, sync correlation). Recorded `commands` are paste-runnable, except a line that names a file the tool wrote for the run and removed when it exited. 100-prompt eval: no raw calls, no false successes.

### What does `verified` check, and what can it not tell me?

Measurable facts: probe + the tool's promise (loudness, length, streams, decode ends); `check.py` vs platform limits; unreadable ⇒ `not_measured` fail. Not look/sound quality — listed in `unverified` (`picture_content`, `subject_framing`, `legibility`, `grade_look`, `mix_balance`, `lip_sync`…). Look/listen; `silence.py` reports cut levels/`cut_warnings`. Delivery missing a stream or missing preset specs fails (file kept); loudness miss ⇒ unverified. `check.py --content` adds black/freeze/flash/dropout rows; templates run it by default.

### How do I finish a vertical crop for Reels?

1920×1080 centre-crops to 608×1080; preset scales to 1080×1920 (or `render.py --template reels` in one project).

```bash
python3 scripts/fit.py source.mp4 --aspect 9:16 --fit crop -o vertical.mp4
python3 scripts/export.py vertical.mp4 --preset reels -o reels.mp4
python3 scripts/check.py reels.mp4 --platform reels
```

Export `loudness`: `lufs` measured or `null`, `normalized`, `ok` true/false/`null`; presets correct misses by default since 4.0.0 (`--no-normalize` reports only). Silent track needs real audio first.

### Are silence removal and captions stable?

Most-used, CI-tested every PR/push on Linux/macOS/Windows, FFmpeg 6.1–9; 20 known-gap files: none missed, ≤1 ms left. `--margin` 0.2 s (0.3 trailing speakers), `--speech-aware`, fillers from timings only, `--timemap`, threshold warnings. Captions burn/mux, safe-area fit, script font, need libass `subtitles` (`doctor`); placement/legibility `unverified` — look. Local STT may download a model.

#### Vietnamese captions

`fonts.scripts.vi` for coverage; `caption.py --srt vi.srt --lang vi` burns reviewed UTF-8 (accents auto-recognised); recognition `--transcribe --lang vi --engine faster-whisper --model base`, multilingual, review transcript.

### Which engine provides word timestamps for karaoke?

The speech engine: auto may try Parakeet (English), then whisper.cpp → faster-whisper → OpenAI Whisper; a failure can stop auto, so `--engine`/`--model` to pin. Models may download; whisper.cpp needs a local file. `doctor` `speech_engines` checks startup (incl. PyAV) without loading models.

### How well does HDR to SDR work, and what should I watch for?

`color.py --to-sdr`: PQ/HLG/Dolby Vision 8.4 → BT.709 via `zscale`+`tonemap` (`hable` default); BT.2020 SDR gamut only. Needs `zscale` (Homebrew plain lacks it; `ffmpeg-full`). `--peak` 1000 nits default = PQ white point (HLG fixed 1000). Judgement call (`grade_look` unverified) — compare frames. Play-everywhere only? `--strip-dovi` copies HLG.

### How does ffmpeg-skill compare with Remotion?

This edits existing footage locally via contract; Remotion renders from React. Complementary, neither calls the other; Remotion/HyperFrames output is ordinary input. `remotion-ffmpeg-skill` joins them.

### Does it validate the filter graph before running?

No. `--dry-run` prints commands without starting ffmpeg (graph unparsed); ffprobe runs on existing inputs; existing output refused (`kind: input`) without `--overwrite`; output=input always refused; nothing written, `verified` false (`--plan FILE` writes plan JSON); missing path probe is a stub; plans aren't promises (`possible_reencode_reason`, e.g. `tolerance`); `render.py` pre-runs its dry run. Measuring tools still measure — `probe`, `check`, `sync`, `multicam`, `scenes`, `cropdetect`, `report`, `silence`, `loudness`, `stabilize`, `overlay`, `metadata`, `cut`, `render`, `batch` — artifact skipped; `silence --transcribe` runs ASR; cached stages `cache.would_hit`/`cached: true` don't run; `verify` ignores `--dry-run`, says `dry_run: false`. Plans fingerprint inputs (size + sha256 first/last 8 MiB); `render.py FILE` refuses changed inputs (`error.details`, `<plan>.audit.jsonl`) and re-runs planned argv. A listed filter/GPU encoder proves neither graph nor encode.

### Can it remove burned-in subtitles or logos?

Known still box: `redact.py --mode delogo` (1 px border blend, not inpainting); moving/shifting text out of scope; `blur`/`pixelate` obscure. Box is given, ≥1 px inside, 8-bit YUV only (HDR refused until `--to-sdr`).

### Does it auto-track faces or subjects for reframing?

No — fixed crop window (centre/`--crop-x`/`-y`). Use `--crop-path FILE` timed positions, or split/crop/`join.py`. `crop_check.review_points`, `cropdetect.py --motion-centre` report motion; visual review still required.

### Does it encode on the GPU?

Opt-in `--hw`/`FFMPEG_SKILL_HW=1` (export presets explicit): VideoToolbox Apple Silicon, NVENC SDR off macOS, AV1 SVT; QSV/VAAPI/AMF reported only. No-libx264/x265 VideoToolbox builds auto-use it (`hw.source: "auto"`). Refused GPU job falls back to CPU (`hw.fallback`).

## FFmpeg compatibility

FFmpeg 6.1+, Python 3.10+ stdlib. Older ffmpeg refused (`ffmpeg_unsupported`; git builds exempt); `doctor` marks unsupported, `ok: false`. CI: 6.1 Ubuntu 24.04, 7.1 Debian trixie, 8.x macOS, 9.x Windows gyan, 8.0.1 Ubuntu 26.04; Python 3.10/3.13. FFmpeg 8 changed `-filters` layout; rows matched by io-spec token since 0.9.1, unreadable ⇒ `unknown`. [Fixtures](tests/fixtures/README.md)

## Tested on real footage

Suite runs Linux/macOS/Windows every PR (POSIX-shim tests skip on Windows); device corpus Linux/macOS, not yet Windows/third-party install ([#143](https://github.com/kajisho5/ffmpeg-skill/issues/143)) — numbers are Linux/stated-macOS. Headlines: 92/92 corpus steps; sync 40/40 ≤10 ms; silence 0 missed; scenes F1 0.97; accurate cut sample-exact; evals 72/72 → 100-prompt run, 0 raw calls/false successes. Full dated table: detail file.

```bash
python3 tests/corpus.py --fetch --verify     # ~1.4 GB download, then verify (slow on 4K)
python3 tests/bench_sync.py --cases 100
python3 tests/bench_silence.py
python3 tests/bench_scenes.py
```

Benchmarks `tests/bench_*.py`, evals [evals/](evals/), comparison [docs/benchmark.md](docs/benchmark.md).

### Captions on a phone capture and a 29.97 control

`tests/caption_delivery.py` (#729) checks delivered cue timing; generated 30000/1001 control passes ([report](docs/caption-delivery/cfr-30000-1001-control.md)). No phone footage in repo — run your own (read-only, temp outputs, `--work` keeps; read report before sharing):

```bash
python3 tests/caption_delivery.py ~/Movies/IMG_0001.MOV --report-dir ~/caption-report
# or: FFMPEG_SKILL_PHONE_CAPTURE=~/Movies/IMG_0001.MOV python3 tests/caption_delivery.py --report-dir ~/caption-report
```

Real VFR phone capture not yet run.

### A one-hour recording

2.17.0, 2026-10-25, 60-min 1080p30, 4 vCPU, FFmpeg 6.1.1: probe 0.3 s, silence list 14 s, loudness measure 66 s, look 97 s, scenes 241 s, check content 308 s; 10-min copy cut ~3 s, join 624 s, export 514 s (162 `--fast`). Whole-hour re-encode exceeds default 1800 s `--timeout` (killed 1802 s, nothing written; ~50 min, ~16 `--fast`) — raise it. Table: detail file.

### Plan a long edit or batch

Proxy for review (`proxy.py --width 640`), analyse once and save, cut before effects, time a segment to set timeout, watch memory, raise `--jobs` 1→2 only with headroom (shared timeout).

## Install

Routes: npm `npx ffmpeg-skill`; Claude plugin `/plugin install ffmpeg-skill --marketplace kajisho5/ffmpeg-skill` (2.1.275+); Codex plugin; Gemini extension; MCP `npx -y ffmpeg-skill mcp`; MCP Registry `io.github.kajisho5/ffmpeg-skill`; [GitHub releases](https://github.com/kajisho5/ffmpeg-skill/releases). Directory listings pending (Claude Verified-org rule; Cursor/Gemini/Glama in review) — these routes are the whole list.

```bash
npx ffmpeg-skill              # Claude Code   → ~/.claude/skills/ffmpeg-skill
npx ffmpeg-skill --cursor     # Cursor        → ~/.cursor/skills/ffmpeg-skill
npx ffmpeg-skill --codex      # Codex         → ~/.agents/skills/ffmpeg-skill (Cursor reads this location too)
npx ffmpeg-skill --all        # all three
npx ffmpeg-skill setup        # every agent found on this machine, plus FFmpeg when missing, then doctor
npx ffmpeg-skill --project    # this project  → ./.claude/skills/ffmpeg-skill
npx ffmpeg-skill --dir ./my-skills
npx ffmpeg-skill --uninstall  # remove from the selected targets (--codex also clears the older ~/.codex/skills location)
```

Claude plugin (own marketplace, no Node):

```bash
/plugin install ffmpeg-skill --marketplace kajisho5/ffmpeg-skill      # in Claude Code 2.1.275 or later
claude plugin marketplace add kajisho5/ffmpeg-skill --sparse .claude-plugin   # 2.1.69 to 2.1.274: add the marketplace,
claude plugin install ffmpeg-skill@ffmpeg-skill                               # then install from it
```

Codex/Gemini (checked against Codex CLI 0.167, Gemini CLI 0.68):

```bash
codex plugin marketplace add kajisho5/ffmpeg-skill --sparse .claude-plugin   # Codex: add the marketplace,
codex plugin add ffmpeg-skill@ffmpeg-skill                                   # then the plugin
gemini extensions install https://github.com/kajisho5/ffmpeg-skill   # Gemini CLI (clones the whole repository, see below)
```

Agent-agnostic [`.agents/plugins/marketplace.json`](.agents/plugins/marketplace.json), no sparse checkout needed (Codex 0.171.0):

```bash
codex plugin marketplace add kajisho5/ffmpeg-skill
codex plugin add ffmpeg-skill@ffmpeg-skill
```

Generated `skills/ffmpeg-skill/SKILL.md`, namespace `ffmpeg-skill:ffmpeg-skill`; `plugin` branch is 2.7 MB not 28 MB; `--sparse .claude-plugin` shrinks checkout (2.2 MB instead of 66 MB in Codex 0.167). Gemini clones whole repo. No Node: copy `SKILL.md package.json LICENSE scripts/ templates/ mcp/ references/ docs/contract.md` only.

After installing:

```bash
npx ffmpeg-skill doctor           # every required FFmpeg component present?
npx ffmpeg-skill contract --json  # what the agent framework will see
```

FFmpeg: macOS `brew install ffmpeg-full` (plain lacks `subtitles`/`drawtext`/`zscale`), Debian `sudo apt install ffmpeg`, Windows `winget install Gyan.FFmpeg`. `ffmpeg-full` is keg-only: lean PATH ffmpeg ⇒ auto-use same-prefix build; else `export PATH="$(brew --prefix ffmpeg-full)/bin:$PATH"` or force-link (recheck after upgrades).

### Updating

Frequent releases; update as installed.

```bash
grep '"version"' ~/.claude/skills/ffmpeg-skill/package.json   # the version installed (Cursor: ~/.cursor/skills, Codex: ~/.agents/skills)
npm view ffmpeg-skill version                                  # the latest release
npx ffmpeg-skill@latest setup                                   # install or refresh for each detected agent home; if FFmpeg is missing, may run the system package manager
npx ffmpeg-skill@latest setup --preview                         # list skill destinations and the FFmpeg action; do not install or run doctor
npx ffmpeg-skill@latest setup --no-ffmpeg                       # install the skill without a package manager; still runs doctor (nonzero if FFmpeg is missing)
npx ffmpeg-skill@latest --cursor                                # one home agent without setup (also --claude, --codex); skips doctor
npx ffmpeg-skill@latest --project                               # run from the same project directory
npx ffmpeg-skill@latest --dir ./my-skills                        # use the same parent directory as before
```

Managed machines: `setup --preview` first (no writes/doctor; offline `node …/bin/install.js setup --preview`). Plugins: Claude marketplace update + `claude plugin update ffmpeg-skill@ffmpeg-skill` (+`--scope` as installed), restart; Codex `codex plugin marketplace upgrade ffmpeg-skill` (stale cache: re-`add`); Gemini `gemini extensions update ffmpeg-skill`; uninstalls mirror. Hand copy: recopy. Pin e.g. `npx ffmpeg-skill@4.1.3`; [CHANGELOG.md](CHANGELOG.md).

### Troubleshooting an installed copy

Check in the agent's environment, from the installed `scripts/` directory:

```bash
python3 scripts/_contract.py doctor --json  # from the directory that holds scripts/
npx ffmpeg-skill doctor --json              # checks the invoked npm package, not a plugin copy
```

Terminal-vs-agent: compare `ffmpeg_path`/`ffprobe_path` (pre-3.13.0 copies don't report — update), same build both, restart host after PATH change, Python 3.10+ (`python`/`py -3` Windows). Tool won't run: `tools.<name>` `usable`/`fix`. Old version: installed `version` field is truth, not npm's.

## Requirements

FFmpeg 6.1+ with (some tool) `libx264 aac drawtext subtitles loudnorm xfade acrossfade amix overlay scdet silencedetect cropdetect tile tpad boxblur hqdn3d yadif reverse rotate showwaves v360 xstack vidstab*`; conditional `libx265 prores_ks zscale libmp3lame libopus libvorbis ass`. apt/gyan carry all; Homebrew may lack libass/freetype/zimg. Python 3.10+ stdlib (3.10 deprecated 4.38.0, 5.0 needs 3.11+); Node 16+ installer only. Doctor introspection times out 10 s; media `--timeout` default 1800 s (`FFMPEG_SKILL_TIMEOUT`, 0=none, exit 124); `-nostdin` always.

## Stability

12 `stable` tools keep name/args/JSON/exit codes through 4.x until 5.0; 29 `beta` may change after one minor's `deprecated` notice. [Guarantee](docs/contract.md#stability-guarantee-4x), snapshot-tested; batched releases; pin a tag, not `main`. Breaks: 2.0 (`--crf`→`--quality`, overwrite refusal…), 3.0 (FFmpeg 5/Python 3.9 out, cut defaults, contract 2.0), 4.0 (stable/beta, export failure exit, fit method, template content checks) — [what 4.0 changed](docs/contract.md#what-40-changed).

## Development

```bash
npm test                      # tests/run_parallel.py (test_all.py's end-to-end modules, sharded across the cores) + tests/test_contract.py
python3 tests/test_picture.py # one tool group on its own (analysis, editing, cut_copy, audio, picture, delivery, orchestration, accel, asr)
npm run release-check         # pack, install, contract from the installed copy, MCP == contract, doctor, tests, contract evals
npm run demo                  # python3 demos/build.py: the clips in demos/footage -> every before/after demo + docs/demos/*.gif
npm run demo:pipeline         # examples/make_demo.sh: the older single end-to-end run, one clip through 13 of the 41 scripts
python3 evals/run.py --list   # agent eval prompts (see evals/); regex-only grading, runnable from any agent harness -- see evals/README.md "Running this from Cursor, Codex, or another harness"
node bin/install.js --dir /tmp/skills   # try the installer without touching ~/.claude
```

CI every PR/`main`: Ubuntu 6.1/8.0.1, macOS 8.x, Windows 9.x, Debian 7.1 container; listings uploaded. POSIX-shim tests skip on Windows (shown `skipped`). [CI pitfalls](references/ci-platform-pitfalls.md). Releasing automated incl. version: `changelog.d/` fragments, closed issues named in CHANGELOG, autolabels, major never auto, tag+Release+npm (trusted publishing), site rebuild; racing merge releases both in newer run; pin versions, don't track `main`. Tagged-but-not-on-npm: dispatch `release.yml` on the tag (detail file). [CONTRIBUTING.md](CONTRIBUTING.md)

## Docs

[Use cases](docs/use-cases/README.md) · [日本語](README.ja.md) · [CONTRIBUTING](CONTRIBUTING.md) · [roadmap](docs/roadmap.md) · [design decisions](docs/design-decisions.md) (read before filing bugs) · [CODE_OF_CONDUCT](CODE_OF_CONDUCT.md) · [SECURITY](SECURITY.md) · [SKILL.md](SKILL.md) · [scripts reference](references/scripts.md) · [devices](references/devices.md) · [CI pitfalls](references/ci-platform-pitfalls.md) · [process pitfalls](references/process-pitfalls.md) · [contract](docs/contract.md) · [examples](examples/README.md) · [fixtures](tests/fixtures/README.md) · [CHANGELOG](CHANGELOG.md)

## Support

[GitHub Sponsors](https://github.com/sponsors/kajisho5) helps maintenance; issues/PRs welcome.

## License

[MIT](LICENSE). FFmpeg runs as a separate executable under its own license (LGPL/GPL components; `--enable-nonfree` non-redistributable); `doctor` shows it. [ffmpeg.org/legal](https://ffmpeg.org/legal.html)

## Detail Files

Full original text, split by subject; open with `muse.read` when needed.

- [README.detail-intro.md](README.detail-intro.md) — header/demos/review/ecosystem/why/paper/quick-start/delivery/principles in full; examples and rationale.
- [README.detail-tools.md](README.detail-tools.md) — full Tools table and audio input; every flag/exception.
- [README.detail-agents.md](README.detail-agents.md) — SPEC/contract/MCP/doctor/GPU/gotchas in full; fields and measurements.
- [README.detail-faq.md](README.detail-faq.md) — FAQ answers in full; exact wording and exceptions.
- [README.detail-tested.md](README.detail-tested.md) — compatibility, tested-on-real-footage tables, long-edit planning; eval history and numbers.
- [README.detail-install.md](README.detail-install.md) — install/update/troubleshoot/requirements/stability/development/docs/license in full; release mechanics.
