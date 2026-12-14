# Design decisions detail — Nothing happens silently, deprecations, intermediates, check rows, join/copy, export, one clock

Behaviours from 2.11.0–3.1.5 that look like bugs but are decisions. This file is the short
form, in current terms; the full entries — rationale, measurements, code and test names —
are in the detail files at the end. Report one only if its rationale no longer holds, and
say which sentence is wrong. When a decision changes, edit it in the file that holds it.

## Current forms first

Two entries were superseded inside this range, so their original wording is history:

- **FFmpeg 5.x support was removed in 3.0.0** (deprecated in 2.14.0, when Debian 12 still
  shipped 5.1); floor FFmpeg/ffprobe 6.1, every tool refuses older. Deprecation was
  stderr-only (contract `deprecated` + doctor/installer line, never a failure).
- **The intermediate preset is `superfast`, not 2.15.0's `veryfast`** (2.16.0, below).

## 2.11.0–2.12.0 — nothing happens silently

Every refusal, rejection, skip, fallback or swallowed error leaves a structured record a
caller can read — fields in the `--json` document, not only prose in `error.message` —
plus its stderr line.

- **A refusal is `refuse(kind, reason, message, **details)`.** `error.reason` is a stable
  code from the contract's closed list (`json_output.error_reasons`); `error.details`
  carries the values the message is written from. Both are absent on a non-refusal.
- **Records are under `diagnostics: {warnings, fallbacks, skipped}`**, not top-level
  `warnings`/`skipped` (names taken by check/join); `{code, message, ...facts}`, present
  only when an entry exists; render absorbs stage entries adding `stage`. Kept once per
  run, stderr printed each time.
- **Every diagnostic code is a contract enum** (`json_output.diagnostic_codes`), source-checked
  both ways; no stderr-only `warning:` under `scripts/`. **Fallback** = another route taken,
  result differs (`odd_dimensions_scaled_even`, `non_av_streams_dropped`, `av1_encoder_libaom`,
  `font_substituted`); **skip** = a step that would normally run and did not; rest warnings,
  including render's `frame_from_export_preset`/`normalize_on_by_default` (stderr kept).
- **The audit log is appended only where an event names a place, never fails the run:**
  refused plan to `<plan>.audit.jsonl`, lock event to `.<output>.ffskill-audit.jsonl`,
  `--audit-log` replacing both, otherwise document-only. Failed write warns
  `audit_log_unwritable`; nothing under `--dry-run`.
- **A refused plan lists every input** in `details.inputs`
  (`[{path, status: unchanged|changed|missing, expected, actual}]`, `actual` `"missing"`
  for a gone file). Inputs absent when the plan was made are `unbound_inputs`
  (`plan_version` stays 1) and warn on execution, not refuse — a plan over an earlier
  step's output is the use case.
- **A live holder's lock is taken over only after its own limit** (`child_limit()`: 4×
  `--timeout` + 60 s; `--timeout 0` never), stored as mtime minus an hour so old versions'
  "older than an hour" means past-deadline; lock holds only the pid. Dead pid: at once.
  Takeover `stale_lock_taken_over` + audit; no lock creatable: `output_unlocked` + audit.

### A degraded or partial result is never reported as the asked-for one

- **A stage's verdict is the parent's.** `absorb_stage()` carries stage `notes`
  (tool-prefixed) and verification steps tagged `stage` (except passing
  `probe`/`exists` of the intermediate; `verified: false` with no failing step adds a
  synthetic step). `render.py`'s `verified` is every stage's conjunction; same for an
  executed plan and a pack's renders.
- **A cache hit replays what the stage verified** (sidecar through `absorb_stage()`).
  Every miss is in `cache.miss_reasons`; damaged entries warn `cache_entry_damaged` +
  audit. Store/input/banner failures are recorded warnings/fallback.
- **`"check": {"content": true}` without a platform runs** (youtube assumed, WARN rows);
  failure is `kind: verification`. An unperformed check stage is recorded
  (`check_dry_run`, `check_nothing_to_check`); unparsable check.py output is a structured
  failure (`check_output_unparsed`, `exit_code`, `stderr_tail`).
