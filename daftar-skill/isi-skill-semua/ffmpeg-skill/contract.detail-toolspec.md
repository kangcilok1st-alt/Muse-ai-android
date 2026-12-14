# ffmpeg-skill contract detail: Skill object, ToolSpec, aliases, roles and verification policy

Detail for `docs/contract.md`. Open this file when the main contract points here; the machine-readable authority is `ffmpeg-skill contract --json`.

## Skill

```json
{
  "contract_version": "2.0",
  "deprecated": [{"what": "running on Python 3.10 (the requirements.python floor)", "since": "4.38.0", "replacement": "Python 3.11 or later; until 5.0 a 3.10 interpreter works, and doctor and the npx installer print one warning line (#838)", "removed_in": "5.0.0", "where": "behaviour"}],
  "removed": [{"what": "...", "since": "1.10.0", "replacement": "...", "removed_in": "2.0.0", "where": "cli | json | mcp | behaviour"},
              {"what": "running on FFmpeg 5.x (the requirements.ffmpeg floor)", "since": "2.14.0", "replacement": "FFmpeg 6.1 or later; ...", "removed_in": "3.0.0", "where": "behaviour"}],
  "skill": {"id": "ffmpeg-skill", "version": "4.40.16", "execution_mode": "local", "kind": "execution",
            "entrypoints": {"cli": "...", "mcp": "...", "contract": "...", "doctor": "..."},
            "not_provided": ["AI reasoning", "decisions", "production plans", "project IR", "approvals", "network access", "transcription engine"]},
  "requirements": {"python": ">=3.10 (standard library only)", "ffmpeg": ">=6.1", "ffprobe": ">=6.1", "node": ">=16 (npx installer only)"},
  "execution": {"shell": false, "arbitrary_executables": false, "network": false,
                "model_downloads": {"when": "...", "in_process": {"faster-whisper": "..."},
                                    "child_process": {"parakeet-mlx": "...", "openai-whisper": "..."},
                                    "none": ["whisper.cpp", "parakeet.cpp"], "offline": "..."},
                "input_mutation": false}
}
```

ffmpeg-skill is an execution skill. It measures, transforms and verifies media with
local FFmpeg. It does not reason, plan, decide, or hold a project model; those belong
to the agent that calls it.

## ToolSpec

One entry per tool under `tools`, sorted by id. Tool ids are stable:
`ffmpeg-skill/<script name>` (`ffmpeg-skill/cut`, `ffmpeg-skill/loudness`, …).

