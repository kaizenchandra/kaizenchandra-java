package com.kaizenchandra.coding.problem.solution;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/*
Implement a thread-safe, closable bounded blocking queue

Problem statement
Implement a generic FIFO blocking queue from scratch using ReentrantLock and Condition, without using an existing BlockingQueue implementation.

Requirements:
- Support multiple concurrent producers and consumers.
- Block producers when the queue is full and consumers when it is empty.
- Support interruptible waiting.
- Prevent lost notifications and handle spurious wakeups.
- Support graceful closure: reject subsequent writes, drain existing elements and wake all waiting threads.
- Maintain a strict capacity invariant.
 */
public class ClosableBlockingQueue<T> implements AutoCloseable {

    private final Deque<T> tDeque = new ArrayDeque<>();
    private final ReentrantLock lock = new ReentrantLock();

    private final Condition nonEmpty = lock.newCondition();
    private final Condition notFull = lock.newCondition();

    private boolean closed;
    private final int capacity;

    public ClosableBlockingQueue(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("capacity must be positive");
        this.capacity = capacity;
    }

    public void put(T item) throws InterruptedException {
        Objects.requireNonNull(item);
        lock.lockInterruptibly();

        try {
            while (tDeque.size() == capacity && !closed) notFull.await();
            if (closed) throw new IllegalStateException("Queue is closed");
            tDeque.addLast(item);
            nonEmpty.signal();
        } finally {
            lock.unlock();
        }
    }

    public Optional<T> take() throws InterruptedException {
        lock.lockInterruptibly();

        try {
            while (tDeque.isEmpty() && !closed) {
                nonEmpty.await();
            }
            if (tDeque.isEmpty()) {
                return Optional.empty();
            }
            T item = tDeque.removeFirst();
            notFull.signal();
            return Optional.of(item);
        } finally {
            lock.unlock();
        }
    }


    public int size() {
        lock.lock();

        try {
            return tDeque.size();
        } finally {
            lock.unlock();
        }
    }


    @Override
    public void close() throws Exception {
            lock.lock();
            try {
                closed = true;
                nonEmpty.signalAll();
                notFull.signalAll();
            }finally {
                lock.unlock();
            }
    }
}
