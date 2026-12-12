package com.kaizenchandra.coding.problem.solution;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(15)
class ConcurrentLruCacheTest {

    @Test
    void evictsLeastRecentlyUsedEntry() {

        var cache =
                new ConcurrentLruCache<Integer, String>(2);

        cache.put(1, "A");
        cache.put(2, "B");

        assertEquals(
                Optional.of("A"),
                cache.get(1));

        cache.put(3, "C");

        assertEquals(
                Optional.empty(),
                cache.get(2));

        assertEquals(
                List.of(3, 1),
                cache.keysMostRecentFirst());
    }

    @Test
    void updatingEntryPromotesItsRecency() {

        var cache =
                new ConcurrentLruCache<Integer, String>(2);

        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(1, "Updated");

        assertEquals(
                List.of(1, 2),
                cache.keysMostRecentFirst());

        cache.put(3, "C");

        assertTrue(cache.get(2).isEmpty());

        assertEquals(
                Optional.of("Updated"),
                cache.get(1));

        assertEquals(2, cache.size());
    }

    @Test
    void removingEntryUpdatesBothStructures() {

        var cache =
                new ConcurrentLruCache<Integer, String>(3);

        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");

        assertEquals(
                Optional.of("B"),
                cache.remove(2));

        assertEquals(
                Optional.empty(),
                cache.remove(2));

        assertEquals(
                List.of(3, 1),
                cache.keysMostRecentFirst());

        assertEquals(2, cache.size());
    }

    @Test
    void supportsSingleEntryCapacity() {

        var cache =
                new ConcurrentLruCache<Integer, String>(1);

        cache.put(1, "A");
        cache.put(2, "B");

        assertTrue(cache.get(1).isEmpty());

        assertEquals(
                Optional.of("B"),
                cache.get(2));

        assertEquals(1, cache.size());
    }

    @Test
    void concurrentOperationsPreserveCapacityAndStructure()
            throws Exception {

        int capacity = 100;
        int workers = 8;
        int iterations = 5_000;

        var cache =
                new ConcurrentLruCache<Integer, Integer>(
                        capacity);

        var start = new CountDownLatch(1);

        try (var executor =
                     Executors.newFixedThreadPool(workers)) {

            List<Future<?>> futures = new ArrayList<>();

            for (int worker = 0;
                 worker < workers;
                 worker++) {

                int seed = worker;

                futures.add(executor.submit(() -> {
                    start.await();

                    var random = new Random(seed);

                    for (int i = 0;
                         i < iterations;
                         i++) {

                        int key = random.nextInt(200);

                        switch (random.nextInt(3)) {
                            case 0 -> cache.put(key, key);

                            case 1 -> cache.get(key)
                                    .ifPresent(value ->
                                            assertEquals(
                                                    key,
                                                    value.intValue()));

                            case 2 -> cache.remove(key);
                        }

                        assertTrue(
                                cache.size() <= capacity);
                    }

                    return null;
                }));
            }

            start.countDown();

            for (Future<?> future : futures) {
                future.get(10, SECONDS);
            }
        }

        List<Integer> keys =
                cache.keysMostRecentFirst();

        assertEquals(cache.size(), keys.size());

        assertEquals(
                keys.size(),
                new HashSet<>(keys).size());

        for (int key : keys) {
            assertEquals(
                    Optional.of(key),
                    cache.get(key));
        }
    }

    @Test
    void snapshotDoesNotExposeInternalState() {

        var cache =
                new ConcurrentLruCache<Integer, String>(2);

        cache.put(1, "A");
        cache.put(2, "B");

        List<Integer> snapshot =
                cache.keysMostRecentFirst();

        assertThrows(
                UnsupportedOperationException.class,
                () -> snapshot.add(3));

        cache.put(3, "C");

        assertEquals(List.of(2, 1), snapshot);

        assertEquals(
                List.of(3, 2),
                cache.keysMostRecentFirst());
    }
}