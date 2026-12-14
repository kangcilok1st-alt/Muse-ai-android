# Design decisions detail — Topic sections, 2.0/3.0 decisions, external reviews and 1.15 text

Summary of the sections moved from `docs/design-decisions.md`: time limits, dry run, colour,
outputs and files, arguments, process and packaging, decisions recorded for 2.0, 3.0.0 floors
and cut defaults, external reviews of 2026-09-14 and 2026-09-13, and 1.15.0 text. Full text
of every entry — behaviour, rationale, code location, pinning test — is in the detail files
at the end. Report a decision only if its rationale no longer holds, and say which sentence
is wrong. When a decision changes, edit the detail file that
holds it and update the line here. Counts/plans from the 2026-09 reviews (42 MCP tools, a
1.20.0 table reorganisation) are the record then, not current claims.

## Time limits

- `FFMPEG_SKILL_TIMEOUT=0` / `--timeout 0` = no limit on any encode or tool run, including the
  sibling-script outer ceiling, MCP dispatch and ffprobe through `run()`; short read-only
  queries outside `run()` keep 120 s. 0 is the documented "off" for multi-hour jobs; the
  1800 s default protects an unattended agent.
- Outer ceiling is 4x the per-call limit + 60 s: a tool runs several calls, each under its
  own limit; the ceiling only ends a child hung for a non-ffmpeg reason.

## Dry run

- Measurement passes run under `--dry-run`; only writes are skipped (`probe`, `check`,
  `sync`, `multicam`, `scenes`, `cropdetect`, `report`, `silence`, `loudness`, `stabilize`;
  also multi-line `overlay --text` on FFmpeg 8.0/8.0.1/8.1.0, `metadata --auto-chapters`,
  `cut --snap beats`, and `render`/`batch` stages as their own dry runs). Contract:
  `analysis_only`; every other tool runs nothing. A plan on a fake measurement is not a plan.
- A measured input that is an intermediate an earlier dry-run stage would have written is
  skipped, not failed, recorded as `diagnostics.skipped` (`measurement_input_pending`, once
  per path) beside the stderr line.
- `join.py --dry-run` plans on a not-yet-existing input whatever `--on-missing` says: taken
  for an earlier step's output, kept in the planned command, named under `pending`/`notes`,
  never `skipped`. Kind is guessed from extension (audio extension = no picture), so a dry
  run may refuse a mix a real run would join — preferred over the reverse. `expected_duration`
  is null while any input is pending; pending frame/rate/xfade offsets are stub placeholders,
  said so in `notes`.
- `join.py --on-silent` defaults to `warn` at a -50 dBFS whole-file peak: deliberate silence
  exists, failed TTS is digital silence (-91 dBFS), real speech peaks far above -50; peak,
  not mean/LUFS. Pipelines certain every segment speaks opt into `fail`/`skip`. No-audio
  inputs are never silent.
- `verify` accepts `--dry-run` and ignores it (it runs tools for real), saying so:
  `dry_run: false` plus a `notes` line.

## Colour

- `hdr` is a real HDR signal (PQ/HLG/Dolby Vision) since 2.0; tools route on `bt2020_or_hdr`.
  BT.2020 primaries with SDR transfer: `hdr: false`, `bt2020_or_hdr: true`,
  `hdr_format: "BT.2020 SDR"`, still the HDR path (10-bit HEVC, tags preserved) — 8-bit
  BT.709 x264 would clip the gamut unconverted.
- `color.py --to-sdr` converts BT.2020 SDR gamut without a tone map (already SDR; white/grey
  stay). Tone map kept for PQ, HLG, Dolby Vision, `--force` on untagged. Result names the
  path (`sdr_path`, `notes`).
