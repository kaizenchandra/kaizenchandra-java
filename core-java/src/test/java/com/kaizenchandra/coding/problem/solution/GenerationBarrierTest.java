package com.kaizenchandra.coding.problem.solution;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.LockSupport;

import static java.util.concurrent.TimeUnit.MILLISECONDS;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("GenerationBarrier concurrency tests")
@Timeout(20)
class GenerationBarrierTest {

    private static final long WAIT_SECONDS = 5;

    private final ExecutorService executor =
            Executors.newFixedThreadPool(4);

    @AfterEach
    void tearDown() throws InterruptedException {
        executor.shutdownNow();

        assertTrue(
                executor.awaitTermination(WAIT_SECONDS, SECONDS),
                "Executor failed to terminate"
        );
    }

    // ---------------------------------------------------------
    // 1. Constructor validation
    // ---------------------------------------------------------

    @ParameterizedTest
    @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
    @DisplayName("Should reject non-positive party counts")
    void shouldRejectInvalidParties(int parties) {

        assertThrows(
                IllegalArgumentException.class,
                () -> new GenerationBarrier(parties)
        );
    }

    // ---------------------------------------------------------
    // 2. Initial state
    // ---------------------------------------------------------

    @Test
    @DisplayName("Should initialize barrier with correct state")
    void shouldInitializeBarrier() {

        GenerationBarrier barrier = new GenerationBarrier(3);

        assertAll(
                () -> assertEquals(3, barrier.getParties()),
                () -> assertEquals(0, barrier.getNumberWaiting()),
                () -> assertFalse(barrier.isBroken())
        );
    }

    // ---------------------------------------------------------
    // 3. Single-party barrier
    // ---------------------------------------------------------

    @Test
    @DisplayName("Single-party barrier should complete immediately")
    void shouldCompleteSinglePartyBarrier() throws Exception {

        GenerationBarrier barrier = new GenerationBarrier(1);

        assertEquals(0, barrier.await());
        assertEquals(0, barrier.await());
        assertEquals(0, barrier.await());

        assertEquals(0, barrier.getNumberWaiting());
        assertFalse(barrier.isBroken());
    }

    // ---------------------------------------------------------
    // 4. Wait until all parties arrive
    // ---------------------------------------------------------

    @Test
    @DisplayName("Should block until all parties arrive")
    void shouldWaitForAllParties() throws Exception {

        GenerationBarrier barrier = new GenerationBarrier(3);

        Future<Integer> first =
                executor.submit(() -> barrier.await());

        awaitWaitingCount(barrier, 1);

        assertFalse(first.isDone());

        Future<Integer> second =
                executor.submit(() -> barrier.await());

        awaitWaitingCount(barrier, 2);

        assertFalse(first.isDone());
        assertFalse(second.isDone());

        int lastArrival = barrier.await(WAIT_SECONDS, SECONDS);

        assertAll(
                () -> assertEquals(2, getResult(first)),
                () -> assertEquals(1, getResult(second)),
                () -> assertEquals(0, lastArrival),
                () -> assertEquals(0, barrier.getNumberWaiting()),
                () -> assertFalse(barrier.isBroken())
        );
    }

    // ---------------------------------------------------------
    // 5. Unique arrival indices
    // ---------------------------------------------------------

    @Test
    @DisplayName("Should return unique arrival indices")
    void shouldReturnUniqueArrivalIndices() throws Exception {

        GenerationBarrier barrier = new GenerationBarrier(4);

        Set<Integer> arrivalIndices = completeGeneration(barrier);

        assertEquals(
                Set.of(0, 1, 2, 3),
                arrivalIndices
        );

        assertFalse(barrier.isBroken());
    }

    // ---------------------------------------------------------
    // 6. Barrier reusability
    // ---------------------------------------------------------

    @Test
    @DisplayName("Should support multiple consecutive generations")
    void shouldSupportMultipleGenerations() throws Exception {

        GenerationBarrier barrier = new GenerationBarrier(3);

        for (int generation = 0; generation < 10; generation++) {

            Set<Integer> arrivalIndices =
                    completeGeneration(barrier);

            assertEquals(Set.of(0, 1, 2), arrivalIndices);
            assertEquals(0, barrier.getNumberWaiting());
            assertFalse(barrier.isBroken());
        }
    }

    // ---------------------------------------------------------
    // 7. Successful timed await
    // ---------------------------------------------------------

    @Test
    @DisplayName("Timed await should succeed before timeout")
    void shouldCompleteTimedAwait() throws Exception {

        GenerationBarrier barrier = new GenerationBarrier(2);

        Future<Integer> waitingParty = executor.submit(
                () -> barrier.await(WAIT_SECONDS, SECONDS)
        );

        awaitWaitingCount(barrier, 1);

        assertEquals(0, barrier.await(WAIT_SECONDS, SECONDS));
        assertEquals(1, getResult(waitingParty));

        assertFalse(barrier.isBroken());
    }

