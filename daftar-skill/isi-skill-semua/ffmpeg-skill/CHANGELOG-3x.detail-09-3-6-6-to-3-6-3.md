# Changelog 3.x detail 09: 3.6.6 to 3.6.3

Full release notes for ffmpeg-skill 3.6.6 to 3.6.3. `CHANGELOG-3x.md` is the index; open this file when you need what a specific release in this range changed, or why. Claims about defaults, tool counts and current behaviour are as of the release that states them; a later release in the index may supersede them.

## 3.6.6

_Automated release: version and notes generated from pull requests merged since 3.6.5._

### Fixed

- **A tool writes the picture and the sound it measured, on a file with two of either** (A110,
  A118, A128, A258). Where a command had no `-map`, FFmpeg's default selection chose the largest
  picture and the track with the default disposition or the most channels, while every
  measurement and check was taken from what `probe()` describes: the first picture that is not a
  cover (`V:0`) and the first audio track (`a:0`). `loudness.py` measured track 1 and applied that
  gain to track 0 (a -16 LUFS target came out more than 10 LU short); `export.py` exported a different track
  depending on whether the source had a subtitle stream; `cut.py` and `crop.py` wrote the larger
  picture they never probed (`crop.py`'s rectangle was checked against the other one);
  `stabilize.py` analysed and wrote it too. `audio.py --mono` read the channel count of track 0
  for the `--audio-stream` track, so a stereo track came out stereo and a mono one lost 6 dB.
  `_common.probe.probed_maps()` now maps those streams, and the shared measurements
  (`decode_pcm_mono`, `decode_gray_frames`, `measured_level_dbfs`, `detect_silences`,
  `detect_scenes`, `analyze_levels`) read them, as do `check.py`'s loudness row, `cropdetect.py`,
  `look.py`, `scenes.py --sheet`, `silence.py`'s cut levels and `sync.py`'s output. A file with
  one picture and one sound builds the same `cut.py` stream copy as before; with several, the copy
  maps the first subtitle stream where the container holds it as it is and reports it dropped
  (`dropped_non_av_streams`) where it does not.
- fix: map the picture and sound probe() describes on every tool (#484)

## 3.6.5

_Automated release: version and notes generated from pull requests merged since 3.6.4._

### Fixed

- **Caller text and JSON files are read one way, and odd input is read as ffmpeg reads it or
  refused as `kind: input`** (#457, #465: A262, A269, A73, A19, A268, A16, A15, A270, A66, A12,
  A20, A14, A13, A18, A17). Text files go through one reader that drops a UTF-8 BOM and ends every
  line at `\n` (`\r\r\n` is one line end): `metadata.py --chapters`, `silence.py
  --filler-words` and `--words` and `join.py --list` no longer keep the BOM in their first entry
  (join's `--list` is also refused as input, not a traceback, when it is not UTF-8). SRT cues are
  grouped by timing line: an SRT with no blank lines between cues, `\r\r\n` line ends, position
  fields (`X1:.. Y1:..`) or a second `-->` reads as ffmpeg's SRT demuxer reads it, and a cue line of
  only spaces no longer splits the SRT `write_srt()` writes. `caption.py --text` splits a line at
  `\n` only (not U+2028 or U+0085), and reads `3 to 5 apples` as text: with `to` both sides must be
  clock times (`0:03 to 0:05`); `0-1 Hello` still reads bare seconds. JSON files a caller names
  (render projects and plans, batch recipes and their project, brand files, `--words`, `cut.py
  --snap-source`) nested too
  deep, or of the wrong type where the run reads them (`clips[].speed`, `audio.stems`,
  `export.preset`; a plan's `inputs`, `unbound_inputs`, `verify`, `commands`, `cwd`; a recipe's `glob`, `project`,
  `output_dir`, `suffix`, `ext`, `clip_key`, an absolute glob or a step that is not a list; a brand
  that is not an object or whose `caption`/`styles.caption` is not one), are refused as
  `kind: input`; a plan gets the new `error.reason` `plan_field_invalid`. In a whisper word-timing
  JSON, a segment of the wrong shape (a string or a list) contributes no word timings, as the
  reader's docstring says, while valid words elsewhere in the file are still read;
  `silence.py --words` refuses a file only when no valid word is left. `caption.py --ass`
  with `--offset` refuses a file that is not UTF-8 on the real run as the dry run does.
- fix: one reader for caller text and JSON files; SRT cues keyed on timing lines (#483)
- test(join): cut, crop and join of three H.264 + AAC parts keeps every frame (#482)
- test(join): short H.264 + AAC MP4 clips keep their frames (#481)

## 3.6.4

_Automated release: version and notes generated from pull requests merged since 3.6.3._

### Fixed

- **A file put at the output path during a run is no longer replaced where the tool replaces it
  after a check** (#470). Whether an existing
  target may be replaced was decided at the output check, before the encode, and the replace
  after it did not look again: a file another process saved there meanwhile (over a file
  `batch.py --watch` had delivered, or at a path that was empty) was replaced. `run()`,
  `place_output()` and the files export.py and silence.py replace themselves (the fill beside a
  key, `--normalize`, `--timemap`) now compare the target's identity under the output lock right
  before the replace and refuse a changed or new file (`kind: input`, `reason: output_exists`),
  removing the new output's temp. A fill and its key are both checked before either is replaced,
  and the fill is put back if the key's replace then fails; a symlink created at an absent
  target, or a directory link switched on the way to it, counts as a different file.
  `--overwrite` still replaces whatever is at the path. Not covered: a process that ignores the
  lock file and writes the target in the instant between the last comparison and the replace; a
  target that did not exist, created between that comparison and ffmpeg opening it (ffmpeg
  writes it directly); and side files written with a plain open (subtitles, EDL, chapter lists),
  which are not compared again.

- **`sequence.py` keeps every frame on its frame grid in a long sequence** (#474). Each image was
  written to the concat list as `duration 0.033333` at 30 fps, 3.3e-7 s short of 1/30, and the
  demuxer adds the durations up: after about 50,000 frames (28 minutes) the running total was half a
  frame behind and a frame could be dropped or repeated; 29.97 and 23.976 drifted the same way.
  Each duration is now the difference of two frame positions at the exact rate, each rounded once
  to the microsecond, so the total stays within half a microsecond of the frame's time. `--fps 29.97`
  and `23.976` are read as 30000/1001 and 24000/1001, as the other tools read them, and the output
  is tagged at that rate. Each image is also read at that rate (`option framerate` per concat
  entry), not the image demuxer's default 25: two images could land on one input timestamp (at
  29.97 frames 3 and 4; at 120 fps a third of them) and the fps filter repeated one and dropped the
  other, with the frame count still right. Test:
  `test_sequence_keeps_every_picture_in_order_at_a_high_rate`.

### Changed

- **A version that was tagged but never reached npm can be finished from CI** (#448). A release
  whose npm publish failed kept its tag, and a re-run skipped the publish because the tag existed;
  the only way out was a hand publish with no provenance. `release.yml` now takes a
  `workflow_dispatch` with a `version`; dispatched on the tag
  (`gh workflow run release.yml --ref vX.Y.Z -f version=X.Y.Z`), its `recover` job checks out the
  tag, refuses a malformed version, a missing tag, a run on another commit and a version npm
  already has, and publishes with `--provenance` under `latest` when the version is above every
  stable version on npm and `backport` otherwise (`.github/scripts/recover_release.py`). It then
  publishes the `plugin` branch when it has no commit for that version and its tip is older (a
  backport leaves a newer branch alone), and the MCP Registry entry when it is missing (never for a
  backport). A tag cut before this job existed (every tag up to v3.6.3) has no `recover` job at its
  commit, so dispatching on it cannot recover that version. Test:
  `test_release_recovery_publishes_only_a_tagged_version_npm_lacks`.
- fix: recheck outputs under the lock, sequence frame grid, release recovery dispatch (#480)

## 3.6.3

_Automated release: version and notes generated from pull requests merged since 3.6.2._

### Fixed

- **`join.py` cuts every clip to whole frames and its sound to whole samples** (#455). Each clip
  was trimmed to its length in milliseconds (`trim=duration=0.167` for 5 frames at 30 fps), and the
  next clip started after it: 60 five-frame clips had one-frame holes from about 8 s. The picture
  is now cut with `trim=end_frame`, the sound with `atrim=end_sample` at the samples those frames
  last (counted from the running total, so the sound stays within a sample of the picture), at the
  first clip's exact rate (30000/1001, where the fps filter used to run at 29.97). The result
  reports `frame_rate`, `clip_frames` and `transition_frames`.
- **A `join.py` transition starts on its frame** (#468). The xfade offset was written to the
  millisecond, and xfade starts on the first frame at or after it: 2.566667 s written 2.567
  started the fade a frame late (138 frames where 137 were due). Offsets are now frames of the
  output rate, written rounded down to the microsecond, the transition is a whole number of frames
  (at least one: `--duration 0` with a transition built `acrossfade=ns=0`, which FFmpeg refuses)
  and each acrossfade overlaps the samples of those frames, taken from the output's rounded frame
  positions so the sound never runs a sample longer per transition.
- **`join.py` reads a short clip without a last-frame duration at its own rate** (#475). FFmpeg 7.1
  read a 5-frame MOV that stores no duration for its last frame as 0.1333 s at 37.5 fps; join.py
  ran the whole join at that rate and held every clip to its 0.1667 s sound, 7 frames each (60
  clips: 418 frames for 300). The clip's declared `r_frame_rate` is used when the average is short
  by exactly the last frame, and its picture counts every frame it holds.
- **A slow `latest` on npm no longer stops the MCP Registry publish.** The release job waited five
  minutes for npm's `latest` to read the new version and then failed, which skipped every later
  step: 3.6.2 was on npm but not on the MCP Registry until the job was re-run. It now waits for
  npm to have the version (that is what the registry steps need), runs the registry steps, and
  only then fails the job if `latest` is still behind after ten minutes.
- fix(join): whole-frame clip lengths and frame-exact xfade offsets; release waits for the npm version, not for latest (#473)

