# Design decisions detail — AAC coder, bars warning, look frame, stdin, small frame/Lanczos (after 4.3.0–4.3.4)

Full text of the sections below, from `design-decisions.detail-10-3-10-to-4-5.md`, which summarises them so it stays readable in one pass. Each entry gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. When a decision changes, edit it here, in the file that holds it.

## After 4.3.0 — the AAC coder is named from FFmpeg 9.1 on (#659)


- **Every AAC track is written with `-aac_coder fast` on FFmpeg 9.1 and later.** 9.1 changed
  the encoder's default to a new coder (`nmr`). Measured on `9.1-essentials_build-www.gyan.dev`:
  mono at 192k behind 0.1 s or 2.5 s of silence never returned (a 48-byte file after the time
  limit), while 64k to 160k, 256k, the same sound as stereo, a 1.0 s delay, and `-aac_coder
  twoloop` or `fast` at 192k all ended in 0.2 s. 4.3.0 named `twoloop`, the default up to 9.0.
- **`twoloop` does not end either; `fast` does (2026-11-28).** Two retimed mono tracks (`fit.py
  --method speed` to 0.91x and `speedramp.py` 2x over the first second, both led by `adelay`)
  ran past 900 s on 9.1 with `twoloop`. Taken apart on the same build
  (`.github/scripts/ffmpeg_next_tempo_probe.py`, which the "ffmpeg next" probe now runs too): the filter chain alone
  wrote its WAV in 0.0 s, and that WAV encoded to AAC never ended with `twoloop` at 160k or 192k
  nor (for the 0.91x track) with the default coder; `fast` ended in 0.1 s on every case, mono and
  stereo, as did `twoloop` on the same sound as stereo. So the pin names `fast`. Its quality is the
  encoder's own fast search, a little below `twoloop` at the same bitrate; a caller who wants
  another coder names it, and a command that names one keeps it. It is not a bitrate or channel
  rule: the cases that end and the ones that do not were found by trying, and a rule drawn
  around them would be a guess about an encoder that is not ours.
- **It is one step on the path every command takes** (`runner.pin_aac_coder` in `run`), not an
  argument added in the 25 tools that write AAC: a new tool cannot forget it, and the plan under
  `--dry-run` shows it. Older builds get the command they always got, so no golden command
  changes there; on 9.1 a test that pins a whole argv applies `pin_aac_coder` to the expected one,
  as it applies `bt709_tag_args()` (#659: `test_waveform_without_image_is_byte_identical_to_1_15`
  failed with the pin forced on, the one such test found). A command that names a coder keeps it.
- **To be removed, not kept:** when a 9.x release returns from the probe's 192k mono case and
  the two retimed tracks with its default coder
  (`.github/scripts/ffmpeg_next_probe.py`, run from the "ffmpeg next" workflow), the pin gets an
  upper version. CI installs a pinned FFmpeg on Windows (9.1.0 since this was closed); the feed's
  newest is read by that workflow on demand before the pin moves.
- Pinned by `test_an_aac_track_names_the_coder_that_ends_from_ffmpeg_9_1`
  (tests/test_orchestration.py).
- **The rest of the 9.1 run was the tests, not the tools.** Read from the one full Windows run on
  9.1.0 (job log of run 44835283620) and reproduced here on 6.1.1 where the cause is not the
  build:
  - `sync.py --replace-audio` and `verify.py --quick` running to their limit were the coder
    above; with the pin both end on 9.1 (the probe's run after #660: 1.8 s, 1.2 s, verify exit 0).
  - The three tests that added up AAC packet durations were changed in #660 (9.1 writes a full
    last packet and states the discard; a decoder returns the samples asked for).
  - `test_multicam_switch_energy_picks_the_loudest_camera`: its two cameras shared no sound (a
    440 Hz tone each, loud and quiet swapped), so the alignment put camera 1 6.017 s late on
    6.1.1 too, lining up the loud halves, and every late window was a tie between two tones at
    0.01 that the encoder's noise decided (9.1 gave 10.25-12 s to camera 0). The cameras now hear
    one scene, 6 dB apart; the test asserts the 0 s alignment, which the old pair fails on any build.
  - `test_loudness_keeps_each_sound_where_its_picture_is`: four equal beeps measure a range of
    0.10 LU, and loudnorm runs dynamic for a range of 0 at any target (`loudnorm_mode`, the same
    rule as af_loudnorm.c). The -30 run came out dynamic on 9.1; with the target, true peak and
    threshold all far from their limits, a range read as 0 is the one input that does that, so it
    is the likely cause, not a measured one. The first two beeps are now 6 dB down (1.7 LU) and
    the test asserts a range of at least 1 LU; a failure prints each run's mode, range and ceiling.
  - Swept with the pin forced on for every version (a scratch copy, `>= (9, 1)` replaced by
    `True`, on 6.1.1, which has the `twoloop` coder): test_contract and test_audio's
    waveform/audiogram tests. One test failed, the waveform argv above, and now follows the pin.
- **What only Windows CI on 9.1 confirms:** that these two tests pass there, and that nothing else
  in the suite fails on 9.1 now that the coder is pinned. The suite has not run whole on 9.1 since
  #660; the pull request that moved the pin to 9.1.0 is that run.

