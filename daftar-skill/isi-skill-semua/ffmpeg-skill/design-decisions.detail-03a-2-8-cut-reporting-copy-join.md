# Design decisions detail 03a — 2.8.0 cut reporting and copy-join planning

Full 2.8.0 entries on cut reporting and copy-join planning. Each gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. Two lines below are superseded: the 2.x meanings of `precision`/`keyframe_snapped` (3.0.0 replaced them) and "smart rendering was deferred" (a smart cut that re-encodes only partial GOPs shipped later). The index file, `design-decisions.detail-03-2-8-to-2-10.md`, states the current defaults.

## 2.8.0 — cuts that say what they did


- **`precision`, `keyframe_snapped` and `requested_*` keep their 2.x meanings; what is measured
  per segment gets new keys.** No 2.x key changes meaning. `precision` stays `precision_of()` for
  the whole run and `keyframe_snapped` stays `precision == "packet"` (a stream copy end to end):
  `demos/build.py`'s `demo_cut_accurate` and `docs/demos.md` read it that way. What #306 measured
  goes beside them. `start_snapped` is true when a copied picture starts more than a frame from
  its requested start (the keyframe the copy's seek lands on, measured: see the entry on where a
  copy begins) or when that start could not be measured (no packet at or after it in the probed
  window): an unknown start is never claimed exact, and the copy is not re-encoded for it, because
  2.x copied without measuring at all. Test: `test_an_unmeasured_start_is_never_reported_as_exact`.
  It is `null` under
  `--dry-run`, because a planned copy has not landed anywhere yet. `least_exact_precision` is the
  least exact segment's precision, and `segment_precision` lists them all. The two precisions
  differ only for an audio-only join of copied and re-encoded parts, because a video join re-cuts
  every segment when one part re-encodes. `requested_segments`/`requested_duration` and
  `expected_duration` stay the request clamped to the media's duration. A segment that ends with
  the video (less than a frame of sound trimmed) shows in `duration_delta_seconds` and a note,
  not in a changed request. Tests (main's, restored verbatim):
  `test_cut_json_reports_requested_vs_actual_and_mode`,
  `test_cut_copy_keyframe_snap_reports_a_real_nonzero_delta`, `test_eval6_followups`; new:
  `test_cut_precision_is_the_least_exact_segments_and_keyframe_snapped_is_start_snapped` (renamed in 3.0.0),
  `test_cut_start_snapped_is_measured_and_null_under_dry_run`,
  `test_a_sound_tail_under_a_frame_ends_the_segment_with_its_picture`.
- **A join that re-encoded is not reported as a copy (defect fix, on by default).** When the
  concat demuxer's stream copy failed, 2.x re-encoded the join and still reported `mode: copy`,
  `reencoded: false` and `precision: packet`. The join now counts toward `reencoded`, so such a
  run reports `hybrid` and `concat_fallback`. `reencode_reason` lists every cause, and `--codec`
  is named even when `--accurate` already forced the re-encode. Tests:
  `test_a_failed_concat_copy_is_reported_as_the_reencode_it_became`,
  `test_cut_json_says_why_it_reencoded_and_how_exact_each_segment_is`.
- **`batch.py`'s `cut_stream_copy` keeps its shape; the reasons are a sibling key.** Callers
  compare that object whole: main's test does, with `assertEqual`. Each row gains
  `cut_reencode_reasons` (each reason once per `cut.py` call that named it), and the top level
  gains `cut_reencode_reasons` counts. They are `{}` when no call re-encoded and `null` when no
  `cut.py` step ran. A row served from a cache an earlier 2.x batch wrote has `cut_reencoded`
  but no reasons; its re-encoded calls count as `unknown`, so the counts never read "none
  re-encoded" beside `cut_stream_copy.reencoded: 1`. Tests: `test_batch_reports_cuts_stream_copy_vs_hybrid_rate_across_the_folder`
  (main's, verbatim), `test_batch_counts_cut_reencode_reasons_beside_the_stream_copy_rate`.

- **A `--segments` join copies only identical parts, and otherwise re-cuts from the source.**
  The concat demuxer takes the first part's parameters for every part, so a copied HEVC segment
  next to a re-encoded H.264 one decoded with errors from a run that exited 0. The copy join now
  needs matching per-stream signatures (codec parameters, rotation, colour tags, extradata hash;
  a hash missing on both sides only counts for PCM/MP3/MP2 or an MPEG-TS output). No sum of the
  parts' durations predicts the join (each carries its own start offset, which the concat
  demuxer drops: it missed by 0.03–1.3 s across five ordinary sources), so the result is
  measured instead (next entry). The fallback does not join the parts at all: a copied part carries keyframe
  pre-roll and an audio tail, and the concat filter starts each segment where its longest stream
  ended, which left a 0.1 s hole even after a `PTS-STARTPTS` rebase. Re-cutting every segment
  from the source (per-segment input seek, `trim`/`atrim`, concat filter) measured 120/120
  frames with no gap. Code: `cut.signatures_match`, `cut.join_from_source`. Tests:
  `tests/test_cut_copy.py`.
- **A copy join of B-frame video snaps both ends of every part to keyframes, and verifies by
  demuxing.** Measured on lavfi fixtures, frame by frame with `framemd5`, then on real iPhone
  footage. An input `-t` stops in decode order, so a part ended at a keyframe's pts carried that
  keyframe and the P-frame after it; `make_zero` parts started at the reorder delay. Of five
  designs only one was exact: `.mp4`/`.m4v`/`.mov` parts that keep their edit list (the concat demuxer
  ignores where it starts, so the pre-roll is shown, but places the next part by its length) and
  end at the end keyframe's **dts**. Each end is judged against `--tolerance` on its own. **Open
  GOPs** cannot be cut this way: the frames just before a keyframe decode after it, so they are
  lost (144/150 in every design). An open end keyframe, or an open start keyframe after the first
  part, re-cuts the join. iPhone "High Efficiency" HEVC is open at every keyframe, so its joins
  re-encode. Smart rendering (copy the interior, re-encode the joins) was deferred. The check is
  the backstop for what the design does not model: Matroska parts (still the old cut), unusual GOP
  shapes. Only copied parts are copy-joined; parts encoded one by one leave an AAC frame's hole at
  every join. Code: `cut.plan_part`, `cut.gop_is_open`, `cut.check_join`. Tests:
  `CopyJoinPlanTests`, `CutJoinTests` in `tests/test_cut_copy.py`.
- **A source whose frames do not reorder cuts its parts as 2.5.1 did.** #306's keyframe plan was
  written for B-frames, and on H.264 with no B-frames (`-g 60`, AAC; iPhone "Most Compatible") it
  regressed joins 2.5.1 copied frame-exactly: `0-1.0,4-6` re-encoded (`tolerance`,
  `concat_fallback`) where 2.5.1 copied 90 frames; `0-1.8,4-6` gave 120 frames (end moved
  +0.2 s) for 2.5.1's 114; `0-2.4,4-6` gave 120 (end moved −0.4 s: requested frames dropped under
  `mode: copy`) for 132; and `0.3-2,4.4-6`, which 2.5.1 copied as 120 frames, failed the check
  and re-encoded. Without reordering a cut in decode order is already exact, so
  `cut.reorders(packets)` (a packet presented before one decoded ahead of it) decides: when
  nothing reorders, each part is cut as in every 2.x release (`make_zero`, `-t end-start`, no end
  snap, judged against `--tolerance` by its length) and the join is still checked. All four came
  out bit-identical to 2.5.1's outputs. Tests:
  `test_a_source_without_bframes_cuts_its_parts_as_2x_did`,
  `test_a_60fps_source_without_bframes_stays_an_exact_copy`,
  `test_reorders_is_true_only_when_a_frame_is_presented_before_one_decoded_ahead`.
