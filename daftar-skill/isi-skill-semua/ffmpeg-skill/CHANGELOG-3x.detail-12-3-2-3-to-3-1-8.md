# Changelog 3.x detail 12: 3.2.3 to 3.1.8

Full release notes for ffmpeg-skill 3.2.3 to 3.1.8. `CHANGELOG-3x.md` is the index; open this file when you need what a specific release in this range changed, or why. Claims about defaults, tool counts and current behaviour are as of the release that states them; a later release in the index may supersede them.

## 3.2.3

_Automated release: version and notes generated from pull requests merged since 3.2.2._

### Added

- **An alpha-preserving path for grading and compositing.** `color.py --correct/--lut --keep-alpha` grades an alpha clip and keeps its alpha (split off before the grade, merged back unchanged, compared with the source's frame by frame); `graphics.py --keep-alpha` and `overlay.py --keep-alpha` draw on the input's alpha and write the element with it; `background.py --transparent` writes a fully transparent canvas to draw one element on. The line is ProRes 4444 by default (`--alpha-codec qtrle|png|vp9`), `--alpha-mode straight|premultiplied` says how the colour is stored, and the source's colour tags are kept as `--codec prores` keeps them. Every such run reads the alpha back as an `alpha` verification step (`alpha_codec`, `alpha_mode` in the result). Without the new flags the tools write what they wrote before.
- **`check.py --levels bt709|ebu-r103`** measures the broadcast signal range: a `legal levels` row
  with the share of luma and of chroma samples outside the standard's legal range, counted exactly
  in every frame (lutyuv mask + signalstats), the worst frame and min/max Y/U/V; FAIL when one frame
  has more than `--levels-tolerance` (1 %) out. The JSON `levels` document repeats it per clip and per
  `--levels-window` seconds (10), with signalstats' BRNG beside it. Limits follow the bit depth
  (bt709: 16-235 / 16-240 at 8 bits; ebu-r103: luma -1 %..103 %, 14-241). Without the flag the rows
  and the document are unchanged.
- **`color.py --legalize bt709|ebu-r103`** (with `--to-sdr`, `--lut` or `--correct`; `--correct`
  alone clamps only) clamps luma and chroma into the same limits as the last filter, after the 8-bit
  4:2:0 conversion, and measures the written file (`legalize`, verification step `legal_levels`,
  `legalize_residual` warning when the encode left samples out of range). It writes the H.264 line, so
  `--keep-alpha` and a `--codec` other than h264 are refused with it; `--drop-alpha` combines.
- **`cut.py --smart`**: a keyframe-aware, frame-exact cut for H.264. Only the frames from each cut
  point to the next keyframe (and from the last keyframe to the end point) are re-encoded, with
  libx264 matched to the source's profile, level, pixel format, reorder depth, size, SAR and colour
  tags. The whole GOPs between are the source's packets, joined through MPEG-TS parts (in-band
  parameter sets) and kept on the source's time base.
  - The result is checked before it is moved into place: the frame count and frame grid, the copied
    packets against the source's, framemd5 of the re-encoded parts and of the first 300 frames
    of each copied part, and the stream parameters (`smart.checks`, `smart_*` steps, `mode: smart`).
  - A source it cannot match, or a failed check, falls back to the full re-encode. The result then
    says why (`smart.reason`, `reason_code`, `reencode_reason` `smart_fallback`).
  - Without `--smart`, every cut is unchanged.
- **`probe.py --keyframes-near T[,T...]`** (`--keyframe-window`, 5 s): the keyframes around each
  time, with the nearest before and after (`keyframes`).

### Changed

- **An output that loses a used alpha is no longer `verified`.** `color.py` (`--correct`, `--lut`, `--to-sdr`), `graphics.py` and `overlay.py` on a source whose alpha is used (ProRes 4444, QuickTime Animation, PNG, VP9 with alpha; a frame below opaque) wrote opaque H.264 and reported `verified: true`. The run still completes and writes the same file, but a failing `alpha` step (`reason: alpha_dropped`), `alpha_dropped: true` and an `alpha_dropped` warning now say the alpha was lost; `--drop-alpha` records that an opaque output is wanted. An opaque source runs and reports as before.
- **`doctor` reads `ffmpeg -decoders`.** The capability names gain `decoder:<name>`, and the alpha tools' optional capabilities (`decoder:libvpx-vp9`, `encoder:qtrle`, `encoder:png`, `encoder:libopus`, ...) are resolved like every other one: `available`, `missing_optional` or `unknown`, never affecting `ok`. `detection` gains a `decoders` entry.

