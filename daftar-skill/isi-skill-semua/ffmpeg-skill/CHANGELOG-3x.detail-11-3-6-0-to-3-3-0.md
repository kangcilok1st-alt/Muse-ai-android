# Changelog 3.x detail 11: 3.6.0 to 3.3.0

Full release notes for ffmpeg-skill 3.6.0 to 3.3.0. `CHANGELOG-3x.md` is the index; open this file when you need what a specific release in this range changed, or why. Claims about defaults, tool counts and current behaviour are as of the release that states them; a later release in the index may supersede them.

## 3.6.0

_Automated release: version and notes generated from pull requests merged since 3.5.0._

### Added

- **`silence.py --sentence-min-silence` and `--sentence-margin-tail`.** With word timings
  (`--words` or `--transcribe`), a silence that follows a sentence end gets its own floor and its
  own tail, and every other silence keeps `--min-silence` and `--margin-tail`: pauses inside a
  sentence can be tightened from 0.2 s while a sentence end is cut only from 0.3 s and keeps more
  room. A sentence end is the transcript's own punctuation on the word before the silence, never
  a guess from the sound; the result lists `silence_positions` and `sentence`, and with a
  transcript that has no such punctuation every silence uses `--min-silence` and `--margin-tail`
  and the run warns `sentence_ends_not_found`. With `--filler` the flags turn silence removal on
  as well. Refused with
  `--speech-aware` and without a transcript. Second part of #449.
- feat(silence): --sentence-min-silence and --sentence-margin-tail for the pause after a sentence end (#452)

## 3.5.0

_Automated release: version and notes generated from pull requests merged since 3.4.3._

### Added

- **`silence.py --margin-lead` and `--margin-tail`.** `--margin` kept the same amount of each
  silence on both sides. The two flags name the sides: `--margin-tail` is kept after speech ends,
  `--margin-lead` before it starts again, and each defaults to `--margin`. A last syllable that
  trails off into breath can keep 0.4 s while the next word keeps 0.1 s. The result's `margins`
  gives the two values the run used, and a `render.py` project takes `silence.margin_lead` and
  `silence.margin_tail`. First part of #449.

### Docs

- README: the MCP Registry is in the table of install routes. The entry
  (`io.github.kajisho5/ffmpeg-skill`) went live at 3.4.3, published by the release workflow.

### Changed

- **The release workflow publishes the MCP Registry entry.** `server.json`
  (`io.github.kajisho5/ffmpeg-skill`) was kept on the package version by every release but never
  sent: publishing meant running `mcp-publisher` by hand after a GitHub login. `release.yml` now
  does it after the npm publish, authenticated by GitHub's OIDC token for this repository (no
  stored secret), with `mcp-publisher` pinned to a release and its Sigstore bundle verified
  before it runs. The steps ask npm and the registry first and publish when npm has the version
  and the registry does not, so a re-run finishes a failed publish (for the version on `main` when
  it runs) and the next run can list the current version, released before
  this change, if its checks and the publish succeed. A failure never blocks or undoes a release, and a
  tagged version that npm does not have now turns the job red instead of passing unnoticed.
