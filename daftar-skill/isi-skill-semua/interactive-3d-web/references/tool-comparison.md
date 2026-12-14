# 3D Web Tool Comparison — Reference

*Compiled 2026-06-02 from current web research. Re-verify before making library-choice claims.*

## JavaScript 3D Libraries

| Library | Stars | Best For | Render Target | Notes |
|---------|-------|----------|---------------|-------|
| Three.js | 103k+ | General 3D, games, viz, VR | WebGL/WebGPU | Most popular. Huge ecosystem. |
| React Three Fiber | 28k+ | React projects | WebGL (via Three.js) | Declarative React renderer for Three.js |
| Babylon.js | 23k+ | Full game engine features | WebGL/WebGPU | PBR, particles, VR, physics. Heavier than Three.js |
| A-Frame | 17k+ | VR experiences | WebGL (via Three.js) | HTML markup. Entity-component. |
| Cesium | 13k+ | 3D globes / geospatial | WebGL | Terrain, imagery, real-time datasets |
| Zdog | 10k+ | Flat stylised 3D illustrations | Canvas/SVG | Pseudo-3D. Not real 3D. |
| Vanta.js | 5k+ | Animated backgrounds | WebGL | Powered by Three.js / p5.js. Not interactive UI. |

## No-Code / Designer Tools

| Tool | Cost | Best For | Export Format |
|------|------|----------|---------------|
| Spline | Free → $45/mo | Freelancers, landing pages, Webflow users | WebGL embed (black-box runtime) |
| Dora AI | Free → $30/mo | Rapid prototyping, AI scaffolding | WebGL website |
| Vectary | Free → $29/mo | Team collaboration, simpler than Spline | WebGL, glTF |
| Womp | Free → $20/mo | Absolute beginners, pre-made assets | 3D scene |
| Unicorn Studio | Custom quote | Pro studios, Blender/C4D → web | Optimized WebGL |
| Webflow (+Spline) | $14–235/mo | Full brand sites with 3D embeds | Hosted site |

## Physics Engines for Web

| Engine | Status | Approach | Best For |
|--------|--------|----------|----------|
| Rapier.js | Actively maintained | Rust → WASM | New projects. Best docs. |
| Cannon.js | Maintenance mode | Pure JS | Legacy projects. Bruno Simon uses it. |
| Ammo.js | Slow updates | Bullet port (WASM) | Complex simulations needing full Bullet |
| Jolt | New (2024+) | Rust → WASM | Horizon Forbidden West physics. Emerging. |

## Showcase Sites (as of 2026)

- Apple product pages — PBR + custom GLSL + scroll-driven
- brunosimon.io — physics-based driving game portfolio
- Stripe homepage — fragment shaders on 2D planes
- Nike configurators — real-time 3D product customization
- awwwards.com/websites/3d/ — curated 3D site gallery
- lapa.ninja/category/3d-websites/ — 156+ 3D landing page examples
- onepagelove.com/tag/webgl — 45+ WebGL site reviews

## WebGPU Status (Nov 2025)

- Chrome: shipped
- Firefox: shipped
- Safari: shipped
- Edge: shipped
- Three.js: WebGPURenderer available, still experimental
- Recommendation: build on WebGL 2 for production, experiment with WebGPU for performance-critical scenes
