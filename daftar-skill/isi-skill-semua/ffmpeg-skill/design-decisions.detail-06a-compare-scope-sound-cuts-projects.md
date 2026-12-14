# Design decisions detail — Change scope for sound, cuts and projects (#442 phases 2-4)

Full entries; `design-decisions.detail-06-compare-and-3-3-to-3-8-7.md` holds the short current form. Each entry gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. When a decision changes, edit it here, in the file that holds it.

## After 4.8.3 — a declared change scope for sound: `--expect-audio-changed` (#442 phase 2)

- **The same contract as `--expect-changed`, for sound.** The caller declares where the sound may
  differ (`SPAN|none`, the span spelled as phase 1's, no rectangle), the tool only measures, "not
  compared" is FAIL (another length, a missing track, a failed pass), a declared span that did not
  change is WARN, and files that are not encoded alike (codec, sample rate, channels) are a WARN
  and a note on an otherwise passing row. Spans are closed at both ends and placed on whole
  windows (`times[n] <= end and times[n+1] > start`), as for frames. Same length only: a removed
  span (phase 3) is a declaration, never detection. Code: `check.audio_change_row()`,
  `_common.probe.audio_change_windows()`. Test:
  `test_check_expect_audio_changed_finds_the_edited_windows_and_not_a_re_encode`.
- **Windows of 0.1 s, the last partial one not compared.** The edits this is for are a word (a few
  tenths of a second) or a level change over seconds; 0.1 s places both to a tenth. The stretch
  under one window at the end is dropped: with it, a window of a few samples that a codec's
  padding had made differ between two copies of the same sound read as a change (found in the
  first test).
- **Not a waveform floor alone.** AAC keeps little of a noise's waveform: re-encoded pink noise
  differs from its source by -7.6 dB against the signal at 128 kbps (-5.1 at 64 kbps, -4.4 at 32),
  while real recordings sit at -18 to -23 dB (128 kbps). A floor above -5 dB on the waveform would
  also pass every gain change under 6 dB (a +3 dB change is -10.7 dB; a +6 dB one -6.0 dB). So a
  window changed when either test says so, both in dB against the louder file's own level in that
  window and per channel (stereo; mono is duplicated, 5.1 downmixed):
  1. the difference's RMS is above **-3 dB** of the signal (and above -70 dBFS: a difference under
     that is 16-bit noise, not an edit). Replaced, inserted or muted sound is 0 dB or above because
     the level is the louder file's; a codec's error is a fraction of the signal.
  2. the two levels are more than **2.5 dB** apart (both above -60 dBFS). This is the test for
     a gain change: the level moves by what the gain was, a codec leaves it within 1.5 dB.
- **The floors are from 78 re-encodes, not guessed.** Ten 8 s sources at 48 kHz stereo: a tone,
  pink noise, speech-like noise (two levels, the quieter at -54 dBFS mean), a decaying chord and
  five LibreOffice gallery sound effects (11 or 22 kHz mono, looped to 8 s: applause, drama, a
  storm, a nature recording, a spoken clip), each through AAC at 32, 64, 96, 128 and 256 kbps, AAC
  at 44.1 kHz, MP3 128 kbps and Opus 64 kbps, FFmpeg 6.1.1. Worst unchanged window, test 1 / test 2
  (dB):

  | encode | test 1 (floor -3) | test 2 (floor 2.5) |
  |---|---|---|
  | AAC 256 / 128 kbps, MP3 128, AAC 44.1 kHz | -13.1 / -7.6 (pink noise) | 0.7 |
  | AAC 64 kbps | -5.1 (pink noise) | 1.5 |
  | AAC 32 kbps | -1.1 (storm) | 3.2 (storm) |
  | Opus 64 kbps | -2.8 (pink noise) | 2.8 (pink noise) |

  At 64 kbps and above on every source and for the MP3, nothing is flagged; the margin to test 1
  is 2.1 dB at its narrowest (64 kbps AAC on pink noise, the hardest source) and to test 2 is 1.0.
  The two rates under that, and Opus on noise, are flagged: the file is then not the same sound
  to the ear either, and the row prints the floor and the largest unchanged window (`quiet_peak`),
  as phase 1's does. Edits through AAC 128 kbps on the same sources: a +6 dB or -3 dB gain over
  2-3 s flagged windows 20-29 (2.0-3.0 s) on every source with sound in them (the speech-like ones
  skip their own silent dips: a gain on silence is no change); +2 dB was found in one to three windows on four sources
  and in none on the rest (under the floor by design); a word replaced by other sound and one muted were
  found at their own windows on all of them.
- **Sound that starts later is placed on the container's clock.** A window's time is its index
  times 0.1 s plus the audio stream's lead over the container start, so a span means the same
  second as for `--expect-changed`.
- **No `--audio-change-floor`.** Phase 1 has `--change-floor` for footage the measurements did not
  cover; this phase adds no option under the feature freeze (the owner's decision of 2026-11-26
  covers `--expect-audio-changed` and its result fields, not a second flag). The constants are
  `probe.AUDIO_REL_DB` and `probe.AUDIO_LEVEL_DB`; a source that needs another floor is a reason to
  add the flag, with its measurements.

## After 4.12.0 — a cut checked against the reference with its spans taken out: `--expect-removed` (#442 phase 3)

