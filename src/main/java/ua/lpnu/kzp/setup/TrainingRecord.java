package ua.lpnu.kzp.setup;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;

/**
 * Плоский запис для CSV-архіву ЛР №5, варіант 2 «Спортивні тренування».
 * Не замінює попередній Training з калоріями та п'ятиколонковим CSV ЛР №1–4.
 */
public final class TrainingRecord {
    @CsvColumn("дата")
    private final LocalDate date;

    @CsvColumn("вид")
    private final String kind;

    @CsvColumn("тривалість")
    private final int durationMinutes;

    @CsvColumn("дистанція")
    private final double distanceKm;

    @CsvColumn("пульс")
    private final int pulse;

    /**
     * Створює запис зі строгими інваріантами і незалежним від системної локалі форматом.
     *
     * @param date дата ISO (не null)
     * @param kind назва виду тренування, допускає коми, лапки та перенесення рядка
     * @param durationMinutes тривалість у хвилинах (не від'ємна)
     * @param distanceKm дистанція у кілометрах (скінченна, не від'ємна)
     * @param pulse виміряний пульс, ударів/хв (додатне ціле)
     */
    public TrainingRecord(LocalDate date, String kind, int durationMinutes,
                          double distanceKm, int pulse) {
        this.date = Objects.requireNonNull(date, "Дата не може бути null");
        if (kind == null || kind.isBlank()) {
            throw new IllegalArgumentException("Вид тренування не може бути порожнім");
        }
        if (durationMinutes < 0 || distanceKm < 0.0 || !Double.isFinite(distanceKm)) {
            throw new IllegalArgumentException("Некоректна тривалість або дистанція");
        }
        if (pulse <= 0) {
            throw new IllegalArgumentException("Пульс має бути додатним цілим числом");
        }
        this.kind = kind;
        this.durationMinutes = durationMinutes;
        this.distanceKm = distanceKm;
        this.pulse = pulse;
    }

    /** Повертає дату.
     * @return ISO-дата тренування
     */
    public LocalDate date() {
        return date;
    }

    /** Повертає вид спорту.
     * @return вид тренування зі збереженими роздільниками й пробілами
     */
    public String kind() {
        return kind;
    }

    /** Повертає тривалість.
     * @return тривалість тренування у хвилинах
     */
    public int durationMinutes() {
        return durationMinutes;
    }

    /** Повертає дистанцію.
     * @return дистанція тренування в кілометрах
     */
    public double distanceKm() {
        return distanceKm;
    }

    /** Повертає пульс.
     * @return пульс в ударах за хвилину
     */
    public int pulse() {
        return pulse;
    }

    /**
     * Відновлює один предметний запис у порядку Java-імен полів: date,distanceKm,
     * durationMinutes,kind,pulse. Сам CsvExporter нічого не знає про ці поля.
     *
     * @param fields розібрані CSV-значення без лапок-обгорток
     * @return відновлений TrainingRecord
     * @throws DataStorageException якщо полів не п'ять або значення пошкоджені
     */
    public static TrainingRecord fromFields(List<String> fields) throws DataStorageException {
        if (fields == null || fields.size() != 5) {
            throw new DataStorageException("Очікувалося 5 полів TrainingRecord, отримано "
                    + (fields == null ? "null" : fields.size()));
        }
        try {
            return new TrainingRecord(LocalDate.parse(fields.get(0)), fields.get(3),
                    Integer.parseInt(fields.get(2)), Double.parseDouble(fields.get(1)),
                    Integer.parseInt(fields.get(4)));
        } catch (NumberFormatException | DateTimeParseException exception) {
            throw new DataStorageException("Помилка значення TrainingRecord: дата/число", exception);
        } catch (IllegalArgumentException exception) {
            throw new DataStorageException("Некоректне поле TrainingRecord: "
                    + exception.getMessage(), exception);
        }
    }

    /**
     * Імпортує один CSV-рядок, у тому числі з лапками та multiline-полем.
     *
     * @param line один логічний CSV-запис
     * @return коректний TrainingRecord
     * @throws DataStorageException якщо CSV некоректний
     */
    public static TrainingRecord fromCsv(String line) throws DataStorageException {
        return fromFields(CsvParser.parseRecord(line));
    }

    /**
     * Порівнює всі п'ять полів, включно з точним значенням дробової дистанції.
     * Ключ date+kind використовується для ідентифікації у звіті, а повне порівняння
     * round-trip навмисно суворіше.
     *
     * @param other порівнюваний об'єкт
     * @return true для повної рівності
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TrainingRecord that)) {
            return false;
        }
        return date.equals(that.date) && kind.equals(that.kind)
                && durationMinutes == that.durationMinutes
                && Double.compare(distanceKm, that.distanceKm) == 0 && pulse == that.pulse;
    }

    /** Повертає hashCode, узгоджений із equals. */
    @Override
    public int hashCode() {
        return Objects.hash(date, kind, durationMinutes, distanceKm, pulse);
    }

    /** Повертає діагностичний текст одного запису. */
    @Override
    public String toString() {
        return "TrainingRecord[date=" + date + ",kind=" + kind
                + ",durationMinutes=" + durationMinutes + ",distanceKm=" + distanceKm
                + ",pulse=" + pulse + "]";
    }
}
