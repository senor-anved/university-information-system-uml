#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

echo "$ java -Dfile.encoding=UTF-8 -cp build/classes university.Main --demo"
echo
java -Dfile.encoding=UTF-8 -cp build/classes university.Main --demo
