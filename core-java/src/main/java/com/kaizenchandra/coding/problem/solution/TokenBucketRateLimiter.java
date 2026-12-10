package com.kaizenchandra.coding.problem.solution;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.LongSupplier;

public final class TokenBucketRateLimiter {

    private static final long UNITS_PER_TOKEN =
            1_000_000_000L;

    private record State(
            long availableUnits,
            long lastRefillNanos) {
    }

    private final long capacityTokens;

    private final long capacityUnits;

    private final long refillTokensPerSecond;

    private final LongSupplier nanoClock;

    private final AtomicReference<State> state;

    public TokenBucketRateLimiter(
            long capacity,
            long refillTokensPerSecond) {

        this(
                capacity,
                refillTokensPerSecond,
                System::nanoTime);
    }

    public TokenBucketRateLimiter(
            long capacity,
            long refillTokensPerSecond,
            LongSupplier nanoClock) {

        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Capacity must be positive");
        }

        if (refillTokensPerSecond <= 0) {
            throw new IllegalArgumentException(
                    "Refill rate must be positive");
        }

        if (capacity >
                Long.MAX_VALUE / UNITS_PER_TOKEN) {

            throw new IllegalArgumentException(
                    "Capacity exceeds fixed-point range");
        }

        this.capacityTokens = capacity;

        this.capacityUnits =
                capacity * UNITS_PER_TOKEN;

        this.refillTokensPerSecond =
                refillTokensPerSecond;

        this.nanoClock =
                Objects.requireNonNull(nanoClock);

        this.state = new AtomicReference<>(
                new State(
                        capacityUnits,
                        nanoClock.getAsLong()));
    }

    public boolean tryAcquire() {
        return tryAcquire(1);
    }

    public boolean tryAcquire(long tokens) {

        if (tokens <= 0 || tokens > capacityTokens) {
            throw new IllegalArgumentException(
                    "Requested tokens must be between "
                            + "1 and bucket capacity");
        }

        long requestedUnits =
                tokens * UNITS_PER_TOKEN;

        while (true) {

            State previous = state.get();

            long now = nanoClock.getAsLong();

            long elapsed =
                    now - previous.lastRefillNanos();

            long available =
                    previous.availableUnits();

            long refillTimestamp =
                    previous.lastRefillNanos();

            if (elapsed > 0) {

                available = refill(
                        available, elapsed);

                refillTimestamp = now;
            }

            boolean granted =
                    available >= requestedUnits;

            long remaining = granted
                    ? available - requestedUnits
                    : available;

            State updated = new State(
                    remaining,
                    refillTimestamp);

            if (state.compareAndSet(
                    previous, updated)) {

                return granted;
            }
        }
    }

    private long refill(
            long available,
            long elapsedNanos) {

        long missing =
                capacityUnits - available;

        if (missing == 0) {
            return capacityUnits;
        }

        // Overflow-safe ceiling division.
        long nanosToFill =
                1 + (missing - 1)
                        / refillTokensPerSecond;

        // Saturate before multiplication can overflow.
        if (elapsedNanos >= nanosToFill) {
            return capacityUnits;
        }

        long replenished =
                elapsedNanos * refillTokensPerSecond;

        return available + replenished;
    }

    public long capacity() {
        return capacityTokens;
    }

    public long refillRate() {
        return refillTokensPerSecond;
    }
}