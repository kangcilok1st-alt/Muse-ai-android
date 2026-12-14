# Tool Use Detail: Server-Side Tools and MCP Options

Detail for `shared/tool-use-concepts.md` § Server-Side Tools and § MCP Connector. Open this for code-execution library/upload/container/response specifics, dynamic-filtering model coverage, or MCP toolset options.

## Code execution: libraries, uploads, container, response

Pre-installed Python libraries (additional packages can be installed at runtime via `pip install`):

- **Data science**: pandas, numpy, scipy, scikit-learn, statsmodels
- **Visualization**: matplotlib, seaborn
- **File processing**: openpyxl, xlsxwriter, pillow, pypdf, pdfplumber, python-docx, python-pptx
- **Math**: sympy, mpmath
- **Utilities**: tqdm, python-dateutil, pytz, sqlite3

Supported file types for upload:

| Type   | Extensions                         |
| ------ | ---------------------------------- |
| Data   | CSV, Excel (.xlsx/.xls), JSON, XML |
| Images | JPEG, PNG, GIF, WebP               |
| Text   | .txt, .md, .py, .js, etc.          |

**Container reuse:** reuse containers across requests to maintain state (files, installed packages, variables). Extract the `container_id` from the first response and pass it to subsequent requests.

**Response structure:** interleaved text and tool result blocks — `text` (Claude's explanation), `server_tool_use` (what Claude is doing), `bash_code_execution_tool_result` (code execution output; check `return_code` for success/failure), `text_editor_code_execution_tool_result` (file operation results).

## Web search / web fetch: dynamic filtering coverage

Dynamic filtering in `web_search_20260209` / `web_fetch_20260209` applies on Claude Opus 5.5 / Claude Opus 5 / Fable 5 / Opus 4.8 / Opus 4.7 / Opus 4.6 / Claude Sonnet 5.5 / Sonnet 5 / Sonnet 4.6.

## MCP connector: SDK constant and toolset options

Go uses the typed constant `anthropic.AnthropicBetaMCPClient2025_11_20`; the older `...2025_04_04` constant is deprecated.

Optional toolset fields: `default_config` (defaults for all tools, e.g. `{"enabled": false}` for allowlist mode) and `configs` (per-tool overrides keyed by tool name).
