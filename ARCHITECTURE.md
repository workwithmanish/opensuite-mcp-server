# Architecture

## Data flow

AI Client
  -> MCP Streamable HTTP / SSE / stdio proxy
  -> Native MCP Server
  -> Approval and validation
  -> Open Suite native API
  -> MCP tool response

## Source components

| File | Responsibility |
|---|---|
| NativeServer.kt | Extension entry point, UI and transport |
| NativeSecurity.kt | Approval preferences and target allowlist |
| NativeTools.kt | Native status, approvals and recent data |
| NativeHttpTools.kt | HTTP/1.1, Repeater and Intruder |
| NativeProtocolTools.kt | HTTP/2 and Collaborator |
| NativeH2Repeater.kt | Native HTTP/2 Repeater creation |
| NativeHistoryTools.kt | Metadata regex search |
| NativePagedTools.kt | Paginated project data |
| NativeConfigTools.kt | Restricted configuration operations |
| NativeUserOptions.kt | MCP user preferences |
| NativeEditorTools.kt | Focused message editor operations |
| NativeProxyTools.kt | Proxy interception control |
| NativeExtraTools.kt | Encoding, random strings and task controls |
| NativeClientInstaller.kt | Stdio proxy and client installation |

## Native host API

The host provides ToolModule, SuiteContext,
HttpClient, HttpMessage, HttpService, MessageStore,
WebSocketStore, OrganizerStore and Collaborator.

Inspect actual host classes before extending adapters.

Some integrations depend on native Swing components
and private implementation details.

## Security boundaries

- Loopback-only transport.
- Host and Origin validation.
- User approval for sensitive operations.
- Exact host/port target allowlist.
- Restricted configuration exports and writes.
- Bounded message retrieval and pagination.
- RE2/J metadata regex matching.

These controls are not a substitute for authentication
or an independent security audit.
