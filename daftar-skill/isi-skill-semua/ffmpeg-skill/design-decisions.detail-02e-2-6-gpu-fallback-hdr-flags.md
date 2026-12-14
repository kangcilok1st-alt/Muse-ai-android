# Design decisions detail — 2.6 GPU: VideoToolbox refusal retry, encoder list, HDR10, preset format, hw flags, dry-run, orchestration, Apple Silicon

Full entries for the decisions summarised in `design-decisions.detail-02-1-16-to-2-7.md`. Each entry gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. When a decision changes, edit it here and update the summary line in `design-decisions.detail-02-1-16-to-2-7.md`.

## 2.6.0 — the GPU (continued: fallback, HDR, flags)

- **A job VideoToolbox refuses is re-encoded on the CPU, and the result says so; no other failure
  is retried.** VideoToolbox has hard limits (H.264 stops at 4096 wide) that listing the encoder
  cannot reveal. `run()` swaps the recorded VideoToolbox arguments back to the CPU line they
  replaced and retries once; `hw.used: false`, `hw.fallback: true` and `hw.notes` (with the line
  ffmpeg printed) report it, and `encoder` names what really ran. It retries only when stderr shows
  VideoToolbox's own failure, read from the FFmpeg 5.1–8.0 and master sources: "Error while opening
  encoder" on a line naming a `*_videotoolbox` encoder (6.0+ log contexts `[vost#N:M/<encoder>]`,
  8.0+ `[enc:<encoder>]`; 5.1's line names no encoder, so there it counts beside an error the
  encoder logged in its own `[<encoder> @ …]` context), or the encoder's compression-session
  failures in that context ("create compression session", "prepare encoder", "encode frame",
  "encoding frame", matched without case because master drops the "Error: " prefix). A bad filter
  graph, a missing font (7.0+ then prints "Could not open encoder before EOF", which names the
  encoder but means it never got a frame) or a full disk is the same failure on the CPU: retrying
  ran the job twice and reported the GPU as its cause. Those fail once, and the failure document
  names the encoder of the command that ran, says it was not retried, and carries `encoder`/`hw`;
  when the CPU retry fails too, the message and stderr are the CPU command's, and the note says
  the retry failed too instead of claiming a re-encode. `hw.fallback` is true only when the CPU
  retry succeeded (it means "re-encoded on the CPU"); a retry that times out keeps the neutral
  "retrying on the CPU encoder" line. The note is one line per refusal, the latest outcome
  (`_set_refusal_note`), so a job of many encodes names it once. Code:
  `_common.runner.videotoolbox_failure`, `run`, `_fail`. Tests: `VideoToolboxFailureTests`,
  `test_a_videotoolbox_open_failure_is_re_encoded_on_the_cpu_and_reported`,
  `test_a_failure_that_is_not_videotoolbox_s_is_not_retried_and_names_the_command_that_ran`,
  `test_when_the_cpu_retry_fails_too_the_error_is_the_cpu_command_s`,
  `test_a_failed_cpu_retry_does_not_claim_a_re_encode_and_a_repeat_refusal_is_noted_once`,
  `test_a_cpu_retry_that_times_out_leaves_no_claim_that_it_re_encoded` (fake ffmpeg, every CI runner);
  `test_a_job_videotoolbox_refuses_falls_back_to_the_cpu_and_says_so` (real hardware, confirmed on an
  Apple M3 with FFmpeg 9.0.2: 54 tests OK, 0 skipped).
  The CPU retry gets the odd-dimension retry a CPU-only run gets
  (`test_an_odd_sized_job_videotoolbox_refused_gets_the_even_scale_on_the_cpu`), and on 5.1 the
  encoder's non-fatal property lines do not count as its refusal beside another stream's open
  failure (`NOT_VT`, the 5.1 audio-encoder case).
- **The encoder list is `ffmpeg -encoders`; `ffprobe -encoders` only under `--dry-run`.** The
  AV1/ProRes refusals and the VideoToolbox check must describe the binary that encodes, and on a
  mixed install (a Homebrew ffprobe next to a static ffmpeg) ffprobe's list is another build's. A
  dry run promises never to run ffmpeg, so it reads ffprobe's, as `ffmpeg_version()` always does;
  the real run re-decides against ffmpeg's. Code: `_common.runner.ffmpeg_encoders`. Tests:
  `EncoderListTests`, `test_hw_dry_run_runs_no_ffmpeg`.
- **HDR10 side data survives VideoToolbox** (mastering display, content light level), measured
  on FFmpeg 9.0 — no note is raised for it. Test: `test_hw_hdr10_side_data_survives`.
