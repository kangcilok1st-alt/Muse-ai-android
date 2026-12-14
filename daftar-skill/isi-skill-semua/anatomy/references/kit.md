# Kit API

Everything is in `kit/iso-kit.ts`, with the same API in `kit/iso-kit.mjs`. World coordinates are `[x, y, z]`, with x and y on the floor and z up, in units of about 1 px. Screen coordinates are `[sx, sy]` in the SVG viewBox. Paths come back as SVG `d` strings, rounded to 0.1.

Sections 1–6 and 14 are in full. Sections 7–13 and 15 are summaries; full reference is in the detail files at the end.

## 1. Types
```ts
type Flat = [number, number];            // screen point
type Point3 = [number, number, number];  // world point
type Plane = [number, number];           // floor point (x, y)
interface Plan { x: number; y: number; w: number; d: number; r: number }   // rounded rectangle on the floor
interface Projection { origin: Flat; scale: number; azimuth?: number; elevation?: number }
interface SolidPaths { fill; outline; crease; top; shades: string[4]; bevel?; seamless? }
type Tone = "hi" | "mid" | "lo" | "faint";
type LineTone = Tone | "lit" | "red" | "green" | "blue";
```

## 2. Camera
| Function | What it does |
|---|---|
| `fitProjection(points: Point3[], width, height, { pad = 24, headroom = 0, azimuth = 45, elevation = 30 })` | A projection that centres and fits these points in the viewBox. Pass every extreme point, such as `boxCorners(plan, z0, z1)` and the tallest tip. |
| `iso(point, P)` | World to screen. |
| `depthOf(point, P)` | Larger means nearer the viewer. Sort ascending to paint back to front. |
| `towardViewer(P)` | The floor direction pointing at the viewer, `[cos a, sin a]`. Faces whose normal points this way are visible. |
| `screenRise(h, P)` | How many screen px a height of `h` covers. |
| `cameraOf(P)` | The raw sines and cosines. |

## 3. Solids
All solids are prisms: a floor outline extruded straight up.

| Function | What it does |
|---|---|
| `slabOf(plan, z, h, P, steps = 8, bevel = 0)` | A rounded box. `steps` is the points per corner (2–4 for small parts, 8–10 for large rounded ones). `bevel` (0.3–1.6) adds a highlight line inset on the top along the visible edges, running into the silhouette corners. |
| `cylinder(cx, cy, r, z, h, P, steps = 32, bevel = 0)` | A round post, puck, foot, knob or pad. Use 16–20 steps for small ones and 56–72 for big discs. |
| `extrude(ring: Plane[], z, h, P, { convex = true, bevel })` | Any floor outline. For concave outlines pass `convex: false` (the fill becomes faces rather than a hull). |
| `ringOf(plan, steps)` | A rounded-rectangle outline as points. |
| `roundedPlan(plan, steps)` | The same thing. |
| `circleRing(cx, cy, r, steps)` | A circle outline as points. |
| `insetPlan(plan, by)` | Shrinks a plan (use a negative `by` to grow it). Keeps the radius sensible. |
| `corners(plan, inset)` | Four floor points inset from the corners, for feet and screws. |
| `boxCorners(plan, z0, z1)` | The eight corners, for `fitProjection`. |
| `haloOf(plan, z, h, P)` | A fill path for a soft shadow: `<path class="iso-halo" d=…>`. |

What a `SolidPaths` contains:
- `fill`: paper-coloured, it hides whatever is behind.
- `shades[0..3]`: visible sides, bucketed by how they face the light.
- `top`: the top face, lighter.
- `crease`: where top meets the visible sides.
- `bevel`: optional.
- `outline`: the silhouette.

`solidSvg` and `<Solid>` paint them in that order.

## 4. Lines on faces
| Function | What it draws |
|---|---|
| `onTop(points: Plane[], z, P, closed?)` | A polyline on a horizontal face. |
| `lineOnTop(a, b, z, P)` | One segment on a horizontal face. |
| `planOutline(plan, z, P, steps)` | A rounded-rectangle outline on a face, used for grooves and inlays (`insetPlan`). |
| `ring(cx, cy, r, z, P, steps)` | A circle on a face, used for screw rings, bezels and seats. |
| `segment(a, b, P)` | Any 3D segment. |
| `rise(at, z0, z1, P)` | A vertical segment. |
| `pointsAt(points, P)` | Projects a list of points, for screw and rivet dots. |
| `dotGrid(x, y, cols, rows, gap, z, P)` | Projected perforations. |
| `topMatrix(at, z, P, along = "x")` | A transform that lays text flat on a top face, for `faceTextSvg`/`FaceText`. |
| `sideMatrix(at, z, P, "left" \| "right")` | The same, on a vertical face. |

