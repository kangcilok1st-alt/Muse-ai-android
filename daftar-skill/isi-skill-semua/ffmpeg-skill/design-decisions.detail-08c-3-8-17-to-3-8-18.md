# Design decisions detail 08c — after 3.8.17–3.8.18: leftovers, side inputs, blur chroma, sequence frames

Full text of the after-3.8.17–3.8.18 decisions indexed in `design-
decisions.detail-08-3-8-14-to-3-8-20.md`. Each entry gives the behaviour, why it
is deliberate, where it lives in code and the test that pins it. Report one only
if its rationale no longer holds, and say which sentence is wrong. When a decision
changes, edit it here and the index line.

## After 3.8.17 — leftovers of the old grouped issues (#510)

- **A still picture given where a clip is taken is shown for as long as the clip would be.** Read
  with a plain `-i`, an image demuxer gives one frame: `broll.py --insert logo.png --from 0.5` showed
  none of it (the trim starts past its one frame; with `--from 0` it was one frame through 3.8.11,
  and 3.8.12's `eof_action=repeat` holds it), and `grid.py CLIP logo.png` counted the cell as
  0 s long, so the grid was 0 s and the run ended in a traceback on the empty file. The still is opened with
  `-loop 1` and a `-t` that bounds it (the grid's length; for a cutaway, two of the loop's frames
  past the end of the trim, which starts at B's first frame at or after `--from` on the loop's own
  25 fps: `--from` plus the length cut off the one frame of `--from 0.041 --duration 0.033`), and
  a grid cell that is a still takes no part in choosing the grid's length; a grid of stills
  only is refused (`kind: input`), naming `insert.py`, which makes a clip of a still. A still has
  no material to run out of, so broll.py's check of B's length past `--from` skips it (image2
  gives a TGA a duration of one frame, and that was refused), and a grid whose first cell is a
  still is named `.mp4`, not after the still's extension. Still means
  what `probe._is_still()` means: one picture read by an image demuxer, so a GIF is a clip here
  as it is to `--image` (a one-frame GIF is still one frame). Code: `probe.is_still_input()`,
  `probe.still_loop_args()`, `overlay.main()`. The other way round, a still as `overlay.py`'s main picture under a
  looped `--image` is one picture out: with no duration to bound by `-t`, the overlay filter
  takes `shortest=1` (`-shortest` alone never ended it, and the run went on to its timeout).
  Test: `StillAsClipTests`. Seen and not changed here: `cut.py`, `join.py` and a render clip read a still as one frame
  (`cut.py STILL --start 0 --end 2` writes 0.04 s with `verified: true`, as it clamps any `--end`
  past an input; `join.py --transition none` joins one frame; a render clip with `in`/`out` on a
  still is cut to one frame and then refused by the join's transition). What a still means
  there (refused, naming `insert.py`, or held for the window asked) is a decision of its own:
  for `cut.py` it is refused since #531 ("After 3.8.23"), and for `join.py` since the decision
  recorded in "After 3.9.2".
- **A font file the caller names is refused when it is not there or not a font**, from
  `--font-file` (`overlay.py`, `graphics.py`) and from a brand file's `font_file` (those two and
  `caption.py` when it burns, which hands libass its folder; `--mode mux` draws nothing). On FFmpeg 6.1.1 drawtext that cannot load its
  `fontfile=` asks fontconfig for a default face and exits 0 (a missing file did the same), and
  libass finds no face in the folder and does the same: the run completed with
  `font_used.substituted: false`. The file is read by its first bytes (TrueType, OpenType/CFF,
  collection, WOFF/WOFF2, Type 1, BDF, PCF), not its extension; a `.dfont` and a gzipped PCF pass
  by name, unread. A brand `font_file` is checked only where text is drawn with it, so
  `overlay.py --image --brand`, `graphics.py --template progress` (a bar, no text) and
  `caption.py` with no input video (it writes the SRT only) do not read it. Code: `fonts.require_font_file()`. Test:
  `test_a_font_file_that_is_not_a_font_is_refused`.
- **A brand file key no tool reads is refused** (`kind: input`, with the nearest known key), in
  every block: the top level, `colors`, `caption`, `styles` and `styles.caption` (the last two take
  the same keys, since `brand_caption_style()` merges them). render.py has refused an unknown
  project key since review 9 for the same reason: a misspelt `"safe_margn"` drew the default.
  `colors.accent` is accepted: `BRAND_DEFAULTS` and `examples/brand.json` carry it as a palette
  entry, though no tool draws with it. `loudness` is read by no tool (A107) but the example
  carried it until 3.8.8, so it is not refused: it gets a note. Code: `decision.BRAND_KEYS`,
  `check_brand_keys()`. Test: `test_a_brand_key_no_tool_reads_is_refused`.
- **`report.py --pack` takes the table `render.py --template all` writes, and nothing else.** The
  first table's header must be that table's five columns in its order, the line under it its
  five-column delimiter row, and every later line of the table is a row that must have five
  cells (a row of empty cells, `| | |`, is a row, not a second delimiter); a later table in the
  file ends the pack instead of joining it. Any Markdown with a
  table was rendered and reported `verified: true` (the step only says the HTML was written).
  Code: `report.PACK_HEADER`, `pack_report()`. Test: `test_report_pack_takes_only_the_pack_table`.
- **A silent output's loudness step is pinned by a test.** `loudness.py` has reported it not ok
  with `reason: not_measured: ...` and no `lufs` since 3.6.7. No real input reaches it (a silent
  or too-short input is refused before the encode), so the test replaces only the output's
  measurement, in a child process. Test: `SilentOutputLoudnessTests`.
- **Left for a product decision then:** the render filter check, look.py's HDR path, the cut
  dry run and the four #429 items. All seven were decided after 3.8.20 (detail-08d).

## After 3.8.18 — side inputs as outputs, the blurred pad's chroma and sequence's frames (#522, #527, #529)


- **An output named like a file the run reads but does not hand to ffmpeg as `-i` is refused**
  (#522), `kind: input`, `reason: output_is_input`, before anything is written and in a dry run
  too. `run()`'s guard compares the output with the command's `-i` inputs only, and
  `sync.py REF SECOND --trim-second` writes from SECOND alone: REF named `SECOND_synced.mp4` (the
  default output name) or given as `-o` was replaced with `--overwrite`. The sweep of that class
  (each side-file flag given again as `-o`, with `--overwrite`) found the same in
  `cut.py --snap-source`, `metadata.py --chapters`, `graphics.py` and `overlay.py` `--brand` and
  `--font-file` (a brand file's `font_file` too), `silence.py --words` and `--filler-words`, and
  `join.py --list`; each tool now compares its output with those files once it is known
  (`refuse_output_is_input()`, the tool-level twin of the guard). Already refused, and not changed:
  `caption.py`'s cue, SRT, ASS and brand files, `audio.py --music`, `--effects` and `--replace`,
  `waveform.py --srt`/`--text`, `render.py --template`'s side files, `sync.py --replace-audio`.
  A LUT (`color.py --lut`) is not replaced: ffmpeg picks no muxer for a LUT's extension (`.cube`,
  `.3dl`, `.dat`, `.m3d`, `.csp`) and `lut3d` does not read a LUT named like media, so both fail
  as `kind: ffmpeg` with the LUT unchanged. Not measured here: another case of the name on a
  case-insensitive volume when the output does not exist yet (`same_file()` compares resolved
  names until both files exist). Test: `test_an_output_named_like_a_file_the_run_reads_is_refused`.
- **A side file is never written over a file a brand file names** (review of #534). The side-file
  guards compared a side output with the brand file but not with its `font_file` and `logo`:
  `graphics.py --write-ass`, `caption.py --write-srt` and `--write-ass`, and
  `render.py --template --write-project` with `--overwrite` replaced the brand's font (or logo)
  with the text they write. graphics.py now guards with the font it draws with, caption.py with
  the brand's font_file and logo, and render.py's `--write-project` with every file the project
  reads (`project_input_files()`, which already followed the brand to them). `load_brand()`
  adds the font_file and logo to the files a `--plan` binds, so a plan is not written over them
  either; caption.py hands libass the font's folder, so its plan named no font. The sweep (each
  side output named like each side input, brand-named files included, with `--overwrite`) found
  every other guard holding: graphics and overlay `--plan`, cut, metadata, join, silence and sync
  `--plan`, silence `--edl` and `--timemap`. Seen and not changed here (fixed by #535, detail-08d
  "After 3.8.19"): `waveform.py --brand` failed on every brand file, the default one included, because
  the brand background `101418` is a bare hex colour starting with a digit, which
  `validate_color()` refused although detail-08b ("After 3.8.16") says six bare hex digits pass. Test: `test_a_side_file_never_replaces_a_brand_files_font_or_logo`.
- **`verify.py` never replaces a cue file without `--overwrite`, and the caption step fails on it
  instead of the run being refused** (#522). Through 3.8.18 the `<stem>_cues.txt` it writes in
  `--out` was replaced unasked. Without `--overwrite` an existing one is left as it is and the
  caption step is a failure `kind: input`, `reason: output_exists`, with the other steps run: a
  rerun into the same `--out` already fails each step on its own existing output ("After 3.8.13"),
  and the cue file belongs to the caption step. A link or a folder at the name is never written
  through, `--overwrite` or not (a folder was a traceback). A `--report` that names a file the
  steps write (`OUT/clip_cut.mp4`, the cue file, a caption sidecar) is refused before any step
  runs, `reason: output_path_taken`; it replaced that step's output once the steps had read it.
  Test: `test_verify_leaves_an_existing_cue_file_and_keeps_its_report_off_its_own_names`.
- **A blur's chroma radius is evaluated by boxblur on the chroma planes' own size** (#527).
  `pad_filters()` (`fit.py --fit blur`, `--pad-fill blur`, `waveform.py --image-fit blur`;
  `export.py --pad-fill blur` too, though its presets' frames are 720 px or more and never meet
  it) clamped the radius to the luma plane and gave chroma the same one: a 160x120 source to 9:16
  (a 68x120 frame, 34x60 chroma) failed inside ffmpeg. `redact.py` had its own chroma bound,
  written for 4:2:0, and a 4:1:1 or 4:1:0 source (DV) failed a 30x30 region. Both now hand
  boxblur an expression on `cw`/`ch`: the radius asked for (the luma one for a pad, half of it, at
  least 1, for redact), or the largest the plane holds, `floor((min(cw, ch) - 1) / 2)`, or 0. On
  a frame large enough nothing changes: the pad's chroma radius is still the luma one, and
  redact's output on 4:2:0 and 4:4:4 is the same pictures (compared frame by frame on odd and even
  regions). Not verified here: FFmpeg 7.1, which refuses a radius 6.1 took; the bound is the one
  redact.py's 4:2:0 numbers already passed there. Code: `_common.decision.boxblur_chroma_radius()`.
  Test: `test_a_blur_holds_every_plane_on_a_small_or_subsampled_frame`.
- **`fit.py --smooth interpolate` makes its frames at `--fps` when given** (#527): made at the
  source's rate and then put on `--fps 60` by the fps filter, every other frame of a 2x slow
  motion was a repeat (117 distinct pictures of 240; 232 now). `--smooth blend` is not changed:
  blending two neighbours makes one new picture per gap whatever the rate (119 distinct pictures
  of 240 with the blend at 30 or at 60). A VFR source whose speed change puts the picture on the
  grid now says "source looks variable-frame-rate" as one conformed by the fps filter does.
  Test: `test_fit_interpolates_slow_motion_at_the_rate_it_delivers`.
- **`sequence.py` decodes every frame once before the encode and refuses one that does not
  decode** (#529), `kind: input`, `reason: still_unreadable`, naming the frames (`frames`,
  `frames_unreadable`, `frames_total`). Only the first frame was probed, and a later text file
  named `.png` or a truncated PNG was dropped by the decoder while the fps filter showed the frame
  before it: the run completed with a picture missing. The check is one ffprobe over the concat
  list the encode reads, so it costs one more decode of every frame, and it runs under `--dry-run`
  too (ffprobe, not ffmpeg: the contract's dry-run note says so). When ffprobe fails or reads
  nothing back, the frames are not called bad: a note says they could not be checked and the
  encode runs as before; the contract's dry-run note and the reason's text say so too. Code:
  `sequence.undecodable_frames()`. Tests: `test_sequence_refuses_a_frame_that_does_not_decode`,
  `test_sequence_frame_check_that_cannot_be_made_calls_no_frame_bad`.
- **Checked and not changed:** `speedramp.py` with a sound whose sample rate reads 0 skips the
  per-segment sample count, but no run reaches a written file: a Matroska file patched to rate 0
  probes as 0 and its sound does not decode (FFmpeg 6.1.1: "Value inf for parameter
  'time_base'"), so the run fails in ffmpeg. `verify.py`'s caption step stopped at its
  `--timeout` leaves the `.srt` and `.ass` it had written: they are deliverables, not partial
  files ("Outputs and files": caption.py leaves its sidecar by design); removing them on a failed
  burn would be a decision of its own. The colour-name table is compared with the installed
  ffmpeg's `-colors` by `test_an_unknown_colour_name_is_refused_before_ffmpeg` on every CI job, so
  on 6.1, 7.1, 8.x and 9.x (all fifteen test jobs of #530 passed).

## Detail Files

Index: `design-decisions.detail-08-3-8-14-to-3-8-20.md` (one line per decision,
3.8.14–3.8.20). Siblings, read with `muse.read` when their decision is in
question: `design-decisions.detail-08a-3-8-14.md`,
`design-decisions.detail-08b-3-8-16.md`,
`design-decisions.detail-08c-3-8-17-to-3-8-18.md`,
`design-decisions.detail-08d-3-8-19-to-3-8-20.md`.
