# Project History

## Original goal

Expose native Open Suite tooling to AI clients,
similar to the incoming MCP server in the reference security-testing platform.

## Initial correction

An outgoing MCP scanner was initially explored.

That was a different product direction and was
preserved separately as a side project.

The correct upstream implementation was identified:

See NOTICE.md and docs/DEPENDENCY-PROVENANCE.md for upstream attribution.

Pinned upstream commit:

291034081160bc944b6df3eccd60c6fc99b477e1

## Native implementation

The upstream-specific integration was adapted to
Open Suite ToolModule and SuiteContext APIs.

Development included:

- Native extension loading.
- MCP transport.
- Security approvals.
- Native HTTP tools.
- Repeater and Intruder.
- History and scanner access.
- Collaborator.
- Configuration restrictions.
- Editor and proxy controls.
- HTTP/2 Repeater.
- Client installation and stdio proxy.

## Stable release

Multiple release candidates were tested.

v1.0.0 became the stable baseline after runtime
verification and final Windows smoke testing.

## Development migration

Development originally took place on Kali Linux.

A clean Git workspace was created with source,
upstream reference and AI documentation.

The workspace was transferred to Windows and
opened in Antigravity.

Windows Gradle downloads failed with connection
timeouts.

The working Linux Gradle distribution and dependency
cache were exported and transferred.

Windows tar.exe successfully extracted the archive.

The Windows offline build succeeded in 1m 27s.

The resulting JAR SHA256 matched the original
Kali stable artifact exactly.

## Future direction

Windows is the primary development environment.

GitHub will host public source and verified releases
after distribution requirements are resolved.

Kali remains useful for testing and backup.

## 2026-12-05 - Source recovery and reproducibility

- Published a source-only public repository.
- Preserved the original stable release and private Git history.
- Verified a fresh GitHub clone without precompiled JARs.
- Compiled the proxy and native extension independently.
- Compared archive entries using case-sensitive names and SHA256.
- Verified all 82 native implementation classes were identical.
- Isolated the sole proxy resource difference to simplelogger.properties.
- Restored exact logger configuration bytes and protected them with
  Git attributes.
- Corrected the generated binary ignore policy.
- Rebuilt the proxy and main extension successfully.
- Verified all 8304 proxy and 10967 main archive entries matched.
- Verified the complete extension SHA256 matched the stable release.
- Completed basic tracked filename and known secret-pattern screening.
- Established mandatory documentation requirements for every AI session.

The original stable artifact was not modified.