- feat(silence): --margin-lead and --margin-tail keep different amounts on each side of a silence (#451)
- test: read the icon word list from the publish script and bound the PNG chunk walk (#447)
- docs: the MCP Registry entry is live (#446)
- ci: the release workflow publishes the MCP Registry entry (#445)

## 3.4.3

_Automated release: version and notes generated from pull requests merged since 3.4.2._

### Fixed

- **The plugin's listing has a name, links and a privacy page.** The Claude plugin directory
  showed the plugin as "Ffmpeg Skill" (auto-filled from the name) with four of six links unset.
  `.claude-plugin/plugin.json` now sets `displayName` ("FFmpeg Skill"), `documentationUrl`,
  `supportUrl` and `privacyPolicyUrl`; the last points at a new `PRIVACY.md` that says what the
  tools do with data (nothing is collected or uploaded; transcription engines may download a
  model). No terms-of-service link: the project has none beyond its MIT licence. The plugin
  branch's `package.json` also drops `scripts`.
- fix: plugin listing name, links and a privacy page (#444)

## 3.4.2

_Automated release: version and notes generated from pull requests merged since 3.4.1._

### Fixed

- **The plugin's icon is picture data only.** The Claude plugin directory read the 3.4.1 icon as
  "contains a download-and-run command": `assets/icon.png` carries a 23 KB C2PA provenance chunk
  whose text, beside the compressed pixels, matched the check. The copy on the `plugin` branch now
  keeps only the PNG's picture chunks (the file in `assets/` is unchanged), and the branch's
  `package.json` drops `mcpName`, a field the directory lists as outside its allowed set.
- fix: the plugin's icon is picture data only (#443)

## 3.4.1

_Automated release: version and notes generated from pull requests merged since 3.4.0._

### Fixed

- **The plugin tree carries its listing icon and no longer carries the `npx` installer.** The
  Claude plugin directory's validation of the 3.4.0 `plugin` branch reported no icon (it reads
  `.claude-plugin/icon.png`, once, at the first submission) and flagged `bin/install.js` three
  times: a download-and-run pattern, a `bin/` folder, and a file type outside the allowed set.
  The installer is what `npx ffmpeg-skill` runs; a plugin host does the installing and nothing in
  the skill calls it. The branch now ships `assets/icon.png` as `.claude-plugin/icon.png`, leaves
  `bin/` out, and its `package.json` no longer names a `bin`. The npm package is unchanged.
  The same validation held six findings as "uses a credential from the user's machine". None
  reads a credential: each is a file that names a URL and also holds a word the check reads as a
  credential source (`pass --overwrite`, a `$FFMPEG_SKILL_HW` reference, an environment lookup).
  Two came from the repository README, so the plugin tree now carries a short README of its own,
  and `references/workflow.md` says "add `--overwrite`". The three that remain
  (`docs/contract.md`, `scripts/_contract.py`, `scripts/_common/runner.py`: an ffmpeg.org link
  beside a configuration variable) are left for the directory's reviewer.

### Changed

- **A plugin install copies 2.7 MB, not the repository.** The marketplace entry now names the
  `ffmpeg-skill/` directory of the `plugin` branch (a `git-subdir` source) instead of the
  repository root. Installed from the real branch at 3.4.0 by Claude Code 2.1.322 and Codex 0.167:
  2.7 MB each, no `.git`. The README's `marketplace add` commands gain `--sparse .claude-plugin`,
  which takes the marketplace checkout from 50 MB to 1.1 MB (Claude Code) and from 66 MB to 2.2 MB
  (Codex). Gemini CLI still clones the repository.
  The plugin route now needs Claude Code 2.1.69 or later (2.1.288 with git older than 2.39);
  `npx ffmpeg-skill` is unchanged.
- fix: plugin tree ships its icon and no installer; marketplace entry names the plugin branch (#441)

## 3.4.0

_Automated release: version and notes generated from pull requests merged since 3.3.0._

### Added

- **`check.py --compare REF --expect-changed SPAN[@X,Y,W,H]|none`: say where the picture may
  differ, and fail on a change anywhere else** (#439). After a small re-render ("fix the caption at
  0:12 to 0:18") nothing could tell, short of watching the file again, that the rest did not move:
  the `similarity` row grades one mean over the whole picture, and a 200x60 box on a 1080p frame
  leaves it above 0.99. A `change_scope` row now measures both files tile by tile (32x18, 8-bit RGB
  difference) and grades it against the declaration: a change outside the declared spans is a
  FAIL with its time, frame count and place; a declared span that did not change is a WARN; and
  two files that cannot be compared (another size, another frame count, a failed pass) are a FAIL,
  not a pass. `--change-floor` sets the per-tile floor (default 24 of 255, chosen from phone and
  screen-recording footage). Picture only, same-length edits only; `references/scripts.md` lists
  the limits.

### Fixed

- **No numeric flag of any tool takes `nan` or `inf` any more.** argparse's `float` reads both
  (and `1e999`), and every `type=float` flag of every tool passed them on: 232 of 232 runs across
  25 tools. Some ended as a traceback (`--fps nan`, `--timeout inf`, `graphics.py --scale`), some
  as ffmpeg's "Invalid argument" under `kind: ffmpeg` (`loudness.py -I nan`, `silence.py
  --threshold`), most were carried silently. One registration in the shared flag set now refuses
  them at parse time for all 42 tools (a failure document with `--json`, a usage error without),
  and the shared time parser refuses a non-finite time
  (`cut.py --start nan`, `--duration inf`, `pad.py --end nan`, an `@nan` rate) as `kind: input`.

### Changed

- **The `plugin` branch holds the plugin under `ffmpeg-skill/`**, not at its root. Installed from
  the 3.3.0 branch by `ref`, Claude Code cached 2.6 MB but Codex kept the whole clone (39 MB). As a
  `git-subdir` source both copy the directory alone (2.6 MB). The marketplace entry still points at
  the repository root until a release has published the new layout.
- check.py --expect-changed; refuse nan/inf for every numeric flag; plugin branch as a subdirectory (#440)

## 3.3.0

_Automated release: version and notes generated from pull requests merged since 3.2.3._

### Added

- **`source_carry`: every result says what the output lost from its source.** A tool that writes a
  media file compares what its first input carried besides the picture and the sound (subtitle
  tracks, chapters, a cover picture, surround channels, `creation_time`, the audio language tag, the
  start timecode) with the written file and reports `source_carry: {kept, dropped}`. A lost subtitle
  track, chapter list, cover picture or surround layout is also a `source_items_dropped` warning,
  unless the tool already says it through `dropped_non_av_streams`. Until now such a run was
  `verified: true` with no note (#401). The key appears only when the source had one of the items,
  never changes `verified`, and no tool writes a different file.

- **`npx ffmpeg-skill mcp`** starts the stdio MCP server (`python3 mcp/server.py`), the command
  the MCP Registry manifest (`server.json`, kept on the package version by the release bump)
  publishes. An OpenSSF Scorecard workflow runs weekly and on pushes to `main` (#369).

- **`tests/sweep.py`** runs one input through the 25 single-input tools and prints what each said
  (`--baseline PLAIN` keeps only the rows that differ from a plain clip's). With the
  `sibling-sweep` skill, the AGENTS.md rule and the PR template's "Siblings" section, a reported
  defect is now checked across the tools before it is fixed. Its first run, on the class behind
  #437, found #438.

- **Codex and Gemini CLI plugin installs find the skill.** `codex plugin marketplace add
  kajisho5/ffmpeg-skill` already installed the plugin, but Codex listed no skill for it: Codex
  0.167 and Gemini CLI 0.68 discover a plugin's skill only at `skills/<name>/SKILL.md`. The
  repository now carries `skills/ffmpeg-skill/SKILL.md`, generated from the root `SKILL.md`, a
  `gemini-extension.json` and a `.cursor-plugin/plugin.json`; the release bump moves their
  versions. Claude Code still counts one skill (#406).

- **A `plugin` branch with only what a plugin install needs.** Each release commits the npm
  tarball's contents plus the plugin manifest and the `skills/` copy (2.6 MB, 88 files) to the
  `plugin` branch. Pointed at the repository root, a Claude Code or Codex plugin install copies all
  28 MB of it, tests and evals included. The marketplace entry moves to the branch once the first
  release has published it.

### Fixed

- **`caption.py --srt --position` put the text in the wrong place** for every value but the bottom
  row (#436): `top` landed mid-left, `center` top-left, `top-left` top-right. The SRT burn hands its
  style to libass's `force_style`, which reads `Alignment` in the legacy SSA numbering, and it was
  given the v4+ numpad value. It now gets the legacy one (`top` 6, `center` 10, `top-left` 5,
  `top-right` 7); `--text` and `--transcribe`, which burn a generated ASS file, were right already.
- **An odd-sized 4:2:0 JPEG (a phone screenshot) failed with "Invalid odd size"** in `insert.py`
  and in every tool that converts a BT.601 source to BT.709 (#437): the `colorspace` filter, first
  in the graph, refuses an odd width or height. The frame is now padded to even for the conversion and cropped
  back to its own size after it, so no pixel is lost or resampled; an even-sized source runs the
  command it ran before.
- **An odd-sized clip failed in `caption.py` and aborted `stabilize.py`** (#438, found by sweeping
  the class behind #437). The runner's even-size retry put its scale at the head of the `-vf`
  chain, where a later filter could make the frame odd again; it now goes at the end, where the
  encoder reads it. `stabilize.py` scales an odd frame to even before both vid.stab passes
  (vid.stab asserts on one) and records `odd_dimensions_scaled_even`.
- **Release versions: a squash commit whose subject does not end with "(#N)" is resolved to its PR
  by the merge commit's SHA** (a failed lookup stops the release job instead of guessing)**.** 3.2.3 shipped three features as a patch because the subject ended
  "(#433, carries #432 and #434)" and the `feature` label was never read.
- Say what the output lost from its source; fix --srt --position and odd-sized video; plugin branch (#435)

