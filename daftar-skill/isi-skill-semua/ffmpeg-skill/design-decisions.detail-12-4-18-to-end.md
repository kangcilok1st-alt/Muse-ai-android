# Design decisions detail — FLV/lengths from packets, items of #696, scenes.py --find

Full text of the sections below, moved verbatim from `docs/design-decisions.md` so that file stays readable in one pass. Each entry gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. When a decision changes, edit it here, in the file that holds it.

Sections in this file:

- After 4.18.0 — FLV is refused for B-frame video, and NUT, FLV and MPEG-TS lengths are read from packets (#762)
- After 4.19.0 — the items of #696 closed here
- After 4.17.0 — when a word is said: scenes.py --find (#692)

---

## After 4.18.0 — FLV is refused for B-frame video, and NUT, FLV and MPEG-TS lengths are read from packets (#762)


Found by #754's sweep (tests/sweep.py with every `.mp4` output swapped per extension, every file read
back), on FFmpeg 6.1.1 with a 3 s 320x240 30 fps libx264/AAC source.

- **An `.flv` output of the H.264/HEVC encoders is refused before ffmpeg runs, as `.avi` is.** FLV
  keeps each packet's pts, but with the tools' B-frame line `ffmpeg -ss 0` of the file says "could
  not seek to position 0.046" and reads on from where probing left it, past the clip's only
  keyframe: 0 of 90 pictures decode (49 of 90 for libx265, which FFmpeg 6.1 also writes to FLV).
  25 of the sweep's 26 tools wrote such a file; 23 said `verified: true`, because no check of
  theirs seeks (`loop` and `loudness` said false for the length below). `-flvflags
  add_keyframe_index` changes nothing (0 of 90); `-bf 0`, or `-preset ultrafast`, which has no
  B-frames, gives 90 of 90. The encoder line is still not switched by the output's name (#754, above),
  so the refusal is by encoder name and also refuses an ultrafast line that would have been right;
  `-bf 0` for an FLV name is the way to write FLV from a re-encode if that is wanted, with a test that
  counts the frames after `-ss 0`. A stream copy of B-frame video from another container is refused by
  `_copies_reordered_video()` (an MP4's copy decodes 0 of 90 after `-ss 0`; one without B-frames 90),
  and a copy of an FLV into FLV keeps what it had. The hint names `.mp4`, `.mov` and `.mkv`.
- **A NUT, FLV or MPEG-TS stream's length is where its last packet ends.** NUT and FLV state no
  stream duration, so `loudness.py` said "the output reports no duration" for a NUT whose read-back
  was clean, and NUT's container duration is its last packet's pts, not a length (`loop.py` read
  6.061 s for 6.0). MPEG-TS states one, estimated from the last PES timestamp, and a PES of sound
  holds several AAC frames: a stream copy cut into `.ts`, `.m2ts` or `.mts` read its sound as
  1.259 s for the 1.536 s its packets hold, and `stream_lengths` failed it (0.363 s short against
  0.25). `probe()` now reads the packets of those three containers' last 10 s (ffprobe
  `-read_intervals`, no decode) and gives each stream its last packet's pts plus duration less its
  start; for NUT and FLV, whose streams state nothing, the container's length is the latest end
  less the file's start. A stream with no packet in that window keeps what ffprobe said, so a NUT
  sound that stops more than 10 s before the picture is still `not_measured`, never guessed. The
  length of a NUT, FLV or MPEG-TS sound counts its first AAC frame, which those containers do not
  mark as priming, as Matroska's DURATION tag does (3.029 s for 3.0 s of sound; an MP4's edit list
  hides it).
- Code: `_common.runner._CONTAINER_ENCODERS` (`.flv`), `_common.probe._packet_ends()` and its use in
  `probe()`. Tests: `test_an_flv_output_of_b_frame_video_is_refused_before_ffmpeg_runs`,
  `test_nut_flv_and_mpegts_stream_lengths_are_read_from_their_packets`, and the capability guard
  `test_guards.CapabilityGuard.test_every_output_container_is_refused_or_reads_back_after_a_seek`.
## After 4.19.0 — the items of #696 closed here


