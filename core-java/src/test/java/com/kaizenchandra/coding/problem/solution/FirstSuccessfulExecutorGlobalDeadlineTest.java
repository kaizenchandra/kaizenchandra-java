package com.kaizenchandra.coding.problem.solution;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.*;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;
@Timeout(15)
class FirstSuccessfulExecutorGlobalDeadlineTest {
    @Test
    void returnsSuccessfulResultDespiteOtherFailures()
            throws Exception {

        try (var executor = Executors.newFixedThreadPool(3)) {

            var orchestrator =
                    new FirstSuccessfulExecutorGlobalDeadline(executor);

            List<Callable<String>> tasks = List.of(
                    () -> {
                        throw new IllegalStateException(
                                "Provider A failed");
                    },
                    () -> "Provider B result",
                    () -> {
                        throw new IllegalArgumentException(
                                "Provider C failed");
                    }
            );

            String result = orchestrator.execute(
                    tasks,
                    Duration.ofSeconds(3));

            assertEquals("Provider B result", result);
        }
    }

    @Test
    void cancelsUnfinishedTaskAfterSuccess()
            throws Exception {

        var slowStarted = new CountDownLatch(1);
        var slowInterrupted = new CountDownLatch(1);
        var release = new CountDownLatch(1);

        try (var executor = Executors.newFixedThreadPool(2)) {

            var orchestrator =
                    new FirstSuccessfulExecutorGlobalDeadline(executor);

            Callable<String> slowTask = () -> {
                slowStarted.countDown();

                try {
                    release.await();
                    return "slow";

                } catch (InterruptedException exception) {
                    slowInterrupted.countDown();
                    throw exception;
                }
            };

            Callable<String> fastTask = () -> {
                if (!slowStarted.await(2, SECONDS)) {
                    throw new IllegalStateException(
                            "Slow task did not start");
                }

                return "fast";
            };

            try {
                String result = orchestrator.execute(
                        List.of(slowTask, fastTask),
                        Duration.ofSeconds(5));

                assertEquals("fast", result);

                assertTrue(
                        slowInterrupted.await(2, SECONDS));

            } finally {
                release.countDown();
            }
        }
    }

    @Test
    void enforcesGlobalTimeout() {

        var release = new CountDownLatch(1);

        try (var executor = Executors.newFixedThreadPool(2)) {

            var orchestrator =
                    new FirstSuccessfulExecutorGlobalDeadline(executor);

            Callable<String> blockedTask = () -> {
                release.await();
                return "completed";
            };

            try {
                assertThrows(
                        TimeoutException.class,
                        () -> orchestrator.execute(
                                List.of(blockedTask, blockedTask),
                                Duration.ofMillis(100)));

            } finally {
                release.countDown();
            }
        }
    }

    @Test
    void preservesFailuresWhenAllTasksFail() {

        try (var executor = Executors.newFixedThreadPool(2)) {

            var orchestrator =
                    new FirstSuccessfulExecutorGlobalDeadline(executor);

            List<Callable<String>> tasks = List.of(
                    () -> {
                        throw new IllegalStateException(
                                "Provider A failed");
                    },
                    () -> {
                        throw new IllegalArgumentException(
                                "Provider B failed");
                    }
            );

            var failure = assertThrows(
                    ExecutionException.class,
                    () -> orchestrator.execute(
                            tasks,
                            Duration.ofSeconds(3)));

            assertNotNull(failure.getCause());
            assertEquals(1, failure.getSuppressed().length);
        }
    }

    @Test
    void rejectsEmptyTaskList() {

        try (var executor = Executors.newSingleThreadExecutor()) {

            var orchestrator =
                    new FirstSuccessfulExecutorGlobalDeadline(executor);

            assertThrows(
                    IllegalArgumentException.class,
                    () -> orchestrator.execute(
                            List.<Callable<String>>of(),
                            Duration.ofSeconds(1)));
        }
    }
}