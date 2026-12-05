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

## Historical build and recovery failures

### Gradle wrapper download timeout on Windows

Symptoms:
- TCP connectivity checks succeeded.
- Java wrapper distribution download timed out.

Resolution:
- Exported a verified Gradle distribution and dependency cache from Kali.
- Configured a portable offline Windows build environment.

The exact network or redirect failure was not established.

### PowerShell Expand-Archive failure

Symptoms:
- Extraction cleanup failed with a missing LICENSE path.

Resolution:
- Preserved the failed extraction separately.
- Extracted the verified ZIP into a fresh directory using tar.exe.
- Verified Gradle and Java installations.

### Foojay resolver incompatibility

Symptoms:
- Gradle 9.2.0 failed with a JvmVendorSpec IBM_SEMERU field error.

Resolution:
- Updated the vendored proxy Foojay resolver from 0.8.0 to 1.0.0.
- Configured a compatible local JDK 21 installation.

### Missing offline proxy dependencies

Missing dependencies included ktor-client-cio 3.3.1 and
slf4j-simple 2.0.17.

Resolution:
- Populated the dependency cache through a successful online build.
- Verified subsequent offline compilation.

### PowerShell NativeCommandError

Git and Java may write normal progress messages or warnings to stderr.
Windows PowerShell can represent those messages as NativeCommandError.

Resolution:
- Allow expected native stderr messages.
- Check LASTEXITCODE immediately after native commands.
- Do not mistake progress messages for compilation failures.

### Git LF/CRLF validation failure

Symptoms:
- git diff --check reported trailing whitespace across .gitignore.
- Build stopped before compilation.

Resolution:
- Normalized only .gitignore and .gitattributes to LF.
- Added explicit Git line-ending attributes.
- Removed the contradictory generated proxy JAR exception.
- Preserved the original logger configuration bytes.
- Avoided repository-wide line-ending normalization.

### Recovery artifact checksum mismatch

Initial findings:
- All 82 implementation classes matched.
- Only the embedded proxy differed.
- Only simplelogger.properties differed inside the proxy.
- Displayed logger settings were identical.

Resolution:
- Restored the exact original logger resource bytes.
- Protected the resource against Git text conversion.
- Rebuilt the proxy and extension.

Result:
- Zero differing non-directory archive entries.
- Complete extension SHA256 identical to the stable release.

The original logger byte discrepancy was isolated to the resource.
The precise original byte-level difference was not separately recorded.

### Remaining compatibility warnings

- Legacy MCP SSE transport is deprecated.
- Gradle reports future Gradle 10 compatibility warnings.
- These warnings did not prevent successful builds.

Future migrations must preserve existing client compatibility.
