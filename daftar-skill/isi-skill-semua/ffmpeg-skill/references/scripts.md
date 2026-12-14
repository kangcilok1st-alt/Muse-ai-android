# Script reference

Every script prints the same information with `--help`; this file is the shared
contract, the verdict numbers, and an index. Per-tool flags and behaviour live in
the detail files listed at the end — open the one for the tool in hand.
`contract --json` is the authority on tool names, flags, dry-run semantics and
error kinds (`docs/contract.md`).

## Shared flags (every tool)

All scripts accept `--dry-run`, `--json`, `--json-brief` (the JSON result trimmed
to `status`, `output`, `dry_run`, `verified`, a compact `summary` of the output
probe (`duration_s`, `width`, `height`, `fps`, `vcodec`, `acodec`, `channels`,
and `lufs` when measured), the tool's own keys, and the count of commands
instead of the command lines; it implies `--json`, leaves `--json`'s own output
untouched, and failures print the usual full failure document), `--fast`, `--progress`,
`--timeout SECONDS`, `--overwrite`, `--plan FILE` (the dry run written as a plan
document that `render.py FILE` executes later; `render.py` and `verify.py`
refuse it), and `-o OUT` (except `probe`, `check`, `cropdetect`, `scenes`,
`batch` and `verify`, which take none). Every re-encoding tool and `export.py`
also take `--hw`/`--no-hw`: h264/hevc/prores on Apple VideoToolbox (Apple
Silicon only, CRF mapped to `-q:v`); off macOS, SDR h264/hevc on NVIDIA NVENC
when `ffmpeg -encoders` lists `h264_nvenc`/`hevc_nvenc` (CRF+1 as `-cq`); AV1
stays on the CPU. A job VideoToolbox or NVENC itself refuses (the encoder cannot
open — an NVENC driver too old, no NVIDIA GPU — or its compression session fails) is re-encoded on the CPU and reported in
`hw.fallback`/`hw.notes`; any other failure is not retried. A GPU encode adds a
`notes` line that its quality is not CRF-equivalent. `FFMPEG_SKILL_HW=1` makes
it the default for every tool except `export.py`, whose delivery presets need
`--hw` itself; `render.py`/`batch.py --hw`/`--no-hw` apply to every stage,
export included; results name the `encoder` that ran. Every editing tool that
re-encodes (not `export.py`, whose preset decides the codec and which has
neither `--codec` nor `--quality`) also takes
`--codec h264|hevc|av1|prores` (default x264 for SDR, x265 Main10 for HDR) and
`--quality N` (CRF scale, default 18, 30 for `proxy.py`; up to 63 for av1;
ignored by prores). `--crf` was removed from these tools in 2.0; `export.py`
keeps its own `--crf`, which is not an alias. A `render.py` project cannot
choose a codec either. `--codec hevc` on SDR writes 8-bit BT.709 HEVC (`hvc1`),
`av1` uses SVT-AV1 (libaom fallback), `prores` is 422 HQ and needs an explicit
`-o NAME.mov` (or `.mkv`), and `h264` refuses an HDR source (`kind: input`, run
`color.py --to-sdr` first). `--codec av1`/`prores` with no encoder for it
refuses `kind: missing_tool`, `error.reason: encoder_missing`; when the encoder
list could not be read at all, `kind: ffmpeg`, `encoder_list_unreadable`.

