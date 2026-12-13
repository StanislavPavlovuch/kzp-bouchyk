# КЗП — Python (ЛР №6–7, варіант 2)

**Ця гілка `python/main` містить тільки незалежний Python-проєкт.**
Java (ЛР №1–5) розміщена в окремій гілці [`main`](https://github.com/StanislavPavlovuch/kzp-bouchyk/tree/main). Python-код не зливається до Java-гілки. Розділення виконано за зауваженням викладача до ЛР №6.

- ЛР №6 — аналіз CSV, TypedDict, колекції, pytest, Ruff, wheel, CLI, GitHub Actions.
- ЛР №7 — продовження **цього самого** Python-пакета (ООП і поліморфізм), без нового репозиторію.
- Основний пакет: [`python/`](python/), звіт: [`python/REPORT.md`](python/REPORT.md), CI: [`python-ci.yml`](.github/workflows/python-ci.yml).

## Як відкрити у наявній папці VS Code (macOS)

```bash
cd ~/Documents/KZP
git fetch origin
git switch python/main
git pull --ff-only origin python/main
bash setup_python.sh
```

Після `git switch python/main` у папці `KZP` видно Python-проєкт **замість** Java. Це нормально: гілки мають різний вміст, окремі конфігурації та CI. Повернення до Java:

```bash
cd ~/Documents/KZP
git switch main
git pull --ff-only origin main
./mvnw clean verify
```

Незбережені локальні зміни перед перемиканням необхідно зафіксувати або тимчасово сховати (`git status`, `git stash`). Локальне `python/.venv/` не зберігається в Git, при необхідності відтворюється `setup_python.sh`.

## Перевірка Python (ЛР №6)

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

**За результатами ЛР №6:** 36 pytest passed, Ruff success, wheel verified, CLI (0/2), Python CI на Ubuntu/Windows/macOS та 3 wheel-артефакти. Історичні докази: [PR #48](https://github.com/StanislavPavlovuch/kzp-bouchyk/pull/48), [оновлення звіту PR #49](https://github.com/StanislavPavlovuch/kzp-bouchyk/pull/49), Issues #42–#47, тег `v6.0.0`.

**Правило наступних робіт:** `python/lab07` створюється від `python/main`, Pull Request спрямовується **до `python/main`**, не до Java `main`. Java-завдання, навпаки, працюють із `main`.

Докладні команди, CSV-контракт і результати: [`python/README.md`](python/README.md) та [`python/REPORT.md`](python/REPORT.md).
