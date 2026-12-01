package ua.lpnu.kzp.setup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

/** Нові регресійні та граничні JUnit-тести Stream API для ЛР № 4. */
class TrainingStreamQueriesTest {
    private final List<Training> sample = TrainingStreamDemo.sampleTrainings();

    @Test
    void filtersAtLeast45MinutesIncludingBoundary() {
        List<Training> actual = TrainingStreamQueries.lastingAtLeast45Minutes(sample);
        assertEquals(7, actual.size());
        assertTrue(actual.stream().allMatch(t -> t.getMinutes() >= 45));
        assertEquals("Біг", actual.get(0).getKind());
    }

    @Test
    void excludes44Minutes() {
        List<Training> actual = TrainingStreamQueries.lastingAtLeast45Minutes(List.of(
                new IndoorTraining("2026-09-01", "Йога", 44, 0, 120, 95),
                new IndoorTraining("2026-09-02", "Йога", 45, 0, 130, 99)));
        assertEquals(1, actual.size());
        assertEquals("2026-09-02", actual.get(0).getDate());
    }

    @Test
    void mapsDistancesWithoutLosingOrderOrDuplicates() {
        assertEquals(List.of(8.5, 21.4, 2.1, 0.0, 8.5, 0.0, 3.5, 18.0),
                TrainingStreamQueries.distances(sample));
    }

    @Test
    void groupsDistancesByRealSportKind() {
        Map<String, Double> grouped = TrainingStreamQueries.distanceByActivity(sample);
        assertEquals(6, grouped.size());
        assertEquals(17.0, grouped.get("Біг"), 0.0001);
        assertEquals(39.4, grouped.get("Велосипед"), 0.0001);
        assertEquals(2.1, grouped.get("Плавання"), 0.0001);
        assertEquals(3.5, grouped.get("Ходьба"), 0.0001);
    }

    @Test
    void groupedValuesAreNotByLocationCategory() {
        assertTrue(TrainingStreamQueries.distanceByActivity(sample).containsKey("Біг"));
        assertFalse(TrainingStreamQueries.distanceByActivity(sample).containsKey("OUTDOOR"));
    }

    @Test
    void summarizesMeasuredPulse() {
        IntSummaryStatistics stats = TrainingStreamQueries.pulseStatistics(sample);
        assertEquals(8L, stats.getCount());
        assertEquals(1068L, stats.getSum());
        assertEquals(92, stats.getMin());
        assertEquals(165, stats.getMax());
        assertEquals(133.5, stats.getAverage(), 0.0001);
    }

    @Test
    void legacyFiveFieldCsvHasNoInventedPulse() {
        Training legacy = Training.fromCsv("2026-09-10;Біг;45;8.5;620");
        assertTrue(legacy.getPulse().isEmpty());
        assertEquals(0L, TrainingStreamQueries.pulseStatistics(List.of(legacy)).getCount());
    }

    @Test
    void pulseStatsExcludeMissingMeasurements() {
        List<Training> mixed = List.of(sample.get(0),
                Training.fromCsv("2026-09-10;Велосипед;45;5.5;320"));
        IntSummaryStatistics stats = TrainingStreamQueries.pulseStatistics(mixed);
        assertEquals(1L, stats.getCount());
        assertEquals(152, stats.getMax());
    }

