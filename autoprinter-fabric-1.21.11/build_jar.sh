#!/usr/bin/env bash
set -euo pipefail
echo "=== Auto Printer - Build Fabric Mod (.jar) ==="
if ! command -v java >/dev/null 2>&1; then
  echo "Chưa có Java 21. Hãy cài Temurin JDK 21 trước."
  exit 1
fi
if ! command -v gradle >/dev/null 2>&1; then
  echo "Chưa có Gradle. Trên macOS: brew install gradle | Ubuntu/Debian: sudo apt install gradle"
  exit 1
fi
gradle build
echo "Hoàn tất! File .jar nằm tại: build/libs/autoprinter-1.0.0.jar"
