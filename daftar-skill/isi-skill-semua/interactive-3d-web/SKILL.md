---
name: interactive-3d-web
description: "Real interactive 3D web UI — WebGL/WebGPU, Three.js, React Three Fiber, GLSL shaders, physics, and the production 3D stack. NOT CSS 3D transforms (see Halo3D for that)."
version: 1.0.0
author: Hermes Agent
license: MIT
platforms: [linux, macos, windows]
metadata:
  hermes:
    tags: [3D, webgl, webgpu, threejs, r3f, shaders, glsl, UI, interactive]
    related_skills: [halo3d, p5js]
---

# Interactive 3D Web UI — The Real Stack

This skill covers GPU-rendered, physically-lit, shader-driven 3D running in a browser at 60fps. Distinct from Halo3D (CSS 3D transforms only — cards, toggles, buttons) and p5.js (creative coding/2D/WebGL sketches).

## When to Use

Load this skill when the user asks for:
- "3D website" / "interactive 3D" / "WebGL scene" / "3D product configurator"
- Three.js, React Three Fiber (R3F), Babylon.js questions
- GLSL shaders for web
- Physics in 3D browser scenes
- 3D hero sections, scroll-driven 3D, 3D portfolios
- WebGPU vs WebGL decision-making
- Any reference to building "real" 3D (not CSS-only)

Do NOT load this for CSS transform effects, Halo3D components, or Excalidraw diagrams — those are separate skills.

## The Stack — What Each Tool Actually Does

