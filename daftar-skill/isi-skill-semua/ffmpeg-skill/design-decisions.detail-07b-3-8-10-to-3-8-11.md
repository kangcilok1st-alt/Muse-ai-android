# Design decisions detail 07b — compositing, time, frame/sample windows (after 3.8.10–3.8.11)

Full rationale, code locations, measured examples and pinning tests for the decisions summarised in `design-decisions.detail-07-3-8-8-to-3-8-13.md`. Report a decision only if its rationale no longer holds, and say which sentence is wrong. When a decision changes, edit it here, in the file that holds it.

## After 3.8.10 — compositing, time and edge inputs (#460, #461)


- **A printed command that names a file the tool removed is a record, not a rerunnable line.**
  A concat list, an ffmetadata file, a drawtext text file, a two-pass log or a render stage's
  intermediate is written for the run and removed when the tool exits, so the line in `commands`
  that names it cannot be pasted and run again (audit A238). Keeping those files would leave a
  temporary directory behind every run; the README and the contract's `commands` description say
  which lines are records instead. Code: the tools' temp directories (`tempfile.mkdtemp`). Test:
  `test_printed_commands_say_which_name_a_removed_temp_file`.
- **A rectangle at an odd `--x`/`--y` is exact in luma; the chroma pair on its odd edge is
  shared.** `redact.py` takes its patch with `crop=...:exact=1`, gives it a transparent first
  column/row where x/y is odd and puts it at the even position before it (`overlay` places a 4:2:0
  input on the chroma grid), so no luma sample outside the rectangle changes and every one inside
  it is redacted (audit A170). A 4:2:0 chroma sample on that edge covers a pixel inside and one
  outside, and is half mixed: there is no exact answer at that resolution. `crop.py` cuts with
  `exact=1`, so the rectangle written is the one asked for. `overlay.py --position X,Y` and
  `fit.py`'s computed crop offset still landed on the even position before an odd one (10,12 for
  11,13, measured on 6.1.1); both are exact since #512. Code: `redact.main()`, `crop.main()`.
  Test: `test_an_odd_rectangle_is_taken_and_redacted_where_it_was_asked`.
