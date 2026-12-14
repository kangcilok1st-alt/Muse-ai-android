# Design decisions detail 07a — grouped issues, captions and text (after 3.8.8–3.8.9)

Full rationale, code locations, measured examples and pinning tests for the decisions summarised in `design-decisions.detail-07-3-8-8-to-3-8-13.md`. Report a decision only if its rationale no longer holds, and say which sentence is wrong. When a decision changes, edit it here, in the file that holds it.

## After 3.8.8 — four old grouped issues, item by item (#402, #403, #404, #429)


- **A command that names an encoder or a filter the build lacks is refused in `run()`, not tool
  by tool.** #402 listed some twenty tools; the cause they share is that nothing looked at the
  command before ffmpeg did, so the dry run completed. `_check_build_components()` reads each
  ffmpeg command `run()` is given, as built: `-c:v`/`-c:a`/`-c:s` values after the last `-i` (one
  before an input picks a decoder), each only for a stream kind the output keeps (ffmpeg opens an
  encoder per output stream, after selection: `-an`/`-vn`/`-sn` drops the kind, and `_an_input_has()`
  finds an input file without it, so `cut.py --accurate`'s `-c:a aac` on a video-only source needs
  no AAC; a `-filter_complex` graph, a lavfi or unreadable input counts as carrying it, and explicit `-map`s
  are not read), and the filter names of `-vf`, `-af`, `-filter:v`, `-filter:a`,
  `-filter_complex` and `-lavfi` (`graph_filter_names()`: split at `,` and `;` outside quotes and
  escapes, labels dropped). It is `kind: ffmpeg` with `reason: encoder_missing` /
  `filter_missing` and `details: {name}`, what the failed run already carried, so a caller keyed
  on those sees the same refusal earlier; `--codec av1`/`prores` keep their own `missing_tool`
  refusal, which is decided before a command exists. Left out on purpose: a `*_videotoolbox`
  or `*_nvenc` encoder (`--hw` has its own platform check and CPU retry), `copy`, a lavfi input and a
  `-filter_complex_script`, every `run_analysis()` measurement (`loudness.measure()`'s loudnorm
  pass among them, which still fails in ffmpeg on a build without the filter; several callers take a failed
  reading as "no reading": cropdetect's windows, `probe.py --analyze`; the others now carry the
  cause through `ffmpeg_failure_extra()`), and any list that could not be read (an empty list
  proves nothing; the read for this check is quiet and records no `ffmpeg_list_unreadable`).
  `stabilize.py` asks for its two filters with `require_filter()` because its first pass is a
  measurement. Not done: `render.py` still finds a missing drawtext at the stage that needs it,
  after the earlier stages ran (its `--dry-run` finds it); `look.py` has no fallback for an HDR
  source without zscale, so `report.py` has no HDR sheet there; `caption.py --mode mux` is still
  listed as needing the subtitles filter and libx264, because `required` describes the default
  mode and moving them would make doctor call a build usable on which the default fails. Tests:
  `BuildComponentPreflightTests`.
