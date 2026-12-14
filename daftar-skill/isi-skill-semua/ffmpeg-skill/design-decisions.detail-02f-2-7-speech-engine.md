# Design decisions detail — 2.7 second speech engine: Parakeet routing, engine failures, downloads, whisper.cpp -mc 0, model variable

Full entries for the decisions summarised in `design-decisions.detail-02-1-16-to-2-7.md`. Each entry gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. When a decision changes, edit it here and update the summary line in `design-decisions.detail-02-1-16-to-2-7.md`.

## 2.7.0 — a second speech engine

- **`auto` picks Parakeet only for English.** The default Parakeet model (tdt-0.6b-v2) is
  English-only and transcribes other speech as English-shaped nonsense. A named `--language`
  decides; without one whisper.cpp's detector (the smallest multilingual ggml model, a second
  or less) decides. When neither can name the language, a Whisper engine that can run goes first
  (Parakeet only if every Whisper engine fails): a fast English transcript is not worth a
  confidently wrong one. When no Whisper engine is installed, or every one failed, the
  English-only model is not run at all (4.0.0): the call is refused before anything is transcribed
  or written (`reason: english_only`, or `engine_failed` when a Whisper engine ran and failed), and
  the refusal names the flag that names the language. Until 3.x it ran on English assumed and a
  top-level `notes` line said so; a note is read after Japanese has been burned in as English
  words, and a caller that reads `verified` never read it. The price: English speech on a machine
  with only Parakeet needs `--language en`. "Goes first" means a Whisper engine that detects the language: whisper.cpp
  is passed `-l auto` when nothing named the language (its own default is `-l en`, which decoded
  every unnamed language as English, in 2.5.1 too), else the named or detected one, and an
  English-only Whisper model (`base.en`, `ggml-*.en.bin`, quantised too: `ggml-base.en-q5_1.bin`) does
  not count as one for routing. Known gap: with whisper.cpp as the only engine and such a model, undetected
  speech is decoded as English.
  A named `--engine parakeet-*` runs as asked: naming the engine is naming what it does. A
  multilingual (v3) Parakeet model named with `--model` or `PARAKEET_MODEL` assumes nothing and
  runs under `auto`; an English-only one named with `--model` is not run on speech nobody named.
  Tests: `test_no_language_and_only_an_english_only_parakeet_is_refused_before_it_runs`,
  `test_an_english_only_parakeet_is_not_the_last_resort_when_every_whisper_engine_fails`. Measured on 8 min of LibriSpeech
  (contributor's figures, Apple Silicon): parakeet-mlx v2 2.8% WER at ~120× real time, whisper
  large-v3-turbo 2.4% at ~39×. Tests: `ParakeetRoutingTests`, `ParakeetEngineTests`,
  `UndetectedLanguageTests`, `WhisperLanguageTests`, `AutoRoutingFallbackTests`.
- **A Whisper engine that failed is a failure, not silence.** Undetected speech goes to Whisper
  first, so a Whisper failure has to read as one for Parakeet to be tried after it. A
  faster-whisper whose model would not load (an offline first run) raised inside its worker
  thread, the exception was swallowed and the run was refused as "found no speech"; it now logs
  "found but failed" and the next engine is tried, as a failed whisper.cpp always was. An engine
  that ran and returned no segment is still `no_speech` (`AsrNoSpeechTests`). For word timings,
  undetected speech gives every Whisper engine its turn before Parakeet, as captions do; with no
  Parakeet waiting, the first Whisper engine that ran and failed is still the one silence.py's
  "no word-level timings" refusal names, as in 2.5.1. Tests: `WhisperFailureTests`,
  `AutoRoutingFallbackTests`.
- **"No engine found" means none was found.** Its install lines are for a machine with no engine;
  2.5.1 also gave it when an installed whisper.cpp failed, and auto would have given it after
  passing over an installed Parakeet engine for French. When engines were found and none
  transcribed, the refusal names each and why (`kind: input`, `reason` `engine_failed` or
  `english_only`, `engines[].detail` with the engine's own error line). A named `--engine` is `kind: missing_tool`
  only when it is not installed; an installed one that failed is `kind: input`, `engine_failed`.
  The line comes from stderr, or for parakeet-mlx from its stdout, where it prints its errors.
  Test: `EngineRefusalTests`.
- **The transcribe call returns what it used; nothing is left in module state.**
  `transcribe_result()` / `transcribe_words_result()` return a `Transcription` (cues, words,
  engine, the `transcription` facts, notes), so two transcriptions in one process never read each
  other's engine or words. `transcribe()` and `transcribe_words()` keep their old return shapes
  for existing callers. Test: `TranscriptionStateTests`.
- **The skill's code downloads nothing; an engine may fetch its model once.** parakeet-mlx's
  default `mlx-community/parakeet-tdt-0.6b-v2` comes from Hugging Face on first use, as
  faster-whisper's does, and openai-whisper's from OpenAI. The audio never leaves the machine and
  inference is local, so "no cloud" stays true. `execution.network: false` is about the skill's
  own code: parakeet-mlx and openai-whisper fetch in their own child processes, but faster-whisper
  is a library the skill runs in its own process, so its first-run fetch is made from that process
  (`HF_HUB_OFFLINE=1` keeps it on the cached copy afterwards). Loading it with `local_files_only`
  by default would break the first run 2.5.1 users rely on. The install hint, docs/contract.md and
  references/scripts.md say so, and the contract's `execution.model_downloads` names
  each engine's source and process, so `network: false` cannot be read as "a first
  `--transcribe` is network-free". Tests: `InstallHintTests`,
  `test_the_network_claim_matches_where_each_engine_runs`.
- **whisper.cpp transcribes with `-mc 0`, by default.** Whisper conditions each window on the text
  before it, and once a hallucinated line is in that context it can repeat it for the rest of the
  file: in the contributor's benchmark (#318, six English sets of ~10 min, whisper.cpp 1.9.5)
  large-v3-turbo repeated one sentence ~300 times on two sets, and on common_voice lost about the
  last 7 minutes of speech. `-mc 0` (`--max-context 0`, previous-text tokens kept: none) removed both
  loops and lowered every model's word-weighted WER: base 19.87 -> 18.33, small 17.07 -> 15.42,
  large-v3-turbo 69.12 -> 12.52. It is a decoding change, not a free one: gigaspeech is worse for all
  three models (13.16 -> 14.11 for large-v3-turbo) and some single cells are (small on
  common_voice 16.44 -> 19.28, large-v3-turbo on ami 25.72 -> 27.55). It is the default rather than
  an opt-in because a loop that silently loses minutes of speech is a defect, which the 2.x promise
  ("behaviour may change to fix a defect, with a CHANGELOG line") allows, and because the net is
  better for every model measured; an opt-in would leave the loss with everyone who does not know to ask.
  It is given to the two whisper.cpp commands that write a transcript (the SRT of `caption.py
  --transcribe` and the `--output-json-full` word timings of `silence.py --filler --transcribe`) and
  not to language detection (`-dl`: it reads the first 30 s and writes no transcript), nor to any other
  engine: faster-whisper, openai-whisper and Parakeet are not whisper.cpp and were not measured. No
  repetition detector was added: the flag removes the cause, a detector would be a second decoder to
  maintain. Every whisper.cpp binary name the skill runs (`whisper-cli`, `whisper-cpp`, `main`) is
  documented to take `-mc` (the flag is years old); a build that rejected it would write no file, so
  the run reads as "whisper.cpp found but failed" with the build's last output line and the next
  engine is tried (`engine_failed` when whisper.cpp was named). Reverse this if a measurement on other material shows `-mc 0` costing more than the
  loops it prevents. Test: `WhisperContextTests`.
- **`FFMPEG_SKILL_ASR_MODEL` names a model for the engine that can load it; `--model` goes where it
  is told.** The variable is this machine's default `--model` for `caption.py --transcribe` and
  `silence.py --filler --transcribe` (#328). An explicit `--model` is one call's choice and goes to
  whichever engine runs, as it did in 2.8.6. The variable applies to every call, including the
  ones auto sends to Whisper for another language, so a Parakeet model there (an
  `mlx-community/parakeet-*` repo or a `.gguf`) is offered to the Parakeet engines only and the
  Whisper engines keep `base`; passed through as `--model` is, it would make every non-English
  transcription on that machine fail on a model no Whisper engine loads. A Whisper name reaches the
  Parakeet engines too, which pass over it for their own model, so it changes neither routing nor
  Parakeet's model. The variable is not refused for a Parakeet name (`PARAKEET_MODEL` /
  `PARAKEET_CPP_MODEL` remain the Parakeet engines' own setting, and `--model` beats them, so the
  variable does too). `doctor` reports it no more than `FFMPEG_SKILL_ASR_ENGINE`: it prints no
  environment values, and the result's `transcription.model` names the model that ran. Tests:
  `ModelDefaultTests`, `test_the_machine_model_reaches_caption_and_silence`.
