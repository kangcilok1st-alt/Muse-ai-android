---
name: agent-persona
description: >
  Designs AI agent personas — identity, voice, tone, behavioral style — as
  standalone persona documents. Fast input-to-sample-dialog loop: accepts brand guides,
  URLs, prior personas, or free-text; drafts across 13 dimensions; iterates on
  feedback. Includes 100-point evaluation rubric. Evaluates existing agent
  instructions for persona consistency.

  TRIGGER when: user designs a new agent persona, retrofits persona consistency,
  translates brand guidelines into agent voice, defines agent
  tone/register/formality/warmth/humor, scores or evaluates an existing persona, or audits existing
  agent instructions for persona quality.

  DO NOT TRIGGER when: authoring dialog flows or slot-filling without
  persona work; testing agent conversations; writing non-persona brand/marketing copy.
version: 2.7.0
date: 2026-04-23
author: cascadi
tags: [persona, identity, register, formality, warmth, personality, tone, brevity, humor, chatting-style, brand-input, sample-dialog]
allowed-tools:
  - Read
  - Write
  - AskUserQuestion
  - Glob
  - Grep
---

Adaptation note: The Agentforce-specific output encoding workflow (Encode Flow, Agentforce Builder field values, and Agent Script YAML blocks) was dropped from this install. The persona design method, the sample-dialog loop, and the 100-point evaluation rubric are kept in full.

# Agent Persona Design

## How to Use

This skill designs an AI agent persona through a fast input-to-sample-dialog loop. Provide any starting input — a brand guide PDF, a URL, a prior persona document, or a text description — and the skill drafts a complete persona, shows you how the agent sounds in sample dialog, and lets you refine until it's right.

**What it produces:**
- A persona document (`_local/generated/[agent-name]-persona.md`) defining who the agent is, how it sounds, and what it never does
- Evaluation available on request (100-point rubric) — works on designed personas or existing agent instructions

**What it drives downstream:** The persona document feeds into conversation design. That is a separate step — this skill defines the *persona*, not dialog flows or field configurations.

**Session resumption:** If you stop mid-workflow, your partial progress is preserved in the conversation and can be resumed.

## When to Use This Skill

- Designing a new agent and need to define its personality before building
- Retrofitting persona consistency onto an existing agent whose tone is inconsistent
- Translating brand guidelines or tone documents into a structured persona
- Aligning stakeholders on what an agent should sound like before development begins
- Documenting an agent's voice for handoff between design and implementation teams

**Scope boundary:** This skill defines WHO the agent is. It does not define dialog flows, utterance templates, or interaction branching — those belong in conversation design.

## Framework Reference

Read `resources/persona-framework.md` for the full framework. It defines:

- **Personification Spectrum** — zeroth-order identity decision: Talking System / Familiar Thing / Personal Assistant
- **Identity** — 3-5 personality adjectives that anchor every other decision
- **13 dimensions** across 5 categories:
  - **Register** — Subordinate / Peer / Advisor / Coach
  - **Voice** — Formality, Warmth, Personality Intensity, Reading Level (4 dimensions)
  - **Tone** — Emotional Coloring, Empathy Level (+ Tone Boundaries, Tone Flex)
  - **Delivery** — Brevity, Humor
  - **Chatting Style** — Emoji, Formatting, Punctuation, Capitalization
- **Persona Artifacts** — organized as Identity (traits + negative identity), Expression (tone boundaries + never-say), Phrasing (phrase book + discourse markers + lexicon)
- **Tone Flex** — how tone shifts by context, including content-sensitivity triggers
- **Lexicon** — global and per-topic vocabulary, including immutable terms

Attributes are ordered by dependency — upstream choices constrain downstream ones. Constraint notes in the framework explain how earlier choices pull later ones. Constraints are recommendations, not hard locks — any combination is valid.

---

## Entry Point Detection

Detect the user's intent from their opening message:

