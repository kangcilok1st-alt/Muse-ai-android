# Design decisions detail — Smart cut, source carry, outside reports

Full entries from `design-decisions.detail-05-3-1-5-to-3-3.md`: behaviour, rationale,
code and the test that pins each. Report one only if its rationale no longer holds, and
say which sentence is wrong. When a decision changes, edit it here.

## After 3.2.1 — a smart cut that re-encodes only the partial GOPs

- **Only H.264 that libx264 here can reproduce is cut smart; everything else falls back, saying why.**
  A re-encoded part and the copied GOPs are decoded as one stream, so the part has to have the
  source's parameters: profile (Baseline/Main/High), level, 8-bit 4:2:0, frame size, SAR, colour tags.
  It also has to have the source's reorder depth (`has_b_frames`). Each part's decode times run
  ahead of its presentation times by that depth, so parts of different depth would collide in
  decode order at a join. The x264 line sets `bframes`/`b-pyramid` to give the same depth, and
  every part is probed against the source. HEVC, 10-bit, 4:2:2/4:4:4, interlaced, variable-rate
  and HDR sources are not matched. Neither is an open GOP at a copy boundary, whose leading frames
  decode after the keyframe. These are re-encoded in full, as `--accurate` would, with `smart.reason`
  and a `reason_code`; they are not refused, because the caller asked for a cut. Code:
  `_smartcut.ineligible()`, `x264_line()`, `plan_segment()`.
- **The parts travel as MPEG-TS, so the parameter sets switch in-band.** An MP4 or Matroska part
  carries one SPS/PPS out of band, and a concat of the encoder's part and the source's packets would
  decode one of them with the other's. In MPEG-TS every keyframe carries its own, and the output
  keeps them in-band. The delimiter NAL units the TS muxer adds are removed again (`filter_units`). The
  output's MP4 time scale is set to the source's time base (`-video_track_timescale`); a Matroska
  output has Matroska's own 1/1000 and is checked against that (#462 A45).
- **Verified against the source, not trusted.** Each check below would catch a different way the
  join can go wrong:
  - a frame dropped or repeated at a join (the count and the frame grid);
  - a copy that started or stopped on the wrong packet (packet MD5s against the source's, with
    SPS/PPS/AUD removed on both sides);
  - a decoder that used the wrong parameter set after a join (framemd5 of each re-encoded part as
    written, and of the first 300 frames of each copied part from the source, against the output).
    The cap (`DECODE_CHECK_MAX_FRAMES`) is there because a wrong parameter set shows from the first
    frame after the join, and a long copied part (several GOPs, or one 10-second GOP) would
    otherwise cost a decode of its own.
    Both sides must hold all the frames asked for; two equally short lists are not a match.

  A failed check is a fallback, never a warning on a written file: the smart result is written
  beside the output and moved into place only once it passes.
- **The sound is cut from the source and encoded once.** A packet copy of AAC lands on 21 ms
  packet boundaries and carries encoder priming into every join. The sound is trimmed on the
  picture's frame grid, as the `--accurate` re-cut does, and encoded in the same command that joins
  the picture. The saving is in the video, which is where the time and the quality go. Each
  segment's sound is padded to its picture's length, so a track that ends early cannot pull the
  next segment's sound forward. A segment whose picture starts more than a frame after it (video
  that starts after its sound) falls back (`av_offset`): trimming the sound on the picture's grid
  would drop the sound before the picture, which the full re-encode keeps.
- **`--fps` stays a number in this change.** `join.py --fps 30000/1001` needs `--fps` to take a
  rational, but the MCP schema publishes `--fps` as `number`, and a rational needs it to become a
  string or a union, which the contract's type set does not allow. That is a contract decision for
  its own change; a float `--fps` is unchanged.

Tests: `SmartCutTests` in `tests/test_cut_copy.py`.

## After 3.2.3 — what the output lost from its source is said (#401)

