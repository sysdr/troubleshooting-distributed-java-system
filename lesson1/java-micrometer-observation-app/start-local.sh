#!/usr/bin/env bash
set -euo pipefail
cd "/home/sysdr15/git/troubleshooting-distributed-java-system/lesson1/java-micrometer-observation-app"
if ss -ltn | awk '$4 ~ /:8080$/ { found=1 } END { exit(found ? 0 : 1) }'; then
  echo "Port 8080 is already in use. Stop existing service first."
  exit 1
fi
if command -v mvn >/dev/null 2>&1 && command -v java >/dev/null 2>&1; then
  mvn -q -DskipTests clean package
else
  echo "Local Java/Maven not found; using Dockerized Maven build."
  docker run --rm --user "$(id -u):$(id -g)" -e HOME=/tmp -v "$PWD:/workspace" -w /workspace maven:3.9.6-eclipse-temurin-17 mvn -q -DskipTests clean package
fi
nohup java -jar target/java-micrometer-observation-app-0.0.1-SNAPSHOT.jar > app.log 2>&1 &
echo $! > app.pid
echo "Started local app. PID: $(cat app.pid)"
