# Design decisions detail 07 — audits after 3.8.8 to 3.8.13

Decisions that look like bugs but are deliberate. This file is the index: one entry per
decision, grouped by subject. Full rationale, measured examples, code locations and the
test that pins each one are in the detail files listed at the end — open the matching
one before reporting or changing a decision. Report one only if its rationale no
longer holds, and say which sentence is wrong. When a decision changes, edit the
detail file that holds it and this line.

## Preflight, dry runs and wrong-format inputs (after 3.8.8, #402–#404, #429)

- A command naming an encoder/filter the build lacks is refused in `run()`
  (`_check_build_components()`), not tool by tool: output-side `-c:v/a/s` only for
  stream kinds kept, filter names from `-vf/-af/-filter:*/-filter_complex/-lavfi`;
  `kind: ffmpeg`, `reason: encoder_missing`/`filter_missing`. Exempt on purpose:
  `*_videotoolbox`/`*_nvenc`, `copy`, lavfi inputs, `-filter_complex_script`, all
  `run_analysis()` measurements, unreadable lists. `stabilize.py` uses
  `require_filter()`; `render.py` still finds missing drawtext late (its `--dry-run`
  finds it); `look.py` has no HDR-without-zscale fallback; `caption.py --mode mux`
  still lists subtitles/libx264 as required because `required` describes the default.
- `audio_tracks_dropped` is unreported under `--dry-run` outside `cut.py` (it compares
  input with written file; `cut.py` reports its own from the plan).
- Under `--dry-run`, `probe(role="output")` is always the stub, even if an earlier
  file sits at the path; `cut.py` `output_duration` is `null`. Known gap: dry-run
  `cut.py` may plan `mode: copy` where the real run re-encodes past `--tolerance`.
- `cropdetect.py` measures at `round=2` and rounds itself (`round_rect()`), so a
  bar-free frame is reported as the frame, unrounded, whatever `--round` says.
- `probe.py --analyze` makes no Log guess on HDR: `looks_like_log: null`,
  `reason: not_measured: …`; the numbers stay.
- A verification step with no expected value (`decode`, export's `key_fill_pair`)
  carries no `provenance` — the field says where an expected value came from.
- `--emoji mono` on a colour-libass build reports `mode: color` + warning
  `emoji_mono_drawn_in_colour`; with drawtext the mode is `none`, emoji stripped
  (`emoji_not_drawn`), no colour warning.
- Wrong-format refusals: `caption.py --text` refuses WebVTT/ASS/JSON starts (naming
  `--srt`/`--ass`; `["hello"]` and `[Music]` are cue text);
  `metadata.py --chapters` drops one leading separator+space from titles;
  `join.py --list` refuses concat directives; `color.py --lut` validates `.cube`
  (`LUT_3D_SIZE`, size³ rows) only; `--image` refuses video/GIF;
  `silence.py --words` warns, not refuses, on timings past the input.
- Seen and left for their own change: the first four (`broll.py --insert` still
  frame, non-font `--font-file` fallback, unknown `--brand` keys, `report.py
  --pack` any Markdown table) were fixed in #510; still open are
  `independent_measurement` in the provenance enum, written by no step, and #429's
  four contract-changing items.

## Captions and text drawing (after 3.8.9, #457, #505)

- A muxed (soft) subtitle track is neither wrapped nor split; `--max-lines`/`--wrap`
  refused with `--mode mux` (recognised by non-default value). `--offset` and
  `--min-duration` still apply — the player chooses the size, not this run.
- Word timings move with `--offset` (same transcript, same shift), for `--srt`
  sidecars and `--transcribe`; absolute-to-media timings are unsupported.
- Karaoke highlight waits for the first word (empty `\k` / no active word during
  lead-in silence); energy/even splits share the cue from its start.
- `--karaoke-style word` + `--animate` is one envelope spread over word events
  (interpolated `\fade`/`\fscx`/`\move`), not fade-on-first/fade-off-last.
- `--animate slide` ends on the line's own anchor (`--position`, `{\anN}`, Style
  margins), rising 30 script lines for every position.
- An SRT burn whose cue text holds `{...}` goes through generated ASS so braces are
  drawn; only-`{\...}`/MicroDVD cues stay on the SRT route.
