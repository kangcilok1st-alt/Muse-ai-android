# Design decisions detail — 2.6 GPU: --hw opt-in, no-CPU-encoder VideoToolbox, CRF mapping, quality note, BT.709 tags

Full entries for the decisions summarised in `design-decisions.detail-02-1-16-to-2-7.md`. Each entry gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. When a decision changes, edit it here and update the summary line in `design-decisions.detail-02-1-16-to-2-7.md`.

## 2.6.0 — the GPU

- **`--hw` is opt-in, and a delivery preset needs it explicitly.** Measured first on an M4 Max
  (FFmpeg 9.0, three 1080p SDR clips) and re-measured with `tests/bench_vt.py` on an M3 (FFmpeg
  9.0.2, SSIM against x264/x265 `medium` at CRF 18/23/28, iPhone footage included): VideoToolbox
  is 2–7× faster but needs 1.1–2.9× the bytes for the same SSIM on SDR and 1.9–3.5× on HDR. A draft or an
  intermediate is the place for speed; a file that is uploaded is the place for bytes. So
  `FFMPEG_SKILL_HW=1` changes every re-encoding tool's default but not `export.py`'s delivery
  presets, and `render.py --hw` is the one switch that puts a whole project, export included, on
  the GPU. It is never switched on by anything else (not `--fast`, not a detected GPU), with one
  exception: a build that has no libx264/libx265 to choose instead (next entry). An
  `export.py` run under the variable says in `hw` (`requested: false`, `source: env`, a note) that
  the preset stayed on the CPU and that `--hw` moves it. Code: `_common.runner.apply_common`,
  `add_hw_orchestrator_args`. Tests: `HwResolutionTests`, `test_export_preset_needs_an_explicit_hw`
  (a dry run with VideoToolbox stood in, so it runs on every CI runner),
  `test_the_env_default_reaches_the_other_re_encoding_tools`.
- **A build without libx264 or libx265 encodes on VideoToolbox without `--hw`, delivery presets
  included (#314).** The reasons above are about a choice: speed against bytes. An LGPL ffmpeg (a
  desktop app ships one) has `h264_videotoolbox`/`hevc_videotoolbox` and neither x264 nor x265, so
  the CPU line is not a slower option, it fails ("Unknown encoder 'libx264'"), and "a file that is
  uploaded is the place for bytes" and "never switched on by anything else" have nothing to protect.
  So when the encoder list (`ffmpeg -encoders`) was read and lacks the CPU encoder the line would
  name (libx264 for H.264, libx265 for HEVC, each on its own), the matching VideoToolbox encoder is
  in it, and this machine passes `hw_platform_reason()` (Apple Silicon, the check `--hw` uses), every
  re-encoding tool and every fixed `export.py` preset (`reels`, `youtube`, `h265`, ...) takes the
  VideoToolbox line, built exactly as under `--hw`. The result says `hw: {requested: false, source:
  "auto", used, ...}` with a note naming the encoder that was missing and the one that ran, and the
  usual `notes` line that the quality is not CRF-equivalent (without the `--no-hw` advice: it has no
  CPU encoder to go back to). What does not change: a build that has the CPU encoder takes exactly
  the line it did (the platform is asked before the encoder list, so Linux and Windows read no list
  for this, and the Mac reads it once per process); `FFMPEG_SKILL_HW=1` still does not move the
  presets (the request to make it cover them was declined: with libx264 in the build the preset
  stays where the first entry puts it, and without it the build decides, so the variable has nothing
  left to add); an explicit `--no-hw` (or `render.py`/`batch.py --no-hw`) is the caller's choice of
  the CPU and is not overridden, ffmpeg then refuses it as before; `FFMPEG_SKILL_HW=0` is no flag
  and does not stop it; AV1 and ProRes are out of scope (their own missing-encoder refusals stand).
  An unreadable encoder list (empty) proves nothing is missing, so here it moves no encode onto
  VideoToolbox. (Through 2.10.11 this sentence said it "changes nothing", which held only for this
  function: the same empty set made `--codec av1`/`prores` refuse with "this build has neither" and
  `--hw`'s note say "this ffmpeg build has no h264_videotoolbox". The read failure is now kept and
  named -- see "nothing happens silently", the encoder list.) No CPU line is
  recorded for it, so a job VideoToolbox refuses is a plain `kind: ffmpeg` failure naming
  `h264_videotoolbox`, not a retry that could not run. `doctor` agrees: a missing
  `encoder:libx264`/`libx265` whose VideoToolbox encoder is in the build, on a machine that passes the
  same check, is listed under the additive `covered_by` and in neither `available` nor `missing`, so
  `ok` and each tool's `usable` stand for what will run; the contract's `required`/`optional`
  capability lists are unchanged. Code: `_common.decision._vt_in_place_of`, `_maybe_hw`,
  `hw_preset_video`; `_contract._covered_by_videotoolbox`. Tests: `NoCpuEncoderTests`,
  `test_a_build_without_libx264_is_usable_where_videotoolbox_takes_its_place`,
  `test_libx264_stays_required_without_videotoolbox_or_off_apple_silicon`.
