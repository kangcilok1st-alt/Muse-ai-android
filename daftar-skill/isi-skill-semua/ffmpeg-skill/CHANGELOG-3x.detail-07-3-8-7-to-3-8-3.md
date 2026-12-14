# Changelog 3.x detail 07: 3.8.7 to 3.8.3

Full release notes for ffmpeg-skill 3.8.7 to 3.8.3. `CHANGELOG-3x.md` is the index; open this file when you need what a specific release in this range changed, or why. Claims about defaults, tool counts and current behaviour are as of the release that states them; a later release in the index may supersede them.

## 3.8.7

_Automated release: version and notes generated from pull requests merged since 3.8.6._

### Fixed

- **What the tools and the contract say, made to match what they do** (#466: A193, A194, A195,
  A198, A202; #467 A226; #464 A122; #463 A155). `graphics.py --dry-run` on an input an earlier
  step would write refused "--end must be after --start" (the probe stub's 0 s read as the
  clip's end); with no `--end` it now plans to a placeholder 10 s after `--start` and says so in
  `notes` (`silence`, `crop`, `freeze`, `loop`, `redact`, `speedramp` and `multicam` still refuse
  a dry run on such an input). `contract --json`: `probe` is `analysis_only` under `--dry-run`,
  since `--analyze` decodes with ffmpeg; `output_schema` gains the top-level keys these tools emit
  and it left out: cropdetect (`crop`, `confidence`, `file`, `source_width`, `source_height`,
  `motion_centre`), probe (`levels`, `audio_streams`, `stream_counts` and others), graphics, join,
  loudness, multicam, broll, grid, scenes, batch, render and report, and join's `mode` enum gains
  `copy` (a test runs those tools and fails on an emitted key the schema lacks); every tool `description` is the docstring's first sentence,
  where 16 ended mid-phrase on the first physical line; `error_kinds` names the encoders, the
  VP9 decoder and the speech engines under `missing_tool`, and loudness.py, join.py `--copy`
  and render.py's social pack under `verification`; color.py's `alpha_codec` description says a
  10- or 12-bit ProRes 4444 alpha keeps 8 bits of precision through `--correct`/`--lut`. An
  FFmpeg older than 6.1 is refused with a hint that names a newer build, not `sudo apt install
  ffmpeg`, which reinstalls the same version. `export.py --normalize`'s help lists the platform
  presets it takes from the table (10), not four.
- **Docs that disagreed with the code** (#466: A191, A192, A197, A199, A200, A201, A209, A210,
  and `references/flags.md`'s dry-run list; #467 A32; #463 A155). SKILL.md's slow-motion row
  (`fit.py --duration 2x`) and blank-clip row (`background.py` without `--width`/`--height`)
  failed on every input. `docs/contract.md`'s role and verification-policy tables cover all 42
  tools, and `requires_visual_verification` is stated as the tools whose row names `look`; a test
  compares both tables with the contract. `references/workflow.md` and `gotchas.md` no longer say
  `scenes` refuses audio, or prescribe `--lang` for `overlay.py`, which has none.
  `ci-platform-pitfalls.md`'s drawtext remedy names the flag each tool has. `flags.md` states
  `verify.py`'s 600 s per-step `--timeout`, the tools without `-o`, and the whole dry-run list.
  README: the fake-ffmpeg dry-run test now has a case for every tool whose dry run runs no ffmpeg
  (it had 19 cases over 18 tools), the Windows skips are described without a count, and a push
  with nothing to release still asks the MCP Registry (release.yml's comment says the same).
  `docs/design-decisions.md`: color.py's merged alpha is 8-bit, not "kept as decoded".
- fix: the contract, SKILL.md, references and README say what the code does (#466, 17 audit items) (#507)

## 3.8.6

_Automated release: version and notes generated from pull requests merged since 3.8.5._

### Fixed

- **A number outside a flag's range is refused before ffmpeg runs** (`kind: input`, naming the
  flag and the value; audit A21, A52, A72, A109, A124, A165, A176, A185, A190). Each of these
  completed with something other than what was asked, failed inside ffmpeg as `kind: ffmpeg`, or
  was a traceback: `caption.py --gap` below 0 (overlapping cues); `sequence.py` and `fit.py
  --width/--height` of 0 or less (0 was read as "not given"); `fit.py --aspect` with a negative
  side (`0:9` stays "no aspect", as decided; the same rule reaches a `render.py` project's
  `frame.aspect`); `color.py --peak` of 0 or less and `--desat` below 0; `graphics.py --from`
  below 0 (`--from -1` divided by zero) and `--scale` of 0 or less; `look.py --tiles` with a side
  below 1 (`0x2` divided by zero) and `--width` below 2; `loudness.py -I/--tp/--lra` outside
  loudnorm's -70..-5 / -9..0 / 1..50 (the ranges `--versions` already checked) and
  `--sample-rate` of 0 or less; `silence.py --min-silence` and `metadata.py --silence-min` below
  0; `overlay.py --font-size` below 1 (`-10` drew nothing and reported `verified: true`),
  `--scale` below 1, `--scale-percent` of 0 or less, `--fade` and `--border` below 0; `sync.py
  --max-offset` and `--analyze-seconds` of 0 or less (`--max-offset -1` reported an offset it
  never searched for); `verify.py --seconds` of 0 or less (every step failed and the tools were
  blamed); `audio.py --fade-in/--fade-out/--music-fade-out` below 0; `scenes.py --highlights`
  below 0 and, with `--highlights`, `--target`/`--max-scene` of 0 or less. `join.py --duration`
  below 0 (A52, A185) was already refused. Other numeric flags were not swept here and keep
  their behaviour (docs/design-decisions.md lists the ones looked at and left).
- **`--timeout` below 0 or above 500000 s is refused** (A188, A8). A negative value was read as 0
  without a word, which removed every limit; a value whose outer ceiling (4x plus 60 s) did not
  fit the millisecond wait of `poll()` (`1e8`, `1e300`) raised OverflowError after the child had
  started, so an MCP call reported a failure while the tool ran on and wrote its output.
  `FFMPEG_SKILL_TIMEOUT` above 500000 is read as 0 (no limit) with the `timeout_env_invalid`
  warning, as a negative one already was. Measured on Linux only.
- **`cropdetect.py --limit 1` is the top of its range** (A164). FFmpeg reads a limit of 1 or more
  as a pixel code, so the documented top of 0..1 was read as code 1, the opposite end from 0.999;
  it is now written as the top code of the source's bit depth (255 for 8-bit; the 10-bit value
  is computed the same way and was not run).
- **A flag the chosen mode does not read is refused instead of ignored** (A50, A74, A85, A141,
  A144, A145, A171): `caption.py --ass` with `--animate` or `--karaoke`; `audio.py`
  `--music-volume`, `--music-fade-out` or `--music-loop` without `--music`, `--effects-volume`
  without `--effects`, `--denoise-strength` without `--denoise` (a `render.py` project's
  `audio` block with these and no `music` is refused by its audio stage, not before the first
  stage); `waveform.py --style spectrum` with `--color` or `--waveform-mode`; `scenes.py --edl`,
  `--target` or `--max-scene` without `--highlights`; `cut.py --segments` with `--start`, `--end`
  or `--duration`; `overlay.py --video` with `--fade` (and a `render.py` video layer's `fade`, in a run that
  reaches the overlays: not a timeline export, not one stopped before them);
  a `render.py` template pack with `--stop-after`, `--cache`, `--from`, `--work`, `--keep` or
  `--export-timeline` (`--audit-log` is now handed to each destination). A flag recognised by
  comparing it with its default (`--music-volume`, `--music-fade-out`, `--effects-volume`,
  `--denoise-strength`, `--max-scene`, `--color`, `--waveform-mode`) is not refused when the
  default value itself is passed.
- **`audio.py --voice` with `--denoise` denoises at `--denoise-strength`** (A136). `--voice light
  --denoise` dropped the denoise, and the strength was not read under any `--voice`; `--voice
  medium --denoise` at the default strength writes the chain it wrote before.
- **`caption.py --mode mux --offset` shifts every `--srt` track, not only the first** (A61); an
  offset that would leave any track with no cue is refused before a file is written (the first
  track's empty copy used to fail inside ffmpeg and stay behind). `--max-lines` and
  `--min-duration` still lay out the first track only; a note now says so when they changed it.
  `--text` cues that `--offset` moves before 0, all of them, are refused the same way (an empty
  SRT, or an IndexError when the video's frame rate was known), and a dry run plans a track an
  earlier step has yet to write under its shifted copy's name.
- **A project or recipe value no stage reads as written is refused before the first stage** (A89,
  A92, A93, A94, A104): a clip's own `snap.to` other than `beats`/`none` on a clip the render
  cuts (it rendered unsnapped); `chapters` that is neither a file path nor a list (`false` and `0` stay "no chapters"); an `audiogram`
  with more than one clip in a render (not in `--export-timeline`; only the first clip was
  rendered); `render.py --template audiogram` without `--image`, unless `--write-project` (the
  dry run completed and the real run failed at the export); an unknown key in a `batch.py`
  recipe (a misspelled `output_dir`, `suffix` or `glob` ran with the default; the refusal names
  the nearest valid key when one is close, else lists them).
- fix: a flag value the tool cannot honour is refused before FFmpeg runs (26 audit items) (#504)

## 3.8.5

_Automated release: version and notes generated from pull requests merged since 3.8.4._

### Fixed

- `caption.py --karaoke` finds the caller's word-timing sidecar after layout rewrites
  the SRT, including minimum-duration extensions and offsets (#502). Both karaoke
  styles use the original absolute word timings when they cover the adjusted cue,
  and retain the existing fallback when coverage is incomplete. `--text` and
  `--transcribe` keep their own timing source when also passed `--srt`.
- fix: preserve karaoke timing through SRT layout (#503)

Closes: #502

## 3.8.4

_Automated release: version and notes generated from pull requests merged since 3.8.3._

### Fixed

- **`fit.py --method trim` ends its sound to the sample, and `broll.py` and
  `sync.py --replace-audio` start a delayed sound on the sample** (follow-ups of #470, the class
  of #493 and #499). `fit.py --method trim --duration 1.23425` ended its output with `-t 1.234`:
  59232 samples for 59244 at 48 kHz, 59280 for 59261 when the millisecond rounds up
  (`--duration 1.2346`), 54419 for 54433 at 44.1 kHz (`--duration 1.2343`). The `-t` is
  `length_output_t()` now, as in `overlay.py` and `loop.py`; `--method speed` takes it only when
  the change is too small to retime the sound (3 s to 2.9999 s wrote 144000 for 143995), because
  a track retimed by `atempo` ends before the target and its `-t` cuts nothing (13 to 62 ms
  before it in the cases measured, which this change does not address). With sound, the same
  `-t` no longer lets in the frame that starts on the target: 37 frames of a 30000/1001 source
  were written as 38 under `-t 1.235`; without sound the command is unchanged and still writes 38.
  `broll.py` delayed a cutaway's sound by `int(at * 1000)` ms: `--at 1.001` started it at sample
  48000 for 48048, `--at 1.2346` at 59232 for 59261; it is counted in samples of the 48 kHz mix
  (`silence_filter()`), and a whole millisecond is rounded, not cut. The cutaway's picture window
  keeps its millisecond text: a `--at`/`--from` on a 30000/1001 frame whose millisecond rounds up
  still starts the picture a frame late (measured, not fixed here). `sync.py --replace-audio`
  rounded the measured offset to the millisecond: with `--fine-ms 0.25` an offset of 0.2343 s
  became `adelay=234` (the sound started at sample 11232, now 11246); at the default
  `--fine-ms 1` and without `--fix-drift` offsets are whole milliseconds and the command is
  unchanged (`--fix-drift` moves the offset by the drift it measured, to a tenth of a millisecond,
  and such an offset is now a delay in samples too), and `--trim-second` still rounds. A length, a delay or an offset in whole milliseconds, an input without sound and
  a dry run's pending input write the command they always did, except `broll.py --at` values
  that were cut by one millisecond. Measured and left alone, because the millisecond cannot
  change what they write: `join.py`'s silence for a part without sound, `insert.py`,
  `background.py`, `grid.py`'s picture and `export.py`'s platform maximum
  (docs/design-decisions.md, "After 3.8.3"). Measured on FFmpeg 6.1.1 only.
- fix: fit --method trim, broll's cutaway sound and sync --replace-audio's delay are written to the sample (#500)

## 3.8.3

_Automated release: version and notes generated from pull requests merged since 3.8.2._

### Fixed

- **`overlay.py`, `waveform.py`, `loop.py` and `sync.py --replace-audio` end their sound to the
  sample; `pad.py` and `freeze.py` add silence to the sample** (the siblings of #493). The first
  four ended their output with `-t {:.3f}`, a length to the millisecond: an input whose sound is
  59244 samples long (48 kHz, 1.23425 s) came out of `overlay.py --image`/`--video` and
  `waveform.py` with 59232 (54433 at 44.1 kHz with 54419), the reference's 59244 came out of
  `sync.py --replace-audio` as 59232, and `loop.py --duration 2.23425` wrote 107232 for 107244. Where
  the sound runs on past the length (`sync.py`'s pad, `loop.py`'s next repeat) a millisecond that
  rounds up wrote too much: 59280 for a reference of 59261. `pad.py --start/--end` and
  `freeze.py --hold` (a hold at the clip's end or at its first frame) wrote the silence as
  `adelay=<whole ms>` / `apad=pad_dur={:.3f}`: `--end 0.23425` added 11232 samples for 11244, and
  the millisecond was cut, not rounded, so `--start 1.001` delayed the sound by 1.000 s
  (`int(1.001 * 1000)` is 1000; 741 of the whole-millisecond values up to 100 s). The `-t` is the
  length to the microsecond when the millisecond text names another sample count
  (`length_output_t()` in `_common`), and a silence that is not a whole millisecond is counted in
  samples (`silence_filter()`: `adelay=NS`, `apad=pad_len=N` behind an `aformat` that pins the
  rate). A length or a silence in whole milliseconds, an input without sound and a dry run's
  pending input write the command they always did, except the whole milliseconds that were cut by
  one. The picture is bounded by the same `-t`, so the limit carries no half sample of slack
  (with it a layer's frame that starts exactly at the main input's end came through on a 1/60000
  time base); a frame that starts in the last half millisecond before the end, which `-t {:.3f}`
  left out when it rounded down, is now written. `pad.py`'s and `freeze.py`'s picture
  (`tpad`, whole frames) is unchanged. Measured on FFmpeg 6.1.1.
- fix: overlay, waveform, loop and sync --replace-audio end their sound to the sample; pad and freeze add silence to the sample (#499)

