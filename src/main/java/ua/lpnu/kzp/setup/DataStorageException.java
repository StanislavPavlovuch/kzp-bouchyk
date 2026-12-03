package ua.lpnu.kzp.setup;

/** Перевірюваний виняток зберігання, імпорту або CSV-експорту. */
public class DataStorageException extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * Створює виняток із зрозумілим описом операції.
     *
     * @param message контекст помилки
     */
    public DataStorageException(String message) {
        super(message);
    }

    /**
     * Зберігає текст операції та початкову технічну причину.
     *
     * @param message контекст помилки
     * @param cause початкова причина (наприклад, IOException)
     */
    public DataStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
