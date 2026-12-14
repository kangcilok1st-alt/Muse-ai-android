# Roadmap detail 2 — 1.12.0 to 1.15.0

Detail for `docs/roadmap.md`. One later change to note: `overlay.py --emoji-assets`/`--emoji-scale`/`--emoji-max` were removed in 4.22.3 (`caption.py` and `graphics.py` keep theirs), so the 1.15.0 emoji text is not current for `overlay.py`. Otherwise states and counts are as they stood at each version.

## 1.12.0 — captions people can read, in any script (shipped + evaluated, eval 13)

- **Fonts by script** (done): `caption.py`, `graphics.py` and `overlay.py --text` detect the
  writing system of the text (ja, zh, ko, ar, he, hi, th, ru, el) and resolve a font file that
  covers it from `fc-list :lang=xx` (Windows: the known system fonts), logging the one it chose.
  No font for the script is a failed job (`kind: input`) with per-OS install hints, never a
  silent page of boxes. `--lang` on caption/graphics and `"lang"` in brand.json break the
  Han-only Chinese/Japanese/Korean tie; an explicit font is always kept, with a warning when it
  does not cover the text.
- **`doctor` per language** (done): `fonts.scripts` reports available/missing/unknown plus the
  file per writing system; the plain-text `doctor` keeps it to one line.
- **Readable cues** (done): `caption.py` wraps by measured width (a per-character table for
  Latin, a per-script advance elsewhere, zero for combining marks, which stay with their base) so
  CJK, Thai and all-caps Latin lines stop overflowing the safe area; `--max-lines` (default 2)
  splits a cue that needs more, `--min-duration` (default 1.0) holds a flashed cue, `--offset
  TIME` shifts SRT, ASS and cue files in the skill's timestamp grammar. Word-level timings from a whisper JSON drive
  `--karaoke` when the transcript has them, instead of an even split.
- **brand.json caption styles** (done): `styles.caption.{font,size,colour,box,position}` gives
  every project the same look; `graphics.py` reads `font` and `colour` from the same block.
- The caption prompts (JA/EN, CJK wrap, karaoke, SRT offset) plus the per-language act/refuse
  prompts added for zh, ko, es, pt, fr, de and ar were graded by **eval 13** at 1.12.0 (done):
  50/50 on the grown set, every non-Latin caption and lower-third picking a covering font by
  itself (`evals/results/iteration-13.json`).

## 1.13.0 — the audio bed (shipped + evaluated, eval 14)

- `audio.py` (done): `--voice [light|medium|strong]` (bare `--voice` is `medium`, the chain it
  always produced), `--stereo-widen 0..1` (refused on a mono input, and on more than two
  channels unless `--downmix` folds them to stereo first), the sidechain ducking parameters exposed (`--duck-threshold`, `--duck-attack`,
  `--duck-release`, next to the existing `--duck-amount`), and `--effects FILE` /
  `--effects-volume`: a third bed that is deliberately never ducked. `--json` gains an `audio`
  block naming the duck settings the run used. `render.py` spells the levels as
  `audio.stems: {dialogue, music, effects}`, mapping to `--gain` / `--music-volume` /
  `--effects-volume`.
- `loudness.py` (done): `--lra N` documented and the measured input/output ranges reported in
  `--json` (`measured.input_lra`, `result.input_lra`, `targets`).
- `loudness.py --dialogue` was **not** shipped. It was built (silencedetect → aselect → a gated
  loudnorm measurement) and then measured against the whole-file measurement it was meant to
  correct: `loudnorm`'s EBU R128 integrated loudness already applies the −70 LUFS absolute and
  −10 LU relative gates, which drop the same blocks the speech gate dropped. On every fixture in
  the repo — including one that is half digital silence — the gated result moved by at most
  0.6 LU, inside `check.py`'s own ±1 LU tolerance, and cost a second full decode of the input.
  A flag that cannot change the delivered file by more than the tolerance it is checked against
  is not worth the pass; `references/gotchas.md#loudness-and-ambience` records it so it is not
  re-proposed.
- `check.py --platform podcast` (done) gains `chapters` (PASS with ≥ 1 marker, WARN `none`) and
  `channels` (PASS mono/stereo, WARN above — players downmix 5.1 unpredictably); both are
  informational and absent for other platforms.
- `audio.py --chapters` was **not** added: `metadata.py episode.mp4 --chapters chapters.txt`
  already writes them, losslessly, and a second spelling in a tool that re-encodes the audio
  would be the worse one. Instead `render.py` gained a `chapters` project key (a file path or
  an inline list of `{"at", "title"}`) that runs `metadata.py` on the delivered file as the
  last stage before `check`.
- The audio-only and mixed prompts were graded by **eval 14** at 1.13.0 (done): 76/76 on the
  set grown to 76 prompts (50 + 18 language + 8 delivery), `evals/results/iteration-14.json`.
  Eval 14 also found the two defects 1.14.0 and 1.15.0 answer: delivery runs paying a second
  encode because `export.py` ran without `--normalize`, and Devanagari through `graphics.py`
  (drawtext) coming out wrong-shaped.


