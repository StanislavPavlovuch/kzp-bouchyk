package ua.lpnu.kzp.setup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Типи, рівність і предметні помилки варіанта 2. */
class TrainingRecordLab05Test {
    private final LocalDate date = LocalDate.of(2026, 9, 10);

    @Test
    void validRecordExposesTypedFields() {
        TrainingRecord record = new TrainingRecord(date, "Біг", 45, 8.5, 142);
        assertEquals(date, record.date());
        assertEquals("Біг", record.kind());
        assertEquals(45, record.durationMinutes());
        assertEquals(8.5, record.distanceKm(), 0.0001);
        assertEquals(142, record.pulse());
    }

    @Test
    void equalityAndHashCodeUseAllFields() {
        TrainingRecord first = new TrainingRecord(date, "Біг", 45, 8.5, 142);
        TrainingRecord copy = new TrainingRecord(date, "Біг", 45, 8.5, 142);
        assertEquals(first, copy);
        assertEquals(first.hashCode(), copy.hashCode());
        assertNotEquals(first, new TrainingRecord(date, "Біг", 45, 8.5, 143));
        assertNotEquals(first, "не тренування");
    }

    @Test
    void rejectsMissingDateOrKind() {
        assertThrows(NullPointerException.class,
                () -> new TrainingRecord(null, "Біг", 45, 8.5, 130));
        assertThrows(IllegalArgumentException.class,
                () -> new TrainingRecord(date, " ", 45, 8.5, 130));
    }

    @Test
    void rejectsInvalidNumericFields() {
        assertThrows(IllegalArgumentException.class,
                () -> new TrainingRecord(date, "Біг", -1, 8.5, 130));
        assertThrows(IllegalArgumentException.class,
                () -> new TrainingRecord(date, "Біг", 45, -0.1, 130));
        assertThrows(IllegalArgumentException.class,
                () -> new TrainingRecord(date, "Біг", 45, Double.NaN, 130));
        assertThrows(IllegalArgumentException.class,
                () -> new TrainingRecord(date, "Біг", 45, Double.POSITIVE_INFINITY, 130));
        assertThrows(IllegalArgumentException.class,
                () -> new TrainingRecord(date, "Біг", 45, 8.5, 0));
    }

    @Test
    void acceptsBoundaryZeroDurationAndDistance() {
        TrainingRecord item = new TrainingRecord(date, "Йога", 0, 0.0, 90);
        assertEquals(0, item.durationMinutes());
        assertEquals(0.0, item.distanceKm(), 0.0001);
    }

    @Test
    void fromFieldsRejectsWrongFieldCount() {
        assertThrows(DataStorageException.class,
                () -> TrainingRecord.fromFields(List.of("2026-09-10", "8.5", "45")));
    }

    @Test
    void fromFieldsKeepsNumberFormatCause() {
        DataStorageException problem = assertThrows(DataStorageException.class,
                () -> TrainingRecord.fromFields(List.of("2026-09-10", "error", "45", "Біг", "140")));
        assertNotNull(problem.getCause());
        assertTrue(problem.getCause() instanceof NumberFormatException);
    }

    @Test
    void fromFieldsRejectsMalformedDateWithCause() {
        DataStorageException problem = assertThrows(DataStorageException.class,
                () -> TrainingRecord.fromFields(List.of("2026-45-89", "3.0", "45", "Біг", "140")));
        assertNotNull(problem.getCause());
    }

    @Test
    void fromCsvHandlesQuotedNameWithLineBreak() throws Exception {
        TrainingRecord restored = TrainingRecord.fromCsv(
                "2026-09-10,8.5,45,\"Біг, \"\"інтервали\"\"\nранковий\",142");
        assertEquals("Біг, \"інтервали\"\nранковий", restored.kind());
    }
}
