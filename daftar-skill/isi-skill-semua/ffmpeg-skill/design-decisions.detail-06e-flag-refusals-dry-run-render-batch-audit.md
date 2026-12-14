# Design decisions detail — Flag refusals, dry-run contract, render/batch/sequence audit (3.8.5-3.8.7)

Full entries; `design-decisions.detail-06-compare-and-3-3-to-3-8-7.md` holds the short current form. Each entry gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. When a decision changes, edit it here, in the file that holds it.

## After 3.8.5 — a flag value the tool cannot honour is refused (audit group: out of range, contradictory, ignored)

- **`--timeout` is 0 (no limit) or a number of seconds a run can wait for; anything else is
  refused.** A negative `--timeout` used to be read as 0, which silently removed the limit, and a
  value whose wait did not fit `poll()`'s C int of milliseconds (2147483 s; `1e8` and `1e300`
  both did not) raised OverflowError once the child was running. The flag is a request, so it is
  refused (`kind: input`); `FFMPEG_SKILL_TIMEOUT` is ambient, so a negative or too-long value
  there keeps being read as 0 with the `timeout_env_invalid` warning. The bound is `MAX_TIMEOUT`,
  500000 s (about 5.8 days), so that the outer ceiling of 4x plus 60 s a sibling run or an MCP
  dispatch gets stays inside that wait; a job longer than that passes 0. Measured on Linux with
  Python 3.11 only. `child_limit()` gives no ceiling for a
  per-call value outside it (the MCP `timeout` key): the child refuses that `--timeout` itself.
  Code: `_common.runner.MAX_TIMEOUT`, `apply_common()`, `_read_env_timeout()`, `child_limit()`.
  Test: `test_a_timeout_no_run_can_wait_for_is_never_an_overflow`.
- **A numeric flag's range is checked in the tool that owns the flag, with `die()` in prose.**
  There is no shared range table: the bound is the filter's or the layout's, and the message
  names it (`-I/--lufs must be -70..-5 LUFS (loudnorm's range), got 5`). Values that still mean
  something are kept: `fit.py --aspect 0:9` is "no aspect" (decided under 2.1.0),
  `graphics.py --from 0` counts down from 0, `silence.py --min-silence 0` and `caption.py --gap 0`
  run. Not range-checked here, and left as found: `silence.py --threshold` and `scenes.py
  --threshold/--ratio/--min-scene` with any sign, `overlay.py --margin` below 0, `sync.py
  --step-ms/--fine-ms` of 0 or less, `metadata.py --scene-threshold` outside 0..100.
  Test: `test_a_number_outside_its_range_is_refused_before_ffmpeg_runs`.
- **A parameter of a switch that is off is refused by comparing it with its default.** This is
  the rule `audio.py --duck-*` already had, extended to `--music-*`, `--effects-volume`,
  `--denoise-strength`, `scenes.py --max-scene` and `waveform.py --color/--waveform-mode`. A
  caller who passes the default value explicitly is not refused; argparse cannot tell the two
  apart without a sentinel default, and the value asked for is then the value used.
- **`audio.py --voice` and `--denoise` combine.** The synopsis listed them as alternatives and
  the code let `--voice` win. `light` gets the denoise after its highpass; `medium` and `strong`
  run their own stage at `--denoise-strength`. `--voice medium --denoise` at the default strength
  writes the chain `--voice medium` writes. Code: `audio.voice_chain()`. Test:
  `test_voice_with_denoise_denoises_at_the_strength_asked`.
