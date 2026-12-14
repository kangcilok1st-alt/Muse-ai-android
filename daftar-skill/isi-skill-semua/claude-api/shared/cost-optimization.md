# Cost Optimization — Cutting Spend per Completed Task

> **If you arrived via `/claude-api cost-optimize`:** execute the steps below in order rather than summarizing this guide back to the user. Presenting the profile, ranked plan, and findings is part of execution. Start at Step 0 and finish with Step 4's two deliverables: the cost profile and the changes.

Optimize **cost per completed task, not cost per token**. A higher-priced model can be cheaper if it finishes in fewer turns; a cheaper model that fails bills its tokens, the retry, and downstream failure costs. Judge cost and quality together.

Order is load-bearing:

- **Free wins first** — prompt caching (permanent), input-token hygiene including a prompt audit, loop hygiene, output-token hygiene, batch processing. These lower pay without lowering quality.
- **Tradeoffs last** — budgets, effort, model choice, multi-model architectures. Each exchanges cost for intelligence; overshooting costs quality free wins never touch.

`prompt-audit` (`shared/prompt-audit.md`) audits only the prompt surface; this holistic pass runs it as sub-lever §2.2. With an eval, levers become a hillclimb: one change at a time, keep or revert (Step 3). Measured expectations are directional (sources at end); fetched pages win over this file for figures, and the Preserved thinking page governs valid history edits (§2.1) over cost-guide/cookbook prune recipes.

## Step 0: Scope, quality bar, baseline

Interactive by design: missing context or real spend is worked through with the user, not assumed or one-shot. State all three atop the report (baseline may read "pending Step 1").

1. **Scope and platform.** Named files/directories, else every place the project calls the Claude API (request builders, agent loops, batch jobs). Separate traffic classes (interactive vs nightly are different workloads even on one key); profile, ranking, and validation run per class — blended "cost per task" means nothing. Establish platform (first-party, Claude Platform on AWS, Bedrock, Vertex, Foundry); availability filters which levers exist.
2. **Quality bar.** Find the eval/test/outcome checks. If none, say so prominently: savings cannot be told from regressions. Do not stop — free wins are safe to propose — but mark every tradeoff "needs an eval before applying" and ask what outcome check the user can provide. An eval validates only the class it covers; mark uncovered paths the same. Manual user review gates free wins, never clears a tradeoff. Step 3 gives the no-eval endgame and minimal eval recipe.
3. **Baseline cost per task**, cheapest honest number first:
   - **From history, free:** Admin API usage/cost reports (dollars from reports, per-task denominator from user or app logs), or roll up the app's logged `usage` per task, not per request. Four token classes at own rates: regular input, cache writes (1.25x input for 5-minute, 2x for 1-hour), cache reads (model-dependent fraction of base input), output. Take multiplier values from the fetched pricing page, not memory.
   - **From a baseline run, paid:** run the eval, or replay a representative sample of real requests. State expected cost (from Step 1 estimates and live pricing; "estimated — pending Step 1" is acceptable first) and **get approval before running**. If declined, estimate from code and any Console bill figure, label it an estimate, continue.

**Fetch before you size.** Before any figure enters report/code, WebFetch **Pricing** and **Cost Optimization** from `shared/live-sources.md` in one turn; also Preserved thinking if a lever edits history/`system`/`tools`. Record pages/dates, cite beside figures; remembered rates are not a source. Fetch fails: say so, derive rates Admin cost÷usage or ask user, size in relative buckets; memory numbers only if user insists, labeled "unverified — from memory" everywhere.

For token counting see `shared/token-counting.md` (`count_tokens` runs no inference). Sanity-check an estimated baseline against any known monthly bill; divergence usually means multi-turn history growth the single-turn estimate missed.

## Step 1: Profile where tokens go

Measure when access allows; else read code. Workload shape, not the lever list, decides what pays. Full endpoint parameters, code-profile checklist, cache-hit estimation, and ceiling formulas: `shared/cost-optimization-measurement.md` — open it before profiling or ranking.