## 5. Parts library
| Function | Returns |
|---|---|
| `knurl(cx, cy, r, z0, z1, count, P, inset = 0.4)` | Vertical lines on the visible half of a cylinder. |
| `sideArc(cx, cy, r, z, P, steps)` | The visible front half of a horizontal circle on a cylinder side: seams and bands. |
| `sideSeam(plan, z, P, steps = 8)` | The same for a box: the visible near half of the rounded plan at height `z`, wrapping its corners and ending exactly on the slab's vertical silhouette edges. Pass the slab's own `steps`, and draw it as the slab's `inner`. It is the way to draw a weld bead, a band, a lid seam or a trim line on a box: never a `segment` inset from the corners. |
| `ringSeam(ring, z, P)` | `sideSeam` for any floor outline (the ring you gave `extrude`). |
| `sideRing(center: Point3, r, "x" \| "y", P)` | A circle on a vertical face: bores, rod ends, lenses. |
| `coil(from, to, [cy, cz], r, turns, "x" \| "y", P)` | `{ back, front }` spring halves, so you can paint back → rod → front. |
| `topTicks(from, to, step, every, edge, z, [minor, major], P, axis)` | `{ minor, major }` ruler ticks on a top face, growing from the line `edge` in +y (or +x). |
| `sideTicks(from, to, step, every, face, top, [minor, major], P, axis)` | Ticks hanging down a vertical face. |
| `radialTicks(cx, cy, r, count, every, z, [minor, major], P, from = 0, span = 2π)` | Dial and turntable ticks. Angle 0 points to −y, increasing clockwise as seen from above. |

## 6. Moving things
| Function | What it does |
|---|---|
| `translateAlong(P, [dx, dy, dz])` | A `"translate(x y)"` string that moves a pre-built group by a world offset. Use it for carriages, drawers, plungers and lifts. |
| `holdStill(element, [dx, dy])` | Gives every `[data-hold]` element inside `element` the opposite translate, so a clip stays where it is while the group it sits in moves by `[dx, dy]` screen units. Call it with the same offset whenever you move an item that holds a `G.rodOut` clip. |
| `axisVector(P, [1, 0, 0])` | The screen vector of one world unit. Use it to turn pointer movement into world movement. |

Rotations about z can't be done with a screen transform: rebuild the rotating paths for each frame or step. That is cheap for a needle, a pointer or a small part.

## 7. SVG strings (framework-free)
Full notes for sections 7–9: `references/kit-svg.md`.

| Function | Notes |
|---|---|
| `solidSvg(paths, { tone = "hi", crease = "faint", halo, lit, flat, className, inner })` | `inner` is line markup just before the outline, for seams/bands that must sit under the silhouette stroke. `paths.seamless` (smooth lathe, `sphereOf`) gets `data-seamless`; `ISO_CSS` strokes each tone region in its own colour so abutting sheets show no hairlines. |
| `lineSvg(d, { tone = "lo", dotted, dashed, flow, className, free })` | `flow` animates dashes. `free: true`/`"start"`/`"end"` writes `data-free` for `scripts/lines.mjs`: an end meant to stop on a bare face. Every other line end must land on something. |
| `dotsSvg(points, { size = 0.5, tone = "mid", pulse })` | A point may carry opacity as third value (`[x, y, 0.4]`), how faded bolt circles end. |
| `fadedSvg(list, style)` | Lines each carrying opacity (`[{ d, alpha }]`, from `ribsOf(..., { fade })`), grouped by 0.05 steps, under 0.02 dropped. For textures fading toward a limb. |
| `fadeLineSvg(points, { fade = [start, end], tone = "lo", className, stops = 6 })` | One line fading out over its first/last px instead of stopping (gradient ramp, `data-free` on faded ends). For a texture line ending mid-face; keep a ramp under a quarter turn. |
| `wireSvg(from, to, { via = [], tone = "lo", dotted, dashed, flow, ends, size = 1.2 })` | Connector with terminal dots; `ends`: `"both" \| "from" \| "to" \| "none"`. |
| `faceTextSvg(transform, text, { size = 3, tone = "mid", anchor })` | Text laid on a face (see `topMatrix`/`sideMatrix`). |
| `groupSvg(children, { class, transform, "data-part": … })` | Wraps children (string or array) in a `<g>`. |
| `figureSvg({ width, height, label, body, standalone, className })` | The `<svg>`; `label` is the accessible description. `standalone`: `false \| "dark" \| "light"`. |

