package ua.lpnu.kzp.setup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Тести параметризованого сховища ЛР №5. */
class RepositoryLab05Test {
    @Test
    void repositoryPreservesInsertionOrder() {
        Repository<String> repo = new Repository<>();
        repo.add("Біг");
        repo.add("Плавання");
        repo.add("Біг");
        assertEquals(List.of("Біг", "Плавання", "Біг"), repo.all());
    }

    @Test
    void allReturnsImmutableSnapshotAndDoesNotLeakNewItems() {
        Repository<Integer> repo = new Repository<>();
        repo.add(4);
        List<Integer> snapshot = repo.all();
        repo.add(5);
        assertEquals(List.of(4), snapshot);
        assertEquals(List.of(4, 5), repo.all());
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(7));
    }

    @Test
    void predicateFindsMatchesAndKeepsOrder() {
        Repository<Integer> repo = new Repository<>();
        for (int i : List.of(1, 4, 2, 6, 3)) {
            repo.add(i);
        }
        assertEquals(List.of(4, 6), repo.find(value -> value >= 4));
        assertThrows(UnsupportedOperationException.class, () -> repo.find(x -> true).clear());
    }

    @Test
    void predicateMayAcceptSupertype() {
        Repository<Integer> repo = new Repository<>();
        repo.add(2);
        java.util.function.Predicate<Number> positive = number -> number.intValue() > 0;
        assertEquals(List.of(2), repo.find(positive));
    }

    @Test
    void emptyRepositoryReturnsEmptySnapshots() {
        Repository<String> repo = new Repository<>();
        assertTrue(repo.all().isEmpty());
        assertTrue(repo.find(item -> true).isEmpty());
    }

    @Test
    void rejectsNullItemAndPredicate() {
        Repository<String> repo = new Repository<>();
        assertThrows(NullPointerException.class, () -> repo.add(null));
        assertThrows(NullPointerException.class, () -> repo.find(null));
    }
}
