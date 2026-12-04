# Regression Testing

Use an isolated project with authorized test targets.

## Build checks

- Compile with Java 25.
- Confirm Gradle build exit code zero.
- Record artifact SHA256.
- Inspect JAR for accidentally bundled host classes.
- Check Git for credentials and private files.

## Transport checks

- Start MCP server.
- Verify initialize.
- Verify tools/list.
- Verify a utility tools/call.
- Verify Streamable HTTP.
- Verify legacy SSE and stdio when affected.
- Verify foreign Origin and invalid Host rejection.

## Native functionality

- Native status.
- HTTP/1.1 authorized request.
- HTTP/2 authorized request.
- Repeater creation.
- HTTP/2 Repeater mode selection.
- Intruder request transfer without launching an attack.
- HTTP history retrieval.
- Raw HTTP message retrieval.
- Regex filtering and pagination.
- Scanner issue retrieval.
- Organizer and WebSocket retrieval.
- Collaborator payload generation and callback polling.
- Active editor read/write and restoration.
- Proxy interception state.
- Task execution controls.
- Restricted configuration operations.

## Approval regression

Verify both approval and denial paths.

Verify target allowlist behavior.

Verify configuration editing is disabled by default.

Verify sensitive operations do not silently bypass
their intended approval controls.

## Evidence

Record:

- Host version.
- Extension version and hash.
- Test environment.
- Expected and actual behavior.
- Pass, fail or not tested.
- Remaining limitations.

Never treat compilation alone as runtime verification.

Do not commit live HTTP traffic or secrets.
