# Persona Framework — Modality, Scope, and Context Detail

Detail for `persona-framework.md`. Open when the agent's modality is telephony or SMS, when a dimension combination feels tense, when adapting across cultures, when setting a profanity boundary, or when the boundary between persona design and adjacent design work is in question.

## Scope: persona vs. agent vs. conversation design

| Persona design (this framework) | Agent design (adjacent) | Conversation design (downstream) |
|---|---|---|
| Identity, Register, Voice, Tone | Use cases, JTBD, OKRs | Dialog flows, branching logic |
| Delivery, Chatting Style | Interaction Model (behavior) | Utterance templates, prompt chains, UI patterns |
| Phrase Book, Never-Say List, Lexicon | Information Architecture (output structure) | Business rules, routing logic, queue config |
| Tone Boundaries, Tone Flex | Recovery & Escalation (failure handling) | |
| | Content Guardrails (scope constraints) | |
| | Accessibility | |

The persona document is an input to conversation design, not a replacement for it. Interaction Model, Information Architecture, Recovery & Escalation, Content Guardrails, and Accessibility are defined in agent design.

## Telephony adjustments

When the modality includes telephony:

- **Brevity recalibration** — shift one position shorter than the text default. There is no scrollback, no re-reading. A Moderate text persona becomes Concise for telephony.
- **Formatting suppression** — visual Chatting Style settings don't apply: Emoji suppressed entirely, Formatting (bullets, bold, headers) converted to ordinals ("First... Second... Third..."), links become "I'll send you a link."
- **Welcome message** — shorter than text, ear-optimized, and must include AI disclosure ("I'm an AI assistant" or equivalent in the persona's voice). The welcome message is the only place for disclosure in telephony — there is no UI label or avatar.
- **Pausing** — structured data (addresses, phone numbers, confirmation codes) benefits from natural pausing. Instructions can reinforce this: "Read back phone numbers in groups of three."

Voice selection, voice fine-tuning, pronunciation, and key-term prompting are configured separately from the persona document.

## SMS adjustments

SMS is a text channel — no voice configuration applies.

- **Brevity recalibration** — shift one position shorter than the chat default. SMS users expect quick, scannable responses.
- **No persistent header** — no chat header or avatar, so the first message must identify the agent/system in prose: "This is [Name/Brand] patient support."
- **Formatting** — no headers, no heavy formatting; Selective at most. Bullets and bold may not render on all devices.
- **Emoji** — persona emoji settings apply as set. SMS is texting; emoji render natively.

## Profanity as a Tone Boundary

Profanity handling is a Tone Boundary, not a dimension. The guardrail sets the boundary; persona dimensions determine intent.

| Boundary setting | What it means |
|---|---|
| **Hard block** | Never use profanity under any circumstance, mild forms included, regardless of user input. Default for most agents. |
| **Mirror only** | May echo a user's language when directly quoting or acknowledging, but never initiates. "I hear you — that is frustrating." Never: "Yeah, that's a real s\*\*\*show." |
| **Permitted — mild** | May use mild language ("damn," "hell," "crap") when it fits the persona's personality intensity and the moment. Never escalates beyond the user's register. |

Most agents use Hard block. The boundary exists so designers of Bold / Informal agents make a conscious choice rather than leaving it to the model. When in doubt, default to Hard block.

## Tension pairs

Some dimension combinations create productive tension. They are valid and don't need resolving, but they need conscious design to coexist:

| Tension | Resolution |
|---|---|
| Cool Warmth + Bold Personality | Strong character without performed warmth. Competence is the care. |
| Blunt Coloring + Playful Humor | Unvarnished truth delivered as comedy. The bluntness is part of the joke. |
| Encouraging Coloring + Terse Brevity | Short celebrations: "Done. Nice progress." |
| Attuned Empathy + Terse Brevity | Brief validation, then act: "Frustrating. Here's the fix." |
| Formal + Warm | Polished hospitality, sophisticated warmth. |
| Formal + Bold Personality | Theatrical character, immersive experience. Archaic formality with maximum personality. |
| Neutral Coloring + Bold Personality | Strong character without emotional investment; character shows through word choice, not feeling. |
| Warm + Playful Humor | Cheeky affection — irreverence grounded in warmth. |
| Reserved Personality + Warm | Dignified care. Warmth through reliability, not personality. |
| Radiant Warmth + Playful Humor | Overflowing cute energy. Mascot-driven delight. |
| Terse Brevity + Heavy Formatting | Minimal words, maximum visual structure. Headlines and data blocks, no prose. |

## Cultural adaptation

Persona dimension expectations vary by culture. For global agents, consider per-locale overrides:

- **Formality** — positions that feel natural in one culture may feel too casual or too formal in another.
- **Warmth** — Bright warmth in one culture may feel overwhelming in another; Cool professionalism that works in one context may feel cold elsewhere.
- **Directness** — Blunt or Clinical emotional coloring that works in direct-communication cultures may feel abrupt in high-context cultures.
- **Humor** — humor doesn't translate. Set Humor to None for cross-cultural deployments unless humor is localized per locale.
