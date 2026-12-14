# Hill-Climb State Layout and File Contracts

Detail for `eval-hillclimb.md` Step 3. Open this when setting up or resuming a flow directory, writing `_state.json` / `results.jsonl` / `summary.json` / traces, or making artifacts visible in the report. The report generator reads this tree directly, so file and field names are an exact contract, not a suggestion.

If the user already has a results directory and layout from a prior eval, keep theirs — what matters is that each run produces the per-case data from Step 0 (full transcript, `model`, `usage`, grade dict, all from the same model call). The layout below is the default when starting fresh: `.claude/hillclimb/<flow-name>/` is reasonable, or wherever fits their repo.

```
.claude/hillclimb/<flow>/
  _state.json            # loop state + report config - shape below
  metrics.md             # free-text rubric (markdown) - what each metric means; the full viewer renders it
  narrative.md           # model-authored running exec summary - rewritten after every round; final version in Step 5
  trajectory/
    scores.tsv           # derived by the report builder (full or lite): per-case mean of the primary metric, one column per round
  baseline/
    results.jsonl        # one JSON object per (case, rep) - shape below
    summary.json         # per-variant header - shape below
    traces/
      <id>_rep<k>.json   # full transcript, one file per rep, every case (the analyzer is handed only the train ones - Step 4)
  v1/
    change.md            # what changed this round and why (from the analyzer)
    change.patch         # the actual diff applied to the codebase
    results.jsonl  summary.json  traces/<id>_rep<k>.json
  v2/
    ...
```

## `_state.json`

Everything is optional except the split ids; `metrics` and `perf_fields` override what the report infers from the data. `best.round` is 0-indexed (0 = baseline). If the eval has multiple metrics, **the first `binary`-kind metric (else `metrics[0]`) is the report's headline** — order the list accordingly. `goal` records the Step 1 answer — the metric or perf field being optimized, its direction, and the metrics it must hold — so `best` is picked against the goal, not blindly against the headline, and a resumed session doesn't silently revert to climbing the score. `approve_each_round` records the Step 2 choice about showing each diff before it runs. `harness_paths` are the repo-relative runner, grader, and any file the eval command executes; `harness_sha` is written by the runner on `--approve-harness` — never edit it by hand.

```json
{ "current_round": 2, "reps": 2,
  "goal": {"target": "pass", "direction": "higher", "hold": ["cost_usd"]},
  "approve_each_round": false,
  "best": {"round": 1, "test_score": 0.70},
  "train_ids": ["case_01"], "test_ids": ["case_02"],
  "harness_paths": ["eval/run-eval.mjs", "eval/grade.mjs"],
  "harness_sha": "...written by the runner on --approve-harness; never edit by hand...",
  "metrics": [
    {"id": "pass",      "kind": "binary", "label": "Pass"},
    {"id": "quality",   "kind": "judge"},
    {"id": "verbosity", "kind": "float",  "better": "lower"}
  ],
  "perf_fields": [
    {"id": "cost_usd",  "label": "Cost",    "unit": "$"},
    {"id": "latency_s", "label": "Latency", "unit": "s"}
  ],
  "prices": { "my-custom-model": {"in": 2.0, "out": 8.0} } }
```

For a cost or latency goal, `cost_usd` / `latency_s` must be in `perf_fields` whether or not build-eval picked it as a display column — the goal forces the column. The Step 1 goal example: `"goal": {"target": "cost_usd", "direction": "lower", "hold": ["accuracy"]}`.

Record split IDs exactly as they appear in `baseline/results.jsonl`'s `prompt_id` — a runner that sanitizes ids for file paths keys its rows on the sanitized form. Fix the split once; don't change it.

## `results.jsonl`

One line per case per rep, **appended as each case completes** so a crash doesn't lose finished work. `grade` can be a bool, a number, or a `{metric_id: number}` dict; `explanation` is an optional `{metric_id: "judge reasoning"}` sibling for judge-kind metrics. Put the full prompt text in `prompt` (the report shows it). `tags` is ordered — `tags[0]` is the primary grouping key, and the train/test split is stratified by it. Record `model` from the response, not from config: `cost_usd` is derived from each row's `model` × `usage` (plus `judge_model` × `judge_usage` when present), so a model swap can't carry a stale rate and the runner doesn't compute cost at all. The full viewer does that derivation when it is on disk; otherwise compute `cost_usd` per row yourself when you report, with the recipe in build-eval.md § Before the first paid call (Current Models prices in `SKILL.md`; cache writes at 1.25× input, cache reads at 0.1× input) — that is where the status table's `$/run` and `spend` come from. The adapter is forgiving on input: `prompt_id` may also be spelled `id` or `case_id`, and if `_state.json` omits `metrics` they're inferred from the union of grade keys. Perf keys are read by exact name.

