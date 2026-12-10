package com.kaizenchandra.coding.problem.solution;


import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;
import java.util.concurrent.locks.ReentrantLock;
/*
Problem statement
An enterprise platform maintains high-frequency operational counters for request throughput, completed jobs, failures and processed events.

A single shared atomic counter may become a scalability bottleneck under high contention. However, replacing it with a striped accumulator changes the consistency guarantees of concurrent reads.

Implement and compare four concurrent counter strategies:
Strategy	Synchronization mechanism
Synchronized counter	Intrinsic monitor
Lock-based counter	ReentrantLock
Atomic counter	AtomicLong
Striped counter	LongAdder

The objective is to determine which counter implementation satisfies the workload's correctness and performance requirements, rather than assuming one implementation is universally faster.
Functional requirements
- Provide a common counter abstraction.
- Guarantee no lost increments.
- Support concurrent updates.
- Support reading the current accumulated value.
- Validate final values after worker completion.
- Benchmark write-only and mixed read/write contention.
- Compare performance on Java 21 and Java 25.
- Measure throughput, sampled operation latency and allocation behavior.
- Diagnose runtime contention using JFR.
 */
public final class CounterStrategies {

    private CounterStrategies() {
    }

    public enum Strategy {
        SYNCHRONIZED,
        REENTRANT_LOCK,
        ATOMIC_LONG,
        LONG_ADDER
    }

    public interface Counter {

        void increment();

        long value();
    }

    public static Counter create(Strategy strategy) {

        Objects.requireNonNull(strategy);

        return switch (strategy) {

            case SYNCHRONIZED ->
                    new SynchronizedCounter();

            case REENTRANT_LOCK ->
                    new LockCounter();

            case ATOMIC_LONG ->
                    new AtomicCounter();

            case LONG_ADDER ->
                    new StripedCounter();
        };
    }

    private static final class SynchronizedCounter
            implements Counter {

        private long value;

        @Override
        public synchronized void increment() {

            value++;
        }

        @Override
        public synchronized long value() {

            return value;
        }
    }

    private static final class LockCounter
            implements Counter {

        private final ReentrantLock lock =
                new ReentrantLock();

        private long value;

        @Override
        public void increment() {

            lock.lock();

            try {
                value++;

            } finally {
                lock.unlock();
            }
        }

        @Override
        public long value() {

            lock.lock();

            try {
                return value;

            } finally {
                lock.unlock();
            }
        }
    }

    private static final class AtomicCounter
            implements Counter {

        private final AtomicLong value =
                new AtomicLong();

        @Override
        public void increment() {

            value.incrementAndGet();
        }

        @Override
        public long value() {

            return value.get();
        }
    }

    private static final class StripedCounter
            implements Counter {

        private final LongAdder value =
                new LongAdder();

        @Override
        public void increment() {

            value.increment();
        }

        @Override
        public long value() {

            return value.sum();
        }
    }
}