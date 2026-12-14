# Building an Eval for a Claude-Powered Application

> **If you arrived via `/claude-api build-eval`:** this is the right file. If the user passed an argument, treat it as their answer to the first question below — what they want to measure. Run the interview — don't summarize it back to the user, ask the questions and work through the sign-offs. The goal is a runnable eval the user trusts, not a document about evals.

Use this to measure whether a Claude app is working — typically before a change (new model, prompt rewrite, new tool). Build an eval that could make deploy decisions.

An eval is **input examples**, **a way to run the app on each**, and **a way to grade each output**. The runner is usually a plain Python script, a CLI, or a pytest suite — whatever fits their stack. Shape matters less than the user saying of the inputs "those are the cases I care about" and of the grades "that's measuring the right thing." Don't impose a framework; fit the eval into their codebase.

Stay recommendation-forward: every decision goes through `AskUserQuestion` with your pick first and labelled "(Recommended)" — reacting to "here's what I'd do — OK?" is easier than answering an open question from scratch, and the user can override at the exact point they care about.

> **Talking to the user.** These steps are your execution plan, not a script to narrate. Keep messages short and outcome-focused: what you built, the number, what they need to look at, a path or link. Don't narrate steps, files, or bookkeeping unless asked; one concise update per step, giving the `report.html` path and a one-line headline rather than listing cases or scores (call out one or two cases only when there's reason to look first). For decisions — grader type, input source, what "good" means, guardrails — use `AskUserQuestion`: batch up to four related questions, two to four concrete options each, recommendation first labelled "(Recommended)", no own "Other" option (the tool appends one). Headless/no tool: one short question at a time.

Two sign-offs are always needed — inputs and grading method. Each is a literal pause: propose, ask, **wait for a clear yes** (not silence or your judgment). After several rounds, restate the final version and confirm once more. These are the only prose waits; everything else is guidance.

**Read `shared/evals/eval-audit.md` now, before Step 0, and keep it in view throughout** — the health checklist (task/harness/metrics/grader design, whether the eval can detect the change) every eval must satisfy. Treat each item as a construction requirement; use it to verify an existing eval the user brings; before the first full paid pass, run it once more against what you built and report per its §6.

---

## Step 0: Understand what's being evaluated

Ask what the user actually wants to measure:

> What exactly are you trying to evaluate — which use-case or feature? If this app does several things, which one do you need a number for first?

One app can have ten things worth evaluating, needing different inputs and grading. Pin down one flow per eval; don't build a grand unified benchmark. An argument to `/claude-api build-eval` is their answer — confirm it rather than asking from scratch.

Agree on what "the app" is: find the entry point (function, endpoint, or script) and read enough to know the model, **which provider it's calling** (first-party Anthropic API, Claude Platform on AWS, Amazon Bedrock, Vertex AI, Foundry), system prompt, tools, and output shape (text, JSON, tool trajectory, file). If it's a streaming proxy/wrapper that doesn't surface `model`, `usage`, or `stop_reason`, propose a small additive change to its final event so the runner can record them per case — without those the report can't derive cost or flag truncation. Runner code, judge calls included, uses the same provider's client class and model-ID format; see `SKILL.md` and its `shared/` docs.

If the flow depends on live external state (database, search index, private documents), note it now — fixtures or a test instance will be needed for reproducibility. Prefer real *outcomes* through the real entry point; stub tools (optionally replaying canned results, grading tool calls and response text instead of the downstream effect) only when running them is unsafe or irreproducible — real-world side effects like sending email, writing databases, deleting files, or since-changed live state.

Also ask what one request carries besides the user message:

> What does one request into this flow carry besides the text — attached files or images? User metadata or profile? Summarized memory of prior conversations? A container image or workspace for an agent to run in?

Often it's just a prompt; sometimes a prompt plus a PDF, profile, conversation prefix, or docker image path. Don't force a schema — each case carries everything the entry point needs. For multi-turn inputs, pin down what gets graded (final response, each turn, or whole trajectory); per-turn grading can call a turn "good" when it's downstream of an earlier wrong turn, so default to the conversation outcome unless the user explicitly wants per-turn.

---

## Step 1: Find or build the input set

Ask:

> Do you already have any of the pieces — a set of test cases (even an informal spreadsheet), a grader or scoring function, or a harness/script that runs the app over inputs?

