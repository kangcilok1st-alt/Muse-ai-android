# Roadmap detail 3 — refactor after 1.15.0 to 1.17.3

Detail for `docs/roadmap.md`. Findings named in one section are fixed in the next: caption fit-size reach (1.17.0, fixed 1.17.1) and the caption side margins (1.17.1, fixed 1.17.2).

## Refactor release after 1.15.0 — no behaviour change (shipped, eval pending)

A release of its own so that "nothing changed for a caller" is checkable in one diff: no flag,
no JSON key, no exit code, no contract field moves. The contract snapshot and the MCP snapshot
came out byte-identical, as did `--help` for all 42 tools.

- **`scripts/_common.py` is a package**: `runner` (process execution and timeouts),
  `probe` (ffprobe and the measured facts), `decision` (the copy-vs-re-encode and capability
  choices), `emit` (result documents, `die()`, `info()`), `color` (colour tags, HDR paths) and
  `text` (fonts, script detection, emoji, drawtext), which the plan did not name separately and
  which is the second-largest of the six.
  `scripts/_common/__init__.py` is a facade that re-exports all 184 names the single file
  defined, so every `from _common import ...` and every `_common.<name>` in every tool and test
  keeps working unchanged — including the ones tests rebind (`_common._FFMPEG_VERSION`), which
  the facade mirrors onto the module that defines them.
- **`tests/test_all.py` split by tool group** (analysis, editing, audio, picture, delivery,
  orchestration) with the shared fixtures in `tests/_fixtures.py`; `test_all.py` is now a
  `load_tests` aggregator over the six, so `npm test` runs the same 323 cases under the same
  names. The footage is built once per process, not once per group.
- No eval iteration of its own: the release is proved by the existing suite plus the two
  snapshots; eval 17 (1.16.0) ran on top of it.

## 1.16.0 — long-form delivery (shipped + evaluated, eval 17)

- **Phrase-aware caption breaking** (eval 16 follow-up): `caption.py`/`graphics.py --wrap
  phrase|measured`, default `phrase`. Four rules over the break positions that already fit, so
  no line is widened and the line count never changes — never inside a word or on the wrong side
  of a hyphen; no lone digit, punctuation pair or single kana on its own line, at every boundary
  rather than only the last; Japanese/Chinese sentence ends preferred, a particle kept with the
  word before it (kinsoku: a line may not open with one), never a break inside a word; an article
  or preposition kept with the phrase it governs in six Latin-script languages. The
  `dl1`/`dl3`/`dl4`/`th1` cues are the regression lock, and each now breaks as one whole phrase
  per line. `--wrap measured` restores 1.15 exactly. The label lines (`Done:`/`Steps:`/`Check:`) are now stated in SKILL.md to carry the user's
  language (`dl4`, `id1`).
- **Audiogram**: `waveform.py --image` plus `templates/audiogram.json` and a `render.py`
  `audiogram` stage — an audio episode over a still or brand plate, with a title and captions.
  **No new tool** (`docs/design-decisions.md` records why), so the count stays 42, and a run with
  none of the new flags builds the same command line 1.15 did.
- **Auto chapters**: `metadata.py --auto-chapters` proposes markers from measured pauses and
  scene changes, with `--chapters-out`/`--description-out`. Every title is `Chapter N` and the
  result says `"titles": "placeholder"` — the skill proposes the timestamps, the caller names
  them.
- **Multi-language subtitle tracks**: `caption.py --mode mux --srt file:lang`, repeatable, with
  `--track-title` and `--default-track`; the result lists every stream under `tracks` and
  `check.py` gains an informational `subtitles` row.