- **Admin API (preferred).** With an Admin key (`sk-ant-admin01-...`, not for individual accounts), pull usage/cost reports — no tokens consumed; they split uncached input, cache reads, 5m/1h creation, output, and dollars by model/cost/token type. Enterprise uses Analytics API; unavailable on Claude Platform on AWS (ask for Console totals); Bedrock/Vertex/Foundry not listed — use app logs or platform billing. Verify footprint matches audited code: reports cover the whole org and shared keys blend projects, making per-project/post-cutover reads unattributable. Scope by key/workspace or recommend per-project keys. Effort follows audited spend, not org blend.
- **Estimate from code** for structural facts: prefix/dynamic interpolation, inlined reference, tool-schema tokens, loop depth/results, media, output/`max_tokens`, model/effort incl. unset defaults (SKILL.md → Thinking & Effort; never assume defaults/support/availability), cache markers/meters, latency tolerance, premium parameters, billed refusals, dynamic-workflow plans.
- **Ask for app `usage` logs first.** Before ranking on estimates, ask whether the app logs `response.usage` per request and request a representative day. That measures cache hit rate, input/output split, and thinking spend at zero API cost. Use `usage.output_tokens_details.thinking_tokens` where present; sum `usage.iterations` for server-side steps such as compaction. No logging yet: adding it is itself a free-win diff.
- **Rank levers.** Quote by data tier: Admin → dollar range `measured`; app logs/reported bill → % of bill; code read → relative buckets only. Drop unsupported platform levers to "skipped" (`shared/platform-availability.md`). Deflate overlapping ceilings so shortlist never sums past bill. Present as **ranked by savings ceiling, not application order**, with evidence and a stopping point; small/non-repaying levers earn no eval cycle. "Nothing worth changing" on a small bill is success. Expectations are planning numbers, Step 3 is results.

## Step 2: Work levers in order

Free wins apply directly only if edits were asked; bare invocation proposes. Tradeoffs (§2.6 on) need explicit acceptance with measured quality cost. Every model run spends money: approve per run or as Step 3 budget. Confirm multipliers on Pricing. Open the relevant detail file before proposing a diff.

### 2.1 Prompt caching — first, stays on

Turns resend the growing conversation (cost ~square of turns); caching reprices the prefix at cache-read rate. Follow `shared/prompt-caching.md`; do not improvise markers.

- Largest single lever Anthropic measured; several-fold agent-loop cuts at high hit rates.
- Many independent conversations sharing a static prefix (or layers changing at different rates): explicit breakpoint on the static prefix plus top-level automatic caching for the tail. Automatic alone only amortizes within one conversation and can be a pure surcharge.
- 1-hour TTL (2x write vs 1.25x) only when loops wait on humans; decide from start-to-start gap distribution, not average. A `max_tokens: 0` keep-alive can beat it for pauses well short of an hour.
- Audit breakers: dynamic content above a breakpoint; changing `thinking`/top-level `effort`, output format, `speed`, task budget; context editing; dropped thinking; model switches. Prefer append-only forms (mid-conversation `role: "system"`, `tool_addition`/`tool_removal`, turn-scoped reminders); make unavoidable changes where cache already breaks.
- **Preserved thinking:** on checked models, edits to `system`/`tools`/earlier messages invalidate reasoning and cache. Keep `system`/`tools` fixed, `messages` append-only; deploy to new conversations only, else report in-flight cold miss/rejection risk. Checked models/accounts: `https://platform.claude.com/docs/en/build-with-claude/preserved-thinking.md`; fixes via `preserved-thinking-migration`.
- Re-check minimum cacheable prefix after model change. Verify from usage after every prompt change: warmed loops read most input from cache, creation ~one turn. Localize breakers via cache diagnostics or payload diff; unique payload/concurrent-batch misses are not breakers. No history: ship two-identical-request probe (detail), approval/scratch rules apply.

### 2.2 Input tokens — progressive disclosure

Send what the task needs; let the model fetch the rest. Each has a skip-when in the detail file.

- Large reference doc every prompt → behind a tool/skill, retrieved on demand. Skip if most calls use most of it (cached prefix is cheap) or eval shows misses on rules now fetched.
- Tool recaps in system prompt → delete; schemas already render.
- Many/heavy tool schemas → tool search with `defer_loading`; pays past roughly 10K schema tokens.
- Images/PDFs full resolution → pre-downscale (vision tokens scale with pixel area, ~1 per 28×28 patch; 1280×720 caps near 1,200 tokens — verify in Vision docs).
- Large tables/artifacts inlined → Files API + code execution; skip when nothing to extract/compute.
- Fetched pages → dynamic filtering. Chained calls with unimportant intermediates → programmatic tool calling (24% fewer input tokens reported). Broad data-dump tools → narrow accessors with `limit`/`fields`/`date_range`. Unbounded user input → token-counting ingestion gate.
- Prompt text → run `prompt-audit` here; stale prompts make newer models over-work for no accuracy gain. Skip if surface is small and recently audited.

Caveat: smaller prefix ≠ cheaper task — deferred context can cost discovery turns. Validate on the eval. These edits touch `system`/`tools`: new conversations only where possible, else report the in-flight cost (§2.1).