| Layer | Tool | Role |
|-------|------|------|
| GPU substrate | WebGL 2 | Universal browser baseline since 2022. Don't write raw WebGL. |
| Next-gen GPU | WebGPU | Shipped in Chrome/Firefox/Safari/Edge as of Nov 2025. Compute shaders, better perf. WebGL still the safe fallback. |
| 3D engine | Three.js v170+ | Scene graph, cameras, lights, materials, geometries, render loop. The standard. |
| React bridge | React Three Fiber (R3F) | Declarative Three.js as React components. Hooks, state-driven, efficient re-renders. |
| R3F helpers | Drei | Prebuilt: OrbitControls, Environment, Html overlays, Text, shadows, Float, etc. |
| Scroll animation | GSAP + ScrollTrigger | Map scroll position → camera/object animation. The glue between DOM scroll and 3D scene. |
| Custom materials | GLSL shaders | Vertex + fragment shaders running on GPU. Signature looks: fluid gradients, iridescence, metaballs, wave deformations. |
| Physics | Rapier.js | Rust → WASM. Fast, actively maintained, best docs. First choice for new projects. |
| Physics (alt) | Cannon.js | Classic, widely used (Bruno Simon's portfolio). Less maintained. |

## What NOT to Use

- **Zdog** — pseudo-3D (Canvas/SVG). Flat stylised illustrations, not real 3D.
- **Vanta.js** — animated backgrounds only. Not interactive 3D UI.
- **Spline** — no-code browser tool. Fast for designers embedding 3D, but less flexible and slower than hand-coded Three.js. Use for rapid prototyping or when the user says "Spline."
- **Dora AI** — alpha-stage text-to-3D-website. Experimental. Do NOT use for client projects.

## Production Examples (what to study)

- **Apple product pages** — PBR on product models, custom GLSL material shaders, scroll-driven camera, baked lightmaps. 3D invisible as technology.
- **Bruno Simon (brunosimon.io)** — Physics-based portfolio (drive a toy car). Cannon.js + Three.js. Also runs threejs-journey.com (best learning resource for Three.js).
- **Stripe gradients** — WebGL fragment shaders on 2D planes. Simplex noise color displacement. Depth through light, not geometry.
- **Nike shoe configurators** — Real-time 3D color/material swaps. PBR mesh maps (diffuse, normal, roughness, metalness) authored in Blender/Substance Painter.

## Canonical Patterns

### "Build a 3D scene"

Start with a single self-contained HTML file using Three.js from CDN (no build step):

```html
<!DOCTYPE html>
<html>
<head>
  <style>body { margin: 0; overflow: hidden; background: #0A0B0F; }</style>
</head>
<body>
  <script type="importmap">
    { "imports": { "three": "https://unpkg.com/three@0.170/build/three.module.js" } }
  </script>
  <script type="module">
    import * as THREE from 'three';
    // scene, camera, renderer, geometry, material, mesh, animate loop
  </script>
</body>
</html>
```

For React projects, use R3F + Drei:

```jsx
import { Canvas } from '@react-three/fiber';
import { OrbitControls, Environment } from '@react-three/drei';

<Canvas camera={{ position: [0, 0, 5], fov: 45 }}>
  <ambientLight intensity={0.5} />
  <directionalLight position={[10, 10, 5]} intensity={1} />
  <mesh><boxGeometry /><meshStandardMaterial color="#5B6BFF" /></mesh>
  <OrbitControls />
  <Environment preset="city" />
</Canvas>
```

### "Add scroll-driven 3D animation"

Three.js side: track scroll position, update camera/object properties in the render loop.
GSAP approach: `ScrollTrigger.create({ trigger, scrub: true, onUpdate: (p) => { object.rotation.y = p * Math.PI * 2; } })`.

### "Custom shader material"

Use Three.js `ShaderMaterial` with vertex + fragment GLSL. For R3F, use `shaderMaterial` from Drei. Fragment shaders run per-pixel and produce the visual output; vertex shaders transform geometry.

Key GLSL built-ins:
- `gl_FragColor` — output color
- `gl_Position` — vertex position (set in vertex shader)
- `vUv` — texture coordinates
- `uTime` — elapsed seconds (uniform, animate with it)

### "Add physics"

Use Rapier.js (Rust/WASM). Three.js manages rendering; Rapier manages the physics world (rigid bodies, colliders, forces). Sync transforms from physics → Three.js meshes each frame.

## Pitfalls

- **Performance on mobile** — unoptimized scenes destroy Core Web Vitals. Use instanced rendering, baked lightmaps, low-poly LODs, and limit draw calls. Test on a mid-range Android phone.
- **Don't use Spline for custom interactivity** — Spline exports are an embeddable black-box runtime. If the user needs programmatic control (custom state, API-driven updates), hand-code with Three.js/R3F.
- **Don't write raw WebGL** — it's 10x the code for the same result. Three.js IS the abstraction.
- **WebGPU is still early for production** — use it for experiments, but ship on WebGL 2 for now. Three.js supports both backends.
- **Shader compilation errors are silent** — if a ShaderMaterial renders black, check the browser console for GLSL compile errors.
- **OrbitControls don't work with scroll-driven pages** — OrbitControls captures mouse events. For scroll-driven 3D, disable OrbitControls and drive camera entirely from scroll.

## Learning Path (linear, by difficulty)

1. Spline — ship a 3D embed in an hour, no code
2. Three.js basics — scene, camera, geometry, material, light, render loop
3. React Three Fiber — declarative 3D with React patterns
4. Drei helpers — OrbitControls, Environment, Html overlays
5. GSAP ScrollTrigger — tie scroll to 3D animation
6. GLSL shaders — vertex/fragment shaders for custom materials
7. Physics (Rapier.js) — collisions, forces, constraints
8. Custom PBR pipeline — model in Blender, bake in Substance Painter, render in Three.js

## Key Resources

- three.js examples: threejs.org/examples
- R3F docs: r3f.docs.pmnd.rs
- Drei: github.com/pmndrs/drei
- Bruno Simon's courses: threejs-journey.com
- Codrops Three.js tutorials: tympanus.net/codrops
- Rapier.js: rapier.rs/docs/user_guides/javascript/getting_started
- Spline: spline.design

For detailed tool comparison tables, showcase site lists, and no-code tool breakdowns, see `references/tool-comparison.md`.
