

# Verified Source Recovery

Verification date: 2026-12-05

## Stable release

- Version: 1.0.0
- Native MCP tools: 36
- Main implementation classes: 82
- Gradle: 9.2.0
- Main build JDK: 25.0.5
- Proxy build JDK: 21.0.13.1
- Initial public source commit:
  cb6befc7f4e918887a2b8ef78acb219b547dc12b

## Verified stable SHA256

AD23B9A9AD91279E19FAD2215212E30AE98A5B351DF1DD89B243AF8F0DB84A59

## Recovery verification

A fresh GitHub clone contained no precompiled JAR files.
The proxy and main extension compiled successfully using the existing
offline dependency cache and separately supplied host application JAR.

The first recovery build had 10967 non-directory archive entries.
10966 matched the stable release.
All 82 main implementation classes were byte-identical.

The embedded proxy had 8304 non-directory archive entries.
8303 matched the original proxy.
The only difference was simplelogger.properties.

The original logger configuration bytes were restored.
Git attributes were added to preserve those exact bytes.
Generated proxy binaries were excluded from public Git tracking.

The corrected rebuild produced:

- Proxy archive entries: 8304
- Different proxy entries: 0
- Main archive entries: 10967
- Different main entries: 0
- Original stable checksum preserved: PASS
- Full extension SHA256 comparison: PASS
- Binary reproducibility: PASS

The corrected build is byte-for-byte identical to the previously
runtime-tested stable release.

## Recovery procedure

1. Clone the public source repository.
2. Supply the compatible host application JAR locally.
3. Configure Gradle 9.2.0 and compatible JDK 25 and JDK 21 installations.
4. Set OPENSUITE_HOST_JAR and the required local build environment.
5. Build the vendored proxy using its shadowJar task and JDK 21.
6. Copy the generated proxy JAR into src/main/resources/.
7. Build the main extension using shadowJar.
8. Compare the generated artifact against the verified stable checksum.
9. Perform runtime smoke testing when changing the host or environment.

See BUILD-GUIDE.md and DEVELOPMENT-SETUP.md for additional details.

## Verification boundaries

Binary reproducibility was verified using the corrected local public
worktree and existing dependency cache. The initial GitHub commit
required the logger byte-preservation correction.

A completely uncached machine was not tested.
A separate runtime test of the identical rebuilt artifact was not run.
The original stable artifact had previously passed runtime smoke testing.

Tracked filename screening and known secret-pattern screening passed.
These checks are not a comprehensive secret or vulnerability audit.

SSE transport and Gradle compatibility deprecation warnings remain.
Public binary redistribution requires separate licensing review.
