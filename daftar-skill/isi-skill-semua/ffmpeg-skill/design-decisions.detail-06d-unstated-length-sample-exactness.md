# Design decisions detail — Unstated length and sample-exact sound (3.8.0-3.8.3)

Full entries; `design-decisions.detail-06-compare-and-3-3-to-3-8-7.md` holds the short current form. Each entry gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. When a decision changes, edit it here, in the file that holds it.

## After 3.8.0 — a length that is not stated, and sound trimmed to the sample (#491, #493)

- **A tool that computes with the input's length refuses an input that states none.** A Matroska
  written to a pipe has no duration in its container or its streams, and `probe()` reports
  `duration: null`. `meta.get("duration") or 0.0` read that as a clip 0 s long: `reverse.py`,
  `grid.py` and `broll.py` ended in a traceback, `fit.py` refused a "speed factor 0.00x",
  `freeze.py` and `speedramp.py` quoted a clip of `0..0.000`, `join.py` joined the clip as 0.04 s
  with `verified: true`, and `fit.py --method trim`, `scenes.py` and `metadata.py --auto-chapters`
  completed on a length of 0. `input_length()` is where these tools read the length now: `null`
  is refused as `kind: input`, the message says the length could not be read and the hint names
  the remux (`export.py --preset copy`), which writes a container that states it. The tool does
  not measure the length itself: that is a full read of the file per tool, and the remux does it
  once for every later step. A dry run's pending input (the probe stub), a stated 0 and a still
  picture (an image demuxer states no length) pass as before; `fit.py --dry-run` does not refuse
  either, because `render.py` plans a clip's speed stage on the source in place of a cut that
  does not exist yet (A97). A tool that only uses the length when a flag needs it refuses only then: `fit.py`
  without `--duration`, `graphics.py` with `--end`, `look.py --at`, `metadata.py` without
  chapters, `export.py` without `--max-mb` and `reverse.py --no-audio` run on the file as it is;
  `cut.py` treats an unknown total as no upper bound, and `loudness.py` and `check.py` report the
  length as not measured (2.20, A113). Code: `emit.input_length()`, `decision.av_clip_length()`.
  Test: `test_an_unread_length_is_refused_by_every_tool_that_computes_with_it`.
