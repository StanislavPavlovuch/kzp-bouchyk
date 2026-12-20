"""Командний інтерфейс Python-лабораторної роботи №7."""

import argparse
import sys
from importlib.metadata import PackageNotFoundError, version
from pathlib import Path

from .analysis import make_summary
from .errors import DataError
from .loader import load_records
from .reporting import format_loads, format_report, write_report


def _installed_version() -> str:
    """Зчитує версію пакета з pyproject.toml через метадані встановлення."""
    try:
        return version("kzp-training")
    except PackageNotFoundError:
        return "not-installed"


def build_parser() -> argparse.ArgumentParser:
    """Описує два файли CLI та ключ перевірки версії."""
    parser = argparse.ArgumentParser(
        prog="kzp-training",
        description="ЛР №7, варіант 2: CSV-звіт про спортивні тренування",
    )
    parser.add_argument("input_csv", type=Path, help="Шлях до вхідного CSV")
    parser.add_argument("output_report", type=Path, help="Шлях до вихідного TXT")
    parser.add_argument("--version", action="version", version=f"%(prog)s {_installed_version()}")
    parser.add_argument("--show-load", action="store_true", help="Вивести навантаження за видами")
    return parser


def main(argv: list[str] | None = None) -> int:
    """Виконує аналіз (0=успіх, 2=очікувана помилка даних чи файла)."""
    arguments = build_parser().parse_args(argv)
    try:
        if arguments.input_csv.resolve() == arguments.output_report.resolve():
            raise DataError("вхідний CSV та вихідний звіт повинні бути різними файлами")
        records = load_records(arguments.input_csv)
        summary = make_summary(records)
        write_report(arguments.output_report, format_report(summary))
    except DataError as error:
        try:
            sys.stderr.reconfigure(encoding="utf-8")
        except (AttributeError, ValueError):
            pass
        print(f"Помилка даних: {error}", file=sys.stderr)
        return 2
    try:
        sys.stdout.reconfigure(encoding="utf-8")
    except (AttributeError, ValueError):
        pass
    print(f"Звіт записано: {arguments.output_report}")
    if arguments.show_load:
        print(format_loads(summary))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
