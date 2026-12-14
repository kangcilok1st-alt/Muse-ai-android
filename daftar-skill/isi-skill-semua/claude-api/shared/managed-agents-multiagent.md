# Managed Agents - Multiagent Sessions

A coordinator delegates to other agents within one session. All agents **share the container and filesystem**; each runs in its own persistent **thread** — context-isolated, with its own history, model, system prompt, tools, MCP servers, and skills. The coordinator can follow up with a subagent it called earlier; that thread retains its prior turns.

The SDK sets the `managed-agents-2026-04-01` beta header automatically on `client.beta.{agents,sessions}.*`; no extra header is needed. Platform guide: `https://platform.claude.com/docs/en/managed-agents/multiagent-orchestration.md` (per-language bindings: WebFetch it; `shared/live-sources.md`).

## When to use it - start with `self`, then add cheaper workers

**If work splits into independent pieces** (several sources, many files/records, "look into N things, then summarize") or one piece would fill the context with reading, **use multiagent instead of one long loop.** Pieces run in parallel threads with fresh contexts; only reports return, so the coordinator stays small. No orchestration code: the coordinator gets delegation tools automatically; your client creates one session and reads one stream. Work too big to hand out one task at a time (hundreds of documents) belongs in dynamic workflows (§ Dynamic workflows).

**Not for one question at a time.** A Q&A/tutoring/support agent answering one at a time works out each answer itself: no checker/voter/auditor roster and no client-side second pass (re-check loop, another session/model call), however strongly accuracy is stressed — each pass multiplies every answer's cost. A no-model check in your code (e.g. each cited quote appears verbatim in the source) is fine, as is resending a failing answer to the same session a few times at most. For accuracy: give it the documents/tools, tell it in `system` to check its own work, raise effort (`model: {"id": ..., "effort": ...}`; `shared/managed-agents-core.md` § Effort). An advisor (§ Advisor) is separate, not an extra pass. If the user explicitly asks for a checker, build it and state its added cost per answer. Delegating reading for one many-source question is fine.

**Step 1 — smallest roster: the agent itself.** `multiagent={"type": "coordinator", "agents": [{"type": "self"}]}` on an otherwise unchanged agent; session creation is unchanged. The coordinator hands self-contained sub-tasks to copies of itself (same model/system/tools, minus delegation) and combines reports.

**Step 2 — cheaper workers for reading-heavy work.** Searching/reading/extracting is many input tokens, little hard reasoning: add an agent on Claude Haiku 5.5 (Sonnet 5.5 if it needs more judgment), narrow `system`, only needed tools, listed next to `self`. It runs/bills on its own model/system/tools; the large model plans, verifies, synthesizes.

**Step 3 — specialists** for different skills: own agent/model/narrow `system`/tools, rostered by ID next to `self`; one agent can be spawned many times (e.g. parallel read-only reviewers + a test writer), and pipelines fit too (extractor → verifier → lead writing `/mnt/session/outputs/`). Worked examples: detail file `managed-agents-multiagent-roster-examples.md`.

