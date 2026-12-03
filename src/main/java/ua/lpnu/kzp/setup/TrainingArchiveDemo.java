package ua.lpnu.kzp.setup;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Демонструє Repository, анотації, рефлексію та CSV round-trip для ЛР №5. */
public final class TrainingArchiveDemo {
    private TrainingArchiveDemo() {
    }

    /**
     * Запускає експорт та імпорт CSV. Не змінює data/input.csv або старі звіти.
     *
     * @param args необов'язковий шлях до вихідного CSV (типово target/data/training-records.csv)
     * @throws DataStorageException якщо запис або читання зазнали помилки
     */
    public static void main(String[] args) throws DataStorageException {
        if (args.length > 1) {
            throw new IllegalArgumentException("Використання: TrainingArchiveDemo [шлях.csv]");
        }
        Path path = args.length == 1 ? Path.of(args[0])
                : Path.of("target", "data", "training-records.csv");
        Repository<TrainingRecord> repository = new Repository<>();
        for (TrainingRecord item : sampleRecords()) {
            repository.add(item);
        }
        List<TrainingRecord> original = repository.all();
        CsvExporter.write(path, TrainingRecord.class, original);
        List<TrainingRecord> restored = TrainingCsvStorage.read(path);
        boolean equal = original.equals(restored);
        System.out.println("ЛР №5 — параметризоване сховище та CSV, варіант 2");
        System.out.println("Файл: " + path);
        System.out.println("Заголовок: " + CsvExporter.header(TrainingRecord.class));
        System.out.println("Записів: " + original.size());
        System.out.println("Знайдено за предикатом (duration >= 45): "
                + repository.find(item -> item.durationMinutes() >= 45).size());
        System.out.println("Відновлено записів: " + restored.size());
        System.out.println("Round-trip equals: " + equal);
        System.out.println("Ключ відновлення: date + kind");
        System.out.println("Екрановане поле:");
        System.out.println(CsvExporter.escape("Біг, \"інтервали\"\nранковий"));
        if (!equal) {
            throw new DataStorageException("Round-trip не зберіг початкові значення");
        }
    }

    /**
     * Готує контрольні записи на основі зразків ЛР №4 із новим пульсом та multiline.
     *
     * @return дев'ять валідних записів для експорту й round-trip
     */
    public static List<TrainingRecord> sampleRecords() {
        List<TrainingRecord> data = new ArrayList<>();
        for (Training item : TrainingStreamDemo.sampleTrainings()) {
            // Всі записи демонстрації ЛР4 мають явно заданий навчальний пульс.
            data.add(new TrainingRecord(LocalDate.parse(item.getDate()), item.getKind(),
                    item.getMinutes(), item.getDistanceKm(), item.getPulse().orElseThrow()));
        }
        data.add(new TrainingRecord(LocalDate.of(2026, 9, 20),
                "Біг, \"інтервали\"\nранковий", 47, 6.4, 142));
        return List.copyOf(data);
    }
}
