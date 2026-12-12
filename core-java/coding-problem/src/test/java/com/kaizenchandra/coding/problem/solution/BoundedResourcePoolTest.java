package com.kaizenchandra.coding.problem.solution;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import static java.util.concurrent.TimeUnit.MILLISECONDS;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(15)
class BoundedResourcePoolTest {

    @Test
    void returnsResourceAfterLeaseClosure()
            throws Exception {

        var resource = new Object();

        var pool = new BoundedResourcePool<>(
                List.of(resource));

        try (var lease = pool.borrow()) {
            assertSame(resource, lease.resource());
            assertEquals(0, pool.availablePermits());
        }

        assertEquals(1, pool.availablePermits());
        assertEquals(1, pool.availableResources());
    }

    @Test
    void timesOutWhenAllResourcesAreBorrowed()
            throws Exception {

        var pool = new BoundedResourcePool<>(
                List.of(new Object()));

        try (var lease = pool.borrow()) {

            assertTrue(
                    pool.tryBorrow(50, MILLISECONDS)
                            .isEmpty());

            assertEquals(0, pool.availablePermits());
        }
    }

    @Test
    void duplicateCloseDoesNotOverRelease()
            throws Exception {

        var pool = new BoundedResourcePool<>(
                List.of(new Object()));

        var lease = pool.borrow();

        lease.close();
        lease.close();
        lease.close();

        assertEquals(1, pool.availablePermits());
        assertEquals(1, pool.availableResources());

        assertThrows(
                IllegalStateException.class,
                lease::resource);
    }

    @Test
    void rejectsDuplicateResourceIdentity() {

        var resource = new Object();

        assertThrows(
                IllegalArgumentException.class,
                () -> new BoundedResourcePool<>(
                        List.of(resource, resource)));
    }

    @Test
    void interruptedBorrowDoesNotLeakPermit()
            throws Exception {

        var pool = new BoundedResourcePool<>(
                List.of(new Object()));

        var entered = new CountDownLatch(1);
        var interrupted = new CountDownLatch(1);

        try (var executor =
                     Executors.newSingleThreadExecutor();
             var existingLease = pool.borrow()) {

            Future<?> waiter = executor.submit(() -> {
                entered.countDown();

                try (var ignored = pool.borrow()) {
                    fail("Resource must remain unavailable");

                } catch (InterruptedException expected) {
                    interrupted.countDown();
                }

                return null;
            });

            assertTrue(entered.await(2, SECONDS));

            waiter.cancel(true);

            assertTrue(interrupted.await(2, SECONDS));
            assertEquals(0, pool.availablePermits());
        }

        assertEquals(1, pool.availablePermits());
    }

    @Test
    void concurrentBorrowersNeverExceedCapacity()
            throws Exception {

        int capacity = 4;
        int workers = 16;
        int iterations = 500;

        List<Object> resources = new ArrayList<>();

        for (int i = 0; i < capacity; i++) {
            resources.add(new Object());
        }

        var pool = new BoundedResourcePool<>(
                resources);

        Set<Object> activeResources =
                ConcurrentHashMap.newKeySet();

        var active = new AtomicInteger();

        var peak = new AtomicInteger();

        var start = new CountDownLatch(1);

        try (var executor =
                     Executors.newFixedThreadPool(workers)) {

            List<Future<?>> futures = new ArrayList<>();

            for (int i = 0; i < workers; i++) {

                futures.add(executor.submit(() -> {
                    start.await();

                    for (int j = 0;
                         j < iterations;
                         j++) {

                        try (var lease = pool.borrow()) {

                            Object resource =
                                    lease.resource();

                            assertTrue(
                                    activeResources.add(
                                            resource));

                            int current =
                                    active.incrementAndGet();

                            try {
                                peak.accumulateAndGet(
                                        current, Math::max);

                                assertTrue(
                                        current <= capacity);

                            } finally {
                                active.decrementAndGet();

                                assertTrue(
                                        activeResources.remove(
                                                resource));
                            }
                        }
                    }

                    return null;
                }));
            }

            start.countDown();

            for (Future<?> future : futures) {
                future.get(10, SECONDS);
            }
        }

        assertTrue(peak.get() <= capacity);
        assertTrue(activeResources.isEmpty());

        assertEquals(
                capacity, pool.availableResources());

        assertEquals(
                capacity, pool.availablePermits());
    }
}