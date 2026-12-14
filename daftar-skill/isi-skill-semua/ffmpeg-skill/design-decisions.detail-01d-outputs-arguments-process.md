# Design decisions detail — Outputs and files, arguments, process and packaging

Full text of the entries summarised in `design-decisions.detail-01-topics-to-1-15.md`. Each entry gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. When a decision changes, edit it here, in the file that holds it, and update the summary in `design-decisions.detail-01-topics-to-1-15.md`.

## Outputs and files


- **An existing output is refused without `--overwrite`, dry runs included** (2.0; 1.x warned,
  with `FFMPEG_SKILL_NO_OVERWRITE=1` as the opt-in). The refusal is `kind: input` before any
  ffmpeg runs, so a dry run predicts it. A path this same run wrote (two-pass tools,
  copy-then-re-encode fallbacks), or a child tool of this run wrote (render.py's stages, 3.1.6), is
  never someone else's file. Code:
  `_common._check_existing_output()`. Test:
  `test_existing_output_is_refused_without_overwrite_and_never_for_its_own_files`.
  Side files count as outputs (2.2.4): caption.py checks the video and every `.srt`/`.ass` it
  will write (`--text`/`--transcribe`/`--write-srt`, generated or `--write-ass` ASS,
  `_offset.ass`) together before speech recognition and the first write; an `_adjusted.srt` or
  emoji-forced ASS, known only once the cues are laid out, is checked where it is written, still
  before that write. Through 2.2.3 a hand-corrected transcript was replaced on a re-run. Code:
  `_common.refuse_existing_outputs()`. Test:
  `test_caption_sidecars_are_refused_like_the_video_without_overwrite`.
- **The output check is made again where the file is replaced** (#470). The check above runs
  before the encode and decides whether an existing target may be replaced (`--overwrite`, this
  run's own file, `batch.py`'s own delivery); the replace runs after it. The check records each
  target's identity (size, mtime, inode, device: `owned_identity()`, none when absent), a write of
  this run records the identity it left, and under the output lock the write already holds, just
  before the replace, `refuse_changed_output()` compares it again: a different file at the path, or
  one at a path that was absent, was put there by another process during the run and is refused
  (`kind: input`, `reason: output_exists`, `details.outputs[].changed_during_run`), the new
  output's temp removed and nothing replaced -- as `batch.py`'s `deliver()` already did. `run()`
  compares before staging and before its `os.replace`, `place_output()` before its rename and
  before the copy's rename, and a file a tool replaces itself goes through `replace_checked()`
  (export.py's fill and `--normalize`, silence.py's `--timemap`). The check is keyed by the path
  as named (its directory resolved, its last component not), so a symlink created at a target
  that was absent is a new file there, not a different path with no check. Files that belong
  together go through `replace_checked_together()`: export.py stages the key as well as the fill
  (its placeholder counted as this run's own, so run()'s check does not refuse it) and puts both
  in place only when both targets passed, moving an earlier file aside and putting it back if the
  second replace fails, so a refused or failed pair never leaves a new file beside an old one. The
  check also records the directory the path resolved to, and is found by the name as well as the
  resolved place (the name first, so a place another checked path also reaches does not stand in
  for it; a write through another spelling of the same path updates every record of that place):
  a directory link switched during the run is refused, not looked up as a place never checked. A process that ignores the lock file can still write the target between the last
  comparison and the replace. Every temp is removed on any way out short of the replace, a held lock included.
  `--overwrite` still replaces
  whatever is at the path, changed or not: it is consent to replace that path, not one file
  (`deliver()` reads it the same way); a path no check recorded is not compared. What remains:
  `run()` stages only an existing target, so a target absent at the check is opened by ffmpeg
  itself, and a file created at that name after the lock's comparison and before ffmpeg opens it
  is truncated by `-y` (staging every output would rename segment and pattern outputs ffmpeg names
  itself); files written with a plain `open()` after their check (EDLs, SRTs, chapter lists) are
  not compared. Code: `runner.refuse_changed_output()`, `replace_checked()`, `run()`,
  `place_output()`. Tests: `OutputChangedDuringRunTests` in `tests/test_contract.py`
  (`test_a_target_replaced_during_the_encode_is_refused_and_an_unchanged_one_replaced`,
  `test_a_target_created_after_the_check_is_refused_unless_overwrite`,
  `test_overwrite_still_replaces_a_target_swapped_during_the_encode`,
  `test_place_output_refuses_a_target_put_there_after_its_check`,
  `test_a_side_file_a_tool_replaces_itself_is_rechecked`, `test_a_link_created_at_an_absent_target_is_refused`,
  `test_files_committed_together_are_both_kept_back_when_one_is_refused`, `test_a_refused_lock_removes_the_staged_file`,
  `test_a_pair_whose_second_replace_fails_leaves_what_was_there`,
  `test_a_directory_link_switched_during_the_run_is_refused`; `test_export_key_fill_without_overwrite_writes_both`
  in `tests/test_delivery.py`).
- **An existing output is written through a hidden sibling temp file and replaced only on
  success**, so a failed run never costs the caller the file that was there (FFmpeg 5.x truncates
  the output before a filter error). The temp name `.<stem>.ffskill-<pid><ext>` is expected in the
  output directory during a run; it is created exclusively (`O_EXCL`), so an entry already at that
  name, a planted symlink included, is never written through, and the next free
  `.<stem>.ffskill-<pid>-<n><ext>` is used instead. A copy the tool makes itself (`place_output`,
  `batch.py`'s cross-filesystem delivery) writes the descriptor that created the temp
  (`copy_to_sibling()`); ffmpeg opens its temp by name, so a process that may delete entries in
  the output directory could still swap the file between the create and that open, which a
  sticky shared directory (`/tmp`) and a directory only the caller can write both rule out. A private
  subdirectory for those temps would not close it either (whoever can rename entries in the output
  directory can swap the subdirectory for a link, and ffmpeg cannot open relative to a directory
  descriptor), so this residual case is accepted (#456). A lock's default audit log beside the output
  is opened without following a symlink; a log named with `--audit-log` is opened as named. Code:
  `_common._stage_existing_output()`, `runner.reserve_sibling()`, `emit.audit()`. Test:
  `test_hidden_temp_names_are_never_written_through_a_planted_link`.
- **A file ffmpeg would read as a playlist is refused whatever it is called.** HLS and ffconcat
  are told by name or their first bytes; a DASH manifest and an IMF composition playlist by name
  or by the strings ffmpeg's own probes look for (`<MPD` with `dash:profile`, `<CompositionPlaylist`
  with `ContentTitle>`), anywhere before the first NUL byte, because ffmpeg probes the whole probe
  buffer: a manifest saved as `clip.mp4` made every tool follow its BaseURL to another local file
  or over HTTP, and FFmpeg 6.1's `-protocol_whitelist file` did not stop the HTTP request. A media
  file has a NUL byte within its first bytes, so the scan stops there. `subfile,<options>:<url>`
  is refused as a URL like any other protocol prefix. A path with a line break is refused where it
  would be written into a concat list (`media_path_has_line_break`): the format has no escape for
  one. Code: `runner._refuse_playlist()`, `runner.looks_like_url()`, `decision.concat_list_line()`.
  Tests: `test_a_playlist_input_and_an_option_shaped_output_are_refused`,
  `test_a_url_never_reaches_ffmpeg_as_an_input_or_an_output`,
  `test_a_path_with_a_line_break_never_reaches_a_concat_list`.
- **Subtitle/data tracks are kept where the picture's timeline is untouched and dropped where
  it is retimed; both cases report `dropped_non_av_streams`.** Tools that re-encode the picture
  or audio in place (`fit`, `color`, `crop`, `stabilize`, `graphics`, `overlay`, `audio`, `loudness`, `proxy`,
  `deinterlace`, `denoise`, `redact`, `sphere`, `straighten`, `freeze` holding the last frame) try
  `run_keeping_subtitles()` first, a text track converted to the container's own format as
  `export` converts it (since #520), and report `false` unless the container refused a stream (since #539 a refused data stream is retried away alone and does not cost the track beside it: "After 3.10.0"). `export` does the same with its own
  ladder (`_run_keeping_non_av()`): a text track is converted to the container's own (mov_text in
  .mp4/.mov, SubRip in .mkv) rather than refused, a data stream the container refuses (a camera's
  timecode in .mp4) is retried away alone so the subtitles survive it, a platform trim cuts the
  track with the picture, and `non_av_streams` lists every stream kept or dropped. Test:
  `test_export_keeps_the_subtitle_track_for_every_preset_whose_container_holds_one`. Tools that move the timeline
  (`cut` re-encode, `pad --start`, `freeze` inside the clip or at its start, `fit --method speed`, `speedramp`,
  `broll`, `join`) do not copy a track whose cues would fire at the wrong time and report
  `true` when the source had one. Code: `_common.run_keeping_subtitles()` and each tool's `emit`.
- **`caption.py` leaves its `.srt`/`.ass` sidecar next to the output by design**; it is a
  deliverable (the subtitle file), not an intermediate.
- **`examples/out/` and `tests/out/` are not tracked**; local demo output can be large. Nothing
  under them is in git (`.gitignore`).

## Arguments


- **A clip `speed` of 0 in a render project means "no speed change"**, the same as omitting the
  key; it is not a division by zero. A negative or non-finite speed is refused. Code:
  `render.py` (`if c.get("speed")`).
- **`--quality` (and `export.py`'s own `--crf`) is range-checked once in `apply_common()` for
  every tool**; a tool's own parser does not repeat the check. A re-encoding tool declares its
  default with `set_defaults(crf=N)`, which `add_common()` turns into `--quality`'s default; 2.0
  removed the `--crf` alias. Code: `_common.add_common()`, `_common.apply_common()`.
- **Colour flags are validated with `validate_color()` at the tool level**, including `overlay`,
  `grid`, `broll`, `join`, `fit`, `pad`, `waveform`, `straighten`, `background`, `export`. A
  review that reads one call site should grep for `validate_color(` before reporting a gap.

## Process and packaging


- **`references/process-pitfalls.md` is a maintainer diary and is not in the npm package**;
  `scripts.md`, `devices.md`, `ci-platform-pitfalls.md` and `docs/contract.md` are. Code:
  `package.json` `files`, `bin/install.js` `PAYLOAD`. Test: `tests/release_check.sh` (the packed
  tarball and the install made from it must not contain the file; that script needs npm) and
  `test_npm_package_omits_the_maintainer_diary` (pins the `files` allow-list, which is what CI
  runs — Windows cannot spawn `npm`, and the debian-trixie job has nodejs without npm).
- **`npm test` calls `python3`**; the Windows CI job gets it from `actions/setup-python`. A
  Windows machine with only `py` should run the test files directly.
- **The release bump commit carries the skip-CI marker in its message**; it is pushed by the
  release workflow with a PAT (the ruleset blocks the built-in token) and must not trigger a
  second run. Never quote that marker in a PR body: a squash merge copies it into the merge
  commit and skips every workflow (`references/process-pitfalls.md`).
- **An ffmpeg failure exits 1, whatever ffmpeg's own exit code was.** ffmpeg's code varies by
  build and by the failing stage (1, 69, 218, 234, a negative signal number), and 124/127/
  130/143 are reserved for timeout, missing tool and interrupts; passing the raw code through
  made the process exit code depend on the ffmpeg build. The raw code is in the JSON failure
  document as `ffmpeg_returncode`. Code: `_common._fail()`.
- **`verified` is what the tool measured itself, not a promise about the user's intent.**
  Every writing tool probes its artifact (that is `verify_output`); tools that measure more
  (`loudness.py` re-measures the file, `export.py` measures against the platform, `render.py`
  runs `check`) add those steps to `verification`, and `verified` is the conjunction. A spec
  miss the tool cannot fix (export's loudness) is `completed` + `verified: false`, not a
  failure: the file is usable, the next step is named in `notes`. Code: `_common.emit()`.
- **A plan is a dry run plus fingerprints, executed only by `render.py`.** `--plan FILE` is
  implemented once in `emit()` (every tool gets it, nothing per tool), inputs are found from the
  `-i` arguments of the planned commands, and the fingerprint is size + sha256 of the first and
  last 8 MiB rather than the whole file, so planning a multi-GB master stays instant while a
  re-export or re-trim is still caught. Execution re-runs the *tool* with the planned argv, not
  the recorded command lines: the tool's own guards, staging and verification stay in force.
  Code: `_common.write_plan()`, `render.execute_plan()`.
- **The flat success document is the 2.0 shape; `result_v2` was withdrawn, not promoted.**
  1.10.0 deprecated the top-level per-tool keys in favour of an opt-in `result_v2` block
  (issue #189). At 2.0 the block turned out to place a key by its value -- a number in `metrics`,
  the same key holding `null` in `details` -- so a caller had to know a value to know where to
  look it up, and promoting it would have rewritten every consumer of every tool's JSON for
  that. The flat keys, typed per tool in `output_schema`, stay; `--json-brief` answers the size
  concern. Test: `test_result_v2_preview_is_gone`.
- **`retryable` is always `false` in failure documents.** No failure kind is distinguishable
  today from a deterministic one that would fail identically on a blind retry, so the field never
  invites a retry loop. Code: `_common.ERROR_RETRYABLE`.
