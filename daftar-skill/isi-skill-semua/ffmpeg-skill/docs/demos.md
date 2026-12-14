# Demo gallery

Short form: every demo below keeps its heading (so `#anchor` links still land), its preview
name, its script and the first thing to look for. The full GIF, exact command(s) and complete
"Look for" text are in the detail files at the end — open the one for the group with `muse.read`.

For a complete edit of spoken footage, follow the
[subtitled Reels walkthrough](../examples/reels-walkthrough.md).

The pictures come from `demos/footage/`: clips AI-generated with Google Veo (the people and
places in them do not exist) and a few shot on a phone. The sound is synthetic, so every pause
and level a demo measures is a fact of the build; a few demos (HDR10, a panorama, a frame
sequence) use a synthetic picture too. `reframe_talk`, `filler_en` and `pauses_en` use
AI-generated speech. Each "after" is produced by running one of this repo's scripts on its
source. Rebuild the whole page's material with:

```bash
python3 demos/build.py            # or: npm run demo
python3 demos/build.py --list     # what gets built
python3 demos/build.py --only captions_ja
```

The full-resolution `<name>_before.mp4`, `<name>_after.mp4` and side-by-side `<name>.mp4` land
in `demos/out/` (gitignored). Only the small previews are committed, and the build fails if any
of them exceeds 500 KB. In every preview the left half is the input and the right half is what
the command produced — except where the burnt-in labels say otherwise, for a demo comparing two
settings (a lossless cut against an accurate one) rather than a before against an after.

Generated-file warning: this page's demo table, commands and "Look for" text originate in
`demos/build.py` (`python3 demos/build.py --docs` rewrites `docs/demos.md` from that table, and
tests assert the two match). Regenerating restores the long single page and overwrites this
short form plus its detail split, so add a demo in `demos/build.py` first and re-split, rather
than editing a command here alone. Missing a feature you use? A `feat` PR is expected to add a
demo here and in `demos/build.py` — see [CONTRIBUTING.md](../CONTRIBUTING.md).

## Captions & text

Full commands/GIFs: `../demos.detail-captions-text.md`.

### Burned-in captions (English)
`demos/captions_en.gif` · `caption.py` — Plain-text cues become an SRT and are rendered by libass -- outline and margin come from the flags, not from a…

### Phrase-aware line breaks
`demos/captions_phrase.gif` · `caption.py` — `--wrap phrase` (1.16) never breaks inside a word or ends a line on an article/preposition; 1.15 `measured` stranded `the`/`con`. Text never rewritten.

### Caption size fitted to the cue
`demos/captions_fitsize.gif` · `caption.py` — `--fit-size on` (1.17) drops the size until the whole cue fits two lines, instead of splitting it and delaying half the sentence; floor 4.5% of frame height.

### Three subtitle tracks in one file
`demos/captions_multitrack.gif` · `caption.py` — Nothing is burnt in and nothing is re-encoded: the video and audio are copied bit for bit and three SRTs ride…

### Japanese captions
`demos/captions_ja.gif` · `caption.py` — The font is chosen per script: Japanese cues get a CJK face automatically, so no box-glyph tofu appears.

### Chinese captions
`demos/captions_zh.gif` · `caption.py` — Same command, Han text: line breaking and the font switch are handled without a --font flag.

### Korean captions
`demos/captions_ko.gif` · `caption.py` — Hangul wins script detection even when Latin words are mixed into the same cue.

### Arabic captions
`demos/captions_ar.gif` · `caption.py` — Right-to-left text shaped by libass; the Latin fragments inside it stay left-to-right.

### Animated pop captions with karaoke
`demos/captions_pop_karaoke.gif` · `caption.py` — Each cue scales in, and the highlight colour walks word by word across the line.

### Emoji captions in colour
`demos/captions_emoji.gif` · `caption.py` — Left libass emoji (monochrome/missing); right one colour PNG per emoji cluster in an ASS-reserved gap, text unmoved.

### Hindi lower third, shaped
`demos/lower_third_hindi.gif` · `graphics.py` — Left drawtext breaks the i-matra; right Devanagari routed through libass. drawtext uses harfbuzz on no build.

