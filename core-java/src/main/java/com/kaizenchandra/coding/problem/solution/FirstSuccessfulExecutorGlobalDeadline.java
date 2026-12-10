package com.kaizenchandra.coding.problem.solution;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.*;

/*
Implement a first-success parallel task executor with a global deadline
Problem statement
An enterprise service retrieves equivalent information from multiple backend providers. The service must return the first successful result without waiting for slower providers.

Implement a generic concurrent task orchestrator using ExecutorCompletionService.

Requirements:
- Submit multiple independent tasks concurrently.
- Process tasks in completion order rather than submission order.
- Return the first successful result.
- Continue processing when individual tasks fail.
- Enforce one global timeout budget.
- Cancel unfinished tasks after success, timeout or interruption.
- Preserve failure information when every task fails.
- Do not shut down the externally managed executor.
 */
public class FirstSuccessfulExecutorGlobalDeadline {
    private final ExecutorService executor;

    public FirstSuccessfulExecutorGlobalDeadline(ExecutorService executor) {
        this.executor = Objects.requireNonNull(executor);
    }

    public <T> T execute(
            List<? extends Callable<T>> tasks,
            Duration timeout)
            throws InterruptedException,
            ExecutionException,
            TimeoutException {

        Objects.requireNonNull(tasks);
        Objects.requireNonNull(timeout);

        List<? extends Callable<T>> candidates =
                List.copyOf(tasks);

        if (candidates.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one task is required");
        }

        if (timeout.isZero() || timeout.isNegative()) {
            throw new IllegalArgumentException(
                    "Timeout must be positive");
        }

        long budgetNanos = timeout.toNanos();
        long startNanos = System.nanoTime();

        var completionService =
                new ExecutorCompletionService<T>(executor);

        List<Future<T>> submitted = new ArrayList<>();

        List<Throwable> failures = new ArrayList<>();

        try {
            for (Callable<T> task : candidates) {

                if (remainingNanos(
                        startNanos, budgetNanos) <= 0) {

                    throw new TimeoutException(
                            "Deadline exceeded during submission");
                }

                submitted.add(completionService.submit(task));
            }

            for (int completed = 0;
                 completed < submitted.size();
                 completed++) {

                long remaining = remainingNanos(
                        startNanos, budgetNanos);

                if (remaining <= 0) {
                    throw new TimeoutException(
                            "Global deadline exceeded");
                }

                Future<T> future = completionService.poll(
                        remaining,
                        TimeUnit.NANOSECONDS);

                if (future == null) {
                    throw new TimeoutException(
                            "No successful result before deadline");
                }

                try {
                    return future.get();

                } catch (ExecutionException failure) {
                    failures.add(failure.getCause());

                } catch (CancellationException failure) {
                    failures.add(failure);
                }
            }

            var exception = new ExecutionException(
                    "All tasks failed",
                    failures.getFirst());

            for (int i = 1; i < failures.size(); i++) {
                exception.addSuppressed(failures.get(i));
            }

            throw exception;

        } finally {
            for (Future<T> future : submitted) {

                if (!future.isDone()) {
                    future.cancel(true);
                }
            }
        }
    }

    private static long remainingNanos(
            long startNanos,
            long budgetNanos) {

        return budgetNanos -
                (System.nanoTime() - startNanos);
    }
}