### Fixed

- **`overlay.py --video` with a layer that has alpha covered the picture with an opaque rectangle.** A VP9 layer stored with alpha (`export.py --preset vp9-alpha`) lost it in FFmpeg's own VP9 decoder and is now decoded with libvpx-vp9; an RGB layer (QuickTime Animation, PNG in .mov) lost it in its conversion to BT.709 YUV, which now keeps the alpha plane. Their transparent parts show the picture under them.
- Alpha-preserving path, broadcast legal levels, smart cut (#433, carries #432 and #434)

## 3.2.2

_Automated release: version and notes generated from pull requests merged since 3.2.1._

### Fixed

- **`scenes.py --beats` on a music bed with no picture, and to the ms.** An audio-only input
  (WAV/FLAC/MP3 ...) was refused with "input has no video stream"; it is now measured as one
  scene (`audio_only: true`), and `--sheet` / `--shots`, which need a picture, refuse it. Wrapped
  in a video, a synthetic click track's grid was 40-90 ms off (sound-design-skill's 20 ms check of
  `generate-bgm --bpm` could not pass): the 10 ms envelope is 220 samples at 22050 Hz, 9.977 ms,
  and was timed as 10 ms (0.23 % stretch, 68 ms over 30 s), and the tempo was a whole number of
  envelope steps (90 BPM as 0.67 s, 3.3 ms a beat). `beat_grid.step_s` is now the real step, the
  tempo and phase are refitted to the onsets, and each onset is placed on the decoded samples
  (new `beat_grid.onset_refinement`). On 90/120 BPM click tracks every beat is within 1 ms
  (WAV/FLAC), 9 ms (MP3). `cut.py --snap beats` measures its own grid at the real step too.
  With `--beats` the decode is checked (a failed decode is an ffmpeg failure, not "no steady
  pulse"), and under `--dry-run` an input an earlier plan stage has not written is skipped
  (`measurement_input_pending`) instead of failing the plan in ffmpeg.
  Contract: `scenes` is `audio_only: true`, `video_required: false`; `audio_only`, `beats` and
  `beat_grid` are described in its output schema.
- fix(scenes): --beats on audio-only input, beat grid within 1 ms of a click track (#431)

## 3.2.1

_Automated release: version and notes generated from pull requests merged since 3.2.0._

### Fixed

- **`audio.py --denoise-strength` accepts 20..60, down from 10..60.** The value becomes afftdn's noise floor `nf=-N`, which ffmpeg accepts only in -80..-20, so 10..19.99 passed the check and then failed inside ffmpeg (exit 222). Those values are now refused as `kind: input` before ffmpeg runs; the help text says the value is a starting noise floor that `tn=1` tracks, not an amount removed. The default 25 and every value from 20 to 60 produce the same filter as before.
- Fix audio.py --denoise-strength range to match afftdn nf (20..60) (#379)

## 3.2.0

_Automated release: version and notes generated from pull requests merged since 3.1.8._

### Added

- **`look.py --guides title,action,4:3`** draws broadcast safe-area outlines (93 % action, 90 % title, and the 4:3 centre cut with its own) on the preview PNG, never into a video, alongside `--safe PLATFORM` (#423).
- **`export.py --preset key-fill`** writes a fill and a key (the alpha as a luma matte) from one alpha source in one run, ProRes 422 HQ with the source's start timecode; it checks both hold the same frames, size, rate and length, checks the key's level against the source's alpha, and reports both SHA-256 hashes; the source's subtitle/data streams are not written and are listed in `non_av_streams` (#418).
- **Alpha masters in `export.py`**: `--preset prores4444|prores4444xq|qtrle|vp9-alpha|hap-alpha` keep the source's alpha (a source without one is refused), take `--alpha-mode straight|premultiplied`, and read the alpha back over every written frame against the source's (`alpha` verification step); a VP9 source is decoded with libvpx-vp9, and `--hw` leaves them on the CPU (#417). Image sequences (PNG/EXR) are not included.
- **`loudness.py --versions streaming,ebu-r128,broadcast-jp`** (or `LUFS/TP` pairs) writes one normalised file per target from one master, each measured after; `verified` holds only when every version met its own target (#421).
- **`export.py --preset dnxhr-lb|dnxhr-sq|dnxhr-hq|dnxhr-hqx|dnxhr-444`**: DNxHR editing masters (.mov, PCM audio, source size and rate) beside `prores`. These presets and `prores` now read the written codec, profile and pixel format back as a `codec` verification step (#419). DNxHD at its fixed broadcast sizes and bitrates is not included.
- **`loop.py --crossfade S`** fades the clip's last S seconds into its first S, picture and sound, so every repeat meets the next without a jump; `--times 1` writes one seamless loop file (#422). Every loop now reports its first seam measured (`seam`: picture step against the typical frame-to-frame step, sound level step) and checks its length against the request (`expected_duration`) and its streams.
- Delivery features: alpha masters, key/fill, DNxHR, loudness versions, seamless loops, safe-area guides (#430)

## 3.1.8

_Automated release: version and notes generated from pull requests merged since 3.1.7._

### Fixed

- `render.py` with both an `export` and a `chapters` stage failed with `output_exists` on a fresh
  output path (its dry run said completed), leaving the delivery without chapters: the chapters
  stage replaced a file export.py had written as a child process, which the guard took for someone
  else's. A file a stage of this run wrote now counts as the run's own (#415).
- `metadata.py` (and so render's chapters stage) wrote an MP4 with its index at the end, undoing
  the export's faststart; MP4/MOV/M4A/M4V output is now `+faststart` (#415).
- The re-encoding tools named a `.webm` source's default output `.webm`, which their x264/AAC
  encodes cannot be written into: the dry run said completed and the run failed in the muxer. The
  default is now `<stem>_<suffix>.mp4`; `metadata.py`, a stream copy, keeps `.webm` (#415).
- `waveform.py --title/--srt/--text --dry-run` planned the text at font size 0 without saying the
  numbers were placeholders; a note now says so (#415).
- `batch.py` never removed its `.work` intermediates, so two sources with one stem (`clip.mp4`,
  `clip.mov`) refused each other's, and a later run was refused on the previous run's. Each item now
  works in a directory of its own, removed when it ends (#415).
- `batch.py` marked an item `ok` with an output that was never written when the last step names no
  `{out}` (a recipe ending in `check.py`), and its cache entry then missed on every run. Such a step
  passes its input on and the last written file is delivered. A recipe in which no step writes (a QC
  pass with `check.py` or `probe.py`) reports each row with `written: false` and a note, and its
  cache entries no longer miss as `output_missing` on every run (#415).
- `batch.py`'s final-name collision check missed names that differ only in case, which are one file
  on macOS and Windows (#415).
- After a full disk, a missing encoder or an unreadable input, `export.py`'s subtitle/data fallback,
  `color.py --retag`, `cut.py`'s copy paths and `sync.py`'s copy paths encoded again (up to three
  times) and blamed the subtitles or the copy; they now report the first failure, as
  `run_keeping_subtitles()` does since #389 (#415).
- A timeout or interrupt after the deliverable was written (`export.py --normalize`, `render.py`'s
  chapters and check stages) said "nothing was written" while the file stayed; the message now names
  the kept file and the document carries it as `output`. `export.py --normalize` exited 1 when its
  loudness pass timed out or was interrupted; it now exits 124 / 130 / 143 like render.py (#415).
- ffprobe calls ignored a `--timeout` below 120 s, and a probe that hit its own 120 s ceiling advised
  raising `--timeout`, which could not help. Probes now take `min(120 s, --timeout)` (#415).
- Follow-ups from the #428 review: `export.py --preset copy` keeps a `.webm` source's extension;
  `render.py` exits 124/130/143 when an executed plan's tool or a pack destination is stopped, and
  carries the delivery an export stage kept as `output`; `export.py` says the export is kept when a
  read after the write is stopped; `batch.py` names a delivered intermediate by its own container
  (`.mp4`), delivers under the output lock through a sibling temp across filesystems, refuses an
  existing output in `--dry-run` too, handles stems near the 255-byte name limit, and refuses an
  `output_dir` that is the input folder (which let `suffix: ""` with `--overwrite` replace the sources);
  its cache key covers the files a step names (`check.py --compare REF`, a LUT), so editing or
  removing one reruns the items; `check.py
  --dry-run` on a not-yet-written file no longer crashes; a child killed by a signal exits 128 + the
  signal (#415).
- Dry-run honesty, process handling, faststart and batch/render orchestration (#415) (#428)