### Lower third
`demos/lower_third.gif` · `graphics.py` — Name and role slide in from the left over the picture and slide out again -- no image asset involved.

### Title card
`demos/title_card.gif` · `graphics.py` — A centred title and subtitle fade in over the first seconds and leave the rest of the clip untouched.


## Picture

Logo/HDR/reframe/speed/join/cuts: `../demos.detail-picture-reframe-cuts.md`.

### Logo overlay with fade
`demos/logo_overlay.gif` · `overlay.py` — The semi-transparent logo fades in at 0.5 s and out before the end; the underlying picture is unchanged.

### HDR10 to SDR
`demos/hdr_tonemap.gif` · `color.py` — The PQ / BT.2020 source is tone-mapped to BT.709: on an SDR screen the 'before' is the washed-out one.

### 16:9 to 9:16 by cropping
`demos/reframe_crop.gif` · `fit.py` — The vertical frame is cut out of the centre of the wide one -- full height, sides lost.

### Check a vertical crop for lost motion
`demos/fit_crop_check.gif` · `fit.py` — The centre crop reports crop_content_off_centre and suggests a shift right.

### A talking head made vertical (AI-generated footage)
`demos/reframe_talk.gif` · `fit.py` — The 9:16 frame is placed on the speaker with --crop-x 0.27 instead of the centre, where it would cut her face…

### 16:9 to 9:16 by padding
`demos/reframe_pad.gif` · `fit.py` — Nothing is lost: the wide frame is kept whole and the gap above and below is filled with a blurred copy.

### Speed change to hit a duration
`demos/speed_up.gif` · `fit.py` — An 8 s clip retimed to 4 s with pitch-corrected audio.

### Reverse
`demos/reverse.gif` · `reverse.py` — The life pattern runs backwards -- cells un-die; the audio is reversed with it.

### Join with a cross fade
`demos/join_fade.gif` · `join.py` — Two clips of different content become one; watch the 0.8 s dissolve in the middle.

### Join through black
`demos/join_fadeblack.gif` · `join.py` — The same join with fadeblack: the cut dips to black instead of blending the two pictures.

### 16:9 to 9:16 on a blurred background
`demos/fit_blur.gif` · `fit.py` — Nothing is cropped and there are no black bars: the whole wide frame sits centred on a blurred, dimmed copy of…

### Lossless cut vs. accurate cut
`demos/cut_accurate.gif` · `cut.py` · `look.py` — Same 2.05 s start: stream copy snaps to the keyframe (earlier frame), `--accurate` re-encodes and starts on the asked frame.

### Cut out a range, keep the rest
`demos/cut_remove.gif` · `cut.py` — cut.py --remove 2-4 drops two seconds from the middle and joins what is left: the 'after' side jumps from 2 s…

### Frame-exact cut, re-encoding only the ends
`demos/cut_smart.gif` · `cut.py` — cut.py --smart cuts 1.3-6.6 s frame-exactly but re-encodes only 1.3-2 s and 6-6.6 s, matched to the source's…

### Lossless cut that starts where asked
`demos/cut_edit_list.gif` · `cut.py` — Stream copies of 2.05 s: default plays keyframe pre-roll (`start_snapped: true`); `--edit-list` hides it and starts at 2.05 s. Edit-list-ignoring players show pre-roll.

### Cuts that land on the beat
`demos/beats_snap.gif` · `cut.py` — `--snap beats` moves the 2.03 s cut 30 ms onto the measured onset; tempo/beats/confidence in JSON, refuses below `--min-confidence`.

Crop/timeline/cleanup/redact: `../demos.detail-picture-timeline-cleanup.md`.

### Crop to an exact rectangle
`demos/crop_rect.gif` · `crop.py` — A literal 640x480 window at x=320, y=120 in the source frame -- no aspect maths, no auto-centring; the…

### Detect letterbox bars, then remove them
`demos/cropdetect_crop.gif` · `crop.py` · `cropdetect.py` — cropdetect.py measures the bars and prints the rectangle; crop.py is what actually cuts them off.