    // ---------------------------------------------------------
    // 8. Timeout breaks barrier
    // ---------------------------------------------------------

    @Test
    @DisplayName("Timeout should break the current generation")
    void shouldBreakBarrierOnTimeout() throws Exception {

        GenerationBarrier barrier = new GenerationBarrier(3);

        Future<Integer> waitingParty =
                executor.submit(() -> barrier.await());

        awaitWaitingCount(barrier, 1);

        assertThrows(
                TimeoutException.class,
                () -> barrier.await(100, MILLISECONDS)
        );

        assertTrue(barrier.isBroken());
        assertEquals(0, barrier.getNumberWaiting());

        assertFutureThrows(
                BrokenBarrierException.class,
                waitingParty
        );
    }

    // ---------------------------------------------------------
    // 9. Zero and negative timeout
    // ---------------------------------------------------------

    @ParameterizedTest
    @ValueSource(longs = {0L, -1L})
    @DisplayName("Non-positive timeout should break an incomplete barrier")
    void shouldHandleNonPositiveTimeout(long timeout) {

        GenerationBarrier barrier = new GenerationBarrier(2);

        assertThrows(
                TimeoutException.class,
                () -> barrier.await(timeout, MILLISECONDS)
        );

        assertTrue(barrier.isBroken());
        assertEquals(0, barrier.getNumberWaiting());
    }

    // ---------------------------------------------------------
    // 10. Last arrival with non-positive timeout
    // ---------------------------------------------------------

    @ParameterizedTest
    @ValueSource(longs = {0L, -1L})
    @DisplayName("Last arriving party should succeed despite non-positive timeout")
    void shouldAllowLastArrivalWithNonPositiveTimeout(long timeout)
            throws Exception {

        GenerationBarrier barrier = new GenerationBarrier(2);

        Future<Integer> waitingParty =
                executor.submit(() -> barrier.await());

        awaitWaitingCount(barrier, 1);

        assertEquals(0, barrier.await(timeout, MILLISECONDS));
        assertEquals(1, getResult(waitingParty));

        assertFalse(barrier.isBroken());
    }

    // ---------------------------------------------------------
    // 11. Null TimeUnit validation
    // ---------------------------------------------------------

    @Test
    @DisplayName("Should reject null TimeUnit without breaking barrier")
    void shouldRejectNullTimeUnit() {

        GenerationBarrier barrier = new GenerationBarrier(2);

        assertThrows(
                NullPointerException.class,
                () -> barrier.await(10, null)
        );

        assertFalse(barrier.isBroken());
        assertEquals(0, barrier.getNumberWaiting());
    }

    // ---------------------------------------------------------
    // 12. Interruption breaks generation
    // ---------------------------------------------------------

    @Test
    @DisplayName("Interrupting a waiting party should break generation")
    void shouldBreakBarrierOnInterruption() throws Exception {

        GenerationBarrier barrier = new GenerationBarrier(3);

        AtomicReference<Thread> waitingThread =
                new AtomicReference<>();

        Future<Integer> interruptedParty = executor.submit(() -> {

            waitingThread.set(Thread.currentThread());

            return barrier.await();
        });

        Future<Integer> otherParty =
                executor.submit(() -> barrier.await());

        awaitWaitingCount(barrier, 2);

        waitingThread.get().interrupt();

        assertFutureThrows(
                InterruptedException.class,
                interruptedParty
        );

        assertFutureThrows(
                BrokenBarrierException.class,
                otherParty
        );

        assertTrue(barrier.isBroken());
        assertEquals(0, barrier.getNumberWaiting());
    }

    // ---------------------------------------------------------
    // 13. Pre-interrupted thread
    // ---------------------------------------------------------

    @Test
    @DisplayName("Pre-interrupted thread should break active generation")
    void shouldHandlePreInterruptedThread() throws Exception {

        GenerationBarrier barrier = new GenerationBarrier(3);

        Future<Integer> waitingParty =
                executor.submit(() -> barrier.await());

        awaitWaitingCount(barrier, 1);

        Future<?> interruptedParty = executor.submit(() -> {

            Thread.currentThread().interrupt();

            try {
                assertThrows(
                        InterruptedException.class,
                        barrier::await
                );

                assertFalse(
                        Thread.currentThread().isInterrupted(),
                        "InterruptedException should clear interrupt status"
                );

            } finally {
                // Prevent interrupt status leaking into pooled tasks.
                Thread.interrupted();
            }
        });

        getResult(interruptedParty);

        assertFutureThrows(
                BrokenBarrierException.class,
                waitingParty
        );

        assertTrue(barrier.isBroken());
    }