| Field | Meaning |
|---|---|
| `id`, `name`, `version`, `executable` | `ffmpeg-skill/cut`, `cut`, skill version, `scripts/cut.py` |
| `examples[]` | `{prompts[], command}` (1.21.0): SKILL.md's own "User says" / "Do" table rows for this tool (for a tool that table does not name, `references/requests.md`'s, #687), machine-readable — `prompts` is the row's phrasing(s), `command` the row's `Do` text with the markdown backticks stripped. Every tool has at least one; parsed from SKILL.md at read time, so it never drifts from the table a person reads |
| `role` | `analysis`, `analysis_and_execution`, `execution` or `verification` (see below) |
| `capabilities.required` | ffmpeg components the tool always needs |
| `capabilities.optional[]` | `{capability, when}`: needed only for that flag or input |
| `inputs`, `outputs` | asset kinds consumed and artifact kinds produced, in words |
| `input_schema` | generated from argparse: `properties` keyed by dest with `type`, `cli`, `enum`, `default`, `description`; `required`; `positional` (order); `mutually_exclusive` |
| `output_schema` | what `--json` prints on stdout |
| `supports_dry_run`, `dry_run` | whether `--dry-run` plans without running ffmpeg or writing files |
| `supports_json` | whether `--json` exists |
| `supports_json_brief` | whether `--json-brief` exists (1.11.0): the same success document with `probe` replaced by a compact `summary` (`duration_s`, `width`, `height`, `fps`, `vcodec`, `acodec`, `channels`, and `lufs` when the tool measured one), `commands` replaced by the number of commands run, and the per-step `verification` list dropped (its verdict stays in `verified`; since #682 a step that did not pass stays in it). Tool-specific keys are unchanged, `--json`'s own output is unchanged, and a failure prints the same failure document either way |
| `mutates_input` | always `false`: no tool overwrites its input |
| `stability` | `stable` (the 12 core tools) or `beta` (the other 29); since 4.0.0; see `contract.detail-stability-history.md` |
| `produces_artifact` | writes a file (media, PNG, HTML, EDL) |
| `verification` | `{required, tools}`: which tools to run on the output afterwards |
| `requires_visual_verification` | the picture changed; run `ffmpeg-skill/look` and inspect the PNG |
| `unverified_properties` | 2.18: the output properties this tool does not measure, the same list its results carry as `unverified` (empty when the tool names none) |
| `reencodes_video`, `reencodes_audio` | `"always"` / `"never"` / `"conditional"`, meaning *when that stream is present in the input* — not whether the tool touches the file at all. `"conditional"` tools (`cut`, `export`, `render`, `batch`, `verify`, `caption`, `color`, `join`) carry a `reencode_note` explaining what it depends on — for `caption`, `--mode burn` (default) always re-encodes both streams, `--mode mux` copies both untouched; for `color`, `--strip-dovi` and `--retag` are a stream copy of both (retag only re-encodes if the copy attempt fails or ffprobe still reads the old tags on the copy), while `--to-sdr` / `--lut` / `--correct` always re-encode both; for `join`, `--copy --transition none` copies both, every other join re-encodes both. Several visual tools (`fit`, `overlay`, `graphics`, `multicam`, `silence`) are `"always"` on audio too: this codebase never mixes `-c:v` re-encode with `-c:a copy` in one call, so a caller cannot assume the original audio codec survives just because only the picture changed |
| `audio_only` | accepts an audio-only input (WAV, MP3, M4A, FLAC, OGG, Opus, MKA) |
| `video_required` | refuses an input without a video stream ("input has no video stream") |
| | `scenes` has `audio_only: true` and `video_required: false` after 3.2.0: an audio-only file is one scene, measured by `--beats`, `--audio-peaks`, `--speech` and `--highlights` (result key `audio_only: true`); `--sheet` and `--shots` refuse it. `render` has `audio_only: true` and `video_required: false` since 2.17.4: `--template podcast` and `--template audiogram` take an audio file. `join` has them since 0.9.1: audio-only inputs are joined as audio (no `look` needed then); mixing audio and video inputs is refused |
| `deterministic_inputs`, `idempotency_hint` | see Repeatability in `contract.detail-dry-run-encoding.md` |
| `mcp` | the MCP tool name and its positional arguments |
| `alias_of` | only on an alias (4.19, #683): the tool that does its job, e.g. `fit` on `crop` |

### Aliases

A tool folded into another keeps its script, its CLI options, its MCP name and its schema, and is
marked `alias_of` (`_contract.ALIASES`). It is left out of what is advertised: the tool count,
SKILL.md's table, README's Tools section and `tools/list`, full or default. `tools/call` runs it by
name and the 1.x snapshot still pins its arguments. `crop` is the one alias: `crop.py --x X --y Y
--width W --height H` runs the code `fit.py --rect W:H:X:Y` runs and writes the same file. Both
take the box without `--x/--y` (or `X:Y`) as a centred one.

### Roles

Every tool is in exactly one row; `tests/test_contract.py`'s
`test_contract_md_role_and_verification_tables_match_the_contract` compares both tables below with
`contract --json`. A parenthesis after a name is a note, not part of it.

| Role | Tools |
|---|---|
| `analysis` (measures, writes no media) | cropdetect, probe, scenes (`--sheet` draws a contact sheet PNG, `--edl` writes a text list) |
| `analysis_and_execution` (measures by default or with a flag, can also write) | loudness (`--measure-only`), silence (`--list`), sync (offset JSON without `-o`) |
| `execution` (writes a new artifact) | audio, background, batch, broll, caption, color, crop, cut, deinterlace, denoise, export, fit, freeze, graphics, grid, insert, join, loop, metadata, multicam, overlay, pad, proxy, redact, render, reverse, sequence, speedramp, sphere, stabilize, straighten, waveform |
| `verification` (checks or shows an artifact) | check, look, report, verify |

`batch` writes one artifact per input only when a recipe step names `{out}` (or the recipe is a
render project): a recipe in which no step does (a QC pass of `check.py`/`probe.py`) writes none,
and each `results` row carries `written: false` beside its usual `output` path, which stays a
string (#415).
A step that names no `{out}` and no `-o` of its own but whose `--json` document reports an
`output` (its default output, written beside its input) is refused (`kind: input`,
`error.reason: step_writes_without_out`) and the batch stops at that item: later rows are
`skipped: "recipe_refused"`. Under `--dry-run` nothing is written; a real run has written that one
file, and `error.details.file` names it (#510).

### Verification policy

The workflow in `SKILL.md` is "probe first, verify last". The contract states it per tool:

| Tool | After it wrote an artifact, run |
|---|---|
| audio, batch, cut, metadata, silence, sync | probe |
| export, loudness | probe, check |
| background, broll, caption, color, crop, deinterlace, denoise, fit, freeze, graphics, grid, insert, join, loop, multicam, overlay, pad, proxy, redact, reverse, sequence, speedramp, sphere, stabilize, straighten, waveform | probe, look |
| render | probe, check, look |
| check, cropdetect, look, probe, report, scenes, verify | nothing (they measure or are the verification) |

`requires_visual_verification` is `true` exactly for the tools whose row above names `look`:
the tools that make or change a picture. `join` of audio-only inputs and `render`'s audio
templates write no picture, but the flag is per tool, not per run. Audio-only tools and
audio-only inputs never need `look`; the report line is `Look: not needed`. `check`
rows carry `kind: format` (fix it) or `kind: judgement` (decide with the user), and `basis`:
`requirement` (the row can FAIL) or `guidance`. The `duration` and `file size` rows are `basis: guidance`
when their limit is the platform table's upload limit (`scripts/_platforms.py`, dated
`UPLOAD_LIMITS_AS_OF`): over it, or not measurable against it, is WARN with a `reason` naming the
table's date, never FAIL, and does not make `check` exit non-zero. Platforms change upload limits
and whoever uploads checks the current one. A limit the caller states (`--max-duration`, `--max-mb`)
is the caller's requirement: `basis: requirement`, FAIL when over or not measured (with no `--platform`
named, `duration` is WARN as every judgement row is).
The `audio` row FAILs (WARN when no loudness target applies) when the track is present but silent (peak at or below -50 dBFS, from
the loudness pass or, when loudness is skipped, one volumedetect pass). `check --content`
(opt-in; render.py `"check": {"content": true}`) adds `black`, `frozen` and `silence` rows
from one decode pass, `dropouts` (2.17) from one audio-only pass, and `flashes` and `first frame` (2.23) from one
video-only pass and a one-frame decode, and `frame timing` (#574) from the packets' times, no decode; without it the row set is unchanged.
`--compare REF` adds `similarity` (SSIM/PSNR against a reference); with it, `--expect-changed
SPAN[@X,Y,W,H]|none` adds `change_scope`, which FAILs on a change outside the declared spans and when
the two files could not be compared, and WARNs when a declared span did not change. `--expect-audio-changed
SPAN|none` is the sound's side (#442): an `audio_change_scope` row from a windowed difference of the two
decoded tracks (0.1 s windows, same length only), graded the same way, with the `audio_change_scope` document.
`--expect-removed START-END` (#442 phase 3) declares what a cut took out of the reference, which is
then compared with those spans removed; both documents gain `removed`. `--change-grid 32|64|96`
(#442) sets the tiles across (60, 30 or 20 px at 1080p; down is 9/16 of it), each with its own surveyed floor,
and is refused where a tile would be under 30 px (64 needs 1920 px across, 96 needs 2880); `change_scope`'s `tile` names the grid used. `--expect-identity SIZE:MTIME_NS`
adds `identity`, against the `output_identity` every writing tool reports (2.24). `--levels
bt709|ebu-r103` adds `legal levels` (the share of luma and chroma samples outside the legal range,
counted in every frame; FAIL when one frame passes `--levels-tolerance`, 1 %) and the `levels`
document. Thresholds: `docs/design-decisions.md` ("check.py --content", "broadcast legal levels").
