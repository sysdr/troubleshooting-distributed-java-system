#!/usr/bin/env bash
set -euo pipefail
BASE_URL="http://localhost:8080"
curl -fsS "${BASE_URL}/observe/data/hello"
echo
curl -fsS "${BASE_URL}/observe/complex/task123"
echo
curl -fsS "${BASE_URL}/observe/order/digital-A123"
echo
curl -s "${BASE_URL}/observe/data/fail" || true
echo
echo "Demo traffic complete."
