# Changelog 4.x detail 05: 4.10.0 to 4.4.2

Full release notes for ffmpeg-skill 4.10.0 to 4.4.2. `CHANGELOG-4x.md` is the index; open this file when you need what a specific release in this range changed, or why. Claims about defaults, tool counts and current behaviour are as of the release that states them; a later release in the index may supersede them. 4.8.0 is kept in full in `CHANGELOG.md` and only pointed to here.

## 4.10.0

_Automated release: version and notes generated from pull requests merged since 4.9.0._

### Added

- **A stream copy is verified against the span its keyframes allow, and says where it landed** (#620, the owner's decision of 2026-11-26 as a freeze exception).
  `cut.py` reports `snapped_segments` (`[[in, out], ...]`, read against `requested_start`/`requested_end`/`requested_segments`),
  holds the written length to the sum of those spans (the step `copy_span`: one frame plus the source's reorder depth per part,
  instead of `--tolerance`; a miss is `verified: false`), and adds the warning `copy_drift_large` when a copy's in or out
  sits more than 0.25 s from the request, naming `--accurate`. `docs/contract.md` states what a post-export mismatch does, tool by tool.
- feat: a copy cut is verified against its keyframe-snapped span (#620) (#746)

## 4.9.0

_Automated release: version and notes generated from pull requests merged since 4.8.4._

### Added

- **`caption.py`, `overlay.py` and `graphics.py` report where what they drew landed: `placement`** (#547).
  `{measured, x, y, width, height, frame_width, frame_height, touches_edge, samples}`, measured by rendering the run's own
  filter graph over a black and a white frame of the written size; a caption is the union of its cues (sampled at each
  cue's middle), a graphics template the union of four instants of its span. `touches_edge` names the frame edges the
  box reaches, so a caption that runs off the frame says so. A measured box removes `rendered_placement` from
  `unverified` (`legibility` stays); `render.py` keeps it.
- feat: caption, overlay and graphics report the measured box of what they drew (#547) (#745)

## 4.8.4

_Automated release: version and notes generated from pull requests merged since 4.8.3._

### Fixed

- An `.mxf` output of a re-encode (`cut.py --accurate`/`--smart`, fit, color, audio, export and the rest) is refused
  before ffmpeg runs, as `.webm` is, with `kind: input`, `reason: output_container_codecs` and a hint to `.mov` or `.mkv`. It
  failed after the encode started with "Codec 'aac' is not supported by the bitstream filter 'pcm_rechunk'" (#736).

### Changed

- A change to the changelog is a file under `changelog.d/` instead of lines under `## Unreleased`, so two open PRs no longer conflict in `CHANGELOG.md`; the release folds the fragments into the new version's section (#678).
- fix: an .mxf output of a re-encode is refused before ffmpeg runs (#736) (#744)
- chore: changelog fragments instead of editing ## Unreleased (#678), and the README says the crop window is fixed (#570) (#742)

## 4.8.3

_Automated release: version and notes generated from pull requests merged since 4.8.2._

### Fixed

- A stream-copy `cut` of an MXF keeps its start timecode: the copy's keyframe was read 3/23 s early (0.96 s for
  `--start 1.5`, where FFmpeg lands on 1.44 s), so the label was withheld and `source_carry` listed it as dropped (#696).
- fix: a stream-copy cut of an MXF keeps its start timecode (#696) (#739)

## 4.8.2

_Automated release: version and notes generated from pull requests merged since 4.8.1._

### Fixed

- A 10-bit (or deeper) source written as 8-bit now says so in the result's `notes`, for every tool,
  measured on the written file (#696). A stream copy that keeps the depth, and an 8-bit source, say nothing.
- fix: a deeper picture written as 8-bit says so in the result (#696) (#737)

## 4.8.1

_Automated release: version and notes generated from pull requests merged since 4.8.0._

- fix(fit): advise on flagged interlaced input (#730)
- chore: one file per defect-ledger entry, so two open fixes never conflict (#678) (#735)

## 4.8.0

Kept in full in `CHANGELOG.md`.

## 4.7.1

_Automated release: version and notes generated from pull requests merged since 4.7.0._

- fix: isolate per-test output directories under tests/out (#685) (#707)

## 4.7.0

_Automated release: version and notes generated from pull requests merged since 4.6.5._

### Added

- **`audio.py --track FILE`: several audio tracks in one file, each with a name and a language (#420).**
  The input's own sound (`--audio-stream`) and the first audio stream of each `--track` become one audio
  stream apiece after the picture (stream-copied; an audio input writes none), in `.mov`, `.mkv` or `.mp4`.
  Each is written as it is: its own channel layout, rate and length (nothing mixed, resampled, padded or
  trimmed), as 24-bit PCM in `.mov` and `.mkv` and AAC in `.mp4`. `--track-name NAME` (also `--track-title`)
  and `--track-lang CODE` (also `--track-language`) are repeated in track order, the input's sound first;
  a language is an ISO 639-2 code of three lowercase letters. The result's `tracks` lists
  `{index, file, title, language, channels, duration}` read back from the file, a `track_tags` step
  checks the names and languages against it (`.mov` keeps only the languages QuickTime has a code for,
  and says so by failing the step), and a track longer than the picture is kept whole with a
  `track_longer_than_picture` warning. Refused, with `error.reason`: an output that is not
  `.mov`, `.mkv` or `.mp4` (`track_container`; a WAV holds one stream, and FFmpeg's MXF muxer stores no
  names or languages and cuts every track to the shortest), a flag that changes the sound
  (`track_rebuilds_sound`), more titles or languages than tracks (`track_labels`) and a language that is
  not three letters (`track_language`). A BWF or multitrack WAV with a start timecode is not written.
- feat: audio.py --track adds named, language-tagged audio tracks (#420) (#714)

## 4.6.5

_Automated release: version and notes generated from pull requests merged since 4.6.4._

### Fixed

- **The mixing tools get #711's relabel too.** `grid.py`, `join.py`, `multicam.py`, `broll.py` and
  `overlay.py` build each source's BT.709 conversion through their own helper, which 4.6.4's fix did not
  reach. On FFmpeg 9 an HDR source in them could still be written with a bt709 stream under bt2020/PQ
  container tags. One helper is now the BT.709 line's filter for every tool.

### Added

- **A guard for the colour class** (`test_guards.ColorGuard`, three ledger entries). Every tool that writes
  video runs on an HDR RGB source, and any output whose tags mix SDR and HDR fails it.
- fix: the mixing tools' BT.709 chains get the FFmpeg 9 relabel, and the colour class has a guard (#711) (#713)

## 4.6.4

_Automated release: version and notes generated from pull requests merged since 4.6.3._

### Fixed

- **On FFmpeg 9 a BT.709 preset over an HDR source wrote conflicting tags (#711).** The encoder's VUI
  said bt709 and the mp4/mov `colr` box said bt2020/smpte2084, because FFmpeg 9 takes the container's
  colour from the frames. The line now relabels the frames' primaries and transfer (`setparams`, no
  pixel changes), so both say bt709. FFmpeg 6.1 to 8 wrote bt709 already and are unchanged.
- fix: a BT.709 line's container tags agree with its stream on FFmpeg 9 (#711) (#712)

## 4.6.3

_Automated release: version and notes generated from pull requests merged since 4.6.2._

### Fixed

- **An HDR or BT.2020 RGB source is converted with the matrix its line is tagged with, and a 10-bit master keeps
  its HDR tags (#559).** `export.py --preset youtube` (and the other 8-bit presets, and `grid.py`) tag BT.709 and
  made such a source's YUV with FFmpeg's BT.601 default: the red C03028 read CE3E26 by its bt709 tag; it is now
  converted with the BT.709 matrix and reads C02E27 (the primaries and transfer are still not converted, and the
  `colour_not_converted` warning still says so). `--preset prores`, `dnxhr-*`, `prores4444`, `prores4444xq`,
  `vp9-alpha` and `graphics.py` / `overlay.py` `--keep-alpha` wrote no colour tag for it (ffprobe:
  unknown/unknown/unknown; the 8-bit DNxHR lines said bt709 over BT.601 pixels): they now carry the source's
  primaries and transfer and bt2020nc, the matrix the picture was converted with, as a YUV source does.
- fix: an HDR RGB source is converted with the matrix its line is tagged with, and a 10-bit line keeps its HDR tags (#559) (#708)

## 4.6.2

_Automated release: version and notes generated from pull requests merged since 4.6.1._
### Changed

- **Tools start faster (#679).** The FCPXML writer imports `xml.sax.saxutils`, which pulls in
  `urllib.request`, `http.client` and `ssl`, only when it writes, instead of every tool importing it at
  start-up. No tool's output changes. `cut.py --help`, median of 31 interleaved runs: 119 ms -> 83 ms.
  Importing the transcription and text-layout modules on first use saved 3 to 4 ms more and made
  `mock.patch` of a re-exported name leave the patch in place on exit, so it was left out. No probe
  cache: a run probes each input once.
- fix: audio.py --duck lifted at a random point and differed per run (#671) (#705)
- test: a killed command reports what its processes were doing (#533) (#704)

## 4.6.1

_Automated release: version and notes generated from pull requests merged since 4.6.0._

### Changed

- **Tools start faster (#679).** The FCPXML writer imports `xml.sax.saxutils`, which pulls in
  `urllib.request`, `http.client` and `ssl`, only when it writes, instead of every tool importing it at
  start-up. No tool's output changes. `cut.py --help`, median of 31 interleaved runs: 119 ms -> 83 ms.
  Importing the transcription and text-layout modules on first use saved 3 to 4 ms more and made
  `mock.patch` of a re-exported name leave the patch in place on exit, so it was left out. No probe
  cache: a run probes each input once.
- refactor: only the FCPXML writer imports the xml chain (#679) (#703)

## 4.6.0

_Automated release: version and notes generated from pull requests merged since 4.5.3._

### Added

- **`join.py --audio-lead S` (J-cut) and `--audio-lag S` (L-cut) (#675).** With `--transition none`,
  the next clip's sound starts S seconds before its picture (lead), or the previous clip's sound runs
  S seconds past the picture change (lag), at every boundary. Sync is kept, so each boundary costs S
  seconds of a clip: two clips of 8 s and 6 s with S = 0.5 join to 13.5 s. S is whole frames of the
  output rate; the result carries `audio_lead_seconds` / `audio_lag_seconds` and `expected_duration`
  is the shortened length. Refused, with `error.reason`: with a transition, with `--copy`, both
  flags together, and S under a frame or not shorter than a clip. SKILL.md routes "J-cut", "L-cut",
  "cutaway", "cut-in", "reaction cut", "insert" and "smash cut" to their tools;
  `references/requests.md` has the full table of editors' names.
- feat: J-cut and L-cut in join.py (#675) (#701)

## 4.5.3

_Automated release: version and notes generated from pull requests merged since 4.5.2._

### Fixed

- **`cut.py --segments`, `cut.py --remove` and `silence.py` move the chapters with the ranges they
  keep (#696).** A join of several ranges kept the source's chapters at the source's times, past
  the output's end. Found by the new time guard, not by a report.
- **Any tool that changes the length and leaves chapters behind now says so (#696).** The common
  result writer warns `chapters_not_retimed` when an output of another length carries chapters and
  its tool declared no time map.

### Added

- **Every class of defect fixed three times has a guard that runs every tool (#698).**
  `tests/test_guards.py` runs all the tools (the multi-input ones included) on a 16:9, 5.1,
  chaptered, subtitled clip with stdin left open, and fails on: chapters left at the source's
  times (time), a lost channel or a picture mostly bars or cropped away with nothing said
  (claim), a dry run that reports a measurement, or a record that judges a file it does not name
  (not_measured), the sound before the picture or a result whose first line is not `wrote`
  (surface), a tool that waits on an open stdin (automation). Each was checked by putting the old
  defect back. `docs/defect-guards.json` lists them, and `revert_proof.py` refuses a fix of a
  class with three ledger entries and no guard, so the next class that keeps coming back gets
  one before its fourth fix.
- fix: every class of defect fixed three times has a guard that runs every tool (#700)

## 4.5.2

_Automated release: version and notes generated from pull requests merged since 4.5.1._

### Fixed

- **A crop that keeps less than half of the picture is said (#688).** `fit.py`, `export.py` and
  `join.py` with `--fit crop` into a frame of the other shape (a 16:9 clip into 9:16 keeps 32%)
  now warn `picture_mostly_cropped` with the fraction kept, as a pad that leaves the picture small
  has since 4.3.4. The file is unchanged.
- **Chapters follow a change of time (#696).** `pad.py --start`, `reverse.py`, `speedramp.py`,
  `freeze.py` and `fit.py --method speed|trim` left a source's chapters at the source's times;
  they are now moved, mirrored or scaled with the picture, clipped to the output, and a chapter
  left with no length is dropped. MP4 and MOV still start their first chapter at 0 (the
  container's chapter track has no gap); Matroska keeps the exact times.
- fix: a crop that keeps less than half of the picture is said, and chapters follow a change of time (#697)

## 4.5.1

_Automated release: version and notes generated from pull requests merged since 4.5.0._

### Fixed

- **A forced frame rate relabels the start timecode in every tool that takes `--fps` (#470).**
  `proxy.py`, `denoise.py`, `crop.py`, `redact.py`, `straighten.py` and `sphere.py --fps 50` on a
  25 fps source starting 01:00:00:12 kept 01:00:00:12; it is 01:00:00:24 at 50 now, as `fit.py`
  already wrote.
- **`audio.py` keeps the picture as the first stream (#470).** With the picture kept (`--voice`,
  `--music`, `--replace`, ...) the sound was stream 0.
- **`broll.py --audio b|mix` keeps a 5.1 A-roll in 5.1 (#470).** It was folded to stereo with
  `verified: true`. Mono and stereo A-rolls are mixed in stereo as before.
- fix: a forced frame rate relabels the timecode, audio.py keeps the picture first, broll keeps 5.1 (#695)

## 4.5.0

_Automated release: version and notes generated from pull requests merged since 4.4.2._

### Added

- **`wrote`: the first line of a result says what was written and where it misses.** Every tool
  that writes a media file now puts one line first in its `--json` document:
  `"wrote": "7.620 s (ASKED 7.500 s: 0.120 s longer), 1920x1080, 24.0 fps, picture and sound"`.
  A stream-copied cut that lands on a keyframe said `verified: true` with the miss in
  `duration_error_ms` further down, and a caller that read the top reported the cut as exact.
- feat: the first line of a result says what was written and where it misses (#693)

## 4.4.2

_Automated release: version and notes generated from pull requests merged since 4.4.1._

### Fixed

- **`font_used.substituted` is `null` where no face was established (#663).** `caption.py
  --fonts-dir` with no face of the asked name, `--ass`, and a family looked up by name reported
  `file: null` beside `substituted: false`, which reads as "not substituted". It is `null` there
  now: `false` means the file is the asked family, `true` that it is another.
- fix: font_used.substituted is null where no face was established (#674)
