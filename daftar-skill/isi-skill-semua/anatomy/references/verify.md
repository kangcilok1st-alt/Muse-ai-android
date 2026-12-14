# Verify

Look at the figure the way a demanding reviewer would, before anyone else does. Rendering it is cheap, and guessing is expensive.

## Capture
`scripts/capture.mjs` starts its own headless Chrome (`CHROME_PATH` if it can't find one), loads a file or URL, and clips to the first `.iso-plate` (the whole page if there is none). It prints the readout, console errors/exceptions, and whether the page scrolls sideways.

```sh
node scripts/capture.mjs page.html --out shots/desk.png                         # desktop 1440, dpr 2
node scripts/capture.mjs page.html --out shots/phone.png --width 390            # phone
node scripts/capture.mjs page.html --out shots/hover.png --hover 0.7,0.5        # pointer at 70% across
node scripts/capture.mjs page.html --out shots/tour.png --times 1200,2400,3600  # motion: extra shots over time
node scripts/capture.mjs page.html --out shots/keys.png --key ArrowRight,ArrowRight
node scripts/capture.mjs page.html --out shots/joint.png --zoom 200,80,220,170  # close-up at 4x, in card px
node scripts/capture.mjs page.html --out shots/still.png --reduced              # reduced motion
node scripts/capture.mjs http://localhost:3000/docs --select "figure:nth-of-type(3) .iso-plate"   # one figure on a dev-server page
```
`--select` takes any CSS selector. `--times` delays count from the first shot (`1200,2400,3600` ≈ 1.2, 2.4, 3.6 s after it; a capture takes 60–200 ms, so closer delays run late), saved as `name-<ms>.png`. `--key` sends `drive.mjs` key codes (`7` as `Digit7`, `.` as `Period`, a comma as `Comma`). Other options: `--height` (1000), `--scale` (2), `--wait` (2500 ms), `--zoom-scale` (4), `--theme dark|light`. Read every PNG you make.

Both scripts start Chrome with WebGL on (`--enable-unsafe-swiftshader --ignore-gpu-blocklist`), so shaders show in stills too. Use `drive.mjs` for anything timed or slowed.

## Drive
`scripts/drive.mjs` runs a scripted session in headless Chrome with WebGL on: sequences (hover, click, type, wait for a phase), slowed contact sheets that catch pops, and the no-WebGL fallback. It prints the readout after each shot, then console errors and exceptions.

```sh
node scripts/drive.mjs page.html '[["wait",1500],["move",".rt-stage",0.7,0.4],["wait",600],["shot","shots/hover.png"]]'
node scripts/drive.mjs page.html --actions steps.json --height 1300
node scripts/drive.mjs page.html --actions steps.json --width 390
node scripts/drive.mjs page-light.html --actions steps.json --reduced
node scripts/drive.mjs page.html --actions steps.json --no-webgl
node scripts/drive.mjs page-light.html --actions steps.json --preload slow.js
```
Options: `--width` (1440), `--height` (1100), `--scale` (1), `--reduced`, `--theme dark|light`, `--no-webgl` (`getContext("webgl"/"webgl2")` returns `null`, checking the SVG fallback), `--preload file.js` (runs before the page's scripts: counters, stubs, hooks, `window.__driveSpeed=0.04` to run slowly from the first frame), `--actions file.json`. Selectors default to the first `.iso-plate`; fractions run 0..1 across it. The full action table (`scroll`…`lines`, every parameter) is in `verify-drive.md`.

`--theme` (in both scripts) only emulates `prefers-color-scheme`. Kit pages choose their theme when they are built (`data-theme` on `<body>`) and ignore that media query, so to check the light theme, build with `--light` and drive the `-light.html` file.

Traps (full wording in `verify-drive.md`):
- Shots are correct after `scroll`; a viewport tall enough for the whole card (`--height 1300`) is simplest and starts its `IntersectionObserver`.
- Sheet spacing is `every` plus capture time (60–200 ms); slow fast transitions with `["slow", 0.05]`, but `wait`, `every` and `setTimeout` stay real-time, so an idle tour resumes after about 3.6 s — re-press a harmless key before each slowed sheet, and `--preload` `window.__driveSpeed=0.04` for events that start on load.
- **Slow mode doesn't slow timers:** stub the tour's resume timer, press `Escape`, wait for rest with `until`, then start the transition — otherwise a sheet labelled "opening" films a close.
- Wait for a phase with `until` on the readout, don't guess with `wait`.
- A `null`/missing selector is the default (first `.iso-plate`; `key` focuses `[tabindex="0"]`).
- Long `eval`/`until` strings go in `--actions steps.json`, not inline JSON.
- Module scripts hide top-level variables from `eval`: read the DOM, and install per-frame hooks with `--preload`.

## Line ends
The audit sees recorded shapes, never line markup, so it can't see a seam, rule, rib or tick that stops in the middle of a face. `scripts/lines.mjs` checks the drawing itself, in headless Chrome:

```sh
node scripts/lines.mjs page.html --out shots/lines.png
node scripts/lines.mjs page-light.html --out shots/lines-light.png --reduced
node scripts/drive.mjs page.html '[["key"," "],["wait",2000],["lines","shots/lines-apart.png"]]'
```
```
line ends: 3 of 1148 ends on 295 lines float
  iso-line faint in it k -0.080  end  7.25 px from anything   at card 507.4,407.2   length 75.7   d M392.1 381.7L507.4 407.2…
```
Every open subpath of every `.iso-line` in the card (seams, grooves, ribs from `fadedSvg`, rule lines, ticks, needles, pointers, wires) must end within 1 viewBox px of another stroke, a dot or an outline, or under a fill painted after it. A short straight mark (up to 7 px: a tick) needs one end rooted within 2 px; both ends floating fails. The kit's own outlines, creases, bevels and tube edges aren't checked, and neither are ends that a `fadeLineSvg` ramp fades out. `lineSvg(d, { free: true })` (or `"start"`, `"end"`) marks an end that is meant to stop: rule lines that stand for printed text, a needle's tail, a pointer's tip. Use it for nothing else. It prints each floating end in card px, ready for `capture.mjs --zoom`, with the start of its `d` so you can find it in the build; `--out` rings them on a 2× shot of the card. Run it on both themes and in every pose the figure rests in, and fix every line until it prints 0. The fix for each kind of floating end (seam, stiffener, ribs, ticks, vents, a line under a part, label rules) is in `verify-faults.md`, "Line ends that float".

## Audit
Screenshots catch what you think to look at; a figure with pipes, cables and round parts also needs its geometry checked (a cable through a duct is invisible at 1×, obvious at 4×). Wire `kit/audit.mjs` into the build (`kit.md`, section 12): helpers into one `A.recorder(P, { order, spring })`, then `A.settle(R, P)` and `A.auditOrExit(R, P)`, and run `node examples/raptor-engine/build.mjs --audit`.

It prints `audit passed` or `audit failed: n problems` and exits non-zero on any failure. Every line counts, including what happens in mid-flight and `items with no shape`, except two lists that are there to be read: `in passing` and `free ends apart`. A passing run's lines, the replayed frames depth and pass-through are checked on, and what each failing line means and how to fix it (`through`, `close`, `terminals`, `loose ends`, `self-overlap`, `wobble`, `saddles`, `sunk`, `screen folds`, `crowding`, `stand-in shapes`, `support`, `order`, `cycle`, …) are in `verify-audit.md`.

A zero audit is necessary, not sufficient: it can't see a seam, a staircase or a texture that stops, and it only checks what you recorded. A stand-in shape that silences it is a bug, which is why it fails one. Run the line check, then look.

## Orbit (3D figures)
A figure with turning groups (`references/3d.md`) adds the orbit audit and the browser checks. Run them on the light page and the dark page.
```sh
node build.mjs --light --audit > audit.txt 2>&1 &   # the full run, in the background: ends "turn audit passed"
node build.mjs --light --audit --quick    # ≈ 10× fewer states while iterating: ends "turn audit quick"
node build.mjs --light --verify           # a page with window.__isoVerify (recorded shapes) for --order
node ../../scripts/turn-check.mjs page-verify-light.html --order --states clip.json
node ../../scripts/turn-check.mjs page-light.html --pops --no-webgl --step 1 --out shots/pops
node ../../scripts/turn-check.mjs page-light.html --lines
node ../../scripts/turn-check.mjs page-light.html --perf --width 390 --throttle 4
node ../../scripts/drive.mjs page-light.html '[["orbit", "shots/orbit.png", 0, 345, 15]]'
```
The rest of the commands (`--only` subsets, `--fidelity`, `--order --step`, the 0.02° hinge `--pops` path, `--perf` at 1440) are in `verify-orbit.md`.

**Time.** A 28-part figure with one turn, one hinge and one clip took 85 s quick and 17 minutes full, past a 10-minute shell timeout: run the full audit in the background. Quick runs undersample (`continuity` checks 100 halving candidates instead of 800, and the order scan a tenth of the states), so they guide, and only the full run's `turn audit passed` counts. A run with `--only` ends `turn audit partial`, never `passed`.

State coverage, audit lines and planted faults, browser checks (each with a control that must fail) and orbit sheets are in `verify-orbit.md`.

The 3D checklist is at the end of `verify-orbit.md`: full `turn audit passed` with clips, `--order`/`--pops` for every hinge and clip, order/pops/lines at 0 with controls failing, orbit sheets and 8× crops read in both themes, metal materials and anchored shaders checked, budgets measured at 1440 and 390 × 4.

## Close-ups
The owner found the Raptor's faults on a close-up of the light theme: cables over the main duct, a stepped bell, bolt rows that stopped dead. Shoot that close-up yourself, everywhere, before anyone else does.

1. **Build both themes** (`node build.mjs` and `node build.mjs --light`) and list every junction, curved body, band joint, texture end, and flat-part seam, tick row, rib row, hose, sliding rod and window to shoot — the full list is in `verify-closeups.md`.
2. **Shoot each area at 4× in both themes, assembled.** `--zoom x,y,w,h` takes a region in card px and scales it by `--zoom-scale` (4):
   ```sh
   node scripts/capture.mjs page.html --out shots/joint-dark.png --zoom 200,80,220,170
   node scripts/capture.mjs page-light.html --out shots/joint-light.png --zoom 200,80,220,170
   ```
3. **And apart**, if the figure comes apart. Drive it there, wait for rest, then shoot a region at scale 4. The Raptor toggles apart on Space and its readout starts `apart ·` only once every spring has arrived, so `apart.json` is
   ```json
   [["key", " "], ["until", "document.querySelector('[data-readout]').textContent.startsWith('apart')"], ["wait", 400],
    ["shot", "shots/apart-joint.png", null, 4, [200, 80, 220, 170]]]
   ```
   run with `node scripts/drive.mjs page.html --actions apart.json`, then again on `page-light.html`.
4. **Look at each PNG** for the faults in `verify-closeups.md`, in that order — through-lines, wrong crossing order, bends/ends/clamps on outlines, flanges off or sunk, tone stepping, rows stopping mid-surface, chunk-joint hairlines, seams short or notching, hose/rod/text/shader faults. Compare with the previous round's shot of the same region.
5. **Shaders:** the same regions during the effect, plus contact sheets slowed with `["slow", 0.05]` (`webgl.md`, section 9).

**Detail pass.** Last, sweep at 4× in a grid of crops (subject and mechanism for a Figure, the whole drawing for a Hero or Epic; `SKILL.md`, workflow step 1) for any face, corner or base with nothing true on it. Add the real parts that belong there (screws, seams, bevels, label plates, scales, brackets), never decoration (`SKILL.md`, "Every creation is highly detailed").

## Light-theme shaders
Light is the shipping theme, and on paper a glow is ink. Every light conversion so far failed review first on something a picture of one frame doesn't show: ink that rose while the light fell, a pale flash before the glow, a salmon stage, a fringe beside a stroke. So measure the ink as well as looking at it (`webgl.md`, section 8).

**Ink per frame.** With the `--preload` hook in `verify-light-shaders.md`, log the mean ink each region that matters (a cavity, the core, an area only the fallback covers) lays on white, slowed, across first light, every phase change and the fade-out. Ink follows the physical quantity monotonically: up as the light comes in, down as it goes, with no hump at a hand-off and no dip at first light.

Also in `verify-light-shaders.md`: colour along the heating/cooling ramp (blackbody order, rim cooler than centre), ink cross-sections (peak on the axis, never edge-heavy), strokes at 8–16× where ink meets SVG, and checking both paths nested (dark baseline gated on `uLight`, dark plate on a light page, with and without WebGL).

## The review checklist
**It is an object**
- [ ] At a glance it reads as one real, well-made thing, and you can name it.
- [ ] Its mechanism maps to the concept: what moves and what that means can be said in one sentence.
- [ ] It isn't a stack of abstract plates and isn't one plain slab.

**Parts and volume**
- [ ] 30–60 solids for an inline figure; a hero subject that really has more parts can go far past that (the Raptor has about 270). Every part rests on another and has a job.
- [ ] Sides shaded and tops lighter; bevels on the main slabs; a halo under the base and under lifted parts.
- [ ] Small details belong to parts: screws at the corners of plates, grooves, rulers, knurls, label plates.

**Lines**
- [ ] At 4×, every line ends on a face, another line or a terminal dot. Nothing stops in the air.
- [ ] No leader lines, balloons, dimension arrows or floating labels; at most one engraved label.
- [ ] Painter's order is right everywhere: nothing behind shows through, springs and frames are split.
- [ ] **Audit zero.** With pipes, cables or round parts, `node build.mjs --audit` ends `audit passed`: zero on every failing line, assembled, apart and in every replayed explode frame (opening, closing, reversing). No interlock hidden with a key bias; every excused pair (`allow`, `crowd`) looked at at 8×.
- [ ] No pipe or cable passes through another pipe, cable or solid, and every crossing is drawn in depth order: the nearer line on top, crossing on straights, well apart in depth.
- [ ] No line runs across the subject's face where it could run beside the structure; no bend pinches to a V on screen; no bend, end or clamp lands on another line's outline, assembled or apart.
- [ ] Every flange sits on its port (on a saddle pad if the port is curved); every collar, clamp, band, bellows and valve gaps the pipe it wraps; every valve and bellows sits on a straight; no route doubles back on screen; every end, apart too, ends on a flange, coupling, connector or terminal dot.
- [ ] **Junction close-ups.** Every junction area shot at 4× in both themes, assembled and apart (see "Close-ups"), and each PNG read.
- [ ] **No staircase.** Every curved surface is smooth-shaded at 4×: no stepped tone blocks, no scalloped terraces, no pale wedge, no band that ends on a straight cut, no kink at a band joint; waisted bodies follow their true outline; seams meet the outline without a nick.
- [ ] **Line ends zero.** `node scripts/lines.mjs` prints `line ends: 0` on both themes and in every resting pose; every `free` end is a rule line standing for text, a needle tail or a pointer tip.
- [ ] **Shapes are true.** No stand-in shapes: what is recorded is what is drawn, including rods that slide.
- [ ] **No abrupt texture ends.** Rows of ribs, bolt dots, rule lines or grooves end on a real edge or fade out, never at full strength mid-surface (flat faces included). Box seams wrap corners, rib rows end on seams, ticks sit on a ruler strip, hose texture follows its cross-section through chunk joints, pipe stripes run onto end caps with no chunk-joint hairline, even on a volute.

**Tone and colour**
- [ ] Base `lo`, structure `mid`, subject `hi`, exactly one `lit` accent.
- [ ] Monochrome unless colour is the subject.

**Card and words**
- [ ] `Fig n` / title / hint / live readout are in the corners, with legend keys and a caption under the card.
- [ ] Every number is true and comes from the model. The readout changes as things move, and its words and numbers come from the same instant: a phase word from the model next to a number from a lagging gauge reads `relief 85 bar` before the valve has cracked.
- [ ] Text the machine displays fits its window at its widest string and is clipped to it.

**Motion and access**
- [ ] Eased, calm, no snapping; an idle tour; pauses on interaction.
- [ ] Stops offscreen; still under `--reduced`; no console errors (including React key warnings).
- [ ] Keyboard works, the focus ring shows, and `aria-valuetext` reads the state in words.

**Shaders (if the figure has one; `references/webgl.md`)**
- [ ] A contact sheet across every transition (start, phase changes, steady, stop), slowed with `["slow", 0.05]` (or `--preload` `window.__driveSpeed=0.04` if it starts on load): no sudden colour switch, one-frame flash or cut-out; brightness never rises during a fade-out.
- [ ] 2× and 4× crops where the effect meets the SVG: no seams, hard edges, banding, dark collars or double lines; things on a plane register with that plane's lines.
- [ ] The canvas's outer rows and columns read alpha 0 in every phase.
- [ ] Without WebGL (`--no-webgl`) the SVG alone still reads; under reduced motion you get one still, representative frame; the loop stops when idle and offscreen.
- [ ] **Light theme** (`webgl.md`, section 8; "Light-theme shaders" above):
  - Glows read through saturation, with a saturated body, a pale core and a coloured rim, never as dark or brown ink.
  - What the light falls on is tinted, and the cavity that holds the light is a darker physical ground.
  - Hot bodies run in blackbody order with no salmon stage.
  - Smoke and steam are light grey.
  - There are no halos in empty air.
  - Ink per frame follows the light monotonically through first light, every hand-off and the fade-out.
  - Ink stops at each stroke's inner edge at 8–16×.
  - The fallback shows the same inks and ground, and hands over to the shader without a dip.
  - Dark is unchanged, and a dark plate on a light page still works.

**Composition**
- [ ] Centred, filling about 55–65% of the card; it doesn't touch the corner labels.
- [ ] Still readable at 390 px with no sideways scroll, with a part selected and during a burn, not only at rest: the longest readout must not run under the controls.

## Common faults and fixes
When a close-up or checklist item fails and the cause isn't obvious — a part showing through, a shader colour jumping, a glow with a straight edge, light-theme ink reading as brown smoke, a pipe pasted on, stepped tone blocks, a texture stopping mid-face — look the symptom up in `verify-faults.md`.

## Detail Files
- `references/verify-drive.md` — the full `drive.mjs` action table with every parameter, and the drive traps in full. Open with `muse.read` when writing a drive session beyond `wait`/`move`/`shot`, or when a slowed sheet misbehaves.
- `references/verify-audit.md` — a passing audit's output, the replayed frames checked, and each failing line's meaning and fix. Open when `build.mjs --audit` reports problems.
- `references/verify-orbit.md` — the remaining orbit commands, state coverage, audit lines and planted faults, `turn-check` browser checks, and orbit sheets. Open when verifying a 3D figure, including its checklist.
- `references/verify-light-shaders.md` — the per-frame ink-measuring `--preload` hook and what it caught, plus ramp colour, cross-sections, stroke crops and nested-path checks. Open when verifying a light-theme shader beyond the checklist.
- `references/verify-closeups.md` — the junction/curved-body/texture list to shoot and the ordered fault list for each PNG. Open before a close-up round.
- `references/verify-faults.md` — common faults and fixes table, plus fixes for floating line ends. Open when a symptom in a close-up or checklist item has no obvious cause, or `lines.mjs` reports floating ends.