- Kinsoku joins are phrase mode's: no line opens with `、，；：．` etc. or ends with
  a no-line-end mark; `--wrap measured` keeps the 1.15 fill. Where no allowed break
  fits, a forbidden one is still taken.
- `font_used.file` under `--bold` is the face `fc-match FAMILY:bold` names (not
  measured from libass, not on Windows); `graphics.py --template meme` still reports
  the regular face — left for its own change.
- In a burn, `--language` is an unchecked hint (font/wrap, `ja_JP`→`ja`); only
  `--mode mux` validates it as a track tag.
- The emoji placeholder restores only what it changed (four alphas, letter spacing
  0), not the Style — `{\r}` dropped pop/`\fs`/`<i>`/`<b>`/colour after an emoji.

## Compositing, carried streams and edge inputs (after 3.8.10, #460, #461)

- A printed command naming a removed temp file (concat list, ffmetadata, drawtext
  text, two-pass log, render intermediate) is a record, not rerunnable; README and
  contract say so instead of leaving temp dirs behind.
- Odd `--x/--y` rectangles are exact in luma (`crop=…:exact=1`; `redact.py` pads a
  transparent column/row); the shared 4:2:0 chroma sample on the odd edge is half
  mixed — no exact answer at that resolution. `overlay.py --position` and `fit.py`
  crop offset became exact later (#512).
- `freeze.py` holding the last frame keeps the subtitle track; a hold inside/at the
  start drops it and says so.
- Matroska attachments travel only into Matroska (`0:t?` mapped there; elsewhere
  `source_carry` lists `attachments` dropped). A second picture is reported
  (`video_streams` dropped), not kept. MP4/MOV chapter text tracks are never copied.
  Neither is a refusal.
- `render.py` compares output with a source only for one-source projects (no music,
  replacement, effects, video layer, audiogram); timecode kept/dropped aggregates
  over stages, cache replays its recorded verdict.
- `background.py --gradient` runs corner to corner at every angle (drawn on a
  diagonal-wide square, frame cropped from the middle); `--angle 0/90` pictures
  changed too.
- `memory_heavy` is keyed on decoded frames held (~2 GiB estimate: w×h×chroma
  planes×bytes×frames), not duration; it warns, never refuses.

## Windows, starts and lengths on the frame/sample named (after 3.8.11, #470)

- Picture windows are bounded half a frame outside the frames they select
  (`window_expr()` on the frame grid), not millisecond text — `1.235` and float `t`
  both missed frames. No grid (dry-run pending, suspected VFR): millisecond text.
- An overlay's window lives in the layer's position (`x='if(WINDOW,X,-w)'`), not
  `enable`, which fires on either input's frames; drawtext/drawbox keep `enable`.
  Emoji PNG windows still follow libass cue times, unmeasured.
- `broll.py` cutaway is whole A-roll frames; B cut frame-exact at the A-roll's exact
  rate, last frame held, sound delayed by the window's first frame (replacing
  delay-by-`--at`). A window containing no A-roll frame start is refused.
- `broll.py --audio b` mutes the A-roll per sample (`aeval`), not per audio frame.
- `fit.py --method trim` without sound counts frames (`picture_output_t()`); not
  from centre, not with `--fps`. `--method speed` picture is a sibling not changed
  (FFmpeg-version-dependent regridding; 7.1/8 unmeasured).
- SMPTE times at NTSC rates count at the exact rate (`ntsc_rate()`: 29.97 =
  30000/1001, etc.), everywhere `time_arg()` is used.
