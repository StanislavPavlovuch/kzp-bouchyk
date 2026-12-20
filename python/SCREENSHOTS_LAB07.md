# Скриншоти для ЛР №7 (рівень 3)

1. VS Code: Explorer, гілка python/lab07 або python/main після merge, дерево python/src/kzp_training та tests.
2. models.py: Training.__init__, @property duration і setter; окремий кадр — distance/pulse setter.
3. models.py: __str__, __repr__, __eq__.
4. models.py: Running та Cycling і load().
5. models.py: Loadable, TrainingSnapshot і Summary (можна два кадри).
6. loader.py: factory у _parse_row та DataError з контекстом.
7. analysis.py: loads_by_kind та make_summary, ключ сортування.
8. tests/test_models.py: setter-тести; ще один кадр — frozen dataclass, polymorphism, duck typing.
9. Terminal: python -m pytest (56 passed).
10. Terminal: python -m ruff check .; python -m ruff format --check .
11. Terminal: python -m build --wheel та python scripts/verify_wheel.py (SUCCESS).
12. Terminal: bash run_lab07.sh з кореня KZP — навантаження, REPORT COMPATIBILITY: SUCCESS, Invalid CLI exit code: 2.
13. VS Code: reports/lab07_report.txt, повний TXT.
14. Terminal: python -m kzp_training.cli --version (7.0.0).
15. GitHub Issues #51–56 та Pull Request ЛР №7 (base python/main).
16. Actions: зелена матриця Ubuntu, Windows, macOS і 3 wheel artifacts.
17. GitHub: тег v7.0.0 після завершення та злиття PR.

Для пунктів 9–11 і 14: cd ~/Documents/KZP/python; source .venv/bin/activate.
Для пункту 12: cd ~/Documents/KZP; bash run_lab07.sh.
Не треба створювати нову папку KZP або вручну фотографувати кожен рядок.
