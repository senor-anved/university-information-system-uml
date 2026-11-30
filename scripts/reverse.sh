#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

java -Dfile.encoding=UTF-8 -cp build/classes:build/tools tools.ReverseEngineering > models/class-diagram.puml
echo "OK: models/class-diagram.puml восстановлена из build/classes"

java -Dfile.encoding=UTF-8 -jar tools/lib/plantuml.jar -tpng -charset UTF-8 models/class-diagram.puml
echo "OK: models/class-diagram.png"