    @Test
    void rejectsNonPositivePulse() {
        assertThrows(IllegalArgumentException.class,
                () -> new OutdoorTraining("2026-09-10", "Біг", 30, 2.0, 100, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new IndoorTraining("2026-09-10", "Йога", 30, 0, 100, -1));
    }

    @Test
    void topFiveOrdersDistanceDescendingAndTruncates() {
        List<Training> top = TrainingStreamQueries.topByDistanceAndDate(sample, 5);
        assertEquals(5, top.size());
        assertEquals(List.of(21.4, 18.0, 8.5, 8.5, 3.5),
                top.stream().map(Training::getDistanceKm).toList());
    }

    @Test
    void comparatorUsesDateAscendingOnEqualDistances() {
        List<Training> top = TrainingStreamQueries.topByDistanceAndDate(sample, 5);
        assertEquals("2026-09-08", top.get(2).getDate());
        assertEquals("2026-09-10", top.get(3).getDate());
    }

    @Test
    void topZeroIsEmpty() {
        assertTrue(TrainingStreamQueries.topByDistanceAndDate(sample, 0).isEmpty());
    }

    @Test
    void topLargerThanDataReturnsAll() {
        assertEquals(8, TrainingStreamQueries.topByDistanceAndDate(sample, 100).size());
    }

    @Test
    void topNegativeIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> TrainingStreamQueries.topByDistanceAndDate(sample, -1));
    }

    @Test
    void optionalReturnsFirstMatchingDateInOriginalOrder() {
        Optional<Training> actual = TrainingStreamQueries.findFirstByDate(
                sample, LocalDate.of(2026, 9, 10));
        assertTrue(actual.isPresent());
        assertEquals("Біг", actual.orElseThrow().getKind());
    }

    @Test
    void optionalIsEmptyForMissingDate() {
        assertTrue(TrainingStreamQueries.findFirstByDate(
                sample, LocalDate.of(2027, 1, 1)).isEmpty());
    }

    @Test
    void emptyInputHasCorrectContracts() {
        List<Training> empty = List.of();
        assertTrue(TrainingStreamQueries.lastingAtLeast45Minutes(empty).isEmpty());
        assertTrue(TrainingStreamQueries.distances(empty).isEmpty());
        assertTrue(TrainingStreamQueries.distanceByActivity(empty).isEmpty());
        assertEquals(0L, TrainingStreamQueries.pulseStatistics(empty).getCount());
        assertEquals(0L, TrainingStreamQueries.pulseStatistics(empty).getSum());
        assertTrue(TrainingStreamQueries.topByDistanceAndDate(empty, 5).isEmpty());
        assertTrue(TrainingStreamQueries.findFirstByDate(
                empty, LocalDate.of(2026, 9, 1)).isEmpty());
    }

    @Test
    void distinctUsesPreviousEqualsAndHashCode() {
        Training a = new OutdoorTraining("2026-09-10", "Біг", 45, 8.5, 620);
        Training b = new OutdoorTraining("2026-09-10", "Біг", 45, 8.5, 620);
        assertEquals(1, TrainingStreamQueries.distinctTrainings(List.of(a, b)).size());
    }

    @Test
    void measuredPulseParticipatesInValueEquality() {
        Training a = new OutdoorTraining("2026-09-10", "Біг", 45, 8.5, 620, 152);
        Training b = new OutdoorTraining("2026-09-10", "Біг", 45, 8.5, 620, 153);
        assertNotEquals(a, b);
    }

    @Test
    void queriesDoNotModifyInput() {
        List<Training> modifiable = new ArrayList<>(sample);
        List<Training> before = List.copyOf(modifiable);
        TrainingStreamQueries.lastingAtLeast45Minutes(modifiable);
        TrainingStreamQueries.distances(modifiable);
        TrainingStreamQueries.distanceByActivity(modifiable);
        TrainingStreamQueries.pulseStatistics(modifiable);
        TrainingStreamQueries.topByDistanceAndDate(modifiable, 5);
        TrainingStreamQueries.findFirstByDate(modifiable, LocalDate.of(2026, 9, 10));
        TrainingStreamQueries.distinctTrainings(modifiable);
        assertEquals(before, modifiable);
    }

    @Test
    void refactoredPolymorphicSummaryMatchesLabThree() {
        List<Training> old = List.of(
                Training.fromCsv("2026-09-10;Біг;45;8.5;620"),
                Training.fromCsv("2026-09-12;Велосипед;60;21.4;540"),
                Training.fromCsv("2026-09-15;Плавання;50;2.1;430"));
        assertEquals(623.0, TrainingLoadAnalyzer.summarize(old).totalLoad(), 0.0001);
        assertEquals(328.0, TrainingLoadAnalyzer.summarize(old).maximumLoad(), 0.0001);
        assertEquals(0.0, TrainingLoadAnalyzer.summarize(List.of()).maximumLoad(), 0.0001);
    }

    @Test
    void legacyProgramOutputPreservedByStreamingAggregates() {
        String report = HelloApplication.buildReport(List.of(
                "2026-09-10;Біг;45;8.5;620",
                "2026-09-12;Велосипед;60;21.4;540",
                "2026-09-15;Плавання;50;2.1;430",
                "2026-09-17;Ходьба;-30;3.0;180",
                "2026-09-20;Йога;abc;0.0;200"));
        assertTrue(report.contains("Коректних записів: 3"));
        assertTrue(report.contains("Сумарний час: 155 хв"));
        assertTrue(report.contains("Сумарна дистанція: 32.00 км"));
        assertTrue(report.contains("Максимальна витрата калорій: 620"));
    }

    @Test
    void nullInputsAreRejected() {
        assertThrows(NullPointerException.class,
                () -> TrainingStreamQueries.distances(null));
        assertThrows(NullPointerException.class,
                () -> TrainingStreamQueries.findFirstByDate(sample, null));
    }
}