## 1.14.0 — delivery templates (shipped + evaluated, eval 15)

Eval 14's delivery baseline: the destination is named ("make this a TikTok", 「リールにして」),
the chain behind it is always the same, and four of seven producing runs paid a second full
encode because `export.py` ran without `--normalize` first.

- `render.py --template tiktok|reels|shorts|youtube|linkedin|podcast`: one call for the whole
  chain a platform name implies (reframe, captions when cues are given, platform export,
  `check.py`), with `--normalize` on by default whenever a platform is named, so a delivery is
  one encode rather than two.
- **Blurred-background fit**: `fit.py --fit pad --pad-fill blur` as the template default for
  16:9 into 9:16, instead of two thirds black bars (the dl8 case).
- **Social pack**: `--template all` renders the same source to every vertical destination in one
  run, sharing the decode and the caption pass.
- **Sticker, hook and meme graphics** in `graphics.py`: the hook card (an opening caption on a solid or blurred plate), the
  top/bottom meme caption and the sticker-style label that short-form deliverables ask for,
  drawn from the same brand kit as the existing lower-thirds.
- `export.py` presets for shorts / tiktok / linkedin as named targets (today aliases of
  reels / youtube), `youtube-hdr` (HEVC Main10 HDR10 kept), `youtube-av1`; a preset carries its
  loudness spec so `--normalize` and `check.py` read one table.
- **Not shipped:** `look.py --best-frame` (a thumbnail candidate picked by measured sharpness and
  exposure, written at the platform's thumbnail size and embedded by `report.py`) was planned for
  this release and was never built. No released version has the flag; `look.py --at` with a time
  the caller chooses is what exists.
- Eval 15 on the delivery prompts (`dl1`–`dl8`), three repeats, measuring the encode count per
  delivery rather than pass/fail alone.

## 1.15.0 — text people can see (shipped + evaluated, eval 16)

The defects eval 14 found in the text path. Everything added is additive: new flags, new result
keys, one new private module, one new doctor row.

- **Complex-script shaping for `graphics.py`.** The roadmap used to say "drawtext cannot shape";
  the measurement says something narrower. On a build with `--enable-libfribidi`, drawtext gets
  bidi and Arabic joining right — Arabic and Hebrew were already correct. What it cannot do on
  any build is **reorder and re-cluster** (Devanagari matras, Thai/Lao mark stacking), because it
  does not use harfbuzz even in an `--enable-libharfbuzz` build. `graphics.py --text-render auto`
  therefore renders those scripts through libass (a generated `<output>_gfx.ass`, private helper
  `scripts/_ass_overlay.py`) and reports `text_renderer: "ass"`; `--text-render drawtext` with
  such a script is a refusal naming the script, never a wrongly shaped frame. Latin, CJK and
  Arabic frames are pixel-identical to 1.14.0 (the drawtext command line changed: the label moved
  into `textfile=…:expansion=none`). `overlay.py --text` gets the refusal (its route came in 1.16.0).
- **Emoji in captions and titles.** Colour emoji through drawtext is not available at all (a
  CBDT/sbix face fails filter initialisation and writes no file), and an installed colour emoji
  font proves nothing — Noto Color Emoji is present on the dev box and libass still renders
  monochrome. So the colour route is a PNG overlay: `--emoji-assets DIR` (Twemoji/Noto PNGs named
  by code point), the ASS reserving the gap and the PNG composited on top. `doctor --json`
  `.fonts.emoji` answers what this machine can do, from a render probe. Nothing is downloaded.
- **`'` and `%` survive.** `overlay.py --text` and `graphics.py`'s labels dropped both; drawn text
  now goes to drawtext as `textfile=<path>:expansion=none`, so the graph parser never sees it.
  (`caption.py` went through libass and was already correct; there is now a regression lock.)
- **No one-character orphan lines**, and a balanced break for spaced scripts: the measured wrap
  never leaves a single character alone on a line (`th1`, `dl3`) and prefers the break that
  minimises the widest line (`dl1`).
- Eval 16 re-ran the caption and graphics prompts in every script the set covers, plus six new
  emoji/shaping prompts (`em1`–`em4`, `sh1`–`sh2`). Three of the four targets landed: Devanagari
  and Thai correctly shaped in 4/4 runs (hi1's garble is gone), emoji visible in colour in every
  run given PNG assets and reported monochrome in the one that was not, and the `Failed:` label
  rule on all three refuse-the-verb prompts. The one that did not: the caption breaker still
  splits phrases (`dl1` "A third line the tool / times for me", `dl4` a lone "subtítulos"); the
  one-character ban removed the `th1`/`dl3` orphans but not the cause. A phrase-aware breaker was
  the first item of 1.16.0.

