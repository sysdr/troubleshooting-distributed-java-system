#!/usr/bin/env bash
set -euo pipefail
DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
GW_PORT=8080
BE_PORT=8081

have_cmd() { command -v "$1" >/dev/null 2>&1; }
bootstrap_local_java() {
  if have_cmd java; then
    return 0
  fi
  local jhome="${JAVA_HOME:-$HOME/opt/jdk-17}"
  if [[ -x "$jhome/bin/java" ]]; then
    export JAVA_HOME="$jhome"
    export PATH="$JAVA_HOME/bin:$PATH"
  fi
}

bootstrap_local_java
if ! have_cmd java; then
  echo "Java not found in PATH. Set JAVA_HOME or install Java 17, then retry."
  exit 1
fi

wait_for_http() {
  local url="$1"; local max="${2:-90}"; local i=0
  while [[ "$i" -lt "$max" ]]; do
    curl -fsS "$url" >/dev/null 2>&1 && return 0
    sleep 1; i=$((i + 1))
  done
  return 1
}

if [[ ! -d "$DIR/gateway-service" || ! -d "$DIR/backend-service" ]]; then
  echo "Missing generated service folders. Run $DIR/setup.sh first."
  exit 1
fi

pkill -f "target/gateway-service-0.0.1-SNAPSHOT.jar" 2>/dev/null || true
pkill -f "target/backend-service-0.0.1-SNAPSHOT.jar" 2>/dev/null || true

mkdir -p "$DIR/logs"
(
  cd "$DIR/backend-service"
  nohup java -jar "$DIR/backend-service/target/backend-service-0.0.1-SNAPSHOT.jar" > "$DIR/logs/backend.log" 2>&1 &
  echo $! > "$DIR/.backend_pid"
)
(
  cd "$DIR/gateway-service"
  nohup java -jar "$DIR/gateway-service/target/gateway-service-0.0.1-SNAPSHOT.jar" > "$DIR/logs/gateway.log" 2>&1 &
  echo $! > "$DIR/.gateway_pid"
)

wait_for_http "http://localhost:${BE_PORT}/actuator/health" 90
wait_for_http "http://localhost:${GW_PORT}/actuator/health" 90

echo "Generating demo traffic for dashboard..."
for i in {1..8}; do
  curl -fsS "http://localhost:${GW_PORT}/greet" >/dev/null 2>&1 || true
done
sleep 2

echo "Services started. Dashboard: http://localhost:${GW_PORT}/dashboard.html"
