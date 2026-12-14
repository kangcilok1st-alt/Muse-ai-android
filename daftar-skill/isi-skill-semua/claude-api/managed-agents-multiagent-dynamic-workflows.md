# Managed Agents Multiagent — Dynamic Workflow Configuration

Detail for `shared/managed-agents-multiagent.md`. Open when enabling, configuring, updating, or turning off dynamic workflows, or when shaping the system prompt for workflow runs. Companion detail files are listed under `## Detail Files` in the main file.

## Turning it on

Set `multiagent` to the `multiagent_20261001` type with `workflows` enabled. Workflows default to enabled on that type, but write it out. To let a run's plan use agents you've already created, list them: `workflows: {"type": "enabled", "predefined_agents": [...]}` (up to 20, same entry forms as a roster minus the advisor). `workflows.inline_agents` (default `{"type": "enabled"}`) set to `{"type": "disabled"}` stops the plan from defining its own agents; the list then needs at least one agent, or the request is a 400. `subagents` works the same way: `subagents: {"type": "enabled", "predefined_agents": [...]}` is the roster (optional, up to 20), and `subagents.inline_agents` (default `{"type": "enabled"}`) lets the agent also delegate to agents it defines itself; set to `{"type": "disabled"}`, the roster needs at least one agent, or the request is a 400. For an advisor, add `advisor: {"type": "enabled", "model": ...}` to the same block. On this type the advisor is only the `advisor` member - never a `{"type": "advisor"}` entry in `subagents.predefined_agents`. On create, a member you omit takes its default (`workflows` and `subagents` enabled, `advisor` disabled):

```python
agent = client.beta.agents.create(
    name="Contract Reviewer",
    model="claude-opus-5-5",
    system="You review contracts. When you're asked to review more than a few contracts, start a workflow run that reads them in parallel and combines the findings. Review one or two contracts yourself, without a run.",
    tools=[{"type": "agent_toolset_20260401"}],
    multiagent={"type": "multiagent_20261001", "workflows": {"type": "enabled"}},
)
```

In TypeScript:

```typescript
const agent = await client.beta.agents.create({
  name: "Contract Reviewer",
  model: "claude-opus-5-5",
  system: "You review contracts. When you're asked to review more than a few contracts, start a workflow run that reads them in parallel and combines the findings. Review one or two contracts yourself, without a run.",
  tools: [{ type: "agent_toolset_20260401" }],
  multiagent: { type: "multiagent_20261001", workflows: { type: "enabled" } },
});
```

In an `ant apply` agent file, the same `multiagent` block goes in the YAML frontmatter.

## SDK types
 The SDK release that adds dynamic workflows has types for the `multiagent_20261001` block (`BetaManagedAgentsMultiagent20261001Params` in Python and TypeScript) and for every `workflow_run.*` event. On an older release, ask the user to upgrade the SDK (Python 0.x to 1.x: `python/claude-api/sdk-upgrade.md`); if they decline, or no release has the types yet, build the request via cURL / `ant` and leave a note to upgrade. Don't cast the block or the events, or silence the type checker, to make an older SDK accept them.

## System-prompt line: when to start a run

With workflows on, always add a system-prompt line that says when to start a run. You describe the work in a `user.message`; the agent writes the plan and decides whether to start a run, so there is no API call that starts one. Turning workflows on gives the agent the ability to start runs, but it should also be prompted to use it. The contract-review agent in the code above uses this system prompt:

```text
You review contracts. When you're asked to review more than a few contracts, start a workflow run that reads them in parallel and combines the findings. Review one or two contracts yourself, without a run.
```

To adapt it, name the kinds of tasks in the agent's domain that call for a run, such as scanning a whole repository or checking many sources, and the small tasks the agent should do itself. Keep runs to the tasks that need them - never "always use a workflow run" - because every agent in a run uses tokens. A user can also ask for a run in a `user.message`.

## Shaping how a run does the work

