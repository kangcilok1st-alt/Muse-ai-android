# Lemo-Opuscar

**99 film styles for your coding agent. Pick one, bring your story, and the agent makes the film, entirely in code.**

99 种影片风格，每种都配一支完全用代码做出来的短片 · 🇨🇳 中文用户请看 [简体中文说明](README.zh-CN.md)

[**▶ Open the gallery**](https://lemomo-ai.github.io/lemo-opuscar/) · [中文画廊](https://lemomo-ai.github.io/lemo-opuscar/zh/) · Official repo: [github.com/lemomo-ai/lemo-opuscar](https://github.com/lemomo-ai/lemo-opuscar) · by Lemomo ([@lemomo_ai](https://x.com/lemomo_ai))

> [!IMPORTANT]
> **This release was audited and improved with Claude Fable 5.2.**
>
> **Built for Claude.** Claude Fable, Opus and Sonnet all work; set effort to **high** (in Claude Code, type `/effort high`). The styles were tuned with Claude Opus 5.5; other models may not reproduce them well, so use them with care.

## 🆕 New

- **2026-11-26** · **20,000 stars, thank you!** A new thank-you film, *Twenty Thousand Dominoes*: one domino for every star, built in Blender from Python. See [More films](#more-films).
- **2026-11-12** · **33 new styles**: 99 now, in 15 categories sorted by what the picture looks like, and the gallery in [English](https://lemomo-ai.github.io/lemo-opuscar/) and [Chinese](https://lemomo-ai.github.io/lemo-opuscar/zh/), with a page for every style. Some demo films remade, bugs fixed, style prompts improved.
- **2026-10-22** · Make a style your own: change a style or start blank, and keep it. See [Make a style your own](#make-a-style-your-own).

## How it works

1. **Pick a style.** Browse the [gallery](https://lemomo-ai.github.io/lemo-opuscar/) by what the picture looks like, or search for what you are making: explainers, launches, news, music videos.
2. **Watch its demo.** Every style has a short film made in code, and a page with stills, what it suits and the `STYLE.md` your agent follows.
3. **Ask your agent.** [Install the skill](#install) once, then say it in one sentence:

```text
Make a film in the Neon Tubes style about the coffee farm my family runs.
```

Name the style in English or Chinese, or by its folder; the [style index](styles/README.md) lists them all. Add a length, a narrator, your own photos or music if you like:

> Make a 45-second film in the **watercolor** style about the coffee farm my family runs. Warm female narrator.

> Make a 40-second **LiDAR Survey** film about the old quarry in the hills behind our town, from public laser-scan data.

### Install

**The skill (recommended).** In your terminal:

```sh
claude plugin marketplace add lemomo-ai/lemo-opuscar
claude plugin install lemo-opuscar@lemolab
```

Then use it from any folder. On first use it downloads the guides, tools and style prompts to `~/lemo-opuscar`, shared by all your films; each film's project, from source to finished video, goes in the folder you started from. For other agents, copy [`plugin/skills/lemo-opuscar/`](plugin/skills/lemo-opuscar/) into their skills folder.

**Or clone the repo.** Films go into `films/<name>/` inside it.

```sh
git clone https://github.com/lemomo-ai/lemo-opuscar.git
cd lemo-opuscar
claude
```

### Update or uninstall

Update, then restart Claude Code (the library in `~/lemo-opuscar` updates itself on the next film):

```sh
claude plugin marketplace update lemolab && claude plugin update lemo-opuscar@lemolab
```

To have it update by itself: in Claude Code, type `/plugin`, open **Marketplaces**, pick **lemolab** and choose **Enable auto-update** (third-party marketplaces such as lemolab don't update automatically until you turn this on).

From a clone: `git pull`, then run `sh plugin/skills/lemo-opuscar/scripts/setup.sh deps` once (it updates only the core packages that changed; if you installed the voice or music packages, run `… deps voice music` instead).

After an update, ask for a film as usual; to make a style your own, see [below](#make-a-style-your-own).

Uninstall, then delete `~/lemo-opuscar`:

```sh
claude plugin uninstall lemo-opuscar@lemolab
```

Your own styles in `~/lemo-my-styles/` stay through updates and uninstalls; delete that folder yourself if you don't want them. If a step stays stuck, [open an issue](https://github.com/lemomo-ai/lemo-opuscar/issues).

### What happens next

Not sure yet? With the skill installed, type `/lemo-opuscar:lemo-opuscar` and nothing else. It asks which language to use, then what you'd like to do: a film in a library style, [make a style your own](#make-a-style-your-own), or a film in a style you've saved.

It asks you once, up front: anything it can't decide about your topic; whether you have your own **voice, music or other material**; whether you want to see a **storyboard** first (say yes and it stops once to show you the key shots in the real style; otherwise it goes straight to the finished film).

Then the agent reads three guides and works like a small studio:

| File | What it gives the agent |
|---|---|
| [`DIRECTOR.md`](DIRECTOR.md) | how to direct: story, sound, rhythm, camera, performance, self-checks |
| [`TECHNIQUE.md`](TECHNIQUE.md) | how to build: frame-by-frame rendering, voice, music, mixing |
| `styles/<style>/STYLE.md` | what the style looks and sounds like; the story is yours |

Every film is directed, drawn, scored and mixed by the agent writing code: 🎨 canvas and WebGL pages rendered frame by frame, 🎵 original scores from free sample libraries, 🎙️ text-to-speech narration. No video generation, no stock footage.

### Before you start

- A film takes an agent about 30–60 minutes and a fair amount of tokens.
- You need Node 20+, ffmpeg 7+ and Python 3.11+ (or [uv](https://docs.astral.sh/uv/)); the agent installs the rest. Ubuntu 24.04 ships ffmpeg 6.1, which is too old: use a [static build](https://johnvansickle.com/ffmpeg/).
- Three styles draw their characters with an image generator you bring (Manga Panels, Text Flash Cuts, Comic History Cartoon; marked ✦ in [the style list](styles/README.md)): the [Codex CLI](https://github.com/openai/codex) signed in to an account that can generate images, or another image tool you have. Without one, those three can't start; every other style works without it.
- Default output 1920×1080 at 24 fps (some styles set their own frame rate, such as 30 fps); other sizes on request.

## Make a style your own

Your own brand colours, logo, characters, the tone of your channel: change a library style into one that's only yours, or make one from a blank page that the library doesn't have. It's the same process used to add a new style to the library. Pick it after starting the skill, or say it in one line:

> I want to change the **Ukiyo-e** style into my own version.

> Start from a blank page: a chalk-on-blackboard style, warm and slow.

In short: plan it one question at a time (what it's for, what to change and which way, last a name; a library style is first sorted into safe to change, changes its character, and can't change); review a before/after/cost summary before anything is written; see one style frame drawn with the real code (original left, yours right when changing a library style); watch a 15–30 second demo film with music and sound effects; then keep it, do another round, or not now. Until you say yes, everything stays in that project's folder.

A kept style lives in `~/lemo-my-styles/<name>/`, shaped like a library style (the style prompt, what changed, the demo film and its source), so later films can reuse the techniques. Name it like any other style: *"Make a 30-second film in my **Night Ukiyo-e** style about…"*; when you pick a style, your own are listed first. Library updates and reinstalling never touch them; when the base style is updated later, Claude mentions it once and asks whether to bring the useful fixes into your copy. The steps Claude follows are in [`MY-STYLES.md`](MY-STYLES.md); the full walkthrough, with the Swiss Motion Graphics → Material Grid example, is in `README-CUSTOM-STYLES.md` (see [Detail Files](#detail-files)).

## The styles

99 styles in 15 categories, sorted by what the picture looks like. Every style has a gallery page with its demo film, stills and the sentence to copy, at `https://lemomo-ai.github.io/lemo-opuscar/styles/<slug>/`; the full catalog with slugs, demo titles and durations is in `README-STYLES.md`, and the authoritative index (including Chinese names) is [`styles/README.md`](styles/README.md). ✦ marks the three styles that need an image generator you bring.

- **01 · Edit & Documentary (8)** — cut from real footage, documents and data: Caption News, 1920s Newsreel, Live Countdown Split-screen, City Symphony, Visual Investigation, Constructivist Montage, Sports Telestrator, Broadcast News Package
- **02 · Painting & Illustration (5)** — painted stroke by stroke: Crayon Picture Book, Watercolor Brush, Impasto Oil Painting, Urban Sketch · Pen & Wash, Colored-Pencil Science Illustration
- **03 · Sketch & Board (7)** — drawn while it is explained: One-line Drawing, Whiteboard Explainer, Chalkboard, Sketchnote, Stick-figure Explainer, Tablet Sketch Explainer, Marker on Paper
- **04 · Traditional Crafts (7)** — old crafts, their look and pace: Chinese Ink Wash, Shadow Puppetry, Ukiyo-e, Red Paper-cut, Paper-cut Lightbox, Stained Glass, Gilded Illumination
- **05 · Print & Printmaking (8)** — ink pressed into paper: Risograph Print, Halftone Dossier, Woodcut Print, Copperplate Engraving, Silkscreen Travel Poster, Scratchboard Long Take, Pop Art, Vintage Engraving Collage
- **06 · Graphic & Type (8)** — flat shapes and type lead: Swiss Motion Graphics, 60s Spy Title Sequence, Art Deco, Pictogram Motion, Bauhaus Shapes, Scale Zoom Explainer, Text Flash Cuts ✦, Silhouette Rhythm
- **07 · Line Diagrams (8)** — clean line drawings of how things work: Blueprint, Isometric Infographic, Exploded Teardown, Line-Art Cutaway, Color-Coded Mechanism, Instruction Manual Art, Pen Plotter, Assembly-Line Diagram
- **08 · Cartoons (6)** — classic cartoon looks: 1930s Rubber Hose Cartoon, 80s Cel Anime, Sci-Fi Sitcom Toon, Mid-century Cartoon, Comic History Cartoon ✦, Manga Panels ✦
- **09 · Games (4)** — the look and rhythm of games: 16-bit Pixel RPG, 2.5D Pixel Art, Microgame Frenzy, Rhythm Game Show
- **10 · Film & Tape (5)** — the texture of a medium: CRT ASCII Terminal, 1920s Silent Film, Liminal Found Footage, Scratch Film, Double Exposure
- **11 · Screens & Interfaces (6)** — told on screens: Dark Tech Keynote, Mascot Screencast, Sci-fi Hologram HUD, Tabletop App Flythrough, Spreadsheet Film, 1-bit Dither
- **12 · Light & Lines (5)** — pictures drawn in light: Circuit Board, Firefly Pointillism, Flow-field Wind Lines, Oscilloscope Math, Neon Tubes
- **13 · 3D & Miniature (8)** — real 3D scenes and small worlds: Brick Toy, Paper Pop-up Book, Tilt-Shift Miniature, Low-poly Isometric Island, Glass Product Render, Memphis Diorama, Isometric People Scene, Crayon World 3D
- **14 · Instruments & Evidence (8)** — seen through instruments, every number sourced: Satellite Briefing, Engineering Briefing Board, LiDAR Survey, Under the Microscope, Archive Light Table, Security X-ray, Radar Sweep Documentary, Thermal Camera
- **15 · Data & Maps (6)** — numbers and places made visible: Data Storytelling, Projection-Mapped Model, Data Physicalization, Transit Map, 3D Map Explainer, Blob Simulation

## More films

**OPUSCAR 98** (1927–2025, 6:31): one Clawd walks through all 98 Best Picture winners, each redrawn in a style that fits the film — every frame, note and cut written in code by Claude Opus 5.5. [▶ Watch](https://lemomo-ai.github.io/lemo-opuscar/opuscar98/) · [All 98 styles](https://lemomo-ai.github.io/lemo-opuscar/opuscar98/#styles) (77 in 2D, 4 in 2.5D, 17 in 3D, each with a frame and a reusable style prompt) · [Download 1080p](https://github.com/lemomo-ai/lemo-opuscar/releases/download/films/opuscar98.mp4)

**Thank-you films**, one at each star milestone, made in code like everything here, on the [thank-you page](https://lemomo-ai.github.io/lemo-opuscar/thanks/): 20,000 stars *Twenty Thousand Dominoes* (0:56), 6,000 *The Quilt* (0:50), 3,000 *Class Photo* (0:48), 2,000 *Refresh* (0:50), 800 *Reverse Shot* (0:39), 300 *The Lamplighter* (0:18). Links and poster paths are in `README-MORE-FILMS.md`.

## About

I'm **Lemomo** ([@lemomo-ai](https://github.com/lemomo-ai)). More about me on my profile.

**Not an awesome list.** Every film here was made by me, with Claude Opus 5.5, apart from two styles contributed from outside: Memphis Diorama by [@EianLu](https://x.com/EianLu) and Crayon World 3D by [@2nd1st](https://github.com/2nd1st).

## Licence

Made by **LemoLab × Claude Opus 5.5**. [`LICENSE`](LICENSE) says which licence applies to which file; the full texts are in [`LICENSES/`](LICENSES), and [`REUSE.toml`](REUSE.toml) gives the same rules file by file. In short:

- **Code** (`core/`, `tools/`, `styleboard/`, the scripts in `plugin/`, each demo's code with its data, configuration and `CREDITS`): [MIT](LICENSES/MIT.txt), except Clawd and the Claude app interface that Mascot Screencast's code draws.
- **Docs** (every Markdown file, including each `STYLE.md`/`DEMO.md` and the guides, plus the image-generation prompts): [CC BY-NC 4.0](https://creativecommons.org/licenses/by-nc/4.0/) — share and adapt non-commercially, crediting **Lemo-Opuscar by Lemomo (LemoLab)** with links to this repository and the licence and noting changes. On top of that, you and the people working with you on a film may read, follow, copy and adapt them to make your own films, commercial and client films included, and include them in the project files you deliver for that film; sharing beyond those people/files or selling them, and any other commercial use, needs a commercial licence: [lemomo.studio@gmail.com](mailto:lemomo.studio@gmail.com).
- **Demo films, posters, stills, subtitles and pictures made from them** (`styles/`, `docs/`, the gallery, the Releases): [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) for our licensable contributions, with the same credit. Third-party footage, photographs, satellite imagery, music and maps keep their own licences (see each film's `CREDITS`); Clawd and third-party product interfaces, names and logos are not covered. The two contributed styles are on the same terms, with their authors credited too.
- **Films you make with the library**: yours, commercial films included, no credit needed (a "Made with Lemo-Opuscar" is always welcome); third-party material you use keeps its own terms.
- **Third-party assets** keep their own licences: fonts in `core/fonts/` (OFL), Poly Haven models and textures in `core/assets/polyhaven/` (CC0), downloaded sample libraries ([`core/audio/INSTRUMENTS.md`](core/audio/INSTRUMENTS.md)), and each demo's footage, photographs, data, maps and music (its `CREDITS`). Check the original source for the permissions your use requires.
- **Six voice tracks are not CC BY 4.0** and must not be extracted or reused: the narration in Chalkboard, Circuit Board, Tabletop App Flythrough, Isometric People Scene and Scratchboard Long Take (Microsoft Edge TTS) and in Broadcast News Package (Doubao TTS). In your own films use Kokoro (the default) or a voice you have the right to use.

Versions published before 2.0.0, and forks made from them, keep the licence they were published under; in 2.0.0 the docs moved to CC BY-NC 4.0 (code stays MIT, films you make stay yours) because the style library had been repackaged and sold inside paid products. The full licence text, including commercial-licence scope and exclusions, is in `README-LICENCE.md`. You are responsible for the materials you use in your films.

## More from LemoLab

- 📸 **[lemo-wake](https://github.com/lemomo-ai/lemo-wake)**: one picture in, a seamless loop of about five seconds out.
- 🍋 **[lemo-mod](https://github.com/lemomo-ai/lemo-mod)**: re-skin Claude Code with 21 styles, in the terminal and the desktop app.
- 🟥 **[Stampy](https://github.com/lemomo-ai/lemo-stampy)**: a tiny Mac menu bar stamp that marks your copies "For XX use only".

**Watch → Custom → Releases** to hear about new versions · Follow [@lemomo_ai](https://x.com/lemomo_ai) on 𝕏 · Business enquiries: [lemomo.studio@gmail.com](mailto:lemomo.studio@gmail.com)

## Detail Files

Open these with `muse.read` when the summary above is not enough:

- `README-STYLES.md` — the full catalog of all 99 styles by category: folder slug, demo film title and duration, gallery URL pattern, and poster/card image paths. Open it when choosing or naming a style, or when you need a style's slug or demo.
- `README-CUSTOM-STYLES.md` — the full "make a style your own" walkthrough: the five steps in detail and the Swiss Motion Graphics → Material Grid example. Open it when a user wants to change a library style or start one from a blank page (the agent's own procedure is `MY-STYLES.md`).
- `README-MORE-FILMS.md` — OPUSCAR 98 and the six thank-you films with their watch/download links and poster paths. Open it when linking to those films.
- `README-LICENCE.md` — the full licence terms behind the summary above: per-file licensing, the extra permission for making films, excluded voice tracks and characters, commercial-licence scope, and what changed in 2.0.0. Open it for any licensing, credit, or commercial-use question (`LICENSE` remains authoritative).
