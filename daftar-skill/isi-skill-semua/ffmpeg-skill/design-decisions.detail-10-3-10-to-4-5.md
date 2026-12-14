# Design decisions detail — Refused streams, HDR RGB matrix, setup, file names, review page, one name per meaning, numbers, AAC, stdin, guards, J/L cuts

Decisions after 3.10.0 to after 4.5.2. Full text of each —
behaviour, why deliberate, code location, measurements, pinning test — is in the detail
files at the end. Report one only if its rationale no longer holds, and
say which sentence is wrong. When a decision changes, edit its detail file and this summary.

## Streams and output names (after 3.10.0, #539) — detail 10a

- A refused data stream costs only itself: `run_keeping_subtitles()` retries in rungs
  (subtitles and data, subtitles alone, neither), a rung only when the source holds what
  it drops, recording `non_av_streams_dropped` with the `dropped` types.
  `dropped_non_av_streams` is read back after the data-only rung (false when the MOV/MP4
  muxer rewrote the timecode, true into Matroska); a data-only source still reports true,
  and `color.py --retag` keeps its own two-step drop (routing it through the helper broke
  a pinned `true`; that field there is an open decision). `-filter_complex` tools write no
  timecode tag, so their MP4 has no timecode track and `source_carry` lists it dropped.
- `metadata.py` copies every stream, so it refuses before ffmpeg (`kind: input`, dry runs
  included, hint to keep the container or use `export.py --preset copy`) a stream the
  output container does not take as a copy: SubRip to `.mp4`, mov_text to `.mkv`, timecode
  to Matroska/WebM, attachment outside Matroska. Only MPEG-4 (`.m4a` included), Matroska
  and WebM are judged; others are left to their muxer. A refused MP4 timecode copy
  (6.1.1) is retried without the track (`-write_tmcd 1` for `.m4v`) and rewritten from the
  picture's tag; `color.py --retag` still fails and re-encodes, with a note.
- A picture is not written into an audio-only extension: one check in `run()` refuses it
  for every ffmpeg command (`output_extension_audio_only`, dry runs included) when the
  extension is in `AUDIO_MEDIA_EXT`, a video encoder other than `copy` is named, there is
  no `-vn`, and an input can give a picture. `metadata.py` has the same refusal by its own
  rule (a cover picture beside sound is still copied); `waveform.py`'s older refusal gives
  the same reason. Stream copies are not judged from the command, so
  `sync.py --replace-audio -o x.m4a` still copies the picture in (`x.wav` is refused in a
  run, planned in a dry run); `join.py --copy` was not run.
- `.mka` is sound-only in the audio extension table; a re-encoded `.mka` cut uses FLAC,
  copy mode retries after a recoverable muxing error, a missing stream or a missed length
  tolerance, and a terminal failure stops the run. Use `.mkv` to keep the picture.
- A sound-only output of `audio.py`/`loudness.py` holds a late sound's lead as silence
  (lead ≤0.5 ms, no picture, or a copied picture: unchanged). `audio.py` pads first in the
  main chain (selected track under `--audio-stream N`, replacement's lead under
  `--replace`); `loudness.py` after its trim. The pad is cut into 4096-sample frames
  (`asetnsamples=n=4096:p=0` in `PAD_SOUND_FROM_ZERO`) for FFmpeg 9.0.2's FLAC encoder;
  the unsplit pad in `cut.py --accurate` and `cut.join_from_source()` was left and will
  likely fail the same on FFmpeg 9. Unchanged: `loudness.py -o x.mp3` `verified: false`,
  `-o x.opus` at 44.1 kHz fails in libopus; audio `join.py`/`render.py` delivery not run.
