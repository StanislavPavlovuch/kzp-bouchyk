"""Перевірки успішного й помилкового запуску CLI як окремого процесу."""

import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SAMPLE = ROOT / "data" / "training.csv"


def run_cli(*args: str) -> subprocess.CompletedProcess[str]:
    """Виконує реальний Python CLI в поточному встановленому середовищі."""
    return subprocess.run(
        [sys.executable, "-m", "kzp_training.cli", *args],
        capture_output=True,
        text=True,
        encoding="utf-8",
        check=False,
    )


def test_successful_cli_writes_separate_file(tmp_path: Path) -> None:
    """Успішний сценарій повертає 0 і не змінює CSV."""
    target = tmp_path / "out.txt"
    before = SAMPLE.read_bytes()
    completed = run_cli(str(SAMPLE), str(target))
    assert completed.returncode == 0
    assert target.is_file()
    assert "Усього записів: 9" in target.read_text(encoding="utf-8")
    assert SAMPLE.read_bytes() == before


def test_broken_csv_returns_2_without_traceback(tmp_path: Path) -> None:
    """CLI пояснює проблему на stderr і не створює звіт."""
    bad = tmp_path / "bad.csv"
    bad.write_text(
        "date,kind,duration,distance,pulse\n2026-09-10,Біг,bad,1.0,100\n", encoding="utf-8"
    )
    target = tmp_path / "out.txt"
    completed = run_cli(str(bad), str(target))
    assert completed.returncode == 2
    assert "рядок 2" in completed.stderr
    assert "duration" in completed.stderr
    assert "Traceback" not in completed.stderr
    assert not target.exists()


def test_input_and_output_must_differ() -> None:
    """Захищає вхідний CSV від випадкового перезаписування."""
    result = run_cli(str(SAMPLE), str(SAMPLE))
    assert result.returncode == 2
    assert "різними файлами" in result.stderr


def test_version_is_read_from_installed_metadata() -> None:
    """Номер версії не дублюється у вихідному коді."""
    result = run_cli("--version")
    assert result.returncode == 0
    assert "7.0.0" in result.stdout


def test_cli_show_load_preserves_golden_report(tmp_path: Path) -> None:
    """Додатковий показник не змінює старого звіту."""
    target = tmp_path / "report.txt"
    completed = run_cli(str(SAMPLE), str(target), "--show-load")
    assert completed.returncode == 0
    assert "Навантаження за видами" in completed.stdout
    assert target.read_bytes() == (ROOT / "tests/fixtures/expected_report.txt").read_bytes()
