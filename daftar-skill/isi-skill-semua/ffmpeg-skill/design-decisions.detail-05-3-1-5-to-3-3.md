# Design decisions detail — Square pixels, delivery masters, legal levels, alpha, smart cut, source carry, plugin install, compare scope

Behaviours from 3.1.5–3.3.0 and later fixes to them that look like bugs but are decisions, in short current form;
full entries (rationale, measurements, code, tests) are in the detail files at the end.
Report one only if its rationale no longer holds, saying which sentence is wrong.

## 3.1.5 — square pixels, and the geometry audit (#411)

- **A tool that sizes, crops, places or draws works on square pixels at display aspect; a
  tool that only re-encodes keeps stored size and SAR.** Non-square sources (1440x1080,
  DVD) scale keeping height (1440x1080 at 4:3 → 1920x1080; width to even), since filter
  graphs place in stored pixels. Sizes/rectangles/margins are in that displayed frame
  (`look.py`/`cropdetect.py`'s). Geometry-untouched tools (`cut`, `color`, `denoise`, `pad`, `freeze`,
  `export --no-scale`, copy) keep stored size; the scale is said once in `notes`.
- **An EXIF-rotated still is sized upright**: `probe()` reports the first decoded frame's
  rotation; decoding stays ffmpeg's autorotate.
- **`overlay.py --text` wraps a line wider than the frame** (between side margins; explicit
  `x,y` counts from x) and notes "wrapped to N lines". `graphics.py` `title`, `lower-third`,
  `chapter`, `bug` wrap too; the lower-third bar widens to the widest wrapped line.
