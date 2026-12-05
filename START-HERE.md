# START HERE - Project Recovery Guide

If you have forgotten everything about this project,
this is the first file you should read.

## What is this project?

Open Suite MCP Server is a native extension that exposes
Open Suite security-testing functionality to AI clients
through the Model Context Protocol.

The stable baseline is v1.0.0 with 36 MCP tools.

It was adapted from the upstream project's MCP Server project,
using Open Suite native APIs instead of external extension APIs.

This is an incoming MCP server, not an MCP scanner.

## Resume development in five minutes

1. Open this repository in Antigravity, VS Code or Codex.
2. Open the AI coding agent.
3. Give the agent the following prompt:

    Read START-HERE.md, AGENTS.md, PROJECT-STATUS.md,
    ARCHITECTURE.md and docs/SESSION-HANDOFF.md.
    Then inspect the actual source code and Git status.
    Recover the project context and explain the current
    state before modifying anything.

4. Read docs/DEVELOPMENT-SETUP.md if the environment
   is not configured.
5. Read docs/BUILD-GUIDE.md before compiling.
6. Create a feature branch before making changes.

## Documentation map

- AGENTS.md: mandatory coding rules.
- PROJECT-STATUS.md: current baseline and verification.
- ARCHITECTURE.md: implementation architecture.
- docs/PROJECT-HISTORY.md: project evolution.
- docs/NATIVE-API.md: native API reference.
- docs/MCP-TOOLS.md: available MCP tools.
- docs/DEVELOPMENT-SETUP.md: environment setup.
- docs/BUILD-GUIDE.md: compilation.
- docs/TROUBLESHOOTING.md: previously encountered errors.
- docs/TESTING.md: regression testing.
- docs/RELEASE-PROCESS.md: publishing.
- docs/AI-PROMPTS.md: reusable coding prompts.
- docs/SESSION-HANDOFF.md: latest development context.
- docs/KNOWN-LIMITATIONS.md: unresolved issues.
- docs/DEPENDENCY-PROVENANCE.md: licensing and provenance.

Do not rely on old chat conversations as the source of truth.
The repository and verified test evidence are authoritative.

## Mandatory AI development policy

Every AI coding agent must read and follow
[Master Development Instructions](docs/MASTER-DEVELOPMENT-PROMPT.md).

Documentation updates are mandatory after every development session,
including unsuccessful and incomplete sessions.

Verified source recovery:
[Source Recovery](docs/SOURCE-RECOVERY.md).
