# Design decisions detail — Colour — routing, BT.601/RGB conversion to BT.709

Full text of the entries summarised in `design-decisions.detail-01-topics-to-1-15.md`. Each entry gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. When a decision changes, edit it here, in the file that holds it, and update the summary in `design-decisions.detail-01-topics-to-1-15.md`.

## Colour


- **A BT.2020-primaries stream is routed through the HDR (10-bit HEVC, tags preserved) path even
  when its transfer is SDR.** `probe` reports it as `hdr: false`, `bt2020_or_hdr: true`,
  `hdr_format: "BT.2020 SDR"` (see "`hdr` is a real HDR signal" in `design-decisions.detail-01e-2-0-3-0-and-review-2026-09-14.md`); the editing tools route
  on `bt2020_or_hdr`. The alternative -- 8-bit BT.709 x264 -- would clip the wide gamut without a
  conversion. Code: `_common.probe()`, `_common.video_args()` docstring.
- **`color.py --to-sdr` converts such a stream's gamut without a tone map.** It is already SDR:
  linearised with its own transfer, mapped to BT.709 primaries and re-encoded with the BT.709
  transfer, white and grey stay where they were. The tone map is kept for PQ, HLG, Dolby Vision
  and `--force` on an untagged file; through 2.2.2 it ran on BT.2020 SDR too and darkened white
  from Y 235 to 151. The result says which path ran (`sdr_path`, `notes`). Code:
  `color.is_bt2020_sdr()`. Test: `test_to_sdr_bt2020_sdr_converts_gamut_without_tonemap`.
