# Hill-Climb Planning: Goal, Scope, Budget, Plan Sign-Off

Detail for `eval-hillclimb.md` Steps 1–2. Open this when agreeing the goal and scope with the user, estimating loop cost, or presenting the plan for approval.

## Step 1 questions

**Goal**, via `AskUserQuestion`, listing the metrics and perf fields the eval actually records:

> What should this hillclimb optimize?
> - **Raise `<headline metric>`** (Recommended when the eval is new and the score has obvious room)
> - **Cut cost per request** — hold `<headline metric>` within noise of baseline
> - **Cut latency** — hold `<headline metric>` within noise of baseline
> - **Move to `<other model>`** and recover `<headline metric>` on it

The answer sets three things: the **primary target** the analyzer is pointed at each round, the metric the **stopping condition** is phrased against, and the **guardrails** — every other recorded metric becomes a must-not-regress-outside-noise constraint rather than something to improve. If the goal is cost or latency, `cost_usd` / `latency_s` must be in `_state.json`'s `perf_fields` whether or not build-eval picked it as a display column — the goal forces the column. Record the goal in `_state.json` (e.g. `"approve_each_round": false, "goal": {"target": "cost_usd", "direction": "lower", "hold": ["accuracy"]}`) so a resumed session doesn't silently revert to climbing the score.

**Scope:** ask what to iterate on — the system prompt; a specific skill or instruction file the agent reads; tool descriptions; model choice or API parameters (`effort`, `thinking`, `max_tokens`); the agent loop / harness code itself; or all of the above, whatever moves the target — and what is off-limits even if changing it would help. Record the answer; the off-limits list is a hard constraint. Also have the user name the **harness paths** (runner script, grader, any file the eval command executes) and record them repo-relative in `_state.json.harness_paths`. If the user says "whatever moves it," still ask about off-limits — there's almost always something (a compliance disclaimer, a tone requirement, a tool that's contractually required). For a cost or latency goal, model choice and API parameters (`effort`, `max_tokens`, caching) are usually the biggest levers — make sure they're explicitly in or out.

If the target is a skill or instruction file, confirm how it reaches the model during the eval: appended directly into the system prompt (isolates "is the content good?") or loaded through the app's real skill-discovery path (also tests "does the model find and use it?"). Both are valid and measure different things — ask which one the user wants, and make sure the eval runner matches.

Two choices are free unless the user objects: the model that reads transcripts and proposes changes doesn't have to be the model under test (a stronger model for diagnosis is often worth it), and proposed changes don't have to be prose — a concrete helper script, code snippet, or worked example that guides the model better than another paragraph of instructions is a valid change.

## Step 2 questions

Ask via `AskUserQuestion` how many rounds to run before checking back in:

> One pass over the full set is N cases × R reps on `<model>`, roughly ~Y minutes. How many rounds before I check back in?
> - **Until plateau (Recommended):** keep going until the Step 1 target improves by less than delta for K consecutive rounds (K >= 3 — two flat rounds is too few to call a plateau), or a guardrail metric regresses outside noise, then report.
> - **One round at a time:** propose, run, report, ask again. Pick this to steer each change.
> - **N rounds:** run N, report, ask whether to continue. (User types N.)


## Estimating loop cost and getting a ceiling

Only when the user asks what the loop will cost or gives a budget. Present the **total loop cost** — baseline plus every planned round — and get a ceiling. Estimate from real numbers, don't guess:

1. From a recent results file (or a small sample run if none exists), sum the `usage` fields across all cases, including judge calls if model-graded.
2. Multiply by the per-token prices for the user's provider — the Current Models table in `SKILL.md` is first-party; ask or look up if they're on Bedrock/Vertex/etc. Cached reads are ~10× cheaper than base input. This gives the cost of one pass at one rep.
3. Measure wall-clock for that pass — time a real run end-to-end and scale; don't estimate.
4. Add a rough allowance for the per-round analysis turns — typically small relative to the eval itself.

Present `(N + 1) × R × $X` and ask what total spend they're comfortable with. If they hesitate, offer the levers: fewer rounds, fewer reps, a cheaper judge model, or trim to the discriminating cases (rank by cross-rep variance from the baseline run, keep the top K, then run the full set on baseline + winner at the end to confirm). If reps/split later push the total above the approved ceiling, mention it before proceeding (including before the baseline run).

## Plan sign-off

Before touching any files, confirm the plan and get a clear yes. Three pieces, produced by default — don't make the user ask:

- **A scope table** — two columns, "will change" and "won't touch," populated from Step 1. The user should be able to glance at it and know exactly which files and knobs are in play.
- **Who applies changes** — by default you apply each round's change and the user reviews the result; offer the alternative of **showing each round's diff for a yes/no before it runs** (recommend it when the artifact is customer-facing copy, legal/medical/regulated content, or anything the user said a human must own). Record the choice as `_state.json.approve_each_round`.
- **A short approach paragraph** — how you intend to run the loop. For example: *"Each round I'll have a fresh analyzer read the train traces and propose one change; I'll apply it, rerun the full set, and post a status table. I'll spend rounds only on changes big enough to show above the eval's noise floor — a rewritten section or a new rule, not a reworded line. Early on I'll try different levers (tool descriptions, the system prompt, `effort`) to find where the headroom is. Running 8 rounds max."*

It's what lets them trust the loop enough to let it run without checking in every twenty minutes.
