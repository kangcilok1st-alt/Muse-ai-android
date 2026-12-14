# Candid Photography Examples

These examples demonstrate direction logic. They are not fixed templates.

See the [eight-image gallery in the README](../README.md#visual-examples) for visual examples of the candid photography style. The briefs below illustrate the workflow; they are not generation records for the gallery images.

## Example 1 — Loose Summer Portrait

### User Request

```text
A natural summer photo of an adult woman at a pool. Make it feel real, not like an ad.
```

### Directed Brief

```text
One standalone photograph. One clearly adult woman at a small hotel pool in late afternoon. She has just climbed one step out of the water and turns back mid-laugh after hearing the photographer say something. Close-friend POV from pool-edge height, 35mm-equivalent lens at conversational distance. Warm side-backlight, reflected blue pool light under the chin and arms, wet hair crossing one cheek, realistic water droplets, wet tile reflections. A used towel and cold drink sit loosely in the background. Slight off-center crop and mild autofocus softness. No commercial pose, no text, no collage.
```

Why it works: it replaces "natural" with an event, social relationship, physical camera position, and material behavior.

## Example 2 — Two Friends at the Sea

### User Request

```text
Two adult friends in swimwear at the beach, candid.
```

### Directed Brief

```text
One continuous beach-cove moment. Two clearly adult friends wear different realistic swimwear silhouettes. Friend A throws a small splash toward Friend B; B twists away laughing while stepping backward through ankle-deep water. A is midground, B is nearer the camera. 1990s compact-film rendering, 35mm-equivalent lens, chest-height close-friend POV. Bright afternoon sun with sea reflection, wet hair, suspended droplets, disturbed sand, sandals and one woven bag near the dry shoreline. Asymmetric composition; only B briefly glances toward the photographer. No lineup, no synchronized pose, no collage.
```

## Example 3 — Three-Person Friend POV

### User Request

```text
Three women hanging out at a rooftop pool. Feels like a phone photo from a friend.
```

### Directed Brief

```text
One standalone early-smartphone snapshot at golden hour. Three clearly adult friends occupy one rooftop-pool event. The nearest notices the camera and reaches toward the lens to block it; the second laughs behind her; the third sits at the pool edge and reacts to the same joke. Different swimsuit silhouettes and independent identities. 28mm-equivalent phone camera at seated height, casual crop, foreground hand slightly blurred, believable HDR and mild motion blur. Wet tile, sunscreen and a tote bag provide lived-in context. No staged group pose, no equal spacing, no duplicate faces.
```

## Example 4 — Identity Reference + Pose Reference

### User Request

```text
Use image A for the person's face and image B only for the pose. Put her at a seaside villa.
```

### Binding

```text
Reference A -> identity / face only
Reference B -> pose biomechanics only
Scene -> new seaside villa
Wardrobe -> new, user-requested wardrobe
Camera -> new
Lighting -> new
```

### Directed Brief

```text
Preserve the facial identity and stable proportions from Reference A. Extract only torso rotation, shoulder angle, weight distribution, arm direction, and head orientation from Reference B; do not copy B's person, clothing, background, or facial traits. Reinterpret the pose as a transitional motion at a seaside-villa terrace. Use natural late-afternoon light, 40mm-equivalent lens, eye-level camera, and a relaxed off-center crop.
```

## Example 5 — Real Person Reference + Character COS

### User Request

```text
Use this person's face, but make the result a recognizable real-life cosplay of Character X at a resort.
```

### Binding

```text
Reference person -> Identity Anchor A
Character X -> Character Anchor X
Identity A + Character X -> Person A
Scene -> real-world resort
```

### Directed Brief

```text
Keep the referenced person's facial identity. Translate Character X's most recognizable hair silhouette, palette, signature ornament, garment geometry, and personality into a high-quality real-world cosplay. Use physically believable wig fibers or hair, makeup, cloth, accessories, and scene lighting. Do not replace the reference face with a generic character face. Resort setting, one continuous candid event, one image.
```

## Example 6 — Character-Inspired Swimwear

### User Request

```text
Adult real-life cosplay of two game characters at a pool, but in swimwear.
```

### Directed Brief

```text
Two clearly adult 21+ real-life cosplayers, one continuous poolside event. Bind Character A only to Person A and Character B only to Person B. Translate each character independently into scene-appropriate swimwear: A inherits A's palette, asymmetry, motif, and accessory language; B receives a different silhouette derived from B's palette, neckline language, and signature symbol. Do not use the same swimsuit with color swaps. Preserve recognizable adult cosplay hair and personality. Have A splash B while B reaches for a towel, both reacting to the same moment. 35mm film, 35mm lens, pool-edge friend POV, warm afternoon backlight. No character-attribute leakage, no lineup, no collage.
```

## Example 7 — Prompt-Only Mode

### User Request

```text
Don't generate it. Just write the production prompt.
```

### Behavior

Return the assembled direction only. Do not invoke an image-generation tool.

## Example 8 — Several Images

### User Request

```text
Give me four random examples in this style.
```

### Behavior

Generate four independent images, not a four-panel grid.

Vary meaningful dimensions:

```text
Image 1 -> one subject / hotel pool / 35mm film / turn-back moment
Image 2 -> two subjects / beach cove / 90s compact / splash event
Image 3 -> three subjects / rooftop pool / early smartphone / camera-blocking event
Image 4 -> one subject / outdoor shower / CCD compact / offers a drink
```

Keep each output as one frame, one place, and one moment.