- `cut.py --segments --accurate` uses `-reinit_filter 0` per segment: a mid-source tag change
  is a label, not a conversion (FFmpeg's graph rebuild deadlocked on 8.1.2, #316; no cut
  conversion follows frames' own tags). `silence.py` shares it. Cost: mid-stream size/format
  changes lose concat's own refusal.
- `escape_drawtext()` drops `'` and `%` from burnt-in text: no reliable escape across CI
  FFmpeg versions; a missing apostrophe beats a broken graph.
- `grid.py` composites HDR into 8-bit SDR without tone map (inspection artefact, not a
  deliverable) and notes `color.py --to-sdr`; `join.py`/`broll.py` deliverables keep HDR.
- `look.py -o` verbatim only for a single `--at` with image extension; else `<stem>_<t>s.png`.
- `check.py` colour row WARNs on a BT.601 matrix, naming `export.py` not `--retag`: tagged
  only `smpte170m`/`bt470bg` is BT.601, re-encodes convert it, `--retag` only relabels and
  shifts colours. Untagged 8-bit or BT.709 matrix alone passes.
- BT.601-matrix sources (`smpte170m`/`bt470bg`/`fcc`/`smpte240m`) are converted to BT.709 on
  re-encode; untagged are not (players read untagged SDR as BT.709). Matrix only — primaries,
  transfer, range pass — via `colorspace` with explicit input properties, folded into each
  graph; mixing tools convert each input by its own tags. Exempt: stream copy, prores, HDR.
- RGB pictures (stills, logos, emoji PNGs, sequences, qtrle) convert to BT.709 YUV by explicit
  `scale=out_color_matrix=bt709:out_range=tv` where they enter (FFmpeg default is BT.601);
  palette PNGs expand to RGB first; JPEGs probe BT.601. Where a converted picture meets an
  untagged one, the untagged is labelled BT.709 (`setparams`) so 7.1+ negotiation converts
  nothing; a BT.709 clip beside untagged needs the same label (#696). FFmpeg 7.0.x only: a
  BT.601 clip first in `grid`/`join` still takes others with it — left deliberately.
- Drawn colours (pad, `tpad`, `rotate` fill, drawtext/libass) are drawn in the output's
  BT.709: 7.1+ by labelling untagged pictures (generated ASS: `YCbCr Matrix: None`), before
  7.1 via an RGB copy keeping untouched pixels (`rgb_island()` + maskedmerge). Boxes/bars/
  backgrounds are converted RGB sources, ending drawbox's 4:2:0 chroma quirk. Only colours
  whose YUV differs between matrices change a command. Exempt: GIF, prores/HDR, caller's
  `--ass`, `look.py`/`scenes.py` PNG sheets.
- Mixed or pre-7.1-drawn pictures: full-range is taken to limited first (#410) — mixing
  filters mix samples, not colours. Chains end `scale=out_range=tv`, input range read per
  frame. One-input no-drawing re-encodes keep range; HDR/prores exempt.
- Untagged SDR is labelled BT.709 where turned into RGB for a picture file (`look.py`,
  `scenes.py --sheet`, `export.py --preset gif`), else read as BT.601. Tagged sources read by
  their tag; HDR tone-mapped.
- `color.py --retag` rewrites the stream's own colour description (codec `*_metadata`
  bitstream filter), not just container tags, and verifies stream + first-frame tags. Missing
  filter or wrong tags after copy → re-encode (`reencoded`, `notes`); wrong after re-encode
  → `kind: verification`. ProRes: container retag only.
- `--retag` re-encode tags frames via `setparams`, not output options: 7.1+ `-colorspace`
  feeds negotiation and converts pixels. On 7.1+ a tag is never an output option on a frame
  not already carrying it.
- `--correct` converts through bt601 both legs (709 round trip loses ~5 dB more); RGB source
  on an alpha line excepted (bt709 YUV-storing, bt601 RGB-storing, #496). Default
  `--temperature 6500` adds no term (not an identity).
- `--lut` converts through BT.709 both legs in float RGB (`gbrpf32le`), so an identity LUT
  returns the picture; blends in that RGB; RGB-on-alpha takes `--correct`'s legs.

## Outputs and files

- Existing output refused without `--overwrite`, dry runs included (`kind: input`, before
  ffmpeg). This run's own (or its child tools') files are never someone else's. Side files
  count: `caption.py` checks video + every `.srt`/`.ass` together before recognition/write.
- Rechecked where replaced (#470): target identity (size, mtime, inode, device) recorded at
  check, compared under the output lock before replace; a file another process put there is
  refused (`output_exists`, `changed_during_run`), nothing replaced. Paired files commit
  together or not at all. `--overwrite` replaces whatever is at the path. Residual cases in
  the detail.
- Existing outputs are written via hidden sibling temp (`.<stem>.ffskill-<pid><ext>`,
  `O_EXCL`, `-<n>` if taken) and replaced only on success; a planted symlink there is never
  written through. The by-name swap race is accepted (#456); default audit log opens without
  following symlinks.
- Playlist-shaped inputs refused whatever the name: HLS, ffconcat, DASH (`<MPD` +
  `dash:profile`), IMF (`<CompositionPlaylist` + `ContentTitle>`), by name or bytes before the
  first NUL — a manifest as `clip.mp4` made tools follow its BaseURL. `subfile,...` refused
  as URL; line-break paths refused in concat lists.
- Subtitle/data tracks kept where timeline untouched, dropped where retimed; both report
  `dropped_non_av_streams`. In-place tools try `run_keeping_subtitles()` (text converted to
  container format; refused data stream retried away alone, #539); `export` has its own
  ladder + `non_av_streams`. Timeline movers (`cut` re-encode, `pad --start`, inner/start
  `freeze`, `fit --method speed`, `speedramp`, `broll`, `join`) never copy mistimed cues.
- `caption.py` sidecar `.srt`/`.ass` beside output is a deliverable, by design.
- `examples/out/` and `tests/out/` untracked (`.gitignore`).

## Arguments

- Render clip `speed: 0` = no speed change (same as omitted); negative/non-finite refused.
- `--quality` (and `export.py`'s `--crf`) range-checked once in `apply_common()`;
  `set_defaults(crf=N)` becomes `--quality`'s default. 2.0 removed the `--crf` alias.
- Colour flags validated by `validate_color()` at tool level (`overlay`, `grid`, `broll`,
  `join`, `fit`, `pad`, `waveform`, `straighten`, `background`, `export`) — grep before
  reporting a gap.

## Process and packaging

- `references/process-pitfalls.md` (maintainer diary) is not in the npm package; `scripts.md`,
  `devices.md`, `ci-platform-pitfalls.md`, `docs/contract.md` are.
- `npm test` calls `python3` (Windows CI: `actions/setup-python`); `py`-only machines run
  test files directly.
- Release bump commit carries the skip-CI marker; never quote it in a PR body — a squash
  merge copies it in and skips every workflow.
- ffmpeg failure exits 1 whatever ffmpeg's code (varies by build/stage; 124/127/130/143
  reserved); raw code in JSON as `ffmpeg_returncode`.
- `verified` = what the tool measured itself: every writer probes its artifact, extra
  measurements join `verification`, `verified` is the conjunction. Unfixable spec miss =
  `completed` + `verified: false`, next step in `notes`.
- A plan is a dry run + fingerprints, executed only by `render.py`; `--plan FILE` lives once
  in `emit()`, fingerprint is size + sha256 of first/last 8 MiB, execution re-runs the tool
  with planned argv (guards/staging/verification stay), not recorded command lines.
- Flat success document is the 2.0 shape; `result_v2` withdrawn (placed keys by value:
  number in `metrics`, same key `null` in `details`). Flat typed keys stay; `--json-brief`
  answers size.
- `retryable` always `false`: no failure kind is distinguishable from a deterministic one.

## Decided for 2.0 (issue #189 B), recorded in 1.x

- Time grammar: seconds, `mm:ss(.fff)`, `hh:mm:ss(.fff)`; four-part `hh:mm:ss:ff` is SMPTE at
  source fps, `@fps` suffix names the rate. Single parser `time_arg()`; unknown fps =
  `kind: input` naming `--fps`. Shipped 1.9.0. Rejected: seconds-only in single tools.
- `--codec h264|hevc|av1|prores` + `--quality N` on every re-encoding tool, resolved once
  (`encoder_args()`), shipped 1.8.0; `--crf` deprecated 1.10.0, removed 2.0; `--preset` stays.
  Rejected: piecemeal per-tool `--codec`.
- `hdr` narrow, routing on `bt2020_or_hdr`: see Colour. `hdr_signal` (1.9) stays, equal to
  `hdr`; behaviour unchanged.
- Per-request Context: `STATE` process-global; `run()`/`emit()`/`die()` take optional
  `Context`, not required in 2.0 (one subprocess per call). In-process plan: thread `ctx`
  through those three. Rejected: thread-locals.

## 3.0.0 — floors rise, cut defaults decided for 3.0 apply

- Floors: Python 3.10 (stdlib only), FFmpeg/ffprobe 6.1. Deprecations moved to `removed`
  (`deprecated` empty at 3.0.0); 90-day window half waived in writing.
- FFmpeg < 6.1 refused, not warned (`kind: missing_tool`, exit 127,
  `reason: ffmpeg_unsupported`, `details: {version, required}`; `doctor` `ok: false`) — old
  code paths deleted, so it would fail later/worse. Non-release builds (`N-12345-g…`) not
  refused: age unreadable.
- Python < 3.10 reported, not refused by tools: installer skips it, `doctor` lists it
  `unsupported` with `ok: false`.
- Cut defaults: edit list kept on single `.mp4`/`.mov` copy (`--no-edit-list` restores
  `-avoid_negative_ts make_zero`); SDR HEVC re-encode stays HEVC x265 8-bit BT.709
  (`--no-keep-hevc` → x264); `--vfr-guard` defaults `sampled` (`average` restores 2.x).
  `--edit-list`/`--keep-hevc` still accepted. `precision` = least exact segment's (=
  `least_exact_precision`); `keyframe_snapped` = `start_snapped`; `contract_version` `2.0`.

## External reviews, 2026-09-14 (1.17.0) and 2026-09-13 (1.13.0)

Recorded so none is re-proposed. Items both raised (MCP catalogue, Claude-only eval, SKILL.md
table) stated once; detail files keep each review's wording.

- Eval 18 ran on 1.17.0 before further features; its findings are 1.17.1's fixes (templates
  never reached `--fit-size`, schema refused fit keys, SKILL.md routed no 1.17 features).
- Encoding (#234): all child captures use `encoding="utf-8", errors="replace"`, never the
  machine code page (cp932 box: `?s | no video | no audio`); empty ffprobe output refuses
  (`kind: input`), not nulls with exit 0. Source test bans unencoded `text=True`.
- Roadmap "released version today" moves with the bump (checklist in `CONTRIBUTING.md`);
  `docs/roadmap.md` marks versions to 2.0.0 shipped+evaluated / shipped, eval pending /
  planned, reconciled with `CHANGELOG.md` + `evals/results/`; as of the reviews it had no entry after
  2.0.0, `CHANGELOG.md` being the record of those.
- Large modules split behaviour-free in their own no-change release: `_common.py` → six
  modules (`runner`, `probe`, `decision`, `emit`, `color`, `text`) behind a facade (184
  names); `text.py` → `fonts.py`, `emoji.py`, `drawtext.py`, `wrap.py` behind a shim. Both:
  contract, MCP surface, every `--help` byte-identical. Rejected: `MediaInfo` dataclass
  (probe dicts are the `--json` payload), different overwrite policy.
- Report boilerplate is translated: `Check:`/`Look:` lines are sentences, not labels; full
  Japanese example in `references/report.md`, rule + Japanese lines in SKILL.md.
- Eval prompt `ml2` tests the mux, not a refusal: German SRT + video, expects `caption|render`.
- MCP `tools/list` defaults to core 12 (`render`, `look`, `caption`, `export`, `check`,
  `fit`, `cut`, `audio`, `loudness`, `graphics`, `silence`, `probe`, by eval `expect`
  frequency); rest reachable via `tools/call`, `FFMPEG_SKILL_MCP_FULL=1` lists all, contract
  describes all. (42 tools then.)
- Evaluation is Claude-only, stated not fixed (Sonnet agent, Opus grader, Sonnet trigger
  judge; no cross-vendor number published, none run here). `evals/run.py` is regex/substring
  only (`--prompts`: `tasks.json` or fuller sets), runnable from any harness producing a
  transcript; cross-vendor results are their own number, not a delta.
- Issue #143 real-device corpus: criterion is the run, one row per device family; Windows
  was still open at the reviews. README states actual coverage (contract/tests Linux/macOS/Windows; corpus
  Linux/macOS) instead of over-claiming.
- `--cache` failure paths tested: failed stage caches nothing, leaves no work directory.
- No beat-grid/filler accuracy numbers asserted; they were left to wait for eval-19 data.
- `references/` rarely read in evals, expected: SKILL.md's table carries jobs; pointing at
  references cost tokens without changing outcomes. Fix the table (intent-clustered reorganisation left for 1.20.0 at the reviews), not the
  references.

## 1.15.0 — text people can see

- Colour emoji is a PNG overlay, not a font: drawtext cannot use a colour emoji font at all
  (`Could not set font size to 48 pixels: invalid library handle`; at its only strike,
  `Monocromatic (1bpp) fonts are not supported.`, ffmpeg 6.1.1 + Noto Color Emoji), and an
  installed colour font proves nothing about libass (monochrome outline rendered). Capability
  test is a render probe (`doctor --json .fonts.emoji.libass_color`); PNG composite is the
  only build-independent colour path. Error strings quoted in detail against re-proposal.
- Emoji position from the wrap's averaged em table (no stdlib font parser; dependency out of
  scope): exact at line start/end, mid-line off by prior rounding — measured 17 px on a 24 px
  caption / 1280 frame (0.28 em, ~3% line width), inside the reserved gap. RTL measured from
  rendered end. Gap exact via alpha-hidden ZWSP + `\fsp<px>`; U+2588 (0.66–0.83 em) and
  figure spaces (0.46–0.55 em) reserve no em.
- `graphics.py` ASS route chosen per text: only for unshapeable-by-drawtext scripts, emoji
  gaps, or emoji drawtext would draw (one font, no fallback: `mode: mono` = empty box there;
  libass falls back, so `mono` = libass). Pinned `--text-render drawtext` strips the cluster
  and says so. Latin/CJK/Arabic keep drawtext.
- SRT markup on `caption.py`'s ASS route = ffmpeg SRT reader's set minus free override
  blocks: `<i> <b> <u> <s>`, `<font color>`, `{\anN}` become overrides; other `{\...}` stays
  escaped (cue text cannot `\pos`/`\t`/`\fscx` itself); unknown `<tag>` stays text
  (`press <Enter>` intact). Under `--karaoke`, `<font color>` dropped.

## Detail Files

- `design-decisions.detail-01a-time-and-dry-run.md` — Time limits + Dry run in full, code and
  tests. Open with `muse.read` before changing timeout/dry-run/join-planning/silence rules.
- `design-decisions.detail-01b-colour-routing-and-matrix.md` — Colour, first half: HDR/BT.2020
  routing, `--to-sdr`, `-reinit_filter 0`, escaping, grid/look/check, BT.601/RGB→BT.709 with
  measurements. Open with `muse.read` before touching colour routing/matrix conversion.
- `design-decisions.detail-01c-colour-drawn-range-retag-correct-lut.md` — Colour, second
  half: drawn colours, range, RGB files, `--retag`, `--correct`, `--lut`, rejected
  alternatives. Open with `muse.read` before touching those paths.
- `design-decisions.detail-01d-outputs-arguments-process.md` — Outputs/files, Arguments,
  Process/packaging, incl. replacement-race analysis. Open with `muse.read` before changing
  output refusal/staging, playlist refusal, stream keeping, result shape.
- `design-decisions.detail-01e-2-0-3-0-and-review-2026-09-14.md` — Decided for 2.0, 3.0.0,
  review 2026-09-14 (P0-1–P2-12) in full. Open with `muse.read` before re-proposing its items.
- `design-decisions.detail-01f-review-2026-09-13-and-1-15-text.md` — Review 2026-09-13 and
  1.15.0 text in full. Open with `muse.read` before re-proposing the emoji font route or
  changing caption markup.