**Whatever exists, use it; build only what's missing.** Wrap an existing grader; give an existing harness a thin adapter emitting `results.jsonl`/`traces/` in the Step 3 shape (the only contract the report needs — `report/SCHEMA.md`), don't replace it with the scaffold. Say what you're reusing vs adding before writing anything. **If there are cases:** read them, run `eval-audit.md` on cases/runner/grader, report per its §6 before deciding reuse. Ask directly: are inputs still representative, and **where did expected outputs come from** — human-written, human-verified, or a model's (which)? Gold from a model under comparison (the incumbent, especially) makes reference-match reward imitation of it; say so, prefer a rubric/pairwise judge, or human-verify a sample. Trusted by audit and user: start there, reuse grading. Partly trusted: keep inputs, rebuild grading. Not trusted: one source among several.

**Either way,** ask where realistic inputs could come from, working down this order and using the first source available that the user is comfortable using — production transcripts/logs (ask retention/PII *before* pulling; if the data can't be kept, identifiers-only fetch, user-anonymized sample, or shown synthetic rewrites), bug reports/support tickets, five to ten hand-written examples as a seed, and only lastly cases synthesized from the codebase anchored on three to five real examples. Aim for fifteen to a hundred inputs; if they'll hill-climb later, size against the change they hope to detect (noise floor ~ `1/sqrt(n·reps)`). Source-by-source guidance, sizing arithmetic, and how to present the set safely are in **`build-eval-inputs.md`** — open it before sourcing or showing inputs.

### Get the inputs approved

Show the user the actual inputs — all of them, not a summary — in their existing viewer/notebook/markdown convention, or the default markdown table plus one section per case, or `report.html` if cases are already in Step 3 row shape. Never author ad-hoc HTML for untrusted transcript/ticket text; the report builder escapes and sandboxes it. Ask whether the set is representative and what's missing or irrelevant, quoting relevant lines directly when they must label a specific case. Do not proceed until they have looked and said yes; fix any "mostly, but…" and show again, and confirm production-sourced sets may live in their repo. **This sign-off is what makes them trust the final number.**

---

## Step 2: Decide how to grade

First proactively offer a menu of side-channel metrics the runner can log per case, and ask which matter:

> Besides output quality, here's what I can record per case — output length (words/tokens), tool-call count, whether the model refused, whether it hit `max_tokens`, format adherence (if output is structured), cost, latency. Which of these matter for this flow? Anything with a hard product ceiling (e.g., "must answer in under 10 s")?

Picked metrics become `perf_fields` in `_state.json` (`build-eval-runner.md`) — a *display* choice; the runner records `model` + `usage` regardless, so `cost_usd` can be added later. Don't volunteer a spend estimate for the eval unless asked.

If the dataset has labeled positive and negative cases — and per Step 1 it should — don't collapse grading to a single pass-rate. Report precision and recall on positives, specificity on negatives, and the false-positive rate as separate metrics alongside accuracy, so a variant that "wins" on accuracy by trading recall for precision is visible.

Then propose the grading method that *matches the output's shape* — the cheapest one that genuinely measures what the user cares about, without letting cost push you toward a programmatic check for a property that needs judgment. Full method guidance, rubric-writing rules, and the `expected` field are in **`build-eval-grading.md`** — open it before proposing a grader. In brief, roughly cheapest-first:

1. **Programmatic check** (exact match, schema, fixed label, tests pass) when the output space is constrained; brittle on free-form prose. For an agent that acts on an environment this is primary and reads the *end state* in a disposable workspace, not the transcript; judge only taste, transcript only process guardrails.
2. **Pairwise blind comparison** against a baseline when criteria are fuzzy or the question is comparative; randomize A/B, allow `tie`/`both_bad`, treat candidates as untrusted. If hillclimbing, freeze the reference outputs and never regenerate them.
3. **Model-graded pointwise rubric** for open-ended outputs or an absolute per-case number; user picks the judge model (never the exact model-under-test), structured outputs for the judge call, concrete checkable rubric claims.
4. **Human spot-check** on a small curated subset when even a rubric is hard to write, explicit that it limits run frequency.

Show criteria included *and* considered-and-left-out, with why. Record picked side-channel metrics every case; report absolutes first, then relative changes, in separate columns. Run the grader on a handful of cases and show grades with outputs — an abstractly sensible rubric can reward the wrong thing.

### Get the grading method approved

Write the pilot cases into `.claude/hillclimb/<flow>/baseline/` in the Step 3 shape (`results.jsonl` rows + `traces/<id>_rep0.json`), run the report builder on the flow directory, and give the user the resulting `report.html` — that's how they review the pilot, not a chat summary (builder choice, Transcripts-tab vs lite trace links, and making artifacts visible: `build-eval-report.md`). Do this before asking for sign-off; the user can't sign off on grading whose raw material they haven't read. Ask directly:

> Here are five graded examples in `report.html` — open each one. **Would you have scored any of these differently?** Is there something you care about that this isn't measuring — or something it's penalizing that you don't actually mind?

If the answer is yes for even one case, the rubric isn't ready — iterate and show a fresh batch until the user's judgment and the grader's line up, then get an explicit yes on the final version.

---

## Step 3: Make it runnable

Write a script (or test file, whatever fits their repo and idiom — a Click CLI, a pytest) that loads inputs, runs the app on each, grades each output, writes per-case results to disk, and prints the headline score with a confidence interval. Run cases concurrently, bounded near the account's rate limit, so a full pass finishes in minutes, not hours.

The runner contract, resume/retry semantics, failure classes, scaffold, and harness-integrity gate are in **`build-eval-runner.md`** — open it before writing or adapting a runner. In brief: output to `.claude/hillclimb/<flow>/baseline/` (`v1/`, `v2/`, … siblings later; keep an existing layout if each case carries transcript, `usage`, cost, and grade from the same call); rows written as cases complete, resume idempotent at (case, rep); harness failures to `errors.jsonl`, never `results.jsonl`; variant dirs exactly `baseline`/`v<N>`. No existing runner: start from `shared/evals/report/runner-scaffold.mjs`; no `node`/`bun`: write it in the project's language against the same contract. Report-builder choice, where it may run from, attachments, and the no-node fallback: **`build-eval-report.md`** — never hand-roll HTML, show `report.html` not raw JSON.

How the runner invokes the app matters: don't reconstruct the Claude API call from the prompt and model string — exercise the user's retry logic, tool wiring, and context assembly. Pick whichever is closest to production while safe to run N times:

- call the **real entry point** from Step 0 directly;
- hit the **real prod API or endpoint** with test or mock user IDs — real code path, attributed to a test account so it's isolated and easy to clean up;
- call a **thin test-mode wrapper** around the entry point that mocks only the prod-touching dependencies (DB writes, outbound emails, external side effects) and leaves everything else real — the stubbing fallback from Step 0.

Then **run it once** — full set if cheap, a handful if not. Before computing anything, **read the row the runner wrote, not just the number it printed**: `model`, `usage`, trace file, and picked guardrail fields present and non-trivial on the pilot row. Whatever's missing or zero now will be missing or zero on all N cases and usually can't be reconstructed after the full run. Fix the runner until one row is complete.

### Before the first paid call

Run `eval-audit.md` against what you built, including the oracle/null and judge sanity checks, then tell the user what you're about to run — *"N cases × R reps on `<model>`, ~Z minutes"* (Z from the pilot's wall-clock, not intuition) — and proceed on a yes. That's the consent gate. Full pre-flight and, only if the user asks what it will cost or gives a budget, the pilot-derived cost estimate with its math and trimming levers: **`build-eval-cost.md`**.

