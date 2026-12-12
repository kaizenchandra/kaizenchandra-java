package com.kaizenchandra.coding.problem.solution;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(15)
class ScatterGatherTest {

    private final ScatterGather engine =
            new ScatterGather(8);

    @Test
    void aggregatesAllSuccessfulResults()
            throws Exception {

        List<Callable<Integer>> tasks = List.of(
                () -> 10,
                () -> 20,
                () -> 30
        );

        assertEquals(
                List.of(10, 20, 30),
                engine.all(
                        tasks, Duration.ofSeconds(3)));
    }

    @Test
    void executesIndependentTasksConcurrently()
            throws Exception {

        var bothStarted = new CountDownLatch(2);

        Callable<Boolean> task = () -> {

            bothStarted.countDown();

            assertTrue(
                    bothStarted.await(2, SECONDS));

            return Thread.currentThread().isVirtual();
        };

        assertEquals(
                List.of(true, true),
                engine.all(
                        List.of(task, task),
                        Duration.ofSeconds(3)));
    }

    @Test
    void failureCancelsSiblingBeforeScopeReturns() {

        var siblingStarted = new CountDownLatch(1);

        var siblingInterrupted =
                new CountDownLatch(1);

        Callable<Integer> slow = () -> {

            siblingStarted.countDown();

            try {
                new CountDownLatch(1).await();

                return 1;

            } catch (InterruptedException ex) {

                siblingInterrupted.countDown();

                throw ex;
            }
        };

        Callable<Integer> failing = () -> {

            assertTrue(
                    siblingStarted.await(2, SECONDS));

            throw new IOException(
                    "Dependency failed");
        };

        var failure = assertThrows(
                ExecutionException.class,
                () -> engine.all(
                        List.of(slow, failing),
                        Duration.ofSeconds(5)));

        assertInstanceOf(
                IOException.class,
                failure.getCause());

        // Scope closure has already waited for
        // the interrupted child to terminate.
        assertEquals(
                0, siblingInterrupted.getCount());
    }

    @Test
    void firstSuccessCancelsUnnecessarySibling()
            throws Exception {

        var slowStarted = new CountDownLatch(1);
        var interrupted = new CountDownLatch(1);

        Callable<String> slow = () -> {

            slowStarted.countDown();

            try {
                new CountDownLatch(1).await();

                return "slow";

            } catch (InterruptedException ex) {

                interrupted.countDown();

                throw ex;
            }
        };

        Callable<String> fast = () -> {

            assertTrue(slowStarted.await(2, SECONDS));

            return "fast";
        };

        assertEquals(
                "fast",
                engine.firstSuccess(
                        List.of(slow, fast),
                        Duration.ofSeconds(5)));

        assertEquals(0, interrupted.getCount());
    }

    @Test
    void firstSuccessToleratesIndividualFailure()
            throws Exception {

        List<Callable<Integer>> tasks = List.of(
                () -> {
                    throw new IOException("Unavailable");
                },
                () -> 42
        );

        assertEquals(
                42,
                engine.firstSuccess(
                        tasks, Duration.ofSeconds(3)));
    }

    @Test
    void firstSuccessFailsWhenAllSubtasksFail() {

        Callable<Integer> failure = () -> {
            throw new IOException("Unavailable");
        };

        var exception = assertThrows(
                ExecutionException.class,
                () -> engine.firstSuccess(
                        List.of(failure, failure),
                        Duration.ofSeconds(3)));

        assertInstanceOf(
                IOException.class,
                exception.getCause());
    }

    @Test
    void appliesDeadlineToStructuredOperation() {

        Callable<Integer> blocked = () -> {

            new CountDownLatch(1).await();

            return 1;
        };

        assertThrows(
                TimeoutException.class,
                () -> engine.all(
                        List.of(blocked, blocked),
                        Duration.ofMillis(100)));
    }

    @Test
    void rejectsInvalidFanOutBeforeExecutingTasks() {

        var limited = new ScatterGather(1);

        assertThrows(
                IllegalArgumentException.class,
                () -> limited.all(
                        List.<Callable<Integer>>of(
                                () -> 1,
                                () -> 2),
                        Duration.ofSeconds(1)));

        assertThrows(
                IllegalArgumentException.class,
                () -> limited.firstSuccess(
                        List.<Callable<Integer>>of(),
                        Duration.ofSeconds(1)));
    }
}