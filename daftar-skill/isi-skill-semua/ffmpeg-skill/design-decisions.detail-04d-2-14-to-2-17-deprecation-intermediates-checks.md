# Design decisions detail — 2.14.0–2.17.4: FFmpeg 5.x deprecation, intermediate presets, dropouts row, declick fade, Windows font path

Full entries moved verbatim from `design-decisions.detail-04-2-11-to-3-1-5.md`, which holds the short form and the current forms: 2.14.0's deprecation and 2.15.0's
`veryfast` below are superseded (3.0.0 removed FFmpeg 5.x; the intermediate preset is
`superfast`, 2.16.0). Each entry gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. When a decision changes, edit it here, in the file that holds it.

---

## 2.14.0 — the FFmpeg 5.x deprecation


- **FFmpeg 5.x is deprecated, not dropped.** The 5.x branches date from 2022. Debian 12 still
  ships 5.1, so raising `requirements.ffmpeg` is a break and waits for 3.0, which requires 6.1
  (Ubuntu 24.04's). Until then 5.0 keeps working, CI keeps its 5.1.1 job, and the version-specific
  workarounds stay. It follows the Python 3.9 route: an entry in `contract --json`'s
  `deprecated`, and one stderr line from `doctor` and the `npx` installer when `ffmpeg -version`
  reads 5.x, never a key in `doctor --json` and never a failure. A git snapshot's version is not a
  release number and gets no line, the same rule as the security advisory. 3.0.0 removed
  the support and these tests; the refusal is pinned by `test_3_0_removed_python_3_9_and_ffmpeg_5_on_every_surface`
  and `test_every_tool_refuses_an_ffmpeg_older_than_6_1`.

## 2.15.0 — render.py's intermediate stages encode with veryfast


- **Only a stage whose output an encoding export re-encodes gets the faster preset.** (x265 on
  the HDR path takes the same `--preset` and the same reasoning.) What a
  caller keeps is export.py's encode, at its own preset; an x264 stage before it at `medium`
  spent about twice the time for detail the export re-encodes anyway. Measured on a 30 s 1080p
  reels render: 51.8 s → 41.7 s on FFmpeg 8.0.1, SSIM 0.997 between the two deliveries. Without
  an export stage, with `--stop-after` before it, or with a `copy` export, a stage's output is
  what the caller keeps, so it stays at the stage's own default. `--fast` (veryfast everywhere)
  and a stage's own `--preset` still win, and `--intermediate-preset medium` turns it off. The
  preset is part of each stage's arguments, so a `--cache` entry made at `medium` is not reused
  for a `veryfast` run. Code: `render.sh()`, `INTERMEDIATE`. Test:
  `test_render_intermediate_stages_use_veryfast_only_before_an_encoding_export`.

## 2.16.0 — intermediates at superfast, not ultrafast


- **`superfast` is the default intermediate preset; `ultrafast` is not.** Measured on a 30 s
  1080p reels render, with SSIM against a lossless reference of the same frame and captions:
  veryfast 33 s / 0.9863, superfast 30 s / 0.9868, ultrafast 26 s / 0.9814 (FFmpeg 8.0.1; on 6.1
  veryfast and superfast took the same time). superfast loses nothing the export keeps.
  ultrafast's last 4 s cost a visible step in quality, which the export cannot win back.
  Test: `test_render_intermediate_stages_use_veryfast_only_before_an_encoding_export` (its name
  is from 2.15; it asserts the current default).

## 2.17.0 — check.py --content's dropouts row


- **A dropout is a short gap of digital silence with sound on both sides, and it only WARNs.**
  The silence row measures a share of the running time, so 0.2 s of lost audio at a join (3%
  of a 6 s clip) passed. The new row counts gaps at or below -80 dBFS lasting 20 ms to 1 s,
  more than 50 ms from either end. -80 dB, far below the silence row's -50 dB, keeps a
  recording's own pauses (room tone at around -60 dB) out. A gap still open at the end is a
  tail, and one at the very start is a lead-in. The pass pads the audio with 2 s of zeros
  first, because audio that ends before the video would otherwise close its silent tail at
  its own EOF, inside the container's duration, and count as a dropout. A noise gate does make such gaps on purpose,
  which is why the row never FAILs and its fix says so. It costs one audio-only decode, because
  a second silencedetect in the main pass logs under the same name as the silence row's, and
  their lines could not be told apart. Code: `_common.probe._detect_dropouts()`. Test:
  `test_check_content_dropouts_row`.

## 2.17.2 — cut.py fades the sound at every --segments join it re-encodes


- **A re-encoded `--segments` join fades the sound 20 ms on each side, by default.** Two cuts
  butted together leave a step in the waveform wherever the sound was not at zero on both sides,
  and a step plays as a click. Measured on a 440 Hz tone, the step at the join was 14x the tone's
  own largest sample-to-sample change. 20 ms is too short to hear as a dip and long enough to
  remove the step. Only the sides that meet another segment are faded: the file's own start and
  end stay as cut. A stream-copy join copies the sound and cannot fade it without re-encoding the
  sound, which would make a lossless join lossy, so it is left as it was. The result's
  `declick_ms` reports the fade (null when no join was re-encoded), and `--no-declick` restores
  the butt join. `silence.py` gets no declick fade: it cuts inside silence, where the sound is already
  near zero on both sides (its render later moved to `cut.py`'s re-cut, 3.1.5 in detail-04h). Code: `cut._join_chunk()`, `DECLICK_S`. Test:
  `test_cut_segments_join_is_faded_so_it_does_not_click`.

## 2.17.4 — a non-ASCII font path on Windows


- **drawtext gets an ASCII font path on Windows, by short name or by copy.** FreeType opens
  `fontfile=` with the C runtime's ANSI `fopen`, so on Windows a font under a folder with a
  non-ASCII name does not load. On PR #365's runner (gyan.dev 9.0.2) the same font failed under
  `compat dir ünïcode` and loaded under an ASCII folder, with or without a space in the name and
  whatever the working directory. The 8.3 short form names the same file and is used when the
  drive keeps short names. Otherwise the font is copied into the run's private drawtext folder
  under a hashed ASCII name, recorded as `font_path_copied`, and removed with that folder when the
  run ends. A plan binds the user's font, not the copy. libass (`subtitles=`, `ass=`, `fontsdir=`)
  opens its files through FFmpeg and is not affected. Code: `drawtext.drawtext_fontfile()`.
  Tests: `WindowsFontPathTests`, `test_filter_paths_with_drive_colon_spaces_and_unicode`.
