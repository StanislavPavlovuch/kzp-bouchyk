"""Явні помилки читання й обробки навчальних даних."""


class DataError(ValueError):
    """Помилка з номером CSV-рядка та назвою поля, якщо вони відомі."""

    def __init__(
        self, message: str, *, row_number: int | None = None, field: str | None = None
    ) -> None:
        """Будує діагностичний текст, не приховуючи вихідної причини помилки."""
        location = []
        if row_number is not None:
            location.append(f"рядок {row_number}")
        if field is not None:
            location.append(f"поле '{field}'")
        prefix = f"{', '.join(location)}: " if location else ""
        super().__init__(f"{prefix}{message}")
        self.row_number = row_number
        self.field = field
