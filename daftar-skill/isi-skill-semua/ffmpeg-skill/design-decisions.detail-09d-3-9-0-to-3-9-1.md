# Design decisions detail 09d — after 3.9.0–3.9.1: caches, VFR cut grid, hold/pad at start

Full text of the section(s) below. The summary and current status of each decision live
in `design-decisions.detail-09-3-8-21-to-3-9-3.md`; where a later section superseded an
entry here, that summary says so and wins. Each entry gives the behaviour, why it is
deliberate, where it lives in code and the test that pins it. Report one only if its
rationale no longer holds, and say which sentence is wrong. When a decision changes,
edit it here, in the file that holds it, and in the summary.

## After 3.9.0 — caches read in a dry run and stored after the inputs changed (#540)
- **A batch dry run serves a cache hit as the real run does, and its summary says those cuts apart.**
  A dry run without `--force` served an entry a real run had stored: its row (`cached: true`)
  carries that run's measured `cut_reencoded` and no `cut_possible_reencode_reason`, and the
  summary line counted those calls as planned re-encodes and pointed at the field the row lacks.
  Planning the item instead was tried and not kept: its last step meets the output the earlier run
  delivered and is refused `output_exists` without `--overwrite`. Which earlier deliveries a run may
  replace is known per process, so a real `--force` run is refused the same way. The real run serves
  the entry and never meets that refusal, so a planned row would show a failure the real run does
  not have. The dry run therefore reports what the real run does. The line counts the planned calls
  (`cut_possible_reencode_reason` on those rows) apart from the calls of rows a real run serves from
  the cache, as the run that stored them measured them. `cut_stream_copy` counts both, as a real
  run's does. Such a row's `verified` is the stored run's, not false: the contract's "false under
  --dry-run" now names that exception, and the contract's dry-run line for batch says that a served
  item runs no step. `render.py --dry-run` with `--cache` already did the same: a stage it would
  serve is listed in `cache.would_hit` and is not run, and `cache_lookup()` returns before it
  replays the stored result, so nothing a real run measured is shown as planned. Code:
  `batch.main()` (the summary). Test: `test_a_batch_dry_run_says_a_cached_row_s_cuts_apart_from_its_plans`.
- **A render stage is stored only under the key its inputs still have.** `sh()` made the stage's key
  before the child ran and stored the artifact under it after. A `--brand` logo or font, or any
  input file, changed in between was drawn and stored under the old file's key, and putting the old
  file back (a copy that keeps its mtime) served the new one. The key is now made again when the
  stage ends, from the same arguments, hashing the same files it hashed before the stage, so a file
  the stage itself writes beside its output does not count. When it differs, nothing is stored and a
  `cache_inputs_changed` skip names the stage; the next run makes it again. The check is the key
  at the stage's two ends: an input changed and put back before the stage ends, with the same
  fingerprint, is not seen (the child may have read the changed file). This is the rule
  `batch.py`'s `store()` follows since #537. Code: `render.sh()`, `cache_key(files=)`. Test:
  `test_a_render_stage_whose_brand_logo_changed_while_it_ran_is_not_cached` (a hook in
  `run_tool()` rewrites the logo before the real `overlay.py` child starts).
- **The sweep.** The caches that persist between runs are `batch.py`'s item cache and
  `render.py --cache`; both are now read in a dry run as the real run reads them, and both store
  under a key made after the work. Seen and not changed: `verify.py` and `proxy.py` keep no cache.
  The ASR model files under `~/.cache` are downloads, not stored results. The rest are memos that
  live for one process and store no artifact: `cut.py`'s keyframe landings and packet reads (keyed
  by path), the ffprobe banner, the owned-files snapshot, and the font and emoji lookups. A file
  replaced while one process runs is outside what they claim.

## After 3.9.1 — a variable-frame-rate cut lays its grid from its start; a hold or pad at the start keeps its last frame (#538)
Measured on `make_vfr_flash_beep()`'s clip (30 fps with two runs of six frames dropped, 27 fps on
average; flashes and beeps every second from 0.5 s) and `make_flash_beep()`'s constant 30 fps one,
FFmpeg 6.1.1 only; 7.1, 8.0.1 and 9.0.2 run the tests in CI. The two items "After 3.8.21" left
with their own cause.

