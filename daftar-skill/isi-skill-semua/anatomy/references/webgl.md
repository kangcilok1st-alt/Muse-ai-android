# WebGL inside the drawing

How to put a shader effect (fire, water, light, glow) inside an isometric figure so it reads as part of the same object, seen through the same camera. Two shipped examples do this: `examples/raptor-engine/` (a plume, shock, splash and steam under a rocket engine) and `examples/ripple-tank/` (caustics, shadows and a rippled water surface). Read their `live.js`.

The user loved the first shader figure, but noticed that the colour changed instantly between its phases, as if the effect had been cut. So the bar is: **nothing pops, nothing is cut, and everything sits in the drawing's perspective.** Every rule below came from a bug that broke that bar. Detail files at the end hold the full histories and recipes; this page is the contract.

## 1. When a shader earns its place

Use a shader only for continuous fields lines can't draw — emitted light and glow, fire and exhaust, water, caustics, soft shadows from a real lamp, smoke and steam — where the effect is the subject or what it does. Never for solids (parts, edges, ticks, screws stay SVG), decoration (shimmer, background gradients, bloom, noise; if deleting it leaves the explanation intact, delete it), or what SVG already shows well (a glowing LED is a `lit` dot). The SVG must read alone without WebGL: the Raptor keeps its engine, rim light and CSS deck glow; the ripple tank's SVG crests and nodal lines (`patternOf`, clipped to the tank shadow's outline) hide under `.rt-stage[data-gl] .rt-fallback { display: none }` once WebGL runs.

## 2. The layer stack

No depth-testing against SVG, so order layers in one `position: relative` stage, same viewBox: **back SVG** (what the effect covers; `role="img"` and the label), **canvas** (absolute, `inset: 0`, `pointer-events: none`), **front SVG** (what covers the effect; `aria-hidden`). For each part ask: covered by the effect, or covering it? If both: **split the art** into pieces per layer and slot (the ripple motor cable's three `tubePieces` groups); **model it in the shader** as an occluder (Raptor columns as opaque boxes, air integrals from `max(tGround, tColumn)`; the deluge ring a torus in `groundHit`, lit inside, dark outside); or **split the effect** across a second canvas above the front SVG, an analytic proxy sending each sample to back (weight `1 − f`) or front (`f`) exactly once, proxy generous so both layers match outside the silhouette. Two effects at two heights get two canvases with a middle SVG (ripple paper light under the legs, water inside the tank). Full stacks and CSS are in `webgl-examples.md`. Screen blending only brightens: a canvas that must darken (ripple water tinting paper) stays normal premultiplied even in dark — only `.rt-paper-gl` is screen-blended. A hoverable front SVG gets `pointer-events: none`, its items `visiblePainted`.

## 3. The camera contract

`kit/gl.mjs` prepends `GLSL_ISO` to your fragment, so the shader sees the same camera as `iso()`. Uniforms: `uCanvas` (device px), `uView` (viewBox `[W, H]`), `uOrigin`/`uK` (origin and screen units per world unit, `glCamera(P).k` = `scaleOf(P)`), `uCam` = `(sinA, cosA, sinE, cosE)`, `uTime`. Functions: `viewOf(gl_FragCoord.xy)` device pixel → viewBox (flips y); `project(p)` world → viewBox, identical to `iso()`; `towardViewer()` the unit 3D view direction `(cosA·cosE, sinA·cosE, sinE)` — every `p + t·towardViewer()` lands on the same pixel, and it is not the JS `towardViewer(P)` 2D floor direction; `rayOf(vb)` the world point under `vb` on the vertical plane through the origin facing the camera; `pixelOf()` world units per canvas pixel, `(uView.x / uCanvas.x) / uK`; `lightDir()` = `lightOf(P)`, so shader shading agrees with the SVG tones; `onFloor(vb, z)`, `onWallX(vb, x)`, `onWallY(vb, y)` the world point on that plane under the pixel; `hash12/13`, `noise2/3`, `fbm2/3` (4-octave); `window(x, a, b, soft)` 1 inside, 0 outside, 0.5 at each bound; `tonemap(c, exposure)` = `1 − exp(−c·exposure)`, used instead of `clamp`. Full table in `webgl-camera.md`.

`onFloor` and the wall functions round-trip exactly: `project(onFloor(vb, z)) == vb`. That is what registers shader content to SVG lines.

**Why world space.** The figure's perspective is the projection. A screen-space effect (an ellipse sized by eye, a glow column in pixels) floats above the floor, runs through the deck, or keeps its shape when the camera changes. Build from world points and sizes; screen sizes come only from world units times `uK`.

Antialiasing: soften registered edges by about `0.7 * px` (`px = pixelOf()`, divided by `uCam.z` sinE for floor depth, by `uCam.w` cosE up a wall) — one pixel soft, crisp like the SVG. Where refraction stretches the image, widen penumbra by the shifted point's footprint, `length(fwidth(q.xy)) / length(fwidth(rest))` under `GL_OES_standard_derivatives` (the ripple tank; exactly 1 at rest, `#ifdef` fallback).

## 4. Ray-marching in the iso camera

The camera is orthographic with uniform scale, so every pixel is a straight ray `p(t) = p0 + t·V`, `V = towardViewer()`, `p0` any world point under the pixel (`onFloor(vb, h)`, or `rayOf(vb)` — the Raptor's `S.g0`); larger `t` is nearer. Screen distance divided by `uK` is the exact perpendicular distance from the ray to a world point, so spherical flashes and shock shells computed from it are world-correct; closest approach is `tc = dot(C − p0, V)`. A Gaussian centred at `tc` behind an occluder at `tLow` is visible by `1/(1 + exp(2.41·(tLow − tc)/sigma))` (the Raptor's `beyond`): a soft but geometric cut.

To march a volume: **(1)** find the first opaque hit — floor plus any heightfield the SVG draws (the Raptor: 28 steps from above the flame cone's tip to the deck, 7 bisections on `ground(r)` from the same numbers as the SVG lathe profile; only `t > tLow` is air); **(2)** bound the march with a simple shape (a radius-132 cylinder) and window every term to exactly zero before the bound; **(3)** sample with dither, `t = ta + (i + hash12(gl_FragCoord.xy))·dt`, so 28 samples don't band; **(4)** normalise each term by its chord — a vertical-axis Gaussian of radius `σ` integrates to `σ√π / cosE`, so weight samples by `dt·cosE/(σ·1.772)`; **(5)** expect a uniform cylinder to look softer (sqrt profile): in dark add a limb shell (the Raptor's orange shear layer at `0.9·Re`), in light weight the body toward the axis instead (section 8.4). Thin discs and shells stay analytic: Mach disks as an exact ellipse, `u² + ((s0 − sc)/tanE)² < rm²`; a spherical shell limb-brightened as `rs·w / sqrt(rs² − d² + 2·rs·w)`, profile squared or it reads as a milky bubble. Detail in `webgl-camera.md`.

## 5. Registering shader content to the SVG

Anything on a plane must line up exactly with that plane's SVG lines.
- **Same numbers.** Pass the SVG's plans and heights through `DATA` into `glLayer` `fixed` uniforms (the ripple tank: `inside`, `outside`, `paper`, `base`, `round`, `z`, and every shadow-caster's plan), and test the same rounded rectangles with a signed-distance `sdRect`, so a lit corner ends on the drawn radius.
- **Same plane.** Paper `onFloor(vb, uZ.x)`, water `onFloor(vb, uZ.z)`, near glass `onWallX(vb, uNear.x)` / `onWallY(vb, uNear.y)`. Never screen offsets.
- **Seen through an opening, masked twice**: by its own plane (`onWallY(vb, back)`) and by the opening in the face plane (`onWallY(vb, face)`), multiplied. One mask alone spilled a sight glass's oil ~0.4 px past the top rim and left bare body at the bottom. Draw the recess's inner walls in the front SVG, shaded by facing (`craft.md`, section 10), so the offset reads as wall.
- **Only the deviation moves.** Refraction applies the bent sight line minus the flat-water one, so at rest the paper aligns with the SVG; fade the shift to zero near legs (`legClear`) so paper never slides out from behind one.
- **Heightfields match the lathe**: `ground(r)` uses the `G.solidOf` radii and heights, so hard edges appear only at real silhouettes. Check registration at 4× (section 9). Detail in `webgl-camera.md`.

## 6. API and a minimal page

```js
import { GLSL_ISO, glCamera, glLayer, smooth, burst, settle } from "../../kit/gl.mjs";
import { kitScript, glScript } from "../../scripts/inline-kit.mjs";
```
`glCamera(P)` gives `{ origin, k, cam }` for page `DATA`. `glLayer({ canvas, fragment, view, camera, uniforms = [], fixed = {}, extensions = [], maxRatio = 1.5, onError })` compiles `GLSL_ISO + fragment` in a premultiplied WebGL1 context (`fixed` set once; extensions enabled and prepended) and returns `{ gl, extensions, set, draw, clear }`, or `null` without WebGL or on compile failure (`onError` gets the log). `draw(values, time)` resizes to CSS box × `min(maxRatio, devicePixelRatio)`, sets camera uniforms and `uTime`, draws one full-screen triangle; `set` doesn't draw; `clear` only if drawn. `smooth`/`burst`/`settle` are the envelopes of section 7; `glScript()` inlines the kit after `kitScript()` — live code uses the names directly, never redeclares them. Uniforms take a float, a 2–4 array (`vec2`–`vec4`), or a longer array/`Float32Array` via `uniform1fv`; no ints, matrices or samplers — bigger data goes in a texture on `layer.gl` (ripple history: 32 × 2 RGBA8, 16 bits per value, one per layer). The fragment writes **premultiplied** `gl_FragColor`, and the canvas must match the SVGs' box and aspect exactly. A complete minimal page is in `webgl-examples.md`; its loop stops once settled, and an animated field runs only while above threshold and visible.

## 7. Craft rules, each with the bug that taught it

Rules in short; every bug and its numbers in `webgl-craft.md`.

**Nothing pops.** Every uniform rides a smooth envelope; never 1 in one frame. One-shots use `burst` (50–90 ms attack), whole-card flashes stay low (veil `flash × 0.32`). Phase changes crossfade by the physical quantity (all plume terms functions of chamber pressure, critically damped spring); colour has its own slow `settle` envelope, brightness a separate monotonic `uGlow`, and fade-out brightness only falls. Recheck neighbouring springs; one-shot flags belong to the event. Changes travel through the medium — a new ripple wavelength spreads from the dippers via a 32-sample history at age `r / groupSpeed`, phase continuous. First light fades in and in light only brightens (8.2).

**No hard cut-offs.** Every term reaches zero before any `if`, bound, plane or canvas edge; last 10 rows/columns exactly 0. Cell noise stays within half a cell or tests 3 × 3 neighbours; radial noise via `noise3` of direction, never `atan`; CSS gradients `circle closest-side`.

**World space.** Shocks are real spheres split by the occluder proxy; splash lights the deluge torus; haze stops at opaque boxes. **Blending:** dark emit-only canvases `screen` with alpha = largest channel; darkening canvases and all light canvases normal-blended; glow rims in an overlay SVG at the exact lip (in light, part of the ink, 8.1). **Tonemap and dither:** `tonemap()`, never `clamp`; ±1 LSB gated dither or soft terms staircase; fade detail below 2.5–5 device px wavelength or it moirés.

**Render only while it matters:** ratio ≤1.5, stop below 1e-3 and offscreen, redraw on `resize`, split the loop for never-resting effects, gate costly terms on uniforms. **Reduced motion:** steady state, frozen `uTime`, no event envelopes, redraw only on uniform change, still responsive. **Fallback:** guard `glLayer` `null`, mark `data-gl`, test stubbed (section 9).

## 8. Light theme

Light is the shipping theme: design for paper, not dark glows converted at the end (seven converted figures, three review rounds each; full findings and fault table 8.7 in `webgl-light.md`). Not the Raptor's light plume — hue × `vec3(.62,.34,.3)`, alpha = brightness, hottest darkest: "red ink smoke". For non-glow light, the ripple tank's grey ink (`uPale`; water writes only the change from flat) is the model.

### 8.1 Ink on paper
Over white: normal-blended, premultiplied, never `screen` (screen over white is white). Nothing can be brighter than the paper, so light reads through **saturation and local contrast**: a saturated body, a pale near-white core, a coloured rim; lit surfaces take a capped tint, not brightness; the holding volume is darker for a physical reason (soot, refractory, deep water, shadow — 8.3), never a black box. **Design the colour the paper should show, then solve for the ink** by inverting compositing over white (`rgb + (1 − a)`):
```glsl
vec4 inkFor(vec3 seen,float cover){
  vec3 absorbed=1.-seen;
  float a=max(max(absorbed.r,max(absorbed.g,absorbed.b)),cover);
  return vec4(vec3(a)-absorbed,a);
}
```
`cover` floors alpha at the hot end (reactor `WASH·smoothstep(.6,.9,e)`, WASH .52; afterburner `COVER·smoothstep(.45,.92,m)`, COVER .94), or the near-white core is transparent and reads as a hole. `vec4(colour·a, a)` from a ramp also works; `inkFor` guarantees the seen colour. **One ink per kind of light**, separate accumulators stacked back to front with `over(top,under) = top + under*(1-top.a)`: emission (alpha .96–.97), surface light (capped .5–.8), haze (`1 − exp(−density·k)`), sparks on top. Summing energies first loses the pale core. Clamp `rgb ≤ a`, dither the final premultiplied value gated by alpha, edges exactly 0, tonemap energy before any ramp.

### 8.2 Ink grows with light
On paper more light means more ink, and the commonest reviewer faults were ink rising as light fell. **Fade the finished ink once** — premultiplied × `u` is an exact monotonic crossfade; build inks unfaded (`litOf()` returns 1 in light), or the pale core arrives before its body and first light goes pale, then dark. **Fade a glow by energy and alpha together**, or it greys milky or runs back down its ramp. **Take hue at steady brightness**: divide burn by local lit strength, blend hues by energy share, tie alpha to energy, warm to `EMBER` at low cover with alpha matched — otherwise tonemap reddening makes a cavity heavier as the fire goes out. Hand-offs are plain premultiplied mixes with each copy gated from the other's terms; freeze first-light growth while the effect falls; the fallback handover is exact (8.5).

### 8.3 A ground for the light
A glow alone on white is a stain. Cavities take a darker SVG token set (`.ab-inside`, `.tk-cavity`, sooted bore, `--gf-void`/`--gf-bore`, reactor water gradient; values in `webgl-light.md`), `inherit` in dark, four shades kept, `color-mix`ed toward the light's hue live so the ground warms without WebGL. Shader ground equals SVG ground — read the token via probe, never retype. Tint needs a long tail or the vessel reads grey; no bloom in empty air; light lands only where the source can see (true occluder: reactor `RIMZ`, not the deck).

### 8.4 Recipes by phenomenon
Hot bodies run dull red → orange → yellow → near-white only; red toward white is salmon. One stop table in the model, compiled to GLSL and reused for the fallback. Exact recipes (molten metal/steel/kerfs, glass, sparks, flame, steam, tokamak plasma, Cherenkov, plasma arc) are in `webgl-light.md`: index by brightness temperature, rim cooler, cream core only at the hottest centre; gather core where emission peaks; sparks saturated-headed, darker-tailed, ≥ ~1.25 device px, drowned over hotter emitters; flame axis-weighted, limb mantle cut; steam light grey warmed toward amber, never dark ink over it.

### 8.5 The SVG and the fallback in light
Theme read once at build time, `uLight` fixed, light-only changes gated on it so dark is unchanged. No colour literals — tokens with dark overrides, shader constants from a probe. Nested themes: `.iso:not([data-theme="dark"])` matches through a light page; dark rule last or keyed on the plate. Fallback multiplies saturated tints, normal-blends pale cores, colours from the shader's ramp, shape changes crossfaded with weights summing to 1, nothing gapped under translucent ink. Handover exact: fallback opacity `(1 − u)/(1 − u·α)`. Every shader body has a fallback from the same history.

### 8.6 Where the ink meets a line
Stop ink at the stroke's inner edge (0.3 vb for 0.6 px lines; measure the computed width), pad tints by the same half stroke, never clear ink at an unstroked crease (draw it in ink, ×0.72, ≥0.8 canvas px), supersample where neighbouring rays disagree. A body entering from out of frame may fade in screen-space if the edge reads 0.

## 8b. Shaders on a turning group

In a 3D figure (`references/3d.md`) the shader follows rigid groups; full detail in `webgl-camera.md`. **Anchor to a part** with `controller.anchor(group, restPoint, restDir)` → `{ world, screen, direction }` as uniforms (LED on a fingertip, flame on a ruptured line, sparks on a knuckle). **Anchor to a surface** with `glslPose("Dial")`/`GLSL_TURN` and `TURN.poseUniforms(...)`, so `toDial(onFloor(vb, z))` is the rest-world surface point (oil, scorch turn with the part). World-space things stay world: emit at the anchor, integrate in world. A front canvas masks ink by parts painted after the effect's part (`TURN.cover(...)`, `ink *= 1. - coverOf(vb, .7 * px)`; silhouettes pushed out 0.3 vb; keep the fallback below 128 uniform vectors); a back canvas between live layers needs no masks. Vector uniform arrays take a `Float32Array`. The moving fallback is a `T.billboard(...)` in viewBox px, so scale world sizes by `G.scaleOf(P)` — `r="1.1"` for a 1.1-radius lens draws a pin-dot a third of its size. Check `--no-webgl` at 4×.

## 9. Verify

`scripts/drive.mjs` for anything that moves, `capture.mjs` for stills; usage in `references/verify.md`, full checklist in `webgl-verify.md`. Contact sheet across every transition with the clock slowed (`["slow", 0.05]`; `--preload` `window.__driveSpeed=0.04` for first-frame effects), waiting on readouts, idle tour held off. Log numbers per frame — uniforms and mean RGB read back in the draw's own task — hue and luminance monotonic through phase changes apart from bursts. Last 10 rows and columns read 0 in every phase. In light, log ink `1 − lum(rgb + 1 − a)` per region (no hump, no dip), probe the ramp centre and rim, and check the dark path plus a dark plate in a light page. Crop 2×/4× wherever effect meets SVG, 8–16× in light at ink–stroke joins, comparing front-SVG-hidden and canvas-hidden. `--no-webgl`: `data-gl` absent, SVG reads in both themes, handover doesn't dip. `--reduced`: one representative still. Console clean.

## 10. Performance

Cost is pixels × samples: bound the march, start at the ground hit, gate terms on uniforms, clear an idle second canvas, don't animate `uTime` unneeded (ripple passes `draw(values, 0)`), and stop the loop when idle — 60 fps with nothing happening is a bug. Log `gl.getParameter(gl.RENDERER)` before trusting a headless frame time (real GPU or SwiftShader), measure heavier-than-Raptor work in a real browser, and cut samples before `maxRatio`. Measured Raptor/ripple costs are in `webgl-verify.md`.

## Detail Files

Open each with `muse.read` when its subject comes up.

- `references/webgl-examples.md` — sections 1, 2 and 6 in full: when a shader earns its place, the Raptor/ripple layer stacks, the complete API, and a minimal page to copy. Open when building a shader page.
- `references/webgl-camera.md` — sections 3, 4, 5 and 8b in full: `GLSL_ISO` table, ray-marching, registration, turning-group anchors and masks. Open when writing the fragment.
- `references/webgl-craft.md` — section 7 in full, each rule with the bug that taught it. Open when an effect pops, is cut, bands, or will not rest.
- `references/webgl-light.md` — section 8 in full (8.1–8.7): exact ramps, grounds, per-phenomenon recipes, fallback, ink–stroke joins, reviewers' fault table. Open before any light-theme shader.
- `references/webgl-verify.md` — sections 9 and 10 in full: slowed sheets, per-frame ink logging, crop/edge checks, measured costs. Open when verifying or costing a figure.
