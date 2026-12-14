# FLUX Best Practices

Version 1.0.0, Black Forest Labs, January 2026. Guidance for AI agents and LLMs prompting BFL FLUX image models (FLUX.2 and FLUX.1): text-to-image, image-to-image editing, JSON structured prompting, hex colour, typography, and multi-reference editing. Long-form examples for each topic live in the `rules/` detail files listed at the end; this document holds the rules themselves.

## Core Principles

**FLUX does not support negative prompts.** Describe what you want, never what you don't want — naming an unwanted element makes the model focus on it. Write "a portrait of a woman with natural skin, clear face, bare head, visible eyes", not "no glasses, no hat, no makeup". For any unwanted element, ask what would be there instead and describe that (see Positive Alternatives below).

**Prompt structure:** `[Subject] + [Action/Pose] + [Style/Medium] + [Context/Setting] + [Lighting] + [Technical]`. Expanded: main subject, attributes (details, clothing), action/pose, environment, style/medium, lighting, composition/framing, technical (camera, lens, film stock).

- **Be specific.** "A cat sitting" gives generic results; "a fluffy orange tabby cat with bright green eyes sitting regally on a vintage velvet armchair, afternoon sunlight streaming through lace curtains, warm golden hour lighting, shallow depth of field, shot on medium format film" does not.
- **Write descriptive prose, not keyword lists.** "woman, portrait, beautiful, blonde, studio, 8k" underperforms a sentence describing the portrait, its lighting, and its skin texture.
- **Always specify lighting** — it has the single greatest impact on image quality.
- **Front-load what matters.** FLUX prioritises elements earlier in the prompt: "A knight in shining armor stands in a forest, soft dappled lighting filtering through the canopy", not the forest first.
- **Length:** 30–80 words is the sweet spot (FLUX handles up to 512 tokens). Too short lacks direction; too long becomes unfocused.
- **Iterate one element at a time:** core subject and action → style and medium → lighting and atmosphere → technical details → refine from results.

Lighting vocabulary: natural (golden hour warm/soft/directional, blue hour cool/ambient, overcast soft/diffused, harsh midday high contrast, dappled forest light); studio (softbox even, rim light for edge separation, butterfly for beauty, Rembrandt dramatic, split and loop for portraits); atmospheric (volumetric fog, god rays, neon glow, candlelight, practical visible sources); mood (dramatic shadows/noir, high key bright and airy, low key moody, chiaroscuro painterly).

## Model Selection

All FLUX.2 models natively support both text-to-image and image-to-image editing via reference images; prefer FLUX.2 over FLUX.1 Kontext for editing. The one FLUX.1 specialty still worth reaching for is Fill (inpainting).

| Priority | Model | Notes |
|---|---|---|
| Speed / ideation / previews | FLUX.2 [klein] 4B or 9B | Sub-second; 4B fastest with moderate quality, 9B very fast with better quality; up to 4 reference images; **no prompt upsampling**, so be descriptive yourself |
| Quality / hero images | FLUX.2 [max] | Highest detail and coherence, strongest prompt following, grounding search for real-time/current-events imagery; slowest and priciest; up to 8 references via API, 10 in playground |
| Balance / production | FLUX.2 [pro] | High quality at medium speed, prompt upsampling, good for batch and template pipelines; up to 8 references |
| Typography / posters / UI | FLUX.2 [flex] | Best text rendering, multiple text elements, medium speed; adjustable steps (1–50) and guidance (1.5–10); up to 8 references |
| Local / free | FLUX.2 [dev] | Open weights on Hugging Face, ~13 GB VRAM recommended, free for non-commercial use (check licence before commercial use); undistilled base variants for fine-tuning |
| Inpainting / object removal | FLUX.1 Fill [pro] | Clean removal, texture-aware background completion, replacing specific regions, cleaning artifacts, seamless blending |
| Legacy editing | FLUX.1 Kontext [pro]/[max] | Context-aware editing, preserves unedited regions; Max takes up to 10 references but only 6 concurrent requests (FLUX.2 allows 24) |

