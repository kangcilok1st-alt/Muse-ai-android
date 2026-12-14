# ffmpeg-skill execution contract

`ffmpeg-skill contract --json` (or `python3 scripts/_contract.py --json`) prints a
machine-readable description of this skill: its tools, what each needs, takes and
writes, how results are verified, and what an agent may assume about dry-run, input
preservation and repeatability. A planning agent consumes it instead of `SKILL.md`. The whole document is about 950 KB, almost all of it the `tools` entries:
41 tools and one alias (`crop`). `--tool NAME` (repeatable; `cut` or `cut.py`) keeps
only the named tools, in the order given, and every other key as it is (about 55 to
85 KB for one tool); an unknown name is refused (exit 2) with the list of tools, and
`doctor` does not take the flag.

It is derived from the code that runs: the tool list is every `scripts/` file not
starting with `_`, `input_schema` comes from each script's `argparse` parser at print
time, and parser-inexpressible facts (role, components, verification policy) live in
one `scripts/_contract.py` table checked by `tests/test_contract.py`.

Short form; full text is in the detail files at the end, opened with `muse.read`.

## Versions and stability (4.x)

`contract_version` (`2.0`) is this document's shape; it changes when a key is
renamed, removed or changes meaning, not when a tool or flag is added.
`skill.version` (`4.40.16`) is the npm version. Pin on `contract_version` and on an
npm version or git tag, not `main`. The prose tool count here, in README, `SKILL.md`
and `package.json` is not generated; `tests/test_contract.py` checks it against
`scripts/` on every CI run.

Each tool's `stability` says which half of the 4.x promise it is under. **`stable`**:
the 12 core ones (`render`, `look`, `caption`, `export`, `check`, `fit`, `cut`,
`audio`, `loudness`, `graphics`, `silence`, `probe`; the MCP default `tools/list`),
promised for the whole of 4.x. **`beta`**: the other 29 and the `crop` alias — the
same promise, except an argument or output key may be removed, renamed or made
required in a minor release after one minor release listed in `deprecated`. Tool and
script names are not removed in 4.x; beta becomes stable in a minor release with a
CHANGELOG line, stable does not become beta before 5.0.

