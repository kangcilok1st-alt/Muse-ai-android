# Design decisions detail — 2.8 cuts that say what they did, geometry, accurate cuts, delogo, video layers, FFmpeg 8.0.1

Behaviours from 2.8.0–2.10.9 that look like bugs but are decisions. This file is the short
form, in current terms; the full entries — rationale, measurements, code and test names —
are in the detail files at the end. Report one only if its rationale no longer
holds, and say which sentence is wrong. When a decision changes, edit it in the file that
holds it.

## Current defaults first (3.0.0 replaced the 2.x ones)

The five changes decided in 2.8.0 applied in 3.0.0, so the 2.x entries that argue for the
old defaults are history, not instructions. Python 3.9's removal, decided later, is last:

- A single `.mp4`/`.mov` stream copy **keeps its edit list** by default, hiding the
  keyframe pre-roll; `--no-edit-list` restores `-avoid_negative_ts make_zero`, which shows it.
- A re-encoded cut of an SDR HEVC source **stays HEVC** by default; `--no-keep-hevc`
  restores x264. An HDR/HLG/BT.2020 source takes the same Main10 line either way, and
  `--codec` always wins.
- The VFR guard is **`sampled`** by default: a stream copy is refused on measured frame
  timing, not the whole-file `r_frame_rate`/`avg_frame_rate` average. `--vfr-guard average`
  restores the 2.x guard; `off` samples but still copies. VFR confined to the unsampled
  stretches is missed by `sampled` — accepted, because a copy is lossless and `--accurate`
  is always available.
- `keyframe_snapped` means the presented start moved (the old `start_snapped`), and
  `precision` means the least exact segment (the old `least_exact_precision`).
- Python 3.9 support, deprecated in 2.10.9 on stderr only, was removed in 3.0.0; the
  floors are Python 3.10 and FFmpeg/ffprobe 6.1 (detail-01e).

## 2.8.0 — cuts that say what they did

- **Measured per segment, beside the request.** `start_snapped` is true when a copied
  picture starts more than a frame from its requested start, or when that start could not
  be measured — an unknown start is never claimed exact, and the copy is not re-encoded
  for it. It is `null` under `--dry-run`: a planned copy has not landed anywhere.
  `segment_precision` lists every segment; the precisions differ only for an audio-only
  join of copied and re-encoded parts, because a video join re-cuts every segment when
  one part re-encodes. `requested_segments`/`requested_duration` and `expected_duration`
  stay the request clamped to the media's duration; a segment ending with its video (less
  than a frame of sound trimmed) shows in `duration_delta_seconds` and a note, not in a
  changed request.
- **A join that re-encoded is not reported as a copy.** When the concat demuxer's stream
  copy fails and the join re-encodes, the run reports `hybrid` and `concat_fallback`, and
  `reencode_reason` lists every cause — `--codec` is named even when `--accurate` already
  forced the re-encode. In `batch.py`, `cut_stream_copy` keeps its shape (callers compare
  it whole); the reasons are the sibling `cut_reencode_reasons` per row and as top-level
  counts, `{}` when no call re-encoded, `null` when no `cut.py` step ran, and `unknown`
  for a row served from a 2.x cache that recorded no reasons.
- **A `--segments` join copies only identical parts, otherwise it re-cuts from the
  source.** The concat demuxer takes the first part's parameters for every part, so the
  copy join needs matching per-stream signatures (codec parameters, rotation, colour
  tags, extradata hash). No sum of part durations predicts the join — each part carries a
  start offset the demuxer drops — so the result is measured instead. The fallback never
  joins the parts (a copied part's pre-roll and audio tail left a hole even after a
  rebase); it re-cuts every segment from the source.
- **B-frame copy joins snap both ends of every part to keyframes and verify by
  demuxing.** The exact design is `.mp4`/`.m4v`/`.mov` parts that keep their edit list and
  end at the end keyframe's **dts**; each end is judged against `--tolerance` on its own.
  Open GOPs cannot be cut this way — iPhone "High Efficiency" HEVC is open at every
  keyframe, so its joins re-encode. The check is the backstop for what the design does
  not model (Matroska parts, unusual GOP shapes), and only copied parts are copy-joined:
  parts encoded one by one leave an AAC frame's hole at every join. A source whose frames
  do not reorder cuts its parts as 2.5.1 did (`make_zero`, `-t end-start`, no end snap),
  because without reordering a cut in decode order is already exact; the join is still
  checked.
- **Snaps only ever add material.** An end snaps to the keyframe at or after it, never
  earlier; past `--tolerance` the join is re-cut. An end in the last GOP has no keyframe
  after it, stays where asked, and is not a tolerance miss even under `--tolerance -1`.
  A later B-frame segment starting between keyframes is re-cut without trying the copy —
  its hidden pre-roll is crushed at the join — so `--tolerance -1` means "never for a
  keyframe snap", not "never"; the docs advise a keyframe start or an `.mkv` output. A
  tolerance re-cut names `nearest_keyframes` for each such segment, and
  `lossless_alternative` stays single-segment.
