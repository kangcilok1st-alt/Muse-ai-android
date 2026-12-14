# Design decisions detail 11d — project preview, one-encode template, brief document, SKILL.md rows

Full text of the 4.18.0 preview/audition/clip-decisions, 4.20.0 one-encode template, 4.18.0 brief-document and 4.17.0 SKILL.md-rows decisions, moved verbatim from `design-decisions.detail-11-4-6-to-4-17.md`. Open when changing `render.py --preview` or fused rendering, `cut.py --audition`, `--json-brief`, or SKILL.md's request table; measurement tables live here.

---

## After 4.18.0 — a preview of the whole project, joins of a cut to listen to, and each clip's decisions (#581)
The owner's decision of 2026-11-27: the old open issues are freeze exceptions (#581 part 2). The four items the
issue still listed were built, as flags and result keys of tools that exist; no tool and no MCP tool.

- **`render.py --preview` lays the project out at its own frame, then makes it small.** Every stage runs on the
  frame the final has, at the `--fast` preset, and `proxy.py` makes the delivered picture small at the end (the
  short side 540, never enlarged, quality 30). Rendering at 540 from the first stage was not done: a project and
  a brand file state sizes in pixels of the final frame (`captions.size` and `margin`, an overlay's `scale` and
  `font_size`, the brand's safe margin), and the caption and graphics tools take them as pixels of the frame
  they draw on, so every one of them would have to be rescaled for the preview to match, and one that was missed
  would put a subtitle somewhere the final does not, which is what a preview is checked for. Drawn at the final's
  frame and then scaled, the preview is the final's layout by construction; the dry run's stage commands are the
  final's, but for the preset (the test compares them). The cost is that the stages encode the full frame, at
  the fast preset.
- **It never writes the final's name.** The preview is always `<output>_preview.mp4` beside the output, and its
  guards are that file's; `-o` keeps the meaning it has (the template's output), so there is one name to learn
  rather than a second meaning of `-o`. The export stage, when the project has one, writes into the work
  directory; the check stage is not run (a platform check of a 540-line file would fail on its frame, and the
  preview is not the delivery: `check_preview`), and `picture` is dropped, since it was the full frame's.
  `preview: true` is in the result. Refused: `--stop-after`, `--export-timeline`, `--write-project`, `--init`,
  `--list-templates`, a saved plan (it runs its own commands), a template pack, and an audio-only output.
  `--compare-project` (#442 phase 4) is refused too, `kind: input`, before any stage, dry runs included: it
  checks a full-size delivered render against the previous one, and a preview is a small render no check runs
  on, so the check would compare a 540-line file with the full frame. Test:
  `test_render_preview_refuses_compare_project_before_anything_runs`.
- **`cut.py --audition` is cut from the written cut.** A stream copy joins at the keyframes it lands on, and its
  sound is whatever the copied packets hold there, so a clip made from the source by any other path would be
  heard where the cut is not (the test's beep sits between the keyframe and the asked start: the copy's clip has
  it, the re-encode's has not). The clips are made after the cut, from its file, at the joins' output times: the
  sum of `snapped_segments` spans for a copy, of the ranges on the frame grid otherwise; `path` is the cut's
  `mode`, `source_in` the keyframe a copied part begins at. The clips are made with `silence.py`'s
  `write_auditions` (the same small encode, index and cleanup). Their commands are the audition's `commands`,
  not the result's, so the result's `encoder` is still the cut's (`copy`). One range has no join and is refused.
  A clip that fails removes the clips this run wrote; the cut is already written and stays.
- **`render.py`'s `clips` takes each decision from the stage that made it.** `speed_factor` is the clip's speed
  stage's own (`fit.py`'s `timing`); a dry run whose clip is cut first has no length for that stage to read, and
  the factor is computed from the planned length the stage's `--duration` is built from, the same number. `crop`
  and `placed` are the fit stage's for a one-clip project; in a dry run its input is a cut not yet written, so
  `fit.py`'s own dry run of the clip's picture is asked (the cut and the speed stage keep the picture's size).
  **Not done:** with several clips, `join.py` frames each clip with its own scale and crop or pad, and states no
  window; `crop` and `placed` are `null` there rather than `fit.py`'s numbers, which differ from join's crop by up
  to a few pixels of rounding. The fit stage's `timing` is passed on as `timing`.
- **`fit.py --fit pad` and `--fit blur` state `placed`**, computed from the filters' own rules and held by the test
  to the measured `picture`: scale's `force_original_aspect_ratio=decrease` rounds half away from zero; pad works
  in the line written (4:2:0, 4:2:2 for `--codec prores`) and floors the picture's size and offset to its chroma
  grid; the blur graph's overlay works in the source's format and floors only the offset. A crop states `crop`.
- Code: `render.py` (`preview_width`, the fit stage's `framed`, the export and preview steps), `cut.py main()`
  (the audition block), `fit.py` (`placed`), `_contract.EMITTED_KEYS`. Tests:
  `test_render_preview_is_the_whole_project_small_and_never_the_final`,
  `test_render_dry_run_states_each_clips_speed_and_crop` (tests/test_orchestration.py),
  `test_cut_audition_is_cut_from_the_written_cut_on_the_path_it_took`,
  `test_fit_pad_and_blur_state_where_the_picture_lands` (tests/test_editing.py).

---

## After 4.20.0 — a template render is encoded once (#357)
Before this, a `--template reels` render of one clip encoded the picture three times (fit, captions,
export at `--intermediate-preset superfast` then `medium`) and the sound four (fit, captions,
loudness, export), and only the export was kept.

- **The stages still plan their own work; render.py only joins the plans.** fit.py, caption.py and
  loudness.py run as themselves, with every refusal, measurement and side file of a real run (the
  generated ASS and SRT are written), and stop at the ffmpeg command that would write their file:
  `runner._stage_command` prints that command and exits, under `FFMPEG_SKILL_STAGE`, a variable
  `render.py` sets for its own children only (as `FFMPEG_SKILL_MCP_PROGRESS`). The export then runs
  for real on the source, and the same variable makes the one command that writes the delivery read
  the source through fit's `-vf`, caption's `-vf` and loudness's `-af`. Nothing is re-derived in
  render.py: a stage changed later changes its own plan.
- **The captions are laid out against the frame fit plans.** The caption stage probes the source,
  and `probe()` (`runner.planned_input`) reads its picture as fit's planned output: the size from
  `frame_size()`, the rule fit.py sizes with, and the pixel format and colour tags fit's command
  writes. The test compares the ASS of the two paths (identical, the karaoke word lengths within
  2 cs: they are read from the sound, the source's here and an AAC re-encode there) and the box of
  the drawn captions in the two deliveries (#547's `bbox`, within 2 px).
- **The loudness is measured on the source.** fit and captions do not touch the sound on this path
  (a fit that retimes, trims or fades is staged), so the measurement is the one loudness.py would
  make on its input, less two AAC generations. loudness.py's own check (target, tolerance 1 LU)
  is made on the delivery the export measured, tagged `stage: loudness`, `measured_on: delivery`;
  the export's platform check and its `--normalize` pass are unchanged.
- **Which projects.** One uncut clip with any of fit, captions and loudness before a platform
  export, chapters and check after it. Everything else is staged, and `render_path_reason` names the
  first reason (the codes are in the contract): `--staged`, `--cache` (a cache keys one file per
  stage), `--stop-after` (it asks for a stage's file), `--preview` (it never writes the final, which the one export does), a cut, a join, silence, graphics, overlays,
  audio, audiogram, a non-platform export, a VFR, rotated, non-square-pixel, HDR, multi-track
  source or one with subtitle or data streams (each stage handles these on its own and the
  equivalence of the fused command with them is not tested), a fit that retimes, trims, fades or
  changes the rate, emoji drawn as PNG overlays (inputs of their own), and a stage that refused its
  plan (the staged path then runs it and reports why).
- **The design questions of 2026-10-24.** *Each stage verifies its own output*: no stage writes a
  file here, so the checks move to the delivery, which the export verifies (streams, lengths, frame,
  rate, codec, decode, loudness) and the check stage checks; the loudness stage's check is kept,
  measured there. fit's `picture` (a measurement of fit's file) is not made, so `stage_pictures` has
  only the export's. *The contract is the single source*: the plan mode is an environment variable
  between render.py and its children, not a flag, so no tool's schema changes; render.py gains
  `--staged` and the two result keys. *Plan before render*: `--dry-run` takes the same path and shows
  the one command, and `render_path` says which path will run.
- **`--intermediate-preset` (2.15, 2.16) is a staged-path setting.** A fused render has no
  intermediate, so `intermediate_preset` is `null`; its test now renders `--staged`.
- **Not done.** Graphics, overlays (a logo is an input of its own) and the audio stage are not
  fused; a project with them is staged. A failure of the one encode is reported as the export's, not
  retried staged; `--staged` is that retry.
- Measured (FFmpeg 6.1.1, 4 cores, shared machine; 30 s 1920x1080 testsrc2 with a tone,
  `--template reels --cues`, whole render including its own dry run and `check --content`):

  | | staged (`--staged`) | fused (default) |
  |---|---|---|
  | ffmpeg encodes in `commands` | 4 (fit, captions, loudness's audio, export) | 1 |
  | whole render, two runs ten minutes apart, load average 4-10 | 172.3 s | 52.6 s |
  | whole render, load average 19-25 (10:20, the same pair run back to back) | 291.2 s | 162.0 s |
  | the recorded encode commands alone, run again in sequence (load about 20) | 183.0 s | 114.2 s |
  | SSIM against a lossless encode of the fused graph | 0.9634 | 0.9632 |
  | SSIM fused against staged | | 0.9983 |
  | frames, size, rate, duration | 900, 1080x1920, 30, 30.000 s | the same |
  | integrated loudness / sample peak | -14.0 LUFS / -4.7 dBFS | the same |

  The machine is shared, so the absolute times are not this render's alone; the ratio of the pair
  run back to back is. On this synthetic clip the stages' CRF 18 superfast intermediates lose almost
  nothing the export keeps, so the two SSIM against the reference are equal; the gain is the time
  and the one generation, not a measurable quality step (the issue's 8.0.1 measurement on camera
  footage had 0.9871 against 0.9869).

- Code: `render.fuse_blocker`, `render.stage_recipe`, `render.render_fused`, `runner._stage_command`,
  `runner.planned_input`. Tests (tests/test_orchestration.py, `OnePassRenderTests`):
  `test_a_template_render_is_one_encode_equivalent_to_the_staged_render`,
  `test_every_reason_for_the_staged_path_is_named`.

---

## After 4.18.0 — an ordinary edit asks for the brief document (#682)
SKILL.md asked for `--json` on an ordinary edit, and every writing tool's `--json` carries the output's full
`probe`, every command line and the per-step `verification` list. A model reads all of it on every call.
`--json-brief` (1.11.0) is the same document with those three replaced (`summary`, a count, the verdict in
`verified`). The issue's rule: if brief is at most half, ordinary edits ask for it.

- **Measured, offline.** The test suite's own clip (`tests/out/source.mp4`, 1280x720, 30 fps, 12 s, AAC) and
  cue file, each edit run once with `--json` and once with `--json-brief` on FFmpeg 6.1; tokens approximated
  as characters / 4 and as a split into words, single digits and single punctuation marks (no tokenizer
  download, no model call).

  | edit | `--json` bytes | ~tokens (chars/4, split) | `--json-brief` bytes | ~tokens (chars/4, split) | brief / full | largest keys of `--json` (bytes) |
  |---|---|---|---|---|---|---|
  | `cut --start 2 --end 6` | 5277 | 1319, 1916 | 1800 | 450, 690 | 0.34 | `probe` 1635, `verification` 1322, `commands` 349 |
  | `fit --aspect 9:16` | 4102 | 1025, 1633 | 1767 | 441, 684 | 0.43 | `probe` 1636, `commands` 622, `diagnostics` 425 |
  | `export --preset youtube` | 7290 | 1822, 2930 | 1156 | 289, 493 | 0.16 | `commands` 2387, `verification` 1855, `probe` 1642 |
  | `caption --text cues.txt` | 3986 | 996, 1612 | 1478 | 369, 592 | 0.37 | `probe` 1641, `commands` 791, `caption` 411 |
  | `audio --voice light` | 3288 | 822, 1335 | 953 | 238, 395 | 0.29 | `probe` 1629, `commands` 629, `audio` 134 |
  | `loudness --target -14` | 4845 | 1211, 2024 | 1188 | 297, 538 | 0.25 | `probe` 1631, `commands` 1233, `verification` 707 |
  | `silence` | 5383 | 1345, 2418 | 1735 | 433, 694 | 0.32 | `commands` 1917, `probe` 1652, `cut_points` 400 |
  | `look --at 2` | 2427 | 606, 1024 | 528 | 132, 262 | 0.22 | `probe` 1209, `commands` 588, `outputs` 108 |
  | **total** | 36598 | 9146, 14892 | 10605 | 2649, 4348 | 0.29 | |

  `probe` is the largest key on six of the eight, `commands` on two (an ffmpeg line with a filter graph).
  Brief already leaves `commands` out (a count stands in), as the issue suggested.
- **Decided: an ordinary edit asks for `--json-brief`.** Every edit is under half (0.16 to 0.43, 0.29 over all),
  so the one-call paragraph of SKILL.md says `--json-brief`, with `--json` named for the probe or the command
  lines. Planning (`--dry-run --json`), deliveries and verification from the probe keep `--json`; `--json`
  itself is unchanged, since programs and `render.py` read it.
- **What the brief document keeps.** Every key the tool passed besides the three: `status`, `output`, `wrote`,
  `verified`, `unverified`, `output_identity`, `diagnostics` (warning codes and messages) and the tool's own keys.
  A failure is not trimmed: `die()` prints the same document, `error.kind`, `reason`, `message` and `hint`
  included (byte-identical to `--json` for `cut.py` started past the end). One gap closed: a `verification` step that did
  not pass now stays in the brief document (only those steps), because it is the reason `verified` is false and
  the caller would otherwise run the edit again to read it.
- **Not measured here:** the cost and correct answers of the agent benchmark (#677) before and after, which needs
  model runs; the byte table is what this change rests on.
- Code: `scripts/_common/emit.py` (`_brief`), SKILL.md's "One ordinary edit is one call". Tests:
  `test_json_brief_keeps_what_a_caller_decides_from_on_ordinary_edits`,
  `test_json_brief_keeps_the_verification_step_that_did_not_pass` (tests/test_editing.py),
  `test_skill_md_sends_an_ordinary_edit_to_json_brief` (tests/test_contract.py).

---

## After 4.17.0 — SKILL.md keeps only the rows a model needs (#687)
- **SKILL.md's request table keeps a row only where the right command is not the obvious one**: an
  option that must be there (`--segments`, `--filler --words`, `--snap beats`, `--width 1080`, `--mute`,
  `--duration` on `export.py`), two tools that could both be meant (`overlay.py --video` and `insert.py`
  for "insert", `audio.py --voice` and `denoise.py` for "hiss", `fit.py --fade-in` and `render.py`),
  a request with no tool (`--brand`), and the rows a test or a measured miss depends on (filler, beats,
  `--jobs auto`, `--cache`, the "make it vertical" row, `fit.py --fade-in`, `export.py --duration`,
  `audio.py --mute`). 80 rows became 35. A request a model gets right from the tool's name ("reverse
  this clip") moved to `references/requests.md`, which now holds every request (102 rows), and
  SKILL.md names the moved tools in one line so none reads as missing.
- **The tool names stay in SKILL.md even where their rows went.** "If none of the 41 scripts exposes
  a feature, say so" is only safe when the model can see all 41 names; the table no longer lists
  them, so the paragraph above it does.
- **"Make it exactly 60 seconds" moved into the ask/assume line on duration**, which already said
  `--method trim` and `fit_method_required` and now names `fit.py`; the MCP list sentence moved to
  `references/flags.md`, which already had it; the timestamps reference row went (the Times line
  above the table points there).
- **The contract's `examples` read SKILL.md first, then `references/requests.md` for a tool SKILL.md's
  table does not name**, so every tool keeps at least one example and a tool SKILL.md names keeps
  exactly SKILL.md's rows. No line of shipped code was added (`skill_examples()`, net 0).
- **The ceiling came down with the file: 180 lines and 16,000 bytes** (it was 220 and 30,000; the
  file is now 175 lines and 14.8 KB). The table is the part that grows, and at the old ceiling the
  fix was merging rows into two-request lines, which is harder to pick a command from.
- **Not measured here.** Which rows a model needs was judged from the rule above, the routing tests
  and the measured stumbles in `docs/stumbles.jsonl`, not from a new model run: the benchmark (#677)
  and a first-try round need a model, and `tests/first_try.py` does not read SKILL.md (its agent
  sees only the tool names). If a benchmark after this shows a request routed worse, its row comes
  back.
- Tests: `test_skill_md_stays_within_the_agent_reading_budget` (tests/test_orchestration.py),
  `test_skill_md_stays_under_its_byte_budget`, `test_examples_are_parsed_from_skill_md_and_cover_every_tool`,
  `test_skill_md_routes_the_1_17_features` (tests/test_contract.py).
