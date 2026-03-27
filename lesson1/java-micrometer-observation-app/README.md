# Lesson 1 — Micrometer Observation demo

Spring Boot sample that uses **Micrometer Observation** together with **metrics** (Actuator), **distributed tracing** (Brave via `micrometer-tracing-bridge-brave`), and **log correlation** (trace/span IDs in log lines).

## Prerequisites

See the `requirements` file. You need JDK 17+, Maven, and `curl`. Docker is optional.

Optional: run `./install-tools.sh` from this directory to install Eclipse Temurin JDK 17 and Apache Maven under `~/opt` without `sudo`.

## Quick start

From the **parent** `lesson1` directory (where `setup.sh` lives):

```bash
cd lesson1
export JAVA_HOME="$HOME/opt/jdk-17"   # if you used install-tools.sh
export PATH="$JAVA_HOME/bin:$HOME/opt/apache-maven-3.9.6/bin:$PATH"

chmod +x setup.sh
./setup.sh
```

Then open **http://localhost:8080/dashboard.html**

## Scripts

| Script | Location | Purpose |
|--------|----------|---------|
| `setup.sh` | Parent `lesson1/` | Regenerates this Maven project, runs tests, starts the app, runs demo traffic |
| `install-tools.sh` | This directory | Installs JDK 17 + Maven into `~/opt` (no sudo) |
| `cleanup.sh` | This directory | Stops the local app and lesson Docker containers, prunes unused Docker resources |
| `stop.sh` | This directory | Stops only the local JAR and removes the `observation-app` Docker container |

## Stop the app

From `lesson1`:

```bash
./java-micrometer-observation-app/stop.sh
```

Or from this directory:

```bash
./stop.sh
```

Full cleanup (Docker prune):

```bash
./cleanup.sh
```

## Security note

This lesson does **not** use API keys or cloud credentials. Do not add secrets to tracked files; use `.env` (ignored) if you extend the project.

## Git ignore

Build output and local run artifacts are listed in `.gitignore` (including `target/`).
