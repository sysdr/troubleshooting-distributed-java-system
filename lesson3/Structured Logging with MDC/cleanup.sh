#!/usr/bin/env bash
set -euo pipefail

DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

echo "Stopping lesson3 Java services..."
bash "$DIR/stop.sh" || true
pkill -f "gateway-service-0.0.1-SNAPSHOT.jar" 2>/dev/null || true
pkill -f "backend-service-0.0.1-SNAPSHOT.jar" 2>/dev/null || true

echo "Stopping Docker containers for this project (if any)..."
docker compose -f "$DIR/docker-compose.yml" down --remove-orphans 2>/dev/null || true
docker ps -aq --filter "name=day3-" | xargs -r docker rm -f || true

echo "Removing unused Docker resources..."
docker container prune -f || true
docker image prune -f || true
docker network prune -f || true
docker volume prune -f || true

echo "Cleanup complete."
