#!/usr/bin/env bash
set -euo pipefail
cd "/home/sysdr15/git/troubleshooting-distributed-java-system/lesson1/java-micrometer-observation-app"
if ! command -v docker >/dev/null 2>&1; then
  echo "Docker is not installed."
  exit 1
fi
if ss -ltn | awk '$4 ~ /:8080$/ { found=1 } END { exit(found ? 0 : 1) }'; then
  echo "Port 8080 is already in use. Stop existing service first."
  exit 1
fi
docker rm -f observation-app-container >/dev/null 2>&1 || true
docker build -t observation-app:latest .
docker run -d --name observation-app-container -p 8080:8080 observation-app:latest
echo "Started Docker container: observation-app-container"
