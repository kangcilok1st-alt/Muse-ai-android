# Design decisions detail — Geometry, text, time — 3.1.5 and 3.1.7

Full entries from `design-decisions.detail-05-3-1-5-to-3-3.md`: behaviour, rationale,
code and the test that pins each. Report one only if its rationale no longer holds, and
say which sentence is wrong. When a decision changes, edit it here.

## 3.1.5 — square pixels, and the geometry audit (#411)

- **A tool that sizes, crops, places or draws on the picture works on square pixels at the
  display aspect; a tool that only re-encodes keeps the stored size and its SAR.** DV, HDV and
  XDCAM 1440x1080, and DVD store non-square pixels (`sample_aspect_ratio`, which `probe.py` now
  reports). Every scaling tool used to fit the stored size as if its pixels were square and then
  `setsar=1`, so the picture came out squashed, and caption / overlay / graphics drew glyphs the
  player then stretched 1.78x. Of the two consistent answers (normalise, or carry the SAR through
  every graph), normalising is the one a filter graph can keep: `overlay`, `xstack`, `hstack`,
  `concat`, `drawtext` and libass all place in stored pixels, so carrying the SAR would mean
  correcting every coordinate and every font size in every tool. So the picture is scaled to
  square pixels first, keeping its height (1440x1080 at 4:3 is 1920x1080; 720x480 at 8:9 is
  640x480; the width rounds to even), and every size, rectangle and margin is in that frame --
  the frame `look.py` shows and `cropdetect.py` measures, so `crop.py --x/--y/--width/--height`
  and `redact.py` rectangles mean what a reader of the sheet sees. A tool that does not touch
  geometry (`cut`, `color`, `denoise`, `pad`, `freeze`, `export --no-scale`, a stream copy) keeps
  the stored size: the encoder writes the SAR through and the player shows it right. The scale is
  said once in `notes` ("stores non-square pixels (SAR 16:9): its 360x360 picture was scaled to
  640x360 square pixels"). Code: `_common.probe.display_size()`, `square_pixels()`,
  `square_pixels_note()`, used by fit, export, crop, join, broll, multicam, insert, sequence,
  grid, look, scenes --sheet, caption, overlay, graphics, redact, proxy, cropdetect, straighten,
  waveform --image and render's timeline frame. Tests: `GeometryAuditTests` (test_editing.py),
  `GeometryAuditPictureTests.test_text_tools_draw_on_square_pixels`,
  `test_grid_squares_a_non_square_pixel_cell`, `GeometryAuditAnalysisTests.test_look_shows_a_non_square_pixel_source_at_its_display_aspect`,
  `GeometryAuditDeliveryTests`.
- **An EXIF-rotated still is sized as ffmpeg shows it, upright.** FFmpeg 6.1 already reads the
  JPEG Orientation tag into the decoded frame's display matrix and autorotates on decode, but
  `-show_streams` has no rotation for it, so `insert.py` cropped a landscape window out of a
  portrait photo. `probe()` reads the first decoded frame's rotation for a still (an image2 or
  `*_pipe` demuxer: one extra ffprobe of one frame) and reports it as `rotation`, so every tool's
  existing rotation handling applies; the picture itself is left to ffmpeg's autorotate, exactly
  as for a phone video (2.10.7). Code: `_common.probe._still_rotation()`. Test:
  `test_insert_turns_an_exif_rotated_still_upright`.
- **`overlay.py --text` wraps a line wider than the frame, and says so.** drawtext never wraps;
  graphics.py and caption.py break text with the shared phrase wrapper, and overlay now does too,
  between the side margins (an explicit `x,y` position counts from x) at `--font-size`, with
  `slice_overlong`. Text that fits is unchanged; a wrapped run says "wrapped to N lines" in
  `notes`, since the width is the averaged advance table's estimate. graphics.py's `title`,
  `lower-third`, `chapter` and `bug` now go through its `wrapped()` as `sticker`, `hook` and `meme`
  already did, and the lower-third bar widens (up to the margins) to the widest wrapped line.
  Tests: `test_overlay_text_wraps_to_the_frame`, `test_graphics_title_wraps_a_long_title_and_subtitle`,
  `test_graphics_lower_third_wraps_inside_the_margins_and_widens_its_bar`,
  `test_graphics_chapter_chip_wraps_between_the_margins`.
