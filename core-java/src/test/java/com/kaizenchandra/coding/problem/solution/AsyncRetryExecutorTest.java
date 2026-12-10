package com.kaizenchandra.coding.problem.solution;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(15)
class AsyncRetryExecutorTest {

    @Test
    void retriesTransientFailuresUntilSuccess()
            throws Exception {

        try (var worker =
                     Executors.newFixedThreadPool(2);
             var scheduler =
                     Executors.newSingleThreadScheduledExecutor()) {

            var attempts = new AtomicInteger();

            var retry = new AsyncRetryExecutor(
                    worker, scheduler, policy(4),
                    failure -> failure instanceof IOException,
                    bound -> bound);

            var operation = retry.execute(() -> {

                if (attempts.incrementAndGet() < 3) {
                    throw new IOException(
                            "Temporary failure");
                }

                return "success";
            });

            assertEquals(
                    "success",
                    operation.result()
                            .toCompletableFuture()
                            .get(3, SECONDS));

            assertEquals(3, attempts.get());
        }
    }

    @Test
    void doesNotRetryPermanentFailures() {

        try (var worker =
                     Executors.newSingleThreadExecutor();
             var scheduler =
                     Executors.newSingleThreadScheduledExecutor()) {

            var attempts = new AtomicInteger();

            var retry = new AsyncRetryExecutor(
                    worker, scheduler, policy(5),
                    failure -> failure instanceof IOException);

            var operation = retry.execute(() -> {
                attempts.incrementAndGet();

                throw new IllegalArgumentException(
                        "Invalid request");
            });

            var failure = assertThrows(
                    ExecutionException.class,
                    () -> operation.result()
                            .toCompletableFuture()
                            .get(3, SECONDS));

            assertInstanceOf(
                    IllegalArgumentException.class,
                    failure.getCause());

            assertEquals(1, attempts.get());
        }
    }

    @Test
    void respectsMaximumAttempts() {

        try (var worker =
                     Executors.newSingleThreadExecutor();
             var scheduler =
                     Executors.newSingleThreadScheduledExecutor()) {

            var attempts = new AtomicInteger();

            var retry = new AsyncRetryExecutor(
                    worker, scheduler, policy(3),
                    failure -> true,
                    bound -> 0);

            var operation = retry.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("Unavailable");
            });

            var failure = assertThrows(
                    ExecutionException.class,
                    () -> operation.result()
                            .toCompletableFuture()
                            .get(3, SECONDS));

            assertInstanceOf(
                    IOException.class,
                    failure.getCause());

            assertEquals(3, attempts.get());
        }
    }

    @Test
    void globalDeadlineInterruptsActiveAttempt()
            throws Exception {

        var started = new CountDownLatch(1);
        var interrupted = new CountDownLatch(1);
        var release = new CountDownLatch(1);

        try (var worker =
                     Executors.newSingleThreadExecutor();
             var scheduler =
                     Executors.newSingleThreadScheduledExecutor()) {

            var retry = new AsyncRetryExecutor(
                    worker,
                    scheduler,
                    new AsyncRetryExecutor.Policy(
                            3,
                            Duration.ofMillis(10),
                            Duration.ofMillis(50),
                            Duration.ofSeconds(2)),
                    failure -> true);

            try {
                var operation = retry.execute(() -> {

                    started.countDown();

                    try {
                        release.await();
                        return "late";

                    } catch (InterruptedException failure) {
                        interrupted.countDown();
                        throw failure;
                    }
                });

                assertTrue(started.await(1, SECONDS));

                var failure = assertThrows(
                        ExecutionException.class,
                        () -> operation.result()
                                .toCompletableFuture()
                                .get(4, SECONDS));

                assertInstanceOf(
                        TimeoutException.class,
                        failure.getCause());

                assertTrue(interrupted.await(2, SECONDS));

            } finally {
                release.countDown();
            }
        }
    }

    @Test
    void cancellationInterruptsActiveAttempt()
            throws Exception {

        var started = new CountDownLatch(1);
        var interrupted = new CountDownLatch(1);
        var release = new CountDownLatch(1);

        try (var worker =
                     Executors.newSingleThreadExecutor();
             var scheduler =
                     Executors.newSingleThreadScheduledExecutor()) {

            var retry = new AsyncRetryExecutor(
                    worker, scheduler, policy(4),
                    failure -> true);

            try {
                var operation = retry.execute(() -> {

                    started.countDown();

                    try {
                        release.await();
                        return 1;

                    } catch (InterruptedException failure) {
                        interrupted.countDown();
                        throw failure;
                    }
                });

                assertTrue(started.await(1, SECONDS));

                assertTrue(operation.cancel());

                assertFalse(operation.cancel());

                assertTrue(
                        operation.result()
                                .toCompletableFuture()
                                .isCompletedExceptionally());

                assertTrue(interrupted.await(2, SECONDS));

            } finally {
                release.countDown();
            }
        }
    }

    @Test
    void handlesWorkerRejection() {

        Executor rejecting = command -> {
            throw new RejectedExecutionException(
                    "Worker unavailable");
        };

        try (var scheduler =
                     Executors.newSingleThreadScheduledExecutor()) {

            var retry = new AsyncRetryExecutor(
                    rejecting,
                    scheduler,
                    policy(3),
                    failure -> true);

            var operation = retry.execute(() -> 42);

            var failure = assertThrows(
                    ExecutionException.class,
                    () -> operation.result()
                            .toCompletableFuture()
                            .get(3, SECONDS));

            assertInstanceOf(
                    RejectedExecutionException.class,
                    failure.getCause());
        }
    }

    @Test
    void handlesSchedulerRejection() {

        var scheduler =
                new ScheduledThreadPoolExecutor(1);

        scheduler.shutdownNow();

        var retry = new AsyncRetryExecutor(
                Runnable::run,
                scheduler,
                policy(3),
                failure -> true);

        var operation = retry.execute(() -> 42);

        var failure = assertThrows(
                CompletionException.class,
                () -> operation.result()
                        .toCompletableFuture()
                        .join());

        assertInstanceOf(
                RejectedExecutionException.class,
                failure.getCause());
    }

    private static AsyncRetryExecutor.Policy policy(
            int attempts) {

        return new AsyncRetryExecutor.Policy(
                attempts,
                Duration.ofMillis(1),
                Duration.ofMillis(10),
                Duration.ofSeconds(5));
    }
}