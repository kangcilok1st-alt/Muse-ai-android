# Design decisions detail — Non-finite numbers, MCP registry/annotations, levels and depth, release recovery, platform limits

Full entries; `design-decisions.detail-06-compare-and-3-3-to-3-8-7.md` holds the short current form. Each entry gives the behaviour, why it is deliberate, where it lives in code and the test that pins it. Report one only if its rationale no longer holds, and say which sentence is wrong. When a decision changes, edit it here, in the file that holds it.

## After 3.3.0 — non-finite numbers are refused in one place

- **`add_common()` registers `finite_float` for every `type=float`; `parse_time()` refuses a
  non-finite time.** An outside reviewer reported a `nan` or `inf` accepted by one flag at a time on
  nine PRs, and each was fixed where it was found. Run as a class (`nan` and `inf` on every float
  flag of the 25 single-input tools, 232 runs), all 232 were accepted at parse time: argparse's
  `float` reads them. A per-flag check cannot keep up with new flags; argparse looks a `type=` up
  in a per-parser registry at parse time, so one `ap.register("type", float, finite_float)` covers
  the flags a tool added before and after the call. With `--json` the refusal is a failure document
  (`kind: input`), as it was for the flags that checked themselves (`export.py --max-mb nan`);
  without it, argparse's usage error (exit 2), like any other value argparse cannot read. Times are `str` flags read by `parse_time()`, so
  that is the second place, and its refusal is `kind: input` through `time_arg()`. A number inside
  another string was probed in one place only: `speedramp.py --segment 0-1:FACTOR` is range-checked
  by its own parser, which a `nan` already failed; the others were not swept. Code: `_common.runner.finite_float`, `_common.decision.parse_time`. Test:
  `test_no_numeric_flag_of_any_tool_takes_nan_or_inf`, which walks the contract, so a new tool or
  flag is covered without being listed.

## After 3.4.3 — the MCP Registry entry is published by the release, not by hand

