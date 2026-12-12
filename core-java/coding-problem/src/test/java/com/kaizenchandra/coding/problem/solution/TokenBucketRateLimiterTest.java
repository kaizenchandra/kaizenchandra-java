package com.kaizenchandra.coding.problem.solution;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicLong;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(15)
class TokenBucketRateLimiterTest {

    @Test
    void supportsInitialBurstAndRejectsExcessRequests() {

        var clock = new AtomicLong();

        var limiter = new TokenBucketRateLimiter(
                5, 2, clock::get);

        for (int i = 0; i < 5; i++) {
            assertTrue(limiter.tryAcquire());
        }

        assertFalse(limiter.tryAcquire());
    }

    @Test
    void preservesFractionalRefillProgress() {

        var clock = new AtomicLong();

        var limiter = new TokenBucketRateLimiter(
                1, 3, clock::get);

        assertTrue(limiter.tryAcquire());

        // Just below one complete token.
        clock.addAndGet(333_333_333L);

        assertFalse(limiter.tryAcquire());

        // Fractional progress must not be discarded.
        clock.incrementAndGet();

        assertTrue(limiter.tryAcquire());
        assertFalse(limiter.tryAcquire());
    }

    @Test
    void refillNeverExceedsCapacity() {

        var clock = new AtomicLong();

        var limiter = new TokenBucketRateLimiter(
                10, Long.MAX_VALUE, clock::get);

        assertTrue(limiter.tryAcquire(10));

        // Naive refill multiplication would overflow.
        clock.addAndGet(SECONDS.toNanos(10));

        assertTrue(limiter.tryAcquire(10));

        assertFalse(limiter.tryAcquire());
    }

    @Test
    void multiTokenAcquisitionIsAllOrNothing() {

        var clock = new AtomicLong();

        var limiter = new TokenBucketRateLimiter(
                5, 1, clock::get);

        assertTrue(limiter.tryAcquire(3));

        // Only two tokens remain.
        assertFalse(limiter.tryAcquire(3));

        // Failed acquisition must not consume them.
        assertTrue(limiter.tryAcquire(2));

        assertFalse(limiter.tryAcquire());
    }

    @Test
    void concurrentRequestsCannotOversubscribeBucket()
            throws Exception {

        var clock = new AtomicLong();

        int capacity = 1_000;

        var limiter = new TokenBucketRateLimiter(
                capacity, 100, clock::get);

        int workers = 16;
        int requestsPerWorker = 200;

        var start = new CountDownLatch(1);

        try (var executor =
                     Executors.newFixedThreadPool(workers)) {

            List<Future<Integer>> results =
                    new ArrayList<>();

            for (int i = 0; i < workers; i++) {

                results.add(executor.submit(() -> {
                    start.await();

                    int accepted = 0;

                    for (int j = 0;
                         j < requestsPerWorker;
                         j++) {

                        if (limiter.tryAcquire()) {
                            accepted++;
                        }
                    }

                    return accepted;
                }));
            }

            start.countDown();

            int totalAccepted = 0;

            for (Future<Integer> result : results) {
                totalAccepted += result.get(
                        5, SECONDS);
            }

            assertEquals(capacity, totalAccepted);
            assertFalse(limiter.tryAcquire());
        }
    }

    @Test
    void handlesNanoTimeWraparound() {

        var clock = new AtomicLong(
                Long.MAX_VALUE - 100);

        var limiter = new TokenBucketRateLimiter(
                1, 10_000_000, clock::get);

        assertTrue(limiter.tryAcquire());

        // Cross the signed long boundary.
        clock.addAndGet(200);

        assertTrue(limiter.tryAcquire());
        assertFalse(limiter.tryAcquire());
    }

    @Test
    void rejectsInvalidConfigurationAndRequests() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new TokenBucketRateLimiter(0, 1));

        assertThrows(
                IllegalArgumentException.class,
                () -> new TokenBucketRateLimiter(1, 0));

        assertThrows(
                IllegalArgumentException.class,
                () -> new TokenBucketRateLimiter(
                        Long.MAX_VALUE, 1));

        var limiter =
                new TokenBucketRateLimiter(10, 5);

        assertThrows(
                IllegalArgumentException.class,
                () -> limiter.tryAcquire(0));

        assertThrows(
                IllegalArgumentException.class,
                () -> limiter.tryAcquire(11));
    }
}