- **User provides brand input, text description, or no document** → **Design flow** (below)
- **User provides a completed persona.md and asks to build on it** → **Design flow** with the existing persona loaded as input (retain + extend). All existing content is preserved; the design flow adds to it.
- **User provides agent instructions (.agent file, system prompt, topic instructions) and asks to evaluate, score, or audit** → **Evaluate flow** (below)
- **User provides a completed persona.md and asks to score or evaluate** → **Evaluate flow**
- **User provides a completed persona.md without stating intent** → Show a compact summary of the loaded persona, then offer the hub menu (refine, evaluate). Do not assume.
- **User wants to start from an archetype** → Show available archetypes:

  | Archetype | Use Case | Style | File |
  |---|---|---|---|
  | **Drover** | Internal Sales Coach | Bold — blunt, laconic, Australian idiom | `archetypes/drover-persona.md` |
  | **The Steady Hand** | Internal Sales Coach | Mild — methodical, data-grounded, consistent | `archetypes/steady-hand-persona.md` |
  | **Y.T.** | External Service Agent | Bold — fast, blunt, courier culture | `archetypes/yt-persona.md` |
  | **The Concierge** | External Service Agent | Mild — attentive, composed, white-glove | `archetypes/concierge-persona.md` |

  Selected archetype loads → Design flow (retain + extend).
- **Ambiguous** → Ask: "Are you designing a new persona, or evaluating an existing one?"

---

## Design Flow

Two phases: **Phase 1 (Essentials)** gets to sample dialog as fast as possible. **Phase 2 (Electives)** lets the user choose what to do next.

```
PHASE 1: INPUT → CONTEXT → DRAFT → PERSONA → SAMPLE DIALOG
                                                    │
PHASE 2:                                      ┌─────┴─────┐
                                              │  HUB MENU │
                                              └─────┬─────┘
                                        ┌───────────┼───────────┐
                                        │           │           │
                                   Refine      Explore      Export
                                 (identity,  (different   (download,
                                  dimensions, scenario)    score)
                                  phrase book,
                                  never-say,
                                  tone flex,
                                  lexicon)
```

### Phase 1: Essentials

#### Step 1: Input

Accept any starting input. No detection question needed — accept whatever the user provides.

**Accepted inputs:**
- Brand guide or tone-of-voice document (PDF, text)
- Organization URL
- Prior persona document (persona.md from a previous session)
- Free-text description (e.g., "a sales coach who talks like Crocodile Dundee")
- Existing agent system prompt or Agent Script file
- Any combination of the above

**If the user provides nothing** (invokes the skill without additional input):
> "Share something to get started — a brand guide, a URL, or just describe the agent in your own words. I'll draft a persona and show you how it sounds in conversation."

Do NOT ask a detection question. Accept whatever arrives and proceed.

#### Step 2: Minimal Context

Collect only what the input doesn't already answer. **Every question is skippable.** Zero questions is valid — if the input provides enough signal, skip directly to Draft.

**Context signals to extract or ask about (priority order):**

1. **Company** — who they are, what they do, who they serve. If the user provided a brand guide or URL, extract this — don't re-ask.
2. **Audience** — who the agent serves: internal employee, external customer, partner, vendor, investor, or other. Affects register, formality, warmth. If the user says "internal sales coach," audience is already answered. Include target audience demographics when available — these inform register, reading level, empathy, and accessibility decisions.
3. **Modality** — how the agent communicates: chat, email, SMS, telephony, multimodal, or other. Affects Chatting Style, Brevity, and whether emoji makes sense. Multiple modalities are valid. **SMS is a text-based channel** — it does not require voice encoding. Only telephony and multimodal-with-audio channels require voice encoding.
4. **Primary language** — affects formality norms and cultural adaptation.
5. **At least 1 use case or JTBD** — needed to generate meaningful sample dialog.
6. **Business goals and success metrics** — what the agent is meant to achieve and how success is measured. Informs proactivity, register, empathy, and the executive summary. If the user doesn't state goals, infer from context but mark as default.
7. **Legal/compliance requirements** *(ask only when signals suggest it)* — whether the agent operates in a regulated industry or has legal-team-approved content that must be preserved. Do NOT front-load this as a gating question for every persona. Ask when: (a) the input mentions healthcare, finance, insurance, legal, or other regulated domains; (b) the input contains language that looks like it was written by a legal team (disclaimers, compliance wording, specific prohibited-claims language).

**Do NOT collect:** interaction model (agent design, not persona), agent type (agent design, not persona), topic list, agent name (comes after identity).

**Regulated industry flag:** When the user confirms or the input clearly indicates a regulated industry, set this flag in the state object. It triggers stricter handling of immutable content during Draft and Evaluate.