- `graphics.py` fades and the lower third's slide fit a window shorter than they are: each
  fade is `min(0.3, window / 2)` on both routes, the slides share a short window 4:3 with
  their meeting instant rounded to a centisecond, a zero-length rest line is not written,
  and the sticker pop is `min(0.25, fade)` on both routes. Windows of 0.6 s (0.7 s lower
  third) or more write the old expressions. The fade alpha is clamped to 0..1; that
  removes the negative case by construction but may not clear the FFmpeg 9.0.2 CI frame at
  `--start`, whose cause is not established — excluding that frame from `enable` needs an
  FFmpeg 9 run and a decision, and the test is not loosened.
- Left for a decision: `caption.py`'s burn and `waveform.py` drop the source's subtitle
  track. Keeping it would follow the timeline rule, but a burn may be of the very cues the
  track holds, and then they show twice.

## HDR or BT.2020 RGB sources (after 3.10.1, #544) — detail 10b

- The line names the matrix it tags. `color.hdr_line_matrix()` is a YUV source's own tag
  or bt2020nc, and for an RGB source its tag when swscale can make that matrix (bt2020nc,
  bt709, the BT.601 names, fcc, smpte240m), else bt2020nc — before this, a `gbr` tag made
  every re-encode fail and no tag wrote BT.601 YUV tagged bt2020nc, up to 15 of 255 off.
  `color.hdr_rgb_matrix_filter()` (`scale=out_color_matrix=bt2020:out_range=tv,
  format=yuv444p10le`) rides the encoder line: `video_args()` ends with it, `run()` folds
  it in front of the tool's graph, `matrix_chain()` gives it to each RGB clip on an HDR
  line, `export.py` adds it to `youtube-hdr`/`youtube-av1`, `stabilize.py` and `fit.py`
  take it from `decision.line_matrix_filter()`, and `--codec prores` gets it too.
  Primaries and transfer are untouched. On FFmpeg 6.1.1 the patches come back exact, the
  sweep within 3 of 255 of a YUV PQ copy (caption 9, text edges); FFmpeg 7–9 is reasoned.