Every tool refuses (`kind: input`, `error.reason: output_exists`, before
anything runs) to replace an existing output unless `--overwrite` is given.
Refusals carry `error.reason` and `error.details` (`contract --json` →
`json_output.error_reasons`), and what a run decided on its own — a stale
output lock taken over, no lock possible, a plan input nobody fingerprinted, an
odd-sized frame scaled to even, subtitle streams dropped on a retry (with the
first attempt's error), a font substituted, a measurement skipped under
`--dry-run`, an encoder list that could not be read, an invalid
`FFMPEG_SKILL_TIMEOUT`, and every `warning:` line — is in
`diagnostics: {warnings, fallbacks, skipped}` as well as on stderr (codes:
`contract --json` → `json_output.diagnostic_codes`). Tools that draw text
(`overlay.py --text`, `graphics.py`, `caption.py`, `grid.py --label auto`)
report `font_used: {asked, file, family, how, substituted}`.

`--dry-run` only guarantees nothing is written for writing tools: `probe`
(read-only) still runs ffprobe, and with `--analyze` ffmpeg to sample picture
levels; `check`, `sync`, `multicam`, `scenes`, `cropdetect`, `report`,
`silence`, `loudness` and `stabilize` still run their ffmpeg/ffprobe
measurements (a dry-run plan rests on real numbers; they just don't write the
final artifact); `overlay` measures a multi-line `--text`'s lines on FFmpeg
8.0, 8.0.1 and 8.1.0 (one drawtext on a generated frame); `metadata` with `--auto-chapters` and `cut` with
`--snap beats` decode the input for their measurement; `render` and `batch`
run each stage or step as its own dry run (so a measuring stage measures an
input that exists); and `verify` accepts the flag but
ignores it entirely (its document says `dry_run: false` and a note says so).
Exact per-tool semantics: `contract --json`'s `dry_run` field (or
`docs/contract.md`).

A subtitle/data track that a retiming or concatenating tool cannot carry is
dropped and reported (`dropped_non_av_streams: true`); tools that keep the
timeline keep it where the container allows. A still picture is refused by
tools that need a length (`cut.py`, `fit.py --duration`, `join.py`,
`export.py` presets): `insert.py` makes a clip of it.

## File names and unusable inputs (every tool)

A still whose name holds a `%` (`a%20b.png`, `logo%d.png`) is read as that one
file, never as a numbered sequence. A relative path with a colon given to
`--srt`, `--ass`, `--lut`, `--font-file` or `--fonts-dir` works as written
(`./a:b.srt`, `a:b.srt`). An
input whose name starts with `-` is read as a file: pass it after `--` or as
`./-name.mp4`; an output starting with `-` is refused
(`output_looks_like_option`; pass `./NAME`). For the primary media input,
before ffprobe runs: `kind: input` with a hint, `input_is_directory`,
`input_empty` (0 bytes) or `input_permission_denied` (the file or a directory
on the way to it is not readable); a path that is not there
is "input not found"; `input_not_media` comes after, when ffprobe cannot read
it. A side file (`--lut`, `--srt`, a font) is checked by its own flag, and a
tool's own preflight (`render.py`'s project and template inputs,
`join.py --list`) runs before this one; either may word the same problem
differently, without these reasons. For the output, before ffmpeg runs:
`output_extension_missing` and `output_extension_unknown` (an extension the
installed FFmpeg has no muxer for, such as `out.xyz`; a command that names its format with `-f` is
exempt).

## Time grammar (time-taking flags except audio bed starts)

