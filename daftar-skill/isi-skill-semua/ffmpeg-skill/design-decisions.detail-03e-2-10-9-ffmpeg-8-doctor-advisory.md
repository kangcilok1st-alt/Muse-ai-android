# Design decisions detail 03e — 2.10.9 FFmpeg 8.0.1, doctor's advisory, and Python 3.9

Full 2.10.9 entries on FFmpeg 8.0.1 and doctor's advisory. Each gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. Python 3.9 support was removed in 3.0.0; that entry is the record of the deprecation, not a current floor.

## 2.10.9 — FFmpeg 8.0.1 (Ubuntu 26.04)


- **`pad.py` builds one `-filter_complex` for a clip with sound, not a `-vf` and an `-af`.** On
  8.0.1 and conda-forge's 7.1.1 (not Debian's 7.1.5 or 8.1.3), one demuxer feeding two simple
  graphs deadlocks when the audio one both delays and pads (`adelay` + `apad`); one graph reading
  both streams runs on 5.1.1, 6.1.1, 7.0.2, 8.0.1 and 8.1.3. A command
  compared with 2.10.8's differs by design. Code: `pad.main()`. Test:
  `test_pad_with_sound_is_one_filter_graph`.
- **`silence.py` never selects the sound with `aselect`.** 8.0 and 8.0.1's `aselect` passes every
  frame. Through 3.1.3 the tool tagged the kept frames with one `ametadata` and kept them with a
  second, in one graph; `asplit` + an `atrim` per range + `concat` was rejected because at
  `--max-cuts 400` its command passed Windows' 32767-character line. That one-graph render was
  replaced for #409 (3.1.5, in `design-decisions.detail-04-2-11-to-3-1-5.md`): the kept ranges now go through `cut.py`'s `--segments --accurate`
  re-cut, which trims each range from its own seeked input and runs at most 32 ranges per ffmpeg
  call, so neither `aselect` nor the long command comes back. `asegment`'s timestamp mode compares
  pts with a sample count and is right only for a stream that starts at 0. Code:
  `silence.main()`. Test: `test_silence_removal_cuts_the_sound_with_the_picture`.
- **On 8.0, 8.0.1 and 8.1.0, a multi-line `graphics.py` label goes through libass under
  `--text-render auto`**, decided after the template has wrapped its labels (so `main()` runs
  once more with the route forced). The releases are named, not probed: `--dry-run` may not start
  ffmpeg, and a git build without a release number is taken to be fixed. Code:
  `drawtext_draws_newline_glyph()`. Test:
  `test_multi_line_text_avoids_drawtext_on_releases_that_draw_the_line_break`.
- **On those releases a multi-line `overlay.py --text` is drawn one line per drawtext, at positions
  measured by a drawtext run, including under `--dry-run`.** overlay has no libass route, and
  libass would set the block differently (its lines are justified by the alignment, drawtext's are
  left-aligned in the block; its line spacing is its own). Through PR #346 overlay only warned in
  `notes`. Splitting the lines needs the block's numbers, and no multi-line drawtext on those
  releases has clean ones: every line but the last carries the box in its width. No filter can
  hand one drawtext's metrics to another either. So `drawtext_line_metrics()` measures each line
  alone: drawtext's own `print()` expression logs `text_w`, `top_a`, `bottom_d` and `lh` on a
  generated one-frame picture. The block is then rebuilt the way drawtext lays one out:
  `text_w` = the widest line, `text_h` = lh*(n-1) + the first line's top_a + the last line's
  bottom_d, lines left-aligned at x, baseline i at y + top_a + i*lh. Each line is drawn at its
  baseline (`y_align=baseline`) with the caller's x/y expressions, `text_w`/`text_h` replaced by
  those numbers. The outlines of all lines go first and the text second, as one drawtext draws
  them; otherwise a descender's outline covers the next line. `--box` is drawn once, by the first
  line, at the block's size (`boxw`/`boxh`). The result is bit-identical to one multi-line drawtext
  on 8.1.3 and 6.1.1 at every position tested, with and without `--box`. The 8.0.1 output is
  bit-identical to 8.1.3's single drawtext with DejaVu Sans. The cost of measuring is one small
  ffmpeg run, also under `--dry-run`, because a plan with guessed positions would not be the
  run's plan. Not exact: a font whose glyph boxes are not whole pixels (unhinted, e.g. FreeSerif
  Bold Italic) sits one row lower, because drawtext reports `top_a` rounded up. A fixed release
  plans the single drawtext it always did, byte for byte. Code: `overlay.per_line_drawtext()`,
  `_common.drawtext_line_metrics()`. Tests: `test_overlay_per_line_route_draws_what_one_multi_line_drawtext_draws`,
  `test_overlay_multi_line_text_draws_no_box_at_the_line_break`,
  `test_multi_line_text_avoids_drawtext_on_releases_that_draw_the_line_break`.

## 2.10.9 — doctor's FFmpeg advisory and the Python 3.9 deprecation


- **The FFmpeg CVE advisory is a warning, never a failure, and never says "vulnerable".** `doctor`
  sees only the upstream number in `ffmpeg -version`, and distributions backport fixes under it
  (Ubuntu `8.0.1-3ubuntu2`, Debian `+deb13u1`), so the line says the build is older than the first
  upstream release with the fix and that a distro may have backported it. It names an update command.
  `ok`, each tool's `usable` and the exit code stay what the capabilities say: an advisory that
  failed doctor would fail every patched distro build. Code: `_contract.ffmpeg_security()`.
  Tests: `test_ffmpeg_security_compares_with_the_fix_on_the_version_s_branch`,
  `test_doctor_advisory_is_a_warning_never_a_failure`.
- **A version on a branch with no fixed release is compared with the oldest release that has the
  fix.** security.html lists CVE-2026-8461's fix under 9.0, 8.1.2 and 8.0.3 and under no 7.x or 6.x
  release. Read literally, "older than the fix on its branch" would leave 6.1 and 7.1 (Ubuntu 24.04,
  Debian 13) silent. The line for them says no release on their branch is listed with the fix,
  which is what the page shows; it does not claim the old branch has the bug. A version that is not
  a release number (`N-12345-g…`, a dated git build) is `unknown` and gets no line.
- **The table is hand-maintained and offline.** It is the list on ffmpeg.org/security.html on the
  date in `FFMPEG_ADVISORIES_CHECKED`, and only CVEs that page lists go in. Fetching it at run
  time would break `execution.network: false`, and a stale table only means a missed warning, not
  a false one. Test: `test_ffmpeg_advisory_table_is_dated_sourced_and_documented`.
- **The Python 3.9 deprecation is on stderr only; the FFmpeg advisory is in the document too.**
  Every deprecation warning has been a stderr line (`--crf` in 1.10), and the machine-readable
  form is `contract --json`'s `deprecated`. The FFmpeg advisory is about the machine, which is what
  `doctor --json` describes, so it has a key (`ffmpeg_security.warnings`). The 3.9 floor and CI's
  3.9 job stay until 3.0. 3.0.0 removed the support and these tests; the refusal is pinned by
  `test_3_0_removed_python_3_9_and_ffmpeg_5_on_every_surface` and
  `test_doctor_reports_an_unsupported_python_or_ffmpeg_and_fails`.
