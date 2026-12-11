"""Завантаження CSV із типізацією полів і детальними помилками."""

import csv
import re
from datetime import date
from pathlib import Path
from typing import TypedDict

from .errors import DataError

REQUIRED_FIELDS = ("date", "kind", "duration", "distance", "pulse")


class TrainingRow(TypedDict):
    """Один нормалізований запис ЛР №6; база для моделей ЛР №7."""

    date: date
    kind: str
    duration: int
    distance: float
    pulse: int


def _text(row: dict[str, str | None], field: str, line: int) -> str:
    """Отримує обов'язковий непорожній текст із CSV-поля."""
    value = row.get(field)
    if value is None or not value.strip():
        raise DataError("відсутнє значення", row_number=line, field=field)
    return value.strip()


def _number(row: dict[str, str | None], field: str, line: int, *, integer: bool):
    """Перетворює число та перевіряє невід'ємність і скінченність."""
    import math

    raw = _text(row, field, line)
    try:
        number = int(raw) if integer else float(raw)
    except ValueError as error:
        raise DataError("некоректне число", row_number=line, field=field) from error
    if number < 0 or not math.isfinite(number):
        raise DataError("число має бути невід'ємним і скінченним", row_number=line, field=field)
    if field == "pulse" and number == 0:
        raise DataError("пульс має бути додатним", row_number=line, field=field)
    return number


def _parse_row(row: dict[str | None, str | list[str] | None], line: int) -> TrainingRow:
    """Повертає типізований запис, зберігаючи CSV-текст виду спорту."""
    if None in row:
        raise DataError("у записі є зайві поля", row_number=line)
    values = {str(key): value for key, value in row.items()}
    raw_date = _text(values, "date", line)
    if not re.fullmatch(r"[0-9]{4}-[0-9]{2}-[0-9]{2}", raw_date):
        raise DataError("очікується дата YYYY-MM-DD", row_number=line, field="date")
    try:
        parsed_date = date.fromisoformat(raw_date)
    except ValueError as error:
        raise DataError("некоректна календарна дата", row_number=line, field="date") from error
    kind = _text(values, "kind", line)
    return {
        "date": parsed_date,
        "kind": kind,
        "duration": _number(values, "duration", line, integer=True),
        "distance": _number(values, "distance", line, integer=False),
        "pulse": _number(values, "pulse", line, integer=True),
    }


def load_records(path: Path) -> list[TrainingRow]:
    """Читає CSV з DictReader у UTF-8 та повертає список типізованих записів.

    Порожній фізичний файл або файл лише із заголовком дає [].
    Для рядка з пропущеним значенням чи зіпсованими лапками виникає DataError.
    """
    records: list[TrainingRow] = []
    try:
        with path.open("r", encoding="utf-8", newline="") as source:
            reader = csv.DictReader(source, strict=True)
            headers = reader.fieldnames
            if headers is None:
                return []
            if len(headers) != len(REQUIRED_FIELDS) or set(headers) != set(REQUIRED_FIELDS):
                missing = sorted(set(REQUIRED_FIELDS) - set(headers))
                extra = sorted(set(headers) - set(REQUIRED_FIELDS))
                raise DataError(
                    f"некоректний CSV-заголовок (відсутні={missing}, зайві={extra})",
                    row_number=1,
                )
            previous_line = reader.line_num
            for row in reader:
                start_line = previous_line + 1
                previous_line = reader.line_num
                records.append(_parse_row(row, start_line))
    except (OSError, UnicodeError) as error:
        raise DataError(f"не вдалося прочитати CSV '{path}': {error}") from error
    except csv.Error as error:
        raise DataError(f"пошкоджений CSV: {error}") from error
    return records
