# Design decisions detail — Refused streams, output names, late sound, graphics fades (after 3.10.0)

Full text of the sections below, from `design-decisions.detail-10-3-10-to-4-5.md`, which summarises them so it stays readable in one pass. Each entry gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. When a decision changes, edit it here, in the file that holds it.

## After 3.10.0 — a refused stream costs only itself, and an output is what its name says (#539)


The leftovers of #515, #517 and #520, each reproduced on FFmpeg 6.1.1 (Linux) with lavfi fixtures
before it was changed.

- **A data stream the container refuses is retried away alone; the subtitles beside it stay**
  (item 5). `run_keeping_subtitles()` retried without every subtitle and data stream when any of
  them failed the first attempt, so an MP4 with a mov_text track and a start timecode (tmcd) lost
  the track in every tool that uses the helper: written to Matroska, which takes no data stream,
  and on FFmpeg 6.1.1 to MP4 too (a copied tmcd track is refused there). The helper has
  `export.py`'s rungs now (subtitles and data, the subtitles alone, neither), and a rung is tried
  only when the source holds what it drops, so a source with one kind of stream is still encoded
  twice at most. Each retry is a `non_av_streams_dropped` fallback with `dropped`, the stream
  types it leaves out, as `export.py` records it. `dropped_non_av_streams` is read back after the
  data-only rung: false when the written file holds as many data streams as the source (the
  MOV/MP4 muxer writes a timecode track of its own from the picture's timecode tag), true into
  Matroska. Not changed: a source with a data stream and no subtitle still reports `true` after
  its retry, whatever the muxer wrote, as before. Not changed either: `color.py --retag`'s
  re-encode, which has its own two-step copy of the same streams (`-c:s copy`, no conversion,
  both dropped together). Routing it through the helper kept a mov_text track into `.mkv` and
  then reported `dropped_non_av_streams: false` beside a second audio track the re-encode leaves
  out, which `test_color_retag_fallback_keeps_extra_audio_and_subtitles_when_it_can` pins as
  `true`; what that field should say there is a decision. Seen in the sweep and not changed: a tool whose picture goes through
  `-filter_complex` (`graphics`, `overlay`, `pad`, `redact`) writes no timecode tag, so its MP4
  holds no timecode track; `source_carry` lists the timecode as dropped. Code:
  `runner.run_keeping_subtitles()`, `runner._non_av_kinds()`. Test:
  `test_a_refused_data_stream_does_not_cost_the_subtitles_beside_it`; unchanged and still passing:
  `test_run_keeping_subtitles_records_the_first_attempts_error`.
- **`metadata.py` refuses, before ffmpeg runs, a stream the output's container does not take as a
  copy** (item 6). It copies every stream (`-map 0 -c copy`), so nothing can be converted, and a
  SubRip MKV written to `.mp4` failed in the muxer (`kind: ffmpeg`) after a dry run that said
  completed. The same happened for a mov_text MP4 to `.mkv`, a timecode track to Matroska or
  WebM and an attachment outside Matroska. Each is `kind: input` now, a dry run included, naming
  the stream, with a hint: keep the source's container, or change it first with
  `export.py --preset copy`, which converts a text track. Only what MPEG-4, Matroska and WebM
  are known to refuse is judged (each case run against ffmpeg's own copy on 6.1.1); another
  container is left to its muxer. The sweep found the same failure in the source's own container:
  FFmpeg 6.1.1's MP4 muxer refuses a copied tmcd track ("Could not find tag for codec none"), so
  `metadata.py` failed for every MP4 with a start timecode. The copy is tried as it is, and when
  it is refused the track alone is left out and the muxer writes it again from the picture's
  timecode tag (a `non_av_streams_dropped` fallback; the label read back is the source's). An
  FFmpeg that takes the copy is not affected; none was run. Not changed: `color.py --retag`'s
  stream copy of such an MP4 still fails and re-encodes (`reencoded: true`, with a note). Code:
  `metadata.refuse_uncopyable_streams()`, `metadata.non_av_streams()`, `metadata.main()`. Test:
  `test_metadata_refuses_a_stream_the_output_container_does_not_take_as_a_copy`.
- **A picture is not written into an audio-only extension** (item 3). The tools that always write
  a picture took `-o x.m4a` and completed, verified, with H.264 in a file named for sound, and
  failed in the muxer for `-o x.wav` (`kind: ffmpeg`) after a dry run that said completed;
  "After 3.9.2" left this as a class of its own. One check in `run()`, beside the WebM rule,
  refuses it for every ffmpeg command (`kind: input`, reason `output_extension_audio_only`), dry
  runs included: an output extension in `AUDIO_MEDIA_EXT`, a video encoder named for it (`-c:v`
  other than `copy`), no `-vn`, and an input that can give a picture. The sweep (every
  media-writing tool of `tests/sweep.py` with `.m4a` and `.wav`, a run and a dry run each, and
  `join`, `insert`, `background` by hand): every picture tool is refused, and `audio`, `cut`,
  `loudness` and `silence` still write the sound. `metadata.py` copies, so it has the same
  refusal by its own rule when the source has a picture (a cover picture beside its sound is
  still copied). `waveform.py` keeps its older refusal. Not changed, because a stream copy is not
  judged from the command: `sync.py --replace-audio -o x.m4a` copies the picture into the `.m4a`
  (`-o x.wav` is refused in a run, where the copy fails and the re-encode is checked, but planned
  in a dry run), and `join.py --copy` was not run. Code:
  `runner._check_picture_into_audio_extension()`, `metadata.main()`. Test:
  `test_a_picture_written_into_an_audio_only_extension_is_refused_before_ffmpeg_runs`.
- **A sound-only output of `audio.py` or `loudness.py` holds a late sound's lead as silence**
  (item 1). A source whose sound starts 0.476 s after its picture came out with the sound at 0
  in `.wav` and `.flac` (no start time) and in `.m4a` only as an edit a decoder does not pad, so
  the extraction was that much early and that much shorter. Both tools re-encode, so #409's
  rule applies ("a late sound padded with silence", as `cut.py --accurate` and `silence.py`
  already do; the copy `cut.py` keeps its `audio_lead_dropped` warning, a decision of "After
  3.8.22"). `audio.py` pads first in the main track's chain, so every later stage and `--tempo`
  work on the file's clock from 0 (`--replace` reads the replacement's own lead);
  `loudness.py` pads after the trim that counts from the first sample, and its `duration` step
  expects the sound's length plus the lead. A lead of half a millisecond or less is not padded
  (`sync.py`'s bound), a source without a picture has none, and beside a copied picture the
  container holds the start and nothing changes. Seen and not changed, with a plain source too:
  `loudness.py -o x.mp3` reports `verified: false` (the MP3 is 38 ms longer than the one AAC
  frame the step allows) and `-o x.opus` of a 44.1 kHz source fails in libopus (`kind: ffmpeg`).
  Not run: an audio `join.py` and `render.py`'s audio-only delivery of such a source. Code:
  `decision.late_sound_lead()`, `decision.PAD_SOUND_FROM_ZERO`, `audio.main()`,
  `loudness._normalize()`. Test: `test_a_sound_only_output_keeps_a_late_sounds_lead_as_silence`.
- **`graphics.py`'s fades and the lower third's slide fit a window shorter than they are**
  (item 2). The 0.3 s fade in and out (drawtext's alpha, and `\fad(300,300)` on the ASS route;
  250 ms for the sticker there) was fixed: a window under 0.3 s never reached its fade-out, so
  the text vanished part way up, and one between 0.3 and 0.6 s jumped down in brightness where
  the fade-out took over (measured per frame on both routes). Each fade is `min(0.3, window / 2)`
  now, the cap the emoji overlay already had. The lower third had the same shape in position
  (0.4 s in, 0.3 s out: in a shorter window the bar jumped back where the slide-out took over,
  measured on drawtext; the ASS route's three timed lines were reasoned about, not measured); the
  two share a short window 4:3. A window of 0.6 s (0.7 s for the lower third) or
  more writes the expressions it always did. Not changed: the sticker's 0.25 s rise, which a
  window shorter than it only cuts short. Code: `graphics.main()` (`fade_s`, `in_s`, `out_s`).
  Test: `test_graphics_fades_and_slides_fit_a_window_shorter_than_they_are`.
- **Left for a decision: `caption.py`'s burn and `waveform.py` drop the source's subtitle track**
  (item 4). Reproduced; nothing changed. The timeline is kept, so keeping the track would
  normally follow, but a burn may be of the very cues the track holds, and then keeping it shows them twice.
- **Matroska audio uses `.mka`** (item 7). Before this decision, a cut to `.mka` planned
  to keep picture. FFmpeg's default stream selection kept only sound, so `stream_lost` triggered
  a re-encode that explicitly mapped picture into the `.mka`. The audio extension table now
  treats `.mka` as sound-only. Every re-encoded `.mka` cut uses FLAC. Copy mode can retry
  after a recoverable muxing error, a missing stream, or a missed length tolerance. A terminal
  failure such as a full disk stops the run. Use `.mkv` to keep the picture.
- **What the review of #554 found in the five changes above, each measured on FFmpeg 6.1.1 first.**
  `waveform.py`'s older refusal of an audio extension had no `reason` while README named
  `output_extension_audio_only` for every picture tool; it gives that reason now, from its own
  place ahead of its measuring passes. The `dropped_non_av_streams` text in the contract said
  "false when the muxer writes the timecode track itself" without the condition stated above (a
  source with both a subtitle and a data stream); it says it now. `audio.py --audio-stream N`
  read the first track's start for the lead: a second track 0.476 s late beside a first at 0 was
  written 2.53 s long with the sound at 0, and is 3.0 s with the sound at 0.49 s now
  (`audio.main_track_lead()` reads the selected track's start; `loudness.py` has no
  `--audio-stream`). `metadata.py`'s preflight left `.m4a` out of the MPEG-4 family, so sound with
  a SubRip track written to `.m4a` still failed in ffmpeg after a dry run that completed; and its
  timecode retry into `.m4v` completed without the timecode (the ipod muxer writes no tmcd track
  unless asked; `source_carry` listed it as dropped), so that retry passes `-write_tmcd 1` and the
  label read back is the source's. In `graphics.py`, the lower third's two slides met at an
  instant the ASS route writes in centiseconds (0.61 for 0.614286 in a 0.5 to 0.7 s window), so
  the text's slide-out led the bar's: no frame differed at 25 or 30 fps, one did at 60 fps (the
  text 11 px ahead of the bar at 640 px wide, 2 px between the routes after); the instant is
  rounded to a centisecond for both routes when the slides fill the window. A window they fill
  exactly had a rest line of no length whose emoji PNG, which has no fade, showed for the one
  frame at that instant (saturation of the bar's corner 30.7 on that frame against 4.8 and 2.1
  beside it; 6.6 after); the line is not written. The sticker's 0.25 s pop was cut on the ASS
  route only, so in a 0.2 s window drawtext peaked at 1.18 against 2.10 (full strength 2.10); the
  pop is `min(0.25, fade)` on both, and its ASS `\move` with it. Tests: the five above, extended.
- **The padded lead is cut into frames of 4096 samples (`asetnsamples=n=4096:p=0`).** From #554's
  CI log, not measured locally: on FFmpeg 9.0.2 `loudness.py -o x.flac` of a late sound failed
  in the FLAC encoder ("invalid block size: 111305"), the pad having handed it the lead and the
  sound as one frame; 6.1.1 splits the frames itself. The split is part of
  `decision.PAD_SOUND_FROM_ZERO`, so `audio.py` and `loudness.py` both have it, for every codec
  (the lengths and onsets measured on 6.1.1 are the same with it, `.wav`, `.flac`, `.m4a`,
  `.mp3`, `.ogg` and `.opus`). Whether it clears the failure on 9 is reasoned from the encoder's
  message. Not changed, and likely to meet the same on FFmpeg 9 where a filter upstream emits one
  large frame: the same pad without the split in `cut.py --accurate` to `.flac` (`cut.cut_one()`)
  and in the re-cut `silence.py` and `cut.py --segments` use (`cut.join_from_source()`). The same
  CI run had two data streams in the fixture of
  `test_a_refused_data_stream_does_not_cost_the_subtitles_beside_it`; the new tests no longer
  assert how many data tracks a muxer writes.
- **The fade's alpha is held in 0..1.** From #554's CI on FFmpeg 9.0.2 (macOS), not reproduced
  here: the drawtext chip in a 0.5 to 0.95 s window was 6.94 on the frame at `--start` where
  every other frame was under 1, in that one window only; the same subtest passes on 6.1.1, 7.1
  and 8. Evaluated by hand, the expression is exactly 0 on that frame and on a frame at `--end`,
  and negative on a frame the window selects a hair before `--start` (1.234567 s for
  `--start 1.235` at 30000/1001: -0.0014). FFmpeg 6.1.1 draws nothing for 0 or a negative alpha
  (measured: the frame is black for -0.05 and 0), so the cause on 9 is not established. The
  expression is `max(0,min(1,...))` now, which removes the negative case by construction; on
  6.1.1 every frame of the three windows measures as before. It does not change the frame at
  `--start` itself, whose alpha was 0 already, so it may not clear the CI failure. Leaving that
  frame out of the drawtext's `enable` would, if a zero alpha is what FFmpeg 9 draws wrongly, but
  `test_a_window_or_a_length_on_a_frame_time_keeps_that_frame` pins the `enable` text of this
  drawtext, so it was not done; that needs an FFmpeg 9 run and a decision. The test is not
  loosened: one rise and one fall, which a first frame brighter than the next fails. Code:
  `graphics.main()` (`fade_a`).
