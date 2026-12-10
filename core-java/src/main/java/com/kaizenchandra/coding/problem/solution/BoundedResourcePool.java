package com.kaizenchandra.coding.problem.solution;

import java.util.*;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public final class BoundedResourcePool<T> {

    public static final class Lease<T>
            implements AutoCloseable {

        private final BoundedResourcePool<T> pool;

        private final T resource;

        private final AtomicBoolean closed =
                new AtomicBoolean();

        private Lease(
                BoundedResourcePool<T> pool,
                T resource) {

            this.pool = pool;
            this.resource = resource;
        }

        public T resource() {
            if (closed.get()) {
                throw new IllegalStateException(
                        "Lease has already been closed");
            }

            return resource;
        }

        @Override
        public void close() {
            if (closed.compareAndSet(false, true)) {
                pool.releaseResource(resource);
            }
        }
    }

    private final int capacity;

    private final Semaphore permits;

    private final ArrayBlockingQueue<T> available;

    public BoundedResourcePool(
            Collection<? extends T> resources) {

        List<T> initial = List.copyOf(resources);

        if (initial.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one resource is required");
        }

        Set<T> identities =
                Collections.newSetFromMap(
                        new IdentityHashMap<T, Boolean>());

        for (T resource : initial) {

            if (!identities.add(resource)) {
                throw new IllegalArgumentException(
                        "Duplicate resource identity");
            }
        }

        capacity = initial.size();

        permits = new Semaphore(capacity, true);

        available = new ArrayBlockingQueue<>(
                capacity);

        available.addAll(initial);
    }

    public Lease<T> borrow()
            throws InterruptedException {

        permits.acquire();

        return createLease();
    }

    public Optional<Lease<T>> tryBorrow(
            long timeout,
            TimeUnit unit)
            throws InterruptedException {

        if (!permits.tryAcquire(timeout, unit)) {
            return Optional.empty();
        }

        return Optional.of(createLease());
    }

    private Lease<T> createLease() {

        T resource = available.poll();

        if (resource == null) {
            permits.release();

            throw new IllegalStateException(
                    "Pool invariant violated");
        }

        return new Lease<>(this, resource);
    }

    private void releaseResource(T resource) {

        // Publish the resource before allowing
        // another borrower to acquire a permit.
        if (!available.offer(resource)) {
            throw new IllegalStateException(
                    "Resource pool capacity exceeded");
        }

        permits.release();
    }

    public int capacity() {
        return capacity;
    }

    public int availableResources() {
        return available.size();
    }

    public int availablePermits() {
        return permits.availablePermits();
    }
}