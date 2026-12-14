# Design decisions detail — Change scope for sound/cuts/projects, protocol roots, join default, non-finite, MCP, millisecond exactness, flag refusals

Behaviours that look like bugs but are decisions, in short current form; full entries
(rationale, measurements, code, tests) are in the detail files at the end.
Report one only if its rationale no longer holds, saying which sentence is wrong.

## After 4.8.3 — a declared change scope for sound: `--expect-audio-changed` (#442 phase 2)

- **Same contract as `--expect-changed`, for sound.** Caller declares where sound may differ
  (`SPAN|none`); tool only measures. "Not compared" (another length, missing track, failed
  pass) is FAIL; a declared span that did not change, and files not encoded alike (codec,
  rate, channels), are WARN. Spans closed, placed on whole windows. Same length only.
- **0.1 s windows; the last partial window is not compared** (codec padding there read as a
  change). Window times are on the container's clock (index × 0.1 s plus the audio stream's
  lead), so a span means the same second as for `--expect-changed`.
- **Two tests, not a waveform floor alone** (AAC noise re-encode differs too much; a high
  floor would pass gains), per channel against the louder file: difference RMS above
  **-3 dB** of signal (and -70 dBFS), or levels over **2.5 dB** apart (both above -60 dBFS;
  the gain test). From 78 re-encodes: AAC ≥64 kbps and MP3 128 flag nothing unchanged; AAC
  32 and Opus 64 on noise flag, row prints floor and `quiet_peak`. +2 dB is under by design.
- **No `--audio-change-floor`** (feature freeze; owner's 2026-11-26 decision covers the flag
  and its result fields, not a second flag). Constants `probe.AUDIO_REL_DB`/`AUDIO_LEVEL_DB`.

## After 4.12.0 — a cut checked against the reference minus its spans: `--expect-removed` (#442 phase 3)

- **Declared, never detected:** span taken out of the reference, rest paired as phases 1–2;
  no alignment search (it would pair a wrong cut too). Removed spans in reference time,
  changed spans in this file's time.
- **A frame is removed when its own time is in the span, start included, end not**, matching
  `cut.py --remove` frame for frame; sound is cut at the same instants after resampling to
  48 kHz and joined before subtraction.
- **Mismatch is FAIL, two kinds:** counts/lengths still disagree → "not compared", saying how
  many frames/seconds are left; counts agree but a different part was cut → undeclared change
  at its own time.
- **Not for stream-copy AAC cuts** (packet landing measured 21 ms late; noise reads changed
  everywhere — a true difference, reported; check a `cut.py --accurate` cut). No join
  tolerance or new floors (freeze).

## After 4.16.0 — change scope from two render.py projects: `--compare-project` (#442 phase 4)

- **Declaration from the edit, check is check.py's:** differing keys map to the phase 1–3
  flags, run against OLD's own output. Nothing new measured.
- **What no span states is refused before the first stage** (`project_diff_not_derivable`,
  `--dry-run` too): a clip added/removed/re-timed other than a later `in` on the first clip
  or earlier `out` on the last, and any `transition`/`silence`/`fit`/`frame`/`audiogram`/
  `snap` change — those move frames by an amount only the render knows.
- **A whole-file setting is the whole stream:** `audio`/`loudness`, `brand`/`template`,
  `export` (both), span `0` to previous length, other stream still held unchanged. Same for
  sound under a trim with an `audio`/`loudness`/normalising-export present.
- **A layer or cue is its own window, old and new** (differing overlay/graphic entries
  declare both; a cue in one file only, itself). Caption times as caption.py reads them;
  ASS/inline text is the whole picture. Files compared by `batch.file_key()`.
- **Under a trim, a head-moved layer is unchanged only with no clock of its own** (not
  video, end-less graphic, fading whole-clip overlay, or started before the cut). Windows
  closed at both ends (`"end": 2` draws at 2.000 s).
