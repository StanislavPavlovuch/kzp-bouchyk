package ua.lpnu.kzp.setup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Контракт універсального рефлексивного експорту. */
class CsvExporterLab05Test {
    @TempDir Path tempDir;

    private static final class OtherRecord {
        @CsvColumn("Назва") private final String title;
        @CsvColumn("Код") private final String id;
        OtherRecord(String title, String id) {
            this.title = title;
            this.id = id;
        }
    }

    private static class BaseRow {
        @CsvColumn("База") private final String base;
        BaseRow(String base) {
            this.base = base;
        }
    }

    private static final class ChildRow extends BaseRow {
        @CsvColumn("Номер") private final int number;
        ChildRow(String base, int number) {
            super(base);
            this.number = number;
        }
    }

    private static final class NoColumns {
        private final String value = "x";
    }

    private static final class DuplicateColumns {
        @CsvColumn("Дублікат") private final int first = 1;
        @CsvColumn("Дублікат") private final int second = 2;
    }

    @Test
    void annotationRetentionIsRuntimeAndTargetIsField() throws Exception {
        var column = OtherRecord.class.getDeclaredField("title").getAnnotation(CsvColumn.class);
        assertEquals("Назва", column.value());
        assertTrue(CsvColumn.class.isAnnotationPresent(java.lang.annotation.Retention.class));
    }

    @Test
    void headerSortedByJavaNamesNotAnnotationLabels() throws Exception {
        assertEquals("дата,дистанція,тривалість,вид,пульс",
                CsvExporter.header(TrainingRecord.class));
        assertEquals("Код,Назва", CsvExporter.header(OtherRecord.class));
    }

    @Test
    void exporterIsNotTiedToTrainingDomain() throws Exception {
        String csv = CsvExporter.toDocument(OtherRecord.class,
                List.of(new OtherRecord("Зошит, А", "A-1")));
        assertEquals("Код,Назва\r\nA-1,\"Зошит, А\"\r\n", csv);
    }

    @Test
    void supportsInheritedAnnotatedFields() throws Exception {
        assertEquals("База,Номер\r\nкорінь,6\r\n",
                CsvExporter.toDocument(ChildRow.class, List.of(new ChildRow("корінь", 6))));
    }

    @Test
    void escapesCommaQuoteAndMultilineInOneValue() {
        assertEquals("\"Біг, \"\"інтервали\"\"\nранковий\"",
                CsvExporter.escape("Біг, \"інтервали\"\nранковий"));
    }

    @Test
    void noEscapingNeededForSimpleValue() {
        assertEquals("Плавання", CsvExporter.escape("Плавання"));
        assertEquals("", CsvExporter.escape(null));
    }

    @Test
    void writeUsesUtf8AndCrlfAcrossPlatforms() throws Exception {
        Path path = tempDir.resolve("utf8-data.csv");
        CsvExporter.write(path, OtherRecord.class,
                List.of(new OtherRecord("Біг", "A1")));
        byte[] bytes = Files.readAllBytes(path);
        String text = new String(bytes, StandardCharsets.UTF_8);
        assertTrue(text.contains("Біг"));
        assertTrue(text.contains("\r\n"));
        assertFalse(text.contains("\r\r\n"));
    }

    @Test
    void emptyListStillHasHeader() throws Exception {
        assertEquals("дата,дистанція,тривалість,вид,пульс\r\n",
                CsvExporter.toDocument(TrainingRecord.class, List.of()));
    }

    @Test
    void rejectsClassWithoutAnnotatedFields() {
        assertThrows(DataStorageException.class,
                () -> CsvExporter.toDocument(NoColumns.class, List.of(new NoColumns())));
    }

    @Test
    void rejectsDuplicateAnnotationHeaders() {
        assertThrows(DataStorageException.class,
                () -> CsvExporter.header(DuplicateColumns.class));
    }

    @Test
    void wrapsFileErrorWithIOExceptionAsCause() throws Exception {
        Path directory = tempDir.resolve("instead-of-file.csv");
        Files.createDirectory(directory);
        DataStorageException error = assertThrows(DataStorageException.class,
                () -> CsvExporter.write(directory, TrainingRecord.class, List.of()));
        assertInstanceOf(IOException.class, error.getCause());
        assertTrue(error.getMessage().contains("записати CSV"));
    }

    @Test
    void overwriteTruncatesPreviousContent() throws Exception {
        Path path = tempDir.resolve("overwrite.csv");
        CsvExporter.write(path, OtherRecord.class,
                List.of(new OtherRecord("довгий текст", "A"), new OtherRecord("ще", "B")));
        CsvExporter.write(path, OtherRecord.class, List.of(new OtherRecord("x", "C")));
        assertEquals("Код,Назва\r\nC,x\r\n", Files.readString(path, StandardCharsets.UTF_8));
    }
}
