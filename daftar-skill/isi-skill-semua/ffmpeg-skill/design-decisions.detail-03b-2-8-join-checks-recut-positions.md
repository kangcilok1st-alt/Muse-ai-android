# Design decisions detail 03b — 2.8.0 join checks, the re-cut, and named positions

Full 2.8.0 entries on join checks, the re-cut and named positions. Each gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong.

## 2.8.0 — cuts that say what they did (continued)

- **A copy join's sound is checked against its picture, part by part.** Matching audio packet
  hashes to the source on keyframe-aligned `0-2,4-6,8-10` copy joins, each part's sound minus
  picture shift measured 0.3 ms (B-frame H.264, AAC; closed-GOP HEVC), 0–0.64 ms (no-B H.264),
  0 (audio 0.379 s late; audio leading by 0.2 s), and 0 / +16.0 / +53.3 ms for B-frame H.264 with
  `pcm_s16le` in a `.mov`, which #306 passed as `ok: true` with 180/180 frames. `check_join_audio`
  reads `a:0` packets with `-show_data_hash CRC32` for the join and for source windows around each
  part's start keyframe; for each part, the first run of 8 packets from 0.25 s into it that
  appears exactly once in the source within ±0.5 s of where the video's shift puts it gives the
  audio shift. More than 5 ms from the video's shift fails the check and re-cuts the join. A part
  with no unique run (digital silence, a periodic tone, a part too short) is unmeasured
  (`null`), not failed, so silence makes the check blind there. The source stream hashed is the
  one the join copied: FFmpeg's default selection copies the audio stream with the most channels,
  not always `a:0` (a 6-channel PCM `a:1` beside a stereo AAC `a:0` was copied, every part went
  unmeasured, and a join 16 and 53 ms off passed), so the check hashes the source streams with
  the joined audio's codec, channels and sample rate, in turn, until one measures a part. An
  MPEG-TS source's AAC carries an ADTS header that the copy into MP4/MOV/Matroska strips, so no
  hash matched; its packets are hashed without it (from `-show_data`; zlib's CRC32 is ffprobe's).
  `ok` is the conjunction, and `join_check` carries only its documented keys. Cost: about 0.5 s
  on a 3-minute join. Code: `cut.check_join_audio`, `cut.copied_audio_streams`,
  `cut.audio_packet_hashes`. Tests: `test_the_audio_check_hashes_the_stream_the_join_copied`,
  `test_the_audio_check_measures_aac_out_of_mpeg_ts`,
  `test_an_adts_header_is_left_out_of_the_hashed_payload`,
  `test_a_matroska_join_is_checked_and_recut_when_it_is_wrong` (the key set),
  `test_a_join_whose_sound_drifts_off_its_picture_fails_the_check_and_is_recut`,
  `test_a_clean_join_passes_the_audio_check_part_by_part`,
  `test_the_audio_check_measures_each_parts_sound_against_its_picture`,
  `test_a_part_whose_packets_repeat_is_unmeasured_not_failed`.
- **The join reads the source's packets only around the segments.** #306 read every video packet
  of the source for each `--segments` run, so the cost followed the source's length: on a
  25-minute 720p30 H.264 source (`-g 60 -bf 3`, AAC, 954 MB, 45,000 video packets, 4 vCPU,
  FFmpeg 6.1) the whole read took 2.9 s with the page cache dropped and 1.1 s warm. Now one ffprobe
  per merged window `[start − M, end + M]`, M = max(10 s, 2 × `--tolerance`), absolute times; for
  `60-120,600-660,1200-1260` the three windows read 7,200 packets in 0.5 s cold or warm; the
  whole join took 4.9–5.1 s against 5.2–5.7 s (it now also checks the audio), and its `--dry-run`
  0.7 s against 1.4 s. A window that lacks the landing keyframe, a whole GOP after it, or the first
  keyframe at or after the end with a whole GOP after that is widened ×4, up to three times, and
  then the whole file is read. The window at the file's start does not seek (a seek there skips an
  edit-listed MP4's negative-pts keyframe, as `measure_frame_timing` found); packets a later
  window's seek reads again are dropped; `gop_is_open` and `reorders` do not take a window's end
  for the file's end or the next packet; the cache key is (source, windows). Code:
  `cut.video_packets`, `cut.packet_windows`, `cut._windows_cover`. Tests:
  `test_the_packets_read_around_segments_plan_as_the_whole_file_does`,
  `test_packets_are_read_in_windows_widened_until_the_plan_has_its_gops`,
  `test_a_gop_longer_than_every_window_reads_the_whole_file`,
  `test_the_first_window_never_seeks_and_windows_merge`,
  `test_a_gop_cut_off_by_a_read_window_is_not_judged_closed`,
  `test_reorders_is_judged_within_each_read_window`.
