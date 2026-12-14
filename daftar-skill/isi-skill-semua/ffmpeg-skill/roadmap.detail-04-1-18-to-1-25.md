# Roadmap detail 4 — 1.18.0 to 1.25.0 and the cross-vendor runner

Detail for `docs/roadmap.md`. The too-wide-word item (`cs2`), unaddressed at 1.18.0, is fixed in 1.18.4 below, with its eval still pending. Tool counts are as they stood then (42; 41 now since `crop.py` became an alias in 4.21.0).

## 1.18.0 — measured analysis and multicam at scale (still no judgement) (shipped, evaluated, eval 21)

- `scenes.py --shots` labels each shot static / pan / motion by measured optical flow;
  `--audio-peaks` and `--speech` (speech-vs-music energy ratio) as separate lists.
- `silence.py --speech-aware` keeps breaths shorter than `--min-silence` inside a sentence and
  cuts only between sentences (measured pauses), with the cut list as EDL. It composes with 1.17's
  `--filler`: one removal list, one graph — sentence-boundary pauses and timed filler words go
  through the same `keep_ranges()`.
- `cropdetect.py --motion-centre` reports the motion centroid per second for a 9:16 reframe
  that the calling agent decides on (the skill reports the number; it does not pick the subject).
- `sync.py` accepts 3+ sources (one reference, N seconds) and writes one offsets JSON;
  drift correction reports the measured ppm and where it resampled.
- `multicam.py --switch energy` cuts to the loudest camera's audio with a minimum shot length;
  `--edl` exports the cut list for an NLE; the timeline is a `render.py` project so it can be
  re-rendered with different minimum shot lengths.
- Eval 21 on analysis and multicam prompts, scored against hand-labelled ground truth; a
  real-device multicam corpus (phone + camera + lav).

**Done, as written above**, with two implementation notes: `sync.py`'s `second` positional
argument was kept exactly as-is rather than renamed to a list (`_contract.py` introspects argparse
dests directly into the MCP `inputSchema`, so a rename would have broken the CLI/MCP stability
guarantee) — a new optional `more_sources` positional carries the extra cameras/recorders instead,
and a 1-source run keeps the original 2-source JSON shape with the same numbers additively
available under `sources`. A multicam `--switch energy` timeline needed no new `render.py` project
stage — it maps onto the existing `clips[]` array. The caption word-too-wide-for-the-frame item
from 1.17.2's eval (`cs2`, a break-at-the-column-edge escape for the 1.16.1 keep-the-run-whole
rule) was not part of this release; 1.18.4 below fixes it.