    // ---------------------------------------------------------
    // 14. Reject arrivals after barrier breaks
    // ---------------------------------------------------------

    @Test
    @DisplayName("Broken barrier should reject subsequent arrivals")
    void shouldRejectArrivalsWhenBroken() {

        GenerationBarrier barrier = new GenerationBarrier(2);

        assertThrows(
                TimeoutException.class,
                () -> barrier.await(0, MILLISECONDS)
        );

        assertThrows(
                BrokenBarrierException.class,
                barrier::await
        );

        assertThrows(
                BrokenBarrierException.class,
                () -> barrier.await(WAIT_SECONDS, SECONDS)
        );

        assertTrue(barrier.isBroken());
    }

    // ---------------------------------------------------------
    // 15. Reset releases existing waiting parties
    // ---------------------------------------------------------

    @Test
    @DisplayName("Reset should break old generation and release waiters")
    void shouldReleaseWaitingPartiesOnReset() throws Exception {

        GenerationBarrier barrier = new GenerationBarrier(3);

        Future<Integer> first =
                executor.submit(() -> barrier.await());

        Future<Integer> second =
                executor.submit(() -> barrier.await());

        awaitWaitingCount(barrier, 2);

        barrier.reset();

        assertFutureThrows(
                BrokenBarrierException.class,
                first
        );

        assertFutureThrows(
                BrokenBarrierException.class,
                second
        );

        assertFalse(barrier.isBroken());
        assertEquals(0, barrier.getNumberWaiting());
    }

    // ---------------------------------------------------------
    // 16. Reset restores broken barrier
    // ---------------------------------------------------------

    @Test
    @DisplayName("Reset should restore a broken barrier")
    void shouldRestoreBrokenBarrier() throws Exception {

        GenerationBarrier barrier = new GenerationBarrier(3);

        assertThrows(
                TimeoutException.class,
                () -> barrier.await(0, MILLISECONDS)
        );

        assertTrue(barrier.isBroken());

        barrier.reset();

        assertFalse(barrier.isBroken());
        assertEquals(0, barrier.getNumberWaiting());

        assertEquals(
                Set.of(0, 1, 2),
                completeGeneration(barrier)
        );
    }

    // ---------------------------------------------------------
    // 17. Generation isolation during reset
    // ---------------------------------------------------------

    @Test
    @DisplayName("Old generation failure should not affect new generation")
    void shouldIsolateGenerationsAfterReset() throws Exception {

        GenerationBarrier barrier = new GenerationBarrier(2);

        Future<Integer> oldGenerationParty =
                executor.submit(() -> barrier.await());

        awaitWaitingCount(barrier, 1);

        barrier.reset();

        // Start a fresh generation without first waiting for
        // the old participant's Future to complete.
        Set<Integer> newGenerationIndices =
                completeGeneration(barrier);

        assertEquals(Set.of(0, 1), newGenerationIndices);

        assertFutureThrows(
                BrokenBarrierException.class,
                oldGenerationParty
        );

        assertFalse(barrier.isBroken());
    }

    // ---------------------------------------------------------
    // 18. Happens-before and memory visibility
    // ---------------------------------------------------------

    @Test
    @DisplayName("Barrier should establish memory visibility between parties")
    void shouldGuaranteeMemoryVisibility() throws Exception {

        int parties = 4;

        GenerationBarrier barrier =
                new GenerationBarrier(parties);

        // Deliberately not volatile or atomic.
        int[] sharedData = new int[parties];

        List<Future<Integer>> results = new ArrayList<>();

        for (int index = 0; index < parties; index++) {

            final int partyIndex = index;

            results.add(executor.submit(() -> {

                // Write before reaching the barrier.
                sharedData[partyIndex] = partyIndex + 1;

                barrier.await(WAIT_SECONDS, SECONDS);

                // Read after all parties cross the barrier.
                int sum = 0;

                for (int value : sharedData) {
                    sum += value;
                }

                return sum;
            }));
        }

        for (Future<Integer> result : results) {

            assertEquals(
                    10,
                    getResult(result)
            );
        }
    }

    // ---------------------------------------------------------
    // 19. Completion vs interruption race
    // ---------------------------------------------------------