- **Wrapping measures width; height is said, not fitted** (#416): a block taller than the
  frame, or text too near an edge to wrap, is drawn as asked and named in `notes`; the font
  is not shrunk.
- **A grid label uses a font covering its script;** over-wide labels shorten from the end
  with an ellipsis (right-aligned; the start tells takes apart). `font_used` is the first
  label's, differing fonts noted; Thai drawtext labels are unshaped.
- **`freeze.py --at T` holds the frame shown at T** (first at/after T; a freeze on a cut
  holds the new shot), cloned (`tpad`) before `setpts`, taken after the half-frame
  tolerance so a VFR gap yields one; no frame at/after T → `--mode insert` holds the last.
- **hh:mm:ss:ff counts from the file's first frame, not a start timecode.** A four-part time
  past the end of a timecoded source gets a `hint` naming that; a time in another input is
  judged against that input's own timecode and length.
- **`look.py` sheet stamps come from the file's own timestamps** (`-copyts
  -start_at_zero`); `scenes.py --sheet` picks scene frames by time (VFR);
  `look.py --compare` letterboxes, never stretches.
- **`broll.py` scales an odd-sized A-roll to even up front** (`odd_dimensions_scaled_even`);
  the runner's retry reaches only `-vf`, not `filter_complex`.
- **`straighten.py --fit crop` scales by |cos| + max(W/H, H/W)|sin|** of the displayed frame
  (|cos|+|sin| left corners black on 16:9); output is the displayed size to even, square
  pixels, scale rounded up so the window stays covered.
- **`loop.py` has no repeat cap**: the concat list costs ~100 bytes/repeat against a whole
  clip of output per repeat; disk fills first.

## 3.1.7 — the same mechanisms, where earlier fixes did not reach (#414)

- **`silence.py --margin` is kept around silences only, not filler spans** (a filler cut is
  word + `--filler-pad`; margin both sides inverted short words). Margin applies per
  silence before merging; a silence narrower than two margins removes nothing.
- **A transcript is on the file's clock**: the 16 kHz engine WAV and `--karaoke` decode pad
  late-starting sound (`aresample=async=1:first_pts=0`). A Whisper transcript with no text
  is `no_speech`; text without word timings is still a build without them.
- **An exported timeline counts source positions from each source's start timecode, at its
  own rate** (project times from the first frame): EDL labels (drop-frame `;` where the
  source is; record `FCM: NON-DROP FRAME`), FCPXML `start`, OTIO `available_range`. `out`
  past the end ends there with a note; `in` at/past the end and chapters `metadata.py`
  would refuse are refused. Music-bed timecode unread; impossible start timecode = none;
  EDL `M2` speed in the clip's fps.
- **`caption.py` rewrites an SRT only when ffmpeg would read it differently** (hours
  required, `,5` = 5 ms vs `parse_srt()` 500 ms). Uniform timings go as-is, else
  `_adjusted.srt`; non-0-9 digits refused (#765).
- **`--mode mux` keeps every existing subtitle track**, converted for the container
  (WebVTT for `.webm`; EIA-608 as-is in `.mov`); unconvertible tracks, and picture/sound
  WebM cannot hold, are refused up front.
- **An explicit `--font` on Windows is looked up in the family table first**, then by
  file-name prefix (Windows file names rarely start with the family name).

## 3.1.8 — earlier fixes, where they had not reached (#415)

- **A file a child tool of this run wrote is this run's own** (`remember_written()`), so
  render's chapters stage may place over its export stage's delivery without `--overwrite`.
- **`metadata.py` writes MPEG-4 faststart** — every MP4 write is faststart; a stream copy
  otherwise moves a faststart input's index to the end.
- **A `.webm` source's default output name is `.mp4`**; encoders are not switched for a
  container name. One pre-run check (`output_container_codecs`, dry runs included) refuses
  `.webm`/`.mxf`/`.avi`/`.wmv`/`.asf`/`.flv` outputs of the B-frame H.264/HEVC line and
  `.mpg`/`.mpeg` of the AAC line (no presentation time stored; seeking readers decode
  nothing; MXF loses reorder). B-frame stream copies from another container into
  `.avi`/`.wmv`/`.asf` are refused by `has_b_frames`; other copies go to the muxer (MXF
  copy works). `.avi`/`.wmv` sources keep their extension and are refused with the hint
  (`.mov` prores / `.mkv`), not renamed. No `-bf 0`/PCM-by-extension. Stream copies
  (`metadata.py`, `export --preset copy`) keep the source's extension.
- **`waveform.py --title/--srt/--text --dry-run` says its text sizes are placeholders** (the
  real sizes are measured from the render a dry run does not write); no invented numbers.
- **`batch.py`: each item's intermediates live in their own `<index>-<random>` directory**,
  removed however the item ends — no stem collisions, no leftovers refusing a rerun.
- **`batch.py`: a step without `{out}` passes its input on; the last file written is
  delivered.** No step naming `{out}` legitimately writes nothing (`written: false`, `ok`
  from exit codes, cache claims no file). Delivered intermediates keep their extension
  unless `ext` is set; delivery holds the output lock, copies-beside-then-renames across
  filesystems. `--dry-run` refuses existing final paths; `check --dry-run` on an unwritten
  file grades nothing.
- **`batch.py` final-name collision check ignores case** (one file on macOS/Windows defaults).
- **No fallback retries after a classified ffmpeg failure** (full disk, missing
  encoder/filter, unreadable input): export's subtitle ladder, `color --retag`, `cut` copy
  fallbacks and `sync` copy paths stop with the first error (`fail_if_classified()`).
- **A stop after the deliverable is written says the file is kept** (named, carried as
  `output`) and keeps the child's exit code (124, 130/143; signal = 128+signal). Applies to
  export `--normalize`, post-write reads, render stages, plans, packs (`kind: timeout`).
- **An ffprobe call is limited to `min(120 s, --timeout)`**; `--timeout 0` leaves probes
  through `run()` unlimited, version/stream/encoder reads keep 120 s. A probe hitting its
  own ceiling does not advise raising `--timeout`.

## After 3.1.8 — delivery masters (#417–#423, review of #430)

- **Alpha presets stay on the CPU under `--hw`**: VideoToolbox ProRes is 422 HQ and would
  write `prores4444`/`prores4444xq` opaque; they keep `prores_ks` with a note. `key-fill`
  likewise.
- **Alpha is compared over every frame** (64x36, within 2 of 255); differing counts
  compare mean + most transparent (`paired: false`). Dry runs decode nothing. VP9 via
  libvpx-vp9.
- **`key-fill` writes picture and sound only**; subtitle/data tracks are listed in
  `non_av_streams.dropped` (`reason: key_fill`). Both files are guarded outputs; the fill
  is written via temp file and moved in only on success.
- **A `--plan` path may not be any file a planned command writes**, not only `output`.

## After 3.2.1 — broadcast legal levels, measured

- **The out-of-range share is counted, not estimated**: planes masked through `lutyuv`
  (out → top code, else 0), mask mean via `signalstats`, exact to the sample. BRNG is
  reported (`brng_pct`), never decides. Mask value is a literal, not `maxval`.
- **Standards are percent of nominal swing; codes follow bit depth.** `bt709` 0–100 %
  luma (16–235/16–240 at 8 bits, 64–940/64–960 at 10); `ebu-r103` luma −1 %..103 %
  (14–241, 56–966), chroma |C| ≤ 0.55 span (5–251). Limits round inward. Y'CbCr codes
  only; RGB gamut errors of legal codes are not counted (reference says so).
- **The row judges the worst frame**: FAIL above `--levels-tolerance` (1 %) in any frame;
  shares/worst time in `levels`; a `format` row, FAILing without a platform too.
- **RGB/grey pictures are not measured** (converting would measure the conversion); a
  full-range file is measured with a note.
- **Depth comes from ffmpeg's pixel-format table, not the format name** (`nv12` is 8-bit).
  A partial measurement is no measurement: non-zero exit or mismatched frame counts →
  `could not measure`.
- **`color.py --legalize` clamps after the 4:2:0 conversion and measures the written
  file** (`legal_levels` step at the same 1 %/frame, `legalize_residual`;
  `--quality 0` → zero). Non-h264 `--codec`,
  `--retag`, `--strip-dovi` refused. Full-range sources scale to limited first.
- **`--legalize --keep-alpha` is refused; `--drop-alpha` runs.** Every alpha codec converts
  the clamped picture again; legalize the opaque delivery or measure with `check --levels`.

## After 3.2.2 — the alpha path beyond export (#433)

- **An alpha line is asked for, never inferred**: `--keep-alpha` and `background
  --transparent` write ProRes 4444 (`--alpha-codec qtrle|png|vp9`); no flag, H.264 as
  before; unfit containers refused pre-run.
- **A lost alpha fails verification** (failing `alpha` step, `alpha_dropped`; file still
  written). `--drop-alpha` records intent; opaque sources report as before.
- **The alpha line keeps a YUV source's colour tags**, as `--codec prores` does: no matrix
  conversion, no BT.709 label; tags are put back on frames with `setparams` after RGB legs.
- **An SDR RGB source (not HDR/BT.2020) converts to BT.709 on a YUV alpha line, tagged
  so** (#496; FFmpeg default was untagged BT.601). `color.py` converts in the grade's RGB
  exit, same grade per `--alpha-codec`; qtrle/PNG keep RGB; untagged YUV unchanged. Every
  conversion names its matrix where 6.1 would not read the tag; RGB layers on a BT.709
  line convert to BT.709, drawn text does not; chromakey keys BT.601 first.
- **An RGB source's `gbr` colour space is not carried over** (#454): on a YUV line it would
  call YUV samples RGB. Every probed tag passed back goes through `carried_tag()` (output
  options parse an older table: `-colorspace` refuses `gbr`, `-color_trc` says
  `gamma22`/`gamma28` for `bt470m`/`bt470bg`).
- **`color.py` never grades the alpha**: split off, merged back (`alphamerge`) after a 4:4:4
  grade, at 8-bit precision — a 10/12-bit alpha loses low bits. Written alpha is compared
  frame by frame (tolerance 2/255).
- **`color.py --source-alpha-mode premultiplied` grades the straight colour** (#453):
  unpremultiply (float RGB) before the grade, premultiply on write (16-bit, unless
  `--alpha-mode straight`), reported as
  `source_alpha_mode`; alpha untouched; flag without `--keep-alpha` refused; wide merge
  leg names its matrix (#740). No alpha-drop ahead of `--to-sdr` zscale.
- **Compositing is checked against a floor, not equality** (plane stored, no frame below
  source, not opaque where source was transparent; full cover fails
  `opaque_everywhere`). Boxes are layers; libass `alpha=1`.
- **An `overlay.py --video` layer with alpha keeps it**, with or without `--keep-alpha`
  (VP9 via libvpx-vp9; RGB layers to BT.709 `yuva444p`). Only previously-wrong pictures change.
- **What cannot be read is not taken as opaque**: unmeasurable alpha/palette counts as
  used; VP9 alpha without libvpx-vp9 is refused (`decoder_missing`); an unreadable decoder
  list is unknown, not missing. Same guard in export presets; `doctor` reports
  `decoder:libvpx-vp9`; measurement streams; dry-run planned inputs are not refused;
  `color --retag`'s fallback gets the same `alpha` step.
- **`--alpha-mode` describes the written colour**; sources are taken as straight.

## After 3.2.1 — a smart cut that re-encodes only the partial GOPs

- **Only H.264 libx264 here can reproduce is cut smart** — same profile/level, 8-bit
  4:2:0, size, SAR, tags, reorder depth (`has_b_frames`); every part probed. HEVC, 10-bit,
  4:2:2/4:4:4, interlaced, VFR, HDR, open-GOP boundaries fall back to full re-encode with
  `smart.reason`/`reason_code`, never refused.
- **Parts travel as MPEG-TS** so SPS/PPS switch in-band at joins; TS delimiter NALs are
  removed again. MP4 timescale is the source's time base; Matroska's 1/1000 is checked.
- **Verified against the source**: frame count/grid, packet MD5s, framemd5 of re-encoded
  parts and first 300 frames of copied parts. Both sides must hold all frames asked for.
  A failed check falls back; the result moves into place only once it passes.
- **Sound is cut from the source, encoded once**, on the picture's frame grid; padded per
  segment; picture >1 frame after sound falls back (`av_offset`).
- **`--fps` is a number, not a rational**: a rational needs a contract type change of its
  own; float `--fps` is unchanged. Tests: `SmartCutTests` (`tests/test_cut_copy.py`).

## After 3.2.3 — what the output lost from its source is said (#401)

- **`source_carry` is a report in `emit()`, not a per-tool fix or check**: first input vs
  written file (subtitle, chapters, cover, tags, timecode, surround); never touches
  `verified` — several drops are deliberate.
- **Content warns; tags are only listed** (`source_items_dropped` for subtitle/chapters/
  cover/surround; `creation_time`/language/timecode listed silently, never twice). Absent
  for plain sources; stereo/mono are not items.
- **Not compared**: multiple inputs, still/GIF, dry runs, items for absent streams.
  Chapters kept-but-not-retimed count as kept.
- **A start timecode is compared by value and moves with the picture's start** (that
  frame's label; multi-range join writes none; MXF copies label the keyframe, #696).
  Counted at the delivered rate; only a padded head counts back before the source.

## After 3.2.3 — two reports from outside (#436, #437)

- **A `force_style` Alignment is the legacy SSA number; a Style line's is numpad.** Two
  tables (`ALIGN`, `FORCE_STYLE_ALIGN`) agree on the bottom row only, which hid the bug.
- **An odd-sized BT.601 source is padded to even for matrix conversion and cropped back**,
  not cropped or scaled — nothing lost or resampled, caller rectangles still address the
  pixels measured. Odd axis is read after the rotation swap.

## After 3.2.3 — what a plugin install copies, and what it leaves out

- **The plugin tree is a branch built from the npm tarball, not the repository root**
  (28 MB tracked vs 2.6 MB skill): tarball + `.claude-plugin/plugin.json` +
  `skills/ffmpeg-skill/SKILL.md` on the `plugin` branch under `ffmpeg-skill/`
  (`git-subdir`; hosts copy that alone, no `.git`). npm source rejected (hosts shell out
  to `npm`); root `url` left Codex 39 MB. Plugin files stay out of the npm package.
  Marketplace add checks out this repo (50/66 MB; 1.1/2.2 MB `--sparse .claude-plugin`).
  Floor: Claude Code ≥2.1.69 (≥2.1.288 on git <2.39); older use `npx ffmpeg-skill`.
- **The tree is the tarball minus `bin/`**, plus manifest, `skills/` copy, icon
  (`bin/install.js` is the npx installer; hosts install, checks flag it). `bin` removed
  from `package.json`; icon is `assets/icon.png`, taken once at first submission.
- **The plugin does not register the MCP server**: hosts have a shell (all 42 tools);
  its 12 definitions (~17,000 tokens) duplicate that route. For shell-less clients only.

## After 3.3.0 — a declared change scope for `check.py --compare` (#439)

- **`--expect-changed` takes scope from the caller, only measures** (decode-order pairs;
  spans closed, widened to frames; untouched rectangle tiles held "unchanged").
- **Rectangles and reported places are in the displayed picture** (rotation applied,
  non-square pixels squared via `square_pixels()`/`display_size()`).
- **"Not compared" is FAIL here, where `similarity` says WARN** — another size/count,
  unreadable frame count/times, or a failed pass. A length-changing edit fails as not
  compared; declaring a removed span is a later phase, never detection.
- **Tiles, not SSIM** (SSIM misses a 200x60 edit): 8-bit RGB difference at 32x18, tile =
  largest channel; edit ≥72, elsewhere ≤16.
- **The floor is 24, from footage, not 16** (edited 72–128, elsewhere ≤16 at crf 28).
  Row prints floor + `quiet_peak`; `--change-floor` for uncovered footage.
- **Files not encoded alike are a WARN and a note, not a higher floor** (codec, pixel
  format, frame rate compared; CRF/preset cannot be seen, and the docs state it).
- **A changed frame is kept as a bit mask of its tiles** (~10 MB for an hour of total
  difference, vs tens of millions of objects); the pass streams 1728 bytes/frame.
- **Limits in `references/scripts.md`**: sub-tile dilution, faint global shifts under the
  floor (`similarity`'s row), picture only.

## Detail Files

Full entries, with rationale, measurements, code and test names. Open the one for the
section you are touching with `muse.read`:

- `design-decisions.detail-05a-geometry-text-time.md` — 3.1.5 square pixels/geometry audit
  and 3.1.7 silence, transcript clock, timeline timecodes, SRT, mux, Windows fonts. Open
  before reporting a geometry, wrapping, freeze, timecode or caption defect.
- `design-decisions.detail-05b-outputs-batch-failures.md` — 3.1.8 child outputs, faststart,
  container refusals, batch, classified failures, kept deliverables, ffprobe limits. Open
  before changing output naming, batch delivery or fallback/retry behaviour.
- `design-decisions.detail-05c-delivery-legal-levels.md` — delivery masters (alpha presets,
  key-fill, plan paths) and broadcast legal levels/legalize. Open before touching
  `export.py` alpha presets or `check.py --levels` / `color.py --legalize`.
- `design-decisions.detail-05d-alpha-path.md` — the alpha path beyond export (#433):
  `--keep-alpha`, lost-alpha verification, colour tags/matrix, premultiplied sources,
  compositing checks. Open before any alpha-line or compositing change.
- `design-decisions.detail-05e-smart-cut-source-carry.md` — smart cut, `source_carry`
  (#401), and the two outside reports (#436, #437). Open before changing smart-cut
  eligibility/verification, dropped-item reporting, or caption alignment.
- `design-decisions.detail-05f-plugin-compare-scope.md` — plugin install contents and
  `check.py --compare --expect-changed` (#439), including the floor measurements. Open
  before changing the plugin branch, MCP registration, or the change-scope check.
