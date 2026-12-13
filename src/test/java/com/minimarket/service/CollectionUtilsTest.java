package com.minimarket.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class CollectionUtilsTest {

    @Test
    void filterKeepsEvenNumbersInOrder() {
        assertEquals(List.of(2, 4), CollectionUtils.filter(List.of(1, 2, 3, 4), n -> n % 2 == 0));
    }

    @Test
    void filterReturnsEmptyListWhenNothingMatches() {
        assertTrue(CollectionUtils.filter(List.of("F01", "C01"), s -> s.startsWith("E")).isEmpty());
    }

    @Test
    void filterDoesNotChangeSourceList() {
        List<Integer> source = List.of(1, 2, 3, 4);

        CollectionUtils.filter(source, n -> n > 2).clear();

        assertEquals(List.of(1, 2, 3, 4), source);
    }
}