- **HDR10 static metadata is passed to libx265 and SVT-AV1 explicitly, and measured on every
  output** (#401). FFmpeg before 7.0 does not hand the decoded frames' mastering-display and
  content-light side data to either encoder, so a 6.1 re-encode wrote PQ video without them.
  `probe()` reads them (stream, else the first frame) into `video.hdr10_static`, the HEVC/AV1 HDR
  lines restate them as `master-display`/`max-cll` and `mastering-display`/`content-light`, and
  `emit()` warns `hdr10_metadata_dropped` when a PQ output still lacks what a PQ source had
  (prores_ks and libaom have no such option). Code: `_common.decision.hdr10_x265_params`,
  `_common.emit._report_dropped_hdr10_metadata`. Tests: `Hdr10StaticMetadataTests`.
- **An `export.py` preset on the GPU writes the preset's format, and its CPU fallback is the
  preset's own line.** A fixed h264/h265 preset is 8-bit with BT.709 tags whatever the source (on
  an HDR source it says so in a note, as without `--hw`), so its VideoToolbox line is built as for
  an SDR source, on the SDR curve, rather than as the Main10 HDR line the re-encoding tools use;
  otherwise `--hw` changed the delivered format and a GPU→CPU fallback changed it back. The CPU
  line recorded for that fallback carries the BT.709 tags only where `export.py` adds them (not
  `prores`, a master that keeps the source's). Code: `_common.decision.hw_preset_video`. Tests:
  `test_an_h265_preset_on_an_hdr_source_stays_the_preset_s_8_bit_bt709_format`,
  `test_the_prores_preset_s_cpu_fallback_keeps_the_source_s_tags`.
- **`--hw` and `--no-hw` are two booleans, not one dest.** The contract's `input_schema` keeps one
  property per argparse dest, and the MCP transport turns `true` into the property's flag, so a
  store_true/store_false pair on one dest published only `--no-hw`, under the name `hw`. Each flag
  has its own dest (`hw`, `no_hw`, mutually exclusive), `hw_flag()` reads the pair back, and the
  generator refuses any parser whose actions share a dest. Tests:
  `test_every_flag_of_every_parser_is_published_once_under_its_own_name`.
- **Under `--dry-run`, `hw.used` is null; `encoder` is the planned encoder.** `used` says what ran,
  and a dry run ran nothing (the same rule as `waveform.py`'s `silent`). `encoder` keeps naming the
  encoder of the planned command, as `commands` lists planned commands, and the
  `FFMPEG_SKILL_HW` note still says what the GPU will cost. Test:
  `test_a_dry_run_reports_the_planned_encoder_and_no_used`.
- **A tool that runs other tools passes the GPU choice on and reports its stages.** `render.py`
  and `batch.py` export `--hw`/`--no-hw` to their stages; `waveform.py` passes its explicit flag to
  the caption/title stage, which writes its deliverable, and folds that stage's commands and `hw`
  into its own result. `render.py` (stages and an executed plan) and `batch.py` (items, into its
  top-level `hw`, `used` null) carry what their children reported, a failed stage's `encoder` and
  `hw` included. `batch.py`'s item cache, like `render.py --cache`, keys on the GPU setting (the
  suffix is empty when every step is on the CPU, so older caches still hit), and an entry whose
  output a later run rewrote is dropped. Tests: `test_batch_never_serves_a_cached_item_across_the_gpu_setting`,
  `test_batch_s_top_level_hw_carries_its_items`, `test_a_hw_plan_executed_by_render_reports_hw`,
  `test_render_s_failed_stage_keeps_its_encoder_and_the_earlier_stages_fallback`,
  `test_waveform_passes_its_gpu_choice_to_the_stage_that_writes_the_file`,
  `test_waveform_s_no_hw_overrides_the_variable_for_its_stage_too`.
- **Apple Silicon is the hardware, not the interpreter.** An x86_64 Python under Rosetta reports
  `platform.machine()` as `x86_64` on an M-series Mac; `sysctl -n hw.optional.arm64` still reads 1
  there. Whether `-q:v` works is the ffmpeg binary's build, and an x86_64 ffmpeg that refuses it is
  re-encoded on the CPU by the fallback above, with ffmpeg's line in the note. Code:
  `_common.runner.apple_silicon`; `doctor`'s `hw.platform_ok` uses the same check. Test:
  `test_hw_runs_on_apple_silicon_hardware_under_a_rosetta_python`.
