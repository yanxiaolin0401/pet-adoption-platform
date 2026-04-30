#!/usr/bin/env bash
set -euo pipefail

# Pet Adoption Platform - Backend startup script (Linux/macOS/Git Bash)

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"
MAVEN_LOCAL_REPO="$SCRIPT_DIR/.m2/repository"

echo "=========================================="
echo "  Pet Adoption Platform - Backend"
echo "=========================================="
echo

if ! command -v java >/dev/null 2>&1; then
  echo "[ERROR] Java not found. Please install JDK 21+."
  exit 1
fi

if ! command -v mvn >/dev/null 2>&1; then
  echo "[ERROR] Maven not found. Please install Maven 3.8+."
  echo "[HINT] See ../../docs/STARTUP.md"
  exit 1
fi

mkdir -p "$MAVEN_LOCAL_REPO"

echo "[INFO] Java:"
java -version
echo
echo "[INFO] Maven:"
mvn -Dmaven.repo.local="$MAVEN_LOCAL_REPO" -version
echo

echo "[INFO] Starting Spring Boot..."
echo "[INFO] Backend URL: http://localhost:8080/api"
echo "[INFO] Press Ctrl+C to stop."
echo

mvn -Dmaven.repo.local="$MAVEN_LOCAL_REPO" spring-boot:run
