package com.kaizenchandra.coding.problem.solution;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public final class BoundedAsyncExecutor {

    public record Submission<T>(
            CompletionStage<T> result,
            Future<T> task) {

        public boolean cancel(
                boolean mayInterruptIfRunning) {

            return task.cancel(mayInterruptIfRunning);
        }
    }

    private final Semaphore admission;

    private final ThreadPoolExecutor executor;

    private final int maxInFlight;

    public BoundedAsyncExecutor(
            int workers,
            int maxInFlight) {

        if (workers <= 0 || maxInFlight <= 0) {
            throw new IllegalArgumentException(
                    "Limits must be positive");
        }

        if (workers > maxInFlight) {
            throw new IllegalArgumentException(
                    "Workers cannot exceed maxInFlight");
        }

        this.maxInFlight = maxInFlight;

        this.admission =
                new Semaphore(maxInFlight, true);

        this.executor = new ThreadPoolExecutor(
                workers,
                workers,
                0,
                TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(maxInFlight),
                Thread.ofPlatform()
                        .name("bounded-async-", 0)
                        .factory(),
                new ThreadPoolExecutor.AbortPolicy());
    }

    public <T> Submission<T> submit(
            Callable<T> callable,
            long timeout,
            TimeUnit unit)
            throws InterruptedException {

        Objects.requireNonNull(callable);
        Objects.requireNonNull(unit);

        if (timeout < 0) {
            throw new IllegalArgumentException(
                    "Timeout must not be negative");
        }

        if (executor.isShutdown()) {
            throw new RejectedExecutionException(
                    "Executor has shut down");
        }

        if (!admission.tryAcquire(timeout, unit)) {
            throw new RejectedExecutionException(
                    "In-flight admission limit reached");
        }

        var task = new TrackedTask<>(callable);

        try {
            executor.execute(task);

        } catch (RejectedExecutionException failure) {
            task.cancel(false);
            task.releasePermit();

            throw failure;
        }

        return new Submission<>(
                task.result.minimalCompletionStage(),
                task);
    }

    private final class TrackedTask<T>
            extends FutureTask<T> {

        private final CompletableFuture<T> result =
                new CompletableFuture<>();

        private final AtomicBoolean permitReleased =
                new AtomicBoolean();

        private TrackedTask(Callable<T> callable) {
            super(callable);
        }

        @Override
        public void run() {

            try {
                super.run();

            } finally {
                // Running tasks retain admission capacity
                // until their execution actually exits.
                releasePermit();
            }
        }

        @Override
        protected void done() {

            if (isCancelled()) {

                // If removal succeeds, no worker will
                // execute this task's run() method.
                if (executor.remove(this)) {
                    releasePermit();
                }

                result.cancel(false);
                return;
            }

            try {
                result.complete(get());

            } catch (ExecutionException failure) {
                result.completeExceptionally(
                        failure.getCause());

            } catch (CancellationException failure) {
                result.cancel(false);

            } catch (InterruptedException failure) {
                Thread.currentThread().interrupt();

                result.completeExceptionally(failure);
            }
        }

        private void releasePermit() {

            if (permitReleased.compareAndSet(
                    false, true)) {

                admission.release();
            }
        }
    }

    public int inFlightCount() {
        return maxInFlight
                - admission.availablePermits();
    }

    public int availableCapacity() {
        return admission.availablePermits();
    }

    public void shutdown() {
        executor.shutdown();
    }

    public void shutdownNow() {

        List<Runnable> abandoned =
                executor.shutdownNow();

        for (Runnable runnable : abandoned) {

            TrackedTask<?> task =
                    (TrackedTask<?>) runnable;

            task.cancel(false);
            task.releasePermit();
        }
    }

    public boolean awaitTermination(
            long timeout,
            TimeUnit unit)
            throws InterruptedException {

        return executor.awaitTermination(
                timeout, unit);
    }
}