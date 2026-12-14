# Craft

How a figure reads as a crafted object rather than a diagram. Every rule came from a figure a demanding reviewer rejected or approved. Recipes and deep pipe, clearance and shading rules live in the detail files at the end.

## 1. What "crafted" means

1. **A real object you could build.** The reader names it at a glance: a test rig, a dial indicator, a chest of drawers, a gantry plotter, a lock. It is invented for the subject, never traced from a reference.
2. **Many small, precise parts.** A good inline figure has 30–60 solids and 300–500 paths; a hero with more real parts carries far more (desk computer ~85 solids, Raptor ~270 in 478 depth-sorted items). Every part rests on another, aligns to its neighbours and has a job. Density comes from structure (feet, rails, stops, bushings, knobs), not texture.
3. **Volume.** Parts have real thickness, sides shaded in four tones, lighter tops, bevels that catch light, and a soft halo underneath.
4. **Calm.** Thin 0.6 px lines and a restrained palette. One lit accent tells the eye where to look. Motion is eased and slow enough to follow.
5. **Truth.** The readout shows live, correct numbers, and the motion follows the real model: springs with real stiffness, true sizes and thresholds.

## 2. Anti-patterns

Reviewers rejected each of these:

- **Abstract stacks.** Floating plates or tiles for "layers" read as nothing. Make them drawers, trays in a rack, plates on guide pillars, or cards in a holder.
- **One big plain slab.** A large surface with a few lines is too flat and bland. Break it into a base, a carriage and parts; add a groove, screws, a ruler and a label plate.
- **Blueprint furniture.** Leader lines, balloons with numbers, dimension arrows, hatching, dashed hidden edges and floating labels belong in the legend and caption, not the drawing.
- **Lines that stop in mid-air.** Guide fans, connectors that end short of a part, or a crease that stops before the silhouette corner. Every line must land on something. `node scripts/lines.mjs page.html` fails every line end that touches nothing (`verify.md`, "Line ends").
- **Wireframes.** See-through boxes where the back edges show.
- **Colour everywhere.** Monochrome unless colour is the subject: one lit accent, true RGB only for colour channels. A fluid is not colour by default: oil, water and coolant are tints of the figure's own inks, and the `--no-webgl` fallback draws the same tint the shader does (a blind-test bench had saturated orange oil, grey in its fallback).
- **Text in the drawing.** Allow at most one tiny engraved label (`FaceText` on a face). Everything else goes in the card corners, legend or caption. Text a machine displays is part of the object (section 10).
- **Copying a reference.** Take mood and finish from a reference, then invent the object.
- **Raw pointer jumps.** Parts that snap to the cursor. Ease everything.
- **Pipes through pipes.** Cables and lines passing through main ducts and each other "makes no sense" at close zoom even when 1× looks fine. Every pipe and cable keeps clear of everything but its own connection, every crossing is drawn in true depth order, and `kit/audit.mjs` proves both (section 8).
- **Textures that stop.** Bolt-dot rows ending mid-surface, staircase tone blocks on a bell, seams inset from corners (tank 6 units, manifold 4), ticks on a bare bedplate, ribs stopping short of their seams, a dashed-centreline hose braid: all read as broken. The owner's words: if a texture has to end, "we'd rather fade them out at the end than an instant stop". Shade curved surfaces smoothly; every texture ends on a real edge or fades, on flat faces too (sections 3 and 8).
- **Shaders that pop or are cut.** A plume changing colour instantly between phases "as if cut out", a glow ending in a straight line at the canvas edge. Every shader term rides an envelope and reaches zero before any bound (`webgl.md`, section 7).
- **Stand-in shapes.** A 0.45-thick disc at each overlapping rod copy's tip, or a sliver for a rod sunk in its head, quiets the audit and says nothing about the rod, whose outline notches every 12 units as it moves. Record the true shape; the audit fails an item whose recorded shapes cover under 60% of its drawing. A rod out of a gland is one rod (section 3).
- **Dark-theme glows pasted on white.** Light ships for every site figure. Darkening a dark glow gave "red ink smoke", outlined flames, sparks like dirt, salmon glass, grey fades, cavities heavier as the fire went out. On paper, light reads through saturation and a darker physical ground (section 7, `webgl.md` section 8).
- **Fixing one close-up by eye.** Tuning a painter's key or nudging a waypoint until one screenshot looks right breaks another frame or another theme. The Raptor's hand-set keys looked right at 1× and had 323 depth-order problems. Measure (sections 5 and 8), then look.

## 3. Parts vocabulary, with recipes

