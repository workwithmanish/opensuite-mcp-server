# AI Coding Agent Instructions

## Project

Open Suite MCP Server v1.0.0.

Native Java/Kotlin MCP extension for Open Suite.

The original implementation was adapted from
the upstream MCP Server.

This is an incoming MCP server, not an outgoing
MCP vulnerability scanner.

## Development rules

1. Read ARCHITECTURE.md before modifying native adapters.
2. Preserve existing working behavior.
3. Make small, reviewable changes.
4. Never invent native API signatures.
5. Inspect the actual host JAR using javap when necessary.
6. Keep the host JAR compile-only.
7. Do not commit proprietary host binaries.
8. Do not commit credentials, traffic logs or project data.
9. Preserve upstream license and attribution.
10. Do not remove security controls to make tests pass.
11. Do not bypass TLS certificate validation.
12. Do not expose the MCP server beyond loopback by default.
13. Require explicit approval for sensitive operations.
14. Do not claim untested functionality is verified.
15. Never execute security tests against unauthorized targets.

## Build

JDK 25 and Gradle wrapper.

Set OPENSUITE_HOST_JAR or use:

    ./gradlew shadowJar -PopensuiteHostJar=/path/to/host.jar

## Architecture

Entry point:
opensuite.mcp.NativeMcpExtension

Native host interface:
opensuite.core.ToolModule

Native context:
opensuite.core.SuiteContext

Transport:
Ktor Netty and MCP Kotlin SDK.

## Testing

Before changes:
- Inspect git status.
- Read relevant source files.
- Record the current build result.

After changes:
- Compile using Gradle.
- Inspect the generated JAR.
- Verify relevant MCP tool schemas.
- Perform focused runtime regression tests.
- Record limitations and unresolved failures.

Build success alone does not prove runtime compatibility.

## Release rules

- Never overwrite published release artifacts.
- Use semantic versioning.
- Generate SHA256 checksums.
- Update CHANGELOG.md.
- Document behavioral changes.
- Preserve corresponding source for distributed binaries.

## Current baseline

v1.0.0 has passed Windows runtime smoke testing.

Known limitations are documented in
docs/KNOWN-LIMITATIONS.md.

Full upstream MCP behavioral parity has not been established.

## Mandatory persistent project memory

At the beginning of every session, read:

- START-HERE.md
- PROJECT-STATUS.md
- docs/SESSION-HANDOFF.md
- docs/KNOWN-LIMITATIONS.md

At the end of every meaningful development session:

1. Update docs/SESSION-HANDOFF.md.
2. Update PROJECT-STATUS.md when verification changes.
3. Update CHANGELOG.md when behavior changes.
4. Update ARCHITECTURE.md when design changes.
5. Update docs/TROUBLESHOOTING.md for newly solved errors.
6. Update docs/MCP-TOOLS.md when tool schemas change.
7. Record unresolved issues honestly.
8. Never store credentials or private project traffic.

A new AI agent must be able to recover the project
without access to any previous conversation.

## Branding

Follow docs/BRANDING-POLICY.md. Preserve required legal attribution.

## Mandatory AI development policy

Every AI coding agent must read and follow
[Master Development Instructions](docs/MASTER-DEVELOPMENT-PROMPT.md).

Documentation updates are mandatory after every development session,
including unsuccessful and incomplete sessions.

Verified source recovery:
[Source Recovery](docs/SOURCE-RECOVERY.md).
