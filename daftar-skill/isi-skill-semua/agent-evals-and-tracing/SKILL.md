---
name: agent-evals-and-tracing
category: agent-frameworks
description: >
  Evaluate and trace agentic LLM systems end to end — score whole trajectories and tool-call
  accuracy, choose deterministic (final-state / exact-match) vs LLM-as-judge grading, measure
  reliability with pass^k (all-of-k, tau-bench) not just pass@1, and record OpenTelemetry GenAI
  style traces of every LLM and tool span. Use when someone says "eval my agent", "is my agent
  reliable", "trace / observe the agent", "LLM as judge", "tool call accuracy", "trajectory eval",
  "pass^k / pass@k", "regression test for agents", "why did the agent do that", or "agent observability".
when_to_use:
  - "You built an agent and need to know if it actually works — measure success, not vibes"
  - "You want reliability, not luck: does it solve the same task on every one of k tries (pass^k)?"
  - "You need to grade whether the sequence of tool calls (the trajectory) was correct"
  - "You must choose between deterministic grading and an LLM-as-judge and wire one up"
  - "You want traces of every LLM/tool span to debug behaviour"
  - "You need a repeatable regression harness / dataset run to catch agent quality drift over releases"
when_not_to_use:
  - "You just want structured output from one LLM call — use instructor-structured-outputs or baml-structured-prompts"
  - "You're optimizing/compiling prompts against a metric — use dspy-program-optimization or prompt-optimization"
  - "You want a Swarm-specific test rig only — use swarm-evaluation-harness"
  - "You're defending against prompt injection / jailbreaks specifically — use llm-guardrails-injection-defense or swarm-guardrails"
  - "You need to build the agent itself — use openai-agents-sdk, pydantic-ai-typed-agents, langgraph-durable-workflows, or crewai-flows-orchestration"
keywords: [agent eval, agent evaluation, llm as judge, tool call accuracy, trajectory eval, pass^k, pass@k, pass hat k, tau-bench, tau2-bench, reliability, opentelemetry, otel genai, tracing, observability, dataset run, regression test, agent observability]
similar_to: [swarm-evaluation-harness, dspy-program-optimization, prompt-optimization, openai-agents-sdk, langgraph-durable-workflows]
inputs_needed:
  - "The agent (a callable) and a labelled task set: inputs + expected final state or reference answer"
  - "Grading mode: deterministic (exact/final-state) where possible, else an LLM-as-judge with a rubric + judge model"
produces: A runnable eval harness (trajectory + tool-call scores, pass^k reliability, trace records you can inspect)
status: stable
owner: seb.duffy
updated: 2026-07-09
---

# Agent Evals & Tracing

Agents are stochastic and multi-step, so a single "it worked once" tells you nothing. This skill sets
up **measurement** (trajectory + tool-call grading, deterministic vs LLM-as-judge, **pass^k**
reliability) and **observability** (a trace record of every LLM and tool span, in OpenTelemetry GenAI
shape) so you can prove an agent works and see *why* when it doesn't.

## When to use

Reach for this after you have a working agent and need a number you trust: a regression gate before
release, a reliability score for a flaky agent, or a trace to debug a weird tool call. The reliability
framing is grounded against **tau2-bench**.

## Prerequisites

- **Judge model**: LLM-as-judge calls a model — set `OPENAI_API_KEY` /
  `ANTHROPIC_API_KEY`. Prefer a *different, strong* model as judge than the one under test.
- Honest note: deterministic grading needs **no** model or backend and is the cheapest, most stable
  signal. Reach for LLM-as-judge only when the correct answer is open-ended.

## Recipe 1 — Choose your grader (deterministic first)

Grade the **final state / outcome** whenever you can; fall back to a judge only for open-ended text.

```python
# Deterministic: cheap, zero variance, no API calls. Use for tool args, DB state, exact/JSON answers.
def grade_final_state(actual: dict, expected: dict) -> bool:
    return actual == expected          # or subset/JSON-diff; assert the WRITES the agent made

def grade_tool_calls(actual_calls: list[dict], required_calls: list[dict]) -> float:
    """Fraction of required (name, args) tool calls that appear in the trajectory."""
    hits = sum(1 for r in required_calls if r in actual_calls)
    return hits / len(required_calls) if required_calls else 1.0
```

