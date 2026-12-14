# Design decisions detail — 2.18–2.20: VDC co-reported items, filler words, yardsticks the tool did not make

Full entries moved verbatim from `design-decisions.detail-04-2-11-to-3-1-5.md`, which holds the short form. Each entry gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. When a decision changes, edit it here, in the file that holds it.

---

## 2.18 — results carry the VDC paper's co-reported items


- **A missing stream is a failed check, not a note.** The paper's seeded-defect run found that
  `cut.py` measured duration and start skew but not the output's stream composition, so an MPEG-TS
  cut that lost its whole video said `verified: true` (#367). The expected composition comes from
  the input's own probe and the tool's arguments (provenance `input_premeasurement`): a stream the
  input had and the operation was not told to drop must be there. `cut.py`, `join.py` and
  `export.py` check it through `emit(expect_streams=...)`. A missing stream fails the step rather
  than adding a warning, because the paper's three escapes all happened under a `verified: true`
  that the consumer believed. Code: `emit.stream_inventory_step()`. Test:
  `test_a_cut_that_loses_its_video_is_not_verified`, which seeds the defect and runs an unseeded
  control.
- **A failed step says its cause is unresolved.** A failed check asserts that one of the
  artifact, the reference, the measuring instrument or the expected value's provenance is wrong.
  No tool knows which yet, so every `ok: false` step carries `attribution: unresolved` unless the
  tool sets one. Re-running on an unresolved failure can destroy the evidence, so a caller should
  not.
- **`unverified` is a fixed list per tool, beside `emit()`.** The properties a tool does not
  measure are a property of the tool, not of the run, so they are a table (`UNVERIFIED`) that
  `emit()` attaches and the contract republishes as `unverified_properties`. A table outside
  `emit()` could drift from what the results say. The list names what a caller might assume was
  checked (caption placement, lip sync, the look of a grade), not everything in the world.
- **One true-peak tolerance, 0.1 dB.** The three tools used 0.1, 0.05 and 0.0 dB, so "verified"
  meant a different scale in each, and export could fail a file check passed. 0.1 dB is
  `loudness.py`'s existing margin: two loudnorm passes on the same encode differ by about that
  much. A tighter rule would fail files on measurement noise and send `loudness.py` round its
  re-encode loop for nothing. Code: `_platforms.TP_TOLERANCE_DB`. Test:
  `test_one_true_peak_tolerance_is_applied_and_reported`.

## 2.19.0 — filler words in Korean, Chinese, Russian, Dutch, Polish and Turkish


- **The new lists hold disfluencies only.** `ko` is 음/어/에/흠 and their doubled forms; `zh` is
  嗯/呃/唔 and their doubled forms; `ru`, `nl`, `pl` and `tr` are the hesitation sounds of each
  language. Words that are fillers as often as they are content stay out of the defaults and are
  named as discourse markers for `--filler-extra`, the same line `like` and `tipo` already sit
  behind: 그/저/뭐/이제 (저 is also "I"), 那个/这个/就是, ну/типа, şey/yani. `额` is a common
  filler spelling in Chinese chat, but it is also an ordinary character (金额, 额外), so it is in
  neither list. The lists are seeds with no measured accuracy, like the 1.17 ones (P2-11). Code:
  `FILLER_WORDS`, `FILLER_DISCOURSE_MARKERS`. Test:
  `test_every_new_language_list_holds_disfluencies_only`.
- **A filler may span several engine tokens, and in an unspaced script it needs a word boundary
  on each side.** Whisper splits Chinese, Japanese and Thai into tokens, not words: its own
  vocabulary turns えーと into えー + と and 金额 into 金 + 额. Before 2.19 only a single token
  could match, so the `ja` list's えーと and えっと never matched and えー was cut with と left
  behind. Now a run of up to `FILLER_MAX_TOKENS` tokens that joins to a listed word is that word,
  and the longest run wins. Matching runs of tokens can also join the middle of a real word
  (あの + 人 is "that person"), so in those scripts a run is cut only when punctuation, a pause of
  `FILLER_BOUNDARY_GAP` (0.1 s), the transcript's edge or a spaced-script word sits on each side.
  A filler spoken straight into the next word with no pause is kept: a missed "um" costs less than
  a cut word. Spaced languages keep the old whole-word rule, and a two-word marker such as
  `you know` now matches too; `--help` offered it, but it could never match one engine word. Code:
  `filler_spans()`, `_unspaced_script()`. Tests:
  `test_a_filler_split_across_whisper_tokens_is_one_word`,
  `test_an_unspaced_filler_needs_a_word_boundary_on_each_side`,
  `test_a_two_word_discourse_marker_added_with_filler_extra_matches`.
- **whisper.cpp tokens in an unspaced script are not glued.** whisper.cpp marks a word start with a
  leading space, so in Japanese or Chinese every token "continued" the one before and a whole
  segment became one word, which no filler could match. Between two whole characters of such a
  script the tokens now stay apart, as openai-whisper and faster-whisper split them. A token that
  is part of a character (U+FFFD) is still glued. Code: `_words_from_whisper_cpp_json()`. Test:
  `test_whisper_cpp_json_becomes_word_timings`.
- **Traditional Chinese is a font choice, not a script.** Simplified and Traditional Chinese share
  most code points but draw some differently, so the characters cannot tell them apart; only the
  caller's `--lang` can. `zh-TW`, `zh-HK`, `zh-MO`, `zh-Hant` and `yue` look the font up under
  `zh-hant` while the script stays `zh`, so line breaking and `doctor`'s `fonts.scripts` are
  unchanged. A machine with no Traditional face draws with the Simplified one and records
  `font_variant_missing` rather than refusing: the characters are there, in the other form, and a
  caption in a slightly different glyph form is a delivery where a refusal is not. Code:
  `fonts.font_key()`, `HANT_TAGS`. Test: `TraditionalChineseFontTests`.

## 2.20 — a length or a silence is checked against a yardstick the tool did not make


- **export.py holds the written length to the preset's maximum, as check.py does.** The paper's
  baseline experiment shipped a 90.10 s Reels file under `verified: true` while `check.py` failed it.
  The step measures the container's duration with no tolerance, because that is the number and the
  rule `check.py` applies. Any other margin would bring back two verdicts on one file. The source of
  the extra 0.1 s, `loudness.py` lengthening the sound, is fixed too, but the step does not depend on
  that fix. Code: `export.py`. Test: `test_export_measures_the_length_its_preset_promises`. Since #485
  `check.py` reports the table's length limit as guidance (WARN), so the two no longer give the same
  severity: the export step verifies the trim `export.py` itself made, with the same number and no
  tolerance, and stays a failing step.
- **loudness.py trims the sound to the input's length.** loudnorm's last block and the AAC encoder
  made the output run 0.015 s long on 6 s and 0.1 s on 90 s. A levels pass should change no timing,
  so `atrim=duration=` keeps the input's audio length, counted from the first sample. `end=` is a
  timestamp, and it cut the tail off sound that starts late. atrim follows loudnorm directly: an
  `aresample` between the two fails channel-layout negotiation on FFmpeg 5.1. A `duration` step
  allows one AAC frame of difference, at least 0.03 s. Test:
  `test_a_levels_pass_keeps_the_input_length_and_says_so`.
- **join.py reports the clips' total beside the joined length, and does not fail on the
  difference.** The expected length comes from the transition the join applied (provenance
  `input_premeasurement`), so on its own it cannot show that a fade took time out of the material:
  15 s of clips played as 14 s. The shortening is what a fade does, so it is not a failure. It is
  reported (`inputs_duration`, `transition_shortening`, a note) so the caller can hold it against
  the user's own expectation. Test: `test_join_reports_the_clips_total_next_to_the_joined_length`.
- **silence.py labels each removed span `digital` or `below_threshold`, and removes both as
  before.** Quiet sound under `--threshold` is what the user asked to remove, so the cut is
  unchanged. Reporting room tone and digital silence as the same "silence" hid that the cut took
  audible material, so each span is labelled. A span is digital when at least 99% of it sits at or
  below -90 dBFS, measured by one more silencedetect pass. That is near the 16-bit dither floor and
  far below any speech. Test: `test_silence_says_which_removed_spans_were_digital_silence`.
