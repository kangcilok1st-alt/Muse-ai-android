# Design decisions detail — 1.17 shots/audio-peaks/speech/speech-aware, sync N-source, multicam; 2.1 editor handoff

Full entries for the decisions summarised in `design-decisions.detail-02-1-16-to-2-7.md`. Each entry gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. When a decision changes, edit it here and update the summary line in `design-decisions.detail-02-1-16-to-2-7.md`.

## 1.17.0 — throughput (continued: analysis, sync, multicam)

**`--shots`' flow measurement is scoped to stay dependency-free and fast: 48x27 grayscale frames
at 4 fps, a 4x4 grid of block matches, +/-3 px search.** A real optical-flow library was never on
the table — the zero-dependency rule stdlib+ffmpeg covers every other script, and a Lucas-Kanade
or dense-flow implementation in pure Python would be both slower and no more honest for what
`--shots` actually needs, which is three labels, not a per-pixel field. 48x27 keeps a whole shot's
decode at a few KB (a feature-length input never risks memory the way `--beats`' 22050 Hz PCM
does), and 4 fps is enough to see whether the frame is panning, static or churning without
sampling every frame ffmpeg decodes. The zero-shift tie-break in `_block_match` (see the code
comment) exists because a textureless block — sky, an out-of-focus background, `--shots`' own
`test_scenes_shots_static_clip_is_labelled_static` fixture — ties every candidate offset on SAD,
and without an explicit bias towards "no motion" the scan reported the search window's first
corner as the measured displacement: a still frame read as steady motion in one direction, every
time. `agreement` (how consistently the 16 blocks agree on direction) is what tells a pan from
motion-inside-a-static-frame: a camera move shifts the whole picture one way, a subject moving in
front of a still background does not, and the two look identical in `magnitude` alone.

**`--audio-peaks` writes a new `audio_peaks_db` key rather than changing `audio_peaks`.** The
unconditional `audio_peaks` list scenes.py has always reported (`[{time, rms}]`) is a different
measurement in a different unit, used to score `--highlights`; the stability guarantee's "no key
given a different type" means an explicit request for dBFS-unit peaks needed its own name, not a
unit change to a key a caller has been reading since 1.0.

