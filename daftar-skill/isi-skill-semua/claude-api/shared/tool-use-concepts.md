# Tool Use Concepts

Conceptual foundations of tool use with the Claude API. Language-specific code: the `python/`, `typescript/`, or other language folders. Which tools to expose, context management in long-running agents, and caching strategy: `agent-design.md`. Detail files are listed at the end.

## User-Defined Tools

### Tool Definition Structure

With the Tool Runner (beta), tool schemas are generated automatically from function signatures (Python), Zod schemas (TypeScript), annotated classes (Java), `jsonschema` struct tags (Go), or `BaseTool` subclasses (Ruby). The raw JSON schema below is for the manual approach — including PHP's `BetaRunnableTool`, which wraps a run closure around a hand-written schema — or SDKs without tool runner support.

Each tool requires a name, description, and JSON Schema for its inputs:

```json
{
  "name": "get_weather",
  "description": "Get current weather for a location",
  "input_schema": {
    "type": "object",
    "properties": {
      "location": {"type": "string", "description": "City and state, e.g., San Francisco, CA"},
      "unit": {"type": "string", "enum": ["celsius", "fahrenheit"], "description": "Temperature unit"}
    },
    "required": ["location"]
  }
}
```

- Descriptive names (`get_weather`, `send_email`); keep the set focused — too many tools confuse the model. Test that Claude uses them correctly.
- Detailed descriptions, **prescriptive about *when* to call** ("Call this when the user asks about current prices"), not just what it does — trigger conditions measurably lift should-call rate on recent, more conservative Opus models.
- Describe each property; `enum` for fixed values; only truly required parameters in `required`, others optional with defaults.
- Sample calls in the definition (tool use examples) reduce parameter errors on complex schemas: `https://platform.claude.com/docs/en/agents-and-tools/tool-use/implement-tool-use`

### Eager input streaming (default for streaming requests with client tools)

By default the API **buffers and validates each tool-input parameter** before emitting any `input_json_delta` — invisible for `{"location": "Paris"}`, but a file/code/document parameter means nothing arrives until it is fully generated (20K tokens = multi-minute silent gap). `eager_input_streaming: true` streams fragments as generated (first immediately, longer fragments); events are unchanged, only timing and the validation guarantee change.

**Default rule:** streamed request + user-defined tools → set `eager_input_streaming: true` on each. Not on non-streaming requests (ignored), server tools (invalid field), or clients that cannot handle invalid JSON. Per-SDK syntax and availability limits (older Bedrock/proxies reject it): Detail Files.

**What you give up:** no server validation/coercion; accumulated `partial_json` may be truncated at `max_tokens` or invalid, and SDK tolerant parsers often return a silently truncated object instead of raising. So: (1) validate parsed input against the schema before running — typed runner helpers do this, raw JSON-Schema helpers (`betaTool()`, PHP `BetaRunnableTool`) and manual loops must validate themselves, raw SSE clients strict-parse then validate; (2) on `stop_reason == "max_tokens"` with a `tool_use` present, retry with higher `max_tokens`, and on `"refusal"` never execute that turn's tools; (3) guard SDK parse exceptions, catching only the JSON error and rethrowing typed API errors, with capped retries; (4) if validation fails and you hold the block, return the raw text as an `is_error` `tool_result` (`{"INVALID_JSON": "..."}`, built via the JSON library) for Claude to retry — if the SDK raised before the block completed, re-issue the request. Full procedure: Detail Files.

### Tool Choice Options

| Value | Behavior |
|---|---|
| `{"type": "auto"}` | Claude decides whether to use tools (default) |
| `{"type": "any"}` | Claude must use at least one tool |
| `{"type": "tool", "name": "..."}` | Claude must use the specified tool |
| `{"type": "none"}` | Claude cannot use tools |

Any value can include `"disable_parallel_tool_use": true` to force at most one tool per response; by default Claude may request multiple calls in one response.

**Claude Fable 5.1, Mythos 5.1, Opus 5.5, and Sonnet 5.5 reject forced tool use:** `any`/`tool` return 400 (`tool_choice: type "tool" and "any" are not supported for this model.`; also on `count_tokens`/Batches); Fable 5 and Opus 5 accept them. Use `auto` plus a prompt expectation ("Use the get_weather tool to answer"), check a call was made and retry if not (`auto` guarantees nothing); `strict: true` keeps the schema-valid guarantee, structured outputs replace a forced call that only extracted JSON. `auto`/`none` unaffected; `disable_parallel_tool_use` + `auto` = at most one call. See `shared/model-migration.md` -> Migrating to Claude Fable 5.1.

### Tool Runner vs Manual Loop

