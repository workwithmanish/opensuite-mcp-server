# Open Suite MCP Server v1.0.0

Native MCP integration for Open Suite.

## Connection

Streamable HTTP:
http://127.0.0.1:9876/mcp

Legacy SSE:
http://127.0.0.1:9876

## Runtime-verified capabilities

- 36 discoverable MCP tools
- HTTP/1.1 and HTTP/2 request sending
- Native Repeater and Intruder integration
- HTTP history and raw message retrieval
- HTTP history metadata regex search
- Scanner issue retrieval
- Active editor reading and writing
- Proxy interception ON/OFF
- Configuration permission enforcement
- MCP user preference modification
- Collaborator payload generation
- Collaborator empty-result polling
- CyberStrike integration
- SSE and stdio tool execution

## Known limitations

- Not a complete behavioral clone of upstream MCP.
- Regex searches metadata rather than raw bodies.
- Message retrieval has size and pagination limits.
- Configuration exports and writes are restricted.
- Project configuration positive-write test pending.
- Collaborator callback retrieval not yet verified.
- Populated Organizer and WebSocket retrieval pending.
- Byte-exact editor restoration not independently verified.
- Claude automatic installer not runtime-tested.
- Some native adapters depend on host implementation details.
- HTTP/2 native normalization and fallback may apply.
- Task pause/resume needs dedicated runtime verification.
- Loopback access is not equivalent to authentication.
- Raw traffic may contain credentials or sensitive data.

## Security recommendations

Keep HTTP and project-data approvals enabled.
Disable configuration editing when not needed.
Keep the server bound to loopback.
Use authorized testing targets only.
Use approved AI providers for sensitive project data.

## License

Retain the original upstream license and attribution.
This project adapts the upstream project's MCP Server for Open Suite.

Upstream:
See NOTICE.md and docs/DEPENDENCY-PROVENANCE.md for upstream attribution.