**`--speech` reports a ratio, not a label.** A zero-crossing-rate proxy (this window's ZCR over
the file's own median) says nothing about whether a stretch *is* speech or music — it says speech
transients cross zero faster than sustained tones, which is true often enough to be a usable
number and not true often enough to be a classifier. Naming the key `speech_music_ratio` rather
than `is_speech` keeps the tool on its side of the "analysis tools report numbers, they never
decide what's interesting" line: the calling agent reads the number and decides what a high or
low ratio means for its own request, the same way it already reads `--rank-by audio`'s RMS
figures without this skill calling any of them "the best scene".

**`--speech-aware` composes with `--filler` by feeding the same `keep_ranges()`/`merge_spans()`
pipeline `--filler` already uses, not a second removal pass.** The composition risk was two
independent cut lists disagreeing — a breath kept by `--speech-aware` getting cut anyway because
`--filler` found a word inside it, or the reverse. `speech_aware_silences()` returns two lists
(sentence-boundary silences to remove, breaths to keep) instead of a single filtered list, so a
breath is simply never added to the removal side: it is not "removed then added back", which
would leave a seam. The one designed interaction is a filler word *inside* a kept breath: the
breath itself is not cut, but `merge_spans()` still unions the filler span into the removal list
the same way it has always merged a filler word sitting inside a plain silencedetect gap (the
1.17.0 regression fix), so a real disfluency is still removed even from air `--speech-aware`
would otherwise keep whole. `BREATH_FLOOR` (0.12 s) exists because plain `detect()` only sees
gaps at or above `--min-silence`; without a second, shorter silencedetect pass the breaths inside
a sentence are invisible to begin with, not merely unclassified.

**sync.py's N-source shape adds a new optional `more_sources` positional rather than renaming
`second` to a list.** The stability guarantee treats an argparse dest as a CLI surface: renaming
`second` to `sources` (even as a 1+ `nargs`) would have been a rename of a positional the contract
promises never to rename, and the MCP `inputSchema` derives its property names directly from
argparse dests (see `_contract.input_schema`), so the rename would have propagated into a removed
MCP property too. `second` therefore keeps meaning exactly what it always has — the one other
recording a 2-source call aligns — and `more_sources` (`nargs="*"`, default `[]`) is purely
additive: omitted, the CLI and its JSON are unchanged from 1.17. `args.sources = [second] +
more_sources` is built once, right after parsing, so the rest of `main()` (and `measure_one()`,
factored out of the single-pair drift code that used to live inline) never has to know which
positional a given source came from.

**Why `sources` carries the single-source measurement too, additively, instead of only appearing
at N>1.** A caller that standardises on reading `sources` for a multi-camera job should not also
need a special case for the 2-source call — `sources[0]` is always the same measurement as the
top-level `offset_seconds`/`confidence` when there is exactly one. The reverse (a flat `second`
key materialising when there are three sources) is not offered, because there is no single "the"
second source to put there once there are two or three, and inventing one would be worse than
leaving the key out.

**`multicam.py --switch energy`'s window and merge rule.** Loudness is measured every 0.25 s (four
times finer than the default `--min-shot`, so a real cut point is not missed by more than 0.25 s)
and picking the winner is a plain argmax over cameras with a video stream — the same "biggest
number wins" rule `scenes.py --rank-by audio` already uses, not a smarter voice-activity model,
because a second measurement method would be a second thing to keep honest and this one is easy to
audit from the `cuts` list alone. Folding a run shorter than `--min-shot` into its neighbour
(rather than, say, discarding it or holding the previous camera) was chosen because it never
invents a cut that was not there and never drops the fact that a switch was measured at that
instant — it only refuses to *act* on a switch too brief to be a readable shot. The direction of
the fold (into the next run, or the previous one if it is the last) is arbitrary in the sense that
either choice is defensible; it is documented here rather than left to be rediscovered from the
code, and pinned by `test_multicam_switch_energy_respects_min_shot`.

**The multicam timeline needed no new render.py project stage.** A `--switch` cut list is already
exactly what `clips[]` expresses: one clip per cut, `src` the camera's own file, `in`/`out` on
that camera's own timeline (the reference cut, shifted by the camera's measured offset). Inventing
a `"multicam"` stage type would have meant a second way to say "play this camera from A to B" that
`render.py` would have to keep in sync with `clips[]` forever; reusing `clips[]` means a switch
list can be re-rendered with a different `--min-shot` by re-running `multicam.py --switch energy`
and rewriting the same project's `clips` array, with every other stage (captions, audio, export,
check) working on the multicam edit exactly as it would on any other project. `--edl` writes the
plain `cut.py --segments` file (`START-END` per line) rather than a `render.py` project directly,
because the camera index a project's clips need is already sitting in the JSON `cuts` field
(`[[start, end, camera], ...]`) — turning that into `clips[]` is a few lines in the calling agent,
not a new file format this tool would have to maintain.

## 2.1.0 — handing the cut to an editor

- **`--export-timeline` is an option on `render.py`, not a 43rd tool.** The input is a
  project file and the translation is render.py's own reading of it (paths resolved the same
  way, the same validation); a separate tool would re-implement both. Code:
  `render.export_timeline()`, `_common/timeline.py`.
