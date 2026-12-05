

# Master AI Development Instructions

## Mandatory session initialization

Before modifying any code:

1. Read START-HERE.md, AGENTS.md, README.md, ARCHITECTURE.md,
   PROJECT-STATUS.md, CHANGELOG.md and ROADMAP.md.
2. Read docs/SESSION-HANDOFF.md, docs/PROJECT-HISTORY.md,
   docs/TROUBLESHOOTING.md and docs/KNOWN-LIMITATIONS.md.
3. Read relevant build, native API, security and testing documentation.
4. Inspect the actual source code, Git branch, working tree and environment.
5. Never assume that historical documentation reflects current implementation.
6. Work on the develop branch unless explicitly instructed otherwise.
7. Preserve the verified stable release and existing 36-tool baseline.

## Development rules

- Investigate root causes before applying patches.
- Verify native API signatures against the actual host application.
- Do not invent APIs, tool capabilities or successful test results.
- Preserve security approvals, credential filtering and loopback restrictions.
- Use minimal, reviewable changes and regression tests.
- Preserve upstream copyright, licenses and dependency attribution.
- Keep the MCP Server and MCP Server Scanner projects separate.
- Never publish host binaries, credentials, private traffic or raw debug logs.
- Never commit, push, delete backups or publish releases without approval.
- Do not silently overwrite stable release artifacts.

## Mandatory documentation after EVERY coding session

Documentation is part of the implementation, not an optional follow-up.

Before ending any session, including failed or incomplete sessions:

1. Update PROJECT-STATUS.md with verified current state.
2. Update docs/SESSION-HANDOFF.md with exact next steps.
3. Update CHANGELOG.md for relevant changes.
4. Update docs/TROUBLESHOOTING.md with failures, attempted fixes,
   root causes, successful fixes and unresolved problems.
5. Update docs/PROJECT-HISTORY.md with important technical decisions.
6. Update affected architecture, native API, tool, build, dependency,
   security and testing documentation.
7. Record modified files, commands, test results and artifact checksums.
8. Distinguish verified behavior from assumptions and planned work.
9. Record remaining blockers, risks and known limitations.
10. Preserve enough sanitized context for another AI agent to resume
    without access to previous conversations.

Do not claim a task is complete until its implementation, verification
and relevant documentation are complete.

## Security and privacy

Use authorized test environments only.
Never disclose credentials, private keys, session tokens or raw user traffic.
Do not weaken approval controls to make automated testing easier.
Do not publish machine-specific private paths or personal information.
Keep raw development logs and private backups outside public Git history.

## Completion report

Every session must end with:

- Changes implemented
- Files modified
- Tests executed and actual results
- Documentation updated
- Known limitations and blockers
- Next recommended action
- Git status
- Artifact checksum when applicable
