package com.kaizenchandra.coding.problem.solution;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.LongSupplier;
/*
Problem statement
A Java service invokes an unreliable downstream dependency. Repeated failures consume threads, connections, memory and request deadlines.

Implement a thread-safe circuit breaker that detects consecutive failures, temporarily rejects requests and allows a controlled recovery probe.
Functional requirements
- Support CLOSED, OPEN and HALF_OPEN states.
- Open after a configurable number of consecutive failures.
- Reject requests immediately while open.
- Support a configurable open-state cooldown.
- Allow exactly one recovery probe in the half-open state.
- Close after a successful recovery probe.
- Reopen after a failed recovery probe.
- Prevent stale results from earlier circuit generations from modifying newer states.
- Use atomic state transitions rather than explicit locks.
- Support deterministic clock-based testing.
 */
public final class CasCircuitBreaker {

    public enum Mode {
        CLOSED,
        OPEN,
        HALF_OPEN
    }

    public static final class CircuitOpenException
            extends RejectedExecutionException {

        public CircuitOpenException(String message) {
            super(message);
        }
    }

    private record State(
            Mode mode,
            int consecutiveFailures,
            long openedAtNanos,
            Object generation) {
    }

    private record Permit(
            Object generation) {
    }

    private final int failureThreshold;

    private final long openDurationNanos;

    private final LongSupplier nanoClock;

    private final AtomicReference<State> state;

    public CasCircuitBreaker(
            int failureThreshold,
            Duration openDuration) {

        this(
                failureThreshold,
                openDuration,
                System::nanoTime);
    }

    public CasCircuitBreaker(
            int failureThreshold,
            Duration openDuration,
            LongSupplier nanoClock) {

        Objects.requireNonNull(openDuration);

        if (failureThreshold <= 0) {
            throw new IllegalArgumentException(
                    "Failure threshold must be positive");
        }

        long duration = openDuration.toNanos();

        if (duration <= 0) {
            throw new IllegalArgumentException(
                    "Open duration must be positive");
        }

        this.failureThreshold = failureThreshold;

        this.openDurationNanos = duration;

        this.nanoClock =
                Objects.requireNonNull(nanoClock);

        this.state = new AtomicReference<>(
                new State(
                        Mode.CLOSED,
                        0,
                        0,
                        new Object()));
    }

    public <T> T execute(Callable<T> operation)
            throws Exception {

        Objects.requireNonNull(operation);

        Permit permit = acquirePermission();

        T result;

        try {
            result = operation.call();

        } catch (Exception | Error failure) {

            recordOutcome(permit, false);

            if (failure instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }

            throw failure;
        }

        recordOutcome(permit, true);

        return result;
    }

    private Permit acquirePermission() {

        while (true) {

            State current = state.get();

            switch (current.mode()) {

                case CLOSED -> {

                    // Admission linearizes at this read.
                    return new Permit(
                            current.generation());
                }

                case HALF_OPEN -> {

                    throw new CircuitOpenException(
                            "Recovery probe already running");
                }

                case OPEN -> {

                    long elapsed =
                            nanoClock.getAsLong()
                                    - current.openedAtNanos();

                    if (elapsed < openDurationNanos) {

                        throw new CircuitOpenException(
                                "Circuit is open");
                    }

                    State probeState = new State(
                            Mode.HALF_OPEN,
                            0,
                            0,
                            new Object());

                    // Exactly one contender can become
                    // the recovery probe.
                    if (state.compareAndSet(
                            current, probeState)) {

                        return new Permit(
                                probeState.generation());
                    }
                }
            }
        }
    }

    private void recordOutcome(
            Permit permit,
            boolean successful) {

        while (true) {

            State current = state.get();

            // Ignore outcomes from obsolete generations.
            if (current.generation()
                    != permit.generation()) {
                return;
            }

            State next;

            switch (current.mode()) {

                case OPEN -> {
                    return;
                }

                case HALF_OPEN -> {

                    next = successful
                            ? newClosedGeneration()
                            : newOpenGeneration();
                }

                case CLOSED -> {

                    if (successful) {

                        if (current.consecutiveFailures()
                                == 0) {
                            return;
                        }

                        next = new State(
                                Mode.CLOSED,
                                0,
                                0,
                                current.generation());

                    } else {

                        int failures =
                                current.consecutiveFailures() + 1;

                        if (failures >= failureThreshold) {

                            next = newOpenGeneration();

                        } else {

                            next = new State(
                                    Mode.CLOSED,
                                    failures,
                                    0,
                                    current.generation());
                        }
                    }
                }

                default -> throw new IllegalStateException(
                        "Unexpected circuit state");
            }

            if (state.compareAndSet(current, next)) {
                return;
            }
        }
    }

    private State newClosedGeneration() {

        return new State(
                Mode.CLOSED,
                0,
                0,
                new Object());
    }

    private State newOpenGeneration() {

        return new State(
                Mode.OPEN,
                failureThreshold,
                nanoClock.getAsLong(),
                new Object());
    }

    public Mode mode() {
        return state.get().mode();
    }

    public int consecutiveFailures() {

        return state.get()
                .consecutiveFailures();
    }
}