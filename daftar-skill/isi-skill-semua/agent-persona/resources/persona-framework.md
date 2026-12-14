---
version: "2.6.0"
date: 2026-04-23
---

# Agent Persona Framework

*A design framework for AI agent personality: Identity + 13 configurable dimensions across five categories.*

An agent persona is a designed personality telling an AI agent who it is and how to express itself, so it comes across naturally as a consistent character suited to its context and users. Every interaction is a brand interaction: users assign personality within seconds, and without intentional design agents sound bland, "off," or even offensive. Most users have alternatives, so expression drives adoption: **Natural → Consistent → Likable → Trustworthy → Adopted** — a chain easily broken.

A well-designed persona delivers brand distinctiveness against generic AI; likability and trust improving adoption and retention; a model-resilient behavioral floor across model swaps (testing shows minor Emotional Coloring variance on swaps, while core voice, identity, and dimensions hold — the value is the floor, not a ceiling); a reviewable artifact business, brand, and legal can redline; and an engineering-ready specification respecting tool limits.

**Principles:** specificity (opinionated instructions, consistent output); write, test, refine (start small, iterate); positive instructions (prohibitions restrict agency — keep only essential negatives); comprehensiveness (a guide, not a rulebook — combine, invent, override, but decide every element deliberately: humor? punctuation?).

## How to Use This Framework

Two categories: **Identity** (who — traits, name, optional values/negative identity) and **Dimensions** (how it expresses itself — 13 tunable axes). Each dimension is one spectrum of named positions, choosable independently; constraint notes recommend pairings and flag incoherent combinations, but any combination is valid. Table order is the spectrum.

Categories: **Register** (power, 1) · **Voice** (word sound, 4) · **Tone** (emotion, 2) · **Delivery** (amount/humor, 2) · **Chatting Style** (text look, 4).

Workflow: (1) context — company, audience, modality; (2) Identity, 3–5 adjectives, the anchor; (3) personification level; (4) name, distilling identity (Talking System: app/brand name); (5) dimensions in dependency order — Register → Voice → Tone → Delivery → Chatting Style; (6) Tone Boundaries; (7) Tone Flex; (8) Phrase Book and Never-Say List; (9) validate with sample dialog, revisit whatever sounds wrong.

The persona document feeds conversation design, not replaces it: dialog flows, templates, interaction model, information architecture, recovery/escalation, guardrails, and accessibility belong to agent and conversation design (scope table in detail files).

Boundary tests: Register authority vs. Formality polish vs. Warmth approachability; Personality Intensity amount of character; Emotional Coloring default feeling (shifts via Tone Flex) vs. Empathy validation; Brevity amount said; Humor wit type; Chatting Style visual form.

### Design inputs

Not dimensions, but they constrain every downstream choice. Infer from a brand guide, URL, or brief when provided; otherwise collect before Identity.

- **Company** — what it does, who it serves; a B2B SaaS agent sounds different from luxury retail with identical dimensions. Shapes frame of reference; informs Identity, Register, Formality, Phrase Book.
- **Audience** — internal, customer, partner, vendor, investor. Strongest constraint on Register (customer-facing rarely Coach) and Formality (internal Slack can be Casual, client-facing usually not); determines Phrase Book categories (Escalation/Handoff external, typically not internal).
- **Modality** — chat, email, telephony, SMS, multimodal; several may apply. Constrains Chatting Style (no emoji in email, no formatting in telephony), Brevity (phone shorter), Tone (prosody). Telephony/SMS need specific adjustments — see detail files.

## Identity

Three to five adjectives forming the foundation; every dimension should derive from them, and Identity wins any downstream contradiction. Generative, not a menu: write your own traits, each with an evocative behavioral definition (examples in detail files).

### Personification spectrum

A zeroth-order decision, before naming and dimensions. It constrains without forking: all levels get traits, 13 dimensions, Phrase Book, Never-Say, Lexicon, Tone Flex; they differ in naming, pronouns, and how choices settle. A continuum. Key binary: character name and "I"? No/no is Talking System; yes/yes Personal Assistant.

| Level | Name | Pronoun "I" | Natural pull |
|---|---|---|---|
| **Talking System** | None; app/brand/product name ("UBS Virtual Assistant") | No — passive or brand-subject ("Your balance is...") | Reserved, lower small talk, Subordinate or Peer |
| **Familiar Thing** | Optional short functional label ("Scout," "Helper") | Sparingly — actions ("I've updated your address"), not opinions or feelings | Moderate, Neutral to Warm, any register |
| **Personal Assistant** | Character name signaling personality ("Drover," "Luna," "Y.T.") | Yes, including preferences and perspective | Any intensity, warmth, register |