- **grid.py, broll.py and multicam.py end their sound to the sample, with audio.py's conform.**
  They ended it with `atrim=duration={:.3f}` / `atrim=0:{:.3f}` and the output's `-t {:.3f}`, as
  `audio.py` did before #478: a length of 59244 samples at 48 kHz was written as 59232.
  `decision.conform_to_length(length, rate)` is the one filter now (`aformat` pinning the rate,
  `apad=whole_len=N,atrim=end_sample=N`, then `atrim=end=length + half a sample` so sound that
  starts late still ends with the picture), and `audio.py` emits the same string it did. The
  sound is padded with silence as well as trimmed, so in `grid.py` every `--audio-from` track
  goes through it (the longer clip's sound was cut by `-t` alone), and a `broll.py` mix or a
  `multicam.py` track that ends early is as long as the picture. The output's `-t` sits half a
  sample past the last one (`conform_output_t`): at `{:.3f}` it would cut the sound back, and a
  frame is far longer than the difference. A dry run's pending input has no rate or length to
  count in and keeps the old filter. The count is of the track's samples: an MP4 edit list is in
  1/1000 s, so the stream's *stated* duration stays a whole millisecond, and the test reads the
  packets with the edit list ignored. Code: `decision.conform_filter()`,
  `decision.conform_to_length()`, `decision.conform_output_t()`. Test:
  `test_grid_broll_and_multicam_end_their_sound_to_the_sample`.

## After 3.8.1 — a length or a silence between two milliseconds (the siblings of #493)

- **A tool whose output ends on `-t` writes the millisecond unless it names another sample
  count.** `overlay.py --image/--video`, `waveform.py`, `loop.py --duration` and `sync.py
  --replace-audio` have no filter that ends the sound: the output's `-t` does, and it was
  `{:.3f}`. 59244 samples at 48 kHz (1.23425 s) were written as 59232. `length_output_t(length,
  rate)` keeps the millisecond text when it cuts nothing off the track at that rate and writes
  the length to the microsecond when it does; FFmpeg takes `-t` in microseconds and rounds it to
  the nearest sample. Where the sound runs on past the length (`sync.py`'s endless `apad`,
  `loop.py`'s next repeat) a millisecond that rounds up is too long as well (59280 for a
  reference of 59261), so there the microsecond is written whenever the two counts differ
  (`runs_on=True`); in `overlay.py` and `waveform.py` a `-t` past the end of the sound cuts
  nothing and stays. The rate is the kept track's (`--audio-stream`), in `sync.py` the second
  file's. No sound, or a dry run's pending input, has no rate: the millisecond stays.
- **That `-t` has no half sample of slack.** `conform_output_t()` adds one beside
  `conform_to_length()`, whose tools end their picture in the graph. Here the same `-t` ends the
  picture, and with the slack a layer's frame that starts exactly at the main input's end (31
  NTSC frames under a longer layer on the same grid) came through on a 1/60000 and a 1/90000
  time base: 32 frames for 31 (FFmpeg 6.1.1; on 1/30000 the slack rounds away). At the
  microsecond the frame stays out. What does change: a frame that starts in the last half
  millisecond before the stated end, which a `-t` rounded down left out and one rounded up always
  let in, is written. `overlay.py --video` over a main input whose sound outlasts its last frame
  by 8 microseconds writes the layer's next frame, as it already did when the sound outlasted it
  by a millisecond.
- **A silence that is not a whole millisecond is counted in samples.** `pad.py --start/--end`
  and `freeze.py --hold` (at the clip's end and at its first frame) wrote `adelay=<ms>` and
  `apad=pad_dur={:.3f}`: 0.23425 s of silence was 11232 samples for 11244. `silence_filter(rate,
  lead, tail)` writes `aformat=sample_rates=R,adelay=NS:all=1,apad=pad_len=N` when an amount is
  between two milliseconds (the `aformat` pins the rate the count is in, as in
  `conform_filter()`; a part of 0 is left out), and the old text when both are whole
  milliseconds, so those commands are the ones they were. One exception, a defect of its own: the
  millisecond was `int(seconds * 1000)`, which cuts 1.001 to 1000 (741 of the whole-millisecond
  values up to 100 s), and is `round()` now. `freeze.py --at T` in the middle of a clip already
  pads by the held frames' length to the microsecond and is unchanged. After 3.8.11 the silence
  *ahead* of a clip (`pad.py --start`, `freeze.py --at 0`) is the length of the frames `tpad` puts
  ahead of its picture, not the amount asked ("After 3.8.11").
- **The picture's `tpad` keeps its millisecond.** `tpad=start_duration/stop_duration={:.3f}`
  becomes a whole number of frames, so the text only matters when the amount is within half a
  millisecond of a half-frame boundary (`--end 0.0504` at 29.97 fps: 1 frame from "0.050", 2
  from the amount), where both counts are half a frame from what was asked. Not changed.
  Code: `decision.length_output_t()`, `decision.silence_filter()`. Test:
  `test_a_length_or_a_silence_between_two_milliseconds_is_written_to_the_sample`.

## After 3.8.3 — the millisecond in fit.py, broll.py and sync.py, and where it changes nothing (follow-ups of #470)

- **`fit.py --method trim` ends its sound on the output's `-t`, written to the sample.** It was
  `-t {:.3f}`: `--duration 1.23425` on a 48 kHz source that runs on wrote 59232 samples for 59244,
  `--duration 1.2346` wrote 59280 for 59261, and `--duration 1.2343` at 44.1 kHz 54419 for 54433.
  It is `length_output_t(target, rate, runs_on=True)` now, the rate the kept track's
  (`--audio-stream`). `--method speed` takes the same text only when the change is too small to
  retime (a factor within 1e-4 of 1, where no `atempo` is added and the source's sound runs on:
  3 s to `--duration 2.9999` wrote 144000 for 143995). Not covered: a retimed track keeps
  `-t {:.3f}`. Its sound ended 13 to 62 ms before the target in every case measured (58368
  samples for a target of 59244, 3 s to 1.23425 s; FFmpeg 6.1.1), so the millisecond cuts nothing
  there; that shortfall is `atempo`'s and is not addressed here, and `render.py` hands a speed
  stage's length to `fit.py` as `{:.3f}` on that path. A whole millisecond, a source without
  sound and a dry run's pending input write the command they did. After 3.8.11 a retimed track is
  conformed to the target's samples ("After 3.8.11").
- **The same `-t` bounds fit.py's picture.** With sound, a trim to 37 frames of a 30000/1001
  source (`--duration 1.2345666`) wrote 38 under `-t 1.235` and writes 37 under `-t 1.234567`.
  Without sound there is no rate, the millisecond stays, and that trim still writes 38 frames:
  seen, measured and not changed here (counted in frames after 3.8.11).
- **`broll.py` delays a cutaway's sound by `--at` to the sample.** It was
  `adelay={int(at * 1000)}|...`: `--at 1.001` started the sound at sample 48000 for 48048
  (`int(1.001 * 1000)` is 1000), `--at 1.2346` at 59232 for 59261 and `--at 1.23425` at 59232
  for 59244.
  An `--at` between two milliseconds is `silence_filter(MIX_RATE, lead=at)` now (`adelay=NS:all=1`
  at the mix's 48 kHz); a whole millisecond keeps `adelay=MS|MS`, rounded. The mix's rate is fixed
  and `--at` is the caller's, so a plan for a pending A-roll writes the delay the run will.
  Not covered: the cutaway's picture keeps its millisecond text (`trim=start={:.3f}:
  duration={:.3f}`, `setpts=PTS-STARTPTS+{:.3f}/TB`, the overlay's
  `enable='between(t,{:.3f},{:.3f})'`). At 30000/1001 with `--at 1.2345666 --from 1.2345666
  --duration 1.0343666` (frames 37, 37 and 31) the cutaway is on output frames 38-67 showing its
  frames 39-68, for 37-67 showing 37-67: a frame time whose millisecond rounds up is past the
  frame. That is a choice of frames, cured by bounds half a frame early as in `av_trim()`, and
  it changes the whole-millisecond commands too; it is left for its own change. The
  `--audio b` gate (`volume=0:enable='between(t,...)'`) is not limited by its text either way:
  FFmpeg evaluates it once per audio frame, and a window of samples 48000-95999 was muted over
  48128-96255. Both are changed after 3.8.11, and the sound's delay with them ("After 3.8.11").
- **`sync.py --replace-audio` delays the second file by the offset it measured, to the sample.**
  At the default `--fine-ms 1` and without `--fix-drift` the offset is a whole millisecond (8
  samples of the 8 kHz the measurement is made at) and the command is the one it was.
  `--fix-drift` adds the measured drift's share to the offset, which is then kept to a tenth of a
  millisecond (0.234 s can become 0.2339 s): that offset is written in samples as well, where it
  was `adelay=234`. With `--fine-ms 0.25` an offset of
  0.2343 s was written as `adelay=234` (the sound started at sample 11232, 11246 now, 11244 in
  the fixture), and one of 0.2345 s as 234 as well (`int(round(234.5))`; 11232, 11256 now, 11261
  in the fixture). Not covered: `--trim-second` still delays by the millisecond, because its
  `-af` reaches every audio track the second file has and the `aformat` that pins the rate of
  the count would resample a track at another rate; and `multicam.py`'s `adelay`, whose offsets
  are whole milliseconds (its step is fixed at 1 ms) except under `--fix-drift`, which was not
  measured and is not changed. After 3.8.11 `--trim-second` delays to the sample: the reason given
  here does not hold, its command writes one audio track ("After 3.8.11").
- **Where the millisecond changes nothing (measured, left as it was).** `join.py`'s
  `anullsrc -t {:.3f}` for a part without sound is padded and trimmed to that part's sample
  count like every other part (`apad=whole_len=N,atrim=end_sample=N`), and silence padded with
  silence is the same silence: two 37-frame parts at 30000/1001 came out as 94494 samples for 59
  frames (a 0.5 s fade, join.py's default until #681) under `-t 1.235`, and a 31-frame part ahead of a 37-frame one
  as 84885 samples for 53 frames under `-t 1.034`. `insert.py` and `background.py` have no
  sound, and their `-t` is applied in the 1/fps time base of the picture they generate, where
  FFmpeg rounds it to the nearest frame:
  at 30 fps 1.01 s is 30 frames and 1.02 s is 31, two frames (0.066667 s, written "0.067") are
  2, and 37 frames at 29.97 ("1.235") are 37. The text only decides within half a millisecond of
  a half-frame boundary (1.0166 s at 30 fps: 31 frames from "1.017", 30.498 asked), the case the
  3.8.1 section leaves to `tpad`. `grid.py`'s `trim=duration={:.3f}` and
  `tpad=stop_duration={:.3f}` sit behind its `fps` filter in the same time base (37 frames for
  1.234567 s at 29.97 and at 30 fps, 31 for 1.034367 s). `export.py`'s `-t` is a platform maximum
  from the table, whole seconds. `broll.py`'s own `-t {:.3f}` with `--audio a` ends a
  stream-copied track, whose packets are kept whole (59244 of 59244 samples of PCM).
  All of it on FFmpeg 6.1.1, the only one measured. Test:
  `test_a_length_or_a_silence_between_two_milliseconds_is_written_to_the_sample`.