Character-consistent series → [max] or [pro]; photo retouching and style transfer → [klein]/[pro]/[max] with references. Multi-model pipelines: generate the base in [max], add text in a [flex] pass; create a character reference in [max], vary it with [max]/[pro] references, iterate quickly in [klein]; bulk product shots in [pro], colour/angle variations from references, promotional text in [flex].

Pricing snapshot (January 2026; verify current rates at bfl.ai/pricing before quoting costs): 1 credit = $0.01, FLUX.2 priced per megapixel as `(firstMP + (outputMP-1) × mpPrice) + (inputMP × mpPrice)` cents. At 1 MP, text-to-image / image-to-image: [klein] 4B $0.014/$0.015, [klein] 9B $0.015/$0.017, [pro] $0.03/$0.045, [max] $0.07/$0.10, [flex] $0.06/$0.12, [dev] free locally. FLUX.1 per image: Kontext [pro] $0.04, Kontext [max] $0.08, FLUX1.1 [pro] $0.04, FLUX1.1 [pro] Ultra and Raw $0.06, Fill [pro] $0.05, FLUX.1 [pro] $0.05.

Per-model prompting: [klein] responds best to narrative prose (40–70 words, write like a novelist, emphasise lighting). [max] excels with technical plus descriptive detail — camera and lens specifications, film stock or sensor character, aperture and focal length; phrase grounding requests as e.g. "news photo of [recent event]". [pro] and [dev] take standard detailed prompts.

FLUX.1 notes: FLUX1.1 [pro] is fast, reliable text-to-image with strong prompt adherence. Kontext editing works with simple direct instructions, but be explicit about what must not change, start with simple edits and build complexity, and specify style preservation and text placement. Fill prompting describes what should fill the masked area, with surrounding context, texture continuation, and consistent lighting.

## Text-to-Image