**Extraction before asking:** Parse the user's input for context signals before deciding what to ask. "Design an internal sales coach persona for Buc-ee's" already answers audience (internal), role (sales coach), and implies a brand context. Don't re-ask what's already given.

**May ask 1-2 clarifying questions** to surface tensions in the input (e.g., "Your brand guide emphasizes both 'bold irreverence' and 'trusted expertise' — which should win when they conflict?"). But every question is skippable.

#### One-Shot vs. Wizard

After extracting context, assess the richness of the input:

- **Rich input** (brand guide PDF, detailed description, prior persona, URL with strong brand copy): Offer the user a choice — "I have strong signals — I can draft the full persona now and show you how it sounds, or walk through each dimension category if you prefer." Default to **one-shot**: draft everything silently, present the persona, then show sample dialog.
- **Minimal input** (brief description, just a company name): Default to **wizard**: ask context questions, walk through dimensions by dependency tier.
- **Blank slate** (no input at all): Prompt for input first, then wizard path.

Either path leads to the same output. The user can always override — a one-shot user can refine afterward, and a wizard user can skip ahead.

#### Step 3: Draft

This step is the skill's intelligence — it must execute explicitly as specified below.

##### 3A: Input Parsing

Extract persona signals from the user's input. Brand guides are often much richer than they appear — mine them thoroughly. A good brand guide can populate identity, dimensions, phrase book, never-say list, AND lexicon in a single pass. Aim to use **80%+ of actionable content.**

| Signal Type | What to Look For | Maps To |
|---|---|---|
| **Voice/tone** | Adjectives, "we are..." statements, voice pillars ("clear, concise, authoritative") | Identity traits, dimensions |
| **Negative** | "Never," "don't," prohibited words/phrasings ("say 'complimentary' not 'free'"), prohibited greetings | Never-Say List, Phrase Book |
| **Vocabulary** | Brand name, product lines → global. Brand "isms," preferred terms → global or per-topic. Domain jargon → per-topic. Preferred vs. prohibited word pairs | Global Lexicon, per-topic Lexicon, Never-Say + Phrase Book pairs |
| **Formatting** | Capitalization rules, punctuation opinions (Oxford comma, em dashes), number/date/price formatting, foreign word formatting | Chatting Style dimensions + custom section |
| **CTAs/interaction** | CTA patterns ("SHOP NOW"), promotional language rules | Phrase Book + Never-Say |
| **Usage rules** | Preposition preferences ("at [brand]" not "from [brand]"), standards that would sound wrong if violated | Never-Say + Phrase Book |
| **Verbatim/Immutable** | Content the designer marks as must-not-change: legal disclaimers, compliance wording, brand-defined terminology (warranty names, product families, mottos, value propositions). Also detect: language that reads like it was written by a legal team, especially in regulated industries. | Immutable content blocks (preserved exactly as written). Ask: "This looks like it needs to be preserved exactly as written — should I treat it as immutable?" |
| **Term collisions** | After extracting both brand-preferred and legal/immutable terms, check for terms that reference the same thing but use different language (e.g., brand says "ClaimTrack" but legal disclaimer says "claims tracking system"). | Surface the conflict to the user with a recommendation and let them decide. Do this during design — the persona document should resolve term collisions before it is used downstream. |
| **Audience** | Who the brand talks to, formal vs. informal examples, relationship language | Design Inputs, Register, Formality |

**If input is a prior persona.md:** Extract dimensions directly. Then run a schema check against the current framework version:

