package com.kaizenchandra.coding.problem.solution;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(10)
class ClosableBlockingQueueTest {

    @Test
    void maintainsFifoOrdering() throws Exception {
        try (var queue = new ClosableBlockingQueue<Integer>(3)) {
            queue.put(10);
            queue.put(20);
            queue.put(30);

            assertEquals(Optional.of(10), queue.take());
            assertEquals(Optional.of(20), queue.take());
            assertEquals(Optional.of(30), queue.take());
        }
    }

    @Test
    void producerCompletesWhenCapacityBecomesAvailable()
            throws Exception {

        try (var executor = Executors.newSingleThreadExecutor();
             var queue = new ClosableBlockingQueue<Integer>(1)) {

            queue.put(10);

            var started = new CountDownLatch(1);

            Future<?> producer = executor.submit(() -> {
                started.countDown();
                queue.put(20);
                return null;
            });

            assertTrue(started.await(2, SECONDS));
            assertEquals(1, queue.size());

            assertEquals(Optional.of(10), queue.take());

            producer.get(2, SECONDS);

            assertEquals(Optional.of(20), queue.take());
        }
    }

    @Test
    void closeReleasesConsumer() throws Exception {
        try (var executor = Executors.newSingleThreadExecutor();
             var queue = new ClosableBlockingQueue<Integer>(1)) {

            var consumer = executor.submit(queue::take);

            queue.close();

            assertEquals(
                    Optional.empty(),
                    consumer.get(2, SECONDS));
        }
    }

    @Test
    void closeRejectsPendingProducer() throws Exception {
        try (var executor = Executors.newSingleThreadExecutor();
             var queue = new ClosableBlockingQueue<Integer>(1)) {

            queue.put(10);

            var producer = executor.submit(() -> {
                queue.put(20);
                return null;
            });

            queue.close();

            var exception = assertThrows(
                    ExecutionException.class,
                    () -> producer.get(2, SECONDS));

            assertInstanceOf(
                    IllegalStateException.class,
                    exception.getCause());
        }
    }

    @Test
    void drainsExistingElementsAfterClosure() throws Exception {
        var queue = new ClosableBlockingQueue<Integer>(2);

        queue.put(10);
        queue.put(20);

        queue.close();
        queue.close();

        assertEquals(Optional.of(10), queue.take());
        assertEquals(Optional.of(20), queue.take());
        assertEquals(Optional.empty(), queue.take());

        assertThrows(
                IllegalStateException.class,
                () -> queue.put(30));
    }
}