#!/usr/bin/env bash
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"
if [ -f app.pid ]; then
  PID="$(cat app.pid)"
  if ps -p "$PID" >/dev/null 2>&1; then
    kill "$PID"
    wait "$PID" 2>/dev/null || true
    echo "Stopped local app PID: $PID"
  fi
  rm -f app.pid
fi
if command -v docker >/dev/null 2>&1; then
  docker rm -f observation-app-container >/dev/null 2>&1 || true
fi
echo "Stop complete."