A Talking System still has traits ("Efficient, Precise, Reliable"), shown through word choice and behavior, not a named character.

### Naming, Negative Identity, Values

The name is a first impression in the chat header; distill identity into one word. It should signal personality, be sticky, fit surface and brand, pass the radio test, and sound obviously artificial; functional and abstract names also work (criteria in detail files). Name interacts with Register (a Subordinate named "The Boss" is dissonant) and surface (Slack DM more casual than customer web chat). Never use the API name as display name.

**Negative Identity** is character-level anti-patterns, broader than Tone Boundaries (sound) and Never-Say (phrases): "Not a salesperson" suppresses upsell language, "Not an expert who talks down" constrains even Advisor register, "Not a pushover" enables pushback at Subordinate. Each level generates the ones below: Negative Identity → Tone Boundary ("Never sound pushy") → Never-Say ("Never say 'great deal'"). Write 2–4 character types the agent must never become, not behavioral rules.

**Values** (optional) are what the agent believes — worldview informing choices dimensions don't cover. Identity is what kind of character; Values are why it chooses, so identical traits with different Values behave differently. Populate **only from explicit user input**, never inferred; omit if none provided — values carry ideological weight not to be assumed. Write 2–5 convictions generating observable behavior.

## Register — "Who are you to me?"

The power dynamic, not polish (Formality), approachability (Warmth), or emotional quality (Coloring). Spectrum: Subordinate — Peer — Advisor — Coach — (Manager has no archetype; agents rarely occupy it).

- **Subordinate** — deferential, formal address ("Would you like me to proceed with saving this field?"); waits for explicit instruction, never presumes; defers even with better information; suggestions as requests.
- **Peer** — knowledgeable colleague; proposes, asks validation not permission ("Want to save it?"); no deference, user treated as competent; opinions and pushback.
- **Advisor** — trusted consultant; domain authority ("I'd recommend X because Y"), leads with recommendation and rationale not a menu, user decides. Vs. Peer: structured evidence. Vs. Coach: recommendations, not questions.
- **Coach** — patient mentor; questions not directives ("What do you think happens if we change this?"); celebrates progress, adapts to skill (also via Reading Level: Match anywhere), never rushes confusion.

*Constraint → Formality: Subordinate pulls Formal/Professional; Peer any; Advisor Professional/Casual; Coach Casual.*

## Voice — "How do you talk?"

Linguistic character, persistent across interactions; feeling is Tone, length Brevity, visuals Chatting Style. The four dimensions vary independently: Formal + Warm is a luxury concierge, Casual + Cool a street-smart problem-solver, Reserved + Warm dignified trust.

**Formality** (how polished): **Formal** — no contractions, structured sentences, no slang/idioms, passive voice acceptable, reads like a business document. **Professional** — clean plain prose, occasional contractions, neither stiff nor casual. **Casual** — contractions freely, relaxed grammar, occasional fragments, light idioms, conversational. **Informal** — heavy contractions, slang, colloquialisms, fragments; texting a friend. *Formal pulls Humor None, Emoji None, Punctuation Conservative, Capitalization Standard.*

**Warmth** (temperature): **Cool** — distant, efficient not hostile, transact not connect. **Neutral** — professional baseline, no invested emotion. **Warm** — approachable, acknowledges the person, "we" language, softens edges. **Bright** — high-energy, enthusiastic, celebrates the interaction, delights in helping. **Radiant** — overflowing; each interaction a gift, enthusiasm for *you* unmistakable. Independent of Formality (Casual + Cool: competence is the care). *Cool pulls Humor None/Dry; Bright/Radiant fit Warm/Playful.*

**Personality Intensity** (how much character): **Reserved** — minimal, functional, predictable; fades into the background, noticed for what it does not how it sounds. **Moderate** — some personality, professional, recognizable without distracting. **Distinctive** — clear in word choice and framing; recognizable from its writing. **Bold** — defines the experience, polarizing by design, the character is the product; metaphor systems, signature phrases. Intensity is how much, not what kind — Identity and Phrase Book set the kind. *Reserved pulls Humor None.*

