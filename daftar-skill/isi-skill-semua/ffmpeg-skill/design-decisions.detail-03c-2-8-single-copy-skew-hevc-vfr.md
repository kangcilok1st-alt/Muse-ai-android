# Design decisions detail 03c — 2.8.0 single copies, skew, HEVC, the VFR guard, and the 3.0 defaults

Full 2.8.0 entries on single copies, skew, HEVC and the VFR guard. Each gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. The 2.x defaults in this file (edit list and keep-HEVC opt-in, average VFR guard) were inverted in 3.0.0, as its last entry records; the index file, `design-decisions.detail-03-2-8-to-2-10.md`, states the current defaults.

## 2.8.0 — cuts that say what they did (continued)

- **A single MP4/MOV copy keeps its edit list only with `--edit-list`; its report comes from the
  source's packets.** `make_zero` shows the keyframe's pre-roll. The plain copy writes an edit
  list that hides it, and its first presented frame was bit-identical to the source frame at or
  after `--start`. #306 made that the default. It is opt-in in 2.x because the default decides
  what a caller gets, measured against main: `nob.mp4 --start 1.13 --end 5.71 --tolerance 2`
  copied 172 frames (+1.153 s) and now 138 with the pre-roll hidden; `hevc_sdr --start 1.1 --end 4
  --tolerance 0.3` re-encoded (`hybrid`) and now copies; a 25-minute source `--start 601 --end 661`
  wrote 74.7 s and now 1.95 s. A player or tool that ignores edit lists also shows the stored
  pre-roll, so an edit-listed copy is not what every 2.x caller expects. So the default stays
  `-avoid_negative_ts make_zero` and is judged by the container's length, as in every 2.x
  release; `edit_list` is `false` and `stored_preroll_seconds` `null`. Two rules apply only under
  `--edit-list`: the copy is judged by its video (the container also counts a longer track), and
  a copy that starts where asked but ends past `--tolerance` re-encodes without offering another
  `--start`. What a copy stored is read from the source, not the output: `stored_preroll_seconds`
  is the first presented frame minus the presentation time of the keyframe the copy's seek lands
  on (measured: next entry), and a keyframe presented *after* the start (10.0, asked for 9.9 on
  the HEVC fixture) is a snap. Comparing the output's durations with and without the edit list
  was tried and does not work: a B-frame composition offset makes them differ even on a keyframe
  start. Code: `cut.seek_keyframe`, `cut.copy_presentation`. Tests:
  `test_an_mp4_copy_keeps_its_edit_list_by_default_and_shifts_to_zero_under_no_edit_list` (renamed in 3.0.0, when the edit list became the default),
  `test_an_mp4_copy_starts_its_picture_at_the_requested_time`,
  `test_an_edit_listed_source_cut_again_starts_where_asked`,
  `test_judging_a_copy_by_its_video_is_noted_even_when_it_then_reencodes`; main's
  `test_cut_json_reports_requested_vs_actual_and_mode` and `test_eval6_followups`, verbatim.
