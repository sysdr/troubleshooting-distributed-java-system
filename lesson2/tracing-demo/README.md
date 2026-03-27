# Lesson 2 — Distributed tracing (OpenTelemetry + Zipkin)

This lesson builds two Spring Boot services, exports traces through the OpenTelemetry Collector to Zipkin, and includes a small HTML dashboard on the user service.

## Prerequisites

See `requirements` in this directory.

## Layout

| Path | Purpose |
|------|---------|
| `setup.sh` | Generates `tracing-demo/`, downloads the OTel Java agent, builds services, starts Docker and JVMs, runs demo traffic |
| `tracing-demo/start.sh` | Starts Docker + JVMs (requires a prior successful `setup.sh` build) |
| `tracing-demo/stop.sh` | Stops JVMs and tears down the Compose stack |
| `cleanup.sh` | Stops the demo, removes Compose volumes, and prunes unused Docker resources |

Generated code and Docker files live under `tracing-demo/` (gitignored build output: `**/target/`, `tracing-demo/agent/*.jar`).

## Quick start

From this directory (`lesson2/`):

```bash
chmod +x setup.sh cleanup.sh tracing-demo/stop.sh tracing-demo/start.sh
./setup.sh
```

- Dashboard: http://localhost:8080/dashboard.html  
- Zipkin UI: http://localhost:9411  

## Stop and clean up

Stop JVMs and containers:

```bash
./tracing-demo/stop.sh
```

Full cleanup (including unused Docker disk usage — see script for details):

```bash
./cleanup.sh
```

Rebuild Maven output anytime with `mvn package` inside `tracing-demo/user-service` or `tracing-demo/order-service` after `setup.sh` has created the projects.

## Security

No API keys or cloud credentials are used. Tracing endpoints are local-only for this demo.
