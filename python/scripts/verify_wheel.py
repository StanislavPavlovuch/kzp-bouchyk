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
        if "Усього записів: 9" not in generated.read_text(encoding="utf-8"):
            raise SystemExit("Установлений wheel не сформував очікуваний звіт")
    print("WHEEL CHECK: SUCCESS")


if __name__ == "__main__":
    main()
