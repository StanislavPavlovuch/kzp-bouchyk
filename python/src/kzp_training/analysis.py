"""Функції аналітики спортивних тренувань без введення-виведення."""

from collections import defaultdict
from collections.abc import Iterable

from .models import Loadable, Summary, Training, TrainingSnapshot

MINIMUM_DURATION = 45
NUMERIC_METRICS = frozenset({"duration", "distance", "pulse"})


def select_long_trainings(
    records: list[Training], *, minimum_duration: int = MINIMUM_DURATION
) -> list[Training]:
    """Відбирає тренування від 45 хвилин включно без зміни оригіналу."""
    if minimum_duration < 0:
        raise ValueError("Мінімальна тривалість не може бути від'ємною")
    return [record for record in records if record.duration >= minimum_duration]


def totals_by_kind(records: list[Training]) -> dict[str, float]:
    """Сумує дистанції за видом спорту; ключі відсортовано."""
    kinds = sorted({record.kind for record in records})
    return {
        kind: sum(record.distance for record in records if record.kind == kind) for kind in kinds
    }


def sum_metrics(
    records: list[Training],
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
        result[label] = sum(float(getattr(record, metric)) for record in selected)
    return result


def loads_by_kind(records: Iterable[Loadable]) -> dict[str, float]:
    """Підсумовує навантаження за видом через спільний протокол."""
    totals: dict[str, float] = defaultdict(float)
    for record in records:
        totals[record.kind] += record.load()
    return dict(sorted(totals.items()))


def make_summary(records: list[Training]) -> Summary:
    """Створює незмінний підсумок з історичними й новими показниками."""
    kinds = tuple(sorted({record.kind for record in records}))
    ordered = sorted(records, key=lambda record: (-record.duration, record.date, record.kind))
    longest = ordered[0] if ordered else None
    return Summary(
        count=len(records),
        selected_count=len(select_long_trainings(records)),
        kinds=kinds,
        totals_by_kind=tuple(totals_by_kind(records).items()),
        average_pulse=sum(record.pulse for record in records) / len(records) if records else None,
        longest=(
            TrainingSnapshot(longest.date, longest.kind, longest.duration)
            if longest is not None
            else None
        ),
        loads_by_kind=tuple(loads_by_kind(records).items()),
    )