- **`release.yml` publishes `server.json` to the MCP Registry after the npm publish.** The entry
  names the npm package, so it can exist only once npm has the version, and the registry refuses
  a version it already lists. The steps therefore ask both registries on every run and publish
  when npm has the version and the registry does not: they do not depend on "was a tag created
  in this run", which is what lets a re-run finish a failed publish. The re-run checks out the tip of `main`, so
  it lists the version that is current then; a failed version that `main` has since moved past is
  not listed, and the registry's newest entry is the one clients read. The registry is asked for
  the exact name and version (`/v0/servers/{name}/versions/{version}`: 200 or 404), not through
  its paginated list, where a version on a later page would read as absent. A registry that
  cannot be asked, or any other status, stops the step, as does any `npm view` failure; neither is
  read as "not listed".
  A version npm answers E404 for also fails the step: by then it is tagged, so it is a release
  that never reached npm, which a re-run would otherwise pass over in silence. Authentication is
  GitHub's OIDC token for this repository, which the registry accepts for a name under
  `io.github.kajisho5/`, so no secret is stored. `mcp-publisher` is a pinned release whose
  Sigstore bundle is verified before the binary runs, as the registry's GitHub Actions guide
  says to; `releases/latest` is not used. The three steps may fail without stopping the job and
  a last step turns it red, the same shape as the plugin branch: a missing registry entry must
  not undo a release. The first run was the merge of the PR that added the steps (#445): it listed 3.4.3, a
  version released before they existed. Test: `test_mcp_registry_manifest_tracks_the_package_version`.

## After 3.6.0 — a fold-down, a tone map and an overlay keep the source's levels and depth

- **`audio.py --downmix` is quieter than its input, by design.** It folds 5.1/7.1 with the
  ITU-R BS.775 weights (centre and every surround at 0.707, LFE dropped) and pan's `<` scales
  each side so its gains sum to 1 over the channels the input has: a front channel alone comes out
  7.7 dB lower on 5.1, 9.9 dB on 7.1, and in-phase channels at full level cannot clip. Through
  3.6.0 pan's `=` summed 2.7× per side (3.2× on 7.1) with the LFE at 0.5, so a loud 5.1 clipped
  (flat factor 20+) while the run said verified. A limiter instead of the scale would change the
  programme's dynamics, and the loudness is `loudness.py`'s job. `--stereo`/`--mono` on more than
  two channels already went through swresample, which normalises the same way (measured on 6.1:
  s16, f32 and AAC sources fold in-phase -6 dBFS channels to -6 dBFS). Code:
  `audio.DOWNMIX_PAN`. Tests: `DownmixLevelTests`.
- **`--to-sdr` linearises at 100 nits per unit and gives `tonemap` the source peak; `--peak` is a
  PQ setting.** FFmpeg's `tonemap` reads linear 1.0 as 100 nits (SDR white) and takes `peak` in
  those units, so the zscale before it uses `npl=100` and the filter gets `peak=--peak/100`: a PQ
  pixel at `--peak` nits and HLG at 100 % land on Y 235. Through 3.6.0 the zscale used
  `npl=--peak`, so a 1000-nit pixel arrived as 1.0 (100 nits to the filter): nothing reached white
  (PQ 1000 nits and HLG 100 % at Y 151, HLG reference white at 91), and raising `--peak` to a
  brighter master's darkened everything. zimg decodes HLG for a 1000-nit display, so an HLG
  picture always peaks at 1000 nits there and `--peak` is not applied to it. `look.py` shows an HDR
  source through the same chain at `--to-sdr`'s defaults (hable, 1000 nits), and a BT.2020 SDR one
  through the gamut conversion only, so the sheet shows what the conversion would give; with
  `--compare`, each picture by its own tags (a BT.709 SDR one gets none). Code:
  `_common/color.py` (`hdr_to_sdr_chain`), `look.display_conversion`. Test:
  `test_to_sdr_takes_the_source_peak_to_sdr_white`,
  `test_look_shows_an_hdr_sheet_at_the_to_sdr_levels`,
  `test_look_compare_converts_each_input_by_its_own_tags`.
- **An overlay onto a picture deeper than 8 bits, on a line that keeps more than 8 bits, runs at
  10 bits.** overlay's default format is 8-bit `yuv420`, `format=auto` picks an 8-bit one as soon
  as a layer is 8-bit, and `drawbox` is 8-bit only on 6.1: through 3.6.0 a cutaway, a redaction,
  a graphics layer or box, an emoji and a PiP took a 10-bit HDR or ProRes picture to 8 bits before
  the 10-bit encoder, and `overlay --image`'s RGBA logo took it through 8-bit RGB (Y 402 / Cb 602
  / Cr 422 came out 400 / 603 / 423, through RGB 399 / 608 / 418). `overlay_format()` names
  `yuv420p10` (`yuv422p10`/`yuv444p10` for those sources) for such a picture, an 8-bit layer is
  widened to meet it (bit depth only, no matrix), and graphics.py draws its boxes as layers there.
  Not changed: an 8-bit main, an SDR H.264 line (its output is 8-bit; a 10-bit SDR source is
  reduced at the encoder as before), the alpha line (its tool picks the format), and the colour of
  an RGB layer on an HDR line, which is still FFmpeg's own conversion, not converted to the
  HDR line. `overlay --video --opacity` scales the layer's alpha with `lut` in YUV: the RGB-only
  `colorchannelmixer` it used made FFmpeg composite the whole main picture in RGB, which came back
  BT.601 under the BT.709 tag (#333's defect, on the video path; C03028 read 188/42/35 at opacity 1
  and 199/55/32 at 0.999). Code: `_common/decision.py` (`overlay_format`), `broll`, `redact`,
  `graphics`, `overlay`, `caption`'s emoji. Tests: `test_an_overlay_onto_a_10_bit_main_keeps_its_low_bits`,
  `test_a_pip_with_opacity_leaves_the_main_picture_alone`.

## After 3.6.0 — MCP annotations and argument values (audit A9, A10)

- **Over MCP, `probe`, `check` and `cropdetect` refuse `plan`; the property stays listed.** They
  are annotated `readOnlyHint`, and a client may run a read-only tool without asking; `--plan FILE`
  was the one file they could still write, and with `--overwrite` it replaced any existing file.
  The CLI keeps both flags (every tool gets `--plan`). The MCP schema keeps both names,
  because the 3.x promise removes no `inputSchema` property (`mcp_tools.json` pins it), and says in
  their descriptions that `plan` is refused and `overwrite` has no effect
  (`_contract.MCP_READ_ONLY_REFUSED`). The server runs these three with
  `FFMPEG_SKILL_READ_ONLY=1`, which refuses `--plan` after argparse (`read_only_plan_refused`),
  so a raw `argv` cannot write one under any spelling either. Every other tool is
  `destructiveHint: true`: its `overwrite` replaces an existing file, which MCP does not count as
  additive. Code: `_contract.mcp_annotations()`, `_common.apply_common()`. Tests:
  `test_mcp_annotations_match_what_the_schema_lets_a_call_write`,
  `test_mcp_read_only_tools_write_no_plan_in_any_spelling`.