Recipes are in `craft-parts.md` (see Detail Files): base plate, ruler and label plate, box seams, rod out of a gland, rails and carriage, post and clamp, knob, spring, dial gauge, drawer, turntable, dot grids, lamp/probe/finger. `P` is the projection, `k` the kit, heights world units, z up. Three rules bind every figure:

- **Ticks are rooted.** Ticks only live on a ruler strip or a dial face, grown from its edge: `topTicks` from the strip's edge (or within 1 unit of it), `sideTicks` hung from the face's top edge, not 2 units below it. A row of marks on a bare plate floats at both ends. The label plate's rule lines stand for printed text and are the one place a line may stop on a bare face: pass `free: true`.
- **Seams run edge to edge.** A seam, weld, band or lid line on a box wraps the visible corners and ends exactly on the vertical silhouette edges (`k.sideSeam`, passed as the slab's `inner` with the slab's own `steps`). A face-only line runs the full face, never inset a few units from its corners. Slots and vents are closed outlines, so they have no ends.
- **A rod out of a gland is one rod.** Build it once at full length (visible plus stroke) with `G.rodOut`, clip it at the gland face (`data-hold` clip, `holdStill` moves the clip against the item), draw a faint seal ring at the gland face, and record it with `A.slide` so the audit stretches the true rod in every frame. Never fake extension with overlapping copies: each copy's lit edge stops where the next fill starts and the outline notches while it moves.

## 4. Tones

| Element | Tone |
|---|---|
| Base, feet, floors | `lo` |
| Structure: posts, rails, frame, carriage, case | `mid` |
| The subject: the thing being explained | `hi` |
| The part the reader should watch now | `lit` (one only) |
| Grooves, inset outlines, floor grid | `faint` |
| Minor ticks | `lo` |
| Major ticks | `mid` |
| Zero mark, pointer line | `hi` |
| Screws and rivets | dots `mid` at 0.4–0.55 |
| Crease (top/side join) | `faint` (default), `lo` on hi parts |

A `Solid` with `lit` gets a white edge and a lighter top. Use it for the moving subject, the plunger or a picked drawer.

## 5. Painter's order

- Draw the base first, then everything resting on it.
- Within a level, sort by `depthOf(centre, P)`, ascending: far before near.
- **Split wrapping parts.** For a spring or a frame around a carriage, draw the back half, then the inner part, then the front half. In the test rig: back frame bars → rods with the back coil halves → carriage → glass → front coil halves → front bars → dial.
- **Moving parts** are drawn at their slot in the order, inside a `<g transform>` that moves them. If a moving part can pass in front of and behind the same neighbour, split the neighbour or bound the motion so the order never changes.
- **Things standing on a stepped surface.** Order the steps so the taller ones are further back. A probe resting on a lower step then can't be hidden by a taller one in front of it.
- Vertical parts that pass through a horizontal one (a post through a clamp) are drawn in two segments, below and above, around the horizontal part.
- **A clip cut is an edge.** Where a clip ends one part against another (a cable-chain run entering its loop, a rod at a gland), make its section flush with the joint plane and draw a stroked edge along the cut that moves with the clip (`data-clip`). A plasma-cutter run clipped 26 units past the joint ended on an unstroked vertical cut: a line in mid-air no key re-ordering fixes, because the loop's end face really is behind the run.
- **Dense figures settle their keys from geometry.** Past a few dozen overlapping parts, hand-set biases fight each other. Give every item its true shape and let `kit/audit.mjs` measure which surface is nearer wherever two items overlap, then `orderKeys` raises each key just enough to satisfy every pair (`kit.md`, section 12). What it can't satisfy is a pair that interlocks, which needs a split. The first Raptor's hand-set keys left 190 pairs drawn the wrong way round assembled and 133 apart; measured keys took both to zero.
- **Crossings sort per chunk.** A pipe or cable is drawn as `tubePieces` chunks, each its own item at its own depth, so one line can pass in front of one part and behind the next. Where two lines cross on screen, the chunk nearer the camera is drawn later; a crossing can only be ordered if neither chunk also runs behind the other somewhere else, so break long chunks at a crossing (`breaks`).

## 6. Camera and composition

- Default camera: azimuth 45°, elevation 30°. Rotate the azimuth (35–60°) so the face that carries the mechanism points at the viewer. The test rig uses 57° to show the long side. Raise the elevation to look into something open: the ripple tank uses 44° so the water surface and the paper under the tank both read.
- Fit with `fitProjection(boxCorners(...) ∪ tallest points, width, height, { pad: 24–34, azimuth })`. Typical viewBoxes are 600 × 340–380.
- The object fills about 55–65% of the card. Leave air around it, don't let it touch the corner labels, and keep sizes consistent across a set of figures.
- On phones (390 px), check it still reads; if parts get too small, scale the SVG to about 110–118% in an `overflow: hidden` card with negative margin (`stretch.css`, test rig).

