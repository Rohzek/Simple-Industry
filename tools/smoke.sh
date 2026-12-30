#!/usr/bin/env bash
# Runs the in-game tests: a dedicated server (machines and stress test), the same world again
# (was everything saved?), then a real client with JEI and Jade under a virtual display.
# Usage: tools/smoke.sh <minecraft version>
set -euo pipefail
mc="$1"
run="versions/$mc/run"
rm -rf "$run/world" "$run/saves"
mkdir -p "$run"
echo "eula=true" > "$run/eula.txt"
printf 'pause-when-empty-seconds=-1\nlevel-type=minecraft\\:flat\n' > "$run/server.properties"
printf 'onboardAccessibility:false\npauseOnLostFocus:false\ntutorialStep:none\nrenderDistance:4\nsoundCategory_master:0.0\nnarrator:0\n' > "$run/options.txt"

problems="(Parsing error loading|Couldn't parse data file|Couldn't load tag|Couldn't load advancements?|Exception loading blockstate|Unable to load model|[Mm]issing textures?|Missing model|Error rendering|Caught an (error|exception)|crashed)"

check() { # log, pass marker
    grep -E 'SELFTEST|STRESS|CLIENTTEST|JEI: [0-9]+ crushing' "$1" || true
    # A problem only counts if our mod is named on that line or in its continuation lines
    if awk -v bad="$problems" '/^\[/ { flagged = ($0 ~ bad) } !/^\[/ && $0 ~ bad { flagged = 1 }
            flagged && /simpleindustry/ { print; found = 1 } END { exit !found }' "$1" | head -20 | grep .; then exit 1; fi
    if ! grep -q "$2" "$1"; then
        tail -40 "$1"
        grep -vE 'GameLocator|Masking|REGISTR|narrator|flite' "$1" | grep -E -A6 'ERROR|FATAL|Exception|Caused by' | head -60
        exit 1
    fi
}

for phase in true verify; do
    echo "--- server, selftest=$phase"
    timeout 900 ./gradlew ":$mc:runServer" -Pselftest=$phase --console=plain > "/tmp/server-$phase.log" 2>&1 || true
    check "/tmp/server-$phase.log" 'SELFTEST PASS'
done

echo "--- client with JEI and Jade"
# The build only asks for JEI and Jade themselves, so fetch any libraries they need into run/mods
rm -rf "$run/mods"
mkdir -p "$run/mods"
python3 tools/viewer_libraries.py "$mc" "$run/mods"
mkdir -p "$run/saves"
cp -r "$run/world" "$run/saves/world"
# 26.3 opens its window through SDL, which needs EGL to find a usable format under Xvfb
export SDL_VIDEO_FORCE_EGL=$(case "$mc" in 26.3*) echo 1 ;; *) echo 0 ;; esac)
timeout 600 xvfb-run -a -s "-screen 0 1280x720x24 +extension GLX +render" ./gradlew ":$mc:runClient" -Pselftest=client -Pviewers=true --console=plain > /tmp/client.log 2>&1 || true
check /tmp/client.log 'CLIENTTEST PASS'
if grep -q '^jei_version=' "versions/$mc/gradle.properties"; then grep -q 'JEI: [1-9][0-9]* crushing' /tmp/client.log; fi
grep -m5 -iE 'jade.*(error|fail|exception)|jei.*(error|fail|exception).*simpleindustry' /tmp/client.log || true
