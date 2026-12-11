# KZP — Python, варіант 2 «Спортивні тренування»

Один **Python-проєкт** для ЛР №6 та №7 у спільному Git-репозиторії `kzp-bouchyk`.
Java (ЛР №1–5) залишається у корені `KZP/` з власними Maven і Java CI.
Python зберігається в `KZP/python/` і використовує окремий CI-файл.

## Швидкий старт на Mac

Розпакуйте вміст ZIP **усередину** `~/Documents/KZP/`, щоб поруч були `pom.xml` і `python/`.
У VS Code відкрийте стару папку `KZP`, а не новий проєкт:

```bash
cd ~/Documents/KZP
bash setup_python.sh
```

Ця команда створює `python/.venv`, установлює dev-залежності, запускає тести, Ruff,
збирає та встановлює wheel у чисте середовище і формує `python/reports/lab06_report.txt`.
Вона **не перемикає Git-гілки, не робить комітів, не переписує Java**.

Повторний швидкий запуск:

```bash
cd ~/Documents/KZP
bash run_lab06.sh
```

## Вручну для перевірки й захисту

```bash
cd ~/Documents/KZP/python
source .venv/bin/activate
python -m pytest
python -m ruff check .
python -m ruff format --check .
python -m build --wheel
python scripts/verify_wheel.py
python -m kzp_training.cli --version
python -m kzp_training.cli data/training.csv reports/lab06_report.txt
echo $?
```

Після `pip install -e '.[dev]'` доступна також команда `kzp-training`.

## Модулі

- `loader.py`: `csv.DictReader`, UTF-8, типізація, перевірка полів і `DataError`.
- `analysis.py`: список, словник, множина, comprehensions, фільтр і статистика.
- `reporting.py`: детермінований текст, `Path.open`, `with` і UTF-8.
- `errors.py`: контекст помилок.
- `cli.py`: два шляхи, `--version`, статус 0/2.
- `tests/`: позитивні, негативні, регресійні та CLI-тести.
- `scripts/verify_wheel.py`: встановлення wheel у незалежне тимчасове venv.

## CSV і результати

Файл `python/data/training.csv`: `date,kind,duration,distance,pulse`.
На прикладі 9 записів: 8 тренувань від 45 хв включно, середній пульс 134.44,
найдовше тренування 70 хв. Суми дистанцій формуються за всіма 9 записами.
Для порожнього CSV використовується явне правило: 0 записів та `немає даних`.
Текст із комами, лапками та переносами записується через `csv`, а у звіті екранується.

## GitHub та 3-й рівень

Робочий процес: з `main` створюється гілка `python/infra`, оформлюються Issues до
реалізації, перевіряється green CI, згодом гілка `python/lab06` → PR до `main` →
merge → тег `v6.0.0` на `main`. Фактичні номери Issues/PR і CI-посилання вносяться
лише після їх створення. **Не створюй окремий Git-репозиторій усередині `python/`.**

Матриця `.github/workflows/python-ci.yml`: Ubuntu, Windows, macOS (Python 3.12),
pytest, ruff, wheel, запуск встановленого CLI та artifacts.

## ЛР №7

Після приймання ЛР №6 розширюємо цей **самий** пакет моделями `Training`, `Running`,
`Cycling`, `@property`, `@dataclass(frozen=True)` та поліморфним `load()`.
Зберігаємо CSV і байтову відповідність тексту звіту через `tests/fixtures/expected_report.txt`.

## Академічна доброчесність

Внесок ШІ та перевірки фіксуються фактично в `REPORT.md`. Не вказувати непройдені
перевірки, неіснуючі Issues чи непроведений особисто рев'ю кодової бази.

Список точних екранів для звіту: [`SCREENSHOTS_LAB06.md`](SCREENSHOTS_LAB06.md).