- **`export.py` says what it cut and what it could not measure:** trim is
  `trimmed: {from, to}` plus a note, not a warning; unmeasured loudness is a null
  `loudness` block (`measured: false, reason: not_measured`), a failing step and
  `loudness_not_measured` — after `--normalize` too, never reusing the old level. No-audio
  preset records `loudness_no_audio` skip.
- **`multicam.py`'s `cuts` name the camera on screen** (0 when the asked camera has not
  started) with a `camera_not_started` fallback.
- **`report.py` accounts for every section** as a verification step; unbuildable is
  `ok: false` + `report_section_missing`. Compliance `ok` = table present, `passed` =
  verdict. Dry-run sheet `report_section_dry_run`; `--no-sheets` not recorded.
- **`batch.py`: `ok` = every step completed, `verified` beside it.** Unverified rows are
  listed, not failed; failed `error` is the step's object; a recipe error common to all
  items is refused once up front.
- **An interrupted batch reports every item** (own SIGINT/SIGTERM handler, children
  stopped): finished, `interrupted: true`, or `skipped: "interrupted"`; `total` is the
  folder's count; exit 130/143, `kind: interrupted`; `--watch` stops.
- **A batch cache hit is served only while its output is unchanged** (`{size, mtime_ns}`
  stat). Changed output misses (`output_changed`); a pre-2.10.11 entry without identity
  is not served (`entry_unverifiable`, one re-run); unparsable cache warns
  `batch_cache_reset` with an audit line; unreadable `recipe.project` warns
  `recipe_project_unreadable`.
- **`batch.py --watch` waits for a source to settle** (same size+mtime as previous poll, or
  first seen ≥1 interval after modification; else `skipped: "settling"`, `ok: false`) **and
  replaces only its own earlier output** — final/side files identical in size/mtime/inode,
  per item/path, checked at write via `OWNED_ENV`, never global `--overwrite`. Anything
  edited/replaced/foreign is refused (`output_exists`); `deliver()` rechecks under lock.
- **`verify.py` keeps each tool's own failure** (kind/reason/message/details/exit_code;
  probe's own message); inapplicable steps are listed `skipped` with SKIP rows, and
  `total`/`failed` count only steps that ran.

### The remaining silent paths, converted

- **An unreadable encoder list is named, not a missing encoder:** `ffmpeg_list_unreadable`
  once; `--codec av1`/`prores` refuse `encoder_list_unreadable`, a read list lacking it is
  `missing_tool`/`encoder_missing`. Refuse rather than guess. `--hw`: VT "could not be confirmed".
- **The CRF clamp is reported at the HEVC HDR line** (x265 CRF+2: `--quality 50`/`51`
  encodes at 51, `crf_clamped` with requested/asked/used); AV1 cap 63 checked the same.
- **`FFMPEG_SKILL_TIMEOUT` keeps its meaning:** non-number/NaN → 1800 s, negative → 0
  (no limit), blank unset; invalid values warn `timeout_env_invalid` only when no
  `--timeout` overrides. Negative was not changed to the default — that would change a
  running deployment's setting in a patch.
- **`font_used` says which font drew the text, as far as knowable** (`how`: `font_file`/
  `script`/`resolved`/`by_name`/`fonts_dir`/`ass_styles`; `by_name` claims no file).
  Substitutes detected by family comparison; generic aliases never substitute; Windows
  libass stays `by_name`. Coverage records: `font_lacks_script`, `font_coverage_unverified`,
  `fonts_dir_lacks_script`.
- **Counted skips get fields too:** cropdetect `windows`/`windows_failed`; sync
  `drift_skipped_reason`; caption `ass_shifted`/`ass_unshifted`/`ass_malformed`; silence
  filler `matched_untimed`/`matched_too_long`. `sync_low_confidence` is one record.
- **A timeline that does not parse keeps its reason in a `timeline_parse_failed`
  warning;** the `parse` step stays `{step, ok}`. Non-object JSON is a reason, not an
  `AttributeError`.
