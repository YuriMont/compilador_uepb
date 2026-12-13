#!/usr/bin/env bash
set -e

if [ $# -lt 1 ]; then
    echo "Uso: ./run.sh [--gui] <arquivo.uepb>"
    exit 1
fi

./mvnw exec:java -Dexec.args="$*"