- **A grid label is drawn with a font that covers its own script, and a label wider than its
  cell is shortened from the end with an ellipsis.** The label is right-aligned, so a long one
  used to lose its start off the cell's left edge; the start is the part that tells takes apart.
  `font_used` is the first label's choice; labels that needed different fonts are named in a
  note. Thai is drawn by drawtext here (a filename label on a comparison artefact, not a
  delivery), so its marks are not shaped. Tests: `test_grid_keeps_the_start_of_a_long_label`,
  `test_grid_label_font_covers_its_script`.
- **`freeze.py --at T` holds the frame shown at T** (the first frame whose time is at or after
  T), not the frame before it, so a freeze on a cut holds the new shot. The held frame is a segment
  of its own, cloned (`tpad`) before its `setpts`, as `reverse.py`'s held last frame is: from FFmpeg
  7.0 `setpts` leaves the frame rate unknown and frame durations 0, so a clone after it lands on
  one timestamp and is dropped. The held frame is taken as the first frame after the cut's
  half-frame tolerance (`trim=end_frame=1`), not a one-frame window, so a variable-frame-rate gap
  at the cut still yields one; with no frame at or after T (no `--at`: the clip's end) `--mode
  insert` holds the last frame as `--mode extend` does. Tests:
  `test_freeze_at_holds_the_frame_shown_at_that_time`, `test_freeze_without_at_holds_the_last_frame`,
  `test_freeze_holds_a_frame_on_a_variable_frame_rate_gap`.
- **hh:mm:ss:ff still counts from the file's first frame, not from a start timecode** (the time
  grammar is unchanged). When a four-part time reads past the end of a source that carries
  a start timecode, the refusal's `hint` says so and names the frame from the file's start that
  the source timecode is. A time in another input than the first (a B-roll's `--from`, an
  overlay layer's `--place` range) is judged against that input's own timecode and length
  (`time_arg(..., source=meta)`). Code: `_common.decision._remember_smpte_hint()`, `emit.die()`.
  Tests: `test_a_smpte_time_past_the_end_of_a_timecoded_source_names_its_start_timecode`,
  `test_the_smpte_hint_names_the_timecode_of_the_input_the_time_is_in`.
- **look.py's contact sheet reads its stamps off the file's own timestamps** (`-copyts
  -start_at_zero`), not pts plus the seek: an input `-ss` resets an MPEG-TS's timestamps
  differently from an MP4's, and the sheet of a TS was stamped one seek late. `scenes.py --sheet`
  picks each scene's first frame by its time, not by start x average fps as a frame number,
  which named another frame on a variable-frame-rate source. `look.py --compare` letterboxes both
  pictures into boxes as tall as the taller one instead of stretching the first to the second's
  size. Tests: `test_contact_sheet_stamps_count_from_the_file_start_on_mpeg_ts`,
  `test_scenes_sheet_picks_each_scene_start_by_time_on_vfr`, `test_compare_keeps_each_pictures_aspect`.
- **broll.py scales an odd-sized A-roll to even up front** (`odd_dimensions_scaled_even`, the
  runner's code): the runner's even-scale retry reaches a `-vf` only, and broll's
  `filter_complex` failed unclassified. Test:
  `test_broll_scales_an_odd_sized_a_roll_to_even_and_records_it`.
- **Wrapping measures width; height is said, not fitted** (#416 review). `overlay.py --text` and
  `graphics.py --template title` wrap to the width and do not shrink the font to the height: a
  block that comes out taller than the frame, or text placed too near an edge to wrap at all, is
  drawn as asked and named in `notes` (the size is the caller's choice; the estimate is the
  averaged advance table's). Tests: `test_overlay_text_says_when_it_still_does_not_fit`,
  `test_graphics_title_says_when_the_wrapped_block_is_taller_than_the_frame`.
- **`straighten.py --fit crop` scales by |cos| + max(W/H, H/W) |sin|** of the displayed frame: the
  window turned back by the angle must fit the scaled frame on both axes; |cos| + |sin| is a
  square's factor and left two corners black on 16:9 (#416 review). The output is the displayed
  frame's own size (to even), with square pixels: the scale is rounded up to even so it still
  covers the window, where `trunc(iw/s/2)*2` after `scale=iw*s` lost 2 px on each axis (audit
  A235). Tests: `test_straighten_crop_fit_covers_all_four_corners_of_a_wide_frame`,
  `test_straighten_crop_writes_the_source_size_with_square_pixels`.
- **`loop.py` has no repeat cap** (#416 review): the concat list costs one ~100-byte line per
  repeat against an output that costs a whole clip per repeat, so any count whose list strains
  memory asks for an encode that fills the disk first; `-stream_loop` had no cap either.

## 3.1.7 — the same mechanisms, where the earlier fixes did not reach (#414)

- **`silence.py --margin` is kept around silences only, not around filler spans.** A filler cut is
  the word plus `--filler-pad`; taking 0.2 s off each side as well turned every word narrower than
  2 x `--margin` inside out (overlapping keep ranges, kept longer than the input, the word still
  there and reported as removed). The margin is applied to each silence before the merge
  (`inside_margin`), and a silence too narrow to hold two margins removes nothing. Code:
  `silence.inside_margin()`, `silence.keep_ranges()`. Tests:
  `test_filler_margin_does_not_swallow_a_short_filler`,
  `test_a_silence_narrower_than_two_margins_removes_nothing`.
- **A transcript is on the file's clock.** The speech engine's 16 kHz WAV (and `--karaoke`'s
  word-energy decode) pads a sound that starts late (`aresample=async=1:first_pts=0`), as
  `decode_pcm_mono` does since #409, so cue and word times count from the file's start. A Whisper
  transcript with no text is `no_speech` for `--filler` as for `caption.py`; one with text and no
  word timings is still a build without them. Code: `asr.engine_wav()`,
  `asr._whisper_heard_nothing()`. Tests: `FakeWhisperCppTests`,
  `test_word_timings_from_silence_are_no_speech_not_a_build_without_them`.
- **An exported timeline counts source positions from each source's start timecode, at its own
  rate.** Project times still count from the file's first frame;
  the export adds the source's start timecode, so a conform finds the frames: EDL source
  timecodes are the clip's own frames from its timecode (drop-frame labels, `;`, where the source's
  timecode is drop-frame; the record side stays `FCM: NON-DROP FRAME`), the FCPXML asset `start`
  is that timecode and OTIO's `available_range` starts there. An `out` past a source's end ends
  at it, with a note, because the render's `cut.py` clamps it; an `in` at or past the end is
  refused as `cut.py` refuses it. A chapter `metadata.py` would refuse (at or past the end, or not
  after the one before) is refused, which is what "Neither path accepts a time the other refuses"
  already said. A music bed's own timecode is not read (an audio file rarely carries one). A
  start timecode the source's rate cannot have (frame 29 at 25 fps, a frame drop-frame counting
  skips) is read as none, as `probe()` skips a malformed tag, and the EDL `M2` speed is in the
  clip's own frames per second, the rate its source labels count in. Code: `timeline.build()`,
  `timeline.start_tc_frames()`, `timeline._tc_label()`. Tests:
  `test_the_source_start_timecode_is_carried_into_every_format`,
  `test_a_start_timecode_that_does_not_exist_at_the_source_rate_is_not_read`,
  `test_edl_source_timecodes_are_at_each_clips_own_rate`,
  `test_a_clip_out_past_the_media_end_ends_at_the_media_end`,
  `test_a_chapter_metadata_py_refuses_is_refused_not_dropped`.
- **caption.py rewrites a caller's SRT only when ffmpeg would read it differently.** ffmpeg's SRT
  demuxer requires hours and reads the milliseconds field as an integer (`,5` is 5 ms), where
  `parse_srt()` accepts `mm:ss,ms` and reads `,5` as 500 ms. A file whose every timing line is
  `hh:mm:ss[,.]mmm` reads the same to both and is still given to ffmpeg as it is (no side file for
  a BOM, CRLF or a period separator); any other goes as the `_adjusted.srt` copy the tool writes
  (an extra `--mode mux` track as `_trackN.srt`). Always writing the copy would add a side file to
  every run for files both readers agree on. A timing line written in digits other than 0-9 is
  not rewritten but refused (#765). Code:
  `caption.srt_timings_shared_grammar()`. Test: `test_caption_hands_ffmpeg_the_cues_it_read`.
- **`--mode mux` keeps every existing subtitle track, converted where the container needs it.**
  The rule is export.py's (#380), now `_common.runner.subtitle_codec_for()`, plus WebVTT for
  `.webm`; an EIA-608 track converts as text does (kept as it is in `.mov`, which holds c608). A track no conversion fits (a bitmap track in MPEG-4 or WebM) and a WebM mux of a
  picture or sound WebM cannot hold are refused up front as `kind: input`; a mux never drops a
  track the caller did not ask to drop. Test:
  `test_caption_mux_converts_an_existing_track_for_the_container`.
- **An explicit `--font` on Windows is looked up in the family table first**
  (`WINDOWS_FONTS` and `WINDOWS_LATIN_FONTS`), then by file-name prefix: Windows installs most
  families under file names that do not start with the family's name. Code:
  `fonts.windows_family_files()`. Test: `WindowsFamilyResolutionTests`.