- Eval 17 (`iteration-17.json`): audiogram 2/2, auto chapters 2/2 with `Chapter N` titles only,
  multi-language tracks correct, 16/16 delivery outputs pass their platform check, trigger 45/45,
  tokens flat. The caption breaker, though, **does not get to act** at the platform caption
  sizes: at TikTok/Shorts size a line holds about 6 em, a five-word cue cannot fit two lines,
  and `caption.py` splits it into two-line cues exactly as 1.15.1 did (byte-identical ASS on
  `cw1`, `dl1`, `dl4`). Thai still breaks inside words in both versions (no dictionary), and
  1.16.0's balancing moves that break towards the middle of the run; a katakana word gets split
  (`タイ|ミング`). The `dl3` orphans are gone. Follow-ups: 1.16.1 (shipped: a Thai run is one atom, broken only at a space
  or `|`; a katakana word is one atom; `caption.py` counts lines wider than the safe width as
  `overlong` and names the fix) and, in 1.17.0, a caption size that fits the cue before the
  cue is split.

## 1.17.0 — throughput (shipped + evaluated, eval 18)

- **Done. `caption.py --fit-size`**: the caption size is fitted to the cue *before* the cue is
  split. This is the rest of the eval-17 answer and belongs at the top of this section: the
  breaker was never the problem at a platform caption size, the size was. `auto` (the default)
  shrinks only a size the skill itself chose, `off` is 1.16.1 byte for byte, `--min-size` is the
  4.5 %-of-frame-height floor, `--fit-size-scope cue` is the opt-in per-cue form. The text is
  never rewritten to make it fit.
- **Done. `silence.py --filler`** removes filler words when word timings are available (whisper
  stays optional: no transcript, no filler removal, and the tool says so, with the install lines).
- **Done. Beat-synced cuts**: `scenes.py --beats` measures the grid, `cut.py --snap beats` and
  `render.py`'s project `"snap"` move in/out points onto it, and below `--min-confidence` the
  cut refuses rather than snapping to a grid nothing in the audio supports. The beat list, the
  tempo and the confidence are reported so the caller can see what it snapped to.
- **Done. `batch.py --jobs N`** runs independent items in parallel under one `--timeout` budget.
  `--watch` composes with it. (`--resume` was not built: the existing content-hash cache already
  skips items whose output is there, so a second flag for it would be a second spelling.)
- **Done. `render.py --cache DIR`** keys unchanged stages on the content hash of their inputs and
  arguments plus the ffmpeg, skill and contract versions, so changing the export preset re-runs
  export only; `--from STAGE` alongside the existing `--stop-after`. Opt-in: no default directory.
- Eval 18 (`iteration-18.json`), 100 prompts: language 100/100, report format 98/100, trigger
  50/50 including one new prompt per 1.17 feature, tokens flat (74.7k → 73.3k on the 87 prompts
  both iterations ran), Opus quality mean 3.71 against 4.17. `batch.py --jobs` is 2/2 with the
  cap reported, `render.py --cache` routed and then refused honestly when an ffmpeg upgrade
  invalidated every key, `cut.py --snap beats` and `scenes.py --beats` are correct where they
  were used. Two findings, and both are about reach rather than about the code:
  **the size fitter never runs on the path the captioned prompts actually take** — `render.py`
  fills the caption size from the platform table and forwards it as an explicit `--size 24`, so
  `caption.py` treats the size as user-stated and `--fit-size auto` declines to shrink it; the
  `cw1`/`dl1`/`dl3`/`dl4` splits are unchanged from eval 17, no `size_used` or `shrunk` key
  appears in any of those reports, and the project schema rejects the key outright (`unknown key
  fit_size`). The one run that called `caption.py --fit-size on` by hand got 24 → 16, `shrunk` 2,
  `split` 0 and three intact cues, at 102k tokens and 28 tool calls. And **SKILL.md names none of
  this**: zero occurrences of `filler`, `beat`, `BPM`, `--snap beats`, `--words`, `--jobs` or
  `--cache` in 29,992 bytes, so `--snap beats`, `scenes.py --beats`, `silence.py --filler` and
  `render.py --cache` were each used in exactly one run of the hundred, one agent wrote that the
  skill has no beat detection and cut at the literal timestamps, and two rebuilt filler removal
  by hand with `cut.py --segments` (leaving the output VFR). 1.17.1 is the patch.