- **An end snaps to the keyframe at or after it, never earlier.** #306 took the keyframe nearest
  the requested end, so `0-2.4` ended at 2.0 and dropped requested frames under `mode: copy`. A
  start snap only ever adds material, and so does an end snap now: the part runs to the first
  keyframe at or after the end, and if that one is past `--tolerance` the join is re-cut. An end in
  the video's last GOP has no keyframe after it; it stays where asked and the join check judges it
  (#306's rule, not a tolerance miss, even under `--tolerance -1`). Tests:
  `test_an_end_snaps_to_the_keyframe_after_it_never_before`,
  `test_an_end_snaps_to_the_first_keyframe_at_or_after_it`,
  `test_a_segment_in_the_last_gop_is_not_a_tolerance_reencode`.
- **A later B-frame segment that starts between keyframes is re-cut without trying the copy.**
  Its edit-listed part stores the frames from the keyframe to the start as hidden pre-roll, and the
  concat demuxer crushes them into steps of about 0.07 ms at the join, so the copy failed its check
  on every source shape tried (`0.3-2,4.4-6`, `0-2,4.1-6`, `0-2,4.4-12` on H.264, `0-2,4.2-6` on
  closed-GOP HEVC). Only edit-listed parts hide pre-roll; the first part's is not at a join. It
  holds under `--tolerance -1` too, so `--tolerance -1` is "never for a keyframe snap", not "never":
  README, `references/gotchas.md`, `references/scripts.md` and `cut.py --help` say so, and advise a
  keyframe start or an `.mkv` output. Code: `cut.hidden_preroll_start`. Tests:
  `test_a_later_start_between_bframe_keyframes_is_recut_without_a_copy`,
  `test_only_a_later_edit_listed_part_starting_between_keyframes_hides_pre_roll`.
- **The step at a join is the one its parts predict, within 1 ms.** #306 allowed a frame plus
  `max(frame/2, one audio frame)` at every step. That rejected exact joins (no-B `0-1.8,4-6` steps
  56.7 ms at the join, past its 54.7 ms bound) and let through a hole of up to one audio packet,
  which grows without limit with large PCM packets. The concat demuxer places each part where the
  previous part's container ends, so the step is (that container's end − its last picture) + (the
  next part's first picture − its container start), read from each part's format and video
  packets (Matroska stores no stream durations): 33.3 + 13.3 + 10.0 = 56.7 ms there, what the
  joined file showed, and within 1 ms on every MP4, MOV, Matroska and MPEG-TS join measured.
  Steps inside a part stay within (frame/2, 1.5 × frame). Code: `cut.predicted_join_steps`,
  `cut.check_join`. Tests: `test_each_join_step_is_held_to_the_step_its_parts_predict`,
  `test_a_join_step_is_predicted_from_the_parts_containers_and_pictures`,
  `test_a_no_bframe_join_one_frame_plus_its_gap_long_passes_the_check`.
