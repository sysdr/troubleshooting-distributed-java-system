#!/usr/bin/env bash
# Stops the lesson app, removes lesson Docker containers/images, prunes unused Docker data.
set -euo pipefail

# This script lives next to pom.xml (inside java-micrometer-observation-app).
APP_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

echo "==> Stopping local Java app (if running)"
if [ -x "$APP_DIR/stop.sh" ]; then
  "$APP_DIR/stop.sh" || true
else
  if [ -f "$APP_DIR/app.pid" ]; then
    PID="$(cat "$APP_DIR/app.pid" 2>/dev/null || true)"
    if [ -n "${PID:-}" ] && ps -p "$PID" >/dev/null 2>&1; then
      kill "$PID" 2>/dev/null || true
      wait "$PID" 2>/dev/null || true
    fi
    rm -f "$APP_DIR/app.pid"
  fi
fi

if command -v docker >/dev/null 2>&1; then
  echo "==> Removing lesson Docker containers (if any)"
  docker rm -f observation-app-container observation-container 2>/dev/null || true

  echo "==> Removing lesson Docker image (if present)"
  docker image rm -f observation-app:latest 2>/dev/null || true

  echo "==> Pruning unused Docker resources (stopped containers, dangling images, unused networks, build cache)"
  docker system prune -f

  echo "Docker cleanup finished."
else
  echo "Docker not installed; skipped container/image prune."
fi

echo "==> Done. You can remove build output with: rm -rf \"$APP_DIR/target\""