- **The join is checked, picture and sound.** The step at a join must be the one its parts
  predict, within 1 ms, read from each part's container and picture times; steps inside a
  part stay within (frame/2, 1.5 × frame). Sound is checked against picture part by part
  by matching audio packet hashes to the source: more than 5 ms from the video's shift
  fails and re-cuts. A part with no unique run (silence, a periodic tone, too short) is
  unmeasured (`null`), not failed — silence makes the check blind there. The stream hashed
  is the one the join actually copied (FFmpeg copies the most channels, not always `a:0`),
  and an MPEG-TS source's AAC is hashed without its ADTS header.
- **Packet reads stay around the segments.** One ffprobe per merged window
  `[start − M, end + M]`, M = max(10 s, 2 × `--tolerance`), widened ×4 up to three times
  until the plan has its GOPs, then the whole file. The first window never seeks (a seek
  skips an edit-listed MP4's negative-pts keyframe), and a window's end is never taken
  for the file's end. A checked join is written as a hidden sibling of the output and
  renamed into place under the output's lock, so a failed check never costs an
  `--overwrite` target.
- **The re-cut is frame-exact and keeps one clock.** Each segment runs from the first
  frame at or after its start to the first at or after its end, the video trim half a
  frame before those points, `-r` set to the source's `r_frame_rate`. Both streams shift
  by one constant — never a per-stream rebase, which moved late audio early — and the
  audio is padded to the segment origin. The re-cut seeks a second early, because the MP4
  demuxer seeks over raw decode times and an input `-t` stops before late-stored
  B-frames. At most 32 segments per ffmpeg call, chunked through Matroska with PCM audio
  (AAC priming per chunk put video 23 ms behind audio); a chunked join restates the
  `hvc1` tag into `.mp4`/`.mov`/`.m4v`, because the copy out of Matroska writes `hev1`,
  which Apple players refuse.
- **A time written in milliseconds is the frame it reads back to (#653).** A start or end
  within half a millisecond of a frame cuts on that frame; further away it begins on the
  next one. `requested_start`/`requested_end` stay what was asked. The rule is for named
  positions (`decision.on_frame`: `cut.py`, `freeze.py --at`, `broll.py --at`,
  `speedramp.py` bounds), never lengths — `fit.py --duration` is unchanged.
- **Refusals and reported-not-repaired.** A video cut or segment shorter than one frame
  is refused (`kind: input`, before ffmpeg runs); a cut to an audio output is not, because
  sound has no frame. An A/V start skew is reported (`av_start_skew_seconds`, always), not
  repaired; a note names `--accurate` (and dropping `--no-edit-list`, for a single
  `.mp4`/`.mov` copy whose start snapped) only on a
  stream copy whose skew differs from the source's own where its picture starts — a track
  late by design is what was asked for, and a re-encode gets no note. Where a copy begins
  is measured with the same seek ffmpeg makes (`ffprobe -read_intervals`, plus the
  earlier seek for demuxers without `AVFMT_SEEK_TO_PTS`), never modelled from dts, and
  `stored_preroll_seconds` is read from the source's packets, not the output. Microsecond
  `-ss`/`-t` and the `--accurate` seek margin are defect fixes: both only make the output
  what was asked. A segment whose sound outruns its picture ends with the video under a
  frame past its end, holds its last frame for more, and the last segment keeps the
  source's tail; `--accurate` joins in one encode so no AAC-frame hole opens at a join.

## 2.10 — geometry, accurate cuts, delogo, video layers

- **Geometry uses the displayed frame (2.10.7).** A 90°/270° rotation is applied before a
  tool measures or places a rectangle, because ffmpeg autorotates on decode. `probe.py`
  still reports the stored size plus `rotation` — that pair is what a stream copy keeps.
  `cropdetect.py`, `broll.py`, `overlay.py` (`--scale-percent`, `--platform` margins) and
  `look.py --safe` use the displayed frame; tools that already swapped are unchanged.
- **An accurate cut starts its picture at 0 (2.10.5).** Video `--accurate` does not pass
  `-avoid_negative_ts make_zero`: on a re-encode the earliest timestamp is AAC priming or
  a negative B-frame decode time, so the picture started after 0. A start between frames
  begins on the next source frame, which on some FFmpeg versions keeps about one frame of
  timestamp — moving the picture alone would put the sound a frame ahead. An MP4/MOV edit
  list hides the priming; Matroska keeps the priming packet at a negative time. Audio-only
  `--accurate` still uses `make_zero`, with the sound padded from 0 so a late track keeps
  its offset.
- **A fixed logo comes off with `redact.py --mode delogo` (2.10.5)** — a mode of the tool
  that already takes a caller-supplied rectangle, not a new script. It is a border blend:
  inpainting, a moving logo and shifting burned-in text are out of scope. The box must
  leave a 1 px ring, because `delogo` expands it by `band = 1` and refuses a ring that
  leaves the frame; `band` is not exposed (passing it errors on 6.1). An HDR or 10-bit
  source is refused up front rather than silently flattened to 8-bit YUV.
- **A video layer in a project (2.10.0).** `overlays[]` refuses `video` beside another
  layer kind, and only that combination: logo+image+text together still draws the first,
  as projects before #326 rendered. `chromakey_similarity`/`chromakey_blend` without
  `chromakey`, and any `chromakey*` key without `video`, are refused in a project though
  `overlay.py` accepts the flags alone — a project key that does nothing is a refusal. A
  missing video layer file is refused before the first stage, `--dry-run` included; a
  missing `image` is unchanged (planned in a dry run, failing in the overlays stage).

## 2.10.9 — FFmpeg 8.0.1 and doctor's advisory

- **`pad.py` builds one `-filter_complex` for a clip with sound**, not a `-vf` and an
  `-af`: on 8.0.1 and conda-forge's 7.1.1 one demuxer feeding two simple graphs deadlocks
  when the audio one both delays and pads.
- **`silence.py` never selects the sound with `aselect`** (8.0/8.0.1's passes every
  frame). Kept ranges go through `cut.py --segments --accurate`, at most 32 ranges per
  ffmpeg call, so neither `aselect` nor the long `asplit`/`atrim` command returns.
  `asegment`'s timestamp mode is right only for a stream starting at 0.
- **Multi-line text on FFmpeg 8.0, 8.0.1 and 8.1.0** (named releases, not probed, because
  `--dry-run` may not start ffmpeg; a git build without a release number is taken to be
  fixed): a `graphics.py` label goes through libass under `--text-render auto`, decided
  after wrapping. `overlay.py --text` has no libass route — libass would set the block
  differently — so each line is drawn by its own drawtext at positions measured by a
  drawtext run, including under `--dry-run`; outlines first, text second, `--box` drawn
  once at the block's size. The result is bit-identical to one multi-line drawtext on
  fixed releases, except a font with non-whole-pixel glyph boxes sits one row lower.
- **Doctor's FFmpeg CVE advisory is a warning, never a failure, and never says
  "vulnerable".** Doctor sees only the upstream number and distributions backport fixes
  under it, so the line says the build is older than the first upstream release with the
  fix and names an update command; `ok`, `usable` and the exit code stay what the
  capabilities say. A branch with no fixed release is compared with the oldest release
  that has the fix, without claiming the old branch has the bug; a non-release version is
  `unknown` and gets no line. The table is hand-maintained and offline, dated in
  `FFMPEG_ADVISORIES_CHECKED`: fetching it would break `execution.network: false`, and a
  stale table means a missed warning, not a false one. The advisory is in `doctor --json`
  (`ffmpeg_security.warnings`) because it describes the machine.

## Detail Files

Full entries. Open one with `muse.read` when a report touches its entries, or
grep across all of them.

- [design-decisions.detail-03a-2-8-cut-reporting-copy-join.md](design-decisions.detail-03a-2-8-cut-reporting-copy-join.md) — 2.8.0: reported precision and snaps, re-encoded joins, batch reasons, identical-parts copy joins, B-frame and no-reorder parts, end snaps, hidden pre-roll, predicted join steps. Open for a cut/join report or copy-join plan that looks wrong.
- [design-decisions.detail-03b-2-8-join-checks-recut-positions.md](design-decisions.detail-03b-2-8-join-checks-recut-positions.md) — 2.8.0: audio-vs-picture join check, packet windows, checked-join placement, frame-grid re-cut, millisecond positions (#653), one-clock shift, early seek, 32-segment chunks, sub-frame refusal. Open for a join check, re-cut boundary or named-position question.
- [design-decisions.detail-03c-2-8-single-copy-skew-hevc-vfr.md](design-decisions.detail-03c-2-8-single-copy-skew-hevc-vfr.md) — 2.8.0: single-copy edit list and measured landing, nearest keyframes, microsecond seeks, A/V skew notes, HEVC and `hvc1`, VFR guard, segment past the video's end, the five defaults decided for 3.0. Open for a single copy, skew, codec or VFR-guard question; its 2.x defaults are superseded above.
- [design-decisions.detail-03d-2-10-geometry-accurate-delogo-video-layer.md](design-decisions.detail-03d-2-10-geometry-accurate-delogo-video-layer.md) — 2.10.7 displayed-frame geometry, 2.10.5 accurate cut at 0 and `redact --mode delogo`, 2.10.0 project video layers. Open for a rotated source, an accurate cut's first timestamp, a delogo box, or an `overlays[]` refusal.
- [design-decisions.detail-03e-2-10-9-ffmpeg-8-doctor-advisory.md](design-decisions.detail-03e-2-10-9-ffmpeg-8-doctor-advisory.md) — 2.10.9: `pad.py` one graph, `silence.py` without `aselect`, multi-line text on FFmpeg 8.0–8.1.0, doctor's CVE advisory, the Python 3.9 deprecation. Open for an FFmpeg 8.0.1 behaviour or a doctor advisory line.