- **`audio.py --tempo` ends on FFmpeg 8.0.1.** The chain that never ended there was fit.py's
  `-af` form (above, "the millisecond in fit.py"). `audio.py` runs `atempo` and then
  `conform_to_length()` (`aformat,apad=whole_len=N,atrim=end_sample=N,atrim=end=T`) inside
  `-filter_complex`, after `amix` when there is a music bed, and with `-shortest`. An outside
  contributor ran it on 8.0.1 (Linux arm64, 2026-11-22): `--tempo 1.25 --music` returned in 1.25 s
  with 115,200 samples, 0.5x and 2x with 288,000 and 72,000. CI's `ubuntu-latest` job is Ubuntu
  26.04's FFmpeg 8.0.1 (`.github/workflows/ci.yml`), and it runs
  `test_audio_tempo_under_a_music_bed_ends_on_the_sample`, the same three runs with those counts,
  and `test_audio_tempo_keeps_the_pitch_and_length_samples_is_exact` (atempo then
  `conform_filter`). fit.py's retimed track stays at atempo's length, as decided there.
- **A test fixture draws from no unseeded random source.** `anoisesrc`, `life`, `cellauto`,
  `sierpinski` and `gradients` pick a new seed each run unless given `seed=` (two `anoisesrc` runs
  measured different on 6.1.1). Every one in `tests/` and `demos/` has a seed now. `noise` (a fixed
  default seed) and the expression `random(1)` in the variable-frame-rate fixture are not chance:
  `random()` is a linear congruential generator whose state starts at 0, and two runs of the VFR
  fixture's `select` kept the same frames. `os.urandom` in a batch-key test became fixed bytes.
  Test: `test_no_fixture_draws_from_an_unseeded_random_source_696`, which reads every file under
  `tests/` and `demos/`.
