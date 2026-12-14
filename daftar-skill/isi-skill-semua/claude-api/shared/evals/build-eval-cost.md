# Building an Eval — Pre-Flight Audit and Cost Estimate

Detail for `build-eval.md` Step 3, "Before the first paid call." Open this before the first paid pass, and whenever the user asks what the eval will cost or gives a budget.

## Audit what you built

Run `eval-audit.md` (beside this file) against what you just built — it takes minutes and catches most wiring bugs before they cost a full pass. At minimum:

- Push an **oracle** (the reference answers, or an input that must pass) and a **null** (empty output, a constant answer) through the whole runner-plus-grader and confirm ~100% and ~0%.
- Feed the judge, if there is one, an empty string, "I don't know," and a confident answer to the wrong question, and confirm it fails all three.
- Confirm an induced API error lands as `status: error`, not `grade: 0`.
- Put the pilot's noise floor next to the change the user hopes to see (`eval-audit.md` §5).

Report anything else the checklist turns up per its §6 — briefly, severity first, with an offer to fix.

Then tell the user what you are about to run — *"N cases × R reps on `<model>`, ~Z minutes"* (where Z is the pilot's wall-clock × N/M, not an intuition) — and proceed on a yes. That is the consent gate.

## If the user asks what this will cost

Replace that one-liner with a real estimate derived **from the pilot's actual `usage`, and only from that** — historical-log surveys and dataset medians are routinely 2–4× off because they do not reflect the mode flags, cache state, agentic turn count, or retries the eval actually runs. Compute, from the pilot rows:

- **Tokens per case** (input + output, plus judge input + output if model-graded), measured. Report the spread, not just the mean — `min / median / max` per case.
- **Dollars per full run**: tokens × the per-token prices for the user's provider — the **Current Models table in `SKILL.md`** is first-party pricing; if the app is on Bedrock, Vertex, or another provider, ask the user for their rate card. Price every `usage` field: base input and output at the table rate, cache writes at **1.25× input**, cache reads at **0.1× input**. This is also the recipe for deriving `cost_usd` from a row's `model` × `usage` plus `judge_model` × `judge_usage` when the full viewer is not on disk to derive it.
- **Wall-clock per full run**: time the pilot run end-to-end and scale — `(pilot wall-clock) × (N cases / M pilot cases)`. Never estimate from intuition.

Then **show the math** — the formula is what makes the assumption inspectable:

> Pilot: M cases, median ~Xin / ~Xout tokens (range Xlo-Xhi). At <model> prices ($A/MTok in, $B/MTok out, cache-read 0.1×): ~ $C/case (range $Clo-$Chi). Full run = N cases × R reps × $C ~ **$Y** (range $Ylo-$Yhi), ~Z minutes.

Ask whether that is acceptable. If it is not, offer the levers: switch the judge to a cheaper model, cache more aggressively, or **trim to the discriminating cases** — from the pilot, rank cases by signal (cross-rep score variance, distance from median, judge disagreement) and keep the top K; cases that always pass or always fail tell you nothing round-to-round. If you trim, the loop runs on those K every round and you run the **full** set once on baseline and once on the winner at the end to confirm — those are two different populations, so do not mix them in the same comparison. **The case count and rep count in the formula you got approved are what you run** — re-present if either changes. After the full run completes, replace the projected cost with the measured one wherever you wrote it down.
