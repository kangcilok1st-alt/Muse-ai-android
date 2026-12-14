# Design decisions detail — The alpha path beyond export

Full entries from `design-decisions.detail-05-3-1-5-to-3-3.md`: behaviour, rationale,
code and the test that pins each. Report one only if its rationale no longer holds, and
say which sentence is wrong. When a decision changes, edit it here.

## After 3.2.2 — the alpha path beyond export (#433)

Context: `export.py`'s alpha presets kept and checked an alpha channel, but every tool that grades
or composites wrote opaque H.264 and still said `verified: true` on a ProRes 4444 source whose alpha
it had dropped, and nothing could make a transparent canvas to draw one graphic on. Decisions:

- **An alpha line is asked for, never inferred.** `--keep-alpha` (`color.py --correct/--lut`,
  `graphics.py`, `overlay.py`) and `background.py --transparent` write ProRes 4444 by default
  (`--alpha-codec qtrle|png|vp9`); without the flag the tools write the same H.264 line as before.
  Switching an alpha source to ProRes on its own would change the codec, container and size of an
  existing call's output, which is not an additive change. A container that cannot hold the line
  (`.mp4` for ProRes, `.mov` for VP9) is refused before anything runs. Code: `_common/alpha.py`
  `check_alpha_args()`. Test: `test_color_on_an_alpha_source_without_keep_alpha_is_not_verified`.
- **A lost alpha fails verification instead of passing.** The one change to a call without the new
  flags: on a source that stores an alpha plane and uses it (a frame below opaque), a re-encode that
  writes no alpha adds an `alpha` step with `ok: false` (`reason: alpha_dropped`, `attribution:
  artifact`) and an `alpha_dropped` warning, so `verified` is false. The run still completes and
  writes its file; `--drop-alpha` records that an opaque output was wanted and adds no failing step.
  An opaque source is not decoded for this and reports exactly as before (the check needs the pixel
  format, or a VP9 stream's `alpha_mode` tag, to show an alpha plane first). Code: `alpha.report()`,
  `alpha.lost_step()`. Test: `test_color_on_an_alpha_source_without_keep_alpha_is_not_verified`.
- **The alpha line keeps the source's colour tags, as `--codec prores` does.** An alpha master is an
  editing master: it converts no matrix and draws no BT.709 label, so `decision.keeps_source_tags()`
  is true for both. A grade's RGB legs (and an RGB layer's conversion) leave the frames untagged
  (6.1) or relabelled (7.1+), so the source's tags are put back on the frames with `setparams` at
  the end of the chain and named on the stream; with the frames already carrying them, 7.1+'s
  output-option negotiation has nothing to convert. Code: `decision.keeps_source_tags()`,
  `alpha.finish_chain()`, `alpha.tag_args()`. Test:
  `test_color_keep_alpha_grades_a_prores_4444_clip_and_keeps_its_alpha`.
