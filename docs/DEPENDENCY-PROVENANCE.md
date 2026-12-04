# Dependency Provenance

## Original MCP server

Repository:

https://github.com/PortSwigger/mcp-server

Pinned commit:

291034081160bc944b6df3eccd60c6fc99b477e1

Original GPL-3.0 license retained.

## Bundled stdio proxy

Source repository identified in upstream README:

https://github.com/PortSwigger/mcp-proxy

Bundled file:

src/main/resources/mcp-proxy-all.jar

SHA256:

b6e12ccf8bc3afcdf8b891cd23c29315915ade985126a07fe22a875e9cd3c09e

The proxy source repository has been identified.

The exact corresponding source revision and
redistribution obligations remain to be verified.

Do not claim that this review is complete.

## Host application

Open Suite is a compile-only dependency.

The host application is not included in Git.

Release inspection found zero native host classes
under opensuite/ outside opensuite/mcp/.

This check alone does not establish complete
redistribution compliance.

## Runtime dependencies

See gradle/libs.versions.toml and build.gradle.kts.

Review transitive dependency licenses and notices
before public binary distribution.

## Source verification update - 2026-12-04

The proxy source revision has been identified as:

4535adbf1624ae7943499071631d62769fec3c6c

A successful source rebuild matched all 31
implementation classes and 8303 of 8304 archive entries.

Only simplelogger.properties differed.

The pinned source, original license, build compatibility
fix and original logger configuration are preserved in:

third-party/mcp-proxy/

See third-party/mcp-proxy/SOURCE-VERIFICATION.md.

Final rebuilt archive comparison, dependency notices
and redistribution compliance review remain pending.