- **Only the two scope rows decide `ok`** (format/judgement rows kept in
  `compare_project.check`); `ok: false` fails the render (`kind: verification`, file kept).
  No option beyond the flag (owner 2026-11-27). Still open in #442: a whole clip removed
  from a cut list, the floor survey, `--change-grid`.

## After 4.13.0 — dropped and repeated frames in `check.py --content` (#574)

- **Held to the file's own median step, not its stated rate** (dropped frames already lower
  `avg_frame_rate`, so grading only constant-rate files would skip the files the row is for).
  A step over 1.5 median steps is `round(step/median)-1` missing frames: **gap is WARN**
  (a phone lowers its rate in low light on purpose), **repeated time is FAIL**. From packet
  presentation times, no decode. The row is `check.py`'s only, not `batch.py`'s table.

## After 4.14.0 — an FFmpeg the test suite does not run is said, not refused (#556)

- **Whole majors 6–9** (`runner.TESTED_FFMPEG_MAJORS`, what CI installs; a test reads
  `.github/workflows/ci.yml` so they cannot drift). Outside that, one
  `ffmpeg_version_untested` warning per run at the first ffmpeg/ffprobe lookup; nothing is
  refused. Git/vendor builds are `build: git` (neither tested nor untested), unreadable is
  `build: unknown`. Doctor says the same (`ffmpeg_tested`); README names that field.

## After 4.14.0 — a timed zoom on video (#647)

- **Options on `fit.py`, not a new tool** (`--zoom in|out`, amount default 1.3, start,
  duration; `--crop-x/y` anchor). Per-frame `scale=eval=frame` + `crop`, **not `zoompan`**
  (it makes its own frames/timestamps). Sides in 4 px steps, offset even.
- **Linear; start zoom held before, end zoom held after**, in output seconds; drawn on the
  delivered frame after reframe, before fades. The zoom adds no detail (one lanczos upscale
  of the delivered frame).
- **`zoom.check` measured or says not** (packet times vs source; trim/retime/VFR/`--fps`
  → `measured: false`, never a pass). Refused: amount ≤1 or past 16384 px, start/move past
  output end, zero duration, `--zoom-*` without `--zoom`, stills.

## After 4.14.0 — protocol allow-list and FFMPEG_SKILL_ROOTS (#572)

- **Every ffmpeg/ffprobe input carries `-protocol_whitelist file`**, second guard behind
  the URL/playlist refusals (a demuxer can find a name inside a file), first among the
  input's options. It removes inherited `data:`/`crypto:` and keeps network protocols out;
  it does not stop reading another local file (the playlist refusal). Not built: AVI/GAB2,
  HLS behind ID3.
- **`FFMPEG_SKILL_ROOTS` bounds every input/output to named directories, off by default.**
  Set (absolute, `os.pathsep`-separated), a path not resolving under a root after
  `realpath()` is refused (`path_outside_roots`, dry runs too); a non-absolute entry allows
  nothing, listed in `ignored` (a mistake narrows, never widens). One check,
  `runner.refuse_outside_roots()`, at every path guard (ffmpeg I/O, tool outputs/side files,
  caller text/JSON, concat entries, `--lut`, orchestrator dirs; children inherit it).
  **System temp always allowed** (child intermediates), so a caller's file there is too.
  Reading `templates/` allowed, writing not; fonts unchecked; a post-check symlink swap is
  not closed.

## After 4.17.0 — join.py joins without a crossfade by default (#681)

- **Default `--transition none`: "join these" is the summed length** (was a 0.5 s fade,
  shortening each boundary and reading back as asked). A crossfade is named by the caller.
  Owner chose this 2026-11-27; way back is `--transition fade`.
- **`--duration` with no transition (or `--transition none`) is refused, not ignored**
  (default now unset; 0.5 s when a transition is named) — a caller who wrote it meant a fade.
  In-repo callers keep their output: render.py and timeline export pass the project's
  transition by name, demos already name theirs.

## After 3.3.0 — non-finite numbers are refused in one place

- **`add_common()` registers `finite_float` for every `type=float`; `parse_time()` refuses
  non-finite times** (argparse accepted `nan`/`inf` on all 232 float flags; one registry
  entry covers flags added before/after, per-flag checks cannot keep up). `--json`: `kind:
  input` document; else exit 2. Numbers inside strings probed in one place only.

