# Development Environment Setup

## Requirements

- Git
- Java Development Kit 25
- Gradle 9.2.0
- Compatible Open Suite host JAR
- Antigravity, VS Code or another IDE

The host JAR is compile-only and must be obtained
lawfully by the developer.

Do not commit the host application.

## Windows setup

Clone or open the repository.

Install JDK 25 and configure JAVA_HOME.

Set OPENSUITE_HOST_JAR to the absolute path of your
compatible Open Suite host JAR.

Alternatively, place the host JAR at:

    local/opensuite-host.jar

The local directory is ignored by Git.

## Existing maintainer environment

The maintainer successfully migrated development from
Kali Linux to Windows using an offline Gradle cache.

Machine-specific paths are stored in:

    local/dev-env.ps1

This file is intentionally excluded from Git.

If it exists, load it with:

    . .\local\dev-env.ps1

If it is missing, recreate it using the instructions
in BUILD-GUIDE.md.

## Linux setup

Install JDK 25.

Set JAVA_HOME appropriately.

Set OPENSUITE_HOST_JAR to the compatible host JAR.

Run:

    ./gradlew shadowJar --no-daemon

## IDE setup

Open opensuite-mcp-server.code-workspace.

Read START-HERE.md before starting an AI session.

Recommended Java and Gradle IDE extensions are
listed in the workspace configuration.

## Important

The Gradle cache and host JAR are not stored on GitHub.
A fresh machine needs dependencies and the host JAR.

An offline cache only supports dependencies already
present in that cache.
