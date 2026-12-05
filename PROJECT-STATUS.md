# Project Status

## Stable baseline

- Version: 1.0.0
- Baseline source commit: fa70d5a
- MCP tools: 36
- Language: Kotlin
- Java: 25
- Gradle: 9.2.0
- Kotlin plugin: 2.4.0
- Ktor: 3.3.1
- MCP Kotlin SDK: 0.16.0
- Tested host: opensuite_20261204-061631
- License: upstream GPL-3.0 retained

## Stable artifact

Filename:
opensuite-mcp-server-1.0.0.jar

SHA256:
ad23b9a9ad91279e19fad2215212e30ae98a5b351df1dd89b243af8f0db84a59

## Verified results

- Kali build successful.
- Windows offline build successful.
- Windows and Kali artifact SHA256 identical.
- Windows runtime smoke test passed.
- 36 tools discoverable.
- CyberStrike remote MCP integration working.
- Legacy SSE and stdio tool execution verified.
- HTTP history retrieval verified.
- HTTP/1.1 request sending verified.
- Native Repeater and Intruder integration verified.
- HTTP/2 Repeater mode selection verified.
- Scanner issue retrieval verified.
- Active editor read/write verified semantically.
- Proxy interception ON/OFF verified.
- MCP user preference modification verified.
- Collaborator payload generation verified.
- Collaborator empty-result polling verified.
- No native host classes found in the release
  under opensuite/ outside opensuite/mcp/.

## Not fully verified

- Full upstream MCP behavioral parity.
- Successful end-to-end HTTP/2 target response.
- Byte-exact editor restoration.
- Populated Organizer and WebSocket retrieval.
- Actual Collaborator callback retrieval.
- Positive project configuration writes.
- Automatic Claude Desktop installation.
- Dedicated task pause/resume runtime testing.
- Independent security audit.

## Publication status

Local repository and development branches exist.

Public push and downloadable release remain pending
until redistribution and provenance checks are complete.

Update this section after publication.

## Public source distribution

Compiled JARs are excluded.
Use installed Gradle 9.2.0 instead of gradlew.
Java 25 is required for the main development environment.
Java 21 is required for the proxy toolchain.
Build the proxy before building the main extension.
The public snapshot has not been independently build-tested.
Binary redistribution review remains pending.
See docs/HOST-LICENSING.md.

## 2026-12-05 - Verified recovery checkpoint

Stable version 1.0.0 remains unchanged.

- GitHub source recovery: PASS
- Proxy source compilation: PASS
- Main source compilation: PASS
- All 82 implementation classes identical: PASS
- All proxy archive entries identical: PASS
- All main archive entries identical: PASS
- Complete binary reproducibility: PASS
- Basic sensitive filename screening: PASS
- Known secret-pattern screening: PASS

See docs/SOURCE-RECOVERY.md for the verification record.
See docs/MASTER-DEVELOPMENT-PROMPT.md for mandatory AI session rules.

The corrected source changes require review and publication.
Uncached-machine recovery and comprehensive security auditing remain
outside the completed verification scope.
