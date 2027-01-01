package dev.vantage.module.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class PopCounterTest {
    private static final UUID A = new UUID(0, 1), B = new UUID(0, 2), C = new UUID(0, 3);
    private final PopCounter counter = new PopCounter();

    @Test
    void countsEachPlayerSeparately() {
        assertEquals(1, counter.pop(A, "a", 10));
        assertEquals(2, counter.pop(A, "a", 20));
        assertEquals(1, counter.pop(B, "b", 30));
        assertEquals(2, counter.pops(A));
        assertEquals(0, counter.pops(C));
    }

    @Test
    void deathStartsAtZeroAgain() {
        counter.pop(A, "a", 10);
        counter.pop(B, "b", 10);
        counter.died(A);
        counter.died(C); // never popped: nothing happens
        assertEquals(0, counter.pops(A));
        assertEquals(1, counter.pops(B));
        assertEquals(1, counter.pop(A, "a", 20));
    }

    @Test
    void forgetsAfterTheLastPopNotTheFirst() {
        counter.pop(A, "a", 0);
        counter.pop(A, "a", 900);
        counter.pop(B, "b", 0);
        counter.forget(1000, 500);
        assertEquals(2, counter.pops(A));
        assertEquals(0, counter.pops(B));
    }

    @Test
    void latestPopComesFirstAndTheListIsCut() {
        counter.pop(A, "a", 10);
        counter.pop(B, "b", 20);
        counter.pop(C, "c", 30);
        counter.pop(A, "a", 40);
        assertEquals(List.of("a", "c"), counter.latest(2).stream().map(PopCounter.Entry::name).toList());
        assertEquals(3, counter.latest(9).size());
    }
}