One parser, `time_arg()`, behind every `--start`, `--end`, `--at`, `--from`,
`--duration`, `--segments`, cue file and project field: seconds (`12.5`),
`mm:ss(.fff)` (`1:30`), `hh:mm:ss(.fff)` (`00:01:30.250`; a comma also works,
as in SRT). A four-part `hh:mm:ss:ff` is SMPTE non-drop-frame timecode at the
source's frame rate; append `@fps` (`00:01:02:15@29.97`) to name the rate
yourself, which is the only way for a tool with no input file (`caption.py
--text` without a video, and `--fps` there). Nothing else about times differs
between tools. A four-part
value with no fps anywhere is `kind: input` naming the flag, as is a field
that is not a plain number (`1:-30`, `0:1e1`) or minutes or seconds of 60 or
more (`1:90`; the first field is not bounded, so `90:00` is 90 minutes; an
`.srt` file's own times are read as FFmpeg reads them).
`audio.py --music-start` and `--effects-start` instead take numeric seconds
only.

## Verdict thresholds (what passes)

The numbers behind `verified`, `check.py`'s PASS/WARN/FAIL rows and the cuts
the tools make. A result also carries the tolerance it used in each
`verification[]` step (`tolerance`). Every row names the constant or flag it
comes from, and a test holds the table to it
(`test_the_thresholds_table_matches_the_code`).

<!-- thresholds:start -->
| what | value | source | used by |
|---|---|---|---|
| true peak may exceed the dBTP ceiling by | 0.1 dB | `_platforms.TP_TOLERANCE_DB` | `loudness.py`, `check.py`, `export.py` |
| a normalised file is on its `-I` target within | 1.0 LU | `loudness.LUFS_TOLERANCE` | `loudness.py` |
| a levels pass keeps the sound's length to (or one AAC frame, 1024 samples, if longer) | 0.03 s | `loudness.AUDIO_LENGTH_TOLERANCE` | `loudness.py` |
| a joined picture is as long as the clips less the transitions, to (frames) | 1.5 | `join.DURATION_TOLERANCE_FRAMES` | `join.py` |
| ... and at least | 0.05 s | `join.DURATION_TOLERANCE_MIN` | `join.py` |
| the picture and the sound end together, beyond the gap the inputs had, to | 0.25 s | `_common.emit.STREAM_LENGTH_TOLERANCE` | `cut.py`, `join.py`, `export.py` (`stream_lengths`) |
| every kept stream decodes at least one frame in its first and its last | 1.0 s | `_common.emit.DECODE_WINDOW_SECONDS` | `cut.py`, `join.py`, `export.py` (`decode`) |
| a lossless cut may land this far from the asked time before it re-encodes | 0.5 s | `cut.py --tolerance` | `cut.py` |
| silence is sound at or below | -35 dBFS | `silence.py --threshold` | `silence.py` |
| ... lasting at least | 0.6 s | `silence.py --min-silence` | `silence.py` |
| a removed silence is digital silence when 99% of it sits at or below | -90 dBFS | `silence.DIGITAL_SILENCE_DB` | `silence.py` (`silence_kinds`) |
| a cut is flagged when the level around it is within this much of `--threshold` | 10 dB | `silence.CUT_SOUND_MARGIN_DB` | `silence.py` (`cut_warnings`) |
| a track is silent when its peak is at or below | -50 dBFS | `_common.probe.SILENT_PEAK_DBFS` | `check.py`; the `--silence-threshold` default of `join.py`, `audio.py`, `waveform.py` |
| a filler word longer than this is a held vowel, kept | 1.2 s | `_common.decision.FILLER_MAX_WORD` | `silence.py --filler` |
| a pause this long between two tokens of an unspaced script is a word boundary | 0.1 s | `_common.decision.FILLER_BOUNDARY_GAP` | `silence.py --filler` |
| `--content` black: WARN above this share of the duration | 0.10 | `check.BLACK_WARN` | `check.py --content` |
| `--content` black: FAIL at this share | 0.95 | `check.BLACK_FAIL` | `check.py --content` |
| `--content` black: a pixel is black below this share of the luma range | 0.10 | `_common.probe.CONTENT_BLACK_PIX_TH` | `check.py --content` |
| `--content` black: a black run shorter than this is not counted | 0.1 s | `_common.probe.CONTENT_MIN_SPAN` | `check.py --content` |
| `--content` frozen: WARN when the longest span is above this, or above 30% | 3.0 s | `check.FROZEN_WARN_S` | `check.py --content` |
| `--content` frozen: FAIL when one span covers this share | 0.95 | `check.FROZEN_FAIL` | `check.py --content` |
| `--content` frozen: a picture unchanged for at least this long is frozen | 0.5 s | `_common.probe.CONTENT_FREEZE_MIN` | `check.py --content` |
| `--content` frozen: frames this close count as unchanged (freezedetect noise) | -60 dB | `_common.probe.CONTENT_FREEZE_NOISE` | `check.py --content` |
| `--content` silence: WARN above this share below the silent level | 0.50 | `check.SILENCE_WARN` | `check.py --content` |
| `--content` silence: FAIL at this share | 0.95 | `check.SILENCE_FAIL` | `check.py --content` |
| `--content` silence: a silent run shorter than this is not counted | 0.5 s | `_common.probe.CONTENT_SILENCE_MIN` | `check.py --content` |
| `--content` dropout: a gap of sound at or below | -80 dBFS | `_common.probe.CONTENT_DROPOUT_DB` | `check.py --content` |
| ... between (s) and 1 s long, with sound on both sides | 0.02 s | `_common.probe.CONTENT_DROPOUT_MIN` | `check.py --content` |
| `--levels`: FAIL when one frame has more than this share of its luma (or of its chroma) samples out of the legal range | 1.0 % | `check.py --levels-tolerance` | `check.py --levels` |
| `--legalize`: the written file may keep this share of one frame's luma (or chroma) samples out of range (step `legal_levels`) | 1.0 % | `color.LEGALIZE_TOLERANCE_PCT` | `color.py --legalize` |
| a beat grid below this confidence is not snapped to | 0.5 | `_common.decision.BEAT_MIN_CONFIDENCE` | `cut.py --snap beats`, `scenes.py --beats` |
<!-- thresholds:end -->

Delivery targets per platform (`scripts/_platforms.py`). A file passes loudness within the
platform's tolerance of its target, and true peak at or below its ceiling plus 0.1 dB. The
maximum length (and the file size `check.py` reads from the same table) is an upload limit: the
table's as of `_platforms.UPLOAD_LIMITS_AS_OF`, guidance rather than a requirement, because
platforms change it and whoever uploads checks the current one. `check.py` WARNs over it;
`export.py` trims to it unless `--allow-long` and holds the written length to it with no tolerance.

<!-- platforms:start -->
| platform | loudness | tolerance | true peak | max duration |
|---|---|---|---|---|
| `tiktok` | -14 LUFS | ±2 LU | -1 dBTP | 600 s |
| `reels` | -14 LUFS | ±2 LU | -1 dBTP | 90 s |
| `shorts` | -14 LUFS | ±2 LU | -1 dBTP | 180 s |
| `youtube` | -14 LUFS | ±2 LU | -1 dBTP | 43200 s |
| `youtube-hdr` | -14 LUFS | ±2 LU | -1 dBTP | 43200 s |
| `youtube-av1` | -14 LUFS | ±2 LU | -1 dBTP | 43200 s |
| `x` | -14 LUFS | ±3 LU | -1 dBTP | 140 s |
| `linkedin` | -14 LUFS | ±3 LU | -1 dBTP | 600 s |
| `facebook` | -14 LUFS | ±3 LU | -1 dBTP | 14400 s |
| `podcast` | -16 LUFS | ±1 LU | -1 dBTP | — |
| `broadcast` | -23 LUFS | ±1 LU | -1 dBTP | — |
| `custom` | — | ±2 LU | -1 dBTP | — |
<!-- platforms:end -->


## render.py notes that decide a delivery

`"export": {"preset": "reels", "normalize": true}` forwards
`export.py --normalize` so the rendered file meets the platform's loudness
without a separate pass. Since
1.9.0 it is on by default when the preset is a platform's (`youtube`, `youtube4k`,
`youtube-hdr`, `youtube-av1`, `reels`, `tiktok`, `shorts`, `x`, `linkedin`, `facebook`:
`export.PLATFORM_OF`) and the project has no `loudness` stage; `"normalize": false` opts out.
A template pack writes each destination as `<input>_<template>.<ext>` and the
table as `<input>_pack.md` in the **directory of** `-o`: `-o packs/talk.mp4`
writes into `packs/`, and `-o packs` into the folder that holds `packs` (the
file name in `-o` is not used). In timeline export, A1 gets the matching Cross
Fade (+3dB) under a video dissolve when both clips have sound; in XMEML, when only one has,
the sound is cut, not faded, and `timeline.notes` says so. Full stage, cache,
plan, template and timeline rules: detail-04.

