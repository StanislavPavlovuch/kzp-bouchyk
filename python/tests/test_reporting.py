"""Контракт відтворюваного звіту, UTF-8 і запису файлу."""

from pathlib import Path

from kzp_training.analysis import make_summary
from kzp_training.loader import load_records
from kzp_training.reporting import format_report, write_report

ROOT = Path(__file__).resolve().parents[1]


def test_report_matches_golden_file_byte_for_byte() -> None:
    """Формат для ЛР №7 буде порівнюватися з цим еталоном."""
    summary = make_summary(load_records(ROOT / "data" / "training.csv"))
    actual = format_report(summary)
    expected = (ROOT / "tests" / "fixtures" / "expected_report.txt").read_text(encoding="utf-8")
    assert actual == expected
    assert "\\nранковий" in actual


def test_report_written_with_utf8_and_lf(tmp_path: Path) -> None:
    """Файл відтворюється без системно-залежних CRLF."""
    target = tmp_path / "nested" / "report.txt"
    write_report(target, "Середній пульс: 123.45\n")
    assert target.read_bytes() == "Середній пульс: 123.45\n".encode("utf-8")


def test_empty_report_is_meaningful() -> None:
    """Порожній CSV не породжує NaN або traceback."""
    text = format_report(make_summary([]))
    assert "Усього записів: 0" in text
    assert "Середній пульс: немає даних" in text
    assert "Найдовше тренування: немає даних" in text
