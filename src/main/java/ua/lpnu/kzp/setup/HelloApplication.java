package ua.lpnu.kzp.setup;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Консольна програма для обробки спортивних тренувань. */
public final class HelloApplication {
    private HelloApplication() {
    }

    /**
     * Запускає попередній режим роботи програми без зміни параметрів CLI.
     *
     * @param args аргументи командного рядка
     */
    public static void main(String[] args) {
        try {
            ProgramArguments arguments = ArgumentParser.parse(args);
            if (arguments.isHelp()) {
                printHelp();
                return;
            }
            if (arguments.isVersion()) {
                System.out.printf("maven-actions-hello %s%n", getVersion());
                return;
            }
            TrainingController.run(arguments);
        } catch (IllegalArgumentException e) {
            System.out.printf("Помилка параметрів: %s%n", e.getMessage());
        } catch (IOException e) {
            System.out.printf("Помилка роботи з файлом: %s%n", e.getMessage());
        }
    }

    /**
     * Формує старий звіт, використовуючи Stream API для числових агрегатів.
     * Цикл збережено лише для індивідуальних повідомлень про хибні CSV-рядки.
     *
     * @param lines рядки п'ятиколонкового CSV
     * @return текст звіту попередніх лабораторних без зміни формату
     */
    static String buildReport(List<String> lines) {
        List<Training> validTrainings = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            try {
                validTrainings.add(Training.fromCsv(lines.get(i)));
            } catch (IllegalArgumentException e) {
                System.out.printf("Рядок %d пропущено: %s%n", i + 1, e.getMessage());
            }
        }

        int totalMinutes = validTrainings.stream()
                .mapToInt(Training::getMinutes)
                .sum();
        double totalDistance = validTrainings.stream()
                .mapToDouble(Training::getDistanceKm)
                .sum();
        int maximumCalories = validTrainings.stream()
                .mapToInt(Training::getCalories)
                .max()
                .orElse(0);

        return formatReport(validTrainings.size(), totalMinutes,
                totalDistance, maximumCalories);
    }

    /**
     * Формує незмінний текстовий контракт попередніх лабораторних.
     *
     * @param validCount кількість правильних записів
     * @param totalMinutes час у хвилинах
     * @param totalDistance дистанція в кілометрах
     * @param maxCalories максимум калорій
     * @return готовий текст звіту
     */
    static String formatReport(int validCount, int totalMinutes,
                               double totalDistance, int maxCalories) {
        return String.format(Locale.ROOT,
                "Звіт про спортивні тренування%n"
                + "Коректних записів: %d%n"
                + "Сумарний час: %d хв%n"
                + "Сумарна дистанція: %.2f км%n"
                + "Максимальна витрата калорій: %d%n",
                validCount, totalMinutes, totalDistance, maxCalories);
    }

    /** Отримує версію з маніфесту зібраного JAR, без константи в коді. */
    private static String getVersion() {
        String version = HelloApplication.class.getPackage().getImplementationVersion();
        return version == null || version.isBlank() ? "development" : version;
    }

    private static void printHelp() {
        System.out.println("Використання:");
        System.out.println("  --help                 показати довідку");
        System.out.println("  --version              показати версію");
        System.out.println("  --input <файл>         вказати вхідний CSV-файл");
        System.out.println("  --output <файл>        вказати файл для звіту");
    }
}
