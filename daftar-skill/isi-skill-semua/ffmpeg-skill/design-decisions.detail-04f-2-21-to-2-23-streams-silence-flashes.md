# Design decisions detail — 2.21.1–2.23: early-ending streams, silence cut reporting, flashes and first-frame rows

Full entries moved verbatim from `design-decisions.detail-04-2-11-to-3-1-5.md`, which holds the short form. Each entry gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. When a decision changes, edit it here, in the file that holds it.

---

## 2.21.1 — a stream that ends early or decodes nothing fails the check


- **The streams check counts streams, compares where they end, and decodes both ends.** 2.18's
  `streams` step only asked whether a video and an audio stream were there. A report on X described
  a filename with a space that lost 40 s of sound with no error, and the container's length could
  not show that, because it is the longest stream's. `stream_lengths` compares where the picture and
  the sound end. It allows the gap the inputs already had (summed over join's clips) plus 0.25 s, so
  a source whose sound is shorter by design is not a failure. It compares ends, not lengths: a
  stream that only starts late is the start skew that cut.py reports in a note and does not fail
  (2.8.0). `decode` decodes the first and last second of every kept stream. A header can list a
  stream whose payload no decoder accepts, and only reading the payload shows that. The tail read
  starts 10 s earlier, because an MPEG-TS seek can land past the last keyframe. A length that cannot
  be read fails the step, as in 2.20. Code: `emit.stream_lengths_step()`, `emit.decode_step()`.
  Test: `test_a_damaged_ts_cut_names_the_stream_that_broke`, which writes three damaged files over
  a real cut's output (video removed, sound cut to 0.8 s, payload zeroed) and runs an undamaged
  control.
- **A TS stream copy that wrote no video is redone as a re-encode, not only reported.** The
  defect behind #367 is not random: the TS demuxer does not seek back to a keyframe as the MP4 one
  does, so a copy whose window holds no video keyframe writes no video packets, and ffmpeg exits
  0. The tool can tell which streams are missing and has a correct route, so it re-encodes that
  segment (`reencode_reason: stream_lost`), as it already does when a copy fails or lands past
  `--tolerance`. Test: the control in `test_a_damaged_ts_cut_names_the_stream_that_broke`, whose
  TS source has one keyframe at 0.
- **A printed command is quoted for a shell by an allow-list.** ffmpeg always receives an argv
  list (no shell, pinned by `test_every_tool_help_and_no_shell_paths`). The printed `commands`,
  though, are meant to be pasted and run again, and a deny-list of characters missed the backtick,
  a leading `#` and `~`, and `!`. Any argument outside `[A-Za-z0-9_@%+=:,./-]` is single-quoted now.
  Test: `test_printed_commands_run_unchanged_in_a_posix_shell`, which runs the quoted line in `sh`.

## 2.22 — silence.py says where it cut, and where to listen


- **A cut near sound is a warning, not a failed check.** `cut_points` measures the RMS 50 ms
  either side of every cut on the source, and `cut_warnings` lists those within 10 dB of
  `--threshold` (`CUT_SOUND_MARGIN_DB`). Room tone sits well below the threshold; a breath or a
  word's weak tail sits just under it. A level is not a judgement of speech: a quiet word and a
  loud breath can read the same, and a cut the user asked for at -25 dB is still what they asked
  for. So `verified` is unchanged, the warning says where to listen, and `removed_span_content`
  stays in `unverified`. Filler-word cuts sit in sound by design and are measured but not
  flagged. Code: `silence.cut_levels()`. Test:
  `test_silence_reports_the_level_at_every_cut_and_warns_near_speech`, where the default
  threshold cuts in digital silence (no warning) and -25 dB cuts into a -29 dB tail (a warning).
  The level is the loudest channel, not a mono mix (antiphase stereo would read as silence);
  `filler` is set per edge, so a filler merged into a silence leaves the silence's other edge
  checked; a decode that fails gives `cut_points: null` and `cut_levels_unmeasured`, never a
  silent reading. The `--timemap` file is checked up front (path, existing file) and written
  only after the cut: a map beside a refused or failed encode would describe media never made.
  Test: `test_silence_time_map_and_cut_levels_hold_at_the_edges`.
- **No second padding flag; `--margin` goes from 0.15 s to 0.2 s.** A request asked for
  100-300 ms of padding around cuts, with a safe default. `--margin` is that setting already, and
  `--speech-aware` keeps breaths inside a sentence. A `--padding` alias would be a second name for
  one setting in the contract and every surface that lists flags, so the docs point at `--margin`.
  The default moves to 0.2 s, still inside the asked range: weak word endings were the complaint,
  and 50 ms more air per side costs a little tightness, which `--margin 0.15` gives back. A
  template that sets its own margin (`templates/podcast.json`, 0.15) keeps it. Test: the default
  check in `test_silence_reports_the_level_at_every_cut_and_warns_near_speech`.
- **`--timemap` is an artifact, like `--edl`.** It is written beside the cut and not under
  `--dry-run`. Its output times are the sums of the ranges the render holds: with a picture, each
  kept range with its bounds moved to the nearest frame time (the bounds the re-cut is given,
  #409), with sound alone the kept range as asked. Tests:
  `test_silence_writes_a_map_from_source_to_output_times`,
  `test_silence_keeps_sync_and_its_time_map_over_many_ranges`.

## 2.23 — check.py --content's flashes and first-frame rows


- **A flash is one frame unlike both neighbours that match each other, and it only WARNs.** The
  rule is a step of at least 12/255 mean luma into the frame and out of it (on 64x36 grey
  frames, where moving footage stays at a few units and a cut moves tens), with the frames on
  either side within a quarter of the smaller step of each other. The return test is what
  separates a flash from fast motion: a whip pan steps as far on every frame, but its frames
  never come back, and with the test switched off it reported 58 flashes in 6 s. A hard cut steps once,
  and a cut away and back holds more than one frame; neither is a flash. A camera flash in the
  footage or a deliberate strobe is real, which is why the row never FAILs and its fix says
  so. Code: `_common.probe.detect_flashes()`. Test:
  `test_check_content_flashes_and_first_frame_rows`.
- **The flash pass reduces each frame to three numbers inside ffmpeg.** `tblend` gives
  |f[n] - f[n-1]|; two `tmix` branches with weights -1 0 1 and 1 0 -1 give the two clipped
  halves of f[n] - f[n-2], whose sum is its absolute value; each is averaged to one 16-bit
  pixel. Piping the frames themselves through Python would cost memory in proportion to the
  running time; this costs 6 bytes a frame. It is a separate video-only pass, because its
  output is raw data on stdout while the main pass is parsed from stderr. Raw frames carry no
  timestamps, so a flash is found by frame index; its time is that frame's own presentation
  time, read from the stream's packet timestamps (sorted, the hidden pre-roll before the
  stream's start dropped; no decode), measured from the container start as `look.py --at`
  seeks, so a timestamp gap before the flash is counted. Without timestamps it is index /
  average rate plus the video's lead, marked `~`, and `frame N` without a rate either. A video
  that decodes no frame, or a flash pass that fails, is "could not measure", not 0 flashes.
  Attached pictures (cover art) are skipped (`V`, not `v`), as probe skips them.
- **`first frame` and `flashes` are `kind: judgement`.** Neither has a mechanical fix: a fade
  from black or a strobe can be the edit. A first frame that does not decode is a WARN
  ("could not measure"), not a missing row.
- **A flat first frame WARNs; a dark one does not by itself.** Flat means a luma spread under
  4/255 at 64x36: a black lead-in, a solid colour. Darkness alone is not the test, because a
  dark shot is still a picture. A fade from black is often the edit, so the row is a WARN whose
  fix starts with "a fade from black is a choice", for the destinations where autoplay or the
  preview shows frame 0. Code: `_common.probe.first_frame_stats()`. Same test.