- **Declared, never detected.** `--expect-removed START-END` names a span of the reference's time
  that the edit cut out; the tool takes it out of the reference and pairs what is left as phases 1
  and 2 do. It does not look for where the two files line up: an alignment search would find a
  pairing for a wrong cut too, and the row exists to say the edit did what was asked. Code:
  `check.change_scope_row()`, `check.audio_change_row()`, the `removed` argument of
  `_common.probe.change_tiles()` and `audio_change_windows()`. Test:
  `test_check_expect_removed_pairs_a_cut_with_the_reference_minus_its_spans`.
- **The reference's time for what was removed, this file's time for what changed.** A removed span
  is what the edit instruction said ("cut 30-35 of the original"); a changed span is where a caller
  looks in the result. Converting either would make the caller do the arithmetic the flag saves.
- **A frame is removed when its own time is in the span, start included, end not.** `cut.py
  --remove 1-2` at 25 fps drops frames 25-49 and keeps frame 50 (2.00 s), so the same span
  spelled the same way takes out the same frames. The sound is cut at the same instants after
  resampling to 48 kHz and the parts are joined before the subtraction.
- **A mismatch is a FAIL, of one of two kinds.** When the frame counts (or lengths, beyond one
  0.1 s window) still disagree, the row is "not compared" and says how many frames or seconds were
  left, so a caller sees which span is off. When they agree but a different part was cut, the
  frames after the first join differ from the reference, and that is an undeclared change at its
  own time.
- **Not for stream-copy cuts of AAC sound.** A copy cut lands on packets: in the measurement
  (`cut.py --remove 3-5` on 10 s of 25 fps H.264 and pink noise in AAC, FFmpeg 6.1.1) the picture
  matched, but the sound came out one packet (21 ms) late, and on noise-like sound every window
  then reads as changed. That is a true difference of the file, so it is reported, and the
  reference says to check the sound of a `cut.py --accurate` cut.
- **No new option beyond the flag** (the feature freeze; the owner approved #442 as an exception on
  2026-11-26): no tolerance for a join, and the floors are phases 1 and 2's.

## After 4.16.0 — the change scope read from two render.py projects: `--compare-project` (#442 phase 4)

- **The declaration comes from the edit, and the check is check.py's.** `render.py NEW.json
  --compare-project OLD.json` maps each key in which the two projects differ to
  `--expect-changed`, `--expect-audio-changed` and `--expect-removed` values and runs `check.py
  --compare` against OLD's own output after the last stage. Phases 1 to 3 measure; this phase only
  decides what the caller would otherwise have typed, from the project rather than from the
  agent's account of what it did. Nothing new is measured, so the floors, the tile grid and the
  "not compared is FAIL" rule are phase 1's to 3's. Code: `render.derive_scope()`,
  `render.compare_plan()`. Tests:
  `test_the_declaration_comes_from_the_project_diff_and_is_checked`,
  `test_whole_file_settings_and_layers_on_their_own_clock_are_declared_whole`,
  `test_what_no_span_states_is_refused_before_the_first_stage`.
- **What no span states is refused, before the first stage.** A clip added, removed or re-timed
  other than a later `in` on the first clip or an earlier `out` on the last, and any change to
  `transition`, `silence`, `fit`, `frame`, `audiogram` or `snap`, moves frames by an amount only
  the render knows (a crossfade's offset, a silence cut's measurement, a beat). Declaring a guess
  would pass or fail on the guess. So the run is refused (`project_diff_not_derivable`, one reason
  per difference), under `--dry-run` too, and the caller renders without the flag. A refusal costs
  no encode, and "not compared" was already a FAIL in check.py.
- **A whole-file setting is the whole stream, not "not derivable".** `audio` and `loudness` change
  every sample a level is applied to, `brand` and `template` every frame a style reaches, `export`
  both: the span is the whole file (`0` to the previous render's length), which is true and still
  holds the other stream to "unchanged". The same for the sound under a trim when an `audio`
  block, a `loudness` stage or a normalising export is present: a bed starts at the new start and
  a measured level is measured over a different file.
- **A layer or cue is its own window, old and new.** An overlay or graphic entry (by index) whose
  keys other than `start`/`end` differ, or whose window differs, declares both windows; a cue
  (start, end, text) in one file and not the other declares itself. Caption times are read as
  caption.py reads them (auto-timed lines 3 s apart, `offset`, at most `min_duration`); an ASS file
  or inline text cannot be timed without the stage, so it is the whole picture. Files are compared
  by `batch.file_key()` (a file replaced under its name is a difference).
- **Under a trim, a layer that moved with the head is unchanged only when it has no clock of its
  own.** After a head trim of D seconds an entry at `start - D` with the same keys is the same
  picture over the same frames, unless it is a video layer (its frames run from its start), a
  graphic with no end (a progress bar fills to the clip's end), a fading whole-clip overlay, or it
  started before the cut (its animation is part way through). Those are declared.
- **Windows are closed at both ends, as the stages draw them.** `"end": 2` draws on the frame at
  2.000 s, and `--expect-removed 0-2` keeps that frame, so a 2 s head trim under an overlay at 1-2 s
  declares `0.000-0.000`: the new first frame had the overlay and has it no longer. Found by the
  first test, which FAILed that frame before the end was kept.
- **Only the two scope rows decide.** check.py is run without a platform, so its format and
  judgement rows describe the file against youtube's spec; they are kept in `compare_project.check`
  but `ok` is the `change_scope` and `audio_change_scope` rows. `ok: false` fails the render
  (`kind: verification`, the file kept), as a failed `"check"` stage does.
- **No new option beyond the flag** (the freeze; the owner's decision of 2026-11-27 makes #442's
  phases freeze exceptions): `--compare-project` and the `compare_project` result field. A whole
  clip removed from a cut list, the floor survey and `--change-grid` remain open in #442.