- **The MCP server answers a non-JSON line with `-32700`, id null;** a non-object JSON
  value and a notification get no response.

## 2.15.0–2.17.4 — intermediates, dropouts, declick, Windows font paths

- **Only a stage re-encoded by an encoding export gets the faster intermediate preset**
  (`superfast`; x265 HDR same); no/`copy` export or `--stop-after` keeps its default.
  `--fast`/stage `--preset` win, `--intermediate-preset medium` off, preset in cache key.
  SSIM vs lossless: veryfast 33 s/0.9863, superfast 30 s/0.9868, ultrafast 26 s/0.9814 —
  ultrafast's saving costs quality the export cannot win back.
- **A dropout only WARNs:** gaps ≤-80 dBFS, 20 ms–1 s, >50 ms from ends, sound both sides
  (room tone ~-60 stays out). Tail/lead-in excluded; 2 s zero-pad first. Noise gates make
  these on purpose, so never FAIL. Separate audio-only decode (log-name clash).
- **A re-encoded `cut.py --segments` join fades sound 20 ms each meeting side** (butted
  cuts click: step 14× the tone's own max sample change at 440 Hz); file start/end stay
  as cut, stream-copy joins stay unfaded (fading would make them lossy). `declick_ms`
  reports it (null if none re-encoded); `--no-declick` restores the butt join.
  `silence.py` gets no declick fade — it cuts inside silence (its render later moved
  to `cut.py`'s re-cut with `DECLICK_S` 0; see 3.1.5).
- **drawtext gets an ASCII font path on Windows** (ANSI `fopen`): 8.3 short name, else a
  hashed-name copy in the private folder (`font_path_copied`, removed after). Plans bind
  the user's font. libass unaffected.

## 2.18–2.20 — co-reported items, filler words, yardsticks

- **A missing stream is a failed check, not a note** (#367: a TS cut lost its video under
  `verified: true`). Expected composition comes from the input probe plus arguments
  (`input_premeasurement`); `cut.py`/`join.py`/`export.py` check via
  `emit(expect_streams=...)`, failing rather than warning.
- **A failed step carries `attribution: unresolved`** unless the tool sets one — artifact,
  reference, instrument or provenance is wrong and no tool knows which; re-running can
  destroy the evidence.
- **`unverified` is a fixed per-tool table beside `emit()`** (`UNVERIFIED`, contract
  `unverified_properties`), naming what a caller might assume was checked.
- **One true-peak tolerance, 0.1 dB** (was 0.1/0.05/0.0 across tools; two loudnorm passes
  differ by about that much, so tighter fails on measurement noise).
- **New filler lists (`ko`/`zh`/`ru`/`nl`/`pl`/`tr`) hold disfluencies only.** Content-
  like fillers are discourse markers for `--filler-extra` (그/저/뭐/이제, 那个/这个/就是,
  ну/типа, şey/yani); `额` is in neither list. Seeds, no measured accuracy.
- **A filler may span several tokens** (≤`FILLER_MAX_TOKENS`, longest wins), and in an
  unspaced script needs a boundary each side (punctuation, 0.1 s pause, edge, spaced word)
  so a real word's middle is not cut; run into the next word, it is kept. `you know` now
  matches; whisper.cpp unspaced tokens are not glued.
- **Traditional Chinese is a font choice:** `zh-TW`/`zh-HK`/`zh-MO`/`zh-Hant`/`yue` look
  up `zh-hant` while the script stays `zh`; no Traditional face draws Simplified and
  records `font_variant_missing`, not a refusal.
- **export.py holds written length to the preset maximum, container duration, no
  tolerance** (a 90.10 s Reels file passed export while check failed it). Since #485
  check.py's length row is WARN guidance; export's step verifies its own trim and fails.
- **loudness.py trims sound to the input's length** (`atrim=duration=` from the first
  sample, directly after loudnorm; an `aresample` between broke FFmpeg 5.1 layout
  negotiation). `duration` step allows one AAC frame, ≥0.03 s.
- **join.py reports `inputs_duration`/`transition_shortening` beside the joined length,
  without failing** — fade shortening is expected, and the expected length alone cannot
  show it.
- **silence.py labels removed spans `digital` (≥99% ≤-90 dBFS) or `below_threshold`,**
  removing both as before; calling room tone "silence" hid audible material taken.

## 2.21.1–2.23 — streams that end early, silence reporting, flashes

- **Streams check counts, compares ends, decodes both ends.** `stream_lengths` allows
  inputs' gap + 0.25 s, ends not lengths; `decode` reads first/last second of each kept
  stream. Unreadable length fails.
- **A TS stream copy that wrote no video is redone as a re-encode**
  (`reencode_reason: stream_lost`): the TS demuxer does not seek back to a keyframe, so a
  window with none writes no video packets while ffmpeg exits 0.
- **Printed commands are shell-quoted by allow-list** (`[A-Za-z0-9_@%+=:,./-]` unquoted,
  else single-quoted); ffmpeg itself always gets argv. A deny-list missed backtick, `#`,
  `~`, `!`.
- **A silence cut near sound warns, not fails:** `cut_points` RMS 50 ms either side,
  `cut_warnings` within 10 dB of threshold; `verified` unchanged. Filler cuts measured,
  not flagged; loudest channel; failed decode `cut_points: null` + `cut_levels_unmeasured`.
  `--timemap`: checked up front, written after the cut, artifact like `--edl`.
- **No `--padding` flag; `--margin` default 0.15 s → 0.2 s** (weak word endings).
- **A flash only WARNs:** one frame stepping ≥12/255 luma in and out (64×36), neighbours
  within a quarter of the smaller step — the return test excludes whip pans/cuts. Real
  strobes exist, so never FAIL. In-ffmpeg reduction (6 bytes/frame), separate pass; time
  from packet PTS, else `~` index/rate, else `frame N`; unmeasurable is not 0. Cover art skipped.
- **`first frame`/`flashes` are `kind: judgement`.** Flat first frame (luma spread
  <4/255) WARNs, dark alone does not; undecodable first frame is a WARN, not a missing
  row; the fix starts "a fade from black is a choice".

## 2.24 — join/copy, identity, compare, export size and repair; incomplete input

- **join.py `--copy` is opt-in; mismatch refused, not re-encoded.** Signature (first
  video/audio) plus: edit-list hidden pre-roll, A/V ending >50 ms apart at either clip
  end, result packet count/length vs clips' totals (beside-output, renamed in only if
  both hold). Stream count/order must match (concat maps by index), checked first.
