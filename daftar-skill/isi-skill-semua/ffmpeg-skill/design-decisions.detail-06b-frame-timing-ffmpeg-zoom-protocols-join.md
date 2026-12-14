# Design decisions detail — Frame timing, untested FFmpeg, timed zoom, protocol roots, join default

Full entries; `design-decisions.detail-06-compare-and-3-3-to-3-8-7.md` holds the short current form. Each entry gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. When a decision changes, edit it here, in the file that holds it.

## After 4.13.0 — dropped and repeated frames in `check.py --content` (#574)

- **Held to the file's own median step, not its stated rate.** A file with dropped frames states
  an average rate that the gap has already lowered: an MP4 of 100 frames at 25 fps with 5 dropped
  says `avg_frame_rate` 95/4, and `probe` then suspects a variable rate. Grading only constant-rate
  files would skip exactly the files the row is for. The median step is the same 40 ms in both.
  Code: `check.frame_timing_row()`. Test:
  `test_check_content_frame_timing_finds_dropped_and_repeated_frames_574`.
- **A gap is a WARN, a repeated time a FAIL.** A step over 1.5 median steps is round(step /
  median) - 1 missing frames. A phone lowers its rate in low light on purpose and that reads the
  same, so a gap never fails a delivery template's check. Two frames at one time are never right.
- **From packets, no decode.** `presentation_times()` (the times `--expect-changed` uses) is one
  ffprobe pass over the packets, so the row costs no decode of the picture.
- **`batch.py`'s per-item table is not changed here.** #574 also asked for the row there; this
  change adds it to `check.py` only.

## After 4.14.0 — an FFmpeg the test suite does not run is said, not refused (#556)

- **Whole majors, 6 to 9.** `runner.TESTED_FFMPEG_MAJORS` is the range of majors CI installs (Ubuntu
  apt 6.1, Debian 7.1, Homebrew 8.x, gyan.dev 9.0). Exact minors would warn on 8.0.2 against CI's
  8.0.1, which the suite protects no less; the defects seen on one version so far were one major's
  behaviour. A test reads the versions out of `.github/workflows/ci.yml` so the two cannot drift.
  Test: `test_a_build_outside_the_tested_majors_is_said_once_and_the_run_goes_on_556`.
- **A warning, once per run, at the first ffmpeg/ffprobe lookup.** `runner.require_tool()` already
  reads the version there for the 6.1 floor; `_report_untested_build()` adds
  `ffmpeg_version_untested` {version, build, tested} the first time and not again. Nothing is
  refused: the build works as well as it did, the result only says the suite has not seen it.
- **A git or vendor build is its own case (`build: git`).** Its libavutil major names the FFmpeg
  major but not the release, so it is neither "tested" nor "untested"; it is reported as a build
  the suite cannot be matched to. An unreadable version is `build: unknown`.
- **doctor says the same** (`ffmpeg_tested`, and a warning line on stderr), from the same
  `runner.tested_build()`.
- **SKILL.md is not changed.** It is at its byte budget, and the warning reaches a caller in every
  result; README names the doctor field.

## After 4.14.0 — a timed zoom on video (#647)