- **CRF maps to VideoToolbox `-q:v` on the safe side, with a separate HDR curve.**
  `vt_quality` takes, at each CRF, the highest `-q:v` whose SSIM matched the CPU encode across
  `tests/bench_vt.py`'s clips (synthetic CG, fractal and grain, iPhone 17 Pro SDR and HLG at 30
  and 60 fps), so a GPU encode never measures below the CPU one; the other clips pay in bytes.
  HDR has its own curve (63 − 1.6 per CRF step against SDR H.264's 75 − 2.2 and HEVC's 78 − 2.0).
  Its CPU line is x265 Main10 at CRF+2, and the Main10 VideoToolbox line needs ~11–15 less
  `-q:v` for that SSIM. On the first fit's SDR curve, HLG phone footage came out at 6–8× x265's
  bytes at a higher SSIM (0.998 against 0.989). The split is on `bt2020_or_hdr`, a probe fact,
  and only the HEVC line takes it: an export preset's H.264 line on an HDR source replaces x264
  at the same CRF. The HDR clips' matches spread by 6.6 at CRF 18 and ~10 at 23/28, 60 fps
  lowest. One curve set by the 30 fps clip covers them, and the 60 fps clips pay 2.6–3.5× x265's
  bytes; a content class or a bitrate ceiling was not worth that. Three rows match within 0.3
  `-q:v`, inside VideoToolbox's run-to-run noise, so "never below" means within noise. SSIM is the
  metric the first fit used: x264/x265 psy tuning lowers their SSIM at equal visual quality, so a
  matched `-q:v` leans low. Frames are paired by index (`settb=1/1000,setpts=N`), because
  `setpts=N/FRAME_RATE/TB` rounds in a 1/1000 or 1/600 time base and pairs two frames in three
  with a neighbour. Tests: `test_quality_mapping_is_monotonic_and_bounded`,
  `test_the_curves_keep_the_measured_values`, `test_an_hdr_source_gets_the_hdr_quality_curve`,
  `test_an_h264_line_on_an_hdr_source_keeps_the_h264_curve`.
- **`--quality` on the GPU is an approximation of the CRF encode, said so, and `verified` does not
  change meaning.** `-q:v` is not a CRF: VideoToolbox has no rate-distortion model that x264/x265's
  CRF promises a quality from, and the curves above are a fit at three CRFs on a handful of clips,
  pinned to the measured values, not derived. A content type the bench did not hold can land above
  or below the CPU encode's quality, and the bytes differ by 1.1–3.5×. So every VideoToolbox
  encode adds a top-level `notes` line naming the encoder and its `-q:v`, saying it is not
  CRF-equivalent and that `--no-hw` gives the CRF encode. `verified` stays what it is for every
  tool, the output's measured properties (written, probed, the tool's own measured steps: loudness,
  duration, a platform check); none of them reads the encoder line or assumes x264/CRF, so a GPU
  file verifies exactly as the same file from the CPU would. Tests:
  `test_a_gpu_encode_notes_that_its_quality_is_not_crf_equivalent`,
  `test_verified_is_the_measured_output_whatever_the_encoder`,
  `test_the_curves_keep_the_measured_values`.
- **VideoToolbox BT.709 tags go through a bitstream filter.** The ≥7.1 reason `bt709_tag_args`
  uses encoder VUI parameters holds for VideoToolbox too, and it has no `-x264-params`; the
  `-colorspace` output options put a real matrix conversion on an untagged source (24 dB PSNR,
  tag-neutral). `h264_metadata`/`hevc_metadata` write the VUI after encoding (49.9 dB). Test:
  `test_hw_encode_reports_itself_and_keeps_an_untagged_source_unconverted`.
