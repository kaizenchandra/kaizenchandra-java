package com.kaizenchandra.coding.problem.solution;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(15)
class VirtualThreadBatchProcessorTest {

    @Test
    void executesUsingVirtualThreads()
            throws Exception {

        try (var processor =
                     new VirtualThreadBatchProcessor(4, 2)) {

            List<Callable<Boolean>> tasks = List.of(
                    () -> Thread.currentThread().isVirtual(),
                    () -> Thread.currentThread().isVirtual()
            );

            assertEquals(
                    List.of(true, true),
                    processor.execute(
                            tasks, Duration.ofSeconds(3)));
        }
    }

    @Test
    void preservesInputOrdering()
            throws Exception {

        var secondCompleted = new CountDownLatch(1);

        try (var processor =
                     new VirtualThreadBatchProcessor(2, 2)) {

            List<Callable<Integer>> tasks = List.of(
                    () -> {
                        assertTrue(
                                secondCompleted.await(
                                        2, SECONDS));

                        return 10;
                    },
                    () -> {
                        secondCompleted.countDown();
                        return 20;
                    }
            );

            assertEquals(
                    List.of(10, 20),
                    processor.execute(
                            tasks, Duration.ofSeconds(3)));
        }
    }

    @Test
    void boundsActualDownstreamConcurrency()
            throws Exception {

        var active = new AtomicInteger();
        var peak = new AtomicInteger();

        var admitted = new CountDownLatch(2);
        var release = new CountDownLatch(1);

        try (var processor =
                     new VirtualThreadBatchProcessor(10, 2);
             var coordinator =
                     Executors.newSingleThreadExecutor()) {

            List<Callable<Integer>> tasks =
                    new ArrayList<>();

            for (int i = 0; i < 10; i++) {

                int value = i;

                tasks.add(() -> {
                    int running = active.incrementAndGet();

                    peak.accumulateAndGet(
                            running, Math::max);

                    admitted.countDown();

                    try {
                        release.await();
                        return value;

                    } finally {
                        active.decrementAndGet();
                    }
                });
            }

            try {
                var batch = coordinator.submit(
                        () -> processor.execute(
                                tasks,
                                Duration.ofSeconds(5)));

                assertTrue(admitted.await(2, SECONDS));

                assertEquals(2, active.get());
                assertEquals(
                        0,
                        processor.availableDownstreamPermits());

                release.countDown();

                assertEquals(
                        10, batch.get(5, SECONDS).size());

                assertEquals(2, peak.get());

            } finally {
                release.countDown();
            }
        }
    }

    @Test
    void cancelsRemainingTasksAfterFailure()
            throws Exception {

        var running = new CountDownLatch(1);
        var interrupted = new CountDownLatch(1);
        var release = new CountDownLatch(1);

        try (var processor =
                     new VirtualThreadBatchProcessor(2, 2)) {

            List<Callable<Integer>> tasks = List.of(
                    () -> {
                        running.countDown();

                        try {
                            release.await();
                            return 1;

                        } catch (InterruptedException ex) {
                            interrupted.countDown();
                            throw ex;
                        }
                    },
                    () -> {
                        assertTrue(running.await(2, SECONDS));

                        throw new IllegalStateException(
                                "Downstream failure");
                    }
            );

            try {
                var failure = assertThrows(
                        ExecutionException.class,
                        () -> processor.execute(
                                tasks,
                                Duration.ofSeconds(5)));

                assertInstanceOf(
                        IllegalStateException.class,
                        failure.getCause());

                assertTrue(
                        interrupted.await(2, SECONDS));

            } finally {
                release.countDown();
            }
        }
    }

    @Test
    void timesOutBlockedOperations()
            throws Exception {

        var release = new CountDownLatch(1);

        try (var processor =
                     new VirtualThreadBatchProcessor(1, 1)) {

            try {
                List<Callable<Integer>> tasks = List.of(
                        () -> {
                            release.await();
                            return 1;
                        }
                );

                assertThrows(
                        TimeoutException.class,
                        () -> processor.execute(
                                tasks,
                                Duration.ofMillis(100)));

            } finally {
                release.countDown();
            }
        }
    }
}