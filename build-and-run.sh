#!/usr/bin/env bash
# Quick build and run without Maven.
# Usage:
# 1) Place MySQL Connector/J jar into ./lib (e.g. lib/mysql-connector-java-8.0.33.jar)
# 2) Make script executable: chmod +x build-and-run.sh
# 3) Run: ./build-and-run.sh

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"
OUT_DIR="$ROOT_DIR/out"
LIB_DIR="$ROOT_DIR/lib"

mkdir -p "$OUT_DIR"
mkdir -p "$LIB_DIR"

# Find connector jar

# Build classpath of all jars in lib (if any). Compilation will proceed without external jars if lib is empty.
JAR_CP=""
for j in "$LIB_DIR"/*.jar; do
  [ -e "$j" ] || continue
  if [ -z "$JAR_CP" ]; then
    JAR_CP="$j"
  else
    JAR_CP="$JAR_CP:$j"
  fi
done

echo "Compiling Java sources..."
SRC_FILES=$(find "$ROOT_DIR/src/main/java" -name "*.java")
if [ -z "$JAR_CP" ]; then
  javac -d "$OUT_DIR" $SRC_FILES
else
  javac -d "$OUT_DIR" -cp "$JAR_CP" $SRC_FILES
fi

echo "Running application..."
# Build classpath: out + all jars in lib
CLASSPATH="$OUT_DIR"
for j in "$LIB_DIR"/*.jar; do
  CLASSPATH="$CLASSPATH:$j"
done

java -cp "$CLASSPATH" com.financetracker.Main