### caption.py --transcribe — optional local speech-to-text

If `parakeet-mlx`, `parakeet-cli` (parakeet.cpp, with a `.gguf`),
`whisper-cli` (whisper.cpp), `faster-whisper` or `whisper` is installed,
`caption.py input.mp4 --transcribe [--language ja] [--model base]
[--engine auto]` writes the SRT from the audio and burns it.
`--engine auto` runs Parakeet for English speech and Whisper for any other
language; when neither can name the language and no Whisper engine can run, an
English-only Parakeet model is not run and the call is refused
(`reason: english_only`) — pass `--language`, `en` included. Nothing is
required: without an engine it prints install hints and the user can supply
`--text` cues instead. The skill's own code downloads nothing, and every
engine transcribes on this machine — the audio is never uploaded. An engine
may fetch its *model weights* the first time it runs: parakeet-mlx downloads
`mlx-community/parakeet-tdt-0.6b-v2` (or the `--model` / `PARAKEET_MODEL`
repo) from Hugging Face into its cache; faster-whisper (also from
Hugging Face) and openai-whisper (from OpenAI) fetch theirs on first use too;
faster-whisper runs inside the skill's own process, so its download is made
from that process. `HF_HUB_OFFLINE=1` keeps the Hugging Face ones on the
cached copy afterwards. parakeet.cpp and whisper.cpp only read a model file
you downloaded. Always tell the user which engine was used, and treat the
transcript as a draft to review. Engine routing, model choice and Vietnamese
font notes: detail-05.

