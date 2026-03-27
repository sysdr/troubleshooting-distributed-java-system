#!/usr/bin/env bash
set -euo pipefail
DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
echo "Stopping Java PIDs if present..."
[[ -f "$DIR/user-service.pid" ]] && kill "$(cat "$DIR/user-service.pid")" 2>/dev/null || true
[[ -f "$DIR/order-service.pid" ]] && kill "$(cat "$DIR/order-service.pid")" 2>/dev/null || true
rm -f "$DIR/user-service.pid" "$DIR/order-service.pid"
echo "Docker compose down..."
docker compose -f "$DIR/docker-compose.yml" down --volumes --remove-orphans || true
echo "Done."
