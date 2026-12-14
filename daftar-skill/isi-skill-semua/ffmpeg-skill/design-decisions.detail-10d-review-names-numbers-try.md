# Design decisions detail — Review page, option names, numeric ranges, one file per -o, try: (4.0.0–after 4.2.2)

Full text of the sections below, from `design-decisions.detail-10-3-10-to-4-5.md`, which summarises them so it stays readable in one pass. Each entry gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. When a decision changes, edit it here, in the file that holds it.

## 4.0.0 — a review page for standalone use (#633)


- **It is not one of the tools.** `scripts/_review.py` and `npx ffmpeg-skill review` are the only
  ways in; `contract --json` does not list it and the MCP server does not expose it. A caller that
  owns the review (Velisa) reaches the skill through the contract or the MCP server, so it never
  sees the page and needs no switch to turn it off. Nothing on the machine is searched for
  Velisa: a check for another product's files would break when that product moves them.
- **The page runs nothing.** Re-editing means editing the render project: the page saves the
  edited JSON and shows the `render.py` command and a sentence to give the agent. A page that ran
  ffmpeg would need a local server, and the run would bypass the agent that reports the result.
- **It is one screen built from one document.** `_review.py` measures (ffprobe per source, three
  stills per clip, six stills and a waveform of the output, the dry run's stages) and embeds one
  JSON document with the project, the run's result as given, and each tool's flags from
  `_contract.py --json --static`; `scripts/_review.html` holds the markup, styles and script and
  derives everything it shows from that document. The page measures nothing and recomputes
  nothing: a row is green only where the run's own `ok` is true or `check.py` said PASS.
- **An instruction, not an edit.** Only a clip's in, out and speed change the saved project. A
  tool flag, a caption's text, a marker or a range becomes a line of the instruction with the
  element's number: the agent that runs the tools is the one that knows how a flag maps onto the
  project, and it reports the result.
- **The caption shown after a caption setting is changed is labelled a likeness** and is drawn
  under the picture, not over it: the picture already carries the burned captions of the last run.
- **A file the browser cannot play falls back to the six stills**, and the page says so. No proxy
  is encoded: that would be a second render nobody asked for.
- **A still that ffmpeg could not write says "no still"**, and a measurement the run did not make
  says "not measured": the page shows what was measured, never a placeholder that looks like data.
- **The plan's dry run passes `--overwrite`**: it writes nothing, and without the flag an output
  left by the run being reviewed refused it, so the page said the plan had no stages.
- Code: `scripts/_review.py`, `scripts/_review.html`, `bin/install.js` (`review`). Test:
  `test_the_review_page_shows_the_plan_and_the_result_and_saves_an_edited_project`
  (tests/test_orchestration.py) checks the embedded document and every write guard. The page's own
  script (selection, the instruction, clip edits, playback, the four languages) was checked in
  Chromium at 1440x900 and 1920x1080 with `.claude/skills/review-page-ui/SKILL.md`; CI has no
  browser, so a change to `_review.html` is checked that way before it is pushed.

## After 4.1.0 — one name per meaning, and a guessed name is answered


Decided on 2026-11-20 after an agent building the showcase got about a dozen calls wrong on the
first try. A survey of the 372 tool-specific options showed why: the same thing has several names
(an angle is `--angle`, `--rotate` and `--degrees`), and one name means several things (`--scale`
is pixels on `overlay.py` and a factor on `proxy.py`).

- **The decided names.** An angle is `--angle`. A strength is `--strength`. A text size is
  `--font-size`. A language is `--lang`. A length of time is `--duration`. The shortest pause is
  `--min-silence`. A colour is `--color`, or `--WHAT-color` when a tool has several (`--pad-color`
  for what fills a frame). A size in pixels is `--width`/`--height`; `--scale` is a factor. The
  stream of one input is `--audio-stream`; which input's sound is `--audio`. `--position` takes the
  nine names of `overlay.py` or `X,Y` on every tool.
- **A name two tools share has one type and one list of choices.** A shorter list on one tool is a
  defect to remove, not a variant.
- **Nothing is renamed; the decided name is added.** The tools that hold an older name keep it
  (`OLDER_NAMES`), and the names that already mean two things are listed (`SAME_NAME_TWO_MEANINGS`).
  Both lists may only shrink: a new option that takes an older name, or a shared name that splits,
  fails `test_option_names_do_not_grow_apart`. A tool takes the decided name as a second spelling
  of the option it has and keeps the older one; a stable tool never loses a name. The owner
  allowed this during the freeze on 2026-11-20 (`feature_freeze_spellings` in
  `.github/code-budget.json`): a spelling adds no code and no behaviour, and a guess that runs
  beats a guess that is corrected. The first ten: `straighten --angle` and `--pad-color`,
  `freeze --duration`, `cropdetect --duration`, `verify --duration`, `caption --font-size`,
  `metadata --min-silence`, `stabilize --strength`, `grid --audio` and `--pad-color`. The MCP
  argument names do not change (a caller there reads the schema and does not guess). A stumble
  whose guess became a spelling is marked `named` in `docs/stumbles.jsonl` and replayed: the
  tool must not call it unknown again.
- **A word most models reach for is a spelling too.** The same 126 blind tasks were given to nine
  models, from an 8B open model to the strongest; their calls used 300 distinct option names the
  tools do not have. Where most of them used the same word for an option that exists and means
  exactly that, the word is a second spelling: `silence --padding` (`--margin`) and
  `--min-duration` (`--min-silence`), `loudness --target` (`--lufs`) and `--true-peak` (`--tp`),
  `loop --count` (`--times`), `sphere --fov` (`--h-fov`), `broll --broll` (`--insert`) and
  `--start` (`--at`). Here the tool's own name stays first. A word that would need a new value
  shape (`redact --rect x:y:w:h`; added after 4.2.2 below), a new behaviour (`proxy --height`,
  likewise added after 4.2.2; `reverse --start`) or that
  means something else on the tool (`cropdetect --threshold`) is not added: that is a feature, and
  the freeze holds for it. Calls that ran on the first try, before and after the eighteen
  spellings: 33 to 39 of 126 for the strongest model, 22 to 29 for a 26B model, 2 to 6 for an 8B.
- **The answer teaches.** A usage error names, for each `--flag` the tool lacks, the
  options that share a word with it or are a near spelling, the options whose help uses the word,
  and the tools that take a flag of that name (`runner._teach`). A help-text match is reported as
  "mentions", never as "did you mean": a loose match that suggested `--duration` for `--ratio` was
  removed for that reason. Where the meant option's help did not use the other tools' word, the help
  now does (`fit.py --rotate`, `cropdetect.py --seconds`, `grid.py --background`,
  `stabilize.py --shakiness`).
- **A stumble is one line.** `docs/stumbles.jsonl` holds each first-try mistake. A `taught` line is
  replayed by `StumbleLedgerTests`, which reads only what follows `error:` (the usage block lists
  every option, so a name found there teaches nothing). An `open` line is a result that is wrong and
  says nothing; answering it adds a warning to the result, which waits for the freeze.
- **A shortened name of a shared option is refused; a tool's own is kept.** argparse takes any
  unambiguous start of an option name. `freeze.py --time 3` ran as `--timeout 3`. The options every
  tool shares (`runner.SHARED`) are spelled in full, because a guess that lands on one of them
  changes how the run behaves and not what it makes. A tool's own options keep the shortening:
  callers use it (`caption.py --lang`), and removing it everywhere is a break for a major.
- **The ledger is fed by blind guesses.** An agent shown only each tool's name and one line about
  it writes the calls it would try; they are run, and the ones answered with the right option
  become taught lines. The first round was 126 calls: 27 ran.
- Code: `scripts/_common/runner.py` (`_teach`, `add_common`, `apply_common`). Tests: `StumbleLedgerTests`
  (tests/test_contract.py).

## After 4.1.2 — a number outside what its option takes is refused in one place (#645)


- **The help is the range.** A numeric option whose help states `a..b` takes that range and nothing
  else; `apply_common` reads it from the help, so the text an agent reads and the check cannot
  disagree. A help that mentions two numbers some other way writes them as "-40 to -45".
- **A negative needs a help that names one.** `-N`, dB, degrees or stops in the help means a
  negative is a real setting (`audio --gain -3`, `cut --tolerance -1`, `straighten --degrees -2`).
  Elsewhere a negative length, size or count is refused. This looks strict for an option nobody
  thought about; that is the point: say what the negative means in the help and it is taken.
- **Nothing is past a million**, except `audio --length-samples` (an hour at 48 kHz is 172,800,000).
  A million seconds is eleven days and no frame is a million pixels wide. An option that needs a
  tighter ceiling states its range.
- **A value equal to the default is not checked**, so a default outside its own stated range would
  hide; the test reads every stated range against its default instead.
- **Zero is decided by the help too (#749).** On most options 0 is a real setting and is taken. An
  option where it is not states `> 0` (`export --duration`, `--pad-blur`, `--emoji-scale`), read as
  above 0 and at most a million, or a range from 1 (`caption --font-size 1..2000`). fit.py's own
  `--pad-blur` check went with it, so one option is not refused in one tool and read as another
  value in the next.
- Code: `scripts/_common/runner.py` (`apply_common`). Tests:
  `test_a_number_outside_what_its_option_takes_is_refused_on_every_tool` and
  `test_a_zero_an_option_cannot_take_is_refused_before_a_dry_run_749` (tests/test_contract.py);
  the class guard `NumericGuard` (tests/test_guards.py) gives every stated range's edges to every tool.

## After 4.2.1 — one file per `-o` (#562)


- **A name ffmpeg would expand is refused, not guarded.** `.m3u8`, `.m3u` and `.mpd` make the HLS
  and DASH muxers write segments beside the playlist, and a `%03d` in an image name makes image2
  write one file per frame. The output guards see the one path the caller named, so the derived
  files were never checked and `-y` replaced the ones that existed. Enumerating and guarding every
  derived file (the approach of #568) is correct and costs about 120 lines in the runner; no tool
  here is meant to write a playlist or a frame sequence, so the name is refused in
  `_check_output_path` in four. `sequence.py` reads a pattern; nothing writes one.
- **The existing reason is used.** `output_extension_unsupported` already means "this skill writes
  no such file". A reason of its own would be a contract addition, and the freeze holds.
- **What is not refused.** `-update` in the command (`look.py`, `scenes.py`: one image, written as
  named, pattern or not), and a percent in a name whose extension is not an image (`100%.mp4`):
  only image2 expands a pattern.
- **Not covered:** `-f segment`, `-f tee` and `-strftime`. No tool passes them, and a caller cannot
  add raw ffmpeg options.
- Code: `scripts/_common/runner.py` (`_check_output_path`). Test:
  `test_an_output_ffmpeg_would_split_into_files_it_names_is_refused` (tests/test_contract.py).

## After 4.2.2 — the answer is a command, and three options by request


- **`try:` is printed only when it is known.** A usage error ends with the corrected command when
  every mistake on the line has exactly one answer: one option spelt like the flag, one choice near
  the word given (or a common other word for it when that word is a choice: strong is high, light is
  low), a number written with its unit (`-30dB`, `0.8s`, `1080px`). If any mistake has two
  candidates or none, no command is printed: a caller that copies would run a guess as if it were
  the answer. A flag another tool takes, and an option that only shares a word with the flag or
  whose help mentions it, are named in the hint and are not an answer: they mean something else
  and take another value (`speedramp.py --ramp 3:6:0.5` is not `--segment 3:6:0.5`, which
  speedramp refuses). The command corrects the mistakes it names and nothing else, so a value the
  right option refuses is refused under its right name too; the test runs every rule on every tool
  of `tests/sweep.py`'s table with a value the option takes, and each command it prints.
- **A number after an option is joined with `=`.** argparse reads `--threshold -30dB` as two
  options. The corrected form is `--threshold=-30`.
- **Three options were added during the freeze, by name.** `proxy --height`, `redact --rect` and
  `metadata --chapter` are listed in `.github/code-budget.json` (`feature_freeze_named`), and the
  freeze guard lets exactly those through. They are the shapes most of nine models wrote for a
  task the tool already did another way. `redact --x --y --width --height` are no longer required
  one by one, since `--rect` gives all four.
- **Not added:** a range on `reverse.py`. Reversing holds picture and sound to one end; a range
  would be a second code path through that. `cut.py` then `reverse.py` does it, and the usage
  error names `cut.py`.
- Code: `scripts/_common/runner.py` (`_teach`), `scripts/proxy.py`, `scripts/redact.py`,
  `scripts/metadata.py`. Tests: `StumbleLedgerTests` (tests/test_contract.py),
  `test_a_try_line_is_a_command_the_tool_accepts` among them.
