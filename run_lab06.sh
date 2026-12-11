#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PY="$ROOT/python/.venv/bin/python"
if [[ ! -x "$PY" ]]; then
  echo 'Спочатку виконай: bash setup_python.sh' >&2
  exit 2
fi
cd "$ROOT/python"
"$PY" -m kzp_training.cli data/training.csv reports/lab06_report.txt
cat reports/lab06_report.txt
