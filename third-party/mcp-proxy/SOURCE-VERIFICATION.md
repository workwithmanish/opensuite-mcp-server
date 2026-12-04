# Bundled Proxy Source Verification

Verification date: 2026-12-04

## Source revision

4535adbf1624ae7943499071631d62769fec3c6c

Original source and GPL-3.0 license are preserved
in this directory.

See ../../NOTICE.md and
../../docs/DEPENDENCY-PROVENANCE.md for attribution.

## Local modifications

Modified on 2026-12-04:

- Foojay resolver upgraded from 0.8.0 to 1.0.0
  for Gradle 9.2.0 compatibility.
- simplelogger.properties restored from the
  original bundled binary.

## Verification results

The pinned source compiled successfully using
Java 21 and Gradle 9.2.0.

Original archive entries: 8304
Rebuilt archive entries: 8304
Matching entries: 8303
Different entries: 1
Implementation classes: 31
Matching implementation classes: 31

The only differing entry was simplelogger.properties.

Original proxy SHA256:
b6e12ccf8bc3afcdf8b891cd23c29315915ade985126a07fe22a875e9cd3c09e

Initial rebuilt proxy SHA256:
46c4ed2d4c9b347b7a70dbe13f93ad2689aa80643dfe44facab7098a20e7d9df

The original logging configuration has now been
preserved in the source tree.

A subsequent rebuild and complete archive comparison
remain pending.

This evidence strongly supports source correspondence,
but is not a complete legal compliance audit.

## Build requirements

- JDK 21
- Gradle 9.2.0
- Foojay resolver 1.0.0

Build with:

    ./gradlew shadowJar

The main Open Suite MCP project continues to use JDK 25.
