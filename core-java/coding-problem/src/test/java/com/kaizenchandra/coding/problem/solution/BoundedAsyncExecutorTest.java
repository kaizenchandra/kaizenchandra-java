package com.kaizenchandra.coding.problem.solution;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.RejectedExecutionException;

import static java.util.concurrent.TimeUnit.NANOSECONDS;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(15)
class BoundedAsyncExecutorTest {

    private static void awaitCapacity(
            BoundedAsyncExecutor executor,
            int expected) {

        long start = System.nanoTime();

        while (executor.availableCapacity() != expected) {

            if (System.nanoTime() - start
                    >= SECONDS.toNanos(2)) {

                fail("Admission capacity not restored");
            }

            Thread.yield();
        }
    }

    private static void stop(
            BoundedAsyncExecutor executor)
            throws InterruptedException {

        executor.shutdownNow();

        assertTrue(
                executor.awaitTermination(3, SECONDS));
    }

    @Test
    void returnsAsynchronousResult() throws Exception {

        var executor = new BoundedAsyncExecutor(2, 4);

        try {
            var submission = executor.submit(
                    () -> 42, 1, SECONDS);

            var transformed = submission.result()
                    .thenApply(value -> value * 2);

            assertEquals(
                    84,
                    transformed.toCompletableFuture()
                            .get(2, SECONDS));

            awaitCapacity(executor, 4);

        } finally {
            stop(executor);
        }
    }

    @Test
    void rejectsWhenAdmissionCapacityIsExhausted()
            throws Exception {

        var executor = new BoundedAsyncExecutor(1, 1);

        var started = new CountDownLatch(1);
        var release = new CountDownLatch(1);

        try {
            var first = executor.submit(() -> {
                started.countDown();
                release.await();
                return 1;
            }, 1, SECONDS);

            assertTrue(started.await(2, SECONDS));

            assertEquals(1, executor.inFlightCount());

            assertThrows(
                    RejectedExecutionException.class,
                    () -> executor.submit(
                            () -> 2, 0, NANOSECONDS));

            release.countDown();

            assertEquals(
                    1, first.task().get(2, SECONDS));

            awaitCapacity(executor, 1);

        } finally {
            release.countDown();
            stop(executor);
        }
    }

    @Test
    void cancellingQueuedTaskReclaimsCapacity()
            throws Exception {

        var executor = new BoundedAsyncExecutor(1, 2);

        var started = new CountDownLatch(1);
        var release = new CountDownLatch(1);

        try {
            executor.submit(() -> {
                started.countDown();
                release.await();
                return null;
            }, 1, SECONDS);

            assertTrue(started.await(2, SECONDS));

            var queued = executor.submit(
                    () -> 2, 1, SECONDS);

            assertEquals(0, executor.availableCapacity());

            assertTrue(queued.cancel(true));

            assertEquals(1, executor.availableCapacity());

            var replacement = executor.submit(
                    () -> 3, 0, NANOSECONDS);

            release.countDown();

            assertEquals(
                    3,
                    replacement.task().get(2, SECONDS));

        } finally {
            release.countDown();
            stop(executor);
        }
    }

    @Test
    void runningCancellationDoesNotReleasePermitEarly()
            throws Exception {

        var executor = new BoundedAsyncExecutor(1, 1);

        var started = new CountDownLatch(1);
        var interrupted = new CountDownLatch(1);
        var release = new CountDownLatch(1);

        try {
            var submission = executor.submit(() -> {

                started.countDown();

                // Simulate a computation that does not
                // terminate immediately after interruption.
                while (true) {
                    try {
                        release.await();
                        break;

                    } catch (InterruptedException ignored) {
                        interrupted.countDown();
                    }
                }

                return 1;

            }, 1, SECONDS);

            assertTrue(started.await(2, SECONDS));

            assertTrue(submission.cancel(true));

            assertTrue(interrupted.await(2, SECONDS));

            assertTrue(submission.task().isCancelled());

            // The computation is still running.
            assertEquals(0, executor.availableCapacity());

            assertThrows(
                    RejectedExecutionException.class,
                    () -> executor.submit(
                            () -> 2, 0, NANOSECONDS));

            release.countDown();

            awaitCapacity(executor, 1);

        } finally {
            release.countDown();
            stop(executor);
        }
    }

    @Test
    void exceptionalCompletionDoesNotLeakPermit()
            throws Exception {

        var executor = new BoundedAsyncExecutor(1, 1);

        try {
            var submission = executor.submit(() -> {
                throw new IllegalStateException(
                        "Backend failure");
            }, 1, SECONDS);

            var failure = assertThrows(
                    ExecutionException.class,
                    () -> submission.result()
                            .toCompletableFuture()
                            .get(2, SECONDS));

            assertInstanceOf(
                    IllegalStateException.class,
                    failure.getCause());

            awaitCapacity(executor, 1);

        } finally {
            stop(executor);
        }
    }

    @Test
    void shutdownCancelsAbandonedQueuedTasks()
            throws Exception {

        var executor = new BoundedAsyncExecutor(1, 2);

        var started = new CountDownLatch(1);
        var release = new CountDownLatch(1);

        try {
            executor.submit(() -> {
                started.countDown();
                release.await();
                return 1;
            }, 1, SECONDS);

            assertTrue(started.await(2, SECONDS));

            var queued = executor.submit(
                    () -> 2, 1, SECONDS);

            executor.shutdownNow();

            assertTrue(queued.task().isCancelled());

            assertTrue(
                    executor.awaitTermination(3, SECONDS));

            assertEquals(2, executor.availableCapacity());

            assertThrows(
                    RejectedExecutionException.class,
                    () -> executor.submit(
                            () -> 3, 0, NANOSECONDS));

        } finally {
            release.countDown();
            stop(executor);
        }
    }
}