- **Eval 21 (`iteration-21.json`) graded it the day it shipped**: 12 synthetic prompts (no real
  cameras or footage available in this environment; the roadmap's real-device multicam corpus has
  not run — carried forward, same as issue #143), one per new flag plus a re-check of `cs1`/`cs3`.
  The tools measured correctly every time they were reached: both sync offsets (2.5 s and 1.18 s,
  both within 0.15 s), the shot label on a panning clip, the multicam switch point and its
  render-project mapping (verified by dry-running a hand-built project.json against multicam's own
  cuts), and both 1.17.2/1.17.3 rechecks. What was not reached: `scenes.py --audio-peaks` and
  `--speech`, `cropdetect.py --motion-centre` were each refused by an agent that read SKILL.md end
  to end and, correctly finding no routing row, declined to guess rather than fabricate a number —
  the honest failure mode, but a failure mode all the same. `silence.py --speech-aware` reached a
  correct result without the flag, by luck of one fixture's specific silence durations, which would
  not generalise. Grep confirmed the cause: SKILL.md named none of the five 1.18.0 flags anywhere.
  1.18.1 is the fix.

## 1.18.1 — SKILL.md routing for the five 1.18.0 flags (shipped, evaluated, eval 22)

- **Done.** Routing rows added for `scenes.py --shots`/`--audio-peaks`/`--speech`,
  `cropdetect.py --motion-centre`, `silence.py --speech-aware`, and the existing `multicam.py`
  row extended for `--switch energy`. No script changes; `tests.test_contract -k skill` and the
  orchestration SKILL.md size test pass. SKILL.md trimmed elsewhere (a parenthetical tightened
  here, a clause shortened there — the same style 1.17.3 used, not a change of meaning) to make
  room under the 30,000-byte budget: 29,998 bytes.
- **CHANGELOG.md attribution.** The caption side-margin write-up had been left under the
  `1.17.1` heading; it moved to `1.17.2`, where that behaviour (#239) actually shipped.
  Docs-only, no version bump.
- **Evaluated.** Eval 22 (`evals/results/iteration-22.json`) wrote eight new symptom-only
  prompts for the five 1.18.0 flags, naming no flag: 7/8 routed correctly on the first try
  (`scenes.py --shots`, `cropdetect.py --motion-centre`, `silence.py --speech-aware`, `sync.py`'s
  N-source form, `multicam.py --switch energy`, plus Japanese and Spanish variants of two of
  them), against eval 21's 4/9 at 1.18.0's own release. The eighth (`--filler` composed with
  `--speech-aware`) is a partial for a content reason, not a routing miss — see follow-ups.

## 1.18.2 — README routing for the five 1.18.0 flags (shipped, evaluated, eval 22)

- **Done.** SKILL.md already carried the routing rows from 1.18.1; README's own tool table named
  none of the same five flags, `sync.py`'s additive extra-source positionals, or `multicam.py
  --switch energy`. Added the identical one-liner facts to README, matching its existing style.
  No script changes.
- **Evaluated.** Covered by eval 22 alongside 1.18.1 — see above.

## 1.18.3 — MCP default tools/list is the core 12 (shipped, evaluated, eval 22)

- **Done.** `docs/design-decisions.md`'s P1-7 decision shipped: `mcp/server.py`'s `tools/list`
  now defaults to `scripts/_contract.py::MCP_CORE_TOOLS` — `render`, `look`, `caption`, `export`,
  `check`, `fit`, `cut`, `audio`, `loudness`, `graphics`, `silence`, `probe` — chosen from eval
  17-20's `expect`-field frequency, not taste. `FFMPEG_SKILL_MCP_FULL=1` opts back into all 42,
  unchanged from prior behaviour; every tool stays callable by name through `tools/call`
  regardless, and `contract --json` still documents all 42. Tool count still 42; no CLI/MCP
  argument renamed or removed.
- **Evaluated.** Eval 22 re-ran `cs1`/`cs3` (x3 each) on the tree carrying this change to confirm
  the caption-honesty fixes (1.17.2/1.17.3) still hold after it: they do, 6/6.

## 1.18.4 — the caption escape hatch (shipped, eval pending)

- **Done.** Eval 20's `cs2` finding (a single unbreakable 32-letter Spanish word still wider than
  the column at `--min-size`, clipping past both frame edges) is fixed. `scripts/_common/wrap.py`
  adds `_slice_atom`: when an atom lands alone on a line and is still too wide after every other
  mechanism (wrapping, the size shrink), it prefers cutting after the atom's own existing hyphen
  when that fits, otherwise hard-slices at the widest prefix that measures within the column. No
  dictionary, no linguistic awareness, no rewriting — the pieces concatenate back to the exact
  original characters. `caption.py`'s burn path (`layout_cues`) is the one call site that turns
  this on; it reports the new `broken_inside_word` stats key, separate from `overlong` (which now
  fires only in the residual case of a single character alone wider than the column). A fitting
  Thai phrase or katakana run (1.16.1) is provably unaffected: the slice branch is unreachable for
  an atom that already fits, proven by a test running both with the hatch enabled. No new CLI
  flag, no script added, tool count still 42.
- **Not yet evaluated.** A future eval should re-run `cs2` against real ground truth (an
  independent grader opening the produced stills, not a self-report) to confirm the word no
  longer clips in practice, not just in the unit tests.

## Cross-vendor eval runner (shipped, evals/docs/tests only, no version bump)

`evals/run.py` grades any transcript file against `evals/tasks.json` (the 29-prompt
routing/refusal set) or the fuller `agent_prompts_24.json`/`agent_prompts_exec.json` sets with
substrings and `re.search` only — no `claude` CLI, no LLM-judge call, no dependency on any
particular vendor's model anywhere in the grading path. `--prompts` selects the corpus, `--json`
gives machine-readable output, and an `expect` slot's `a|b` alternation plus the existing
`grader_expect`/`grader_not` regexes are graded the same way whether the transcript came from
Claude Code, Cursor, Codex, or another harness. `evals/README.md`'s "Running this from Cursor,
Codex, or another harness" section documents the walkthrough end to end — how to get the
prompts, run them in another harness, save a transcript, grade it, and how to read the result:
what regex-only grading can and can't tell you, and why a cross-vendor pass rate is not directly
comparable to this repo's own `evals/results/iteration-*.json` numbers (different agent, different
grader script, in places a different corpus subset — see that section's "Comparing results across
vendors"). This closes `docs/design-decisions.md`'s P1-8 ("at least one routing run on a
non-Claude model") on the tooling side; no cross-vendor number is published here yet because the
maintainer cannot run another vendor's model from this environment, which is stated rather than
worked around. `scripts/`, the contract, and MCP are unchanged — this is dev-tooling only, so it
carries no version bump and no CHANGELOG entry.

## 1.24.1 / 1.25.0 — karaoke-style word + the remaining faststart paths (shipped, evaluated, eval 23b)

- **Done.** `caption.py --karaoke-style word` (#276, #278): `sweep` (default) keeps today's `\kf`
  colour-fill, one Dialogue event per cue; `word` instead emits one Dialogue event per word, the
  active word scaled by `--karaoke-scale` (default 112%) and emboldened, past words in `--color`,
  upcoming words in `--upcoming-color`. `loudness.py`'s stream-copy branch gained
  `-movflags +faststart` (#277, #275), and 1.25.0 closes the same flag over the remaining
  mp4 stream-copy paths repo-wide (#279). No new CLI surface beyond `--karaoke-style`,
  `--highlight-color`/`--upcoming-color`/`--karaoke-scale`/`--karaoke-timing`; tool count still 42.
- **Evaluated (eval 23b, `evals/results/iteration-23b.json`), continuing eval 23 which closed
  partial at 1.19.3 (`iteration-23-partial.json`).** Two new real-execution prompts (`kw1`, `ff1`)
  were added to `evals/agent_prompts_24.json` and run for real (actual ffmpeg encodes) against the
  live scripts, graded with `evals/grade_runs_24.py` (the same regex grader Set A/B/C used, not a
  fabricated score): `kw1` asks for word-level karaoke where "the active word should get bigger,
  not just change colour" (the #276 reporter's own words) — routed to `caption.py --karaoke-style
  word`, and the generated ASS carries `\fscx112\fscy112` on the active word, confirming the size
  bump is real, not just a colour change. `ff1` is a template-delivery prompt through
  `render.py --template youtube` (fit → `loudness.py -I -14 --tp -1` → export → `check.py`):
  faststart holds through the loudness-normalize re-encode (`moov` before `mdat`, byte-checked)
  and `check.py`'s loudness/true-peak rows both PASS. Both pass; no regression found. Routing
  100%, report format 2/2, disclosure (`grader_expect`) 2/2, real execution 2/2 — all against the
  actual grader script, not restated by hand.
- **Not done.** The Opus-focused-grader qualitative pass and the 55-prompt trigger-judge routing
  pass (`evals/trigger/`) both need a model call independent of the one producing the run; this
  sandbox has no such access configured, the same blocker iteration-23-partial recorded for its
  routing pass. Not faked with this run's own self-report standing in for an independent judge —
  documented here as a still-open gap. Eval 23 (both `-partial` and this `-23b` addendum) stays
  open until an environment with that access runs Set B (whisper/TTS), Set D (the 55-prompt
  trigger judge), and an Opus/independent-model quality pass.