- **`audio_tracks_dropped` stays unreported under `--dry-run` outside `cut.py`.** It is the
  comparison of the first input with the written file (the contract's "not compared" dry-run rule);
  `cut.py` reports its own from the plan.
- **Under `--dry-run`, `probe(role="output")` is the stub whether or not a file is at the path.**
  With `--overwrite` and an earlier run's file there, a dry run read that file as its result. `cut.py`'s `output_duration` is `null` in a dry run, as the contract said. Not done:
  `cut.py --dry-run` still plans `mode: copy` for a copy the real run re-encodes when it lands
  past `--tolerance`; where a copy lands is only known by making it. Tests: `DryRunOutputTests`.
- **`cropdetect.py` measures at `round=2` and rounds a detected crop itself** (`round_rect()`,
  the filter's own arithmetic, `--round 1` read as 16 and an odd value doubled as the filter
  reads them), so a picture that reaches every edge is the frame, unrounded.
  Test: `test_cropdetect_reports_a_bar_free_frame_as_the_frame_whatever_round_is`.
- **`probe.py --analyze` makes no Log guess about an HDR stream**: `looks_like_log: null`,
  `reason: not_measured: ...`; the numbers stay. Test:
  `test_probe_analyze_does_not_call_an_hdr_stream_sdr`.
- **A verification step with no expected value carries no `provenance`.** The field says where an
  expected value came from; the `decode` step (does every stream decode) and export's
  `key_fill_pair` (the two written files against each other) have none, and wrote `measurement`
  and `output_measurement`, values the schema's enum does not have. Dropping the field, not adding
  a value, keeps the enum's meaning. Test: `test_every_provenance_a_tool_writes_is_one_the_schema_lists`.
- **`--emoji mono` on a build whose libass draws colour reports `mode: color` on the libass
  route.** `mono` and `color` build the same text, so nothing makes the glyph monochrome there; the
  result says what is drawn and warns (`emoji_mono_drawn_in_colour`). `graphics.py` sends `color`
  through libass as it sent `mono`; with `--text-render drawtext` nothing draws them, so the mode is
  `none`, they are stripped with `emoji_not_drawn`, and no colour warning is given. Tests:
  `EmojiClaimTests`.
- **`caption.py --text` refuses a file that starts as WebVTT, ASS or JSON**, naming `--srt` for
  WebVTT and `--ass` for ASS/SSA. The JSON refused is an object, or a non-empty array whose first
  element is an object or an array; an array of plain values (`["hello"]`) is cue text, as is a
  first line in brackets that is not JSON (`[Music]`). `metadata.py --chapters` drops one
  separator (`-`, a dash, `|`, `:`) followed by a space from the start of a title. `join.py
  --list` refuses concat directives rather than applying them (the argument-free `stream` too; a
  line that names a file that is there is a path): a trim is `cut.py`'s job, and a
  list that trims would otherwise join untrimmed files. `color.py --lut` checks a `.cube` for
  what lut3d needs (`LUT_3D_SIZE`, size^3 rows starting with three numbers) and leaves the other
  LUT formats to ffmpeg. `--image` (overlay, waveform) takes what the image demuxers read; a
  video or a GIF (one frame or many) is refused, as `-loop 1` always refused it, and `waveform.py` reads the plate under `--dry-run` too. `silence.py --words`
  warns about timings past the input rather than refusing: a transcript longer than a trimmed
  input is a caller's choice. Tests: `WrongFormatFileTests`, `WordsFileTests`.
- **Seen, verified and left for their own change.** The first four were fixed in #510:
  `broll.py --insert` with a still showed it for one frame (the input had no `-loop 1`);
  `--font-file` given a file that is not a font drew a fontconfig fallback with
  `font_used.substituted: false` (FFmpeg 6.1.1); unknown keys in a `--brand` file were
  ignored; `report.py --pack` took any Markdown with a table. Still open:
  `independent_measurement` is in the provenance enum and no step writes it; and the four
  items of #429 (a step that writes without `{out}`, caption sidecars in a batch,
  placeholder side inputs in the cache key, Ctrl-C during a render stage), each of which
  changes the contract.

## After 3.8.9 — captions and text drawing (audit #457, #505)


- **A muxed subtitle track is neither wrapped nor split, and `--max-lines`/`--wrap` are refused
  with `--mode mux`** (A55). A soft track is drawn by the player at a size this run does not know;
  wrapping it at the burn-in size (24 of 288 lines) turned one cue on a 360x640 video into three
  consecutive cues of two words each. `--offset` and `--min-duration` still apply. A layout flag is
  recognised by its default (`--max-lines 2` and `--wrap phrase` given explicitly are accepted), as
  the 3.8.5 section's flags are. Code: `caption.main()` (`lay_out`). Test:
  `test_a_soft_subtitle_is_not_wrapped_at_the_burn_in_size`.
- **Word timings move with `--offset`** (#505). `--offset` exists because a transcript runs early or
  late against the sound, and the word timings come from the same transcript, so they are shifted
  by the same amount, for an `--srt` sidecar and for `--transcribe`. Word timings that are absolute
  to the media and must not move are not supported; a caller who has them passes no `--offset`.
  Code: `caption.shift_words()`. Test: `test_caption_karaoke_keeps_source_word_timings_after_srt_layout`.
- **The karaoke highlight waits for the first word** (A59). With real word timings the silence
  between the cue's start and its first word is an empty `\k` syllable (`sweep`) or an event with
  no active word (`word`); the energy and even splits have no lead and share the cue from its
  start, as before. Code: `caption.word_durations_from_timings()`. Test:
  `test_karaoke_waits_for_the_first_word_and_moves_with_offset`.
- **Under `--karaoke-style word`, `--animate` is one envelope spread over the word events** (A57).
  Each event gets the part of the cue's fade that falls inside it, as a `\fade` started at the
  alpha the event before ended on; a pop and a slide are carried on from where they are at the
  event's start (`\fscx` at the interpolated scale, `\move` from the interpolated point, `\pos`
  once the slide is over). A whole-cue event keeps the exact override it had, so `sweep`, a
  one-word cue and a run without karaoke write the ASS they wrote. The issue's simpler proposal
  (`\fad(in,0)` on the first event, `\fad(0,out)` on the last) left a step in the alpha when the
  first word is shorter than the fade-in, which this does not. Code: `caption.animate_fx()`. Test:
  `test_word_karaoke_takes_one_envelope_across_its_word_events`.
