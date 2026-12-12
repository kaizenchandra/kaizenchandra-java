package com.kaizenchandra.coding.problem.solution;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(15)
class CasCircuitBreakerTest {

    private static void failCall(
            CasCircuitBreaker breaker) {

        assertThrows(
                IOException.class,
                () -> breaker.execute(() -> {
                    throw new IOException(
                            "Downstream unavailable");
                }));
    }

    @Test
    void opensAfterFailureThresholdIsReached() {

        var clock = new AtomicLong();

        var breaker = new CasCircuitBreaker(
                3,
                Duration.ofSeconds(5),
                clock::get);

        failCall(breaker);
        failCall(breaker);

        assertEquals(
                CasCircuitBreaker.Mode.CLOSED,
                breaker.mode());

        assertEquals(
                2, breaker.consecutiveFailures());

        failCall(breaker);

        assertEquals(
                CasCircuitBreaker.Mode.OPEN,
                breaker.mode());

        var executions = new AtomicInteger();

        assertThrows(
                CasCircuitBreaker.CircuitOpenException.class,
                () -> breaker.execute(
                        executions::incrementAndGet));

        assertEquals(0, executions.get());
    }

    @Test
    void successfulCallResetsConsecutiveFailureCount()
            throws Exception {

        var breaker = new CasCircuitBreaker(
                3,
                Duration.ofSeconds(5));

        failCall(breaker);
        failCall(breaker);

        assertEquals(
                42, breaker.execute(() -> 42));

        assertEquals(
                0, breaker.consecutiveFailures());

        failCall(breaker);

        assertEquals(
                CasCircuitBreaker.Mode.CLOSED,
                breaker.mode());

        assertEquals(
                1, breaker.consecutiveFailures());
    }

    @Test
    void successfulRecoveryProbeClosesCircuit()
            throws Exception {

        var clock = new AtomicLong();

        var breaker = new CasCircuitBreaker(
                1,
                Duration.ofSeconds(5),
                clock::get);

        failCall(breaker);

        clock.addAndGet(
                SECONDS.toNanos(5) - 1);

        assertThrows(
                CasCircuitBreaker.CircuitOpenException.class,
                () -> breaker.execute(() -> 1));

        clock.incrementAndGet();

        assertEquals(
                42, breaker.execute(() -> 42));

        assertEquals(
                CasCircuitBreaker.Mode.CLOSED,
                breaker.mode());

        assertEquals(
                0, breaker.consecutiveFailures());
    }

    @Test
    void failedRecoveryProbeReopensCircuit() {

        var clock = new AtomicLong();

        var breaker = new CasCircuitBreaker(
                1,
                Duration.ofSeconds(5),
                clock::get);

        failCall(breaker);

        clock.addAndGet(SECONDS.toNanos(5));

        // Recovery probe fails.
        failCall(breaker);

        assertEquals(
                CasCircuitBreaker.Mode.OPEN,
                breaker.mode());

        assertThrows(
                CasCircuitBreaker.CircuitOpenException.class,
                () -> breaker.execute(() -> 42));

        // New cooldown starts from the failed probe.
        clock.addAndGet(SECONDS.toNanos(5));

        assertDoesNotThrow(
                () -> breaker.execute(() -> 42));

        assertEquals(
                CasCircuitBreaker.Mode.CLOSED,
                breaker.mode());
    }

    @Test
    void permitsExactlyOneConcurrentRecoveryProbe()
            throws Exception {

        var clock = new AtomicLong();

        var breaker = new CasCircuitBreaker(
                1,
                Duration.ofSeconds(5),
                clock::get);

        failCall(breaker);

        clock.addAndGet(SECONDS.toNanos(5));

        var probeStarted = new CountDownLatch(1);
        var release = new CountDownLatch(1);

        try (var executor =
                     Executors.newFixedThreadPool(4)) {

            try {
                var probe = executor.submit(
                        () -> breaker.execute(() -> {

                            probeStarted.countDown();

                            release.await();

                            return "recovered";
                        }));

                assertTrue(
                        probeStarted.await(2, SECONDS));

                assertEquals(
                        CasCircuitBreaker.Mode.HALF_OPEN,
                        breaker.mode());

                var contender = executor.submit(() -> {

                    assertThrows(
                            CasCircuitBreaker
                                    .CircuitOpenException.class,
                            () -> breaker.execute(
                                    () -> "unexpected"));

                    return null;
                });

                contender.get(2, SECONDS);

                release.countDown();

                assertEquals(
                        "recovered",
                        probe.get(2, SECONDS));

                assertEquals(
                        CasCircuitBreaker.Mode.CLOSED,
                        breaker.mode());

            } finally {
                release.countDown();
            }
        }
    }

    @Test
    void ignoresStaleFailureFromPreviousGeneration()
            throws Exception {

        var clock = new AtomicLong();

        var breaker = new CasCircuitBreaker(
                1,
                Duration.ofSeconds(5),
                clock::get);

        var started = new CountDownLatch(1);
        var release = new CountDownLatch(1);

        try (var executor =
                     Executors.newSingleThreadExecutor()) {

            try {
                Future<?> oldRequest =
                        executor.submit(() ->
                                breaker.execute(() -> {

                                    started.countDown();

                                    release.await();

                                    throw new IOException(
                                            "Stale failure");
                                }));

                assertTrue(started.await(2, SECONDS));

                // Another failure opens the circuit.
                failCall(breaker);

                clock.addAndGet(SECONDS.toNanos(5));

                // Successful probe creates a new generation.
                assertEquals(
                        42, breaker.execute(() -> 42));

                release.countDown();

                assertThrows(
                        ExecutionException.class,
                        () -> oldRequest.get(2, SECONDS));

                assertEquals(
                        CasCircuitBreaker.Mode.CLOSED,
                        breaker.mode());

                assertEquals(
                        0, breaker.consecutiveFailures());

            } finally {
                release.countDown();
            }
        }
    }

    @Test
    void handlesMonotonicClockWraparound()
            throws Exception {

        var clock =
                new AtomicLong(Long.MAX_VALUE - 100);

        var breaker = new CasCircuitBreaker(
                1,
                Duration.ofNanos(200),
                clock::get);

        failCall(breaker);

        // Cross the signed long boundary.
        clock.addAndGet(200);

        assertEquals(
                42, breaker.execute(() -> 42));

        assertEquals(
                CasCircuitBreaker.Mode.CLOSED,
                breaker.mode());
    }
}