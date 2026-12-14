# Making a Lemo-Opuscar style your own

Detail for the summary in `README.md`. The steps the agent follows are in `MY-STYLES.md`.

Your own brand colours, logo, characters, the tone of your channel: change a library style into one that's only yours, or make one from a blank page that the library doesn't have. It's the same process I use to add a new style to the library.

Example: the library style **Swiss Motion Graphics** (a flat grid, one signal colour, every move on the beat; [film](https://github.com/lemomo-ai/lemo-opuscar/releases/download/films/swiss-motion.mp4), still `docs/my-style-before.jpg`) became the personal style **Material Grid** (the Swiss grid, beat and type kept, the shapes made of clay, plastic, felt, glass and chrome: from above it reads as a poster, one tilt and it's a table of objects; [31 s demo film](https://github.com/lemomo-ai/lemo-opuscar/releases/download/films/my-style-material-grid.mp4), still `docs/my-style-after.jpg`).

Pick it after starting the skill, or say it in one line:

> I want to change the **Ukiyo-e** style into my own version.

> Start from a blank page: a chalk-on-blackboard style, warm and slow.

To change a library style, it lists every style with the gallery link and you type the one to change. From a blank page, describe the look in your own words, or share a picture or a film you like; Claude picks the closest library style as the technique base, tells you why, and you agree or pick another. Then five steps:

1. **Plan it one question at a time.** What it's for (kinds of film; the platform, as vertical feeds want 1080×1920 or 1080×1440; brand colours, logo, fonts or recurring characters), what to change and which way, and last, a name. A library style is first sorted into **safe to change** (palette, type, pace, sound, signature moves), **changes its character** (materials and rendering, the colour logic, camera grammar) and **can't change** (the style's essence: change that and it's a different style). Each question has a few options, the recommended one first with the reason. Vague is fine: "more premium" or "livelier" becomes concrete changes to pick from. Choose "free conversation" to just talk it through, or say "you decide" at any point. At most five changes a round when changing a library style; everything is drawn in code, no image generation.
2. **Review the summary**: each part before, after and what it costs. Nothing is written until you agree.
3. **See one style frame first**, drawn with the real code; when you changed a library style, the original is rendered too, side by side: original left, yours right. If it still isn't right after two rounds, it says so and suggests a closer base.
4. **A 15–30 second demo film**, every change on screen, with music and sound effects. It checks the film and fixes it once before handing it over.
5. **Keep it when you're happy**: keep it as my style, another round, or not now. Until you say yes, everything stays in that project's folder.

A kept style lives in `~/lemo-my-styles/<name>/`, shaped like a library style (the style prompt, what changed, the demo film and its source), so later films can reuse the techniques. Name it like any other style: *"Make a 30-second film in my **Night Ukiyo-e** style about…"*; when you pick a style, your own are listed first. Library updates and reinstalling never touch them; when the base style is updated later, Claude mentions it once and asks whether to bring the useful fixes into your copy. The steps Claude follows are in [`MY-STYLES.md`](MY-STYLES.md).
