# Design decisions detail 09e — after 3.9.2–3.9.3: audio extensions, still to export/join, timeline size from fit

Full text of the section(s) below. The summary and current status of each decision live
in `design-decisions.detail-09-3-8-21-to-3-9-3.md`; where a later section superseded an
entry here, that summary says so and wins. Each entry gives the behaviour, why it is
deliberate, where it lives in code and the test that pins it. Report one only if its
rationale no longer holds, and say which sentence is wrong. When a decision changes,
edit it here, in the file that holds it, and in the summary.

## After 3.9.2 — audio-only output extensions, and a still given to export or join (#517, #531)
- **`.aif`, `.aiff` and `.caf` outputs are written as that container, in 16-bit PCM; a `.wma`
  output is written only as a stream copy of WMA sound, and refused, `kind: input`, where the run
  would encode into it** (#517, item 1). The audio extensions the skill reads
  (`AUDIO_MEDIA_EXT`) were wider than the ones it had a codec for (`AUDIO_CODECS`), and an
  extension with no codec was taken for a video container: `cut.py` (from a video, and
  `--accurate` from any source), `audio.py`, `silence.py` and `loudness.py`, from a video or an
  audio source, given `-o x.aiff` (or `.aif`, `.caf`) mapped the picture or encoded AAC and
  failed in the muxer (`kind: ffmpeg`, "Nothing was written"), after a dry run had completed with that plan; an audio
  `join.py` refused it as "cannot fill a video container"; `render.py`'s audio-only delivery (the
  podcast template) refused it as a copied `.mp4`. A stream copy of PCM (`cut.py` of a `.wav`,
  `metadata.py`) already wrote it. `-o x.wma` completed, verified, in every tool of the sweep that
  writes media but `waveform.py` and an audio `join.py` (both refused it), with the tools' H.264
  and AAC (or the copied stream) in an ASF file. The three are now in
  `AUDIO_CODECS`, so `is_audio_output()`, `audio_codec_for()` and every tool that reads them agree,
  a dry run included: `-c:a pcm_s16be`, the AIFF and CAF muxers' own default and the same 16-bit
  PCM as `.wav` (big-endian, plain AIFF's byte order), lossless, so `--bitrate` / `--audio-bitrate` is
  refused for them as for `.wav` and `.flac` (`LOSSLESS_AUDIO_EXT`). A stream copy keeps the
  source's PCM (a `.wav`'s `pcm_s16le` is copied as it is: ffprobe reads `pcm_s16le` in the
  `aiff` or `caf` file); a
  copy of a source that is not PCM is re-encoded, as for `.wav` (`cut.cut_one()`). `render.py`'s
  audio list is `AUDIO_CODECS` now, not a copy of it. `.wma` is what is left of the read set
  (`decision.UNWRITTEN_AUDIO_EXT`, the read set less the written one). The skill has no WMA
  encoder line, and the ASF muxer writes anything under the name, so a run that would encode into
  `.wma` is refused with reason `output_extension_unsupported` by
  `runner.refuse_unwritten_output()`, whose hint names the extensions `AUDIO_CODECS` writes; `run()`
  calls it for every ffmpeg command it records or runs, beside the missing-extension rule
  (`output_extension_missing`, A159), so before the command that would write the file runs, a dry
  run included, and it is the same refusal whether the name came from `-o` or from a `.wma` input's
  default (`talk_loudnorm.wma`). What it lets through is the result that was right before: a
  command that encodes nothing (every audio codec option `copy`, no filter) from inputs whose sound
  is WMA as ffprobe names it (`runner.WMA_CODECS`: wmav1, wmav2, wmapro, wmalossless, wmavoice) and
  that hold no picture or drop it (`-vn`), the parts of a copy join (`-f concat`) read from its
  list (in a dry run, parts not yet written named `.wma` count, as each part's own command was
  checked). So `cut.py` without `--accurate` (`--segments` included) and `metadata.py` still write
  the source's WMA into ASF, a review of the first version of this change having found that
  refusing every `.wma` broke them. Only wmav1 and wmav2 were run (FFmpeg 6.1.1 encodes those two;
  wmapro, wmalossless and wmavoice have decoders only, so no fixture was made and those three are
  allowed by name, not by a run). `cut.py`'s copy is judged by its written length and re-encoded
  when it lands `--tolerance` or more off (or wrote no stream, or failed): into `.wma` that
  re-encode is refused with the same reason, the copy this run wrote is removed so no file is left
  under the name (a copy that failed wrote none: `run()` replaces an existing path only on success, so the
  file `--overwrite` named is the caller's earlier one and is left), and a note says `--tolerance -1` keeps the copy as it lands; a dry run cannot
  know the length and says so in its notes (`cut.cut_one()`). `loudness.py` and `silence.py` always
  encode, so they call the refusal before their measuring pass, beside their other output guards;
  `join.py` (an audio join encodes) and `render.py` call it before their own extension rules, which
  would name `.wma` a video container or a copied `.mp4`. `render.py` refuses where it would write the
  file: a run that reaches the delivery (not a `--stop-after` preview) of more than a single uncut clip,
  and at the delivery when any stage after `clips` made the file; a single uncut WMA clip no stage
  touches is the source itself and is copied as it was, as before #517. `waveform.py` keeps its own refusal of every audio-only extension
  (it writes a picture). Checked on FFmpeg 6.1.1 only, by probing the written file: format `aiff`
  or `caf`, one audio stream, `pcm_s16be` (`pcm_s16le` for the copy), its length within one sample
  of the same tool's `.wav`; for `.wma`, format `asf`, the source's WMA codec and the same packet
  count as ffmpeg's own copy of the window. Not changed: a tool that writes a picture given an audio-only
  extension, `.wav` included, still fails in the muxer (`kind: ffmpeg`), as before (the sweep:
  every picture tool of `tests/sweep.py`, and `join.py` of video clips); that is a class of its
  own. Code: `decision.AUDIO_CODECS`, `decision.UNWRITTEN_AUDIO_EXT`,
  `runner.refuse_unwritten_output()`, `runner._copies_wma_only()`, `cut.cut_one()`,
  `join.join_audio()`, `render.AUDIO_EXT`, `loudness.main()`, `silence.main()`. Tests:
  `test_aif_aiff_and_caf_outputs_are_written_as_that_container`,
  `test_a_wma_output_is_refused_before_ffmpeg_runs`,
  `test_a_failed_wma_copy_leaves_the_file_it_was_to_replace`,
  `test_a_render_refuses_wma_only_where_it_would_write_one`,
  `test_a_stream_copy_of_wma_sound_into_wma_is_kept`.
- **A still given to `export.py` or `join.py` is refused, `kind: input`, naming the still and
  `insert.py`** (#531, the two items "After 3.8.23" left for a decision). Option (a) of that entry:
  a delivery of one frame and a join of one frame are never meant, `insert.py STILL --duration T`
  makes the clip, and holding a still for a time nobody stated is the decision this skill leaves to
  its caller. Before, on FFmpeg 6.1.1: the `export.py` presets tried (`youtube`, `reels`, `h265`,
  `prores` and `--preset copy`) wrote one frame (0.04 s, 0.033 s for `reels`) with
  `verified: true`, `--preset gif` failed in its muxer (`kind: ffmpeg`), and the alpha presets
  refused an opaque still for its lack of alpha (`prores4444` wrote an RGBA PNG as one frame,
  verified);
  `join.py --transition none` joined one frame, verified; a transition was refused as "0.04s, too
  short for a 0.48s transition" in a real run and planned in a dry run; `--copy` was refused as a
  stream-layout mismatch; a still beside audio-only inputs was refused as a picture among sounds.
  None of these was a still working on purpose (no entry or test kept one), so every preset and
  every `--transition`, `--copy` included, now meets the same refusal through
  `_common.emit.refuse_still()`, a dry run included, wherever the still stands in the join; a
  dry run's pending input is not a still. Siblings through these two: a `render.py` project whose
  clip is a still with an `export` stage wrote one frame, verified, and is refused by the export
  stage; two clips, one a still, were refused by the join's transition rule and planned in a dry
  run, and are refused by the join now, a dry run included. The rest of the class recorded "After
  3.8.23" (`fit.py STILL --aspect`, `stabilize.py`, `reverse.py`, `scenes.py`, `graphics.py`
  without `--end`, `look.py`'s contact sheet) is not changed here. Code: `export.main()`,
  `join.main()`. Test: `test_a_still_given_to_export_or_join_is_refused` (and a clip `insert.py`
  made of the still is exported and joined).

## After 3.9.3 — the timeline of several clips takes its size from fit (#526)
- **The `fit` object wins over the frame for any number of clips, in the render and in
  `--export-timeline`** (#526, option (a) of "After 3.8.21"). The render's fit stage gives fit.py
  the `fit` object's aspect, mode, width and height and the frame's only where the object has
  none (`setdefault`), as it always did for one clip; the export writes the sequence from the
  same merge (`frame.update()` with the object's aspect, fit, width, height and fps) whatever the
  number of clips. Before, a multi-clip render gave fit.py the frame's sides in one case only
  (an aspect and one side, and no size or other aspect in the object) and otherwise fitted the
  object inside the joined picture, while the export sized the sequence from the frame alone.
  Over two 160x120 clips joined without a transition, on FFmpeg 6.1.1 (rendered with
  `--stop-after fit`, exported as FCPXML):

  | frame | fit | 3.9.1 render / sequence | now, both (= one clip, before and now) |
  |---|---|---|---|
  | 16:9 | 1:1 | 120x120 / 160x90 | 120x120 |
  | 16:9, width 320 | 4:5, crop | 192x240 / 320x180 | 320x400 |
  | 1:1 | width 200 | 200x200 / 120x120 | 200x200 |
  | 320x180 | 1:1 | 180x180 / 320x180 | 320x180 |
  | 16:9 at 25 fps | fps 24 | 24 fps / 25 fps | 24 fps |
  | width 100 | none | 100x74 / 100x76 | 100x76 |

  Why (a): one rule for one clip and for several, the rule #506 already gave a one-clip project,
  and a `fit` object over several clips keeps doing something that can be seen. Option (b), the
  frame wins, would have kept every multi-clip render's size only by making the `fit` object's
  aspect and sides mean nothing there. What the merge implies is the one-clip rule's, now for
  several clips too: a frame with both sides keeps them under a `fit` object that gives only an
  aspect (fit.py's `frame_size()` uses two given sides as they are), so frame 320x180 with `fit`
  1:1 is 320x180 with the picture fitted to it, not a square; and a `fit` object with one side
  takes the frame's other side (`fit {width 36}` under a 72x128 crop frame is 36x128, the
  picture cut to that). The rate is the object's too: the render's fit.py already took
  `fit.fps`, and the multi-clip sequence stated the frame's. No `notes` line says the object
  won: the one-clip render has never written one, and both are the documented rule.
  The frame's rate is not handed to fit.py for several clips (join.py already conformed them to
  it), and a multi-clip project with no fit stage of its own (no `fit` object, `frame.aspect` or
  `frame.fit`) still gets none: join.py delivers the frame's sides and rate.
- **A frame of one side gives join.py both sides, the other one by fit.py's rule.** join.py
  takes a lone `--width` to the first clip's aspect and rounds both sides down to even, fit.py
  and the sequence round them up (`frame_size()`): `{width 100}` over 4:3 clips rendered 100x74
  against a 100x76 sequence, `{height 75}` over a 128x72 first clip 132x74 against 136x76, and
  `{width 101}` over it 100x56 against 102x58. render.py now computes the other side with `frame_size()` from the first clip's
  displayed size (`display_size()`, as join.py and the export read it) and passes both. A side
  that is not a whole number goes to join.py as written, which refuses it as before. With this
  and the entry above, the gaps (1) and (3) of "The sequence is the project's frame" are closed;
  (2), join.py's padding before a crop, remained until #552. An effective crop
  now fits each source inside the delivery canvas with join.py's crop mode, using
  the same size as the exported sequence.
- **Two combinations the first version left apart (review of #553).** A frame of one side whose
  side the `fit` object gives too: the join is sized from the object's value (the object giving no
  other side), since fit.py derives the other side from the joined canvas and the export from the
  clip (`{width 100}` with `fit {width 200}` rendered 200x152 against 200x150). A key the `fit` object
  gives as `null` is dropped before the frame's values are merged in, as the export already read it
  (frame 320x180 with `fit {aspect 1:1, width null}` rendered 180x180 against 320x180, for one clip
  too). Both are rows of `test_a_sequence_of_several_clips_takes_the_fit_objects_frame`.
  A third: with `frame.fps` and a different `fit.fps` the clips were joined at the frame's rate and
  conformed again by fit.py, each clip rounded twice, where the sequence rounds each once at the
  delivered rate (two 0.7 s clips, frame 25 fps, fit 24 fps: 35 frames against 34; two 8-frame clips: 13
  against 12). join.py now gets the `fit` object's rate where it gives one, the frame's otherwise
  (`test_several_clips_are_joined_at_the_rate_the_fit_object_delivers`). Measured on FFmpeg 6.1.1.
  Filed as #552: (2) above.
- **Which projects render differently.** Only projects of two or more clips (an audiogram
  project joins nothing and is not one). (i) With a fit stage (a `fit` object, `frame.aspect` or
  `frame.fit`) and a frame width or height, fit.py now gets the frame's sides, except where it
  already did (an aspect and one side in the frame, no size or other aspect in the object). The
  delivered size changes where the object's aspect or sides were fitted inside the join (the
  table above); where the join already had the size fit.py now asks for (a `fit` object of only
  `duration` under a frame of both sides), the size is the same and the fit stage's command
  line, and so its `--cache` key, differ. (ii) With a frame of exactly one whole-number side,
  join.py gets both sides: the size changes where that side is odd or the first clip's aspect
  makes the other one odd, and the join's command line changes in every such project. Their exports change where a
  `fit` object exists (its aspect, mode, sides or rate now size the sequence), and a
  `fit.aspect` or `fit.fit` fit.py refuses is now refused by the export, as for one clip. A
  multi-clip frame of both sides and `frame.fit` with no aspect and no `fit` object failed in
  fit.py ("nothing to do") and now renders at the frame's size. One-clip projects are unchanged:
  `test_a_sequence_of_several_clips_takes_the_fit_objects_frame` pins their sizes and rates at
  3.9.1's (that test, run against 3.9.1's render.py, fails only its two-clip rows).
  Swept: every place that sizes a render or a sequence from `frame` or `fit` -- render.py's join
  and fit stages, `export_timeline()` for `.fcpxml`, `.edl` and `.otio` (one `timeline.build()`
  for all three; FCPXML states the size, EDL and OTIO only in the reframe note), and `batch.py`
  with a project recipe (it runs render.py, so it renders what render.py does: 120x120 for the
  first row above, before and after). `tests/sweep.py` over a 4:3 clip against a 16:9 one
  printed no differing row (the single-file tools do not read a project). `multicam.py
  --write-project` writes no frame or fit, and a delivery template is one clip. Measured on
  FFmpeg 6.1.1 only. Code: `render.main()` (the join and fit stages), `render.export_timeline()`.
  Tests: `test_a_sequence_of_several_clips_takes_the_fit_objects_frame`,
  `test_a_multi_clip_render_delivers_the_sequence_size`,
  `test_a_one_clip_sequence_takes_the_fit_objects_frame`.
