# Design decisions detail 03d — 2.10 geometry, accurate cuts, delogo, and video layers

Full 2.10 entries on geometry, accurate cuts, delogo and video layers. Each gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. One line below is superseded: a stream copy no longer defaults to `make_zero` — since 3.0.0 a single `.mp4`/`.mov` copy keeps its edit list, and `--no-edit-list` restores `make_zero`.

## 2.10.7 — geometry uses the displayed frame


- **A 90° or 270° rotation is applied before a tool measures or places a rectangle.** ffmpeg
  autorotates on decode, so the filter graph sees the picture the player shows, not the stored
  width and height. `probe.py` still reports the stored size plus `rotation` (that pair is what
  a stream copy keeps). `cropdetect.py`'s `source_width`/`source_height`, its crop rectangle and
  its motion points are the displayed frame, which is the frame `crop.py` checks. `broll.py`
  scales the cutaway to that frame. `overlay.py --scale-percent` and `--platform` margins, and
  `look.py --safe`'s aspect note, use it too. Tools that already swapped (`fit`, `crop`,
  `redact`, `caption`, `graphics`, `join`, `multicam`, `proxy`) are unchanged. Code:
  `cropdetect.main()`, `broll.main()`, `overlay.main()`, `look.main()`. Tests:
  `test_cropdetect_reports_the_displayed_frame_of_a_rotated_source`,
  `test_broll_sizes_the_cutaway_to_the_displayed_frame`,
  `test_overlay_scale_percent_uses_the_displayed_width`,
  `test_overlay_platform_margins_use_the_displayed_frame`,
  `test_look_safe_compares_the_displayed_aspect_of_a_rotated_source`.

## 2.10.5 — an accurate cut starts its picture at 0


- **`cut.py --accurate` on a video does not pass `-avoid_negative_ts make_zero`.** The
  flag shifts every stream so the earliest timestamp is 0. On a re-encode that timestamp
  is the AAC encoder's priming (1024 samples, 21.3 ms at 48 kHz) or, with B-frames, a
  negative video decode time further back, so the picture started after 0 and the sound
  at 0 (#336). `fit.py --fps` then snapped the gap and changed the frame count. Dropping
  the flag leaves the first frame at 0 when `--start` lands on a frame. A start between
  frames begins on the next source frame. On FFmpeg 6.1 that frame's timestamp is 0; on
  7.1, the Homebrew build and the Windows build it keeps about one frame (0.033 s), the
  grid the decoder already had. Moving the picture alone to erase that frame would leave
  the sound a frame ahead. An MP4/MOV edit list still hides the priming, so the sound
  presents with the picture; a Matroska file keeps the priming packet at a negative time
  and the picture at 0. A source whose audio starts late keeps that offset. Audio-only
  `--accurate` still uses `make_zero`: the sound is padded from 0 (`aresample=async=1:first_pts=0`,
  since #462 A46; `asetpts=PTS-STARTPTS` before it dropped a late sound's offset), and the
  flag is what folds the priming into the length `precision: codec_frame` reports. A stream
  copy is unchanged
  (`make_zero` by default, `--edit-list` to hide the keyframe's pre-roll). Code:
  `cut.cut_one()`. Test: `test_an_accurate_reencode_starts_the_picture_at_zero`.

## 2.10.5 — a fixed logo comes off with redact.py --mode delogo


- **`--mode delogo` is a mode of `redact.py`, not a 43rd script.** The operation is the one
  redact already has: a caller-supplied rectangle, applied to the whole clip, with no search
  for the region. A new tool would restate that and move the script count the 1.16 and 1.17
  entries keep at 42. Blur and pixelate obscure the box; delogo fills it from the surrounding
  pixels (ffmpeg's `delogo`). It is a border blend. Inpainting, a logo that moves, and
  burned-in text whose position changes are out of scope, same as a face the caller did not
  box. Code: `redact.main()`. Tests: `test_delogo_interpolates_a_fixed_rectangle_and_refuses_the_frame_edge`,
  `test_delogo_refuses_a_10_bit_source`.
- **The box must leave a 1 px ring, because `delogo` expands it by a band that is no longer a
  flag.** On 5.1 through current the filter sets `band = 1`, grows the rectangle by that ring
  and refuses the frame when the ring leaves it (`x < 1`, `y < 1`, or `x + width` / `y + height`
  flush with the far edge). Passing `band` is an error on 6.1 ("Option not found"), so the tool
  does not expose it. An HDR or 10-bit source is refused up front: the filter's pixel formats
  are 8-bit YUV, and letting ffmpeg insert a scale would flatten the picture without saying so.
  Code: `redact.main()`. Tests: the two named above.

## 2.10.0 — a video layer in a project


- **`overlays[]` refuses `video` beside another layer kind, and only that combination.** A video
  layer is a fourth kind next to `logo`/`image`/`text`, as `overlay.py`'s `--logo`/`--image`/
  `--text`/`--video` are one mutually exclusive choice. An entry with a logo, an image and text
  together still draws the first of them (logo, then image, then text), as every release before
  #326 did: refusing those too would refuse projects 2.8.6 rendered. Making every combination a
  refusal is a separate change. Code: `render.check_overlay()`. Test:
  `test_render_video_overlay_refusals_and_dry_run_plan`.
- **`chromakey_similarity`/`chromakey_blend` without `chromakey` are refused in a project, though
  `overlay.py` accepts the flags alone.** The tool ignores them silently there; a project key that
  does nothing is what review 9 made a refusal (`OBJECT_KEYS`). A `chromakey*` key without
  `video` is refused as `overlay.py --chromakey` without `--video` is. Code:
  `render.check_overlay()`. Test: `test_render_video_overlay_refusals_and_dry_run_plan`.
- **A missing layer file is refused before the first stage, under `--dry-run` too.** No earlier
  stage writes an overlay video (it is the caller's file, like a clip source), so it is not a
  pending intermediate and a plan for it is no plan. A missing `image` is unchanged: a dry run
  still plans it and a real run fails in the overlays stage. Code: `render.main()`. Test:
  `test_render_video_overlay_refusals_and_dry_run_plan`.