- **Options on `fit.py`, not a new tool.** The project is reducing its tool count (#633, #683),
  and `fit.py` already shapes the delivered frame (reframe, rotate, fades) and has the anchor a
  zoom needs. The flags take `insert.py`'s words (`--zoom in|out`, `--zoom-amount`, default 1.3)
  plus `--zoom-start` and `--zoom-duration`; `--crop-x`/`--crop-y` are the anchor, with the
  meaning they have for a crop (0 keeps the left/top edge, 0.5 the centre), and with `--fit crop`
  the one anchor places both. Code: `fit.main()`. Test:
  `FitZoomTests.test_fit_zoom_out_moves_toward_the_anchor_647`.
- **A per-frame `scale` and a `crop` back, not `zoompan`.** Measured on a 6 s 30 fps clip of
  180 frames (FFmpeg 6.1.1): `zoompan` with `d=1` wrote the 180 frames at its default 25 fps, a
  7.2 s picture, and with `d=125` each input frame became 125 (stopped at 20 s, 500 frames for 4
  of the source's); it makes its own frames and timestamps.
  `scale=eval=frame:flags=lanczos` to the zoomed size and `crop` to the frame wrote 180 frames at
  30 fps in 6.0 s, each at the source's timestamp. `crop` reads `in_w` once, from the first
  frame, so the offsets are written as the same expression of `t` the scale uses; the zoomed
  sides grow in steps of 4 px and the offset is kept even (4:2:0), so a centred move stays
  centred. Code: `fit.zoom_filters()`. Test:
  `FitZoomTests.test_fit_zoom_pushes_in_over_its_window_and_keeps_every_frame_647`.
- **Linear, the start zoom before the move and the end zoom held after it**, in output seconds
  (after a `--method trim` the graph's clock is offset by the output-side seek, which the
  expression subtracts). No easing: the issue did not need one. It is drawn on the delivered
  frame, after the reframe and before the fades; with no reframe a non-square-pixel source is
  made square first, as for every tool that scales. Test:
  `FitZoomTests.test_fit_zoom_after_a_trim_is_not_measured_against_the_source_647`.
- **The zoom adds no detail.** The zoomed frame is the delivered frame upscaled once with
  lanczos; scaling up further first (what `insert.py` does for `zoompan`, which samples whole
  pixels) adds no information to a frame of video. Detail at 1.5x needs a source with 1.5x the
  delivered frame's pixels, reframed by another run.
- **`zoom.check` is measured, or says it is not.** It compares the output's packet times
  (`presentation_times()`) with the source's: count, timestamps within half a frame, length
  within a frame, and rate. When the run also trims, retimes, conforms a variable rate or takes
  `--fps`, the source's frames are not the output's, and the check is `measured: false` with the
  reason, never a pass. Code: `fit.check_zoom()`.
- **Refused as kind input:** `--zoom-amount` of 1 or less, or one that scales the frame past
  16384 px on a side (the whole zoomed frame is scaled), a start at or past the output's end,
  a move that ends past it (half a frame of slack), a zero duration, `--zoom-*` without
  `--zoom`, and `--zoom` on a still (`insert.py --zoom` animates one). Test:
  `FitZoomTests.test_fit_zoom_refuses_a_move_it_cannot_make_647`.

## After 4.14.0 — a protocol allow-list on every input and FFMPEG_SKILL_ROOTS (#572)

- **Every input of every ffmpeg and ffprobe command carries `-protocol_whitelist file`.** It is
  a second guard behind the URL and playlist refusals (`_refuse_url_media()`,
  `_refuse_playlist()`): those decide by the name and the first bytes the skill can see,
  and a demuxer can still find a name inside a file. The list is added where the input names are
  already guarded, `runner.guard_input_names()` (which `run()`, `run_analysis()` and the frame
  readers apply), and `runner.guard_input_protocols()` is applied directly by the short probes
  that start their own process (`runner._ffprobe()`, the two stream checks inside `runner`,
  `_review.py`); `pacing.py` no longer passes its own. It goes first among that input's own
  options (after the leading `-hide_banner`/`-loglevel`/`-nostdin`/`-y`), so an option such as
  `-ss`, `-f wav` or `-c:v libvpx-vp9` stays right before its `-i`. `file` alone is what the
  skill's own commands need, measured: the whole suite (`tests/run_parallel.py`, 2021 tests:
  concat lists, image sequences, `-f lavfi` inputs, two-pass and multi-part cuts) ran with it,
  no ffmpeg reported "not on whitelist", and the only failures were tests that pinned an argv
  without it. `-f lavfi` takes it
  and ignores it; a concat list's entries and an image sequence's frames are opened through the
  input's own list. What it changes was measured on FFmpeg 6.1.1: a demuxer opened from a local
  file already inherits `file,crypto,data`, so the allow-list takes away `data:` and `crypto:`
  (an `-f concat` list with a `data:` entry is read without it and refused with it), and keeps the
  network protocols out whatever a later FFmpeg's default is. It does not stop a demuxer from
  reading another *local* file; that is what the playlist refusal is for. Not built here: the
  AVI/GAB2 case named in #572 (a playlist inside an AVI subtitle stream; FFmpeg's own avidec
  limits GAB2 to SRT and ASS, which was not measured), and an HLS playlist behind an ID3 tag
  (6.1 already refuses to probe HLS under a name that is not `.m3u8`: "Not detecting m3u8/hls
  with non standard extension"). Tests: `test_every_executed_ffmpeg_and_ffprobe_input_carries_the_protocol_whitelist`
  (stand-ins for ffmpeg and ffprobe on PATH log each process a tool starts),
  `test_a_file_a_demuxer_opens_from_inside_a_local_input_is_kept_to_the_file_protocol`.
- **`FFMPEG_SKILL_ROOTS` bounds every input and output to named directories, and is off by
  default.** Unset, nothing changes. Set (absolute directories, `os.pathsep`-separated), a path
  that does not resolve under one of them after `os.path.realpath()` is refused, `kind: input`,
  `error.reason: path_outside_roots`, details `{path, resolved, roots, ignored}`, before ffmpeg
  runs, dry runs included. An entry that is not absolute allows nothing and is listed in
  `ignored`, so a mistake narrows what is allowed instead of widening it. One check,
  `runner.refuse_outside_roots()`, is called where the path guards already are: every input and
  the output of an ffmpeg/ffprobe command (`_refuse_url_media()`), every output a tool writes
  itself (`_check_output_path()`, `refuse_existing_outputs()`, so side files, plans and
  `place_output()` deliveries too), every caller file read as text or JSON (`read_text_or_die()`,
  `read_json()`: projects, recipes, brands, subtitles, word lists), every concat-list entry
  (`decision.concat_list_line()`), `color.py --lut`, and the directories and files an
  orchestrator writes itself (`render.py --work`, `--cache`, `--audit-log`; `batch.py`'s
  `output_dir` and `--work`). Children started by `render.py`,
  `batch.py` and `verify.py` inherit the variable and check their own paths. **The system temp
  directory is always allowed**: the tools write their intermediates there and hand them to
  child tools, which cannot tell those from a caller's paths; a caller's file in the temp
  directory is therefore allowed too. Reading the skill's own `templates/` is allowed; writing
  there is not. `verify.py` runs its steps as tools, so a step refused this way is reported as
  that step's failure (`kind: verification`), as any failed step is. A font (`--font-file`, `--fonts-dir`, or one fontconfig finds) is not
  checked, because it is usually a system file outside any media folder. A symlink swapped after
  the check is outside what one check can close. Tests:
  `test_ffmpeg_skill_roots_keeps_every_input_and_output_under_the_named_directories` (every tool
  in `tests/sweep.py`'s table, plus `join`, `render` (an output and a `--work` outside), `batch` (an `output_dir` outside), `sequence` and a `--plan`).

## After 4.17.0 — join.py joins without a crossfade by default (#681)

- **`join.py`'s default is `--transition none`: "join these" is the clips' summed length.** It was
  `--transition fade --duration 0.5`, so a request to join, stitch or put one clip after another
  came out 0.5 s shorter per boundary with the clips blended across each cut, and a caller that
  read `expected_duration` read the shortened length back as what was asked. In the 24-request
  benchmark behind #681 one small model reported `join_mixed` done on a short file for this reason
  (one run: a pointer, not a rate). A crossfade is a creative choice the caller names
  (`--transition fade`, `dissolve`, `fadeblack`, ...), as the skill's boundary says it should be;
  the default no longer makes it for them.
- **It changes what an existing call writes, and that was decided, not slipped in.** The issue
  offered keeping the default and splitting the routing (no behaviour change); the owner chose
  the change on 2026-11-27. The changelog says it under `### Changed` with the way back
  (`--transition fade`), and `docs/contract.md`'s 4.x promise names it as the one owner's exception
  to "behaviour changes only to fix a defect or track an FFmpeg change".
- **`--duration` with no transition is refused, not ignored.** Its default is no longer 0.5 but
  unset (0.5 s when a transition is named). Without `--transition` it used to be the crossfade's
  length, so a caller that wrote `join.py a b --duration 1` meant a fade; after the change it would
  have joined end to end with `verified: true`. With `--transition none` it was already ignored.
  Both are a `kind: input` refusal whose hint names `--transition fade`.
- **Callers inside the repository keep their output.** `render.py` reads its project's
  `transition` (a 0.5 s fade unless the project says otherwise) and always
  passed `--transition` to join.py by name; it now passes `--duration` only with a transition. The
  timeline export (`_common/timeline.py`) reads the same project default. Every demo
  (`demos/build.py`, `demos/showcase.py`, `demos/pages_videos.py`) already names its transition.
- Code: `join.main()` (the two `add_argument` calls and the refusal after `apply_common`),
  `render.py`'s join stage. Test: `test_join_default_is_end_to_end_and_a_crossfade_is_asked_for`
  (tests/test_editing.py): two clips of 2 s and 3 s joined with no flag are 5 s, `expected_duration`
  5.0 and `transition_frames` 0; `--transition fade` is 4.5 s; `--duration` alone and with
  `--transition none` are refused.
