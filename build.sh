#!/usr/bin/env sh
set -eu
DIR="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
"${DIR}/gradlew" build --no-daemon
echo "Built jar: build/libs/HorrorEffects-1.0.0.jar"
