# Design decisions detail — 2.12.0 nothing happens silently, part 3: remaining fallbacks, skips and stderr-only warnings converted

Full entries moved verbatim from `design-decisions.detail-04-2-11-to-3-1-5.md`, which holds the short form. Each entry gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. When a decision changes, edit it here, in the file that holds it.

---

## 2.11.0–2.12.0 — nothing happens silently

Part 3 converts the remaining fallbacks, skips and stderr-only warnings onto that infrastructure.
What was decided there:

- **A record is kept once per run; its stderr line is printed each time.** `_record()` does not
  append an entry identical to one already there, so a decision taken for every encode of a job
  (the libaom fallback, a CRF clamp, an odd-dimension retry) is one record. Code:
  `_common.emit._record()`. Test: `test_the_libaom_fallback_and_a_clamped_crf_are_recorded`.
- **Every code is a contract enum, and no tool prints a `warning:` line with `info()`.**
  `json_output.diagnostic_codes` lists each code with its bucket (warnings / fallbacks / skipped)
  and meaning; a source test reads every `warn()`/`record_fallback()`/`record_skip()` call against
  it in both directions, and another refuses `info("warning ...")` (or `print`/`stderr.write`) under
  `scripts/`, with no exception: part 2 converted `export.py`'s four (`colour_not_converted`,
  `output_audio_silent`, `loudness_outside_spec` twice) and `multicam.py`'s low-confidence line
  (`sync_low_confidence`, as `sync.py` records it), and the allowance the test held for them is gone. Code: `_contract.DIAGNOSTIC_CODES`. Tests:
  `test_every_diagnostic_code_is_in_the_contract_under_its_bucket`,
  `test_no_stderr_only_warning_is_left_in_the_sources`.
- **Which bucket.** A fallback is another route the run took and went on with, whose result
  differs from the asked one: an odd-sized frame scaled to even (`odd_dimensions_scaled_even`; the
  output is a row or column smaller), subtitle/data streams dropped on a retry
  (`non_av_streams_dropped`, with the first attempt's last stderr lines; `dropped_non_av_streams`
  stays the boolean it was), libaom for a missing SVT-AV1 (`av1_encoder_libaom`), a substituted
  font (`font_substituted`). A skip is a step that would normally run and did not: a dry-run
  measurement of a pending input, a `--fix-drift` correction (`drift_correction_skipped`). The rest
  are warnings, including `render.py`'s two defaults (`frame_from_export_preset`,
  `normalize_on_by_default`): they are choices made for the caller, and the stderr wording is
  kept (tests read `frame: 1920x1080 from the youtube export preset`). Tests:
  `test_an_odd_sized_source_scaled_to_even_is_a_recorded_fallback`,
  `test_run_keeping_subtitles_records_the_first_attempts_error`,
  `test_stderr_only_warnings_reach_the_document`.
- **An encoder list that could not be read is named, not taken for a missing encoder.**
  `ffmpeg_encoders()`/`ffmpeg_bsfs()` still return an empty set (every caller's membership test
  keeps working), but keep why (`ffmpeg_list_error()`: did not run, timed out, exited non-zero,
  listed nothing) and record it once (`ffmpeg_list_unreadable`). `--codec av1`/`prores` then refuse
  under their own reason, `kind: ffmpeg`, `error.reason: encoder_list_unreadable` -- not
  `missing_tool`, which a build that was never read cannot be said to be -- while a list that was
  read and lacks the encoder is `missing_tool`/`encoder_missing` as before. They still refuse
  rather than guess an encoder: the encode would run on the binary that could not even list its
  encoders. `--hw`'s CPU note says the VideoToolbox encoder "could not be confirmed". Code:
  `_common.runner._read_ff_list()`, `_common.decision._refuse_missing_encoder()`, `_vt_args()`.
  Test: `test_an_unreadable_encoder_list_is_named_not_taken_for_a_missing_encoder`.
