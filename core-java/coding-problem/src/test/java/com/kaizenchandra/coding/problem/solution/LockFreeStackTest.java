package com.kaizenchandra.coding.problem.solution;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Timeout(15)
class LockFreeStackTest {

    @Test
    void preservesLifoSemantics() {
        var stack = new LockFreeStack<Integer>();

        stack.push(10);
        stack.push(20);
        stack.push(30);

        assertEquals(Optional.of(30), stack.peek());

        assertEquals(Optional.of(30), stack.pop());
        assertEquals(Optional.of(20), stack.pop());
        assertEquals(Optional.of(10), stack.pop());

        assertTrue(stack.isEmpty());
        assertEquals(Optional.empty(), stack.pop());
    }

    @Test
    void concurrentPushesDoNotLoseElements()
            throws Exception {

        var stack = new LockFreeStack<Integer>();

        int workers = 8;
        int elementsPerWorker = 1_000;

        var start = new CountDownLatch(1);

        try (var executor = Executors.newFixedThreadPool(workers)) {

            List<Future<?>> futures = new ArrayList<>();

            for (int worker = 0; worker < workers; worker++) {

                int offset = worker * elementsPerWorker;

                futures.add(executor.submit(() -> {
                    start.await();

                    for (int i = 0; i < elementsPerWorker; i++) {
                        stack.push(offset + i);
                    }

                    return null;
                }));
            }

            start.countDown();

            for (Future<?> future : futures) {
                future.get(5, SECONDS);
            }
        }

        Set<Integer> values = new HashSet<>();

        Optional<Integer> item;

        while ((item = stack.pop()).isPresent()) {
            assertTrue(values.add(item.get()));
        }

        assertEquals(workers * elementsPerWorker, values.size());
        assertTrue(stack.isEmpty());
    }

    @Test
    void concurrentPopsNeverReturnSameElementTwice()
            throws Exception {

        var stack = new LockFreeStack<Integer>();

        int totalElements = 10_000;

        for (int i = 0; i < totalElements; i++) {
            stack.push(i);
        }

        Set<Integer> consumed =
                ConcurrentHashMap.newKeySet();

        var start = new CountDownLatch(1);

        try (var executor = Executors.newFixedThreadPool(8)) {

            List<Future<?>> futures = new ArrayList<>();

            for (int i = 0; i < 8; i++) {
                futures.add(executor.submit(() -> {
                    start.await();

                    Optional<Integer> item;

                    while ((item = stack.pop()).isPresent()) {

                        assertTrue(
                                consumed.add(item.get()),
                                "Duplicate element detected");
                    }

                    return null;
                }));
            }

            start.countDown();

            for (Future<?> future : futures) {
                future.get(5, SECONDS);
            }
        }

        assertEquals(totalElements, consumed.size());
        assertTrue(stack.isEmpty());
    }
}