package com.kaizenchandra.coding.problem.solution;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.RejectedExecutionException;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(15)
class BoundedThreadPoolTest {

    private static void stop(BoundedThreadPool pool)
            throws InterruptedException {

        pool.shutdownNow();

        assertTrue(
                pool.awaitTermination(3, SECONDS));
    }

    @Test
    void executesTasksAndReturnsResults() throws Exception {

        var pool = new BoundedThreadPool(
                2, 10,
                BoundedThreadPool.RejectionPolicy.ABORT);

        try {
            var result = pool.submit(() -> 40 + 2);

            assertEquals(
                    42, result.get(2, SECONDS));

        } finally {
            stop(pool);
        }
    }

    @Test
    void rejectsTasksWhenQueueIsFull() throws Exception {

        var pool = new BoundedThreadPool(
                1, 1,
                BoundedThreadPool.RejectionPolicy.ABORT);

        var started = new CountDownLatch(1);
        var release = new CountDownLatch(1);

        try {
            var first = pool.submit(() -> {
                started.countDown();
                release.await();
                return 1;
            });

            assertTrue(started.await(2, SECONDS));

            var second = pool.submit(() -> 2);

            assertEquals(1, pool.queuedTasks());

            assertThrows(
                    RejectedExecutionException.class,
                    () -> pool.submit(() -> 3));

            release.countDown();

            assertEquals(1, first.get(2, SECONDS));
            assertEquals(2, second.get(2, SECONDS));

        } finally {
            release.countDown();
            stop(pool);
        }
    }

    @Test
    void callerRunsExecutesOnSubmittingThread()
            throws Exception {

        var pool = new BoundedThreadPool(
                1, 1,
                BoundedThreadPool.RejectionPolicy.CALLER_RUNS);

        var started = new CountDownLatch(1);
        var release = new CountDownLatch(1);

        try {
            pool.submit(() -> {
                started.countDown();
                release.await();
                return null;
            });

            assertTrue(started.await(2, SECONDS));

            pool.submit(() -> 2);

            Thread caller = Thread.currentThread();

            var overflow =
                    pool.submit(Thread::currentThread);

            assertSame(
                    caller, overflow.get(2, SECONDS));

        } finally {
            release.countDown();
            stop(pool);
        }
    }

    @Test
    void taskFailureDoesNotTerminateWorker()
            throws Exception {

        var pool = new BoundedThreadPool(
                1, 2,
                BoundedThreadPool.RejectionPolicy.ABORT);

        try {
            var failed = pool.submit(() -> {
                throw new IllegalStateException("Failure");
            });

            var failure = assertThrows(
                    ExecutionException.class,
                    () -> failed.get(2, SECONDS));

            assertInstanceOf(
                    IllegalStateException.class,
                    failure.getCause());

            assertEquals(
                    42,
                    pool.submit(() -> 42)
                            .get(2, SECONDS));

        } finally {
            stop(pool);
        }
    }

    @Test
    void gracefulShutdownDrainsAcceptedTasks()
            throws Exception {

        var pool = new BoundedThreadPool(
                1, 10,
                BoundedThreadPool.RejectionPolicy.ABORT);

        try {
            var first = pool.submit(() -> 1);
            var second = pool.submit(() -> 2);

            pool.shutdown();

            assertThrows(
                    RejectedExecutionException.class,
                    () -> pool.submit(() -> 3));

            assertEquals(1, first.get(2, SECONDS));
            assertEquals(2, second.get(2, SECONDS));

            assertTrue(
                    pool.awaitTermination(3, SECONDS));

            assertEquals(
                    BoundedThreadPool.State.TERMINATED,
                    pool.state());

        } finally {
            stop(pool);
        }
    }

    @Test
    void forcedShutdownCancelsQueuedAndRunningTasks()
            throws Exception {

        var pool = new BoundedThreadPool(
                1, 2,
                BoundedThreadPool.RejectionPolicy.ABORT);

        var started = new CountDownLatch(1);
        var interrupted = new CountDownLatch(1);
        var release = new CountDownLatch(1);

        try {
            var active = pool.submit(() -> {
                started.countDown();

                try {
                    release.await();
                    return 1;

                } catch (InterruptedException failure) {
                    interrupted.countDown();
                    throw failure;
                }
            });

            assertTrue(started.await(2, SECONDS));

            var queued = pool.submit(() -> 2);

            var abandoned = pool.shutdownNow();

            assertTrue(abandoned.contains(queued));
            assertTrue(queued.isCancelled());
            assertTrue(active.isCancelled());

            assertTrue(interrupted.await(2, SECONDS));

            assertTrue(
                    pool.awaitTermination(3, SECONDS));

        } finally {
            release.countDown();
            stop(pool);
        }
    }
}