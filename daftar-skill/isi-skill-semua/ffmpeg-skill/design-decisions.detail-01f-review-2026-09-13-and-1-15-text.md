# Design decisions detail — External review 2026-09-13 and 1.15.0 text

Full text of the entries summarised in `design-decisions.detail-01-topics-to-1-15.md`. Each entry gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. When a decision changes, edit it here, in the file that holds it, and update the summary in `design-decisions.detail-01-topics-to-1-15.md`.

## External review, 2026-09-13


An outside review of the repository at 1.13.0 (eval 14). What it raised, and what was decided.
Each item is recorded here so it is not re-proposed from scratch.

- **`scripts/_common.py` is too large to review in one pass.** Accepted, and **done** in the
  behaviour-free refactor release after 1.15.0, not folded into a feature minor: the module is a
  package of six -- `runner` (process execution and timeouts), `probe` (ffprobe and the measured
  facts), `decision` (the pure copy-vs-re-encode and capability choices), `emit` (result
  documents, `die()`, `info()`), `color` (colour tags and the HDR paths) and `text` (fonts,
  scripts, emoji, drawtext) -- and `scripts/_common/__init__.py` is a facade re-exporting all 184
  of their names, so every `from _common import ...` and every `_common.<name>` in the tools and
  tests keeps working and the diff is checkable as "no caller changed": the contract snapshot,
  the MCP tool surface and every `--help` came out byte-identical. `tests/test_all.py` split by
  tool group in the same release. Two things
  the review suggested alongside it were **rejected**: a `MediaInfo` dataclass in place of the
  probe dicts (the dicts are the `--json` payload and the contract's `output_schema`; a
  dataclass would add a conversion layer on the hot path and a second shape to keep in sync),
  and a different overwrite policy (writing to a temp path and renaming into place stays — it is
  what makes a killed or timed-out run leave no partial output, and 2.0's refusal default is
  built on it).
- **The evaluation is Claude-only.** True at this review, and stated rather than fixed: the agent runs used
  a Sonnet agent, the independent grader is Opus, and the trigger judge is Sonnet. The maintainer
  could not run other vendors' models from this environment, so a cross-vendor number would be
  invented, not measured. What is done instead, **shipped**: `evals/run.py` is a regex/substring-
  only grader runnable from Cursor, Codex, or any harness that can produce a transcript file —
  `--prompts` selects `tasks.json` (the 29-prompt routing/refusal set) or the fuller
  `agent_prompts_24.json`/`agent_prompts_exec.json` sets, and `evals/README.md` documents the
  walkthrough. Anyone with access to another model can run it there and publish the result,
  reported as its own number (see that section's "Comparing results across vendors") rather than
  a delta against this repo's own Claude-based iterations. The harness reads transcripts and
  files; nothing in it is Claude-specific by design.
- **`references/` is rarely read during evals.** Measured and expected. The reference files are
  the long-form detail, and SKILL.md's request→script table is what carries a job: iteration 11
  showed that pointing agents at the reference files cost tokens without changing outcomes, and
  1.11.1 reworded step 0 accordingly. The answer is not to make `references/` more attractive but
  to make the table better: the **intent-clustered request table was planned for 1.20.0**.
- **The MCP catalogue costs a client context on every session.** A 42-tool `tools/list` is paid
  for by every session, including the ones that call two tools. Decided and shipped in **1.18.3**:
  the default listing becomes the core 12, the other 30 are reachable lazily through `tools/call`
  or `FFMPEG_SKILL_MCP_FULL=1`. The contract still describes all 42 — the surface does not shrink,
  only the default listing.
- **The roadmap read as though planned work had shipped.** Fixed: `docs/roadmap.md` now marks
  every version up to 2.0.0 shipped + evaluated (naming the iteration), shipped with eval pending, or
  planned, and the reconciliation is against `CHANGELOG.md` and `evals/results/`. It has no entry
  for a release after 2.0.0; `CHANGELOG.md` is the record of those.
- **The README over-claimed platform coverage.** Issue #143 (the full real-device corpus on
  Windows, and an install reproduced by someone other than the maintainer) was still open at
  this review. The README then said what is actually covered: the contract and test suite on Linux, macOS and
  Windows; the real-device media corpus on Linux and macOS; the Windows corpus open.

