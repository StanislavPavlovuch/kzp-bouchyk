package ua.lpnu.kzp.setup;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * П'ять незалежних Stream API-запитів та Optional-пошук до поліморфної моделі.
 * Методи не змінюють джерело і не перевіряють конкретний підтип.
 */
public final class TrainingStreamQueries {
    private TrainingStreamQueries() {
    }

    /**
     * Відбирає тренування від 45 хвилин включно.
     *
     * @param trainings список тренувань
     * @return новий незмінний список
     */
    public static List<Training> lastingAtLeast45Minutes(List<? extends Training> trainings) {
        return requireList(trainings).stream()
                .filter(training -> training.getMinutes() >= 45)
                .map(training -> (Training) training)
                .toList();
    }

    /**
     * Повертає дистанції в порядку джерела, включно з дублями.
     *
     * @param trainings список тренувань
     * @return список дистанцій, км
     */
    public static List<Double> distances(List<? extends Training> trainings) {
        return requireList(trainings).stream()
                .map(Training::getDistanceKm)
                .toList();
    }

    /**
     * Групує сумарну дистанцію за видом спорту з CSV-поля kind.
     * Назва виду НЕ підмінюється категорією місця проведення TrainingKind.
     *
     * @param trainings поліморфна колекція
     * @return відсортована за назвою виду карта сум дистанцій
     */
    public static Map<String, Double> distanceByActivity(List<? extends Training> trainings) {
        return requireList(trainings).stream()
                .collect(Collectors.groupingBy(
                        Training::getKind,
                        TreeMap::new,
                        Collectors.summingDouble(Training::getDistanceKm)));
    }

    /**
     * Статистика лише фактично заданих вимірів пульсу, у ударах за хвилину.
     * Старий CSV не має такого поля: невідомі виміри пропускаються, а не
     * замінюються калоріями або нулем. Для порожнього входу count=0 і sum=0.
     *
     * @param trainings поліморфна колекція
     * @return count, sum, min, max і average пульсу
     */
    public static IntSummaryStatistics pulseStatistics(List<? extends Training> trainings) {
        return requireList(trainings).stream()
                .filter(training -> training.getPulse().isPresent())
                .collect(Collectors.summarizingInt(
                        training -> training.getPulse().getAsInt()));
    }

    /**
     * Повертає перші N тренувань: дистанція за спаданням, дата за зростанням.
     * Для рівності обох ключів використовується стабільний вихідний порядок.
     * Дати мають бути у форматі ISO yyyy-MM-dd.
     *
     * @param trainings поліморфна колекція
     * @param n розмір топу, n >= 0
     * @return новий незмінний список
     */
    public static List<Training> topByDistanceAndDate(
            List<? extends Training> trainings, int n) {
        requireList(trainings);
        if (n < 0) {
            throw new IllegalArgumentException("N не може бути від'ємним");
        }
        Comparator<Training> comparator = Comparator
                .comparingDouble(Training::getDistanceKm)
                .reversed()
                .thenComparing(training -> LocalDate.parse(training.getDate()));
        return trainings.stream()
                .map(training -> (Training) training)
                .sorted(comparator)
                .limit(n)
                .toList();
    }

    /**
     * Знаходить перший запис із заданою датою; для повторного ключа порядок
     * джерела зберігається, а для відсутнього запису — Optional.empty().
     *
     * @param trainings поліморфна колекція
     * @param date дата пошуку
     * @return перший знайдений запис або порожній Optional
     */
    public static Optional<Training> findFirstByDate(
            List<? extends Training> trainings, LocalDate date) {
        requireList(trainings);
        Objects.requireNonNull(date, "Дата не може бути null");
        return trainings.stream()
                .filter(training -> date.equals(LocalDate.parse(training.getDate())))
                .map(training -> (Training) training)
                .findFirst();
    }

    /**
     * Додатковий запит distinct використовує equals/hashCode з ЛР № 3.
     *
     * @param trainings список тренувань
     * @return новий список без логічних дублікатів
     */
    public static List<Training> distinctTrainings(List<? extends Training> trainings) {
        return requireList(trainings).stream()
                .distinct()
                .map(training -> (Training) training)
                .toList();
    }

    private static List<? extends Training> requireList(List<? extends Training> trainings) {
        return Objects.requireNonNull(trainings, "Список не може бути null");
    }
}
