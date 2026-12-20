"""Незмінний формат звіту й безпечне файлове збереження UTF-8."""

import json
from pathlib import Path

from .models import Summary
from .errors import DataError


def _kind_text(value: str) -> str:
    """Показує коми, лапки та перенесення рядків однозначно й в один рядок."""
    return json.dumps(value, ensure_ascii=False)


def format_report(summary: Summary) -> str:
    """Формує відтворюваний звіт із сортуванням назв видів спорту."""
    lines = [
        "ЛР №6 — Спортивні тренування (варіант 2)",
        f"Усього записів: {summary.count}",
        f"Тренувань від 45 хв (включно): {summary.selected_count}",
        "Сумарна дистанція за видами:",
    ]
    if summary.totals_by_kind:
        for kind, distance in sorted(summary.totals_by_kind):
            lines.append(f"  {_kind_text(kind)}: {distance:.2f} км")
    else:
        lines.append("  немає даних")
    kinds = ", ".join(_kind_text(kind) for kind in summary.kinds)
    lines.append(f"Унікальні види: {kinds if kinds else 'немає даних'}")
    average = summary.average_pulse
    lines.append(
        f"Середній пульс: {average:.2f} уд/хв"
        if average is not None
        else "Середній пульс: немає даних"
    )
    longest = summary.longest
    if longest is None:
        lines.append("Найдовше тренування: немає даних")
    else:
        lines.append(
            f"Найдовше тренування: {longest.date.isoformat()} | "
            f"{_kind_text(longest.kind)} | {longest.duration} хв"
        )
    return "\n".join(lines) + "\n"


def write_report(path: Path, text: str) -> None:
    """Створює директорію звіту й записує UTF-8 з LF через with."""
    try:
        path.parent.mkdir(parents=True, exist_ok=True)
        with path.open("w", encoding="utf-8", newline="\n") as target:
            target.write(text)
    except OSError as error:
        raise DataError(f"не вдалося зберегти звіт '{path}': {error}") from error


def format_loads(summary: Summary) -> str:
    """Виводить новий показник окремо, не змінюючи еталонний TXT."""
    lines = ["Навантаження за видами (умовні одиниці):"]
    for kind, load in summary.loads_by_kind:
        lines.append(f"  {_kind_text(kind)}: {load:.2f}")
    if not summary.loads_by_kind:
        lines.append("  немає даних")
    return "\n".join(lines)
