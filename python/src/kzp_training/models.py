"""Об'єктна модель спортивних тренувань (варіант 2)."""

from dataclasses import dataclass
from datetime import date as Date
from math import isfinite
from typing import Protocol


class Loadable(Protocol):
    """Контракт для об'єктів, що мають вид і обчислюють навантаження."""

    @property
    def kind(self) -> str:
        """Повертає вид тренування."""
        ...

    def load(self) -> float:
        """Повертає умовний показник навантаження."""
        ...


class Training:
    """Спільні CSV-поля та інваріанти всіх тренувань."""

    def __init__(self, date: Date, kind: str, duration: int, distance: float, pulse: int) -> None:
        """Створює об'єкт із перевіреними значеннями."""
        if not isinstance(date, Date):
            raise ValueError("Некоректна дата")
        if not isinstance(kind, str) or not kind.strip():
            raise ValueError("Вид не може бути порожнім")
        self._date = date
        self._kind = kind.strip()
        self.duration = duration
        self.distance = distance
        self.pulse = pulse

    @property
    def date(self) -> Date:
        """Повертає дату."""
        return self._date

    @property
    def kind(self) -> str:
        """Повертає оригінальну назву виду."""
        return self._kind

    @property
    def duration(self) -> int:
        """Повертає тривалість у хвилинах."""
        return self._duration

    @duration.setter
    def duration(self, value: int) -> None:
        """Дозволяє лише цілі невід'ємні хвилини, зокрема нуль."""
        if type(value) is not int or value < 0:
            raise ValueError("Тривалість має бути цілим невід'ємним числом")
        self._duration = value

    @property
    def distance(self) -> float:
        """Повертає дистанцію в км."""
        return self._distance

    @distance.setter
    def distance(self, value: float) -> None:
        """Дозволяє лише скінченну невід'ємну дистанцію."""
        if type(value) not in (int, float) or not isfinite(value) or value < 0:
            raise ValueError("Дистанція має бути невід'ємною і скінченною")
        self._distance = float(value)

    @property
    def pulse(self) -> int:
        """Повертає пульс."""
        return self._pulse

    @pulse.setter
    def pulse(self, value: int) -> None:
        """Дозволяє лише цілий додатний пульс."""
        if type(value) is not int or value <= 0:
            raise ValueError("Пульс має бути цілим додатним числом")
        self._pulse = value

    def load(self) -> float:
        """Умовна формула для інших видів: хвилини × пульс / 100."""
        return self.duration * self.pulse / 100

    def __str__(self) -> str:
        """Повертає читабельне подання."""
        return f"{self.date.isoformat()} | {self.kind} | {self.duration} хв"

    def __repr__(self) -> str:
        """Повертає діагностичне подання всіх полів."""
        return (
            f"{type(self).__name__}(date={self.date!r}, kind={self.kind!r}, "
            f"duration={self.duration!r}, distance={self.distance!r}, pulse={self.pulse!r})"
        )

    def __eq__(self, other: object) -> bool:
        """Порівнює повний стан об'єктів одного конкретного класу."""
        if not isinstance(other, Training):
            return NotImplemented
        return type(self) is type(other) and self.__dict__ == other.__dict__


class Running(Training):
    """Бігове тренування з навантаженням за пульсом."""

    def load(self) -> float:
        """Умовне навантаження: хвилини × пульс / 100."""
        return self.duration * self.pulse / 100


class Cycling(Training):
    """Велосипедне тренування з навантаженням за дистанцією."""

    def load(self) -> float:
        """Умовне навантаження: дистанція × 5."""
        return self.distance * 5


@dataclass(frozen=True)
class TrainingSnapshot:
    """Незмінний знімок найдовшого тренування."""

    date: Date
    kind: str
    duration: int


@dataclass(frozen=True)
class Summary:
    """Незмінні підсумки; вкладені значення теж незмінні."""

    count: int
    selected_count: int
    kinds: tuple[str, ...]
    totals_by_kind: tuple[tuple[str, float], ...]
    average_pulse: float | None
    longest: TrainingSnapshot | None
    loads_by_kind: tuple[tuple[str, float], ...]
