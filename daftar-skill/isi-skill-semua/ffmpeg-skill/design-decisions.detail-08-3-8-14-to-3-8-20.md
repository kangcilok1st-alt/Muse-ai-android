# Design decisions detail 08 — after 3.8.14 to 3.8.20

Decisions that look like bugs but are deliberate. This file is the index; full
rationale, measurements, code locations and pinning tests are in the detail files
at the end — open the matching one before reporting or changing a decision.
Report one only if its rationale no longer holds, saying which sentence is wrong.
When a decision changes, edit its detail file and this line.

## Odd positions, the CFR conform and the timeline's aspect (after 3.8.14, #512, #506)

- A VFR source is conformed by the `fps` filter in the picture's graph, not by the
  encoder line alone (`-fps_mode cfr -r` stays, then moves no frame): the encoder
  conform let flashes land 18/56 ms after their beeps and lengthened the picture
  74 ms; the filter keeps each picture within half a frame. Placement: last in a
  plain `-vf`; first in a drawn/blur-pad graph and in a `-filter_complex` graph
  that composites without moving time (`overlay`, `redact`, `broll`, `graphics`,
  `caption` emoji, `color --keep-alpha`) — after `overlay`/`maskedmerge` it lost
  the last frame. `fit.py` conforms after retiming; `pad.py` after `tpad` here,
  ahead of it since 3.9.0 (#538). `cfr_at_input()` raises if such a graph does not
  read the main picture exactly once. Time-moving graphs close on the delivered
  rate (`speedramp.py`, in-clip `freeze.py`) or conform after their concat
  (`cut.py --segments`). `speedramp.py` gives each segment the frames between its
  retimed ends on the whole output's grid, separate picture/sound concats,
  timestamps rebuilt from frame count; a segment wholly in a VFR gap stays empty.
  The rate is `cfr_args()`'s own (`29.97` stays); named `--fps`, social `-r 30`,
  youtube divided rate and `fit.py --method speed` use the same filter. `grid.py`/
  `join.py` were already right. Leftovers named here (speedramp sound 21 ms early,
  freeze-in-gap early, reverse VFR 0.19 s late) were changed after 3.8.20 (#523).
- A VFR hold is counted at the rate its frames are cloned at: `freeze.py --hold` was
  counted in average-rate frames while `tpad` cloned at the nominal rate (1 s held
  0.9 s of picture, 1 s of padded sound); after 3.8.20 an in-clip hold clones
  delivered-rate frames and is counted in those (#523).
- An `overlay.py` layer lands at its position in luma; the 4:2:0 chroma sample
  on an odd edge is half mixed (no exact answer, as `redact.py`): odd x/y gets a
  transparent column/row (RGBA `--image`, 4:4:4 `--video`) and overlays at the
  even position before it, instead of `overlay` flooring it. `--text` was exact;
  a sizeless dry run plans old expressions; the pad never resizes (`iw`/`ih`); a
  non-square-pixel `--image` is made square at display aspect first (#411).
- `fit.py --fit crop` keeps its offset even by widening the scaled frame, not
  `crop=exact=1` (chroma half a sample off luma): margins rounded up to a multiple
  of 4, offset computed in the tool — 0, 0.5, 1 land on edge/centre exactly, other
  anchors on the nearest even offset, with a `notes` line (asked vs applied).
  Sizeless dry run: old expressions. `straighten.py --fit crop`'s rule (A235).
- A one-clip `--export-timeline` sequence takes the `fit` object first, by the
  render's `setdefault` rule (frame fills only what `fit` lacks); a `fit.aspect`/
  `fit.fit` fit.py would refuse is refused under its own name. Several clips are
  sized from the frame before the join is reframed; of the three multi-clip render
  gaps named here, the first and third were closed after 3.9.1 (#526).

## Shared code and the MCP server (after 3.8.16, #465; colour after 3.8.19, #535)

- `probe()` refuses an image-named file ffmpeg cannot decode as one (A184): a
  still (image2/`*_pipe`) with no frame size is `kind: input`,
  `reason: still_unreadable`; a no-size stream in a video container is not
  refused there. `sequence.py`'s later frames are checked since 3.8.18 (below).
- A sibling script past its outer ceiling gets SIGTERM, killed only if still
  running 15 s later (`STOP_GRACE`, A183), so its handler stops its ffmpeg, removes
  the partial output and releases the lock; document `kind: timeout`, exit 124,
  "stopped" or "killed". `verify.py`'s step `--timeout` and a signal to
  `verify.py` stop the running step the same way (`stop_children()`). A signal
  during lock making/removal or a child's start is handled when that step ends
  (`runner._signals_held()`). On Windows no handler can run: the tree is killed
  with `taskkill.exe /T /F` (`terminate_tree()`), no cleanup, lock left for stale
  takeover, partial output left under the final name; without taskkill (or it
  fails/>30 s) only the tool dies and its ffmpeg can run on. That branch runs
  on Windows CI only.
- A colour name is checked against ffmpeg's `-colors` table (same 6.1–8) plus
  `random`/`bikeshed` (A189); the test compares it with the installed ffmpeg, so a
  later name fails the test, not the user. Six/eight hex digits are a colour
  whatever the first digit, bare or `0x`/`#`, optional `@`alpha 0–1; seven are
  refused (#535: `0B1D2A`/`101418` were refused, `FF6A00` passed; prefixed
  seven-digit passed then failed in ffmpeg). Nothing else passes
  (`0B1D2A,drawtext=...` is `kind: input`) — the check is the graph guard.
  `waveform.py` reads a brand colour via `color_hex()` like `caption.py`/
  `graphics.py`; a name/eight-digit brand colour is refused there, CLI flags take
  any `validate_color()` colour.
- Still inputs with a `%` in the name are guarded so image2 never reads them as a
  sequence (`st%d.png` opened `st1.png`): `run()`/`run_analysis()`, its ffprobe
  checks and the `_common.alpha`/`_common.probe` readers (`guard_input_formats()`,
  A7); an own `-pattern_type`/`-f` is left alone. Guard was `-pattern_type none`;
  since #558 `-f image2 -pattern_type none`. RIFF/WAVE is read as WAV (#518:
  FFmpeg 9.0.2 can misidentify PCM as MPEG-TS) in probes/edits/measurements;
  explicit format wins.
- Two paths are one file when they resolve alike or are the same file (device +
  inode, A5): a hard link to the input, or its name in another case, is refused
  as output. Same comparison for side-file guards, `silence.py --timemap`/`--plan`;
  `caption.py` refuses `-o` = input before writing sidecars. Case-insensitive
  volume not measured here (macOS/Windows CI have one).
- A stale output lock is taken over inside a section the OS holds (A186):
  `<lock>.takeover` under `flock`/`msvcrt.locking`, re-judged inside, removed only
  if still stale, own lock created before leaving; no section in 2 s
  (`SECTION_WAIT`) is `output_locked`, `why: takeover_in_progress`. Own-lock
  removal also happens inside the section (POSIX: only while the name is still its
  file). The kernel releases the section when the holder ends, killed included,
  so a paused holder keeps others out — the earlier 60 s existence-file scheme let
  both runs hold one lock. The section file's name means nothing (Windows: holder
  closes first, failed removal leaves the empty file). No OS lock available: no
  weaker scheme, `why: takeover_unavailable`, delete by hand. The lock appears
  with pid/deadline already in it (hard-linked from an own file; empty-first where
  no hard link can be made). On Windows an exited process is dead even with a
  handle open. Not measured here: Windows branch, filesystem without `flock`.
- `batch.py` removes the directories it created when no item started (A187) — a
  refusal before the first item or an empty glob leaves no `out/`/`out/.work`;
  once an item has started they stay. `verify.py` makes a new `--out` before its
  `--report` guard and removes it, with parents it made, if that guard refuses.
- A plan does not record `--json-brief`, and executing a plan drops it (A181):
  `render.py` runs the planned tool with `--json` and needs the full `commands`.
  A plan written by 3.8.11 or earlier with the flag still runs.
- `render.py` reads a stage's commands from its stderr (the `[dry-run]` lines
  included) and joins a command whose quoted argument holds a line break (A4).
- A failed MCP call carries its failure document in `content` too (A22), as the
  last text block after the `<tool> failed (exit N)` lines: the server negotiates
  protocol 2024-11-05, which has no `structuredContent`; `structuredContent` stays.
- The MCP server runs `tools/call` on one worker thread, in order (A24): the read
  loop answers `ping`/`tools/list`/prompts meanwhile; `notifications/cancelled`
  (JSON-RPC 2.0 notification only) SIGTERMs the named call, no response sent, a
  queued cancelled call never starts, and the next call waits for the stop
  (Windows taskkill up to 35 s; if it fails the ffmpeg can run on beside it). Tool
  specs are built once under a lock (building swaps `parse_args`/`sys.argv`);
  every response, `-32700` included, goes through one writer lock.
- The `hdr` prompt's `strip_dovi` picks the recipe (A23): `true`/`1`/`yes` gives
  `color.py --strip-dovi`, `false`/`0`/`no`/nothing `--to-sdr`, anything else is a
  JSON-RPC error naming it.
- Cutting a word wider than the line takes time linear in its length (A11):
  `_slice_atom()` measures only up to the first too-wide prefix and cuts the same
  pieces (compared on 20000 random strings); a 4 KB hyphenated cue no longer runs
  for minutes where `--timeout` does not reach.

## Leftovers of the old grouped issues (after 3.8.17, #510)

- A still given where a clip is taken is shown for as long as the clip would be:
  `-loop 1` with a bounding `-t` (grid length; broll cutaway two loop frames past
  the trim on the loop's 25 fps), a still grid cell does not choose the grid's
  length, an all-stills grid is refused (`kind: input`, naming `insert.py`),
  broll's B-length check skips a still, a still-first grid is named `.mp4`. Still
  is `probe._is_still()` — a GIF is a clip. A still main picture under a looped
  `--image` is one picture out (`overlay` `shortest=1`). Since decided: `cut.py`
  refuses a still since #531, `join.py` since after 3.9.2; a render clip's still
  is still cut to one frame, then refused by the join's transition.
- A named font file is refused when missing or not a font (`--font-file`,
  brand `font_file` where text is drawn; `--mode mux` draws nothing): drawtext/
  libass otherwise substitute a default and exit 0, `substituted: false`. Magic
  bytes, not extension; `.dfont`/gzipped PCF pass by name.
- A brand key no tool reads is refused (`kind: input`, nearest key) in every
  block (top, `colors`, `caption`, `styles`, `styles.caption`), as `render.py`
  refuses unknown project keys. `colors.accent` is accepted unused; `loudness`
  (in the example until 3.8.8) gets a note, not a refusal.
- `report.py --pack` takes only the `render.py --template all` table: five
  columns in order, its delimiter row, every later line a five-cell row (empty
  cells still a row); a later table ends the pack.
- A silent output's loudness step is pinned by a test: not ok,
  `reason: not_measured: ...`, no `lufs` (since 3.6.7). No real input reaches it —
  a silent/too-short input is refused before the encode — so the test replaces
  only the output's measurement, in a child process.
- The seven items left for a product decision here (render filter check, look.py
  HDR, cut dry run, four #429 items) were all decided after 3.8.20, below.

## Side inputs as outputs, blur chroma, sequence frames (after 3.8.18, #522, #527, #529)

- An output named like a file the run reads but does not hand to ffmpeg as `-i`
  is refused (#522), `kind: input`, `reason: output_is_input`, before anything is
  written, dry run too (`refuse_output_is_input()`): `sync.py` REF, `cut.py
  --snap-source`, `metadata.py --chapters`, `graphics.py`/`overlay.py`
  `--brand`/`--font-file` (a brand's `font_file` too), `silence.py --words`/
  `--filler-words`, `join.py --list`; already refused then: `caption.py` cue/SRT/
  ASS/brand, `audio.py` side inputs, `waveform.py --srt`/`--text`,
  `render.py --template` side files, `sync.py --replace-audio`. A LUT is not
  replaced — both routes fail `kind: ffmpeg`, LUT unchanged. Not measured: other
  case on a case-insensitive volume when the output does not exist yet.
- A side file is never written over a file a brand file names (review of #534):
  `graphics.py --write-ass`, `caption.py --write-srt`/`--write-ass` and
  `render.py --template --write-project` guard against the brand's `font_file` and
  `logo` (render: every file the project reads), and `load_brand()` adds both to
  the files a `--plan` binds. The sweep of every side output against every side
  input found the other guards holding.
- `verify.py` never replaces a cue file without `--overwrite` (#522): an existing
  `<stem>_cues.txt` stays, the caption step fails `output_exists`, other steps
  run; a link/folder there is never written through. A `--report` naming a step
  output is refused first, `reason: output_path_taken`.
- A blur's chroma radius is evaluated by boxblur on the chroma planes (#527,
  `boxblur_chroma_radius()`): expression on `cw`/`ch`, radius asked (pad: luma
  one; redact: half, ≥1) capped at `floor((min(cw, ch) - 1) / 2)` or 0; large
  frames unchanged. FFmpeg 7.1 not verified here.
- `fit.py --smooth interpolate` makes its frames at `--fps` when given (#527:
  232 distinct pictures of 240 in a 2x slow motion to 60, not 117); `--smooth
  blend` is unchanged (one new picture per gap at any rate). A VFR source whose
  speed change puts the picture on the grid now says so, as a conformed one does.
- `sequence.py` decodes every frame before the encode, refusing an undecodable
  one (#529, `still_unreadable`, frames named): one ffprobe over the concat list,
  dry run too. If ffprobe fails/reads nothing, no frame is called bad — a note
  says unchecked and the encode runs.
- Checked and not changed: `speedramp.py` with a sound sample rate reading 0 is
  unreachable (the sound does not decode, the run fails in ffmpeg); a `verify.py`
  caption step stopped at `--timeout` leaves its `.srt`/`.ass` — deliverables, not
  partial files; the colour table is compared with the installed ffmpeg's
  `-colors` on every CI job (6.1, 7.1, 8.x, 9.x).

## The decided items of #510 (after 3.8.20, with the #537 reviews)

- A real `render.py` run checks every stage's filters/encoders before the first
  stage by running its own dry run (`refuse_missing_components_first()`): only a
  `filter_missing`/`encoder_missing` refusal carries over (same kind, message,
  `reason`, `details`, hint, `stage`; empty `commands`); any other dry-run outcome
  is left to the real run (dry runs plan on stubs and refuse cases real runs
  complete). About 1 s against a 59–78 s render; a measuring project measures
  twice; a filter chosen on a pending intermediate is still found at its stage; a
  `--template all` pack checks per destination. `waveform.py --title`/`--srt`/
  `--text` likewise. Not changed: `batch.py` recipe steps (a `project` recipe
  checks itself), `export.py --normalize`, `report.py` contact-sheet failure.
- `look.py` on HDR without zscale is refused, dry and real (`filter_missing`):
  other PQ/HLG readers are GPU filters needing an unset-up device; HDR frames as
  they are would show wrong colours. `report.py` records the refusal.
- `cut.py --dry-run` reads no packets for a single segment and says what a real
  run may still change: planned `mode: copy` names in `possible_reencode_reason`
  what would make it `hybrid` — `tolerance` (video/audio-only copy judged by
  written length; not `--tolerance -1`, not a keyframe-snapped `--segments` part,
  whose dry run does read packets), `copy_failed`, `stream_lost`,
  `concat_fallback` on a `--segments` join; `mode: smart` names `smart_fallback`.
  A `notes` line says the same; `[]` in a real run / already-re-encoding plan.
  `batch.py --dry-run` counts these in `cut_stream_copy`, rows carry
  `cut_possible_reencode_reason`. Not changed: `color.py --retag --dry-run`.
- A batch step that writes without naming `{out}` stops the batch (#429 item 1):
  the step document's `output` is the rule — naming neither `{out}` nor own `-o`
  and reporting an output is refused (`step_writes_without_out`, `details.file`),
  no later item starts (`skipped: "recipe_refused"`), a real run's written file
  stays put. Own `-o` is exempt. A pre-check cache entry is not served for such a
  recipe (`output_checked`, `entry_predates_output_check`); all-`{out}` recipes
  keep their entries.
- `render.py` delivers its captions SRT as `<output>.srt` (#429 item 2), guarded
  before the first stage, placed under the output lock; withheld
  (`caption_srt_not_delivered`) if the export `trimmed` or delivery is >0.25 s
  shorter (`timeline_changed`), or from `--cache` (`cached`). Caller `srt`/`ass`
  not copied. In a batch, a pre-last step's side file is named in a
  `batch_side_file_not_delivered` skip; only the last step's land. A side delivery
  is never the stopped run's `output` (`mark_delivered(side=True)`).
- A side input built from `{in}` is keyed per item (#429 item 3): the first
  step's `{in}`-derived path is keyed by content (none: old key kept); a later
  step's `{in}` cannot be keyed, so the item is never cached
  (`cache_miss: side_input_unresolved`). `render.py --cache` likewise keys a
  brand's logo/font, not only its bytes. #537 extensions: `FILE:SUFFIX`
  (`--srt FILE:LANG`) keyed by FILE; a batch step's brand assets keyed
  (`decision.brand_asset_files()`, shared with render); the key is remade before
  storing — edited mid-run, nothing is stored (`batch_cache_inputs_changed`).
- An interrupted render/batch says what it kept (#429 item 4): a stage writing
  outside the work directory has its destination's identity (size, `mtime_ns`,
  inode) recorded first (`watch_destination()`); after a stop a different file
  there is this run's, kept and unverified, the caller's own file not claimed.
  Work-directory files are not listed as on disk; a batch row stopped in its last
  step (`project` items included) carries `kept`; render watches the delivery
  even when `--work` holds it. A second signal during the stop is ignored
  (`runner._on_signal()`; batch likewise, first signal's report/exit kept), so no
  lock/`.takeover` is left; killed outright still leaves a stale lock. Not
  changed: `verify.py`'s stop untried; `multicam.py`/`sequence.py` partial output
  removed by `run()`. `verify.py`/`multicam.py` use the runner handler; MCP none.
- The flags a parent adds go before a `--` (`runner.with_flags()`, #537 review):
  the up-front dry-run check, batch steps, `render.py`'s executed plan and the MCP
  server's raw `argv` all use it — appended after `--` they were positionals and
  the check was silently skipped.

## Detail Files

- `design-decisions.detail-08a-3-8-14.md` — 3.8.14 in full: CFR conform, VFR
  hold, overlay odd positions, fit-crop offsets, one-clip timeline fit. Open
  before touching conform/placement code.
- `design-decisions.detail-08b-3-8-16.md` — 3.8.16 in full: probe refusal,
  stopping children, colour, `%`-still/RIFF guards, same-file, lock takeover,
  cleanup, plans, MCP, word slicing. Open before touching `_common`/MCP code.
- `design-decisions.detail-08c-3-8-17-to-3-8-18.md` — 3.8.17–3.8.18 in full:
  still-as-clip, font/brand refusals, report pack, side-input outputs, verify
  cue file, blur chroma, sequence frames. Open before touching those guards.
- `design-decisions.detail-08d-3-8-19-to-3-8-20.md` — 3.8.19–3.8.20 in full:
  digit-first colour, render preflight, look HDR, cut dry-run reasons, four #429
  items, both #537 reviews. Open before touching render/batch/cut planning,
  caching or interruption reporting.

Read a detail file with `muse.read` when its decision is the one in question.
