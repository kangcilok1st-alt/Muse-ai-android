# Changelog 3.x detail 06: 3.8.10 to 3.8.8

Full release notes for ffmpeg-skill 3.8.10 to 3.8.8. `CHANGELOG-3x.md` is the index; open this file when you need what a specific release in this range changed, or why. Claims about defaults, tool counts and current behaviour are as of the release that states them; a later release in the index may supersede them.

## 3.8.10

_Automated release: version and notes generated from pull requests merged since 3.8.9._

### Fixed

- **Captions and text drawing: the thirteen open items of audit #457, and #505.**
  - Gurmukhi, Gujarati, Telugu, Kannada, Malayalam, Sinhala, Khmer and Myanmar text is detected
    (A65). It was read as Latin, so `caption.py`, `graphics.py` and `overlay.py --text` drew it in
    the Latin font and reported the run verified; now a font that covers the script is picked (or
    the job is refused when none is installed), `graphics.py` renders it through libass, and
    `overlay.py --text` refuses it as it refuses Devanagari. A `grid.py` label in one of them is
    drawn with a font that covers it (by drawtext, unshaped, as a Thai label is). `doctor --json`
    lists the eight under `fonts.scripts`.
  - `--wrap phrase` treats the fullwidth `，；：．` as the kinsoku table treats `、` and `。` (A54: a
    line opened with `，`). Its first fill no longer breaks before one of those characters (or after
    an opening bracket), and the orphan and weak-line passes no longer move one down to open a
    line: both happened in cues of three or more lines and in the pieces of a cue split past
    `--max-lines`. A break after `，；：` is preferred, as after `、`. Where no allowed break fits
    (a bracketed run wider than the line, a line of about 3 em, two such characters in a row) a
    forbidden one is still taken. `--wrap measured` is unchanged. `graphics.py`'s wrapped titles
    go through the same wrap and get the same fix.
  - `caption.py`: an emoji PNG in a left- or right-aligned caption is placed from the Style's side
    margins, not `--margin` (A62): on the left it covered the first words.
  - `--karaoke` with usable word timings that match the cue's word count waits for the first word (A59) instead of leading the
    speech by the cue's opening silence, and `--offset` moves the word timings with the cues
    (#505): `--offset 0.05` had cut the first word short and `0.2` dropped the timings for an even
    split.
  - `--animate slide` ends where the line is drawn without it, for every `--position`, a cue's
    `{\anN}` and a platform's side margins (A56); it always ended at the bottom centre.
  - `--karaoke-style word` with `--animate`: the caption fades out at the cue's end, not at the
    end of the first word, and a slide or a pop carries on across the word events instead of
    jumping (A57).
  - The size fit measures against the `--karaoke-style word` budget (A58), so a cue reported as
    fitting is not split.
  - `--mode mux` adds a soft subtitle track without wrapping or splitting it at the burn-in size
    (A55; one cue on a 360x640 video became three); a `--max-lines` other than the default 2, or `--wrap measured`,
    with `--mode mux` is refused (the default is accepted and has no effect there).
  - The emoji placeholder no longer resets the line's own overrides for the text after an emoji
    (A69): the pop animation, a per-cue size and a cue's italics, bold and colour now carry past
    it (`caption.py` and `graphics.py`'s ASS route).
  - `doctor --json` `fonts.emoji.mode` is `mono` when libass draws an emoji glyph and no colour
    emoji family is installed (A64); it said `none`, and a `caption.py --emoji auto` run left the
    emoji out of the text.
  - `font_used.file` under `caption.py --bold` names the face fontconfig matches for the family at
    bold weight (A70), on Linux and macOS, where the face is resolved through fontconfig; it named
    the regular face. With `--ass`, or `--fonts-dir` and no script font, it stays `null`.
  - In a burn, `--language` is the script and wrap hint only (A71): `--language ja_JP` was refused
    as `--srt: 'ja_JP' is not a language code`; the wrap now reads `ja_JP` as `ja`, as the font
    pick already did. With `--mode mux` the refusal names `--language`,
    and a `--text`/`--transcribe` track's tag is checked as an `--srt` one is.
  - An SRT burn draws text in braces (A68): ffmpeg's SRT reader hands `{curly}` to libass as an
    override block, which draws nothing, while the result said `text_unchanged: true`. Such cues
    are drawn through the generated ASS, braces included, and a note says so; `{\...}` blocks on
    their own are left to ffmpeg's reader as before.
- fix: captions and text drawing, the open items of audit #457, and #505 (#511)

## 3.8.9

_Automated release: version and notes generated from pull requests merged since 3.8.8._

### Fixed

- **An encoder or a filter this ffmpeg build lacks is refused before ffmpeg runs, dry runs
  included** (#402). On a build without libx265 an HDR source failed in every re-encoding tool, as
  did `--codec hevc`, `export.py --preset youtube-hdr` and `cut.py` on an SDR HEVC source, after
  the dry run had said completed; the same for `overlay.py --text` without drawtext and
  `color.py --to-sdr` or `look.py` on an HDR source without zscale. `run()` now reads the encoders
  (`-c:v`/`-c:a`/`-c:s` after the last input, each for a stream kind the output keeps: not one
  `-an`/`-vn`/`-sn` drops or no input file carries, so `cut.py --accurate` on a video-only source
  needs no AAC) and the filter names (`-vf`, `-af`, `-filter:v`, `-filter:a`, `-filter_complex`,
  `-lavfi`) of each command it is given and refuses one the build's own list lacks, with
  the `kind: ffmpeg`, `reason` (`encoder_missing`, `filter_missing`), `details.name` and hint the
  failed run carried (under `--dry-run` the list is ffprobe's, as for `--codec av1`). A missing
  zscale is refused, not worked around: `look.py` has no other tone map, so `report.py` still has
  no contact sheet for an HDR source on such a build (it says why). Not read: a VideoToolbox encoder (left to `--hw`), a lavfi input, an
  explicit `-map` selection, a measurement pass (`run_analysis()`: `loudness.py`'s loudnorm
  measurement, for one, fails in ffmpeg as before), and anything when the list could not be read.
  `stabilize.py` checks vidstabdetect and vidstabtransform itself, since its pass 1 is a
  measurement. `cut.py`'s re-encode failure, `stabilize.py`'s pass 1, `loudness.py`'s measurement
  and the shared silence, content, dropout and decode passes keep their own message and now carry
  the `reason`, `details` and `hint` of the cause ffmpeg named; `waveform.py` passes on the
  `reason` and `details` of the `graphics.py` or `caption.py` stage that failed. Arabic or Hebrew
  `overlay.py --text` (and `graphics.py --text-render drawtext`) on a build without fribidi is
  refused as "on this ffmpeg build", not "on any ffmpeg build". `contract --json` declares what
  was missing from it: libx265 for `loop.py` on an HDR source and for `export.py --preset
  youtube-hdr`, an AV1 encoder for `youtube-av1`, drawtext and subtitles for `waveform.py --title`
  / `--srt`, and the `ass` filter for `graphics.py`'s libass route.
- **A result no longer states what was not measured** (#403). `cropdetect.py` reported a crop of
  1920x1072 on a bar-free 1080p source, because the filter rounded to `--round 16` before the
  no-bars comparison: it measures unrounded and rounds a detected crop itself as the filter would
  (`--round 1` as 16, an odd value doubled), and a picture that reaches every edge is reported as
  the frame. `probe.py --analyze` on a PQ or HLG stream said
  "normal display-referred SDR" (or "tagged as SDR: probably a Log profile"): `looks_like_log` is
  `null` there with a `not_measured` reason. Under `--dry-run`, `probe(role="output")` read a file
  an earlier run had left at the output path, so `cut.py` reported that file's length as
  `output_duration` (0.0 with no file): it is `null`, as the contract says. `render.py` said "the
  check failed" when `check.py` could not run; it says the check could not run and why, and the
  plan path's `check` step carries `reason: not_measured`. `sync.py --fix-drift` without
  `--replace-audio` or `--trim-second` no longer says the second file "will be resampled". The
  `decode` verification step and `export.py`'s `key_fill_pair` step carried a `provenance`
  (`measurement`, `output_measurement`) the contract does not list; neither compares with an
  expected value, so neither carries one now. Not changed: `cut.py --dry-run` still plans
  `mode: copy` for a copy that the real run re-encodes when it lands past `--tolerance`.
- **An emoji diagnostic says what the route draws** (#403). `graphics.py --emoji auto` on a build
  whose libass draws colour reported `mode: color` from the drawtext route, which draws an empty
  box: the text goes through libass, and with `--text-render drawtext` the emoji are left out and
  an `emoji_not_drawn` warning says so (as it now does when auto finds nothing that draws them;
  `emoji.count` is counted before they are removed). `--emoji mono` on such a build is drawn in
  colour through libass and now reports `mode: color` with an `emoji_mono_drawn_in_colour` warning, where it
  warned of "no colour path" (`graphics.py --text-render drawtext` leaves them out, as above: `mode:
  none`, `emoji_not_drawn`). `caption.py`'s note no longer cites `--emoji none` when auto chose
  it, `emoji_assets_missing` says whether libass draws a glyph for the clusters without a PNG, and
  `overlay.py`'s warning says drawtext has one font and no fallback.
- **A file in another format is refused by name** (#404). `caption.py --text` (and `render.py
  --cues`) burned a WebVTT file with `mm:ss` times or cue settings, an ASS file or a JSON document
  in line by line; each is refused, naming the format and the flag that reads it (`--srt` for
  WebVTT, `--ass` for ASS/SSA). The JSON refused is an object, or a non-empty array whose first
  element is an object or an array; an array of plain values (`["hello"]`) is still read as cue
  text, and so is a first line in brackets that is not JSON (`[Music]`). A WebVTT file's inline word
  timestamps and `<c>`/`<v>`/`<lang>` spans were burned as text when caption.py builds the ASS
  itself (`--animate`, for one); they are dropped, in a file that starts `WEBVTT`.
  `metadata.py --chapters` kept the `- ` of `0:00 - Intro` in the title, and failed on an SRT or
  WebVTT file without naming it. `join.py --list` took a concat directive (`inpoint 1`, or the
  argument-free `stream`) for a path; it is refused unless the line names a file that is there,
  and the `ffconcat version` header is skipped. `color.py --lut` with a `.cube` that has
  no `LUT_3D_SIZE` line or fewer than size^3 rows failed inside ffmpeg with a hint about an
  unreadable video. `cut.py --snap-source` with a file that is neither a `scenes.py` document nor
  decodable audio said "no reliable beat grid". `overlay.py --image` and `waveform.py --image`
  given a video or a GIF failed as "Option loop not found" (and `waveform.py --dry-run` completed);
  each is refused by name, the GIF with the way to make a PNG of it. `silence.py --words` did
  not read the whisper.cpp `--output-json-full` document its own refusal asks for (it reads its
  words, and `result.language` for `--filler-lang auto`, as `--transcribe` does), and now warns
  (`words_outside_input`) when word timings start at or after the end of the input. Noto Emoji's file
  names (`emoji_u1f600.png`, a keycap's `emoji_u0031_20e3.png`) are found in `--emoji-assets`.
- fix: refuse a component the build lacks before FFmpeg runs; say what was not measured; name a file in the wrong format (#402, #403, #404) (#509)

## 3.8.8

_Automated release: version and notes generated from pull requests merged since 3.8.7._

### Fixed

- **Cache keys see every file an output depends on** (#458 A80, A81, A100, A277). `batch.py`'s
  and `render.py --cache`'s file key read the modification time in whole seconds, so a same-size
  rewrite of a file's middle within one second was served the old output; it is nanoseconds now. A
  rewrite whose mtime is set back to the old value, or a filesystem that keeps whole seconds, still
  keeps the key (no full hash: `--force` re-runs). A project recipe's key now covers every file the
  project names (cues, music, brand and its logo and font, overlays, chapters, the other clips), and
  is computed on every `--watch` pass instead of once. `render.py --cache` serves the chapters
  stage of an inline chapters list when the delivery under it came from the cache; a delivery copied
  without an export stage is a new file and still misses. Every cache key changes once with this
  release, so the first run after it runs everything again.
- **render.py's work directory belongs to one run** (A77, A98, A99). The default directory is new
  for every run (`<output>_work_<pid>_<random>`), so a later run with the same PID no longer deletes
  an earlier run's kept preview. A re-run with the same `--work` replaces the stage files an earlier
  render wrote there and nobody changed since (recorded in `.ffskill-render-stages.json`) instead of
  refusing them; any other existing file there is still refused, with `--cache` too (a cache hit
  no longer replaces it: the stage runs and refuses it, `cache.miss_reasons` says
  `destination_not_owned`). A `--dry-run` writes nothing into
  `--work` and removes a `--work` directory it had to create.
- **An output is named for what is written into it** (A83, A84, A108). `batch.py` names a `.webm`
  source's output `.mp4` (unless the recipe sets `ext`), where every WebM item was refused
  `output_container_codecs`. `render.py` with no export stage refuses an output named for another
  container than the file it would copy (`.webm`, `.mkv` for an MP4 intermediate), `kind: input`,
  before the first stage when it can tell, at the copy otherwise; it used to complete and verify an
  MP4 named `.webm`. `.mov`, `.m4v`, `.m4a` and `.3gp` are accepted for an MP4. `sequence.py --dir .`
  without `-o` writes `<folder>_sequence.mp4` beside the folder instead of a traceback.
- **Caller text no longer adds lines to a file render.py writes** (A260, A261, A263, A264). An
  inline chapter title holding a line feed, carriage return or NUL is refused (`"Intro\n0:01 Evil"`
  was two chapters, verified), and metadata.py refuses a NUL in a `--chapters` file; other control
  characters are kept. An EDL replaces line breaks and control characters in every name with a
  space, and FCPXML the characters XML cannot hold. The social pack's table escapes `|` in a file
  name and `report.py --pack` reads it back (a `|` shifted every column and marked passing
  destinations failed). A JSON file with a lone surrogate escape (`"\ud83d"`) is refused as invalid
  in a project, recipe, brand, plan, `--words` or transcript file, instead of a `UnicodeEncodeError` traceback with nothing on stdout;
  surrogates in command-line arguments are not covered.
- **An EDL refuses what CMX 3600 cannot number** (A265, A266): more than 999 events, or a record
  past 24:00:00:00, is refused naming `.fcpxml`/`.otio`; a source timecode wraps at midnight
  (`23:59:59:00` plus 2 s is `00:00:01:00`, not `24:00:01:00`).
- **render.py and batch.py do what their flags say** (A82, A87, A90, A96, A102, A267).
  `--stop-after export` stops after the delivery (the chapters and check stages ran, and a non-object
  `"check"` was a traceback). An executed plan reports its output as an absolute path, not relative
  to the plan's own directory. `batch.py`'s glob matches names without regard to case on every
  platform (`*.mp4` found nothing of `GOPR0001.MP4` on Linux), letters inside a `[...]` class
  excepted, and a glob that matches nothing is a note. `--export-timeline` probes each file once.
  `--list-templates` and `--init` print a JSON document under `--json`. The audiogram template takes
  `--brand` and draws `--title` as a lower third. `references/scripts.md` now says that a pack is
  written into the directory of `-o`, lists the ten presets that turn `normalize` on, and no longer
  names a `--codec` render.py does not have; `examples/brand.json` lost a `loudness` block no tool
  reads. Measured on FFmpeg 6.1.1 only.
- fix: the remaining findings of the render.py, batch.py and sequence.py audit (#458, 25 items) (#508)

