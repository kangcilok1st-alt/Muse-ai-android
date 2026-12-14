---
name: goal-loop
description: Write effective goal contracts for persistent self-checking agent loops (plan -> act -> test -> review -> iterate until a verifiable stop condition). Use when the user mentions a goal loop, a long-running autonomous run, wants a goal prompt drafted, needs a verifiable stop condition, or complains the agent stops too early or drifts on long tasks.
disable-model-invocation: true
---

Adaptation note: This skill is subordinate to Muse's own goals, memory, scheduling and delegation systems. It must not start a competing memory tree, goal system or delegation layer for Muse itself unasked. It applies to agent and bot projects or when the user explicitly invokes it.

# Goal Loops

A goal loop turns a prompt into a **persistent agent** that keeps iterating
plan -> act -> test -> review until a stop condition is met, instead of ending its turn
and waiting for input. It is a **contract enforcer with a verification loop** - NOT a
budget command, a safety boundary, or a "run forever" button.

In Muse, pursue a goal contract with Muse's own goal and task tools rather than any external launch mechanism.

## When to use

Only when ALL three are true:
1. The task is >30 min of mostly mechanical work.
2. There is a **verifiable stop condition** (tests pass, coverage >= X, build green with
   zero warnings).
3. The repo is agent-ready: working build, decent tests, standing instructions present.

Fits: framework/library migrations, coverage lifts, TDD feature builds, refactors guarded
by contract tests, analyzer/warning cleanups, EF model refactors with a green migration
suite. Bad fits: exploratory work, vague "improve this", anything without a "done"
definition, production credentials, destructive shared-infra operations.

## The 5-part contract (every goal needs this)

1. **Objective** - one sentence, one concrete outcome.
2. **Constraints** - what must NOT change (public API, files, libs, conventions).
3. **Validation command** - the exact shell command that proves progress.
4. **Stop condition** - verifiable: "stop when X passes" OR "when further changes need
   human/product input".
5. **Documentation** - one sentence committing the agent to concise, targeted docs for
   every change (new `.md` files or focused updates).

Plus: tell the agent what to read first, and ask for checkpoints with a short progress log.

Template (emit only the contract body):

```
**Objective:** <one-sentence objective>
**Read first:** <files / PLAN.md / work item>
**Constraints:** <what not to change, libs, conventions>
**Validate:** `<exact command>` after each change
**Document:** Write concise, targeted documentation for all changes - new .md files or focused updates to existing docs.
**Checkpoints:** work in checkpoints and log progress briefly
**Stop when:** <verifiable condition>, OR when further changes require human/product input
```

### Example: migration (.NET)

```
**Objective:** Migrate this solution from Newtonsoft.Json to System.Text.Json.
**Read first:** Directory.Packages.props, src/, tests/
**Constraints:** no public API changes; keep custom converters behaviorally identical; no new dependencies
**Validate:** `dotnet build -warnaserror` then `dotnet test` after each change
**Document:** Write concise, targeted documentation for all changes - update existing docs where they exist.
**Checkpoints:** work in checkpoints; log progress briefly
**Stop when:** full test suite passes with zero build warnings, OR when a serialization behavior difference requires a product decision
```

### Example: coverage lift (.NET, coverlet)

```
**Objective:** Raise line coverage in src/Auth/ from ~40% to >=75%.
**Read first:** src/Auth/, tests/Auth.Tests/, CLAUDE.md
**Constraints:** no new dependencies; mirror existing xUnit test style; do not modify production code unless strictly required for testability
**Validate:** `dotnet test /p:CollectCoverage=true /p:Include="[*]MyApp.Auth.*"` (coverlet.msbuild)
**Checkpoints:** work in checkpoints; log the coverage delta each one
**Stop when:** coverage >=75% AND all tests pass, OR when uncovered code needs design changes
```

### Writing rules

- **One objective, one stop condition.** Not a backlog.
- **Documentation is mandatory** - one sentence in every contract.
- **Never instruct the agent to create ADRs** - those need explicit user approval.
- **Forbid reward-hacking explicitly:** "Do not delete, skip, weaken, or narrow tests to
  make the goal pass." Otherwise the agent may game the stop condition.
- **Keep the goal compact.** Long detail goes in a file (`PLAN.md` / `GOAL_BRIEF.md`)
  the goal points to.
- Use **literal strings** for paths, commands, work-item numbers - exact.
- Forbid scope creep explicitly: "Do not refactor unrelated code. Do not add dependencies."
- Tell the agent when to pause: "If <condition>, pause and ask before proceeding."
- Short, vague goals burn tokens for no extra value over a normal prompt.

## When a goal drifts

- **Minor drift:** type a correction - it folds in and continues.
- **Loose objective:** stop it, read the state, re-issue a TIGHTER contract. Do not pile instructions onto a
  vague goal.
- **Bad mess:** kill it, `git status` / `git stash`, meta-prompt a better contract
  (below), restart. Combine with a worktree approach: a goal loop inside its own
  worktree cannot damage your main checkout, and a failed run is one
  `git worktree remove` away from gone.

Do not let a drifting loop keep running "to see where it goes" - tokens burn and diffs
compound.

## Meta-prompting trick (highest leverage)

Hand-written goals under-specify. Ask a second session with the codebase loaded to:
(1) inspect the code, (2) surface hidden assumptions/constraints/edge cases, (3) emit the
structured contract block using the template above. Paste that into the real run.
Order-of-magnitude better than writing the contract cold. You can also do it inline:
"Inspect this repo, draft yourself a goal contract with a verifiable stop condition, ask
clarifying questions if the intent is underspecified, then pursue it."

## Operational tips

- **Always review the diff before merging.** Long autonomy means MORE code to validate,
  not less.
- First run: pick a 30-minute scoped task and watch how the loop actually stops before
  trusting it overnight.
- Bake recurring policy into standing instructions so every goal inherits it without
  restating: adversarial self-review before declaring done, an extra QA pass even when
  tests pass, the standard validation command.
- Keep permission prompts / sandboxing tight; a goal loop with broad permissions and no sandbox is
  how unattended mistakes scale.

## Mental model

Stop writing prompts; start writing **specifications with stop conditions**. Spend the
time upfront defining "done" - the run takes care of itself.