**Tool Runner (recommended; default for any custom-tool agent):** the SDK handles the agentic loop — calls the API, detects tool requests, executes your functions, feeds results back, repeats until Claude stops. Available in Python, TypeScript, Java, Go, Ruby, PHP, and C# SDKs (beta). Python also has MCP conversion helpers (`anthropic.lib.tools.mcp`) for the runner — see `python/claude-api/tool-use.md`.

The runner is not a black box: each iteration yields the assistant message *before* tools run, covering approval gating, error interception, result modification, per-turn retries, streaming, and automatic compaction (hook names: Detail Files). It does not require Zod/Pydantic (raw JSON Schema / plain structs accepted), final-turn detection is easier (last yielded message is final; one-shot `until_done()` variants exist), and confirmation gates work with it.

**Manual agentic loop:** only to own the *entire* loop — custom transport, request shapes the SDK cannot build, per-token streaming the runner lacks, avoiding the beta dependency, or interleaving unrelated work mid-loop. Approval/logging/interception/modification do **not** require it. Loop until `stop_reason == "end_turn"`, append full `response.content`, match each `tool_result` to its `tool_use_id`.

**Stop reasons for server-side tools:** server-side tools (code execution, web search, etc.) run a server sampling loop; at its default limit of 10 iterations the response has `stop_reason: "pause_turn"`. Re-send the user message and assistant response in another request — the server resumes from the trailing `server_tool_use` block. Do NOT add an extra user message like "Continue." Set a `max_continuations` limit (e.g. 5) against infinite loops. Guide: `https://platform.claude.com/docs/en/build-with-claude/handling-stop-reasons`. The SDK tool runners do not auto-resume `pause_turn` — resume patterns per language: Detail Files.

```python
if response.stop_reason == "pause_turn":
    messages = [
        {"role": "user", "content": user_query},
        {"role": "assistant", "content": response.content},
    ]
    response = client.messages.create(model="claude-opus-5-5", messages=messages, tools=tools)
```

> **Security:** the runner executes your tool functions automatically whenever Claude requests them. For tools with side effects (sending emails, modifying databases, financial transactions), validate inputs and gate destructive operations behind human approval. Both runner and manual loop support this: gate inside the run function (return a "user declined" result), inspect the yielded message and take over history with `set_messages_params()` / `setMessagesParams()` before the tool runs, or gate inline in a manual loop.

### Handling Tool Results

A `tool_use` block means: execute the tool with the provided input, send the result back in a `tool_result` message, continue. On failure set `"is_error": true` with an informative message — Claude will typically try a different approach or ask for clarification. Claude can request multiple tools in one response: handle them all before continuing, sending all results in a single `user` message.

## Server-Side Tools: Code Execution

Declare `{"type": "code_execution_20260120", "name": "code_execution"}` (no schema); Claude runs code in an Anthropic sandbox — nothing client-side — gaining `bash_code_execution` and `text_editor_code_execution`. Container: 1 CPU, 5 GiB RAM, 5 GiB disk, no internet, Python 3.11 + data libraries, persists 30 days, reusable via `container_id` (libraries, upload types, response blocks: Detail Files). Free with web search/fetch; else $0.05/hour after 1,550 free hours/month/org.

> **Security:** sanitize filenames with `os.path.basename()` / `path.basename()` before writing downloaded files to disk (path traversal); write to a dedicated output directory.

## Server-Side Tools: Web Search and Web Fetch

Server-side; declare and Claude handles queries, fetching, and result processing:

```json
[
  {"type": "web_search_20260209", "name": "web_search"},
  {"type": "web_fetch_20260209", "name": "web_fetch"}
]
```

The `_20260209` versions support **dynamic filtering** (model coverage: Detail Files): Claude writes and executes code to filter results before they reach the context window, improving accuracy and token efficiency. It is built in and activates automatically — do not separately declare `code_execution` or pass a beta header; a standalone `code_execution` alongside `_20260209` web tools creates a second execution environment that can confuse the model, so include it only when your application needs code execution for its own purposes (data analysis, file processing, visualization). Without dynamic filtering, `web_search_20250305` is also available.

## Server-Side Tools: Programmatic Tool Calling

Instead of a round trip per call (latency + intermediate data flooding context), Claude composes calls into a script in the code execution container: tool results return to the running code, not Claude's context, and only final output reaches Claude. Use for many chained calls or large intermediates to filter first. Docs: `https://platform.claude.com/docs/en/agents-and-tools/tool-use/programmatic-tool-calling`

## Server-Side Tools: Tool Search

Claude discovers tools from large libraries without loading all definitions into context (many tools, few relevant per request). Discovered schemas are appended, not swapped in, preserving the prompt cache (`agent-design.md` §Caching). Docs: `https://platform.claude.com/docs/en/agents-and-tools/tool-use/tool-search-tool`

