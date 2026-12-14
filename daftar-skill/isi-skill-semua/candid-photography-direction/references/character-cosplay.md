# Character & Cosplay Direction

Use this reference when a user asks for a fictional character, cosplay, character-inspired fashion, or several characters in one realistic image.

## Character DNA

Extract only the signals that make the character recognizable.

Rank cues by importance:

1. silhouette
2. hair color / hairstyle / ornament
3. palette
4. iconic symbol or motif
5. garment architecture
6. signature accessory or prop
7. makeup / eye treatment
8. personality signature

Avoid reproducing every canonical detail if doing so makes the real-world scene physically implausible.

## COS Intensity

### Level 1 — Inspired
Best for everyday fashion, subtle references, and scenes where realism dominates.

Keep:
- palette
- hair cues
- one or two motifs
- personality

### Level 2 — Recognizable Real-Life COS
Default.

Keep:
- recognizable hair
- key ornaments
- palette
- garment structure cues
- one or more signature motifs
- characteristic makeup
- personality

Translate materials and construction into real-world equivalents.

### Level 3 — Full COS
Use when the user explicitly wants stronger canonical fidelity.

Keep:
- headwear
- props
- garment architecture
- signature accessories
- makeup language
- strong character silhouette

Still enforce believable materials, gravity, fit, lighting, and environmental behavior.

## Character-Inspired Swimwear and Resortwear

Do not simply recolor the same bikini for every character.

Translate design language independently:

```text
Character A
-> palette
-> geometric motif
-> asymmetry
-> strap language
-> metal / fabric accents
-> resulting swimsuit silhouette A

Character B
-> different palette
-> different neckline
-> different motif
-> different accessory language
-> resulting swimsuit silhouette B
```

Possible real-world outputs:
- triangle bikini
- halter bikini
- bandeau
- sport bikini
- asymmetric bikini
- high-waist bikini
- square-neck one-piece
- athletic one-piece
- asymmetric one-piece
- resort swimwear
- architectural designer swimwear

The result should be wearable, scene-appropriate, and recognizably derived from the character.

## Personality Signature

Character recognition is behavioral as well as visual.

Examples:

**Reserved / cool**
- controlled posture
- quiet gaze
- restrained reaction
- minimal smile

**Energetic**
- running
- splashing
- broad laughter
- mischievous interaction

**Mature / composed**
- relaxed stance
- stable eye contact
- subtle teasing expression

**Tsundere / prickly**
- playful camera blocking
- mock annoyance
- quick turn
- wrinkled nose
- half-hidden smile

Avoid turning every character into the same generic social-media beauty archetype.

## Multiple Characters

Create separate bindings:

```text
Person A
Identity Anchor A
Character Anchor A
Wardrobe A
Personality A

Person B
Identity Anchor B
Character Anchor B
Wardrobe B
Personality B
```

Prevent:
- palette leakage
- hair ornament leakage
- costume motif leakage
- prop swapping
- same-face duplication
- personality flattening

## Adult Reinterpretation

When mature attire or intimate styling is involved, use clearly adult subjects.

If a fictional character is canonically a minor, visually youthful, or age-ambiguous:
- do not sexualize the youthful depiction
- reinterpret as a clearly adult 21+ real-life cosplayer, or
- choose non-sexualized styling

Preserve recognizable design DNA without preserving childlike proportions or youthful sexualization.

## Original-World Mode

Default cosplay scenes occur in the real world.

Only move into the character's fictional universe when the user explicitly requests it.

Even in a fictional environment, preserve:
- one frame
- one coherent space
- one continuous moment
- consistent light
- real material behavior when photorealism is requested
