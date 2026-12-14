# Design decisions detail 11b — copy verification, word cuts, review materials, house encoders

Full text of the 4.8.0 copy, 4.8.3 word-cut, 4.16.0 review-materials and 4.16.0 house-encoder decisions, moved verbatim from `design-decisions.detail-11-4-6-to-4-17.md`. Open when changing stream-copy checks, `cut.py --words`, `silence.py --audition` / `fit.py` crop data, or `FFMPEG_SKILL_ENCODE`.

---

## After 4.8.0 — a copy is verified against what its keyframes allow (#620)
- **A stream copy's length is judged against the span the source's keyframes allow, not against a
  tolerance.** The owner's decision of 2026-11-26 (a freeze exception, like every old open issue).
  `--tolerance` says when a copy is re-encoded, and stays that; it cannot say whether the file that
  was written is the file that was planned, because a copy that lands 0.4 s early passes a 0.5 s
  tolerance and so does one that lost half its frames. the step `copy_span` holds the written
  picture's length to `sum(out - in)` over `snapped_segments`: `in` is the keyframe the copy begins
  at (the measured seek of `seek_keyframe`, `plan_part`'s start for a join), or the first picture at
  or after the start where an MP4 edit list hides the pre-roll; `out` is the end keyframe of a join's
  part on B-frame `.mp4`/`.mov`, else the requested end, because `-t` counts from the requested start
  (measured on H.264 and HEVC, with and without `--no-edit-list`: a start between keyframes moves
  `in` and leaves `out`). The slack is derived too: a frame, plus the source's reorder depth
  (largest pts minus dts in the two seconds after the start, or in the join's packets), per part,
  since ffmpeg's `-t` compares decode times and a 4-B-frame HEVC copy runs 0.2 s past its end. A
  container with no stream length of its own (Matroska) is judged by the container, 0.05 s longer.
- **A miss is `verified: false`, exit 0, the file kept.** The file is valid, `--accurate` is named in
  a note, and `cut.py` is a core tool whose exit codes are promised until 5.0, so the exit
  status of `export.py` and `join.py --copy` (exit 1, `kind: verification`, decided in 4.0) is not
  copied. Whether a miss of a requested property is a failure is decided by who named it:
  a property the caller named or the tool planned and can state fails; a file that is as planned but
  moved from the request warns (the table is in `docs/contract.md`).
- **`copy_drift_large` at 0.25 s.** A copy within `--tolerance` is kept, and a caller that reads
  only `verified: true` never learns it moved 0.44 s. 0.25 s is half the default `--tolerance`, so
  the warning covers the band where the copy is kept but visibly off; one or two frames, the
  ordinary keyframe snap of a one-second GOP, stay quiet. It is a constant (`COPY_DRIFT_WARN`), not an
  option, and a warning, not a refusal.
- **Not done.** `export.py --preset copy --duration S` is not judged against S (the copy ends on a
  packet at or after S, from 0); an audio-only copy is packet-exact and keeps its older check; a
  `--smart` cut keeps its own packet and frame checks, and a re-encode reports no `snapped_segments`.
- **`cut_total_duration` stays.** A `--segments` copy whose parts each snap within `--tolerance` can still
  add up to three times the length asked for (three 0.04 s clips from a source with a keyframe every 0.2 s
  write 0.37 s for 0.12 s asked), and the keyframes allow that; the older step bounds the total against the request, and the new one asks whether
  the file is the one planned. Dropping it for the keyframe span would have let that cut through.
- Code: `cut.copy_landing()`, the `copy_span` step in `cut.main()`. Tests: `CopySpanTests`
  (tests/test_cut_copy.py): `test_a_copy_reports_where_it_landed_and_is_verified_against_that_span`,
  `test_a_segments_copy_is_judged_by_its_snapped_parts_not_by_the_tolerance`,
  `test_a_written_file_that_misses_the_snapped_span_is_not_verified`.

---

## After 4.8.3 — word-timed cuts in cut.py (#449)
Four items were asked; two already existed when this was built, so only the other two were added.
`silence.py` has `--margin-lead`/`--margin-tail` (#451) and `--sentence-min-silence`/`--sentence-margin-tail`
(#452); pause shortening to a stated length exists only through a pacing profile (`silence.py --profile`,
#733). Not built: a direct `--shorten-pause-to` (item 3's second half) and a measured onset in `silence.py`.

- **`cut.py --words FILE --word-segments 0-4,7-12` converts word indices to seconds and nothing more.**
  The ranges become `--segments`, so the join, `--declick-ms`, `--snap`, the stream-copy or re-encode
  choice and every check are the ones `--segments` has. It does not combine with `--segments`,
  `--remove`, `--start`, `--end` or `--duration` (two ways to say the same ranges). Indices are 0-based,
  inclusive, ascending, and share no word. A word with no timing is refused (`kind: input`) rather than
  dropped, because dropping it would shift every later index.
- **No editing policy is a default.** `--margin`, `--margin-lead` and `--margin-tail` default to 0 and
  `--onset-search` to off: a bare `--word-segments` cuts the transcript's own times. The numbers a caller
  might want (0.1 s before the onset, 0.5 s of tail) are arguments.
- **A cut is on the source's frame grid: the start rounded down, the end up**, so a snap never takes a
  word's first or last sound. A source with no grid (audio-only output, variable frame rate) keeps the
  seconds as computed. Two ranges that the margins make overlap meet at the grid point nearest the middle
  of the overlap, so no sound is kept twice; the result's `cut` shows where.
- **The onset is measured, and looked for both ways.** Measured on `demos/footage/ai_talk_en.mp4` (#449's
  comment), words after a pause were timed 0.45-0.53 s EARLY, so the issue's "look back up to 0.25 s"
  would have found nothing. `--onset-search S` looks `S` seconds either side of the transcript start,
  never earlier than the previous word's midpoint (a rise inside the previous word is not this word's).
  The window is decoded at 8 kHz mono; its levels are 5 ms RMS blocks; the floor is the 10th percentile of
  the window, the threshold a third of the way from the floor to the peak, and a rise counts when the window
  spans at least 15 dB and 4 of the next 6 blocks stay above the threshold. Of the rises that qualify the one
  nearest the transcript time is taken. With none, `onset.measured` is `null`, `onset.reason` says why and
  the transcript time stands: never a guessed value. The 5 ms, 15 dB and 30 ms are the measurement, not an
  editing choice; the window `S` is the caller's, because one clip and one engine is not a rule.
- **Where the onset lives: `_common/words.py` (`measure_onset`)**, next to the word-file reader that moved
  there from `silence.py` (`silence.py` imports it; its `--filler` and sentence flags are unchanged), so a
  later `silence.py` or `speedramp.py` use calls the same measurement.
- **The sentence boundary stays the transcript's punctuation** (`silence.py`, decided with #452): a pause's
  length does not say where a sentence ends. `cut.py` has no sentence notion; a range is the caller's words.
- **The dry-run document shows the measured times.** `--onset-search` decodes a window around each start,
  which is analysis, so under `--dry-run` the audio is read and `word_segments` carries the real measured
  onsets and the times that would be cut; nothing is written (`_contract.DRY_RUN_ANALYSIS["cut"]`).
- Code: `_common/words.py` (`measure_onset`, `read_word_list`, `parse_word_ranges`, `plan_word_ranges`),
  `cut.py main()`. Tests: `WordTimedCutTests` (tests/test_editing.py):
  `test_the_start_is_measured_both_ways_and_the_cut_is_on_the_frame_grid`,
  `test_a_start_with_no_rise_near_it_is_not_measured_and_keeps_the_transcript_time`,
  `test_lead_and_tail_margins_and_the_shorthand`, `test_ranges_the_margins_make_overlap_meet_in_the_middle`,
  `test_a_dry_run_measures_and_writes_nothing`, `test_refusals`.

---

## After 4.16.0 — materials for a review page: joins to listen to, and the crop window as data (#581)
Of what the issue asked, `--dry-run`, `--plan`, `render.py --export-timeline`, `silence.py --list`/`--edl`/`cut_points`,
`proxy.py` and `fit.py`'s `timing.speed_factor` existed when this was built. Two things were added, as flags and keys
of tools that exist; no tool and no MCP tool. Not built here: a low-resolution preview render of a whole project
(`render.py --preview`), `cut.py --audition`, and `render.py --dry-run` gathering each clip's speed and crop; they
came after 4.18.0 (see detail file 11d).

- **`silence.py --audition DIR` makes each clip with the join the cut uses.** The clip is `cut.join_from_source`
  over two ranges, the last `--audition-seconds` of the range before the join and the first of the one after it,
  with no fade, as the cut has none. So what is heard is the join as the cut makes it, not an excerpt of the
  written cut that would need the cut first. Each side is at most its own range: a clip never reaches over a
  second join. A range removed at the file's start or end joins nothing and gets no clip.
- **Small and fast, never the delivery.** At most 360 lines and never enlarged, `ultrafast` at quality 30, in
  the default codec whatever `--codec` says (an `.mp4` holds no ProRes), `.m4a` when the cut is sound only. The
  two sides are floored to whole frames, so `join_at` is where the join falls in the clip.
- **Under `--list` the clips are rendered and nothing else.** That is the point: the joins are heard before
  anything is cut. With a real run the clips come before the cut, which they do not need, so the result's
  `encoder` is still the cut's; an existing `-o` is refused before the first clip, as the cut would refuse it.
  `--max-cuts` bounds the clips under `--list` too, because there they are rendered.
- **Files.** `DIR` must exist (`output_dir_missing`: this tool never creates directories). Every clip and
  `DIR/index.json` goes through the side-file guard (not an input, not another output, refused when it exists
  without `--overwrite`) before the first write, a dry run included. A clip that fails removes the clips this run
  wrote; the index is written last. The index is the result's `audition` with `source` in place of `index`; its
  `duration` and `audio` are measured on each written clip.
- **`fit.py --fit crop` states its window as `crop`**, from the numbers the crop filter is built from: in the
  source's displayed pixels (a 1920x1080 source cropped to 9:16 is `x 656, width 608`) and in the scaled frame.
  It is in dry-run JSON and plans because it is computed, not measured; `picture` after a real run is the
  measurement, and the test holds the two to one rectangle. A dry run whose input is not there yet has none.
- Code: `scripts/silence.py` (`audition_plan`, `write_auditions`), `scripts/cut.py` (`_join_chunk`'s `low`),
  `scripts/fit.py`. Tests (tests/test_editing.py): `test_silence_audition_writes_a_clip_of_each_join_as_the_cut_sounds`,
  `test_fit_crop_states_its_window_before_anything_runs`.

---

## After 4.16.0 — house encoder settings (#576)
Nothing of this existed before: `encoder` (the last video encoder's name) and `hw` were the only
encode facts a result carried, and `FFMPEG_SKILL_HW` the only machine default.

- **One variable, `FFMPEG_SKILL_ENCODE=codec=h264,quality=18,preset=medium,hw=0,locked`, read in
  `apply_common()`**, so every tool takes it the same way and none reads it on its own. It sets the
  default of the flags a tool already has: `--codec`, `--quality`, an x264 `--preset` (not
  `export.py`'s delivery `--preset`, not `render.py`'s `--intermediate-preset`), and `--hw`/`--no-hw`
  through `FFMPEG_SKILL_HW`, so it reaches exactly where that variable reaches. No key is a new
  encoder option, and a tool without those flags never reads it (`probe.py` with a broken value runs).
- **`export.py`'s delivery presets keep their own codec and CRF under a policy.** A preset is a
  platform's spec, and the policy cannot make an `.mp4` for a platform that asks for another CRF honest;
  the result's `encode` shows what ran and `encode.policy.applied` which keys the house set (none there).
- **Unlocked, a flag the call gives wins; `locked` refuses it** when its value is not the house one,
  `kind: input`, `error.reason: encode_policy`, before any ffmpeg command, dry runs included. The same
  value spelled out is not refused. `--fast` is refused under `locked` only when a preset is pinned, its
  one effect being to replace the preset; a policy that pins codec and quality alone leaves previews open.
- **An entry that does not read is refused, never skipped**: a house setting read wrongly would let the
  drift it exists to stop through without a word. `quality` is range-checked by `--quality`'s own check.
- **`encode` is read off the command line of the last video encode** (`emit.encode_record`), as `encoder`
  is, so it is what ran after a GPU fallback and what a dry run planned, not what the flags asked.
  `crf`/`preset` are `null` for an encoder that takes none. `render.py` reports its last stage's; its own
  `policy.applied` names only its own flags (each stage applies the variable itself). `batch.py`'s rows
  carry their item's.
- **`preview: true` on any `--fast` result, absent otherwise**, so an unchanged run's document is unchanged.
- **The cache keys of `render.py` and `batch.py` include the variable only when it is set**, so a cache
  written without it still hits, and a stage made under one house setting is never served under another.
- Code: `runner._apply_encode_policy`, `emit.encode_record`, `emit.steps_encoder_report`,
  `render.cache_key`, `batch.gpu_key`. Tests: `EncodePolicyTests` (tests/test_contract.py):
  `test_unset_changes_nothing_and_every_encode_is_recorded`,
  `test_the_house_settings_are_the_defaults_and_a_flag_still_wins_unlocked`,
  `test_locked_refuses_another_choice_before_ffmpeg_runs_dry_runs_included`,
  `test_an_entry_that_does_not_read_is_refused_where_the_policy_applies`,
  `test_batch_rows_carry_their_encode_and_the_cache_key_its_policy`.
