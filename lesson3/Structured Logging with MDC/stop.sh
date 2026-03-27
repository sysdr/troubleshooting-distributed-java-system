#!/usr/bin/env bash
set -euo pipefail
DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

if [[ -f "$DIR/.gateway_pid" ]]; then
  kill "$(cat "$DIR/.gateway_pid")" 2>/dev/null || true
  rm -f "$DIR/.gateway_pid"
fi
if [[ -f "$DIR/.backend_pid" ]]; then
  kill "$(cat "$DIR/.backend_pid")" 2>/dev/null || true
  rm -f "$DIR/.backend_pid"
fi
pkill -f "target/gateway-service-0.0.1-SNAPSHOT.jar" 2>/dev/null || true
pkill -f "target/backend-service-0.0.1-SNAPSHOT.jar" 2>/dev/null || true
echo "Stopped gateway/backend services."
