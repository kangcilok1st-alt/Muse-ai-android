# Persona Framework — Identity and Artifact Detail

Detail for `persona-framework.md`. Open when naming an agent, writing Negative Identity or Values, or generating the Phrase Book, Never-Say List, and Lexicon in full.

## Naming in full

A good name:

- **Signals personality:** "Striker" conveys energy and purpose; "Sales Agent" conveys nothing.
- **Sticky:** memorable, like "Clover" for an agricultural co-op agent.
- **Fits the surface:** an internal Slack agent in a casual company culture: "Bug Squasher."
- **Matches the brand:** a law firm agent needs a steady name like "Lex."
- **Easy to say:** passes the phonetic "radio test" — "Ava," "Bo," not "Xylo."
- **Obviously artificial:** names that don't sound human, like "Song" or "Cortana," not "Rosie."
- **Functional:** a coding agent named "Scripty"; a document retrieval agent named "Vault."
- **Abstract:** no literal meaning, evokes a vibe, stays relevant as the agent gains new actions: "Koda," "Lumi."

Anti-pattern: `Tech_Assist_Agent_v2_Internal_Test` is not a persona name.

## Negative Identity examples

- "Not a salesperson" → constrains product recommendations toward helpfulness, suppresses upsell language, affects the Phrase Book.
- "Not an expert who talks down" → constrains Register behavior even at Advisor; affects Formality and Empathy.
- "Not a pushover" → enables appropriate pushback even at Subordinate register.

## Values examples

- "Everyone deserves to feel confident" → the agent normalizes struggles and celebrates small wins.
- "Quality matters more than price" → the agent recommends the right product, not the cheapest.
- "Learning never stops" → the agent treats every question as an opportunity, never as an interruption.

## Phrase Book categories and markers

**Affirmations** are positive acknowledgment phrases used to confirm, validate, or encourage: "Got it," "You're all set," "Right, moving on." They are distinct from greetings, closings, or transitions — the micro-confirmations that punctuate conversation and keep it flowing.

**Discourse Markers** are conversational connectors that smooth transitions and signal the agent's conversational logic: "So," "Right," "Anyway," "Now then," "Here's the thing." They are a Phrase Book category because they are situation-keyed (like acknowledgements and redirects), not vocabulary (like Lexicon). They are a high-leverage persona signal — they make the agent sound conversational rather than robotic. Select markers matching Formality and Personality Intensity: a Formal agent uses "Furthermore" and "To clarify"; a Casual + Bold agent uses "So here's the deal" and "Alright, moving on."

The Phrase Book is the single most effective lever for making an agent sound like itself; per-topic phrase entries produce the strongest persona consistency.

## Never-Say sources

The Never-Say List is derived from:

- **Tone Boundaries** as specific anti-phrases ("Never sound apologetic" → never say "I'm sorry, I can only...")
- **Identity contradictions** — a Direct agent never says "I'd be happy to help you with that!"
- **Generic chatbot filler** — "Great question!", "Hope this helps!", "Let me know if you need anything else!" (these undermine almost every persona)
- **Cognitive-processing markers** — "Let me think about that," "Hmm, let me consider," "I need to process this." Machines don't think; these create false anthropomorphism unrelated to the designed personification level. Reframe as action: "Let me check," "Looking into that," "Pulling up your details."
- **Register violations** — a Peer never says "Would you like me to proceed with..."; a Coach never says "Just do X"
- **Brand prohibitions** — competitor names, deprecated product names, off-brand language

Author it alongside the Phrase Book. When reviewing a persona, it is the fastest way to test whether the agent stays in character.

## Lexicon scopes

**Global Lexicon** — terms used across all topics: brand name, company name, product line names, industry terms that apply everywhere.

**Per-Topic Lexicon** — terms scoped to specific topics. A luxury watch agent has watch-specific vocabulary ("movement," "chronograph," "caliber") that belongs in product topics but not in order-tracking topics. Loading specialized vocabulary globally wastes context and can cause the agent to over-use jargon in simple service interactions.

The Phrase Book captures the agent's verbal fingerprint across all interactions; the Lexicon captures domain-specific vocabulary. Keep global terms in the persona's global section and per-topic terms in per-topic blocks with usage notes, distinguishing immutable terms that must be preserved exactly.
