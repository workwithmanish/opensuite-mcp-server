# Open Suite MCP Server

Native Model Context Protocol integration for Open Suite.

Open Suite MCP Server enables AI-assisted web application
and API security testing through native Open Suite tooling.

This is an independent adaptation of the upstream project's
open-source MCP Server. It is not an official upstream vendor
or Open Suite product.

## Features

- 36 discoverable MCP tools
- HTTP/1.1 and HTTP/2 requests
- Native Repeater and Intruder integration
- HTTP history and raw message retrieval
- Metadata regex search
- Scanner issue retrieval
- Collaborator payload generation and polling
- Active editor read/write
- Proxy interception control
- Configurable security approvals
- Streamable HTTP, legacy SSE and stdio compatibility

## Installation

1. Download the extension JAR from GitHub Releases.
2. Open the Extensions section in Open Suite.
3. Load the extension JAR.
4. Open the MCP tab.
5. Enable the MCP server.

Tested host build: opensuite_20261204-061631.

Compatibility with other host builds is not guaranteed.

## MCP endpoint

Streamable HTTP:

    http://127.0.0.1:9876/mcp

Legacy SSE:

    http://127.0.0.1:9876

## Client configuration

For clients supporting remote MCP servers, configure
the Streamable HTTP endpoint above.

CyberStrike:

    cyberstrike mcp add

Choose Remote and enter the MCP endpoint.

For stdio clients, extract the bundled proxy from
the MCP installation panel.

## Build from source

Requirements:

- JDK 25
- A lawfully obtained compatible Open Suite host JAR
- Internet access for Gradle dependencies

Linux:

    export OPENSUITE_HOST_JAR=/path/to/opensuite-host.jar
    ./gradlew shadowJar

Windows PowerShell:

    $env:OPENSUITE_HOST_JAR = "C:\path\opensuite-host.jar"
    .\gradlew.bat shadowJar

Output:

    build/libs/opensuite-mcp-server-1.0.0.jar

The host application is a compile-only dependency
and is not distributed by this repository.

## Security

Use only on systems you own or are authorized to test.

Keep the MCP server bound to loopback.
Enable HTTP and project-data approvals.
Disable configuration editing unless required.

Raw HTTP messages can contain sensitive credentials.
Configuration filtering does not sanitize HTTP history.

Local processes may access the loopback MCP endpoint.

## Development

See AGENTS.md, ARCHITECTURE.md and CONTRIBUTING.md.

## Known limitations

See docs/KNOWN-LIMITATIONS.md.

## License and attribution

GPL-3.0. See LICENSE and NOTICE.md.

Based on:
See NOTICE.md and docs/DEPENDENCY-PROVENANCE.md for upstream attribution.

The pinned upstream source is preserved in upstream/.

## Returning to this project after a long break?

Start with [START-HERE.md](START-HERE.md).

For AI-assisted development, use the instructions in
[AGENTS.md](AGENTS.md) and the reusable prompts in
[docs/AI-PROMPTS.md](docs/AI-PROMPTS.md).

The current development context is maintained in
[docs/SESSION-HANDOFF.md](docs/SESSION-HANDOFF.md).

## Public source snapshot

This repository contains source code and development
documentation. Compiled JARs are intentionally excluded.

The bundled proxy must be built from third-party/mcp-proxy
before building the extension. Copy its resulting
mcp-proxy-all.jar into src/main/resources/.

Use a separately installed Gradle 9.2.0 distribution.
The Gradle wrapper binaries are not included.

See docs/HOST-LICENSING.md for licensing context.

Precompiled releases are not yet published.
