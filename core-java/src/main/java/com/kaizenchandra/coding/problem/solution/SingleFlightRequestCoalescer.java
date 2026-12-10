package com.kaizenchandra.coding.problem.solution;
/*
Implement a single-flight request coalescer
Problem statement
A high-throughput Java service receives thousands of concurrent requests for the same resource. Without coordination, every request triggers an expensive backend operation, creating a thundering herd.

Implement a generic single-flight mechanism that consolidates overlapping requests for the same key into one backend execution.

Requirements:
- Execute at most one active load per key within the process.
- Allow different keys to execute concurrently.
- Share successful results and failures among waiting callers.
- Prevent one caller's cancellation from cancelling other callers' results.
- Remove completed and failed operations.
- Handle executor rejection without leaking in-flight entries.
- Permit subsequent retries after failures.
 */

import java.util.Objects;
import java.util.concurrent.*;

public class SingleFlightRequestCoalescer<K, V> {

    @FunctionalInterface
    public interface Loader<K, V> {
        V load(K key) throws Exception;
    }

    private final ConcurrentMap<K, CompletableFuture<V>>
            inFlight = new ConcurrentHashMap<>();

    private final Executor executor;
    private final Loader<K, V> loader;

    public SingleFlightRequestCoalescer(
            Executor executor,
            Loader<K, V> loader) {

        this.executor = Objects.requireNonNull(executor);
        this.loader = Objects.requireNonNull(loader);
    }

    public CompletableFuture<V> load(K key) {
        Objects.requireNonNull(key);

        var candidate = new CompletableFuture<V>();

        CompletableFuture<V> existing =
                inFlight.putIfAbsent(key, candidate);

        if (existing != null) {
            return existing.copy();
        }

        try {
            executor.execute(() -> executeLoad(key, candidate));

        } catch (RejectedExecutionException exception) {
            inFlight.remove(key, candidate);
            candidate.completeExceptionally(exception);
        }

        return candidate.copy();
    }

    private void executeLoad(
            K key,
            CompletableFuture<V> future) {

        V result;

        try {
            result = loader.load(key);

        } catch (Throwable failure) {
            inFlight.remove(key, future);
            future.completeExceptionally(failure);

            if (failure instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }

            if (failure instanceof Error error) {
                throw error;
            }

            return;
        }

        inFlight.remove(key, future);
        future.complete(result);
    }

    public int inFlightCount() {
        return inFlight.size();
    }
}