## After 4.3.3 — a picture that is mostly bars is said, not changed (#665)


- **`picture_small_in_frame` is a warning, and the default stays `pad`.** A clip of one shape in a
  frame of the other (9:16 in 16:9, or the reverse) fills 32% of it. The file is what the preset's
  frame asks for, so `verified` stays true and nothing is refused: a preset is a delivery
  specification, and cropping, or choosing another preset for the caller, would be a guess about
  what they mean to deliver. What was missing is the sentence: how much of the frame the picture
  fills, and the two other outcomes (`--fit crop`; a preset of the source's shape).
- **The line is half of the frame.** Below it the bars are most of what a viewer sees. A 16:9 clip
  in a square frame fills 56% and says nothing; 4:3 in 16:9 fills 75%.
- **A blurred background says nothing.** `--pad-fill blur` and `fit --fit blur` are asked for by
  name and are the look a caller chose for exactly this case.
- **One place:** `decision.pad_filters`, where `export.py` and `fit.py` build a solid-colour pad, so
  `render.py`'s fit stage says it too. Pinned by
  `test_a_picture_that_is_mostly_bars_in_the_frame_is_said` (tests/test_delivery.py).

## After 4.3.4 — a frame to look at is the source's pixels


- **`look.py --at` treats `--width` as an upper bound.** A sheet's width is a layout choice; a
  single frame is evidence, and enlarging it invents pixels (and tripled the file: 2.1 to 2.4 MB
  for a 720x1280 frame). `--width 400` on a 1920-wide source still gives 400; `--width 4000`, or
  the default 1280 on a 720-wide source, gives the source's width. Sheets and `--compare` images
  are unchanged. Pinned by `test_a_frame_taken_to_look_at_is_not_enlarged` (tests/test_delivery.py).

## After 4.3.4 — no child is given the caller's stdin (#664)


- **Every process this skill starts has `stdin=DEVNULL`**: sibling scripts (`run_tool`,
  `verify.py`'s steps) and every ffmpeg/ffprobe child started through `child_kwargs`. None of them
  reads stdin (ffmpeg runs with `-nostdin`), and under the MCP server the caller's stdin is the
  client's JSON-RPC pipe. On Windows a Python child that inherited it did not finish exiting while
  the client held it open, so from 3.10.0 (worker-thread dispatch) no `tools/call` was answered
  until the client hung up.
- **The stdio tests read an answer before closing stdin.** The earlier ones closed it first, which
  is the one sequence the defect did not show in. Pinned by
  `test_mcp_answers_a_tool_call_while_the_client_keeps_its_pipe_open` (tests/test_contract.py).

## After 4.3.4 — a small frame is said, and an enlargement is Lanczos (owner's request)


- **`fit.py --aspect` alone still keeps the source's size.** That is the earlier decision (a 9:16
  from 1920x1080 once came out 1920x3414, enlarged 3x unasked) and it stands: a 1280x720 clip made
  9:16 is 406x720. What was missing is the next sentence. When `--aspect` alone made the frame
  smaller than the source and narrower than the usual delivery frame of its shape (1080 wide for
  portrait and square, 1920 for landscape), a note names the frame written and the `--width` that
  gives the usual one, with the factor it enlarges by. The default is not changed: it would change
  the size of every such result in 4.x.
- **A frame larger than the picture is enlarged with Lanczos** (`-sws_flags lanczos`) in `fit.py`
  and `export.py`, in place of swscale's default bicubic. Added only where the frame is larger than
  the displayed picture on either side, so every other command is the one it was. It does not
  restore detail a 406x720 crop does not have (2.7x to 1080x1920); it keeps edges from softening
  further. A learned upscaler needs a model file and is outside what this skill ships.
- **`audio.py --mute` removes the sound in one call** (same request): the picture and its
  subtitles are copied and no sound track is written. The one way before was `proxy.py --no-audio`,
  which re-encodes the picture; on the 24-request benchmark the three small models spent their 20
  turns looking for a direct option. Nothing else is done in that run, and a sound-only input or
  output is refused. Pinned by `test_the_sound_is_removed_in_one_call`.
- **`fit.py --fade-in S --fade-out S` fades picture and sound together, from and to black.** The
  names are the ones four of five models wrote when asked blind with only the tool names (they put
  them on `render.py`, which takes a project; `fit.py` is where one clip's picture and sound are
  already re-encoded over a known length). `audio.py --fade-in/--fade-out` stays the sound-only fade.
  The fade is the last filter, on the delivered frame, and the fade-out ends at the output's length.
- **`export.py --duration S` keeps the first S seconds** (three of five wrote that for "a Reel of
  the first 15 seconds"). A preset's own maximum still applies, and `--max-mb` sizes for the
  shorter length. Pinned by `test_a_fade_and_a_delivery_length_are_options`.
- **SKILL.md's "make it vertical" row asks for `--width 1080`**, so the first call writes 1080x1920.
- Pinned by `test_a_small_frame_is_said_and_an_enlarged_one_is_enlarged_with_lanczos`
  (tests/test_delivery.py).