---

## Step 4: Hand it over

With sign-offs cleared, **proactively** do a full baseline run on the model the user cares about (reuse the pilot if it covered the whole set), then build and open the report (`build-eval-report.md`).

**Verify the report before handing it over** — open `report.html` yourself and run the checks in `build-eval-report.md` (variant/case counts, no blank or dash columns, transcripts rendering as cards not raw JSON, non-trivial perf values, readable metric labels). Fix what they turn up in `_state.json` or the runner's `grade` output and rebuild.

Hand over `.claude/hillclimb/<flow>/report.html` as **the** deliverable: path (or open it) plus a one-line headline ("baseline scores X on N cases — every row links to its transcript"), not an enumeration of cases in chat; call out one or two cases only when there's something to look at first. Verification was for *you* to catch render bugs, not to narrate. With a single baseline variant the report is a pure eval viewer — per-case table plus click-through transcripts (trace-file links, with the lite report). Point at `report.html`, not `results.jsonl`.

Summarize where each artifact lives and the baseline score; if they wanted to hill-climb, point them at `/claude-api hillclimb`.

### Make it durable

Count files and bytes under `.claude/hillclimb/<flow>/` (with and without `traces/`) plus runner and inputs, then ask via `AskUserQuestion` — the eval is only useful if they can rerun it on the next model, traffic, or prompt rewrite:

