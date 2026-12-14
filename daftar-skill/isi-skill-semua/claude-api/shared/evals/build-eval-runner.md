# Building an Eval — Runner Contract

Detail for `build-eval.md` Step 3. Open this when writing or adapting the runner, its output files, or the scaffold. Field reference: `report/SCHEMA.md` beside this file.

## Output layout and resume

Write output into `.claude/hillclimb/<flow>/baseline/`; the hillclimb loop later adds `v1/`, `v2/`, … siblings. Keep an existing results layout the user likes if each case carries the full transcript, `usage`, cost, and grade from the same model call; this layout is the default when starting fresh.

Write each row as the case completes, not in one batch at the end, so a crash does not cost finished cases. Make resume idempotent at the **(case, rep)** key: restarting skips exactly what is already written and never produces a duplicate-rep row whose score and transcript came from different calls.

Run cases concurrently, bounding in-flight requests with something like an `asyncio.Semaphore` set near the account's rate limit, so a full pass finishes in minutes rather than hours; fast turnaround is what makes iterating practical. Keep the runner simple and in the codebase's idiom — a Click CLI if they have a `scripts/` directory full of them, a pytest if everything is pytest.

## Four runner properties

Cheap to add up front, expensive to discover missing mid-run:

- **Hard per-case wall-clock ceiling, independent of stream liveness.** A hung streaming connection can emit keepalives indefinitely, defeating any inactivity timer; only a ceiling on total case time reclaims the slot. Fail the case when it fires and record a timeout, not a zero. The timed-out call may keep running in the background: the ceiling reclaims the slot and stops further retries, it cannot abort the underlying request.
- **Jittered backoff on 429/overloaded, with retries visible.** A zero-delay retry loop multiplies cost invisibly under rate limits and can turn one transient 429 into a torn-down batch. Back off with jitter, cap attempts, and record the retry count with the attempt — attempts run vs. attempts scored should be visible in the data, not just the bill.
- **Explicit case-retry semantics.** Decide which attempt's grade, transcript, and usage land in the results. Default to scoring strict per attempt — a case that passed only on retry is a fail unless the user decides otherwise — and count every attempt in cost.
- **A failure class on every failed attempt** — refusal / harness-or-serving error / timeout / genuine failure — recorded with the attempt (in `grade` or the row's `meta` for graded outcomes like refusals; an errors sidecar is fine for harness failures, which must not occupy the `(case, rep)` slot in `results.jsonl` or resume will never re-run them). The sidecar is append-only across resumes: a `(case, rep)` appears once per failed attempt, and a later success in `results.jsonl` supersedes its error rows. Carry the attempt's `model` and `usage` on the error row when the call completed, and count that usage in spend accounting — billed-but-failed spend is still spend. Zeros with different causes need different handling and are indistinguishable in the score column.

## Files per run

Two files, plus an **`errors.jsonl`** sidecar for attempts that failed before producing a scorable output (API error after retries, tool exception, wall-clock ceiling, grader crash, served-model mismatch) — one line per failed attempt with its failure class, retry count, and `model`/`usage` if the call completed. Those never go in `results.jsonl`: a row at the `(case, rep)` key would make resume skip it forever and would score plumbing as a model failure. The report shows the error count per variant next to the case count.

- **`results.jsonl`** — one JSON object per case: `prompt_id`, `prompt` (full text), an ordered `tags` list, `stop_reason`, a `status` (`ok`, or `truncated` when the response hit `max_tokens` — the report counts truncated rows and leaves them out of the means rather than scoring a clipped answer as wrong), `grade`, and the side-channel metrics the user picked in Step 2. `tags[0]` is the primary grouping key (topic, task type, difficulty bucket — whichever cut the user cares about most) and becomes the section header in the eval table; further `tags` entries render as chips next to the prompt in both the eval and transcript views, so put there any short label the user needs at a glance to make sense of a score — difficulty, source, user segment, language. Decide deliberately what is chip-worthy: if it matters for reading the result it is a tag; sidecar data (provenance IDs, raw annotator notes) goes in `meta`, carried through but never rendered. `grade` is a bool, a number, or a `{metric_id: number}` dict, with an optional `explanation: {metric_id: str}` sibling for judge rubrics. With more than one quality metric — the precision/recall/specificity family from Step 2, for instance — `grade` must be the dict form keyed by metric id, e.g. `{"precision": 1.0, "recall": 1.0, "specificity": 0.0}`. The adapter reads per-case scores from `grade` and nowhere else, so a bare bool or number alongside multiple declared metrics renders as dashes in every metric column. Declare the metric ids and labels in `.claude/hillclimb/<flow>/_state.json` under `metrics` (see `eval-hillclimb.md` for the full `_state.json` shape) and have the runner populate every id on every case's `grade`. **Order matters:** the headline metric (the one the Summary tab, lite report, trajectory file, and `--verify` track) is the first `kind: "binary"` entry, else the first entry — list the metric you actually care about first, not a constant format-check. Keep each metric's `label` to ≤14 characters; the full viewer's legend truncates with an ellipsis, so put qualifiers, units, and definitions in `metrics.md`. The side-channel perf keys are read by exact name — `latency_s`, `tool_calls`, `web_searches`, `usage: {input_tokens, output_tokens, cache_read_input_tokens, cache_creation_input_tokens}` — and are the full viewer's default perf columns; if the runner did not track some, or this flow's meaningful per-case fields differ, declare your own via a `perf_fields` list in `_state.json` so the table shows what you measured instead of zeros. The metrics the user picked in Step 2 become that `perf_fields` list and show as columns in the report (full viewer) and in hillclimb's status table; unpicked ones do not. That choice is only about what to display — the runner records `model` + `usage` regardless, so `cost_usd` can be added later. It says nothing about whether the user wants a spend estimate for the eval itself; do not volunteer one unless they ask.
- **`traces/<id>_rep<k>.json`** — the full conversation for that case, a JSON list of `{role, content, thinking?, name?, attachments?}` turns where `role` is one of `system | user | assistant | tool_call | tool_result`. Each tool call is its own `{role: "tool_call", name, content}` entry (content = args, pretty-printed), each tool result a `{role: "tool_result", content}`, and assistant extended-thinking goes in the optional `thinking` field on the assistant or tool_call turn it preceded:

  ```json
  [
    {"role": "system", "content": "You are a helpful trading assistant."},
    {"role": "user", "content": "What's AAPL trading at?"},
    {"role": "tool_call", "name": "get_quote",
     "content": "{\n  \"symbol\": \"AAPL\"\n}",
     "thinking": "Need the current price."},
    {"role": "tool_result", "content": "{\"price\": 187.42}"},
    {"role": "assistant", "content": "AAPL is trading at $187.42."}
  ]
  ```

  If the flow involves images, screenshots, or generated files, save them as sidecar files and reference them via the structured `attachments` slot (on the row for inputs, on the trace turn for outputs) so the report can show them inline — see `build-eval-report.md`.

## Model identity and derived cost

Record `model` on each row from the response, not your config. `cost_usd` is **derived** from each row's `model` × `usage` plus, when present, `judge_model` × `judge_usage` (so model-graded evals show judge spend too; otherwise up to half the real cost is invisible) — by the full viewer when it is on disk, otherwise by you when you report, with the recipe in `build-eval-cost.md` (Current Models prices in `SKILL.md`; cache writes at 1.25× input, cache reads at 0.1× input). Either way the runner does not compute cost: a model swap cannot carry a stale rate, and a swap that did not take is visible. Go one step further and **assert** it: fail the attempt loudly when a response's `model` differs from the requested one beyond documented alias→snapshot resolution — a silently substituted model (a provider fallback, a capacity reroute) invalidates the comparison. Silent fallback may not appear in response fields at all, so where the provider exposes usage or billing records, cross-check the aggregate against them. For models not in the full viewer's built-in price table, add a `prices: {model_id: {in, out}}` map to `_state.json`.

## Variant directory contract

The full per-variant contract the report builder reads, including files that only matter once a second variant exists:

| file | scope | purpose | if missing |
|---|---|---|---|
| `results.jsonl` | every variant | per-case scores, perf, tags | no data |
| `traces/<id>_rep<k>.json` | every variant | per-case transcript | no click-through; can't audit behaviour |
| `change.md` | non-baseline | what changed and why; first non-heading line becomes the variant's one-line description | Harness Changes panel has no rationale — the user sees a metric moved but not what caused it |
| `change.patch` | non-baseline | unified diff of the harness files you edited, cut against the user's real source paths | no diff view in Harness Changes |
| `<name>.before.<ext>` + `<name>.<ext>` | non-baseline | before/after snapshot pair per edited file, dropped in the variant dir | no cumulative vs-baseline diff |
| `summary.json` | optional | `{"description", "label", "target": "system_prompt"\|"skill"\|"tools"\|"code", "suspicious"}` | falls back to first line of `change.md` |

Variant directories must be named exactly `baseline` or `v<N>` (`v1`, `v2`, …) — the report builder silently ignores `v1-better-prompt`, `variant_a`, or anything else that does not match, so put the descriptive name in `change.md`'s first line. For the baseline-only eval, `results.jsonl` + `traces/` is the whole job; the non-baseline rows matter the moment you — or `/claude-api hillclimb` — add a `v1/`, and missing them does not error, it produces a report whose Harness Changes panel is quietly empty.

## Scaffold, or writing your own

If there is no existing runner to adapt, **start from `shared/evals/report/runner-scaffold.mjs`** — copy it into the user's repo and fill in `loadCases` / `runCase` / `gradeCase`. The scaffold's CLI surface (`--variant` / `--model` / `--reps` / `--timeout-s`), rep-aware filenames + resume, frozen-pairwise-reference handling, read-only `_state.json`, jittered backoff, per-case wall-clock ceiling, served-model assertion, harness-integrity gate, and failure sidecar are already hillclimb-shaped, so adding `v2` later is one flag, not a refactor. The gate means the first run exits 2 until the user runs it once with `--approve-harness` (it records a sha of the runner, any lockfile beside it or in the directory it is run from, plus `_state.json.harness_paths`); that flag is the user's to pass, not yours. Treat it as a change detector for the files it digests — it does not cover `node_modules/` or anything not listed in `harness_paths`, and when the hillclimb loop later allowlists the runner command for unattended rounds, that allowlist entry is the security boundary, not the sha. If there *is* an existing runner, keep it — but check it has those same properties before the loop starts. Run the scaffold with `node` or `bun`, whichever is on PATH. If neither is installed (common in Python-only projects), do not ask the user to install one: write the runner in the project's language against the contract above (`results.jsonl` rows, `traces/<id>_rep<k>.json`, `errors.jsonl`, `baseline` / `v<N>` directories) and the field reference in `shared/evals/report/SCHEMA.md`, keeping the scaffold's properties — `--variant` / `--model` / `--reps` flags, rep-aware filenames with resume, backoff, a per-case wall-clock ceiling, a failure sidecar, and the harness-integrity gate (a sha over the runner file plus `_state.json.harness_paths`, refusing to run on mismatch until the user re-approves — that approval is theirs to give, never yours, exactly as with the scaffold's `--approve-harness`).