- **`source_carry` is a report in `emit()`, not a per-tool fix and not a check.** #401 listed a
  dozen tools that drop a subtitle track, chapters, a cover picture, `creation_time`, a language
  tag or surround channels and still say `verified: true` with no note. Fixing each drop is
  per-tool work with its own decisions (a retimed cut cannot copy cues as they are). The shared
  part is that the loss must be *said*, so `emit()` compares the first input's items with the
  written file's, whichever tool, encoder or FFmpeg version dropped them. It does not touch
  `verified`: several drops are deliberate and documented (the entry "Subtitle/data tracks are
  kept where the picture's timeline is untouched and dropped where it is retimed"), and a check
  that fails on a decision would train callers to ignore it.
- **Content raises a warning; tags are only listed.** A lost subtitle track, chapter list, cover
  picture or surround layout records `source_items_dropped`. `creation_time`, the audio language
  and the start timecode are listed under `dropped` without a warning: every camera file carries a
  `creation_time` and FFmpeg drops it on any write that does not ask for `-map_metadata`, so the
  warning would fire on every real run and stop being read.
- **Not said twice.** Where the tool already reports the subtitle loss (`dropped_non_av_streams:
  true`, the `non_av_streams_dropped` fallback), `subtitles` is under `dropped` but adds no warning.
- **Absent for a source with none of the items**, so every result document for a plain source is
  what it was. Stereo and mono are not an item: `audio_channels` is compared for a surround
  source only.
- **Not compared:** two or more inputs with a picture or sound (which one's items the output
  should carry is the tool's choice; a tool's own output read back as an input, as `cut.py` does,
  is not a second source), a still or GIF output, a dry run, and an item bound to a stream the
  output does not have (a sound-only extract has no subtitle track or timecode to lose).
- **A chapter list kept but not retimed counts as kept.** The comparison is a count; whether the
  chapters still point at the right moments is a later, per-tool measurement.
- **A start timecode is compared by its value, and moves with the start of the picture.** FFmpeg
  copies the video stream's `timecode` tag and the MOV/MP4 muxer rebuilds a tmcd track from it, so
  a cut from 1 s was stamped with the source's 01:00:00:00 on frame 30 and listed as kept. A tool
  that starts the output on a later frame writes that frame's label (drop-frame where the source
  is): a single-range `cut` (its first frame at or after `--start` for a re-encode or an
  edit-listed copy, the keyframe for a copy that shows its pre-roll), `fit --method trim`,
  `sync --trim-second` (a padded head counts back before the source's start) and so a
  `render.py` clip with an `in`. A join of several ranges writes none: a timecode counts on from
  its first frame, so after the first join every label would name the wrong source frame, and a
  conform by timecode would land there. A stream copy out of MXF writes the label of the keyframe
  it lands on like any other (#696: its demuxer seeks by pts, as MOV's, so `cut.seek_shift` asks
  for no earlier time; `-ss 1.5` lands on the 1.44 s keyframe, 01:00:01:11 from 01:00:00:00); where
  no label is written `source_carry` lists the timecode as dropped (an MXF, which always writes
  one, reads 00:00:00:00). The label is read at
  the source's rate and written at the rate the output is delivered at (`fit --fps`, a VFR source
  conformed): 01:00:00:12 at 25 fps is 01:00:00:24 at 50, and a fit that changes the rate writes
  it even without a trim, leaving the source's tmcd track behind. A start before a picture that
  starts after the file's origin is that picture's first frame; only a padded head counts back.
  Code: `_common.timeline.output_timecode_args()`, `cut.first_frame_from()`. Tests:
  `test_a_tool_that_moves_the_start_moves_the_start_timecode`,
  `test_the_start_timecode_is_counted_at_the_rate_fit_delivers`,
  `test_a_cut_before_a_late_picture_keeps_the_start_timecode_of_its_first_frame`,
  `test_a_stream_copy_cut_of_an_mxf_keeps_the_start_timecode_of_the_keyframe_it_lands_on`.
  Code: `_common.emit.source_carry()`, `_common.probe.carry_inventory()`. Test:
  `test_source_carry_says_what_the_output_lost_from_its_source`.

## After 3.2.3 — two reports from outside (#436, #437)

- **A `force_style` Alignment is the legacy SSA number, a Style line's is the numpad one.**
  `caption.py` keeps two tables: `ALIGN` for the ASS file it writes (`--text`, `--transcribe`,
  karaoke) and `FORCE_STYLE_ALIGN` for the SRT burn. They agree on the bottom row only, which is
  why the default placement hid the bug. Measured on libass 0.17.1 (FFmpeg 6.1.1) and reported on
  FFmpeg 9.0.2. Code: `caption.FORCE_STYLE_ALIGN`. Test:
  `UserReportTests.test_caption_srt_position_lands_where_it_says` (the text's bounding box on the
  burned frame, for all seven positions).
- **An odd-sized BT.601 source is padded to even for its matrix conversion and cropped back to
  its own size, not cropped or scaled.** The `colorspace` filter refuses an odd frame, and it has
  to come first in the graph (it converts the source's own pixels). Padding by one row or column
  and cropping it off again after the conversion loses and resamples nothing (a 4:2:0 frame's
  chroma planes are the same size either way), so a caller's own rectangle (`crop.py --x 1
  --width 628` on a 629-wide source) still addresses the pixels it measured; a first version
  cropped the edge off and shifted such a rectangle. The odd axis is read after the rotation swap
  FFmpeg applies before the graph. `_MATRIX_FILTER_RE` accepts the wrapped form, so the code that
  folds the conversion into a tool's own `-vf` still finds it (without that the command carried
  two `-vf` and the second replaced the tool's graph). Code:
  `_common.color.bt709_matrix_filter()`. Test: `UserReportTests.test_insert_takes_an_odd_sized_jpeg`.
