package ua.lpnu.kzp.setup;

import java.time.LocalDate;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Демонстрація 5 потокових запитів і Optional-пошуку ЛР № 4.
 * Показники пульсу в цьому навчальному наборі умовні, а не виміряні
 * з реальних осіб і не виводяться з calories. Старий CSV не змінюється.
 */
public final class TrainingStreamDemo {
    private TrainingStreamDemo() {
    }

    /**
     * Запускає аналіз контрольного набору з восьми навчальних тренувань.
     *
     * @param args не використовуються
     */
    public static void main(String[] args) {
        List<Training> samples = sampleTrainings();
        System.out.println("Stream API — лабораторна робота № 4 (варіант 2)");
        System.out.println("Вхідних записів: " + samples.size());

        List<Training> filtered = TrainingStreamQueries.lastingAtLeast45Minutes(samples);
        System.out.println("Тривалість >= 45 хв: " + filtered.size());
        System.out.println("Дистанції (км): " + TrainingStreamQueries.distances(samples));

        Map<String, Double> byKind = TrainingStreamQueries.distanceByActivity(samples);
        System.out.println("Дистанція за видом спорту:");
        byKind.forEach((kind, distance) ->
                System.out.printf(Locale.ROOT, "  %s = %.2f км%n", kind, distance));

        IntSummaryStatistics pulse = TrainingStreamQueries.pulseStatistics(samples);
        System.out.printf(Locale.ROOT,
                "Пульс (навчальні дані): count=%d; sum=%d; min=%d; max=%d; avg=%.2f%n",
                pulse.getCount(), pulse.getSum(), pulse.getMin(), pulse.getMax(),
                pulse.getAverage());

        List<Training> top = TrainingStreamQueries.topByDistanceAndDate(samples, 5);
        System.out.println("Топ-5 (дистанція спаданням, дата зростанням):");
        for (int i = 0; i < top.size(); i++) {
            Training t = top.get(i);
            System.out.printf(Locale.ROOT, "  %d. %s | %s | %.2f км%n",
                    i + 1, t.getDate(), t.getKind(), t.getDistanceKm());
        }

        String found = TrainingStreamQueries.findFirstByDate(
                samples, LocalDate.of(2026, 9, 10))
                .map(Training::getKind)
                .orElse("не знайдено");
        boolean missing = TrainingStreamQueries.findFirstByDate(
                samples, LocalDate.of(2027, 1, 1)).isEmpty();
        System.out.println("Перший запис за 2026-09-10: " + found);
        System.out.println("Пошук 2027-01-01 порожній: " + missing);
        System.out.println("Види без дублікатів: " + samples.stream()
                .map(Training::getKind).distinct().sorted()
                .collect(Collectors.joining(", ")));

        System.out.printf(Locale.ROOT,
                "Регресійний поліморфний підсумок ЛР №3: %.2f у.о.%n",
                TrainingLoadAnalyzer.summarize(List.of(
                        Training.fromCsv("2026-09-10;Біг;45;8.5;620"),
                        Training.fromCsv("2026-09-12;Велосипед;60;21.4;540"),
                        Training.fromCsv("2026-09-15;Плавання;50;2.1;430")))
                        .totalLoad());
    }

    /**
     * Повертає перевірюваний набір із повторами дати, рівними дистанціями,
     * межею 45 хв і не менш ніж шістьма записами.
     *
     * @return вісім тренувань із навчальним пульсом
     */
    public static List<Training> sampleTrainings() {
        return List.of(
                new OutdoorTraining("2026-09-10", "Біг", 45, 8.5, 620, 152),
                new OutdoorTraining("2026-09-12", "Велосипед", 60, 21.4, 540, 136),
                new IndoorTraining("2026-09-15", "Плавання", 50, 2.1, 430, 128),
                new IndoorTraining("2026-09-11", "Йога", 30, 0.0, 120, 92),
                new OutdoorTraining("2026-09-08", "Біг", 55, 8.5, 575, 144),
                new IndoorTraining("2026-09-18", "Силове тренування", 70, 0.0, 360, 165),
                new OutdoorTraining("2026-09-10", "Ходьба", 45, 3.5, 230, 118),
                new OutdoorTraining("2026-09-13", "Велосипед", 65, 18.0, 520, 133));
    }
}
