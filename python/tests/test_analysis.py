"""Перевірки списків, множин, словників та *args/**kwargs."""

from datetime import date
from pathlib import Path

import pytest

from kzp_training.analysis import (
    make_summary,
    select_long_trainings,
    sum_metrics,
    totals_by_kind,
)
from kzp_training.loader import TrainingRow, load_records

SAMPLE = Path(__file__).resolve().parents[1] / "data" / "training.csv"


def rows() -> list[TrainingRow]:
    """Повертає перевірні вихідні CSV-дані."""
    return load_records(SAMPLE)


def test_duration_filter_includes_45_and_excludes_44() -> None:
    """Граница 45 хв включна."""
    example = [
        {"date": date(2026, 9, 1), "kind": "Біг", "duration": n, "distance": 2.0, "pulse": 120}
        for n in (44, 45, 46)
    ]
    assert [row["duration"] for row in select_long_trainings(example)] == [45, 46]


def test_filter_keeps_original_list_and_does_not_edit_input() -> None:
    """Список із результатом новий, а вхідні елементи незмінні."""
    items = rows()
    original = list(items)
    found = select_long_trainings(items)
    assert len(found) == 8
    assert items == original
    assert found is not items
    assert select_long_trainings(items, minimum_duration=999) == []


def test_grouped_distances_preserve_duplicates_and_sorted_keys() -> None:
    """Повторні заняття «Біг» і «Велосипед» додають дистанцію."""
    totals = totals_by_kind(rows())
    assert list(totals) == sorted(totals)
    assert totals["Біг"] == pytest.approx(17.0)
    assert totals["Велосипед"] == pytest.approx(39.4)
    assert totals['Біг, "інтервали"\nранковий'] == pytest.approx(6.4)
    assert len(totals) == 7


def test_summary_includes_average_and_longest_training() -> None:
    """Пульс обчислюється за всіма 9, а найдовший має 70 хв."""
    summary = make_summary(rows())
    assert summary["count"] == 9
    assert summary["selected_count"] == 8
    assert summary["average_pulse"] == pytest.approx(134.4444444444)
    assert summary["longest"]["duration"] == 70
    assert summary["longest"]["kind"] == "Силове тренування"
    assert len(summary["kinds"]) == 7


def test_empty_contract() -> None:
    """Для порожнього входу немає ділення на нуль і не вигадується максимум."""
    result = make_summary([])
    assert result == {
        "count": 0,
        "selected_count": 0,
        "kinds": [],
        "totals_by_kind": {},
        "average_pulse": None,
        "longest": None,
    }


def test_earlier_date_wins_on_equal_duration() -> None:
    """У разі однакової тривалості застосовується стабільний додатковий ключ."""
    items = [
        {"date": date(2026, 9, d), "kind": "Біг", "duration": 50, "distance": 1.0, "pulse": 120}
        for d in (12, 10)
    ]
    assert make_summary(items)["longest"]["date"] == date(2026, 9, 10)


def test_default_args_kwargs_and_named_metric_labels() -> None:
    """Перевіряє типовий параметр, *args, **kwargs та відбір."""
    values = sum_metrics(rows(), "duration", "distance", distance="Кілометри")
    assert values["duration"] == pytest.approx(467.0)
    assert values["Кілометри"] == pytest.approx(68.4)
    cutoff = sum_metrics(rows(), "distance", minimum_duration=45, distance="Після відбору")
    assert cutoff["Після відбору"] == pytest.approx(68.4)
    assert sum_metrics([], "duration") == {"duration": 0.0}


@pytest.mark.parametrize("metric", ["calories", "wrong"])
def test_unknown_metric_is_rejected(metric: str) -> None:
    """Невідоме поле не створює фальшиву суму."""
    with pytest.raises(ValueError, match="Невідомі метрики"):
        sum_metrics(rows(), metric)


def test_negative_threshold_is_rejected() -> None:
    """Від'ємна мінімальна тривалість є логічною помилкою."""
    with pytest.raises(ValueError):
        select_long_trainings(rows(), minimum_duration=-1)
