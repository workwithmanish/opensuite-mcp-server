# Release Process

## Branch strategy

- main: stable source.
- develop: ongoing development.
- feature/*: new functionality.
- fix/*: defect fixes.

## Before release

1. Review all changes.
2. Update the version.
3. Update CHANGELOG.md.
4. Build the release JAR.
5. Run focused and regression runtime tests.
6. Generate SHA256.
7. Verify no host binaries or secrets are included.
8. Review dependency licensing and corresponding source.
9. Update PROJECT-STATUS.md.
10. Update docs/SESSION-HANDOFF.md.

## GitHub publishing

Only publish after maintainer approval and
redistribution review.

Repository:

https://github.com/workwithmanish/opensuite-mcp-server

Use an annotated version tag.

Publish the release JAR, SHA256 checksum and
release notes through GitHub Releases.

Preserve the corresponding source for the artifact.

Do not overwrite previously published releases.

## Current v1.0.0

The original stable JAR already exists.

A Windows rebuild produced an identical SHA256.

Do not rebuild merely to change documentation.

Public release remains pending until dependency
provenance and redistribution review are complete.
