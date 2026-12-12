package com.kaizenchandra.coding.problem.solution;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(15)
class ConcurrentLedgerTest {

    @Test
    void transfersFundsAtomically() throws Exception {

        var ledger = new DeadlockFreeConcurrentLedger(1_000, 500);

        assertTrue(ledger.transfer(0, 1, 200));

        assertEquals(800, ledger.balance(0));
        assertEquals(700, ledger.balance(1));

        assertArrayEquals(
                new long[]{800, 700},
                ledger.snapshot());
    }

    @Test
    void rejectsInsufficientFundsWithoutMutation()
            throws Exception {

        var ledger = new DeadlockFreeConcurrentLedger(100, 500);

        assertFalse(ledger.transfer(0, 1, 101));

        assertArrayEquals(
                new long[]{100, 500},
                ledger.snapshot());
    }

    @Test
    void rejectsOverflowWithoutPartialDebit()
            throws Exception {

        var ledger = new DeadlockFreeConcurrentLedger(
                100, Long.MAX_VALUE);

        assertThrows(
                ArithmeticException.class,
                () -> ledger.transfer(0, 1, 10));

        assertArrayEquals(
                new long[]{100, Long.MAX_VALUE},
                ledger.snapshot());
    }

    @Test
    void reverseDirectionTransfersDoNotDeadlock()
            throws Exception {

        var ledger = new DeadlockFreeConcurrentLedger(
                100_000, 100_000);

        var start = new CountDownLatch(1);

        try (var executor = Executors.newFixedThreadPool(2)) {

            Future<?> forward = executor.submit(() -> {
                start.await();

                for (int i = 0; i < 10_000; i++) {
                    assertTrue(ledger.transfer(0, 1, 1));
                }

                return null;
            });

            Future<?> reverse = executor.submit(() -> {
                start.await();

                for (int i = 0; i < 10_000; i++) {
                    assertTrue(ledger.transfer(1, 0, 1));
                }

                return null;
            });

            start.countDown();

            forward.get(5, SECONDS);
            reverse.get(5, SECONDS);
        }

        assertArrayEquals(
                new long[]{100_000, 100_000},
                ledger.snapshot());
    }

    @Test
    void concurrentDebitsCannotOverdrawAccount()
            throws Exception {

        var ledger = new DeadlockFreeConcurrentLedger(100, 0);

        var start = new CountDownLatch(1);

        try (var executor = Executors.newFixedThreadPool(10)) {

            List<Future<Boolean>> futures = new ArrayList<>();

            for (int i = 0; i < 10; i++) {

                futures.add(executor.submit(() -> {
                    start.await();
                    return ledger.transfer(0, 1, 30);
                }));
            }

            start.countDown();

            int successfulTransfers = 0;

            for (Future<Boolean> future : futures) {
                if (future.get(5, SECONDS)) {
                    successfulTransfers++;
                }
            }

            assertEquals(3, successfulTransfers);
        }

        assertArrayEquals(
                new long[]{10, 90},
                ledger.snapshot());
    }
}