## 8. Card and page
| Function | Notes |
|---|---|
| `plateHtml({ fig, title, hint, readout, keys: [{ mark, label }], caption, body })` | The card. `mark`: `raised`, `flat`, `lit`, `edge`, `dim`, `dotted`, `dashed`, `red`, `green`, `blue`. Readout carries `data-readout`. |
| `pageHtml({ title, theme = "dark", body, script, width = 650 })` | Standalone document, `ISO_CSS` inlined. |
| `kitScript()` / `glScript()` / `turnScript()` | From `scripts/inline-kit.mjs`: kit, WebGL layer (`GLSL_ISO`, `glCamera`, `glLayer`, `smooth`, `burst`, `settle`), and 3D runtime (`TURN`, `TURN_CSS`) as plain script to prepend to `script`, e.g. `kitScript() + glScript() + live`. One module script: live code must not redeclare `smooth`, `burst` or `settle`. `glScript()` alone suffices if live code calls no kit function. |
| `ISO_CSS` | All the styles; `kit/iso.css` is the same text. |

## 9. React components
From `kit/react/draw.tsx` (server-safe): `<Solid paths tone crease halo lit flat className inner />`, `<Line d tone dotted dashed flow free />`, `<Wire from to via tone dotted dashed flow ends size />`, `<Dots points size tone pulse />` (points may carry `[x, y, alpha]`), `<FaceText transform size tone anchor>`, `<IsoFigure width height label>`, `<Plate fig title hint readout keys caption>`.

From `kit/react/live.tsx` (`"use client"`): `useReadout()` → `{ anchor, say }`; `useLoop(tick, running)` → `kick()`; `follow(current, target, dt, seconds, calm)`; `spring(state, target, dt, stiffness, damping, calm)`; `useEased(target, seconds)`; `useInView(ref)`, `useStillness()`, `asksForStillness()`; `Stage` (adds `data-inview`).

## 10. Round parts on any axis (`kit/lathe.mjs`)
Turns a profile around **any** axis (bells, flanges, valve bodies, fittings, connectors on a vertical face); returns the same `SolidPaths` as `slabOf`. `import * as G from "../../kit/lathe.mjs"`. Full reference: `references/kit-lathe.md`.

