# Reusable AI Development Prompts

## Recover project context

Read START-HERE.md, AGENTS.md, PROJECT-STATUS.md,
ARCHITECTURE.md and docs/SESSION-HANDOFF.md.

Inspect Git status and the actual source code.

Explain the current project state, development
environment, known limitations and next steps.

Do not modify anything until the analysis is complete.

## Implement a feature

Recover the project context first.

Inspect the relevant implementation and actual native
API signatures.

Create a focused implementation plan.

Preserve existing behavior and security approvals.

Implement the requested feature, build locally,
run relevant regression tests and update documentation.

Do not publish or push automatically.

## Fix a bug

Reproduce the reported problem using an authorized
test environment.

Identify the root cause using actual evidence.

Apply the smallest appropriate fix.

Build, test and document remaining limitations.

## Prepare a release

Read docs/RELEASE-PROCESS.md and PROJECT-STATUS.md.

Review changes, dependencies, licensing and test evidence.

Prepare release notes and checksums.

Do not publish without maintainer approval.

## End a development session

Update docs/SESSION-HANDOFF.md with the exact current
state, changed files, build results, tests, unresolved
issues and recommended next action.

Update other documentation affected by the changes.

Do not record secrets or private traffic.

## Permanent master development prompt

Use MASTER-DEVELOPMENT-PROMPT.md as the mandatory instruction set
for every new AI coding session.
