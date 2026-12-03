package ua.lpnu.kzp.setup;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InaccessibleObjectException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Універсальний CSV-експортер; не знає класів TrainingRecord або інших предметних типів.
 * Заголовки читаються лише з @CsvColumn, порядок визначається Java-іменами полів.
 */
public final class CsvExporter {
    private static final String NEWLINE = "\r\n"; // Однаковий CSV на macOS, Windows та Ubuntu.

    private CsvExporter() {
    }

    /**
     * Повертає CSV-заголовок для довільного типу з анотованими полями.
     *
     * @param type тип з анотованими полями
     * @return заголовок CSV
     * @throws DataStorageException якщо поля неможливо відкрити або анотації відсутні
     */
    public static String header(Class<?> type) throws DataStorageException {
        return annotatedFields(type).stream()
                .map(field -> escape(field.getAnnotation(CsvColumn.class).value()))
                .collect(Collectors.joining(","));
    }

    /**
     * Генерує CSV-текст без звернення до файлової системи.
     *
     * @param <T> тип записів
     * @param type клас експортованих об'єктів (потрібен навіть для порожнього списку)
     * @param records колекція екземплярів T
     * @return повний CSV із заголовком та роздільниками CRLF
     * @throws DataStorageException у випадку помилки рефлексії або значення
     */
    public static <T> String toDocument(Class<T> type, List<? extends T> records)
            throws DataStorageException {
        Objects.requireNonNull(records, "Список записів не може бути null");
        List<Field> fields = annotatedFields(type);
        StringBuilder csv = new StringBuilder(fields.stream()
                .map(field -> escape(field.getAnnotation(CsvColumn.class).value()))
                .collect(Collectors.joining(","))).append(NEWLINE);
        for (T record : records) {
            if (record == null || !type.isInstance(record)) {
                throw new DataStorageException("CSV містить null або запис іншого типу");
            }
            List<String> values = new ArrayList<>();
            for (Field field : fields) {
                try {
                    values.add(escape(field.get(record)));
                } catch (IllegalAccessException | RuntimeException exception) {
                    throw new DataStorageException("Не вдалося прочитати поле "
                            + field.getName(), exception);
                }
            }
            csv.append(String.join(",", values)).append(NEWLINE);
        }
        return csv.toString();
    }

    /**
     * Записує CSV у UTF-8, замінюючи попередній вміст файла (не додаючи старих рядків).
     *
     * @param <T> тип записів
     * @param path шлях до вихідного файла
     * @param type тип записів
     * @param records список записів
     * @throws DataStorageException якщо запис або підготовка даних не вдалися
     */
    public static <T> void write(Path path, Class<T> type, List<? extends T> records)
            throws DataStorageException {
        Objects.requireNonNull(path, "Шлях до CSV не може бути null");
        String content = toDocument(type, records);
        try {
            Path parent = path.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(path, content, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE);
        } catch (IOException | SecurityException exception) {
            throw new DataStorageException("Не вдалося записати CSV: " + path, exception);
        }
    }

    /**
     * Екранує поле для CSV, зберігаючи коми, подвійні лапки та перенесення.
     *
     * @param value значення (null записується як порожнє поле)
     * @return коректне CSV-поле
     */
    public static String escape(Object value) {
        String text = Objects.toString(value, "");
        if (text.contains(",") || text.contains("\"")
                || text.contains("\n") || text.contains("\r")) {
            return "\"" + text.replace("\"", "\"\"") + "\"";
        }
        return text;
    }

    private static List<Field> annotatedFields(Class<?> type) throws DataStorageException {
        Objects.requireNonNull(type, "Клас CSV не може бути null");
        List<Field> fields = new ArrayList<>();
        for (Class<?> current = type; current != null && current != Object.class;
                current = current.getSuperclass()) {
            fields.addAll(Arrays.stream(current.getDeclaredFields())
                    .filter(field -> field.isAnnotationPresent(CsvColumn.class))
                    .toList());
        }
        fields.sort(Comparator.comparing(Field::getName));
        if (fields.isEmpty()) {
            throw new DataStorageException("Клас " + type.getSimpleName()
                    + " не має полів із @CsvColumn");
        }
        Set<String> javaNames = new HashSet<>();
        Set<String> csvNames = new HashSet<>();
        for (Field field : fields) {
            String label = field.getAnnotation(CsvColumn.class).value();
            if (label.isBlank() || !javaNames.add(field.getName()) || !csvNames.add(label)) {
                throw new DataStorageException("Порожня або дубльована назва CSV-поля: "
                        + field.getName());
            }
            try {
                if (!field.trySetAccessible()) {
                    throw new DataStorageException("Доступ до CSV-поля заборонено: "
                            + field.getName());
                }
            } catch (InaccessibleObjectException | SecurityException exception) {
                throw new DataStorageException("Не вдалося відкрити CSV-поле: "
                        + field.getName(), exception);
            }
        }
        return List.copyOf(fields);
    }
}