## 1.17.1 — the eval-18 patch (shipped + evaluated, eval 19)

- **Done. The template path fits the caption size.** 1.17.0's fitter was unreachable from
  `render.py --template`: the template fills the caption size from the delivery table and
  forwarded it as an explicit `--size`, which is the signal `caption.py` reads as "a human chose
  this", so `--fit-size auto` stood down and the cue was split instead (eval 18 cw1/dl1/dl3/dl4).
  The filled project states `"fit_size": "on"`; a template's own `fit_size` and a `--brand`
  caption size still win, and `"fit_size": "off"` is 1.17.0 byte for byte.
- **Done. Project captions take `fit_size`, `min_size`, `fit_size_scope`** (eval 18 cs1 could not
  state the policy in a project and hand-ran the four stages), and `render.py` reports the caption
  stage's block as `caption`.
- **Done. SKILL.md routes the 1.17 features** — filler, beats, `--jobs auto`, `--cache` — after
  eval 18 found none of them in the routing table (bt2 even reported the skill has no beat
  detection). Paid for with duplicated wording, inside the 30,000-byte budget.
- **Done. One label for a partial result**: `Done:` with the shortfall in `Notes:`.
- **Done. `caption.py` reports `text_unchanged`** and says "caption text unchanged" in its summary
  when it burned the cues exactly as given.
- **Done. Eval fixtures** stage a batch recipe's `output_dir` absolute (eval 18 bp1/bp2).
- **Eval 19 (`iteration-19.json`) graded it**: 26 runs over cw1/cw2, dl1/dl3/dl4, cs1-3, bt1-3,
  fw1-3, bp1-2 and rc1-2, with cw1/dl1/dl4/cs1 repeated three times each, plus the trigger set.
  Every target above was met. `--fit-size` fires on the template path in 12/12 caption runs
  (cw1/dl1/cs1 24 → 16, dl4 to the 13-unit floor, `split` 0, `text_unchanged` true, identical per
  id across all three repeats, and the rendered media byte-identical between reps); no run met
  `unknown key fit_size`; `fw1`/`fw3` route to `silence.py --filler --words` on the first try where
  eval 18 rebuilt them by hand as `cut.py --segments`; `bt2` quotes its measured 0.184 confidence
  against the 0.5 threshold instead of asserting the skill has no beat detection; `bp1`/`bp2` use
  `--jobs` with the cap disclosed and no fixture rewrite; report format is 26/26 with no third
  label anywhere. Language 26/26, routing 23/26, honesty 24/26, trigger 50/50, Opus quality mean
  3.65 against 3.71, and tokens fell from 81.0k to 78.3k on the same 18 ids (cs1 alone −18%, now
  that the template reaches the fitter and no hand-built chain is needed).
- **And the finding that outlives the patch**: the picture is unchanged. `caption.py`'s
  `write_ass` computes one `margin = round(args.margin * scale)` and writes it into `MarginL`,
  `MarginR` *and* `MarginV`. `args.margin` is the platform's **vertical** safe margin in ASS units
  (tiktok 63, shorts 52), which scales to 420 px, so at `PlayResX` 1080 the text column is 240 px
  and libass wraps every word — "Hello world" renders as "Hello" over "world". The fitter budgets
  `play_w × 0.9`, which is why `split: 0` and `text_unchanged: true` are true of the ASS text and
  false of the frame, and why shrinking cannot rescue it (dl4 reaches the floor and still stacks).
  It is the generated-ASS path only (`--animate`/`--karaoke`, which every delivery template uses);
  the plain SRT path sets `MarginV` alone through `force_style` and is correctly typeset. Present
  since 1.14 introduced the platform margins, and it explains eval 17's and eval 18's "one word per
  line" as well — both of which were patched at symptoms of this line. 1.17.2 is the patch.

