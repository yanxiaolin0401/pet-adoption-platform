#!/usr/bin/env bash
set -euo pipefail

# Pet Adoption Platform - Frontend startup script (Linux/macOS/Git Bash)

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

echo "=========================================="
echo "  Pet Adoption Platform - Frontend"
echo "=========================================="
echo

if ! command -v node >/dev/null 2>&1; then
  echo "[ERROR] Node.js not found. Please install Node.js 18+."
  echo "[HINT] See ../../docs/STARTUP.md"
  exit 1
fi

if ! command -v npm >/dev/null 2>&1; then
  echo "[ERROR] npm not found. Please install Node.js properly."
  echo "[HINT] See ../../docs/STARTUP.md"
  exit 1
fi

echo "[INFO] Node: $(node -v)"
echo

if [ ! -d "node_modules" ]; then
  echo "[INFO] Installing dependencies..."
  npm install --registry=https://registry.npmmirror.com || {
    echo "[WARN] npmmirror install failed, retrying with npm official registry..."
    npm install
  }
  echo
fi

if command -v curl >/dev/null 2>&1; then
  if ! curl -s -m 2 -o /dev/null "http://localhost:8080/api/health"; then
    echo "[WARN] Backend health check failed: http://localhost:8080/api/health"
    echo "[WARN] Frontend may show \"server error\" until backend starts."
    echo
  fi
fi

echo "[INFO] Starting Vite dev server..."
echo "[INFO] Frontend URL: http://localhost:5173"
echo "[INFO] Press Ctrl+C to stop."
echo

npm run dev