The system prompt can also shape how a run does the work. The agent writes the plan from what its prompt says, so add lines like these when the job calls for them, worded for the agent's domain:
- **A second look, when a miss is costly** (the user stresses accuracy or completeness, or the job is a review, an audit or research): "In a run, use one agent per contract. Then have a second agent review every contract, not only the flagged ones, and look for what the first one missed. Anything that fails review is redone and reviewed again." Reading in parallel and combining gives speed and coverage; the review of every item is what raises quality. It also adds about one more agent per item: say so in your closing reply, and past about 500 items have each agent take several, so that the run stays under its limit of 1,000 (limits: `managed-agents-multiagent-workflow-operations.md`). Leave it out when the user wants the job cheap or fast. This is about the items of a run: it doesn't change the main file's "Not for one question at a time" rule.
- **When an agent fails:** "One agent failing must not fail the run. List a contract whose agent failed as not covered."
- **The date and time:** a run's agents don't know them. "Take the current time inside the workflow and give the date and time to every agent." Today the plan can read the clock (in UTC; the API doesn't promise it), so this works for an agent that has no `bash`.
- **A time limit:** "Give the run a one-hour time limit." Only the agent can set a run's lifetime (limits: `managed-agents-multiagent-workflow-operations.md`), and the default is 24 hours, so ask for a few times what the work should take.

## What a run's agents get
 Each of a run's threads runs an agent listed in `workflows.predefined_agents` or an agent the plan defines. A listed agent runs with its own configuration, as a roster agent does when the coordinator delegates to it. An agent the plan defines gets its system prompt from the plan and runs on the session agent's model. It gets the session agent's `tools`, `mcp_servers`, and skills (all of them today; the API doesn't promise that), and its tools keep their permission policies. With no list, the plan defines every agent it runs. The server creates session threads for the run as its plan needs them (following them: `managed-agents-multiagent-workflow-runs.md`).

## Update, disable, and budget rules
- **Updating:** an `agents.update()` that sends the `multiagent_20261001` type to an agent that already has it is merged into the stored block, level by level. Every object you send needs its `type`. A key you omit keeps its stored value. A key you send as `null` goes back to its default, and so does every key inside it. A `predefined_agents` list you send replaces the stored list. A member you send with a `type` other than the stored one (`disabled` to `enabled`, say) is replaced whole, so send its `inline_agents` and `predefined_agents` with it. An update that leaves `multiagent` out keeps it all. Sent to an agent that has the `coordinator` type, the update replaces the whole block, so send the roster again as `subagents.predefined_agents` and the advisor as `advisor`.
- **Turning it off:** send `workflows: {"type": "disabled"}` in an `agents.update()`; it stays off until an update turns it on again. Don't send `workflows: null`: `null` puts a member back to its default, and the default for `workflows` is enabled. For a roster only, switch to the `coordinator` type: a change of type replaces the whole block, so send the roster as `agents`, with any advisor as an entry in it.
- **Existing sessions** copy the setting at create; changing the agent later doesn't change them.
- **An agent with `multiagent` set (either type) can't be rostered** by another agent, or listed in another agent's `workflows.predefined_agents`.
- **An agent with a custom tool named `ant__...` accepts only an update that sends `tools` with no `ant__` name** - rename or remove the tool in the update that turns workflows on. A new session whose agent (after any overrides), or an agent in its roster or in `workflows.predefined_agents`, has such a tool is refused with a 400; existing sessions go on.
- **Budget:** set a session budget when you create the session to cap its spend, runs included - you can't add one to an existing session (`shared/managed-agents-core.md` § Session budgets). Runs pause when the session reaches the budget, and runs the budget paused resume when you raise or remove it.

## Reference

- Main document: `~/workspace/custom-skills/claude-api/shared/managed-agents-multiagent.md` — whether to enable workflows, closing-reply disclosure, and limits summary. Open with `muse.read` first.
- `~/workspace/custom-skills/claude-api/managed-agents-multiagent-workflow-runs.md` — following runs and reading plans. Open when writing run-following client code.
- `~/workspace/custom-skills/claude-api/managed-agents-multiagent-workflow-operations.md` — interrupting, budget pauses, and run limits. Open when operating with open runs.