- **`cut.py --remove` is `--segments` inverted,** same code path. Overlaps merge, ranges
  clamp (start before 0 too), leftovers under one frame drop; `--snap beats` refused.
- **Output identity is size + `mtime_ns`, not a hash** (one `stat`; hashing a master costs
  seconds and proves nothing more here). `--expect-identity` mismatch FAILs; without the
  flag, check.py grades as before and reports `input_identity`.
- **`check.py --compare` pairs in decode order, does not align:** SSIM/PSNR one pass,
  `setpts=N` re-timing so timestamps cannot mispair frames; differing frame counts named
  in `notes`; different sizes not compared (WARN — scaling measures the scaler); WARN at
  mean SSIM 0.98 with worst frame/time; cover art excluded.
- **`export.py --max-mb` is two-pass x264 at a computed bitrate, then measured** (budget
  97% of MB MiB less preset audio, over kept duration; overshoot is a `file_size` failure
  plus `size_over_limit`). Refused: non-x264/copy/GIF presets, VideoToolbox `--hw` (no
  two-pass), `--crf`, no duration, under 100 kb/s for picture (refusal states the bitrate).
- **Incomplete indexed input stops a media write (#470):** `input_incomplete` on
  `File ended prematurely`/`partial file`, even on exit 0; output removed, before
  promotion/fallback. Not general corruption: short/stills/VFR/trims valid, clean-boundary
  TS prefix undetectable, copy repair/`run_analysis(check=False)` exempt, missing `moov`
  unreadable.
- **`export.py --repair` is a copy-preset flag, not a tool** (`+genpts+discardcorrupt`,
  `ignore_err`, `make_zero`); refused with re-encoding presets. Judged on timestamp
  warnings only (output > input fails); decode-error counts reported, not compared;
  remaining errors `repair_incomplete`.

## 3.1.5 — both streams on one clock (#409)

ffmpeg shifts every stream of an input by one constant. Tools that rebased a stream to its
own first sample (`PTS-STARTPTS`) or cut on its own grid lost a late sound's offset under
`verified: true`. Now both streams cut on the same bounds, shift by the same constant, and
a late sound is padded (`aresample=async=1:first_pts=0`), via `_common/decision.py`
helpers. Measured with a one-frame flash and a 40 ms beep at the same instant.

- **`silence.py` renders through `cut.py`'s re-cut, `DECLICK_S` 0;** bounds to nearest
  frame, whole frames, reported ranges are rendered ones (EDL floored to ms).
- **`decode_pcm_mono` pads a late sound for every caller;** `sync.py` writes and
  `multicam.py` audio place sound on its own file's clock before delaying it.
- **`freeze.py`/`speedramp.py` cut on frame times, both streams together;** sound before
  the first frame drops. (Before: +279/-100 ms; speedramp +570 ms at 0.5×.)
- **`join.py` and `broll.py --audio b|mix` shift sound by the picture's start;**
  `av_clip_length` counts sound end from the first frame, so late sound past the picture
  is not cut.
- **`reverse.py` reverses both about one frame-time end,** last frame held, sound padded
  and retimed by samples; a copy whose stated length runs past its last frame gains a
  held frame.
- **`loop.py` repeats via concat demuxer, not `-stream_loop`** (which dropped the last
  frame per repeat). `concat_first_frame` measured (AAC priming -21 ms), both streams
  shift by it; `min_hard_comp=0.001` fills a late sound's gap each repeat.

## Detail Files

Full entries, verbatim. Open one with `muse.read` when a report touches its entries, or
grep across all of them.

- [design-decisions.detail-04a-2-11-nothing-silently-refusals-lock.md](design-decisions.detail-04a-2-11-nothing-silently-refusals-lock.md) — refuse/diagnostics/audit/lock — open for a refusal, bucket, audit file or takeover.
- [design-decisions.detail-04b-2-11-degraded-results.md](design-decisions.detail-04b-2-11-degraded-results.md) — degraded results, cache, batch/watch, verify — open when a result overclaims.
- [design-decisions.detail-04c-2-12-fallbacks-skips-records.md](design-decisions.detail-04c-2-12-fallbacks-skips-records.md) — fallbacks/skips, encoder lists, fonts, MCP — open for a classification or font record.
- [design-decisions.detail-04d-2-14-to-2-17-deprecation-intermediates-checks.md](design-decisions.detail-04d-2-14-to-2-17-deprecation-intermediates-checks.md) — deprecation, intermediates, dropouts, declick, Windows fonts — open for preset/click/font load.
- [design-decisions.detail-04e-2-18-to-2-20-vdc-filler-yardsticks.md](design-decisions.detail-04e-2-18-to-2-20-vdc-filler-yardsticks.md) — VDC items, filler, yardsticks — open for missing-stream, filler or length verdict.
- [design-decisions.detail-04f-2-21-to-2-23-streams-silence-flashes.md](design-decisions.detail-04f-2-21-to-2-23-streams-silence-flashes.md) — stream ends, silence reporting, flashes — open for stream-length, cut warning or flash row.
- [design-decisions.detail-04g-2-24-join-copy-compare-max-mb.md](design-decisions.detail-04g-2-24-join-copy-compare-max-mb.md) — join --copy, identity, compare, --max-mb — open for copy refusal, identity FAIL or size limit.
- [design-decisions.detail-04h-470-repair-one-clock.md](design-decisions.detail-04h-470-repair-one-clock.md) — #470, --repair, one clock — open for input_incomplete, repair verdict or A/V offset.
