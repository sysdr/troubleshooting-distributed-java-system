# Lesson 3 - MDC Context Propagation Demo

This directory contains a generated two-service Spring Boot demo:
- `gateway-service` on port `8080`
- `backend-service` on port `8081`

## Quick Start

```bash
./setup.sh
./start.sh
```

Dashboard:
- `http://localhost:8080/dashboard.html`

## Stop Services

```bash
./stop.sh
```

## Full Cleanup

```bash
./cleanup.sh
```

`cleanup.sh` stops Java services, stops/removes containers, and prunes unused Docker resources.
