package ua.lpnu.kzp.setup;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Предметний імпортер TrainingRecord; універсальний CsvExporter залишається незалежним. */
public final class TrainingCsvStorage {
    private TrainingCsvStorage() {
    }

    /**
     * Читає UTF-8 CSV, перевіряє заголовок і відновлює записи у вихідному порядку.
     * Порожній фізичний файл та файл лише з коректним заголовком повертають List.of().
     *
     * @param path шлях до файла
     * @return незмінний список відновлених тренувань
     * @throws DataStorageException коли файл або документ CSV пошкоджений
     */
    public static List<TrainingRecord> read(Path path) throws DataStorageException {
        Objects.requireNonNull(path, "Шлях не може бути null");
        final String text;
        try {
            text = Files.readString(path, StandardCharsets.UTF_8);
        } catch (IOException | SecurityException exception) {
            throw new DataStorageException("Не вдалося прочитати CSV: " + path, exception);
        }
        List<List<String>> rows = CsvParser.parseDocument(text);
        if (rows.isEmpty()) {
            return List.of();
        }
        List<String> header = CsvParser.parseRecord(CsvExporter.header(TrainingRecord.class));
        if (!rows.get(0).equals(header)) {
            throw new DataStorageException("Некоректний заголовок CSV TrainingRecord: "
                    + rows.get(0));
        }
        List<TrainingRecord> restored = new ArrayList<>();
        for (int i = 1; i < rows.size(); i++) {
            try {
                restored.add(TrainingRecord.fromFields(rows.get(i)));
            } catch (DataStorageException exception) {
                throw new DataStorageException("CSV-запис №" + (i + 1) + ": "
                        + exception.getMessage(), exception);
            }
        }
        return List.copyOf(restored);
    }
}
