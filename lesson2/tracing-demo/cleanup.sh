#!/usr/bin/env bash
# Stop lesson 2 demo (Java + Docker Compose) and reclaim unused Docker disk space.
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
COMPOSE_FILE="$SCRIPT_DIR/tracing-demo/docker-compose.yml"

require_cmd() {
  command -v "$1" >/dev/null 2>&1 || { echo "Missing required command: $1"; exit 1; }
}

require_cmd docker

echo "==> Stopping Java processes and Compose (tracing-demo/stop.sh)..."
if [[ -x "$SCRIPT_DIR/tracing-demo/stop.sh" ]]; then
  bash "$SCRIPT_DIR/tracing-demo/stop.sh" || true
else
  echo "    (stop.sh not found or not executable; skipping)"
fi

echo "==> Ensuring Compose stack is down with volumes removed..."
if [[ -f "$COMPOSE_FILE" ]]; then
  docker compose -f "$COMPOSE_FILE" down --volumes --remove-orphans 2>/dev/null || true
else
  echo "    ($COMPOSE_FILE missing; nothing to compose down)"
fi

echo "==> Pruning unused Docker objects (stopped containers, unused networks, dangling images)..."
docker system prune -f

echo "==> Pruning unused Docker volumes (not referenced by any container)..."
docker volume prune -f

echo "Done. Disk usage may drop after prune; run 'docker system df' to inspect."
