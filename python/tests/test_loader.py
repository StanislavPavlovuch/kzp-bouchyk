"""Перевірки DictReader, типів, меж і пошкодженого CSV."""

from datetime import date
from pathlib import Path

import pytest

from kzp_training.errors import DataError
from kzp_training.loader import load_records
from kzp_training.models import Running

SAMPLE = Path(__file__).resolve().parents[1] / "data" / "training.csv"
HEADER = "date,kind,duration,distance,pulse\n"


def save(tmp_path: Path, body: str) -> Path:
    """Створює CSV для негативного або граничного тесту."""
    path = tmp_path / "input.csv"
    path.write_text(body, encoding="utf-8")
    return path


def test_valid_csv_contains_nine_typed_records_and_multiline_kind() -> None:
    """Перевіряє 9 записів з попередньої Java-лабораторної."""
    records = load_records(SAMPLE)
    assert len(records) == 9
    assert records[0] == Running(date(2026, 9, 10), "Біг", 45, 8.5, 152)
    assert records[-1].kind == 'Біг, "інтервали"\nранковий'


@pytest.mark.parametrize("body", ["", HEADER])
def test_empty_csv_is_explicitly_accepted(tmp_path: Path, body: str) -> None:
    """Порожній фізичний файл і заголовок без рядків дають []."""
    assert load_records(save(tmp_path, body)) == []


@pytest.mark.parametrize(
    ("body", "field"),
    [
        ("2026-09-10,Біг,abc,2.5,120\n", "duration"),
        ("2026-09-10,Біг,10,oops,120\n", "distance"),
        ("2026-09-10,Біг,10,2.5,oops\n", "pulse"),
        ("2026-09-10,Біг,-1,2.5,120\n", "duration"),
        ("2026-09-10,Біг,10,-2.5,120\n", "distance"),
        ("2026-09-10,Біг,10,2.5,0\n", "pulse"),
        ("2026-09-10,Біг,10,inf,120\n", "distance"),
        ("2026-09-10,Біг,10,2.5,\n", "pulse"),
        ("2026-09-10,Біг,10,2.5\n", "pulse"),
        ("2026-02-30,Біг,10,2.5,120\n", "date"),
    ],
)
def test_bad_value_has_row_and_field(tmp_path: Path, body: str, field: str) -> None:
    """DataError пояснює точне поле та рядок."""
    with pytest.raises(DataError) as caught:
        load_records(save(tmp_path, HEADER + body))
    assert "рядок 2" in str(caught.value)
    assert f"'{field}'" in str(caught.value)


@pytest.mark.parametrize(
    "header",
    [
        "date,kind,duration,pulse\n",
        "date,kind,duration,distance,pulse,extra\n",
        "date,kind,duration,distance,pulse,pulse\n",
    ],
)
def test_bad_headers_are_rejected(tmp_path: Path, header: str) -> None:
    """CSV без обов'язкового стовпця або із дубльованим заголовком відхиляється."""
    with pytest.raises(DataError, match="заголовок"):
        load_records(save(tmp_path, header))


def test_damaged_csv_quotes_are_rejected(tmp_path: Path) -> None:
    """Незакриті лапки не маскуються пропущеним рядком."""
    with pytest.raises(DataError, match="пошкоджений CSV"):
        load_records(save(tmp_path, HEADER + '2026-09-10,"Біг,10,2.5,120'))


def test_missing_file_is_a_data_error(tmp_path: Path) -> None:
    """Файл, якого не існує, дає зрозумілу причину."""
    with pytest.raises(DataError, match="не вдалося прочитати CSV"):
        load_records(tmp_path / "absent.csv")


def test_invalid_utf8_is_rejected(tmp_path: Path) -> None:
    """Невалідні байти не підміняються автоматичними символами."""
    path = tmp_path / "invalid.csv"
    path.write_bytes(HEADER.encode("utf-8") + b"\xff")
    with pytest.raises(DataError, match="прочитати CSV"):
        load_records(path)


def test_lab07_control_cases() -> None:
    """Шість записів містять дубль, обидва підтипи та нуль."""
    from kzp_training.models import Cycling, Training

    records = load_records(SAMPLE.with_name("lab07_cases.csv"))
    assert len(records) == 6
    assert records[0] == records[1] and records[0] is not records[1]
    assert isinstance(records[0], Running)
    assert isinstance(records[2], Cycling)
    assert records[3].duration == 0
    assert type(records[4]) is Training
    assert load_records(SAMPLE.with_name("lab07_empty.csv")) == []
    with pytest.raises(DataError, match="рядок 2"):
        load_records(SAMPLE.with_name("lab07_invalid.csv"))