- **An RGB source that is neither HDR nor BT.2020 is converted to BT.709 on a YUV alpha line and tagged so (#496).** "It converts
  no matrix" in the previous entry holds for a YUV source, which has one to keep. An SDR RGB source (qtrle, PNG in
  `.mov`/`.mkv`; one that probes HDR or BT.2020 is not converted to BT.709: FFmpeg's own conversion makes its YUV, as before) has none, and ProRes 4444 and VP9 store YUV, so one conversion is made whatever
  the tool does. Left to FFmpeg it was BT.601, with no tag on 6.1: a 1280x720 master read as
  BT.709 showed 30C050 as 26AB4D, from `color.py --correct`, `graphics.py` and `overlay.py` alike
  (`--lut` wrote BT.709 samples with no tag). The conversion is now BT.709, RGB layers are
  converted to match, and the line is tagged BT.709 (matrix always; primaries and transfer the
  source's own when it has them), as the H.264 line treats an RGB source. `color.py` makes it in
  the grade's own way out of RGB, not in a conversion in front of it, so the grade of an RGB source
  is the same on every `--alpha-codec`. A qtrle/PNG line keeps the RGB (through the 4:4:4 YUV the
  tools work in, both ways with one matrix). An untagged YUV source is unchanged on every line: its
  samples are kept, and an RGB line reads them as FFmpeg's default, BT.601. Code:
  `alpha.rgb_to_bt709_line()`, `alpha.source_format()`, `color.py working_matrix()`. Test:
  `test_an_alpha_line_shows_the_colour_of_its_source`.
- **A conversion the alpha line makes names its matrix where FFmpeg 6.1 would not read the tag
  (#496's siblings).** Three more places took BT.601 on a BT.709-tagged source. `color.py` to a
  qtrle/PNG line: FFmpeg puts the conversion to RGB in front of `alphamerge`, ahead of
  `finish_chain()`'s label, so the graded YUV is labelled at the end of the colour branch too
  (`alpha.matrix_label()`; 30C050 came out 3CD753). `--alpha-mode premultiplied` on a ProRes
  4444/VP9 line: the way to RGB and back around `premultiply` name the line's matrix (opaque
  30C050 came out 3CD753 from `color.py`, 25AC4E from `overlay.py`). An RGB `overlay.py --video`
  layer with `--keep-alpha`: `matrix_chain()` converts nothing on an alpha line, so the layer
  became YUV by the default (pure red read FF1800); on a BT.709 line it is converted to BT.709,
  as an `--image` layer already was. With `--chromakey` the layer is keyed as BT.601 YUV first
  (the filter computes its key in BT.601 whatever the frames say) and converted after the key.
  Test: `test_an_alpha_line_shows_the_colour_of_its_source`.
- **An RGB source's `gbr` colour space is not carried over (#454).** It says the stored samples are
  RGB, which is the pixel format's to say: the PNG line tags itself `gbr`, and on a YUV line
  (ProRes 4444, VP9) the label would call YUV samples RGB. So the output of a PNG-in-`.mov` source is
  tagged like that of an untagged qtrle source of the same pixels, and graded the same. Every probed
  tag passed back to FFmpeg goes through `_common/color.carried_tag()`, because the output options
  parse an older table than the one ffprobe prints: `-colorspace` refuses `gbr`, `-color_trc`
  refuses `bt470m`/`bt470bg` (it says `gamma22`/`gamma28`); setparams takes ffprobe's names. Tests:
  `test_color_keep_alpha_grades_an_rgb_source_tagged_gbr`,
  `test_every_probed_colour_tag_is_spelled_the_way_its_destination_takes_it`.
- **`color.py` never grades the alpha.** The alpha is split off the source and merged back
  (`alphamerge`) after the grade, which runs at 4:4:4 (8-bit: the grade filters' own depth). The
  merge is onto that 8-bit picture, so the alpha is written with 8 bits of precision whatever the
  output line stores: an 8-bit alpha (qtrle, PNG) comes back unchanged, while a 10- or 12-bit one
  (ProRes 4444) loses its low bits (#463 A155, measured on FFmpeg 6.1.1: a ProRes 4444 source of
  alpha 513 of 1023, decoded `yuva444p12le`, was written as 514 to 519 of 1023, two 8-bit steps
  dithered). The written alpha is compared with the source's frame by frame (tolerance 2 of 255),
  exactly as export's alpha presets are. Code: `color.main()`. Test:
  `test_color_keep_alpha_grades_a_prores_4444_clip_and_keeps_its_alpha`.
- **`color.py --source-alpha-mode premultiplied` grades the straight colour of a premultiplied
  source (#453, the owner's request, added during the feature freeze).** `--keep-alpha` grades the
  colour planes as stored, so on a source whose colour is already multiplied by its alpha a lift or
  a gamma moved a partly transparent edge differently from the opaque pixel next to it (a LUT or
  `--correct --gamma` came out up to 146 codes apart under alpha 128 and 64; a pure gain, which
  scales both, hid it). Alpha is not guessed from the file: the caller says it, and the default,
  `straight`, is the command it always was. `premultiplied` puts `format=gbrapf32le,
  unpremultiply=inplace=1` (in float RGB, with the source's matrix named on both legs as
  `finish_chain()` does for its premultiply; alpha 0 stays 0) in front of the grade, and writes the
  colour premultiplied again through `finish_chain()`'s existing RGB premultiply, so `alpha_mode`
  is `premultiplied` unless `--alpha-mode straight` asks for a straight master. That premultiply
  now runs in 16-bit instead of 8-bit RGB for every tool that has `--alpha-mode premultiplied`: at
  8 bits a 10-bit ProRes colour under alpha 128 was off by 1.5 codes once divided by its alpha
  again. The result and the `alpha` step carry `source_alpha_mode`, so a caller can see which
  reading the grade took; the alpha plane is not touched in either mode. The flag without
  `--keep-alpha` is refused (`source_alpha_mode_needs_keep_alpha`): without the flag the alpha is
  dropped or lost, and there is no colour to divide. Not done: dropping the alpha ahead of
  `--to-sdr`'s zscale chain. FFmpeg 6.1's zscale passes a `yuva444p12le` HDR source through
  unchanged and the written H.264 is opaque anyway (`alpha_dropped`); a plane-dropping `format=`
  needs a map from every alpha pixel format to its opaque one, and no build that treats the plane
  differently was at hand to show it is needed. Bounds measured on 6.1.1 (a 30C050 fill under alpha
  255/128/64/0, premultiplied, graded with `--correct --gamma 1.6` and a LUT): ProRes 4444's
  re-straightened colour is within 0.9 codes of the opaque band's at alpha 128 and 1.7 at 64; qtrle,
  whose grade goes through an 8-bit 4:4:4 working picture, within 1.7 and 2.9, so the test holds
  it to 3.5. The ProRes 4444 leg that keeps the mask at 16 bits converted the graded YUV to RGB
  with `format=gbrp16le`'s swscale default, BT.601, so on a BT.709-tagged master the whole
  premultiplied run was written by that matrix while the stream stayed tagged BT.709: an opaque
  pixel was 181,129,75 where the straight run wrote 177,126,77 (the reporter's LUT, #740). The
  leg now names the matrix its samples are in (`alpha.wide_merge_leg`, the source's, or the
  BT.709 an RGB source's YUV line is, #496); an untagged source keeps swscale's default. Code:
  `alpha.unpremultiply_leg()`, `alpha.wide_merge_leg()`, `color.main()`. Test:
  `test_color_source_alpha_mode_premultiplied_grades_the_straight_colour_453`,
  `test_color_source_alpha_mode_premultiplied_on_a_tagged_master_matches_straight_740`.
- **Compositing is checked against a floor, not an equality.** A layer drawn on the picture adds
  coverage, so the written alpha cannot equal the source's: `graphics.py`/`overlay.py` pass when the
  stream stores an alpha plane, no frame's alpha is below the source's, and the output did not turn
  opaque in every frame the source was transparent in (what a dropped alpha reads as). A layer that
  covers the whole frame for the whole clip fails `opaque_everywhere`: there is no alpha left to
  keep, and the step says so rather than guessing that was intended. Boxes are composited as layers
  (`overlay` blends the alpha; `drawbox` leaves it as it was), libass gets `alpha=1`. Code:
  `alpha.kept_step()`. Test: `test_graphics_and_overlay_render_on_a_transparent_canvas`.
- **An `overlay.py --video` layer with alpha keeps it**, with or without `--keep-alpha`: a VP9 layer
  is decoded with libvpx-vp9 (FFmpeg's own VP9 decoder drops the alpha layer), and an RGB layer
  (qtrle, PNG in .mov) is converted to BT.709 YUV in `yuva444p`, not `yuv444p`. Both covered the
  picture as an opaque rectangle. This changes the picture of an existing call, and only where the
  old one was wrong. Code: `overlay.main()`, `alpha.decoder_args_for()`. Test:
  `test_overlay_keeps_a_video_layers_alpha`.
- **What cannot be read is not taken as opaque.** A source that stores an alpha plane (or a
  palette, which can hold transparency the pixel format does not show) and whose alpha cannot be
  measured counts as using it, so an output without alpha fails; a VP9 source or layer with alpha
  on a build with no libvpx-vp9 decoder is refused (`decoder_missing`, read from `ffmpeg -decoders`,
  not the encoder list) rather than composited opaque. A decoder list that cannot be read is
  unknown, not missing, as for filters: libvpx-vp9 is still asked for and ffmpeg says whether it
  exists. `export.py`'s alpha presets take the same guard before they measure the source: with
  only FFmpeg's own decoder a VP9 alpha source and its written line both read opaque, and the step
  passed with the transparency gone. `doctor` reports `decoder:libvpx-vp9` from the same list
  (`test_doctor_resolves_the_declared_decoder_capability`). The measurement is read frame by frame from
  the pipe (an hour at 30 fps was ~250 MB held at once). A planned input a dry run cannot probe yet
  is not refused as opaque (its window is given: a clip of unknown length has no end to default
  `--end` to). `color.py --retag`'s fallback re-encode gets the same `alpha` step. Code:
  `alpha.source_alpha()`, `alpha.frame_means()`. Test:
  `test_alpha_checks_do_not_pass_what_they_could_not_read`.
- **On a BT.709-tagged alpha line, RGB layers are converted to BT.709.** The line keeps the source's
  tags, and FFmpeg 6.1 turns an RGB logo or box into YUV with BT.601, so saturated colours shifted
  under the kept tag. The YUV line of an RGB source that is neither HDR nor BT.2020 is BT.709 as well (#496) and converts its layers the
  same way. Drawn text colours (drawtext, libass) are not converted on an alpha line.
  Code: `decision.rgb_chain_to_bt709()`. Test: `test_graphics_and_overlay_render_on_a_transparent_canvas`.
- **`--alpha-mode` describes the written colour, as in `export.py`.** Sources are taken as straight;
  `premultiplied` multiplies the written colour by the alpha at the end of the graph.
