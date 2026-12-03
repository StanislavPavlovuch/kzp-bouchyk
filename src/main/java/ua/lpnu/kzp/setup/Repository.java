package ua.lpnu.kzp.setup;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Типобезпечне сховище з незмінними знімками без raw types.
 *
 * @param <T> тип об'єктів у сховищі
 */
public final class Repository<T> {
    private final List<T> items = new ArrayList<>();

    /** Створює порожнє типобезпечне сховище. */
    public Repository() {
    }

    /**
     * Додає непорожній запис.
     *
     * @param item запис типу T
     */
    public void add(T item) {
        items.add(Objects.requireNonNull(item, "Запис не може бути null"));
    }

    /**
     * Повертає незмінний знімок в порядку додавання.
     *
     * @return копія записів; подальші add її не змінюють
     */
    public List<T> all() {
        return List.copyOf(items);
    }

    /**
     * Шукає за предикатом без зміни колекції.
     *
     * @param condition умова пошуку, яка може приймати T або його супертип
     * @return незмінний список знайдених записів
     */
    public List<T> find(Predicate<? super T> condition) {
        Objects.requireNonNull(condition, "Предикат не може бути null");
        return items.stream().filter(condition).toList();
    }
}
