#!/usr/bin/env bash
# Compila os três projetos antes de abrir clientes independentes.
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")/.."
for project in . neoforge forge; do
    bash ./gradlew -p "$project" build --no-daemon "$@"
done
mkdir -p .gradle/hs-dev-logs
pids=()
for pair in "Fabric:." "NeoForge:neoforge" "Forge:forge"; do
    loader="${pair%%:*}"
    project="${pair#*:}"
    log=".gradle/hs-dev-logs/$loader.log"
    HEU_DEV_LOADER="$loader" bash ./gradlew -p "$project" runClient --no-daemon --max-workers=2 "$@" >"$log" 2>&1 &
    pids+=("$!")
    printf '%s: PID %s, log %s\n' "$loader" "$!" "$log"
done
status=0
for pid in "${pids[@]}"; do
    wait "$pid" || status=1
done
exit "$status"
