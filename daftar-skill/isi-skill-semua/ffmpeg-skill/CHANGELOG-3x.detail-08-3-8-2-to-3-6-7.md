# Changelog 3.x detail 08: 3.8.2 to 3.6.7

Full release notes for ffmpeg-skill 3.8.2 to 3.6.7. `CHANGELOG-3x.md` is the index; open this file when you need what a specific release in this range changed, or why. Claims about defaults, tool counts and current behaviour are as of the release that states them; a later release in the index may supersede them.

## 3.8.2

_Automated release: version and notes generated from pull requests merged since 3.8.1._

### Fixed

- **`--keep-alpha` on an RGB source wrote BT.601 YUV with no colour tag** (#496). A qtrle or
  PNG-in-`.mov` clip written to ProRes 4444 or VP9 by `color.py --correct --keep-alpha`,
  `graphics.py --keep-alpha` or `overlay.py --keep-alpha` held BT.601 samples and, on FFmpeg 6.1, no
  tag, so a player read a 1280x720 master as BT.709 and showed 30C050 as 26AB4D. `--correct`'s RGB
  stage pinned bt601 on both legs, which cancel for a YUV source; an RGB source meets no matrix on
  the way in, so the way out was the one real conversion, and the alpha line converts nothing in
  front of it as the H.264 line does. Such a line is now BT.709 YUV and tagged BT.709 (`--lut`, whose
  samples already were BT.709, gets the tag; `--lut-strength 0` gets the conversion), and RGB layers
  drawn on it are converted to match. Found by the sweep, the same conversion left to FFmpeg's
  BT.601 default: `color.py --lut --keep-alpha --alpha-codec qtrle|png` of an RGB source did not
  return the source's RGB under an identity LUT (30C050 written as 3CD753); `color.py --keep-alpha
  --alpha-codec qtrle|png` of a BT.709-tagged source read its graded YUV as BT.601 (the same
  3CD753); `--alpha-mode premultiplied` on a ProRes 4444/VP9 line of a BT.709 picture shifted
  opaque colour the same way; an RGB `overlay.py --video` layer on a BT.709 alpha line was BT.601
  (pure red read FF1800; with `--chromakey` it is keyed first, in the BT.601 the key is computed in). Commands for a YUV source are unchanged except in those three cases, each
  on a BT.709-tagged source. An untagged YUV source is unchanged everywhere, and
  an RGB source that probes HDR or BT.2020 is not converted to BT.709: FFmpeg's own conversion makes
  its YUV line, as before.
  The grade of an RGB source names no matrix on its way in to RGB (with one, FFmpeg 7.1 wrote
  BT.601 samples on the ProRes 4444/VP9 line).
- fix(color): an RGB source's YUV alpha line is BT.709 and tagged so (#498)

## 3.8.1

_Automated release: version and notes generated from pull requests merged since 3.8.0._

### Fixed

- **An input that states no length is refused, not read as 0 s long** (#491). A Matroska written
  to a pipe has no duration in its container or its streams (`probe.py` reports `duration: null`).
  `reverse.py`, `grid.py` and `broll.py` ended in a traceback with no JSON document; `fit.py`
  refused a "speed factor 0.00x", `freeze.py` and `speedramp.py` a clip of `0..0.000`,
  `silence.py` "nothing would be kept"; `join.py` joined the clip as 0.04 s and `fit.py --method
  trim`, `scenes.py` and `metadata.py --auto-chapters` completed on a length of 0. The tools that
  compute with the length (`fit --duration`, `freeze`, `speedramp`, `reverse`, `loop`, `silence`,
  `scenes`, `look`'s sheet, `graphics` without `--end`, `metadata` chapters, `export --max-mb`,
  `join`, `grid`, `broll`, `multicam`'s reference, `--fix-drift`) read it through one helper,
  `input_length()`, which refuses as `kind: input` ("the length of FILE could not be read") with
  the hint to remux (`export.py INPUT --preset copy`). A tool that does not need the length runs
  on the file as before.
- **`grid.py`, `broll.py` and `multicam.py` end their sound to the sample** (#493). They trimmed
  it with `atrim=duration={:.3f}` / `atrim=0:{:.3f}` and the output's `-t {:.3f}`, to the
  millisecond, so a length of 59244 samples (48 kHz) was written as 59232. They share
  `audio.py`'s conform now (`conform_to_length()` in `_common`: `apad=whole_len=N,
  atrim=end_sample=N` at a pinned rate, then a trim on the timestamp so sound that starts late
  still ends with the picture); `audio.py`'s own filter strings are unchanged. The sound is
  padded with silence when it ends before the picture, and `grid.py` conforms every
  `--audio-from` track, not only a padded one. A dry run's pending input keeps the old filter.
  An MP4's stated stream duration is still a whole millisecond (its edit list is in 1/1000 s);
  the track holds the samples.
- fix: an input that states no length is refused, not read as 0 s; grid, broll and multicam end their sound to the sample (#497)

## 3.8.0

_Automated release: version and notes generated from pull requests merged since 3.7.0._

### Changed

- **`check.py --platform`: the duration and file-size rows are guidance, not requirements** (#485).
  **This changes exit codes:** a file longer or larger than the platform table's limit was FAIL and
  made `check.py` exit 1; it is now WARN and, when nothing else fails, `check.py` exits 0 with
  `ok: true`. A length that could not be measured under a table limit (FAIL since 3.6.7) and a
  size that could not be read are WARN `could not measure` too. Upload limits change often and
  are owned by whoever uploads; the table's numbers (`scripts/_platforms.py`, dated
  `UPLOAD_LIMITS_AS_OF`) are known to differ from the platforms' current ones. Every row gains
  `basis`: `guidance` for these two rows under a table limit, `requirement` for the rest, and the
  WARN's `reason` says the limit is the table's as of its date and that the uploader checks the
  current one. A limit the caller states with `--max-duration` or `--max-mb` is still FAIL, and the
  encoding rows (codec, aspect, resolution, fps, pixel format, colour, loudness, true peak) are
  unchanged. `render.py`'s check stage and plan check step follow: an over-length delivery no
  longer fails the run on that row alone. `export.py` still trims to the table's maximum unless
  `--allow-long`, and its `notes` line now says the limit is the table's.
- feat(check): a platform's length and file-size limits are guidance (WARN), not a requirement (#495)

Closes: #485

## 3.7.0

_Automated release: version and notes generated from pull requests merged since 3.6.7._

### Added

- **`audio.py --tempo FACTOR` and `--length-samples N`** (#486). `--tempo` changes the tempo of
  the main track and keeps its pitch, with `atempo` stages of 0.5–2.0 chained for a factor outside
  that range (0.1–10); `--length-samples` pads with silence or trims the track to N samples per
  channel before it is encoded, and a `length_samples` verification step decodes the written track
  and counts them: the count must be N for a lossless output (PCM, FLAC, ALAC) and within one
  codec frame of N for a lossy one, whose encoder pads to whole frames. With
  `--length-samples`, an Opus output counted at a rate other than 48 kHz is refused (an Opus stream
  decodes at 48 kHz, so the file would not hold N samples), with `--sample-rate 48000` as the way
  out; without `--length-samples` an Opus output of any rate is written as before. The result's `timing` reports `{tempo, atempo, length_samples, sample_rate}`. Both
  need an audio output (`--tempo` also takes a `--replace` track beside the picture): the input's
  own sound beside its stream-copied picture would drift from it, and is refused.
- **`audio.py --sample-rate HZ` and `--channel N`** (#487). `--sample-rate` resamples the output
  (`aresample`, after the mix); `--channel N` keeps one channel of the track by its 0-based index
  as a 1-channel output (two identical sides with `--stereo`). The output's rate and channel count
  are read back by probe, as the `sample_rate` and `channels` verification steps; the `audio`
  block reports what was asked (`sample_rate`, `channel`), not a measurement.
  An index past the track's channels, and `--channel` with `--downmix`, are refused before ffmpeg
  runs.

### Fixed

- **A source tagged colour space `gbr` can be graded with `--keep-alpha`** (#454). FFmpeg's PNG
  encoder tags a PNG-in-`.mov`/`.mkv` stream `gbr`, and the alpha line passed it back as
  `-colorspace gbr`, a name the option refuses, so every `color.py --lut/--correct --keep-alpha` of
  such a source failed (`graphics.py` and `overlay.py` share the line). `gbr` is no longer carried
  over (the PNG line tags itself; a YUV line would be mislabelled by it). The sweep of every probed
  tag passed back as an option found a second name: `-color_trc` refuses ffprobe's `bt470m` and
  `bt470bg` (PAL/NTSC-tagged sources), which failed the same alpha line and made `cut.py --smart`
  fall back to a full re-encode. `_common/color.carried_tag()` now spells every such tag the way
  its destination takes it.
- **A video-only VP9/AV1 `.webm` is not refused for an audio encoder it never uses** (review of
  #492). The new WebM check (#488, below) read `-c:a aac` in `cut.py`'s line for a silent source
  as a sound WebM cannot hold; an encoder option is only a reason to refuse when an input has a
  stream of that kind.
- **`audio.py --limit` no longer delays the sound** (#476). `alimiter` ran without latency
  compensation, so the output was the input delayed by the look-ahead (`--limit-attack`, 5 ms by
  default: 240 samples at 48 kHz) and drifted off a stream-copied picture. It now runs with
  `latency=1`; so does `--voice strong`'s limiter, the one other `alimiter` in the skill. The
  limited sound starts on the input's own sample (measured, within 3 samples) and keeps its length.
- **`audio.py` pads and trims to the sample** (#478). The sound was conformed to the source with
  `apad,atrim=0:{seconds:.3f}`, rounded to the millisecond, so a `--replace` or `--music` result,
  or a track beside a stream-copied picture, could be up to 24 samples (48 kHz) longer or shorter
  than the source. It is now `apad=whole_len=N,atrim=end_sample=N`, N counted at the track's own
  rate (pinned with `aformat`), as `join.py` has done since #455.
- **A `.webm` output of an H.264/AAC encode is refused before anything runs** (#488).
  `crop.py -o out.webm` failed in the muxer after the encode had started ("Nothing was written into
  output file", `kind: ffmpeg`) while its dry run said completed. The cause is shared: every
  re-encoding tool writes H.264 (or HEVC) and AAC, which WebM cannot hold, and the sweep of every
  tool in `tests/sweep.py` with a `.webm` output failed the same way (24 of 25; `look` writes a
  PNG). The one check every ffmpeg command passes now refuses it, real run and dry run alike, as
  `kind: input` with reason `output_container_codecs` and the encoders in `details`; name a
  `.mp4`/`.mov`/`.mkv` output instead. VP9/Opus lines (`--alpha-codec vp9`, `export.py --preset
  vp9-alpha`) and stream copies are unchanged.
- feat(audio): --tempo, --length-samples, --sample-rate, --channel; fixes for colour tags, limiter delay, sample-exact length and .webm outputs (#492)

Closes: #454, #476, #478, #486, #487, #488

## 3.6.7

_Automated release: version and notes generated from pull requests merged since 3.6.6._

### Changed

- **Tests no longer depend on the order they run in** (#467: A227, A228, A229, and the `gappy.mp4`
  item). `emoji_src.mp4` was built by three classes with different content, so `EmojiTests`
  usually ran without its sound; `export_reels.mp4` was a `--fit crop` fixture in `test_analysis`
  and a `--fit pad` output of `test_delivery`; `gappy.mp4` had two layouts; and
  `test_sequence_no_match_refused` used a directory another test creates, so it tested the
  missing-directory refusal instead. Each now has its own file, and the sequence test makes its
  directory and asserts the "no files match" refusal.
- **Three test defects** (#467: A230, A231, A232). `ContractTests` and `SilentPathTests` remove
  the temp folders they make; `_ass_advance` escapes the path it puts into `ass=` (a colon in it
  made the emoji-placeholder test skip); `test_json_determinism` compared a document with itself
  and now compares the emitted key order with the sorted one at every depth. The second A232
  item, a "cached" test that passes without the cache, could not be identified in the tree and is
  not changed.
- **`tests/sweep.py` runs every one-file tool** (#467: A225; #466: A216). Seven were left out
  (`probe`, `check`, `cropdetect`, `scenes`, `sphere`, `verify`, `waveform`): the table has 32 rows
  for 31 tools, a tool that takes no `-o` is run without one, and a `--baseline` run uses its own
  folder. `BY_HAND` names the eleven tools the table cannot run, and a test fails when a script is
  in neither list. CONTRIBUTING's "25 single-input tools" (24, `cut` counted twice) is corrected.
- **CI: a release no longer rebases its bump onto a merge it did not read** (#467: A25). A PR
  merged while the bump was being prepared was put under the release commit by `git pull
  --rebase`: it shipped in the tag without its label or changelog line, and its own run found
  nothing to release. The push is tried once; when `main` has moved, that run drops the bump and
  releases nothing, and the newer merge's queued run releases both.
- **CI: GitHub Pages is rebuilt after a release** (#467: A28). The bump commit carries
  `[skip ci]`, so the site kept the previous version and showed the shipped notes under
  "Unreleased". `release.yml` now dispatches `pages.yml` once the tag exists (the job gains
  `actions: write`); a failed dispatch does not stop the npm publish and turns the job red at its
  end.
- **Installer** (#467: A29, A30, A31, A37). `npx ffmpeg-skill` from a git checkout copies what
  the npm package ships (2.6 MB) instead of all of `docs/` and `references/` (17 MB), and copies
  `LICENSE`. An unknown argument, or `--dir` with no value, is refused with exit 2 before anything
  is installed or removed (`--uninstall --cursr` used to remove the Claude Code install). A failed
  install removes its `ffmpeg-skill.tmp-<pid>/` scratch folder, and `--uninstall` removes ones an
  interrupted install left.
- **Docs corrected against the code** (#466: A203, A204, A205, A206, A207, A208, A213, A214, A215;
  #467: A35, A248, A249). README: `contract_version` is 2.0, not 1.0; a PR does write
  `CHANGELOG.md` notes; three demos use AI-generated footage; the Gemini CLI install is the whole
  repository; the no-Node route copies `docs/contract.md`, not `docs/`. CONTRIBUTING: the MCP
  Registry entry is published by `release.yml`. Roadmap: `look.py --best-frame` never shipped, and
  the document ends at 2.0.0. CHANGELOG: the two `## 1.15.0` headings are one section, so the
  release-notes extraction reads all of it. The notes under `.claude/skills/` no longer say
  there is no release workflow, that an existing output is replaced without a word, that CI has
  no `concurrency`, that there are 22 tools, or that `probe` is an `analysis_only` tool.
- **Evals, demos and examples** (#467: A242, A245, A246, A250, A251, A252, A253, A272, A273).
  Gallery commands are shell-quoted (an unquoted `#` colour made the rest of a pasted line a
  comment). `examples/make_demo.sh` passes `--overwrite`, so a second run works, and says it runs
  13 of the 42 scripts. `evals/write_fixtures.py` builds `source.mp4`, so `kw1`, `ff1` and `--all`
  stage; `evals/grade_runs.py` reads `agent_prompts.json`; `evals/grade_runs_25.py` pairs each
  command with its own output by tool-use id, and grades a run that never started `NOT_RUN`;
  `evals/README.md` counts 99 + 11 prompts and says which paths in them are the maintainer's.

### Fixed

- **In the paths below, a measurement that did not happen is reported as not measured instead of as a value or a pass**
  (A60, A67, A76, A97, A111, A113, A114, A117, A131, A172, A182, A193, A236, A237, A239, A240,
  A241, A257). `check.py` PASSed the duration of a file that states no length (read as 0.00 s) and
  dropped its `--content` black/frozen/silence rows; those rows are now "could not measure"
  (duration FAILs under a length limit), as are an unread frame rate and file size. Its aspect row
  reads the displayed frame, so a 16:9 anamorphic file (1440x1080 at SAR 4:3) is 16:9, not 4:3,
  and `--platform custom --tp N` without `--lufs` now measures the true peak instead of reporting
  0 failed. `multicam.py --fix-drift` reports `drift_ppm: null` and a `drift_skipped_reason`
  (`too_short` / `low_confidence`, a `drift_correction_skipped` skip) for a camera whose drift it
  did not measure, as `sync.py` does, where it said 0.0. A clip shorter than one 400 ms loudness
  block is not silent: `loudness.py --measure-only` says `too_short` with its true peak and a
  normalisation is refused (`error.reason: audio_too_short`) without telling the caller to replace
  the audio; `export.py` records `loudness_not_measured` with the measured peak instead of
  `output_audio_silent`, and `check.py`'s loudness row WARNs. A loudness step on an output with no
  integrated loudness fails (`not_measured`) where a silent one passed. `loudness.py` reports
  `loudnorm_mode` and, when loudnorm fell back to dynamic mode, its shortfall note says so instead
  of blaming the encoder. `caption.py` reports `size_used: null` when no fit ran (a
  `--transcribe --dry-run`), `fit_scope: file` with a note when `--fit-size-scope cue` met the
  plain SRT burn (which draws one size), and a kept subtitle track's own default disposition in
  `--mode mux` (`probe.py`'s `subtitle_stream_details` carries `default`), clearing it when
  `--default-track` makes a new track the default. `render.py --dry-run` plans a clip's speed on
  its in..out (a stand-in 10 s only when nothing can be read, recorded as
  `speed_length_placeholder`), and a pack row whose check did not run says `not checked`, not
  `pass`. `overlay.py` and `graphics.py` refuse a `--start` at or after the end of the video,
  where they completed `verified: true` with nothing drawn. `pad.py` records the even scale it
  adds (`odd_dimensions_scaled_even`). A stopped run says "nothing was written" only when no file
  it wrote is on disk. `verify.py --dry-run` (accepted and ignored) says `dry_run: false` and a
  note. The contract lists `metadata` (`--auto-chapters`), `cut` (`--snap beats`), `render` and
  `batch` as `analysis_only` under `--dry-run`, which a test now derives from what each tool's dry
  run decodes; `report`'s note no longer claims contact sheets are measured, and `commands` no
  longer claims every ffmpeg command line.
- fix: a measurement that did not happen is reported as not measured (#490)
- chore: tests, CI, installer, evals and docs findings from the audit (#489)

