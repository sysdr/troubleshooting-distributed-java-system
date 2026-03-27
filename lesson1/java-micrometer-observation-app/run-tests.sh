#!/usr/bin/env bash
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"
if command -v mvn >/dev/null 2>&1; then
  mvn -q test
else
  docker run --rm --user "$(id -u):$(id -g)" -e HOME=/tmp -v "$PWD:/workspace" -w /workspace maven:3.9.6-eclipse-temurin-17 mvn -q test
fi
echo "Tests passed."