- Seen and not changed then: an SDR RGB clip on an HDR line (its primaries and transfer
  are not the line's either, so a matrix alone would not make it right), an RGB layer on
  an HDR line, `audio.py`/`loudness.py`/`metadata.py` stream-copying FFV1 into `.mp4`,
  and `color.py --to-sdr` reading RGB and YUV PQ alike. Two items recorded there as
  unchanged — an 8-bit BT.709 line given an HDR RGB source, and the alpha/ProRes lines
  writing no tags — were done later in #559 ("After 4.6.1", detail 11); the sentence that
  `bt709_matrix_filter()` returned nothing for an HDR or BT.2020 source no longer holds.

## Setup and file names (after 3.14.1; after 3.13.2, #558) — detail 10c

- `npx ffmpeg-skill setup` installs FFmpeg only through brew, winget or apt-get, and only
  when `ffmpeg` does not run; elsewhere it installs the skill, says FFmpeg is still
  missing and exits with doctor's non-zero status rather than guessing a package name.
  `--no-ffmpeg` never runs a package manager. It edits no shell profile (brew's keg-only
  `ffmpeg-full` bin goes on PATH for its own process, the `export` line is printed; after
  winget it says to open a new terminal and exits non-zero), registers no MCP server, and
  installs neither Node nor Python. No target flags: targets are the agents whose home
  directories exist (`~/.claude`, `~/.cursor`, `~/.codex`, `~/.agents`), Claude Code when
  none does, and `setup --all` is refused before copying. The install commands are tested
  against a stand-in package manager, none run on a machine without FFmpeg.
- A still with a `%` in its name is opened with `-f image2 -pattern_type none`: FFmpeg
  picks image2 by itself only for a name it reads as a pattern, and `png_pipe` and kin have
  no such option, so `a%20b.png` failed in every tool. Forced image2 takes the codec from
  the extension, so a JPEG named `x%20y.png` still does not open.
- A relative path with a colon in its first segment is written `./...` inside a filter, so
  libavformat does not read the first segment as a protocol; absolute paths are unchanged
  and Windows drive forms (`C:/x`, `C:\x`, `C:x`) keep theirs.
- An output extension the build maps to no muxer is refused before ffmpeg
  (`output_extension_unknown`, dry runs included) — the build is asked (`ffmpeg -muxers`
  plus each `ffmpeg -h muxer=NAME`) only for extensions outside the common set, once per
  process; when it cannot be asked, nothing is refused, and a `-f` after the last input
  exempts the output. No static table, which would refuse an extension a later FFmpeg adds.
- An input that cannot be media says which it is: `probe()` refuses a directory
  (`input_is_directory`), an empty file (`input_empty`) and an unreadable file
  (`input_not_media`, still opening "ffprobe failed on PATH" with ffprobe's words minus
  the address prefix). An output this run wrote is not judged, and `kind: ffmpeg` stderr
  keeps its prefixes.
- A file the user may not reach is "permission denied" (`input_permission_denied`), not
  "not found", in real and dry runs alike; the same word is used in `join.py`'s,
  `audio.py`'s and `render.py`'s problem lists, in `verify.py`, and for SRT, ASS, LUT,
  chapters, brand, `--image` and layer files. Side files checked with `os.path.isfile()`
  in unlisted tools are unchanged.
- `_contract.py` ends quietly (exit 0, nothing on stderr) when its reader has gone; the
  tools' own `sys.stdout.write()` is unchanged.
- An input name starting with a dash is read as a file: `runner.guard_input_names()` writes
  `./name` for each `-i` value and for an ffprobe command's last argument when such a file
  exists, while documents and messages keep the name as given. An explicit output starting
  with a dash is still refused (`output_looks_like_option`) with the `./NAME` hint.
  Unchanged: `verify.py` drops the `./` of a colon name, and a dash `--font-file` is drawn
  but its family is not read by `fc-scan`.
- All of #558 was reproduced on FFmpeg 6.1.1 (Linux, Python 3.11); what it says about
  FFmpeg 7.1, 8, 9, macOS and Windows is reasoned and marked so in the detail file.

## Review page, option names, numbers, `try:` (4.0.0–after 4.2.2) — detail 10d

- The review page (4.0.0, #633) is not one of the tools: `scripts/_review.py` and
  `npx ffmpeg-skill review` are the only ways in; `contract --json` does not list it and
  the MCP server does not expose it, so a caller that owns the review never sees it.
  Nothing is searched for such a caller. The page runs nothing — re-editing means editing
  the render project, saving the JSON, and showing the `render.py` command and a sentence
  for the agent. It is one screen from one embedded JSON document (`_review.py` measures,
  `_review.html` derives, recomputing nothing; green only where the run's `ok` is true or
  `check.py` said PASS). Only a clip's in, out and speed change the saved project; a flag,
  caption text, marker or range becomes an instruction line. A changed caption setting is
  shown labelled a likeness under the picture, an unplayable file falls back to the six
  stills (no proxy), a failed still says "no still", an unmade measurement "not measured",
  and the plan's dry run passes `--overwrite`. Its script is checked in Chromium before a
  push; CI has no browser.
- One name per meaning (after 4.1.0, 2026-11-20): `--angle`, `--strength`, `--font-size`,
  `--lang`, `--duration`, `--min-silence`, `--color`/`--WHAT-color`, `--width`/`--height`
  (pixels; `--scale` a factor), `--audio-stream` (one input's stream) vs `--audio` (which
  input), `--position` the nine overlay names or `X,Y` everywhere. A shared name has one
  type and one choice list. Nothing is renamed — the decided name is added, older names
  kept (`OLDER_NAMES`, `SAME_NAME_TWO_MEANINGS`, both only shrink), a stable tool never
  loses a name, MCP names unchanged. A word most models reach for is a spelling too when
  it means exactly an existing option; needing a new shape/behaviour makes it a feature.
- The answer teaches: a usage error names near-spelling and word-sharing
  options, options whose help mentions the word (reported as "mentions", never "did you
  mean"), and tools that take a flag of that name. Each first-try mistake is one line in
  `docs/stumbles.jsonl`; `taught` lines are replayed reading only what follows `error:`,
  `open` lines wait for the freeze. A shortened name of a shared option (`runner.SHARED`)
  is refused — a guess landing there changes how the run behaves — while a tool's own
  options keep argparse shortening. The ledger is fed by blind guesses from each tool's
  name and one line about it.
- A number outside what its option takes is refused in one place (after 4.1.2, #645): the
  help is the range (`a..b` in the help is what `apply_common` enforces, so text and check
  cannot disagree; other pairs are written "-40 to -45"). A negative needs a help that
  names one (`-N`, dB, degrees, stops), else a negative length, size or count is refused.
  Nothing is past a million except `audio --length-samples`. A value equal to the default
  is not checked, so a test reads every stated range against its default. Zero is decided
  by the help too (#749): taken unless the help states `> 0` or a range from 1.
- One file per `-o` (after 4.2.1, #562): a name ffmpeg would expand — `.m3u8`, `.m3u`,
  `.mpd`, a `%03d` image pattern — is refused (`output_extension_unsupported`), not
  guarded, because no tool here writes a playlist or a frame sequence; `sequence.py` reads
  a pattern, nothing writes one. `-update` commands and a percent in a non-image name are
  not refused; `-f segment`, `-f tee` and `-strftime` are not covered, as no tool passes
  them and a caller cannot add raw options.
- `try:` is printed only when it is known (after 4.2.2): the corrected command appears
  when every mistake has exactly one answer (one near-spelt option, one near choice or a
  common synonym such as strong for high, a number with its unit), joined with `=` for a
  number after an option (`--threshold=-30`); two candidates or none, no command. A flag
  another tool takes, or an option that only shares a word or mentions it in help, is named
  in the hint and is not an answer. Three options were added during the freeze by name —
  `proxy --height`, `redact --rect`, `metadata --chapter` — and no range was added to
  `reverse.py`: `cut.py` then `reverse.py` does it, and the usage error names `cut.py`.

## AAC, bars, looking, stdin, frame size (after 4.3.0–4.3.4) — detail 10e

- Every AAC track is written with `-aac_coder fast` on FFmpeg 9.1+ (#659): 9.1's default
  coder never returns on some mono tracks behind silence, and `twoloop` (named in 4.3.0,
  replaced 2026-11-28) hangs on retimed mono too; `fast` ends in 0.1 s on every case
  tried, at a little below `twoloop` quality. One step (`runner.pin_aac_coder` in
  `run()`), shown in the dry-run plan; older builds are unchanged and a command naming a
  coder keeps it. Not a bitrate or channel rule. To be removed: when a 9.x release returns
  from the probe cases with its default coder, the pin gets an upper version.
- A picture that is mostly bars is said, not changed (#665): `picture_small_in_frame` is a
  warning below half the frame filled (9:16 in 16:9 fills 32%), `verified` stays true and
  the default stays `pad`, because a preset is a delivery specification; the sentence
  names the fill and the two other outcomes. A blurred background says nothing. One place:
  `decision.pad_filters`, so `render.py`'s fit stage says it too.
- A frame to look at is the source's pixels: `look.py --at` treats `--width` as an upper
  bound, never enlarging a single frame; sheets and `--compare` images are unchanged.
- No child is given the caller's stdin (#664): every process the skill starts has
  `stdin=DEVNULL` — sibling scripts and every ffmpeg/ffprobe child — because under the MCP
  server that stdin is the client's JSON-RPC pipe and a Windows child inheriting it did
  not finish exiting while the client held it open. The stdio tests read an answer before
  closing stdin, the sequence the defect showed in.
- A small frame is said, and an enlargement is Lanczos (owner's request): `fit.py --aspect`
  alone keeps the source's size (1280x720 made 9:16 is 406x720), but a note names the
  frame and the `--width` for the usual delivery frame, with the factor; the default is
  unchanged, as changing it would resize every such 4.x result. A frame larger than the
  picture is enlarged with `-sws_flags lanczos` in `fit.py`/`export.py`, only where larger
  on either side; a learned upscaler is out of scope. Same request: `audio.py --mute`
  removes sound in one call (picture/subtitles copied; sound-only in/out refused),
  `fit.py --fade-in/--fade-out` fades picture and sound together as the last filter,
  `export.py --duration S` keeps the first S seconds, and SKILL.md's vertical row asks
  `--width 1080`.

## Reporting, guards, J/L cuts (after 4.4.1–4.5.2) — detail 10f

- An unmeasured substitution is null (#663): `font_used.substituted` is `null` wherever
  `file` is `null`; `false` beside an unknown file was a defect from the start, not a
  shape to deprecate, and `true`/`false` keep their meaning for an established file.
- The first line of a result is for a reader: `wrote` restates measured fields in one
  sentence, first in the document, adding no measurement and changing no other field; a
  duration miss is shown above 40 ms, in capitals. `verified` is unchanged — a stream copy
  that ends on a packet is a valid file (#620 is decided in "After 4.8.0", detail 11).
- A class that keeps coming back gets a guard: three fixes of one class make a guard due.
  `docs/defect-guards.json` lists every class with three or more ledger entries and the
  `tests/test_guards.py` test that runs every tool for it; `revert_proof.py` refuses a fix
  of a due class whose guard is pending. A guard also fails when a tool it runs did not
  complete, and each was checked by putting the old defect back. The time guard detects
  and the tool declares: `emit.source_carry` says `chapters_not_retimed` when the length
  changed and nothing was declared, and a tool maps chapters or declares why FFmpeg's own
  handling is right — a warning, not a failure, with a 0.1 s threshold.
- J-cut and L-cut in `join.py` (after 4.5.2): `--audio-lead S` / `--audio-lag S` keep sync
  and shorten the join by S per boundary — they do not slide one stream against the other,
  which would move where every later clip lands against its own sound. Only with
  `--transition none`, never `--copy`, never both flags, never S as long as a clip (S
  under one frame included), each refusal with its own `error.reason`, dry runs included.
  S is whole frames of the output rate and the sound is cut at the same frame time, so
  `audio_lead_seconds` is frames over rate, not the number typed; picture and sound are
  concatenated by two concat filters, and `inputs_duration` / `transition_shortening` are
  not reported.

## Detail Files

- `design-decisions.detail-10a-3-10-refused-streams.md` — after 3.10.0 (#539), #554 fixes.
  Open with `muse.read` before changing stream dropping or graphics timing.
- `design-decisions.detail-10b-3-10-hdr-rgb-matrix.md` — after 3.10.1 (#544) HDR/BT.2020
  RGB matrix and measurements. Open with `muse.read` before changing colour conversion.
- `design-decisions.detail-10c-setup-and-file-names.md` — after 3.14.1 `setup`; after
  3.13.2 (#558) file names and unusable inputs. Open with `muse.read` before changing the
  installer, input probing, path escaping or output-extension refusal.
- `design-decisions.detail-10d-review-names-numbers-try.md` — 4.0.0 review page (#633);
  after 4.1.0 names/stumbles, 4.1.2 numbers (#645/#749), 4.2.1 one file per `-o` (#562),
  4.2.2 `try:`. Open with `muse.read` before adding/renaming an option or changing usage
  errors or the review page.
- `design-decisions.detail-10e-aac-bars-look-stdin-fit.md` — after 4.3.0 AAC pin (#659),
  4.3.3 bars (#665), 4.3.4 `look.py`, stdin (#664), small frame/Lanczos/`--mute`/fade/
  `--duration`. Open with `muse.read` before changing AAC, child processes, `fit.py`
  sizing or `export.py` duration.
- `design-decisions.detail-10f-font-wrote-guards-jl-cuts.md` — after 4.4.1 font null
  (#663) and `wrote`, 4.5.1 class guards, 4.5.2 J/L cuts. Open with `muse.read` before
  changing result reporting, defect guards or join audio cuts.
