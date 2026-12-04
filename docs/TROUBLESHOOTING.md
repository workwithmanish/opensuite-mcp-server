# Troubleshooting Knowledge Base

These issues were encountered during actual development.

## PowerShell NativeCommandError from java -version

Java writes version information to stderr.

Windows PowerShell may treat this as an error when
ErrorActionPreference is Stop.

Use:

    cmd.exe /c "java -version 2>&1"

Check the process exit code.

## Gradle download timeout

Observed errors:

- timeout (10000ms)
- Connection timed out: getsockopt

Both services.gradle.org and downloads.gradle.org
were attempted.

Increasing networkTimeout to 120000 did not resolve
the observed Windows Java download problem.

TCP port 443 connectivity alone did not prove
successful HTTPS downloads.

Working solution:

Transfer a known-good Gradle distribution and
caches/modules-2 from a working development machine.

Use the local Gradle executable with --offline.

Do not disable TLS validation.

## Expand-Archive extraction failure

Observed error:

Cannot find path gradle-9.2.0/LICENSE

The transferred archive SHA256 was correct.

Working solution:

Use Windows tar.exe to extract into a fresh directory.

    tar.exe -xf archive.zip -C destination

Create the destination directory first.

## Git modified executable scripts after Windows transfer

Files affected:

- gradlew
- scripts/build.sh
- upstream/gradlew

Working solution:

    git config --local core.filemode false

Inspect git diff before restoring any real changes.

## SSE deprecation warning

NativeServer.kt uses legacy SSE for compatibility
with the bundled stdio proxy.

The warning did not prevent compilation.

Do not remove SSE without testing stdio compatibility.

## MCP server port conflict

Default port: 9876.

Use an available local port if another process
already owns the default port.

## HTTP/2 request failures

A TLS hostname mismatch and an HTTP/2 502 response
were observed during testing.

Root cause was not established.

Do not bypass TLS checks to make the test pass.

## Editor focus issues

Editor tools require an appropriate active native
message editor.

They must not operate on arbitrary application
text fields.

## Unexpected Git changes

Inspect:

    git status --short
    git diff
    git diff --summary

Do not use destructive resets without understanding
which changes would be lost.

## Bundled proxy build troubleshooting

The separate stdio proxy requires Java 21.

Observed Gradle error:

    JvmVendorSpec IBM_SEMERU

Working fix:

Upgrade Foojay resolver from 0.8.0 to 1.0.0.

The main project does not require this resolver change.

A portable Eclipse Temurin JDK 21 was downloaded
from the official Adoptium API and checksum verified.

The offline proxy build initially lacked:

- io.ktor:ktor-client-cio:3.3.1
- org.slf4j:slf4j-simple:2.0.17

An online Gradle shadowJar build resolved these
dependencies and succeeded in 30 seconds.

The main project remains on Java 25.

Do not repeat this environment troubleshooting
unless the same problem actually reappears.