- **The timeline matches the project's numbers, not a render's.** A dissolve is centred on
  each cut and trimmed `trim_head`/`trim_tail` frames either side, so the total is the sum of the
  clip lengths minus one transition per join -- what `join.py`'s xfade renders by design. Since
  the Unreleased fix after 2.2.2, `join.py` offsets each crossfade by the part's video-stream
  length (its audio's only when the sound runs more than a frame past the picture), no longer
  the *container* duration with its audio priming, so a render matches this total to the frame.
  Tests: `test_build_centres_each_dissolve_and_keeps_the_rendered_length`,
  `test_join_dissolve_of_short_parts_keeps_the_frame_count`,
  `test_join_transition_keeps_each_clips_sound_with_its_picture`.
- **What a timeline cannot carry is reported, never dropped.** Captions, graphics, overlays,
  the silence cut, fit, audio processing, loudness and the export preset go to
  `timeline.not_exported` and stderr. A caption track or a title in FCPXML would be a second
  implementation of `caption.py`/`graphics.py` whose output no one here can see.
  Test: `test_build_refuses_what_a_timeline_cannot_hold`.
- **The sequence is the project's frame, sized by fit.py's own rule, and the render delivers
  that size.** The project's `frame` goes through `frame_from_preset()` (an aspect-only frame
  takes the export preset's size when the preset has that aspect) and then `frame_size()`, the
  function fit.py sizes its output with: one side and an aspect give the other, so
  `{aspect 16:9, width 1920}` is 1920x1080 over any source (2.1.0-2.2.1 took the height from
  the source: 1920x2160 over 4K). The aspect is read with `aspect_ratio()`, which fit.py now
  reads `--aspect` with too: two sides split at `:`, each read with `int()` as fit.py read them
  in 2.2.1 (`+16:9` and `1_6:9` parse, `0:9` is a zero ratio that sizes as no aspect). So the
  export refuses `16/9` where the render hands it to fit.py, which refuses it too, and fit.py
  refuses nothing it took in 2.2.1. The sequence takes the project's `fit` object first and the
  frame only where it has none, as the render's fit stage does: for one clip since #506 (in the
  "After 3.8.14" section below), for any number of clips since #526 ("After 3.9.3", the last
  section), so a frame aspect fit.py would refuse is no longer read where `fit.aspect` replaces
  it. `frame_from_preset()` keeps 2.2.1's looser match (`16/9`, `1.78:1`) for the
  preset size: it drops nothing a 2.2.1 render was sized by.
  A render of several clips gave fit.py the frame's side only when the frame gave an aspect and
  one side and the `fit` object no width, height or other aspect (before that, `{aspect 9:16,
  width 1080}` over 16:9 clips rendered 342x608); every other `fit` object was fitted inside the
  joined picture. Since #526 it gets the frame's sides by the one-clip rule, and a frame of one
  side gives join.py the other side fit.py would compute, so a project renders the size its
  sequence states whatever its number of clips. One render gap remains, in the picture and not
  its size: join.py pads every clip into the joined frame before fit.py crops, the frame's own W x H when it gives
  both sides (as every template frame does after `frame_from_preset()`), else the first clip's
  aspect. So a multi-clip `frame.fit: crop` render keeps bars on every clip of another aspect
  than that frame, even when all the clips share one aspect, while the timeline states
  `fill`, the project's choice (the timeline follows the project, not the render's drift).
  Passing `frame.fit` to join.py would change rendered output and is not part of #526.
  Tests: `test_sequence_frame_is_the_frame_the_render_delivers`,
  `test_a_multi_clip_render_delivers_the_sequence_size`,
  `test_a_sequence_of_several_clips_takes_the_fit_objects_frame`,
  `test_the_export_and_fit_py_read_one_aspect_grammar`,
  `test_render_frame_aspect_takes_the_export_presets_size`.
- **A clip of another aspect is a reframe FCPXML states and EDL and OTIO cannot.** FCPXML's
  `adjust-conform` is written on each such clip, `fill` for `frame.fit: crop` and `fit` for pad
  (the DTD reads a missing one as fit, so leaving it out exported every crop as a fit). blur
  has no conform: the clip is fitted, and the blurred background is named in `not_exported`.
  EDL and OTIO have no field for a conform, so there the reframe is named in `not_exported`
  with the project's `frame.fit`, and the editor's default decides. Each FCPXML video asset
  carries its own source's format (size and frame rate) and the sequence the frame's: with one
  format for both, a 320x180 asset under a 9:16 frame claimed to be 1080x1920.
  Test: `test_fcpxml_describes_each_source_and_states_the_conform`.
