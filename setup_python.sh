#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT="$ROOT/python"
if [[ ! -f "$ROOT/pom.xml" || ! -f "$PROJECT/pyproject.toml" ]]; then
  echo 'ПОМИЛКА: архів треба розпакувати у вже наявну папку ~/Documents/KZP (поряд із pom.xml).' >&2
  exit 2
fi
PY=""
for candidate in python3.14 python3.13 python3.12 python3.11 python3 python; do
  if command -v "$candidate" >/dev/null 2>&1 && \
     "$candidate" -c 'import sys; sys.exit(sys.version_info < (3, 11))' 2>/dev/null; then
    PY="$candidate"
    break
  fi
done
if [[ -z "$PY" ]]; then
  echo 'ПОМИЛКА: Python 3.11+ не знайдено. Встанови Python з python.org.' >&2
  exit 2
fi
echo "==> Корінь проєкту: $ROOT"
echo "==> Python: $("$PY" --version)"
cd "$PROJECT"
if [[ ! -e .venv/bin/python ]]; then
  "$PY" -m venv .venv
fi
PYTHON="$PROJECT/.venv/bin/python"
"$PYTHON" -m pip install --upgrade pip
"$PYTHON" -m pip install -e '.[dev]'
echo '==> Тести'
"$PYTHON" -m pytest
echo '==> Автоматичне форматування Ruff (разово, перед комітом)'
"$PYTHON" -m ruff format .
echo '==> Ruff перевірки'
"$PYTHON" -m ruff check .
"$PYTHON" -m ruff format --check .
echo '==> Повторні тести після форматування'
"$PYTHON" -m pytest
echo '==> Wheel'
rm -f dist/kzp_training-*.whl
"$PYTHON" -m build --wheel
echo '==> Установлення wheel у чисте середовище'
"$PYTHON" scripts/verify_wheel.py
echo '==> Запуск демонстрації'
"$PYTHON" -m kzp_training.cli data/training.csv reports/lab06_report.txt
cat reports/lab06_report.txt
echo '==> Git-стан (без автоматичних комітів чи перемикання гілок)'
git -C "$ROOT" status --short || true
echo 'ГОТОВО: Python-інфраструктура і ЛР №6 перевірені локально.'