- **A conform followed by an output-side seek lays its grid from the seek** (#538). `cut.py`'s
  re-encode (plain and `--accurate`, which a VFR source takes either way) seeks a margin of up to
  a second early and drops it with an output `-ss`, and `fit.py --method trim --from-center` does
  the same. The `fps` filter ahead of that seek laid its grid from the first decoded frame on a
  time base of one frame, so the seek landed between two slots and `-fps_mode cfr -r` rounded the
  picture again: every flash of the VFR clip came 24 ms after its beep at `cut.py --start 0.45`,
  33 ms at `--start 0.2`, and 24 ms (37 ms at `--duration 3`) through `fit.py --method trim
  --from-center`, against 18-19 ms for the uncut clip. `cfr_filter(meta, seek=m)` moves the
  picture so the seek is its 0, conforms it with `start_time=0` (a frame takes the slot its
  time rounds to and is shown until the next frame's slot; the last frame before the seek fills
  the slots up to the first one after it, the earlier ones are dropped), and moves it back on a
  microsecond time base, so the seek lands on a slot and slot k is the source's time start +
  k/27. That is the `fps` filter's rounding of timestamps, not a search for the nearest frame:
  cut at 2.2, inside a gap, slots 0-2 show the frame of 2.067 although 2.3 is nearer slot 2
  (measured with numbered frames, #549 review). From the cut: -13 ms at `--start 0.45` and `--from-center` 3.1, -4 ms at
  `--start 0.2`; `--start 1.45` and `2.2` (a whole second's margin, and a start inside a gap)
  measured -13 and -4 ms before and after. The frame counts are unchanged (96, 103, 69, 49, 84).
  The setpts after the conform leaves its frames no duration from FFmpeg 7.0; the encoder line's
  `-fps_mode cfr`, which cfr_args() always gives with this filter, sets each to one frame (by
  reading FFmpeg's sync code, not run here: CI runs it). A seek of 0 (a cut from the start, `fit.py
  --method trim` from the start) keeps the plain filter. Not changed: `fit.py --method trim
  --from-center --fps R` on a VFR source (24 ms at `--fps 27`, -8 at 24): its rate filter is the
  caller's and the encoder line carries no `-r`, so a setpts after it would leave FFmpeg 7+
  writing a rate it no longer knows; a constant-rate source's cut is not conformed and starts on
  the first frame at or after `--start` (17 ms on the 30 fps clip, decided in `cut_one()`).
  `cut.py --segments` conforms after its concat, from 0, and was already within half a frame.
  Code: `decision.cfr_filter()`, `cut.cut_one()`, `fit.main()`. Test:
  `test_a_variable_rate_cut_lays_its_grid_from_its_start`.
- **A VFR picture is conformed before a hold or a pad at its start, and the hold or padding is
  whole frames of the delivered rate** (#538). `tpad`'s start pad passes its input's end on
  without the pad, and an `fps` filter after it ended the picture at its last frame's start:
  `freeze.py --at 0 --hold 1` and `pad.py --start 1` wrote 134
  frames of the VFR clip's 135, the picture 37 ms short of its sound; a 30 fps clip through
  `tpad,fps=30` writes 149 of 150 the same way, but a constant-rate source is not conformed. A
  stop pad ends on its own clones and was not affected (`pad.py --end`, a hold at the end). The
  conform now comes first, `tpad` clones or pads `round(T * R)` frames of the delivered rate R
  (at least one for a hold), and the sound waits as long as they last (`n / R`, in samples), as a
  hold inside the clip does ("After 3.8.21"): 135 frames for `--hold 1` and `--start 1`, 122 for
  0.5 (14 frames, 0.519 s), 109 for `--hold 0.05`, every flash 18-19 ms after its beep. This
  changes one sentence "After 3.8.14": "`pad.py` conforms right after `tpad` ...: in front of it
  the padding was rounded to the 27 fps grid on top of the frames' own rounding (37 ms late)". The
  37 ms was against a sound delayed by `--start` itself; delayed by the padding's own frames the
  sound moves with the picture, and flash minus beep is the grid's 18-19 ms (it was 0 ms at
  `--start 0.5`, by the rounding, with the last frame lost). The conform is now ahead of the drawn
  chain, so a maskedmerge never meets it (#512's reason for keeping it inside). `--start 0.5` thus
  pads 0.519 s on the 27 fps output, as a constant-rate source pads whole frames of its own rate
  (`tpad_length`), with the same `notes` line. Code: `freeze.main()`, `pad.main()`. Tests:
  `test_a_variable_rate_hold_or_pad_at_the_start_keeps_every_frame`, the `pad` and `pad-colour`
  rows of `test_a_variable_rate_conform_keeps_each_picture_within_half_a_frame`.
- **Swept for the classes "a conform followed by an output-side seek" and "a conform after a
  filter that passes its input's end on early".** `python3 tests/sweep.py VFR --baseline CFR`
  printed no differing row, before and after (the defects are in the output, not in what a tool
  says). Every output-side `-ss` in `scripts/` was read: `cut.py` and `fit.py` are the two after
  a conform; `sync.py --trim-second` does not conform a VFR second file; `_smartcut.py` does not
  run on a VFR source (reason `vfr`). `tpad`'s start pad is used by `freeze.py`, `pad.py` and
  `sync.py`, which has no conform. Measured on both clips: `pad.py --end` and `--start --end`,
  `freeze.py` at the end, and `fit.py --method trim` from the start were already right.