### 2.3 Agent-loop hygiene

Only for deep loops with bulky accumulating results; short loops make this pure overhead.

- **Context editing is a context-window tool, not a savings lever** — each clear rewrites cached conversation and measured cost exceeded savings. Trigger high, clear in few large batches (`clear_at_least`). Server-side clearing/compaction does not count as an edit under preserved thinking; client-side trimming does.
- **Compaction** pays only in long sessions (roughly a third off the long measured run, nothing on the short). Custom `instructions` replaces the default summarization prompt — keep task-critical state. Summarization is billed (`usage.iterations`).
- **Client-side pruning** at phase boundaries is gated on preserved-thinking models: there it invalidates later thinking with no workaround — size results before first send, clear server-side, or drop later thinking blocks. Elsewhere keep the array byte-identical between prunes so each prune is one cold miss.
- **Subagents** for self-contained bulky steps return one line, optionally cheaper model; skip when the decider needs intermediates. Fresh prefix, no shared cache.

### 2.4 Output tokens

- `max_tokens` is a backstop, not a tuning knob — the model never sees it; hitting it truncates mid-thought. Tight caps cut attempts without improving cost per solved task. Set 64,000 for agentic work (up to model maximum where one cut-off is costly; a value recommended on the Effort page replaces 64,000), stream large responses, treat `stop_reason: "max_tokens"` as a failed attempt.
- Shorten visible output by specifying exact shape, ideally with an example. Shorten reasoning with effort (§2.6), not `max_tokens` or unchecked thinking-off — some models 400 on disabled/budgeted `thinking`; check SKILL.md → Thinking & Effort first.
- Stop-sequence sentinel (e.g. `<CANNOT_REVIEW>`) for content-aware early exit.

### 2.5 Batch processing

50% off every token incl. cache reads/writes. Second-largest free lever for unattended work. Async within 24h (expiry, not SLA); user-facing stays synchronous. Single-shot, no tool loop; flattening by pre-fetch is an architecture change, in-batch cache best-effort. Not for Managed Agents.

### 2.6 Effort and budgets — first tradeoffs

Sweep one change at a time on the eval. Mechanics and measured curves: detail file.

- **Sweep effort before model**, only levels accepted with sent `thinking`, separate session per level, cells identical except `output_config.effort`, hard case included, side-effecting tools stubbed. Small differences are noise — repeat trials. Re-sweep after migration/prompt/workload change from new default. Research curves nearly flat; long-horizon coding trades a few points per step down; hard work ≠ high effort automatically.
- **Re-run failures higher** with a failure signal: held/beat all-high pass rate at a little over half cost (coding). Price in checker/doubled failure time.
- **Tell the model time matters** and append elapsed time as a new message (never rewrite `system`) when wall-clock matters: faster and cheaper for small score cost. Validate as a tradeoff.
- **Task budgets:** set from 90th-percentile usage, tighten; advisory — verify adherence. Set once; mid-task change breaks cache. Availability: SKILL.md → Task Budgets.
- Backstops that cap damage, not per-task cost: Managed Agents session budget (hard dollar stop), workspace spend limit.

### 2.7 Model selection — last

Model constrains the intelligence ceiling, so it follows every lever that does not. Exception: with an eval, `shared/evals/cost-hillclimb.md` walks model × effort early, since a stronger model at lower effort can be the cheaper cell; without an eval that is invisible.

- **Upgrade before step-down:** a model a generation or two behind can make the model string the cheapest lever, often new model at lower effort — but not guaranteed; measure. Still a migration: run `migrate`, re-audit prompts, re-sweep effort.
- Price candidates per completed task on own traffic, incl. larger model at lower effort; rankings flip by workload. Starting point from fetched Cost Optimization page. Smallest model: high-volume checkable work, not long loops.
- **Price the tail, not the median:** compare on the hardest tenth; cheap-model failures and expensive-tail tasks decide the bill.
- Step down one tier at a time against the eval: sweep current effort first, confirm target parameters/effort/`thinking` support, reset to target default, re-sweep. No cheaper tier = lever exhausted; say so. Switch between conversations, not inside one.
- **Advisor** (cheap executor + frontier consults) pays only with wide gap, real consult rate, cheap gating — price stronger model alone first. **Orchestrator** pays only with many independent pieces; single-chain/context work favors coordinator alone at lower effort.

## Step 3: Apply, measure, keep or revert

