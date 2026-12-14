# Roadmap

The released version today is **4.40.16** (notes in CHANGELOG.md); **4.0.0** (notes in CHANGELOG.md), the third deliberate break: the 12 core tools keep
the stable promise and the rest are `beta`; a platform export meets its loudness by default (`--no-normalize` keeps
3.x's report-only); a stream-copy join of AAC clips that would drift more than 50 ms is refused; and a standalone
review page shows a project's plan and result ([contract.md](contract.md) "What 4.0 changed"). There are 41 tools
today: `crop.py` became an alias of `fit.py --rect` in 4.21.0 and no longer counts (it was 42 through the 1.x–4.0
history below).

Releases after 2.0.0 have no block here: [CHANGELOG.md](../CHANGELOG.md) is their record; the 1.8.0–2.0.0
history is indexed below and in the detail files at the end.

**Every heading and index row carries a state**, so "on the roadmap" is never mistaken for "in the released
package": **shipped + evaluated** (closed by a named iteration in `evals/results/`), **shipped, eval pending**,
**planned** (nothing under it exists in any published version), and **planned theme, superseded** (its version
number was later used for an unrelated release).

## How 1.8.0 → 2.0.0 was sequenced (shipped)

The 1.x contract was frozen ([contract.md](contract.md), "Stability guarantee"). 1.8 → 1.10 pre-shipped the 2.0
decisions (issue #189, [design-decisions.md](design-decisions.md) "Decided for 2.0") behind opt-in flags or
parallel keys; 1.11 → 1.18 grew the skill on that contract, one theme per minor, each closed by an evals
iteration and an audit pass, as 1.5 → 1.7 did (the 1.19–1.21 themes were superseded; see below). 2.0.0 then removed the old spelling and flipped the defaults,
adding no feature of its own. `resolve_version.py` turns `feat` PRs into a minor and `fix` PRs into a patch.

| version | theme | state |
|---|---|---|
| 1.8.0 | one-call delivery, quieter checks, encoder flags (`--codec`/`--quality`) | shipped + evaluated (eval 8) |
| 1.9.0 | one time grammar (`time_arg()`, `@fps`), one HDR meaning (`hdr_signal`) | shipped + evaluated (eval 9) |
| 1.10.0 | 2.0 readiness: deprecations, `Context`, MCP lean, no-overwrite opt-in | shipped + evaluated (eval 10, corpus 101/101) |
| 1.11.0 / 1.11.1 | token diet: two-tier SKILL.md, `--json-brief`, shorter `doctor` | shipped + evaluated (evals 11, 12) |
| 1.12.0 | captions people can read, in any script: fonts by script, measured wrap | shipped + evaluated (eval 13) |
| 1.13.0 | the audio bed: `--voice`, widen, ducking, effects stem, podcast rows | shipped + evaluated (eval 14) |
| 1.14.0 | delivery templates (`render.py --template`), blurred fit, social pack | shipped + evaluated (eval 15) |
| 1.15.0 | text people can see: complex-script shaping, emoji PNGs, `'`/`%` survive | shipped + evaluated (eval 16) |
| refactor after 1.15.0 | `_common` package, tests split; snapshots and `--help` byte-identical | shipped, eval pending |
| 1.16.0 | long-form delivery: phrase wrap, audiogram, auto chapters, mux tracks | shipped + evaluated (eval 17) |
| 1.16.1 | caption-break patch: Thai run / katakana word never broken inside, `overlong` | shipped + evaluated (eval 18) |
| 1.17.0 | throughput: `--fit-size`, `--filler`, beat cuts, `--jobs`, `--cache` | shipped + evaluated (eval 18) |
| 1.17.1 | eval-18 patch: template path fits caption size, SKILL.md routes 1.17 | shipped + evaluated (eval 19) |
| 1.17.2 | caption-margin patch: side margins are the horizontal safe zone | shipped + evaluated (eval 20) |
| 1.17.3 | two caption rules in SKILL.md (never rewrite cue text; keep `--max-lines`) | shipped, eval pending |
| refactor after 1.17.3 | `_common/text.py` split into fonts/emoji/drawtext/wrap; no behaviour change | shipped, eval pending |
| 1.18.0 | measured analysis and multicam: `--shots`, `--speech-aware`, N-source sync | shipped + evaluated (eval 21) |
| 1.18.1 | SKILL.md routing rows for the five 1.18.0 flags | shipped + evaluated (eval 22) |
| 1.18.2 | README routing for the same five flags | shipped + evaluated (eval 22) |
| 1.18.3 | MCP `tools/list` defaults to the core 12; `FFMPEG_SKILL_MCP_FULL=1` for all | shipped + evaluated (eval 22) |
| 1.18.4 | caption escape hatch: overlong atom sliced at the column edge | shipped, eval pending |
| 1.19.0 | `multicam.py --write-project` (not the superseded 1.19 theme below) | shipped, eval pending |
| 1.19.1 | `silence.py --filler` alone no longer jump-cuts dead-air gaps | shipped, eval pending |
| 1.19.2 | SKILL.md rows for MCP core 12 and the overlong-word slice; roadmap truth-up | shipped, docs-only |
| 1.19.3 | `graphics.py` templates get the same overlong-atom slice | shipped, eval pending |
| 1.20.0 | `look.py --ink` (#261) (not the superseded 1.20 theme below) | shipped, eval pending |
| 1.21.0 | `contract --json` gains `examples` per tool (#267) (not the 2.0 freeze theme) | shipped, eval pending |
| 1.22.0 | `batch.py` reports `cut.py` stream-copy vs re-encode rate (#269) | shipped, eval pending |
| 1.23.0 | MCP `tools/list` descriptions shortened to one line each (#271) | shipped, eval pending |
| 1.24.0 | MCP `prompts` capability: reel, podcast, multicam, delivery_check, hdr (#272) | shipped, eval pending |
| 1.24.1 | `caption.py --karaoke-style word`; loudness stream-copy faststart | shipped + evaluated (eval 23b) |
| 1.25.0 | remaining mp4 stream-copy paths gain `-movflags +faststart` | shipped + evaluated (eval 23b) |
| cross-vendor runner | `evals/run.py` grades any harness's transcript, regex only; no version bump | shipped, no cross-vendor number yet |
| 2.0.0 | the announced breaks (below) | shipped |
| Eval 25 | do natural requests reach 2.1/2.2? Trigger 3/3; agent prompts did not run | evals only, partial |

The MCP core 12 (1.18.3, from eval 17–20 `expect`-field frequency) are `render`, `look`, `caption`, `export`,
`check`, `fit`, `cut`, `audio`, `loudness`, `graphics`, `silence`, `probe`; every tool stays callable by name
through `tools/call`, and `contract --json` describes all of them.

## 2.0.0 — the announced breaks (shipped)

Manual `package.json` bump in one PR (the release workflow never picks a major). It removed `--crf` (use
`--quality`; `export.py` keeps its own `--crf`), refuses an existing output without `--overwrite`, narrowed `hdr`
to a real HDR signal (adding `bt2020_or_hdr` for the 1.x meaning), and dropped `json` / `progress` from the MCP
schema. Two planned items were not done, deliberately, and are not to be re-proposed without new evidence:

- **`result_v2` was withdrawn, not promoted.** It placed a key in `metrics` or `details` by its value, so the
  flat keys stay the one shape ([design-decisions.md](design-decisions.md)).
- **`ctx` stays optional.** The MCP server still runs one subprocess per call; a required argument would break
  every call site for a risk nothing has yet.

The planned 1.21.0 "2.0 freeze" did not happen as written either: 1.21–1.26 kept shipping features, and the
deprecation window's 90-day half was waived ([contract.md](contract.md)).

## Decisions not to re-propose

The detail files hold the measurements and reasoning behind each.

- **`loudness.py --dialogue`** (1.13.0): `loudnorm`'s EBU R128 gates already drop the blocks a speech gate
  would; measured movement was at most 0.6 LU, inside `check.py`'s ±1 LU tolerance, for a second full decode
  (`references/gotchas.md#loudness-and-ambience`).
- **`audio.py --chapters`** (1.13.0): `metadata.py episode.mp4 --chapters chapters.txt` already writes them
  losslessly; `render.py`'s `chapters` project key is the project-level answer.
- **`look.py --best-frame`** (planned for 1.14.0, never built): no released version has the flag; `look.py --at`
  with a time the caller chooses is what exists.
- **`batch.py --resume`** (1.17.0): the content-hash cache already skips items whose output is there.
- **Caption text is the user's** (1.17.3): cue text is burned as written — never rewritten, shortened or
  paraphrased to make it fit, even when asked; a smaller size, `--max-lines`, or the user's own edit are the
  answers, and on a vertical delivery the template's `--max-lines` stays while the size drops.

## Superseded 1.19–1.21 themes — what shipped elsewhere, what is still open

Written before 1.x ended; their version numbers were reused for the unrelated releases above. Full text in
[detail file 5](../roadmap.detail-05-superseded-themes-2-0-eval-25.md).

Shipped under other numbers: MCP one-line descriptions (1.23.0), MCP `prompts` with the five workflows
(1.24.0), `contract --json` `examples` (1.21.0), and GPU encoding — differently than planned. The plan was
`--hwaccel auto` over VideoToolbox/VAAPI/NVENC for previews; what ships (VideoToolbox after 2.5.1, #304) is
`--hw`/`--no-hw` on every re-encoding tool and `export.py`, never automatic and not tied to `--fast`:
VideoToolbox on macOS (Apple Silicon; h264/hevc/prores, AV1 stays on SVT-AV1), and since 4.31.0 NVENC off
macOS for SDR H.264/HEVC (#694, measured on one clip on an RTX 4070 — its quality mapping is that one clip,
not a bench; HDR, ProRes and AV1 stay on the CPU with a note). `FFMPEG_SKILL_HW=1` makes it a machine's default
except for `export.py`'s delivery presets, which take only an explicit `--hw` (or `render.py`/`batch.py --hw`).
A job the GPU itself refuses is re-encoded on the CPU; nothing else is retried. Every result names the
`encoder` that ran and carries `hw` (`requested`, `source`, `used`, `fallback`, `notes`), and a GPU encode
notes its quality is not CRF-equivalent (`--quality` → `-q:v` by an approximate SSIM fit, 1.1–3.5× the bytes).

Still open from those themes (planned, not started; each is subject to the feature freeze below):

- `--trace FILE`: one JSON line per ffmpeg run (wall time, encode fps, speed, exit code, bytes written), with
  the same totals in the result's metrics; and whether agents quote the metrics rather than re-probe.
- `report.py` before/after frame pairs at the same timestamps, loudness and true-peak graphs, and the
  plan/verify chain when a plan was executed.
- `verify.py --install`: checks the install itself (ffmpeg build, encoders, fonts, whisper) and prints the fix
  per missing capability, using the contract's capability list.
- Windows: paths with spaces and non-ASCII fonts through every filter (fontconfig escaping audit), long-path
  support, and the Windows CI job running the full real-device corpus, which closes issue #143. The real-device
  multicam corpus (phone + camera + lav, 1.18.0) has likewise not run; evals 21 and 22 used synthetic fixtures.
- ffmpeg 8 / 9: filter and encoder fixtures refreshed, `bt709_tag_args` and the colour negotiation path
  re-verified on each; a compatibility table in `references/devices.md`.
- SKILL.md rewritten from the evals: request table regrouped by intent (shorten, reframe, caption, fix the
  audio, deliver, inspect) rather than by script name, language and report rules at the top, gotchas pruned to
  the ones still hit. (#777 shortens the request table; see "Fewer verbs" below.)
- Evals: trigger set doubled, plus "second-turn" prompts where the agent must continue an edit from a previous
  result document.

Open eval gaps, likewise: eval 23 stays open until an environment with an independent model runs Set B
(whisper/TTS), Set D (the 55-prompt trigger judge) and an independent quality pass — eval 23b graded by regex
only and did not fake a score. Eval 25's agent prompts (tt1, tt2, tl1, tl2) did not run (the sandbox refused
headless tool-using agents), so routing to the 2.1/2.2 tools is unmeasured and its proposed SKILL.md fix for
multicam's `--edl` vs a CMX EDL is unapplied. No cross-vendor number is published: the runner is
vendor-neutral, but the maintainer cannot run another vendor's model here. The eval-pending releases in the
index still await a grading iteration; 1.18.4's should re-run `cs2` with an independent grader opening the
produced stills.

## After 4.x — what #633 leaves open (planned, not started)

Issue #633 listed ways to make the tools cheaper to use after 4.0. Most of it shipped or is in an open pull
request (as of 2026-11-28). The items below are the ones that are neither, written down so the issue can close.
Nothing here exists in any released version.

Two facts apply to every item:

- **The feature freeze holds** (`.github/code-budget.json`, `feature_freeze`, since 2026-11-19). Each item needs
  the owner's decision as a freeze exception before it is built, and that decision is recorded in the code
  budget, as the other exceptions are.
- **Measure first.** The benchmark of 2026-11-21 (#633's last comment) found that tool choice was not where
  small models went wrong: the misses were requests no tool took in one call, and the extra calls came from the
  workflow. Items that exist to fix routing wait until a run shows routing failures.

### Finding and choosing a tool

- **A `find` lookup.** One tool (and one command) that takes a request in plain words and returns the tool, the
  flags and an example command from the contract. Why: the MCP server lists 12 tools by default; the others can
  be called by name, but a caller that has not seen them cannot find them, and other agent hosts load tool
  definitions on demand the same way (#633, comment of 2026-11-19). Known: `contract --json` carries `examples`
  for every tool and the request table covers each tool, so the answer would be read from those, not written
  again by hand. Done when: every request row returns a command that passes its tool's own parser under
  `--dry-run`, a test runs them all, and the MCP advertisement budget does not grow by more than the one tool.
- **One front door: goal, plan, preview, approval, run, check** (#633 idea 1). Why: one call from a goal
  (source, platform, what to keep, captions or not) to a checked delivery, so the caller does not choose among
  the tools and does not forget the final check. Known: most parts exist — `render.py --template` fills a
  project from a few arguments, saved plans are refused when their inputs changed (`plan_inputs_changed`), the
  review page shows plan and result (4.0.0), the template's `check` stage runs last, and `render.py --preview`
  shipped in 4.23.0 (#783); what is missing is the one entry point that ties them together and waits for a yes.
  Done when: one call writes the project and returns the plan and a preview without encoding the delivery; a
  second call with the same plan runs it and ends with `check.py`; a changed input between the two is refused.
- **Fewer verbs on the surface** (#633 idea 3). About eight verbs (trim, frame, sound, text, look, check,
  deliver, assemble), with the existing tools as their modes. Why: fewer routing mistakes and less context
  spent on tool lists. Known: the contract already has aliases (`alias_of`, used when `crop` became
  `fit --rect` in #769), the MCP core set is a first grouping, and #777 shortens SKILL.md's request table. Done
  when: the contract states each verb and the tools it maps to, every old tool name keeps working, SKILL.md and
  the MCP listing present the verbs, and SKILL.md is shorter, not longer.

### Rendering

- **One encode for a whole project** (#633 idea 2, #357). #785 (merged 2026-11-28) renders a `--template`
  project with fit, captions and loudness as one encode. Projects with cuts or joins, silence, graphics,
  overlays or an audio stage, and sources that are variable frame rate, rotated, HDR or carry several audio
  tracks, still render in stages there (each has a named `render_path_reason`). Why: each stage removed saves
  about one encode and one generation of quality loss. Known: this needs each tool to state what it reads,
  writes and applies, so a chain can be checked before it runs; #785's planning step (each stage stops at the
  command that would write its file) is the starting point. Done when: a project with cuts and overlays renders
  in one encode where its steps allow it, falls back with a named reason where they do not, and a test compares
  it with the staged render the way #785's test does.
- **Edit on a proxy, conform at the end** (#633 idea 5). Why: on long or 4K sources most of the time goes to
  waiting on full-size encodes. Known: `proxy.py` makes the small copy and #783's `render.py --preview` renders
  a project small; project and brand sizes are pixels of the final frame (#783), so decisions taken on a proxy
  must be stored in source time and final-frame units, not proxy pixels. Done when: a project whose cuts,
  crops and caption positions were set against a proxy renders against the original with the same decisions,
  and a test checks the cut points and the crop box on both.

### Delivery

- **The rest of "deliver as one step"** (#633 idea 4). A template already exports the preset, meets the
  loudness by default (#579, 4.0.0), and runs the platform check with content rows (#575, 4.0.0; frame timing in
  #751). Two parts are left: a size limit (`export.py --max-mb` exists, but a project's `export` block takes
  only `preset`, `fit`, `crf` and `normalize`, so a template cannot ask for one) and a contact sheet in the
  result (the review page shows six stills of the output, but it is for standalone use only, and the render's
  own result names no contact sheet). Done when: a project states a size limit and the result says whether it
  was met, and the render's result names a contact sheet of the output.

### The edit's record

- **The project file as the memory of an edit** (#633 idea 6). Why: after a lost context, or when the edit
  passes to a person or another agent, the work starts from one file instead of a chat history; it also makes
  review possible (#581). Known: `render.py` and `multicam.py --write-project` write projects, and the review
  page saves an edited one; none of them records what was asked, what ran and what was measured, and the usage
  record in #781 is a different thing (per machine, keeps no values). Done when: each step appends what was
  asked, what ran and what was measured to the project; re-running or undoing one step starts from that file;
  a test hands the file to a fresh run and gets the same output.

## Not planned

- VAAPI / QSV GPU encoding: each needs a real-hardware-verified quality mapping and refusal list, as
  VideoToolbox got (`tests/bench_vt.py`, [design-decisions.md](design-decisions.md) "Unreleased -- the GPU").
  NVENC is the off-macOS value of `--hw`; nothing else is planned.
- A new tool where an option on an existing one fits: the tool table is the contract's surface, and adding a
  tool is allowed but is the last resort.

## Detail Files

The 1.8.0–2.0.0 history in full. Open one with `muse.read` when a version's evidence, an eval finding, or why
a flag behaves as it does is the question; states and counts there are as they stood at each version.

- [roadmap.detail-01-release-index-and-1-8-to-1-11.md](../roadmap.detail-01-release-index-and-1-8-to-1-11.md) —
  the release index with its evidence column, then 1.8.0–1.11.1: delivery and encoder flags, time grammar and
  HDR, 2.0 readiness, token diet.
- [roadmap.detail-02-1-12-to-1-15.md](../roadmap.detail-02-1-12-to-1-15.md) — 1.12.0–1.15.0: captions in any
  script, the audio bed, delivery templates, complex-script shaping and emoji.
- [roadmap.detail-03-refactor-to-1-17.md](../roadmap.detail-03-refactor-to-1-17.md) — the post-1.15.0 refactor,
  1.16.0 long-form delivery, and 1.17.0–1.17.3: fit-size, filler, beats, cache, and the caption margin defect.
- [roadmap.detail-04-1-18-to-1-25.md](../roadmap.detail-04-1-18-to-1-25.md) — 1.18.0–1.25.0: measured analysis,
  multicam, MCP core 12, caption escape hatch, cross-vendor runner, karaoke-style word, faststart (eval 23b).
- [roadmap.detail-05-superseded-themes-2-0-eval-25.md](../roadmap.detail-05-superseded-themes-2-0-eval-25.md) —
  the superseded 1.19–1.21 planned themes as written, the shipped GPU behaviour that replaced the 1.19 plan,
  2.0.0's breaks, and Eval 25.