- **A hold of the last frame keeps the subtitle track.** `freeze.py` with no `--at` (or an `--at`
  at the clip's end) appends frames past the end and moves no cue, so it keeps the track as
  `--mode extend` does; a hold inside the clip or at its start still drops it (its cues would fire
  early) and says so (audit A180). Code: `freeze.main()`. Test:
  `test_freeze_of_the_last_frame_keeps_the_subtitle_track`.
- **Matroska attachments travel only into Matroska, and a second picture is reported, not
  kept.** A subtitle track's fonts are attachments, which no `-map 0:s?`/`0:d?` selects; a tool
  that keeps the subtitles into `.mkv`/`.mka`/`.mks` now maps `0:t?` as well. MP4, MOV and WebM
  hold none, so there `source_carry` lists `attachments` dropped with the warning (audit A256). A
  second playable video stream is left out by every tool that writes one picture (they write the
  one `probe()` describes, `V:0`); `source_carry` lists `video_streams` dropped (audit A258).
  Neither is a refusal: the output is what was asked for, minus what the container or the tool
  cannot carry, said. An MP4/MOV chapter text track (read by FFmpeg as a data stream with the tag
  `text`) is never copied: the muxer writes one from the chapters it is given, and the copy was a
  stray data track with the old titles (audit A173). Code: `runner.carried_stream_maps()`,
  `emit.source_carry()`. Tests: `test_attachments_and_a_second_picture_are_kept_or_reported`,
  `test_a_chapter_track_is_not_copied_as_a_data_stream`.
- **`render.py` compares its output with a project's one source only.** Its stages run as their
  own tools, so it probes the source itself before it reports: a project whose clips are all one
  file, with no music, replacement or effects track, no video layer and no audiogram, gets
  `source_carry`; any other mixes sources, and is not compared, as for any tool with two (audit
  A255). The start timecode counts as kept when every stage that compared it kept it (a cut from
  1 s writes the label of the frame it starts on, not the source's), as dropped when one dropped
  it; a stage served from `--cache` replays the verdict its entry recorded. Code: `render.emit()`,
  `render.project_source()`. Test: `test_a_one_source_render_says_what_its_output_lost`.
- **`background.py --gradient` runs corner to corner at every angle.** C1 is on the corner the
  direction starts from, C2 on the opposite one; the `gradients` source is drawn on a square as
  wide as the frame's diagonal and the frame cropped from its middle, since `gradients` takes its
  two points only inside its own frame (a point below -1 is refused, one past the edge replaced by
  a seeded random one). Every angle outside 0-90 failed as `kind: ffmpeg` (audit A169), and inside
  it the far point lay past the frame, so the picture of `--angle 0`/`90` changes too. Code:
  `background.gradient_source()`. Test: `test_background_gradient_runs_corner_to_corner_at_any_angle`.
- **`memory_heavy` is keyed on the decoded frames held, about 2 GiB.** `reverse.py` and
  `loop.py --boomerang` hold every decoded frame; the estimate is width x height x the chroma
  planes (4:2:0 1.5, 4:2:2 2, 4:4:4 3, plus an alpha plane) x 2 bytes above 8 bits x the frames.
  reverse.py warned on a length above 60 s, so 30 s of 4K60 (about 21 GiB) went unwarned and 61 s
  of 320x180 was warned (audit A174). It is an estimate for a warning, not a limit: nothing is
  refused. Code: `decision.held_frames_bytes()`. Test:
  `test_reverse_warns_from_what_it_holds_not_from_the_length`.

## After 3.8.11 — a window, a start or a length on the frame or the sample it names (#470's open items)


- **A window on the picture is bounded half a frame from the frames it selects.** `overlay.py
  --start/--end`, `graphics.py`'s windows and `broll.py`'s cutaway wrote `between(t,{:.3f},{:.3f})`.
  At 30000/1001 frame 37 starts at 1.2345667 s, which `{:.3f}` writes as 1.235, past it, and `t`
  is a double that is not always the number the text reads as (the frame at 1.4 s of a 25 fps MP4
  is not `<= 1.400`). `window_expr(start, end, meta)` writes the bounds half a frame before the
  first frame at or after `start` and half a frame after the last frame at or before `end`, on the
  grid `grid_at_or_after()` counts on (`half_open` for an end that is the next window's start:
  the countdown's digits). A window of frames 37-67 (`--start 1.2345666 --end 2.2356666`) is on
  37-67; the text drawn by `drawtext` was on 38-67 and 31-59 for 31-60. With no grid (a dry run's
  pending input, a picture probe() suspects of a variable rate) the millisecond text stays. The
  bounds change for a window in whole milliseconds as well (`between(t,1.980000,8.020000)` for
  `--start 2 --end 8` at 25 fps): written at the frame's own time the text was the one that could
  go either way.
- **An overlay's window is in the layer's position, not in `enable`.** overlay's `enable` is
  evaluated on each frame either input hands over, the layer's next frame included, so a still
  looped at 25 fps or a 25 fps `--video` over a 30000/1001 picture was drawn on frames 36, 38-65
  and 67 for 37-67 (FFmpeg 6.1.1). `windowed_overlay_x(x, window)` writes `x='if(WINDOW,X,-w)'`,
  evaluated once per output frame with the main picture's `t`: the layer is off the picture
  outside the window. `overlay.py --image/--video` and every `graphics.py` layer (`overlay`
  boxes, the lower-third bar, the progress bar) are written this way; `drawtext` and `drawbox`
  see the main picture's frames only and keep `enable`. A fade's `alpha` keeps its millisecond:
  a fade-in is at 0 on its first frame either way. Not changed: `_common/emoji.py`'s PNG windows
  follow the cue of the line libass draws (`caption.py`, `graphics.py`'s ASS route), whose times
  are libass's own; bounding the PNG alone would split it from its line. Not measured.
- **`broll.py`'s cutaway is whole frames of the A-roll, and its sound starts with them.** The
  window is the A-roll's frames from its first at or after `--at` to the last before `--at` plus
  the length; B is cut from its first frame at or after `--from`, half a frame of its own early,
  for that many frames, and put on the A-roll's exact rate (`fps=30000/1001`, not `fps=29.97`).
  `--at 1.2345666 --from 1.2345666 --duration 1.0343666` at 30000/1001 was on frames 38-67
  showing B's 39-68 and is on 37-67 showing 37-67. B's last frame is held (`eof_action=repeat`)
  and the position takes it off: with `eof_action=pass` the last frame depended on where B's end
  fell against the window, and a window between two frames gained or lost one (`--at 0.5
  --duration 0.5` at 25 fps was 13 frames, 12 now, the frames that start in [0.5, 1.0)). This
  replaces the 3.8.3 entry's "delays a cutaway's sound by `--at`": the picture never started at
  an `--at` between two frames, the next frame did, and the sound ran ahead of it (`--at 1.001`
  at 25 fps: sound from 1.001 s, picture from 1.04 s). The sound is delayed by the window's first
  frame now (`adelay=1040|1040`), as both streams of a clip shift by one constant (#409); an
  `--at` on a frame writes the delay it did. A cutaway in which no frame of the A-roll starts
  (`--at 1.01 --duration 0.02` at 25 fps) is refused as `kind: input`: it would show nothing.
  Without a grid for the A-roll: the old text.
- **`broll.py --audio b` mutes the A-roll per sample.** `volume=0:enable='between(t,...)'` is
  evaluated once per audio frame: a window of samples 48000-95999 was muted over 48128-96255
  (1024-sample frames). `aeval='val(ch)*not(between(t,LO,HI))'` is evaluated per sample on the
  A-roll's clock, the bounds half a sample outside the window's first and last sample, and B's
  layer is padded or cut to the same count, so the A-roll is muted exactly where B sounds.
- **`fit.py --method trim` without sound counts frames.** It kept `-t {:.3f}`: 37 frames of a
  30000/1001 source were written as 38 under `-t 1.235`, and `--duration 1.0014` as 30 for 31
  under `-t 1.001`. `picture_output_t()` keeps the millisecond when it keeps the same frames as
  the target and writes half a frame before the first frame left out when it does not (`-t
  1.217883`). Not from the centre (the output's clock starts at the seek, between two frames) and
  not with `--fps`: the millisecond stays there. `--method speed` without sound is a sibling not
  changed: its retimed picture is regridded by the output's own frame-rate handling, which reads
  the graph's frame rate, and FFmpeg 7.0 changed what a `setpts` leaves of it
  (`frame_durations`); 6.1.1 writes 38 frames for a 37-frame target (3 s to 1.2345666 s at
  30000/1001), and 7.1 and 8 were not measured.
- **An SMPTE time at an NTSC rate is counted at the exact rate.** `parse_time()` divided the
  frame count by `fps` as probe() reports it, 29.97: `00:00:01:07` was 1.2345679 s, 1.2
  microseconds past frame 37, and a start read from it was the frame after. `ntsc_rate()` reads
  23.976, 29.97, 47.952, 59.94 and 119.88 (probe()'s three decimals, or an `@29.97` suffix) as
  N * 1000 / 1001, as `timeline.exact_rate()` does; every other rate is used as it is. Every tool
  that takes a time through `time_arg()` reads it so.
- **`fit.py --method speed` leaves a retimed track at the length `atempo` gives it.** Its output
  is laid down in windows placed by the content and comes out short or long (3 s of bursts to
  1.23425 s: 58368 samples for 59244; to 2.0 s: 95360 for 96000; a sine: 59232 for 59244;
  FFmpeg 6.1.1). Following the `atempo` chain with `conform_to_length(target, rate)` in `-af`,
  as `audio.py` does in its graph, ended the track on the sample on 6.1.1, 7.1 and 9.0.2 and
  never ended on FFmpeg 8.0.1 (`atempo=...,aformat,apad=whole_len=N,atrim=end_sample=N,atrim=end=T`
  with `-t`: every such run in CI was killed at the 1800 s limit, #514). It is not shipped; the
  3.8.3 behaviour stays and the item stays open on #470. `audio.py --tempo` is a different graph
  (the same chain inside `-filter_complex`, after `amix`) and ends on 8.0.1: see "After 4.19.0".
- **`sync.py --trim-second` delays to the sample.** The 3.8.3 entry kept `adelay=<ms>` because
  "its `-af` reaches every audio track the second file has". That sentence is wrong: the command
  maps the default selection, or with several streams the probed picture and sound
  (`default_selection_maps`), so one track is written, the one `sec_sr` is the rate of (a second
  file with a 48 kHz and a 44.1 kHz track: one 48 kHz track written, before and after). With
  `--fine-ms 0.25` an offset of 0.2343 s started the sound at sample 11232; it is
  `aformat=sample_rates=48000,adelay=11246S:all=1` now (`silence_filter`). At the default
  `--fine-ms 1` without `--fix-drift` the command is the one it was. Not changed: the picture's
  `tpad=start_duration={:.4f}` is whole frames; the sound is placed on the offset measured
  against the reference, and moving it to the frame would undo that alignment.
- **A silence ahead of a clip is as long as the frames put ahead of its picture.** `pad.py
  --start` and `freeze.py --at 0 --mode insert` delayed the sound by the amount asked, which the
  3.8.1 entry counted in samples, while `tpad` puts whole frames ahead of the picture: `--start
  0.23425` at 25 fps is 6 frames (0.240 s) of picture and was 0.23425 s of silence, the clip's
  sound 5.75 ms ahead of its picture; `--start 0.05` at 30 fps was 2 frames and 0.050 s.
  `tpad_length(seconds, meta)` is the length tpad makes of the `{:.3f}` text it is given (the
  nearest frame count, a half rounding up), and the sound is delayed by it: 11520 samples for
  the 0.23425 s, `adelay=240:all=1`, and `--start 1.001` is 25 frames and `adelay=1000:all=1`.
  `pad.py` says so in a note when the two differ. The silence after a clip (`--end`, `freeze.py`'s
  hold at the end) moves nothing and is the amount asked, counted as the 3.8.1 entry says. No
  rate (a dry run's pending input) or a variable one: the amount asked.
- **`loop.py` fills the gap a long sound leaves at each repeat on the clip's rate.** A repeat is
  as long as the file, so where the sound outlasts the picture the next repeat starts after a
  gap, and what stood in it was left to the output's frame-rate handling: FFmpeg 6.1.1 repeated
  the last frame and showed the next repeat's first frame twice, from 1.20 s where its sound
  starts at 1.23425 s (a 1 s 25 fps clip with 1.23425 s of sound); FFmpeg 7.1 and 8 held the
  last frame (50 packets for 6.1's 56; seen in CI). The graph now ends on `fps=<clip's rate>`
  when the file outlasts the picture by more than half a frame: the last frame is repeated in the
  graph and each later repeat's frames sit on the grid once (its first on 1.24 s). `fps` rounds
  to the nearest tick, so a repeat's first frame is within half a frame of its sound on either
  side (1.20 s for sound at 1.21 s); rounding up would never be early and could be a whole frame
  late, and half a frame is the bound the other time tools hold. The number of
  frames is then the graph's, not the FFmpeg version's default; that is measured on 6.1.1 only,
  and 7.1 and 8 are expected, not seen, to write the same 56. A clip whose repeats meet, a
  `--crossfade` repeat and a variable-rate source (conformed by `-fps_mode cfr -r`) write the
  command they did.
  All of it measured on FFmpeg 6.1.1 only. Code: `decision.window_expr()`,
  `decision.windowed_overlay_x()`, `decision.ntsc_rate()`, `decision.tpad_length()`,
  `fit.picture_output_t()`. Tests: `test_a_window_or_a_length_on_a_frame_time_keeps_that_frame`,
  `test_a_start_a_gate_or_a_retimed_length_is_written_to_the_sample`,
  `test_a_loop_whose_sound_outlasts_its_picture_repeats_the_last_frame_on_the_grid`.

