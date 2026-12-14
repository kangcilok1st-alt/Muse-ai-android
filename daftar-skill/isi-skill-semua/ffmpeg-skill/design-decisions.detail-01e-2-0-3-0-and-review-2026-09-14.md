# Design decisions detail — Decided for 2.0, 3.0.0 floors/defaults, external review 2026-09-14

Full text of the entries summarised in `design-decisions.detail-01-topics-to-1-15.md`. Each entry gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. When a decision changes, edit it here, in the file that holds it, and update the summary in `design-decisions.detail-01-topics-to-1-15.md`.

## Decided for 2.0 (issue #189 B), recorded in 1.x so the code moved toward them


- **Time grammar: seconds, `mm:ss(.fff)`, `hh:mm:ss(.fff)` everywhere; four-part `hh:mm:ss:ff`
  is SMPTE at the source's frame rate, and a `@fps` suffix (e.g. `00:01:02:15@29.97`) names the
  rate explicitly.** The ambiguity today is only the four-part form (it needs an fps, and each
  tool found it its own way). 1.x: `time_arg()` is the single parser, every tool uses it, an
  unknown fps for a four-part value is `kind: input` naming `--fps`. 2.0: the `@fps` suffix is
  accepted by `time_arg()` and documented once in `references/scripts.md`; nothing else changes,
  so no CLI is removed. Rejected: "seconds only in single tools, composite input only in
  `render.py`" -- editors quote timecode, and refusing it moves the conversion onto the agent.
  Code: `_common.time_arg()`. 1.9.0 shipped it: `broll`, `cut` and `freeze` (the last three
  callers of the raw parser) go through `time_arg()`, and `@fps` is accepted everywhere, so 2.0
  has nothing left to change here.