## Mid-conversation tool changes (Beta)

Beta `mid-conversation-tool-changes-2026-07-01` (Opus 5/5.5/4.8, Fable 5/5.1, Mythos 5/5.1, Sonnet 5.5 — not Sonnet 5, not Microsoft Foundry; `shared/platform-availability.md`). Normally editing `tools` mid-conversation invalidates the whole prompt cache; this adds/removes tools between turns while the cached prefix survives, via `tool_addition`/`tool_removal` blocks (with `tool_reference` name) on a `{"role": "system", ...}` message. Added tools must already be declared in `tools[]` with `"defer_loading": True`; removal sits immediately before an assistant message or last. Changing a definition takes two requests (remove, then updated `tools[]`). Tool search is *discovery* by Claude; this is *control* by your application. Block shapes, example, deprecated-preview warning: Detail Files.

## Agent Skills (Messages API)

Pre-built (`pptx`, `xlsx`, `pdf`, `docx`) or packaged instructions/files Claude loads when relevant, enabled on the **Messages API** via `container={"skills": [{"type": "anthropic", "skill_id": "<id>", "version": "latest"}]}` plus `tools=[{"type": "code_execution_20260521", "name": "code_execution"}]` on `client.beta.messages.create` with beta `code-execution-2025-08-25` — not Managed Agents, no `skills-2025-10-02` header. Generated files come back as file IDs for the Files API; list skills via `GET /v1/skills`. Full request example: Detail Files.

## MCP Connector (Beta)

Claude calls a remote MCP server's tools from the Messages API, Anthropic connecting server-side. Beta `mcp-client-2025-11-20` on `client.beta.messages.create`; requires both `mcp_servers` (url/name/optional `authorization_token`) and a matching `{"type": "mcp_toolset", "mcp_server_name": ...}` in `tools` — exactly one toolset per server, omission is a validation error. Example and toolset options: Detail Files.

## Client-Side Tools: Computer Use

Claude interacts with a desktop environment (screenshots, mouse, keyboard); your application provides the environment and executes the actions. Anthropic processes screenshots/action requests in real time but does not host the environment or retain the data.

Current shape: the **computer toolset**, GA on Claude API/Google Cloud, no beta header — `{"type": "computer_toolset_20260801"}`, no `name`/display dimensions, optional `configs` to disable members (17 on by default, `zoom` included). Calls are `tool_use` blocks named by member (`screenshot`, `left_click`, `type`, `zoom`) with `"toolset_name": "computer"`, often several per turn; return one `tool_result` each, echoing `"toolset_name": "computer"` (image only for `screenshot`/`zoom`, else `OK`). Coordinates are full-screenshot pixel space, also after `zoom`; screenshots must fit the model's image limits.

Earlier `computer_20251124` (beta, display dimensions, `input.action`) still works where offered — Bedrock/AWS Platform/Foundry offer only earlier betas — and forms can't share a request. **Opus 5.5 and (on Claude API/Google Cloud) Sonnet 5.5 accept only the toolset**; Bedrock Sonnet 5.5 still accepts `computer_20251124`; no platform accepts `computer_20250124`. Full shapes/migration: Detail Files. Docs: `https://platform.claude.com/docs/en/agents-and-tools/computer-use/overview`

## Context Editing

Prunes stale tool results/thinking blocks from long-running transcripts (removed, not summarized as in compaction). Beta `context-management-2025-06-27` on `client.beta.messages.*`; `context_management.edits` strategies `clear_tool_uses_20250919` (optional `clear_tool_inputs: true`) and `clear_thinking_20251015` — not the `compact_20260112` compaction type. Detail Files; docs: `https://platform.claude.com/docs/en/build-with-claude/context-editing`

## Server-Side Tools: Advisor (Beta)

Pairs a faster, lower-cost **executor** (top-level `model`) with a higher-intelligence **advisor** (`model` in the tool definition, e.g. `{"type": "advisor_20260301", "name": "advisor", "model": "claude-opus-4-8"}`) consulted mid-generation for planning; executor generates most tokens. Beta `advisor-tool-2026-03-01` on `client.beta.messages.create`. Availability: `shared/platform-availability.md`; optional `max_uses`/`max_tokens`/`caching`: Detail Files.

**Advisor must be at least as capable as executor** (else 400) — full pairing table in Detail Files. Watch: Sonnet 5.5 executors accept only Mythos/Fable 5.1/5, Opus 5.5/5, or Sonnet 5.5 advisors, all returning encrypted advice; Sonnet 5.5/Fable 5.1/Mythos 5.1/Opus 5.5 executors reject forced `tool_choice`, so nudge via prompt.