## 7. Themes

`ISO_CSS` defines tokens on `.iso` (dark default, `.iso[data-theme="light"]` for light); every fill and stroke reads a token. To tune one:

- **Paper** (`--anatomy-paper`) equals the card colour, so fills hide what is behind without showing as patches.
- **Shades.** Four steps from darkest (0, facing away from the light) to lightest (3). Keep them close: about 3% apart in luminance.
- **Lines.** In dark mode, `hi` is near-white and `faint` barely above the paper. Light mode inverts this.
- **Halo.** A blurred dark fill under the base: strong in dark mode, about 30% in light.

**Light ships.** Every figure on the isometrics site is light, and that includes its shaders. Design light first and keep dark working where that is cheap. What the seven shader conversions taught about the drawing:
- **Every colour is a token.** A colour typed into a figure's CSS or its shader is a theme bug waiting to happen. Give it a light value and a dark override (`.x { --x: … }`, then `.iso[data-theme="dark"] .x { --x: … }`). Where the shader needs the same colour, read it from the token (`webgl.md`, section 8.3).
- **Cavities get their own token set.** A furnace mouth, ladle, cutaway vessel, water column or duct window is darker for a reason (soot, refractory, depth, shadow): its group redefines `--anatomy-paper`, `--anatomy-face`, `--anatomy-top`, the four shades and line tones to darker, warmer or bluer greys, keeping all tones so it has form, mixed toward the light's hue by a live variable, `inherit` in dark. Glows then have a ground, without a black box.
- **Mind nested themes.** A dark plate can sit on a light page. A rule written `.iso:not([data-theme="dark"]) .x` also matches through the page around it. Order the dark rule after the light one, or key on the plate's own theme.
- **Opacity fades a pale colour to grey.** Anything that fades by opacity in light (a fallback glow, a lit accent) gets a saturated token, and its tints are multiply-blended so the lines under them stay visible.

## 8. Round parts and pipes

Engines, pumps, valves, lamps and instruments are mostly turned parts and pipes, built along any axis by `kit/lathe.mjs` and `kit/tube.mjs` (`kit.md`, sections 10 and 11); `examples/raptor-engine/build.mjs` has every recipe in working form. The full rules are in `craft-round-pipes.md` (turned parts, parts on a round body, pipe layout and waypoints, contacts) and `craft-clearance-shading.md` (clearance and crossings, shading and textures, harness routing). The rules that bind any such figure:

- **Think in meridians.** A turned part is its half-section `[s, r]`, turned with `G.solidOf`: radius jumps make machined steps, smooth knots (`[s, r, 1]`) shade smoothly (`smooth: "auto"`). A waisted body is never hulled; seams are `G.arcOf` arcs passed as `inner`, ending at the limb; a long body is cut into `bandsOf` bands to depth-sort against wrapping pipes, a ring splitting its band band–ring–band. An open end is a `ringBand` lip, filled void, bolt dots.
- **Seat fittings on the surface.** A flange's back face sits on the route end; a boss is at least as wide as its flange; a flat flange whose rim gap (sagitta) on a curved body exceeds about 0.15 sits on a saddle pad cut to the host, inside one host band, off the silhouette, owned by the host's assembly. An igniter plug carries one terminal. A valve sits on a straight leg, pipe gapped under it, actuator perpendicular. A volute wraps its housing tangentially.
- **Route pipes between real ports.** A few straight legs, filleted at about 2.6 × the pipe radius; every pipe ends on a port with a flange or a block with a terminal dot, with bands, bellows and valves where a real line has them. Use few sizes: main ducts r 5–8, feed lines r 2–4, sense lines r 0.9–1.5, cables r 0.5–0.65.
- **Choosing waypoints.** Big lines first, then feed, sense, cables, each routing round what is already there. Leave each port along its normal with room for flange and bend, follow structure (parallel legs, rings at fixed radius offset from the skin), stay on your side of the subject, prefer legs across the screen, leave straight room for fittings, never land a leg along a rod or post, cross once on straights at a clear angle, and gap the pipe wherever something wraps it.
- **Contacts are exact.** Flat face on flat face, tangent contact, or a rim landing on a round body; nothing is sunk into anything, because a sunk part is both in front of and behind its host and no painter's order can draw it. Branches leave from a tee or saddle, never bare skin; struts end in ball joints; everything is held, connected through contacts to the stand.
- **Prove clearance, don't eyeball it.** A pipe keeps about 1.5 radii between its centreline and anything but its own connection. Record a true shape for every item and route, settle with `A.settle(R, P)` over every rest state and explode frame, and run `node build.mjs --audit` to zero. An interlocked pair is a geometry bug; don't bias it away. Lines must not fold or pinch on screen; crossings are clear crossings of straights or visible gaps, never a bend or fitting on another line's outline.
- **Shade and texture smoothly.** Curved surfaces shade smoothly, never as facet steps; tone bands taper to zero width; shape and shading follow one monotone curve, analytic (`smooth: { slope }`) on any body larger than a fitting. Textures end on an edge or fade, along the axis too; a pipe texture comes from `tubePieces(…, { rings })`, never a dashed centreline; tube stripes run continuously through chunk joints.
- **Route cables like a harness.** Parallel lanes on a ring around the body, entered and left in order so no drop crosses another, climbing beside pipes rather than across open space, clamped at regular angles with the cable gapped through each clamp, and ending on a connector or plug, never on a clamp or in the air. Count what you draw: build the readout from the route list's length.

