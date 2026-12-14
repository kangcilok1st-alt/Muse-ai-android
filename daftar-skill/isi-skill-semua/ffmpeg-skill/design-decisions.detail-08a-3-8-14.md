# Design decisions detail 08a — after 3.8.14: odd positions, CFR conform, timeline aspect

Full text of the after-3.8.14 decisions indexed in `design-
decisions.detail-08-3-8-14-to-3-8-20.md`. Each entry gives the behaviour, why it
is deliberate, where it lives in code and the test that pins it. Report one only
if its rationale no longer holds, and say which sentence is wrong. When a decision
changes, edit it here and the index line.

## After 3.8.14 — odd positions, the CFR conform and the timeline's aspect (#512, #506)

- **A VFR source is conformed by the `fps` filter, in the picture's graph; the encoder line keeps
  `-fps_mode cfr -r` as well, and then moves no frame.** The encoder line's conform alone let a
  frame fall up to about two frames behind its slot before it dropped one: on a 30 fps clip with
  two runs of six frames dropped (27 fps on average) every tool through `cfr_args` wrote flashes
  18 and 56 ms after their beeps and a picture 74 ms longer than the source's. The filter takes
  the nearest frame for every slot; on that clip each of those tools wrote every flash 18-19 ms
  after its beep (within half a 27 fps frame) and a 4.000 s picture (FFmpeg 6.1.1). It is the last
  filter of a plain `-vf` chain, and the first of a `-vf` that is a graph of its own
  (drawn_chain()'s split/maskedmerge for a colour with chroma, `pad_filters()`'s blur pad in
  `fit.py --fit blur`/`--pad-fill blur` and `export.py`; `chain_with_rate()` places a rate that is
  not cfr_args()'s the same way) and of a `-filter_complex` graph
  that composites onto the main picture without moving it in time (`overlay`, `redact`, `broll`,
  `graphics`, `caption`'s emoji route, `color --keep-alpha`): FFmpeg 6.1's overlay and maskedmerge
  end their output at the last frame's start, so an fps filter after them lost the last frame
  (3.963 s of 4; `export.py --preset reels --pad-fill blur`, whose `-r 30` was appended after the
  blur pad, wrote 119 frames of a 4 s 30 fps picture). `fit.py` conforms after any retiming and
  ahead of the frame's own filters. `pad.py` conforms right after `tpad`, inside its drawn chain: in front of it the
  padding was rounded to the 27 fps grid on top of the frames' own rounding (37 ms late). After 3.9.0 it conforms ahead of `tpad`, the padding counted in the delivered
  rate's frames and the sound delayed by them (#538).
  `cfr_at_input()` raises when such a graph does not read the main picture exactly once, so no
  graph goes unconformed without a word. A graph that moves frames in time closes on the delivered
  rate (`speedramp.py`, `freeze.py` inside the clip) or takes the filter after its concat (`cut.py
  --segments`). `speedramp.py` gives each segment the frames between its retimed ends on the
  whole output's grid (its picture shifted by under half a frame onto that grid, padded by two
  clones and cut to the count; its sound padded or cut to its own sample count) and joins the
  two streams by separate concats: each segment's own length rounded to the grid drifted (eight
  0.5 s segments at 1x of the 27 fps clip held 14 frames each and put the last flash at 3.630 s
  for 3.5), and one concat over both started each segment after the longer of its two streams.
  The joined picture's timestamps are rebuilt from its running frame count
  (`setpts=N*den/(num*TB)` and a closing `fps` on the delivered rate): FFmpeg 6.1.1's video-only
  concat ends a segment at its last frame's timestamp, so a one-frame segment had no length, and
  three in a row put the rest of the picture a frame early (0.267 s for 0.3). A segment that falls
  wholly inside a VFR source's gap holds no source frame and still comes out empty. The rate is cfr_args()'s own, so a 29.97 average is still written as `29.97`. A
  rate the caller names (`--fps`), an `export.py` social preset's `-r 30`, a youtube preset's
  divided rate for a source above the platform's limit (120 to 60: `_platform_rate_args`, after
  3.8.11) and `fit.py --method speed`'s retimed picture (the picture only: its `atempo` track keeps
  its own length, see "After 3.8.11"; with `--fps` the retimed picture goes to that rate at once,
  where `fps=30` then `fps=60` kept 60 of a 2x speed-up's 120 pictures) go through the same filter (a 1.11x speed-up of a constant 30 fps clip
  showed each flash 50 ms late; the 30 fps social presets measured no shift on that VFR clip
  before or after). `grid.py` already conformed each cell with `fps=`, and `join.py` measured
  18-19 ms before the change; both are unchanged. Not changed at 3.8.14, each with its own cause:
  `speedramp.py` puts its sound 21 ms early (atempo; a segment at 1.0 on a constant-rate clip, 40
  ms after a 0.5x segment), so its test measures the picture alone; and a `freeze.py --at` inside
  a VFR gap writes the picture after the hold early (56 ms at `--at 0.15`, 93 ms at `--at 2.2` on
  that clip). `reverse.py` is not changed either: `reverse` hands its frames the forward
  timestamps in order, so a reversed VFR picture keeps its gaps where they were in forward time
  and showed each flash 0.19 s late on that clip (its closing rate is already the delivered one,
  A234). Conforming before the `reverse` filter puts it within half a frame but can drop the
  source's last frame before the reversal (one that falls past the delivered grid's last slot),
  which `test_reverse_of_a_variable_rate_clip_opens_on_its_last_frame` pins; that is left for a
  decision (#512). After 3.8.20 all three are changed (#523). Code: `decision.cfr_filter()`, `with_cfr()`, `cfr_at_input()`,
  `graph_with_cfr()`, `chain_with_rate()`, `speedramp.main()`. Tests:
  `test_a_variable_rate_conform_keeps_each_picture_within_half_a_frame`,
  `test_a_speed_change_puts_each_picture_within_half_a_frame`,
  `test_speedramp_segments_hold_the_frames_between_their_retimed_ends`,
  `test_a_one_frame_speedramp_segment_keeps_its_length`,
  `test_a_speed_change_to_a_named_rate_keeps_every_picture`,
  `test_a_rate_conform_ahead_of_a_composite_pad_keeps_the_last_frame`.
- **A VFR hold is counted at the rate its frames are cloned at.** `freeze.py` counted `--hold` in
  frames of the average rate and `tpad` cloned them at the nominal one, so 1 s held 27 frames
  spaced 1/30 s (0.9 s) while the sound was padded by 1 s. The count, and the sound's pad, are now
  in frames of the nominal rate. After 3.8.20 a hold inside the clip clones frames of the
  delivered rate, the picture being conformed as it is decoded, and is counted in those (#523).
  Code: `freeze.main()`. Test: the `freeze` case of
  `test_a_variable_rate_conform_keeps_each_picture_within_half_a_frame`.
- **An `overlay.py` layer lands at its position in luma; the chroma sample on an odd edge is
  shared.** `overlay` places a layer on a 4:2:0 picture on the chroma grid, so an odd x or y was
  taken down to the even one before it (`--position 11,13` drew at 10,12; a right-aligned,
  bottom-aligned or centred layer whose position came out odd moved the same way). The position is
  computed from the main picture's and the layer's sizes (its integer part, as overlay takes it);
  where it is odd the layer gets a transparent column or row on that side (in RGBA for an
  `--image`, at 4:4:4 for a `--video` layer) and is overlaid at the even position before it. A
  4:2:0 chroma sample on that edge covers a pixel inside the layer and one outside, so it is half
  mixed: there is no exact answer at that resolution, as for `redact.py` (A170). A dry run whose
  input or layer does not exist yet has no sizes and plans the expressions as before. `--text`
  (drawtext) was already exact. The layer's own size is computed for the position as `scale`
  computes it (`-1`/`-2`, rounded half away from zero); the pad is written in `iw`/`ih`, so the
  layer is never resized by it. An `--image` that stores non-square pixels is made square at its
  display aspect first, as a `--video` layer is (square_pixels(), #411): the position was computed
  from its displayed size while overlay received the stored one, so a 100x100 PNG at SAR 2:1 sat
  at x=120 of a 320 px main, 100 px wide, for `top-right --margin 0`. Code: `overlay.on_grid()`.
  Tests: `test_an_overlay_lands_where_its_position_says_in_luma`,
  `test_an_image_layer_with_non_square_pixels_is_placed_at_its_displayed_size`.
- **`fit.py --fit crop` keeps its crop offset even by widening the scaled frame, not with
  `crop=exact=1`.** `crop` floored the computed offset `(in_w-out_w)*crop_x` to the chroma grid,
  so over an odd margin `--crop-x 1` kept one column of the margin and lost the source's last
  column, and a centred crop sat a pixel left of / above the centre. The scaled frame is now the
  size `force_original_aspect_ratio=increase` gives, with the margin on each axis rounded up to a
  multiple of 4 (at most 3 px more on the cropped axis, a scale off the source's aspect by under a
  pixel), and the offset is computed in the tool, to even: `--crop-x/-y` 0, 0.5 and 1 land on the
  edge or the centre exactly, any other anchor on the even offset nearest it, with a `notes` line
  naming the axis, the offset asked and the one applied (`--crop-x 0.25` over a 36 px margin: 10
  px, not 9). This is
  `straighten.py --fit crop`'s rule (A235). `exact=1` keeps the scale but puts the chroma half a
  sample off the luma on an odd offset. A dry run whose input does not exist yet plans the old
  expressions. Code: `fit.main()`. Test:
  `test_fit_crop_anchor_lands_on_the_edge_or_the_centre_it_names`.
- **A one-clip `--export-timeline` sequence takes the `fit` object first, by the render's rule.**
  The render's fit stage gives fit.py the `fit` object's aspect, mode, width, height and fps and
  the frame's only where the object has none (`setdefault`), so the export does the same before it
  sizes the sequence: frame 16:9 with `fit` 1:1 rendered a square and exported 16:9, and a frame
  aspect `16/9` replaced by `fit.aspect` exported the source's size (#506). A `fit.aspect` or
  `fit.fit` fit.py would refuse is refused under its own name. Several clips are unchanged: their
  join is sized from the frame before fit.py reframes it, and the three render gaps listed under
  "The sequence is the project's frame" (one side and no aspect, padding before a crop, a `fit`
  object over the join): after 3.9.1 the first and the third are closed (#526); the second,
  padding before a crop, is still open there. Code: `render.export_timeline()`. Test:
  `test_a_one_clip_sequence_takes_the_fit_objects_frame`.

## Detail Files

Index: `design-decisions.detail-08-3-8-14-to-3-8-20.md` (one line per decision,
3.8.14–3.8.20). Siblings, read with `muse.read` when their decision is in
question: `design-decisions.detail-08a-3-8-14.md`,
`design-decisions.detail-08b-3-8-16.md`,
`design-decisions.detail-08c-3-8-17-to-3-8-18.md`,
`design-decisions.detail-08d-3-8-19-to-3-8-20.md`.