- **Times are read the way render.py's own stages read them.** `clips[].in`/`out` take
  `parse_time()`'s grammar at the source's fps, as cut.py reads them. `frame.fps` does not stand
  in: cut.py has no other fps to use, so a clip with no picture needs `@fps` on an
  `hh:mm:ss:ff` time in both paths. A chapter's `at` takes no fps, as metadata.py reads it, so
  `hh:mm:ss:ff` there needs its `@fps` in both paths too. Neither path accepts a time the
  other refuses. A time that does not parse is `kind: input` (2.1.0-2.2.1 called `float()`,
  and `--init`'s own `"in": "0:00"` was a traceback).
  Tests: `test_times_are_read_with_the_render_grammar`,
  `test_a_bad_time_is_an_input_failure_not_a_traceback`.
- **A value that is not an object is refused only where the run reads it.**
  `validate_project()` refuses it as `kind: input`, naming the key, before the first stage.
  In both paths that covers a string `frame`, a clip written as a bare path, a clip with no
  `src`, a string `audio` and a string `transition` between two or more clips. In the render
  it also covers every stage section (`"export": "reels"`, `"captions": "subs.srt"`) and the
  `snap` of a clip it cuts, up to the `--stop-after` stage: a section read only after it
  (`"captions": "subs.srt"` under `--stop-after fit`, a string `transition` under
  `--stop-after clips`) is not refused, as 2.2.1 completed those previews. A full run of each
  of these died in 2.2.1 with a traceback and nothing on stdout under `--json`. A value
  the run never reads is left as 2.2.1 left it. That is a single
  clip's `transition` (a batch.py project recipe that carries join.py's `--transition none`),
  an uncut clip's `snap`, and, in `--export-timeline`, every section it only lists in
  `not_exported`. Those projects rendered or exported in 2.2.1, and a patch release does not
  refuse them. So for these shapes the export can accept a project the render refuses, as in
  2.2.1. Refusing them in both paths is deferred to a minor release. Code:
  `render.validate_project()`, `render.require_object()`.
  Test: `test_a_bad_time_is_an_input_failure_not_a_traceback`.
- **OTIO's `source_range` is timeline length, with the speed in a `LinearTimeWarp`.** Core
  OTIO does not rescale a clip's duration by its effects; the first version stored the
  speed-scaled source length and the reference `opentimelineio` library (0.18) measured the
  track at 253 frames for a 225-frame cut. Test:
  `test_otio_track_lengths_add_up_without_counting_transitions`.
- **Verified here: structure and arithmetic; not verified here: an editor opening the file.**
  All three formats were read back by the reference OTIO library and its FCPXML / CMX 3600
  adapters at the right length, but none of Final Cut, Resolve or Premiere is available in this
  environment, and OTIO's own FCPXML adapter ignores dissolves, markers and retiming, so those
  parts of the FCPXML are checked against Apple's FCPXML 1.10 DTD with `xmllint --dtdvalid`, by
  hand: the DTD ships inside Final Cut, not in this repository, so no test reads it. 2.1.0 made
  the same claim and its files did not validate: the music bed came after the chapter markers
  inside the first clip, where the DTD's `asset-clip` holds `timeMap`, then the `adjust-*`
  elements (`adjust-conform`), then anchored items (the connected music clip), then markers.
  That order is pinned by `test_fcpxml_spine_matches_the_cut` and
  `test_fcpxml_keeps_the_dtd_child_order_on_a_retimed_first_clip`. OTIO's FCPXML adapter
  reads each clip's offset at its asset's frame rate and compares the frame counts across
  rates, so a project mixing source rates reads back there with gaps the file does not have
  (the file's offsets are rational seconds). The editor round trip is on #143's real-hands
  checklist.
