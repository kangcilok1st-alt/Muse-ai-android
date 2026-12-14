# Hill-Climbing on an Eval

> **If you arrived via `/claude-api hillclimb`:** this is the right file. Execute the steps in order — Steps 0 and 0.5 are hard prerequisites; Steps 1–2 feed the plan sign-off required before the loop starts. Don't summarize this guide; execute it.

Iteratively improve a Claude-powered app against a fixed eval: run, read failures, change something, rerun, until plateau or budget end. Target may be quality up, or cost/latency down holding quality. Read actual transcripts, not summary stats; attribute each effect to its change; keep a clean record; don't tune on scored cases. **The result is the test-set delta vs. the starting point** — gains on cases read while iterating are process, not result. What to change, rounds, and stopping are the user's call: ask, with a recommended default each time.

**Talking to the user:** short, outcome-focused — ran what, score, next, path; no step narration; one update per round. Decisions via `AskUserQuestion` (≤4 batched, 2–4 options, recommendation first "(Recommended)", no own "Other"); headless, one short question at a time.

**Run the eval in the background** (full rules: `eval-hillclimb-round-record.md`): quick parts yourself, then the runner itself — not an `Agent` — as one `Bash` call, `run_in_background: true`, `timeout` covering the run; the analyzer is the loop's only subagent. Verify on disk after completion (N×R rows, `summary.json`); short rows → re-launch, resume is idempotent. Before the first unattended round, show the exact runner command for session allowlisting — that entry is the loop's security boundary, so one pinned command only; the harness-integrity gate (`--approve-harness`, never passed unattended) is only a change detector on top. One-shot `-p`: foreground; staying-open SDK session: background.

## Step 0: Confirm there's a runnable eval

Ask for a CLI eval over fixed prompts printing a score; get the command and per-case results location. Ask about retries and which attempt's grade/transcript/usage is recorded: strict per attempt (retry-only pass = fail unless user decides otherwise), retry cost counted. It must measure the target outcome, not an assumed proxy; a cost-driven proxy is declared up front, winner re-run on the real eval at the end.

**Per case, each run must capture: full transcript, `model`, `usage` (input/output/cache), grade dict** — transcript and score from the *same* model call, never a separate re-run. Search the codebase for an existing runner persisting those fields before building anything. Run it once to confirm shape (or use a recent results file), then **read `shared/evals/eval-audit.md` and run it against cases, runner, and grader**, reporting per its §6 — an eval not built by `build-eval` hasn't had these checks; Step 0.5 is only the must-pass subset. No eval → **stop** and route to `/claude-api build-eval` (`shared/evals/build-eval.md`); return with a script and baseline. Model-migration climbs also read `shared/model-migration.md` for breaking/behavioral shifts.

## Step 0.5: Prove the eval can be climbed

Runnable ≠ trustworthy; climbing a broken measurement "improves" an artifact and ships nothing. Before round 1:

- **It can detect the win.** Show the user three numbers from baseline at its actual rep count: **noise floor** on the Step 1 target (paired-difference CI half-width at n × R; `eval-audit.md` §5), **headroom** (ceiling − baseline), **smallest improvement they'd act on**. Noise floor bigger than either → the loop can't show a real win; offer more reps, more cases, or a finer metric first.
- **The mechanism is wired.** Probe whatever the score depends on (memory store, tool, file) end-to-end via the eval's own path — write a value, read it back; confirm the tool is listed — before trusting scores. Apparent no-effect → check wiring before "the model can't." With subagents, confirm model/effort/prompt reach each one and traces capture their turns; a non-propagating knob makes its rounds no-ops.
- **The headline recomputes** from raw per-case `results.jsonl` values, never a manifest aggregate. Mean-vs-sum mixups make phantom breakthroughs; a too-good number is a bug until hand-checked.
- **Grading is fair.** Read output, judge reasoning, and expected value for a handful of lowest baseline cases; wrong rubric/ground truth → fix and re-grade baseline in place from stored transcripts (no model re-run). Triage *every* zero baseline case, harness error vs. grader verdict (error field/sidecar); exclude harness errors from the denominator. Each gate grader must read the artifact the agent actually writes, unflippable by anything outside the fixture (host repo, pre-seeded files, clock).
- **Serving/retries are as assumed.** Smoke one case; read `model` from the *response*, not config (silent substitution invalidates comparisons); retries back off with jitter and are counted. `runner-scaffold.mjs` asserts both; user runners need the check (`eval-audit.md` §2–3).
- **Generated-artifact build variance is measured.** If the tuned prompt *builds* something stochastic (memory store, index, corpus) once per variant and all reps read that one build, reps/CIs see only scoring noise — build variance, sampled once, can dominate. Rebuild the baseline artifact 2–3 times unchanged, score each: that spread is the floor one edit must clear (one climb: three builds spanned ~7 points vs. rescore noise ±1.4). Spread > plausible edit effect → build K times per variant and pool, or move the lever closer to the score.

