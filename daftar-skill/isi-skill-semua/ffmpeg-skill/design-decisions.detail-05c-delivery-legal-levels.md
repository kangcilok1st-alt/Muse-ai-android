# Design decisions detail — Delivery masters and broadcast legal levels

Full entries from `design-decisions.detail-05-3-1-5-to-3-3.md`: behaviour, rationale,
code and the test that pins each. Report one only if its rationale no longer holds, and
say which sentence is wrong. When a decision changes, edit it here.

## After 3.1.8 — delivery masters (#417–#423, review of #430)

- **The alpha presets stay on the CPU under `--hw`.** VideoToolbox's ProRes line is 422 HQ: moved
  there, `prores4444`/`prores4444xq` wrote an opaque file and the `codec` step was skipped as "a
  VideoToolbox line". They keep `prores_ks` and a note says `--hw` did not move them; `key-fill`
  (one ffmpeg run writing both files) does the same. Code: `export.main()`, `export._key_fill()`.
  Test: `HwEverywhereTests.test_export_alpha_presets_stay_on_prores_ks_under_hw_and_a_dry_run_decodes_nothing`.
- **Alpha is compared over every frame, not the first.** A graphic that opens fully opaque read 255
  in the source and in a file that lost its alpha, so the check passed either way. The source and
  the written file are each decoded once to a 64x36 copy and compared frame by frame, each within
  2 of 255 (an aggregate let a loss in a few frames through: one of 200 frames turned opaque moves
  the mean by ~1). Where the frame counts differ (a variable-rate source conformed to a constant
  rate), indices do not pair, so the mean and the most transparent frame are compared and
  `comparison.paired` is false. A dry run decodes nothing: it decides from the pixel format and a VP9
  stream's `alpha_mode` tag. A VP9 source is decoded with libvpx-vp9 (the native decoder drops the
  alpha layer). Code: `export.alpha_stats()`, `vp9_decoder_args()`, `vp9_alpha_tagged()`. Tests:
  `test_export_alpha_review_430`, the test above.