- **`color.py --retag`'s `dropped_non_av_streams` speaks for subtitle and data streams only**
  (#539, re-checked on 4.19). The fallback re-encode writes one audio track, as every tool does; the
  second one it leaves out is the `audio_tracks_dropped` warning and its notes line, which the
  result writer adds for every tool. The field says only whether a subtitle or data stream was
  left out, as its contract entry says, so a subtitle that survives the re-encode is not reported
  as dropped. Still not changed: the re-encode's last rung drops subtitles and data together.
  Test: `test_color_retag_fallback_keeps_extra_audio_and_subtitles_when_it_can`, which now
  checks the field against the subtitles alone and the warning against the audio tracks.
- **An RGB layer on the ProRes line is made YUV in the main picture's matrix** (#470). On
  `--codec prores` `rgb_chain_to_bt709()` returned nothing, so `overlay --image`'s RGBA still met
  an 8-bit main in overlay's `format=auto`, which composited the whole picture in RGB: C03028
  tagged BT.709 came out of the ProRes as Y/Cb/Cr 356/413/771 (10-bit) for 320/440/768 away from
  the logo, and an untagged one as 316/440/769. The layer is converted with the main's own matrix
  (an untagged one read as BT.709, as every encoder line here reads it) and range, so the main is
  only widened to 10 bits. A 10-bit main was already composited at 10 bits (`overlay_format`); its
  still now gets the same matrix instead of swscale's BT.601. The same helper converts the emoji
  PNGs of `caption.py` and `graphics.py` on that line (not measured here: no emoji assets on this
  machine). Not changed: an alpha line, an HDR line, an RGB main. Code:
  `decision.rgb_chain_to_bt709()`. Test: `test_an_rgba_still_on_the_prores_line_leaves_an_8_bit_main_alone`.
- **A seek into MPEG-TS or MPEG-PS starts `seek_margin()` early** (#696). Those demuxers seek by
  timestamp onto whatever packet is there; they do not go back to a keyframe. So an input `-ss`
  lands inside a GOP, and nothing decodes before the next keyframe. On a `.ts`, `.m2ts`, `.mts` or
  `.mpg` with one keyframe, `look.py --at`, `--compare` and the contact sheet wrote nothing
  (`kind: output`), and `cut.py --accurate` wrote a file with no picture (`verified: false`). With
  a keyframe every 2 s, `look.py --at 3` showed the frame at 4 s, and `cut.py --accurate --start
  3.2` started on another frame with `verified: true` (18 dB against the frame asked for). The
  review page's stills were missing, and `cropdetect.py --motion-centre` measured 3 of 15 windows,
  saying nothing. `decision.seek_margin(meta, t)` is the one place that knows this: 10 s
  (`TIMESTAMP_SEEK_MARGIN`) on those demuxers, else `SEEK_MARGIN` (1 s) where cut, sync and fit
  already used it. The decode drops the margin: an output `-ss`, a `trim` (look), or a `select` on
  the file's own clock (the contact sheet). `look.py --at` and `--compare` take at least the 1 s margin
  on every container (10 s on MPEG-TS and MPEG-PS), which also covers an MP4 seek that lands on a keyframe after its time. The contact
  sheet, the review page's stills and the analysis decodes (`probe.seek_args`: cropdetect's
  windows, its motion centre, fit's crop check, `scenes.py --shots`) take the 10 s margin on
  those demuxers only, so their MP4 commands are
  unchanged. A GOP longer than 10 s still decodes nothing before its next keyframe. Where the
  decode of the picture alone counts from (the file's start, as a cut does) is #766, below.
  Tests: `TimestampSeekTests` (`.ts`, `.m2ts`, `.mts`,
  `.mpg` and an MP4 control, one keyframe: look's frame against the decoded one, compare, sheet,
  the cut's first frame).
## After 4.17.0 — when a word is said: scenes.py --find (#692)


- **`scenes.py --find TEXT --words FILE` reads the words file `cut.py --words` reads, with the same
  reader** (`_common/words.py` `read_word_list`), so a word without a timing refuses the file
  (`kind: input`) for the reason #449 gave: the indices count every word, and a dropped word would shift
  them. Each match carries `words: [first, last]`, and `cut.py --words FILE --word-segments FIRST-LAST`
  cuts exactly the span `--find` returned (`transcript` equals `[start, end]`).
- **No `--transcribe` here.** The indices only mean something against a file the caller keeps and gives
  to `cut.py`; a transcription made inside this run and not kept could be searched but not cut by index,
  and a second transcription for the cut may split the words differently. The caller makes the words
  file once and passes it to both.
- **Matching is on the words, normalised, never inside one.** NFKC (full and half width), then
  `normalise_filler_token` (case-folded, punctuation removed except an apostrophe or hyphen inside a
  word). A phrase matches consecutive words whose letters, joined, are its letters; a match starts and
  ends on a word, so `sale` is not found in `sales`. Joining without spaces is what finds a phrase in a
  script without spaces, where the engine splits a word into tokens; there, a token that begins a longer
  word is found too, because nothing in the file marks where the word ends. Matches do not overlap.
- **Not said is an answer**: `status: completed`, `matches: []`, a `notes` line. `--nth N` past the
  count is the same answer, with `count` saying how many there were.
- **The times are the words' own.** No margin, onset or frame grid is applied: "right after X" is the
  match's `end`, and a margin or a measured onset is `cut.py`'s (`--margin-*`, `--onset-search`).
  `confidence` is the lowest `probability` of the matched words, and `null` when any of them has none
  (whisper.cpp's full JSON is read for words but its token scores are not); never a guessed number.
- **`--find` runs nothing else.** It is a question about the transcript, so no scene detection runs and
  the flags that shape or write the scene measurement (`--highlights`, `--edl`, `--target`, `--sheet`,
  `--beats`, `--shots`, `--audio-peaks`, `--speech`) are refused alongside it rather than ignored. The input
  is still probed, so an unusable input is refused as in every other `scenes.py` run.
- **"When X appears" has no search** and gets none: the agent looks with `look.py --tiles` (SKILL.md's row).
- Code: `_common/words.py` (`find_said`, `_said`; `_words_from_transcript` keeps a word's `probability`
  as `confidence`), `scenes.py` (`find_run`). Tests: `SceneFindTests` (tests/test_editing.py):
  `test_a_word_said_twice_a_phrase_once_and_the_words_own_times`,
  `test_not_said_is_an_answer_and_no_timings_is_refused`, `test_the_indices_cut_the_span_it_found`.