Describe the subject with concrete attributes (a professor's silver hair, round spectacles, tweed jacket with leather elbow patches; a snow leopard's blue-grey eyes and snow-dusted fur; a Leica M3's worn brass edges and patina), then style, setting, lighting, and technical detail.

- **Style terms:** e.g. "80s film photography, film grain, warm color cast, soft focus, nostalgic"; "anime style, large expressive eyes, clean linework, cel shading, vibrant palette".
- **Cameras:** Hasselblad X2D (medium format detail), Canon 5D Mark IV (professional DSLR), Leica M10 (rangefinder tonality), iPhone 15 Pro (computational look).
- **Lenses:** 85mm f/1.4 classic portrait with creamy bokeh; 24mm f/2.8 wide/environmental; 50mm f/1.2 natural perspective; 135mm f/2 compressed background; macro for extreme close-up; tilt-shift for miniature or architectural correction.
- **Settings:** f/1.4 extremely shallow depth of field, f/2.8 moderate blur, f/8 sharp throughout, f/16 maximum sharpness; ISO 100 clean, ISO 3200 visible grain.
- **Framing:** extreme close-up, close-up (head and shoulders), medium shot (waist up), full shot, wide shot, establishing shot.
- **Angles:** eye level natural, low angle powerful, high angle diminished, Dutch angle tension, bird's eye pattern/layout, worm's eye dramatic upward.
- **Composition:** rule of thirds, centred symmetry, leading lines, frame within frame, negative space.

## Image-to-Image Editing

Provide the source image as a reference and describe the desired change; the model preserves context while applying the edit. Pass image URLs directly to `input_image` when available — the API fetches them, and URLs are preferred over base64.

- Use direct, single-change instructions: "Add snow to the ground", "Age the person to appear 20 years older", "Swap the coffee mug for an ornate teacup with floral pattern".
- State explicitly what to preserve: "Transform the daytime photo to nighttime, maintaining the exact composition, colors of the subject's outfit, and lighting direction"; "Add rain effects while preserving the painting's impressionist brushwork and color palette".
- Text edits name the exact wording and placement: a wooden sign with hand-painted text "Welcome Home" above the door; update poster text to "SUMMER SALE 2025" maintaining the design.
- Break dramatic transformations into sequential edits (furniture style → add fireplace → candlelit lighting → vintage sepia) instead of one overloaded instruction.
- Avoid vagueness: not "make it look better" but "increase contrast, add warm color grading, sharpen details"; not "change the background" but "replace the office background with a tropical beach at sunset, maintaining the subject's exact position and lighting direction"; not "make it nighttime" but "transform to nighttime while maintaining the photorealistic style, add appropriate artificial lighting sources".

Reference existing elements by name when asking for a change, so the model knows what the instruction applies to.

## JSON Structured Prompting

Use JSON structure for complex scenes: multiple characters with distinct attributes, precise spatial positioning, reproducible template-based or programmatic generation with variable substitution. Keep scene, subjects, style, and technical concerns separate; give interacting subjects IDs; define explicit spatial relationships (layout, focal point, foreground/midground/background depth layers with per-layer focus); use consistent terminology; specify everything rather than assuming; version templates for reproducibility. Flatten the JSON into flowing prose for the actual prompt sent to the model.

## Colour Specification

FLUX supports hex codes (`#RRGGBB`) for brand-accurate colour. Three rules: always pair the hex with a colour name ("#FF6B6B (coral pink)", never the code alone); bind each colour to a specific object ("smartphone with a #1DA1F2 (Twitter blue) case on a #14171A (near black) matte surface"); limit the palette to 3–5 colours. Specify gradients by start and end colours, and name the scheme when useful: complementary (blue dominant, orange accents), analogous (adjacent hues), triadic (evenly spaced), monochromatic (one hue, varied).

Troubleshooting: inaccurate colour → add the name, name the object, use fewer colours. Colour bleeding → delineate which object gets which colour, spatially if needed ("the LEFT chair in #…"). Muddy colours → check the hex, choose lighting that won't shift colour, add "maintaining exact color #XXXXXX". Common brand hex values are in the detail file; verify against current brand guidelines before relying on them.

## Typography and Text

Use FLUX.2 [flex] when text must be readable. Always quote the exact text (`"HELLO WORLD"`, not HELLO WORLD), specify font style (bold sans-serif, elegant cursive script, classic serif, monospace terminal, decorative display), describe the size hierarchy (large headline above smaller subtext), indicate placement (centred in the window, above the doorway, bottom right corner), and front-load the text description early in the prompt. Name fonts specifically — "bold geometric sans-serif similar to Futura", not "a nice font". Effects worth naming: neon tubes with glow and reflection, three-dimensional metallic letters, embossed into leather, outline-only stroke, gradient fill between two hex colours; layouts: centred, left-aligned, text on a circular path, overlay in the lower third with shadow.

[flex] settings: higher steps (30–50) give better text, lower (10–20) are faster; higher guidance (6–10) follows the prompt strictly, lower (1.5–4) is more creative. Clean typography: steps=50, guidance=7. Artistic text: steps=30, guidance=4.

Troubleshooting: misspellings → keep text short (1–4 common words work best) and repeat the exact text in the prompt. Illegible text → larger size, simpler sans-serif, high contrast, [flex]. Text missing → front-load it, quote it, specify placement, reduce other prompt complexity.

## Multi-Reference Editing

Pass references as `input_image`, `input_image_2`, etc., preferring URLs over base64. Describe relationships in natural language and index explicitly for precision: "The person from image 1 is sitting at the cafe table from image 2, wearing the outfit from image 3, with the warm lighting style of image 4". Uses: character consistency across scenes, style/colour-grading transfer, pose guidance, object composition (product from image 1 on the table from image 2 in the lighting of image 3), background replacement keeping the subject exact, two- or group-character scenes arranged left to right, selective attribute transfer (face from 1, hairstyle from 2, outfit from 3, pose from 4), and collage inputs as layout guidance.

Best practices: give each image a clear role (identity, pose, style, environment); use high-quality, clear, well-lit references without heavy filtering; state lighting consistency across combined elements ("main light source from the upper left"); mind the resolution budget — on [pro] API the total is 9 MP for input plus output, so a 1 MP output leaves room for up to 8 references; spell out exactly how elements relate rather than assuming.

Troubleshooting: elements not transferring → be more specific with "from image N" indexing and reduce reference count and complexity. Inconsistent blending → specify lighting consistency, describe how elements interact, add a style reference to unify. Identity drift → emphasise key identifying features, use "maintaining exact likeness", provide multiple angles of the same subject.

## Positive Alternatives to Negative Prompts

| Instead of | Use |
|---|---|
| no people / no crowds | empty, deserted, solitary, abandoned / quiet, peaceful, secluded, private |
| no makeup, blemishes, wrinkles | natural clear skin, bare face, fresh-faced, healthy glow, youthful |
| no glasses / hat / jewellery | visible eyes, unobstructed gaze / bare head, visible hair / minimal, unadorned |
| no colour / not colourful / no bright colours | monochrome, black and white / muted, desaturated / neutral earth tones, soft pastels |
| no text / watermark / logos | clean unmarked surfaces, pristine, unbranded, logo-free |
| not modern / no CGI / not cartoonish | traditional, classical, vintage / photorealistic, authentic, organic / realistic, lifelike |
| no blur / noise / artifacts | sharp focus, tack-sharp / clean image, low ISO / pristine, flawless |
| no cars / buildings / furniture | pedestrian walking street / open landscape, wilderness / empty minimalist room |
| no rain, clouds, dark | clear blue sky, dry sunny day, bright, well-lit, daylight |
| no distractions, clutter | clean minimal composition, solid background, isolated subject, organised |

Example rewrite: "Portrait of a woman, no glasses, no makeup, no wrinkles, no bright colors, no distracting background, no harsh lighting" becomes "Portrait of a youthful woman with clear natural skin and visible bright eyes, fresh-faced with a healthy glow, wearing muted earth tones against a soft blurred neutral background, gentle diffused lighting creating soft shadows".

## References

- https://docs.bfl.ai
- https://bfl.ai (pricing calculator at bfl.ai/pricing)

## Detail Files

Long-form guidance with full example prompts for each topic, in `rules/` beside this file. Open the matching file with `muse.read` when a task needs worked examples beyond the rules above.

- `rules/core-principles.md` — universal prompting principles with wrong/correct examples; open for prompt-structure or lighting detail.
- `rules/model-selection-guide.md` — speed, quality, and cost comparisons, use-case picks, pipelines, rate limits; open when choosing or justifying a model, or for exact pricing.
- `rules/flux2-models.md` — [klein], [max], [pro], [flex], [dev] characteristics and per-model example prompts; open when writing for a specific FLUX.2 variant.
- `rules/flux1-models.md` — FLUX1.1 [pro], Kontext, Kontext Max, and Fill prompting; open only when a legacy FLUX.1 model is actually in use.
- `rules/t2i-prompting.md` — subject, style, lighting, camera, lens, framing, and composition vocabularies with full example prompts; open when drafting a text-to-image prompt.
- `rules/i2i-prompting.md` — edit instruction patterns, preservation phrasing, sequential-edit approach; open when editing an existing image.
- `rules/json-structured-prompting.md` — JSON scene/composition schemas and template patterns; open for multi-element or programmatic generation.
- `rules/hex-color-prompting.md` — hex colour examples by domain, colour schemes, common brand hex values, troubleshooting; open for brand-accurate colour work.
- `rules/typography-text.md` — font-style and text-effect vocabulary, poster/cover/signage examples, [flex] settings; open whenever rendered text matters.
- `rules/multi-reference-editing.md` — reference-role patterns, composition examples, resolution budgeting, troubleshooting; open when combining two or more reference images.
- `rules/negative-prompt-alternatives.md` — full positive-alternative tables by category with before/after rewrites; open when converting a negative-heavy prompt.
- `rules/_sections.md` — section ordering and impact levels for the rule files; open only when reorganising the skill itself.