## After 3.4.3 — MCP Registry entry published by the release, not by hand

- **`release.yml` publishes `server.json` after npm**, asking both registries every run
  (a re-run finishes a failed publish, listing `main`'s then-current version). Exact
  name+version query, not the paginated list; unaskable registry, other status, `npm view`
  failure or npm E404 stop the step. GitHub OIDC auth, pinned Sigstore-verified
  `mcp-publisher`; steps may fail without undoing the release, a last step turns it red.

## After 3.6.0 — fold-down, tone map and overlay keep source levels and depth

- **`audio.py --downmix` is quieter by design:** BS.775 weights (centre/surrounds 0.707,
  LFE dropped), pan `<` scaling gains to sum 1 (front alone -7.7 dB on 5.1, -9.9 on 7.1;
  in-phase full level cannot clip). No limiter — loudness is `loudness.py`'s job.
- **`--to-sdr` linearises at 100 nits/unit, `tonemap` gets the source peak; `--peak` is PQ
  only** (HLG decodes for 1000 nits; PQ at `--peak` and HLG 100 % land on Y 235). `look.py`
  uses the same chain at defaults; `--compare` converts each picture by its own tags.
- **Overlay onto a >8-bit picture on a >8-bit line runs at 10 bits** (`yuv420p10` etc.;
  8-bit layers widened in depth only). Unchanged: 8-bit main, SDR H.264, alpha line,
  RGB-layer colour on HDR. `--video --opacity` scales alpha with `lut` in YUV (RGB
  `colorchannelmixer` returned the main picture BT.601 under a BT.709 tag).

## After 3.6.0 — MCP annotations and argument values (audit A9, A10)

- **Over MCP, `probe`/`check`/`cropdetect` refuse `plan`; the property stays listed**
  (`readOnlyHint`, but `--plan` was writable; 3.x removes no schema property). Descriptions
  say so; server sets `FFMPEG_SKILL_READ_ONLY=1` against raw `argv`. Other tools are
  `destructiveHint: true`.
- **A value starting with `-` is passed as `--flag=value`; others keep `--flag value`**
  (argparse reads a separate `-` token as an option). Only those values change form, so
  recorded argv and cache keys are otherwise unchanged; dash-leading positionals follow
  `--`; `output`/`loudness.lufs` use their long flags there. A raw `argv` passes as given.

## After 3.6.3 — a tagged version npm never got is finished by dispatch, on its tag (#448)

- **`recover` refuses a run whose commit is not the tag's** (npm provenance names the run
  commit). Tags to v3.6.3 predate it, unrecoverable by CI. It shares `release.yml`'s
  concurrency group and trusted-publisher filename.
- **A recovered version below npm's is published as `backport`** (`latest` never moves back);
  the plugin branch takes it only if its tip is older, the MCP Registry only if it goes out
  as `latest`. A second dispatch stops at "npm already has it", so a failed plugin/registry
  step in a recovery is finished by hand.

## After 3.7.0 — a platform's upload limits are guidance (#485)

- **`check.py --platform` WARNs, never FAILs, over the table's length/size limit**
  (`basis: guidance`; limits change by account, table dated and known to differ).
  Unmeasurable is WARN `could not measure`, never PASS. Encoding rows stay requirements.
- **A caller-stated limit still FAILs** (`--max-duration`/`--max-mb`, `basis: requirement`).
  **`export.py` still trims to the table maximum** and its `duration` step still fails over
  it (that verifies the trim, `--allow-long` is the way out); the table's numbers stay
  dated, not kept current here, or a second copy would drift again.

## After 3.8.0 — unstated length, and sound trimmed to the sample (#491, #493)

- **A tool computing with the length refuses an input stating none** (`duration: null`;
  as 0 s it caused tracebacks and verified 0.04 s joins). `input_length()` refuses, hinting
  the remux, not per-tool measuring. Pending input, stated 0, stills pass; flag-only users
  refuse only then; `cut.py` = no upper bound; loudness/check report not measured.