### silence.py filler lists

`silence.py --filler` removes filler words only with measured word timings
(`--words` or `--transcribe`); there is no heuristic fallback. The lists hold
hesitation sounds only — discourse markers such as `like`, `tipo` and `cioè`
are content words, reachable with `--filler-extra`. Matching is case-folded,
punctuation-stripped and whole-token only. Full rules: detail-03.

Built-in lists, one per language:

| lang | words |
|---|---|
| en | um, uh, erm, hmm, mm, mhm, er, ah |
| ja | えー, えーと, えっと, あの, あのー, その, そのー, まあ, なんか |
| ko | 어, 어어, 에, 음, 음음, 으음, 흠 |
| zh | 呃, 呃呃, 嗯, 嗯嗯, 唔 |
| es | eh, este, esto, mmm |
| de | äh, ähm, hm |
| fr | euh, hein |
| pt | é, hum |
| it | ehm |
| nl | eh, ehm, uh, uhm, hm |
| pl | yy, yyy, ee, eee, em, emm, hmm |
| ru | э, ээ, эм, эмм, мм, хм |
| tr | ıı, ııı, ee, eee, hmm |

## Detail Files

- `scripts.detail-01-probe-cut.md` — `probe.py`, `cut.py`. Open for cut
  precision, smart cut, word/beat cuts.
- `scripts.detail-02-picture-tools.md` — `fit.py`, `crop.py`, `cropdetect.py`,
  `deinterlace.py`, `denoise.py`, `redact.py`, `sphere.py`, `straighten.py`,
  `insert.py`, `background.py`, `reverse.py`, `stabilize.py`, `sequence.py`,
  `waveform.py` (incl. audiogram), `freeze.py`, `pad.py`, `speedramp.py`,
  `loop.py`, `broll.py`, `metadata.py`, `grid.py`. Open for reframing and
  picture-only tools.
- `scripts.detail-03-silence-join.md` — `silence.py`, `join.py`. Open for
  dead-air/filler cutting and concatenation rules.
- `scripts.detail-04-render-templates.md` — `render.py` and delivery
  templates. Open for project stages, cache, plans, timeline export, packs.
- `scripts.detail-05-scenes-check-batch-transcribe-mcp.md` — `scenes.py`,
  `check.py`, `batch.py`, transcription routing, MCP server. Open for
  analysis, compliance and folder recipes.
- `scripts.detail-06-graphics-brand-report-multicam-verify-look.md` —
  `graphics.py`, `brand.json`, `report.py`, `multicam.py`, `verify.py`,
  `look.py`. Open for drawn graphics and visual review.
- `scripts.detail-07-caption.md` — `caption.py` subtitles. Open for wrap,
  fit-size, karaoke, emoji, multi-track and font rules.
- `scripts.detail-08-overlay-sync-color.md` — `overlay.py`, `sync.py`,
  `color.py`. Open for layers, alignment/drift and colour/HDR work.
- `scripts.detail-09-audio.md` — `audio.py`. Open for voice, beds, ducking,
  pan, EQ, envelope, limiter and multi-track sound.
- `scripts.detail-10-loudness-export-proxy.md` — `loudness.py`, `export.py`,
  `proxy.py`. Open for normalisation and delivery presets.

Open a detail file with `muse.read` when its tools are in hand.