- **A checked join is written beside the output and renamed into place.** #306 wrote it in the
  temp directory and copied it (about 2 s for a 240 MB join). It is now a hidden sibling of the
  output (`.<name>.ffskill-join-<pid>.<ext>`), renamed with `os.replace` under the output's lock
  by `place_output(..., move=True)` (a rename that fails falls back to the copy), and removed
  whatever happens. A failed check still never costs an `--overwrite` target. Code:
  `runner.place_output`, `runner.sibling_temp`. Tests:
  `test_a_checked_join_is_renamed_into_place_under_the_outputs_lock`,
  `test_a_checked_join_is_placed_under_the_outputs_lock`,
  `test_a_checked_join_is_renamed_into_place_not_copied`.
- **The re-cut cuts on the source's frame grid and states its frame rate.** Each segment runs, for
  both streams, from the first frame at or after its start to the first at or after its end (the
  frames it holds); the video trim sits half a frame before those points, so no FFmpeg version
  rounds a boundary frame in or out. A start between frames placed the segment's pictures half a
  frame off the output's grid, and FFmpeg 6.1's constant-rate output duplicated one (65 frames for
  64). `-r` is the source's `r_frame_rate`: FFmpeg 7.0 encoded the trimmed, concatenated pictures
  at 25 fps and dropped frames (98 for 117). Both streams still shift by one constant. Tests:
  `test_a_short_segment_across_a_bframe_keyframe_never_cuts_a_negative_length`,
  `test_the_recut_cuts_on_the_frame_grid_and_states_the_sources_rate`,
  `test_mismatched_parts_are_recut_from_the_source_with_exact_boundaries` (on 7.0).
- **A time written in milliseconds is the frame it reads back to (#653).** `cut.py` cuts each start
  and end on the nearest frame when that frame is within half a millisecond either way: at
  30000/1001, `--start 1.902` keeps the frame at 1.9019 s, as `--start 1.9019` does, and `--end 1.935`
  is the frame at 1.93527. Never a frame before the first one, and a moved end is still capped at the
  media's end. A time further from a frame still begins on the next one, and a cut under one frame is
  still refused. `requested_start` and `requested_end` stay what was asked. The move is in `cut.py`
  and not in the shared `grid_at_or_after`: `fit.py --duration 1.0014` on a 25 fps clip keeps 26
  frames (`test_a_window_or_a_length_on_a_frame_time_keeps_that_frame`), and a tolerance in the
  helper made it 25. Test: `test_a_time_given_in_milliseconds_is_read_back_to_its_frame`.
- **The same reading for every named position (#653's siblings).** `decision.on_frame` is that
  rule in one place, and `freeze.py --at`, `broll.py --at` (and the cutaway's end) and
  `speedramp.py`'s segment bounds go through it, as `cut.py` does. Not a length: `fit.py --duration`
  and the other callers of `grid_at_or_after` are as they were. Pinned by
  `test_a_position_given_in_milliseconds_is_its_frame_in_the_tools_that_take_one`.
- **Both streams of a segment shift by one constant.** A per-stream `PTS-STARTPTS` moved an
  audio track that starts 0.379 s after its video 0.379 s early. The re-cut shifts video and
  audio by the same seek margin and pads the audio to the segment origin
  (`aresample=async=1:first_pts=0`). Test: `test_a_delayed_audio_track_keeps_its_offset_through_the_fallback`.
- **The re-cut seeks a second early.** The MP4 demuxer seeks over its raw decode times, so on a keyint-60
  HEVC file with 4 B-frames `-ss 9.9` began at the keyframe at 10.0 and lost three frames; an
  input `-t` likewise stops reading before late-stored B-frames. Test:
  `test_more_segments_than_one_call_takes_are_joined_in_chunks` (it crosses that boundary).
- **At most 32 segments per ffmpeg call, chunked through Matroska with PCM audio.** Each segment
  is its own input (a file handle, demuxer and decoder), and macOS shells default to 256 open
  files. MP4/AAC chunks copy-joined put the video 23 ms behind the audio (encoder priming per
  chunk); PCM chunks carry none, and the audio is encoded once for the final file.
- **A video cut or segment shorter than one frame is refused (defect fix, on by default).** There
  is no picture to cut: on 2.5.1 `--start 1 --end 1.01` on 30 fps video wrote one whole frame
  (44 ms longer than asked) and `--segments 1-1.01,3-4` wrote 31 frames, both reported
  `completed`. A copy lands on a whole GOP and a re-encode on one frame or none, so neither is what
  was asked; the refusal (`kind: input`, before ffmpeg runs) follows 2.x's refusals of a caption
  burn that draws nothing and of blank graphics text. A cut to an audio output is not refused: sound has no frame.
  Code: `cut.main()`. Tests: `test_a_segment_shorter_than_a_frame_is_refused`,
  `test_a_single_cut_shorter_than_a_frame_is_refused_but_not_to_audio`.
