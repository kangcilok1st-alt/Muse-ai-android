# Design decisions detail — Colour — drawn colours, range, retag, correct, LUT

Full text of the entries summarised in `design-decisions.detail-01-topics-to-1-15.md`. Each entry gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. When a decision changes, edit it here, in the file that holds it, and update the summary in `design-decisions.detail-01-topics-to-1-15.md`.

## Colour (continued)

- **A colour the skill draws is drawn in the BT.709 its output is tagged with: on FFmpeg 7.1+ by
  labelling an untagged picture, before 7.1 by drawing on an RGB copy and keeping every pixel the
  drawing did not touch.** A pad, `tpad`, `rotate` fill, `drawtext` font/box/border colour or libass
  colour is turned into YUV by the drawing filter itself (`ff_draw`): with BT.601 on 5.1-7.0 whatever
  the picture is tagged, with the link's colourspace from 7.1 on, "unknown" read as BT.601; `drawbox`
  uses BT.601 on every version, the `color`/`gradients` sources and an RGBA layer went through the
  encoder line's BT.601 default. Through 2.10.2 every drawn colour was BT.601 under the BT.709 tag
  (pure red (255,24,0), pure green (0,216,0): 8.80 mean / 38.9 max ΔRGB on 5.1.1, 6.1, 7.1.1 and
  8.1.3; on 7.1+ only a BT.709-tagged or converted source's pads were right). `drawn_chain()` picks
  the cheapest way that is exact on each build. 7.1+: the untagged picture is labelled BT.709
  (`label_chain()`, tags only) and the filters follow the label; generated ASS says `YCbCr Matrix:
  None`, because 8.x's `ass`/`subtitles` read an absent header as BT.601 whatever the link says
  (FFmpeg's own SRT header already says None). Before 7.1 nothing makes `ff_draw` use another matrix,
  so the drawing runs on an RGB copy (`rgb_island()`: in RGB a colour is written as it is, converted
  back with BT.709), and maskedmerge takes the drawn copy only where it differs from the same round
  trip without the colour: the RGB round trip is not lossless, so the untouched pixels come from the
  YUV picture itself (bit-identical, `--quality 0`). The alternatives: a numeric pre-compensation of
  the colour (the RGB that BT.601 maths turns into the BT.709 YUV) is out of gamut for saturated
  colours -- pure red needs G = -27, and clamped it is as wrong as before (22.6 max), 15% of the RGB
  cube cannot be reached; drawing everything in an RGB copy without the mask changes the whole
  picture; the island on every build costs four scales per frame where 7.1+ needs none, and on 8.x
  an RGB link with a non-None ASS header is drawn in limited range. Boxes, bars and backgrounds are
  colour sources made in RGB and converted (`rgb_chain_to_bt709()`, as #333's logos): a `graphics.py`
  template with a box of chroma draws all its boxes as overlaid colour layers, in their order and
  under its text, which also ends drawbox's 4:2:0 quirk of blending chroma four times over (a 0.55
  box was ~0.96 opaque in colour; the layer blends at the stated alpha; a box starting on an odd row
  or column, which overlay cannot place in 4:2:0, gets a transparent first row/column, so it covers
  the drawbox's pixels); `background.py`'s `color`/`gradients` and `waveform.py`'s plate and RGBA waves are
  converted where they are made. Only a colour whose 8-bit YUV differs between the two matrices
  (`is_neutral_color()`: not a grey, not graphics.py's near-black 101418) changes a command, so the
  default black pads, white text and black/grey boxes plan what they did -- except, before 7.1, on a
  full-range picture in a plain format (next entry), where greys were drawn in the wrong range too.
  Not converted: a GIF export (its pad, if a GIF preset ever had one, would be drawn and read back
  with the same BT.601), a prores or HDR line,
  a caller's own `--ass` file (its colours and YCbCr header are the file's, as libass/FFmpeg read
  them), and the drawn marks on the PNG contact sheets of `look.py`/`scenes.py` (RGB outputs, not
  tagged video; since #410 their picture is read as BT.709, so `look.py --safe`'s red shading, drawn
  by drawbox in BT.601, is a few codes off on an untagged source). Code:
  `_common/color.py` (`is_neutral_color`, `rgb_island`), `_common/decision.py` (`drawn_chain`,
  `pad_filters`), and each drawing tool. Tests: `test_a_pad_fill_or_background_lands_in_the_bt709_its_output_is_tagged_with`,
  `test_drawn_text_and_boxes_land_in_the_bt709_their_output_is_tagged_with`,
  `test_a_picture_that_only_passes_through_keeps_its_pixels`, `test_drawn_colours_are_drawn_in_bt709`.
- **Where pictures are mixed, or drawn on before FFmpeg 7.1, a full-range picture is taken to limited
  range first (#410).** Full range comes as a `yuvj` format (H.264/HEVC/JPEG), which every `scale`
  and `format=yuv420p` here converts by name, or as a plain format tagged `pc` (VP9 and AV1 full
  range, any 10-bit full range), which passes through untouched. concat, xfade, xstack and overlay
  mix samples, not colours, so such a clip beside a limited one in `join`, `multicam`, `grid`, `broll`
  or `overlay --video` was shown in the other's range (C03028 came out C9251B on 6.1), and so were the
  limited-range RGB layers #333 converts (graphics.py's boxes and bars, emoji, `overlay --image`)
  over a full-range main (30B050 came out 37A757). Each such picture's chain now ends with
  `scale=out_range=tv` (`range_chain()`, `layer_base_chain()`; a `yuvj` one also gets its plain format
  name), so every picture the filter mixes is limited and the output is limited, tagged so. The input
  range is left to `scale`, which reads it from each frame: 6.1's scale already turns a full-range
  plain-format frame limited at any resize, so a stated `in_range=pc` would convert some frames twice.
  Before 7.1 `ff_draw` also takes the range from the pixel format alone, so black was drawn 101010 and
  white EBEBEB on such a picture, and `rgb_island()` read a picture 6.1 had already made limited (or a
  10-bit one, drawn on as 8-bit) as full range, oversaturating a colour; `drawn_chain()` takes it to
  limited range there and draws in limited range, greys included. 7.1+ draws in the link's range and
  its drawing commands are unchanged. A one-input re-encode with no drawing keeps the range it had
  ("The range is left as it is" in `design-decisions.detail-01b-colour-routing-and-matrix.md` still holds for the matrix conversion). Not done for an HDR or
  prores line, as `matrix_chain()`. Code: `_common/color.py` (`is_full_range`,
  `limited_range_filter`, `as_limited`), `_common/decision.py` (`range_chain`, `layer_base_chain`,
  `drawn_chain`). Tests: `test_mixing_tools_take_a_full_range_clip_to_limited_range`,
  `test_a_colour_drawn_on_a_full_range_picture_lands_in_its_range`,
  `test_converted_layers_on_a_full_range_main_land_in_its_range`, `test_audit_g_colour_plans`,
  `test_drawn_colours_are_drawn_in_bt709`.
- **An untagged SDR source is labelled BT.709 where a tool turns it into RGB for a picture file
  (#410).** `look.py`'s frames, compare images and contact sheet, `scenes.py --sheet` and
  `export.py --preset gif` let FFmpeg convert to RGB, and that conversion reads "unknown" as BT.601
  (C03028 came out B31F28) while every encoder line here takes untagged SDR as BT.709. The frames are
  labelled first (`bt709_label_filter()`, tags only), as #333's mixing filters do; a tagged source is
  read by its own tag, an HDR one is tone-mapped as before. Test:
  `test_rgb_views_of_an_untagged_source_read_it_as_bt709`.
- **`color.py --retag` rewrites the colour description the stream itself carries, and checks it.**
  H.264, HEVC, MPEG-2, AV1 and VP9 keep it in the bitstream (VUI, sequence header, frame header).
  Decoders, ffprobe included, read that before the container's `colr`/Colour. Through 2.10.10 the
  stream copy set only the container's tags (`-colorspace`/`-color_primaries`/`-color_trc`), so a
  source that carried tags in the stream kept them and the run said `completed` (6.1 and 8.0.1
  alike). The copy now also runs the codec's `*_metadata` bitstream filter (`-bsf:v:0`, in every
  FFmpeg from 5.0 and in each captured `tests/fixtures/ffmpeg_bsfs_*`). That filter rewrites
  headers only, so the copy stays lossless. The range flag is written as the probed range, because
  `h264_metadata` sets limited when the VUI had no signal type. A missing filter is a re-encode,
  not a refusal. Every run probes its output twice: ffprobe's stream tags and the first decoded
  frame's. From 8.1, ffprobe's stream tags follow the container's `colr` while the H.264 decoder
  still outputs the VUI's, so the stream tags alone passed a container-only copy there. A frame
  tag may be unspecified (8.1's ProRes decoder leaves frames untagged), but not different. Other
  tags after the copy mean a re-encode, said in
  `reencoded` and `notes`; other tags after the re-encode mean `kind: verification`. ProRes has no
  filter that writes every target (its transfer field has no BT.601), and ffprobe reads its
  container tag, so ProRes is a container retag. Code: `color.retag()`, `color.retag_bsf()`.
  Tests: `test_color_retag_rewrites_the_tags_the_stream_itself_carries`,
  `test_color_retag_fallback_keeps_extra_audio_and_subtitles_when_it_can`.
- **`--retag`'s re-encode puts the tags on the frames (`setparams`), not in output options.** From
  FFmpeg 7.1 `-colorspace` feeds the graph's colourspace negotiation and the encoder takes the
  frames' tags. A bt709 source retagged bt601 came out with a converted matrix and bt709
  primaries/transfer on 8.0.1 and 8.1.3, its pixels changed. setparams labels the frames, which
  every version's encoder writes: identical pixels and the requested tags on 6.1.1, 7.0.2, 8.0.1
  and 8.1.3. The same rule as `bt709_tag_args()`: on 7.1+ a tag is never an output option on a
  frame that does not already carry it. The other users of those options (`_cpu_encoder_args`,
  `_x265_hdr_default`, `_vt_args`) pass an HDR source's own probed tags, which its frames carry,
  so they convert nothing; one whose probe lacks a tag gets a default there, and that path is
  unchanged here. Code: `color.retag()`. Test:
  `test_color_retag_reencode_fallback_labels_the_frames`.
- **`--correct` converts through bt601 on both legs** (not bt709), because on every tested
  FFmpeg the 709 round trip through 8-bit 4:2:0 loses ~5 dB more than 601. Code:
  `color.py _rgb_stage()`. Test: `test_color_correct_identity_holds_on_a_bt709_tagged_source`.
  This is a YUV picture's working space: the pair cancels because the picture comes in as YUV (an
  RGB source too on the H.264 line, which converts it to BT.709 first). An RGB source (neither HDR nor BT.2020) on an alpha
  line (`--keep-alpha`) meets no matrix on the way in (and the way in names none: with
  `scale=in_color_matrix` on RGB frames, FFmpeg 7.1 wrote BT.601 samples whatever the way out
  asked for), so the way out decides what the file holds:
  bt709 on a line that stores YUV, which is then tagged BT.709 (#496, see "the alpha path beyond
  export"), bt601 on one that stores RGB, where FFmpeg converts back with that default. Code:
  `color.py working_matrix()`. Test: `test_an_alpha_line_shows_the_colour_of_its_source`.
  `--temperature` at its default 6500 adds no term: `colortemperature=temperature=6500` is not an
  identity (it tinted grey 808080 to 7E7E7B, #410). Test: `test_color_correct_defaults_leave_grey_grey`.
- **`--lut` converts through BT.709 on both legs, in float RGB** (#410). A LUT maps the RGB the picture
  really shows, so its legs are the picture's own matrix (BT.709, or BT.601/RGB already converted to
  it on the encoder line), not --correct's working space. Left to libavfilter they disagreed (in by
  the frame's tag, out by swscale's BT.601 default) and an identity LUT shifted every colour (2FAE4E
  to 249A4B); with `gbrpf32le` an identity LUT returns what `--lut-strength 0` does on 6.1, 8- and
  10-bit, limited and full range. A blend (`--lut-strength` below 1) is made in that RGB too. Code:
  `color.py lut_legs()`. Test: `test_color_lut_identity_returns_the_picture`. An RGB source on an
  alpha line takes `working_matrix()`'s legs, as `--correct` does: its qtrle/PNG line got BT.709
  legs and FFmpeg's BT.601 conversion back, and an identity LUT wrote 30C050 as 3CD753 (#496).
