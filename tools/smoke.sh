#!/usr/bin/env bash
# Boots a dedicated server, builds a small power setup in the world and checks that it works.
# Usage: tools/smoke.sh <minecraft version>
set -euo pipefail
mc="$1"
run="versions/$mc/run"
rm -rf "$run/world"
mkdir -p "$run"
echo "eula=true" > "$run/eula.txt"
printf 'pause-when-empty-seconds=-1\nlevel-type=minecraft\\:flat\n' > "$run/server.properties"
log="/tmp/server.log"
timeout 900 ./gradlew ":$mc:runServer" -Pselftest=true --console=plain > "$log" 2>&1 &
pid=$!
until grep -qE 'SELFTEST (PASS|FAIL)' "$log"; do
    if ! kill -0 "$pid" 2>/dev/null; then
        grep -vE 'GameLocator|Masking' "$log" | grep -E -A3 'ERROR|FATAL|Exception|Caused by' | head -80
        exit 1
    fi
    sleep 5
done
pkill -f 'net.neoforged.devlaunch.Main' || true
wait "$pid" || true
grep -E 'SELFTEST' "$log"
if grep -E -A4 "(Parsing error loading|Couldn't parse data file|Couldn't load tag|Couldn't load advancements?|Exception loading blockstate)" "$log" | grep -m10 -B2 -A2 'simpleindustry'; then exit 1; fi
grep -q 'SELFTEST PASS' "$log" || { grep -iE -A3 'recipe|battery_mk' "$log" | grep -vE 'REGISTR|Masking|GameLocator' | head -60; exit 1; }
