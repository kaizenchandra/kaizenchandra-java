package com.kaizenchandra.coding.problem.solution;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static java.util.concurrent.TimeUnit.MILLISECONDS;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(15)
class NonReentrantMutexTes {

    @Test
    void preventsReentrantAcquisition() {
        var mutex = new NonReentrantMutex();

        mutex.lock();

        try {
            assertTrue(mutex.isLocked());
            assertTrue(mutex.isHeldByCurrentThread());

            assertFalse(mutex.tryLock());

        } finally {
            mutex.unlock();
        }

        assertFalse(mutex.isLocked());
    }

    @Test
    void protectsSharedMutableState() throws Exception {
        var mutex = new NonReentrantMutex();

        int workers = 8;
        int iterations = 10_000;

        int[] counter = {0};

        try (var executor =
                     Executors.newFixedThreadPool(workers)) {

            List<Future<?>> futures = new ArrayList<>();

            for (int i = 0; i < workers; i++) {
                futures.add(executor.submit(() -> {
                    for (int j = 0; j < iterations; j++) {
                        mutex.lockInterruptibly();

                        try {
                            counter[0]++;
                        } finally {
                            mutex.unlock();
                        }
                    }

                    return null;
                }));
            }

            for (Future<?> future : futures) {
                future.get(5, SECONDS);
            }
        }

        assertEquals(
                workers * iterations,
                counter[0]);
    }

    @Test
    void rejectsUnlockFromNonOwner() throws Exception {
        var mutex = new NonReentrantMutex();

        mutex.lock();

        try (var executor =
                     Executors.newSingleThreadExecutor()) {

            Future<?> future =
                    executor.submit(mutex::unlock);

            var failure = assertThrows(
                    ExecutionException.class,
                    () -> future.get(2, SECONDS));

            assertInstanceOf(
                    IllegalMonitorStateException.class,
                    failure.getCause());

            assertTrue(mutex.isHeldByCurrentThread());

        } finally {
            mutex.unlock();
        }
    }

    @Test
    void supportsTimedAcquisition() throws Exception {
        var mutex = new NonReentrantMutex();

        mutex.lock();

        try (var executor =
                     Executors.newSingleThreadExecutor()) {

            Future<Boolean> contender =
                    executor.submit(() -> {

                        boolean acquired =
                                mutex.tryLock(
                                        100, MILLISECONDS);

                        if (acquired) {
                            mutex.unlock();
                        }

                        return acquired;
                    });

            assertFalse(contender.get(2, SECONDS));

        } finally {
            mutex.unlock();
        }
    }

    @Test
    void supportsConditionSignalling() throws Exception {
        var mutex = new NonReentrantMutex();
        var condition = mutex.newCondition();

        boolean[] ready = {false};
        var entered = new CountDownLatch(1);

        try (var executor =
                     Executors.newSingleThreadExecutor()) {

            var waiter = executor.submit(() -> {
                mutex.lockInterruptibly();

                try {
                    entered.countDown();

                    while (!ready[0]) {
                        if (!condition.await(3, SECONDS)
                                && !ready[0]) {

                            throw new TimeoutException();
                        }
                    }

                    return ready[0];

                } finally {
                    mutex.unlock();
                }
            });

            assertTrue(entered.await(2, SECONDS));

            mutex.lock();

            try {
                ready[0] = true;
                condition.signal();
            } finally {
                mutex.unlock();
            }

            assertTrue(waiter.get(4, SECONDS));
        }
    }

    @Test
    void supportsInterruptibleAcquisition()
            throws Exception {

        var mutex = new NonReentrantMutex();
        var entered = new CountDownLatch(1);
        var interrupted = new CountDownLatch(1);

        mutex.lock();

        try (var executor =
                     Executors.newSingleThreadExecutor()) {

            Future<?> contender = executor.submit(() -> {
                entered.countDown();

                try {
                    mutex.lockInterruptibly();
                    try {
                        fail("Lock should remain unavailable");
                    } finally {
                        mutex.unlock();
                    }
                } catch (InterruptedException expected) {
                    interrupted.countDown();
                }

                return null;
            });

            assertTrue(entered.await(2, SECONDS));

            contender.cancel(true);

            assertTrue(interrupted.await(2, SECONDS));

        } finally {
            mutex.unlock();
        }
    }
}