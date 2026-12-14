# Design decisions detail — Incomplete indexed input (#470), 2.24 export --repair, 3.1.5 both streams on one clock (#409)

Full entries moved verbatim from `design-decisions.detail-04-2-11-to-3-1-5.md`, which holds the short form. Each entry gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. When a decision changes, edit it here, in the file that holds it.

---

## Incomplete indexed input stops a media write (#470)


- A media command through `runner.run()` fails with `kind: ffmpeg`, reason `input_incomplete`,
  when the demuxer says `File ended prematurely` (including 6.1's positional suffix) or MOV/MP4's
  offset-specific `partial file`, even if the child exits 0. The failure names the command's
  inputs and the matched diagnostic, keeps the raw return code, removes the attempt's output,
  and happens before output promotion or stream fallback. Captured and progress runs share the
  completion step. `TruncatedInputTests` generates indexed MKV and faststart MP4 files, cuts
  their payloads, and checks both paths, an existing output, clean inputs, short trims and VFR.
  Classification uses the matched diagnostic, not the displayed input names; other failures
  redact known input/output names containing error markers in filename contexts before classification, without
  changing the displayed stderr. `TruncatedInputTests` covers a misleading filename on both
  paths, genuine diagnostics equal to a basename, and an explicit request context, which every
  attempt forwards to the failure report.
- This is not a duration comparison or a general corruption refusal. Short/sparse streams,
  stills, VFR and requested trims do not become invalid because of their lengths. A TS prefix
  ending at a clean packet/PES boundary can look exactly like a legitimate shorter recording:
  no diagnostic and no longer advertised duration, so truncation is undetectable without an
  external expectation. Generic decoder corruption stays outside this matcher.
- Explicit copy repair (`-err_detect ignore_err`) keeps its salvage behavior, and
  `run_analysis(check=False)` still measures damage without this refusal. Repair accepts these
  indexed truncated fixtures and writes their available media as an editable copy, but cannot
  restore missing media. The hint offers this salvage path when the recording's index survives.
  A missing `moov` is still unreadable even with repair.

## 2.24 — export.py --repair


- **Repair is a flag on the copy preset, not a tool.** It is a remux with three input flags
  (`-fflags +genpts+discardcorrupt -err_detect ignore_err`) and `-avoid_negative_ts make_zero`:
  the copy preset with different demuxing, so a new tool would add a name without adding a job.
  A re-encoding preset already decodes past damage, so `--repair` with one is refused as
  meaningless. Test: `test_export_repair_counts_damage_before_and_after`.
- **It is measured by what a decoder says, before and after.** One full decode of each file at
  `-v warning`, lines about timestamps counted apart from the rest. The verification step is
  judged on timestamp warnings only, the part a remux rewrites, and fails when the output has more
  than the input. Decode errors are reported before and after but not compared: they are log
  lines, and the same damaged frame logs a different number of them demuxed from TS than from MP4
  (one run of this test logged 51 before and 53 after on a remux that dropped nothing it should
  have kept). Errors that remain are named (`repair_incomplete`) with the way out (a re-encoding
  preset). On a TS file with 40 bytes of video payload overwritten (never a TS header or table, so
  every ffmpeg version still opens it): 99 decode-error lines before, 100 after, no timestamp
  warnings either side. Same test.

## 3.1.5 — both streams on one clock (#409)


ffmpeg shifts every stream of an input by one constant, so a filter graph sees a sound that starts
0.3 s after its picture at 0.3. Every item below had rebased a stream to its own first sample
(`PTS-STARTPTS`), or cut each stream on its own grid, and lost that offset while reporting
`verified: true`. Each now does what `cut.py --segments --accurate` does ("Both streams of a segment
shift by one constant"): both streams cut on the same bounds, shifted by the same constant,
and a late sound padded with silence (`aresample=async=1:first_pts=0`), through the helpers in
`_common/decision.py` (`stream_starts`, `frame_rate`, `grid_at_or_after`, `av_trim`,
`av_clip_length`). Each was measured with a one-frame flash and a 40 ms beep at the same instant.

- **`silence.py` renders through `cut.py`'s re-cut, without its declick fade.** The one-pass
  select/ametadata graph rounded every kept range twice, the picture to whole frames and the sound
  to whole AAC frames, so the errors added up: 150 ms over 21 ranges of a 61 s source, and the
  `--timemap` with them; its `asetpts=N/SR` moved a late sound 280 ms early. `cut.join_from_source`
  is exact on both and handles the late sound, the 32-input limit and the chunking, so the tool
  calls it rather than a second copy. Each kept bound first moves to the nearest frame time (a
  measured bound sits microseconds off a frame, and the re-cut's "first frame at or after" would
  then drop that frame), so a range holds whole frames between its bounds; the old `between()` kept
  both boundary frames, one frame more per range (7.1 s where 7.0 s was kept). The joins sit in the `--margin` the tool keeps, so `DECLICK_S` is 0 for it, as 2.17.2
  decided. `keep`, `kept_duration`, `removed_seconds` and `--edl` report those rendered ranges too,
  an EDL frame time written down to the millisecond so `cut.py --segments` re-cuts the same frame
  (#416 review). Code: `silence.main()`, `silence.rendered_ranges()`. Tests:
  `test_silence_keeps_sync_and_its_time_map_over_many_ranges`,
  `test_silence_keeps_a_late_sound_where_it_was`, `test_silence_reports_and_exports_the_ranges_it_renders`.
- **`decode_pcm_mono` pads a sound that starts late, so its samples are on the file's clock.**
  `sync.py` measured a track 0.3 s late at +2.279 s for +2.000 s, `--replace-audio` placed it 270 ms
  late, and `multicam.py --audio` rebased the chosen camera's sound to its first sample. The decode
  now ends in `aresample=async=1:first_pts=0` for every caller (scenes.py's envelopes and cut.py's
  beat grid included, which were off the same way); `sync.py`'s writes and `multicam.py`'s audio
  chain place the sound on its own file's clock before they delay it. Code:
  `_common/probe.py` `decode_pcm_mono`, `sync.main()`, `multicam.main()`. Test:
  `test_a_late_sound_is_measured_and_placed_on_its_files_clock`.
- **`freeze.py` and `speedramp.py` cut on frame times and shift both streams together.** The head
  starts at the first frame and every boundary is the first frame at or after the asked time; sound
  before the first frame is dropped, as in a join. `freeze` was off by +279 ms (late sound) and
  -100 ms (late picture); `speedramp` by +570 ms at 0.5x, the factor scaling the offset. Code:
  `freeze.main()`, `speedramp.main()`. Tests: `test_freeze_keeps_a_late_sound_and_a_late_picture_in_sync`,
  `test_speedramp_keeps_a_late_sound_in_sync`.
- **`join.py` and `broll.py --audio b|mix` shift the sound by the picture's start.** #338 started
  each clip's picture at 0, and the sound was rebased on its own, so a sound 0.3 s late joined
  279 ms early; `broll` did the same with B's sound. A clip's length (`clip_length`, now
  `av_clip_length`) counts where its sound ends from the first frame, so a late sound that runs past
  the picture is not cut. Code: `join.clip_length()`, `join.main()`, `broll.main()`. Tests:
  `test_join_keeps_a_late_sound_where_it_was`, `test_broll_b_audio_keeps_a_late_sound_in_sync`.
- **`reverse.py` reverses both streams about one end, a frame time.** Each stream was reversed about
  its own end: a sound 0.6 s longer than its picture came out 396 ms off. Both now start at the
  first frame and end at the first frame time at or after the clip's length, the last frame held
  and the sound padded. The end is a frame time because a stream copy's stated video length can
  run past its last frame (7.517 s for frames that end at 7.5), which would leave the picture's end
  a fraction of a frame from the sound's; such a clip gains one held frame. The reversed sound is
  retimed by its samples (`asetpts=N/SR/TB`). Code: `reverse.main()`. Test:
  `test_reverse_turns_both_streams_about_one_end`.
- **`loop.py` repeats through the concat demuxer, not `-stream_loop`.** `-stream_loop` takes a
  repeat's length from its streams' spans, leaving out the last video frame when there is sound, so
  with a late sound each repeat lost a frame and the sound slid (795 of 810 frames, 43-51 ms). A
  concat list naming the file once per repeat places each repeat at the file's duration. The concat
  demuxer counts an MP4's hidden AAC priming into its start (-21 ms) where the MP4 demuxer does not,
  and a frame-rate time base rounded the picture's 21 ms move to 33 ms, so the first frame's place
  on the list's clock is measured (`concat_first_frame`, one ffprobe) and both streams shift by it;
  `min_hard_comp=0.001` fills a late sound's gap at every repeat, however short. Code:
  `loop.main()`. Test: `test_loop_keeps_a_late_sound_in_sync_on_every_repeat`.
