# Python-проєкт КЗП — ЛР №6–7 (варіант №2, рівень 3)

**Це незалежна Python-реалізація в Git-гілці [`python/main`](https://github.com/StanislavPavlovuch/kzp-bouchyk/tree/python/main)**. Java ЛР №1–5 знаходяться в окремій гілці `main` того самого репозиторію. Код двох мов не змішується; для майбутньої ЛР №7 використовується **цей самий Python-проєкт**, як вимагає методичка.

## Запуск macOS / VS Code з наявної папки

```bash
cd ~/Documents/KZP
git fetch origin
git switch python/main
git pull --ff-only origin python/main
bash setup_python.sh
```

Python-пакет розміщений у `python/src/kzp_training/`, тести у `python/tests/`. `setup_python.sh` і `run_lab06.sh` запускаються з кореня `KZP/`. Додатковий репозиторій у `python/` **не створювати**.

## Повторна перевірка

```bash
cd ~/Documents/KZP
bash run_lab06.sh
cd python
source .venv/bin/activate
python -m pytest
python -m ruff check .
python -m ruff format --check .
python -m build --wheel
python scripts/verify_wheel.py
python -m kzp_training.cli data/training.csv reports/lab06_report.txt
```

Результати ЛР №6 (збережені в [REPORT](REPORT.md)): **36 pytest passed, Ruff success, wheel OK, коректний CLI 0/2, GitHub Actions на Ubuntu / Windows / macOS, 3 wheel-артефакти**. Код ЛР №6 виконано до розділення гілок, історичні підтвердження залишилися: [PR #48](https://github.com/StanislavPavlovuch/kzp-bouchyk/pull/48), [PR #49](https://github.com/StanislavPavlovuch/kzp-bouchyk/pull/49), Issues #42–#47, тег `v6.0.0`.

## Єдине завершення рядків на всіх ОС

Кореневий `.gitattributes` має правило `* text=auto eol=lf`; тому контрольний CSV з багаторядковими полями однаково читається на Windows, Linux і macOS без вставленого `\r`. Це необхідно для точного `pytest` та байт-у-байт звіту.

## Компоненти

- `loader.py`: `csv.DictReader`, типізація `TrainingRow`, валідація, `DataError`.
- `analysis.py`: фільтрація, агрегати та колекції, середній пульс, найдовше тренування.
- `reporting.py`: детермінований UTF-8 звіт.
- `cli.py`: запуск із двома шляхами, `--version`, коди 0 та 2.
- `tests/`: `pytest` для правильного, граничного й помилкового введення.
- `scripts/verify_wheel.py`: встановлення зібраного пакета в нове ізольоване venv.

Контрольні дані: `python/data/training.csv`; 9 записів, 8 тренувань тривалістю від 45 хв; середній пульс **134.44**, найдовше **70 хв**. Довгі назви з комами, лапками та багаторядковістю зберігаються.

## Незалежні гілки та CI

| Гілка | Призначення | CI |
|---|---|---|
| [`main`](https://github.com/StanislavPavlovuch/kzp-bouchyk/tree/main) | Java ЛР №1–5 | `.github/workflows/ci.yml` |
| [`python/main`](https://github.com/StanislavPavlovuch/kzp-bouchyk/tree/python/main) | Python ЛР №6–7 | `.github/workflows/python-ci.yml` |

**Для ЛР №7:** початкова точка `python/main`, робоча гілка `python/lab07`, PR до `python/main` (ніколи не до Java `main`). Новий репозиторій не потрібен. Не зливайте `python/main` у `main`: це різні проєкти.

При перемиканні між гілками в папці `KZP` спочатку перевірте `git status`. Python `.venv` не комітиться; при необхідності відновлюється командою `bash setup_python.sh`.

## Документи

- [REPORT.md](REPORT.md) — повний фактичний звіт ЛР №6;
- [ISSUES_AND_PR.md](ISSUES_AND_PR.md) — історія виконання й порядок роботи ЛР №7;
- [SCREENSHOTS_LAB06.md](SCREENSHOTS_LAB06.md) — архівна інструкція щодо скриншотів.