- **Frames** `{ o, a, u, v }` (origin, unit axis, two radial directions); a point is `(s, r, angle)`. `frameAlong(o, a)` picks `u`/`v`; `frameOf(o, a, u, v)` makes angles mean something. Helpers: `pointOf`, `radialOf`, `tangentOf`, `angleToward`.
- **Solids:** meridian = `[s, r]` points, `[s, r, 1]` = smooth ring (no crease). `solidOf(profile, F, P, options)` is the usual turned part; `lathe(meridian, F, P, options)` the general solid (`fill`, `hole`, `bevel`, `rims`, `smooth`, `waist`); `disc`/`ringBand` pucks and collars; `sphereOf(centre, r, P)` for balls (under 3 KB vs ~9 KB smoothed); `saddleOf` seats a flange on a curved host; `prismOf`/`stadium` extrude along the axis; `stepsFor` picks facet count.
- **Smooth shading** (`smooth: "auto"` default, on with any smooth vertex) or a curved profile shows tone staircases. **Hand-typed knots are not a curve** — bands stall and lurch — so bodies larger than a fitting get an analytic profile: `smooth: { slope }`, or `{ slope, radius }`.
- **Long bodies:** `bandsOf(profile, cuts, F, P, { slope, radius, steps, rows })` cuts depth-sortable bands sharing one normal field/surface; outline once via `sidesOf`. Never hand-build from `bandOfProfile` calls. `profileCurve` derives `radius`/`slope`; throws if `s` doesn't rise.
- **On round surfaces** (visible side only): `arcOf` seams (draw via `solidSvg` `inner`, under the outline), `circleOf`, `ribsOf` (`twist`, `fade` + `fadedSvg`), `rodOut` (gland rod + clip + `holdStill`), `spokesOf`, `dotsOf` (`fade`, not a hard stop), `fadeOf`, `facingOf`.
- **3D paths:** `fillet(points, radius, perArc, { P, tube, margin })`, `resample`, `pathLength`, `cut`, `pointAlong`, `tangentAlong`, `spiral`, `arcPoints`. **Vectors:** `viewOf`, `lightOf`, `scaleOf`, `toneOf`, `bandOf`, `hullOf`, `runsOf(flags)` (internal; not tube's `runsOf`), `dot3`/`add3`/`sub3`/`mul3`/`len3`/`unit3`/`cross3`/`lerp3`.

## 11. Pipes, tubes and cables (`kit/tube.mjs`)
`import { tubePieces, tubeSvg, runsOf, crossingsOf } from "../../kit/tube.mjs";` Full reference: `references/kit-tube.md`.

- `tubePieces(points3, radius, P, { maxLength = 30, spacing = 2.2, closed, breaks, gaps, caps, stripes, rings })` splits a route into ribbon chunks (body, shine, shade, edges; joints overlap, no seams). `radius`: number or function of `t`. `gaps` are spans a collar/clamp/valve covers; `rings` is a braid/corrugation texture continuous through joints. Pieces return `{ mid, body, shine, shade, edges, wide, points, radii, ends, from, to }`; record `points`/`radii` for the audit. `tubeSvg(piece, { tone })` draws one (fills in `ISO_CSS`); `runsOf(total, gaps)` = drawn spans; `crossingsOf(...)` = arc lengths crossing a clamp disc, each becoming a gap.
- **Depth-sort each piece** by `G.dot3(piece.mid, G.viewOf(P))`; `maxLength` 6–18 where a pipe weaves, 400 for a flat ring. Dense figures: let `orderKeys` (section 12) settle keys.
- **Anything wrapping a pipe splits it:** gap at every collar/band/bellows/clamp/valve, or no key orders pipe vs collar. Pattern: Raptor `pipe()`/`cable()` in `examples/raptor-engine/build.mjs` (fillet 2.6 × r, collars first as `gaps`, collars owned by the pipe).

## 12. The audit (`kit/audit.mjs`)
`import * as A from "../../kit/audit.mjs";` Full reference: `references/kit-audit.md`.

```js
const R = A.recorder(P, { order: STAGGER, spring: SPRING });
R.put({ piece: "base", at: centre, bias: 0.1, svg, shapes: [R.solid(A.slab(plan, 0, 6, { name: "base.plate" }))] });
R.route("base.cable", route, 0.6, { piece: "base", gaps, limp: true });
A.settle(R, P);
R.items.sort((a, b) => a.key - b.key);
A.auditOrExit(R, P, { crowd: [] });
```
`node build.mjs --audit` prints the report, exits non-zero on failure; without the flag `auditOrExit` returns at once. No `order` = doesn't come apart, checks reduce to rest pose. Run `settle` every build.

- **Record a shape for everything drawn** (static stand included): `A.solid`/`lathe`/`body`/`disc`/`ring`, `box`/`orientedBox`, `slab`/`extruded`/`cylinder`, `prism`, `ball`, `tube`, `slide`. Meta: `name` (prefix-matched), `owner`, `touch`, `bundle`, `joined`, `limp`, `anchor: false`, `fitting`, `seated`, `cut`, `curve`.
- **Proves**, at rest/apart/in replayed explode frames: `clearances`, `solidClearances`, `terminals`/`mountsOf`, `looseEnds`, `supports`, `seats`, `selfOverlaps`, `wobble`, `folds`, `crowding` (slender solids via `slenderOf`), `coverage`, `depthOrder`. Line markup is `scripts/lines.mjs`, not the audit.
- **Keys:** `overlapsOf` ray-casts overlapping pairs per state; `orderKeys` relaxes linear rules, only moving items later. States from `explodeStates`/`springStates`/`reversalsOf`/`prefixStates` cover every reachable frame.
- `audit(R, P, { allow, crowd, cover, ground, frames, apart })`; excuse pairs only after looking. `report`/`failures` format and count. Raptor: keys ~1 min/build, full `--audit` ~3 min.

## 13. The WebGL layer (`kit/gl.mjs`)
Full reference: `references/kit-gl.md`; contract and craft rules: `references/webgl.md`.

- `GLSL_ISO` prelude (prepended by `glLayer`): uniforms `uCanvas`, `uView`, `uOrigin`, `uK`, `uCam`, `uTime`; functions `viewOf`, `project`, `towardViewer`, `rayOf`, `pixelOf`, `lightDir`, `onFloor`, `onWallX`, `onWallY`, `hash12`, `hash13`, `noise2`, `noise3`, `fbm2`, `fbm3`, `window`, `tonemap`. Never redefine them in your fragment.
- `glCamera(P)` → `{ origin, k, cam }`. `glLayer({ canvas, fragment, view, camera, uniforms, fixed, extensions, maxRatio, onError })` → `{ gl, extensions, set, draw, clear }` or `null`. Uniform values: numbers, `vec2`–`vec4`, or longer arrays; no ints/matrices/samplers (bind textures via `layer.gl`).
- JS `smooth`, `burst`, `settle`: import from `kit/gl.mjs`, or free via `glScript()` (don't redeclare). `GLSL_TURN`/`glslPose` are the 3D-figure GLSL; feed `TURN.poseUniforms`.

## 14. Tools
| Script | Use it for |
|---|---|
| `scripts/capture.mjs` | One-shot screenshots: desktop, phone, hover, keys, timed shots, 4× zooms, reduced motion, console check. Chrome starts with WebGL on (SwiftShader allowed), so shaders show. `--times` delays are measured from the first shot; `--key` sends the same key codes as `drive.mjs` (`7` is `Digit7`, `Comma` sends `,`). |
| `scripts/drive.mjs` | Scripted sessions in headless Chrome with WebGL on: scroll, move, click, key, slow, until, eval, shots and contact sheets. `--no-webgl` checks the SVG fallback and `--preload file.js` runs a script before the page's own. Use it for shader transitions and anything with a sequence. See `references/verify.md`. |
| `scripts/lines.mjs` | The line-end check: every texture line in the card must end on a stroke, a dot or an outline, or under a later fill. `--out` rings the failures; exits 1 on any. The same check is the `["lines"]` action of `drive.mjs`. See `references/verify.md`, "Line ends". |
| `scripts/inline-kit.mjs` | Source of `kitScript()`/`glScript()`/`turnScript()` (section 8). |
| `scripts/drive.mjs` `["turn", value, group?]` | 3D figures: sets the first turn group (or `group`, or a values object) through `window.__isoTurn` and waits two frames. |
| `scripts/drive.mjs` `["orbit", out.png, from, to, step, sel?, scale?, [x,y,w,h]?, columns?]` | 3D figures: a contact sheet across angles, each frame labelled θ°. 15° over a full turn; 0.1° across an order change; 1° across a fold-prone bend. |
| `scripts/turn-check.mjs` | 3D figures. `build.mjs --fidelity` (Node: prisms, rounds, lathes and tubes against the kit builders at P′(θ)); `page.html --order` (needs a `--verify` build), `--pops`, `--lines`, `--perf`, `--states file.json`, `--part name`, `--out dir`. Every check runs its planted control first. `references/3d.md`, section 14. |
| `scripts/turn-bench.mjs` | 3D figures: `emit` and `order` CPU time in Node over 360 angles, per part kind (median of 7). |

## 15. Turning groups (`kit/turn.mjs`, `turn-build.mjs`, `turn-audit.mjs`)
Optional 3D mode; guide `references/3d.md`, full API `references/kit-turn.md`.
```js
import { turning, separate, gjk } from "../../kit/turn-build.mjs";
import { TURN, TURN_CSS } from "../../kit/turn.mjs";
import * as TA from "../../kit/turn-audit.mjs";
```
- `turning(P, { recorder, scale })` → `T`: `T.group(name, { parent, turn | slide | hinge | free })`, `T.layer`/`T.stack`, parts `T.prism`/`round`/`lathe`/`ball`/`tube`/`fixed`/`plane`/`billboard`/`split` (options `{ name, group, layer, tone, crease, lit, material, owner, details }`), `T.build({ statics, poses, verify, strict })`.
- `TURN.mount(stage, data, { onHold, onFrame, follow })` → controller (`set`, `render`, `values`, `pose`, `detach`, `anchor`, `cover`, `order`, `destroy`; installs `window.__isoTurn`); `TURN.cover`, `TURN.poseUniforms` feed shaders.
- `TA.orbitOrExit(T, R, P, options)`: `--audit` report, exit 1 on failure (`only` → partial, `quick` → quick).

## Detail Files
Open with `muse.read` when a summary is not enough:
- `references/kit-svg.md` — sections 7–9 in full: SVG options, page inlining, React. Open for `fadedSvg`/`fadeLineSvg`/`free` or live wiring.
- `references/kit-lathe.md` — section 10 in full: smooth shading, all signatures, `bandsOf` example, traps. Open for turned parts.
- `references/kit-tube.md` — section 11 in full: chunk/gap/cap/ring semantics, Raptor `pipe()`/`cable()`. Open when routing pipes/cables.
- `references/kit-audit.md` — section 12 in full: recorder, shapes/meta, states, check thresholds. Open when wiring/reading the audit.
- `references/kit-gl.md` — section 13 in full: GLSL prelude, uniform types, `GLSL_TURN`. Open for shaders (with `webgl.md`).
- `references/kit-turn.md` — section 15 in full: `turning()`, `TURN`, orbit audit. Open for 3D API (guide: `3d.md`).