- `fit.py --method speed` leaves audio at `atempo`'s length: conforming it hung
  FFmpeg 8.0.1 in CI (#514), so it is not shipped and stays open on #470.
  `audio.py --tempo`'s different graph does end on 8.0.1.
- `sync.py --trim-second` delays to the sample (`adelay=…S`); the old "reaches
  every track" rationale was wrong — one track is written. Picture `tpad` stays
  whole frames.
- Silence ahead of a clip equals the whole frames `tpad` puts ahead of its picture
  (`pad.py --start`, `freeze.py --at 0 --mode insert`; noted when they differ);
  silence after a clip is the amount asked.
- `loop.py` ends its graph on `fps=<clip rate>` when sound outlasts picture by
  >half a frame, so repeats sit on the grid on every FFmpeg version (measured on
  6.1.1; 7.1/8 expected, not seen).

## Where cut, smart cut and silence cut (after 3.8.12, #462)

- A silence with no speech on one side keeps no `--margin` on that side (A40);
  edges are the audio stream's span within `SOUND_EDGE` (50 ms).
- An EDL is written only once the cut it describes exists (A41) — `silence.py`,
  `scenes.py --highlights`, `multicam.py`; path checks still run up front.
- Cut levels are read on the file's clock (A42): PCM decode ends in
  `aresample=async=1:first_pts=0`.
- A kept bound never lies before the file's start (A43); it takes the first grid
  point at/after 0, so `keep`/`--edl`/`--timemap` agree with the render.
- `--list`/`--filler-list` take picture-ness from the `-o` given (A48).
- `--max-cuts` counts removal ranges (default 400), refuses only a render, never
  `--list` (A49); it guards against a threshold that catches speech.
- Time-map docs say what #409 made it (A47): sum of rendered ranges' exact lengths,
  no millisecond drift. Documentation only.
- `--smart` copies the last GOP when a cut runs to the video's end (A44).
- A Matroska smart cut is checked against Matroska's 1/1000 time base, not the MP4
  source's (A45).
- Single-range audio extraction pads a late sound from 0 (A46); a stream copy still
  starts at its first packet, and since #515 the result says so.
- `--remove` drops a leftover holding less than one picture frame to a video output
  and notes it (A51); leaving only such sound is refused with the audio-`-o` way out.

## Audio, sync, multicam, scenes, waveform (after 3.8.12, #459)

- `audio.py --duck-amount` is depth in dB via `sidechaingate` (ratio 9000, knee 1)
  plus a scaled inverted copy, not a compressor; key gets −120 dBFS `dcshift` so
  leading digital silence doesn't duck. `duck.ratio` reports 9000.
- A limiter runs on what is delivered: with `--music`/`--effects`, `--limit` and
  `--voice strong` move to the mix, ahead of fades/conform; key is pre-limiter
  voice. A lossy encoder can still peak over in the file — `loudness.py` holds that.
- A dynamics knee is 0..18.06 dB (the filter's linear 1..8, converted); help
  defaults are ffmpeg's, converted.
- `--bitrate` for an audio output replaces that extension's setting; `.wav`/`.flac`
  refuse it. `loudness.py` unpinned `.m4a`/`.aac` is 256k and reports it.
- A filter graph over 100,000 chars (8,000 Windows) reaches ffmpeg in a temp file
  (`-/filter_complex` on 7.0+, `-filter_complex_script` before); the recorded
  command keeps it inline. Only the 6.1 spelling was run locally.
- `scenes.py --sheet` has no expression growing with scene count: ≤64-term balanced
  `select` branches, round-robin, merged by `interleave` (7.1+ unverified locally).
- `decode_pcm_mono()` returns `array('f')`, 4 bytes/sample, still the whole decode
  in memory (~0.3 GB/hour at 22.05 kHz; peak ~8 bytes/sample). Not streamed —
  callers read samples, and a second decode path would need its own clock.
- `sync.py` confidence penalises the best *other* peak (>5 steps away): exact match
  >0.95, tie ≤0.5. Old benchmark sentences are marked as measured with the old
  runner-up, not re-run (no corpus).
- `multicam.py --switch` overlapping ranges are refused, touching ranges run;
  `--fix-drift` retimes picture too, and `--write-project` carries it as `speed`.
- A `scenes.py --highlights` range lies inside its scene, written to the hundredth
  rounded inward.
- The beat grid's refit is held on a `--beat-range` bound, not discarded, unless
  >⅛ interval away; shared by `cut.py --snap beats`.
- `waveform.py` of an audio input defaults to `<name>_waveform.mp4` and refuses an
  audio `-o`; picture-only tools refuse audio-only inputs; `.wma` default outputs
  are refused since #517 — name `-o`.

## Frame size, colour, delivery, verify (after 3.8.13, #463, #464)

- BT.2020 with no transfer tag re-encodes as `bt2020-10` (SDR), not HLG; untagged
  HDR (Dolby Vision base layer) keeps the HLG default.
- `color.py --to-sdr --force` prepends `setparams` with the chain's assumptions
  (PQ/BT.2020) when a tag is missing; fully tagged chains unchanged; note names
  what it read the source as.
- A caller-given pixel offset is not moved by chroma rounding (crop/redact fixed
  3.8.11; overlay's odd position was #512, since fixed).
- A media output with no extension is refused before ffmpeg (`output_extension_missing`)
  unless `-f` names a format. Superseded in part by #558: unknown extensions are
  now refused too. `look.py` takes an extensionless `-o` as a stem in every mode.
- A proxy is never wider than its source and never under 2 px; an explicit wider
  `--width` is capped with a note, not refused.
- `sphere.py` vertical FOV derives from horizontal (`2 atan(tan(h/2) H/W)`, square
  pixels) unless given; a given pair is drawn as-is, noted if >0.5% off square.
- `stabilize.py --zoom` is the only zoom (vidstab `optzoom=0`); `--zoom 0` keeps
  framing and shows revealed edges.
- A source-rate platform preset conforms rates above `fps_max` by the smallest whole
  divisor (120→60, 119.88→59.94); today the youtube family.
- `export.py --max-mb --normalize` re-encodes sound at the preset bitrate the budget
  subtracted; loudness's true-peak raise is off there.
- `probe.py --field` prints a string bare, other present values as JSON, missing as
  an empty line; with `--json`/`--json-brief` every line is JSON (missing = `null`).
- `verify.py` forwards `--overwrite`/`--fast`; `--keep` alone keeps outputs in a
  folder it names; stems never collide (case-folded); a generated name that is
  another input refuses the whole run before writing. `--hw` is not forwarded.
- `straighten.py --fit crop` writes the displayed frame's own size (fixed 3.8.11).
- `fit.py --method trim` from 0 does not seek, so subtitle/data tracks are kept; a
  cue past the trim is kept whole, so the container may outlast the picture.

## Tests, CI, distribution, site (after 3.8.13, #467)

- `contract --json --tool NAME` narrows `tools` only; other keys stay whole, shape
  unchanged. Unknown name refused with the list; `doctor` refuses the flag.
- Unused-import lint is a test (`ast` walk of shipped modules), not a CI step — no
  third-party linter; `noqa` exempts; unused variables/functions unchecked.
- Bytecode stays out of the npm package via negated `files` entries (`.npmignore`
  alone is ignored by npm 10 when `files` is set); `release_check.sh` enforces it.
- A demo whose second command uses a measured value runs that value and the build
  stops (`BuildError`) if the gallery constant differs — the command under a picture
  is the one that made it.
- The agent eval installs the shipped skill and watches the checkout (status, diff,
  untracked hashes, HEAD, index; refuses an unignored in-checkout `RUN_DIR`; git
  snapshot failure exits 3); it does not sandbox the agent (caller's HOME/env,
  `bypassPermissions`) — use a container or throwaway account when that matters.

## Detail Files

- `design-decisions.detail-07a-3-8-8-to-3-8-9.md` — full text for after 3.8.8
  (grouped issues, preflight, dry runs, wrong-format) and after 3.8.9 (captions,
  karaoke, kinsoku, fonts, emoji). Open with `muse.read` before changing or
  reporting any decision in the first two sections above.
- `design-decisions.detail-07b-3-8-10-to-3-8-11.md` — full text for after 3.8.10
  (compositing, carried streams, gradient, memory) and after 3.8.11 (frame/sample
  windows, broll, fit, NTSC, sync, pad, loop). Open with `muse.read` for the
  compositing and window sections above.
- `design-decisions.detail-07c-3-8-12.md` — full text for after 3.8.12 (cut/silence/
  smart cut #462; audio/sync/multicam/scenes/waveform #459). Open with `muse.read`
  for the cut and audio sections above.
- `design-decisions.detail-07d-3-8-13.md` — full text for after 3.8.13 (frame size,
  colour tags, delivery, verify #463/#464; tests/CI/distribution #467). Open with
  `muse.read` for the last two sections above.
