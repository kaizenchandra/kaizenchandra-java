package com.kaizenchandra.coding.problem.solution;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.*;
import java.util.function.LongUnaryOperator;
import java.util.function.Predicate;
/*
Problem statement
Enterprise applications commonly encounter transient failures such as network timeouts, temporary downstream unavailability and service overload.

Implement an asynchronous retry mechanism that retries eligible failures without blocking worker threads during backoff intervals.
Functional requirements
- Execute an operation asynchronously.
- Configure the maximum number of attempts.
- Implement exponential backoff with a maximum delay.
- Support configurable jitter.
- Retry only explicitly eligible failures.
- Enforce an end-to-end timeout budget.
- Cancel pending retry timers and request interruption of active attempts.
- Prevent overlapping executions of the same logical operation.
- Propagate terminal failures.
- Handle executor and scheduler rejection.
- Do not use Thread.sleep() for backoff.
 */
public final class AsyncRetryExecutor {

    public record Policy(
            int maxAttempts,
            Duration initialBackoff,
            Duration maxBackoff,
            Duration timeout) {

        public Policy {

            Objects.requireNonNull(initialBackoff);
            Objects.requireNonNull(maxBackoff);
            Objects.requireNonNull(timeout);

            if (maxAttempts <= 0) {
                throw new IllegalArgumentException(
                        "At least one attempt is required");
            }

            long initial = initialBackoff.toNanos();
            long maximum = maxBackoff.toNanos();
            long budget = timeout.toNanos();

            if (initial <= 0
                    || maximum < initial
                    || budget <= 0) {

                throw new IllegalArgumentException(
                        "Invalid backoff or timeout configuration");
            }
        }
    }

    public interface Operation<T> {

        CompletionStage<T> result();

        boolean cancel();
    }

    private final Executor worker;

    private final ScheduledExecutorService scheduler;

    private final Policy policy;

    private final Predicate<Throwable> retryable;

    private final LongUnaryOperator jitter;

    public AsyncRetryExecutor(
            Executor worker,
            ScheduledExecutorService scheduler,
            Policy policy,
            Predicate<Throwable> retryable) {

        this(
                worker,
                scheduler,
                policy,
                retryable,
                bound -> ThreadLocalRandom.current()
                        .nextLong(bound));
    }

    public AsyncRetryExecutor(
            Executor worker,
            ScheduledExecutorService scheduler,
            Policy policy,
            Predicate<Throwable> retryable,
            LongUnaryOperator jitter) {

        this.worker = Objects.requireNonNull(worker);

        this.scheduler =
                Objects.requireNonNull(scheduler);

        this.policy = Objects.requireNonNull(policy);

        this.retryable =
                Objects.requireNonNull(retryable);

        this.jitter = Objects.requireNonNull(jitter);
    }

    public <T> Operation<T> execute(Callable<T> callable) {

        var run = new RetryRun<>(
                Objects.requireNonNull(callable));

        run.start();

        return run;
    }

