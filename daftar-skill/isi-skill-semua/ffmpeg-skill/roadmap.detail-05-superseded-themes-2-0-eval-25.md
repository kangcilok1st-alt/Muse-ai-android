# Roadmap detail 5 — superseded 1.19–1.21 themes, 2.0.0, Eval 25

Detail for `docs/roadmap.md`. The three planned themes never shipped under those version numbers (1.19.0, 1.20.0 and 1.21.0 were later used for unrelated releases); items from them that did ship are marked in `docs/roadmap.md`. The GPU plan in the 1.19.0 theme was superseded by the shipped `--hw` behaviour recorded in the same section.

## 1.19.0 — observability, portability (planned theme, superseded)

- `--trace FILE` (common flag): one JSON line per ffmpeg run with wall time, encode fps,
  speed, exit code, bytes written; the result document carries the same totals for the whole tool
  (`result_v2`, whose `metrics` this first named, was withdrawn at 2.0.0 — see below).
- `report.py` before/after frame pairs at the same timestamps, loudness and true-peak
  graphs, and the plan/verify chain when a plan was executed.
- `verify.py --install` checks the install itself (ffmpeg build, encoders, fonts, whisper) and
  prints the fix per missing capability, using the contract's capability list.
- Windows: paths with spaces and non-ASCII fonts through every filter (fontconfig escaping
  audit), long-path support; the Windows CI job runs the full real-device corpus, which closes
  issue #143.
- ffmpeg 8 / 9: filter and encoder fixtures refreshed, `bt709_tag_args` and the colour
  negotiation path re-verified on each; a compatibility table in `references/devices.md`.
- GPU encoding -- **shipped differently than planned, after 2.5.1 (#304).** The plan was
  `--hwaccel auto` over videotoolbox / vaapi / nvenc, for `--fast` previews only unless
  `--hwaccel final`. What ships is `--hw`/`--no-hw` on every re-encoding tool and `export.py`,
  never automatic and not tied to `--fast`: `--hw` asks for it on one call, `FFMPEG_SKILL_HW=1`
  makes it a machine's default for every re-encoding tool except `export.py`'s delivery presets,
  which take only an explicit `--hw` (or `render.py`/`batch.py --hw`, explicit for every stage).
  The encoder is Apple VideoToolbox on macOS (Apple Silicon; h264/hevc/prores, AV1 stays on
  SVT-AV1) and, since 4.31.0, NVENC off macOS for SDR H.264/HEVC (#694, a contributor's patch
  measured on one clip on their RTX 4070, falling back to the CPU like VideoToolbox; its mapping
  is that one clip, not a bench; HDR, ProRes and AV1 stay on the CPU with a note). A job the GPU
  itself refuses is re-encoded on the CPU; nothing else is retried. Every result names the
  `encoder` that ran and carries `hw` (`requested`, `source`, `used`, `fallback`, `notes`), and a
  GPU encode notes that its quality is not CRF-equivalent: `--quality` maps to `-q:v` by an
  approximate SSIM fit, at 1.1-3.5x the bytes. VAAPI / QSV are not planned: each needs a
  real-hardware-verified quality mapping and refusal list, as VideoToolbox got
  (`tests/bench_vt.py`, docs/design-decisions.md "Unreleased -- the GPU").
- Eval 20 on the Windows and macOS runners; it also grades whether agents quote the metrics
  rather than re-probe.

## 1.20.0 — agent ergonomics (planned theme, superseded)

- SKILL.md rewritten from evals 8–20: **the request table regrouped by intent** (the clusters
  people actually ask in — shorten, reframe, caption, fix the audio, deliver, inspect — rather
  than by script name), the language and report rules moved to the top, the gotchas list pruned
  to the ones still hit.
- MCP: `tools/list` descriptions shortened to one line each (the schemas are unchanged; shipped
  1.23.0), a `prompts` capability with the five workflows (reel, podcast, multicam, delivery
  check, HDR; shipped 1.24.0).
- `contract --json` gains `examples` per tool (the SKILL.md table rows, machine-readable; shipped
  1.21.0).
- Eval 21: trigger set doubled, plus "second-turn" prompts where the agent must continue an edit
  from a previous result document.

## 1.21.0 — the 2.0 freeze (planned theme, superseded)

- Everything 2.0 removes is announced (`deprecated` in the contract, `--help`, CHANGELOG) for
  at least one minor; `docs/migrating-2.0.md` maps every old spelling to the new one.
- `contract_version` 1.1: `deprecated`, `examples`, `metrics` documented; the real-device
  corpus and every eval set re-run on the tree; ninth audit pass.
- No new options after 1.21.0 on 1.x: 1.21.x is fixes only while 2.0.0 is prepared.

## 2.0.0 — the announced breaks (shipped)

Manual `package.json` bump in one PR (the release workflow never picks a major). It removed
`--crf` (use `--quality`), refuses an existing output without `--overwrite`, narrowed `hdr` to a
real HDR signal (adding `bt2020_or_hdr` for the 1.x meaning), and dropped `json` / `progress`
from the MCP schema. Two planned items were not done, deliberately:

- **`result_v2` was withdrawn, not promoted.** It placed a key in `metrics` or `details` by its
  value, so the flat keys stay the one shape (docs/design-decisions.md).
- **`ctx` stays optional.** The MCP server still runs one subprocess per call; a required
  argument would break every call site for a risk nothing has yet.

The 1.21.0 "2.0 freeze" above did not happen as written either: 1.21-1.26 kept shipping
features, and the deprecation window's 90-day half was waived (docs/contract.md). Nothing else.

## Eval 25 — do natural requests reach 2.1/2.2? (evals only, partial)

`evals/agent_prompts_25.json` (tt1 ja TTS parts with one missing wav, tt2 a video list with one
missing segment, tl1 hand a project to Resolve, tl2 a multicam edit for Premiere), run with
`evals/run_agents_25.sh` and graded on each run's `--json` result document by
`evals/grade_runs_25.py`. The trigger set (`evals/trigger/prompts_25.json`) ran: 3/3. The agent
prompts did **not** run (the sandbox refused headless tool-using agents), so routing is still
unmeasured; `evals/results/iteration-25.json` records the hand-run tool check, the grader
self-test and a proposed (unapplied) SKILL.md fix for multicam's cut-list `--edl` vs a CMX EDL.

