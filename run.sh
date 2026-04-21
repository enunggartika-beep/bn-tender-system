#!/bin/bash
# BN Tender System — Run Script (macOS/Linux)
# Usage: chmod +x run.sh && ./run.sh

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

echo "============================================"
echo "  👑 BN Tender System — Buyer is King"
echo "============================================"
echo ""

# Find local maven
if [ -f "./apache-maven-3.9.6/bin/mvn" ]; then
    MVN_CMD="./apache-maven-3.9.6/bin/mvn"
elif [ -f "./mvnw" ]; then
    MVN_CMD="./mvnw"
elif command -v mvn &> /dev/null; then
    MVN_CMD="mvn"
else
    echo "❌ Maven not found locally or globally."
    exit 1
fi

echo "✅ Building and launching..."
echo ""
$MVN_CMD -q clean javafx:run