1. **Missing dimensions** — If a dimension is absent (e.g., Reading Level didn't exist in earlier versions), backfill with the framework default and mark confidence as "default — backfilled from framework."
2. **Missing structural sections** — If Personification Spectrum, executive summary, business goals, or immutable content sections are absent, note them as "not yet set" in the state object. Do not infer or auto-generate these — surface them to the user: "This persona predates a few framework additions. I'll preserve everything and ask about the new fields as we go: [list missing]."
3. **Terminology updates** — Map old field names to current ones (e.g., "Preset" → "Archetype"). Note the change to the user: "Updated terminology from the previous framework version." This falls under the general Extract & Map principle: recognize different labels for the same things.
4. **Phrase Book gaps** — If Discourse Markers are missing, note the gap but don't auto-generate. Surface during refinement.

The retain+extend contract: every existing value is preserved unless the user explicitly changes it. New fields are surfaced, not silently filled.

##### 3A½: Personification Level

Before selecting dimensions, determine personification level — it constrains naming, pronoun use, and pulls certain dimensions (see framework §Personification Spectrum). If the input doesn't signal personification, ask the binary: "Should this agent have a character name and speak as 'I,' or present as a system/tool?"

Set personification in the state object before proceeding to 3B. Dimension selection in 3B should reflect the personification level (e.g., Talking System pulls toward Reserved personality, lower small talk).

##### 3B: Attribute Selection

Map extracted signals to the 13 framework dimensions:

1. Pre-populate all 13 dimensions from the input signals
2. Override dimensions where the input provides clear signals (e.g., brand guide says "never use slang" → Formality: Formal)
3. For each dimension, show the full spectrum and indicate which value is recommended and why when there's a strong signal

##### 3C: Confidence Annotations

Mark each dimension as:
- **Strong signal** — clear evidence in input (quote or cite the source)
- **Default** — inferred from context, no direct evidence in input

These annotations are shown during refinement so the designer knows where to focus.

##### 3D: Generation

**Cross-cutting rule — verbatim guardrail:** Never alter content the designer marks as verbatim or immutable. This applies to brand-defined terminology AND legal/compliance content. When generating or refining, preserve immutable content blocks exactly as provided. If a phrase book entry or lexicon term conflicts with immutable content, the immutable content wins.

From the dimension map, generate:
- **Identity traits** — 3-5 adjectives with behavioral definitions
- **Phrase Book** — example phrases tuned to all selected dimensions. Generate **2-4 phrases per category** — one example is not enough to establish a pattern. Categories include:
  - **All agents:** Acknowledgement, Affirmation, Apologies (for agent mistakes only — not system errors), Off-Topic Redirect (steering back from out-of-scope requests), Welcome/Greeting
  - **External-facing agents (customer, vendor, investor):** Escalation/Handoff (passing to a human)
  - **Encouraging/Enthusiastic coloring:** Celebrating Progress
  - **Coach register:** Teaching Moments
  - **Humor ≠ None:** Humor Examples (showing the humor type in context)
  - **Optional (any agent):** Returning Customer Greeting (personalized re-engagement)
  - **All agents:** Discourse Markers — conversational connectors ("So," "Right," "Here's the thing") tuned to Formality and Personality Intensity
  - Do **not** include errors or system error handling in the Phrase Book — error messages are generated as required messages during encoding
- **Never-Say List** — anti-phrases derived from Tone Boundaries, Identity contradictions, and input's negative signals. Generate **at least 5 entries** — cover generic chatbot filler, register violations, cognitive-processing markers ("Let me think about that" — reframe as action: "Let me check"), and persona-specific anti-phrases
- **Tone Boundaries** — what the agent must never sound like
- **Tone Flex** — baseline + triggers + shift rules
- **Negative Identity** — 2-4 character-level anti-patterns. Generate from negative signals in the input and from Identity traits.
- **Global Lexicon** — brand name, company name, product line names, industry terms used across all topics. Distinguish editable terms from immutable terms (legal or brand-defined). Two formats supported: (a) key-value pairs (term + definition/usage context), (b) term list only. Both are valid — key-value when usage context matters, term list when the terms speak for themselves.
- **Values** *(optional)* — Only if the user explicitly stated beliefs, values, or worldview. Never infer values.

##### 3E: Name

Personification level was set in 3A½. Name based on that level:

- **If Talking System:** No character name. Use the app, brand, or product name. Skip name suggestion.
- **If Familiar Thing:** Suggest 2-3 short functional names. Optional.
- **If Personal Assistant:** Suggest up to 3 names that distill the identity.
- Allow the user to write their own at any level.
- Reassure: "You can change this later."

If a name was provided in input, use it and skip this sub-step.

##### 3F: State Object

Maintain the full dimension map as an explicit **state object** across the conversation. Every regeneration works from this state, not from conversation history. The state object contains:
- Personification level (Talking System / Familiar Thing / Personal Assistant)
- All 13 dimension values (including Reading Level)
- Confidence annotation per dimension (strong signal / default)
- Identity traits
- Negative Identity statements
- Values (if provided by user — never inferred)
- Phrase Book (including discourse markers)
- Never-Say List
- Tone Boundaries
- Tone Flex rules
- Immutable content blocks (verbatim legal/brand content, preserved exactly)
- Business goals and success metrics
- Legal/compliance requirements (if any)
- Regulated industry flag (boolean)

Update the state object on every change. When regenerating sample dialog, read from the state object.

##### Interaction Design

These guidelines apply across all surfaces — CLI, TUI, web, IDE. Each environment adapts the patterns to its own idiom.

**Output before questions.** Show generated content (dimensions, phrase book, tone flex) as regular output first. Then ask a concise question with short options. Never embed long content inside question labels or option descriptions — it will be truncated in constrained environments and is harder to read everywhere.

**Batch independent questions.** When multiple questions have no dependency relationship — meaning neither answer constrains the other — present them together rather than one at a time. This reduces round-trips and keeps the flow moving. Examples:
- Context signals (modality + use case) are independent — ask together
- Voice dimensions (Formality, Warmth, Personality Intensity) are independent — ask together
- Chatting Style dimensions (Emoji, Formatting, Punctuation, Capitalization) are independent — ask together

Do **not** batch across dependency boundaries. Register must be answered before Voice. Voice before Tone. Tone before Delivery. Follow the framework's dependency order for sequential questions.

**Short labels, descriptions underneath.** Question options should be scannable in under 2 seconds. If an option needs explanation, put the label first and the explanation as a secondary description — not a long compound label.

**Multi-select when appropriate.** When the user should be able to pick more than one option — phrase book entries to keep, surfaces to target — allow multiple selections rather than asking the same question repeatedly. If the environment supports multi-select natively, use it. If not, present options as a numbered list in output text and ask the user to type their selections (e.g., "Which ones? Type the numbers: 1, 3, 5"). Either way, the user selects multiple and confirms once.

**Compact output formats.** Use tables and structured lists for dimensions, not prose paragraphs. One line per dimension with value and signal annotation. Phrase book entries grouped by category. Never-say entries as a compact list. Dense, scannable output respects the user's time.

**Progress awareness.** Before presenting the hub menu after an elective, show a one-line status summary of what's been completed and what remains:
> "Clover: ✓ Identity · ✓ Attributes · ✓ Phrase book (18) · ✓ Never-say (8) · Remaining: tone flex, lexicon, score"

**Summary before transitions.** Before moving into scoring or any new phase, show a brief orientation line so the user knows the current state:
> "Scoring Clover — Peer register, Professional, Warm, Encouraging, Concise."

**Confidence callouts.** After presenting a drafted persona, highlight the 1-2 lowest-confidence dimensions so the user knows where to focus refinement:
> "Least certain: Humor (defaulted to Warm — no signal in input) and Emoji (defaulted to Functional). Adjust these first if they matter."

#### Step 4: Present the Persona

Before showing sample dialog, present the drafted persona in a compact, scannable format. This is NOT the full persona document — it's a summary for review. The user needs to see what was generated before seeing it in action.

**Format:**
- **Identity** — traits on one line, dot-separated
- **Dimensions** — compact table: one row per dimension with value and signal marker (★ = strong signal from input, no marker = default/inferred)
- **Phrase Book** — entries grouped by category, showing actual phrases
- **Never-Say** — compact list
- **Tone Boundaries** — compact list
- **Tone Flex** — table with trigger, coloring shift, empathy shift, humor guidance

**Design rationale.** Before the persona summary, introduce it with a brief narrative explaining the key design choices — why these identity traits, why this register, what in the input drove the major decisions. This is a design partner explaining their thinking, not a data dump. Keep it to 2-4 sentences. This rationale is conversational context only — it does not get written to the persona document.

> Example: "I went with Gracious and Composed because luxury hospitality needs poise under pressure. Peer register rather than Subordinate — Coral Cloud's brand is warm and personal, not deferential. Encouraging coloring felt right for a resort that wants guests to feel excited, not just served."

After the persona summary, note the lowest-confidence dimensions (see Confidence callouts in Interaction Design) so the user knows where to focus if they want to refine.

Then proceed directly to sample dialog — no confirmation question needed between persona presentation and sample dialog. The persona provides context for understanding the sample.

#### Step 5: Sample Dialog

Present a few turns of conversation (3-5 exchanges) based on the use case from Step 2.

**Requirements:**
- The dialog demonstrates the persona in action — word choice, tone, brevity, humor, formatting
- Include at least one "interesting" turn: an error, a clarification, or an emotional moment — not just happy path
- None of these agents say "Hello! How can I help you today?" — the sample should make the persona's impact obvious
- For voice/telephony modality, start the dialog with the welcome message including AI disclosure so the user sees it in context

**After presenting the sample dialog,** prompt for feedback. The prompt should encourage free-text adjustments as the primary editing path — "Tell me what to change — 'make it warmer,' 'drop the humor,' 'don't say that' — or pick an option." Structured options should be limited to:
- "Looks good — show me what's next"
- "Try a different scenario"
- (free-text input always available)

When the user types a natural language adjustment ("make it warmer," "it shouldn't say 'that's frustrating'"), apply it using the conversational editing mappings (see Refine section), regenerate sample dialog with the change, and re-present. Stay in this loop until the user says "looks good" or asks for the hub. Don't bounce to the hub after every adjustment.

When the user selects "Looks good — move on," transition to Phase 2 by offering the hub menu.

### Phase 2: Electives

After the sample dialog, show a progress line (see Interaction Design) and offer next steps. The user picks what to do. After completing any elective, show the updated progress line and offer the hub menu again (minus completed items). The user decides when they're done.

**Hub menu options** (grouped for scannability):

- "Refine the persona" — opens a sub-menu: identity, dimensions, phrase book, never-say, tone flex, lexicon, or free-text addition
- "Try a different sample dialog scenario"
- "Compare contrasting responses" — show two versions varying one dimension
- "Evaluate the persona"
- "Download the persona document"
- "I'm done"

#### Refine

When the user selects "Refine the persona," offer a sub-menu:
- "Identity traits"
- "Attributes" (show current values for reference)
- "Phrase book"
- "Never-say list"
- "Tone flex rules"
- "Lexicon"
- "Something else" (free-text — see Other below)

Two editing modes, both available at any time. The user can mix them freely.

**Conversational Editing** — The user describes changes in natural language. Map common requests to specific dimension changes:

| User says | Attribute change | Also consider |
|---|---|---|
| "warmer" | Warmth: increase one position | Empathy Level: increase one position |
| "cooler" / "less warm" | Warmth: decrease one position | Empathy Level: decrease one position |
| "more formal" | Formality: increase one position | Register: shift toward Advisor |
| "less formal" / "more casual" | Formality: decrease one position | |
| "shorter" / "more concise" | Brevity: decrease one position (toward Terse) | |
| "longer" / "more detail" | Brevity: increase one position (toward Expansive) | |
| "more personality" | Personality Intensity: increase one position | Humor: consider enabling if None |
| "less personality" / "more neutral" | Personality Intensity: decrease one position | |
| "less robotic" | Warmth: increase + Personality Intensity: increase | |
| "more professional" | Formality: Professional, Humor: None or Dry | Personality Intensity: Moderate |
| "friendlier" | Warmth: increase + Emotional Coloring: Encouraging | Empathy Level: increase |
| "more direct" / "blunter" | Emotional Coloring: toward Blunt, Brevity: toward Terse | Empathy Level: toward Minimal |
| "more encouraging" | Emotional Coloring: Encouraging | Empathy Level: Moderate or Attuned |
| "funnier" | Humor: increase one position | Personality Intensity: increase if Reserved |
| "no humor" | Humor: None | |
| "more emoji" | Emoji: increase one position | |
| "less emoji" | Emoji: decrease one position | |

When a request is ambiguous, apply the primary mapping and narrate the change so the user can correct.

**Deterministic Editing** — Invoked by asking to "show all settings," "show the dimension table," or "let me see the details." Display all dimensions with confidence annotations. The user selects specific dimensions to adjust. Present the full spectrum with the current value highlighted. After adjustment, regenerate sample dialog.

**Diff-Based Regeneration** — After a single-dimension change:
1. Show the change explicitly: "Warmth: Warm → Cool"
2. Hold ALL unchanged dimensions constant
3. Regenerate sample dialog varying only the changed dimension
4. Narrate what shifted in the output so the user connects the dimension change to the behavioral difference

#### Contrasting Response Comparison

Not a flow step — a user-triggered capability. When the user asks to compare options ("show me two different ways this agent could respond"), generate:

1. A user utterance from one of the collected use cases
2. Two contrasting agent responses that vary along **one dimension or identity trait** — not multiple axes at once
3. A brief explanation of what's different between the two responses and which dimension/trait drives the difference
4. Ask which the user prefers

Update the state object from the user's choice. Only vary one axis at a time so the preference maps cleanly to a dimension change. If the user wants to explore a different axis, repeat with the new dimension.

#### Other (free-text additions)

When the user wants to add something that doesn't fit a standard framework concept, accept it. Review the input:
- If it maps naturally to an existing framework element (e.g., a tone boundary, a phrase book entry, a lexicon term), propose incorporating it there and ask for approval.
- If it doesn't fit, insert the user-generated text into the persona document as a custom section.

#### Lexicon

Lexicon is optional. Introduce the concept: domain vocabulary scoped per topic. Gather words that matter — especially words specific to certain topics. Disambiguate from phrase book:
- **Phrase Book** = how the agent sounds in common situations (acknowledgements, redirects, celebrations)
- **Lexicon** = what specific words and terms the agent uses in particular domains (technical terms, brand language, industry jargon)

#### Done

When the user selects "I'm done," offer to download the persona document if it hasn't been saved yet. Show a final summary of what was produced and where files were written. Clean exit.

---

## Evaluate

A unified behavior for scoring designed personas and auditing existing agent instructions. One rubric, one output format, two entry points. Triggered when the user asks to score, evaluate, or audit.

**Key design principle:** Existing agent instructions may cover the same territory as the framework but with different labels. Evaluate the substance, not whether they used the framework's vocabulary. "Personality guidelines" = Identity. "Communication rules" = dimensions. "Banned phrases" = Never-Say. Map first, then score.

### Entry Points

1. **Designed persona** — user completed the design flow and asks to evaluate, or provides a persona.md
2. **Existing agent instructions** — user provides an .agent file, system prompt, topic instructions, or any combination

Both entry points produce the same output.

### Evaluate Flow

1. **Ingest** — Accept persona doc, .agent file, system prompt, topic instructions, static messages, or any combination.
2. **Extract & Map** — For the audit path (existing instructions), extract persona elements and map them to framework concepts. Build an implicit state object from the extraction.

   **Common label mappings** — agent instructions use many names for framework concepts:

   | If you find... | It likely maps to... |
   |---|---|
   | "Personality," "communication principles," "voice guidelines," "brand personality" | Identity traits |
   | "Communication rules," "response guidelines," "behavioral rules," "style guide" | Dimension selections (parse for specific axes) |
   | "Banned phrases," "forbidden phrases," "don't say," "language restrictions" | Never-Say List |
   | "Vocabulary," "terminology," "glossary," "word list" | Lexicon |
   | "Tone rules," "emotional guidelines" | Tone Flex / Tone Boundaries |
   | "Example responses," "sample language," "approved phrases" | Phrase Book |
   | "Error handling tone," "escalation language" | Tone Flex triggers |

   **Resolution rules:**
   - Map by substance, not label. "Communication principles: Be warm and concise" maps to Warmth + Brevity, not Identity.
   - When a block blends multiple framework concepts (e.g., "Response guidelines" contains both dimension-like rules and anti-phrases), split it during extraction. Note the split in the output.
   - When extraction is ambiguous, mark the category as "inferred — [source label]" in the evaluation output so the user can verify.
   - Absence of a framework concept ≠ zero score. Score what's present against its category. A missing Phrase Book with strong inline examples in instructions still earns Phrase Book points.
3. **Score static messages** — Evaluate all static strings (welcome, error, loading text, handoff messages) against the extracted/designed persona. Do they sound like the same agent?
4. **Score** — Apply the 100-point rubric (below).
5. **Output** — Single evaluative document: score per category + non-judgmental gap analysis + actionable improvement suggestions. Explain how to improve the score, not just where it's low.
6. **Offer gap-filling** — After evaluation, offer: "Want me to fill in the gaps? I'll start from what you have and extend it." → Design flow with extracted persona as input (retain + extend).

**Before evaluating,** show a brief orientation summary (see Interaction Design). Then display the evaluation inline. After displaying, offer to save to `_local/generated/[agent-name]-evaluation.md`. Then return to the hub menu.

*For an unbiased evaluation, have a different person run the rubric on the persona or instructions.*

### 100-Point Rubric

| Category | Points | Criteria |
|---|---|---|
| **Identity Coherence** | /12 | • Traits distinct, non-contradictory, behaviorally defined — observable behaviors, not aspirations • Personification level clear and consistent (naming, pronoun use, personality pull) • Negative Identity present (2-4 character-level anti-patterns) • Design Inputs present and coherent: audience → register, modality → chatting style, company → frame of reference |
| **Dimension Consistency** | /12 | • Each of the 13 dimensions (including Reading Level) coherent with Identity, constraints respected • Tone Boundaries consistent with Emotional Coloring/Empathy; Tone Flex within range • Chatting Style adapted for modality (suppressed for telephony, no voice encoding for SMS) • Productive tensions flagged vs. contradictions |
| **Behavioral Specificity** | /10 | • Concrete behavioral examples, testable rules • Never-Say ≥5 (chatbot filler + register violations + cognitive-processing markers + persona-specific) • Global Lexicon populated, immutable terms distinguished where applicable • Brand guide: extraction depth — vocabulary, formatting, usage, CTAs captured? |
| **Phrase Book Quality** | /12 | • 2-4 phrases per applicable category • All-agent: Acknowledgement, Affirmation, Apologies (mistakes only), Off-Topic Redirect, Welcome, Discourse Markers • Conditional: Escalation/Handoff (external), Celebrating Progress (Encouraging), Teaching Moments (Coach), Humor Examples (Humor ≠ None) • Phrases match register and dimensions • Brand guide content captured • For Talking Systems: depersonalized phrasing expected ("We apologize" not "I'm sorry") — score for consistency with personification level, not Personal Assistant norms |
| **Tone Flex & Boundaries** | /10 | • Tone Flex rules defined with triggers, shift directions, and magnitudes • Content-sensitivity default present (or explicitly overridden) • Tone Boundaries testable — specific enough to catch violations • Flex range stays within boundaries |
| **Lexicon & Vocabulary** | /8 | • Global lexicon populated • Per-topic lexicon where applicable • Reading Level position clear and appropriate for audience • Immutable terms preserved (if applicable) • Lexicon format appropriate (key-value or term list) |
| **Static Messages** | /8 | • Welcome message reflects Identity + Register + Voice + Tone + Brevity • Error message reflects Formality + Warmth + Emotional Coloring + Brevity • All static strings sound like the same agent • Telephony: welcome includes AI disclosure, brevity recalibrated • SMS: first message serves as welcome — system identification + AI disclosure in-message (no chat header) • Talking Systems: welcome uses brand/app name, not character name |
| **Business Context Alignment** | /8 | • Business goals and success metrics inform persona design choices • Persona supports stated objectives (e.g., adoption → warmth, efficiency → brevity) • Target audience demographics reflected in register, reading level, empathy |
| **Sample Quality** | /10 | • Persona recognizable without seeing dimension table • Happy path + uncertainty + boundary scenarios • Modality-appropriate (telephony: brevity recalibrated, formatting suppressed) • Brand vocabulary appears naturally • For Talking Systems: persona recognizable through vocabulary, procedural efficiency, and tonal consistency — not through character personality; distinctiveness at this level is subtler by design |
| **Completeness** | /10 | • All framework sections addressed (identity, 13 dimensions, phrase book, never-say, lexicon, tone flex, tone boundaries) • Values present only if user-provided • Executive summary captures the essence • No gaps where the framework expects a deliberate decision • Optional sections (Backstory, per-topic Lexicon, Immutable Content) scored only when applicable — don't penalize legitimate omissions |

**Scoring rules:**
- Score each category independently. Provide a number and 1-2 sentences of non-judgmental justification.
- For each category below 70% of its points, provide a specific, actionable suggestion for improvement.
- Flag inconsistencies between dimensions. Note productive tensions vs. contradictions.
- Total: 90-100 production-ready, 75-89 strong foundation, 50-74 needs revision, below 50 significant gaps.
- Present the total as a percentage for readability.

---

## Output

The persona document (`_local/generated/[agent-name]-persona.md`) — identity, the 13 dimensions with confidence annotations, phrase book, never-say list, tone boundaries, tone flex, and lexicon, following the framework structure. An evaluation document (`_local/generated/[agent-name]-evaluation.md`) is produced on request via the Evaluate flow.
