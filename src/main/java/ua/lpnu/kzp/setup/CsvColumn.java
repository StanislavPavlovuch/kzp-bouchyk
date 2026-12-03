package ua.lpnu.kzp.setup;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Назва CSV-стовпця для рефлексивного експорту поля. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface CsvColumn {
    /**
     * Повертає людинозрозумілий CSV-заголовок.
     *
     * @return назва колонки
     */
    String value();
}