The promise: tool ids and script names never removed or renamed; CLI arguments never
removed, renamed or made newly required (new optional ones may be added); `--json`
and `contract`/`doctor` keys never removed or retyped (new keys may be added); exit
codes unchanged (0 success, 1 failure including ffmpeg, 2 unknown/undecidable in
`doctor`, 124 timeout, 127 missing tool, 128+signal interrupted); `contract_version`
unchanged, so a ToolSpec shape change is a major; MCP names and `inputSchema`
properties are derived from the above; behaviour for the same input and arguments
changes only to fix a defect or track an FFmpeg change, with a CHANGELOG line. One
owner-decided exception (2026-11-27, #681): `join.py` without `--transition` joins
end to end (up to 4.17.0 the default was a 0.5 s `fade`; `--duration` without a
transition is refused, `kind: input`); `render.py` projects keep the 0.5 s fade. Not
covered: `--help`/description/stderr wording, `details`/`notes` free text,
`scripts/_*.py` internals, the evals harness, `.claude/` development skills.
`test_mcp_tool_surface_matches_the_frozen_1x_snapshot` pins argument names and
requiredness against `tests/fixtures/mcp_tools.json`.

Deprecation is three steps (deprecate in a minor, keep two more minors or 90 days,
remove in the next major); a defect fix is not one. Since 4.38.0 `deprecated` lists
**running on Python 3.10** (`removed_in: 5.0.0`, #838). Floors: Python 3.10+,
FFmpeg 6.1+ (a readable older ffmpeg is refused, `ffmpeg_unsupported`). Migration
tables: `contract.detail-stability-history.md`.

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

ffmpeg-skill is an execution skill: it measures, transforms and verifies media with
local FFmpeg. It does not reason, plan, decide or hold a project model.

## ToolSpec, roles and verification

One entry per tool under `tools`, sorted by id (`ffmpeg-skill/cut`, …), carrying
`id`/`name`/`version`/`executable`, `examples[]` parsed from SKILL.md's request table,
`role`, `capabilities.required`/`optional[]`, `inputs`/`outputs`, `input_schema`
(from argparse) and `output_schema`, `supports_dry_run`/`dry_run`, `supports_json`,
`supports_json_brief`, `mutates_input` (always `false`), `stability`,
`produces_artifact`, `verification`, `requires_visual_verification`,
`unverified_properties`, `reencodes_video`/`reencodes_audio`
(`always`/`never`/`conditional`, with `reencode_note`), `audio_only`,
`video_required`, `deterministic_inputs`, `idempotency_hint`, `mcp`, and `alias_of`
on an alias only. Meanings: `contract.detail-toolspec.md`. An alias keeps its script, CLI, MCP name and schema
but is left out of the advertised count, tables and `tools/list`; `tools/call` runs
it by name. `crop` is the one alias, running `fit.py --rect W:H:X:Y`'s code.

### Roles

Every tool is in exactly one role row; `tests/test_contract.py` compares both tables
below with `contract --json`. A parenthesis after a name is a note, not part of it.

| Role | Tools |
|---|---|
| `analysis` (measures, writes no media) | cropdetect, probe, scenes (`--sheet` draws a contact sheet PNG, `--edl` writes a text list) |
| `analysis_and_execution` (measures by default or with a flag, can also write) | loudness (`--measure-only`), silence (`--list`), sync (offset JSON without `-o`) |
| `execution` (writes a new artifact) | audio, background, batch, broll, caption, color, crop, cut, deinterlace, denoise, export, fit, freeze, graphics, grid, insert, join, loop, metadata, multicam, overlay, pad, proxy, redact, render, reverse, sequence, speedramp, sphere, stabilize, straighten, waveform |
| `verification` (checks or shows an artifact) | check, look, report, verify |

`batch` writes per input only when a step names `{out}`; a step that would write a
default output without it is refused (`step_writes_without_out`).

### Verification policy

Verification is "probe first, verify last":

| Tool | After it wrote an artifact, run |
|---|---|
| audio, batch, cut, metadata, silence, sync | probe |
| export, loudness | probe, check |
| background, broll, caption, color, crop, deinterlace, denoise, fit, freeze, graphics, grid, insert, join, loop, multicam, overlay, pad, proxy, redact, reverse, sequence, speedramp, sphere, stabilize, straighten, waveform | probe, look |
| render | probe, check, look |
| check, cropdetect, look, probe, report, scenes, verify | nothing (they measure or are the verification) |

`requires_visual_verification` is `true` exactly for the tools whose row above names `look`; per tool,
not per run, and audio-only inputs never need `look`. `check` row kinds, bases and
`--content`/`--compare`/`--levels` rows: `contract.detail-toolspec.md`.

## Dry run, encoding, plans and repeatability

Under `--dry-run` a tool prints its commands, reports `dry_run: true`, writes no
file and never reports an output probe. Exceptions are stated per tool in `dry_run`:
`probe`/`check` are read-only; `sync`, `multicam`, `scenes`, `cropdetect`,
`report`, `silence`, `loudness`, `stabilize` still measure; `render`/`batch`
dry-run each stage; `verify` has none. Dry and real runs report the same missing
filter or encoder.

`--codec h264|hevc|av1|prores` and `--quality N` are on every re-encoding tool
(`export.py` refuses `--codec`, its presets decide, and keeps its own `--crf`).
`--hw`/`--no-hw` select VideoToolbox or NVENC; `FFMPEG_SKILL_HW=1` makes the GPU
the machine default (never for `export.py` presets). `FFMPEG_SKILL_ENCODE` (4.19.0)
holds house settings (`codec=`, `quality=`, `preset=`, `hw=`, `locked`); omitted
flags take them, `locked` refuses a disagreeing flag (`encode_policy`). Colour,
plans, audition clips: `contract.detail-dry-run-encoding.md`.

No tool keeps state or uses randomness. `idempotency_hint`: `bit_exact` for `probe`,
`check`, `scenes`, `look`, `metadata`, `background`; `content_equivalent` for encoding
tools, `cut`, `sync`, `report`; `cached` for `batch` (and `render` with `--cache`);
`environment_dependent` for `verify` and `cropdetect`, the only
`deterministic_inputs: false`. GPU encodes are `content_equivalent` at best.

## provides, capability_map and delivery

`provides` re-indexes the 41 tools and the `crop` alias by Capability id
(`ffmpeg-skill.<tool>`), saying nothing `tools[]` does not. `capability_map` maps an
abstract goal (`video.trim`, `audio.loudness`, …) to a tool, with fixed `params`
where narrower (`video.reframe` → `fit`, `{"fit": "crop"}`); entries are only
mechanical, no-judgment lookups.

`scripts/_platforms.py` is the one delivery table (`tiktok`, `reels`, `shorts`,
`youtube`, `youtube-hdr`, `youtube-av1`, `x`, `linkedin`, `facebook`, `podcast`,
`broadcast`, `custom`; fields `frame`, `fps`, `spec`, `safe`, `caption`, `preset`,
`check`) that check/export/render/caption/graphics/look read, with one alias map
(`yt-shorts`=`shorts`, `yt`=`youtube`, `ig`=`reels`, `twitter`=`x`, `fb`=`facebook`).
Shipped templates set `check.content: true`; a content FAIL keeps the file and
returns `kind: verification`. Details in `contract.detail-provides-delivery.md`.

## Capabilities and doctor

Names: `ffmpeg`, `ffprobe`, `encoder:`/`decoder:`/`filter:`/`bsf:` plus a name,
`external:whisper`, `external:parakeet`. `capabilities.required`/`optional` are the
unions over tools; detection (default) adds `available`/`missing`/`missing_optional`
from `doctor`, `--static` omits it. No environment values are printed — only the
lists, versions, the binary paths the tools run and a font path — so read a pasted
`doctor` before posting it.

Whisper and Parakeet are optional for `--transcribe`, never dependencies; `--engine
auto` runs Parakeet for English, Whisper otherwise, and never runs an English-only
model on unnamed speech. Audio is never uploaded; `execution.model_downloads`
states which engine may fetch weights, and from which process.

`doctor` states are `available`, `missing`, `unknown` (unreadable listing, folded
into neither); exit 0/1/2 for all-available / missing-or-below-floor / only-unknown,
`ok` only for 0. It also reports `unsupported`, `covered_by`, per-tool usability,
binary paths/source, license, tested range, the offline `ffmpeg_security` table
(checked 2026-10-22), `gpu_encoders`, `hw` and `fonts`. See
`contract.detail-capabilities-doctor.md`.

## Invocation

Structured arguments are canonical on CLI and MCP: positionals in
`input_schema.positional` order, `key` → `--key` (`_` → `-`), booleans as bare flags,
arrays repeated, `output` → `-o`, `loudness.lufs` → `-I`, `--json` appended except
for `probe` and `look`. A value starting with `-` goes as one `--flag=value` token;
if any positional starts with `-`, all positionals follow `--`. MCP also accepts
`{"argv": [...]}` (`canonical: false`). No tool runs a shell or executes anything but
the named script, `ffmpeg` and `ffprobe`; every input carries
`-protocol_whitelist file`, and `FFMPEG_SKILL_ROOTS` refuses paths outside its
directories (`path_outside_roots`).

## JSON output

Success (exit 0) matches `output_schema` with `status: "completed"`, `output`,
`dry_run`, `commands` and `probe` when a file was written (`probe` prints its own
document). `verified` requires the artifact written, probed and every `verification`
step passed; an unmeasurable step fails with a `reason`, never absent, and
`unverified` lists what was not measured. Success is decided by `verify_output`
(exists, non-empty, ffprobe reads a stream), not the ffmpeg exit code. Non-finite
numbers become strings or `null`. `source_carry` reports kept/dropped source items;
`diagnostics` records warnings, fallbacks and skips. Failure prints on stderr and,
with `--json`, on stdout:

```json
{"status": "failed", "exit_code": 1,
 "error": {"kind": "input | ffmpeg | output | missing_tool | timeout | verification | interrupted", "message": "...",
           "code": "INPUT_INVALID | DEPENDENCY_MISSING | FFMPEG_EXECUTION_FAILED | OUTPUT_INVALID | TIMEOUT | VERIFICATION_FAILED | INTERRUPTED | INTERNAL_ERROR",
           "retryable": false,
           "hint": "optional: what to change", "reason": "optional, on a refusal: a code from error_reasons",
           "details": {"path": "optional, with reason: the facts the message is written from"}},
 "commands": ["ffmpeg ..."]}
```

`error.reason` is a stable refusal code (`json_output.error_reasons` lists them) with
`error.details` as the facts; child tools forward both. `retryable` is always
`false`. Timeout/interrupted exits 124 or 130/143 and says "nothing was written"
only when true. A single-file `export.py` delivery missing a required property exits
1, `kind: verification`, file kept (loudness miss only `verified: false`); `fit
--duration` refuses an implicit speed factor beyond 1.15 (`fit_method_required`).

Per-tool keys (all additive) are in the JSON detail files listed at the end:
invocation/core, 1.17.1–1.18, after 2.2.2, verification, alpha/fonts, failures.

## MCP relationship

`mcp/server.py` is a transport with no table or schema of its own: argparse →
`input_schema` → contract → `tools/list`. `tools/call` maps arguments to argv,
supports progress notifications and raw `argv`. No schema lists `json` or
`progress` (the server sets them). `readOnlyHint` is true for `probe`, `check`,
`cropdetect` (run read-only, `--plan` refused); others are `destructiveHint: true`;
hints are not a security boundary. Default `tools/list` is the core 12, all remain
callable; `FFMPEG_SKILL_MCP_FULL=1` advertises all but the alias,
`FFMPEG_SKILL_MCP_TOOLS=probe,cut` a subset. Five `prompts` recipes are served.
Detail: `contract.detail-mcp-pacing.md`.

## Consuming the contract from an agent

1. Run `ffmpeg-skill contract --json` once; register by `skill.id` and tool `id`.
2. Resolve `capabilities.required` against `capabilities.available`.
3. Pick by `role`, `inputs`/`outputs`, `video_required`, `audio_only`.
4. Build the call from `input_schema`; plan with `--dry-run`.
5. Run, parse `output_schema`, run `verification.tools`, adding `look` when
   `requires_visual_verification` and the output has video.

Measurement documents are this skill's own shapes; convert them in the adapter.

## Where things live

- `scripts/_platforms.py` delivery table; `templates/*.json` shipped templates
- `scripts/_contract.py` generator (`--json`, `--static`, `doctor`); `bin/install.js` CLI
- `tests/test_contract.py` schema/consistency/MCP/dry-run/JSON/verification tests
- `evals/contract/` contract-only questions; `tests/release_check.sh` packed-copy check

Pacing profiles and the master gate end `contract.detail-mcp-pacing.md`.

## Detail Files

Open with `muse.read` under `~/workspace/custom-skills/ffmpeg-skill/`.

- `contract.detail-stability-history.md` — stability, deprecation, major migrations; open when migrating or retiring a surface.
- `contract.detail-toolspec.md` — ToolSpec fields, aliases, roles, verification, `check` rows.
- `contract.detail-dry-run-encoding.md` — dry-run exceptions, codec/hw/colour, plans, audition, repeatability.
- `contract.detail-provides-delivery.md` — `provides`, `capability_map`, delivery table, presets, templates.
- `contract.detail-capabilities-doctor.md` — capabilities, ASR engines, every `doctor` field.
- `contract.detail-invocation-json-core.md` — invocation, roots, JSON core, keys through 1.17.
- `contract.detail-json-keys-1-17-1-18.md` — 1.17.1, scenes/audio additions, 1.18 keys.
- `contract.detail-json-keys-after-2-2-2.md` — `encoder`/`hw`, `transcription`, `cut`/`render`/`batch` keys.
- `contract.detail-json-keys-verification.md` — verification co-reporting through 2.22.1.
- `contract.detail-json-keys-alpha-fonts.md` — masters, `picture`/`placement`/`zoom`, alpha, `font_used`.
- `contract.detail-json-failures.md` — failure/refusal reasons, diagnostics, audit, usage.
- `contract.detail-mcp-pacing.md` — MCP transport, prompts, pacing profiles, master gate.