This is exactly tau-bench's philosophy: it judges success on the **final world state** (the database
and required outputs vs an annotated goal), not the wording of the conversation.

## Recipe 2 — LLM-as-judge for trajectory & tool-call accuracy

When the answer is open-ended, send the ordered trajectory to a judge model and get a labelled score.
Constrain the judge's output to a fixed set of labels (for example `correct` or `incorrect`) so
parsing is reliable, and ask for a short explanation for debugging.

Judge prompt pattern:

```
You are grading an AI agent's TOOL-CALL TRAJECTORY.
[User goal]: {goal}
[Ordered tool calls the agent made]: {tool_calls}
Did the trajectory use the right tools, in a sensible order, with correct arguments,
and avoid unnecessary or destructive calls? Answer with a single word: correct or incorrect.
```

Worked example row: goal "cancel order 42 then email the user", tool calls
"get_order(42) -> cancel_order(42) -> send_email(user, 'cancelled')" should grade `correct`.

Use the same pattern with different templates for **tool-call correctness**, **relevance**,
**hallucination**, or a custom rubric. Keep judge prompts short, binary, and give a rubric — vague
judges are noisy. Always spot-check a sample of judge labels against your own reading.

## Recipe 3 — pass^k reliability (tau-bench), not pass@1

- **pass@k** = at least one of k tries succeeds (good for code where you can pick the winner).
- **pass^k** = *all* k tries succeed, averaged over tasks — the tau-bench headline. One flaky failure
  tanks it. Use when a single failure is costly (policy adherence, money movement) and the agent
  can't self-check. Unbiased per-task estimator from n trials with c successes: `C(c,k) / C(n,k)`.

Run multiple trials per task, then compute the curve from your own results (one row per trial:
task_id, success). Sample: task t1 passes, passes, fails; task t2 passes three times. That gives
pass^1=0.8333, pass^2=0.6667, pass^3=0.5000 — watch it decay: that decay IS the reliability signal.

A high mean success rate with a collapsing pass^k means the agent is inconsistent — ship-blocking for
customer-facing agents even if pass^1 looks fine.

## Recipe 4 — Regression harness on a frozen dataset

Freeze a labelled dataset (input plus expected output or final state per item) and re-run your agent
and graders on every release to catch drift. Compare runs over time: same items, same graders, same
judge model. A score attached to the trace for that item keeps grading next to the behaviour that
produced it.

## Verify

- The pass^k computation on the sample above gives `pass^1=0.8333 … pass^3=0.5000` — matches
  the hand computation, so the estimator is right.
- A judge run returns labels that are only your allowed labels (never free text);
  any empty or off-list label means the judge went off-script — tighten the prompt.
- Deterministic grades are byte-stable across re-runs; a judge grade that flips on re-run is a signal
  your rubric is too loose.

## Pitfalls

- **pass@1 flatters flaky agents.** Report pass^k (k≥3–5) for anything customer-facing; a good mean with
  collapsing pass^k is a red flag, not a pass.
- **Judge = same model as agent** → correlated blind spots and grade inflation. Use a different, strong
  judge and validate it against human labels on a sample before trusting it.
- **Grading the transcript instead of the outcome.** Prefer final-state/tool-arg checks (tau-bench style);
  conversations can sound perfect while the DB write was wrong.
- **Too few trials.** pass^k needs multiple trials per task (n ≥ k). One run per task gives you nothing
  about reliability.
- **Unbounded LLM-judge cost.** Judges are LLM calls; cap concurrency, sample, and cache. Reserve them
  for genuinely open-ended answers — deterministic checks are free and never flake.
- **Non-deterministic "deterministic" checks.** Normalise whitespace/ordering/JSON key order before
  exact-match, or your baseline grader will flap.

## Sources

- tau2-bench: https://github.com/sierra-research/tau2-bench · pass^k: https://www.philschmid.de/agents-pass-at-k-pass-power-k