- **Where a stream copy begins is measured with the seek ffmpeg makes, not modelled.** #306
  predicted the landing as the keyframe with the largest ffprobe dts at or before the start. The
  MP4 demuxer seeks over its raw decode times, which are ffprobe's dts plus the reorder delay, so
  on B-frame H.264 (FFmpeg 6.1.1 and 7.0.2) `-ss 3.99` landed on the keyframe at 2.0, not on the
  one at 4.0 (dts 3.933), and only `-ss 4.0` reached 4.0; on the HEVC fixture `-ss 9.85` landed on
  8.0 and `-ss 9.9` on 10.0. The model got the second right and the first wrong: a single copy
  from 3.97 reported `start_snapped: false` with its picture 1.97 s early, its `--edit-list`
  variant reported no stored pre-roll, and a join from 3.95 failed its check (180 packets for 120)
  and was re-encoded after the copy was tried. `seek_keyframe` now runs `ffprobe -read_intervals`
  from the file's start_time + t, the same `avformat_seek_file` call as ffmpeg's input `-ss`, and
  takes the first keyframe it reads (ffmpeg's copy drops what comes before it). For a demuxer
  without `AVFMT_SEEK_TO_PTS` (Matroska, MPEG-TS) ffmpeg seeks 3/23 s earlier when a stream has
  a decode delay (`fftools` `ffmpeg_demux.c`), and so does the probe (`cut.seek_shift`): on a
  B-frame `.mkv` `-ss 4.05` lands on 2.0 and `-ss 4.2` on 4.0, as the probe says. A `--segments`
  plan starts each part at its measured landing, so a later start in the reorder delay is
  planned (a tolerance re-cut, or the hidden pre-roll re-cut) instead of failing its check. One
  ffprobe per segment start; the read never seeks earlier than ffmpeg does (a seek before the
  file's start skipped an edit-listed MP4's negative-pts keyframe). Code: `cut.seek_keyframe`,
  `cut.seek_shift`, `cut.plan_part`. Tests:
  `test_a_start_inside_the_reorder_delay_lands_where_ffmpeg_seeks`,
  `test_a_later_start_inside_the_reorder_delay_is_planned_not_tried`,
  `test_an_edit_listed_source_cut_again_starts_where_asked`.
- **A `--segments` tolerance re-cut names the nearest keyframes, as in 2.x.** 2.5.1 cut every part
  and the part that missed `--tolerance` filled `nearest_keyframes`. #306 judges every start in
  `plan_part` before any part is cut and re-cuts without `cut_one`, so the key was `null` for
  those runs (67 harness cases). The re-cut branch now lists `keyframes_near` each such segment's
  start, the same values 2.5.1 gave. `lossless_alternative` stays single-segment, as in 2.x.
  Test: `test_a_segments_tolerance_reencode_names_the_nearest_keyframes`.
- **Microsecond `-ss`/`-t` and the `--accurate` seek margin are defect fixes, on by default.**
  Both change what the default writes, and both only make it what was asked. `-ss` rounded to the
  millisecond missed a keyframe at 61/30 = 2.0333 s: `--start 00:00:02:01@30` seeked to 2.033,
  snapped back to the keyframe at 0 and re-encoded; it now copies from that keyframe. A video
  `--accurate` cut seeks a second early and drops the margin on the output side, because a seek
  straight to a start a few frames before a keyframe could land (the MP4 demuxer seeks over its raw
  decode times) on that keyframe and
  lost those frames. Tests: `test_a_millisecond_off_keyframe_start_is_seeked_to_the_microsecond`,
  `test_accurate_keeps_the_frames_before_a_keyframe`.
- **An A/V start skew on the default path is reported, not repaired.** Without `--edit-list` a
  copy keeps main's `make_zero` behaviour, including the Core Media HEVC case (3.7 s of sound
  with no picture) and the B-frame reorder delay (0.12 s on the HEVC fixture). Re-copying with
  the edit list when the skew is large was considered and rejected for 2.x: it would change the
  default output's timestamps, the thing `--edit-list` is opt-in to avoid. `av_start_skew_seconds`
  is always reported. On a stream copy only, a `notes` line names `--accurate` (and `--edit-list`
  for a single `.mp4`/`.mov` copy whose start snapped) when the skew is more than max(2 frames,
  0.1 s) away from the source's own skew where the copy's picture starts: at the keyframe the copy
  began from, or at `--start` under `--edit-list`. A track that starts late by design (the 0.355 s
  late-audio fixture cut from 0, or from 0.3, which snaps back to the same keyframe and writes the
  same copy) is what was asked for, not a copy that began on packets the streams do not share. A
  re-encode gets no note: it starts both streams where the source has them (the re-cut pads the
  audio to each segment's origin), and the note told `--accurate` runs to re-run with
  `--accurate`. Code: `cut.av_skew`, `cut.source_skew`. Tests:
  `test_an_mp4_copy_keeps_its_edit_list_by_default_and_shifts_to_zero_under_no_edit_list`,
  `test_a_source_whose_audio_starts_late_is_not_reported_as_a_skewed_cut`,
  `test_a_snapped_copy_is_compared_with_the_source_where_it_landed`,
  `test_a_reencode_never_carries_the_copy_skew_note`,
  `test_av_skew_names_the_edit_list_only_where_it_would_help`.
- **A re-encoded cut keeps an SDR HEVC source HEVC only with `--keep-hevc`.** A cut is a trim, so
  a re-encoded segment could come out in the codec of the source and of any copied segment beside
  it; x264 for every SDR source turns an iPhone clip into H.264. #306 made HEVC the default, which
  changed what an existing call writes (`hevc_sdr --start 2 --end 4 --accurate` gave h264 on 2.5.1
  and hevc with #306), so within 2.x it is opt-in: `source_codec_video_args(..., keep_hevc)` calls
  `encoder_args("hevc")` (x265 8-bit BT.709, VideoToolbox under `--hw` with the CPU line recorded
  for the fallback) only when the flag is set, the source is HEVC and not `bt2020_or_hdr`;
  everything else takes `video_args`, the line every editing tool uses. An HDR, HLG or BT.2020-SDR
  source gets the same Main10 line either way, and `--codec` always wins. The contract's `cut`
  capabilities keep 2.5.1's x264 and HDR x265 entries, the x265 one extended by "with
  `--keep-hevc` on an HEVC source". Tests:
  `test_a_reencoded_cut_of_an_sdr_hevc_source_stays_hevc_unless_no_keep_hevc` (the default
  pin, inverted in 3.0.0), `test_a_reencoded_cut_of_an_sdr_hevc_source_stays_hevc`,
  `test_codec_h264_still_overrides_the_source_codec`, `SourceCodecArgsTests` (including
  `test_cut_passes_keep_hevc_to_the_encoder_and_composes_with_hw`).
- **A chunked join restates `hvc1`, by default.** A `--segments` re-cut of more than 32 segments
  encodes Matroska chunks and copies them into the output; out of Matroska into MP4 that copy
  writes `hev1`, which Apple players refuse. 2.5.1 had no chunks (its re-encodes wrote `hvc1`
  directly), so this is a defect in #306's chunking, not in a release; it is fixed by default
  because every HDR source's re-cut is HEVC Main10 with no flag, and a chunked join of it would
  otherwise be the first 2.x output tagged `hev1`: `_join_chunk` returns its codec arguments and
  the final copy into `.mp4`/`.mov`/`.m4v` repeats their `-tag:v`. Tests:
  `test_a_chunked_hdr_join_keeps_the_hvc1_tag_by_default` (HLG, no flag),
  `test_more_segments_than_one_call_takes_are_joined_in_chunks` (`--keep-hevc`).
- **The VFR guard stays the average check by default; the sampled measurement is `--vfr-guard
  sampled`.** `r_frame_rate` against `avg_frame_rate` is a whole-file average: a phone clip at
  29.98 against a nominal 30 trips it, and one long last frame does too. #306 replaced it with
  `measure_frame_timing`, which reads packet timestamps (no decoding) in up to five 6 s windows
  and requires every interval within a tick (1 ms at least, half a frame at most) of its window's
  median; the half-frame cap is there because a 1/fps time base makes one tick a whole frame.
  As the default that changed what existing calls write in both directions: a 0.5 s
  constant-rate clip that 2.5.1 copied re-encoded (`vfr_inconclusive`, 11 intervals where 20 are
  needed), and the suspected-but-constant `vfr_false_positive.mp4` that 2.5.1 re-encoded copied.
  So within 2.x the guard is a choice. `average` (default) is 2.5.1's guard: the suspected source
  re-encodes as `--accurate`, reason `vfr`, and stderr still says "variable-frame-rate"; only
  then is the timing sampled, and reported in `vfr_check` with `guard`, plus a `notes` line naming
  `--vfr-guard sampled` when the sample is constant. A source the average check passes is not
  sampled, so the default costs what it did, and a copy join of it checks its steps as constant
  timing. `sampled` is #306's guard (re-encode on `vfr` or `inconclusive`), and `off` is #306's
  unreleased `--vfr-copy` (which never shipped and is gone): for an eligible copy cut it samples the
  timing but keeps the stream copy. VFR confined to the unsampled
  stretches is missed by `sampled`; that was accepted because a copy is lossless and `--accurate`
  is always available. The reads are shaped by how `-read_intervals` behaves: it resolves a
  seek, and a relative end, against the keyframe it lands on, so windows name an absolute end and
  keep only frames from their own start, and the first window does not seek (a seek to 0 on an
  edit-listed MP4 skipped its negative-pts keyframe). Code: `cut.main()` (the guard),
  `_common/probe.py` `classify_frame_timing`, `measure_frame_timing`. Tests:
  `test_vfr_is_conformed_to_cfr_on_cut_and_fit` (2.5.1's, verbatim),
  `test_a_short_constant_clip_copies_under_average` (`--vfr-guard average` since 3.0.0),
  `test_a_suspected_but_constant_source_reencodes_under_average_and_says_sampled_would_copy`,
  `test_the_default_guard_is_sampled`,
  `FrameTimingTests`, `VfrGuardTests` (`--vfr-guard sampled` / `off`).
- **A segment past the video's end is held or trimmed, like a join.py clip; `--accurate` joins in one
  encode.** Both concat routes start the next segment after the longer stream of this one, so a
  segment whose sound outruns its picture opened a hole (0.355 s; and one AAC frame at every
  `--accurate` join, because each part was encoded on its own). `clip_length`'s rule decides: under a
  frame past the video's end, the segment ends with the video; more, its last frame is held for the
  sound, which only the re-cut can do. The last segment keeps the source's tail. The video's end is
  on the cut's clock: stream start + duration − the file's start_time. Its test source starts both
  streams at 10 s with PCM audio: a copied AAC track's priming started the file 21 ms before its
  video on FFmpeg 6.1 and not on later versions, which changed the frame count. Tests:
  `test_a_segment_past_the_video_end_holds_its_last_frame_in_a_copy_join` and siblings,
  `test_an_accurate_join_has_no_hole_at_its_joins`.
- **Decided for 3.0: the defaults #306 measured better, and the meanings it wanted.** 2.x keeps
  every key's meaning and every default's behaviour, so these wait for the next major, where
  each is a documented breaking change: `--edit-list` becomes the default for a single
  `.mp4`/`.mov` copy; `--keep-hevc` becomes the default, so a re-encoded cut of an SDR HEVC
  source stays HEVC; `--vfr-guard sampled` becomes the default, so a stream copy is refused on
  measured frame timing rather than on the whole-file average; `keyframe_snapped` takes
  `start_snapped`'s meaning (the presented start moved) and `precision` takes
  `least_exact_precision`'s (the least exact segment). 3.0.0 applied all five (see
  "3.0.0 — the floors rise" in `design-decisions.detail-01e-2-0-3-0-and-review-2026-09-14.md`).