- **Encoder abstraction: `--codec h264|hevc|av1|prores` and `--quality N` on every
  re-encoding tool, resolved in one place.** `video_args()` already centralises x264 + the
  HDR/10-bit branch; 2.0 adds the two flags to `add_common()` for tools that re-encode, keeps
  `--crf`/`--preset` as aliases for one major, and maps `--quality` to CRF / `-b:v` / ProRes
  profile per codec. Until then every tool keeps its `x264 medium / crf 18` default; the
  `export.py` presets are the only place a non-x264 codec is chosen. Rejected: a per-tool
  `--codec` added piecemeal in 1.x (the audits found HDR fragility wherever encoder choice was
  duplicated; one more duplication is the wrong direction). Code: `_common.video_args()`.
  1.8.0 shipped the two flags (`add_common()` adds them to every tool that declares `--crf`;
  `encoder_args()` resolves them; `--crf`/`--preset` unchanged); 1.10.0 deprecated `--crf`, and
  2.0 removed it (`--preset` stays: it is x264's speed/size trade, not an alias). Test:
  `test_crf_is_gone_and_quality_keeps_its_default`.
- **`hdr` is a real HDR signal (PQ / HLG / Dolby Vision) since 2.0; the tools route on
  `bt2020_or_hdr`.** 1.x's `hdr` also counted BT.2020 primaries on an SDR transfer; 1.9 added
  `hdr_signal` as the narrow parallel key, and 2.0 gave `hdr` its meaning (`hdr_signal` stays,
  equal to it). The editing tools still route every BT.2020-or-HDR source through the HEVC Main10
  path with its own tags -- a BT.2020 SDR source re-encoded as x264 with BT.709 tags would shift
  its colours -- so that condition got its own key, `bt2020_or_hdr`, and tool behaviour did not
  change. `hdr_format` says "BT.2020 SDR" for the in-between case. Code: `_common.probe()`. Test:
  `test_probe_hdr_is_the_signal_and_bt2020_sdr_keeps_the_10bit_route`.
- **Per-request Context: `STATE` stays process-global; `run()`/`emit()`/`die()` take an
  optional `Context`.** 2.0 did not make it required: the server still spawns one subprocess per
  call, so nothing shares the global, and a required argument would have broken every tool's
  call sites for a risk that does not exist yet. The plan, kept for when a server runs tools
  in-process: thread `ctx` through the three choke points (a signature change, hence a major);
  tools that only call those keep working with a one-line change. Rejected: thread-locals (hides
  the dependency the reviews keep asking about). Code: `_common.Context`.

## 3.0.0 — the floors rise, and the cut defaults decided for 3.0 apply


- **Python 3.10 and FFmpeg 6.1 are the floors (`requirements.python` `>=3.10 (standard library
  only)`, `requirements.ffmpeg`/`ffprobe` `>=6.1`).** The two 2.x deprecations (Python 3.9 in
  2.10.9, FFmpeg 5.x in 2.14.0) moved from `contract --json`'s `deprecated` to
  `removed`, so `deprecated` was empty again at 3.0.0. CI's Python floor is 3.10 (plus 3.13), and the 5.1.1
  static job is gone: CI runs 6.1 (Ubuntu 24.04 apt), 7.1 (Debian trixie), 8.x (macOS Homebrew),
  9.x (Windows gyan.dev) and 8.0.1 (Ubuntu 26.04 apt). The 90-day half of the deprecation
  window was waived in writing (`docs/contract.md`, "Deprecation policy"). Code:
  `_contract.REMOVED`, `_contract.MIN_PYTHON`/`MIN_FFMPEG`, `bin/install.js`'s `PYTHON_PROBE`.
  Test: `test_3_0_removed_python_3_9_and_ffmpeg_5_on_every_surface`.
- **An FFmpeg older than 6.1 is refused, not warned about.** 2.x kept the 5.x and 6.0 code paths
  (drawtext's single-value `boxborderw`, among others) and printed a warning; 3.0.0 deleted those
  paths, so an old build would no longer fail cleanly here -- it would fail later in some other,
  worse way (a filter option it rejects halfway through a render). Every tool's first
  `ffmpeg`/`ffprobe` lookup therefore refuses a version it can read as older than 6.1, with
  `kind: missing_tool` (exit 127), `error.reason: ffmpeg_unsupported` and `details: {version,
  required}`; `doctor` lists the line in `unsupported` and reports `ok: false`, and the `npx`
  installer prints the same line. A git or vendor build whose version is not a release number
  (`N-12345-g…`) is **not** refused: its age cannot be read, the same rule as the security
  advisory, and refusing it would lock out exactly the newest builds. Code:
  `runner.require_tool()`, `_contract.ffmpeg_unsupported()`, `_contract.doctor()`. Tests:
  `test_every_tool_refuses_an_ffmpeg_older_than_6_1`,
  `test_doctor_reports_an_unsupported_python_or_ffmpeg_and_fails`.
- **A Python older than 3.10 is not refused by the tools themselves, only reported.** The
  installer skips such an interpreter (and warns when it finds none), and `doctor` lists it in
  `unsupported` with `ok: false`; the scripts do not check their own interpreter version.
  Code: `bin/install.js` `findPython()`/`warnMissingPython()`, `_contract.python_unsupported()`.
- **The "Decided for 3.0" defaults now apply (decided in the 2.8.0 section).** `cut.py` keeps the edit list
  on a single `.mp4`/`.mov` stream copy (`--no-edit-list` restores `-avoid_negative_ts make_zero`);
  an SDR HEVC source's re-encode stays HEVC, x265 8-bit BT.709 (`--no-keep-hevc` restores x264);
  `--vfr-guard` defaults to `sampled` (`--vfr-guard average` restores 2.x). `--edit-list` and
  `--keep-hevc` are still accepted, so a 2.x command line runs unchanged. `precision` is the least
  exact segment's (equal to `least_exact_precision`, which stays) and `keyframe_snapped` equals
  `start_snapped`; `contract_version` is `2.0`. Code: `cut.main()` (the `--no-` flags and
  `KEEP_HEVC`), `cut.report_precision()`. Tests: the cut-copy tests in `tests/test_cut_copy.py`
  that pin a default `.mp4` copy keeping its edit list, an SDR HEVC re-encode staying HEVC
  (`test_sdr_hevc_is_encoded_as_hevc_8bit_bt709`, `test_a_reencoded_cut_of_an_sdr_hevc_source_stays_hevc`)
  and the sampled VFR guard by default, and the precision tests in `tests/test_editing.py` that pin
  `precision` as the least exact segment's and `keyframe_snapped` as `start_snapped`.

## External review, 2026-09-14 (1.17.0)


An outside review of the repository at 1.17.0, alongside eval 18. What it raised, and what was
decided. Recorded here so none of it is re-proposed from scratch.

- **P0-1 — run eval 18 before any further feature work.** Accepted, and **done before 1.17.1**: eval 18 ran on 1.17.0 (100 prompts, independent grading) and its findings are what
  1.17.1 fixes — the delivery templates never reached `--fit-size`, the project schema refused
  the fit keys, and SKILL.md routed none of the 1.17 features.
- **P0-2 — issue #234, `probe.py` reports `?s | no video | no audio` on a cp932 Windows box.**
  Accepted and **fixed in 1.17.1**: every child capture in `scripts/` passes
  `encoding="utf-8", errors="replace"` instead of decoding with the machine's code page, and a
  probe whose ffprobe printed nothing refuses (`kind: input`) rather than returning a document of
  nulls with exit 0. A source-level test keeps `text=True` without an encoding out of the tree.
- **P0-3 — the roadmap's "released version today" line lagged the bump.** Accepted; the checklist
  half landed in the eval-18 docs PR (`CONTRIBUTING.md`'s release checklist now says to move that
  line in the same PR as the version bump) but the line itself still read 1.16.0 against a
  `package.json` of 1.17.0 until review 17 caught it; **done in 1.17.1**.
- **P1-4 — `scripts/_common/text.py` is the next module too large to review in one pass.**
  Accepted, and deliberately **not mixed into 1.17.1**: it is a behaviour-free split, so it gets
  the same treatment `_common.py` got — its own no-change release after 1.17.1, with the contract
  snapshot, the MCP surface and every `--help` byte-identical.
  **Done in the refactor after 1.17.3.** `text.py` (1,655 lines, 111 top-level definitions) was
  cut along its own section comments into `fonts.py` (font tables, `char_script`/`detect_script`,
  the fontconfig lookups, `script_font_for_text`), `emoji.py` (clusters, assets, the support
  probe, `emoji_filter_chain`), `drawtext.py` (option building, escaping, the shaping probe) and
  `wrap.py` (the advance table, the caption wrapper, `fit_size`); the import graph is acyclic
  (emoji → emit; fonts → emoji; drawtext → runner, decision; wrap → fonts, emoji) and every body
  moved byte-identical, checked by AST source segment. `text.py` stays as a re-export shim that
  mirrors rebinding to the defining part, the way the `_common` facade does, and the facade's
  module list gained the four parts so a `mock.patch("_common.<name>")` still reaches the
  binding the code reads at call time. The release rule held: `contract --json` and every
  script's `--help` were dumped before and after and diffed empty, the contract and MCP
  snapshot tests pass, no behaviour change.
- **P1-5 — reports copy the English boilerplate lines into non-English answers.** Accepted:
  SKILL.md's failure example now shows the Japanese rendering of `Check:`/`Look:`'s filler lines,
  so the rule ("these are sentences, not labels") has an example next to it.
  Since the SKILL.md restructure after 3.1.1 the full Japanese five-line example lives in
  `references/report.md`; SKILL.md keeps the rule with its Japanese `Check:`/`Look:` lines.
- **P1-6 — eval prompt `ml2` tested a refusal, not the mux.** Accepted: `ml2` now ships a German
  SRT and a video and expects `caption|render`.
- **P1-7 — the 42-tool MCP `tools/list` is paid for by every session.** Accepted, and **shipped**:
  `tools/list` defaults to the core 12 (`render`, `look`, `caption`, `export`, `check`, `fit`,
  `cut`, `audio`, `loudness`, `graphics`, `silence`, `probe`), chosen from eval iterations 17-20's
  `expect` frequency, not taste. `FFMPEG_SKILL_MCP_FULL=1` lists all 42; the other 30 stay
  reachable by name through `tools/call` either way, and the contract still describes all 42.
- **P1-8 — at least one routing run on a non-Claude model.** Accepted as an `evals/run.py` task,
  and **shipped**: `run.py` grades any transcript file against `tasks.json` or the fuller
  `agent_prompts_24.json`/`agent_prompts_exec.json` sets with substring and regex checks only
  (`--json` output, an `a|b` alternation in `expect`, and the `grader_expect`/`grader_not`
  regexes), no `claude` CLI or LLM-judge dependency anywhere in the path. `evals/README.md`'s
  "Running this from Cursor, Codex, or another harness" section documents the walkthrough. What
  was still true at the review, and stated rather than fixed: the maintainer had not run another vendor's model
  from this environment, so no cross-vendor number was published then -- the harness is ready
  for whoever does.
- **P2-9 — issue #143 (real-device corpus) has no acceptance criteria.** Accepted as written in
  the issue: the corpus run is the criterion, one row per device family.
- **P2-10 — `--cache` has no failure-path tests.** Accepted and **closed in 1.17.1**: the
  existing tests cover hit, miss, invalidation (stage args, ffmpeg build, skill and contract
  version, `--fast`, container) and the atomic cache write; what was missing — a failed stage
  must cache nothing and leave no work directory — is now a test.
- **P2-11 — no accuracy numbers for the beat grid and filler removal.** Accepted: those wait for
  eval-19 data rather than being asserted from the implementation.
- **P2-12 — reorganise SKILL.md's table by intent.** Accepted, and it was **left for 1.20.0**: 1.17.1
  spends its byte budget on the missing routing rows, which is the same finding at a smaller
  scale.