- **`key-fill` writes the picture and the sound only, and reports the rest.** A fill and a key go to
  a switcher's keyer as a pair; a subtitle or data track has no place there, so the source's are
  listed in `non_av_streams.dropped` with `reason: key_fill` (as a GIF's are) rather than mapped.
  Both files are guarded as outputs (the fill is not ffmpeg's last argument, which `run()` guards)
  and the fill is written through a temp file, moved into place only after the encode succeeds
  (a failed encode leaves no partial fill, new or replaced). Code: `export._key_fill()`. Tests:
  `test_export_key_fill_review_430`, `test_export_key_fill_failure_removes_only_a_fill_it_created`.
- **A `--plan` path may not be any file a planned command writes**, not only `output`: `loudness.py
  --versions` has no single output, and a plan over a version file was refused as an existing output
  when it was executed. Code: `_common.emit.write_plan()`, `_planned_outputs()`. Test:
  `test_loudness_versions_writes_one_measured_file_per_target`.

## After 3.2.1 — broadcast legal levels, measured

- **The out-of-range share is counted, not estimated from a histogram.** `check.py --levels` sends
  each plane through `lutyuv` as a mask (an out-of-range code becomes the depth's top code, every
  other code 0) and reads the mask's mean with `signalstats`: that mean over the top code is the
  plane's out-of-range share in that frame, exact to the sample. signalstats' own BRNG is reported
  beside it (`brng_pct`) but does not decide the row: its limits are fixed at the nominal range, it
  counts pixels with any component out (luma and chroma cannot be told apart), and it cannot take
  EBU R 103's wider tolerance. The mask's value is a literal, not lutyuv's `maxval` (235 for limited-
  range luma, 240 for chroma), which would scale every share down. Code: `_common.probe.measure_signal_range()`.
  Test: `test_check_levels_counts_out_of_range_samples_exactly`.
- **Each standard is stated in percent of the nominal swing; the codes follow from the bit depth.**
  `bt709` is 0..100 % luma and the nominal chroma swing (16-235 / 16-240 at 8 bits, 64-940 / 64-960
  at 10). `ebu-r103` is the R 103 tolerance, luma -1 %..103 % (14-241 at 8 bits, 56-966 at 10), and
  chroma as far as an RGB triple inside R 103's -5 %..105 % can reach (|C| <= 0.55 of the span, 5-251).
  A limit between two codes rounds inward. This counts Y'CbCr codes: an RGB gamut error made of
  legal Y'CbCr codes is not counted, and the reference says so. Code: `_common.probe.LEGAL_RANGES`,
  `legal_limits()`. Test: `test_check_levels_scales_the_limits_with_the_bit_depth`.
- **The row judges the worst frame, not the clip average.** One frame with a clipped sky is a QC
  failure even in an hour that is otherwise legal, so the row FAILs when any frame has more than
  `--levels-tolerance` (1 %) of its luma or of its chroma samples out; the allowance is room for a
  filter's overshoot at a sharp edge. The clip share, the per-window shares and the worst frame's
  time are all in `levels`. It is a `format` row (the fix is mechanical: `color.py --legalize`), so
  it FAILs without a named platform too: the caller asked for it. Code: `check.levels_row()`.
- **An RGB or grey picture is not measured, and a full-range file is measured with a note.** Neither
  has the limited-range Y'CbCr codes a broadcast file carries; converting one here would measure the
  conversion. Test: `test_check_levels_is_opt_in_and_skips_a_picture_with_no_luma`.
- **The limits follow the depth of the planes, and a partial measurement is no measurement.** The
  depth comes from ffmpeg's pixel-format table (`component_depth()`), not from the format's name:
  `nv12` is 8-bit (its 12 is bits per pixel), and read as 12-bit every legal sample counted out. A
  run that exits non-zero, or whose two passes counted different frames, returns nothing and the
  row says `could not measure`: the frames read before a failure are not the file. Tests:
  `test_check_levels_reads_the_depth_of_the_planes_not_of_the_name`,
  `test_check_levels_is_not_measured_when_the_decode_fails_part_way` (#432 review).
- **`color.py --legalize` clamps after the 4:2:0 conversion, and measures instead of promising.** The
  clamp is the last filter before the encoder, on the 8-bit 4:2:0 picture it encodes: a clamp
  ahead of the subsampling lets the chroma filter's overshoot put samples back out. A lossy encoder
  can still move a decoded sample a code or more past a hard-clamped edge (the test pattern at CRF
  18 kept 4 % of one frame's luma out), so the written file is measured with the same counter: the
  `legal_levels` step holds it to the same 1 % per frame and `legalize_residual` reports any
  residue. Encoded losslessly (`--quality 0`) the residue is zero. `--codec` other than h264 is
  refused because the encoder line would convert the clamped picture again (10-bit, 4:2:2), and
  `--retag` / `--strip-dovi` because they copy the stream. A full-range source (tagged `pc`, or
  yuvj420p) is scaled to limited range (`scale=out_range=tv`) ahead of the 4:2:0 conversion, so its
  blacks and whites move into the limits instead of being cut at them; a limited-range source's
  chain is unchanged (#432 review; test
  `test_color_legalize_converts_a_full_range_picture_before_the_clamp`). Code: `color.legal_clamp()`,
  `color.legalize_report()`. Test:
  `test_color_legalize_clamps_after_the_420_conversion_and_measures_the_file`.
- **`--legalize` with `--keep-alpha` is refused; with `--drop-alpha` it runs.** The clamp and its
  measurement are defined on the 8-bit 4:2:0 picture the H.264 line encodes. An alpha line grades
  at 4:4:4 and every `--alpha-codec` converts the clamped picture again (ProRes 4444 to 10-bit,
  qtrle/PNG to RGB, VP9 to yuva420p), which is the reason `--codec` other than h264 is refused, so
  the combination is refused the same way (`kind: input`, before ffmpeg runs). An alpha master is an
  editing master, not the broadcast delivery: legalize the opaque delivery (`--drop-alpha`), or
  measure the master with `check.py --levels`. Code: `color.main()`. Test:
  `test_color_legalize_with_an_alpha_line_is_refused_and_runs_on_the_opaque_line` (#432 with #433).
