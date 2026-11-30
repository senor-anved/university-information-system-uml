#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

echo "$ javac -encoding UTF-8 -parameters -d build/classes <все java-файлы src/main/java>"
rm -rf build/classes
mkdir -p build/classes
javac -encoding UTF-8 -parameters -d build/classes $(find src/main/java -name '*.java')
echo "OK: исходники скомпилированы ($(find src/main/java -name '*.java' | wc -l | tr -d ' ') файлов)"

echo
echo "$ javac -encoding UTF-8 -parameters -cp build/classes -d build/tools tools/java/ReverseEngineering.java"
mkdir -p build/tools
javac -encoding UTF-8 -parameters -cp build/classes -d build/tools tools/java/ReverseEngineering.java
echo "OK: инструмент обратного инжиниринга скомпилирован"

echo
echo "BUILD SUCCESSFUL"
