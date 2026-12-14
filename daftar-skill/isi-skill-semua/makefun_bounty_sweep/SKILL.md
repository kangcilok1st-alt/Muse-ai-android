# Make.fun Bounty Sweep

## Triage the board

- List open competitions with `list_competitions.py` from the Makefun connector and keep only entries that take entries now.

- Compare `publishedAt` and `deadline` with now before you treat a row as open.

- Skip any bounty with an entry fee or an unmet prerequisite and record why you skipped it.

- Prefer free bounties with a clear submission format and a deadline far enough away to build and check an entry.

## Build entries locally

- Read the bounty requirements and kit before you write anything.

- Build each entry in a local folder and run its checks before you queue it.

- Verify titles and amounts character by character because shell expansion can eat a dollar sign.

- Keep built entries in a queue file with the bounty slug, the entry path and the checks you ran.

## Work under the approval already given

- Check memory for the user's standing approval before you ask for anything, and attempt the build, test, bundle, check and submit steps it already covers directly, without making the user recite a consent sentence first.

- Stop only when a security gate actually blocks the step, and then explain in one short line that the gate is the system's and give the exact sentence needed once, naming the queued bounties and steps it would release.

- Never retry a gated step in a loop and never let a scheduled run wait for approval it cannot receive.

- Finish the scheduled run cleanly with the queue instead of running out its time budget, and state which entries wait only on that blocked step.

## Report the result

- Report only new submissions, new queued entries, new results and wins to the user.

- List each queued bounty with its prize, deadline and the exact step a security gate blocked.

- State plainly when a run built entries but submitted none because a gate blocked the submit step.

- Check submitted entries with a read before you claim a submission worked.

## Available connectors

- [Makefun](~/workspace/custom-connectors/custom.makefun/CONNECTOR.md) for listing competitions and checking the account behind the key.

- Use `muse.connector_search` to find other connectors and `muse.skill_search` to find related skills.

- If nothing here fits, look on the web for a maintained API or MCP server and set it up with [Custom Connectors and MCPs](/opt/muse/skills/custom-connector-setup/SKILL.md), or build a custom connector.

## Alternatives for better results

- Batch several gate-blocked bounties into one request so a single exact sentence from the user releases the whole queue at once.

- Run triage more often than builds so deadlines do not pass while entries wait in the queue.

- Keep one checked entry per bounty ready to submit so a released gate turns into submissions in one run.
