"""Функції аналітики спортивних тренувань без введення-виведення."""

from typing import TypedDict

from .loader import TrainingRow

MINIMUM_DURATION = 45
NUMERIC_METRICS = frozenset({"duration", "distance", "pulse"})


class Summary(TypedDict):
    """Структурований підсумок для детермінованого файлового звіту."""

    count: int
    selected_count: int
    kinds: list[str]
    totals_by_kind: dict[str, float]
    average_pulse: float | None
    longest: TrainingRow | None


def select_long_trainings(
    records: list[TrainingRow], *, minimum_duration: int = MINIMUM_DURATION
) -> list[TrainingRow]:
    """Відбирає тренування від 45 хвилин включно без зміни оригіналу."""
    if minimum_duration < 0:
        raise ValueError("Мінімальна тривалість не може бути від'ємною")
    return [record for record in records if record["duration"] >= minimum_duration]


def totals_by_kind(records: list[TrainingRow]) -> dict[str, float]:
    """Сумує дистанції за видом спорту; ключі відсортовано."""
    kinds = sorted({record["kind"] for record in records})
    return {
        kind: sum(record["distance"] for record in records if record["kind"] == kind)
        for kind in kinds
    }


def sum_metrics(
    records: list[TrainingRow],
    *metrics: str,
    minimum_duration: int = 0,
    **labels: str,
) -> dict[str, float]:
    """Обчислює обрані числові метрики з типовим значенням, *args і **kwargs.

    Наприклад: sum_metrics(rows, "distance", minimum_duration=45, distance="Кілометри").
    """
    unknown = set(metrics) - NUMERIC_METRICS
    if unknown:
        raise ValueError(f"Невідомі метрики: {', '.join(sorted(unknown))}")
    selected = select_long_trainings(records, minimum_duration=minimum_duration)
    result: dict[str, float] = {}
    for metric in metrics:
        label = labels.get(metric, metric)
        if label in result:
            raise ValueError(f"Повторена назва метрики: {label}")
        result[label] = sum(float(record[metric]) for record in selected)
    return result


def make_summary(records: list[TrainingRow]) -> Summary:
    """Повертає відбір, групи, множину, середній пульс і найдовше тренування."""
    kinds = sorted({record["kind"] for record in records})
    ordered_by_duration = sorted(
        records,
        key=lambda record: (-record["duration"], record["date"], record["kind"]),
    )
    return {
        "count": len(records),
        "selected_count": len(select_long_trainings(records)),
        "kinds": kinds,
        "totals_by_kind": totals_by_kind(records),
        "average_pulse": (
            sum(record["pulse"] for record in records) / len(records) if records else None
        ),
        "longest": ordered_by_duration[0] if ordered_by_duration else None,
    }