- **Good fits:** parallel research, large reading, narrow specialists. **Poor fit:** small single-step tasks (delegation round-trip + re-briefing).
- **`name`/`description` are read by the coordinator** to choose whom to spawn (`self` appears under the coordinator's name): say what each is good at and what to hand it. Names unique; never name an agent `self`.
- **Coordinator `system` states the delegation policy**: what to hand off/to whom, how many at once, what to keep, what's too small (sample: `shared/model-migration.md` *Delegating to subagents*). Subagents see none of the coordinator's conversation — each task carries its paths, constraints, and report format. Spawning returns immediately; reports arrive in later turns.
- **Web domain lists layer, never widen:** a roster agent is bound by its own, every caller's, and the coordinator's current `allowed_domains`/`blocked_domains` (allow intersect, block union). Disjoint allow-lists leave the tool present but calls fail `url_not_allowed`; keep roster allow-lists inside the coordinator's (`shared/managed-agents-tools.md` § Web search & web fetch settings).
- **Limits:** 1–20 roster entries, at most one `self`, each spawnable many times; one delegation level (roster members must not have `multiagent`); max 25 child threads/session including idle — archive finished threads to free slots. Advisor and workflow-run threads are exempt from the 25.

## Declare the roster on the coordinator

`multiagent` is a **top-level field** on `agents.create()`/`agents.update()` — not `tools[]`, not `sessions.create()` (the roster resolves from the coordinator). For a roster only use `{"type": "coordinator", "agents": [...]}`; the `multiagent_20261001` variant (§ Dynamic workflows) enables workflows/delegating by default.

| Entry | Shape | Notes |
|---|---|---|
| String | `"agent_abc123"` | Latest version of a stored agent |
| Reference | `{type: "agent", id, version?}` | Omit `version` to pin latest at coordinator save |
| Self | `{type: "self"}` | Coordinator spawns copies of itself |
| Advisor | `{type: "advisor", model}` | Primary thread consults mid-turn; at most one (§ Advisor) |

Session `agent_with_overrides` apply to coordinator + `self` copies only; ID-referenced roster agents use their as-created config (`shared/managed-agents-core.md`). The coordinator gets `list_agents`/`send_to_agent`. Rostering an agent with `multiagent` set (either type) is a validation error. **Inference geo pins must be roster-uniform** (`model.inference_geo`): coordinator and every member same value or all unset, else 400 at save and on session `model` overrides changing a pin.

## Dynamic workflows - for work too big to hand out one task at a time

For hundreds of documents, many sources, or the same step across many items, enable **dynamic workflows**: the agent writes a plan running many agents in phases, executed in the background as a **workflow run** while it continues or ends its turn. Shape: `multiagent: {"type": "multiagent_20261001", "workflows": {"type": "enabled"}}` — Managed Agents, not Claude Code's `Workflow` tool.

- **User said no to workflows** → leave off, say so in the closing reply; roster-only means `coordinator`, or `workflows: {"type": "disabled"}` on the new type (default is enabled). Silence is not a no.
- **Closing reply when on:** workflows are on, what they do for this job, every run agent uses tokens so the session needs a budget, and how to turn them off. Also say the agent is built on Claude Managed Agents (and if chosen because the project/CLAUDE.md/memory already uses it, say so).
- **Choose by shape:** roster for several well-scoped tasks/cheaper workers/specialists (listable, streamable threads; advisor allowed); workflows when pieces exceed the 25 child threads — if a roster would batch the whole job to stay under 25, use workflows; neither for simple or one-question agents. Workflows combine with a roster/advisor; a run uses `workflows.predefined_agents` plus plan-defined agents, not the roster.
- **Configuration:** `workflows.predefined_agents` ≤20 created agents (roster forms minus advisor). `workflows.inline_agents`/`subagents.inline_agents` default enabled (plan/agent may define agents); disabling either requires its list to hold ≥1 agent, else 400. `subagents: {"type": "enabled", "predefined_agents": [...]}` is the roster (≤20). Advisor is `advisor: {"type": "enabled", "model": ...}`, never a `subagents.predefined_agents` entry. Omitted on create: `workflows`/`subagents` enabled, `advisor` disabled. Same block in TypeScript; YAML frontmatter in `ant apply` files.
- **SDK types:** use `BetaManagedAgentsMultiagent20261001Params` and `workflow_run.*` event types. Older SDK → ask user to upgrade (`python/claude-api/sdk-upgrade.md`); if declined/unavailable, use cURL/`ant` + note to upgrade. Never cast/silence the checker.
- **System prompt must say when to start a run** (no API starts one; work arrives as `user.message`, agent decides): name run-worthy tasks and small ones it does itself, never "always use a workflow". It can also shape runs: second review of every item when misses are costly (~+1 agent/item; >~500 items batch several/item under the 1,000 limit; omit for cheap/fast; doesn't change the one-question rule), failure isolation ("list failed items as not covered"), date/time taken inside the workflow for every agent (UTC, not promised), and a time limit a few× expected work (agent-set only; default 24h).
- **Run agents:** listed agents keep their config; plan-defined agents get plan system prompt, session model, and today the session's tools/MCP/skills with permission policies (not promised). No list → plan defines all. Server creates threads as needed.
- **Update/off:** updating `multiagent_20261001` merges level by level (objects need `type`; omitted keys keep values; `null` resets member+contents to default — so never `workflows: null` to disable; sent lists replace; type-changed members replace whole, resend their lists; omitting `multiagent` keeps all). Switching types replaces the whole block — resend roster/advisor in the new shape. Existing sessions keep their create-time setting. An agent with `multiagent` can't be rostered or in `workflows.predefined_agents`. `ant__...` custom tools restrict updates/sessions (detail file). Set the **session budget at creation** (can't add later); runs pause at it and resume on raise/remove.

### Following a run

Follow `workflow_run.*` events on the primary stream (also in session event list; no webhooks); the plan and run-management calls are invisible. `workflow_run.created` (`wrun_` id, name, description/`null`, phases), `status_running`, `status_idle` (paused, reason unstated), `status_ended` (`result`: `completed`/`error`/`stopped`; always last), `error` (run error or refused start; open-run limit gives `max_workflow_runs_error`, `workflow_run_id: null`), `phase_started`/`phase_ended`. An `error` event isn't a run's end — track `created`→`status_ended`. After `status_ended`, an off-stream ending notice gives the agent a turn; don't await `agent.thread_message_received`. Done = first `session.status_idle` with `end_turn` and no run open (`requires_action`/`budget_reached`/`retries_exhausted`/your interrupt's idle don't count). No list-runs endpoint: after reconnect, filter session events to `workflow_run.*` statuses. Run threads are listable/readable/streamable, take no input/interrupt by ID, carry `workflow_run_id`, are exempt from the 25 limit, and are server-archived by run end. Payloads, phase/result semantics, done edge cases, follow loops: `managed-agents-multiagent-workflow-runs.md`.

### Reading the plan the agent wrote

The API exposes the plan nowhere; only run/phase names/descriptions and per-thread inputs. Asking the agent to print it is a paid turn — disclose and get approval unless already covered — then when done send: "Print the workflow that you started the run with, word for word, in one code block. Do not start another run." It's the agent's copy, not a record; verify phase names against `workflow_run.created` (cut to 64 chars). Never rerun to obtain it. **Read it before proposing quality/cost/speed changes**; offer unasked after the first run following a prompt change, when no thread starts during an open phase, and when results vary. Inspection checklist: `managed-agents-multiagent-workflow-runs.md`.

### Interrupting, while a run is open, and limits

`user.interrupt` (no ID, or primary) stops the agent's turn, ends no run; naming a run thread is 400. Runs may pause/continue; paused lifetime may still expire (`timeout_error`). Answer waiting tool calls first (deny confirmations / `is_error` custom results to cancel; `user.message` 400s while `idle`/`requires_action`). Stop/continue runs by messaging the agent (raise budget first if `budget_reached`). While runs are open, archive/delete/`sessions.update` may 400 `workflow_run_open` or end the runs — don't if you want the work. Run-thread tool calls cross-post to the primary stream; answer by tool ID as they arrive. Limits: 64 concurrent threads/run today (not promised), 1,000 threads/run life (`thread_limit_error`; count may pass it), 24h default lifetime (agent may shorten), 10 open runs/session incl. idle, names cut to 64 chars, descriptions 256. Full semantics: `managed-agents-multiagent-workflow-operations.md`.

## Threads and multiagent events

The session stream is the **primary thread**: coordinator trace plus condensed subagent activity (status transitions, cross-thread messages — not every tool call). Per-thread via `client.beta.sessions.threads.*`: `.list`, `.retrieve`, `.archive`, `.events.list`, `.events.stream` (HTTP `/v1/sessions/{sid}/threads/...`).

`SessionThread`: `id`, `status` (`running`|`idle`|`rescheduling`|`terminated`), `agent` snapshot (advisor form for advisor threads; `inline` form, no `id`/`version`/`multiagent`, for plan/coordinator-defined agents), `parent_thread_id` (null for primary, which is listed), `workflow_run_id` (null unless a run thread), `archived_at`, optional `stats`/`usage`. Per-thread `usage.list_cost` doesn't sum to the session total — session figure is authoritative. Any thread `running` ⇒ session `running`. Drain thread streams to `session.thread_status_idle`, checking `stop_reason`.

**One shared session budget** across threads (no per-thread caps), each priced at its served model, pausing independently (`budget_reached`); `requires_action` outranks the cap at session level (`shared/managed-agents-core.md` § Session budgets).

Session-stream events: `session.thread_created`, `thread_status_running`, `thread_status_idle` (inspect **`stop_reason`**), `thread_status_rescheduled`, `thread_status_terminated`, `agent.thread_message_sent` (`to_*`), `agent.thread_message_received` (`from_*`). **Direction is relative to the carrying stream**, not the coordinator — `_received` on a child stream is the task arriving, not a subagent finishing.

**Text previews are thread-scoped:** `event_deltas[]=agent.message` on the child's own stream only, never cross-posted. Only plain assistant text previews; reports to the coordinator (`agent.thread_message_sent`) never do — prompt workers to write the answer plainly first, then report. One accumulator per connection, exit on thread idle (`shared/managed-agents-events.md` → Live previews).

## Advisor

`{"type": "advisor", "model": ...}` (exactly two fields, alone or in a roster; on `multiagent_20261001`, the `advisor` member instead) lets the **primary thread** consult a model mid-turn. Unlike the Messages `advisor_20260301` tool (`shared/tool-use-concepts.md`), no `max_uses`/`max_tokens`/`caching`; advice arrives as thread events.

Default advisor Claude Opus 5.5 is **redacted** (agent reads it server-side; client sees `[{"type": "redacted"}]`). Plaintext advisors (e.g. `claude-opus-4-8`) require the agent's model ≤ `claude-opus-4-8`; Opus 5.5/5, Sonnet 5.5, Fable 5.1, Mythos 5.1 agents pair only with redacted advisors. Pairing validated at save (capability bar; agent not more capable than advisor; equals OK; else 400).

- At most one; reserved name `anthropic.advisor` (a member so named is 400); echoed last in the roster.
- Only primary consults: invisible to `list_agents`, unreachable via `send_to_agent`, roster agents can't use it.
- Each consultation is a self-terminating `anthropic.advisor` thread; advice via `agent.thread_message_received`, typically created → running → advice → idle (`end_turn`) → terminated, but **delivery may follow idle/terminated**. No `agent.tool_use`/`thread_message_sent`. Thinking never surfaced; client-sent `redacted` blocks 400.
- Failed/interrupted consultation never fails the turn (generic notice); session-level interrupt halts all, no advice.
- Exempt from the 25 limit; listed with advisor-form `agent`, parent = primary; billed at advisor rates; caching automatic.
- Remove by omitting from roster (`"multiagent": null` if sole entry) or `advisor: {"type": "disabled"}` on the new type (omitting keeps it).

## Tool permissions and custom tools from subagent threads

Subagent approval pauses (`always_ask`, or `auto` undecided) and custom-tool calls **cross-post to the primary thread** with `session_thread_id` naming the origin — watch only the session stream. Reply `user.tool_confirmation` (`tool_use_id`, `allow`/`deny`) or `user.custom_tool_result` (`custom_tool_use_id`); routing is by tool ID, don't send `session_thread_id` back. Run threads cross-post too; answer on arrival.

**`auto`:** only primary-thread `user.message` events can authorize an otherwise-denied call; subagent/coordinator messages carry no weight. Denied `auto` calls aren't cross-posted — event + error result appear only on the child's stream; it keeps running.

## Interrupting and archiving threads

- **`user.interrupt` without `session_thread_id` interrupts every non-archived thread, primary included.** Pass an ID for one thread.
- Interrupting a child blocked on `requires_action` error-closes pending calls (`"Tool execution was interrupted before completion. Please retry."`) and re-emits thread idle `end_turn` without sampling the model. Idle `end_turn`/`budget_reached`: no-op. Terminated: 400. Self-hosted worker-failure idle sessions re-queue on interrupt (`shared/managed-agents-self-hosted-sandboxes.md`).
- **Archive requires idle; `requires_action` counts.** Interrupt running threads first. Run threads can't archive while their run is open.

## Pitfalls

- Roster on `sessions.create()`/`tools[]` — it's a top-level agent field.
- Assuming shared context — threads share files, not history/tools; brief each task fully.
- Depth >1 — rostering a `multiagent` agent fails validation.
- Workflows on by accident — `multiagent_20261001` defaults `workflows` and `subagents` (with inline agents) enabled; disable explicitly or use `coordinator`.
- Workflows without a conditional when-to-run prompt line, or an unconditional one; leave off for simple agents.

## Detail Files

Open with `muse.read` only when that depth is needed; this file holds the rules, shapes, and limits.

- `~/workspace/custom-skills/claude-api/managed-agents-multiagent-roster-examples.md` — worked cheaper-worker/specialist rosters and pipeline. Open when building those rosters.
- `~/workspace/custom-skills/claude-api/managed-agents-multiagent-dynamic-workflows.md` — workflow configuration code, update merge rules, `ant__` tool restrictions, prompt shaping, run-agent inheritance. Open when configuring/updating workflows.
- `~/workspace/custom-skills/claude-api/managed-agents-multiagent-workflow-runs.md` — `workflow_run.*` payloads/semantics, phases, run threads, done-detection, follow loops, reading/improving plans. Open when writing run-following client code.
- `~/workspace/custom-skills/claude-api/managed-agents-multiagent-workflow-operations.md` — interrupt/archive/delete/update/tool calls/budget while runs open, and limits. Open when operating with open runs.
- `~/workspace/custom-skills/claude-api/managed-agents-multiagent-threads-advisor.md` — thread endpoints/fields, event table, previews, advisor, approvals, interrupt/archive. Open when implementing those surfaces.
