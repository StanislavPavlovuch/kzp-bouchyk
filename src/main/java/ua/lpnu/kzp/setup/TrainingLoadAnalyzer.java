package ua.lpnu.kzp.setup;

import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

/** Обробляє різні підтипи Training за допомогою поліморфізму та Stream API. */
public final class TrainingLoadAnalyzer {
    private TrainingLoadAnalyzer() {
    }

    /** Незмінний підсумок навантаження. */
    public record LoadSummary(int count, double totalLoad, double maximumLoad) {
        /** Перевіряє коректність значень. */
        public LoadSummary {
            if (count < 0 || totalLoad < 0 || maximumLoad < 0
                    || !Double.isFinite(totalLoad) || !Double.isFinite(maximumLoad)) {
                throw new IllegalArgumentException("Некоректні значення підсумку.");
            }
        }
    }

    /**
     * Обчислює суму і максимум навантаження за допомогою числового Stream.
     * Збережено результат і контракт ЛР № 3; порожній список дає 0/0/0.
     *
     * @param trainings тренування різних конкретних класів
     * @return статистика навантаження
     */
    public static LoadSummary summarize(List<? extends Training> trainings) {
        Objects.requireNonNull(trainings, "Список не може бути null");
        DoubleSummaryStatistics stats = trainings.stream()
                .mapToDouble(Training::calculateLoad)
                .summaryStatistics();
        double maximum = stats.getCount() == 0 ? 0.0 : stats.getMax();
        return new LoadSummary(trainings.size(), stats.getSum(), maximum);
    }

    /**
     * Формує детальний текстовий результат поліморфної обробки через map/joining.
     *
     * @param trainings список тренувань
     * @return попередній рядковий формат ЛР № 3
     */
    public static String detail(List<? extends Training> trainings) {
        Objects.requireNonNull(trainings, "Список не може бути null");
        return trainings.stream()
                .map(training -> String.format(Locale.ROOT,
                        "%s | %s | %s | навантаження: %.2f%n",
                        training.getDate(), training.getKind(),
                        training.getTrainingKind().label(), training.calculateLoad()))
                .collect(Collectors.joining());
    }
}
