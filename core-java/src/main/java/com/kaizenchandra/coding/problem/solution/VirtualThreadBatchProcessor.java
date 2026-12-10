package com.kaizenchandra.coding.problem.solution;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;

public final class VirtualThreadBatchProcessor
        implements AutoCloseable {

    private record IndexedResult<T>(
            int index,
            T value) {
    }

    private final ExecutorService executor =
            Executors.newVirtualThreadPerTaskExecutor();

    private final Semaphore downstreamPermits;

    private final int submissionWindow;

    public VirtualThreadBatchProcessor(
            int submissionWindow,
            int downstreamConcurrency) {

        if (submissionWindow <= 0
                || downstreamConcurrency <= 0) {

            throw new IllegalArgumentException(
                    "Concurrency limits must be positive");
        }

        this.submissionWindow = submissionWindow;

        this.downstreamPermits =
                new Semaphore(downstreamConcurrency, true);
    }

    public <T> List<T> execute(
            List<? extends Callable<T>> tasks,
            Duration timeout)
            throws InterruptedException,
            ExecutionException,
            TimeoutException {

        Objects.requireNonNull(timeout);

        List<? extends Callable<T>> inputs =
                List.copyOf(tasks);

        long budgetNanos = timeout.toNanos();

        if (budgetNanos <= 0) {
            throw new IllegalArgumentException(
                    "Timeout must be positive");
        }

        if (inputs.isEmpty()) {
            return List.of();
        }

        long started = System.nanoTime();

        var completion =
                new ExecutorCompletionService<
                        IndexedResult<T>>(executor);

        Set<Future<IndexedResult<T>>> outstanding =
                new HashSet<>();

        List<T> results = new ArrayList<>(
                Collections.nCopies(inputs.size(), null));

        int nextIndex = 0;
        int completed = 0;

        try {
            while (completed < inputs.size()) {

                while (nextIndex < inputs.size()
                        && outstanding.size()
                        < submissionWindow) {

                    ensureTimeRemaining(
                            started, budgetNanos);

                    final int index = nextIndex++;

                    Callable<T> action = inputs.get(index);

                    Future<IndexedResult<T>> future =
                            completion.submit(() ->
                                    executeTask(
                                            index,
                                            action,
                                            started,
                                            budgetNanos));

                    outstanding.add(future);
                }

                long remaining = ensureTimeRemaining(
                        started, budgetNanos);

                Future<IndexedResult<T>> finished =
                        completion.poll(
                                remaining,
                                TimeUnit.NANOSECONDS);

                if (finished == null) {
                    throw new TimeoutException(
                            "Batch deadline exceeded");
                }

                outstanding.remove(finished);

                IndexedResult<T> result = finished.get();

                ensureTimeRemaining(
                        started, budgetNanos);

                results.set(
                        result.index(),
                        result.value());

                completed++;
            }

            return Collections.unmodifiableList(
                    new ArrayList<>(results));

        } finally {
            outstanding.forEach(
                    future -> future.cancel(true));
        }
    }

    private <T> IndexedResult<T> executeTask(
            int index,
            Callable<T> action,
            long started,
            long budgetNanos)
            throws Exception {

        long remaining = ensureTimeRemaining(
                started, budgetNanos);

        if (!downstreamPermits.tryAcquire(
                remaining,
                TimeUnit.NANOSECONDS)) {

            throw new TimeoutException(
                    "Downstream admission timed out");
        }

        try {
            ensureTimeRemaining(
                    started, budgetNanos);

            T value = action.call();

            return new IndexedResult<>(index, value);

        } finally {
            downstreamPermits.release();
        }
    }

    private static long ensureTimeRemaining(
            long started,
            long budgetNanos)
            throws TimeoutException {

        long remaining = budgetNanos
                - (System.nanoTime() - started);

        if (remaining <= 0) {
            throw new TimeoutException(
                    "Global execution deadline exceeded");
        }

        return remaining;
    }

    public int availableDownstreamPermits() {
        return downstreamPermits.availablePermits();
    }

    @Override
    public void close() {
        executor.close();
    }
}