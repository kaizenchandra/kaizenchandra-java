package com.kaizenchandra.coding.problem.solution;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.*;
        import java.util.concurrent.atomic.AtomicInteger;

import static java.util.concurrent.TimeUnit.SECONDS;

@Timeout(10)
class SingleFlightRequestCoalescerTest {

    @Test
    void coalescesConcurrentRequestsForSameKey()
            throws Exception {

        var executions = new AtomicInteger();
        var started = new CountDownLatch(1);
        var release = new CountDownLatch(1);

        try (var executor = Executors.newFixedThreadPool(4)) {

            var service = new SingleFlightRequestCoalescer<String, String>(
                    executor,
                    key -> {
                        executions.incrementAndGet();
                        started.countDown();
                        release.await();
                        return "value-" + key;
                    });

            try {
                var first = service.load("customer-1");

                assertTrue(started.await(2, SECONDS));

                var second = service.load("customer-1");
                var third = service.load("customer-1");

                release.countDown();

                assertEquals(
                        "value-customer-1",
                        first.get(2, SECONDS));

                assertEquals(first.get(), second.get());
                assertEquals(first.get(), third.get());

                assertEquals(1, executions.get());
                assertEquals(0, service.inFlightCount());

            } finally {
                release.countDown();
            }
        }
    }

    @Test
    void isolatesCallerCancellation() throws Exception {

        var started = new CountDownLatch(1);
        var release = new CountDownLatch(1);

        try (var executor = Executors.newFixedThreadPool(2)) {

            var service = new SingleFlightRequestCoalescer<>(
                    executor,
                    key -> {
                        started.countDown();
                        release.await();
                        return "success";
                    });

            try {
                var first = service.load("key");

                assertTrue(started.await(2, SECONDS));

                var second = service.load("key");

                assertTrue(first.cancel(true));

                release.countDown();

                assertTrue(first.isCancelled());

                assertEquals(
                        "success",
                        second.get(2, SECONDS));

            } finally {
                release.countDown();
            }
        }
    }

    @Test
    void permitsRetryAfterFailure() throws Exception {

        var attempts = new AtomicInteger();

        try (var executor = Executors.newSingleThreadExecutor()) {

            var service = new SingleFlightRequestCoalescer<>(
                    executor,
                    key -> {
                        if (attempts.incrementAndGet() == 1) {
                            throw new IllegalStateException(
                                    "Backend unavailable");
                        }

                        return "success";
                    });

            assertThrows(
                    ExecutionException.class,
                    () -> service.load("key").get(2, SECONDS));

            assertEquals(
                    "success",
                    service.load("key").get(2, SECONDS));

            assertEquals(2, attempts.get());
        }
    }

    @Test
    void cleansUpRejectedExecution() {

        Executor rejectingExecutor = task -> {
            throw new RejectedExecutionException("Saturated");
        };

        var service = new SingleFlightRequestCoalescer<>(
                rejectingExecutor,
                key -> "value");

        var failure = assertThrows(
                CompletionException.class,
                () -> service.load("key").join());

        assertInstanceOf(
                RejectedExecutionException.class,
                failure.getCause());

        assertEquals(0, service.inFlightCount());
    }
}