# Спортивні тренування — Python, ЛР №7, варіант 2, рівень 3

Розвиток пакета ЛР №6 без зміни CSV і формату TXT. Python >=3.11.
Еталонні дані: `data/training.csv` (9 записів), додаткові сценарії
`data/lab07_cases.csv`, `data/lab07_invalid.csv`, `data/lab07_empty.csv`.

## Запуск
З кореня KZP:

```bash
bash setup_python.sh
bash run_lab07.sh
```

Або з каталогу python після активації `.venv`:

```bash
python -m pytest
python -m ruff check .
python -m ruff format --check .
python -m build --wheel
python scripts/verify_wheel.py
python -m kzp_training.cli data/training.csv reports/lab07_report.txt --show-load
cmp reports/lab07_report.txt tests/fixtures/expected_report.txt
```

Версія: `python -m kzp_training.cli --version`. CLI повертає 0 або 2.
Опція `--show-load` виводить нове умовне навантаження окремо в консоль;
старий TXT збережений байт у байт.

## Модель
- `Training`: дата, вид, тривалість, дистанція, пульс; setter-и захищають інваріанти.
- `Running.load()`: тривалість × пульс / 100; `Cycling.load()`: дистанція × 5.
- Для інших історичних видів використовується базова формула Training.
  Формули навчальні, умовні одиниці, не медичний показник.
- `Loadable`: Protocol з властивістю kind та методом load().
- `Summary` та `TrainingSnapshot`: frozen dataclass; колекції — кортежі.
- loader створює об'єкти; analysis агрегує через протокол; reporting пише UTF-8/LF;
  errors пояснює рядок і поле; cli приймає шляхи.

CI: pytest, Ruff, wheel, чистий venv, CLI на Ubuntu, Windows і macOS.
Докладно: [REPORT](REPORT.md), [скриншоти](SCREENSHOTS_LAB07.md).
Історія ЛР №6: [REPORT_LAB06](REPORT_LAB06.md), тег v6.0.0.