- **The CRF clamp is reported where it bites, which is the HEVC HDR line.** It asks x265 for
  CRF+2, so `--quality 50`/`51` is encoded at 51 (`crf_clamped`, with requested, asked and used);
  the AV1 cap at 63 is checked the same way but `apply_common()` already refuses a higher
  `--quality`. Code: `_common.decision._clamped_crf()`.
- **`FFMPEG_SKILL_TIMEOUT` keeps its meaning and gains a record.** Not a number (or NaN): the
  default 1800 s, as before; negative: 0, i.e. no limit, as before (`max(0, value)`); each is a
  `timeout_env_invalid` warning, recorded only when no `--timeout` overrides the variable. Blank
  is unset. Changing a negative value to the default was considered and left: it would change what
  a running deployment's setting does in a patch. Code: `_common.runner._read_env_timeout()`.
  Test: `test_an_invalid_ffmpeg_skill_timeout_is_a_recorded_warning`.
- **`font_used` says which font file drew the text, as far as this process can know it.**
  `how` is `font_file`, `script`, `resolved` (fc-match, or the Windows Fonts folder), `by_name` (no
  file: ffmpeg or libass resolve the name themselves, so the file is not claimed), `fonts_dir` or
  `ass_styles` (`caption.py`). A resolved file is a substitute when none of the families
  fontconfig lists for it is the asked one, compared without case, spaces or punctuation and as a
  prefix either way ("DejaVu Sans Bold" is DejaVu Sans); a generic alias (`sans-serif`, `mono`,
  ...) is never a substitute. On Windows a family that is not in the Fonts folder is a substitute
  (Arial, or a CJK system font for a CJK-looking request). For libass on Windows nothing is
  resolved (`by_name`): libass may find the family itself, and claiming Arial there would be the
  same unverified guess this work removes. The script-coverage lines in `script_font_for_text()`
  became records too (`font_lacks_script`, `font_coverage_unverified`, `fonts_dir_lacks_script`).
  Code: `_common.fonts.resolve_font()`, `font_choice()`, `record_font_choice()`. Test:
  `test_the_font_drawn_with_is_reported_and_a_substitute_recorded`.
- **Counted skips get a field as well as a record.** `cropdetect.py` `windows`/`windows_failed`;
  `sync.py --fix-drift` `drift_skipped_reason` (`too_short` / `low_confidence` / null, also in each
  `sources` entry); `caption.py --ass` `caption.ass_shifted`/`ass_unshifted` (with `--offset`) and
  `ass_malformed`; `silence.py --filler` `filler.matched_untimed` and `matched_too_long`. The
  filler reader used to drop an untimed word before `filler_spans()` saw it, so it now hands them
  over to be counted; `word_timings` still counts only timed words. `sync.py` printed the
  single-source low-confidence warning twice (once per source, once overall); it is one
  `sync_low_confidence` record. Tests: `test_cropdetect_counts_the_windows_it_could_not_decode`,
  `test_a_skipped_drift_correction_says_why`, `test_caption_counts_ass_lines_it_could_not_shift_or_read`,
  `test_filler_words_with_no_timing_are_counted`.
- **A timeline that does not read back keeps its reason in a warning, not in the step.** The
  `parse` verification step stays `{step, ok}` (`render.py` is not touched here);
  `timeline.parses()` records `timeline_parse_failed` with the exception or what was read instead.
  A JSON value that is not an object is now a reason, not an `AttributeError`. Code:
  `_common.timeline.parses()`, `parse_error()`. Test: `test_a_timeline_that_does_not_parse_keeps_the_reason`.
- **The MCP server answers a line that is not JSON with `-32700`, id null.** A JSON value that is
  not an object and a notification still get no response (`test_mcp_server_survives_a_non_object_json_line`
  pins that): JSON-RPC answers an invalid request with `-32600`, but a scalar on stdin is no request
  this server can name, and replying to one was not asked for. Code: `mcp/server.py` `main()`. Test:
  `test_mcp_server_error_paths_raw_argv_and_call_helper`.