### Pad the timeline with black
`demos/pad_timeline.gif` · `pad.py` — A second of black and silence before and after the clip -- the TIMELINE grows, the frame does not (that is…

### Freeze frame under a title
`demos/freeze_hold.gif` · `freeze.py` · `graphics.py` — The clip stops dead at 2 s for a beat and a half while the title card sits over it, then carries on --…

### Loop a short clip
`demos/loop_times.gif` · `cut.py` · `loop.py` — A 1.5 s clip repeated four times back to back.

### A seamless loop
`demos/loop_crossfade.gif` · `cut.py` · `loop.py` — The same clip looped four times, plain (left) and with loop.py --crossfade 0.4 (right): the plain loop jumps…

### A still card dropped into the timeline
`demos/insert_still.gif` · `insert.py` · `join.py` — insert.py turns one PNG into a 2 s clip with a slow zoom and pan, and join.py cross-fades it in between the two…

### Numbered stills into a clip
`demos/sequence_frames.gif` · `sequence.py` — Twenty-four PNGs named frame_0001.png onwards become one 8 fps clip; the frame list is resolved and checked on…

### Speed ramp
`demos/speedramp.gif` · `speedramp.py` — Three constant-speed segments in one pass: 2x, then a 0.35x slam for the beat, then 1.5x out.

### Denoise
`demos/denoise.gif` · `denoise.py` — hqdn3d at --strength high takes the grain out; look closely and the fine detail softens with it, which is the…

### Deinterlace
`demos/deinterlace.gif` · `deinterlace.py` — The combing on moving edges -- alternate lines from two different moments -- is woven back into whole…

### Stabilize shaky footage
`demos/stabilize.gif` · `stabilize.py` — vidstab's two passes cancel the handheld jitter and crop in 5% to hide the edges that smoothing exposes; the…

### Straighten a tilted horizon
`demos/straighten.gif` · `straighten.py` — 5° tilt removed; `--fit crop` scales up so rotated corners leave no gap, costing a thin border.

### Redact a rectangle
`demos/redact_blur.gif` · `redact.py` — One caller-given region blurred, rest untouched; finds no faces and no plates.

### Remove a fixed logo
`demos/delogo.gif` · `redact.py` — `--mode delogo` fills a fixed caller box (1 px inside frame) from surrounding picture; moving logos/text inpainting out of scope.

Composite/colour/grid/multicam: `../demos.detail-picture-composite-colour.md`.

### 360 panorama to a flat view
`demos/sphere_flat.gif` · `sphere.py` — v360 maps the 2:1 equirectangular source onto a rectilinear camera pointed 40 degrees right and 10 degrees down…

### Green screen onto a generated background
`demos/greenscreen.gif` · `background.py` · `overlay.py` — background.py draws the gradient plate from nothing (there is no input file), then overlay.py keys the chroma…

### A graphic rendered as its own alpha layer
`demos/alpha_layer.gif` · `background.py` · `graphics.py` · `overlay.py` — background.py --transparent makes an empty canvas, graphics.py --keep-alpha draws a lower third on it and…

### Pieces of one layer at their own times
`demos/overlay_place.gif` · `overlay.py` — overlay.py --place lays two ranges of the fractal clip on the test pattern: its first 1.5 s at 0.5 s, its 4-5.5…

### Apply a .cube LUT
`demos/color_lut.gif` · `color.py` — A 3D LUT applied at full strength: highlights warm, shadows cool.

### Primary colour correction
`demos/color_correct.gif` · `color.py` — Typed values, not a look: exposure +0.25, contrast 1.25, saturation 1.3, white balance to 7000 K, gamma 1.1 --…

### Broadcast legal levels
`demos/color_legalize.gif` · `color.py` — A grade that runs hot, before and after color.py --legalize bt709: each half shows the picture over its luma…

### 2x2 comparison grid
`demos/grid_2x2.gif` · `grid.py` — Four clips of different content in one frame, each letterboxed into its cell rather than stretched, with the…

### B-roll cutaway
`demos/broll_cutaway.gif` · `broll.py` — From 2 s to 5 s the picture cuts away to the insert while the interview audio keeps running underneath, then…

### Two cameras, one cut list
`demos/multicam_switch.gif` · `multicam.py` — Camera B's audio is the same event 0.6 s offset; multicam.py measures that by cross-correlation, aligns both,…

### Crop centred on the measured motion
`demos/motion_centre_crop.gif` · `crop.py` · `cropdetect.py` — cropdetect.py --motion-centre reports where the motion sits per second; it never picks a reframe itself.

### Auto-switch to whichever camera is loudest
`demos/multicam_switch_energy.gif` · `multicam.py` — The literal 'energy' switch list auto-cuts to whichever of the two cameras is loudest at each moment,…


## Audio

Full commands/GIFs: `../demos.detail-audio.md`.

### Filler words cut from real speech (AI-generated footage)
`demos/filler_en.gif` · `silence.py` — `--filler` removes the `er`/`um` from AI-generated speech; the sentence plays straight through.

### Pauses tightened, more room left after a sentence (AI-generated footage)
`demos/pauses_en.gif` · `silence.py` — Sentence pauses shrink 1.5 s → 0.4 s (`--sentence-min-silence`/`--sentence-margin-tail`); in-sentence pause keeps 0.15 s. AI-generated speech.

### Silence removal
`demos/silence_removal.gif` · `silence.py` — The 'after' side runs out of material and freezes: that held frame is the part of the timeline that was cut.

### Loudness normalisation to -14 LUFS
`demos/loudness.gif` · `loudness.py` — Two showwavespic plots: the quiet input on the left, the same programme brought up to broadcast level on the…

### 5.1 to stereo downmix
`demos/downmix_51.gif` · `audio.py` — Six discrete tones folded into two channels with the ITU-R BS.775 weights -- the centre and surrounds are still…

### Music bed with ducking
`demos/bgm_ducking.gif` · `audio.py` — The bed drops by 12 dB whenever the speech-like track is active and comes back up in the pauses.

### Music bed placed at an exact time
`demos/bed_start.gif` · `audio.py` — The added music is absent for the first 2 seconds of the 8-second mix and comes in from there.

### Faster at the same pitch, to an exact length
`demos/tempo_exact_length.gif` · `audio.py` — The bed plays 1.25x faster without its pitch moving, resampled to 44.1 kHz, and is cut at sample 176400 (4 s):…

### External mic aligned to the camera
`demos/sync_mic.gif` · `sync.py` — The mic was started after the camera, so its envelope begins late in its own file; after the sync the same…

### Audio rendered as a waveform video
`demos/waveform_render.gif` · `waveform.py` — An audio-only file has nothing to show; showwaves draws the amplitude as it plays, and the rendered clip…

### Inspect a cut on the source and edited waveforms
`demos/cut_waveform.gif` · `cut.py` · `waveform.py` — The source tone gets louder at 2 s.

### Audio episode as a shareable audiogram
`demos/audiogram.gif` · `background.py` · `waveform.py` — The same track as the waveform demo, this time over a still plate with the episode title and burnt-in captions…

### An accurate cut to Matroska audio
`demos/matroska_audio_cut.gif` · `cut.py` — Accurate 1–4 s cut verified as FLAC audio in a `.mka` file.

### Speech-aware silence removal keeps the breaths
`demos/silence_speech_aware.gif` · `silence.py` — A 0.25 s breath sits inside a sentence and a 1 s pause sits between sentences.

### Korean filler words cut by the built-in list
`demos/filler_korean.gif` · `silence.py` — Five timed words, two of them the hesitations 음 and 어 (the low hum).


## Delivery & checks

Full commands/GIFs: `../demos.detail-delivery-projects-inspection.md`.

### Reels export, then checked
`demos/export_reels.gif` · `check.py` · `export.py` — One command produces the 1080x1920 deliverable; check.py then reports the spec row by row and exits non-zero on…

### TikTok delivery template
`demos/template_tiktok.gif` · `render.py` — One command turns the master into the 1080x1920 deliverable: reframe, burned-in captions kept clear of TikTok's…

### Proxy vs. master, shown at the same size
`demos/proxy.gif` · `proxy.py` — Both halves are scaled to the same cell, which is the honest comparison: the proxy is smaller on disk and…


## Projects & inspection

Full commands/GIFs: `../demos.detail-delivery-projects-inspection.md`.

### Whole edit from one project file
`demos/render_project.gif` · `render.py` — Clips, a transition, captions and a title card described as JSON and rendered in one pass.

### A keyed video layer in a project
`demos/render_pip.gif` · `render.py` — The 16:9 master is reframed to 9:16 on a blurred background, then a green-screen clip is keyed and composited…

### Contact sheet
`demos/contact_sheet.gif` · `look.py` — Twelve timecoded frames in one PNG: the fastest way to confirm an edit landed where it should.

### Scene detection into a highlight reel
`demos/scenes_highlights.gif` · `cut.py` · `scenes.py` — scdet finds the hard cuts, scenes.py ranks the scenes and writes the ranges as an EDL, and cut.py --segments is…

### Chapter marks written into the container
`demos/metadata_chapters.gif` · `metadata.py` — Nothing in the picture changes -- every stream is copied bit for bit.

### Chapters proposed from measured structure
`demos/metadata_auto_chapters.gif` · `metadata.py` — The left strip is the file with no markers; the right is the same file after --auto-chapters, whose timestamps…

### Shots labelled static / pan / motion
`demos/scenes_shots.gif` · `scenes.py` — scenes.py --shots measures an optical-flow proxy per detected shot and reports a label for each -- a…


## Inspection

Full commands/GIFs: `../demos.detail-delivery-projects-inspection.md`.

These tools answer a question instead of changing a picture, so there is nothing to put a before and an after next to. Each prints a table, a JSON document or writes an HTML file; the command is the demo.

### probe.py
`probe.py` — duration, fps and VFR suspicion, frame size, codecs, pixel format and colour tags, audio channels and sample…

### verify.py
`verify.py` — runs the whole toolchain over your own files and prints a PASS/FAIL table, one row per tool per file.

### batch.py
`batch.py` — applies one recipe to a folder with a content-hash cache, printing what it would run, what it skipped as…

### check.py --content
`check.py` — adds content rows to the platform check: black frames, frozen frames, the share of silence, and short dropouts…

### check.py --levels
`check.py` — counts the luma and chroma samples outside the legal range in every frame (bt709 16-235 / 16-240, or EBU R…

### check.py --expect-changed
`check.py` — after a small re-render, says whether anything changed outside the span the edit was meant to touch: both…

### report.py
`report.py` — a single self-contained HTML page: before/after contact sheets, loudness, the platform check table and the…

## Detail Files

Open with `muse.read` under `~/workspace/custom-skills/ffmpeg-skill/`. Each holds the full
original sections — GIF, exact command(s), complete "Look for"/"No picture" text — for its demos.

- `demos.detail-captions-text.md` — 13 caption/text demos; open for caption flags, scripts/languages, wrapping, emoji, lower thirds.
- `demos.detail-picture-reframe-cuts.md` — logo, HDR, reframe, speed, reverse, joins and all cut variants; open for crop-x, smart/edit-list/beat cuts.
- `demos.detail-picture-timeline-cleanup.md` — crop/cropdetect, pad, freeze, loop, stills, speed ramp, denoise/deinterlace/stabilize/straighten, redact/delogo.
- `demos.detail-picture-composite-colour.md` — 360, green screen, alpha layer, overlay placement, LUT/correction/legal levels, grid, B-roll, multicam, motion-centre.
- `demos.detail-audio.md` — 15 audio demos; filler/pauses/silence, loudness, downmix, music beds, tempo, sync, waveform/audiogram, Matroska cut.
- `demos.detail-delivery-projects-inspection.md` — delivery/proxy, project/PiP renders, contact sheet, scenes, chapters, shot labels, and the 7 no-picture inspection tools.