- **Commit the eval (Recommended)** — runner, inputs, grader, and `.claude/hillclimb/<flow>/` minus `traces/`. Quote the actual count: "N files, ~X MB". Add `**/traces/`, `report.html`, `state.json`, and `trajectory/` to `.gitignore` so derived and bulk output stays out.
- **Commit the eval and transcripts** — same plus `traces/`. Quote "M files, ~Y MB". Only worth it if the transcripts themselves are evidence the user wants in the repo.
- **Don't commit** — this was a one-off; they don't plan to rerun it.

Whichever they pick, do it — stage, write the `.gitignore` lines, commit with a message that names the flow and the baseline score. Making the eval self-contained for teammates (copying the lite builder in; when to offer the full viewer) is covered in `build-eval-report.md`.

---

## Failure modes to avoid

You have latitude in how you run the process above; you do not have latitude to fall into these.

- **Skipping the sign-offs.** Forty plausible inputs and a sensible rubric, unshown, produce an eval nobody trusts. The sign-offs are the product.
- **Running before the user says go.** Even a small pilot while a design question is open costs trust faster than tokens. Explicit OK before the first paid call.
- **Mandating a format.** No required framework, repo restructure, or input schema — fit the eval to their codebase.
- **Reimplementing the app.** Call the actual entry point; a rebuilt Claude call silently diverges from production.
- **Guessing at cost.** Ground estimates in a measured run — token guesses are routinely off 3–10×. Read pilot `usage`, then multiply; not historical logs.
- **Trusting a zero.** Before presenting any number, sanity-check it: every metric on every row **present and plausible**. A `cost_usd` of `$0.00`, `latency_s` of `0.0`, empty `usage`, or a flat-constant metric is almost never real — it's a field-name mismatch, silent lookup failure, or a default papering over an exception. Treat a zero in a never-zero column as a runner bug. Runner fails loud (raise, don't write the row) on a missing required field; you fail loud (stop, don't present) when you spot one.
- **Ignoring data handling.** Retention/PII questions before pulling production data, not after committing it.
- **Over-trusting a model judge.** Judges can be gamed and fixate on surface features; show graded examples before locking a rubric, prefer programmatic checks where they exist.
- **Building the grand unified eval.** Six flows is six evals; build the one asked about and stop.

## Detail Files

- `shared/evals/build-eval-inputs.md` — input sources in order (production data handling, tickets, hand-written, synthesized), sizing for review and hill-climbing, and presenting inputs for sign-off. Open with `muse.read` before sourcing or showing inputs in Step 1.
- `shared/evals/build-eval-grading.md` — the four grading methods in full, judge-model choice, rubric-writing rules, the `expected` field, and side-channel reporting. Open with `muse.read` before proposing a grader in Step 2.
- `shared/evals/build-eval-runner.md` — the runner output contract (`results.jsonl`, `traces/`, `errors.jsonl`, `_state.json` metrics/`perf_fields`), resume/retry/timeout/failure-class semantics, served-model assertion and derived cost, the variant-directory contract, and the scaffold/harness-integrity gate. Open with `muse.read` before writing or adapting a runner in Step 3.
- `shared/evals/build-eval-report.md` — choosing and running the full vs lite report builder (and where it may be run from), the pilot report for the grading sign-off, artifact `attachments`, verifying `report.html` before handover, and copying the lite builder in for a self-contained eval. Open with `muse.read` when building or verifying any report.
- `shared/evals/build-eval-cost.md` — the pre-flight `eval-audit.md` run (oracle/null, judge sanity, induced-error, noise floor), the consent-gate line, and the pilot-derived cost estimate, its math, and trimming levers. Open with `muse.read` before the first paid call and whenever the user asks about cost or gives a budget.