```json
{ "prompt_id": "case_17", "rep": 0, "prompt": "...full prompt text...",
  "tags": ["topic-a", "hard"],
  "grade": {"pass": 1, "quality": 7.2, "verbosity": 3.0},
  "explanation": {"quality": "Cites two sources; balanced."},
  "model": "claude-opus-5-5",
  "latency_s": 12.4,
  "tool_calls": 2, "web_searches": 1,
  "usage": {"input_tokens": 1200, "output_tokens": 480} }
```

Two more optional per-row keys the report understands: `attachments` (a list of `{kind: "image"|"file"|"url", ref, alt?}` shown alongside the prompt) and `meta` (an arbitrary dict surfaced in the transcript header).

Cumulative spend, when tracking against a budget, is `sum(cost_usd)` over every `vN/results.jsonl` plus the billed `usage` recorded on failed attempts in each variant's `errors.jsonl` sidecar (failed spend is still spend) — never a maintained counter.

## `summary.json`

Per-variant header for the report, not aggregate stats (the report recomputes those from `results.jsonl`). All optional; `target` is one of `"system_prompt" | "skill" | "tools" | "code"`. Record a judge-gaming concern as a one-line `suspicious` string so it stays attached to the variant (the full viewer shows it as a warning badge).

```json
{ "description": "Enable web_search tool",
  "target": "system_prompt",
  "suspicious": "val lift not replicated on a second seed" }
```

## Traces and trajectory

`traces/<id>_rep<k>.json` is the verbatim conversation as a JSON list of `{role, content, thinking?, name?}` turns where `role` is `system | user | assistant | tool_call | tool_result`. Keeping them per-round, one file per rep, means by round 3 the analyzer can diff `baseline/traces/case_17_rep0.json` against `v2/traces/case_17_rep0.json` and see exactly what behavior changed. Write a trace for every case, test included — the train/test wall is enforced at hand-off (Step 4 passes only the train files), not by withholding test traces from disk, which the report and Step 5's before/after pairs need.

`trajectory/scores.tsv` is the at-a-glance cross-round view: one row per case, one column per round, cell = that case's mean primary-metric score. The report builder (full or lite, identically) derives it from the `results.jsonl` files, so the runner doesn't write it and it can't drift. When reading it to pick focus cases, filter to train rows only — test-row movement in a change proposal leaks the held-out signal.

**Non-text payloads in traces:** don't embed raw base64 or binary blobs in trace text — they bloat the file and render as noise. Write each image or binary payload to a sidecar file and put a markdown reference at the point in the turn where it appeared — `![](<path from flow root>)` for an image, a link for anything else — so the report shows a thumbnail and the analyzer can open the real file. Only fall back to a bare placeholder like `<[binary: 12kB]>` when the payload genuinely isn't worth keeping.

## Making artifacts visible

If the flow consumes or produces visual or structured artifacts — input images or PDFs, computer-use screenshots, generated HTML/SVG/plots, files the model wrote — a human reviewing a case must be able to see them, not just a filename: rendered in the Transcripts tab with the full viewer, opened from the referenced path otherwise. The full viewer has prebuilt slots; the runner just fills them:

- **Input artifacts** — on the `results.jsonl` row: `"attachments": [{"kind":"pdf","ref":"baseline/inputs/case_3.pdf","alt":"source doc"}]`. Renders above the first user turn.
- **Output artifacts** — on the trace turn that produced them: `{"role":"assistant","content":"...","attachments":[{"kind":"html","ref":"v2/out/case_3.html"}]}`. Renders below that turn. Write the artifact to disk under the variant dir and `ref` it relative to the flow root.
- **Rich content in the response text** — fenced ` ```html `, ` ```svg `, ` ```json ` blocks in an assistant turn's `content` get a "> Render" toggle automatically; nothing extra to write.

The full viewer renders `image`/`svg` inline, `html` in a sandboxed scrollable iframe, `pdf` in the browser's native viewer, `json`/`text` in a `<pre>` — each with a Hide/Show toggle. Anything else (`file`: docx, pptx, ...) shows as a download chip. Paths under ~2 MB are inlined into `report.html`; larger ones stay as download links so the report doesn't balloon. **One slot per artifact:** when a turn has `attachments`, the viewer suppresses its inline-render toggle for fenced blocks in that turn's text — put the output in `attachments` once and keep the response text plain source. The lite report renders none of this — it links each trace file, and the analyzer and user open the `ref`'d files directly — so keep every `ref` relative to the flow root either way. If a flow needs something the prebuilt viewer doesn't cover, edit `report/frontend/atoms.jsx` (`ArtifactView`) and rebuild via `frontend/scripts/build.sh` (the frontend sources are not extracted with this skill).
