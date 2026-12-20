#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT/python"
PY=".venv/bin/python"
if [[ ! -x "$PY" ]]; then
  echo 'Спочатку виконай: bash setup_python.sh' >&2
  exit 2
fi
"$PY" -m kzp_training.cli data/training.csv reports/lab07_report.txt --show-load
cmp reports/lab07_report.txt tests/fixtures/expected_report.txt
echo 'REPORT COMPATIBILITY: SUCCESS'
set +e
"$PY" -m kzp_training.cli data/lab07_invalid.csv reports/lab07_invalid_report.txt
status=$?
set -e
echo "Invalid CLI exit code: $status"
[[ "$status" -eq 2 ]]
