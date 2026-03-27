#!/usr/bin/env bash
set -euo pipefail
DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
AGENT_JAR="$DIR/agent/opentelemetry-javaagent.jar"
USER_PORT=8080
ORDER_PORT=8081

have_cmd() { command -v "$1" >/dev/null 2>&1; }
bootstrap_local_java_maven() {
  if have_cmd java && have_cmd mvn; then return 0; fi
  local jhome="${JAVA_HOME:-$HOME/opt/jdk-17}"
  local mhome="${MAVEN_HOME:-$HOME/opt/apache-maven-3.9.6}"
  if [[ -x "$jhome/bin/java" ]] && [[ -x "$mhome/bin/mvn" ]]; then
    export JAVA_HOME="$jhome"
    export PATH="$JAVA_HOME/bin:$mhome/bin:$PATH"
  fi
}
free_tcp_port() {
  local port="$1"
  if command -v fuser >/dev/null 2>&1; then fuser -k "${port}/tcp" 2>/dev/null || true; fi
}
wait_for_http() {
  local url="$1" max="${2:-60}" i=0
  while [[ $i -lt $max ]]; do
    curl -fsS "$url" >/dev/null 2>&1 && return 0
    sleep 1; i=$((i + 1))
  done
  return 1
}

bootstrap_local_java_maven
[[ -f "$AGENT_JAR" ]] || { echo "Missing agent JAR: $AGENT_JAR — run setup.sh first."; exit 1; }
[[ -f "$DIR/order-service/target/order-service-0.0.1-SNAPSHOT.jar" ]] || { echo "Missing order-service JAR — run setup.sh first."; exit 1; }
[[ -f "$DIR/user-service/target/user-service-0.0.1-SNAPSHOT.jar" ]] || { echo "Missing user-service JAR — run setup.sh first."; exit 1; }

echo "Freeing ports $USER_PORT / $ORDER_PORT if occupied..."
free_tcp_port "$USER_PORT"
free_tcp_port "$ORDER_PORT"

echo "Starting Docker Compose: $DIR/docker-compose.yml"
docker compose -f "$DIR/docker-compose.yml" up -d
wait_for_http "http://localhost:9411/health" 60 || wait_for_http "http://localhost:9411/" 20

export OTEL_LOGS_EXPORTER=none
echo "Starting order-service..."
nohup java \
  -javaagent:"$AGENT_JAR" \
  -Dotel.service.name=order-service \
  -Dotel.resource.attributes="service.version=1.0.0,environment=dev" \
  -Dotel.exporter.otlp.protocol=http/protobuf \
  -Dotel.exporter.otlp.endpoint=http://localhost:4318 \
  -Dotel.logs.exporter=none \
  -jar "$DIR/order-service/target/order-service-0.0.1-SNAPSHOT.jar" > "$DIR/order-service.log" 2>&1 &
echo "$!" > "$DIR/order-service.pid"

wait_for_http "http://localhost:${ORDER_PORT}/actuator/health" 90

echo "Starting user-service..."
nohup java \
  -javaagent:"$AGENT_JAR" \
  -Dotel.service.name=user-service \
  -Dotel.resource.attributes="service.version=1.0.0,environment=dev" \
  -Dotel.exporter.otlp.protocol=http/protobuf \
  -Dotel.exporter.otlp.endpoint=http://localhost:4318 \
  -Dotel.logs.exporter=none \
  -jar "$DIR/user-service/target/user-service-0.0.1-SNAPSHOT.jar" > "$DIR/user-service.log" 2>&1 &
echo "$!" > "$DIR/user-service.pid"

wait_for_http "http://localhost:${USER_PORT}/actuator/health" 90

echo "Generating demo traffic for Zipkin dependencies..."
for i in 1 2 3 4 5; do
  curl -fsS "http://localhost:${USER_PORT}/api/users/user${i}" >/dev/null || true
done
sleep 2
END_TS="$(date +%s%3N)"
DEPS="$(curl -fsS "http://localhost:9411/api/v2/dependencies?endTs=${END_TS}&lookback=3600000" || echo '[]')"
echo "Zipkin dependencies (last 1h): ${DEPS}"
echo "Ready. Dashboard: http://localhost:${USER_PORT}/dashboard.html  Zipkin: http://localhost:9411"
