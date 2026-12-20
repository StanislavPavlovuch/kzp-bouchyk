"""Поведінкові тести ООП, меж та спільного контракту."""

from dataclasses import FrozenInstanceError
from datetime import date

import pytest

from kzp_training.analysis import loads_by_kind, make_summary
from kzp_training.models import Cycling, Running, Training


def running() -> Running:
    """Створює контрольний біговий об'єкт."""
    return Running(date(2026, 9, 10), "Біг", 45, 8.5, 152)


@pytest.mark.parametrize("duration", [0, 44, 45, 46, 120])
def test_duration_setter_accepts_boundaries(duration: int) -> None:
    """Перевіряє нуль, межу відбору та коректні значення."""
    record = running()
    record.duration = duration
    assert record.duration == duration


@pytest.mark.parametrize(
    ("field", "value"),
    [
        ("duration", -1),
        ("duration", 1.5),
        ("duration", True),
        ("distance", -1),
        ("distance", float("nan")),
        ("distance", float("inf")),
        ("pulse", 0),
        ("pulse", -1),
    ],
)
def test_invalid_setter_keeps_previous_state(field: str, value: object) -> None:
    """Помилкове присвоєння не змінює попередній стан."""
    record = running()
    old = getattr(record, field)
    with pytest.raises(ValueError):
        setattr(record, field, value)
    assert getattr(record, field) == old


def test_special_methods_and_equality() -> None:
    """Рівність дубльованих значень, різні типи та текстові подання."""
    first, duplicate = running(), running()
    assert first == duplicate and first is not duplicate
    assert first != Cycling(first.date, first.kind, first.duration, first.distance, first.pulse)
    assert first != object()
    assert "Біг" in str(first)
    assert "Running(" in repr(first)
    duplicate.pulse = 153
    assert first != duplicate
    with pytest.raises(TypeError):
        hash(first)


def test_polymorphic_loads_and_duplicates() -> None:
    """Обидва підтипи мають різні формули; дублікати враховуються."""
    first = running()
    bike = Cycling(first.date, "Велосипед", 60, 21.4, 136)
    assert first.load() == pytest.approx(68.4)
    assert bike.load() == pytest.approx(107.0)
    assert loads_by_kind([first, running(), bike]) == pytest.approx(
        {"Біг": 136.8, "Велосипед": 107.0}
    )


def test_duck_typing_accepts_unrelated_class() -> None:
    """Функція не залежить від успадкування Training."""

    class Fake:
        kind = "Інший"

        def load(self) -> float:
            return 3.5

    assert loads_by_kind([Fake()]) == {"Інший": 3.5}
    assert loads_by_kind([]) == {}


def test_summary_frozen_and_snapshot() -> None:
    """Підсумок не змінюється після мутації первинного об'єкта."""
    record = running()
    summary = make_summary([record])
    assert summary == make_summary([running()])
    with pytest.raises(FrozenInstanceError):
        summary.count = 2
    record.duration = 0
    assert summary.longest.duration == 45
    assert summary.loads_by_kind == (("Біг", 68.4),)


def test_model_validation_at_construction() -> None:
    """Конструктор також використовує setter."""
    with pytest.raises(ValueError):
        Training(date(2026, 9, 10), "Йога", -1, 0, 100)
