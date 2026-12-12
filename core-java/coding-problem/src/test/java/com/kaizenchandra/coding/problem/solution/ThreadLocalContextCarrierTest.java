package com.kaizenchandra.coding.problem.solution;

import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(15)
class RequestContextCarrierTest {

    private static final RequestContext A =
            new RequestContext(
                    "request-A",
                    "tenant-A",
                    Map.of());

    private static final RequestContext B =
            new RequestContext(
                    "request-B",
                    "tenant-B",
                    Map.of());

    static Stream<RequestContextCarrier> carriers() {

        return Stream.of(
                new ThreadLocalContextCarrier(),
                new ScopedValueContextCarrier());
    }

    static void main() throws Exception {
        var carrier = new ThreadLocalContextCarrier();

        var request = new RequestContext(
                "req-1001",
                "tenant-42",
                Map.of("region", "ap-south-1"));

        try (var workers = Executors.newFixedThreadPool(4)) {

            Executor contextualExecutor =
                    carrier.decorate(workers);

            String response = carrier.withContext(
                    request,
                    () -> CompletableFuture.supplyAsync(
                            () -> {

                                var context =
                                        carrier.requireCurrent();

                                return context.tenantId();

                            },
                            contextualExecutor
                    ).get(3, TimeUnit.SECONDS));

            System.out.println(response);
        }
    }

    @ParameterizedTest
    @MethodSource("carriers")
    void restoresNestedContext(
            RequestContextCarrier carrier)
            throws Exception {

        assertTrue(carrier.current().isEmpty());

        carrier.withContext(A, () -> {

            assertEquals(A, carrier.requireCurrent());

            carrier.withContext(B, () -> {

                assertEquals(
                        B, carrier.requireCurrent());

                return null;
            });

            assertEquals(A, carrier.requireCurrent());

            return null;
        });

        assertTrue(carrier.current().isEmpty());
    }

    @ParameterizedTest
    @MethodSource("carriers")
    void restoresContextAfterFailure(
            RequestContextCarrier carrier)
            throws Exception {

        carrier.withContext(A, () -> {

            assertThrows(
                    IllegalStateException.class,
                    () -> carrier.withContext(B, () -> {

                        throw new IllegalStateException(
                                "Nested failure");
                    }));

            assertEquals(A, carrier.requireCurrent());

            return null;
        });

        assertTrue(carrier.current().isEmpty());
    }

    @ParameterizedTest
    @MethodSource("carriers")
    void capturesContextAtSubmission(
            RequestContextCarrier carrier)
            throws Exception {

        Queue<Runnable> pending =
                new ArrayDeque<>();

        Executor manual = pending::add;

        Executor decorated =
                carrier.decorate(manual);

        var observed =
                new CompletableFuture<RequestContext>();

        carrier.withContext(A, () -> {

            decorated.execute(
                    () -> observed.complete(
                            carrier.requireCurrent()));

            return null;
        });

        carrier.withContext(B, () -> {

            pending.remove().run();

            assertEquals(B, carrier.requireCurrent());

            return null;
        });

        assertEquals(A, observed.get(2, SECONDS));
        assertTrue(carrier.current().isEmpty());
    }

    @ParameterizedTest
    @MethodSource("carriers")
    void propagatesAcrossPlatformExecutorWithoutLeakage(
            RequestContextCarrier carrier)
            throws Exception {

        try (var workers =
                     Executors.newSingleThreadExecutor()) {

            Executor contextual =
                    carrier.decorate(workers);

            RequestContext first =
                    carrier.withContext(A, () ->

                            CompletableFuture.supplyAsync(
                                    carrier::requireCurrent,
                                    contextual
                            ).get(2, SECONDS));

            assertEquals(A, first);

            Optional<RequestContext> rawWorkerState =
                    workers.submit(carrier::current)
                            .get(2, SECONDS);

            assertTrue(rawWorkerState.isEmpty());

            RequestContext second =
                    carrier.withContext(B, () ->

                            CompletableFuture.supplyAsync(
                                    carrier::requireCurrent,
                                    contextual
                            ).get(2, SECONDS));

            assertEquals(B, second);
        }
    }

    @ParameterizedTest
    @MethodSource("carriers")
    void propagatesAcrossVirtualThreadExecutor(
            RequestContextCarrier carrier)
            throws Exception {

        try (var workers =
                     Executors.newVirtualThreadPerTaskExecutor()) {

            var contextual =
                    carrier.decorate(workers);

            RequestContext result =
                    carrier.withContext(A, () ->

                            CompletableFuture.supplyAsync(
                                    () -> {

                                        assertTrue(
                                                Thread.currentThread()
                                                        .isVirtual());

                                        return carrier
                                                .requireCurrent();
                                    },
                                    contextual
                            ).get(2, SECONDS));

            assertEquals(A, result);
        }
    }

    @ParameterizedTest
    @MethodSource("carriers")
    void emptySnapshotMasksExistingContext(
            RequestContextCarrier carrier)
            throws Exception {

        Runnable wrapped = carrier.wrap(
                () -> assertTrue(
                        carrier.current().isEmpty()));

        carrier.withContext(A, () -> {

            wrapped.run();

            assertEquals(A, carrier.requireCurrent());

            return null;
        });
    }

    @org.junit.jupiter.api.Test
    void scopedValuesAreInheritedByStructuredChildren()
            throws Exception {

        var carrier =
                new ScopedValueContextCarrier();

        var engine = new ScatterGather(4);

        List<RequestContext> results =
                carrier.withContext(A, () ->

                        engine.all(
                                List.of(
                                        carrier::requireCurrent,
                                        carrier::requireCurrent),
                                Duration.ofSeconds(3)));

        assertEquals(List.of(A, A), results);
    }
}