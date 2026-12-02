#!/usr/bin/env bash
# Retry only HTTP 429 failures during dependency resolution.
set -euo pipefail
log=$(mktemp)
trap 'rm -f "$log"' EXIT
for attempt in 1 2 3; do
    if gradle "$@" >"$log" 2>&1; then
        cat "$log"
        exit 0
    else
        status=$?
    fi
    cat "$log"
    if [[ "$attempt" == 3 ]] || ! grep -Eqi 'status code 429|HTTP (status |error )?429|429 Too Many Requests' "$log" || ! grep -Eqi 'Could not (resolve|GET|HEAD|get resource)|dependency resolution' "$log"; then
        exit "$status"
    fi
    delay=$((30 * attempt))
    echo "Dependency download was rate-limited; retrying in $delay seconds (attempt $((attempt + 1))/3)."
    sleep "$delay"
done