- **`--animate slide` ends on the line's own anchor** (A56): `--position`, a cue's `{\anN}` and the
  Style's MarginL/MarginR/MarginV, which is where libass draws the line without the slide; it
  rises 30 script lines into place for every position, as it did at the bottom. The bottom-centre
  slide with symmetric margins writes the `\move` it wrote. Code: `caption.line_anchor()`. Test:
  `test_animate_slide_ends_where_the_line_is_drawn_without_it`.
- **An SRT burn whose cue text holds `{...}` goes through the generated ASS** (A68). ffmpeg's SRT
  reader removes `{\...}` blocks itself and passes `{curly}` on to libass, where it is an override
  block and nothing of it is drawn; the generated-ASS route draws the braces and their text, so
  that route is taken, as an emoji overlay takes it, and a note says so. A cue with only `{\...}`
  blocks or a MicroDVD `{y:i}` code stays on the SRT route (ffmpeg removes those as markup, which
  `text_unchanged` does not count), and on the generated-ASS route a `{\...}` block in the same cue
  is drawn as text, as the 1.15.0 entry decided. Code: `caption.SRT_HIDDEN_BRACES_RE`. Test:
  `test_an_srt_burn_draws_the_text_in_braces`.
- **The kinsoku joins are phrase mode's** (A54). The first fill joins a no-line-start character
  (now including the fullwidth `，；：．`) to the atom before it and a no-line-end one to the atom
  after it, so the greedy fill can no longer open a line with `、` or `，` where no later pass
  reconsidered the break, and the orphan and weak-line passes move such a mark down only with the
  character it closes. A break after `，；：` is preferred as one after `、` is (it also settles the
  case where the other break would open a line with a particle). `--wrap measured` keeps 1.15's
  fill, so an older split still reproduces, and `phrase_breaks` still counts against it. Where no
  allowed break fits, a forbidden one is still taken: a bracketed run wider than the line, a line
  of about 3 em, two such characters in a row (`。ょ`). Measured on random kana and Han strings at
  4 to 12 em, not on a corpus. Code: `_common.wrap._kinsoku_atoms()`. Test:
  `test_no_line_opens_with_punctuation_that_may_not_start_one`.
- **`font_used.file` under `--bold` is the face `fc-match FAMILY:bold` names** (A70): what libass
  asks fontconfig for, the bold face where the family has one and the regular face (emboldened by
  libass) where it does not. Not measured from libass itself, and not on Windows, where nothing is
  resolved for libass. `graphics.py --template meme` draws its lines bold on the ASS route and
  reports the regular face; that is left for its own change. Code: `_common.fonts.font_choice()`.
  Test: `test_font_used_names_the_bold_face_libass_draws`.
- **In a burn, `--language` is a hint and is not checked as a track tag** (A71). It picks the
  script's font and the wrap's rules, both of which read `ja_JP` as `ja` (the wrap split on `-`
  only until now); a value neither knows changes nothing, as an absent one does. Only `--mode mux`
  writes it into the file, so only there is it refused when it is not a language code, under its
  own name, for an `--srt` track and a `--text`/`--transcribe` one alike. Code: `caption.main()`
  (`tagged_by_language`). Test: `test_language_is_a_track_tag_only_where_there_is_a_track`.
- **The emoji placeholder restores what it changed, not the Style** (A69): the four alphas (the box
  colour's at the Style's own value) and a letter spacing of 0. `{\r}` also dropped the pop, a
  per-cue `\fs` and a cue's `<i>`/`<b>`/colour for the text after an emoji. Code:
  `_ass_overlay.emoji_placeholder()`. Test: `test_the_emoji_placeholder_keeps_the_lines_own_animation`.

