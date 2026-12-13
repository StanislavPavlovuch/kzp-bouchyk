> **Історична інструкція для скриншотів ЛР №6.** Скриншоти GitHub PR #48, тегу v6.0.0 та злиття в main були створені до розділення Java/Python за зауваженням викладача. Тепер актуальна гілка Python — `python/main`; для ЛР №7 PR спрямовується саме в неї, а Java залишається на `main`.

# ЛР №6 — скриншоти для остаточного звіту (зробити після встановлення)

Скріншоти робляться у старому робочому просторі VS Code `~/Documents/KZP`, не в новому проєкті.
Для пошуку функції у VS Code: відкрий відповідний файл, натисни `Cmd+F`, уведи назву функції.
Скрін має показувати назву файла на вкладці та достатню кількість рядків коду.
Номер скрина — номер для майбутнього звіту; назви ще не закріплені за рисунками PDF.

1. **Структура проєкту** — Explorer: показати корінь `KZP`, Java `src`, Maven `pom.xml`, `.github/workflows/ci.yml`, а також нову `python` з `src/kzp_training`, `tests`, `pyproject.toml`.
2. **Конфігурація Python** — відкрити `python/pyproject.toml`; показати `[project]`, `version=6.0.0`, `[project.optional-dependencies]`, `[project.scripts]`, pytest і Ruff.
3. **Схема даних та імпорт** — `python/src/kzp_training/loader.py`; `Cmd+F` → `class TrainingRow`; показати `REQUIRED_FIELDS`, `TrainingRow`, далі `def load_records`.
4. **Перетворення й перевірка чисел** — `loader.py`; `Cmd+F` → `def _number`; показати `int/float`, не-від'ємність, скінченність і позитивний `pulse`.
5. **Помилка з номером рядка** — `python/src/kzp_training/errors.py`; показати `class DataError`, `row_number`, `field`, `super().__init__`.
6. **Фільтр 45 хв** — `python/src/kzp_training/analysis.py`; `Cmd+F` → `def select_long_trainings`; показати `minimum_duration`, list comprehension, `>=`.
7. **Групування дистанції** — `analysis.py`; `Cmd+F` → `def totals_by_kind`; показати set/dict comprehension, `sorted` і `sum`.
8. **Типові параметри, *args та **kwargs** — `analysis.py`; `Cmd+F` → `def sum_metrics`; показати повний метод із `*metrics`, `minimum_duration=0`, `**labels`.
9. **Середній пульс і найдовше** — `analysis.py`; `Cmd+F` → `def make_summary`; показати `average_pulse` та сортування за тривалістю і датою.
10. **Форматування звіту** — `python/src/kzp_training/reporting.py`; `Cmd+F` → `def format_report`; показати сортування і `average:.2f`.
11. **Запис UTF-8** — `reporting.py`; `Cmd+F` → `def write_report`; показати `with path.open`, `encoding="utf-8"`, `newline="\n"`.
12. **CLI, код 0/2** — `python/src/kzp_training/cli.py`; `Cmd+F` → `def main`; показати аргументи, `except DataError`, `return 2`, `return 0`.
13. **Вхідні 9 записів** — `python/data/training.csv`; показати заголовок, повтори видів, граничні 45 хв і quoted multiline останнього запису.
14. **Тест даних** — `python/tests/test_loader.py`; `Cmd+F` → `test_bad_value_has_row_and_field`; показати `pytest.raises` та перевірку поля.
15. **Тест аналізу** — `python/tests/test_analysis.py`; `Cmd+F` → `test_summary_includes_average_and_longest_training` + `test_default_args_kwargs_and_named_metric_labels` (можуть бути два скрини за потреби).
16. **Тест еталонного звіту й CLI** — `python/tests/test_reporting.py` → `test_report_matches_golden_file_byte_for_byte`; потім `test_cli.py` → `test_broken_csv_returns_2_without_traceback`.
17. **Усі тести** — Terminal: `cd ~/Documents/KZP/python && .venv/bin/python -m pytest` з результатом `passed`, без failed/errors.
18. **Ruff** — Terminal: `.venv/bin/python -m ruff check . && .venv/bin/python -m ruff format --check .` з обома позитивними результатами.
19. **Wheel і його перевірка** — Terminal: `.venv/bin/python -m build --wheel && .venv/bin/python scripts/verify_wheel.py`; показати `WHEEL CHECK: SUCCESS` та версію.
20. **Результат CLI** — Terminal: `cd ~/Documents/KZP && bash run_lab06.sh`; показати 9 записів, 8 відборів, 134.44 і 70 хв; додатково відкритий `python/reports/lab06_report.txt`.
21. **Негативний CLI** — Terminal після `cd ~/Documents/KZP/python`: `.venv/bin/python -m kzp_training.cli data/absent.csv reports/error.txt; echo "Exit code: $?"`; показати `Помилка даних` і `Exit code: 2`.
22. **GitHub Issues** — сторінка `Issues` з реально створеними Issue для ЛР №6.
23. **Pull Request** — GitHub PR `python/lab06 -> main`, опис, посилання `Closes #N`, перевірки й merge.
24. **CI матриця й артефакти** — GitHub Actions `Python CI` з трьома зеленими ОС та списком трьох wheel artifacts.
25. **Фінальна гілка/тег** — Terminal після merge: `git status`, `git tag --list`, `git log -1 --oneline`; показати чистий `main`, `v6.0.0`.

Якщо скрини потрібні у меншій кількості, пов'язані пари можна об'єднати; не обрізай назви вкладок, ключові рядки або результати тестів.
