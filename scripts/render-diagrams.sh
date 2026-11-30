#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

for file in models/*.puml; do
  java -Dfile.encoding=UTF-8 -jar tools/lib/plantuml.jar -tpng -charset UTF-8 "$file"
done
echo "OK: все PlantUML-диаграммы отрисованы"
