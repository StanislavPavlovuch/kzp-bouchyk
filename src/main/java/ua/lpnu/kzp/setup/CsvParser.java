package ua.lpnu.kzp.setup;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Документний CSV-парсер із підтримкою лапок, ком, CRLF/LF і multiline-полів.
 * На відміну від split(","), не плутає символ даних із роздільником.
 */
public final class CsvParser {
    private enum State { START, PLAIN, QUOTED, AFTER_QUOTE }

    private CsvParser() {
    }

    /**
     * Читає повний CSV-документ (не фізичні рядки). Порожній документ дає порожній список.
     *
     * @param text вміст CSV у вигляді Unicode-тексту
     * @return незмінна колекція записів зі збереженим порядком
     * @throws DataStorageException якщо лапки або роздільники пошкоджені
     */
    public static List<List<String>> parseDocument(String text) throws DataStorageException {
        Objects.requireNonNull(text, "Текст CSV не може бути null");
        if (text.isEmpty()) {
            return List.of();
        }
        List<List<String>> rows = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder cell = new StringBuilder();
        State state = State.START;
        for (int index = 0; index < text.length(); index++) {
            char c = text.charAt(index);
            if (index == 0 && c == '\ufeff') {
                continue; // Опційний UTF-8 BOM від сторонньої програми.
            }
            if (state == State.QUOTED) {
                if (c == '"') {
                    if (index + 1 < text.length() && text.charAt(index + 1) == '"') {
                        cell.append('"');
                        index++;
                    } else {
                        state = State.AFTER_QUOTE;
                    }
                } else {
                    cell.append(c); // У лапках навіть CR/LF є частиною значення.
                }
                continue;
            }
            if (c == ',') {
                row.add(cell.toString());
                cell.setLength(0);
                state = State.START;
                continue;
            }
            if (c == '\r' || c == '\n') {
                row.add(cell.toString());
                rows.add(List.copyOf(row));
                row = new ArrayList<>();
                cell.setLength(0);
                state = State.START;
                if (c == '\r' && index + 1 < text.length()
                        && text.charAt(index + 1) == '\n') {
                    index++;
                }
                continue;
            }
            if (state == State.AFTER_QUOTE) {
                throw new DataStorageException("Неочікуваний символ після CSV-лапок на позиції "
                        + (index + 1));
            }
            if (c == '"') {
                if (state == State.START && cell.length() == 0) {
                    state = State.QUOTED;
                } else {
                    throw new DataStorageException("Некоректні CSV-лапки на позиції "
                            + (index + 1));
                }
            } else {
                cell.append(c);
                state = State.PLAIN;
            }
        }
        if (state == State.QUOTED) {
            throw new DataStorageException("Незакриті CSV-лапки");
        }
        if (!row.isEmpty() || cell.length() > 0 || state != State.START) {
            row.add(cell.toString());
            rows.add(List.copyOf(row));
        }
        return List.copyOf(rows);
    }

    /**
     * Розбирає рівно один логічний CSV-запис.
     *
     * @param text один CSV-запис
     * @return його поля
     * @throws DataStorageException якщо запис відсутній, пошкоджений або записів більше одного
     */
    public static List<String> parseRecord(String text) throws DataStorageException {
        List<List<String>> rows = parseDocument(text);
        if (rows.size() != 1) {
            throw new DataStorageException("Очікувався рівно один CSV-запис");
        }
        return rows.get(0);
    }
}
