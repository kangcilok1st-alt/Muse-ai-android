# Design decisions detail — Font substitution, wrote line, class guards, J/L cuts (after 4.4.1–4.5.2)

Full text of the sections below, from `design-decisions.detail-10-3-10-to-4-5.md`, which summarises them so it stays readable in one pass. Each entry gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. When a decision changes, edit it here, in the file that holds it.

## After 4.4.1 — an unmeasured substitution is null (#663)


- **`font_used.substituted` is `null` wherever `file` is `null`.** The field was documented as a
  boolean, and the decision is that `false` beside an unknown file was a defect from the start (a
  failed measurement reported as a measured "no"), not a shape to deprecate: a reader that keys on
  the field was told the asked font was drawn when nothing had established that. `true` and
  `false` keep their meaning for an established file. Pinned by the `--fonts-dir` tests in
  tests/test_picture.py.

## After 4.4.1 — the first line of a result is for a reader


- **`wrote` restates measured fields in one sentence, first in the document.** The document was
  written for a program: the length is in `probe.duration`, what was asked in `expected_duration`,
  the difference in `duration_error_ms`, and `verified` says the file is sound, not that it is the
  length asked. A model reads the first lines and reports from them. `wrote` adds no measurement
  and changes no other field; the miss is shown above 40 ms (more than one frame at 25 fps) and
  written in capitals because that is the part a reader skims past. `verified` is unchanged: a
  stream copy that ends on a packet is a valid file (#620, which asked whether a miss should
  fail a delivery, is decided in "After 4.8.0 — a copy is verified against what its keyframes allow"
  in `design-decisions.detail-11-4-6-to-4-17.md`). Pinned by
  `test_the_first_line_of_a_result_says_what_was_written_and_where_it_misses`.

## After 4.5.1 — a class that keeps coming back gets a guard


- **Three fixes of one class make a guard due.** The ledger recorded seven `time` defects, each
  fixed in the tool it was reported in, and the next tool had the same defect (#470, #653, #696).
  `docs/defect-guards.json` lists every class with three or more entries and the test in
  `tests/test_guards.py` that runs every tool for it; `revert_proof.py` refuses a fix of a due
  class whose guard is pending. All five classes due on 2026-11-22 have one (#698).
- **A guard that skips what failed guards nothing.** The first claim guard passed with broll
  folding 5.1 to stereo: its fixture was cut short by its subtitle track, broll refused, and the
  refusal was skipped. Each guard now also fails when a tool it runs did not complete, and each
  was checked by putting the old defect back (broll's stereo mix, audio.py's stream order, the
  bars and crop warnings, font_used.substituted) and seeing it fail.
- **The time guard detects, the tool declares.** `emit.source_carry` cannot know a tool's time
  map, so it does not judge the chapters; it says `chapters_not_retimed` when the length changed
  and the tool declared nothing. A tool maps them (`with_mapped_chapters`) or declares why
  FFmpeg's own handling is right (`declare_time_map("input seek" | "clipped")`). A warning, not a
  failure: the file is not damaged, and the guard test is what makes a missing declaration fail.
  The threshold of 0.1 s keeps encoder padding (a few tens of milliseconds) out of it.

## After 4.5.2 — J-cut and L-cut in join.py


- **`join.py --audio-lead S` / `--audio-lag S` keep sync and shorten the join; they do not slide
  one stream against the other.** An editor's J-cut and L-cut cost the material the sound borrows:
  with lead the next clip's picture starts S into the clip and the previous sound loses its last S,
  with lag the previous picture loses its last S and the next sound starts S into the clip. Output
  length is the sum of the clips less S per boundary, at every boundary (a per-boundary list is out
  of scope), and `expected_duration` is that length. The alternative, a longer file with the
  picture of one clip over the sound of the other and nothing cut, is what one model built by hand
  in the benchmark behind #675; it changes where every later clip lands against its own sound.
- **Only `--transition none`, never `--copy`, never both flags, never S as long as a clip.** A
  transition already overlaps the two pictures, so a second overlap has no meaning; a stream copy
  cuts both streams at the same packet; the two flags are two different cuts; and S that is not
  shorter than the clip it takes from would leave that clip nothing. Each is a refusal with its own
  `error.reason` (`audio_cut_transition`, `audio_cut_copy`, `audio_cut_both_flags`,
  `audio_cut_too_long`), also under `--dry-run`. S under one frame is refused as `audio_cut_too_long`
  rather than rounded to a cut of nothing.
- **S is whole frames of the output rate, and the sound is cut at the same frame time.** The
  picture is trimmed at frame `round(S * fps)` and the sound at the sample that frame is
  (`at(frames)`, as every other boundary in the join), so `audio_lead_seconds` is the frames over the
  rate, not the number typed. The picture and the sound are concatenated by two concat filters
  (one `v=1:a=0`, one `v=0:a=1`): one filter for both would start the next clip after the longer of
  its two streams, which here differ by S. `inputs_duration` / `transition_shortening` are not
  reported, since the cut and not a transition took the time. Code: `join.main()`. Test:
  `test_join_j_cut_starts_the_next_sound_before_its_picture`,
  `test_join_l_cut_keeps_the_last_sound_past_the_picture`,
  `test_join_j_cut_and_l_cut_refusals` (tests/test_editing.py).
