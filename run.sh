#!/usr/bin/env bash
set -e

if [ $# -lt 1 ]; then
    echo "Uso: ./run.sh <arquivo.uepb>"
    exit 1
fi

./mvnw exec:java -Dexec.args="$1"