## 9. Exploded views

An exploded view earns its place when the parts are the explanation. Full rules in `craft-exploded-screens.md`; in short: choose the assemblies the real thing comes apart into (the Raptor has 11), not single solids, and move each along its real disassembly direction until its silhouette clears its neighbours. Every part keeps a home: bridging parts (actuators, cables) go with the assembly they stay attached to and still end on something of their own when apart (flange, coupling nut, connector shell; strut ball studs and saddle pads stay on their hosts), with ends that come off their mount marked `free` for the audit's `looseEnds`. Highlight and motion are separate: a part highlights with one group but rides its host's spring (`ride`/`data-ride`). Choose vectors and stagger so nothing passes through anything in any frame (`references/motion.md`); the audit replays the springs opening, closing and reversing halfway. List assemblies in the legend as numbered buttons (`01 Gimbal and thrust puck`…) that select, the same as hovering.

## 10. Screens and things on faces

A screen, dial face or display is drawn in the plane of the face it sits on (`examples/desk-computer/`); full rules in `craft-exploded-screens.md`. In short: `sideMatrix([0, y], 0, P, "left")` maps local `(x, −z)` onto the vertical face, and everything on the screen (glow, scanlines, mark, `<text>`, cursor) draws in those flat coordinates. A recess clips to its rounded outline in the same plane with inner side quads shaded by facing (outline `lo` on the face, `faint` at the back); motion on the face is a transform in face coordinates (the CRT power-off scales the picture about its centre to a line, then a dot). Text the machine displays is part of the object, not a label: keep it in the screen's own type, cap height about 0.55 of the window height, widest string (`8.88`) fitting with a margin of about a tenth of the height, clipped to the window. Content seen through an opening sits behind the face: draw the opening's inner walls and clip the content to the opening as well as its own plane, or a bare strip reads as a hole drawn on the surface (shader: `webgl.md`, section 5).

## 11. Shaders

Fire, exhaust, water, caustics, real lamp light and steam can't be drawn with lines: they go in a WebGL layer *inside* the drawing, in world space and the same camera, between a back SVG and a front SVG. `references/webgl.md` has the layer stack, the camera contract, the craft rules (nothing pops, no hard cut-offs, tonemap and dither, blending per theme) and how to verify them. Everything here still applies to the SVG around the effect. Its section 8 covers the shipping light theme: inks solved from the colour the paper should show, ink that grows with the light, a dark physical ground for every glow, recipes for hot metal, glass, sparks, flame, steam, plasma and Cherenkov light, and a matching no-WebGL fallback.

## Detail Files

Open each with `muse.read` on its path under `~/workspace/custom-skills/anatomy/references/`.

- `craft-parts.md` — section 3 in full: parts vocabulary with copyable recipes. Open when building a figure's parts.
- `craft-round-pipes.md` — section 8, first half: turned parts, parts on a round body, pipe layout, choosing waypoints, contacts. Open for engines, pumps, valves, lamps and instruments, or before routing any pipe.
- `craft-clearance-shading.md` — section 8, second half: clearance and crossings audit, shading and textures on curved surfaces, harness routing. Open when proving a dense or piped figure, shading a curved body, or routing cables.
- `craft-exploded-screens.md` — sections 9 and 10 in full: exploded views and screens/things on faces. Open when building an exploded view or drawing a screen, dial or display.