- **grid/broll/multicam end sound to the sample** (audio.py's conform: pinned rate,
  `apad`/`atrim` by count, `-t` half a sample past). Pending input keeps the old filter;
  MP4 stated duration stays whole-ms (edit list).

## After 3.8.1 — a length or silence between two milliseconds

- **Output `-t` is the millisecond unless it names another sample count**
  (`length_output_t()` microsecond text; `runs_on=True` where sound runs on). No sound/
  pending input: ms. **No half-sample slack** — the `-t` also ends the picture.
- **Non-whole-ms silence counted in samples** (`silence_filter()`; whole-ms keeps old text,
  `round()` not `int()`). After 3.8.11 head silence = the `tpad` frames' length. **Picture
  `tpad` keeps its ms** (whole frames either way).

## After 3.8.3 — the millisecond in fit.py, broll.py, sync.py, and where it changes nothing

- **`fit.py --method trim` ends sound on a sample-written `-t`** (`runs_on=True`);
  `--method speed` only when too small to retime (a retimed track ends 13–62 ms short,
  `atempo`'s; conformed to target samples after 3.8.11). The `-t` also bounds the picture;
  without sound the ms stays (frame-counted after 3.8.11).
- **`broll.py` delays a cutaway's sound by `--at` to the sample** (whole ms keeps
  `adelay=MS|MS`, rounded). Its picture bounds and `--audio b` gate kept ms text here; both
  changed after 3.8.11, the sound's delay with them.
- **`sync.py --replace-audio` delays by the measured offset to the sample** (whole-ms at
  default `--fine-ms 1` without `--fix-drift`, so the command is unchanged there).
  `--trim-second` kept ms here on a reason that does not hold; after 3.8.11 it delays to
  the sample. `multicam.py`'s `adelay` unchanged (whole-ms step; `--fix-drift` unmeasured).
- **Where ms changes nothing, measured and left:** join's silent-part `-t`, insert/
  background `-t` (1/fps time base), grid trim/tpad behind `fps`, export's whole-second
  maximum, broll's stream-copied `-t` (FFmpeg 6.1.1 only).

## After 3.8.5 — a flag value the tool cannot honour is refused

- **`--timeout` is 0 (no limit) or a waitable number of seconds; else refused** (negative
  removed the limit; huge overflowed `poll()`). `MAX_TIMEOUT` 500000 s; longer jobs pass 0.
  Invalid `FFMPEG_SKILL_TIMEOUT` still reads as 0 with `timeout_env_invalid`. Outside the
  bound `child_limit()` gives no ceiling — the child refuses that `--timeout`.
- **Ranges checked in the owning tool, `die()` in prose** (no shared table). Meaningful
  values kept (`--aspect 0:9`, `--min-silence 0`); some thresholds left unchecked (detail).
- **A parameter of a switch that is off is refused by comparing with its default** (passing
  the default explicitly is not refused; argparse cannot tell them apart).
- **`audio.py --voice` and `--denoise` combine** (light: denoise after highpass; medium/
  strong: own stage at `--denoise-strength`), not alternatives with `--voice` winning.
- **`overlay.py --video --fade` is refused, not implemented** (a YUV video-layer fade is a
  feature with its own colour tests); same for a render.py overlay entry with both.
- **A template pack refuses one render's flags** (`--stop-after`, `--cache`, `--from`,
  `--work`, `--keep`, `--export-timeline`) and forwards `--audit-log`.
- **Multi-track `--mode mux`: `--offset` is every track's, `--min-duration` the first
  track's** (others keep their lengths, said in a note; after 3.8.7 no muxed track is
  wrapped or split). **`cropdetect.py --limit 1`** is written as the top pixel code of the
  source's bit depth. **A batch.py recipe's unknown key is refused** (no comment key).

## After 3.8.6 — what a dry run decodes, and a pending input has no length (#466)

