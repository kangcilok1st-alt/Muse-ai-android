# Design decisions detail — Outputs, batch, failures — 3.1.8

Full entries from `design-decisions.detail-05-3-1-5-to-3-3.md`: behaviour, rationale,
code and the test that pins each. Report one only if its rationale no longer holds, and
say which sentence is wrong. When a decision changes, edit it here.

## 3.1.8 — earlier fixes, where they had not reached (#415)

- **A file a child tool of this run wrote is this run's own.** render.py's export stage is a child
  process, so the delivery it wrote was not in render's `STATE.written`, and the chapters stage's
  `place_output()` over it was refused as `output_exists`, after a dry run that said completed (the
  test helper adds `--overwrite` to every render.py call, which hid it). render.py now records each
  stage's output (`remember_written()`), as run() records its own ffmpeg outputs. Code:
  `render.sh()`, `_common.runner.remember_written()`. Test:
  `Issue415Tests.test_render_export_then_chapters_delivers_on_a_fresh_path_without_overwrite`.
- **metadata.py writes an MPEG-4 file faststart.** #279 left the stream copy without `+faststart`
  on the reasoning that adding it would move the moov atom. That does not hold: a stream copy into
  the MPEG-4 family writes the index after the media unless told otherwise, so the copy moved the
  index of a faststart input (render's export, then its chapters stage) to the end. Now every MP4
  write is faststart. Code: `metadata.main()`. Test: `Issue415Tests.test_metadata_writes_a_faststart_mp4`.
- **A `.webm` source's default output name is `.mp4`.** The re-encoding tools write x264/x265/AV1
  video and AAC sound, which WebM does not take, so `clip_loudnorm.webm` failed in the muxer after a
  dry run that said completed. Of the two consistent answers (an `.mp4` default, or VP9/Opus encodes
  for a WebM target), the default name is one line in `default_output()` and changes no encoder. A
  caller who names `-o x.webm` got the muxer's refusal, which came only after the encode had
  started, as `kind: ffmpeg` with "Nothing was written into output file", and a dry run said
  completed (#488: every re-encoding tool, swept). Since #488 such a command is refused before
  anything runs, dry runs included (`kind: input`, reason `output_container_codecs`, the encoders
  named in `details`), by the one check every ffmpeg command passes (`runner._check_container_codecs`);
  the encoders are still not switched to VP9/Opus for a WebM name. A stream copy is still left to
  the muxer, since what it copies is not in the command. The same check refuses an `.mxf` output of
  the tools' libx264/AAC encode (#736): MXF takes PCM sound only ("not supported by the bitstream
  filter 'pcm_rechunk'"), and with PCM the write succeeds but stores the default line's B-frame
  H.264 without its reorder (ffprobe reads the frame pts as `0,3,2,4,1,...`, a decode of a 38-frame
  file warns of non monotonic dts and gives 37 frames; #754 corrected the wording, which said the
  muxer rejected the dts), so the encoders are not switched to PCM for an `.mxf` name (nothing
  here writes MPEG-2 or DNxHD); the hint names `.mov` (`--codec prores`) and `.mkv`. A stream copy
  (`cut.py` without `--accurate`, `metadata.py`) still writes MXF. Not done, and the way to do it
  if MXF from a re-encode is wanted: one entry in the container table that encodes PCM at 48 kHz,
  passes `-bf 0` to libx264 and refuses HEVC/AV1 and the frame rates MXF does not list, with a test
  that reads the file back and checks the frame count and monotonic pts, not only the codec.
  The same check refuses an `.avi`, `.wmv` or `.asf` output of the H.264/HEVC encoders (#754):
  those containers store no presentation time, so the B-frame line reads back with none (ffprobe's
  pts is N/A for every frame). The write succeeds and a straight decode gives every frame in order,
  but a reader that seeks gets nothing: `ffmpeg -ss 0` of a 320x240 clip decodes no picture from
  the AVI and the ASF alike (from a 160x90 ASF it decodes all of them; an AVI's HEVC decodes none
  even without a seek, ProRes in ASF none either). That is what the decode step of `cut --accurate`
  and `export` reported as undecodable: not a false negative, a file a seeking reader cannot play;
  the other tools' AVIs had the same video and said verified: true (`cut`, `loop` and `loudness`
  false for other steps), because their checks do not decode after a seek. A stream copy
  of B-frame video from another container is refused there too (`loudness.py` copied an MP4's
  H.264 into `.avi`, whose header then gave the sound 3.093 s for 3.0), by its `has_b_frames`;
  a copy from the same container keeps what it had. `-bf 0` for an AVI name would make the
  encode right, as for MXF above, and is not done for the same reason: the encoder line is not
  switched by the output's name. FLV keeps its pts, but a seek to the start of the same B-frame
  line fails there too; it is refused by the same table since #762 (After 4.18.0).
  An `.avi`/`.wmv` source keeps its extension in a default output name (`NO_DEFAULT_ENCODE_EXT`
  holds `.webm` only), so a re-encode of one with no `-o` is refused with the hint rather than
  renamed: a stream copy of WMV video into an `.mp4` default would fail in the muxer instead.
  An `.mpg`/`.mpeg` output of the tools' AAC line is refused by the same table (#754's sweep): the
  MPEG-PS muxer takes MP1/MP2/MP3, AC-3, DTS and DVD PCM sound only ("Unsupported audio codec"),
  so every re-encoding tool failed `kind: ffmpeg` after the encode started and a dry run said
  completed. A stream copy of AAC into it is left to the muxer, as for the others. metadata.py and `export.py --preset
  copy`, stream copies, keep the source's extension. Code: `_common.decision.default_output()`, `NO_DEFAULT_ENCODE_EXT`,
  `_common.runner._CONTAINER_ENCODERS`, `_copies_reordered_video()`. Tests:
  `Issue415Tests.test_a_webm_source_gets_an_mp4_default_output_that_the_run_writes`,
  `test_a_webm_output_of_an_h264_encode_is_refused_before_ffmpeg_runs`,
  `test_an_avi_or_asf_output_of_b_frame_video_is_refused_before_ffmpeg_runs`.
- **`waveform.py --title/--srt/--text --dry-run` says its text sizes are placeholders.** The title
  and captions are drawn by graphics.py and caption.py on the visualisation render, which a dry run
  does not write, so their planned font size and motion offset are 0 (the real run's are measured
  from the WxH render). A note says so; a plan does not invent the numbers. Code: `waveform.main()`.
  Test: `Issue415Tests.test_waveform_title_dry_run_says_its_planned_sizes_are_placeholders`.
- **batch.py: an item's intermediates live in a directory of its own and go with it.** The step
  files were `<work>/<stem>_step<i>.<ext>` and never removed, so `clip.mp4` and `clip.mov` in one
  serial batch refused each other's, and any later run that processed an item again was refused on
  the file an earlier run left. Each item now gets a new directory under the work directory
  (`<index>-<random>`, holding `step<i>.<ext>`; serial and `--jobs` alike; 1.17's flat serial layout is gone),
  removed with its contents when the item ends however it ends. Code: `batch.main()`
  `item_work()`/`run_item()`. Tests: `Issue415Tests.test_batch_items_own_their_intermediates`,
  `Issue415Tests.test_batch_a_stem_near_the_name_limit_still_runs` (no stem in either name, so a
  stem whose input and output names fit in 255 bytes fits here too).
- **batch.py: a step without `{out}` passes its input on, and the last file written is
  delivered.** A recipe ending in `check.py` marked the item `ok` with an output nothing wrote; its
  cache entry then missed (`output_missing`) on every run. A step that names no `{out}` writes
  nothing, so the next step reads what it read, and when the last step writes nothing the last
  written file is moved to the item's output (under the same `--overwrite` rule). A recipe in which
  no step names `{out}` (a QC pass: `check.py` or `probe.py` over a folder) is a legitimate batch
  that writes nothing: its rows carry `written: false` (`output` stays the final-path string: a
  `--json` key never changes type within a major), a note says so, `ok` follows the steps' exit
  codes, its cache entries claim no file (so a rerun is served, not missed as `output_missing`),
  and the final-name collision check does not apply. The delivered intermediate keeps its own
  extension (`.mp4` for a video source) unless the recipe sets `ext`: a `.webm` source's `fit.py`
  step writes MP4, which named `clip_out.webm` would be mislabelled. The move into place holds the
  output lock every tool's write holds, and a move across filesystems copies beside the final path
  and renames, so a failed copy never truncates the file it replaces. A `--dry-run` refuses an
  existing final path there as the real run would, and `check.py --dry-run` on a file an earlier
  dry-run step would write grades nothing (`checks: []`, a note) instead of dividing by its 0 height. Code: `batch.step_writes()`,
  `batch.writes_nothing()`, `batch.deliver()`, `batch.cached_output_changed()`. Tests:
  `Issue415Tests.test_batch_delivers_the_last_written_file_when_the_last_step_writes_none`,
  `Issue415Tests.test_batch_a_recipe_that_writes_nothing_reports_no_output`,
  `Issue415Tests.test_batch_a_delivered_intermediate_keeps_its_container_extension`,
  `Issue415Tests.test_batch_delivery_holds_the_output_lock`,
  `Issue415Tests.test_batch_delivery_across_filesystems_never_truncates_the_output`,
  `Issue415Tests.test_batch_dry_run_refuses_an_existing_output_a_read_only_last_step_would_deliver_to`.
- **batch.py's final-name collision check ignores case.** `Clip_out.mp4` and `clip_out.mp4` are
  one file on macOS's and Windows' default filesystems; the check refuses them on every platform,
  so a recipe that works on Linux does not overwrite an item on a Mac. Test:
  `Issue415Tests.test_batch_final_names_that_differ_only_in_case_collide`.
- **No fallback retries after a classified ffmpeg failure.** #389 stopped
  `run_keeping_subtitles()` from encoding again after a full disk, a missing encoder or filter or an
  unreadable input; export's own subtitle/data ladder, `color.py --retag`'s copy-then-re-encode
  (and its keep-then-drop re-encode), `cut.py`'s copy-then-re-encode and copy-concat-then-re-cut and
  `sync.py`'s copy paths still did, blaming the subtitles or the copy. They now stop with the first
  attempt's error (`fail_if_classified()`). Code: `_common.runner.fail_if_classified()`. Test:
  `Issue415Tests.test_a_classified_failure_is_not_retried_by_a_copy_or_stream_fallback`.
- **A stop after the deliverable is written says the file is kept, and keeps the child's exit
  code.** export.py `--normalize` and render.py's chapters and check stages run on a delivery
  already on disk; a timeout or Ctrl-C there said "nothing was written" while the file stayed (and
  a retry was refused as `output_exists`). The message now names the file, says it is kept without
  the step that was stopped, and the document carries it as `output`; the file is kept rather than
  removed because with `--overwrite` it has already replaced the caller's. export.py's
  `--normalize` failure exits with the loudness child's code (124, 130/143), as render.py and
  waveform.py already did. export.py counts its file delivered as soon as it is written, so a stop
  in the reads after the write (the output probe, the loudness measurement) says the same. render.py
  passes a stopped child's code on from an executed plan and from a pack destination too (the pack
  is then `kind: timeout`, not `verification`), and an export stage stopped in `--normalize` hands
  the delivery it kept to render's `output`. A child killed by a signal (returncode -9) is passed
  on as 128 + the signal (137), not as a wrapped 247 (`child_exit_code()`). Code: `_common.runner.mark_delivered()`, `kept_clause()`,
  `export.main()`, `render.sh()`/`main()`/`execute_plan()`/`render_pack()`. Tests:
  `Issue415Tests.test_export_normalize_timeout_keeps_its_exit_code_and_says_the_export_is_kept`,
  `Issue415Tests.test_export_a_stopped_read_after_the_write_says_the_export_is_kept`,
  `Issue415Tests.test_render_passes_a_stopped_childs_exit_code_and_kept_output_on`,
  `Issue415Tests.test_a_child_killed_by_a_signal_passes_on_128_plus_the_signal`,
  `Issue415Tests.test_a_stopped_run_names_the_deliverable_it_keeps`.
- **An ffprobe call is limited to `min(120 s, --timeout)`.** `_limit_for()` gave every probe through
  `run()` a fixed 120 s whatever `--timeout` said (the encoder-list read already took the lower
  one), and the version reads 120 s too; with `--timeout 2` a hung ffprobe held the tool for two
  minutes. `--timeout 0` leaves the probes through `run()` unlimited, as before; the version,
  stream-list and encoder/filter-list reads outside it keep 120 s (`_probe_limit()`). A probe that reaches
  its own 120 s ceiling no longer advises raising `--timeout`, which cannot raise it. Code:
  `_common.runner._limit_for()`, `_probe_limit()`, `_timed_out()`. Test:
  `Issue415Tests.test_ffprobe_through_run_is_bounded_by_a_lower_timeout`.