- **`cut.py --segments --accurate` reads every segment with `-reinit_filter 0`, so a colour-tag change
  inside the source is a label, not a conversion.** The re-cut feeds one `-ss -t -i src` input per
  segment into one concat graph. By default FFmpeg rebuilds the graph at an input's buffer source when
  its frames change colour tags; on 8.1.2 that rebuild at a *later* input deadlocked at 0% CPU (an
  in-band SPS going from untagged to bt470bg/tv, #316), so a 36-segment job sat until `--timeout`.
  With the option the graph keeps the format it was configured with and the retagged frames pass as
  decoded. That is acceptable because no colour conversion in a cut follows the frames' own tags: an
  SDR output is tagged BT.709 explicitly and tag-only (`bt709_tag_args`), and the one conversion a cut
  can carry (a source whose *probed* matrix is BT.601, `bt709_matrix_filter`) takes the source's
  matrix as an explicit input property, so every segment of one source goes through the same one. An
  untagged source (#316's starts untagged) is relabelled, as before, so the BT.601-tagged later
  segment is no different from an untagged one. The rebuild would have converted the retagged side toward the graph's first (unknown)
  tag (the issue's debug log: `csp:bt470bg -> csp:unknown`), not toward BT.709, so it was no closer to
  the output's label. A BT.2020/HDR source
  still takes the HDR path chosen from the first video stream's probe. The cost: a source whose
  frame *size* or pixel format changes mid-stream is no longer refused by concat's own "parameters do
  not match" error; on 6.1 the first-format graph then crashes or stalls the encoder (the stall is
  bounded by `--timeout`). `silence.py` renders through the same `_join_chunk` (#409), so it has
  the flag too. No other tool builds this structure: `join.py`, `multicam.py` and `broll.py` open
  different files without `-ss`; `speedramp.py` and `freeze.py` split one input, and `loop.py`
  reads one concat list. Code: `cut._join_chunk()`. Test:
  `test_every_segment_input_of_an_accurate_join_keeps_the_graph_format` (the planned command, any
  FFmpeg) and `test_an_accurate_join_across_a_colour_tag_change_completes` (the run; it only fails
  where the deadlock reproduces).
- **`escape_drawtext()` drops `'` and `%` from burnt-in text** instead of escaping them. Both
  characters have no reliable escape across the FFmpeg versions in CI; a missing apostrophe is a
  known limitation, a broken filter graph is not. Test: `test_drawtext_semicolon_and_quote_render_as_inert_literal_text`.
- **`grid.py` composites an HDR input into an 8-bit SDR picture without a tone map.** It produces
  a comparison/inspection artefact, not a deliverable; it prints a note when an input is HDR and
  points to `color.py --to-sdr` for a graded conversion. (`look.py` shows an HDR frame through
  `--to-sdr`'s own tone map: the later "After 3.6.0" entry.) `join.py` and `broll.py`, whose output
  is a deliverable, keep the HDR (10-bit HEVC) path. Test: `test_grid_composites_cols_rows_with_labels`.
- **`look.py -o` is used verbatim only for a single `--at` with an image extension**; several frames,
  or `-o` given as a stem, produce `<stem>_<t>s.png` names. Test: `test_hdr_source_stays_hdr_through_reencodes`.
- **`check.py`'s colour row WARNs on a BT.601 matrix and names `export.py`, not `--retag`.** The
  matrix is a tag (#325): a file tagged only `smpte170m`/`bt470bg` is BT.601, not "untagged". Every
  re-encode here converts it to the BT.709 it tags (the entry below; through 2.10.0 nothing did, and
  this fix said to re-export from the master); `color.py --retag bt709` is a stream copy that only
  relabels it, which shifts the colours of BT.601 pixels, so the fix says that too. Untagged 8-bit
  video, or a BT.709 matrix alone, still passes: players assume BT.709. Code: `check.py`, the colour
  row. Test: `test_check_colour_row_reads_the_matrix_tag`.
- **A source with a BT.601 matrix is converted to BT.709 when it is re-encoded; an untagged one is
  not.** Every SDR line but prores is tagged BT.709, and the tags are labels (`bt709_tag_args`), so
  a `smpte170m`/`bt470bg` (or `fcc`/`smpte240m`) source used to come out labelled BT.709 over
  BT.601 pixels: 48.5 dB YUV PSNR against its source on 6.1, every tag-honouring player showing
  shifted colours. `bt709_matrix_filter()` now converts it with the `colorspace` filter (in every
  FFmpeg build, explicit input properties, so no build's tag negotiation decides it). Untagged
  stays a relabel on purpose: players take untagged SDR as BT.709, and converting it is exactly the
  7.1 auto-conversion `bt709_tag_args` avoids. Only the **matrix** is converted; primaries and
  transfer pass through: the matrix is what every decoder applies, SMPTE-C/EBU primaries are
  shown as BT.709 by every player that does not colour-manage, a full conversion moved testsrc2 to
  22.5 dB RGB PSNR from what such a player shows, and a `bt470bg` (gamma 2.8) transfer tag on SD
  material is usually a label, not the camera's curve. The range is left as it is. The filter
  rides on the encoder line as a `-vf` (`video_args()`, `x264_args(source=...)`, export's preset
  line) and `run()` folds it into the
  tool's own graph as its first step (`fold_bt709_matrix()`), so the tools that re-encode one
  source needed no edit of their own; `join`, `multicam`, `broll` and `overlay --video` convert each
  input by its own tags in its own chain (`matrix_chain()`), since one source's tags say nothing
  about another's. Not converted: a stream copy, a prores master, an HDR/BT.2020 source.
  Measured on 5.1.1, 6.1 and a 7.1 development snapshot that predates 7.1's colour
  negotiation (CI runs 8.x): 42.2 dB RGB PSNR between the source decoded
  as BT.601 and the output decoded as BT.709 (24.8 dB for the old relabel), untagged and BT.709
  sources unchanged. Code: `_common/color.py`. Tests:
  `test_a_bt601_source_is_converted_to_the_bt709_it_is_tagged_with`,
  `test_an_untagged_or_bt709_source_is_not_converted`,
  `test_every_reencoding_tool_plans_the_bt601_conversion`,
  `test_fold_bt709_matrix_into_the_tools_graph`.
- **An RGB picture is converted to BT.709 YUV by an explicit `scale`, where it enters; an untagged
  picture that meets a converted one is labelled, not converted.** An RGB picture (PNG/JPEG still,
  logo, emoji PNG, PNG sequence, qtrle clip) has no matrix of its own: FFmpeg gives it one wherever
  the graph first needs YUV, and its default there is BT.601 (5.1.1, 6.1; 7.1+ follows the link's
  tag, "unknown" = BT.601), so through 2.10.1 every such output was BT.601 under a BT.709 tag: pure
  red decoded (255,24,0), green (0,216,0), mean ΔRGB 8.8 / max 38.9, on 5.1.1, 6.1, 7.1.1 and 8.1.3.
  `scale=out_color_matrix=bt709:out_range=tv,format=…` pins the conversion, so no build's default or
  negotiation decides it: a source gets it as the encoder line's `-vf` (`bt709_matrix_filter()`,
  folded like the BT.601 one, `format=yuv444p` so the tool's own scaling still sees full chroma), a
  still a tool made RGBA (`overlay --image`, emoji, `waveform --image`'s composite) at the end of its
  own chain (`rgb_chain_to_bt709()`, `yuva420p` for overlay). Converting the logo there, not letting
  the overlay filter do it, matters for the video too: with an RGBA input `overlay=format=auto`
  composites in RGB, so the whole main picture went to RGB and came back BT.601 (9.04 mean / 40.6
  max on a BT.709 main with 5.1.1/6.1, 7.93 / 37.4 untagged on every build); with a `yuva420p` logo
  it composites in YUV and the main's pixels are not touched. A palette PNG is expanded to RGB first:
  swscale converts a palette with fixed BT.601 whatever `out_color_matrix` says (9.1 → 0.9 mean on
  5.1.1/6.1). A JPEG probes as `yuvj420p`/`bt470bg` and is a BT.601 source like any other.
  `grid.py` converts each cell by its own tags (`matrix_chain()`): it is an inspection sheet, but one
  whose cells are compared with each other, and on 7.1+ `xstack` converted the cells to one
  another's matrix, so a BT.601 cell first took the BT.709 cell with it. FFmpeg 7.1+ negotiates one
  colourspace for all inputs of a mixing filter and converts the rest to it, taking "unknown" as
  BT.601: with a converted logo the *untagged main* shifted (7.08 mean / 25 max on 7.1.1 and 8.1.3,
  already 7.93 / 37.4 before this fix on 8.1), or the converted picture was converted back. So where
  a converted picture meets an untagged one, the untagged one is labelled BT.709 (`setparams`, tags
  only; `label_chain()`), which is what the output's tag says it is: no conversion is left to
  negotiate, and on 5.1/6.1 the label changes nothing. It is applied only there (a still over the
  video, a grid with a converted cell, and since 2.10.3 a `join`/`multicam`/`broll`/`overlay --video`
  with a converted clip, where an untagged clip beside a BT.601 one was shifted on 7.1+: 7.08 mean /
  25.0 max with the BT.601 clip first, 9.12 / 40.1 with it second, on 7.1.1 and 8.1.3), so a
  one-input re-encode and a mix of all-untagged sources keep their commands. An already tagged
  BT.709 clip beside an untagged one needs the same label (#696): in both input orders the second
  picture shifted even when the two inputs held identical samples. Grid, join, broll and multicam
  now share this decision in `mix_color_chains`. Known on FFmpeg 7.0.x only (not in CI): its
  `colorspace` filter does not declare the
  converted link, so a BT.601 clip *first* in `grid`/`join` still takes the others with it; the fix
  would change #332's conversion filter for every tool, so it is left. Code: `_common/color.py`,
  `_common/decision.py`. Tests:
  `test_an_rgb_or_jpeg_source_is_converted_to_the_bt709_it_is_tagged_with`,
  `test_a_still_composited_over_the_video_is_converted_to_bt709`,
  `test_grid_converts_each_cell_by_its_own_tags`,
  `test_mixing_tools_label_an_untagged_clip_beside_a_converted_one`,
  `test_an_rgb_source_or_a_still_is_converted_to_the_bt709_it_is_tagged_with`,
  `test_still_and_rgb_tools_plan_the_bt709_conversion`. These tests' "untagged" clips were tagged
  bt709 when the fixtures were made by FFmpeg 7.1+ (the scale that drew them labels its output, and
  x264 wrote that label): they are relabelled unknown before the encode since 2.10.3, so 7.1+ CI runs
  the untagged case too.
