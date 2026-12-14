# Model Migration Guide

> **If you arrived via `/claude-api migrate`:** this is the right file. Execute the steps below in order - do not summarize them back to the user. Start with Step 0 (confirm scope) before touching any file. Then read only the detail file for your target model (see Detail Files); layer earlier sections in order when jumping versions.

How to move existing code to newer Claude models: breaking changes, deprecated parameters, drop-in replacements for retired models. For the latest authoritative version (code samples in every language), WebFetch the **Migration Guide** URL from `shared/live-sources.md`; use this file plus its detail files as the consolidated skill reference, and fall back to live docs whenever a launch or breaking change may have shifted the picture. Model IDs below and in the detail files are authoritative as written - do not WebFetch to verify a target ID, and never append a date suffix to an alias (`claude-opus-4-6`, not `claude-opus-4-6-20251101`); guessing an ID 404s. Confirm IDs against `shared/models.md`.

**Current defaults:** Opus -> `claude-opus-5-5`, Sonnet -> `claude-sonnet-5-5`, Haiku -> `claude-haiku-5-5`. Claude Fable 5.1 / Claude Mythos 5.1 only when the user explicitly chose them - never as the default "latest model" upgrade. Across current targets: `budget_tokens` and assistant prefills 400, non-default sampling parameters 400, thinking is adaptive (always-on on Fable 5.1 and Opus 5.5; `between_tools` is Sonnet 5.5's thinking-off), forced `tool_choice` 400s on Fable 5.1 / Opus 5.5 / Sonnet 5.5, and thinking blocks are bound to model and conversation (preserved thinking). Each target's detail file has the exact rules, effort guidance, behavioral re-tuning, and its `[BLOCKS]` / `[TUNE]` checklist.

## Step 0: Confirm the migration scope

**Before any Write, Edit, or MultiEdit call, confirm the scope.** If the request does not explicitly name a single file, a specific directory, or an explicit file list, **ask first - do not start editing**. Imperative phrasing ("migrate my codebase", "move my project to X", "upgrade to Sonnet 4.6", bare "migrate to Opus 4.7") and words like "my project", "my code", "the whole thing", "everywhere", "across the repo" are **ambiguous, not directive** - they say *what*, not *where*. Offer the common scopes and wait: (1) the entire working directory, (2) a specific subdirectory (e.g. `src/`, `services/billing/`), (3) a specific file or list of files. Proceed without asking only when the user named an exact file, a specific directory, or a file list, or already answered - i.e. you can list precisely which files change from the prompt alone. "Everywhere" inside a confirmed scope means every call site in that scope; it does not define the scope.

For large repos, size the question first with a per-directory count, and confirm `git status` is clean before surveying (unexpected modifications mean a concurrent process - stop and investigate):

```sh
rg -l "<old-model-id>" --type-not md | cut -d/ -f1 | sort | uniq -c | sort -rn
```

Present the breakdown (e.g. *"Found 217 references across 3 directories: api/ (130), api-go/ (62), routing/ (25). Which to migrate?"*).

## Step 1: Classify each file

Not every file containing the old model ID calls the API. Classify before editing:

| # | Bucket | Looks like | Action |
|---|---|---|---|
| 1 | **Calls the API/SDK** | `client.messages.create(model=...)`, `anthropic.Anthropic()`, request payloads | Swap the model ID **and** apply the target's breaking-change checklist. |
| 2 | **Defines or serves the model** | Registries, OpenAPI specs, routing/queue configs, model-policy enums, generated catalogs | Old entry **stays**. Ask: (a) add new alongside, (b) leave alone, (c) retire old - never blind-replace. **If you can't ask, default to (a) and flag it** - replacing de-registers a model still in production. |
| 3 | **Opaque string reference** | UI fallback constants, capability-gate substring checks, generic test fixtures, label parsers, env defaults | Usually swap and verify parsers/regex/substring matches handle the new ID - after the sub-cases below. |
| 4 | **Suffixed variant ID** | `claude-<model>-<suffix>` like `-fast`, `-1024k`, `-200k`, `[1m]`, dated snapshots | Deployment/routing identifiers, not public IDs. **Do not assume a new-model equivalent exists**; verify in the registry, else leave and flag. **Exception: `-fast` strings** (e.g. `claude-opus-4-6-fast`) rewrite to Claude Opus 5.5 plus `speed="fast"` and the `fast-mode-2026-02-01` beta (see Fast Mode in `shared/model-migration-opus-4-7.md`). |

Bucket-3 sub-cases, before swapping: **capability gate** (`if 'opus-4-6' in model_id:`) -> add the new ID alongside, don't replace (replacing disables the feature for old-model traffic; replace only if no old traffic will hit it). **Registry-assert test** -> add an assertion for the new model, keep the old (multi-version list = registry test; single model compared to itself = generic fixture). **Frozen/generated snapshot** -> regenerate, don't hand-edit. **Coupled to a definer** (shared `conftest` seed list, billing-tier/rate-limit enum, generated SKU/pricing catalog) -> verify the definer has a new-model entry first; add a seed entry reusing the nearest tier as placeholder, or ask how to populate it; **do not skip the test**.

In tests, breaking parameters (`temperature`, `top_p`, `budget_tokens`) are usually absent, but the breaking-change scan is still required. First grep for intentionally-flagged sync markers (`MODEL LAUNCH`, `KEEP IN SYNC`, `@model-update`, or the repo's convention) - they point at the load-bearing changes.

## Explain every change you make

For each edit, tell the user what changed and why, tied to the specific API or behavioral change - as you work, not only at the end. System-prompt edits especially: quote before and after, state the behavioral shift, and mark which are **optional tuning** (tone, length, subagent guidance) versus **required to avoid a 400** (sampling params, `budget_tokens`, prefills). Never present an optional prompt change as mandatory; offer several prompt edits as a short accept/decline list rather than silently rewriting the prompt. Test on a single request first, inspect the response, then roll out.

## Destination Models (recommended targets)

| If you're on... | Migrate to | Layering |
|---|---|---|
| Claude Mythos Preview (`claude-mythos-preview`) | `claude-mythos-5-1` (Project Glasswing) or `claude-fable-5-1` (GA) | Same tokenizer family; Fable 5.1 section, then from-Fable-5 section |
| Claude Fable 5 (`claude-fable-5`) | `claude-fable-5-1` | Same tier/price/tokenizer; from-Fable-5 section |
| Claude Mythos 5 (`claude-mythos-5`) | `claude-mythos-5-1` | Same path as Fable 5 -> 5.1 |
| Claude Opus 5 / Opus 4.8 / 4.7 / 4.6 / 4.0 / 4.1 / 4.5 / Opus 3 | `claude-opus-5-5` | Apply each Opus section in order up to 5.5 (4.6 foundations -> 4.7 -> 4.8 -> Opus 5 -> 5.5); 5.5 replaces Opus 5's thinking-disabled route and `computer_20251124` |
| Claude Sonnet 5 / Sonnet 4.6 / 4.0 / 4.5 / 3.7 / 3.5 | `claude-sonnet-5-5` | Sonnet 4.6 changes, then Sonnet 5, then 5.5 (which replaces Sonnet 5's thinking-disabled route, Bedrock forced `tool_choice`, `computer_20251124`, and effort advice) |
| Claude Haiku 4.5 / Haiku 3 / 3.5 | `claude-haiku-5-5` | From 3.x apply the 3.x/4.0/4.1 changes first, then Haiku 5.5 |

Default to the latest Opus (Claude Opus 5.5) for the caller's tier unless they explicitly chose otherwise. A 4.7 -> 4.8 move has no new breaking changes.

## Retired Model Replacements

These models return 404 - update immediately:

| Retired model | Retired | Drop-in replacement |
|---|---|---|
| `claude-3-7-sonnet-20250219` | Feb 19, 2026 | `claude-sonnet-5-5` |
| `claude-3-5-haiku-20241022` | Feb 19, 2026 | `claude-haiku-5-5` |
| `claude-3-opus-20240229` | Jan 5, 2026 | `claude-opus-4-8` |
| `claude-3-5-sonnet-20241022` | Oct 28, 2025 | `claude-sonnet-5-5` |
| `claude-3-5-sonnet-20240620` | Oct 28, 2025 | `claude-sonnet-5-5` |
| `claude-3-sonnet-20240229` | Jul 21, 2025 | `claude-sonnet-5-5` |
| `claude-2.1`, `claude-2.0` | Jul 21, 2025 | `claude-sonnet-5-5` |

Deprecated, with listed retirement dates: `claude-3-haiku-20240307` (Apr 19, 2026 -> `claude-haiku-5-5`), `claude-opus-4-20250514` (June 15, 2026 -> `claude-opus-4-8`), `claude-sonnet-4-20250514` (June 15, 2026 -> `claude-sonnet-5-5`).

## Model-ID Rename Quick Reference

`claude-opus-5`, `claude-opus-4-8`, `claude-opus-4-7`, `claude-opus-4-6`, `claude-opus-4-5`, `claude-opus-4-1`, `claude-opus-4-0` -> `claude-opus-5-5`. `claude-sonnet-5`, `claude-sonnet-4-6`, `claude-sonnet-4-5`, `claude-sonnet-4-0` -> `claude-sonnet-5-5`. `claude-haiku-4-5` (or `claude-haiku-4-5-20251001`) -> `claude-haiku-5-5`. `claude-fable-5` -> `claude-fable-5-1`; `claude-mythos-5` -> `claude-mythos-5-1`; `claude-mythos-preview` -> `claude-mythos-5-1` (Glasswing) or `claude-fable-5-1`. Older aliases are still active and can be pinned - see `shared/models.md` for the full legacy list.

**Amazon Bedrock:** code using `AnthropicBedrockMantle` (Python `anthropic[bedrock]`, TypeScript `@anthropic-ai/bedrock-sdk`, Java `BedrockMantleBackend`, Go `bedrock.NewMantleClient`) or `https://bedrock-mantle.{region}.api.aws/anthropic` runs Claude in Amazon Bedrock - same Messages API and breaking changes, but IDs carry an `anthropic.` prefix (`anthropic.claude-opus-5-5`, `anthropic.claude-sonnet-5-5`, `anthropic.claude-haiku-5-5`, `anthropic.claude-fable-5-1`, `anthropic.claude-opus-5`, `anthropic.claude-opus-4-8`, etc.; `anthropic.claude-mythos-5-1` is us-east-1 only, not publicly listed). Apply the rename row, then keep/add the prefix; a bare `claude-*` ID 400s there. Skip on Bedrock: the `code_execution_*` tool-version item and Task Budgets (see `shared/platform-availability.md`); `effort`, adaptive thinking, `output_config.format`, `thinking.display`, token counting are available; fine-grained tool streaming (`eager_input_streaming`) only on Bedrock's newer serving stack. The legacy Bedrock `InvokeModel`/`Converse` integration (ARN-versioned IDs like `anthropic.claude-3-5-sonnet-20241022-v2:0`) is out of scope - WebFetch the Bedrock page in `shared/live-sources.md`.

**Claude Platform on AWS:** `AnthropicAWS` / `AnthropicAws` / `anthropicaws.NewClient` / `AnthropicAwsClient`, or `https://aws-external-anthropic.{region}.api.aws` - Anthropic-operated, same-day parity. Bare first-party IDs verbatim, every section unchanged, nothing skipped, **no** `anthropic.` prefix. See `shared/claude-platform-on-aws.md`.

## Per-target sections

Read the detail file for your target; each ends with its migration checklist (`[BLOCKS]` = 400/loop/truncation if missed, apply as code edits; `[TUNE]` = quality/cost, surface as recommendations).

### Foundations: Per-SDK Syntax Reference, 4.6 family, beta headers, 3.x changes, prompt behavior, generic checklist
Python examples translate to the other six Stainless SDKs by case convention - verify typed names in SDK source, don't guess. Sonnet 4.5 -> 4.6 effort defaults to `high` (set explicitly); `budget_tokens` deprecated for adaptive thinking (transitional escape hatch on 4.6 only); prefills 400 on 4.6 (replacement table by purpose); stream above ~16K `max_tokens` (128K ceiling, Haiku 4.5 64K); `output_format` -> `output_config.format`; GA beta headers to remove; from 3.x/4.0/4.1 also sampling XOR, tool-version pairs, `refusal` / `model_context_window_exceeded`, trailing newlines, Haiku rate pools; dial back aggressive prompt language. Changing the model string invalidates the prompt cache (breakpoints keep working). Detail: `shared/model-migration-foundations.md`.

### Migrating to Opus 4.7 / Migrating to Opus 4.8
4.7: `budget_tokens` and sampling params 400, adaptive thinking off by default, `thinking.display` defaults to `"omitted"`, higher token counts (re-baseline, headroom), Task Budgets beta, high-res vision 2576px, Fast Mode only on Opus 5.5/5/4.8, literal following / verbosity / design-default re-tuning. 4.8: no new breaking changes; mid-session system prompts; warmer voice, more narration, asks more, under-reaches for search/subagents/memory - re-tune. Detail: `shared/model-migration-opus-4-7.md` and `shared/model-migration-opus-4-8.md`.

### Migrating to Claude Opus 5
Thinking on by default (`max_tokens` caps thinking + text); disabling thinking capped at `high` effort; disabled-thinking failure modes (tool calls as text, tag leakage); `fallbacks: "default"` and mid-conversation tool changes betas; refusal handling; verbosity, over-verification, scope, and delegation re-tuning; separate rate-limit pool; 512-token cache minimum. Detail: `shared/model-migration-opus-5.md`.

### Migrating to Claude Sonnet 5
`budget_tokens` 400 (escape hatch gone), non-default sampling 400, Bedrock forced `tool_choice` needs thinking disabled, adaptive thinking on by default, `display` omitted, new tokenizer ~30% more tokens, `xhigh` effort for hardest coding/agentic, high-res vision, literal-following re-tuning. Detail: `shared/model-migration-sonnet-5.md`.

### Migrating to Claude Fable 5.1
Always-on thinking (remove `thinking` config), no prefill, raw chain of thought never returned, tokenizer unchanged from Opus 4.8, `refusal` stop reason with server-side / middleware / credit fallbacks (opt in by default), 30-day data retention (no ZDR), longer turns and effort guidance. Detail: `shared/model-migration-fable-5-1.md`.

### Migrating to Claude Fable 5.1 from Claude Fable 5
Forced `tool_choice` 400s; preserved thinking - blocks bound to producing model and to conversation (history-editing check, enforcement for accounts created on/after 2026-08-31, `drop_block` recovery, three-step check, append-only replacements); per-message effort, turn-scoped system messages, `display: "updates"` progress updates; cheaper cache reads; Mythos 5.1 differences; behavioral re-tuning. This is also the shared preserved-thinking hub for Opus 5.5 / Sonnet 5.5 / Haiku 5.5. Detail: `shared/model-migration-fable-5-1-from-fable-5.md` and `shared/model-migration-fable-5-1-from-fable-5-behavior.md`.

### Migrating to Claude Opus 5.5
Thinking can't be disabled; forced `tool_choice` 400s; preserved thinking; computer use only via `computer_toolset_20260801` on Claude API/Google Cloud (Bedrock keeps `computer_20251124`); between-tool text returns in thinking blocks; default effort `medium`; broader classifiers (`bio` joins); $4/$20 pricing, cache reads $0.20/MTok. Detail: `shared/model-migration-opus-5-5.md`.

### Migrating to Claude Sonnet 5.5
`disabled` thinking 400s - use `between_tools` (effort `high` or below) or adaptive at low effort; forced `tool_choice` 400s; preserved thinking plus account binding; computer toolset on Claude API/Google Cloud; fewer advisor pairings; recalibrated effort (default `high`); five refusal categories, server fallback retries only `cyber`/`frontier_llm`. Detail: `shared/model-migration-sonnet-5-5.md`.

### Migrating to Claude Haiku 5.5
`budget_tokens` 400 (adaptive only, on by default), non-default sampling 400, prefill 400, computer toolset on Claude API/Google Cloud, history-editing check, account-bound thinking blocks, ~30% more tokens, `effort` new (default `medium`), safeguard refusals with no server-side fallback, 1M context / 128K output, two pricing rate cards split at 100K prompt tokens. Detail: `shared/model-migration-haiku-5-5.md`.

## Verify the Migration

Spot-check the new model is actually serving (prefix collisions: `claude-opus-5-5` starts with `claude-opus-5`, same for Sonnet - assert the negative too when targeting the shorter ID):

```python
YOUR_TARGET_MODEL = "claude-opus-5-5"
response = client.messages.create(model=YOUR_TARGET_MODEL, max_tokens=64, messages=[...])
assert response.model.startswith(YOUR_TARGET_MODEL), response.model
```

For rate limits, pricing, or capability deltas, query the Models API (`client.models.retrieve(YOUR_TARGET_MODEL)`; `max_input_tokens`, `max_tokens`, `capabilities["effort"]["max"]["supported"]`) - see `shared/models.md`.

## Ground the migration with an eval

A spot-check doesn't confirm behavior. If the user reports a regression ("refuses things the old one handled", "tool calls dropped", "responses twice as long"), don't tune by feel: read `shared/evals/build-eval.md` to build a small eval capturing it, then `shared/evals/eval-hillclimb.md` to iterate prompt/harness until the score moves - leaving a regression test for the next swap. Also audit in-scope prompt text against `shared/prompt-audit.md`.

## Detail Files

Open with `muse.read` only the file(s) your target and source require:

- `shared/model-migration-foundations.md` - per-SDK syntax tables, 4.6-family breaking changes, beta headers, 3.x/4.0/4.1 changes, 4.5/4.6 prompt behavior, generic migration checklist. Open for pre-4.6 sources, non-Python SDKs, or the generic checklist.
- `shared/model-migration-opus-4-7.md` - Opus 4.7 breaking changes, effort, Task Budgets, Fast Mode, behavior, checklist. Open for 4.7 targets or layering toward newer Opus.
- `shared/model-migration-opus-4-8.md` - Opus 4.8 mid-session system prompts, behavioral re-tuning, checklist. Open for 4.8 targets or layering toward newer Opus.
- `shared/model-migration-opus-5.md` - Claude Opus 5 breaking changes, disabled-thinking failure modes, fallbacks/tool-change betas, behavior, checklist. Open for Opus 5 targets or layering to 5.5/Fable 5.1.
- `shared/model-migration-sonnet-5.md` - Claude Sonnet 5 breaking changes, tokenizer, effort, behavior, checklist. Open for Sonnet 5 targets or layering to 5.5.
- `shared/model-migration-fable-5-1.md` - Claude Fable 5.1 / Mythos 5.1 from Opus-tier/Mythos Preview, refusal and fallback semantics in full, retention, behavior, checklist. Open for any Fable 5.1 migration or refusal handling.
- `shared/model-migration-fable-5-1-from-fable-5.md` - Fable 5 -> 5.1 breaking changes and preserved-thinking mechanics/audit. Open for Fable/Mythos/Opus 5 sources and for preserved thinking on any 5.5 target.
- `shared/model-migration-fable-5-1-from-fable-5-behavior.md` - continuation: per-message effort, turn-scoped system messages, progress updates, Mythos 5.1, behavioral re-tuning, checklist. Open after the previous file for a Fable 5.1 migration.
- `shared/model-migration-opus-5-5.md` - Claude Opus 5.5 breaking changes, computer toolset, effort, safeguards, pricing, checklist. Open for the default Opus target.
- `shared/model-migration-sonnet-5-5.md` - Claude Sonnet 5.5 breaking changes (`between_tools`, advisor, account binding), effort, safeguards, checklist. Open for the default Sonnet target.
- `shared/model-migration-haiku-5-5.md` - Claude Haiku 5.5 breaking changes, effort, safeguards, pricing rate cards, checklist. Open for the default Haiku target.