    @Test
    @DisplayName("Should handle completion and interruption race consistently")
    void shouldHandleCompletionInterruptionRace() throws Exception {

        for (int iteration = 0; iteration < 20; iteration++) {

            GenerationBarrier barrier = new GenerationBarrier(2);

            FutureTask<Boolean> firstParty = new FutureTask<>(() -> {

                try {
                    assertEquals(1, barrier.await());
                    return true;

                } catch (InterruptedException exception) {
                    return false;
                }
            });

            // Dedicated thread prevents accidental interruption
            // of another task running on a reused pool thread.
            Thread waitingThread = Thread.ofPlatform()
                    .daemon()
                    .start(firstParty);

            try {
                awaitWaitingCount(barrier, 1);

                Future<Integer> lastParty = executor.submit(
                        () -> barrier.await(WAIT_SECONDS, SECONDS)
                );

                waitingThread.interrupt();

                boolean completed = getResult(firstParty);

                if (completed) {

                    // Completion won the race.
                    assertEquals(0, getResult(lastParty));
                    assertFalse(barrier.isBroken());

                } else {

                    // Interruption won the race.
                    assertFutureThrows(
                            BrokenBarrierException.class,
                            lastParty
                    );

                    assertTrue(barrier.isBroken());
                }

            } finally {
                waitingThread.interrupt();
                waitingThread.join(SECONDS.toMillis(WAIT_SECONDS));

                assertFalse(
                        waitingThread.isAlive(),
                        "Dedicated waiting thread failed to terminate"
                );
            }
        }
    }

    // ---------------------------------------------------------
    // 20. Repeated-generation concurrency stress test
    // ---------------------------------------------------------

    @Test
    @DisplayName("Should remain consistent under repeated concurrent arrivals")
    void shouldHandleRepeatedConcurrentArrivals() throws Exception {

        int parties = 4;
        int generations = 500;

        GenerationBarrier barrier =
                new GenerationBarrier(parties);

        List<Future<int[]>> results = new ArrayList<>();

        for (int party = 0; party < parties; party++) {

            results.add(executor.submit(() -> {

                int[] arrivalIndices = new int[generations];

                for (int generation = 0;
                     generation < generations;
                     generation++) {

                    arrivalIndices[generation] =
                            barrier.await(WAIT_SECONDS, SECONDS);
                }

                return arrivalIndices;
            }));
        }

        List<int[]> completedResults = new ArrayList<>();

        for (Future<int[]> result : results) {
            completedResults.add(getResult(result));
        }

        for (int generation = 0;
             generation < generations;
             generation++) {

            Set<Integer> indices = new HashSet<>();

            for (int[] partyResults : completedResults) {
                indices.add(partyResults[generation]);
            }

            assertEquals(
                    Set.of(0, 1, 2, 3),
                    indices,
                    "Incorrect indices for generation " + generation
            );
        }

        assertFalse(barrier.isBroken());
        assertEquals(0, barrier.getNumberWaiting());
    }

    // =========================================================
    // Test utilities
    // =========================================================

    /**
     * Waits until the expected number of participants have
     * arrived at the barrier.
     *
     * Uses bounded condition polling instead of assuming that
     * a thread has reached the barrier after a fixed sleep.
     */
    private static void awaitWaitingCount(
            GenerationBarrier barrier,
            int expected
    ) throws InterruptedException {

        long startedAt = System.nanoTime();
        long timeoutNanos = SECONDS.toNanos(WAIT_SECONDS);

        while (barrier.getNumberWaiting() != expected) {

            if (System.nanoTime() - startedAt >= timeoutNanos) {

                fail(
                        "Expected " + expected
                                + " waiting parties, but found "
                                + barrier.getNumberWaiting()
                );
            }

            LockSupport.parkNanos(MILLISECONDS.toNanos(1));

            if (Thread.interrupted()) {
                throw new InterruptedException(
                        "Interrupted while awaiting barrier state"
                );
            }
        }
    }

    /**
     * Retrieves an asynchronous result using a bounded wait.
     */
    private static <T> T getResult(Future<T> future)
            throws InterruptedException,
            ExecutionException,
            TimeoutException {

        return future.get(WAIT_SECONDS, SECONDS);
    }

    /**
     * Verifies the underlying exception raised by a worker.
     */
    private static <T extends Throwable> void assertFutureThrows(
            Class<T> expectedException,
            Future<?> future
    ) {

        ExecutionException executionException = assertThrows(
                ExecutionException.class,
                () -> getResult(future)
        );

        assertInstanceOf(
                expectedException,
                executionException.getCause()
        );
    }

    /**
     * Completes one generation using concurrent participants.
     *
     * The executor must have at least as many workers as parties.
     */
    private Set<Integer> completeGeneration(
            GenerationBarrier barrier
    ) throws Exception {

        List<Future<Integer>> futures = new ArrayList<>();

        for (int party = 0; party < barrier.getParties(); party++) {

            futures.add(executor.submit(
                    () -> barrier.await(WAIT_SECONDS, SECONDS)
            ));
        }

        Set<Integer> indices = new HashSet<>();

        for (Future<Integer> future : futures) {

            assertTrue(
                    indices.add(getResult(future)),
                    "Duplicate arrival index detected"
            );
        }

        return indices;
    }
}