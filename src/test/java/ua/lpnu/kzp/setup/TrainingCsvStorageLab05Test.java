package ua.lpnu.kzp.setup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Повний експорт та імпорт даних TrainingRecord. */
class TrainingCsvStorageLab05Test {
    @TempDir Path tempDir;

    @Test
    void sampleRoundTripRetainsAllNineRecordsAndOrder() throws Exception {
        Path file = tempDir.resolve("training.csv");
        List<TrainingRecord> original = TrainingArchiveDemo.sampleRecords();
        CsvExporter.write(file, TrainingRecord.class, original);
        assertEquals(original, TrainingCsvStorage.read(file));
        assertEquals(9, TrainingCsvStorage.read(file).size());
    }

    @Test
    void sampleContainsCommaQuotesAndMultiline() throws Exception {
        Path file = tempDir.resolve("multiline.csv");
        CsvExporter.write(file, TrainingRecord.class, TrainingArchiveDemo.sampleRecords());
        String content = Files.readString(file, StandardCharsets.UTF_8);
        assertTrue(content.contains("\"Біг, \"\"інтервали\"\"\nранковий\""));
        assertEquals("Біг, \"інтервали\"\nранковий",
                TrainingCsvStorage.read(file).get(8).kind());
    }

    @Test
    void exportedDocumentWorksWithBothLfAndCrlf() throws Exception {
        List<TrainingRecord> list = TrainingArchiveDemo.sampleRecords();
        String original = CsvExporter.toDocument(TrainingRecord.class, list);
        for (String text : List.of(original, original.replace("\r\n", "\n"),
                original.replace("\r\n", "\r"))) {
            Path file = tempDir.resolve("os.csv");
            Files.writeString(file, text, StandardCharsets.UTF_8);
            assertEquals(list, TrainingCsvStorage.read(file));
        }
    }

    @Test
    void emptyDocumentAndHeaderOnlyAreBothAccepted() throws Exception {
        Path empty = tempDir.resolve("empty.csv");
        Files.writeString(empty, "", StandardCharsets.UTF_8);
        assertTrue(TrainingCsvStorage.read(empty).isEmpty());
        CsvExporter.write(empty, TrainingRecord.class, List.of());
        assertTrue(TrainingCsvStorage.read(empty).isEmpty());
    }

    @Test
    void wrongHeaderIsRejected() throws Exception {
        Path file = tempDir.resolve("wrong-header.csv");
        Files.writeString(file, "date,kind,duration,distance,pulse\n", StandardCharsets.UTF_8);
        assertThrows(DataStorageException.class, () -> TrainingCsvStorage.read(file));
    }

    @Test
    void wrongFieldCountHasLogicalRowContext() throws Exception {
        Path file = tempDir.resolve("short.csv");
        Files.writeString(file, CsvExporter.header(TrainingRecord.class)
                + "\r\n2026-09-10,8.5,45,Біг\r\n", StandardCharsets.UTF_8);
        DataStorageException error = assertThrows(DataStorageException.class,
                () -> TrainingCsvStorage.read(file));
        assertTrue(error.getMessage().contains("№2"));
        assertNotNull(error.getCause());
    }

    @Test
    void badNumberRetainsCauseChain() throws Exception {
        Path file = tempDir.resolve("bad-number.csv");
        Files.writeString(file, CsvExporter.header(TrainingRecord.class)
                + "\r\n2026-09-10,8.5,not-int,Біг,142\r\n", StandardCharsets.UTF_8);
        DataStorageException error = assertThrows(DataStorageException.class,
                () -> TrainingCsvStorage.read(file));
        assertNotNull(error.getCause());
        assertInstanceOf(NumberFormatException.class, error.getCause().getCause());
    }

    @Test
    void brokenQuotesAreRejected() throws Exception {
        Path file = tempDir.resolve("bad-quote.csv");
        Files.writeString(file, CsvExporter.header(TrainingRecord.class)
                + "\r\n2026-09-10,8.5,45,\"Біг,142\r\n", StandardCharsets.UTF_8);
        assertThrows(DataStorageException.class, () -> TrainingCsvStorage.read(file));
    }

    @Test
    void missingFilePreservesIOException() {
        Path file = tempDir.resolve("missing.csv");
        DataStorageException error = assertThrows(DataStorageException.class,
                () -> TrainingCsvStorage.read(file));
        assertInstanceOf(IOException.class, error.getCause());
    }

    @Test
    void importedListIsImmutable() throws Exception {
        Path file = tempDir.resolve("records.csv");
        CsvExporter.write(file, TrainingRecord.class, TrainingArchiveDemo.sampleRecords());
        List<TrainingRecord> restored = TrainingCsvStorage.read(file);
        assertThrows(UnsupportedOperationException.class, restored::clear);
    }

    @Test
    void oldLab04DataAndStatisticsRemainUnchanged() {
        assertEquals(8, TrainingStreamDemo.sampleTrainings().size());
        TrainingLoadAnalyzer.LoadSummary summary = TrainingLoadAnalyzer.summarize(List.of(
                Training.fromCsv("2026-09-10;Біг;45;8.5;620"),
                Training.fromCsv("2026-09-12;Велосипед;60;21.4;540"),
                Training.fromCsv("2026-09-15;Плавання;50;2.1;430")));
        assertEquals(623.0, summary.totalLoad(), 0.0001);
        assertEquals(328.0, summary.maximumLoad(), 0.0001);
    }

    @Test
    void demoEntrypointWritesExpectedCsv() throws Exception {
        Path file = tempDir.resolve("demo.csv");
        TrainingArchiveDemo.main(new String[] {file.toString()});
        assertEquals(9, TrainingCsvStorage.read(file).size());
    }
}
