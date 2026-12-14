# Design decisions detail 09 — 3.8.21 to 3.9.3: VFR timing, streams kept, stills, caches, audio extensions, timeline size

Decisions after 3.8.21–3.9.3.
This summary states each decision, why, code and pinning test; measurements, fixtures,
sweeps, exceptions and superseded reasoning are verbatim in the detail files at the end.
Report a decision only if its rationale no longer holds, saying which sentence is wrong.
When one changes, edit its detail file and this summary.

Superseded open questions: a still to `export.py`/`join.py` is refused (3.9.2, #531); the
`fit` object sizes a multi-clip timeline (3.9.3, #526); VFR `cut.py --start` offset and
`freeze.py --at 0` frame loss left after 3.8.21 were fixed in 3.9.1 (#538).

## After 3.8.21 — VFR in reverse, speedramp, freeze (#523, #526)

VFR fixture 30 fps with two runs of six frames dropped (27 average), flash+beep each
second, vs constant 30 fps, FFmpeg 6.1.1 only; flash 18–19 ms after beep is the grid's.

- **VFR is conformed before `reverse`, each slot taking the last frame starting before it
  ends** (`fps=R:round=down`, `settb=AVTB`). Raw reversal keeps gaps in forward positions
  (~0.19 s late). Not nearest-frame: the last slot's nearest can precede a real last
  frame, and reversal would open on it. Constant-rate unchanged. `reverse.main()`;
  `test_a_reversed_variable_rate_picture_keeps_its_sound`,
  `test_reverse_of_a_variable_rate_clip_opens_on_its_last_frame`.
- **Every `atempo` chain is led by a window and a half of silence, cut by a window after;
  a 1x `speedramp.py` segment is cut, not retimed.** `atempo` lays its first window
  unretimed, putting the rest ~half a window early (window = power of two ≥ rate/24:
  1024 at 44.1/48 kHz, 256 at 8 kHz, 2048 at 96 kHz) — 3.8.16's earliness.
  `atempo_chain_with_lead()` adds half a window per stage (scaled by earlier tempo
  product) plus a whole window, cuts that window at the chain's tempo, moves timestamps
  back. The extra window stops fade-in eating the first 21 ms. One stage: mean onset
  within 5 ms, single beep within half a 30 fps frame; chain below 0.5x: within one
  window only, each beep held to its segment's bound. One lead per chain (an `adelay`
  between stages broke `concat` on 6.1.1). `fit.py --method speed` within 1e-4 of 1x and `audio.py --tempo 1` add no
  `atempo`; fit-speed still ends on the millisecond `-t`; unknown rate (dry-run pending)
  leaves the chain. af_atempo's own rule,
  measured 6.1.1; CI 7.1/8/9 runs tests. `decision.atempo_lead()`,
  `atempo_chain_with_lead()`, `fit.atempo_chain()`, `speedramp.main()`, `audio.main()`;
  `test_a_tempo_change_keeps_each_sound_where_it_belongs`,
  `test_a_tempo_change_keeps_an_attack_at_its_start`.
- **`freeze.py` conforms VFR as decoded for a hold inside the clip, on the delivered
  grid** (`cfr_at_input()`); on source frames a hold in a gap started the rest early.
  Load-bearing: `settb=AVTB` after conform (one-frame time base made `trim` rescale a
  bound onto a frame); grid from the picture's start (`setpts` to 0 before `fps`);
  joined timestamps rebuilt from frame count (video `concat` gives a one-frame segment
  no length, losing a one-frame hold); no `setpts` back after conform (FFmpeg 7.0+ left
  frames no duration/rate, `tpad` cloned nothing). `freeze.main()`,
  `decision.cfr_at_input()`; freeze-gap rows of
  `test_a_variable_rate_conform_keeps_each_picture_within_half_a_frame`,
  `test_a_variable_rate_freeze_keeps_every_frame_of_its_grid`.
- **Swept** time-moving tools on VFR and atempo earliness by running and measuring them
  (`tests/sweep.py VFR --baseline CFR` shows nothing — defects are in output). Already
  within half a frame: join (`none`/`fade`), broll, silence, loop `--times`/`--crossfade`,
  pad, fit-trim, cut `--segments` across a gap, freeze at start/end (start conformed
  first from 3.9.1). `loop.py --boomerang`
  retimes by index, no sound; `insert.py` takes a still. Atempo class: speedramp,
  fit-speed (and render's speed stage), `audio.py --tempo` — all changed.

## After 3.8.22 — streams kept (#515, #517, #520)

- **A copied audio extraction dropping a late sound's lead is kept and says so** (#515).
  A copy cannot add silence. Short by <`--tolerance`: kept/reported like a keyframe snap;
  ≥`--tolerance`: length check re-encodes, padding from the start. Judged on written
  length, not the lead. Reports `audio_lead_dropped` `{seconds,segments}` and a note
  naming `--accurate`; dry runs report from stream starts (`length_unjudged` where a run
  might re-encode). From one picture frame up; not for a re-cut part. Undecided:
  re-encode whenever a lead drops. `cut.copied_lead()`, `cut.cut_one()`, `cut.main()`;
  `test_a_copied_audio_extraction_says_it_left_out_a_late_sounds_lead`.
- **A timeline-keeping picture edit keeps subtitles, converted for the container**
  (#520). `crop.py`/`stabilize.py` map `probe()`'s streams via `run_keeping_subtitles()`
  like fit/color, not FFmpeg default selection (drops mov_text for MP4). Text tracks
  convert via `subtitle_codec_for()` (crop Matroska now SubRip not ASS; SubRip→MP4
  mov_text). Unconvertible/refused streams (bitmap in MPEG-4, tmcd→Matroska, copied
  tmcd→MP4 on 6.1.1) fail attempt one; retry drops all subtitle/data with
  `non_av_streams_dropped` — timecode+mov_text MP4 still loses the track in crop/color;
  export's ladder keeps subtitles past refused data, the helper does not.
  Timeline-moving tools drop the track as decided (`source_items_dropped` /
  `dropped_non_av_streams: true`). `caption` burn/`waveform` keep the
  timeline but still drop it, awaiting their own decision (a burn may be the same cues).
  `crop.main()`, `stabilize.main()`, `runner.run_keeping_subtitles()`,
  `runner.subtitle_codec_args()`; `test_a_picture_edit_that_keeps_the_timeline_keeps_the_subtitle_track`,
  `test_run_keeping_subtitles_records_the_first_attempts_error`.
- **Overlay fade-out is cut to the layer window** (#517): `min(N, E-start)` before
  `--end E`, image and text; fade-in unchanged, overlap peaks below full.
  `overlay.fade_out_length()`, `overlay.alpha_expr()`;
  `test_overlay_fade_out_longer_than_its_window_is_cut_to_it`.

## After 3.8.23 — stills, RGB stabilize, fit picture (#531, #519)

- **A still where a clip with a length is needed is refused `kind: input`, naming the
  still and `insert.py`** (#531): `cut.py`, `fit.py --duration` (both methods),
  `freeze.py --at` past 0, `speedramp.py`, `loop.py`, `metadata.py --chapters`.
  `input_length()` passes stills as 0 s for grid/broll; computing with 0 blamed other
  things or verified one frame. Kept: `freeze.py --at 0`, `look.py --at 0`. Still =
  `probe._is_still()` (image demuxer; GIF is a clip). Render still `in`/`out` meets cut's
  refusal; `verify.py STILL` fails cut steps and dependents. `_common.emit.refuse_still()`;
  `test_a_still_where_a_length_is_needed_is_refused_as_an_input`.
- **`look.py --at` past the picture refused either side of `--compare`** (`kind: input`;
  still told `--at 0`). Stills read without `-ss` (image2 `-ss 0` dropped a TGA frame).
  `look._refuse_past_end()`, `look._seek()`.
- **Rest of still class unchanged:** `fit.py STILL --aspect`, stabilize, reverse, scenes
  complete on one frame; graphics without `--end`, look contact sheet refuse `kind: input`
  unnamed. Export/join: 3.9.2.
- **`stabilize.py` takes RGB** (#531): vid.stab aborts on RGB (6.1.1/libvidstab 1.1), so
  both passes see YUV 4:4:4 via `bt709_matrix_filter()`, or FFmpeg's conversion on
  tag-keeping (`--codec prores`) and HDR/BT.2020 lines. Note says RGB; output format is
  the encoder line's (`probe.video.pix_fmt`). Other libvidstab unverified.
  `stabilize.main()`; `test_stabilize_takes_an_rgb_source`.
- **`caption.py --fonts-dir DIR --font NAME` names a face only where libass's pick is
  certain** (#531, #545); reporting only. A miss (empty DIR too): `file: null`,
  `how: fonts_dir`, family as asked, `substituted: false`, not-established note — #545
  showed a miss is not "no directory" (fontconfig alias into DIR is what libass picks).
  Only `%{outline}`-true faces count; missing outline field is unknown, not a miss.
  Matching is libass 0.17's (family = name ID 1 else FreeType's; full name ↔ TrueType,
  PostScript ↔ CFF/Type 1; DIR's own files only). Face choice among DIR+installed is
  libass's and version-varying, so `file` is named only for exact style (400, or 700 with
  `--bold`) or full/PostScript-name asks; otherwise `file: null` + note. Earlier distance
  ranking dropped (0.17.4 differs). `font_used` is one face; glyph fallback unrecorded.
  Reported, not refused. fc-scan failure: family as asked, unchecked.
  `fonts.fonts_dir_face()`, `fonts._sfnt_names()`, `caption.main()`;
  `test_a_fonts_dir_miss_reports_no_established_face`, `FontsDir545Tests`,
  `test_a_fonts_dir_face_is_matched_as_libass_matches_it`.
- **`fit.py` reports the picture rectangle it wrote, measured** (#519): after
  `--aspect`/`--width`/`--height`, `picture` `{measured,x,y,width,height,frame_width,
  frame_height,frame_share,scale,cropped}`. Measured because scale/pad/overlay round
  differently: frame filters (blur bg black) on white/black frames of source displayed
  size/format through the encoder conversion; rectangle = where they differ; no source
  frame decoded. `scale` vs source displayed width (crop: pre-crop scaled width);
  `cropped` in source pixels; note if `scale<1`, no size asked; failure
  `{measured:false,reason}`, never a rectangle. `-filter_threads 1` (8.0.1 sliced render
  once overstated height). Only fit then; #548 extends to export presets/render reports.
  `fit.measure_picture()`; `test_fit_reports_the_picture_rectangle_it_wrote`,
  `test_a_picture_measurement_that_fails_is_reported_as_not_measured`,
  `test_the_picture_measurement_runs_its_filters_on_one_thread`.
- **Seen, not changed:** audio/loudness/metadata to `.mp4` copy qtrle MP4 cannot hold,
  fail in ffmpeg; `.mov` completes. Container-can't-hold-codec class, not RGB.
- **Seen, not changed: RGB HDR/BT.2020 gets BT.601 YUV under BT.2020 tags, or fails**
  (`gbr` tag: `-colorspace gbr` parses nowhere). Fix is every HDR line (BT.2020 matrix,
  tag `bt2020nc`) with `fold_bt709_matrix()`/#496, not stabilize alone.

## After 3.9.0 — caches (#540)

- **Batch dry run serves cache hits as the real run; summary counts those cuts apart.**
  Served rows carry stored `cut_reencoded`, no possible-reason; planned vs cache-served
  counted apart, `cut_stream_copy` both. Planning instead hit `output_exists` on the
  earlier delivery — a failure serving never has. Served `verified` is stored, not false
  (contract exception); served items run no step. Render dry-run cache already did this.
  `batch.main()`; `test_a_batch_dry_run_says_a_cached_row_s_cuts_apart_from_its_plans`.
- **Render stages store only under the key inputs still have:** re-keyed at the end, same
  arguments/files; changed mid-stage (e.g. `--brand` logo) → nothing stored,
  `cache_inputs_changed`, remake next run. Changed-and-restored same fingerprint unseen.
  As `batch.py store()` since #537. `render.sh()`, `cache_key(files=)`;
  `test_a_render_stage_whose_brand_logo_changed_while_it_ran_is_not_cached`.
- **Sweep:** only batch items and `render.py --cache` persist; both read dry as real,
  store post-work key. verify/proxy none; ASR `~/.cache` is downloads; other memos are
  one-process, no artifact, mid-process replacement outside their claim.

## After 3.9.1 — VFR cut grid; start hold/pad (#538)

- **Conform + output-side seek lays the grid from the seek.** Cut re-encode and
  `fit.py --method trim --from-center` drop an early-seek margin with output `-ss`; the
  prior `fps` grid landed the seek between slots, encoder rounding again (24–33 ms vs
  18–19). `cfr_filter(meta, seek=m)`: seek to 0, conform `start_time=0`, back on
  microsecond base; slot k = start + k/R. Fps rounding, not nearest-frame (gap slots
  show pre-gap frame). Seek 0: plain filter. Post-conform `setpts` has no duration from
  FFmpeg 7.0; encoder `-fps_mode cfr` (always here) sets one frame each. Not changed:
  fit-trim `--from-center --fps R` on VFR (caller's filter, no `-r`); constant-rate cuts
  start at first frame ≥ `--start`; cut `--segments` already fine.
  `decision.cfr_filter()`, `cut.cut_one()`, `fit.main()`;
  `test_a_variable_rate_cut_lays_its_grid_from_its_start`.
- **VFR conforms before a start hold/pad; padding is whole delivered frames.** Start
  `tpad` passes input end on, so following `fps` lost the last frame (134/135). Conform
  first, `tpad round(T*R)` (≥1 hold), sound waits `n/R`. Replaces 3.8.14
  conform-after-`tpad` (its 37 ms was vs `--start`-delayed sound). `--start 0.5` pads
  0.519 s at 27 fps, same notes as constant-rate. Conform ahead of drawn chain
  (maskedmerge). Stop pads unaffected. `freeze.main()`, `pad.main()`;
  `test_a_variable_rate_hold_or_pad_at_the_start_keeps_every_frame` + `pad`/`pad-colour`
  rows of `test_a_variable_rate_conform_keeps_each_picture_within_half_a_frame`.
- **Swept:** only cut/fit output-`-ss` follow a conform; start-`tpad` users freeze/pad/
  sync (sync no conform); pad-end, end-freeze, fit-trim-from-start already right.

## After 3.9.2 — audio extensions; still to export/join (#517, #531)

- **`.aif`/`.aiff`/`.caf` written as that container, 16-bit PCM; `.wma` only as WMA
  stream copy, refused `kind: input` where encoding** (#517). Read set exceeded codec
  set: the three failed in muxers as supposed video containers; `.wma` completed with
  H.264/AAC in ASF. Now in `AUDIO_CODECS` (`pcm_s16be`), agreeing everywhere incl. dry
  runs; bitrate refused (lossless); copies keep source PCM, non-PCM re-encodes as `.wav`;
  render's list is `AUDIO_CODECS`. `.wma` = `decision.UNWRITTEN_AUDIO_EXT` remainder: no
  encoder line, ASF writes anything, so `runner.refuse_unwritten_output()` refuses
  `output_extension_unsupported` in `run()` for every command, before writing, dry runs
  and default names included. Allowed: encode-nothing (all `copy`, no filter) WMA inputs
  (`WMA_CODECS` wmav1/2, wmapro, wmalossless, wmavoice — only wmav1/2 actually run) with
  no/`-vn` picture, copy-join parts. Cut without `--accurate` and metadata still copy
  WMA. Cut copy ≥`--tolerance` off into `.wma`: re-encode refused, just-written copy
  removed (pre-existing `--overwrite` file stays), note `--tolerance -1`; dry run notes
  length unknown. Loudness/silence refuse pre-measure; join/render before own rules;
  render only where it would write (delivery reached, >1 uncut clip or post-`clips`
  stage; one uncut WMA copies as source); waveform refuses all audio extensions. Picture
  tool + audio extension still fails in muxer — own class. `decision.AUDIO_CODECS`,
  `UNWRITTEN_AUDIO_EXT`, `runner.refuse_unwritten_output()`, `_copies_wma_only()`,
  `cut.cut_one()`, `join.join_audio()`, `render.AUDIO_EXT`, `loudness.main()`, `silence.main()`; tests
  `test_aif_aiff_and_caf_outputs_are_written_as_that_container`,
  `test_a_wma_output_is_refused_before_ffmpeg_runs`,
  `test_a_failed_wma_copy_leaves_the_file_it_was_to_replace`,
  `test_a_render_refuses_wma_only_where_it_would_write_one`,
  `test_a_stream_copy_of_wma_sound_into_wma_is_kept`.
- **Still to `export.py`/`join.py` refused `kind: input`, naming it and `insert.py`**
  (#531, option (a)): one-frame delivery/join never meant; unstated hold is caller's.
  All presets/transitions/`--copy`, dry runs, any position; dry pending input is not a
  still. Render still+export and two-clip still follow. `export.main()`, `join.main()`;
  `test_a_still_given_to_export_or_join_is_refused`.

## After 3.9.3 — multi-clip timeline from fit (#526)

- **`fit` object wins over frame, any clip count, render and `--export-timeline`**
  (option (a)). Fit stage `setdefault`s frame values under the object's
  aspect/mode/width/height, as for one clip; export merges the same plus fps. Before,
  multi-clip render fitted the object inside the join while export used frame alone
  (160x120 pair, 16:9 + fit 1:1: 120x120 vs 160x90; now both 120x120; table in detail).
  One rule (#506); frame-wins makes multi-clip `fit` invisible. Both-sided frame keeps
  its sides under aspect-only fit; one-sided fit takes frame's other side; rate is the
  object's; no notes line. Frame rate not given to fit.py for several clips (join
  conformed); no own fit stage → none, join delivers frame sides/rate.
- **One-sided frame gives join both sides via fit.py's rule:** join rounds derived side
  down to even, `frame_size()`/sequence up (100 over 4:3: 100x74 vs 100x76). render.py
  computes `frame_size()` from first clip's displayed size; non-whole side passes through,
  refused as before. Closes sequence gaps (1)(3); (2) join padding before crop until
  #552 — effective crop now fits sources inside the canvas at sequence size.
- **#553 combinations:** frame side also in `fit` → join sized from object's value;
  `fit` `null` keys dropped pre-merge (also fixed one clip); `fit.fps` ≠ `frame.fps` →
  join at fit rate, avoiding double rounding.
- **Affected:** ≥2 clips only. Fit stage + frame side: size changes where object was
  fitted inside join; else fit command/`--cache` key changes. One whole-number frame
  side: join gets both, size changes if a side is odd, command always. Exports change
  with any `fit` object; fit-refused aspect/mode now export-refused. Both-sided frame +
  `frame.fit` alone now renders at frame size (was "nothing to do"). One-clip unchanged,
  pinned at 3.9.1. Swept render join/fit, `export_timeline()` FCPXML/EDL/OTIO (one
  `timeline.build()`), batch recipes; multicam writes no frame/fit. FFmpeg 6.1.1 only.
  `render.main()`, `render.export_timeline()`;
  `test_a_sequence_of_several_clips_takes_the_fit_objects_frame`,
  `test_a_multi_clip_render_delivers_the_sequence_size`,
  `test_a_one_clip_sequence_takes_the_fit_objects_frame`,
  `test_several_clips_are_joined_at_the_rate_the_fit_object_delivers`.

## Detail Files

Verbatim full text — measurements, sweeps, exceptions, superseded reasoning. Open with
`muse.read` when changing/challenging a decision or checking its evidence.

- `design-decisions.detail-09a-3-8-21.md` — 3.8.21 VFR/atempo/freeze, sweep, frame-vs-fit
  as left then (decided 3.9.3).
- `design-decisions.detail-09b-3-8-22.md` — 3.8.22 late-sound lead, subtitles, overlay fade.
- `design-decisions.detail-09c-3-8-23.md` — 3.8.23 stills, RGB stabilize, fonts-dir (#545),
  fit picture, seen-not-changed classes.
- `design-decisions.detail-09d-3-9-0-to-3-9-1.md` — 3.9.0–3.9.1 caches; VFR cut grid,
  start hold/pad.
- `design-decisions.detail-09e-3-9-2-to-3-9-3.md` — 3.9.2–3.9.3 audio extensions, still
  refusal, fit sizing table/affected projects.