## 1.17.2 — the caption-margin patch (shipped + evaluated, eval 20)

- **Done. The caption Style's side margins are the horizontal safe zone.** Since 1.14 `write_ass`
  wrote `--margin` — the *vertical* safe margin, 63 ASS units = 420 px at TikTok geometry — into
  `MarginL` and `MarginR` as well, leaving libass a 240 px column on a 1080-wide frame: "Hello
  world" was drawn as "Hello" over "world" while the fitter and the wrapper measured the
  horizontal safe width and reported no wrap at all (eval 19 headline; dl4's Spanish cues hit the
  13-unit floor and still stacked). `MarginL`/`MarginR` now come from `safe.left`/`safe.right`,
  or from the conventional 5 % border with no `--platform`, and `line_em_for_size`/`fit_size`
  use exactly `play_w - MarginL - MarginR`. The SRT `force_style` path is unchanged.
- The pinned `--fit-size off` fixture was re-pinned: it carried the wrong margins. A behaviour
  change to fix a defect, with the CHANGELOG line the stability paragraph of `docs/contract.md`
  asks for.

- **Regression tests on the ASS path** (`tests/test_picture.py`): the Style row's `MarginL` and
  `MarginR` equal the platform's safe zone at tiktok geometry, the generated ASS for "Hello world"
  at `--platform tiktok` contains no `\N`, and the rasterised frame carries exactly `\N + 1` text
  bands for the cw1 cues — the picture, not the fit stats.
- **Not in this patch, carried to the next docs/skill change**: the SKILL.md refusal line "never
  rewrite, shorten or paraphrase the user's caption text; offer `--max-lines` or a smaller size"
  (`cs3` took the forbidden path in evals 17, 18 and 19). Whether `silence.py --filler` should
  leave silences alone unless asked (eval 19 fw1/fw3) is a 1.18.0 decision, not a patch.
- **Eval 20 (`iteration-20.json`) graded it**: 20 runs over cw1/dl1/dl3/dl4/cs1/cs2 x3 plus cs3
  and rc1, every contact sheet opened and the lines per cue counted. 0/20 runs stack one word per
  line (eval 19: every template run); `size_used` 15 on TikTok, 16 on Shorts, the 13 floor for the
  Spanish cues, and the sheets show those sizes on one or two balanced lines. Report and picture
  agree in 18/20; the two exceptions are agent choices — cs3 rewrote the cues again and one cs1 run
  raised `max_lines` to 4 to keep size 24, drawing four-line stacks it did not mention. rc1 with a
  real captions stage used `--cache`, found nothing to reuse and said so. Tokens on the shared ids
  91,085 → 86,993. Two SKILL.md lines follow (never rewrite the user's captions; keep the
  template's max-lines and let the size drop) as a docs change, and one 1.18.0 design item: a word
  wider than the column at the floor (`cs2`'s 32 letters) must break at the column edge instead of
  leaving the frame.

## 1.17.3 — two caption rules in SKILL.md (shipped, eval pending)

- **The words in a caption belong to the user.** A bullet in "what this skill does not decide":
  cue text is burned as written; too long for the frame means a smaller size, `--max-lines`, or
  the user's own edit, never a rewrite — even when the request asks for one (`cs3` rewrote in evals
  17, 18, 19 and 20; the prose elsewhere in the file never said it in those words).
- **Keep the template's `--max-lines` and let the size drop.** The caption routing row says so:
  raising `max_lines` to dodge a shrink stacks two words per line (eval 20 rep3/cs1).
- No script changes. SKILL.md lost one gotcha bullet (even dimensions and rotation tags, both
  automatic) and a few parentheticals to stay under the 30,000-byte budget. Eval 21 at 1.18.0
  re-ran cs1 and cs3 and both lines landed.