- Ranking decides inclusion/budget; §2 order decides sequence. **One diff per lever**, measured (pass rate + cost/task vs previous kept config). Accuracy loss = revert, record why. Uncovered path: free win cost-only, tradeoff unapplied.
- Ask for the **measurement budget once**: total runs and cost (sweeps are configurations × trials). Within budget, no per-run approval. Shadow-running live traffic roughly doubles production spend — separate approval.
- Never decide on a one-case swing. Published bar ~50 cases and ≥5 trials per configuration for production cutover; smaller eval acceptable per-lever with repeated trials. Validate caching warm: sequential sample, measure from second request, or 1.25x writes make it read as regression.
- **No outcome check:** free wins cost-only, tradeoffs proposals; offer manual spot-check and side-by-side cost-only effort matrix. State mode; invent no grader. Add `usage` logging as free win.
- **Minimal eval:** ~20–30 frozen real requests, cheapest judgment (golden/rubric/checker), runner recording output + `usage`. Estimate cost, get approval (detail file).
- Decide locally on eval evidence; shadow-run winner before cutover, keep eval running after, confirm savings in usage/cost reports after cutover only where traffic is attributable. Plot score vs cost per task; cutover reads the Pareto frontier. Expect most levers not to fit.

## Workload shape → lever

| Where cost is | Reach for | Skip / watch |
|---|---|---|
| Same system/tools re-billed | Caching: auto, then explicit breakpoint; 1h TTL/keep-alive >5-min gaps | Dynamic content above breakpoint; already reading well; concurrent-batch misses aren't breakers; 1h TTL can't reach hours-apart calls |
| Large reference doc every prompt | Tool/skill retrieval | Most calls need most of it; eval misses on fetched rules |
| Heavy tool schemas | Tool search `defer_loading` | Under ~10K schema tokens |
| Images/PDFs/large files | Downscale; Files API + code execution | Nothing to extract/compute |
| Unbounded user input | Token-counting gate | — |
| Bulky results, long loop | Server-side editing/compaction; gated client prune (§2.3) | Short loops; content still needed; edits break cache/thinking |
| Self-contained bulky step | Subagent, maybe cheaper model | Decider needs intermediates |
| Long visible responses | Output shape + example; `max_tokens` backstop; stop sentinel | — |
| Thinking/tool calls dominate, eval headroom | Lower effort; newer model; then tier drop + re-sweep | Direct capability trade, one notch at a time |
| Routine cases, few hard | Advisor on cheaper driver | No cheap consult-gating signal |
| Nobody waiting | Batch; flatten loop by pre-fetch if needed | User waiting; flattening changes reasoning |

## Step 4: Deliverables

1. **Cost profile and plan:** Step 0 assumptions, Step 1 token profile, chosen levers with measured expectation each, and skipped levers with reasons. Caption the shortlist "ranked by savings ceiling, not application order."
2. **Changes:** one diff per lever — applied and measured (expected vs measured cost/task, pass rate held or not) where runs were approved; proposals with expected savings and published quality cost where not, or where a tradeoff needs an eval. Nothing cleared the floor: "no changes recommended," said plainly.

Report skeleton: scope/quality bar/baseline/platform/pages fetched with dates → token profile → ranked shortlist (`Lever | Type | Savings ceiling | Data source`) → proposed changes in §2 order, each tagged *applied and measured* / *proposed* / *needs an eval* → levers skipped and why (including platform) → next step/approvals needed.

## Sources and live references

- **Optimizing for cost and intelligence** — Cost Optimization URL in `shared/live-sources.md` (required in Step 0, with Pricing).
- Cookbook **Cost optimization on the Claude API** — `https://platform.claude.com/cookbook/cost-optimization-cost-optimization`, runnable worked example.
- **Usage and Cost Admin API** — URL in `shared/live-sources.md`; linked endpoint pages carry full schemas.
- **Pricing** — URL in `shared/live-sources.md`; never remembered rates.
- **Preserved thinking** — §2.1 URL; required when the plan edits history, `system`, or `tools`.

## Detail Files

- `shared/cost-optimization-measurement.md` — Admin API endpoints/caveats, code-profile checklist, usage-log fields, cache-hit estimation, ceiling formulas. Open with `muse.read` before Step 1 profiling or ranking.
- `shared/cost-optimization-free-wins.md` — full §2.1–2.5 detail: cache breakers/diagnostics/probe, input sub-lever skip-whens, loop/output/batch specifics. Open with `muse.read` before proposing any free-win diff.
- `shared/cost-optimization-tradeoffs.md` — full §2.6–2.7 and Step 3 detail: effort-sweep mechanics and curves, budgets, model/advisor/orchestrator evidence, minimal-eval recipe. Open with `muse.read` before any tradeoff or validation run.
