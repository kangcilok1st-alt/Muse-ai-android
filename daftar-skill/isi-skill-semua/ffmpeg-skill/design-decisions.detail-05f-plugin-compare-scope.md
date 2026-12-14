# Design decisions detail — Plugin install and compare change scope

Full entries from `design-decisions.detail-05-3-1-5-to-3-3.md`: behaviour, rationale,
code and the test that pins each. Report one only if its rationale no longer holds, and
say which sentence is wrong. When a decision changes, edit it here.

## After 3.2.3 — what a plugin install copies, and what it leaves out

- **The plugin tree is a branch built from the npm tarball, not the repository root.** A plugin
  host copies whatever the marketplace entry points at; at `./` that is every tracked file (28 MB:
  tests, evals, the site, brand files, docs images) for a skill that reads 2.6 MB. Each release
  commits the npm tarball's contents, plus `.claude-plugin/plugin.json` and
  `skills/ffmpeg-skill/SKILL.md`, to the `plugin` branch (`.github/scripts/publish_plugin_branch.sh`,
  run by release.yml before the npm publish). An npm plugin source was measured and rejected:
  Claude Code 2.1.322 and Codex 0.167 both shell out to `npm` for it ("npm exited with an error",
  "npm pack failed" without one), and the plugin route has never needed Node. A git source with
  `ref` installed with git alone in both, but not alike: from the 3.3.0 branch (tree at the root,
  a `url` source) Claude Code cached 2.6 MB and Codex kept the whole clone with every branch's
  history (39 MB, more than the repository's files). So since 3.4.0 the branch holds the tree
  under `ffmpeg-skill/`, for a `git-subdir` source: both hosts then copy that directory alone and
  keep no `.git` (2.6 MB each, measured). The two plugin files stay out of the npm package itself
  because `npx ffmpeg-skill` copies the package into an agent's skills folder, where a second
  `SKILL.md` under `skills/` would be the same skill twice. The marketplace entry moved from `./`
  to that directory after 3.4.0 had published the layout, and after both hosts installed from the
  real branch through it (3.4.0, 2.7 MB each, no `.git`). The marketplace itself is still this
  repository, so `marketplace add` checks it out: 50 MB in Claude Code and 66 MB in Codex, or
  1.1 MB and 2.2 MB with `--sparse .claude-plugin`, which the README's commands use. The one-line
  `/plugin install ... --marketplace` form was not measured. The cost of the move is a floor: by
  Claude Code's changelog a `git-subdir` source exists from 2.1.69, and installs correctly on git
  older than 2.39 only from 2.1.288. Neither older combination was run here; the README names
  both and points older installs at `npx ffmpeg-skill`.
  Test: `test_plugin_branch_tree_is_the_runtime_set`.
- **The plugin tree is the npm tarball minus `bin/`, plus the manifest, the `skills/` copy and
  the icon.** `bin/install.js` is the `npx ffmpeg-skill` installer: it copies the package into a
  skills folder and shells out to `python3` and `ffmpeg -version`. A plugin host does the
  installing, and the Claude plugin directory's checks read the file as an install-time risk
  (three findings on the 3.4.0 branch, plus a notice that `bin/` will later be accepted only from
  verified organisations). So the tree leaves it out and removes `bin` from its `package.json`,
  which the contract still reads for the version. `.claude-plugin/icon.png` is `assets/icon.png`;
  the directory takes the icon once, at the first submission, so it has to be on the branch before
  that. Same test.
- **The plugin does not register the MCP server.** `mcp/server.py` rides along in the plugin tree,
  but no `.mcp.json` or `mcpServers` entry starts it. In a host that runs a plugin (Claude Code,
  Codex, Gemini CLI) the agent has a shell, and the skill reaches all 42 tools through it; the MCP
  server exposes 12 tools whose definitions are 68 KB (about 17,000 tokens) and would be loaded
  into every session of a host that does not defer tool definitions, for a second route to the
  same scripts. The server is for clients without a shell, which do not install plugins: they get
  it from the MCP Registry entry (`server.json`) or the one-line config in the README
  (`npx -y ffmpeg-skill mcp`). Report this as a defect only with a host that runs plugins, has no
  shell, and cannot add an MCP server by its own config.

## After 3.3.0 — a declared change scope for `check.py --compare` (#439)

- **`--expect-changed` takes the scope from the caller and only measures.** The tool does not
  decide what an edit was meant to touch, and it does not align frames: pairs are by decode order,
  as `--compare` has paired them since 2.24. A declared span is closed at both ends and widened to
  whole frames (`between(t,3,5)` draws on the frame at 5.000 s). With a rectangle, the tiles it
  does not touch are still held to "unchanged" in those frames. Code: `check.change_scope()`,
  `_common.probe.change_tiles()`. Tests:
  `test_check_expect_changed_fails_on_a_change_outside_the_declaration`,
  `test_change_scope_is_closed_at_both_ends_and_holds_the_rest_of_a_rectangle_frame`.
- **Rectangles and reported places are in the displayed picture.** Both files go through
  `square_pixels()` before they are subtracted, so the grid covers `display_size()`: rotation
  applied and non-square pixels squared (1440x1080 at 4:3 is 1920x1080). A first version used the
  stored width, which refused a rectangle that fits the picture a viewer sees and picked the wrong
  tiles for one that passed.
- **"Not compared" is FAIL here, where `similarity` says WARN.** Another frame size, another frame
  count, a frame count or frame times that cannot be read, or a pass that failed: the flag exists to
  stop a false "nothing else changed", and a check that did not run would be one. The same
  reasoning as `--expect-identity`. An edit that changes the length therefore fails as not
  compared; declaring a removed span is a later phase, never detection.
- **Tiles, not SSIM.** In the issue's measurements a 200x60 box on 1920x1080 (0.6 % of the frame) leaves every frame's SSIM
  above `COMPARE_SSIM_WARN` on a clean source, and on a noisy one the edited and unedited frames'
  SSIM ranges overlap. The difference of the two pictures as 8-bit RGB, area-scaled to 32x18, with
  a tile's value the largest of its channels, separates them: 72 or more inside the edit against
  16 or less outside, in every measured case.
- **The floor is 24, from footage, not 16.** The issue proposed 16 from synthetic pictures and
  asked for it to be set from real ones. The same box, 3 s to 5 s, FFmpeg 6.1.1, libx264:

  | source | settings | edited frames (min-max) | everything else (max) |
  |---|---|---|---|
  | iPhone 4K60 HEVC, scaled to 1080p30 | crf 20 veryfast | 72-128 | 9 |
  | same | crf 23 medium | 73-128 | 11 |
  | same | crf 28 medium | 73-128 | 16 |
  | Android screen recording 720x1600 | crf 20, 23, 28 | 107-109 | 3, 3, 4 |

  "Everything else" is not zero because later frames of a GOP are predicted from the changed ones
  and the rate control looks ahead; it grows with the quantiser and reached 16 at crf 28. A floor
  of 16 would sit on that value; 24 leaves a margin and is a third of the smallest edit measured.
  Two encodes with the same settings and no edit gave 0 everywhere. The row prints the floor and
  the largest tile that stayed under it (`quiet_peak`), so a run close to the floor shows. Two
  sources and one encoder are not a survey: `--change-floor` exists for footage this did not cover.
- **Files that are not encoded alike are a WARN and a note, not a higher floor.** A different
  preset alone moved the largest tile of every frame to 11 on a noisy source (and the mean SSIM to
  0.87) in the issue's measurements: the comparison then measures the encoder. The row compares codec, pixel format and frame
  rate and says so; it cannot see a different CRF or preset, which the docs state.
- **A changed frame is kept as a bit mask of its tiles.** Two unrelated files differ in every tile
  of every frame; as lists of tuples an hour of that is tens of millions of objects, as masks about
  10 MB. The pass streams 1728 bytes a frame and a frame under the floor costs one `max()`.
- **Limits, stated in `references/scripts.md`.** A change much smaller than a tile is diluted (a
  full-contrast change needs about a tenth of a tile); a faint shift over the whole picture stays
  under the floor in every tile, and `similarity` is the row for that; picture only. Measured on
  FFmpeg 6.1.1 locally; the test runs on every FFmpeg in CI.
