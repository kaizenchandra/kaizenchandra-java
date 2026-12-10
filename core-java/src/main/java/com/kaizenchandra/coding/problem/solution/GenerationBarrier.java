package com.kaizenchandra.coding.problem.solution;
import lombok.Getter;

import java.util.Objects;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * A reusable, fixed-party synchronization barrier.
 *
 * <p>All participating threads must arrive before any
 * waiting thread can proceed to the next generation.
 *
 * <p>Interruption, timeout, or reset breaks the current
 * generation and releases its waiting threads.
 *
 * <p>Thread-safe: all mutable synchronization state
 * is guarded by the same lock.
 */
public final class GenerationBarrier {

    private static final class Generation {
        private boolean broken;
    }

    private final ReentrantLock lock = new ReentrantLock();
    private final Condition generationChanged = lock.newCondition();

    @Getter
    private final int parties;

    // Guarded by lock
    private int remaining;
    private Generation generation = new Generation();

    public GenerationBarrier(int parties) {
        if (parties <= 0) {
            throw new IllegalArgumentException(
                    "Parties must be greater than zero");
        }

        this.parties = parties;
        this.remaining = parties;
    }

    /**
     * Waits until all parties arrive at the barrier.
     *
     * @return arrival index, where zero identifies the last arrival
     */
    public int await()
            throws InterruptedException, BrokenBarrierException {

        try {
            return awaitInternal(false, 0L);
        } catch (TimeoutException exception) {
            throw new AssertionError(
                    "Untimed barrier wait cannot time out", exception);
        }
    }

    /**
     * Waits until all parties arrive or the timeout expires.
     */
    public int await(long timeout, TimeUnit unit)
            throws InterruptedException,
            BrokenBarrierException,
            TimeoutException {

        Objects.requireNonNull(unit, "TimeUnit must not be null");

        return awaitInternal(true, unit.toNanos(timeout));
    }

    private int awaitInternal(boolean timed, long remainingNanos)
            throws InterruptedException,
            BrokenBarrierException,
            TimeoutException {

        lock.lock();

        try {
            final Generation currentGeneration = generation;

            if (currentGeneration.broken) {
                throw new BrokenBarrierException();
            }

            if (Thread.interrupted()) {
                breakGeneration();
                throw new InterruptedException();
            }

            final int arrivalIndex = --remaining;

            if (arrivalIndex == 0) {
                advanceGeneration();
                return 0;
            }

            for (;;) {
                try {
                    if (!timed) {
                        generationChanged.await();
                    } else if (remainingNanos > 0L) {
                        remainingNanos =
                                generationChanged.awaitNanos(remainingNanos);
                    }
                } catch (InterruptedException exception) {

                    if (currentGeneration == generation
                            && !currentGeneration.broken) {

                        breakGeneration();
                        throw exception;
                    }

                    // The generation already completed or broke.
                    // Preserve interruption for the caller.
                    Thread.currentThread().interrupt();
                }

                if (currentGeneration.broken) {
                    throw new BrokenBarrierException();
                }

                if (currentGeneration != generation) {
                    return arrivalIndex;
                }

                if (timed && remainingNanos <= 0L) {
                    breakGeneration();
                    throw new TimeoutException(
                            "Barrier wait timed out");
                }
            }
        } finally {
            lock.unlock();
        }
    }

    /**
     * Advances the barrier to a new generation.
     * Caller must hold the lock.
     */
    private void advanceGeneration() {
        remaining = parties;
        generation = new Generation();

        generationChanged.signalAll();
    }

    /**
     * Breaks the active generation and releases all waiters.
     * Caller must hold the lock.
     */
    private void breakGeneration() {
        generation.broken = true;
        remaining = parties;

        generationChanged.signalAll();
    }

    /**
     * Breaks the existing generation and creates a fresh one.
     */
    public void reset() {
        lock.lock();

        try {
            generation.broken = true;
            advanceGeneration();
        } finally {
            lock.unlock();
        }
    }

    public boolean isBroken() {
        lock.lock();

        try {
            return generation.broken;
        } finally {
            lock.unlock();
        }
    }

    public int getNumberWaiting() {
        lock.lock();

        try {
            return parties - remaining;
        } finally {
            lock.unlock();
        }
    }

}