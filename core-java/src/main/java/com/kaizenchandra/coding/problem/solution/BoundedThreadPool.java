package com.kaizenchandra.coding.problem.solution;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public final class BoundedThreadPool {

    public enum RejectionPolicy {
        ABORT,
        CALLER_RUNS
    }

    public enum State {
        RUNNING,
        SHUTDOWN,
        STOP,
        TERMINATED
    }

    private final BlockingQueue<FutureTask<?>> queue;

    private final List<Thread> workers = new ArrayList<>();

    private final Set<FutureTask<?>> activeWorkers =
            new HashSet<>();

    private final ReentrantLock lock =
            new ReentrantLock();

    private final Condition workAvailable =
            lock.newCondition();

    private final Condition termination =
            lock.newCondition();

    private final RejectionPolicy rejectionPolicy;

    private State state = State.RUNNING;

    private int liveWorkers;

    private int inlineExecutions;

    public BoundedThreadPool(
            int workerCount,
            int queueCapacity,
            RejectionPolicy rejectionPolicy) {

        if (workerCount <= 0 || queueCapacity <= 0) {
            throw new IllegalArgumentException(
                    "Worker count and queue capacity must be positive");
        }

        this.rejectionPolicy =
                Objects.requireNonNull(rejectionPolicy);

        this.queue =
                new ArrayBlockingQueue<>(queueCapacity);

        this.liveWorkers = workerCount;

        for (int i = 0; i < workerCount; i++) {
            workers.add(new Thread(
                    this::workerLoop,
                    "bounded-worker-" + i));
        }

        workers.forEach(Thread::start);
    }

    public <T> Future<T> submit(Callable<T> callable) {

        Objects.requireNonNull(callable);

        var task = new FutureTask<>(callable);

        lock.lock();

        try {
            if (state != State.RUNNING) {
                throw new RejectedExecutionException(
                        "Executor is not running");
            }

            if (queue.offer(task)) {
                workAvailable.signal();
                return task;
            }

            if (rejectionPolicy == RejectionPolicy.ABORT) {
                throw new RejectedExecutionException(
                        "Task queue is full");
            }

            inlineExecutions++;

        } finally {
            lock.unlock();
        }

        // Never execute application code while holding
        // the executor's lifecycle lock.
        try {
            task.run();
            return task;

        } finally {
            lock.lock();

            try {
                inlineExecutions--;
                tryTerminate();
            } finally {
                lock.unlock();
            }
        }
    }

    public Future<?> submit(Runnable runnable) {
        Objects.requireNonNull(runnable);

        return submit(
                Executors.callable(runnable, null));
    }

    private void workerLoop() {

        try {
            while (true) {

                FutureTask<?> task = nextTask();

                if (task == null) {
                    return;
                }

                try {
                    // FutureTask captures task exceptions.
                    task.run();

                } finally {
                    lock.lock();

                    try {
                        activeWorkers.remove(task);
                    } finally {
                        lock.unlock();
                    }
                }
            }

        } finally {
            lock.lock();

            try {
                liveWorkers--;
                tryTerminate();
            } finally {
                lock.unlock();
            }
        }
    }

    private FutureTask<?> nextTask() {

        lock.lock();

        try {
            while (true) {

                if (state == State.STOP
                        || state == State.TERMINATED) {
                    return null;
                }

                // Do not leak a previous task's
                // interrupt status into the next task.
                Thread.interrupted();

                FutureTask<?> task = queue.poll();

                if (task != null) {
                    activeWorkers.add(task);
                    return task;
                }

                if (state == State.SHUTDOWN) {
                    return null;
                }

                try {
                    workAvailable.await();

                } catch (InterruptedException ignored) {
                    // Recheck the lifecycle state.
                }
            }

        } finally {
            lock.unlock();
        }
    }

    public void shutdown() {

        lock.lock();

        try {
            if (state == State.RUNNING) {
                state = State.SHUTDOWN;
            }

            workAvailable.signalAll();
            tryTerminate();

        } finally {
            lock.unlock();
        }
    }

    public List<Future<?>> shutdownNow() {

        lock.lock();

        try {
            if (state == State.TERMINATED) {
                return List.of();
            }

            state = State.STOP;

            List<Future<?>> abandoned = new ArrayList<>();

            FutureTask<?> task;

            while ((task = queue.poll()) != null) {
                task.cancel(false);
                abandoned.add(task);
            }

            // Also cancels tasks claimed by workers
            // but not yet started.
            for (FutureTask<?> active : activeWorkers) {
                active.cancel(true);
            }

            workAvailable.signalAll();
            tryTerminate();

            return List.copyOf(abandoned);

        } finally {
            lock.unlock();
        }
    }

    private void tryTerminate() {

        if (state != State.RUNNING
                && liveWorkers == 0
                && inlineExecutions == 0) {

            state = State.TERMINATED;
            termination.signalAll();
        }
    }

    public boolean awaitTermination(
            long timeout,
            TimeUnit unit)
            throws InterruptedException {

        long nanos = unit.toNanos(timeout);

        lock.lockInterruptibly();

        try {
            while (state != State.TERMINATED) {

                if (nanos <= 0) {
                    return false;
                }

                nanos = termination.awaitNanos(nanos);
            }

            return true;

        } finally {
            lock.unlock();
        }
    }

    public State state() {

        lock.lock();

        try {
            return state;
        } finally {
            lock.unlock();
        }
    }

    public int queuedTasks() {
        return queue.size();
    }

    public int activeWorkerCount() {

        lock.lock();

        try {
            return activeWorkers.size();
        } finally {
            lock.unlock();
        }
    }
}