    private final class RetryRun<T>
            implements Operation<T> {

        private final Object gate = new Object();

        private final Callable<T> callable;

        private final CompletableFuture<T> result =
                new CompletableFuture<>();

        private final long startNanos =
                System.nanoTime();

        private final long budgetNanos =
                policy.timeout().toNanos();

        // All lifecycle fields below are guarded by gate.
        private boolean finished;

        private int attempts;

        private FutureTask<Void> active;

        private ScheduledFuture<?> pendingRetry;

        private ScheduledFuture<?> deadline;

        private RetryRun(Callable<T> callable) {
            this.callable = callable;
        }

        private void start() {

            RuntimeException rejection = null;

            synchronized (gate) {

                try {
                    deadline = scheduler.schedule(
                            this::expire,
                            Math.max(0, remainingNanos()),
                            TimeUnit.NANOSECONDS);

                    pendingRetry = scheduler.schedule(
                            this::dispatch,
                            0,
                            TimeUnit.NANOSECONDS);

                } catch (RejectedExecutionException failure) {
                    rejection = failure;
                }
            }

            if (rejection != null) {
                finish(null, rejection, true);
            }
        }

        private void dispatch() {

            Throwable failure = null;

            synchronized (gate) {

                if (finished) {
                    return;
                }

                pendingRetry = null;

                if (remainingNanos() <= 0) {

                    failure = new TimeoutException(
                            "Retry deadline exceeded");

                } else {

                    int attemptNumber = ++attempts;

                    active = new FutureTask<>(() -> {

                        executeAttempt(attemptNumber);

                        return null;
                    });

                    try {
                        worker.execute(active);

                    } catch (RejectedExecutionException rejected) {
                        failure = rejected;
                    }
                }
            }

            if (failure != null) {
                finish(null, failure, true);
            }
        }

        private void executeAttempt(int attemptNumber) {

            synchronized (gate) {

                if (finished) {
                    return;
                }
            }

            if (remainingNanos() <= 0) {
                expire();
                return;
            }

            try {
                T value = callable.call();

                finish(value, null, false);

            } catch (InterruptedException failure) {

                Thread.currentThread().interrupt();

                finish(null, failure, false);

            } catch (Throwable failure) {

                handleFailure(
                        attemptNumber, failure);
            }
        }

        private void handleFailure(
                int attemptNumber,
                Throwable failure) {

            if (!(failure instanceof Exception)
                    || failure instanceof CancellationException
                    || attemptNumber >= policy.maxAttempts()) {

                finish(null, failure, false);
                return;
            }

            long delay;

            try {
                if (!retryable.test(failure)) {

                    finish(null, failure, false);
                    return;
                }

                long ceiling =
                        backoffCeiling(attemptNumber);

                delay = jitter.applyAsLong(ceiling);

                if (delay < 0 || delay > ceiling) {

                    throw new IllegalArgumentException(
                            "Jitter outside permitted range");
                }

            } catch (Throwable policyFailure) {

                finish(null, policyFailure, false);
                return;
            }

            scheduleRetry(delay, failure);
        }

        private void scheduleRetry(
                long delay,
                Throwable previousFailure) {

            Throwable terminalFailure = null;

            synchronized (gate) {

                if (finished) {
                    return;
                }

                long remaining = remainingNanos();

                if (remaining <= 0 || delay >= remaining) {

                    var timeout = new TimeoutException(
                            "Next retry exceeds deadline");

                    timeout.initCause(previousFailure);

                    terminalFailure = timeout;

                } else {

                    try {
                        pendingRetry = scheduler.schedule(
                                this::dispatch,
                                delay,
                                TimeUnit.NANOSECONDS);

                    } catch (RejectedExecutionException failure) {

                        terminalFailure = failure;
                    }
                }
            }

            if (terminalFailure != null) {
                finish(null, terminalFailure, false);
            }
        }

        private long backoffCeiling(int attemptNumber) {

            long delay =
                    policy.initialBackoff().toNanos();

            long maximum =
                    policy.maxBackoff().toNanos();

            for (int i = 1;
                 i < attemptNumber && delay < maximum;
                 i++) {

                // Saturate before doubling can overflow.
                if (delay > maximum / 2) {
                    return maximum;
                }

                delay *= 2;
            }

            return Math.min(delay, maximum);
        }

        private long remainingNanos() {

            return budgetNanos
                    - (System.nanoTime() - startNanos);
        }

        private void expire() {

            finish(
                    null,
                    new TimeoutException(
                            "Retry deadline exceeded"),
                    true);
        }

        @Override
        public boolean cancel() {

            return finish(
                    null,
                    new CancellationException(
                            "Retry operation cancelled"),
                    true);
        }

        @Override
        public CompletionStage<T> result() {

            return result.minimalCompletionStage();
        }

        private boolean finish(
                T value,
                Throwable failure,
                boolean interruptActive) {

            FutureTask<Void> activeToCancel;

            ScheduledFuture<?> retryToCancel;

            ScheduledFuture<?> deadlineToCancel;

            synchronized (gate) {

                if (finished) {
                    return false;
                }

                // Account for a delayed deadline timer.
                if (!(failure instanceof CancellationException)
                        && !(failure instanceof TimeoutException)
                        && remainingNanos() <= 0) {

                    var timeout = new TimeoutException(
                            "Retry deadline exceeded");

                    if (failure != null) {
                        timeout.initCause(failure);
                    }

                    failure = timeout;
                }

                finished = true;

                activeToCancel = active;
                retryToCancel = pendingRetry;
                deadlineToCancel = deadline;

                active = null;
                pendingRetry = null;
                deadline = null;
            }

            // Never execute application completion
            // callbacks while holding the lifecycle lock.

            if (retryToCancel != null) {
                retryToCancel.cancel(false);
            }

            if (deadlineToCancel != null) {
                deadlineToCancel.cancel(false);
            }

            if (interruptActive && activeToCancel != null) {
                activeToCancel.cancel(true);
            }

            if (failure == null) {
                result.complete(value);

            } else if (failure instanceof CancellationException) {
                result.cancel(false);

            } else {
                result.completeExceptionally(failure);
            }

            return true;
        }
    }
}
