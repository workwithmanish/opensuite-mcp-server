# Open Suite Native API Reference

The extension is not a external extension API extension.

Entry point:

    opensuite.mcp.NativeMcpExtension

Host interface:

    opensuite.core.ToolModule

Context:

    opensuite.core.SuiteContext

## Native integrations

| Component | Purpose |
|---|---|
| ToolModule | Extension lifecycle and tabs |
| SuiteContext | Native application context |
| HttpClient | HTTP request execution |
| HttpMessage | Native HTTP message representation |
| HttpService | Target host, port and TLS |
| HttpMode | HTTP protocol selection |
| MessageStore | HTTP history |
| WebSocketStore | WebSocket history |
| OrganizerStore | Organizer data |
| Settings | Native preferences |
| Collaborator | OAST integration |
| MessageEditor | Native editor integration |
| ProxyTool | Proxy interception UI |
| RepeaterTool | Native Repeater UI |

## ToolModule lifecycle

The implementation provides name(), tabs(),
init(SuiteContext) and shutdown().

Inspect the actual interface before changing lifecycle code.

## HTTP execution

NativeHttpTools.kt and NativeProtocolTools.kt
use native HTTP APIs.

Do not assume external extension API behavior is equivalent.

## Repeater and Intruder

Use SuiteContext native message dispatch.

HTTP/2 Repeater currently relies on native Swing
components and a private modeCombo field.

This is host-version-sensitive.

## Editor and proxy

NativeEditorTools.kt and NativeProxyTools.kt
operate on native Swing components.

Preserve EDT handling, validation and approvals.

## Inspect actual host signatures

Windows PowerShell:

    . .\local\dev-env.ps1
    & "$env:JAVA_HOME\bin\javap.exe" -classpath "$env:OPENSUITE_HOST_JAR" -p opensuite.core.SuiteContext

Use javap on the actual host JAR when extending
native integrations.

Never invent native API signatures.

Do not publish the proprietary host JAR or
unnecessary decompiled host implementation.
