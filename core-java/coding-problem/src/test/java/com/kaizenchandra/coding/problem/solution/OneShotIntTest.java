package com.kaizenchandra.coding.problem.solution;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.OptionalInt;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(15)
class OneShotIntTest {

    @Test
    void initiallyContainsNoPublishedValue() {

        var message = new OneShotInt();

        assertTrue(message.read().isEmpty());
    }

    @Test
    void permitsOnlyOnePublication() {

        var message = new OneShotInt();

        assertTrue(message.tryPublish(42));

        assertFalse(message.tryPublish(99));

        assertEquals(
                OptionalInt.of(42),
                message.read());
    }

    @Test
    void concurrentPublishersHaveExactlyOneWinner()
            throws Exception {

        var message = new OneShotInt();

        var start = new CountDownLatch(1);

        try (var executor =
                     Executors.newFixedThreadPool(2)) {

            Future<Boolean> first =
                    executor.submit(() -> {

                        start.await();

                        return message.tryPublish(10);
                    });

            Future<Boolean> second =
                    executor.submit(() -> {

                        start.await();

                        return message.tryPublish(20);
                    });

            start.countDown();

            boolean firstWon =
                    first.get(2, SECONDS);

            boolean secondWon =
                    second.get(2, SECONDS);

            assertNotEquals(firstWon, secondWon);

            assertEquals(
                    OptionalInt.of(firstWon ? 10 : 20),
                    message.read());
        }
    }
}