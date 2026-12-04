# Build Guide

## Standard Windows build

Configure JAVA_HOME and OPENSUITE_HOST_JAR.

Run:

    .\gradlew.bat shadowJar --no-daemon

## Existing offline Windows environment

Run from the repository root:

    . .\local\dev-env.ps1
    & "$env:GRADLE_HOME\bin\gradle.bat" shadowJar --offline --no-daemon

## Recreate local/dev-env.ps1

The file must define these variables using the actual
installation paths on the current computer:

- JAVA_HOME: JDK 25 installation.
- GRADLE_HOME: extracted Gradle 9.2.0 distribution.
- GRADLE_USER_HOME: Gradle dependency cache.
- OPENSUITE_HOST_JAR: compatible host JAR.
- PATH: include Java and Gradle bin directories.

Never commit machine-specific configuration.

## Linux build

    ./gradlew shadowJar --no-daemon

For an already populated dependency cache:

    ./gradlew shadowJar --offline --no-daemon

## Output

    build/libs/opensuite-mcp-server-1.0.0.jar

The filename follows the project version.

## Verify artifact

Windows:

    Get-FileHash build\libs\opensuite-mcp-server-1.0.0.jar -Algorithm SHA256

Linux:

    sha256sum build/libs/opensuite-mcp-server-1.0.0.jar

The original stable artifact hash is recorded in
PROJECT-STATUS.md.

New code changes should normally produce a different hash.

## Runtime installation

Load the newly built extension in Open Suite.

Avoid loading multiple versions of the same MCP extension.

Enable the MCP tab and verify the endpoint.

    http://127.0.0.1:9876/mcp

Perform regression tests before publishing.

Do not overwrite the original stable release artifact.