Choosing a slice: most signal per token — mechanism drives the score (disable it; barely drops → tuning won't show), low variance at small reps, inspectable *why* over black-box delta.

## Step 1: Goal, scope, wiring

Exact questions: `eval-hillclimb-planning.md`. **Goal first** (`AskUserQuestion` over recorded metrics/perf fields): raise headline; cut cost/latency holding it within noise; or move model and recover it. It sets analyzer target, stopping metric, and guardrails (other metrics must not regress outside noise); cost/latency goals force `cost_usd`/`latency_s` into `perf_fields`. Record it in `_state.json` against resume drift. Then **scope** (prompt, skill file, tool descriptions, model/API parameters, harness, or all) and **off-limits** — hard constraint, asked even under "whatever moves it." Cost/latency: model/API levers (`effort`, `max_tokens`, caching) explicitly in or out. User names **harness paths**, recorded repo-relative in `_state.json.harness_paths`. Skill-file targets: confirm appended-to-prompt (tests content) vs. real discovery (also find-and-use); match the runner. Free unless objected to: stronger diagnosis model; non-prose changes (script, snippet, example).

## Step 2: Stopping condition, budget, plan approval

Ask via `AskUserQuestion`, stating one pass (N cases × R reps on `<model>`, ~Y minutes): **until plateau** (recommended: target improves < delta for K ≥ 3 consecutive rounds — two flat is too few — or a guardrail regresses outside noise), **one round at a time**, or **N rounds**. This sets stopping and check-in cadence; the loop is autonomous between check-ins. Delta must exceed the Step 0.5 noise floor.

**Cost reduction as the goal itself** → read `shared/evals/cost-hillclimb.md` before planning (caching → prompt audit → model × effort staircase → prompt climb → down-left re-probe → joint confirm; pre-registered gates). `shared/cost-optimization.md` is the no-eval version only.

If the user asks loop cost or sets a budget, estimate total (baseline + rounds) from real usage/prices/timing and get a ceiling — method and levers in `eval-hillclimb-planning.md`. Binding rules: same case set every round, never silently subset to fit; **presented N, R, and case count are what actually runs**; exceeding the approved ceiling gets flagged before proceeding. Cost-goal prompt candidates get priced on paper first (instruction tokens × requests/case vs. predicted saving).

**Before touching files, get a clear yes on the plan** (details/example in `eval-hillclimb-planning.md`): scope table ("will change"/"won't touch"), who applies changes (default you, user reviews; diff-per-round yes/no recommended for customer-facing, legal/medical/regulated, or human-owned content — record `approve_each_round`), and a short approach paragraph. Produce it unasked; it's what earns unattended rounds.

## Step 3: State, split, baseline

State lives on disk across sessions/interruption. Keep the user's existing results layout if they have one; else `.claude/hillclimb/<flow-name>/`. Exact tree and `_state.json`/`results.jsonl`/`summary.json`/trace contracts: `eval-hillclimb-state.md` — open it when setting up or resuming. Binding: results append per case as they complete; `model` recorded from the response.

**Split so the analyzer can't overfit the reported number** — it will fix cases it reads, so the headline must come from cases it never opens:

- **Default train/test.** Test scored every round, never analyzer-opened, picks winner, is headline. Draw **random, stratified by `tags[0]`, never by baseline score**; train failures (handful to a couple dozen) come from size, not hand-picked worst cases (tail-tuning, regression to mean — train gain + flat test is the signature). Baseline means disagree beyond noise → re-draw pre-round 1; analyzer may focus on train failures.
- **Small set or cross-case metric** (ranking, pairwise): no split; whole set, lean on reps, targeted failure transcripts, scores labelled **directional**, not publishable.
- **Large (~150+):** optional validation slice to pick the winner, test held to the end; usually not worth it.

Resolution honesty: binary 95% CI half-width ≈ `1/sqrt(n·reps)` (25×2 ≈ ±14 pts; 50×2 ≈ ±10). Split IDs recorded exactly as in `baseline/results.jsonl`; fixed once. **Reps:** user picks, no silent default; >1 = "k of N passed"; reps don't tighten reused-build variance.

**Ground truth is structurally unreachable** by the model under test (prompt, tool results, readable files, mounted fixtures) — grader only; "don't look" is no defense against `cat evals.json`. Split shared prompt/answer files pre-round 1. Public benchmark + web: screen passing transcripts for solution-mirror fetches, invalidate those passes, don't trust automated contamination checks.

**Baseline:** unmodified app, full set, chosen reps, `baseline/` + `_state.json`, environment fingerprint (commit, lockfile hash, patches/stubs, disabled tools, model) re-verified each round; changed → re-baseline. Baseline separated from a round by time/environment → score a no-change control alongside and gate against it (few-point identical-code drift across days is common; stochastic builds re-run in the control, which also gives the flip rate — no keep gate inside it). Over the Step 2 ceiling → flag first.

## Step 4: The loop

Round = **analyze → apply → run → record**. Only train transcripts are ever read; eval set and budget don't change without the user.

**Analyze.** Clear change (user-named, or last round points at it) → skip analyzer, write `vN/change.md`. Else **one fresh analyzer subagent** gets: exact **train trace paths** only (nothing else under `traces/`), **train rows** of `results.jsonl`/`trajectory/scores.tsv` (test movement leaks), current artifact, scope/off-limits, **target metric + guardrails** (round 1: Step 1 goal). It returns one change, rationale citing traces → `vN/change.md` (prompt: `eval-hillclimb-round-record.md`). Outer session reads **scores only** — that separation is the isolation guarantee. Steers: generalize failure *behavior*, never paste train *content* into the prompt; removals name expected regressions too; early, a new lever beats rewording.

**Spend a round only on a change the eval can see.** Below the noise floor, keep/revert is chance. Fix at the root (rewrite section, add rule/capability), not a reworded line — effect, not diff length. Max gain = what behavior-showing cases now lose; none clears the floor → stall: Step 4.5 now, offer more reps/cases. One change = one hypothesis/patch, kept/reverted whole — no bundling (4.5 breadth excepted). User-named fixes get their round; flag sub-noise expectations.

**Apply.** `approve_each_round`: show diff + rationale, wait for yes; a no is a reverted round, reason in `change.md`. **De-fluff every round**: cut platitudes, default-behavior restatements, non-operational advice ("be careful") before applying — fluff accumulates sentence by sentence. Edit the real codebase; save `vN/change.patch` on real paths and snapshot the post-change artifact in `vN/` (`eval-hillclimb-round-record.md`). Patch touching `harness_paths` → show the user, wait for `--approve-harness`; never run it unattended.

**Run** the full set at chosen reps every round. Concurrency maxed to rate limit if retries jitter-backoff (shared quota + hot retries = your zeros). Write `vN/results.jsonl`, `summary.json`, all traces (wall is analyzer hand-off, not disk). Pre-pass gates, ≤1 case each: **probe config levers** (accepted/echoed before a config error becomes full-set zeros); **print resolved scope** vs. plan (mismatch = stop); **canary** unattended/expensive passes vs. baseline error/latency. Infra health in `errors.jsonl`; grossly unlike baseline → void-and-rerun.

**Record and report.** Update `_state.json` (round; `best` if test beats it against the goal). Every reported number, including private held-out results, lands in the `vN/` layout, never only a log; ephemeral machines copy `vN/` to surviving storage. No score until all cases land (partial signs flip; mid-run = `N/total`). Status table atop `narrative.md`, rewrite its summary paragraph, regenerate `report.html` after the runner exits, one-line headline in chat — formats in `eval-hillclimb-round-record.md`. Spot-check the new row before pointing at it: all metric/perf columns present, plausible, moving as the change predicts; `$0.00`/`0.0s`/unmoved = runner bug, not a result.

**Every metric behind a recommendation is on record first** (rows, table, report): a pick-changing scratch metric gets folded in (grader per row, `_state.json.metrics`, prior variants re-graded, report rebuilt) *before* recommending; the flow dir alone must let the user verify. Aggregates (inter-rep consistency) go in a `metrics.md` per-variant table. Judge jump beyond the change's plausible effect = **suspicious**: hand-check, show the user, one-line `suspicious` in `summary.json`. Track **mechanism engagement** as its own column; score moved, engagement didn't → noise/artifact, resolve before stacking.

Reading a round: train↑ test flat = overfit, revert, new angle. Train↓ too = revert, don't stack. Train↓ test↑ at low reps = noise; keep only on repeat. Ties → later round.

**Decide.** Budget = **guide, not wall**: near it, still climbing or obvious idea untried → offer extension. Rounds moving only within noise = plateau despite rising estimates → Step 4.5. Tighten intervals by appending reps (variant + baseline), rebuild. Goal plateaued → offer new target (most headroom, no regressing wins), but ask. Stop when nothing has room, or report best and ask; check-in due → report, wait; else loop.

## Step 4.5: Stalled? Categorize before grinding

Tell: **2–3 consecutive rounds, test not clearing the noise band**, despite changes that should help — remaining failures increasingly aren't the artifact's fault. Spend a round categorizing instead of adding content: fresh analyzer, same isolation, buckets every remaining train failure as **artifact gap** (keep climbing), **grader disagreement** (fix grader, re-grade all variants; ranking flipped or lead collapsed → propose restart from baseline), **harness/infra** (fix, exclude from denominator), **structural** (reorganize, don't add unreached content), or **variance** (noise floor; offer reps/new target). Bucket tells and actions: `eval-hillclimb-round-record.md`. No bucket fits → the artifact may not be that slice's bottleneck; offer a target change. Counts go in `vN/change.md` instead of a diff; dispatch per bucket. Watch for the **long tail** (a dozen dimensions at ≤2 failures each, no coverage → one parallel **breadth pass**, deliberately breaking one-change-per-round) and **grader drift** (a feature immovable under three rounds of correct-looking content → re-read its rubric before round four; if changed, re-grade everything and decide with the user whether rounds stand).

## Step 5: Report and hand back

Codebase ends at the test-winning version. Headline: **test delta, baseline vs. winner** (no split: whole-set, labelled **directional**; three-way: held-back test on baseline + winner now). Final `narrative.md` = status table + **Recommended change / Versus baseline / Why trust this / What else was tried**; regenerate `report.html`; short text report alongside (PR description or markdown), pointing to `report.html` for transcripts/detail, not duplicating them. Contents (full checklist: `eval-hillclimb-round-record.md`): headline with CIs — **delta within noise → say so plainly, recommend not merging**; per-round table flagging only noise-clearing deltas, train/test divergence called out; applied changes with whys, tagged **`[REQUIRED]`** (fixes breakage) vs. **`[TUNE]`** (declinable judgment) for selective acceptance; failure taxonomy when zeros mix causes, per-model classification before quoting any model gap; second-model re-run if the artifact serves >1 model; 2–3 before/after transcript pairs; concrete next levers. Uncommitted eval/flow dir → offer `build-eval.md` § Make it durable's three-way choice with fresh counts; recommend committing the eval — re-baselining the next model without rebuilding is half the value.

## Failure modes to avoid

Guarded above: touching held-out data, reachable ground truth (internet included), trusting implausible judge jumps, climbing an untrustworthy eval, grinding content at a grader/harness/structural wall, overgeneralizing one case (cite traces, describe behavior, scale to case count), untracked bundling, sub-noise changes, fluff, editing off-limits content, budget as wall or ignored (recompute spend from `results.jsonl` + billed `errors.jsonl` usage each round; ask before exceeding, offer to continue while test climbs). Also:

- **Averaging refusals into the score.** Record failure class per attempt (refusal / harness-serving / timeout / genuine); report refusal-zeros separately; pre-register the anomalous-zero scrub predicate (e.g. score 0 far below normal wall-clock/request floor), report raw and scrubbed — rule decided before scores exist.
- **Platform shifting mid-loop** (environment reuse, batching, defaults): pin runner and dependencies throughout; verify relied-on semantics from run artifacts (e.g. one environment per case), don't assume.
- **Unexplained gains; lost state.** No mechanism (engagement shift, trace flips) behind a delta → treat as noise/artifact. Write state every round so a resumed session — analyzer artifacts included, under the flow dir — picks up exactly where the loop left off.

## Detail Files

- `shared/evals/eval-hillclimb-planning.md` — Step 1–2 question wording, goal/scope recording, loop-cost estimation and budget levers, plan sign-off contents. Open with `muse.read` for goal/scope, cost, or plan presentation.
- `shared/evals/eval-hillclimb-state.md` — flow-directory tree; exact `_state.json`/`results.jsonl`/`summary.json`/trace contracts; cost derivation; attachments, artifact visibility, non-text trace payloads. Open with `muse.read` when setting up/resuming a flow or writing those files (Step 3).
- `shared/evals/eval-hillclimb-round-record.md` — background-runner/allowlist/harness-gate rules; analyzer prompt; patch/snapshot; status table, `narrative.md`, `report.html` regeneration/spot-checks; stall buckets; final-report contents. Open with `muse.read` when launching rounds, spawning the analyzer, recording, stalled, or reporting (Steps 4–5).