- **`overlay.py --video --fade` is refused, not implemented.** The image layer's fade is
  `fade=alpha=1` on an RGBA still; the video layer is composited in YUV with its own conversion
  rules (#333, #496), and a fade there is a feature with its own colour tests, not a fix. The same
  holds for a `render.py` overlay entry with `video` and `fade`.
- **A template pack refuses the flags of one render and forwards `--audit-log`.** `--stop-after`,
  `--cache`, `--from`, `--work`, `--keep` and `--export-timeline` name one render's stages, work
  folder or timeline; a pack is several full renders, and sharing them was never built.
- **In a multi-track `--mode mux`, `--offset` is every track's and `--min-duration` is the first
  track's.** An offset corrects the sync of the file, so it shifts each added `--srt`;
  `--min-duration` lengthens the first track's cues only, so the others keep their own lengths and
  the result says so in a note. No muxed track is wrapped or split (after 3.8.7; wrapping and
  `--max-lines` were once computed for the first track at the burn-in size). Test: `test_offset_shifts_every_track_of_a_multi_track_mux`.
- **`cropdetect.py --limit 1` is written as the top pixel code of the source's bit depth**, since
  FFmpeg reads a limit of 1 or more as a code. Test: `test_cropdetect_limit_1_is_the_top_of_its_range`.
- **A `batch.py` recipe's unknown key is refused**, as `render.py` refuses a project's
  (`check_keys()`): a recipe has no comment key. Test:
  `test_a_project_or_recipe_value_no_stage_reads_as_written_is_refused`.

## After 3.8.6 — the contract says what a dry run decodes, and a pending input has no length (#466)

- **`probe` is `analysis_only` under `--dry-run`.** It was `none`, with the note that ffprobe
  still runs, because it writes nothing either way; but `none` is the promise that no ffmpeg runs,
  and `--analyze` decodes the first 20 s of each video input with ffmpeg to sample picture levels,
  under `--dry-run` too (audit A193). The levels are measured, not skipped: a dry run of a
  read-only tool that measures is the measurement, as for `check`. Without `--analyze` only
  ffprobe runs, and the fake-ffmpeg test still checks that. Code: `_contract.DRY_RUN_ANALYSIS`.
  Tests: `test_every_tool_that_decodes_under_dry_run_is_in_dry_run_analysis` (a `probe
  --analyze` case, and no exemption for `probe`), `test_dry_run_never_runs_ffmpeg_and_writes_nothing`.
- **`graphics.py --dry-run` on an input an earlier step writes plans to a stated placeholder
  end.** With no `--end`, a graphic ends at the clip's end, and a pending input's probe stub says
  0 s, so the plan refused "--end must be after --start" where `overlay.py` (whose default end is
  open, `gte(t,start)`) plans the same input (audit A202). Its templates animate towards the end
  (fades, the lower third's slide-out, the progress bar, the countdown's steps), so the plan needs
  a number: `--start` plus `PENDING_PLACEHOLDER_SECONDS` (10 s), with a `notes` line saying the
  length is unknown and a real run ends the graphic at the clip's end. An `--end` the caller gives
  is used as given. Not changed here: the same 0 s stub still makes `silence`, `crop`, `freeze`,
  `loop`, `redact`, `speedramp` and `multicam` refuse a dry run on a pending input (swept on
  FFmpeg 6.1.1 and left for a fix of their own). Code: `graphics.main()`. Test:
  `test_graphics_dry_run_plans_on_an_input_an_earlier_step_writes`.

## After 3.8.7 — render.py, batch.py and sequence.py, the audit's remaining findings (#458)

- **A cache key reads a file's modification time in nanoseconds, not its every byte.**
  `batch.file_key()` (render.py's `--cache` uses it too) is the name, size, mtime and first and
  last MiB. The mtime was whole seconds, so a same-size rewrite of the middle within one second
  kept the key and the old output was served as cached (A277). It is `st_mtime_ns` now, the
  identity "An output is identified by size and modification time" already settled on (2.24).
  Still not seen: a rewrite whose mtime is set back (`touch -r`, a copy that keeps it) and a
  filesystem that stores whole seconds (FAT two). A full hash would read every source on every run
  and `--watch` pass; `--force` is the answer for those. Every key written before changes once, so
  the first run after the change runs every item and stage again. A project recipe's key also
  covers every file the project names (render.py's `project_input_files()`, the clip each item
  replaces left out: A80), read on every pass of `--watch` (A81). The chapters file an inline
  chapters list writes is keyed by its content (`render.CONTENT_KEYED`), since a new run writes it
  anew (A100); the chapters stage then hits when the delivery under it came from the cache (a
  hardlink keeps the artifact's mtime) and misses when it was copied without an export stage.
  Code: `batch.file_key()`, `recipe_key()`, `project_files_key()`, `render._content_hash()`.
  Test: `Issue458Tests.test_a_cache_key_changes_with_every_file_the_output_depends_on`.
- **render.py's work directory belongs to one run; an explicit `--work` replaces only render's own
  unchanged stage files.** The default directory is `mkdtemp()` beside the output
  (`<output>_work_<pid>_<random>`): named by the PID alone and reused with `exist_ok`, a later run
  that drew the same PID adopted and then deleted an earlier run's kept preview (A77). With
  `--work DIR`, the stage files a render wrote are recorded with their identity (size, mtime_ns,
  inode, device) in `DIR/.ffskill-render-stages.json`; a later render with the same `--work`
  passes `--overwrite` to the stage whose output is one of them and still that file, so a re-run
  is not refused on its own intermediates (A98). That is the overwrite rule's "a path this same
  run wrote" extended to an earlier render of the same directory; a file edited, replaced or not
  written by render there is refused as before, and nothing in `DIR` is ever deleted. A stage's
  sidecar (caption.py's `.ass`) is replaced with it under that `--overwrite`. A `--dry-run` writes
  its chapters list to a temporary directory and removes a `--work` it had to create, `--keep` or
  not (A99). Code: `render.own_stage_files()`, `_earlier_own_stage_file()`. Test:
  `Issue458Tests.test_the_work_directory_belongs_to_one_run`.
- **An output is named for the container that is written into it.** batch.py names a `.webm`
  source's output `.mp4` unless the recipe sets `ext`, the #415 `default_output()` rule: every WebM
  item of a re-encoding recipe was refused `output_container_codecs` (A83). A recipe whose last
  step keeps WebM (a stream copy, `export.py --preset vp9-alpha`) sets `"ext": "webm"`. render.py
  without an export stage copies the last stage's file, so an output named for another container
  than that file's (`.webm`, `.mkv` for an MP4 intermediate) is refused, `kind: input`: before the
  first stage when the last file is certainly an intermediate, at the copy when it may be the
  source itself (one uncut clip); the MP4 family (`.mp4`, `.mov`, `.m4v`, `.m4a`, `.3gp`) counts as
  one container (A84). It is not converted: an export stage is the conversion. `sequence.py --dir .`
  (or `..`) names its default output after the folder's resolved name, beside it (A108).
  Code: `batch.final_path()`, `render.refuse_copied_container()`. Test:
  `Issue458Tests.test_an_output_is_named_for_the_container_it_holds`.
- **Caller text is made to fit the file it is written into, or refused where the change would be
  silent.** A chapter title in an inline `chapters` list that holds a line feed, carriage return or
  NUL is refused (`kind: input`): metadata.py's chapters file is one `TIME TITLE` per line, read as
  text (a CR ends a line), and FFmpeg ends a title at NUL, so `"Intro\n0:01 Evil"` was two
  chapters, verified (A260); metadata.py refuses a NUL in a `--chapters` file too. Other control
  characters and U+2028 reach the chapter as they are, as metadata.py keeps them. In an EDL, every
  name (the title, clip names, SOURCE FILE, LOC titles) has each line break and control character
  replaced by a space, since CMX 3600 has no escape (A261); FCPXML replaces the characters XML 1.0
  cannot hold. In the pack table a file name is one line with `|` escaped as `\|` (GFM), which
  `report.py --pack` reads back (A263). A JSON file with a lone UTF-16 surrogate escape is refused
  where it is read (`parse_json()`: every project, recipe, brand, plan and transcript), since no
  file, argument or stdout can encode it (A264). Code: `render.validate_project()`,
  `timeline._edl_text()`, `timeline._xml_text()`, `render.md_cell()`, `report.md_cells()`,
  `runner.parse_json()`. Test: `Issue458Tests.test_caller_text_cannot_add_lines_to_a_file_render_writes`.
- **An EDL refuses what CMX 3600 cannot number, and its source timecode wraps at 24 h.** More than
  999 events (the three-digit field: A265), or a record that would run past 24:00:00:00 from its
  01:00:00:00 start, is a `kind: input` refusal naming `.fcpxml`/`.otio`. A source timecode wraps
  at midnight as the media's own does (`_tc_label()`, the day `output_timecode_args()` counts):
  23:59:59:00 plus 2 s is 00:00:01:00, not 24:00:01:00 (A266). Code: `timeline.to_edl()`. Test:
  `Issue458Tests.test_an_edl_refuses_what_cmx_3600_cannot_number`.
- **`batch.py`'s glob matches without regard to case, on every platform.** `"*.mp4"` found
  `GOPR0001.MP4` on macOS and Windows and nothing on Linux, where the batch completed with
  `total: 0` and no note (A82). Each letter outside a `[...]` class is matched in either case
  (`caseless_glob()`; `pathlib`'s `case_sensitive=` needs 3.12); a class keeps its letters, and
  two sources that then reach one output name are refused by the case-folded collision check that
  already existed. A glob that matches nothing is a note. Test:
  `Issue458Tests.test_render_and_batch_do_what_their_flags_say`.
- **The rest, in the same test.** `--stop-after export` stops after the delivery (the chapters and
  check stages do not run, and a `check` it never reads is not read: A87). An executed plan reports
  its output as an absolute path (A96). `--export-timeline` probes each file once (A267).
  `--list-templates` and `--init` print a JSON document under `--json` (A102). The audiogram
  template takes `$BRAND` and draws `$TITLE` as the youtube template does, a lower third from 1 s
  to 6 s; `$TITLE` is not put inside the audiogram block, since a block whose placeholder has no
  value is dropped whole (A90). A pack writes into the directory of `-o`, which the reference now
  says (A86), and the reference lists the ten presets that turn `normalize` on and no `--codec`
  (A103); `examples/brand.json` lost a `loudness` block no tool reads (A107).