## 1.15.0 — text people can see


- **Colour emoji is a PNG overlay, not a font.** Two measurements, both on ffmpeg 6.1.1 with
  Noto Color Emoji installed. (1) `drawtext` cannot use a colour emoji font *at all*: at
  `fontsize=48` it fails filter initialisation with `Could not set font size to 48 pixels:
  invalid library handle` → `Error initializing filters`, and at the font's only strike
  (`fontsize=109`) with `Monocromatic (1bpp) fonts are not supported.` — no file is written
  either way. That is a hard failure, not a degraded render, so drawtext must never be handed an
  emoji font. (2) A colour emoji font being installed proves nothing about libass: the same
  machine logs `Glyph 0x1F389 not found, broken font? Trying all charmaps` through `subtitles=`
  and renders a monochrome outline from a fallback face. The only honest capability test is a
  render probe (`doctor --json .fonts.emoji.libass_color`), and the only build-independent colour
  path is a PNG composited over the text. Both error strings are quoted here so the font route is
  not re-proposed.
- **Emoji position comes from the same averaged em table the wrap uses**, not from parsing font
  metrics and not from shelling out to a shaping library (there is no stdlib font parser, and a
  dependency is out of scope). The consequence is stated rather than hidden: an emoji at the
  start or end of a line is exact, and one in the middle of a Latin line is off by the accumulated
  rounding of the characters before it — **measured at 17 px on a 24 px caption over a 1280-wide
  frame: 0.28 em, about 3 % of the line width**, which still lands the box inside the gap libass
  reserved rather than on a glyph. That measured number is the documented bound, not a tighter
  estimate. An RTL line is measured from its rendered end instead of its logical prefix: libass
  uses whole-event bidirectional layout (`Encoding -1`) for generated styles with RTL text.
  The logical prefix of an Arabic or Hebrew line is the *right* part of the
  picture and measuring it from the left put the PNG on top of the text.
  The overlay is clamped to the frame and the test asserts it stays inside the safe area.
  The gap itself is exact: U+2588 FULL BLOCK was **measured**, not assumed, at 0.83 em (FreeSans),
  0.79 (WenQuanYi Zen Hei) and 0.66 (DejaVu Sans, IPAPGothic, Loma), and figure spaces at
  0.46–0.55 em, so neither reserves a whole em; an alpha-hidden zero-width space carrying
  `\fsp<px>` reserves exactly the requested pixels in all five faces, including inside a karaoke
  run.
- **`graphics.py`'s ASS route is chosen per text, not globally.** The renderer switches only when
  the text contains a script drawtext cannot shape, an emoji overlay needs a reserved gap, or the
  emoji would otherwise be drawn *by drawtext* — which loads exactly one font file and has no
  fallback chain, so `mode: mono` there is an empty box, not a glyph. libass does have a fallback
  chain, so `mono` means libass; a run pinned to `--text-render drawtext` strips the cluster and
  says so rather than reporting a mode it did not deliver.
  Latin, CJK and Arabic templates keep the drawtext route and render pixel-identically to
  1.14.0, so the demos, the golden frames and every existing test do not move (the filter
  string itself did change: the label moved from `text=` into `textfile=…:expansion=none`) —
  and the new route carries no risk for the 95 % of jobs that never needed it.
- **SRT markup on `caption.py`'s own ASS route is the set ffmpeg's SRT reader styles, minus
  free override blocks.** `<i> <b> <u> <s>`, `<font color>` and a `{\anN}` become the overrides
  ffmpeg writes for them, so `--animate`/`--karaoke` draw what the plain `--srt` route draws. Any
  other `{\...}` block stays escaped text there, although ffmpeg's SRT route would apply it: cue
  text (an SRT, `--text`, a transcript) must not be able to `\pos`, `\t` or `\fscx` itself, which
  1.15 decided and this keeps. An unknown `<tag>` stays text too (ffmpeg removes it), so a
  caption that says `press <Enter>` is not shortened. Under `--karaoke`, `<font color>` is
  dropped: the highlight is the primary colour, and the cue's colour would replace it. Tests:
  `test_srt_markup_becomes_ass_overrides_not_text`,
  `test_caption_ass_dialogue_text_cannot_forge_override_blocks`.
