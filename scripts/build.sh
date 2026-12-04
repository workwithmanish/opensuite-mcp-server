#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
gradle -p third-party/mcp-proxy shadowJar
mkdir -p src/main/resources
cp third-party/mcp-proxy/build/libs/mcp-proxy-all.jar src/main/resources/
gradle shadowJar