**Payload:** block is always `advisor_tool_result`; switch on `content` type — `advisor_result` (plaintext `text`, e.g. Opus 4.8), `advisor_redacted_result` (`encrypted_content`: Opus 5.5/5, Fable/Mythos 5.1/5, Sonnet 5.5, Haiku 5.5; replay only), `advisor_tool_result_error` (`error_code`). Append full `response.content` each turn; removing the tool while history holds advisor blocks returns 400. Managed Agents differs (roster entry, thread events): Detail Files.

## Client-Side Tools: Memory

Claude stores/retrieves information across conversations through a memory file directory (create, read, update, delete; persists between sessions). Client-side — you control storage. Commands: `view`, `create`, `str_replace`, `insert`, `delete`, `rename`, on files in `/memories`. Python, TypeScript, and Java SDKs provide backend helper classes/functions. Docs: `https://platform.claude.com/docs/en/agents-and-tools/tool-use/memory-tool.md`

> **Security:** never store API keys, passwords, tokens, or other secrets in memory files. Be cautious with PII (GDPR, CCPA) before persisting user data. Reference implementations have no built-in access control; in multi-user systems implement per-user memory directories and authentication in your handlers.

## Client-Side Tools: Bash and Text Editor

Anthropic-defined, schema-less: declare by `type`+`name` only, **no `input_schema`**, never a custom tool named `"bash"`. Client-executed (`tool_use` → act locally → `tool_result`); API is stateless, your app maintains session/filesystem. Per-language declarations: Detail Files.

**Bash:** `{"type": "bash_20250124", "name": "bash"}`; input `{"command": ...}` or `{"restart": true}` (check restart first; else return stdout+stderr). **Security:** commands are untrusted — isolate (container/VM/restricted user), allowlist executables, reject shell operators (`&&`, `|`, `;`, `` ` ``, `$()`), timeouts/limits, log everything; blocklist insufficient.

**Text editor:** `{"type": "text_editor_20250728", "name": "str_replace_based_edit_tool"}`, optional `max_characters`. Commands `view`/`create` (back up existing)/`str_replace` (exactly one match)/`insert` — inputs: Detail Files. **Security:** `path` is untrusted — canonicalize and verify inside a fixed project root, reject `..`/symlink/absolute/URL-encoded escapes, never open the raw path.

Errors for either: `tool_result` with `is_error: true` so Claude can recover.

## Structured Outputs

Schema-guaranteed parseable output, not a separate tool: **JSON outputs** (`output_config.format`) and **strict tool use** (`strict: true`). Prefer `client.messages.parse()` (auto-validates); `output_config.format` is canonical over the `output_format` convenience parameter. Supported models and JSON Schema limits (e.g. `additionalProperties: false` required, no recursive/numerical/string constraints; Python/TS strip unsupported constraints and validate client-side): Detail Files.

- New schemas: one-time compilation latency, then 24-hour same-schema cache.
- Refusal may not match schema; `max_tokens` may truncate — increase it.
- Incompatible with citations (400) and prefilling; works with Batches, streaming, token counting, extended thinking.

Full tool use documentation: `https://platform.claude.com/docs/en/agents-and-tools/tool-use/overview`

## Detail Files

Open with `muse.read` when the main text points here:

- `~/workspace/custom-skills/claude-api/tool-use-eager-streaming-and-runner.md` — eager-streaming example and per-SDK syntax, full validation/exception handling, platform availability (Bedrock/proxy limits), tool-runner intervention hook names, and `pause_turn` resume patterns. Open when implementing streaming tool inputs or runner hooks.
- `~/workspace/custom-skills/claude-api/tool-use-server-tools.md` — code-execution pre-installed libraries, upload file types, container reuse, response blocks; dynamic-filtering model coverage; MCP toolset options and Go beta constant. Open when using code execution, web tools, or MCP options.
- `~/workspace/custom-skills/claude-api/tool-use-advisor.md` — advisor optional fields (`max_uses`/`max_tokens`/`caching`), full executor/advisor pairing table, `advisor_tool_result` content union and error codes, Managed Agents advisor. Open when choosing an advisor pair or handling advisor payloads.
- `~/workspace/custom-skills/claude-api/tool-use-changes-skills-mcp-structured.md` — mid-conversation tool-change block shapes/example, Agent Skills and MCP request examples, context-editing strategies, structured-output models and JSON Schema limits. Open when implementing any of those.
- `~/workspace/custom-skills/claude-api/tool-use-client-tools.md` — full computer-use request shapes and model/platform restrictions, per-language bash declarations, text-editor declaration and command table. Open when implementing computer use, bash, or text editor handlers.