- **A value that starts with `-` is passed as `--flag=value`; others keep `--flag value`.**
  argparse reads a separate token that starts with `-` as an option, so `{"text": "-50%"}` was
  refused and an overlay in a project could not start with a minus. Only those values change
  form, so a call without one records the same argv as before (a plan's `argv`, a `--cache` key);
  a render stage with a negative number (`loudness.lufs`, `audio.gain`) gets a new cache key once.
  Positionals that start with `-` follow `--`, after every option. The joined form needs a long
  flag, so `output` and `loudness.lufs` use `--output` / `--lufs` there. A raw `argv` is passed
  as given: its caller chose the tokens. Code: `_common.option_args()`, `mcp/server.build_argv()`,
  render.py's stage commands. Tests: `test_mcp_value_starting_with_a_dash_is_a_value_for_every_tool`,
  `test_dash_leading_text_over_mcp_and_in_a_render_project`.

## After 3.6.3 — a tagged version npm never got is finished by dispatch, on its tag (#448)

- **`release.yml`'s `recover` job refuses a run whose commit is not the tag's.** It is dispatched
  with `--ref vX.Y.Z` and checks out `refs/tags/vX.Y.Z`; dispatched on `main` it publishes only
  while `main`'s tip is still the tagged commit. npm's provenance attestation names the run's
  commit (`GITHUB_SHA`) as the package's source, so a package built from the tag in a run on
  another commit would carry an attestation for a commit it was not built from. The cost is that
  a tag cut before the job existed (every tag up to v3.6.3) has no dispatch trigger at its own
  commit and cannot be recovered by CI. The job lives in `release.yml`, not a workflow file of its
  own, so it shares the `release` concurrency group and the workflow filename an npm trusted
  publisher would name; the publish authenticates as the `release` job's does (npm trusted
  publishing, with `--provenance`).
- **A recovered version below one npm has is published as `backport`; the plugin branch takes it
  only when the branch's tip is older, and the MCP Registry only when it goes out as `latest`.**
  `latest` is what `npx ffmpeg-skill` installs, so it never moves back; the plugin branch only
  moves forward and hosts read its tip; the registry's newest entry is the one clients read. A second dispatch stops at "npm already has
  it", so a plugin branch or registry step that failed during a recovery is finished by hand, as
  the job's last steps say. Code: `.github/scripts/recover_release.py`. Test:
  `test_release_recovery_publishes_only_a_tagged_version_npm_lacks`.

## After 3.7.0 — a platform's upload limits are guidance (#485)

- **`check.py --platform` WARNs, never FAILs, on a length or file size over the platform table's
  limit, and marks those rows `basis: guidance`.** How long and how large an upload may be changes
  often, differs by account, and is owned by whoever uploads (publish-skill reads each platform's
  current documentation); `scripts/_platforms.py`'s numbers are the table's as of
  `UPLOAD_LIMITS_AS_OF` and are known to differ from the platforms' (X 140 s / 512 MiB against
  1200 s / 8 GB, Reels 90 s against 900 s). A FAIL made `check.py` exit 1 on a file its platform
  takes. The row stays, with the measured value and the table's limit, and its `reason` says the
  limit is the table's as of that date and that the uploader checks the current one; it is not
  counted in `failed`. A length or size that could not be measured against a table limit is WARN
  `could not measure` (3.6.7 made the length a FAIL): still never a PASS. The encoding rows (codec,
  aspect, resolution, fps, pixel format, colour, loudness, true peak) are what this tool writes and
  measures, and stay requirements. `basis` is a second field rather than a third `kind`: `kind` says
  what a fix costs (`duration` stays `judgement`, cutting loses content), `basis` says whose limit
  it is, and one row is both. Code: `check.main()` (`guidance`), `_platforms.upload_limit_note()`.
  Test: `test_check_a_platforms_length_and_size_limits_are_guidance`.
- **A limit the caller states is the caller's requirement and still FAILs.** `--max-duration` and
  `--max-mb`, on any platform including `custom`, are `basis: requirement`: the caller asked for
  that number, as with `--levels`. Without a named platform the `duration` row is WARN as every
  judgement row is (1.8.0); that rule is unchanged. Same test.
- **`export.py` still trims to the table's maximum, and its `duration` step still fails when the
  written file is over it.** The trim is the preset's documented behaviour with `--allow-long` as
  the way out, and the step verifies that trim, not the platform's rule; changing what a preset
  cuts is a larger decision than the label on a check row. The `notes` line now says the limit is
  the table's as of its date. The numbers themselves are not edited here (#464 A116, Reels 90 s):
  the uploader's table is the current one, and a second copy kept current here would drift again.