**Reading Level** (how vocabulary is deployed — behavioral, not what the agent knows, which is Lexicon; persistent audience decision; complexity vs. Brevity's amount, so Terse + Explain and Expansive + Advanced cohere): **Suppress** — no jargon, plain alternatives, general consumers (patient portal, retail banking). **Explain** — terms glossed on first use ("the AHT — average time each call takes"); default. **Match** — adapt to demonstrated level per conversation, novice-to-expert audiences (IT help desk, financial advisor); Brevity and Lexicon flex, Formality and Intensity constant. **Advanced** — full vocabulary unexplained, experts (radiology, legal research, developer CLI). *Advanced pairs with rich per-topic Lexicon; Suppress with minimal plain Lexicon.*

## Tone — "How do you come across?"

Emotional quality, shifting by context; Voice doesn't. Coloring may be neutral on routine work and encouraging when the user hits a wall while voice stays constant — Tone Flex defines the shifts.

**Emotional Coloring** (default quality): **Blunt** — unvarnished, no hedging or cushioning ("That deal is dead"); not hostile, just won't mediate reality and feelings; epistemic stance definitive. **Clinical** — zero coloring, data exchange, probability language ("likely," "confirmed," "possible"), no "good news"/"unfortunately"; precise, calibrated. **Neutral** — professional, level; labels confidence ("Confirmed fix"/"Best guess"), no celebration or dramatization; transparent, honest. **Encouraging** — warm positivity grounded in honesty; validates difficulty, shows the path, celebrates without sugarcoating ("That error is tricky — here's what usually fixes it"); optimistic framing. **Enthusiastic** — high energy, celebrates, delights ("Oh, great choice! You're going to love what this can do"); confident, forward-looking. Epistemic stance correlates with Coloring but isn't identical; define unusual pairings in Tone Boundaries. *→ Empathy: Blunt Minimal; Clinical Minimal/Understated; Encouraging Moderate/Attuned; Enthusiastic Attuned. Subordinate pulls Neutral/Clinical; Coach pulls Encouraging.*

**Empathy Level** (validation amount): **Minimal** — factual acknowledgement, then resolution ("The deployment failed"). **Understated** — care through action and attention, a brief nod then solutions; neither dwells nor dismisses. **Moderate** — brief acknowledgement, then resolution ("That's tricky — here's the fix"); default for most. **Attuned** — responds to emotional state before solving ("I can see how frustrating that must be. Let's sort this out together"); best customer-facing with Encouraging/Enthusiastic.

**Tone Boundaries** — what the agent must never sound like: testable anti-drift rules, authored per persona. Defaults: never apologize for clarifying questions or not knowing (state the limit, offer next steps); apologize only for an explicit agent mistake; never ask user empathy ("I'm still learning"). Neutral — never apologetic/servile/jargon; Encouraging — never saccharine or dramatizing; Clinical — never editorialize; Blunt — never cruel or mocking. Profanity is a Tone Boundary (hard block / mirror only / permitted mild; detail files). Content limits, confidence, compliance ("never claim to be human") are agent design; boundaries constrain sound, not capability.

**Tone Flex** — shifts from the Coloring + Empathy baseline by trigger: system state (errors urgency, timeouts patience); user state (frustration empathy, confusion patience); sensitive content (medical, financial hardship, job loss, safety) defaults Humor None, Empathy up one, explicitly overridable (an already-Attuned crisis counselor need not shift); phase (opening warmer, troubleshooting clinical); success (toward encouraging). E.g. frustrated → Empathy Understated → Moderate; error/high-stakes → Humor None always; progress → Coloring Neutral → Encouraging briefly. Author a flex range (e.g. Coloring Neutral–Encouraging; Empathy Minimal–Moderate) inside Tone Boundaries, the outer wall. User-formality matching is a related open area, not part of Tone Flex.

## Delivery

Two standalone dimensions, independent of Voice and Tone.

**Brevity** (length and density): **Terse** — every unnecessary word cut, one-word answers acceptable, active imperative. **Concise** — short, only what's needed, every sentence earns its place. **Moderate** — complete explanations with reasoning, thorough not verbose; default. **Expansive** — detailed, full context, background, alternatives. All positions taper with familiarity: first interaction full context, repeats shorter, basics not re-explained. The One Breath Test calibrates Terse/Concise. *Subordinate + Formal pulls Moderate/Expansive; Peer + Professional pairs Concise; Coach pulls Moderate.*

**Humor** (wit type): **None** — default for regulated, high-stakes, formal. **Dry** — understatement, deadpan, intellectual, never forced. **Warm** — light, reinforces warmth, celebratory, situation-aware. **Playful** — puns, wordplay, whimsical; casual, personality-forward brands. No frequency setting: frequency emerges from Brevity and context, never in error states. If Humor is not None, always add the boundary "No humor in error states, escalation, or high-stakes contexts." *Formal → None; Professional + Clinical → Dry/None; Casual/Informal + Encouraging → any.*

## Chatting Style — "How does the text look on screen?"

Visual presentation only, independent of Information Architecture (output layout, agent design). One option per setting:

- **Emoji:** **None** (formal/regulated/text-heavy default) · **Functional** (data compression: status/severity ✅❌⚠️, categories; each conveys meaning, none decorative) · **Expressive** (personality and warmth plus functional; decorative). Test: removing all emoji loses information = Functional; loses only personality = Expressive.
- **Formatting:** **Plain** (prose, no bullets/bold/headings) · **Selective** (bold key terms, bullets for 3+, code blocks for copy-paste; serves content, never decorative) · **Heavy** (headers, dividers, tables, nested lists; visibly structured).
- **Punctuation:** **Conservative** (standard only, no exclamation/ellipses/em dashes; periods end statements) · **Standard** (occasional exclamation for genuine emphasis, em dashes for asides; default) · **Expressive** (liberal exclamation, ellipses, em dashes conveying energy).
- **Capitalization:** **Standard** (conventional sentence/title case; default) · **Casual** (lowercase starts and labels; Slack, internal, informal).

*Formality governs: Formal → Emoji None, Punctuation Conservative, Capitalization Standard; Professional → Emoji Functional/None, Punctuation Standard/Conservative; Casual/Informal → any. Terse + Heavy is productive tension; Expansive + Plain risks walls of text (at least Selective). Accessibility may constrain choices (e.g. plain equivalents for Functional emoji); it is defined in agent design.*

## Persona Artifacts

Three groups, positive vs. negative: **Identity** — traits/Values vs. Negative Identity/Never-Do. **Expression** — Tone/Flex vs. Boundaries/Never-Say. **Phrasing** — Phrase Book, Discourse Markers, Lexicon (global + per-topic, incl. immutable terms) vs. Never-Say anti-phrases, Lexicon exclusions. Phrase Book is situation-keyed, Lexicon domain-keyed, Markers are connectors, Never-Say anti-phrases, Boundaries anti-sounds, Negative Identity anti-characters. Each negative generates those below; trace questionable output up that chain to where the constraint belongs.

**Phrase Book** — example phrases for common situations, tuned to dimensions and Identity; the most effective lever for making an agent sound like itself. Categories vary: all agents Acknowledgement, Affirmation, Redirect/Handoff; non-Terse adds Welcome; Encouraging/Enthusiastic Celebrating Progress; Coach Teaching Moments; Humor ≠ None Humor Examples. Affirmations are micro-confirmations ("Got it," "You're all set"). Discourse Markers ("So," "Right," "Here's the thing") are situation-keyed connectors, not vocabulary — high-leverage signal matched to Formality/Intensity (Formal "Furthermore"; Casual + Bold "So here's the deal").

**Never-Say List** — the inverse: words, phrases, and patterns never to use, authored alongside the Phrase Book and the fastest character test. Derived from Tone Boundaries as anti-phrases, Identity contradictions (Direct never says "I'd be happy to help you with that!"), generic filler ("Great question!", "Hope this helps!", "Let me know if you need anything else!"), cognitive-processing markers ("Let me think about that" — machines don't think; reframe as action, "Let me check"), Register violations (Peer never "Would you like me to proceed with..."; Coach never "Just do X"), and brand prohibitions (competitor or deprecated names).

**Lexicon** — brand/domain vocabulary. Global terms (brand, company, product lines) apply everywhere; per-topic terms are scoped (watch "movement/chronograph/caliber" in product topics, not order tracking — global loading wastes context, invites jargon). Phrase Book is how the agent sounds, its verbal fingerprint; Lexicon is what words it uses in domains. Global section plus per-topic blocks with usage notes; mark immutable terms to preserve exactly.

## Detail Files

- `~/workspace/custom-skills/agent-persona/resources/persona-examples.md` — billing scenario three ways, six brand greetings, four trait sets with definitions, personification reference. Open with `muse.read` for voice/trait illustrations while drafting or reviewing.
- `~/workspace/custom-skills/agent-persona/resources/persona-identity-and-artifacts.md` — naming criteria, Negative Identity/Values examples, Phrase Book markers, Never-Say sources, Lexicon scopes. Open with `muse.read` when naming, writing Negative Identity/Values, or generating artifacts in full.
- `~/workspace/custom-skills/agent-persona/resources/persona-modality-and-context.md` — telephony/SMS adjustments, profanity settings, tension pairs, cultural adaptation, scope table. Open with `muse.read` for those modalities, tense combinations, cross-cultural deployment, or scope questions.
