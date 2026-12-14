# Design decisions detail — 1.16 long-form; 1.17 tool count, caption size, filler, cache, batch jobs, SKILL.md rows

Full entries for the decisions summarised in `design-decisions.detail-02-1-16-to-2-7.md`. Each entry gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. When a decision changes, edit it here and update the summary line in `design-decisions.detail-02-1-16-to-2-7.md`.

## 1.16.0 — long-form delivery

**The audiogram extends `waveform.py`; there is no `audiogram.py`.** `waveform.py` already owns
`showwaves`/`showspectrum`, `--width/--height/--fps/--color/--background`, `--split-channels`,
`--audio-stream`, the one encoder line and the FFmpeg-5.x `-t` cap (#146). An `audiogram.py`
would be that file plus a background image: a second spelling of one tool, which is exactly the
mistake recorded for `audio.py --chapters`. The 1.x guarantee forbids *removing* a tool, so an
`audiogram.py` would be permanent surface; `--image` is one additive argument. The composite job
(visualisation over a plate, a title, captions burnt in, platform size, `check.py`) is a chain,
and this repo already has one answer for a chain: a `render.py` template, as 1.14 established and
`templates/podcast.json` precedes. The tool count therefore stays 42, which is asserted in five
files by `test_docs_tool_count_matches_the_real_tool_list`. Do not re-propose it.

**The title and the captions on an audiogram are second processes.** `waveform.py --title` runs
`graphics.py --template sticker` and `--srt`/`--text` runs `caption.py` on the rendered file,
rather than adding drawtext or an ASS path here. One code path per job is worth two process
spawns; the alternative is a second subtitle renderer that drifts from the first.
Since 2.2.4 they are launched as `render.py` launches its stages: `run_tool()` with
`child_args()` and `--json`, so `--overwrite`, `--timeout`, `--fast` and `--dry-run` reach
them, and a failed stage is re-raised with the child's own kind, exit code and hint (a private
launcher had forwarded only `--dry-run` and called every failure `kind: ffmpeg`). The `vis` /
`titled` intermediates are hidden, pid-named siblings of the output (`sibling_temp`, #408) and are
removed on the failure path too: through 3.1.3 they were `<out>_vis` / `<out>_titled`, and the
removal took whatever file had that name, the input or a file of the caller's included. A missing `--srt`/`--text`
is refused before the visualisation is encoded. Under `--dry-run` only, `--title` passes
graphics.py an explicit `--end` (the source's duration) because the `_vis` file it would probe
was never written; a real run's commands are unchanged. Tests:
`test_waveform_srt_and_title_rerun_with_overwrite`, `test_waveform_title_dry_run_completes`,
`test_waveform_missing_srt_is_input_before_any_encode`, `test_waveform_never_removes_a_file_it_did_not_write`.

**`--auto-chapters` lives in `metadata.py`, and the detectors moved into `_common`.**
`metadata.py` already owns the chapter format, the `-c copy` graph and the written-vs-asked-for
count assertion; `scenes.py --chapters-out` would put chapter writing in a tool that cannot write
chapters. No script in `scripts/` imports a sibling tool (only the `_`-prefixed modules are
shared), so `silence.detect` and `scenes.detect_scenes` moved into `_common/probe.py` byte-for-byte
and all three tools import them from there. The merge/keep/drop decision itself is
`propose_chapters()` in `_common/decision.py`: pure, subprocess-free, unit-testable.

**The skill proposes chapter timestamps; it never names them.** Every proposed title is
`Chapter N` and the result says `"titles": "placeholder"`. Naming a chapter needs knowing what is
said in it, which is content understanding — the boundary SKILL.md's "What this skill does and
does not decide" holds. A request to title them is a refusal with the placeholder list offered.

**Only the `--srt FILE:lang` suffix form.** The parallel-list alternative (`--srt a --srt b
--lang en,ja`) was specified and dropped: it can get out of order, and two spellings of one
argument is the thing the deprecation policy exists to avoid. A single `--srt` with no suffix
still honours `--language`, so nothing that worked before changed.

**The Japanese particle table is a preference, not grammar — and it is a "do not strand at the
start of a line" table.** `は が を に で と の へ も や から まで より` come from the task brief
plus the five a reader would add. A particle is enclitic: it attaches to the word *before* it and
marks that word's role, so kinsoku practice keeps the two together. The rule is therefore "prefer
the break after a particle, forbid the break before one", not the other way round. There is no
upstream source for the list and no precedent in this repo; it is tunable data, applied among
break positions that already fit, so it can never widen a line or change the line count.

**R4 scores both directions, which is what makes it decide.** An article or preposition opens the
noun phrase it governs, so the break *before* it is the good break (0.2) and the break *after* it
the bad one (0.8). Penalising only the bad direction leaves the greedy width rule to choose among
everything else, which is how the first cut of this release still split eval 16's `dl1` cue
mid-phrase. With both directions scored, `"A third line the tool times for me"` comes out as
`A third line / the tool times for me` — one whole phrase per line — and `dl4` is unchanged.

## 1.17.0 — throughput

**No new tool. The tool count stays 42.** Four candidates were considered and each landed as a
flag on the tool that already owns the vocabulary: a `beats.py` analyser → `scenes.py --beats`
(scenes already decodes the same PCM through `audio_envelope()`, and "where are the interesting
times" must not be split across two scripts); a `filler.py` → `silence.py --filler` (filler
removal *is* time-range removal — it reuses `keep_ranges()` and the identical `aselect`/`concat`
graph, and a second tool would give the agent two ways to spell "tighten the talking"); a job
runner → `batch.py --jobs` (batch already owns the item loop, the cache and the summary); a
`cache.py` → `render.py --cache` (the cache key is a stage's own arguments, and only render knows
them). Going to 43 is not a one-line change: it means `README.md` ×4, `SKILL.md` ×2 with single
digits of headroom, `package.json`, `.claude-plugin/plugin.json`, `docs/contract.md`,
`references/scripts.md|devices.md|gotchas.md|ci-platform-pitfalls.md`, `demos/CI.md`,
`tests/corpus/report.md`, `tests/fixtures/mcp_tools.json`, `TOOL_META` + the reencode table +
`provides`, and `test_docs_tool_count_matches_the_real_tool_list`. Do not re-propose any of the
four.

**The caption legibility floor is 4.5 % of the frame height, one number for every destination.**
`ass_units(0.045) = 13` against the 288-line ASS script grid — 87 px of type on a 1920-tall
frame. It was chosen as the smallest size that is still comfortably above the ~3.5 % where mobile
legibility studies and the platforms' own caption UIs bottom out, *not* fitted to the eval cues;
that every eval-17 cue happens to fit two lines at exactly 13 is stated in the code comment
rather than hidden. There is no per-platform floor table, because nothing per-platform has been
measured and a table of seven guesses reads as seven measurements. `_platforms.PLATFORMS[name]`
can gain a `min_size` the day one is measured; until then one honest number.

**One fitted size per file, not per cue.** A caption track whose type size changes from cue to
cue is the single most visible "this was machine-made" artefact, and it defeats the 1.12
readability work — one measured line width per file is also what makes the wrap regression lock
mean anything. `--fit-size-scope cue` exists for the one outlier cue that would otherwise shrink
a ten-minute file, and it is opt-in and named in the result.

**`--fit-size auto`, not `on` and not `off`.** With `off` as the default the feature would ship
dark: no agent passes a flag it has no reason to know about, and the defect eval 17 measured is
precisely that the *default* path produces four-line cues — eval 18 would measure 1.16.0 again.
With `on` as the default, a caller who deliberately set `--size 30` for a brand look would
silently get 21, which breaks "the same behaviour for the same input and arguments" for a real,
stated argument. `auto` changes only the path where the skill itself chose the number, and the
CHANGELOG carries the behaviour line the stability guarantee requires. A `brand.json` caption
size counts as stated for the same reason `--size` does: it is a decision about the look that
somebody wrote down.

**`like`, `tipo`, `cioè` and `なんか` are not ordinary filler words.** They are discourse markers:
grammatical in most sentences, so removing them cuts meaning rather than noise — a judgement
about content, which this skill does not make. The first three are out of the default lists and
reachable with `--filler-extra`, which says what adding one costs. `なんか` is *in* the `ja` list,
because it is the most common Japanese filler and leaving it out makes the flag useless for
Japanese; it is orthographically identical to the pronoun use, so every run that removes one
warns and `--filler-keep なんか` takes it back out. The asymmetry is deliberate: English has
usable fillers without `like`, Japanese does not have usable fillers without `なんか`. For the
same reason Chinese `啊` is out of the `zh` list: it is a sentence-final particle far more often
than a hesitation, so cutting it changes sentences; `--filler-extra 啊` adds it for a speaker who
uses it as one.

**There is no heuristic filler fallback without word timings.** "Remove the 0.3 s blips that look
like an 'um'" would cut real speech — short words, breaths, the start of a sentence — and it
would do so silently, with no way for the caller to check. A filler word is removed only where a
speech engine measured a `start < end` pair for it; without timings the tool refuses and names
`--words` and `--transcribe`. This is the same rule as `--snap beats`: never act on a
measurement that was not made.

**The ffmpeg version is inside the render cache key.** A cached artifact is a file this skill did
not produce in *this* run, and the only honest way to reuse one is to be certain the same code
would have produced it. The ffmpeg build banner (the whole `ffprobe -version` first line, not `major.minor`: two 7.1.x
builds with different libx264 write different bytes), the skill version, the contract version and
the flags render forwards to its children are
therefore part of the key, so a different build simply *misses* rather than being asked to trust
a file it did not write — no "is this close enough" comparison, no staleness heuristic, and no
way for a filter default that changed between builds to leak into a delivery. The cache is also
opt-in with no default directory: a cache appearing on someone's disk unasked contradicts the
"a plan leaves nothing behind" posture the whole tool holds.

**`batch.py --jobs` is capped at `min(N, cpu_count, 8)`.** Every item is itself an ffmpeg process
that already threads across cores; beyond a few concurrent x264 encodes the jobs contend and
wall-clock stops improving while memory does not. A number above the cap is *clamped with a note*
rather than refused — refusing a number that is merely optimistic is unhelpful, and the result
reports both `jobs` and `jobs_requested` so a report claiming "64 jobs" is checkable. The
`--timeout` becomes the whole batch's budget rather than each item's, which is why the pool is
topped up to `jobs` in flight rather than submitted all at once: a deadline that every item has
already passed cannot stop anything. That shared budget is scoped so it cannot change 1.16: it
applies when a `--timeout` was actually stated, or when `--jobs > 1` asked for the batch to be
treated as one piece of work. The default sequential run with the default 1800 s keeps the old
per-item ceiling — otherwise a folder of forty files that used to finish would start exiting 124,
for a flag nobody passed.

**`--beats`, `--filler`, `--jobs` and `--cache` get no SKILL.md request row in 1.17.0.** The
existing rows already route ("cut out the pauses" → `silence.py`, "do this to every file in the
folder" → `batch.py`, "a 60 s highlight" → `scenes.py`), `references/scripts.md` carries the
flags, and SKILL.md has single digits of headroom under its 30,000-byte budget. Only the caption
size got a row, because that one is a *different answer to a request the table already claims to
route*. If eval 18 shows agents missing `--filler` or `--snap beats`, 1.18.0 buys the rows.
