#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

mkdir -p tools/lib
if [ -f tools/lib/plantuml.jar ]; then
  echo "PlantUML уже скачан: tools/lib/plantuml.jar"
  exit 0
fi

echo "Скачиваю PlantUML..."
curl -L --fail -o tools/lib/plantuml.jar \
  https://github.com/plantuml/plantuml/releases/latest/download/plantuml.jar
echo "OK: tools/lib/plantuml.jar"
