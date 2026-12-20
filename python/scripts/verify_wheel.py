"""Перевірка встановленого wheel у тимчасовому чистому venv на кожній ОС."""

import subprocess
import sys
import tempfile
import venv
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def run(*arguments: str) -> None:
    """Зупиняє перевірку, якщо команда завершується неуспішно."""
    print("+", " ".join(arguments), flush=True)
    subprocess.run(arguments, check=True)


def main() -> None:
    """Перевіряє wheel, --version і коректний звіт без dev-залежностей."""
    wheels = list((ROOT / "dist").glob("kzp_training-*.whl"))
    if len(wheels) != 1:
        raise SystemExit(f"Очікується рівно один wheel: {wheels}")
    with tempfile.TemporaryDirectory(prefix="kzp-wheel-") as temp:
        venv_path = Path(temp) / "venv"
        venv.EnvBuilder(with_pip=True).create(venv_path)
        python = venv_path / ("Scripts/python.exe" if sys.platform == "win32" else "bin/python")
        run(str(python), "-m", "pip", "install", "--no-deps", str(wheels[0]))
        run(str(python), "-m", "kzp_training.cli", "--version")
        generated = Path(temp) / "report.txt"
        run(
            str(python),
            "-m",
            "kzp_training.cli",
            str(ROOT / "data" / "training.csv"),
            str(generated),
        )
        expected = ROOT / "tests" / "fixtures" / "expected_report.txt"
        if generated.read_bytes() != expected.read_bytes():
            raise SystemExit("Установлений wheel не сформував ідентичний звіт")
        bad_output = Path(temp) / "invalid.txt"
        bad = subprocess.run(
            [
                str(python),
                "-m",
                "kzp_training.cli",
                str(ROOT / "data" / "lab07_invalid.csv"),
                str(bad_output),
            ],
            capture_output=True,
            text=True,
            encoding="utf-8",
            check=False,
        )
        if bad.returncode != 2 or "рядок 2" not in bad.stderr or bad_output.exists():
            raise SystemExit(f"Помилковий сценарій wheel: {bad.returncode} {bad.stderr}")
        print("CLI ERROR CASE: exit 2")
        print("REPORT COMPATIBILITY: SUCCESS")
    print("WHEEL CHECK: SUCCESS")


if __name__ == "__main__":
    main()