- **`probe` is `analysis_only` under `--dry-run`**: `none` promises no ffmpeg runs, but
  `--analyze` decodes 20 s per video input under `--dry-run` too, and that measurement is
  the point of a read-only dry run. Without `--analyze` only ffprobe runs.
- **`graphics.py --dry-run` on pending input plans to `--start` + 10 s** (noted; templates
  animate towards the end). `silence`/`crop`/`freeze`/`loop`/`redact`/`speedramp`/
  `multicam` still refuse such a dry run.

## After 3.8.7 — render.py, batch.py, sequence.py audit findings (#458)

- **Cache keys read mtime in nanoseconds, not every byte** (name, size, `st_mtime_ns`,
  first/last MiB). Mtime set back and whole-second filesystems stay unseen — `--force`, not
  a full hash every run. Old keys change once. Project keys cover every named file; inline
  chapters are content-keyed.
- **render.py's work directory belongs to one run** (`mkdtemp()` beside the output).
  Explicit `--work` replaces only render's own unchanged stage files (identity recorded in
  `.ffskill-render-stages.json`); foreign/edited files refused, nothing ever deleted. A dry
  run removes a `--work` it created.
- **Output named for its container:** batch `.webm`→`.mp4` unless recipe `ext`; render
  without export refuses a mismatched name (MP4 family = one), never converts.
  `sequence.py --dir .` outputs beside the folder, named for it.
- **Caller text fits its file, or is refused where the change would be silent:** chapter
  titles with LF/CR/NUL refused; EDL names space out breaks/controls, FCPXML replaces
  XML-illegal characters; pack-table names are one line, `|` escaped; lone-surrogate JSON
  refused where read.
- **EDL refuses what CMX 3600 cannot number** (>999 events, record past 24:00:00:00 from
  01:00:00:00; hint names `.fcpxml`/`.otio`); source timecode wraps at 24 h.
- **`batch.py`'s glob matches case-insensitively on every platform** (each letter outside a
  `[...]` class either case; a class keeps its letters); a glob matching nothing is a note.
- **The rest:** `--stop-after export` stops after delivery; executed plans report absolute
  output paths; `--export-timeline` probes once per file; `--list-templates`/`--init` print
  JSON under `--json`; audiogram takes `$BRAND`, draws `$TITLE` as a lower third 1–6 s
  (not inside the audiogram block); a pack writes into `-o`'s directory; reference lists
  ten `normalize` presets, no `--codec`; `examples/brand.json` has no unread `loudness`.

## Detail Files

Full entries (rationale, measurements, code, tests). Open with `muse.read`:

- `design-decisions.detail-06a-compare-scope-sound-cuts-projects.md` — #442 phases 2–4:
  `--expect-audio-changed` floors and their 78 re-encodes, `--expect-removed`,
  `--compare-project`. Open before changing the change-scope check or its floors.
- `design-decisions.detail-06b-frame-timing-ffmpeg-zoom-protocols-join.md` — frame timing
  (#574), untested FFmpeg (#556), timed zoom (#647), protocol allow-list and
  FFMPEG_SKILL_ROOTS (#572), join default (#681). Open before touching check timing, zoom,
  input/path guards, or join's default.
- `design-decisions.detail-06c-nonfinite-mcp-levels-platform-limits.md` — non-finite
  numbers, MCP Registry publishing, downmix/tone-map/overlay depth, MCP annotations and
  dash values, release recovery (#448), platform limits as guidance (#485). Open before
  changing argument parsing, MCP surface, colour/level chains, or release workflows.
- `design-decisions.detail-06d-unstated-length-sample-exactness.md` — unstated length and
  sample-exact sound, 3.8.0–3.8.3 (#491, #493, #470 follow-ups), including where the
  millisecond changes nothing. Open before touching length handling or `-t`/silence text.
- `design-decisions.detail-06e-flag-refusals-dry-run-render-batch-audit.md` — flag refusals
  (3.8.5), dry-run contract (#466), render/batch/sequence audit (#458). Open before changing
  flag validation, dry-run semantics, cache keys, work directories, or EDL/batch naming.
